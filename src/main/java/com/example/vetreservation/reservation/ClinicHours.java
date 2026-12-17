package com.example.vetreservation.reservation;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

// 병원 진료 시간: 9시부터 18시까지 30분 간격
public class ClinicHours {

    private static final LocalTime OPEN = LocalTime.of(9, 0);
    private static final LocalTime CLOSE = LocalTime.of(18, 0);

    // 09:00, 09:30, ... 17:30
    public static List<LocalTime> getTimes() {
        List<LocalTime> times = new ArrayList<>();
        for (LocalTime time = OPEN; time.isBefore(CLOSE); time = time.plusMinutes(30)) {
            times.add(time);
        }
        return times;
    }
}
