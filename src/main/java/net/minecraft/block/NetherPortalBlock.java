package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.util.class_1763;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class NetherPortalBlock extends TransparentBlock {
    public static final int[][] field_7472 = new int[][]{new int[0], {3, 1}, {2, 0}};

    public NetherPortalBlock() {
        super("portal", Material.PORTAL, false);
        this.setTickRandomly(true);
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        super.onTick(var1, var2, var3, var4, var5);
        if (var1.dimension.canPlayersSleep() && var1.getGameRules().getBoolean("doMobSpawning") && var5.nextInt(2000) < var1.difficulty.getId()) {
            int var6 = var3;

            while (!World.canBuildOnTopOfBlock(var1, var2, var6, var4) && var6 > 0) {
                var6--;
            }

            if (var6 > 0 && !var1.getBlock(var2, var6 + 1, var4).isFullCube()) {
                Entity var7 = SpawnEggItem.spawnEntity(var1, 57, var2 + 0.5, var6 + 1.1, var4 + 0.5);
                if (var7 != null) {
                    var7.netherPortalCooldown = var7.getDefaultNetherPortalCooldown();
                }
            }
        }
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = method_6498(var1.getBlockData(var2, var3, var4));
        if (var5 == 0) {
            if (var1.getBlock(var2 - 1, var3, var4) != this && var1.getBlock(var2 + 1, var3, var4) != this) {
                var5 = 2;
            } else {
                var5 = 1;
            }

            if (var1 instanceof World && !((World)var1).isClient) {
                ((World)var1).method_4718(var2, var3, var4, var5, 2);
            }
        }

        float var6 = 0.125F;
        float var7 = 0.125F;
        if (var5 == 1) {
            var6 = 0.5F;
        }

        if (var5 == 2) {
            var7 = 0.5F;
        }

        this.setBoundingBox(0.5F - var6, 0.0F, 0.5F - var7, 0.5F + var6, 1.0F, 0.5F + var7);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    public boolean method_6499(World var1, int var2, int var3, int var4) {
        class_1763 var5 = new class_1763(var1, var2, var3, var4, 1);
        class_1763 var6 = new class_1763(var1, var2, var3, var4, 2);
        if (var5.method_6504() && class_1763.method_6503(var5) == 0) {
            var5.method_6506();
            return true;
        } else if (var6.method_6504() && class_1763.method_6503(var6) == 0) {
            var6.method_6506();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        int var6 = method_6498(var1.getBlockData(var2, var3, var4));
        class_1763 var7 = new class_1763(var1, var2, var3, var4, 1);
        class_1763 var8 = new class_1763(var1, var2, var3, var4, 2);
        if (var6 != 1 || var7.method_6504() && class_1763.method_6503(var7) >= class_1763.method_6505(var7) * class_1763.method_6507(var7)) {
            if (var6 != 2 || var8.method_6504() && class_1763.method_6503(var8) >= class_1763.method_6505(var8) * class_1763.method_6507(var8)) {
                if (var6 == 0 && !var7.method_6504() && !var8.method_6504()) {
                    var1.method_4719(var2, var3, var4, Blocks.AIR);
                }
            } else {
                var1.method_4719(var2, var3, var4, Blocks.AIR);
            }
        } else {
            var1.method_4719(var2, var3, var4, Blocks.AIR);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        int var6 = 0;
        if (var1.getBlock(var2, var3, var4) == this) {
            var6 = method_6498(var1.getBlockData(var2, var3, var4));
            if (var6 == 0) {
                return false;
            }

            if (var6 == 2 && var5 != 5 && var5 != 4) {
                return false;
            }

            if (var6 == 1 && var5 != 3 && var5 != 2) {
                return false;
            }
        }

        boolean var7 = var1.getBlock(var2 - 1, var3, var4) == this && var1.getBlock(var2 - 2, var3, var4) != this;
        boolean var8 = var1.getBlock(var2 + 1, var3, var4) == this && var1.getBlock(var2 + 2, var3, var4) != this;
        boolean var9 = var1.getBlock(var2, var3, var4 - 1) == this && var1.getBlock(var2, var3, var4 - 2) != this;
        boolean var10 = var1.getBlock(var2, var3, var4 + 1) == this && var1.getBlock(var2, var3, var4 + 2) != this;
        boolean var11 = var7 || var8 || var6 == 1;
        boolean var12 = var9 || var10 || var6 == 2;
        if (var11 && var5 == 4) {
            return true;
        } else if (var11 && var5 == 5) {
            return true;
        } else {
            return var12 && var5 == 2 ? true : var12 && var5 == 3;
        }
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (var5.vehicle == null && var5.rider == null) {
            var5.enterNetherPortal();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_479() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        if (var5.nextInt(100) == 0) {
            var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "portal.portal", 0.5F, var5.nextFloat() * 0.4F + 0.8F, false);
        }

        for (int var6 = 0; var6 < 4; var6++) {
            double var7 = var2 + var5.nextFloat();
            double var9 = var3 + var5.nextFloat();
            double var11 = var4 + var5.nextFloat();
            double var13 = 0.0;
            double var15 = 0.0;
            double var17 = 0.0;
            int var19 = var5.nextInt(2) * 2 - 1;
            var13 = (var5.nextFloat() - 0.5) * 0.5;
            var15 = (var5.nextFloat() - 0.5) * 0.5;
            var17 = (var5.nextFloat() - 0.5) * 0.5;
            if (var1.getBlock(var2 - 1, var3, var4) != this && var1.getBlock(var2 + 1, var3, var4) != this) {
                var7 = var2 + 0.5 + 0.25 * var19;
                var13 = var5.nextFloat() * 2.0F * var19;
            } else {
                var11 = var4 + 0.5 + 0.25 * var19;
                var17 = var5.nextFloat() * 2.0F * var19;
            }

            var1.spawnParticle("portal", var7, var9, var11, var13, var15, var17);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Item.byRawId(0);
    }

    public static int method_6498(int var0) {
        return var0 & 3;
    }
}

