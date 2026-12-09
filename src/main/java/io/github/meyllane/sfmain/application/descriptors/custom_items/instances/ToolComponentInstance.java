package io.github.meyllane.sfmain.application.descriptors.custom_items.instances;

import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.inventory.ItemStack;

public final class ToolComponentInstance implements ItemComponentInstance {
    private final Integer maxDurability;
    private final MasterySpecialization masterySpecialization;

    public ToolComponentInstance(Integer maxDurability, MasterySpecialization masterySpecialization) {
        this.maxDurability = maxDurability;
        this.masterySpecialization = masterySpecialization;
    }

    public MasterySpecialization getMasterySpecialization() {
        return masterySpecialization;
    }

    public Integer getMaxDurability() {
        return maxDurability;
    }

    @Override
    public void write(ItemStack itemStack) {
        itemStack.setData(DataComponentTypes.MAX_DAMAGE, this.maxDurability);
    }
}
