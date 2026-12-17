// 쿠키에서 CSRF 토큰을 꺼낸다
function getCsrfToken() {
    const cookie = document.cookie.split("; ").find((c) => c.startsWith("XSRF-TOKEN="));
    return cookie ? decodeURIComponent(cookie.split("=")[1]) : "";
}

// 서버에 요청을 보내고 결과를 돌려준다
async function api(method, url, data) {
    const options = { method: method, headers: { "X-XSRF-TOKEN": getCsrfToken() } };
    if (data) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(data);
    }

    const response = await fetch(url, options);

    if (response.status === 401) {
        location.href = "/login.html"; // 로그인이 필요하면 로그인 화면으로
        throw new Error("로그인이 필요합니다.");
    }

    const text = await response.text();
    const body = text ? JSON.parse(text) : null;
    if (!response.ok) {
        throw new Error(body?.message ?? "요청을 처리하지 못했습니다.");
    }
    return body;
}

// 결과 문구를 보여준다
function showResult(message) {
    document.getElementById("result").textContent = message;
}

// 로그아웃
async function logout() {
    await api("POST", "/api/logout");
    location.href = "/";
}

// 목록에 한 줄을 추가하고, 그 줄을 돌려준다
function addItem(list, text) {
    const li = document.createElement("li");
    li.textContent = text;
    list.append(li);
    return li;
}

// 줄 끝에 버튼을 붙인다
function addButton(li, text, onClick) {
    const button = document.createElement("button");
    button.type = "button";
    button.textContent = text;
    button.addEventListener("click", onClick);
    li.append(button);
}

// 예약 상태를 한글로
const statusNames = {
    RESERVED: "예약됨",
    CHECKED_IN: "접수함",
    COMPLETED: "진료 완료",
    CANCELED: "취소됨",
    NO_SHOW: "오지 않음"
};

// 오늘 날짜를 2026-12-21 같은 모양으로 만든다
function getToday() {
    const now = new Date();
    const month = String(now.getMonth() + 1).padStart(2, "0");
    const day = String(now.getDate()).padStart(2, "0");
    return now.getFullYear() + "-" + month + "-" + day;
}
