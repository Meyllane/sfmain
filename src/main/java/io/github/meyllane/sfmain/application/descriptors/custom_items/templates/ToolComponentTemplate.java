package io.github.meyllane.sfmain.application.descriptors.custom_items.templates;

import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.github.meyllane.sfmain.application.descriptors.custom_items.InstanceContext;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.ToolComponentInstance;
import io.github.meyllane.sfmain.application.registries.GlobalRegistry;
import io.github.meyllane.sfmain.errors.ErrorMessage;
import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.inventory.ItemStack;

import javax.xml.crypto.Data;
import java.util.Map;

public final class ToolComponentTemplate implements ItemComponentTemplate<ToolComponentInstance> {
    private final Integer baseDurability;
    private final Integer durabilityPerQuality;
    private final MasterySpecialization masterySpecialization;

    public ToolComponentTemplate(Map<?, ?> config, GlobalRegistry globalRegistry) {
        if (!(config.get("baseDurability") instanceof Integer bDurability) || bDurability <= 0)
            throw new IllegalArgumentException(ErrorMessage.get("tool_comp_template.invalid_base_durability"));

        if (!(config.get("durabilityPerQuality") instanceof Integer bQuality) || bQuality < 0)
            throw new IllegalArgumentException(ErrorMessage.get("tool_comp_template.invalid_durability_per_quality"));

        if (!(config.get("masterySpecialization") instanceof Integer mSpeId))
            throw new IllegalArgumentException(ErrorMessage.get("tool_comp_template.invalid_mastery_spe_id"));

        MasterySpecialization spe = globalRegistry.get(MasterySpecialization.class).get(mSpeId);
        if (spe == null)
            throw new IllegalArgumentException(ErrorMessage.get("tool_comp_template.unknown_mastery_spe_id"));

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
        return new ToolComponentInstance(
                itemStack.getData(DataComponentTypes.MAX_DAMAGE),
                this.masterySpecialization
        );
    }
}
