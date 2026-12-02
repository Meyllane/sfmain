package io.github.meyllane.sfmain.application.descriptors.custom_items.templates;

import io.github.meyllane.sfmain.application.descriptors.custom_items.InstanceContext;
import io.github.meyllane.sfmain.application.descriptors.custom_items.instances.ItemComponentInstance;
import org.bukkit.inventory.ItemStack;

public interface ItemComponentTemplate<I extends ItemComponentInstance> {
    public I createDefault(InstanceContext context);

    public I read(ItemStack itemStack);
}
