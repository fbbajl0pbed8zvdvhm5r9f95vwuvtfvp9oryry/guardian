package net.minecraft.item;

import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.entity.vehicle.MinecartEntity__Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class MinecartItem extends Item {
    private static final DispenseBehavior DISPENSE_BEHAVIOR = new MinecartItem__78919150();
    private final MinecartEntity__Type type;

    public MinecartItem(MinecartEntity__Type var1) {
        this.maxStackSize = 1;
        this.type = var1;
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
        DispenserBlock.BEHAVIORS.put(this, DISPENSE_BEHAVIOR);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (AbstractRailBlock.isRail(var3.getBlockState(var4))) {
            if (!var3.isClient) {
                int var9 = var3.getBlockMetadata(var4) & 7;
                float var10 = 0.0F;
                if (var9 >= 2 && var9 <= 5) {
                    var10 = 0.5F;
                }

                MinecartEntity var11 = MinecartEntity.create(var3, var4.getX() + 0.5F, var4.getY() + 0.0625F + var10, var4.getZ() + 0.5F, this.type);
                if (var1.hasCustomHoverName()) {
                    var11.setCustomName(var1.getHoverName());
                }

                var3.addEntity(var11);
            }

            var1.size--;
            return true;
        } else {
            return false;
        }
    }
}

