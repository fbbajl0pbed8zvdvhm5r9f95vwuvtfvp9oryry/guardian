package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.DefaultedList;

public class CoalItem extends Item {
    public CoalItem() {
        this.setHasCustomData(true);
        this.setMaxDamage(0);
        this.setCreativeModeTab(CreativeModeTab.MATERIALS);
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        return itemStack.getMetadata() == 1 ? "item.charcoal" : "item.coal";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (this.isInCreativeModeTab(creativeModeTab)) {
            defaultedList.add(new ItemStack(this, 1, 0));
            defaultedList.add(new ItemStack(this, 1, 1));
        }
    }
}

