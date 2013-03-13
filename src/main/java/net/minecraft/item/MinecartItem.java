package net.minecraft.item;

import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.block.dispenser.MinecartDispenserBehavior;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class MinecartItem extends Item {
    private static final DispenserBehavior MINECART_BEHAVIOR = new MinecartDispenserBehavior();
    public int field_4381;

    public MinecartItem(int var1, int var2) {
        super(var1);
        this.maxCount = 1;
        this.field_4381 = var2;
        this.setItemGroup(ItemGroup.TRANSPORTATION);
        DispenserBlock.BEHAVIOR_REGISTRY.put(this, MINECART_BEHAVIOR);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        int var11 = var3.getBlock(var4, var5, var6);
        if (AbstractRailBlock.method_4739(var11)) {
            if (!var3.isClient) {
                AbstractMinecartEntity var12 = AbstractMinecartEntity.method_5410(var3, var4 + 0.5F, var5 + 0.5F, var6 + 0.5F, this.field_4381);
                if (var1.hasCustomName()) {
                    var12.method_5411(var1.getCustomName());
                }

                var3.spawnEntity(var12);
            }

            var1.count--;
            return true;
        } else {
            return false;
        }
    }
}

