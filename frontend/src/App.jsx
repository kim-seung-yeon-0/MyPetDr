import { useEffect, useState } from "react";
import { api } from "./api.js";
import LoginForm from "./LoginForm.jsx";
import ReservePage from "./ReservePage.jsx";

export default function App() {
    const [me, setMe] = useState(null);           // 로그인한 사람
    const [loading, setLoading] = useState(true); // 확인하는 중인지

    async function loadMe() {
        try {
            setMe(await api("GET", "/api/members/me"));
        } catch {
            setMe(null); // 로그인하지 않았다
        }
        setLoading(false);
    }

    // 화면이 처음 나타날 때 한 번 실행
    useEffect(() => {
        loadMe();
    }, []);

    async function logout() {
        await api("POST", "/api/logout");
        await loadMe();
    }

    if (loading) {
        return <p>불러오는 중...</p>;
    }
    if (me === null) {
        return <LoginForm onLogin={loadMe} />;
    }
    return (
        <>
            <nav>
                <span>{me.name}님, 안녕하세요.</span>
                <button onClick={logout}>로그아웃</button>
            </nav>
            <ReservePage />
        </>
    );
}
