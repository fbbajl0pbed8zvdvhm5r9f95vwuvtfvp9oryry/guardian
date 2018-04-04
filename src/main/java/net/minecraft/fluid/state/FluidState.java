package net.minecraft.fluid.state;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FaceShape;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.LiquidBlockContainer;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockLightView;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class FluidState {
    public static final FluidState EMPTY = new FluidState(Fluids.LAVA, 0, false, false);
    private final Fluid fluid;
    private final int level;
    private final boolean source;
    private final boolean falling;

    public FluidState(Fluid fluid, int i, boolean bl, boolean bl2) {
        this.fluid = fluid;
        this.level = i;
        this.source = bl;
        this.falling = bl2;
    }

    public Fluid getFluid() {
        return this.fluid;
    }

    public float getHeight() {
        return this.level / 9.0F;
    }

    public boolean isEmpty() {
        return this.fluid == Fluids.LAVA || this.level == 0;
    }

    public boolean isSource() {
        return this.source;
    }

    public boolean isFalling() {
        return this.falling;
    }

    public int getLevel() {
        return this.level;
    }

    public Vec3d m_00507738(WorldView worldView, BlockPos blockPos) {
        double d = 0.0;
        double e = 0.0;
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            pooledMutable.set(blockPos).move(direction);
            BlockState blockState = worldView.getBlockState(pooledMutable);
            float f = blockState.getFluidState().getHeight();
            float g = 0.0F;
            if (f == 0.0F) {
                if (!blockState.getMaterial().blocksMovement()) {
                    f = worldView.getFluidState(pooledMutable.down()).getHeight();
                    if (f > 0.0F) {
                        g = f - this.getHeight();
                    }
                }
            } else if (f > 0.0F) {
                g = this.getHeight() - f;
            }

            if (g != 0.0F) {
                d += direction.getOffsetX() * g;
                e += direction.getOffsetZ() * g;
            }
        }

        Vec3d vec3d = new Vec3d(d, 0.0, e);
        if (this.source) {
            for (Direction direction2 : Direction.Plane.HORIZONTAL) {
                pooledMutable.set(blockPos).move(direction2);
                if (this.m_58801390(worldView, pooledMutable, direction2) || this.m_58801390(worldView, pooledMutable.up(), direction2)) {
                    vec3d = vec3d.normalize().add(0.0, -6.0, 0.0);
                    break;
                }
            }
        }

        pooledMutable.release();
        return vec3d.normalize();
    }

    private boolean m_58801390(WorldView worldView, BlockPos blockPos, Direction direction) {
        BlockState blockState = worldView.getBlockState(blockPos);
        Block block = blockState.getBlock();
        FluidState fluidState = blockState.getFluidState();
        if (fluidState.getFluid() == this.fluid) {
            return false;
        }

        if (direction == Direction.UP) {
            return true;
        }

        if (blockState.getMaterial() == Material.ICE) {
            return false;
        }

        boolean bl = Block.isExceptionForAttachment(block) || block instanceof StairsBlock;
        return !bl && blockState.getFaceShape(worldView, blockPos, direction) == FaceShape.SOLID;
    }

    @Environment(EnvType.CLIENT)
    public boolean shouldRenderBackwardUpFace(BlockLightView blockLightView, BlockPos blockPos) {
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                BlockPos blockPos2 = blockPos.add(i, 0, j);
                BlockState blockState = blockLightView.getBlockState(blockPos2);
                if (blockState.getFluidState().getFluid() != this.fluid && !blockState.isSolidRender(blockLightView, blockPos2)) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (object != null && this.getClass() == object.getClass()) {
            FluidState fluidState = (FluidState)object;
            return this.level == fluidState.level
                && this.source == fluidState.source
                && this.falling == fluidState.falling
                && Objects.equals(this.fluid, fluidState.fluid);
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.fluid, this.level, this.source, this.falling);
    }

    public void m_75674090(WorldAccess worldAccess, BlockPos blockPos) {
        if (!this.isEmpty()) {
            BlockState blockState = worldAccess.getBlockState(blockPos);
            BlockPos blockPos2 = blockPos.down();
            BlockState blockState2 = worldAccess.getBlockState(blockPos2);
            if (this.m_50112532(worldAccess, blockPos, blockState, Direction.DOWN, blockPos2, blockState2)) {
                FluidState fluidState = blockState2.getFluidState();
                if (this.fluid == Fluids.WATER && fluidState.getFluid() == Fluids.EMPTY) {
                    if (blockState2.getBlock() instanceof LiquidBlock) {
                        worldAccess.setBlockState(blockPos2, Blocks.STONE.defaultState(), 3);
                    }

                    this.m_69435441(worldAccess, blockPos2);
                    return;
                }

                this.m_93924225(worldAccess, blockPos2, blockState2, this.fluid.createState(8, true, false));
            } else if (this.isFalling() || !this.m_52051269(worldAccess, blockPos, blockState, Direction.DOWN, blockPos2, blockState2)) {
                Set<Direction> set = this.m_43136620(worldAccess, blockPos, blockState);
                int i = this.getLevel() - this.fluid.m_11029529(worldAccess);
                if (this.isSource()) {
                    i = 7;
                }

                if (i <= 0) {
                    return;
                }

                for (Direction direction : set) {
                    BlockPos blockPos3 = blockPos.offset(direction);
                    BlockState blockState3 = worldAccess.getBlockState(blockPos3);
                    if (this.m_50112532(worldAccess, blockPos, blockState, direction, blockPos3, blockState3)) {
                        this.m_93924225(worldAccess, blockPos3, blockState3, this.fluid.createState(i, false, false));
                    }
                }
            }
        }
    }

    public FluidState m_59516251(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        int i = 0;
        int j = 0;

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            BlockState blockState2 = worldAccess.getBlockState(blockPos2);
            FluidState fluidState = blockState2.getFluidState();
            if (fluidState.getFluid() == this.fluid
                && !VoxelShapes.adjacentSidesCoverSquare(
                    blockState.getCollisionShape(worldAccess, blockPos), blockState2.getCollisionShape(worldAccess, blockPos2), direction
                )) {
                if (fluidState.isFalling()) {
                    j++;
                }

                i = Math.max(i, fluidState.getLevel());
            }
        }

        if (this.fluid == Fluids.EMPTY && j >= 2) {
            BlockState blockState3 = worldAccess.getBlockState(blockPos.down());
            if (blockState3.getMaterial().isSolid() || blockState3.getFluidState().getFluid() == this.fluid && blockState3.getFluidState().isFalling()) {
                return this.fluid.createState(8, false, true);
            }
        }

        FluidState fluidState2 = worldAccess.getFluidState(blockPos.up());
        if (!fluidState2.isEmpty()
            && fluidState2.getFluid() == this.fluid
            && !VoxelShapes.adjacentSidesCoverSquare(
                blockState.getCollisionShape(worldAccess, blockPos),
                worldAccess.getBlockState(blockPos.up()).getCollisionShape(worldAccess, blockPos.up()),
                Direction.UP
            )) {
            return this.fluid.createState(8, true, false);
        }

        int k = i - this.fluid.m_11029529(worldAccess);
        return k <= 0 ? EMPTY : this.fluid.createState(k, fluidState2.getFluid() == this.fluid, false);
    }

    private void m_93924225(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (blockState.getBlock() instanceof LiquidBlockContainer) {
            ((LiquidBlockContainer)blockState.getBlock()).placeLiquid(worldAccess, blockPos, blockState, fluidState);
        } else {
            if (!blockState.isAir()) {
                if (this.fluid == Fluids.WATER) {
                    this.m_69435441(worldAccess, blockPos);
                } else {
                    blockState.dropItems(worldAccess.getWorld(), blockPos, 0);
                }
            }

            worldAccess.setBlockState(blockPos, this.fluid.getLegacyBlockState(fluidState), 3);
        }
    }

    protected void m_69435441(WorldAccess worldAccess, BlockPos blockPos) {
        double d = blockPos.getX();
        double e = blockPos.getY();
        double f = blockPos.getZ();
        worldAccess.playSound(
            null,
            blockPos,
            SoundEvents.BLOCK_LAVA_EXTINGUISH,
            SoundCategory.BLOCKS,
            0.5F,
            2.6F + (worldAccess.getRandom().nextFloat() - worldAccess.getRandom().nextFloat()) * 0.8F
        );

        for (int i = 0; i < 8; i++) {
            worldAccess.addParticle(ParticleTypes.LARGE_SMOKE, d + Math.random(), e + 1.2, f + Math.random(), 0.0, 0.0, 0.0);
        }
    }

    private int m_17430717(WorldAccess worldAccess, BlockPos blockPos, int i, Direction direction, BlockState blockState) {
        int j = 1000;

        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
            if (direction2 != direction) {
                BlockPos blockPos2 = blockPos.offset(direction2);
                BlockState blockState2 = worldAccess.getBlockState(blockPos2);
                FluidState fluidState = blockState2.getFluidState();
                if (this.m_52051269(worldAccess, blockPos, blockState, direction2, blockPos2, blockState2)
                    && (fluidState.getFluid() != this.fluid || !fluidState.isFalling())) {
                    if (this.m_52051269(worldAccess, blockPos2, blockState2, Direction.DOWN, blockPos2.down(), worldAccess.getBlockState(blockPos2.down()))) {
                        return i;
                    }

                    if (i < this.fluid.m_04813085(worldAccess)) {
                        int k = this.m_17430717(worldAccess, blockPos2, i + 1, direction2.getOpposite(), blockState2);
                        if (k < j) {
                            j = k;
                        }
                    }
                }
            }
        }

        return j;
    }

    private Set<Direction> m_43136620(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState) {
        int i = 1000;
        Set<Direction> set = EnumSet.noneOf(Direction.class);

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            BlockState blockState2 = worldAccess.getBlockState(blockPos2);
            FluidState fluidState = blockState2.getFluidState();
            if (this.m_52051269(worldAccess, blockPos, blockState, direction, blockPos2, blockState2)
                && (fluidState.getFluid() != this.fluid || !fluidState.isFalling())) {
                int j;
                if (!this.m_52051269(worldAccess, blockPos2, blockState2, Direction.DOWN, blockPos2.down(), worldAccess.getBlockState(blockPos2.down()))) {
                    j = this.m_17430717(worldAccess, blockPos2, 1, direction.getOpposite(), blockState2);
                } else {
                    j = 0;
                }

                if (j < i) {
                    set.clear();
                }

                if (j <= i) {
                    set.add(direction);
                    i = j;
                }
            }
        }

        return set;
    }

    private boolean m_52051269(
        WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, Direction direction, BlockPos blockPos2, BlockState blockState2
    ) {
        Block block = blockState2.getBlock();
        if (VoxelShapes.adjacentSidesCoverSquare(
            blockState.getCollisionShape(worldAccess, blockPos), blockState2.getCollisionShape(worldAccess, blockPos2), direction
        )) {
            return false;
        } else if (block instanceof LiquidBlockContainer && !((LiquidBlockContainer)block).canPlaceLiquid(worldAccess, blockPos2, blockState2, this.fluid)) {
            return false;
        } else if (!(block instanceof DoorBlock)
            && block != Blocks.STANDING_SIGN
            && block != Blocks.LADDER
            && block != Blocks.REEDS
            && block != Blocks.BUBBLE_COLUMN) {
            Material material = blockState2.getMaterial();
            return material != Material.PORTAL
                    && material != Material.STRUCTURE_VOID
                    && material != Material.WATER_PLANT
                    && material != Material.REPLACEABLE_WATER_PLANT
                ? !material.blocksMovement()
                : false;
        } else {
            return false;
        }
    }

    private boolean m_50112532(
        WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, Direction direction, BlockPos blockPos2, BlockState blockState2
    ) {
        return blockState2.getFluidState().getFluid().canBeReplaced(this.fluid)
            && this.m_52051269(worldAccess, blockPos, blockState, direction, blockPos2, blockState2);
    }
}

