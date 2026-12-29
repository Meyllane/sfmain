package io.github.meyllane.sfmain.application.descriptors;

import io.github.meyllane.sfmain.application.descriptors.custom_items.templates.CustomItemTemplate;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.github.meyllane.sfmain.errors.SFException;
import net.kyori.adventure.text.event.ClickEvent;

import java.util.*;

public class Recipe {
    private Integer id;
    private final List<CustomItemTemplate> inputs;
    private final CustomItemTemplate output;
    private Mastery mastery;
    private MasterySpecialization masterySpecialization;
    private boolean requireTool;

    public static Recipe fromMap(Map<?, ?> config, GlobalRegistry globalRegistry) {
        int id = (Integer) Objects.requireNonNull(config.get("ID"), ErrorMessage.get("recipe.null_id"));

       List<?> inputsIds = (List<?>) config.get("inputs");
       if (inputsIds == null)
           throw new SFException(ErrorMessage.get("recipe.null_inputs"));

       if (inputsIds.isEmpty())
           throw new SFException(ErrorMessage.get("recipe.empty_inputs"));
       List<CustomItemTemplate> inputs = new ArrayList<>();
       inputsIds.forEach(cid -> {
           CustomItemTemplate template = globalRegistry.get(CustomItemTemplate.class).get((Integer) cid);
           if (template == null) throw new SFException(String.format(
                   ErrorMessage.get("recipe.unknown_custom_item_template_inputs"),
                   id
           ));
           inputs.add(template);
       });

       inputs.sort(Comparator.comparingInt(CustomItemTemplate::getId));

       CustomItemTemplate output =  globalRegistry.get(CustomItemTemplate.class).get(
               (Integer) Objects.requireNonNull(config.get("output"), ErrorMessage.get("recipe.null_output"))
       );

       if (output == null)
           throw new SFException(ErrorMessage.get("recipe.unknown_custom_item_template_output"));

       Mastery mastery = globalRegistry.get(Mastery.class).get((Integer) Objects.requireNonNull(config.get("mastery"), ErrorMessage.get("recipe.null_mastery")));

       MasterySpecialization masterySpecialization = globalRegistry.get(MasterySpecialization.class).get((Integer) Objects.requireNonNull(config.get("specialization"), ErrorMessage.get("recipe.null_mastery_specialization")));

       boolean requireTool = (Boolean) Objects.requireNonNull(config.get("require_tool"), ErrorMessage.get("recipe.null_require_tool"));

       return new Recipe(
               inputs,
               output,
               mastery,
               masterySpecialization,
               requireTool
       );
    }

    public Recipe(List<CustomItemTemplate> inputs, CustomItemTemplate output, Mastery mastery, MasterySpecialization masterySpecialization, boolean requireTool) {
        this.inputs = inputs;
        this.output = output;
        this.mastery = mastery;
        this.masterySpecialization = masterySpecialization;
        this.requireTool = requireTool;
    }

    public Integer getId() {
        return id;
    }

    public List<CustomItemTemplate> getInputs() {
        return inputs;
    }

    public CustomItemTemplate getOutput() {
        return output;
    }

    public Mastery getMastery() {
        return mastery;
    }

    public MasterySpecialization getMasterySpecialization() {
        return masterySpecialization;
    }

    public boolean requiresTool() {
        return requireTool;
    }

    public void setMastery(Mastery mastery) {
        this.mastery = mastery;
    }

    public void setMasterySpecialization(MasterySpecialization masterySpecialization) {
        this.masterySpecialization = masterySpecialization;
    }

    public void setRequireTool(boolean requireTool) {
        this.requireTool = requireTool;
    }
}
