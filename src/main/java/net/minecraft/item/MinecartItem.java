package net.minecraft.item;

import net.minecraft.class_2638;
import net.minecraft.class_4593;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.block.enums.RailShape;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class MinecartItem extends Item {
    private static final DispenserBehavior MINECART_BEHAVIOR = new class_4593();
    private final class_2638 field_9147;

    public MinecartItem(class_2638 var1) {
        this.maxCount = 1;
        this.field_9147 = var1;
        this.setItemGroup(ItemGroup.TRANSPORTATION);
        DispenserBlock.SPECIAL_ITEMS.put(this, MINECART_BEHAVIOR);
    }

    @Override
    public boolean use(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        BlockState var9 = var3.getBlockState(var4);
        if (AbstractRailBlock.isRail(var9)) {
            if (!var3.isClient) {
                RailShape var10 = var9.getBlock() instanceof AbstractRailBlock
                    ? (RailShape)var9.get(((AbstractRailBlock)var9.getBlock()).getShapeProperty())
                    : RailShape.NORTH_SOUTH;
                double var11 = 0.0;
                if (var10.isAscending()) {
                    var11 = 0.5;
                }

                AbstractMinecartEntity var13 = AbstractMinecartEntity.method_11164(
                    var3, var4.getX() + 0.5, var4.getY() + 0.0625 + var11, var4.getZ() + 0.5, this.field_9147
                );
                if (var1.hasCustomName()) {
                    var13.setCustomName(var1.getCustomName());
                }

                var3.spawnEntity(var13);
            }

            var1.count--;
            return true;
        } else {
            return false;
        }
    }
}

