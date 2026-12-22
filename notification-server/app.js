import express from "express";

// 예약 상태마다 보낼 문구
const messages = {
    RESERVED: "예약이 완료되었습니다.",
    CHECKED_IN: "접수가 완료되었습니다.",
    COMPLETED: "진료가 끝났습니다.",
    CANCELED: "예약이 취소되었습니다.",
    NO_SHOW: "예약 시간에 오지 않아 예약이 종료되었습니다."
};

export function createApp(apiKey) {
    const app = express();
    const notifications = []; // 보낸 알림 기록 (서버를 끄면 사라진다)

    app.use(express.json());

    // 열쇠를 가진 서버만 들어올 수 있다
    app.use((req, res, next) => {
        if (req.get("X-API-KEY") !== apiKey) {
            return res.status(401).json({ message: "열쇠가 맞지 않습니다." });
        }
        next();
    });

    // 알림 보내기
    app.post("/notifications", (req, res) => {
        const { memberName, petName, startTime, status } = req.body ?? {};
        if (!memberName || !petName || !startTime || !Object.hasOwn(messages, status)) {
            return res.status(400).json({ message: "알림 내용이 올바르지 않습니다." });
        }

        const notification = {
            id: notifications.length + 1,
            text: `${memberName}님, ${petName}의 ${startTime.replace("T", " ")} ${messages[status]}`
        };
        notifications.push(notification);
        console.log("[알림]", notification.text); // 나중에 진짜 문자나 메일로 바꿀 자리
        res.status(201).json(notification);
    });

    // 보낸 알림 보기
    app.get("/notifications", (req, res) => {
        res.json(notifications);
    });

    return app;
}
