package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class NetherPortalBlock extends TransparentBlock {
    public NetherPortalBlock(int var1, int var2) {
        super(var1, var2, Material.PORTAL, false);
        this.setTickRandomly(true);
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        super.onTick(var1, var2, var3, var4, var5);
        if (var1.dimension.canPlayersSleep() && var5.nextInt(2000) < var1.difficulty) {
            int var6 = var3;

            while (!var1.isTopSolid(var2, var6, var4) && var6 > 0) {
                var6--;
            }

            if (var6 > 0 && !var1.isBlockSolid(var2, var6 + 1, var4)) {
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
        if (var1.getBlock(var2 - 1, var3, var4) != this.id && var1.getBlock(var2 + 1, var3, var4) != this.id) {
            float var7 = 0.125F;
            float var8 = 0.5F;
            this.setBoundingBox(0.5F - var7, 0.0F, 0.5F - var8, 0.5F + var7, 1.0F, 0.5F + var8);
        } else {
            float var5 = 0.5F;
            float var6 = 0.125F;
            this.setBoundingBox(0.5F - var5, 0.0F, 0.5F - var6, 0.5F + var5, 1.0F, 0.5F + var6);
        }
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    public boolean method_348(World var1, int var2, int var3, int var4) {
        byte var5 = 0;
        byte var6 = 0;
        if (var1.getBlock(var2 - 1, var3, var4) == Block.OBSIDIAN.id || var1.getBlock(var2 + 1, var3, var4) == Block.OBSIDIAN.id) {
            var5 = 1;
        }

        if (var1.getBlock(var2, var3, var4 - 1) == Block.OBSIDIAN.id || var1.getBlock(var2, var3, var4 + 1) == Block.OBSIDIAN.id) {
            var6 = 1;
        }

        if (var5 == var6) {
            return false;
        }

        if (var1.getBlock(var2 - var5, var3, var4 - var6) == 0) {
            var2 -= var5;
            var4 -= var6;
        }

        for (int var7 = -1; var7 <= 2; var7++) {
            for (int var8 = -1; var8 <= 3; var8++) {
                boolean var9 = var7 == -1 || var7 == 2 || var8 == -1 || var8 == 3;
                if (var7 != -1 && var7 != 2 || var8 != -1 && var8 != 3) {
                    int var10 = var1.getBlock(var2 + var5 * var7, var3 + var8, var4 + var6 * var7);
                    if (var9) {
                        if (var10 != Block.OBSIDIAN.id) {
                            return false;
                        }
                    } else if (var10 != 0 && var10 != Block.FIRE.id) {
                        return false;
                    }
                }
            }
        }

        var1.field_4555 = true;

        for (int var11 = 0; var11 < 2; var11++) {
            for (int var12 = 0; var12 < 3; var12++) {
                var1.method_3690(var2 + var5 * var11, var3 + var12, var4 + var6 * var11, Block.NETHER_PORTAL.id);
            }
        }

        var1.field_4555 = false;
        return true;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        byte var6 = 0;
        byte var7 = 1;
        if (var1.getBlock(var2 - 1, var3, var4) == this.id || var1.getBlock(var2 + 1, var3, var4) == this.id) {
            var6 = 1;
            var7 = 0;
        }

        int var8 = var3;

        while (var1.getBlock(var2, var8 - 1, var4) == this.id) {
            var8--;
        }

        if (var1.getBlock(var2, var8 - 1, var4) != Block.OBSIDIAN.id) {
            var1.method_3690(var2, var3, var4, 0);
        } else {
            int var9 = 1;

            while (var9 < 4 && var1.getBlock(var2, var8 + var9, var4) == this.id) {
                var9++;
            }

            if (var9 == 3 && var1.getBlock(var2, var8 + var9, var4) == Block.OBSIDIAN.id) {
                boolean var10 = var1.getBlock(var2 - 1, var3, var4) == this.id || var1.getBlock(var2 + 1, var3, var4) == this.id;
                boolean var11 = var1.getBlock(var2, var3, var4 - 1) == this.id || var1.getBlock(var2, var3, var4 + 1) == this.id;
                if (var10 && var11) {
                    var1.method_3690(var2, var3, var4, 0);
                } else {
                    if ((var1.getBlock(var2 + var6, var3, var4 + var7) != Block.OBSIDIAN.id || var1.getBlock(var2 - var6, var3, var4 - var7) != this.id)
                        && (var1.getBlock(var2 - var6, var3, var4 - var7) != Block.OBSIDIAN.id || var1.getBlock(var2 + var6, var3, var4 + var7) != this.id)) {
                        var1.method_3690(var2, var3, var4, 0);
                    }
                }
            } else {
                var1.method_3690(var2, var3, var4, 0);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        if (var1.getBlock(var2, var3, var4) == this.id) {
            return false;
        } else {
            boolean var6 = var1.getBlock(var2 - 1, var3, var4) == this.id && var1.getBlock(var2 - 2, var3, var4) != this.id;
            boolean var7 = var1.getBlock(var2 + 1, var3, var4) == this.id && var1.getBlock(var2 + 2, var3, var4) != this.id;
            boolean var8 = var1.getBlock(var2, var3, var4 - 1) == this.id && var1.getBlock(var2, var3, var4 - 2) != this.id;
            boolean var9 = var1.getBlock(var2, var3, var4 + 1) == this.id && var1.getBlock(var2, var3, var4 + 2) != this.id;
            boolean var10 = var6 || var7;
            boolean var11 = var8 || var9;
            if (var10 && var5 == 4) {
                return true;
            } else if (var10 && var5 == 5) {
                return true;
            } else {
                return var11 && var5 == 2 ? true : var11 && var5 == 3;
            }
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
            if (var1.getBlock(var2 - 1, var3, var4) != this.id && var1.getBlock(var2 + 1, var3, var4) != this.id) {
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
    public int method_407(World var1, int var2, int var3, int var4) {
        return 0;
    }
}

