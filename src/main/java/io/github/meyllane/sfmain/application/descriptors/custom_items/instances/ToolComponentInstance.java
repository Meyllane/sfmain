package io.github.meyllane.sfmain.application.descriptors.custom_items.instances;

import io.github.meyllane.sfmain.application.descriptors.MasterySpecialization;
import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.inventory.ItemStack;

public final class ToolComponentInstance implements ItemComponentInstance {
    private final Integer maxDurability;

    public ToolComponentInstance(Integer maxDurability) {
        this.maxDurability = maxDurability;
    }

    @Override
    public void save(ItemStack itemStack) {
        itemStack.setData(DataComponentTypes.MAX_DAMAGE, this.maxDurability);
    }
}
