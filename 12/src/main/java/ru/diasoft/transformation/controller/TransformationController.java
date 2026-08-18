package ru.diasoft.transformation.controller;

import ru.diasoft.transformation.domain.Butterfly;
import ru.diasoft.transformation.domain.Caterpillar;
import ru.diasoft.transformation.service.TransformationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transformation")
public class TransformationController {

    private final TransformationService transformationService;

    public TransformationController(TransformationService transformationService) {
        this.transformationService = transformationService;
    }

    @PostMapping("/caterpillar")
    public Butterfly transformCaterpillar(@RequestBody Caterpillar caterpillar) {
        return transformationService.transformCaterpillar(caterpillar);
    }

    @PostMapping("/caterpillars")
    public List<Butterfly> transformMultipleCaterpillars(@RequestBody List<Caterpillar> caterpillars) {
        return transformationService.transformMultipleCaterpillars(caterpillars);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("Status", "Transformation service is running");
    }
}