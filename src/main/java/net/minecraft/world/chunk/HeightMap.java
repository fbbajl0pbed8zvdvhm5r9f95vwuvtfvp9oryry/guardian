package net.minecraft.world.chunk;

import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.BitStorage;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockPredicate;
import net.minecraft.world.BlockTagPredicate;
import net.minecraft.world.NotLiquidPredicate;
import net.minecraft.world.NotMotionBlockingNotLiquidPredicate;
import net.minecraft.world.NotMotionBlockingPredicate;
import net.minecraft.world.NotOpaquePredicate;
import net.minecraft.world.Predicate;
import net.minecraft.world.Predicates;

public class HeightMap {
    private final BitStorage data = new BitStorage(9, 256);
    private final Predicate<BlockState> isOpaque;
    private final ChunkAccess chunk;

    public HeightMap(ChunkAccess chunkAccess, HeightMap.Type type) {
        this.isOpaque = Predicates.not(Predicates.or(type.isOpaque()));
        this.chunk = chunkAccess;
    }

    public HeightMap populate() {
        int i = this.chunk.getHighestSectionOffset() + 16;

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (int j = 0; j < 16; j++) {
                for (int k = 0; k < 16; k++) {
                    this.set(j, k, this.update(pooledMutable, j, k, this.isOpaque, i));
                }
            }
        }

        return this;
    }

    public boolean update(int i, int j, int k, @Nullable BlockState blockState) {
        int l = this.get(i, k);
        if (j <= l - 2) {
            return false;
        }

        if (this.isOpaque.test(blockState, this.chunk, new BlockPos(i, j, k))) {
            if (j >= l) {
                this.set(i, k, j + 1);
                return true;
            }
        } else if (l - 1 == j) {
            this.set(i, k, this.update(null, i, k, this.isOpaque, j));
            return true;
        }

        return false;
    }

    private int update(@Nullable BlockPos.Mutable mutable, int i, int j, Predicate<BlockState> predicate, int k) {
        if (mutable == null) {
            mutable = new BlockPos.Mutable();
        }

        for (int l = k - 1; l >= 0; l--) {
            mutable.set(i, l, j);
            BlockState blockState = this.chunk.getBlockState(mutable);
            if (predicate.test(blockState, this.chunk, mutable)) {
                return l + 1;
            }
        }

        return 0;
    }

    public int get(int i, int j) {
        return this.get(index(i, j));
    }

    public int m_9174841(int i, int j) {
        return this.get(index(i, j)) - 1;
    }

    private int get(int i) {
        return this.data.get(i);
    }

    private void set(int i, int j, int k) {
        this.data.set(index(i, j), k);
    }

    public void setRawData(long[] ls) {
        System.arraycopy(ls, 0, this.data.getRaw(), 0, ls.length);
    }

    public long[] getRawData() {
        return this.data.getRaw();
    }

    private static int index(int i, int j) {
        return i + j * 16;
    }

    public enum Type {
        WORLD_SURFACE_WORLDGEN("WORLD_SURFACE_WG", HeightMap.Usage.WORLDGEN, BlockPredicate.of(Blocks.AIR)),
        OCEAN_FLOOR_WORLDGEN("OCEAN_FLOOR_WG", HeightMap.Usage.WORLDGEN, BlockPredicate.of(Blocks.AIR), NotLiquidPredicate.getInstance()),
        LIGHT_BLOCKING("LIGHT_BLOCKING", HeightMap.Usage.LIVE_WORLD, BlockPredicate.of(Blocks.AIR), NotOpaquePredicate.getInstance()),
        MOTION_BLOCKING("MOTION_BLOCKING", HeightMap.Usage.f_5972482, BlockPredicate.of(Blocks.AIR), NotMotionBlockingNotLiquidPredicate.getInstance()),
        MOTION_BLOCKING_NO_LEAVES(
            "MOTION_BLOCKING_NO_LEAVES",
            HeightMap.Usage.LIVE_WORLD,
            BlockPredicate.of(Blocks.AIR),
            BlockTagPredicate.of(BlockTags.LEAVES),
            NotMotionBlockingNotLiquidPredicate.getInstance()
        ),
        OCEAN_FLOOR("OCEAN_FLOOR", HeightMap.Usage.LIVE_WORLD, BlockPredicate.of(Blocks.AIR), NotMotionBlockingPredicate.getInstance()),
        WORLD_SURFACE("WORLD_SURFACE", HeightMap.Usage.LIVE_WORLD, BlockPredicate.of(Blocks.AIR));

        private final Predicate<BlockState>[] isOpaque;
        private final String id;
        private final HeightMap.Usage usage;
        private static final Map<String, HeightMap.Type> BY_ID = Utils.make(Maps.newHashMap(), hashMap -> {
            for (HeightMap.Type type : values()) {
                hashMap.put(type.id, type);
            }
        });

        Type(String string, HeightMap.Usage usage, Predicate<BlockState>... predicates) {
            this.id = string;
            this.isOpaque = predicates;
            this.usage = usage;
        }

        public Predicate<BlockState>[] isOpaque() {
            return this.isOpaque;
        }

        public String getId() {
            return this.id;
        }

        public boolean m_3603213() {
            return this.usage != HeightMap.Usage.WORLDGEN;
        }

        public boolean m_5297081() {
            return this.usage == HeightMap.Usage.f_5972482;
        }

        public static HeightMap.Type byId(String string) {
            return BY_ID.get(string);
        }
    }

    public enum Usage {
        WORLDGEN,
        LIVE_WORLD,
        f_5972482;
    }
}

