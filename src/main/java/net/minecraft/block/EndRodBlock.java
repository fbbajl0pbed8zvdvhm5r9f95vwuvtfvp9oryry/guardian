package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class EndRodBlock extends FacingBlock {
    protected static final Box SHAPE_Y = new Box(0.375, 0.0, 0.375, 0.625, 1.0, 0.625);
    protected static final Box SHAPE_Z = new Box(0.375, 0.375, 0.0, 0.625, 0.625, 1.0);
    protected static final Box SHAPE_X = new Box(0.0, 0.375, 0.375, 1.0, 0.625, 0.625);

    protected EndRodBlock() {
        super(Material.DECORATION);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.UP));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.set(FACING, blockMirror.apply(blockState.get(FACING)));
    }

    @Override
    public Box getShape(BlockState blockState, WorldView worldView, BlockPos blockPos) {
        switch (blockState.get(FACING).getAxis()) {
            case X:
            default:
                return SHAPE_X;
            case Z:
                return SHAPE_Z;
            case Y:
                return SHAPE_Y;
        }
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return false;
    }

    @Override
    public boolean isCube(BlockState blockState) {
        return false;
    }

    @Override
    public boolean canBePlaced(World world, BlockPos blockPos) {
        for (Direction direction : FACING.values()) {
            if (this.isSupported(world, blockPos, direction)) {
                return true;
            }
        }

        return false;
    }

    private boolean isSupported(World world, BlockPos blockPos, Direction direction) {
        return true;
    }

    @Override
    public BlockState getPlacementState(World world, BlockPos blockPos, Direction direction, float f, float g, float h, int i, LivingEntity livingEntity) {
        BlockState blockState = world.getBlockState(blockPos.offset(direction.getOpposite()));
        if (blockState.getBlock() == Blocks.END_ROD) {
            Direction direction2 = blockState.get(FACING);
            if (direction2 == direction) {
                return this.defaultState().set(FACING, direction.getOpposite());
            }
        }

        return this.defaultState().set(FACING, direction);
    }

    @Override
    public void onAdded(World world, BlockPos blockPos, BlockState blockState) {
    }

    @Override
    public void neighborChanged(World world, BlockPos blockPos, BlockState blockState, Block block) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        Direction direction = blockState.get(FACING);
        double d = blockPos.getX() + 0.55 - random.nextFloat() * 0.1F;
        double e = blockPos.getY() + 0.55 - random.nextFloat() * 0.1F;
        double f = blockPos.getZ() + 0.55 - random.nextFloat() * 0.1F;
        double g = 0.4F - (random.nextFloat() + random.nextFloat()) * 0.4F;
        if (random.nextInt(5) == 0) {
            world.addParticle(
                ParticleType.END_ROD,
                d + direction.getOffsetX() * g,
                e + direction.getOffsetY() * g,
                f + direction.getOffsetZ() * g,
                random.nextGaussian() * 0.005,
                random.nextGaussian() * 0.005,
                random.nextGaussian() * 0.005
            );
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
        return blockState.set(FACING, Direction.byId(i));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(FACING).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.NORMAL;
    }
}

