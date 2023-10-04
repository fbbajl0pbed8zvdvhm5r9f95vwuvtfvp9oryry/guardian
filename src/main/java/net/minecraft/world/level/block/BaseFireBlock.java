package net.minecraft.world.level.block;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class BaseFireBlock extends Block {
    private static final int SECONDS_ON_FIRE = 8;
    private final float fireDamage;
    protected static final float AABB_OFFSET = 1.0F;
    protected static final VoxelShape DOWN_AABB = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);

    public BaseFireBlock(BlockBehaviour.Properties properties, float f) {
        super(properties);
        this.fireDamage = f;
    }

    protected abstract MapCodec<? extends BaseFireBlock> codec();

    public BlockState getStateForPlacement(BlockPlaceContext blockPlaceContext) {
        return getState(blockPlaceContext.getLevel(), blockPlaceContext.getClickedPos());
    }

    public static BlockState getState(BlockGetter blockGetter, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.below();
        BlockState blockState = blockGetter.getBlockState(blockPos2);
        return SoulFireBlock.canSurviveOnBlock(blockState) ? Blocks.SOUL_FIRE.defaultBlockState() : ((FireBlock)Blocks.FIRE).getStateForPlacement(blockGetter, blockPos);
    }

    public VoxelShape getShape(BlockState blockState, BlockGetter blockGetter, BlockPos blockPos, CollisionContext collisionContext) {
        return DOWN_AABB;
    }

    public void animateTick(BlockState blockState, Level level, BlockPos blockPos, RandomSource randomSource) {
        if (randomSource.nextInt(24) == 0) {
            level.playLocalSound((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 1.0F + randomSource.nextFloat(), randomSource.nextFloat() * 0.7F + 0.3F, false);
        }

        BlockPos blockPos2 = blockPos.below();
        BlockState blockState2 = level.getBlockState(blockPos2);
        int x;
        double y;
        double z;
        double ab;
        if (!this.canBurn(blockState2) && !blockState2.isFaceSturdy(level, blockPos2, Direction.UP)) {
            if (this.canBurn(level.getBlockState(blockPos.west()))) {
                for(x = 0; x < 2; ++x) {
                    y = (double)blockPos.getX() + randomSource.nextDouble() * 0.10000000149011612;
                    z = (double)blockPos.getY() + randomSource.nextDouble();
                    ab = (double)blockPos.getZ() + randomSource.nextDouble();
                    level.addParticle(ParticleTypes.LARGE_SMOKE, y, z, ab, 0.0, 0.0, 0.0);
                }
            }

            if (this.canBurn(level.getBlockState(blockPos.east()))) {
                for(x = 0; x < 2; ++x) {
                    y = (double)(blockPos.getX() + 1) - randomSource.nextDouble() * 0.10000000149011612;
                    z = (double)blockPos.getY() + randomSource.nextDouble();
                    ab = (double)blockPos.getZ() + randomSource.nextDouble();
                    level.addParticle(ParticleTypes.LARGE_SMOKE, y, z, ab, 0.0, 0.0, 0.0);
                }
            }

            if (this.canBurn(level.getBlockState(blockPos.north()))) {
                for(x = 0; x < 2; ++x) {
                    y = (double)blockPos.getX() + randomSource.nextDouble();
                    z = (double)blockPos.getY() + randomSource.nextDouble();
                    ab = (double)blockPos.getZ() + randomSource.nextDouble() * 0.10000000149011612;
                    level.addParticle(ParticleTypes.LARGE_SMOKE, y, z, ab, 0.0, 0.0, 0.0);
                }
            }

            if (this.canBurn(level.getBlockState(blockPos.south()))) {
                for(x = 0; x < 2; ++x) {
                    y = (double)blockPos.getX() + randomSource.nextDouble();
                    z = (double)blockPos.getY() + randomSource.nextDouble();
                    ab = (double)(blockPos.getZ() + 1) - randomSource.nextDouble() * 0.10000000149011612;
                    level.addParticle(ParticleTypes.LARGE_SMOKE, y, z, ab, 0.0, 0.0, 0.0);
                }
            }

            if (this.canBurn(level.getBlockState(blockPos.above()))) {
                for(x = 0; x < 2; ++x) {
                    y = (double)blockPos.getX() + randomSource.nextDouble();
                    z = (double)(blockPos.getY() + 1) - randomSource.nextDouble() * 0.10000000149011612;
                    ab = (double)blockPos.getZ() + randomSource.nextDouble();
                    level.addParticle(ParticleTypes.LARGE_SMOKE, y, z, ab, 0.0, 0.0, 0.0);
                }
            }
        } else {
            for(x = 0; x < 3; ++x) {
                y = (double)blockPos.getX() + randomSource.nextDouble();
                z = (double)blockPos.getY() + randomSource.nextDouble() * 0.5 + 0.5;
                ab = (double)blockPos.getZ() + randomSource.nextDouble();
                level.addParticle(ParticleTypes.LARGE_SMOKE, y, z, ab, 0.0, 0.0, 0.0);
            }
        }

    }

    protected abstract boolean canBurn(BlockState var1);

    public void entityInside(BlockState blockState, Level level, BlockPos blockPos, Entity entity) {
        if (!entity.fireImmune()) {
            entity.setRemainingFireTicks(entity.getRemainingFireTicks() + 1);
            if (entity.getRemainingFireTicks() == 0) {
                entity.setSecondsOnFire(8);
            }
        }

        entity.hurt(level.damageSources().inFire(), this.fireDamage);
        super.entityInside(blockState, level, blockPos, entity);
    }

    public void onPlace(BlockState blockState, Level level, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (!blockState2.is(blockState.getBlock())) {
            if (inPortalDimension(level)) {
                Optional<PortalShape> optional = PortalShape.findEmptyPortalShape(level, blockPos, Direction.Axis.X);
                if (optional.isPresent()) {
                    ((PortalShape)optional.get()).createPortalBlocks();
                    return;
                }
            }

            if (!blockState.canSurvive(level, blockPos)) {
                level.removeBlock(blockPos, false);
            }

        }
    }

    private static boolean inPortalDimension(Level level) {
        return level.dimension() == Level.OVERWORLD || level.dimension() == Level.NETHER;
    }

    protected void spawnDestroyParticles(Level level, Player player, BlockPos blockPos, BlockState blockState) {
    }

    public BlockState playerWillDestroy(Level level, BlockPos blockPos, BlockState blockState, Player player) {
        if (!level.isClientSide()) {
            level.levelEvent((Player)null, 1009, blockPos, 0);
        }

        return super.playerWillDestroy(level, blockPos, blockState, player);
    }

    public static boolean canBePlacedAt(Level level, BlockPos blockPos, Direction direction) {
        BlockState blockState = level.getBlockState(blockPos);
        if (!blockState.isAir()) {
            return false;
        } else {
            return getState(level, blockPos).canSurvive(level, blockPos) || isPortal(level, blockPos, direction);
        }
    }

    private static boolean isPortal(Level level, BlockPos blockPos, Direction direction) {
        if (!inPortalDimension(level)) {
            return false;
        } else {
            BlockPos.MutableBlockPos mutableBlockPos = blockPos.mutable();
            boolean bl = false;
            Direction[] var5 = Direction.values();
            int var6 = var5.length;

            for(int var7 = 0; var7 < var6; ++var7) {
                Direction direction2 = var5[var7];
                if (level.getBlockState(mutableBlockPos.set(blockPos).move(direction2)).is(Blocks.OBSIDIAN)) {
                    bl = true;
                    break;
                }
            }

            if (!bl) {
                return false;
            } else {
                Direction.Axis axis = direction.getAxis().isHorizontal() ? direction.getCounterClockWise().getAxis() : Direction.Plane.HORIZONTAL.getRandomAxis(level.random);
                return PortalShape.findEmptyPortalShape(level, blockPos, axis).isPresent();
            }
        }
    }
}

