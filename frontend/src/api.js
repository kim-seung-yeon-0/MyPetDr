// 쿠키에서 CSRF 토큰을 꺼낸다
function getCsrfToken() {
    const cookie = document.cookie.split("; ").find((c) => c.startsWith("XSRF-TOKEN="));
    return cookie ? decodeURIComponent(cookie.split("=")[1]) : "";
}

// 서버에 요청을 보내고 결과를 돌려준다
export async function api(method, url, data) {
    const options = { method, headers: { "X-XSRF-TOKEN": getCsrfToken() } };
    if (data) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(data);
    }

    const response = await fetch(url, options);
    const text = await response.text();
    const body = text ? JSON.parse(text) : null;
    if (!response.ok) {
        throw new Error(body?.message ?? "요청을 처리하지 못했습니다.");
    }
    return body;
}

// 로그인 (로그인만 JSON이 아니라 폼 모양으로 보낸다)
export async function login(email, password) {
    const response = await fetch("/api/login", {
        method: "POST",
        headers: { "X-XSRF-TOKEN": getCsrfToken() },
        body: new URLSearchParams({ email, password })
    });
    if (!response.ok) {
        throw new Error("이메일 또는 비밀번호가 맞지 않습니다.");
    }
}

// 예약 상태를 한글로
export const statusNames = {
    RESERVED: "예약됨",
    CHECKED_IN: "접수함",
    COMPLETED: "진료 완료",
    CANCELED: "취소됨",
    NO_SHOW: "오지 않음"
};
