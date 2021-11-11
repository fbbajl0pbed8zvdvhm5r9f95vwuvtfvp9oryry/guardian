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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.ProtoChunk;

public final class BelowZeroRetrogen {
    private static final BitSet EMPTY = new BitSet(0);
    private static final Codec<BitSet> BITSET_CODEC;
    private static final Codec<ChunkStatus> NON_EMPTY_CHUNK_STATUS;
    public static final Codec<BelowZeroRetrogen> CODEC;
    public static final LevelHeightAccessor UPGRADE_HEIGHT_ACCESSOR;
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

    public static void replaceOldBedrock(ProtoChunk protoChunk) {
        int i = true;
        BlockPos.betweenClosed(0, 0, 0, 15, 4, 15).forEach((blockPos) -> {
            if (protoChunk.getBlockState(blockPos).is(Blocks.BEDROCK)) {
                protoChunk.setBlockState(blockPos, Blocks.DEEPSLATE.defaultBlockState(), false);
            }

        });
    }

    public void applyBedrockMask(ProtoChunk protoChunk) {
        LevelHeightAccessor levelHeightAccessor = protoChunk.getHeightAccessorForGeneration();
        int i = levelHeightAccessor.getMinBuildHeight();
        int j = levelHeightAccessor.getMaxBuildHeight() - 1;

        for(int k = 0; k < 16; ++k) {
            for(int l = 0; l < 16; ++l) {
                if (this.hasBedrockHole(k, l)) {
                    BlockPos.betweenClosed(k, i, l, k, j, l).forEach((blockPos) -> {
                        protoChunk.setBlockState(blockPos, Blocks.AIR.defaultBlockState(), false);
                    });
                }
            }
        }

    }

    public ChunkStatus targetStatus() {
        return this.targetStatus;
    }

    public boolean hasBedrockHoles() {
        return !this.missingBedrock.isEmpty();
    }

    public boolean hasBedrockHole(int i, int j) {
        return this.missingBedrock.get((j & 15) * 16 + (i & 15));
    }

    static {
        BITSET_CODEC = Codec.LONG_STREAM.xmap((longStream) -> {
            return BitSet.valueOf(longStream.toArray());
        }, (bitSet) -> {
            return LongStream.of(bitSet.toLongArray());
        });
        NON_EMPTY_CHUNK_STATUS = Registry.CHUNK_STATUS.byNameCodec().comapFlatMap((chunkStatus) -> {
            return chunkStatus == ChunkStatus.EMPTY ? DataResult.error("target_status cannot be empty") : DataResult.success(chunkStatus);
        }, Function.identity());
        CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(NON_EMPTY_CHUNK_STATUS.fieldOf("target_status").forGetter(BelowZeroRetrogen::targetStatus), BITSET_CODEC.optionalFieldOf("missing_bedrock").forGetter((belowZeroRetrogen) -> {
                return belowZeroRetrogen.missingBedrock.isEmpty() ? Optional.empty() : Optional.of(belowZeroRetrogen.missingBedrock);
            })).apply(instance, (BiFunction)(BelowZeroRetrogen::new));
        });
        UPGRADE_HEIGHT_ACCESSOR = new LevelHeightAccessor() {
            public int getHeight() {
                return 64;
            }

            public int getMinBuildHeight() {
                return -64;
            }
        };
    }
}

