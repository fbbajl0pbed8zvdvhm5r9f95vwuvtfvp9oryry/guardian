package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EnderEyeEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.World;

public class EnderEyeItem extends Item {
    public EnderEyeItem() {
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public boolean useOn(ItemStack var1, PlayerEntity var2, World var3, BlockPos var4, Direction var5, float var6, float var7, float var8) {
        BlockState var9 = var3.getBlockState(var4);
        if (!var2.canUseItemOn(var4.offset(var5), var5, var1) || var9.getBlock() != Blocks.END_PORTAL_FRAME || (Boolean)var9.get(EndPortalFrameBlock.EYE)) {
            return false;
        }

        if (var3.isClient) {
            return true;
        }

        var3.setBlockState(var4, var9.set(EndPortalFrameBlock.EYE, true), 2);
        var3.updateNeighborComparators(var4, Blocks.END_PORTAL_FRAME);
        var1.size--;

        for (int var10 = 0; var10 < 16; var10++) {
            double var11 = var4.getX() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
            double var13 = var4.getY() + 0.8125F;
            double var15 = var4.getZ() + (5.0F + random.nextFloat() * 6.0F) / 16.0F;
            double var17 = 0.0;
            double var19 = 0.0;
            double var21 = 0.0;
            var3.addParticle(ParticleType.SMOKE_NORMAL, var11, var13, var15, var17, var19, var21);
        }

        Direction var23 = (Direction)var9.get(EndPortalFrameBlock.FACING);
        int var24 = 0;
        int var12 = 0;
        boolean var25 = false;
        boolean var14 = true;
        Direction var26 = var23.clockwiseY();

        for (int var16 = -2; var16 <= 2; var16++) {
            BlockPos var30 = var4.offset(var26, var16);
            BlockState var18 = var3.getBlockState(var30);
            if (var18.getBlock() == Blocks.END_PORTAL_FRAME) {
                if (!(Boolean)var18.get(EndPortalFrameBlock.EYE)) {
                    var14 = false;
                    break;
                }

                var12 = var16;
                if (!var25) {
                    var24 = var16;
                    var25 = true;
                }
            }
        }

        if (var14 && var12 == var24 + 2) {
            BlockPos var27 = var4.offset(var23, 4);

            for (int var31 = var24; var31 <= var12; var31++) {
                BlockPos var34 = var27.offset(var26, var31);
                BlockState var37 = var3.getBlockState(var34);
                if (var37.getBlock() != Blocks.END_PORTAL_FRAME || !(Boolean)var37.get(EndPortalFrameBlock.EYE)) {
                    var14 = false;
                    break;
                }
            }

            for (int var32 = var24 - 1; var32 <= var12 + 1; var32 += 4) {
                var27 = var4.offset(var26, var32);

                for (int var35 = 1; var35 <= 3; var35++) {
                    BlockPos var38 = var27.offset(var23, var35);
                    BlockState var20 = var3.getBlockState(var38);
                    if (var20.getBlock() != Blocks.END_PORTAL_FRAME || !(Boolean)var20.get(EndPortalFrameBlock.EYE)) {
                        var14 = false;
                        break;
                    }
                }
            }

            if (var14) {
                for (int var33 = var24; var33 <= var12; var33++) {
                    var27 = var4.offset(var26, var33);

                    for (int var36 = 1; var36 <= 3; var36++) {
                        BlockPos var39 = var27.offset(var23, var36);
                        var3.setBlockState(var39, Blocks.END_PORTAL.defaultState(), 2);
                    }
                }
            }
        }

        return true;
    }

    @Override
    public ItemStack startUsing(ItemStack var1, World var2, PlayerEntity var3) {
        HitResult var4 = this.getUseTarget(var2, var3, false);
        if (var4 != null && var4.type == HitResult__Type.BLOCK && var2.getBlockState(var4.getPos()).getBlock() == Blocks.END_PORTAL_FRAME) {
            return var1;
        }

        if (!var2.isClient) {
            BlockPos var5 = var2.findNearestStructure("Stronghold", new BlockPos(var3));
            if (var5 != null) {
                EnderEyeEntity var6 = new EnderEyeEntity(var2, var3.x, var3.y, var3.z);
                var6.setTarget(var5);
                var2.addEntity(var6);
                var2.playSound((Entity)var3, "random.bow", 0.5F, 0.4F / (random.nextFloat() * 0.4F + 0.8F));
                var2.doEvent(null, 1002, new BlockPos(var3), 0);
                if (!var3.abilities.creativeMode) {
                    var1.size--;
                }

                var3.incrementStat(Stats.ITEMS_USED[Item.getId(this)]);
            }
        }

        return var1;
    }
}

