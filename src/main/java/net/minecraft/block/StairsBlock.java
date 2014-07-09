package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;

public class StairsBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);
    public static final EnumProperty HALF = EnumProperty.of("half", StairsBlock__Half.class);
    public static final EnumProperty SHAPE = EnumProperty.of("shape", StairsBlock__Shape.class);
    private static final int[][] ROTATIONS = new int[][]{{2, 6}, {3, 7}, {2, 3}, {6, 7}, {0, 4}, {1, 5}, {0, 1}, {4, 5}};
    private final Block baseBlock;
    private final BlockState baseState;
    private boolean isCorner;
    private int stairType;

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(FACING, Direction.NORTH).set(HALF, StairsBlock__Half.BOTTOM).set(SHAPE, StairsBlock__Shape.STRAIGHT);
    }

    protected StairsBlock(BlockState var1) {
        super(var1.getBlock().material);
        this.baseBlock = var1.getBlock();
        this.baseState = var1;
        this.setStrength(this.baseBlock.miningTime);
        this.setBlastResistance(this.baseBlock.blastResistance / 3.0F);
        this.setSounds(this.baseBlock.sounds);
        this.setOpacity(255);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        if (this.isCorner) {
            this.setShape(
                0.5F * (this.stairType % 2),
                0.5F * (this.stairType / 2 % 2),
                0.5F * (this.stairType / 4 % 2),
                0.5F + 0.5F * (this.stairType % 2),
                0.5F + 0.5F * (this.stairType / 2 % 2),
                0.5F + 0.5F * (this.stairType / 4 % 2)
            );
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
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

    public void setBaseShapeForCollisions(WorldView var1, BlockPos var2) {
        if (var1.getBlockState(var2).get(HALF) == StairsBlock__Half.TOP) {
            this.setShape(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }
    }

    public static boolean isStair(Block var0) {
        return var0 instanceof StairsBlock;
    }

    public static boolean isStairSameHalfSameFacing(WorldView var0, BlockPos var1, BlockState var2) {
        BlockState var3 = var0.getBlockState(var1);
        Block var4 = var3.getBlock();
        return isStair(var4) && var3.get(HALF) == var2.get(HALF) && var3.get(FACING) == var2.get(FACING);
    }

    @Environment(EnvType.CLIENT)
    public int getMetadataForOuterStair(WorldView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        Direction var4 = (Direction)var3.get(FACING);
        StairsBlock__Half var5 = (StairsBlock__Half)var3.get(HALF);
        boolean var6 = var5 == StairsBlock__Half.TOP;
        if (var4 == Direction.EAST) {
            BlockState var7 = var1.getBlockState(var2.east());
            Block var8 = var7.getBlock();
            if (isStair(var8) && var5 == var7.get(HALF)) {
                Direction var9 = (Direction)var7.get(FACING);
                if (var9 == Direction.NORTH && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    return var6 ? 1 : 2;
                }

                if (var9 == Direction.SOUTH && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    return var6 ? 2 : 1;
                }
            }
        } else if (var4 == Direction.WEST) {
            BlockState var10 = var1.getBlockState(var2.west());
            Block var13 = var10.getBlock();
            if (isStair(var13) && var5 == var10.get(HALF)) {
                Direction var16 = (Direction)var10.get(FACING);
                if (var16 == Direction.NORTH && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    return var6 ? 2 : 1;
                }

                if (var16 == Direction.SOUTH && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    return var6 ? 1 : 2;
                }
            }
        } else if (var4 == Direction.SOUTH) {
            BlockState var11 = var1.getBlockState(var2.south());
            Block var14 = var11.getBlock();
            if (isStair(var14) && var5 == var11.get(HALF)) {
                Direction var17 = (Direction)var11.get(FACING);
                if (var17 == Direction.WEST && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    return var6 ? 2 : 1;
                }

                if (var17 == Direction.EAST && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    return var6 ? 1 : 2;
                }
            }
        } else if (var4 == Direction.NORTH) {
            BlockState var12 = var1.getBlockState(var2.north());
            Block var15 = var12.getBlock();
            if (isStair(var15) && var5 == var12.get(HALF)) {
                Direction var18 = (Direction)var12.get(FACING);
                if (var18 == Direction.WEST && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    return var6 ? 1 : 2;
                }

                if (var18 == Direction.EAST && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    return var6 ? 2 : 1;
                }
            }
        }

        return 0;
    }

    @Environment(EnvType.CLIENT)
    public int getMetadataForInnerStair(WorldView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        Direction var4 = (Direction)var3.get(FACING);
        StairsBlock__Half var5 = (StairsBlock__Half)var3.get(HALF);
        boolean var6 = var5 == StairsBlock__Half.TOP;
        if (var4 == Direction.EAST) {
            BlockState var7 = var1.getBlockState(var2.west());
            Block var8 = var7.getBlock();
            if (isStair(var8) && var5 == var7.get(HALF)) {
                Direction var9 = (Direction)var7.get(FACING);
                if (var9 == Direction.NORTH && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    return var6 ? 1 : 2;
                }

                if (var9 == Direction.SOUTH && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    return var6 ? 2 : 1;
                }
            }
        } else if (var4 == Direction.WEST) {
            BlockState var10 = var1.getBlockState(var2.east());
            Block var13 = var10.getBlock();
            if (isStair(var13) && var5 == var10.get(HALF)) {
                Direction var16 = (Direction)var10.get(FACING);
                if (var16 == Direction.NORTH && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    return var6 ? 2 : 1;
                }

                if (var16 == Direction.SOUTH && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    return var6 ? 1 : 2;
                }
            }
        } else if (var4 == Direction.SOUTH) {
            BlockState var11 = var1.getBlockState(var2.north());
            Block var14 = var11.getBlock();
            if (isStair(var14) && var5 == var11.get(HALF)) {
                Direction var17 = (Direction)var11.get(FACING);
                if (var17 == Direction.WEST && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    return var6 ? 2 : 1;
                }

                if (var17 == Direction.EAST && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    return var6 ? 1 : 2;
                }
            }
        } else if (var4 == Direction.NORTH) {
            BlockState var12 = var1.getBlockState(var2.south());
            Block var15 = var12.getBlock();
            if (isStair(var15) && var5 == var12.get(HALF)) {
                Direction var18 = (Direction)var12.get(FACING);
                if (var18 == Direction.WEST && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    return var6 ? 1 : 2;
                }

                if (var18 == Direction.EAST && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    return var6 ? 2 : 1;
                }
            }
        }

        return 0;
    }

    public boolean isInnerStair(WorldView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        Direction var4 = (Direction)var3.get(FACING);
        StairsBlock__Half var5 = (StairsBlock__Half)var3.get(HALF);
        boolean var6 = var5 == StairsBlock__Half.TOP;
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
            if (isStair(var15) && var5 == var14.get(HALF)) {
                Direction var16 = (Direction)var14.get(FACING);
                if (var16 == Direction.NORTH && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    var12 = 0.5F;
                    var13 = false;
                } else if (var16 == Direction.SOUTH && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    var11 = 0.5F;
                    var13 = false;
                }
            }
        } else if (var4 == Direction.WEST) {
            var10 = 0.5F;
            var12 = 1.0F;
            BlockState var17 = var1.getBlockState(var2.west());
            Block var20 = var17.getBlock();
            if (isStair(var20) && var5 == var17.get(HALF)) {
                Direction var23 = (Direction)var17.get(FACING);
                if (var23 == Direction.NORTH && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    var12 = 0.5F;
                    var13 = false;
                } else if (var23 == Direction.SOUTH && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    var11 = 0.5F;
                    var13 = false;
                }
            }
        } else if (var4 == Direction.SOUTH) {
            var11 = 0.5F;
            var12 = 1.0F;
            BlockState var18 = var1.getBlockState(var2.south());
            Block var21 = var18.getBlock();
            if (isStair(var21) && var5 == var18.get(HALF)) {
                Direction var24 = (Direction)var18.get(FACING);
                if (var24 == Direction.WEST && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    var10 = 0.5F;
                    var13 = false;
                } else if (var24 == Direction.EAST && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    var9 = 0.5F;
                    var13 = false;
                }
            }
        } else if (var4 == Direction.NORTH) {
            BlockState var19 = var1.getBlockState(var2.north());
            Block var22 = var19.getBlock();
            if (isStair(var22) && var5 == var19.get(HALF)) {
                Direction var25 = (Direction)var19.get(FACING);
                if (var25 == Direction.WEST && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    var10 = 0.5F;
                    var13 = false;
                } else if (var25 == Direction.EAST && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    var9 = 0.5F;
                    var13 = false;
                }
            }
        }

        this.setShape(var9, var7, var11, var10, var8, var12);
        return var13;
    }

    public boolean setStepShapeForCollisions(WorldView var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        Direction var4 = (Direction)var3.get(FACING);
        StairsBlock__Half var5 = (StairsBlock__Half)var3.get(HALF);
        boolean var6 = var5 == StairsBlock__Half.TOP;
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
            if (isStair(var15) && var5 == var14.get(HALF)) {
                Direction var16 = (Direction)var14.get(FACING);
                if (var16 == Direction.NORTH && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    var11 = 0.0F;
                    var12 = 0.5F;
                    var13 = true;
                } else if (var16 == Direction.SOUTH && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    var11 = 0.5F;
                    var12 = 1.0F;
                    var13 = true;
                }
            }
        } else if (var4 == Direction.WEST) {
            BlockState var17 = var1.getBlockState(var2.east());
            Block var20 = var17.getBlock();
            if (isStair(var20) && var5 == var17.get(HALF)) {
                var9 = 0.5F;
                var10 = 1.0F;
                Direction var23 = (Direction)var17.get(FACING);
                if (var23 == Direction.NORTH && !isStairSameHalfSameFacing(var1, var2.north(), var3)) {
                    var11 = 0.0F;
                    var12 = 0.5F;
                    var13 = true;
                } else if (var23 == Direction.SOUTH && !isStairSameHalfSameFacing(var1, var2.south(), var3)) {
                    var11 = 0.5F;
                    var12 = 1.0F;
                    var13 = true;
                }
            }
        } else if (var4 == Direction.SOUTH) {
            BlockState var18 = var1.getBlockState(var2.north());
            Block var21 = var18.getBlock();
            if (isStair(var21) && var5 == var18.get(HALF)) {
                var11 = 0.0F;
                var12 = 0.5F;
                Direction var24 = (Direction)var18.get(FACING);
                if (var24 == Direction.WEST && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    var13 = true;
                } else if (var24 == Direction.EAST && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    var9 = 0.5F;
                    var10 = 1.0F;
                    var13 = true;
                }
            }
        } else if (var4 == Direction.NORTH) {
            BlockState var19 = var1.getBlockState(var2.south());
            Block var22 = var19.getBlock();
            if (isStair(var22) && var5 == var19.get(HALF)) {
                Direction var25 = (Direction)var19.get(FACING);
                if (var25 == Direction.WEST && !isStairSameHalfSameFacing(var1, var2.west(), var3)) {
                    var13 = true;
                } else if (var25 == Direction.EAST && !isStairSameHalfSameFacing(var1, var2.east(), var3)) {
                    var9 = 0.5F;
                    var10 = 1.0F;
                    var13 = true;
                }
            }
        }

        if (var13) {
            this.setShape(var9, var7, var11, var10, var8, var12);
        }

        return var13;
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.setBaseShapeForCollisions(var1, var2);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        boolean var7 = this.isInnerStair(var1, var2);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        if (var7 && this.setStepShapeForCollisions(var1, var2)) {
            super.addCollisions(var1, var2, var3, var4, var5, var6);
        }

        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void startMining(World var1, BlockPos var2, PlayerEntity var3) {
        this.baseBlock.startMining(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        this.baseBlock.randomDisplayTick(var1, var2, var3, var4);
    }

    @Override
    public void onBroken(World var1, BlockPos var2, BlockState var3) {
        this.baseBlock.onBroken(var1, var2, var3);
    }

    @Override
    public float getBlastResistance(Entity var1) {
        return this.baseBlock.getBlastResistance(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(WorldView var1, BlockPos var2) {
        return this.baseBlock.getLightColor(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return this.baseBlock.getRenderLayer();
    }

    @Override
    public int getTickRate(World var1) {
        return this.baseBlock.getTickRate(var1);
    }

    @Override
    public Vec3d applyMaterialDrag(World var1, BlockPos var2, Entity var3, Vec3d var4) {
        return this.baseBlock.applyMaterialDrag(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        return this.baseBlock.getOutlineShape(var1, var2);
    }

    @Override
    public boolean canRayTrace() {
        return this.baseBlock.canRayTrace();
    }

    @Override
    public boolean canRayTrace(BlockState var1, boolean var2) {
        return this.baseBlock.canRayTrace(var1, var2);
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return this.baseBlock.canBePlaced(var1, var2);
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        this.neighborChanged(var1, var2, this.baseState, Blocks.AIR);
        this.baseBlock.onAdded(var1, var2, this.baseState);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        this.baseBlock.onRemoved(var1, var2, this.baseState);
    }

    @Override
    public void onSteppedOn(World var1, BlockPos var2, Entity var3) {
        this.baseBlock.onSteppedOn(var1, var2, var3);
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        this.baseBlock.tick(var1, var2, var3, var4);
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        return this.baseBlock.use(var1, var2, this.baseState, var4, Direction.DOWN, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public void onExploded(World var1, BlockPos var2, Explosion var3) {
        this.baseBlock.onExploded(var1, var2, var3);
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return this.baseBlock.getMapColor(this.baseState);
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        BlockState var9 = super.getPlacementState(var1, var2, var3, var4, var5, var6, var7, var8);
        var9 = var9.set(FACING, var8.getHorizontalFacing()).set(SHAPE, StairsBlock__Shape.STRAIGHT);
        return var3 != Direction.DOWN && (var3 == Direction.UP || !(var5 > 0.5))
            ? var9.set(HALF, StairsBlock__Half.BOTTOM)
            : var9.set(HALF, StairsBlock__Half.TOP);
    }

    @Override
    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        HitResult[] var5 = new HitResult[8];
        BlockState var6 = var1.getBlockState(var2);
        int var7 = ((Direction)var6.get(FACING)).getIdHorizontal();
        boolean var8 = var6.get(HALF) == StairsBlock__Half.TOP;
        int[] var9 = ROTATIONS[var7 + (var8 ? 4 : 0)];
        this.isCorner = true;

        for (int var10 = 0; var10 < 8; var10++) {
            this.stairType = var10;

            for (int var14 : var9) {
                if (var14 == var10) {
                }
            }

            var5[var10] = super.rayTrace(var1, var2, var3, var4);
        }

        for (int var24 : var9) {
            var5[var24] = null;
        }

        HitResult var20 = null;
        double var22 = 0.0;

        for (HitResult var16 : var5) {
            if (var16 != null) {
                double var17 = var16.facePos.squaredDistanceTo(var4);
                if (var17 > var22) {
                    var20 = var16;
                    var22 = var17;
                }
            }
        }

        return var20;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        BlockState var2 = this.defaultState().set(HALF, (var1 & 4) > 0 ? StairsBlock__Half.TOP : StairsBlock__Half.BOTTOM);
        switch (var1 & 3) {
            case 0:
                var2 = var2.set(FACING, Direction.EAST);
                break;
            case 1:
                var2 = var2.set(FACING, Direction.WEST);
                break;
            case 2:
                var2 = var2.set(FACING, Direction.SOUTH);
                break;
            case 3:
                var2 = var2.set(FACING, Direction.NORTH);
        }

        return var2;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        byte var2 = 0;
        if (var1.get(HALF) == StairsBlock__Half.TOP) {
            var2 |= 4;
        }

        switch ((Direction)var1.get(FACING)) {
            case NORTH:
                var2 |= 3;
                break;
            case SOUTH:
                var2 |= 2;
                break;
            case WEST:
                var2 |= 1;
                break;
            case EAST:
                var2 |= 0;
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState resolveVirtualProperties(BlockState var1, WorldView var2, BlockPos var3) {
        if (this.isInnerStair(var2, var3)) {
            switch (this.getMetadataForInnerStair(var2, var3)) {
                case 0:
                    var1 = var1.set(SHAPE, StairsBlock__Shape.STRAIGHT);
                    break;
                case 1:
                    var1 = var1.set(SHAPE, StairsBlock__Shape.INNER_RIGHT);
                    break;
                case 2:
                    var1 = var1.set(SHAPE, StairsBlock__Shape.INNER_LEFT);
            }
        } else {
            switch (this.getMetadataForOuterStair(var2, var3)) {
                case 0:
                    var1 = var1.set(SHAPE, StairsBlock__Shape.STRAIGHT);
                    break;
                case 1:
                    var1 = var1.set(SHAPE, StairsBlock__Shape.OUTER_RIGHT);
                    break;
                case 2:
                    var1 = var1.set(SHAPE, StairsBlock__Shape.OUTER_LEFT);
            }
        }

        return var1;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, HALF, SHAPE);
    }
}

