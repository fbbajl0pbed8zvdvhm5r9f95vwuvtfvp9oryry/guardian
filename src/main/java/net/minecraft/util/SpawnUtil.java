package net.minecraft.util;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class SpawnUtil {
    public static <T extends Mob> Optional<T> trySpawnMob(
        EntityType<T> entityType, MobSpawnType spawnType, ServerLevel level, BlockPos pos, int attempts, int i, int j, SpawnUtil.Strategy strategy
    ) {
        BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();

        for (int k = 0; k < attempts; k++) {
            int l = Mth.randomBetweenInclusive(level.random, -i, i);
            int m = Mth.randomBetweenInclusive(level.random, -i, i);
            mutableBlockPos.setWithOffset(pos, l, j, m);
            if (level.getWorldBorder().isWithinBounds(mutableBlockPos) && moveToPossibleSpawnPosition(level, j, mutableBlockPos, strategy)) {
                T mob = (T)entityType.create(level, null, null, null, mutableBlockPos, spawnType, false, false);
                if (mob != null) {
                    if (mob.checkSpawnRules(level, spawnType) && mob.checkSpawnObstruction(level)) {
                        level.addFreshEntityWithPassengers(mob);
                        return Optional.of(mob);
                    }

                    mob.discard();
                }
            }
        }

        return Optional.empty();
    }

    private static boolean moveToPossibleSpawnPosition(ServerLevel level, int i, BlockPos.MutableBlockPos mutableBlockPos, SpawnUtil.Strategy strategy) {
        BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos().set(mutableBlockPos);
        BlockState blockState = level.getBlockState(mutableBlockPos2);

        for (int j = i; j >= -i; j--) {
            mutableBlockPos.move(Direction.DOWN);
            mutableBlockPos2.setWithOffset(mutableBlockPos, Direction.UP);
            BlockState blockState2 = level.getBlockState(mutableBlockPos);
            if (strategy.canSpawnOn(level, mutableBlockPos, blockState2, mutableBlockPos2, blockState)) {
                mutableBlockPos.move(Direction.UP);
                return true;
            }

            blockState = blockState2;
        }

        return false;
    }

    public interface Strategy {
        SpawnUtil.Strategy LEGACY_IRON_GOLEM = (serverLevel, blockPos, blockState, blockPos2, blockState2) -> (
                blockState2.isAir() || blockState2.getMaterial().isLiquid()
            )
            && blockState.getMaterial().isSolidBlocking();
        SpawnUtil.Strategy ON_TOP_OF_COLLIDER = (serverLevel, blockPos, blockState, blockPos2, blockState2) -> blockState2.getCollisionShape(
                    serverLevel, blockPos2
                )
                .isEmpty()
            && Block.isFaceFull(blockState.getCollisionShape(serverLevel, blockPos), Direction.UP);

        boolean canSpawnOn(ServerLevel serverLevel, BlockPos blockPos, BlockState blockState, BlockPos blockPos2, BlockState blockState2);
    }
}

