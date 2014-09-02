package net.minecraft.block;

import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2214;
import net.minecraft.class_2560;
import net.minecraft.block.enums.StairShape;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.explosion.Explosion;

public class StairsBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", class_2560.HORIZONTAL);
    public static final EnumProperty HALF = EnumProperty.of("half", class_2214.class);
    public static final EnumProperty SHAPE = EnumProperty.of("shape", StairShape.class);
    /**
     * Represents an array of corners that are ignored when performing a ray trace of a
     * straight stairs block.
     * <p>
     * The numbers stored in the inner arrays refer to the following corners that will
     * be ignored:
     * <ul>
     * <li>0 - Lower-North-West</li>
     * <li>1 - Lower-North-East</li>
     * <li>2 - Lower-South-West</li>
     * <li>3 - Lower-South-East</li>
     * <li>4 - Upper-North-West</li>
     * <li>5 - Upper-North-East</li>
     * <li>6 - Upper-South-West</li>
     * <li>7 - Upper-South-East</li>
     * </ul>
     */
    private static final int[][] ignoredCornersByDirection = new int[][]{{4, 5}, {5, 7}, {6, 7}, {4, 6}, {0, 1}, {1, 3}, {2, 3}, {0, 2}};
    private final Block block;
    private final BlockState state;
    private boolean isRayTraced;
    private int rayTracePass;

    protected StairsBlock(BlockState var1) {
        super(var1.getBlock().material);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(HALF, class_2214.BOTTOM).with(SHAPE, StairShape.STRAIGHT));
        this.block = var1.getBlock();
        this.state = var1;
        this.setStrength(this.block.hardness);
        this.setResistance(this.block.blastResistance / 3.0F);
        this.setBlockSoundGroup(this.block.soundGroup);
        this.setOpacity(255);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        if (this.isRayTraced) {
            this.setBoundingBox(
                0.5F * (this.rayTracePass % 2),
                0.5F * (this.rayTracePass / 4 % 2),
                0.5F * (this.rayTracePass / 2 % 2),
                0.5F + 0.5F * (this.rayTracePass % 2),
                0.5F + 0.5F * (this.rayTracePass / 4 % 2),
                0.5F + 0.5F * (this.rayTracePass / 2 % 2)
            );
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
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

    public void setBaseBoundingBox(BlockView var1, BlockPos var2) {
        if (var1.getBlockState(var2).get(HALF) == class_2214.TOP) {
            this.setBoundingBox(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }
    }

    public static boolean isStairs(Block var0) {
        return var0 instanceof StairsBlock;
    }

    public static boolean isSameStairs(BlockView var0, BlockPos var1, BlockState var2) {
        BlockState var3 = var0.getBlockState(var1);
        Block var4 = var3.getBlock();
        return isStairs(var4) && var3.get(HALF) == var2.get(HALF) && var3.get(FACING) == var2.get(FACING);
    }

    public int getOuterConnectDirection(BlockView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        Direction var4 = (Direction)var3.get(FACING);
        class_2214 var5 = (class_2214)var3.get(HALF);
        boolean var6 = var5 == class_2214.TOP;
        if (var4 == Direction.EAST) {
            BlockState var7 = var1.getBlockState(var2.east());
            Block var8 = var7.getBlock();
            if (isStairs(var8) && var5 == var7.get(HALF)) {
                Direction var9 = (Direction)var7.get(FACING);
                if (var9 == Direction.NORTH && !isSameStairs(var1, var2.south(), var3)) {
                    return var6 ? 1 : 2;
                }

                if (var9 == Direction.SOUTH && !isSameStairs(var1, var2.north(), var3)) {
                    return var6 ? 2 : 1;
                }
            }
        } else if (var4 == Direction.WEST) {
            BlockState var10 = var1.getBlockState(var2.west());
            Block var13 = var10.getBlock();
            if (isStairs(var13) && var5 == var10.get(HALF)) {
                Direction var16 = (Direction)var10.get(FACING);
                if (var16 == Direction.NORTH && !isSameStairs(var1, var2.south(), var3)) {
                    return var6 ? 2 : 1;
                }

                if (var16 == Direction.SOUTH && !isSameStairs(var1, var2.north(), var3)) {
                    return var6 ? 1 : 2;
                }
            }
        } else if (var4 == Direction.SOUTH) {
            BlockState var11 = var1.getBlockState(var2.south());
            Block var14 = var11.getBlock();
            if (isStairs(var14) && var5 == var11.get(HALF)) {
                Direction var17 = (Direction)var11.get(FACING);
                if (var17 == Direction.WEST && !isSameStairs(var1, var2.east(), var3)) {
                    return var6 ? 2 : 1;
                }

                if (var17 == Direction.EAST && !isSameStairs(var1, var2.west(), var3)) {
                    return var6 ? 1 : 2;
                }
            }
        } else if (var4 == Direction.NORTH) {
            BlockState var12 = var1.getBlockState(var2.north());
            Block var15 = var12.getBlock();
            if (isStairs(var15) && var5 == var12.get(HALF)) {
                Direction var18 = (Direction)var12.get(FACING);
                if (var18 == Direction.WEST && !isSameStairs(var1, var2.east(), var3)) {
                    return var6 ? 1 : 2;
                }

                if (var18 == Direction.EAST && !isSameStairs(var1, var2.west(), var3)) {
                    return var6 ? 2 : 1;
                }
            }
        }

        return 0;
    }

    public int getInnerConnectDirection(BlockView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        Direction var4 = (Direction)var3.get(FACING);
        class_2214 var5 = (class_2214)var3.get(HALF);
        boolean var6 = var5 == class_2214.TOP;
        if (var4 == Direction.EAST) {
            BlockState var7 = var1.getBlockState(var2.west());
            Block var8 = var7.getBlock();
            if (isStairs(var8) && var5 == var7.get(HALF)) {
                Direction var9 = (Direction)var7.get(FACING);
                if (var9 == Direction.NORTH && !isSameStairs(var1, var2.north(), var3)) {
                    return var6 ? 1 : 2;
                }

                if (var9 == Direction.SOUTH && !isSameStairs(var1, var2.south(), var3)) {
                    return var6 ? 2 : 1;
                }
            }
        } else if (var4 == Direction.WEST) {
            BlockState var10 = var1.getBlockState(var2.east());
            Block var13 = var10.getBlock();
            if (isStairs(var13) && var5 == var10.get(HALF)) {
                Direction var16 = (Direction)var10.get(FACING);
                if (var16 == Direction.NORTH && !isSameStairs(var1, var2.north(), var3)) {
                    return var6 ? 2 : 1;
                }

                if (var16 == Direction.SOUTH && !isSameStairs(var1, var2.south(), var3)) {
                    return var6 ? 1 : 2;
                }
            }
        } else if (var4 == Direction.SOUTH) {
            BlockState var11 = var1.getBlockState(var2.north());
            Block var14 = var11.getBlock();
            if (isStairs(var14) && var5 == var11.get(HALF)) {
                Direction var17 = (Direction)var11.get(FACING);
                if (var17 == Direction.WEST && !isSameStairs(var1, var2.west(), var3)) {
                    return var6 ? 2 : 1;
                }

                if (var17 == Direction.EAST && !isSameStairs(var1, var2.east(), var3)) {
                    return var6 ? 1 : 2;
                }
            }
        } else if (var4 == Direction.NORTH) {
            BlockState var12 = var1.getBlockState(var2.south());
            Block var15 = var12.getBlock();
            if (isStairs(var15) && var5 == var12.get(HALF)) {
                Direction var18 = (Direction)var12.get(FACING);
                if (var18 == Direction.WEST && !isSameStairs(var1, var2.west(), var3)) {
                    return var6 ? 1 : 2;
                }

                if (var18 == Direction.EAST && !isSameStairs(var1, var2.east(), var3)) {
                    return var6 ? 2 : 1;
                }
            }
        }

        return 0;
    }

    public boolean canConnectInner(BlockView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        Direction var4 = (Direction)var3.get(FACING);
        class_2214 var5 = (class_2214)var3.get(HALF);
        boolean var6 = var5 == class_2214.TOP;
        float var7 = 0.5F;
        float var8 = 1.0F;
        if (var6) {
            var7 = 0.0F;
            var8 = 0.5F;
        }

        float var9 = 0.0F;
        float var10 = 1.0F;
        float var11 = 0.0F;
        float var12 = 0.5F;
        boolean var13 = true;
        if (var4 == Direction.EAST) {
            var9 = 0.5F;
            var12 = 1.0F;
            BlockState var14 = var1.getBlockState(var2.east());
            Block var15 = var14.getBlock();
            if (isStairs(var15) && var5 == var14.get(HALF)) {
                Direction var16 = (Direction)var14.get(FACING);
                if (var16 == Direction.NORTH && !isSameStairs(var1, var2.south(), var3)) {
                    var12 = 0.5F;
                    var13 = false;
                } else if (var16 == Direction.SOUTH && !isSameStairs(var1, var2.north(), var3)) {
                    var11 = 0.5F;
                    var13 = false;
                }
            }
        } else if (var4 == Direction.WEST) {
            var10 = 0.5F;
            var12 = 1.0F;
            BlockState var17 = var1.getBlockState(var2.west());
            Block var20 = var17.getBlock();
            if (isStairs(var20) && var5 == var17.get(HALF)) {
                Direction var23 = (Direction)var17.get(FACING);
                if (var23 == Direction.NORTH && !isSameStairs(var1, var2.south(), var3)) {
                    var12 = 0.5F;
                    var13 = false;
                } else if (var23 == Direction.SOUTH && !isSameStairs(var1, var2.north(), var3)) {
                    var11 = 0.5F;
                    var13 = false;
                }
            }
        } else if (var4 == Direction.SOUTH) {
            var11 = 0.5F;
            var12 = 1.0F;
            BlockState var18 = var1.getBlockState(var2.south());
            Block var21 = var18.getBlock();
            if (isStairs(var21) && var5 == var18.get(HALF)) {
                Direction var24 = (Direction)var18.get(FACING);
                if (var24 == Direction.WEST && !isSameStairs(var1, var2.east(), var3)) {
                    var10 = 0.5F;
                    var13 = false;
                } else if (var24 == Direction.EAST && !isSameStairs(var1, var2.west(), var3)) {
                    var9 = 0.5F;
                    var13 = false;
                }
            }
        } else if (var4 == Direction.NORTH) {
            BlockState var19 = var1.getBlockState(var2.north());
            Block var22 = var19.getBlock();
            if (isStairs(var22) && var5 == var19.get(HALF)) {
                Direction var25 = (Direction)var19.get(FACING);
                if (var25 == Direction.WEST && !isSameStairs(var1, var2.east(), var3)) {
                    var10 = 0.5F;
                    var13 = false;
                } else if (var25 == Direction.EAST && !isSameStairs(var1, var2.west(), var3)) {
                    var9 = 0.5F;
                    var13 = false;
                }
            }
        }

        this.setBoundingBox(var9, var7, var11, var10, var8, var12);
        return var13;
    }

    public boolean isConnectedInner(BlockView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        Direction var4 = (Direction)var3.get(FACING);
        class_2214 var5 = (class_2214)var3.get(HALF);
        boolean var6 = var5 == class_2214.TOP;
        float var7 = 0.5F;
        float var8 = 1.0F;
        if (var6) {
            var7 = 0.0F;
            var8 = 0.5F;
        }

        float var9 = 0.0F;
        float var10 = 0.5F;
        float var11 = 0.5F;
        float var12 = 1.0F;
        boolean var13 = false;
        if (var4 == Direction.EAST) {
            BlockState var14 = var1.getBlockState(var2.west());
            Block var15 = var14.getBlock();
            if (isStairs(var15) && var5 == var14.get(HALF)) {
                Direction var16 = (Direction)var14.get(FACING);
                if (var16 == Direction.NORTH && !isSameStairs(var1, var2.north(), var3)) {
                    var11 = 0.0F;
                    var12 = 0.5F;
                    var13 = true;
                } else if (var16 == Direction.SOUTH && !isSameStairs(var1, var2.south(), var3)) {
                    var11 = 0.5F;
                    var12 = 1.0F;
                    var13 = true;
                }
            }
        } else if (var4 == Direction.WEST) {
            BlockState var17 = var1.getBlockState(var2.east());
            Block var20 = var17.getBlock();
            if (isStairs(var20) && var5 == var17.get(HALF)) {
                var9 = 0.5F;
                var10 = 1.0F;
                Direction var23 = (Direction)var17.get(FACING);
                if (var23 == Direction.NORTH && !isSameStairs(var1, var2.north(), var3)) {
                    var11 = 0.0F;
                    var12 = 0.5F;
                    var13 = true;
                } else if (var23 == Direction.SOUTH && !isSameStairs(var1, var2.south(), var3)) {
                    var11 = 0.5F;
                    var12 = 1.0F;
                    var13 = true;
                }
            }
        } else if (var4 == Direction.SOUTH) {
            BlockState var18 = var1.getBlockState(var2.north());
            Block var21 = var18.getBlock();
            if (isStairs(var21) && var5 == var18.get(HALF)) {
                var11 = 0.0F;
                var12 = 0.5F;
                Direction var24 = (Direction)var18.get(FACING);
                if (var24 == Direction.WEST && !isSameStairs(var1, var2.west(), var3)) {
                    var13 = true;
                } else if (var24 == Direction.EAST && !isSameStairs(var1, var2.east(), var3)) {
                    var9 = 0.5F;
                    var10 = 1.0F;
                    var13 = true;
                }
            }
        } else if (var4 == Direction.NORTH) {
            BlockState var19 = var1.getBlockState(var2.south());
            Block var22 = var19.getBlock();
            if (isStairs(var22) && var5 == var19.get(HALF)) {
                Direction var25 = (Direction)var19.get(FACING);
                if (var25 == Direction.WEST && !isSameStairs(var1, var2.west(), var3)) {
                    var13 = true;
                } else if (var25 == Direction.EAST && !isSameStairs(var1, var2.east(), var3)) {
                    var9 = 0.5F;
                    var10 = 1.0F;
                    var13 = true;
                }
            }
        }

        if (var13) {
            this.setBoundingBox(var9, var7, var11, var10, var8, var12);
        }

        return var13;
    }

    @Override
    public void appendCollisionBoxes(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.setBaseBoundingBox(var1, var2);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        boolean var7 = this.canConnectInner(var1, var2);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        if (var7 && this.isConnectedInner(var1, var2)) {
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        }

        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        this.block.randomDisplayTick(var1, var2, var3, var4);
    }

    @Override
    public void onBlockBreakStart(World var1, BlockPos var2, PlayerEntity var3) {
        this.block.onBlockBreakStart(var1, var2, var3);
    }

    @Override
    public void onBreakByPlayer(World var1, BlockPos var2, BlockState var3) {
        this.block.onBreakByPlayer(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getBrightness(BlockView var1, BlockPos var2) {
        return this.block.getBrightness(var1, var2);
    }

    @Override
    public float getBlastResistance(Entity var1) {
        return this.block.getBlastResistance(var1);
    }

    @Override
    public int getTickRate(World var1) {
        return this.block.getTickRate(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return this.block.getRenderLayerType();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getSelectionBox(World var1, BlockPos var2) {
        return this.block.getSelectionBox(var1, var2);
    }

    @Override
    public Vec3d onEntityCollision(World var1, BlockPos var2, Entity var3, Vec3d var4) {
        return this.block.onEntityCollision(var1, var2, var3, var4);
    }

    @Override
    public boolean hasCollision() {
        return this.block.hasCollision();
    }

    @Override
    public boolean canCollide(BlockState var1, boolean var2) {
        return this.block.canCollide(var1, var2);
    }

    @Override
    public boolean canBePlacedAtPos(World var1, BlockPos var2) {
        return this.block.canBePlacedAtPos(var1, var2);
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        this.neighborUpdate(var1, var2, this.state, Blocks.AIR);
        this.block.onCreation(var1, var2, this.state);
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        this.block.onBreaking(var1, var2, this.state);
    }

    @Override
    public void onSteppedOn(World var1, BlockPos var2, Entity var3) {
        this.block.onSteppedOn(var1, var2, var3);
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        this.block.onScheduledTick(var1, var2, var3, var4);
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        return this.block.onUse(var1, var2, this.state, var4, Direction.DOWN, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public void onDestroyedByExplosion(World var1, BlockPos var2, Explosion var3) {
        this.block.onDestroyedByExplosion(var1, var2, var3);
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return this.block.getMaterialColor(this.state);
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        BlockState var9 = super.getStateFromData(var1, var2, var3, var4, var5, var6, var7, var8);
        var9 = var9.with(FACING, var8.getHorizontalDirection()).with(SHAPE, StairShape.STRAIGHT);
        return var3 != Direction.DOWN && (var3 == Direction.UP || !(var5 > 0.5)) ? var9.with(HALF, class_2214.BOTTOM) : var9.with(HALF, class_2214.TOP);
    }

    @Override
    public BlockHitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        BlockHitResult[] var5 = new BlockHitResult[8];
        BlockState var6 = var1.getBlockState(var2);
        int var7 = ((Direction)var6.get(FACING)).getHorizontal();
        boolean var8 = var6.get(HALF) == class_2214.TOP;
        int[] var9 = ignoredCornersByDirection[var7 + (var8 ? 4 : 0)];
        this.isRayTraced = true;

        for (int var10 = 0; var10 < 8; var10++) {
            this.rayTracePass = var10;
            if (Arrays.binarySearch(var9, var10) < 0) {
                var5[var10] = super.rayTrace(var1, var2, var3, var4);
            }
        }

        for (int var13 : var9) {
            var5[var13] = null;
        }

        BlockHitResult var20 = null;
        double var21 = 0.0;

        for (BlockHitResult var16 : var5) {
            if (var16 != null) {
                double var17 = var16.pos.squaredDistanceTo(var4);
                if (var17 > var21) {
                    var20 = var16;
                    var21 = var17;
                }
            }
        }

        return var20;
    }

    @Override
    public BlockState stateFromData(int var1) {
        BlockState var2 = this.getDefaultState().with(HALF, (var1 & 4) > 0 ? class_2214.TOP : class_2214.BOTTOM);
        return var2.with(FACING, Direction.getById(5 - (var1 & 3)));
    }

    @Override
    public int getData(BlockState var1) {
        byte var2 = 0;
        if (var1.get(HALF) == class_2214.TOP) {
            var2 |= 4;
        }

        return var2 | 5 - ((Direction)var1.get(FACING)).getId();
    }

    @Override
    public BlockState getBlockState(BlockState var1, BlockView var2, BlockPos var3) {
        if (this.canConnectInner(var2, var3)) {
            switch (this.getInnerConnectDirection(var2, var3)) {
                case 0:
                    var1 = var1.with(SHAPE, StairShape.STRAIGHT);
                    break;
                case 1:
                    var1 = var1.with(SHAPE, StairShape.INNER_RIGHT);
                    break;
                case 2:
                    var1 = var1.with(SHAPE, StairShape.INNER_LEFT);
            }
        } else {
            switch (this.getOuterConnectDirection(var2, var3)) {
                case 0:
                    var1 = var1.with(SHAPE, StairShape.STRAIGHT);
                    break;
                case 1:
                    var1 = var1.with(SHAPE, StairShape.OUTER_RIGHT);
                    break;
                case 2:
                    var1 = var1.with(SHAPE, StairShape.OUTER_LEFT);
            }
        }

        return var1;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, HALF, SHAPE);
    }
}

