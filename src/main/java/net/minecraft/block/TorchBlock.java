package net.minecraft.block;

import com.google.common.base.Predicate;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TorchBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", new Predicate<Direction>() {
        public boolean apply(@Nullable Direction direction) {
            return direction != Direction.DOWN;
        }
    });
    protected static final Box FLOOR_SHAPE = new Box(0.4F, 0.0, 0.4F, 0.6F, 0.6F, 0.6F);
    protected static final Box NORTH_SHAPE = new Box(0.35F, 0.2F, 0.7F, 0.65F, 0.8F, 1.0);
    protected static final Box SOUTH_SHAPE = new Box(0.35F, 0.2F, 0.0, 0.65F, 0.8F, 0.3F);
    protected static final Box WEST_SHAPE = new Box(0.7F, 0.2F, 0.35F, 1.0, 0.8F, 0.65F);
    protected static final Box EAST_SHAPE = new Box(0.0, 0.2F, 0.35F, 0.3F, 0.8F, 0.65F);

    protected TorchBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.UP));
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        switch ((Direction)blockState.get(FACING)) {
            case EAST:
                return EAST_SHAPE;
            case WEST:
                return WEST_SHAPE;
            case SOUTH:
                return SOUTH_SHAPE;
            case NORTH:
                return NORTH_SHAPE;
            default:
                return FLOOR_SHAPE;
        }
    }

    @Nullable
    @Override
    public Box getCollisionShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        return EMPTY_BLOCK_SHAPE;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    private boolean canSitOnTop(World world, BlockPos blockPos) {
        if (world.getBlockState(blockPos).isFullBlock()) {
            return true;
        }

        Block block = world.getBlockState(blockPos).getBlock();
        return block instanceof FenceBlock || block == Blocks.GLASS || block == Blocks.COBBLESTONE_WALL || block == Blocks.STAINED_GLASS;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        for (Direction direction : FACING.values()) {
            if (this.canAttach(world, blockPos, direction)) {
                return true;
            }
        }

        return false;
    }

    private boolean canAttach(World world, BlockPos blockPos, Direction direction) {
        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        BlockState blockState = world.getBlockState(blockPos2);
        Block block = blockState.getBlock();
        FaceShape faceShape = blockState.getFaceShape(world, blockPos2, direction);
        if (direction.equals(Direction.UP) && this.canSitOnTop(world, blockPos2)) {
            return true;
        } else {
            return direction != Direction.UP && direction != Direction.DOWN ? !this.m_09406388(block) && faceShape == FaceShape.SOLID : false;
        }
    }

    private boolean m_09406388(Block block) {
        return block instanceof ShulkerBoxBlock
            || block instanceof AbstractLeavesBlock
            || block == Blocks.BARRIER
            || block == Blocks.BEACON
            || block == Blocks.CAULDRON
            || block == Blocks.END_GATEWAY
            || block == Blocks.GLASS
            || block == Blocks.GLOWSTONE
            || block == Blocks.ICE
            || block == Blocks.PISTON
            || block == Blocks.SEA_LANTERN
            || block == Blocks.STAINED_GLASS
            || block == Blocks.TNT;
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        if (this.canAttach(world, blockPos, direction)) {
            return this.defaultState().set(FACING, direction);
        }

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (this.canAttach(world, blockPos, direction2)) {
                return this.defaultState().set(FACING, direction2);
            }
        }

        return this.defaultState();
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
        this.canSurviveOrBreak(world, blockPos, blockState);
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        this.tryBreak(world, blockPos, blockState);
    }

    protected boolean tryBreak(World world, BlockPos blockPos, BlockState blockState) {
        if (!this.canSurviveOrBreak(world, blockPos, blockState)) {
            return true;
        }

        Direction direction = blockState.get(FACING);
        Direction.Axis axis = direction.getAxis();
        Direction direction2 = direction.getOpposite();
        BlockPos blockPos2 = blockPos.offset(direction2);
        boolean bl = false;
        if (axis.isHorizontal() && world.getBlockState(blockPos2).getFaceShape(world, blockPos2, direction) != FaceShape.SOLID) {
            bl = true;
        } else if (axis.isVertical() && !this.canSitOnTop(world, blockPos2)) {
            bl = true;
        }

        if (bl) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
            return true;
        } else {
            return false;
        }
    }

    protected boolean canSurviveOrBreak(World world, BlockPos blockPos, BlockState blockState) {
        if (blockState.getBlock() == this && this.canAttach(world, blockPos, blockState.get(FACING))) {
            return true;
        }

        if (world.getBlockState(blockPos).getBlock() == this) {
            this.dropItems(world, blockPos, blockState, 0);
            world.removeBlock(blockPos);
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        Direction direction = blockState.get(FACING);
        double d = blockPos.getX() + 0.5;
        double e = blockPos.getY() + 0.7;
        double f = blockPos.getZ() + 0.5;
        double g = 0.22;
        double h = 0.27;
        if (direction.getAxis().isHorizontal()) {
            Direction direction2 = direction.getOpposite();
            world.addParticle(ParticleType.SMOKE_NORMAL, d + 0.27 * direction2.getOffsetX(), e + 0.22, f + 0.27 * direction2.getOffsetZ(), 0.0, 0.0, 0.0);
            world.addParticle(ParticleType.FLAME, d + 0.27 * direction2.getOffsetX(), e + 0.22, f + 0.27 * direction2.getOffsetZ(), 0.0, 0.0, 0.0);
        } else {
            world.addParticle(ParticleType.SMOKE_NORMAL, d, e, f, 0.0, 0.0, 0.0);
            world.addParticle(ParticleType.FLAME, d, e, f, 0.0, 0.0, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        BlockState blockState = this.defaultState();
        switch (i) {
            case 1:
                blockState = blockState.set(FACING, Direction.EAST);
                break;
            case 2:
                blockState = blockState.set(FACING, Direction.WEST);
                break;
            case 3:
                blockState = blockState.set(FACING, Direction.SOUTH);
                break;
            case 4:
                blockState = blockState.set(FACING, Direction.NORTH);
                break;
            case 5:
            default:
                blockState = blockState.set(FACING, Direction.UP);
        }

        return blockState;
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        int i = 0;
        switch ((Direction)blockState.get(FACING)) {
            case EAST:
                i |= 1;
                break;
            case WEST:
                i |= 2;
                break;
            case SOUTH:
                i |= 3;
                break;
            case NORTH:
                i |= 4;
                break;
            case DOWN:
            case UP:
            default:
                i |= 5;
        }

        return i;
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }

    @Override
    public FaceShape getFaceShape(WorldView worldView, BlockState blockState, BlockPos blockPos, Direction direction) {
        return FaceShape.UNDEFINED;
    }
}

