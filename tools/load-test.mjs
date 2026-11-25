// 사용법: node tools/load-test.mjs <참여코드> [서버주소]
const [code, base = 'http://localhost:8090'] = process.argv.slice(2);
if (!code) {
    console.error('사용법: node tools/load-test.mjs <참여코드> [서버주소]');
    process.exit(1);
}

async function call(method, path, pid, body) {
    const headers = {'Content-Type': 'application/json'};
    if (pid) headers['X-Participant-Id'] = pid;
    const res = await fetch(base + path, {method, headers, body: body && JSON.stringify(body)});
    return {status: res.status, body: await res.json().catch(() => null)};
}

async function join(nickname) {
    const res = await call('POST', `/api/sessions/${code}/join`, null, {nickname});
    if (res.status !== 201) throw new Error(`참여 실패 ${res.status} ${res.body?.message}`);
    return res.body.participantId;
}

async function state(pid) {
    return (await call('GET', `/api/sessions/${code}/state`, pid)).body;
}

async function upvotes(pid, qid) {
    return (await state(pid)).questions.find(q => q.id === qid).upvotes;
}

function count(results) {
    return results.reduce((acc, r) => ({...acc, [r.status]: (acc[r.status] || 0) + 1}), {});
}

let failed = false;
function check(name, actual, expected) {
    const ok = JSON.stringify(actual) === JSON.stringify(expected);
    if (!ok) failed = true;
    console.log(`${ok ? '통과' : '실패'} | ${name} | 결과 ${JSON.stringify(actual)} | 기대 ${JSON.stringify(expected)}`);
}

const author = await join('작성자');
const before = (await state(author)).participants;
const pids = await Promise.all([...Array(30)].map((_, i) => join('bot' + i)));
check('30명 동시 참여', (await state(author)).participants - before, 30);

const created = await call('POST', `/api/sessions/${code}/questions`, author, {content: '부하 테스트 질문'});
const qid = created.body.id;

const votes = await Promise.all(pids.map(pid => call('POST', `/api/questions/${qid}/upvote`, pid)));
check('30명 동시 공감 응답', count(votes), {200: 30});
check('30명 동시 공감 수', await upvotes(author, qid), 30);

const same = await Promise.all([...Array(10)].map(() => call('POST', `/api/questions/${qid}/upvote`, author)));
check('같은 참여자 10번 응답', count(same), {200: 1, 409: 9});
check('같은 참여자 10번 증가량', await upvotes(author, qid) - 30, 1);

const spam = await Promise.all([...Array(10)].map(() =>
    call('POST', `/api/sessions/${code}/questions`, pids[0], {content: '도배 테스트'})));
check('같은 참여자 질문 10개 동시', count(spam), {201: 1, 429: 9});

process.exit(failed ? 1 : 0);
