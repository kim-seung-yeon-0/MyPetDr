import assert from "node:assert/strict";
import { after, before, test } from "node:test";
import { createApp } from "./app.js";

let server;
let url;

before(async () => {
    server = createApp("test-key").listen(0); // 0이면 비어 있는 번호를 쓴다
    await new Promise((resolve) => server.once("listening", resolve));
    url = `http://localhost:${server.address().port}/notifications`;
});

after(() => server.close());

function send(body, key = "test-key") {
    return fetch(url, {
        method: "POST",
        headers: { "Content-Type": "application/json", "X-API-KEY": key },
        body: JSON.stringify(body)
    });
}

const reservation = {
    memberName: "김보호", petName: "초코",
    startTime: "2026-12-21T10:00:00", status: "RESERVED"
};

test("예약 알림을 만든다", async () => {
    const response = await send(reservation);
    const body = await response.json();

    assert.equal(response.status, 201);
    assert.equal(body.text, "김보호님, 초코의 2026-12-21 10:00:00 예약이 완료되었습니다.");
});

test("열쇠가 틀리면 막는다", async () => {
    const response = await send(reservation, "wrong-key");
    assert.equal(response.status, 401);
});

test("내용이 빠지면 막는다", async () => {
    const response = await send({ status: "RESERVED" });
    assert.equal(response.status, 400);
});
