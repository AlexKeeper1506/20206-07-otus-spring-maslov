package ru.diasoft.transformation.service;

import ru.diasoft.transformation.domain.Butterfly;
import ru.diasoft.transformation.domain.Caterpillar;

import java.util.List;

public interface TransformationService {

    /**
     * Трансформирует одну гусеницу в бабочку
     *
     * @param caterpillar гусеница для трансформации
     * @return бабочка после трансформации
     */
    Butterfly transformCaterpillar(Caterpillar caterpillar);

    /**
     * Трансформирует список гусениц в список бабочек
     *
     * @param caterpillars список гусениц для трансформации
     * @return список бабочек после трансформации
     */
    List<Butterfly> transformMultipleCaterpillars(List<Caterpillar> caterpillars);
}
