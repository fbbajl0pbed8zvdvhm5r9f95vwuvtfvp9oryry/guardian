package net.minecraft.block;

import java.util.Arrays;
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
import net.minecraft.item.ItemStack;
import net.minecraft.util.StringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.explosion.Explosion;

public class StairsBlock extends Block {
    public static final DirectionProperty FACING = HorizontalFacingBlock.FACING;
    public static final EnumProperty<StairsBlock.Half> HALF = EnumProperty.of("half", StairsBlock.Half.class);
    public static final EnumProperty<StairsBlock.Shape> SHAPE = EnumProperty.of("shape", StairsBlock.Shape.class);
    private static final int[][] ROTATIONS = new int[][]{{4, 5}, {5, 7}, {6, 7}, {4, 6}, {0, 1}, {1, 3}, {2, 3}, {0, 2}};
    private final Block baseBlock;
    private final BlockState baseState;
    private boolean isCorner;
    private int stairType;

    protected StairsBlock(BlockState blockState) {
        super(blockState.getBlock().material);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(HALF, StairsBlock.Half.BOTTOM).set(SHAPE, StairsBlock.Shape.STRAIGHT));
        this.baseBlock = blockState.getBlock();
        this.baseState = blockState;
        this.setStrength(this.baseBlock.miningTime);
        this.setBlastResistance(this.baseBlock.blastResistance / 3.0F);
        this.setSounds(this.baseBlock.sounds);
        this.setOpacity(255);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public void updateShape(WorldView worldView, BlockPos blockPos) {
        if (this.isCorner) {
            this.setShape(
                0.5F * (this.stairType % 2),
                0.5F * (this.stairType / 4 % 2),
                0.5F * (this.stairType / 2 % 2),
                0.5F + 0.5F * (this.stairType % 2),
                0.5F + 0.5F * (this.stairType / 4 % 2),
                0.5F + 0.5F * (this.stairType / 2 % 2)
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

    public void setBaseShapeForCollisions(WorldView worldView, BlockPos blockPos) {
        if (worldView.getBlockState(blockPos).get(HALF) == StairsBlock.Half.TOP) {
            this.setShape(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }
    }

    public static boolean isStair(Block block) {
        return block instanceof StairsBlock;
    }

    public static boolean isStairSameHalfSameFacing(WorldView worldView, BlockPos blockPos, BlockState blockState) {
        BlockState blockState2 = worldView.getBlockState(blockPos);
        Block block = blockState2.getBlock();
        return isStair(block) && blockState2.get(HALF) == blockState.get(HALF) && blockState2.get(FACING) == blockState.get(FACING);
    }

    public int getMetadataForOuterStair(WorldView worldView, BlockPos blockPos) {
        BlockState blockState = worldView.getBlockState(blockPos);
        Direction direction = blockState.get(FACING);
        StairsBlock.Half half = blockState.get(HALF);
        boolean bl = half == StairsBlock.Half.TOP;
        if (direction == Direction.EAST) {
            BlockState blockState2 = worldView.getBlockState(blockPos.east());
            Block block = blockState2.getBlock();
            if (isStair(block) && half == blockState2.get(HALF)) {
                Direction direction2 = blockState2.get(FACING);
                if (direction2 == Direction.NORTH && !isStairSameHalfSameFacing(worldView, blockPos.south(), blockState)) {
                    return bl ? 1 : 2;
                }

                if (direction2 == Direction.SOUTH && !isStairSameHalfSameFacing(worldView, blockPos.north(), blockState)) {
                    return bl ? 2 : 1;
                }
            }
        } else if (direction == Direction.WEST) {
            BlockState blockState3 = worldView.getBlockState(blockPos.west());
            Block block2 = blockState3.getBlock();
            if (isStair(block2) && half == blockState3.get(HALF)) {
                Direction direction3 = blockState3.get(FACING);
                if (direction3 == Direction.NORTH && !isStairSameHalfSameFacing(worldView, blockPos.south(), blockState)) {
                    return bl ? 2 : 1;
                }

                if (direction3 == Direction.SOUTH && !isStairSameHalfSameFacing(worldView, blockPos.north(), blockState)) {
                    return bl ? 1 : 2;
                }
            }
        } else if (direction == Direction.SOUTH) {
            BlockState blockState4 = worldView.getBlockState(blockPos.south());
            Block block3 = blockState4.getBlock();
            if (isStair(block3) && half == blockState4.get(HALF)) {
                Direction direction4 = blockState4.get(FACING);
                if (direction4 == Direction.WEST && !isStairSameHalfSameFacing(worldView, blockPos.east(), blockState)) {
                    return bl ? 2 : 1;
                }

                if (direction4 == Direction.EAST && !isStairSameHalfSameFacing(worldView, blockPos.west(), blockState)) {
                    return bl ? 1 : 2;
                }
            }
        } else if (direction == Direction.NORTH) {
            BlockState blockState5 = worldView.getBlockState(blockPos.north());
            Block block4 = blockState5.getBlock();
            if (isStair(block4) && half == blockState5.get(HALF)) {
                Direction direction5 = blockState5.get(FACING);
                if (direction5 == Direction.WEST && !isStairSameHalfSameFacing(worldView, blockPos.east(), blockState)) {
                    return bl ? 1 : 2;
                }

                if (direction5 == Direction.EAST && !isStairSameHalfSameFacing(worldView, blockPos.west(), blockState)) {
                    return bl ? 2 : 1;
                }
            }
        }

        return 0;
    }

    public int getMetadataForInnerStair(WorldView worldView, BlockPos blockPos) {
        BlockState blockState = worldView.getBlockState(blockPos);
        Direction direction = blockState.get(FACING);
        StairsBlock.Half half = blockState.get(HALF);
        boolean bl = half == StairsBlock.Half.TOP;
        if (direction == Direction.EAST) {
            BlockState blockState2 = worldView.getBlockState(blockPos.west());
            Block block = blockState2.getBlock();
            if (isStair(block) && half == blockState2.get(HALF)) {
                Direction direction2 = blockState2.get(FACING);
                if (direction2 == Direction.NORTH && !isStairSameHalfSameFacing(worldView, blockPos.north(), blockState)) {
                    return bl ? 1 : 2;
                }

                if (direction2 == Direction.SOUTH && !isStairSameHalfSameFacing(worldView, blockPos.south(), blockState)) {
                    return bl ? 2 : 1;
                }
            }
        } else if (direction == Direction.WEST) {
            BlockState blockState3 = worldView.getBlockState(blockPos.east());
            Block block2 = blockState3.getBlock();
            if (isStair(block2) && half == blockState3.get(HALF)) {
                Direction direction3 = blockState3.get(FACING);
                if (direction3 == Direction.NORTH && !isStairSameHalfSameFacing(worldView, blockPos.north(), blockState)) {
                    return bl ? 2 : 1;
                }

                if (direction3 == Direction.SOUTH && !isStairSameHalfSameFacing(worldView, blockPos.south(), blockState)) {
                    return bl ? 1 : 2;
                }
            }
        } else if (direction == Direction.SOUTH) {
            BlockState blockState4 = worldView.getBlockState(blockPos.north());
            Block block3 = blockState4.getBlock();
            if (isStair(block3) && half == blockState4.get(HALF)) {
                Direction direction4 = blockState4.get(FACING);
                if (direction4 == Direction.WEST && !isStairSameHalfSameFacing(worldView, blockPos.west(), blockState)) {
                    return bl ? 2 : 1;
                }

                if (direction4 == Direction.EAST && !isStairSameHalfSameFacing(worldView, blockPos.east(), blockState)) {
                    return bl ? 1 : 2;
                }
            }
        } else if (direction == Direction.NORTH) {
            BlockState blockState5 = worldView.getBlockState(blockPos.south());
            Block block4 = blockState5.getBlock();
            if (isStair(block4) && half == blockState5.get(HALF)) {
                Direction direction5 = blockState5.get(FACING);
                if (direction5 == Direction.WEST && !isStairSameHalfSameFacing(worldView, blockPos.west(), blockState)) {
                    return bl ? 1 : 2;
                }

                if (direction5 == Direction.EAST && !isStairSameHalfSameFacing(worldView, blockPos.east(), blockState)) {
                    return bl ? 2 : 1;
                }
            }
        }

        return 0;
    }

    public boolean isInnerStair(WorldView worldView, BlockPos blockPos) {
        BlockState blockState = worldView.getBlockState(blockPos);
        Direction direction = blockState.get(FACING);
        StairsBlock.Half half = blockState.get(HALF);
        boolean bl = half == StairsBlock.Half.TOP;
        float f = 0.5F;
        float g = 1.0F;
        if (bl) {
            f = 0.0F;
            g = 0.5F;
        }

        float h = 0.0F;
        float i = 1.0F;
        float j = 0.0F;
        float k = 0.5F;
        boolean bl2 = true;
        if (direction == Direction.EAST) {
            h = 0.5F;
            k = 1.0F;
            BlockState blockState2 = worldView.getBlockState(blockPos.east());
            Block block = blockState2.getBlock();
            if (isStair(block) && half == blockState2.get(HALF)) {
                Direction direction2 = blockState2.get(FACING);
                if (direction2 == Direction.NORTH && !isStairSameHalfSameFacing(worldView, blockPos.south(), blockState)) {
                    k = 0.5F;
                    bl2 = false;
                } else if (direction2 == Direction.SOUTH && !isStairSameHalfSameFacing(worldView, blockPos.north(), blockState)) {
                    j = 0.5F;
                    bl2 = false;
                }
            }
        } else if (direction == Direction.WEST) {
            i = 0.5F;
            k = 1.0F;
            BlockState blockState3 = worldView.getBlockState(blockPos.west());
            Block block2 = blockState3.getBlock();
            if (isStair(block2) && half == blockState3.get(HALF)) {
                Direction direction3 = blockState3.get(FACING);
                if (direction3 == Direction.NORTH && !isStairSameHalfSameFacing(worldView, blockPos.south(), blockState)) {
                    k = 0.5F;
                    bl2 = false;
                } else if (direction3 == Direction.SOUTH && !isStairSameHalfSameFacing(worldView, blockPos.north(), blockState)) {
                    j = 0.5F;
                    bl2 = false;
                }
            }
        } else if (direction == Direction.SOUTH) {
            j = 0.5F;
            k = 1.0F;
            BlockState blockState4 = worldView.getBlockState(blockPos.south());
            Block block3 = blockState4.getBlock();
            if (isStair(block3) && half == blockState4.get(HALF)) {
                Direction direction4 = blockState4.get(FACING);
                if (direction4 == Direction.WEST && !isStairSameHalfSameFacing(worldView, blockPos.east(), blockState)) {
                    i = 0.5F;
                    bl2 = false;
                } else if (direction4 == Direction.EAST && !isStairSameHalfSameFacing(worldView, blockPos.west(), blockState)) {
                    h = 0.5F;
                    bl2 = false;
                }
            }
        } else if (direction == Direction.NORTH) {
            BlockState blockState5 = worldView.getBlockState(blockPos.north());
            Block block4 = blockState5.getBlock();
            if (isStair(block4) && half == blockState5.get(HALF)) {
                Direction direction5 = blockState5.get(FACING);
                if (direction5 == Direction.WEST && !isStairSameHalfSameFacing(worldView, blockPos.east(), blockState)) {
                    i = 0.5F;
                    bl2 = false;
                } else if (direction5 == Direction.EAST && !isStairSameHalfSameFacing(worldView, blockPos.west(), blockState)) {
                    h = 0.5F;
                    bl2 = false;
                }
            }
        }

        this.setShape(h, f, j, i, g, k);
        return bl2;
    }

    public boolean setStepShapeForCollisions(WorldView worldView, BlockPos blockPos) {
        BlockState blockState = worldView.getBlockState(blockPos);
        Direction direction = blockState.get(FACING);
        StairsBlock.Half half = blockState.get(HALF);
        boolean bl = half == StairsBlock.Half.TOP;
        float f = 0.5F;
        float g = 1.0F;
        if (bl) {
            f = 0.0F;
            g = 0.5F;
        }

        float h = 0.0F;
        float i = 0.5F;
        float j = 0.5F;
        float k = 1.0F;
        boolean bl2 = false;
        if (direction == Direction.EAST) {
            BlockState blockState2 = worldView.getBlockState(blockPos.west());
            Block block = blockState2.getBlock();
            if (isStair(block) && half == blockState2.get(HALF)) {
                Direction direction2 = blockState2.get(FACING);
                if (direction2 == Direction.NORTH && !isStairSameHalfSameFacing(worldView, blockPos.north(), blockState)) {
                    j = 0.0F;
                    k = 0.5F;
                    bl2 = true;
                } else if (direction2 == Direction.SOUTH && !isStairSameHalfSameFacing(worldView, blockPos.south(), blockState)) {
                    j = 0.5F;
                    k = 1.0F;
                    bl2 = true;
                }
            }
        } else if (direction == Direction.WEST) {
            BlockState blockState3 = worldView.getBlockState(blockPos.east());
            Block block2 = blockState3.getBlock();
            if (isStair(block2) && half == blockState3.get(HALF)) {
                h = 0.5F;
                i = 1.0F;
                Direction direction3 = blockState3.get(FACING);
                if (direction3 == Direction.NORTH && !isStairSameHalfSameFacing(worldView, blockPos.north(), blockState)) {
                    j = 0.0F;
                    k = 0.5F;
                    bl2 = true;
                } else if (direction3 == Direction.SOUTH && !isStairSameHalfSameFacing(worldView, blockPos.south(), blockState)) {
                    j = 0.5F;
                    k = 1.0F;
                    bl2 = true;
                }
            }
        } else if (direction == Direction.SOUTH) {
            BlockState blockState4 = worldView.getBlockState(blockPos.north());
            Block block3 = blockState4.getBlock();
            if (isStair(block3) && half == blockState4.get(HALF)) {
                j = 0.0F;
                k = 0.5F;
                Direction direction4 = blockState4.get(FACING);
                if (direction4 == Direction.WEST && !isStairSameHalfSameFacing(worldView, blockPos.west(), blockState)) {
                    bl2 = true;
                } else if (direction4 == Direction.EAST && !isStairSameHalfSameFacing(worldView, blockPos.east(), blockState)) {
                    h = 0.5F;
                    i = 1.0F;
                    bl2 = true;
                }
            }
        } else if (direction == Direction.NORTH) {
            BlockState blockState5 = worldView.getBlockState(blockPos.south());
            Block block4 = blockState5.getBlock();
            if (isStair(block4) && half == blockState5.get(HALF)) {
                Direction direction5 = blockState5.get(FACING);
                if (direction5 == Direction.WEST && !isStairSameHalfSameFacing(worldView, blockPos.west(), blockState)) {
                    bl2 = true;
                } else if (direction5 == Direction.EAST && !isStairSameHalfSameFacing(worldView, blockPos.east(), blockState)) {
                    h = 0.5F;
                    i = 1.0F;
                    bl2 = true;
                }
            }
        }

        if (bl2) {
            this.setShape(h, f, j, i, g, k);
        }

        return bl2;
    }

    @Override
    public void addCollisions(World world, BlockPos blockPos, BlockState blockState, Box box, List<Box> list, Entity entity) {
        this.setBaseShapeForCollisions(world, blockPos);
        super.addCollisions(world, blockPos, blockState, box, list, entity);
        boolean bl = this.isInnerStair(world, blockPos);
        super.addCollisions(world, blockPos, blockState, box, list, entity);
        if (bl && this.setStepShapeForCollisions(world, blockPos)) {
            super.addCollisions(world, blockPos, blockState, box, list, entity);
        }

        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        this.baseBlock.randomDisplayTick(world, blockPos, blockState, random);
    }

    @Override
    public void startMining(World world, BlockPos blockPos, PlayerEntity playerEntity) {
        this.baseBlock.startMining(world, blockPos, playerEntity);
    }

    @Override
    public void onBroken(World world, BlockPos blockPos, BlockState blockState) {
        this.baseBlock.onBroken(world, blockPos, blockState);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(WorldView worldView, BlockPos blockPos) {
        return this.baseBlock.getLightColor(worldView, blockPos);
    }

    @Override
    public float getBlastResistance(Entity entity) {
        return this.baseBlock.getBlastResistance(entity);
    }

    @Override
    public int getTickRate(World world) {
        return this.baseBlock.getTickRate(world);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return this.baseBlock.getRenderLayer();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World world, BlockPos blockPos) {
        return this.baseBlock.getOutlineShape(world, blockPos);
    }

    @Override
    public Vec3d applyMaterialDrag(World world, BlockPos blockPos, Entity entity, Vec3d vec3d) {
        return this.baseBlock.applyMaterialDrag(world, blockPos, entity, vec3d);
    }

    @Override
    public boolean canRayTrace() {
        return this.baseBlock.canRayTrace();
    }

    @Override
    public boolean canRayTrace(BlockState blockState, boolean bl) {
        return this.baseBlock.canRayTrace(blockState, bl);
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        return this.baseBlock.canBePlaced(world, blockPos);
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        this.neighborChanged(world, blockPos, this.baseState, Blocks.AIR);
        this.baseBlock.onAdded(world, blockPos, this.baseState);
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        this.baseBlock.onRemoved(world, blockPos, this.baseState);
    }

    @Override
    public void onSteppedOn(World world, BlockPos blockPos, Entity entity) {
        this.baseBlock.onSteppedOn(world, blockPos, entity);
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        this.baseBlock.tick(world, blockPos, blockState, random);
    }

    @Override
    public boolean use(
        World world,
        BlockPos blockPos,
        BlockState blockState,
        PlayerEntity playerEntity,
        InteractionHand interactionHand,
        ItemStack itemStack,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        return this.baseBlock.use(world, blockPos, this.baseState, playerEntity, interactionHand, itemStack, Direction.DOWN, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public void onExploded(World world, BlockPos blockPos, Explosion explosion) {
        this.baseBlock.onExploded(world, blockPos, explosion);
    }

    @Override
    public MapColor getMapColor(BlockState blockState) {
        return this.baseBlock.getMapColor(this.baseState);
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        BlockState blockState = super.getPlacementState(world, blockPos, direction, f, g, h, i, livingEntity);
        blockState = blockState.set(FACING, livingEntity.getHorizontalFacing()).set(SHAPE, StairsBlock.Shape.STRAIGHT);
        return direction != Direction.DOWN && (direction == Direction.UP || !(g > 0.5))
            ? blockState.set(HALF, StairsBlock.Half.BOTTOM)
            : blockState.set(HALF, StairsBlock.Half.TOP);
    }

    @Override
    public HitResult rayTrace(World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
        HitResult[] hitResults = new HitResult[8];
        BlockState blockState = world.getBlockState(blockPos);
        int i = blockState.get(FACING).getIdHorizontal();
        boolean bl = blockState.get(HALF) == StairsBlock.Half.TOP;
        int[] is = ROTATIONS[i + (bl ? 4 : 0)];
        this.isCorner = true;

        for (int j = 0; j < 8; j++) {
            this.stairType = j;
            if (Arrays.binarySearch(is, j) < 0) {
                hitResults[j] = super.rayTrace(world, blockPos, vec3d, vec3d2);
            }
        }

        for (int m : is) {
            hitResults[m] = null;
        }

        HitResult hitResult = null;
        double d = 0.0;

        for (HitResult hitResult2 : hitResults) {
            if (hitResult2 != null) {
                double e = hitResult2.facePos.squaredDistanceTo(vec3d2);
                if (e > d) {
                    hitResult = hitResult2;
                    d = e;
                }
            }
        }

        return hitResult;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        BlockState blockState = this.defaultState().set(HALF, (i & 4) > 0 ? StairsBlock.Half.TOP : StairsBlock.Half.BOTTOM);
        return blockState.set(FACING, Direction.byId(5 - (i & 3)));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        if (blockState.get(HALF) == StairsBlock.Half.TOP) {
            i |= 4;
        }

        return i | 5 - blockState.get(FACING).getId();
    }

    @Override
    public BlockState resolveVirtualProperties(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        if (this.isInnerStair(worldView, blockPos)) {
            switch (this.getMetadataForInnerStair(worldView, blockPos)) {
                case 0:
                    blockState = blockState.set(SHAPE, StairsBlock.Shape.STRAIGHT);
                    break;
                case 1:
                    blockState = blockState.set(SHAPE, StairsBlock.Shape.INNER_RIGHT);
                    break;
                case 2:
                    blockState = blockState.set(SHAPE, StairsBlock.Shape.INNER_LEFT);
            }
        } else {
            switch (this.getMetadataForOuterStair(worldView, blockPos)) {
                case 0:
                    blockState = blockState.set(SHAPE, StairsBlock.Shape.STRAIGHT);
                    break;
                case 1:
                    blockState = blockState.set(SHAPE, StairsBlock.Shape.OUTER_RIGHT);
                    break;
                case 2:
                    blockState = blockState.set(SHAPE, StairsBlock.Shape.OUTER_LEFT);
            }
        }

        return blockState;
    }

    @Override
    public BlockState rotate(BlockState blockState, Block.Rotation rotation) {
        return blockState.getBlock() != this ? blockState : blockState.set(FACING, rotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, Block.Mirror mirror) {
        if (blockState.getBlock() != this) {
            return blockState;
        }

        Direction direction = blockState.get(FACING);
        StairsBlock.Shape shape = blockState.get(SHAPE);
        switch (mirror) {
            case LEFT_RIGHT:
                if (direction.getAxis() == Direction.Axis.Z) {
                    switch (shape) {
                        case INNER_LEFT:
                            return this.rotate(blockState, Block.Rotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.INNER_RIGHT);
                        case INNER_RIGHT:
                            return this.rotate(blockState, Block.Rotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.INNER_LEFT);
                        case OUTER_LEFT:
                            return this.rotate(blockState, Block.Rotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.OUTER_RIGHT);
                        case OUTER_RIGHT:
                            return this.rotate(blockState, Block.Rotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.OUTER_LEFT);
                        default:
                            return this.rotate(blockState, Block.Rotation.CLOCKWISE_180);
                    }
                }
                break;
            case FRONT_BACK:
                if (direction.getAxis() == Direction.Axis.X) {
                    switch (shape) {
                        case INNER_LEFT:
                            return this.rotate(blockState, Block.Rotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.INNER_LEFT);
                        case INNER_RIGHT:
                            return this.rotate(blockState, Block.Rotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.INNER_RIGHT);
                        case OUTER_LEFT:
                            return this.rotate(blockState, Block.Rotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.OUTER_RIGHT);
                        case OUTER_RIGHT:
                            return this.rotate(blockState, Block.Rotation.CLOCKWISE_180).set(SHAPE, StairsBlock.Shape.OUTER_LEFT);
                        case STRAIGHT:
                            return this.rotate(blockState, Block.Rotation.CLOCKWISE_180);
                    }
                }
        }

        return super.mirror(blockState, mirror);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, HALF, SHAPE);
    }

    public enum Half implements StringSerializable {
        TOP("top"),
        BOTTOM("bottom");

        private final String key;

        Half(String string) {
            this.key = string;
        }

        @Override
        public String toString() {
            return this.key;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }

    public enum Shape implements StringSerializable {
        STRAIGHT("straight"),
        INNER_LEFT("inner_left"),
        INNER_RIGHT("inner_right"),
        OUTER_LEFT("outer_left"),
        OUTER_RIGHT("outer_right");

        private final String key;

        Shape(String string) {
            this.key = string;
        }

        @Override
        public String toString() {
            return this.key;
        }

        @Override
        public String serializeToString() {
            return this.key;
        }
    }
}

