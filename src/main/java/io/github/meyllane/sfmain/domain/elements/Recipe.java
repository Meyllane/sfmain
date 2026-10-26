package io.github.meyllane.sfmain.domain.elements;

import java.util.List;

public class Recipe {
    private final int ID;
    private final List<CustomItemBase> inputs;
    private final CustomItemBase output;
    private final boolean requireTool;
    private final MasteryElement masteryElement;
    private final MasterySpeElement masterySpeElement;

    public Recipe(int ID, List<CustomItemBase> inputs, CustomItemBase output, boolean requireTool,
                  MasteryElement masteryElement, MasterySpeElement masterySpeElement
    ) {
        this.ID = ID;
        this.inputs = inputs;
        this.output = output;
        this.requireTool = requireTool;
        this.masteryElement = masteryElement;
        this.masterySpeElement = masterySpeElement;
    }
}
