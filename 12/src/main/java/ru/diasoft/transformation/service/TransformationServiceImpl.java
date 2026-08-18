package ru.diasoft.transformation.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.diasoft.transformation.domain.Butterfly;
import ru.diasoft.transformation.domain.Caterpillar;
import ru.diasoft.transformation.gateway.TransformationGateway;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class TransformationServiceImpl implements TransformationService {

    private static final Logger log = LoggerFactory.getLogger(TransformationServiceImpl.class);

    private final TransformationGateway transformationGateway;

    public TransformationServiceImpl(TransformationGateway transformationGateway) {
        this.transformationGateway = transformationGateway;
    }

    @Override
    public Butterfly transformCaterpillar(Caterpillar caterpillar) {
        if (caterpillar == null) {
            throw new IllegalArgumentException("Caterpillar cannot be null");
        }

        log.info("Starting synchronous transformation for: {}", caterpillar.getName());
        Butterfly butterfly = transformationGateway.transformCaterpillar(caterpillar);
        log.info("Transformation completed for: {}", butterfly.getName());

        return butterfly;
    }

    @Override
    public List<Butterfly> transformMultipleCaterpillars(List<Caterpillar> caterpillars) {
        if (caterpillars == null || caterpillars.isEmpty()) {
            throw new IllegalArgumentException("Caterpillars list cannot be null or empty");
        }

        log.info("Starting batch transformation for {} caterpillars", caterpillars.size());

        List<CompletableFuture<Butterfly>> futures = new ArrayList<>();
        for (Caterpillar caterpillar : caterpillars) {
            if (caterpillar != null) {
                futures.add(transformationGateway.transformCaterpillarAsync(caterpillar));
            }
        }

        List<Butterfly> butterflies = new ArrayList<>();
        for (int i = 0; i < futures.size(); i++) {
            CompletableFuture<Butterfly> future = futures.get(i);
            try {
                Butterfly butterfly = future.get(30, TimeUnit.SECONDS);
                butterflies.add(butterfly);
                log.debug("Transformed {}/{}: {}", i + 1, futures.size(), butterfly.getName());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("Transformation interrupted for caterpillar {}", i + 1);
            } catch (ExecutionException e) {
                log.error("Transformation failed for caterpillar {}: {}", i + 1, e.getMessage());
            } catch (TimeoutException e) {
                log.error("Transformation timeout for caterpillar {}", i + 1);
            }
        }

        log.info("Batch transformation completed: {}/{} successful", butterflies.size(), caterpillars.size());

        return butterflies;
    }
}
