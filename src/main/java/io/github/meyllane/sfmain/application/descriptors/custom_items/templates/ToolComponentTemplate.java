package io.github.meyllane.sfmain.application.descriptors.custom_items.templates;

import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.custom_items.InstanceContext;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.ToolComponentInstance;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public final class ToolComponentTemplate implements ItemComponentTemplate<ToolComponentInstance> {
    private final Integer baseDurability;
    private final Integer durabilityPerQuality;
    private final MasterySpecialization masterySpecialization;

    public ToolComponentTemplate(Map<?, ?> config, GlobalRegistry globalRegistry) {
        if (!(config.get("baseDurability") instanceof Integer bDurability))
            throw new IllegalArgumentException("Parameter baseDurability is missing or of wrong type (expects Integer)");

        if (!(config.get("durabilityPerQuality") instanceof Integer bQuality))
            throw new IllegalArgumentException("Parameter durabilityPerQuality is missing or of wrong type (expects Integer)");

        if (!(config.get("masterySpecialization") instanceof Integer mSpeId))
            throw new IllegalArgumentException("Parameter masterySpecialization is missing or of wrong type (expects Integer)");

        MasterySpecialization spe = globalRegistry.get(MasterySpecialization.class).get(mSpeId);
        if (spe == null)
            throw new IllegalArgumentException("Unknown masterySpecialization");

        this.baseDurability = bDurability;
        this.durabilityPerQuality = bQuality;
        this.masterySpecialization = spe;
    }

    public Integer getBaseDurability() {
        return baseDurability;
    }

    public Integer getDurabilityPerQuality() {
        return durabilityPerQuality;
    }

    public MasterySpecialization getMasterySpecialization() {
        return masterySpecialization;
    }

    @Override
    public ToolComponentInstance createDefault(InstanceContext context) {
        return new ToolComponentInstance(
                baseDurability + durabilityPerQuality * context.quality().value(),
                this.masterySpecialization
        );
    }

    @Override
    public ToolComponentInstance read(ItemStack itemStack) {
        return null;
    }
}
