package net.minecraft;

import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.world.IBlockSource;

final class Bootstrap__45686073 implements DispenseBehavior {
    private final DispenseItemBehavior fallback = new DispenseItemBehavior();

    @Override
    public ItemStack dispense(IBlockSource var1, ItemStack var2) {
        return PotionItem.isSplashPotion(var2.getMetadata())
            ? new Bootstrap__45686073__24985645(this, var2).dispense(var1, var2)
            : this.fallback.dispense(var1, var2);
    }
}

