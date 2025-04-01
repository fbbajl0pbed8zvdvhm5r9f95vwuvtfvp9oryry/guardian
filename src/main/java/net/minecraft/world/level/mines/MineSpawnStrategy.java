package net.minecraft.world.level.mines;

import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

public enum MineSpawnStrategy implements StringRepresentable {
    SURFACE("surface", serverLevel -> {
        BlockPos blockPos = serverLevel.getSharedSpawnPos();
        serverLevel.getBlockState(blockPos);
        int i = serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockPos);
        return blockPos.atY(i).getBottomCenter();
    }),
    CAVE("cave", serverLevel -> {
        BlockPos blockPos = serverLevel.getSharedSpawnPos();
        int i = serverLevel.getMinY();
        int j = serverLevel.getMaxY();
        BlockPos blockPos2 = blockPos.atY((i + j) / 2);
        BlockPos.MutableBlockPos mutableBlockPos = blockPos2.mutable();

        while (mutableBlockPos.getY() > i && !isValidSpawn(serverLevel, mutableBlockPos)) {
            mutableBlockPos.move(Direction.DOWN);
        }

        if (mutableBlockPos.getY() > i) {
            return mutableBlockPos.getBottomCenter();
        }

        mutableBlockPos.set(blockPos2);

        while (mutableBlockPos.getY() < j && !isValidSpawn(serverLevel, mutableBlockPos)) {
            mutableBlockPos.move(Direction.UP);
        }

        return mutableBlockPos.getY() < j ? mutableBlockPos.getBottomCenter() : blockPos2.getBottomCenter();
    });

    public static final Codec<MineSpawnStrategy> CODEC = StringRepresentable.fromEnum(MineSpawnStrategy::values);
    private final String id;
    private final Function<ServerLevel, Vec3> spawn;

    MineSpawnStrategy(final String string, final Function<ServerLevel, Vec3> function) {
        this.id = string;
        this.spawn = function;
    }

    public Vec3 getSpawnPosition(ServerLevel serverLevel) {
        return this.spawn.apply(serverLevel);
    }

    private static boolean isValidSpawn(ServerLevel serverLevel, BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.below();
        return serverLevel.getBlockState(blockPos).getCollisionShape(serverLevel, blockPos).isEmpty()
            && serverLevel.getBlockState(blockPos2).isFaceSturdy(serverLevel, blockPos2, Direction.UP);
    }

    @Override
    public String getSerializedName() {
        return this.id;
    }
}

