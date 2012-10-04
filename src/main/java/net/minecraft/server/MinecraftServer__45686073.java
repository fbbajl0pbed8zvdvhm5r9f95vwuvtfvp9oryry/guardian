package net.minecraft.server;

import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PotionItem;
import net.minecraft.world.IBlockSource;

public class MinecraftServer__45686073 implements DispenseBehavior {
    private final DispenseItemBehavior fallback;

    public MinecraftServer__45686073(MinecraftServer var1) {
        this.f_43016680 = var1;
        this.fallback = new DispenseItemBehavior();
    }

    @Override
    public ItemStack dispense(IBlockSource var1, ItemStack var2) {
        return PotionItem.isSplashPotion(var2.getMetadata())
            ? new MinecraftServer__45686073__24985645(this, var2).dispense(var1, var2)
            : this.fallback.dispense(var1, var2);
    }
}

