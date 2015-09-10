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
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;

public class EndRodBlock extends FacingBlock {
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
    public Box getCollisionShape(BlockState blockState, World world, BlockPos blockPos) {
        Direction direction = blockState.get(FACING);
        float f = 0.4375F;
        float g = 0.5625F;
        if (direction == Direction.EAST || direction == Direction.WEST) {
            return new Box(blockPos.getX() + 0, blockPos.getY() + f, blockPos.getZ() + f, blockPos.getX() + 1, blockPos.getY() + g, blockPos.getZ() + g);
        } else {
            return direction != Direction.SOUTH && direction != Direction.NORTH
                ? new Box(blockPos.getX() + f, blockPos.getY() + 0, blockPos.getZ() + f, blockPos.getX() + g, blockPos.getY() + 1, blockPos.getZ() + g)
                : new Box(blockPos.getX() + f, blockPos.getY() + f, blockPos.getZ() + 0, blockPos.getX() + g, blockPos.getY() + g, blockPos.getZ() + 1);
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

    @Override
    public HitResult rayTrace(BlockState blockState, World world, BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2) {
        Direction direction = blockState.get(FACING);
        float f = 0.375F;
        float g = 0.625F;
        if (direction == Direction.EAST || direction == Direction.WEST) {
            this.setShape(new Box(0.0, f, f, 1.0, g, g));
        } else if (direction != Direction.SOUTH && direction != Direction.NORTH) {
            this.setShape(new Box(f, 0.0, f, g, 1.0, g));
        } else {
            this.setShape(new Box(f, f, 0.0, g, g, 1.0));
        }

        return super.rayTrace(blockState, world, blockPos, vec3d, vec3d2);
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

