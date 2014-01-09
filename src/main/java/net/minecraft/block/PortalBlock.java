package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PortalBlock extends TransparentBlock {
    public static final int[][] CARDINAL_DIRECTIONS = new int[][]{new int[0], {3, 1}, {2, 0}};

    public PortalBlock() {
        super("portal", Material.PORTAL, false);
        this.setTicksRandomly(true);
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        super.tick(var1, var2, var3);
        if (var1.dimension.isNatural() && var1.getGameRules().getBoolean("doMobSpawning") && var3.nextInt(2000) < var1.getDifficulty().getId()) {
            int var4 = var2.getY();
            BlockPos var5 = var2;

            while (!World.hasSolidTop(var1, var5) && var5.getY() > 0) {
                var5 = var5.down();
            }

            if (var4 > 0 && !var1.getBlock(var5.up()).isSolid()) {
                Entity var6 = SpawnEggItem.spawnEntity(var1, 57, var5.getX() + 0.5, var5.getY() + 1.1, var5.getZ() + 0.5);
                if (var6 != null) {
                    var6.portalCooldown = var6.getPortalCooldown();
                }
            }
        }
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        return null;
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = getFacing(var1.getBlockMetadata(var2));
        if (var3 == 0) {
            if (var1.getBlock(var2.west()) != this && var1.getBlock(var2.east()) != this) {
                var3 = 2;
            } else {
                var3 = 1;
            }

            if (var1 instanceof World && !((World)var1).isClient) {
                ((World)var1).setBlockMetadata(var2, var3, 2);
            }
        }

        float var4 = 0.125F;
        float var5 = 0.125F;
        if (var3 == 1) {
            var4 = 0.5F;
        }

        if (var3 == 2) {
            var5 = 0.5F;
        }

        this.setShape(0.5F - var4, 0.0F, 0.5F - var5, 0.5F + var4, 1.0F, 0.5F + var5);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    public boolean create(World var1, BlockPos var2) {
        PortalBlock__PortalBuilder var3 = new PortalBlock__PortalBuilder(var1, var2, 1);
        PortalBlock__PortalBuilder var4 = new PortalBlock__PortalBuilder(var1, var2, 2);
        if (var3.isValid() && PortalBlock__PortalBuilder.getFoundPortalBlocks(var3) == 0) {
            var3.build();
            return true;
        } else if (var4.isValid() && PortalBlock__PortalBuilder.getFoundPortalBlocks(var4) == 0) {
            var4.build();
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        int var4 = getFacing(var1.getBlockMetadata(var2));
        PortalBlock__PortalBuilder var5 = new PortalBlock__PortalBuilder(var1, var2, 1);
        PortalBlock__PortalBuilder var6 = new PortalBlock__PortalBuilder(var1, var2, 2);
        if (var4 != 1
            || var5.isValid()
                && PortalBlock__PortalBuilder.getFoundPortalBlocks(var5)
                    >= PortalBlock__PortalBuilder.getWidth(var5) * PortalBlock__PortalBuilder.getHeight(var5)) {
            if (var4 != 2
                || var6.isValid()
                    && PortalBlock__PortalBuilder.getFoundPortalBlocks(var6)
                        >= PortalBlock__PortalBuilder.getWidth(var6) * PortalBlock__PortalBuilder.getHeight(var6)) {
                if (var4 == 0 && !var5.isValid() && !var6.isValid()) {
                    var1.setBlock(var2, Blocks.AIR);
                }
            } else {
                var1.setBlock(var2, Blocks.AIR);
            }
        } else {
            var1.setBlock(var2, Blocks.AIR);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        int var4 = 0;
        if (var1.getBlock(var2) == this) {
            var4 = getFacing(var1.getBlockMetadata(var2));
            if (var4 == 0) {
                return false;
            }

            if (var4 == 2 && var3 != Direction.EAST && var3 != Direction.WEST) {
                return false;
            }

            if (var4 == 1 && var3 != Direction.SOUTH && var3 != Direction.NORTH) {
                return false;
            }
        }

        boolean var5 = var1.getBlock(var2.west()) == this && var1.getBlock(var2.west(2)) != this;
        boolean var6 = var1.getBlock(var2.east()) == this && var1.getBlock(var2.east(2)) != this;
        boolean var7 = var1.getBlock(var2.north()) == this && var1.getBlock(var2.north(2)) != this;
        boolean var8 = var1.getBlock(var2.south()) == this && var1.getBlock(var2.south(2)) != this;
        boolean var9 = var5 || var6 || var4 == 1;
        boolean var10 = var7 || var8 || var4 == 2;
        if (var9 && var3 == Direction.WEST) {
            return true;
        } else if (var9 && var3 == Direction.EAST) {
            return true;
        } else {
            return var10 && var3 == Direction.NORTH ? true : var10 && var3 == Direction.SOUTH;
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, Entity var3) {
        if (var3.vehicle == null && var3.rider == null) {
            var3.onPortalCollision();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getRenderLayer() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        if (var3.nextInt(100) == 0) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "portal.portal", 0.5F, var3.nextFloat() * 0.4F + 0.8F, false);
        }

        for (int var4 = 0; var4 < 4; var4++) {
            double var5 = var2.getX() + var3.nextFloat();
            double var7 = var2.getY() + var3.nextFloat();
            double var9 = var2.getZ() + var3.nextFloat();
            double var11 = 0.0;
            double var13 = 0.0;
            double var15 = 0.0;
            int var17 = var3.nextInt(2) * 2 - 1;
            var11 = (var3.nextFloat() - 0.5) * 0.5;
            var13 = (var3.nextFloat() - 0.5) * 0.5;
            var15 = (var3.nextFloat() - 0.5) * 0.5;
            if (var1.getBlock(var2.west()) != this && var1.getBlock(var2.east()) != this) {
                var5 = var2.getX() + 0.5 + 0.25 * var17;
                var11 = var3.nextFloat() * 2.0F * var17;
            } else {
                var9 = var2.getZ() + 0.5 + 0.25 * var17;
                var15 = var3.nextFloat() * 2.0F * var17;
            }

            var1.addParticle("portal", var5, var7, var9, var11, var13, var15);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byId(0);
    }

    public static int getFacing(int var0) {
        return var0 & 3;
    }
}

