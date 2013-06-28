package net.minecraft.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class BoatItem extends Item {
    public BoatItem(int var1) {
        super(var1);
        this.maxCount = 1;
        this.setItemGroup(ItemGroup.TRANSPORTATION);
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        float var4 = 1.0F;
        float var5 = var3.prevPitch + (var3.pitch - var3.prevPitch) * var4;
        float var6 = var3.prevYaw + (var3.yaw - var3.prevYaw) * var4;
        double var7 = var3.prevX + (var3.x - var3.prevX) * var4;
        double var9 = var3.prevY + (var3.y - var3.prevY) * var4 + 1.62 - var3.heightOffset;
        double var11 = var3.prevZ + (var3.z - var3.prevZ) * var4;
        Vec3d var13 = var2.getVectorPool().getOrCreate(var7, var9, var11);
        float var14 = MathHelper.cos(-var6 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var15 = MathHelper.sin(-var6 * (float) (Math.PI / 180.0) - (float) Math.PI);
        float var16 = -MathHelper.cos(-var5 * (float) (Math.PI / 180.0));
        float var17 = MathHelper.sin(-var5 * (float) (Math.PI / 180.0));
        float var18 = var15 * var16;
        float var19 = var17;
        float var20 = var14 * var16;
        double var21 = 5.0;
        Vec3d var23 = var13.offset(var18 * var21, var19 * var21, var20 * var21);
        BlockHitResult var24 = var2.rayTrace(var13, var23, true);
        if (var24 == null) {
            return var1;
        }

        Vec3d var25 = var3.method_6146(var4);
        boolean var26 = false;
        float var27 = 1.0F;
        List var28 = var2.getEntitiesIn(var3, var3.boundingBox.stretch(var25.x * var21, var25.y * var21, var25.z * var21).expand(var27, var27, var27));

        for (int var29 = 0; var29 < var28.size(); var29++) {
            Entity var30 = (Entity)var28.get(var29);
            if (var30.collides()) {
                float var31 = var30.getTargetingMargin();
                Box var32 = var30.boundingBox.expand(var31, var31, var31);
                if (var32.contains(var13)) {
                    var26 = true;
                }
            }
        }

        if (var26) {
            return var1;
        }

        if (var24.hitResult == HitResultType.TILE) {
            int var33 = var24.x;
            int var34 = var24.y;
            int var35 = var24.z;
            if (var2.getBlock(var33, var34, var35) == Block.SNOW_LAYER.id) {
                var34--;
            }

            BoatEntity var36 = new BoatEntity(var2, var33 + 0.5F, var34 + 1.0F, var35 + 0.5F);
            var36.yaw = ((MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 3) - 1) * 90;
            if (!var2.doesBoxCollide(var36, var36.boundingBox.expand(-0.1, -0.1, -0.1)).isEmpty()) {
                return var1;
            }

            if (!var2.isClient) {
                var2.spawnEntity(var36);
            }

            if (!var3.abilities.creativeMode) {
                var1.count--;
            }
        }

        return var1;
    }
}

