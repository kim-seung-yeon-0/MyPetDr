import { createApp } from "./app.js";

const port = process.env.PORT ?? 3001;
const apiKey = process.env.NOTIFICATION_KEY ?? "local-practice-key";

createApp(apiKey).listen(port, () => {
    console.log(`알림 서버가 ${port}번에서 켜졌습니다.`);
});
