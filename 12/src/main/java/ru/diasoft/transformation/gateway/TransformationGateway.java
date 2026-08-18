package ru.diasoft.transformation.gateway;

import ru.diasoft.transformation.domain.Butterfly;
import ru.diasoft.transformation.domain.Caterpillar;
import org.springframework.integration.annotation.Gateway;
import org.springframework.integration.annotation.MessagingGateway;

import java.util.concurrent.CompletableFuture;

@MessagingGateway
public interface TransformationGateway {

    @Gateway(requestChannel = "caterpillarInputChannel", replyChannel = "butterflyOutputChannel")
    Butterfly transformCaterpillar(Caterpillar caterpillar);

    @Gateway(requestChannel = "caterpillarInputChannel")
    CompletableFuture<Butterfly> transformCaterpillarAsync(Caterpillar caterpillar);
}
