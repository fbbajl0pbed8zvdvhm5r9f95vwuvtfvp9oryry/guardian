package net.minecraft.item;

import java.util.List;
import java.util.Random;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Rotation;
import net.minecraft.world.World;

public class ArmorStandItem extends Item {
    public ArmorStandItem() {
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        if (var5 == Direction.DOWN) {
            return false;
        }

        boolean var9 = var3.getBlockState(var4).getBlock().canBeReplaced(var3, var4);
        BlockPos var10 = var9 ? var4 : var4.offset(var5);
        if (!var2.canUseItemOn(var10, var5, var1)) {
            return false;
        }

        BlockPos var11 = var10.up();
        boolean var12 = !var3.isAir(var10) && !var3.getBlockState(var10).getBlock().canBeReplaced(var3, var10);
        var12 |= !var3.isAir(var11) && !var3.getBlockState(var11).getBlock().canBeReplaced(var3, var11);
        if (var12) {
            return false;
        }

        double var13 = var10.getX();
        double var15 = var10.getY();
        double var17 = var10.getZ();
        List var19 = var3.getEntities(null, Box.of(var13, var15, var17, var13 + 1.0, var15 + 2.0, var17 + 1.0));
        if (var19.size() > 0) {
            return false;
        }

        if (!var3.isClient) {
            var3.removeBlock(var10);
            var3.removeBlock(var11);
            ArmorStandEntity var20 = new ArmorStandEntity(var3, var13 + 0.5, var15, var17 + 0.5);
            float var21 = MathHelper.floor((MathHelper.wrapDegrees(var2.yaw - 180.0F) + 22.5F) / 45.0F) * 45.0F;
            var20.setPositionAndAngles(var13 + 0.5, var15, var17 + 0.5, var21, 0.0F);
            this.pickRotation(var20, var3.random);
            NbtCompound var22 = var1.getNbt();
            if (var22 != null && var22.contains("EntityTag", 10)) {
                NbtCompound var23 = new NbtCompound();
                var20.writeNbtIfNotMount(var23);
                var23.merge(var22.getCompound("EntityTag"));
                var20.readNbt(var23);
            }

            var3.addEntity(var20);
        }

        var1.size--;
        return true;
    }

    private void pickRotation(ArmorStandEntity var1, Random var2) {
        Rotation var3 = var1.getHeadRotation();
        float var5 = var2.nextFloat() * 5.0F;
        float var6 = var2.nextFloat() * 20.0F - 10.0F;
        Rotation var4 = new Rotation(var3.getPitch() + var5, var3.getYaw() + var6, var3.getRoll());
        var1.setHeadRotation(var4);
        var3 = var1.getBodyRotation();
        var5 = var2.nextFloat() * 10.0F - 5.0F;
        var4 = new Rotation(var3.getPitch(), var3.getYaw() + var5, var3.getRoll());
        var1.setBodyRotation(var4);
    }
}

