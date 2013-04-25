package net.minecraft.item;

import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.world.World;

public class MinecartItem extends Item {
    private static final DispenseBehavior DISPENSE_BEHAVIOR = new MinecartItem__78919150();
    public int type;

    public MinecartItem(int var1, int var2) {
        super(var1);
        this.maxStackSize = 1;
        this.type = var2;
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
        DispenserBlock.BEHAVIORS.put(this, DISPENSE_BEHAVIOR);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        int var11 = var3.getBlock(var4, var5, var6);
        if (AbstractRailBlock.isRail(var11)) {
            if (!var3.isMultiplayer) {
                MinecartEntity var12 = MinecartEntity.create(var3, var4 + 0.5F, var5 + 0.5F, var6 + 0.5F, this.type);
                if (var1.hasCustomHoverName()) {
                    var12.setCustomName(var1.getHoverName());
                }

                var3.addEntity(var12);
            }

            var1.size--;
            return true;
        } else {
            return false;
        }
    }
}

