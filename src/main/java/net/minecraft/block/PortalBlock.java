package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PortalBlock extends TransparentBlock {
    public PortalBlock() {
        super("portal", Material.PORTAL, false);
        this.setTicksRandomly(true);
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        super.tick(var1, var2, var3, var4, var5);
        if (var1.dimension.isNatural() && var5.nextInt(2000) < var1.difficulty) {
            int var6 = var3;

            while (!var1.hasSolidTop(var2, var6, var4) && var6 > 0) {
                var6--;
            }

            if (var6 > 0 && !var1.isSolidBlock(var2, var6 + 1, var4)) {
                Entity var7 = SpawnEggItem.spawnEntity(var1, 57, var2 + 0.5, var6 + 1.1, var4 + 0.5);
                if (var7 != null) {
                    var7.portalCooldown = var7.getPortalCooldown();
                }
            }
        }
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2 - 1, var3, var4) != this && var1.getBlock(var2 + 1, var3, var4) != this) {
            float var7 = 0.125F;
            float var8 = 0.5F;
            this.setShape(0.5F - var7, 0.0F, 0.5F - var8, 0.5F + var7, 1.0F, 0.5F + var8);
        } else {
            float var5 = 0.5F;
            float var6 = 0.125F;
            this.setShape(0.5F - var5, 0.0F, 0.5F - var6, 0.5F + var5, 1.0F, 0.5F + var6);
        }
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    public boolean create(World var1, int var2, int var3, int var4) {
        byte var5 = 0;
        byte var6 = 0;
        if (var1.getBlock(var2 - 1, var3, var4) == Blocks.OBSIDIAN || var1.getBlock(var2 + 1, var3, var4) == Blocks.OBSIDIAN) {
            var5 = 1;
        }

        if (var1.getBlock(var2, var3, var4 - 1) == Blocks.OBSIDIAN || var1.getBlock(var2, var3, var4 + 1) == Blocks.OBSIDIAN) {
            var6 = 1;
        }

        if (var5 == var6) {
            return false;
        }

        if (var1.getBlock(var2 - var5, var3, var4 - var6) == null) {
            var2 -= var5;
            var4 -= var6;
        }

        for (int var7 = -1; var7 <= 2; var7++) {
            for (int var8 = -1; var8 <= 3; var8++) {
                boolean var9 = var7 == -1 || var7 == 2 || var8 == -1 || var8 == 3;
                if (var7 != -1 && var7 != 2 || var8 != -1 && var8 != 3) {
                    Block var10 = var1.getBlock(var2 + var5 * var7, var3 + var8, var4 + var6 * var7);
                    if (var9) {
                        if (var10 != Blocks.OBSIDIAN) {
                            return false;
                        }
                    } else if (var10 != null && var10 != Blocks.FIRE) {
                        return false;
                    }
                }
            }
        }

        for (int var11 = 0; var11 < 2; var11++) {
            for (int var12 = 0; var12 < 3; var12++) {
                var1.setBlockWithMetadata(var2 + var5 * var11, var3 + var12, var4 + var6 * var11, Blocks.NETHER_PORTAL, 0, 2);
            }
        }

        return true;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        byte var6 = 0;
        byte var7 = 1;
        if (var1.getBlock(var2 - 1, var3, var4) == this || var1.getBlock(var2 + 1, var3, var4) == this) {
            var6 = 1;
            var7 = 0;
        }

        int var8 = var3;

        while (var1.getBlock(var2, var8 - 1, var4) == this) {
            var8--;
        }

        if (var1.getBlock(var2, var8 - 1, var4) != Blocks.OBSIDIAN) {
            var1.removeBlock(var2, var3, var4);
        } else {
            int var9 = 1;

            while (var9 < 4 && var1.getBlock(var2, var8 + var9, var4) == this) {
                var9++;
            }

            if (var9 == 3 && var1.getBlock(var2, var8 + var9, var4) == Blocks.OBSIDIAN) {
                boolean var10 = var1.getBlock(var2 - 1, var3, var4) == this || var1.getBlock(var2 + 1, var3, var4) == this;
                boolean var11 = var1.getBlock(var2, var3, var4 - 1) == this || var1.getBlock(var2, var3, var4 + 1) == this;
                if (var10 && var11) {
                    var1.removeBlock(var2, var3, var4);
                } else {
                    if ((var1.getBlock(var2 + var6, var3, var4 + var7) != Blocks.OBSIDIAN || var1.getBlock(var2 - var6, var3, var4 - var7) != this)
                        && (var1.getBlock(var2 - var6, var3, var4 - var7) != Blocks.OBSIDIAN || var1.getBlock(var2 + var6, var3, var4 + var7) != this)) {
                        var1.removeBlock(var2, var3, var4);
                    }
                }
            } else {
                var1.removeBlock(var2, var3, var4);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        if (var1.getBlock(var2, var3, var4) == this) {
            return false;
        } else {
            boolean var6 = var1.getBlock(var2 - 1, var3, var4) == this && var1.getBlock(var2 - 2, var3, var4) != this;
            boolean var7 = var1.getBlock(var2 + 1, var3, var4) == this && var1.getBlock(var2 + 2, var3, var4) != this;
            boolean var8 = var1.getBlock(var2, var3, var4 - 1) == this && var1.getBlock(var2, var3, var4 - 2) != this;
            boolean var9 = var1.getBlock(var2, var3, var4 + 1) == this && var1.getBlock(var2, var3, var4 + 2) != this;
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
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (var5.vehicle == null && var5.rider == null) {
            var5.onPortalCollision();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getRenderLayer() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        if (var5.nextInt(100) == 0) {
            var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "portal.portal", 0.5F, var5.nextFloat() * 0.4F + 0.8F, false, SoundCategory.BLOCKS);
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

            var1.addParticle("portal", var7, var9, var11, var13, var15, var17);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Item.byId(0);
    }
}

