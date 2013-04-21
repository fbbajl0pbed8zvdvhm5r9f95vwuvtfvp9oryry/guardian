package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.world.World;

public class CarrotOnAStickItem extends Item {
    public CarrotOnAStickItem(int var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
        this.setMaxStackSize(1);
        this.setMaxDamage(25);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRotate() {
        return true;
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        if (var3.isRiding() && var3.vehicle instanceof PigEntity) {
            PigEntity var4 = (PigEntity)var3.vehicle;
            if (var4.getPlayerControlGoal().canStartMoving() && var1.getMaxDamage() - var1.getMetadata() >= 7) {
                var4.getPlayerControlGoal().startMoving();
                var1.takeDamageAndBreak(7, var3);
                if (var1.size == 0) {
                    ItemStack var5 = new ItemStack(Item.FISHING_ROD);
                    var5.setNbt(var1.nbt);
                    return var5;
                }
            }
        }

        return var1;
    }
}

