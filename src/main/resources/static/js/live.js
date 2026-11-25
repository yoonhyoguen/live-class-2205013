// 학생 · 강사 화면 공통: 구독 -> 스냅샷 -> 이벤트
class LiveBoard {
    constructor({code, fetchState, showHidden, render, onStatus}) {
        this.code = code;
        this.fetchState = fetchState;
        this.showHidden = showHidden;
        this.render = render;
        this.onStatus = onStatus;
        this.questions = new Map();
        this.participants = 0;
        this.state = null;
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
            this.client.subscribe(`${base}/status`, msg => this.onStatusEvent(JSON.parse(msg.body)));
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
            this.questions = new Map(state.questions.map(q => [q.id, q]));
            buffer.forEach(q => this.upsert(q));
            this.draw();
        } catch (e) {
            console.warn('스냅샷 실패', e);
        } finally {
            this.buffers.delete(buffer);
        }
    }

    onQuestion(event) {
        this.buffers.forEach(b => b.push(event.question));
        this.upsert(event.question);
        this.draw();
    }

    onStatusEvent(event) {
        if (event.type === 'PARTICIPANTS') {
            this.participants = Math.max(this.participants, event.participants);
            this.draw();
        }
    }

    // 늦게 도착한 옛 이벤트는 버린다
    upsert(q) {
        const old = this.questions.get(q.id);
        if (old && old.revision >= q.revision) return;
        this.questions.set(q.id, {...old, ...q});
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
