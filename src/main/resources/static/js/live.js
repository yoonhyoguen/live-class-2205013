// 학생 · 강사 화면 공통: 구독 -> 스냅샷 -> 이벤트
class LiveBoard {
    constructor({code, participant, fetchState, showHidden, render, onStatus}) {
        this.code = code;
        this.participant = participant;
        this.fetchState = fetchState;
        this.showHidden = showHidden;
        this.render = render;
        this.onStatus = onStatus;
        this.questions = new Map();
        this.polls = new Map();
        this.participants = 0;
        this.online = 0;
        this.onlineVersion = -1;
        this.state = null;
        this.closed = false;
        this.loadNo = 0;
        this.appliedNo = 0;
        this.buffers = new Set();
    }

    start() {
        const proto = location.protocol === 'https:' ? 'wss' : 'ws';
        this.client = new StompJs.Client({
            brokerURL: `${proto}://${location.host}/ws`,
            reconnectDelay: 3000,
            heartbeatIncoming: 10000,
            heartbeatOutgoing: 10000,
        });
        this.client.onConnect = () => {
            this.onStatus(true);
            const base = `/topic/sessions/${this.code}`;
            this.client.subscribe(`${base}/questions`, msg => this.onQuestion(JSON.parse(msg.body)));
            this.client.subscribe(`${base}/polls`, msg => this.onPoll(JSON.parse(msg.body)));
            // 학생은 참여자 ID를 같이 보내 접속자 수에 들어간다
            const headers = this.participant ? {participant: this.participant} : {};
            this.client.subscribe(`${base}/status`, msg => this.onStatusEvent(JSON.parse(msg.body)), headers);
            this.load();
            // SUBSCRIBE는 응답이 없어서 서버 처리 시점을 알 수 없다. 한 번 더 확인
            setTimeout(() => this.load(), 2000);
        };
        this.client.onWebSocketClose = () => this.onStatus(false);
        this.client.activate();

        // 휴대폰 화면을 다시 켰을 때
        document.addEventListener('visibilitychange', () => {
            if (!document.hidden) this.load();
        });
    }

    async load() {
        const no = ++this.loadNo;
        const buffer = [];
        this.buffers.add(buffer);
        try {
            const state = await this.fetchState();
            if (no < this.appliedNo) return;
            this.appliedNo = no;
            this.state = state;
            this.participants = Math.max(this.participants, state.participants);
            this.setOnline(state.online.count, state.online.version);
            this.closed = this.closed || state.status === 'CLOSED';
            this.questions = new Map(state.questions.map(q => [q.id, q]));
            this.polls = new Map(state.polls.map(p => [p.id, p]));
            buffer.forEach(([name, item]) => this.upsert(name, item));
            this.draw();
        } catch (e) {
            console.warn('스냅샷 실패', e);
        } finally {
            this.buffers.delete(buffer);
        }
    }

    onQuestion(event) {
        this.receive('questions', event.question);
    }

    onPoll(event) {
        this.receive('polls', event.poll);
    }

    receive(name, item) {
        this.buffers.forEach(b => b.push([name, item]));
        this.upsert(name, item);
        this.draw();
    }

    onStatusEvent(event) {
        if (event.type === 'PARTICIPANTS') {
            this.participants = Math.max(this.participants, event.participants);
            this.draw();
        }
        if (event.type === 'ONLINE') {
            this.setOnline(event.online, event.version);
            this.draw();
        }
        if (event.type === 'SESSION_CLOSED') {
            this.closed = true;
            this.draw();
        }
    }

    setOnline(count, version) {
        if (version < this.onlineVersion) return;
        this.online = count;
        this.onlineVersion = version;
    }

    // 늦게 도착한 옛 이벤트는 버린다
    upsert(name, item) {
        const map = this[name];
        const old = map.get(item.id);
        if (old && old.revision >= item.revision) return;
        map.set(item.id, {...old, ...item});
    }

    draw() {
        if (!this.state) return;
        const order = {OPEN: 0, ANSWERED: 1, HIDDEN: 2};
        const list = [...this.questions.values()]
            .filter(q => this.showHidden || q.status !== 'HIDDEN')
            .sort((a, b) => order[a.status] - order[b.status] || b.upvotes - a.upvotes || a.id - b.id);
        this.render(list, this);
    }
}

async function api(url, options = {}) {
    const res = await fetch(url, options);
    const body = await res.json().catch(() => null);
    if (!res.ok || res.redirected || !body) {
        const error = new Error(body?.message || '요청을 처리하지 못했습니다');
        error.status = res.status;
        error.code = body?.code;
        throw error;
    }
    return body;
}

function el(tag, className, text) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (text !== undefined) node.textContent = text;
    return node;
}

// 결과 막대. onPick이 있으면 선택 버튼을 함께 그린다
function pollBars(poll, onPick) {
    const total = poll.options.reduce((sum, o) => sum + o.votes, 0);
    const box = el('div');
    poll.options.forEach(o => {
        const percent = total ? Math.round(o.votes / total * 100) : 0;
        const row = el('div', 'mb-3');
        const head = el('div', 'd-flex justify-content-between align-items-center mb-1');
        if (onPick) {
            const button = el('button', 'btn btn-sm btn-outline-primary text-left', o.label);
            button.onclick = () => onPick(o);
            head.append(button);
        } else {
            head.append(el('span', 'poll-label', o.label));
        }
        head.append(el('b', 'ml-2 text-nowrap', `${o.votes}표 (${percent}%)`));
        const track = el('div', 'progress');
        const bar = el('div', 'progress-bar');
        bar.style.width = percent + '%';
        track.append(bar);
        row.append(head, track);
        box.append(row);
    });
    return box;
}
