package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public class CarrotOnAStickItem extends Item {
    public CarrotOnAStickItem() {
        this.setItemGroup(ItemGroup.TRANSPORTATION);
        this.setMaxCount(1);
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
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        if (var3.hasVehicle() && var3.vehicle instanceof PigEntity) {
            PigEntity var4 = (PigEntity)var3.vehicle;
            if (var4.getPlayerControlGoal().method_4495() && var1.getMaxDamage() - var1.getData() >= 7) {
                var4.getPlayerControlGoal().method_4494();
                var1.damage(7, var3);
                if (var1.count == 0) {
                    ItemStack var5 = new ItemStack(Items.FISHING_ROD);
                    var5.setNbt(var1.getNbt());
                    return var5;
                }
            }
        }

        var3.incrementStat(Stats.USED[Item.getRawId(this)]);
        return var1;
    }
}

