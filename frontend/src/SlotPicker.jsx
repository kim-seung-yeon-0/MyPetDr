// 시간 버튼들. 무엇을 골랐는지는 부모가 기억한다
export default function SlotPicker({ slots, selectedTime, onSelect }) {
    return (
        <div className="slots">
            {slots.map((slot) => (
                <button key={slot.time}
                        type="button"
                        disabled={!slot.available}
                        className={slot.time === selectedTime ? "selected" : ""}
                        onClick={() => onSelect(slot.time)}>
                    {slot.time.slice(0, 5)}
                </button>
            ))}
        </div>
    );
}
