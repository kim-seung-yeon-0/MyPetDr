import react from "@vitejs/plugin-react";
import { defineConfig } from "vite";

export default defineConfig({
    plugins: [react()],
    server: {
        // /api로 시작하는 요청은 스프링 서버로 넘긴다
        proxy: { "/api": "http://localhost:8080" }
    }
});
