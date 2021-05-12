package net.minecraft.world.level.gameevent;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Level;

public class BlockPositionSource implements PositionSource {
    public static final Codec<BlockPositionSource> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockPos.CODEC.fieldOf("pos").xmap(Optional::of, Optional::get).forGetter((blockPositionSource) -> {
            return blockPositionSource.pos;
        })).apply(instance, (Function)(BlockPositionSource::new));
    });
    final Optional<BlockPos> pos;

    public BlockPositionSource(BlockPos blockPos) {
        this(Optional.of(blockPos));
    }

    public BlockPositionSource(Optional<BlockPos> optional) {
        this.pos = optional;
    }

    public Optional<BlockPos> getPosition(Level level) {
        return this.pos;
    }

    public PositionSourceType<?> getType() {
        return PositionSourceType.BLOCK;
    }

    public static class Type implements PositionSourceType<BlockPositionSource> {
        public BlockPositionSource read(FriendlyByteBuf friendlyByteBuf) {
            return new BlockPositionSource(Optional.of(friendlyByteBuf.readBlockPos()));
        }

        public void write(FriendlyByteBuf friendlyByteBuf, BlockPositionSource blockPositionSource) {
            Optional var10000 = blockPositionSource.pos;
            Objects.requireNonNull(friendlyByteBuf);
            var10000.ifPresent(friendlyByteBuf::writeBlockPos);
        }

        public Codec<BlockPositionSource> codec() {
            return BlockPositionSource.CODEC;
        }
    }
}

