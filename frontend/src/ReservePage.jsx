import { useEffect, useState } from "react";
import { api, statusNames } from "./api.js";
import SlotPicker from "./SlotPicker.jsx";

// 내일 날짜를 2026-12-21 같은 모양으로 만든다
function getTomorrow() {
    const day = new Date();
    day.setDate(day.getDate() + 1);
    const month = String(day.getMonth() + 1).padStart(2, "0");
    const date = String(day.getDate()).padStart(2, "0");
    return `${day.getFullYear()}-${month}-${date}`;
}

export default function ReservePage() {
    const [vets, setVets] = useState([]);
    const [pets, setPets] = useState([]);
    const [slots, setSlots] = useState([]);
    const [reservations, setReservations] = useState([]);

    const [vetId, setVetId] = useState("");
    const [petId, setPetId] = useState("");
    const [date, setDate] = useState(getTomorrow());
    const [time, setTime] = useState(null);
    const [message, setMessage] = useState("");

    // 처음 한 번: 수의사, 반려동물, 내 예약 불러오기
    useEffect(() => {
        async function loadFirst() {
            try {
                const vetList = await api("GET", "/api/vets");
                const petList = await api("GET", "/api/pets");
                setVets(vetList);
                setPets(petList);
                setVetId(vetList[0]?.id ?? "");
                setPetId(petList[0]?.id ?? "");
                setReservations(await api("GET", "/api/reservations/me"));
            } catch (error) {
                setMessage(error.message);
            }
        }
        loadFirst();
    }, []);

    // 수의사나 날짜가 바뀔 때마다: 시간표 다시 불러오기
    useEffect(() => {
        if (!vetId || !date) {
            return;
        }
        let ignore = false; // 늦게 도착한 예전 답은 버린다
        setTime(null);
        api("GET", `/api/vets/${vetId}/slots?date=${date}`)
            .then((result) => {
                if (!ignore) setSlots(result);
            })
            .catch((error) => {
                if (!ignore) setMessage(error.message);
            });
        return () => {
            ignore = true;
        };
    }, [vetId, date]);

    async function handleSubmit(event) {
        event.preventDefault();
        if (time === null) {
            setMessage("시간을 골라주세요.");
            return;
        }
        try {
            await api("POST", "/api/reservations",
                { vetId, petId, startTime: `${date}T${time}`, symptom: "" });
            setMessage("예약했습니다.");
        } catch (error) {
            setMessage(error.message);
        }
        setTime(null);
        setSlots(await api("GET", `/api/vets/${vetId}/slots?date=${date}`));
        setReservations(await api("GET", "/api/reservations/me"));
    }

    return (
        <>
            <h1>예약하기</h1>
            <form onSubmit={handleSubmit}>
                <label>수의사
                    <select value={vetId} onChange={(event) => setVetId(event.target.value)}>
                        {vets.map((vet) => (
                            <option key={vet.id} value={vet.id}>{vet.name}</option>
                        ))}
                    </select>
                </label>
                <label>반려동물
                    <select value={petId} required
                            onChange={(event) => setPetId(event.target.value)}>
                        {pets.map((pet) => (
                            <option key={pet.id} value={pet.id}>{pet.name}</option>
                        ))}
                    </select>
                </label>
                <label>날짜
                    <input type="date" value={date} required
                           onChange={(event) => setDate(event.target.value)} />
                </label>
                <SlotPicker slots={slots} selectedTime={time} onSelect={setTime} />
                <button type="submit">예약하기</button>
            </form>
            <p className="message" role="status">{message}</p>

            <h2>내 예약</h2>
            <ul>
                {reservations.map((item) => (
                    <li key={item.id}>
                        {item.startTime.replace("T", " ").slice(0, 16)} · {item.vetName} 선생님
                        · {item.petName} · {statusNames[item.status]}
                    </li>
                ))}
            </ul>
        </>
    );
}
