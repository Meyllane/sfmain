package io.github.meyllane.sfmain.application.descriptors.custom_items;

import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;

public record ToolComponentTemplate(
    Integer maxDurability,
    MasterySpecialization masterySpecialization
) implements ItemComponentTemplate { }
