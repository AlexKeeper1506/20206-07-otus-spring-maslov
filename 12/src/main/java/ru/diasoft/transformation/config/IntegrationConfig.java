package ru.diasoft.transformation.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.diasoft.transformation.domain.Butterfly;
import ru.diasoft.transformation.domain.Caterpillar;
import ru.diasoft.transformation.domain.Chrysalis;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.channel.PublishSubscribeChannel;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.messaging.MessageChannel;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

@Configuration
@EnableIntegration
public class IntegrationConfig {

    private static final Logger log = LoggerFactory.getLogger(IntegrationConfig.class);

    @Bean
    public MessageChannel caterpillarInputChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel chrysalisFormationChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel butterflyOutputChannel() {
        return new PublishSubscribeChannel();
    }

    @Bean
    public MessageChannel butterflyStatisticsChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageChannel errorChannel() {
        return new DirectChannel();
    }

    @Bean
    public IntegrationFlow caterpillarTransformationFlow() {
        return IntegrationFlow
                .from("caterpillarInputChannel")
                .filter(Caterpillar.class, caterpillar -> {
                    boolean isValid = caterpillar.isHealthy() &&
                            caterpillar.getWeight() > 0 &&
                            caterpillar.getAge() >= 0;
                    if (!isValid) {
                        log.debug("Invalid caterpillar: {}", caterpillar);
                    }
                    return isValid;
                })
                .wireTap(flow -> flow
                        .handle(message -> {
                            Caterpillar caterpillar = (Caterpillar) message.getPayload();
                            log.debug("Starting transformation for: {}", caterpillar.getName());
                        })
                )
                .enrichHeaders(headers -> headers
                        .header("transformationStartTime", System.currentTimeMillis())
                        .header("transformationType", "CATERPILLAR_TO_BUTTERFLY")
                )
                .transform(Caterpillar.class, this::transformToChrysalis)
                .wireTap(flow -> flow
                        .handle(message -> {
                            Chrysalis chrysalis = (Chrysalis) message.getPayload();
                            log.debug("Chrysalis formed: {}", chrysalis);
                        })
                )
                .publishSubscribeChannel(subs -> subs
                        .subscribe(flow -> flow
                                .handle(message -> {
                                    Chrysalis chrysalis = (Chrysalis) message.getPayload();
                                    log.debug("Waiting for metamorphosis to complete...");
                                    try {
                                        Thread.sleep(1000); // Симуляция времени метаморфозы
                                    } catch (InterruptedException e) {
                                        Thread.currentThread().interrupt();
                                    }
                                })
                        )
                        .subscribe(flow -> flow
                                .transform(Chrysalis.class, this::transformToButterfly)
                                .channel("butterflyOutputChannel")
                        )
                )
                .get();
    }

    @Bean
    public IntegrationFlow butterflyEnhancementFlow() {
        return IntegrationFlow
                .from("butterflyOutputChannel")
                .<Butterfly, Butterfly>transform(butterfly -> {
                    butterfly.setBeautyLevel(determineBeautyLevel(butterfly));
                    butterfly.setCanFly(true);
                    return butterfly;
                })
                // Используем wireTap для маршрутизации и продолжаем основной поток
                .wireTap(flow -> flow
                        .<Butterfly>handle((butterfly, headers) -> {
                            logButterflyCreation(butterfly);
                            return butterfly;
                        })
                )
                // Отправляем в канал статистики
                .channel("butterflyStatisticsChannel")
                .get();
    }

    @Bean
    public IntegrationFlow butterflyStatisticsFlow() {
        return IntegrationFlow
                .from("butterflyStatisticsChannel")
                .aggregate(aggregator -> aggregator
                        .correlationStrategy(message -> "butterfly-statistics")
                        .releaseStrategy(group -> group.size() >= 3)
                        .outputProcessor(group -> {
                            long count = group.getMessages().size();
                            log.info("Statistics: {} butterflies created in batch", count);
                            return group.getMessages().stream()
                                    .map(msg -> (Butterfly) msg.getPayload())
                                    .toList();
                        })
                )
                .handle(message -> {
                    @SuppressWarnings("unchecked")
                    var butterflies = (java.util.List<Butterfly>) message.getPayload();
                    log.info("Batch of {} butterflies processed successfully", butterflies.size());
                })
                .get();
    }

    private void logButterflyCreation(Butterfly butterfly) {
        switch (butterfly.getBeautyLevel()) {
            case "EXQUISITE" -> log.info("Exquisite butterfly created: {}", butterfly);
            case "BEAUTIFUL" -> log.info("Beautiful butterfly created: {}", butterfly);
            case "NORMAL" -> log.info("Normal butterfly created: {}", butterfly);
            default -> log.debug("Butterfly created: {}", butterfly);
        }
    }

    private Chrysalis transformToChrysalis(Caterpillar caterpillar) {
        log.debug("Transforming caterpillar to chrysalis...");

        return new Chrysalis(
                caterpillar.getId(),
                caterpillar.getName(),
                "Safe branch", // location
                caterpillar.getWeight() * 1.2, // chrysalis is slightly larger
                caterpillar.getColor()
        );
    }

    private Butterfly transformToButterfly(Chrysalis chrysalis) {
        log.debug("Transforming chrysalis to butterfly...");

        String species = determineSpecies(chrysalis.getName());
        Set<String> colors = generateWingColors(chrysalis.getOriginColor());
        double wingspan = chrysalis.getSize() * 5.0;

        return new Butterfly(
                chrysalis.getId(),
                chrysalis.getName(),
                species,
                colors,
                wingspan,
                "PENDING" // beauty level будет определен позже
        );
    }

    private String determineSpecies(String name) {
        if (name.toLowerCase().contains("monarch")) {
            return "Danaus plexippus";
        } else if (name.toLowerCase().contains("swallowtail")) {
            return "Papilio machaon";
        } else if (name.toLowerCase().contains("blue")) {
            return "Polyommatus icarus";
        } else {
            return "Vanessa cardui";
        }
    }

    private Set<String> generateWingColors(String baseColor) {
        Set<String> colors = new HashSet<>();
        colors.add(baseColor);

        String[] possibleColors = {"orange", "black", "white", "blue", "yellow", "red", "purple"};
        Random random = new Random();

        int additionalColors = random.nextInt(3) + 1;
        for (int i = 0; i < additionalColors; i++) {
            colors.add(possibleColors[random.nextInt(possibleColors.length)]);
        }

        return colors;
    }

    private String determineBeautyLevel(Butterfly butterfly) {
        if (butterfly.getWingspan() > 15.0 && butterfly.getColors().size() >= 4) {
            return "EXQUISITE";
        } else if (butterfly.getWingspan() > 10.0 && butterfly.getColors().size() >= 3) {
            return "BEAUTIFUL";
        } else {
            return "NORMAL";
        }
    }
}