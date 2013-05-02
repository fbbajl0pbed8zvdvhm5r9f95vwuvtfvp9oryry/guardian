package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.entity.EnderEyeEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Facings;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.World;

public class EnderEyeItem extends Item {
    public EnderEyeItem(int var1) {
        super(var1);
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        int var11 = var3.getBlock(var4, var5, var6);
        int var12 = var3.getBlockMetadata(var4, var5, var6);
        if (!var2.canUseItemOn(var4, var5, var6, var7, var1) || var11 != Block.END_PORTAL_FRAME.id || EndPortalFrameBlock.hasEye(var12)) {
            return false;
        }

        if (var3.isMultiplayer) {
            return true;
        }

        var3.setBlockMetadata(var4, var5, var6, var12 + 4, 2);
        var3.updateNeighborComparators(var4, var5, var6, Block.END_PORTAL_FRAME.id);
        var1.size--;

        for (int var13 = 0; var13 < 16; var13++) {
            double var14 = var4 + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
            double var16 = var5 + 0.8125F;
            double var18 = var6 + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
            double var20 = 0.0;
            double var22 = 0.0;
            double var24 = 0.0;
            var3.addParticle("smoke", var14, var16, var18, var20, var22, var24);
        }

        int var26 = var12 & 3;
        int var27 = 0;
        int var15 = 0;
        boolean var28 = false;
        boolean var17 = true;
        int var29 = Facings.CLOCKWISE[var26];

        for (int var19 = -2; var19 <= 2; var19++) {
            int var33 = var4 + Facings.X_OFFSET[var29] * var19;
            int var21 = var6 + Facings.Z_OFFSET[var29] * var19;
            int var44 = var3.getBlock(var33, var5, var21);
            if (var44 == Block.END_PORTAL_FRAME.id) {
                int var23 = var3.getBlockMetadata(var33, var5, var21);
                if (!EndPortalFrameBlock.hasEye(var23)) {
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
                int var34 = var4 + Facings.X_OFFSET[var29] * var30;
                int var38 = var6 + Facings.Z_OFFSET[var29] * var30;
                var34 += Facings.X_OFFSET[var26] * 4;
                var38 += Facings.Z_OFFSET[var26] * 4;
                int var45 = var3.getBlock(var34, var5, var38);
                int var50 = var3.getBlockMetadata(var34, var5, var38);
                if (var45 != Block.END_PORTAL_FRAME.id || !EndPortalFrameBlock.hasEye(var50)) {
                    var17 = false;
                    break;
                }
            }

            for (int var31 = var27 - 1; var31 <= var15 + 1; var31 += 4) {
                for (int var36 = 1; var36 <= 3; var36++) {
                    int var40 = var4 + Facings.X_OFFSET[var29] * var31;
                    int var46 = var6 + Facings.Z_OFFSET[var29] * var31;
                    var40 += Facings.X_OFFSET[var26] * var36;
                    var46 += Facings.Z_OFFSET[var26] * var36;
                    int var51 = var3.getBlock(var40, var5, var46);
                    int var52 = var3.getBlockMetadata(var40, var5, var46);
                    if (var51 != Block.END_PORTAL_FRAME.id || !EndPortalFrameBlock.hasEye(var52)) {
                        var17 = false;
                        break;
                    }
                }
            }

            if (var17) {
                for (int var32 = var27; var32 <= var15; var32++) {
                    for (int var37 = 1; var37 <= 3; var37++) {
                        int var42 = var4 + Facings.X_OFFSET[var29] * var32;
                        int var48 = var6 + Facings.Z_OFFSET[var29] * var32;
                        var42 += Facings.X_OFFSET[var26] * var37;
                        var48 += Facings.Z_OFFSET[var26] * var37;
                        var3.setBlockWithMetadata(var42, var5, var48, Block.END_PORTAL.id, 0, 2);
                    }
                }
            }
        }

        return true;
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        HitResult var4 = this.getUseTarget(var2, var3, false);
        if (var4 != null && var4.type == HitResult__Type.BLOCK) {
            int var5 = var2.getBlock(var4.x, var4.y, var4.z);
            if (var5 == Block.END_PORTAL_FRAME.id) {
                return var1;
            }
        }

        if (!var2.isMultiplayer) {
            BlockPos var7 = var2.findNearestStructure("Stronghold", (int)var3.x, (int)var3.y, (int)var3.z);
            if (var7 != null) {
                EnderEyeEntity var6 = new EnderEyeEntity(var2, var3.x, var3.y + 1.62 - var3.eyeHeight, var3.z);
                var6.setTarget(var7.x, var7.y, var7.z);
                var2.addEntity(var6);
                var2.playSound((Entity)var3, "random.bow", 0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F));
                var2.doEvent(null, 1002, (int)var3.x, (int)var3.y, (int)var3.z, 0);
                if (!var3.abilities.creativeMode) {
                    var1.size--;
                }
            }
        }

        return var1;
    }
}

