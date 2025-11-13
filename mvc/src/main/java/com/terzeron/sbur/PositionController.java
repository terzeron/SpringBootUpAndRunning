package com.terzeron.sbur;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Controller
public class PositionController {
    @NonNull
    private final AircraftRepository repository;
    @NonNull
    private final RestTemplate restTemplate;

    @GetMapping("/aircraft")
    public String getCurrentAircraftPositions(Model model) {
        repository.deleteAll();

        Aircraft[] aircraft = restTemplate.getForObject("http://localhost:7634/aircraft", Aircraft[].class);
        if (aircraft != null) {
            List<Aircraft> validAircraft = new ArrayList<>();
            for (Aircraft plane : aircraft) {
                if (!plane.getReg().isEmpty()) {
                    plane.setId(null);  // 외부 API의 id를 무시하고 새로 생성
                    validAircraft.add(plane);
                }
            }
            repository.saveAll(validAircraft);
        }

        model.addAttribute("currentPositions", repository.findAll());
        return "positions";
    }
}
