package net.minecraft.block;

import com.google.common.base.Objects;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PortalBlock extends TransparentBlock {
    public static final EnumProperty AXIS = EnumProperty.of("axis", Direction__Axis.class, Direction__Axis.X, Direction__Axis.Z);

    public PortalBlock() {
        super(Material.PORTAL, false);
        this.setTicksRandomly(true);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(AXIS, Direction__Axis.X);
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        super.tick(var1, var2, var3, var4);
        if (var1.dimension.isNatural() && var1.getGameRules().getBoolean("doMobSpawning") && var4.nextInt(2000) < var1.getDifficulty().getId()) {
            int var5 = var2.getY();
            BlockPos var6 = var2;

            while (!World.hasSolidTop(var1, var6) && var6.getY() > 0) {
                var6 = var6.down();
            }

            if (var5 > 0 && !var1.getBlockState(var6.up()).getBlock().isSolid()) {
                Entity var7 = SpawnEggItem.spawnEntity(var1, 57, var6.getX() + 0.5, var6.getY() + 1.1, var6.getZ() + 0.5);
                if (var7 != null) {
                    var7.portalCooldown = var7.getPortalCooldown();
                }
            }
        }
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2, BlockState var3) {
        return null;
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        Direction__Axis var4 = (Direction__Axis)var3.get(AXIS);
        float var5 = 0.125F;
        float var6 = 0.125F;
        if (var4 == Direction__Axis.X) {
            var5 = 0.5F;
        }

        if (var4 == Direction__Axis.Z) {
            var6 = 0.5F;
        }

        this.setShape(0.5F - var5, 0.0F, 0.5F - var6, 0.5F + var5, 1.0F, 0.5F + var6);
    }

    public static int getMetadata(Direction__Axis var0) {
        if (var0 == Direction__Axis.X) {
            return 1;
        } else {
            return var0 == Direction__Axis.Z ? 2 : 0;
        }
    }

    @Override
    public boolean isCube() {
        return false;
    }

    public boolean create(World var1, BlockPos var2) {
        PortalBlock__PortalBuilder var3 = new PortalBlock__PortalBuilder(var1, var2, Direction__Axis.X);
        PortalBlock__PortalBuilder var4 = new PortalBlock__PortalBuilder(var1, var2, Direction__Axis.Z);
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
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        PortalBlock__PortalBuilder var5 = new PortalBlock__PortalBuilder(var1, var2, Direction__Axis.X);
        PortalBlock__PortalBuilder var6 = new PortalBlock__PortalBuilder(var1, var2, Direction__Axis.Z);
        Direction__Axis var7 = (Direction__Axis)var3.get(AXIS);
        if (var7 != Direction__Axis.X
            || var5.isValid()
                && PortalBlock__PortalBuilder.getFoundPortalBlocks(var5)
                    >= PortalBlock__PortalBuilder.getWidth(var5) * PortalBlock__PortalBuilder.getHeight(var5)) {
            if (var7 == Direction__Axis.Z
                && (
                    !var6.isValid()
                        || PortalBlock__PortalBuilder.getFoundPortalBlocks(var6)
                            < PortalBlock__PortalBuilder.getWidth(var6) * PortalBlock__PortalBuilder.getHeight(var6)
                )) {
                var1.setBlock(var2, Blocks.AIR);
            }
        } else {
            var1.setBlock(var2, Blocks.AIR);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        Direction__Axis var4 = null;
        BlockState var5 = var1.getBlockState(var2);
        if (var1.getBlockState(var2).getBlock() == this) {
            var4 = (Direction__Axis)var5.get(AXIS);
            if (var4 == null) {
                return false;
            }

            if (var4 == Direction__Axis.Z && var3 != Direction.EAST && var3 != Direction.WEST) {
                return false;
            }

            if (var4 == Direction__Axis.X && var3 != Direction.SOUTH && var3 != Direction.NORTH) {
                return false;
            }
        }

        boolean var6 = var1.getBlockState(var2.west()).getBlock() == this && var1.getBlockState(var2.west(2)).getBlock() != this;
        boolean var7 = var1.getBlockState(var2.east()).getBlock() == this && var1.getBlockState(var2.east(2)).getBlock() != this;
        boolean var8 = var1.getBlockState(var2.north()).getBlock() == this && var1.getBlockState(var2.north(2)).getBlock() != this;
        boolean var9 = var1.getBlockState(var2.south()).getBlock() == this && var1.getBlockState(var2.south(2)).getBlock() != this;
        boolean var10 = var6 || var7 || var4 == Direction__Axis.X;
        boolean var11 = var8 || var9 || var4 == Direction__Axis.Z;
        if (var10 && var3 == Direction.WEST) {
            return true;
        } else if (var10 && var3 == Direction.EAST) {
            return true;
        } else {
            return var11 && var3 == Direction.NORTH ? true : var11 && var3 == Direction.SOUTH;
        }
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, BlockState var3, Entity var4) {
        if (var4.vehicle == null && var4.rider == null) {
            var4.onPortalCollision();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var4.nextInt(100) == 0) {
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "portal.portal", 0.5F, var4.nextFloat() * 0.4F + 0.8F, false);
        }

        for (int var5 = 0; var5 < 4; var5++) {
            double var6 = var2.getX() + var4.nextFloat();
            double var8 = var2.getY() + var4.nextFloat();
            double var10 = var2.getZ() + var4.nextFloat();
            int var12 = var4.nextInt(2) * 2 - 1;
            double var13 = (var4.nextFloat() - 0.5) * 0.5;
            double var15 = (var4.nextFloat() - 0.5) * 0.5;
            double var17 = (var4.nextFloat() - 0.5) * 0.5;
            if (var1.getBlockState(var2.west()).getBlock() != this && var1.getBlockState(var2.east()).getBlock() != this) {
                var6 = var2.getX() + 0.5 + 0.25 * var12;
                var13 = var4.nextFloat() * 2.0F * var12;
            } else {
                var10 = var2.getZ() + 0.5 + 0.25 * var12;
                var17 = var4.nextFloat() * 2.0F * var12;
            }

            var1.addParticle(ParticleType.PORTAL, var6, var8, var10, var13, var15, var17);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byId(0);
    }

    public static Direction__Axis getAxis(int var0) {
        int var1 = var0 & 3;
        if (var1 == 1) {
            return Direction__Axis.X;
        } else {
            return var1 == 2 ? Direction__Axis.Z : null;
        }
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(AXIS, (Comparable)Objects.firstNonNull(getAxis(var1), Direction__Axis.X));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return getMetadata((Direction__Axis)var1.get(AXIS));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AXIS);
    }
}

