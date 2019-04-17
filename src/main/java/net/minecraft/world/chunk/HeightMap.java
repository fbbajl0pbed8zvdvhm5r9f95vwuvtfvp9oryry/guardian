package net.minecraft.world.chunk;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.BitStorage;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;

public class HeightMap {
    private static final Predicate<BlockState> f_52187058 = blockState -> !blockState.isAir();
    private static final Predicate<BlockState> f_14505773 = blockState -> blockState.getMaterial().blocksMovement();
    private final BitStorage data = new BitStorage(9, 256);
    private final Predicate<BlockState> isOpaque;
    private final ChunkAccess chunk;

    public HeightMap(ChunkAccess chunkAccess, HeightMap.Type type) {
        this.isOpaque = type.m_55058504();
        this.chunk = chunkAccess;
    }

    public static void m_45632978(ChunkAccess chunkAccess, Set<HeightMap.Type> set) {
        int i = set.size();
        ObjectList<HeightMap> objectList = new ObjectArrayList<>(i);
        ObjectListIterator<HeightMap> objectListIterator = objectList.iterator();
        int j = chunkAccess.getHighestSectionOffset() + 16;

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (int k = 0; k < 16; k++) {
                for (int l = 0; l < 16; l++) {
                    for (HeightMap.Type type : set) {
                        objectList.add(chunkAccess.getHeightMap(type));
                    }

                    for (int m = j - 1; m >= 0; m--) {
                        pooledMutable.set(k, m, l);
                        BlockState blockState = chunkAccess.getBlockState(pooledMutable);
                        if (blockState.getBlock() != Blocks.AIR) {
                            while (objectListIterator.hasNext()) {
                                HeightMap heightMap = objectListIterator.next();
                                if (heightMap.isOpaque.test(blockState)) {
                                    heightMap.set(k, l, m + 1);
                                    objectListIterator.remove();
                                }
                            }

                            if (objectList.isEmpty()) {
                                break;
                            }

                            objectListIterator.back(i);
                        }
                    }
                }
            }
        }
    }

    public boolean update(int i, int j, int k, BlockState blockState) {
        int l = this.get(i, k);
        if (j <= l - 2) {
            return false;
        }

        if (this.isOpaque.test(blockState)) {
            if (j >= l) {
                this.set(i, k, j + 1);
                return true;
            }
        } else if (l - 1 == j) {
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int m = j - 1; m >= 0; m--) {
                mutable.set(i, m, k);
                if (this.isOpaque.test(this.chunk.getBlockState(mutable))) {
                    this.set(i, k, m + 1);
                    return true;
                }
            }

            this.set(i, k, 0);
            return true;
        }

        return false;
    }

    public int get(int i, int j) {
        return this.get(index(i, j));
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
        WORLD_SURFACE_WORLDGEN("WORLD_SURFACE_WG", HeightMap.Usage.WORLDGEN, HeightMap.f_52187058),
        WORLD_SURFACE("WORLD_SURFACE", HeightMap.Usage.CLIENT, HeightMap.f_52187058),
        OCEAN_FLOOR_WORLDGEN("OCEAN_FLOOR_WG", HeightMap.Usage.WORLDGEN, HeightMap.f_14505773),
        OCEAN_FLOOR("OCEAN_FLOOR", HeightMap.Usage.LIVE_WORLD, HeightMap.f_14505773),
        MOTION_BLOCKING(
            "MOTION_BLOCKING", HeightMap.Usage.CLIENT, blockState -> blockState.getMaterial().blocksMovement() || !blockState.getFluidState().isEmpty()
        ),
        MOTION_BLOCKING_NO_LEAVES(
            "MOTION_BLOCKING_NO_LEAVES",
            HeightMap.Usage.LIVE_WORLD,
            blockState -> (blockState.getMaterial().blocksMovement() || !blockState.getFluidState().isEmpty())
                && !(blockState.getBlock() instanceof LeavesBlock)
        );

        private final String id;
        private final HeightMap.Usage usage;
        private final Predicate<BlockState> f_86848833;
        private static final Map<String, HeightMap.Type> BY_ID = Utils.make(Maps.newHashMap(), hashMap -> {
            for (HeightMap.Type type : values()) {
                hashMap.put(type.id, type);
            }
        });

        Type(String string, HeightMap.Usage usage, Predicate<BlockState> predicate) {
            this.id = string;
            this.usage = usage;
            this.f_86848833 = predicate;
        }

        public String getId() {
            return this.id;
        }

        public boolean m_06313047() {
            return this.usage == HeightMap.Usage.CLIENT;
        }

        @Environment(EnvType.CLIENT)
        public boolean m_65423059() {
            return this.usage != HeightMap.Usage.WORLDGEN;
        }

        public static HeightMap.Type byId(String string) {
            return BY_ID.get(string);
        }

        public Predicate<BlockState> m_55058504() {
            return this.f_86848833;
        }
    }

    public enum Usage {
        WORLDGEN,
        LIVE_WORLD,
        CLIENT;
    }
}

