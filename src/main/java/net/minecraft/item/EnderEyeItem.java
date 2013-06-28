package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.thrown.EyeOfEnderEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public class EnderEyeItem extends Item {
    public EnderEyeItem(int var1) {
        super(var1);
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        int var11 = var3.getBlock(var4, var5, var6);
        int var12 = var3.getBlockData(var4, var5, var6);
        if (!var2.method_4570(var4, var5, var6, var7, var1) || var11 != Block.END_PORTAL_FRAME.id || EndPortalFrameBlock.method_389(var12)) {
            return false;
        }

        if (var3.isClient) {
            return true;
        }

        var3.method_4718(var4, var5, var6, var12 + 4, 2);
        var3.method_4725(var4, var5, var6, Block.END_PORTAL_FRAME.id);
        var1.count--;

        for (int var13 = 0; var13 < 16; var13++) {
            double var14 = var4 + (5.0F + RANDOM.nextFloat() * 6.0F) / 16.0F;
            double var16 = var5 + 0.8125F;
            double var18 = var6 + (5.0F + RANDOM.nextFloat() * 6.0F) / 16.0F;
            double var20 = 0.0;
            double var22 = 0.0;
            double var24 = 0.0;
            var3.spawnParticle("smoke", var14, var16, var18, var20, var22, var24);
        }

        int var26 = var12 & 3;
        int var27 = 0;
        int var15 = 0;
        boolean var28 = false;
        boolean var17 = true;
        int var29 = Axis.ROTATE_CLOCKWISE[var26];

        for (int var19 = -2; var19 <= 2; var19++) {
            int var33 = var4 + Axis.OFFSET_X[var29] * var19;
            int var21 = var6 + Axis.OFFSET_Z[var29] * var19;
            int var44 = var3.getBlock(var33, var5, var21);
            if (var44 == Block.END_PORTAL_FRAME.id) {
                int var23 = var3.getBlockData(var33, var5, var21);
                if (!EndPortalFrameBlock.method_389(var23)) {
                    var17 = false;
                    break;
                }

                var15 = var19;
                if (!var28) {
                    var27 = var19;
                    var28 = true;
                }
            }
        }

        if (var17 && var15 == var27 + 2) {
            for (int var30 = var27; var30 <= var15; var30++) {
                int var34 = var4 + Axis.OFFSET_X[var29] * var30;
                int var38 = var6 + Axis.OFFSET_Z[var29] * var30;
                var34 += Axis.OFFSET_X[var26] * 4;
                var38 += Axis.OFFSET_Z[var26] * 4;
                int var45 = var3.getBlock(var34, var5, var38);
                int var50 = var3.getBlockData(var34, var5, var38);
                if (var45 != Block.END_PORTAL_FRAME.id || !EndPortalFrameBlock.method_389(var50)) {
                    var17 = false;
                    break;
                }
            }

            for (int var31 = var27 - 1; var31 <= var15 + 1; var31 += 4) {
                for (int var36 = 1; var36 <= 3; var36++) {
                    int var40 = var4 + Axis.OFFSET_X[var29] * var31;
                    int var46 = var6 + Axis.OFFSET_Z[var29] * var31;
                    var40 += Axis.OFFSET_X[var26] * var36;
                    var46 += Axis.OFFSET_Z[var26] * var36;
                    int var51 = var3.getBlock(var40, var5, var46);
                    int var52 = var3.getBlockData(var40, var5, var46);
                    if (var51 != Block.END_PORTAL_FRAME.id || !EndPortalFrameBlock.method_389(var52)) {
                        var17 = false;
                        break;
                    }
                }
            }

            if (var17) {
                for (int var32 = var27; var32 <= var15; var32++) {
                    for (int var37 = 1; var37 <= 3; var37++) {
                        int var42 = var4 + Axis.OFFSET_X[var29] * var32;
                        int var48 = var6 + Axis.OFFSET_Z[var29] * var32;
                        var42 += Axis.OFFSET_X[var26] * var37;
                        var48 += Axis.OFFSET_Z[var26] * var37;
                        var3.method_4721(var42, var5, var48, Block.END_PORTAL.id, 0, 2);
                    }
                }
            }
        }

        return true;
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        BlockHitResult var4 = this.onHit(var2, var3, false);
        if (var4 != null && var4.hitResult == HitResultType.TILE) {
            int var5 = var2.getBlock(var4.x, var4.y, var4.z);
            if (var5 == Block.END_PORTAL_FRAME.id) {
                return var1;
            }
        }

        if (!var2.isClient) {
            Vec3i var7 = var2.getFeatureLocation("Stronghold", (int)var3.x, (int)var3.y, (int)var3.z);
            if (var7 != null) {
                EyeOfEnderEntity var6 = new EyeOfEnderEntity(var2, var3.x, var3.y + 1.62 - var3.heightOffset, var3.z);
                var6.method_3228(var7.x, var7.y, var7.z);
                var2.spawnEntity(var6);
                var2.playSound((Entity)var3, "random.bow", 0.5F, 0.4F / (RANDOM.nextFloat() * 0.4F + 0.8F));
                var2.dispatchEvent(null, 1002, (int)var3.x, (int)var3.y, (int)var3.z, 0);
                if (!var3.abilities.creativeMode) {
                    var1.count--;
                }
            }
        }

        return var1;
    }
}

