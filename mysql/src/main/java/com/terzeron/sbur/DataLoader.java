package com.terzeron.sbur;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {
    private final AircraftRepository repository;

    @Override
    public void run(String... args) throws Exception {
        // 기존 데이터 삭제 (선택사항)
        repository.deleteAll();

        // 초기 데이터 로딩
        repository.save(new Aircraft(
                null,  // id는 null로 설정 (auto-generated)
                "AAL608", "1451", "N754UW", "AA608", "IND-PHX", "A319", "A3",
                36000, 255, 423,
                0, 36000,
                39.150284, -90.684795, 1012.8,
                26.575562, 295.501994,
                true, false,
                Instant.parse("2020-11-27T21:29:35Z"),
                Instant.parse("2020-11-27T21:29:34Z"),
                Instant.parse("2020-11-27T21:29:27Z")
        ));

        // 추가 데이터가 있다면 여기에 추가

        System.out.println("Data loaded: " + repository.count() + " aircraft(s)");
    }
}