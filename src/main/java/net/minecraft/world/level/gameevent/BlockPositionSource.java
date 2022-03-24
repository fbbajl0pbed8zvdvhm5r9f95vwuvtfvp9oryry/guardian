package net.minecraft.world.level.gameevent;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class BlockPositionSource implements PositionSource {
    public static final Codec<BlockPositionSource> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockPos.CODEC.fieldOf("pos").forGetter((blockPositionSource) -> {
            return blockPositionSource.pos;
        })).apply(instance, (Function)(BlockPositionSource::new));
    });
    final BlockPos pos;

    public BlockPositionSource(BlockPos blockPos) {
        this.pos = blockPos;
    }

    public Optional<Vec3> getPosition(Level level) {
        return Optional.of(Vec3.atCenterOf(this.pos));
    }

    public PositionSourceType<?> getType() {
        return PositionSourceType.BLOCK;
    }

    public static class Type implements PositionSourceType<BlockPositionSource> {
        public BlockPositionSource read(FriendlyByteBuf friendlyByteBuf) {
            return new BlockPositionSource(friendlyByteBuf.readBlockPos());
        }

        public void write(FriendlyByteBuf friendlyByteBuf, BlockPositionSource blockPositionSource) {
            friendlyByteBuf.writeBlockPos(blockPositionSource.pos);
        }

        public Codec<BlockPositionSource> codec() {
            return BlockPositionSource.CODEC;
        }
    }
}

