package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.entity.EnderEyeEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Facings;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.World;

public class EnderEyeItem extends Item {
    public EnderEyeItem() {
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        Block var9 = var3.getBlock(var4);
        int var10 = var3.getBlockMetadata(var4);
        if (!var2.canUseItemOn(var4, var5, var1) || var9 != Blocks.END_PORTAL_FRAME || EndPortalFrameBlock.hasEye(var10)) {
            return false;
        }

        if (var3.isClient) {
            return true;
        }

        var3.setBlockMetadata(var4, var10 + 4, 2);
        var3.updateNeighborComparators(var4, Blocks.END_PORTAL_FRAME);
        var1.size--;

        for (int var11 = 0; var11 < 16; var11++) {
            double var12 = var4.getX() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
            double var14 = var4.getY() + 0.8125F;
            double var16 = var4.getZ() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
            double var18 = 0.0;
            double var20 = 0.0;
            double var22 = 0.0;
            var3.addParticle("smoke", var12, var14, var16, var18, var20, var22);
        }

        int var24 = var10 & 3;
        int var25 = 0;
        int var13 = 0;
        boolean var26 = false;
        boolean var15 = true;
        int var27 = Facings.CLOCKWISE[var24];

        for (int var17 = -2; var17 <= 2; var17++) {
            BlockPos var31 = var4.add(Facings.X_OFFSET[var27] * var17, 0, Facings.Z_OFFSET[var27] * var17);
            if (var3.getBlock(var31) == Blocks.END_PORTAL_FRAME) {
                if (!EndPortalFrameBlock.hasEye(var3.getBlockMetadata(var31))) {
                    var15 = false;
                    break;
                }

                var13 = var17;
                if (!var26) {
                    var25 = var17;
                    var26 = true;
                }
            }
        }

        if (var15 && var13 == var25 + 2) {
            for (int var28 = var25; var28 <= var13; var28++) {
                BlockPos var32 = var4.add(
                    Facings.X_OFFSET[var27] * var28 + Facings.X_OFFSET[var24] * 4, 0, Facings.Z_OFFSET[var27] * var28 + Facings.Z_OFFSET[var24] * 4
                );
                if (var3.getBlock(var32) != Blocks.END_PORTAL_FRAME || !EndPortalFrameBlock.hasEye(var3.getBlockMetadata(var32))) {
                    var15 = false;
                    break;
                }
            }

            for (int var29 = var25 - 1; var29 <= var13 + 1; var29 += 4) {
                for (int var33 = 1; var33 <= 3; var33++) {
                    BlockPos var19 = var4.add(
                        Facings.X_OFFSET[var27] * var29 + Facings.X_OFFSET[var24] * var33, 0, Facings.Z_OFFSET[var27] * var29 + Facings.Z_OFFSET[var24] * var33
                    );
                    if (var3.getBlock(var19) != Blocks.END_PORTAL_FRAME || !EndPortalFrameBlock.hasEye(var3.getBlockMetadata(var19))) {
                        var15 = false;
                        break;
                    }
                }
            }

            if (var15) {
                for (int var30 = var25; var30 <= var13; var30++) {
                    for (int var34 = 1; var34 <= 3; var34++) {
                        BlockPos var35 = var4.add(
                            Facings.X_OFFSET[var27] * var30 + Facings.X_OFFSET[var24] * var34,
                            0,
                            Facings.Z_OFFSET[var27] * var30 + Facings.Z_OFFSET[var24] * var34
                        );
                        var3.setBlockWithMetadata(var35, Blocks.END_PORTAL, 0, 2);
                    }
                }
            }
        }

        return true;
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        HitResult var4 = this.getUseTarget(var2, var3, false);
        if (var4 != null && var4.type == HitResult__Type.BLOCK && var2.getBlock(var4.getPos()) == Blocks.END_PORTAL_FRAME) {
            return var1;
        }

        if (!var2.isClient) {
            BlockPos var5 = var2.findNearestStructure("Stronghold", new BlockPos(var3));
            if (var5 != null) {
                EnderEyeEntity var6 = new EnderEyeEntity(var2, var3.x, var3.y + 1.62 - var3.eyeHeight, var3.z);
                var6.setTarget(var5);
                var2.addEntity(var6);
                var2.playSound((Entity)var3, "random.bow", 0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F));
                var2.doEvent(null, 1002, new BlockPos(var3), 0);
                if (!var3.abilities.creativeMode) {
                    var1.size--;
                }
            }
        }

        return var1;
    }
}

