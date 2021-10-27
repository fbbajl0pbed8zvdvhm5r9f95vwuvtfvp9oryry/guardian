package net.minecraft.world.level.levelgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.BitSet;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.LongStream;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.ChunkStatus;

public final class BelowZeroRetrogen {
    private static final BitSet EMPTY = new BitSet(0);
    private static final Codec<BitSet> BITSET_CODEC;
    private static final Codec<ChunkStatus> NON_EMPTY_CHUNK_STATUS;
    public static final Codec<BelowZeroRetrogen> CODEC;
    private final ChunkStatus targetStatus;
    private final BitSet missingBedrock;

    private BelowZeroRetrogen(ChunkStatus chunkStatus, Optional<BitSet> optional) {
        this.targetStatus = chunkStatus;
        this.missingBedrock = (BitSet)optional.orElse(EMPTY);
    }

    @Nullable
    public static BelowZeroRetrogen read(CompoundTag compoundTag) {
        ChunkStatus chunkStatus = ChunkStatus.byName(compoundTag.getString("target_status"));
        return chunkStatus == ChunkStatus.EMPTY ? null : new BelowZeroRetrogen(chunkStatus, Optional.of(BitSet.valueOf(compoundTag.getLongArray("missing_bedrock"))));
    }

    public ChunkStatus targetStatus() {
        return this.targetStatus;
    }

    public boolean hasBedrockAt(int i, int j) {
        return !this.missingBedrock.get((j & 15) * 16 + (i & 15));
    }

    static {
        BITSET_CODEC = Codec.LONG_STREAM.xmap((longStream) -> {
            return BitSet.valueOf(longStream.toArray());
        }, (bitSet) -> {
            return LongStream.of(bitSet.toLongArray());
        });
        NON_EMPTY_CHUNK_STATUS = Registry.CHUNK_STATUS.comapFlatMap((chunkStatus) -> {
            return chunkStatus == ChunkStatus.EMPTY ? DataResult.error("target_status cannot be empty") : DataResult.success(chunkStatus);
        }, Function.identity());
        CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(NON_EMPTY_CHUNK_STATUS.fieldOf("target_status").forGetter(BelowZeroRetrogen::targetStatus), BITSET_CODEC.optionalFieldOf("missing_bedrock").forGetter((belowZeroRetrogen) -> {
                return belowZeroRetrogen.missingBedrock.isEmpty() ? Optional.empty() : Optional.of(belowZeroRetrogen.missingBedrock);
            })).apply(instance, (BiFunction)(BelowZeroRetrogen::new));
        });
    }
}

