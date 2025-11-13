package com.terzeron.sbur;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PositionController.class)
class PositionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AircraftRepository repository;

    @MockitoBean
    private RestTemplate restTemplate;

    private Aircraft testAircraft;

    @BeforeEach
    void setUp() {
        // 테스트 데이터 초기화
        testAircraft = new Aircraft(1L, "SAL001", "sqwk", "N12345", "SAL001",
                "STL-SFO", "LJ", "ct",
                30000, 280, 440, 0, 0,
                39.2979849, -94.71921, 0D, 0D, 0D,
                true, false,
                Instant.now(), Instant.now(), Instant.now());

        // Mock 동작 설정
        Aircraft[] aircraftArray = new Aircraft[]{testAircraft};
        when(restTemplate.getForObject("http://localhost:7634/aircraft", Aircraft[].class))
                .thenReturn(aircraftArray);
        when(repository.findAll()).thenReturn(List.of(testAircraft));
    }

    @AfterEach
    void tearDown() {
        // Mock 호출 기록 초기화 (다음 테스트를 위해)
        clearInvocations(repository, restTemplate);
    }

    @Test
    void getCurrentAircraftPositions() throws Exception {
        // Given: setUp()에서 이미 준비됨

        // When & Then: /aircraft 호출 시 정상 응답 및 뷰 이름 확인
        mockMvc.perform(get("/aircraft"))
                .andExpect(status().isOk())
                .andExpect(view().name("positions"))
                .andExpect(model().attributeExists("currentPositions"));

        // Verify: 모든 메서드가 예상대로 호출되었는지 확인
        verify(restTemplate).getForObject("http://localhost:7634/aircraft", Aircraft[].class);
        verify(repository).deleteAll();
        verify(repository).saveAll(anyList());
        verify(repository).findAll();
    }
}