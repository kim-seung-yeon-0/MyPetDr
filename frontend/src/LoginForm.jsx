import { useState } from "react";
import { login } from "./api.js";

export default function LoginForm({ onLogin }) {
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [message, setMessage] = useState("");

    async function handleSubmit(event) {
        event.preventDefault();
        try {
            await login(email, password);
            await onLogin();
        } catch (error) {
            setMessage(error.message);
        }
    }

    return (
        <form onSubmit={handleSubmit}>
            <h1>로그인</h1>
            <label>이메일
                <input type="email" value={email} required
                       onChange={(event) => setEmail(event.target.value)} />
            </label>
            <label>비밀번호
                <input type="password" value={password} required
                       onChange={(event) => setPassword(event.target.value)} />
            </label>
            <button type="submit">로그인</button>
            <p className="message" role="status">{message}</p>
        </form>
    );
}
