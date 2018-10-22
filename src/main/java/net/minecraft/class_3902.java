package net.minecraft;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.structure.StructurePiece;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class class_3902<C extends class_3845> extends class_3844<C> {
    private static final Logger field_19261 = LogManager.getLogger();
    public static final class_3992 field_19260 = new class_3992() {
        @Override
        public boolean method_85() {
            return false;
        }
    };

    @Override
    public boolean method_17343(IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, Random random, BlockPos blockPos, C lvt5) {
        if (!this.method_17426(iWorld)) {
            return false;
        }

        int i = this.method_17433();
        int j = blockPos.getX() >> 4;
        int k = blockPos.getZ() >> 4;
        int l = j << 4;
        int m = k << 4;
        long n = ChunkPos.getIdFromCoords(j, k);
        boolean bl = false;

        for (int o = j - i; o <= j + i; o++) {
            for (int p = k - i; p <= k + i; p++) {
                long q = ChunkPos.getIdFromCoords(o, p);
                class_3992 lvt18 = this.method_17429(iWorld, chunkGenerator, (class_3812)random, q);
                if (lvt18 != field_19260 && lvt18.method_17664().intersectsXZ(l, m, l + 15, m + 15)) {
                    chunkGenerator.method_17022(this).computeIfAbsent(n, lx -> new LongOpenHashSet()).add(q);
                    iWorld.method_3586().method_17043(j, k, true).method_16997(this.method_17423(), q);
                    lvt18.method_82(iWorld, random, new BlockBox(l, m, l + 15, m + 15), new ChunkPos(j, k));
                    lvt18.method_9278(new ChunkPos(j, k));
                    bl = true;
                }
            }
        }

        return bl;
    }

    protected class_3992 method_17430(IWorld iWorld, BlockPos blockPos) {
        for (class_3992 lvt5 : this.method_17427(iWorld, blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            if (lvt5.method_85() && lvt5.method_17664().contains(blockPos)) {
                for (StructurePiece structurePiece : lvt5.method_17665()) {
                    if (structurePiece.getBoundingBox().contains(blockPos)) {
                        return lvt5;
                    }
                }
            }
        }

        return field_19260;
    }

    public boolean method_17434(IWorld iWorld, BlockPos blockPos) {
        for (class_3992 lvt5 : this.method_17427(iWorld, blockPos.getX() >> 4, blockPos.getZ() >> 4)) {
            if (lvt5.method_85() && lvt5.method_17664().contains(blockPos)) {
                return true;
            }
        }

        return false;
    }

    public boolean method_17435(IWorld iWorld, BlockPos blockPos) {
        return this.method_17430(iWorld, blockPos).method_85();
    }

    @Nullable
    public BlockPos method_17425(World world, ChunkGenerator<? extends class_3798> chunkGenerator, BlockPos blockPos, int i, boolean bl) {
        if (!chunkGenerator.method_17020().method_16479(this)) {
            return null;
        }

        int j = blockPos.getX() >> 4;
        int k = blockPos.getZ() >> 4;
        int l = 0;
        class_3812 random = new class_3812();

        while (l <= i) {
            for (int m = -l; m <= l; m++) {
                boolean bl2 = m == -l || m == l;

                for (int n = -l; n <= l; n++) {
                    boolean bl3 = n == -l || n == l;
                    if (bl2 || bl3) {
                        ChunkPos chunkPos = this.method_17432(chunkGenerator, random, j, k, m, n);
                        class_3992 lvt15 = this.method_17429(world, chunkGenerator, random, chunkPos.method_16281());
                        if (lvt15 != field_19260) {
                            if (bl && lvt15.method_17668()) {
                                lvt15.method_17669();
                                return lvt15.method_17658();
                            }

                            if (!bl) {
                                return lvt15.method_17658();
                            }
                        }

                        if (l == 0) {
                            break;
                        }
                    }
                }

                if (l == 0) {
                    break;
                }
            }

            l++;
        }

        return null;
    }

    private List<class_3992> method_17427(IWorld iWorld, int i, int j) {
        List<class_3992> list = Lists.newArrayList();
        Long2ObjectMap<class_3992> long2ObjectMap = iWorld.method_3586().method_17046().method_17017(this);
        Long2ObjectMap<LongSet> long2ObjectMap2 = iWorld.method_3586().method_17046().method_17022(this);
        long l = ChunkPos.getIdFromCoords(i, j);
        LongSet longSet = long2ObjectMap2.get(l);
        if (longSet == null) {
            longSet = iWorld.method_3586().method_17043(i, j, true).method_17002(this.method_17423());
            long2ObjectMap2.put(l, longSet);
        }

        for (Long long_ : longSet) {
            class_3992 lvt12 = long2ObjectMap.get(long_);
            if (lvt12 != null) {
                list.add(lvt12);
            } else {
                ChunkPos chunkPos = new ChunkPos(long_);
                class_3781 blockView = iWorld.method_3586().method_17043(chunkPos.x, chunkPos.z, true);
                lvt12 = blockView.method_16996(this.method_17423());
                if (lvt12 != null) {
                    long2ObjectMap.put(long_, lvt12);
                    list.add(lvt12);
                }
            }
        }

        return list;
    }

    private class_3992 method_17429(IWorld iWorld, ChunkGenerator<? extends class_3798> chunkGenerator, class_3812 random, long l) {
        if (!chunkGenerator.method_17020().method_16479(this)) {
            return field_19260;
        }

        Long2ObjectMap<class_3992> long2ObjectMap = chunkGenerator.method_17017(this);
        class_3992 lvt7 = long2ObjectMap.get(l);
        if (lvt7 != null) {
            return lvt7;
        }

        ChunkPos chunkPos = new ChunkPos(l);
        class_3781 blockView = iWorld.method_3586().method_17043(chunkPos.x, chunkPos.z, false);
        if (blockView != null) {
            lvt7 = blockView.method_16996(this.method_17423());
            if (lvt7 != null) {
                long2ObjectMap.put(l, lvt7);
                return lvt7;
            }
        }

        if (this.method_17431(chunkGenerator, random, chunkPos.x, chunkPos.z)) {
            class_3992 lvt10 = this.method_17428(iWorld, chunkGenerator, random, chunkPos.x, chunkPos.z);
            lvt7 = lvt10.method_85() ? lvt10 : field_19260;
        } else {
            lvt7 = field_19260;
        }

        if (lvt7.method_85()) {
            iWorld.method_3586().method_17043(chunkPos.x, chunkPos.z, true).method_16998(this.method_17423(), lvt7);
        }

        long2ObjectMap.put(l, lvt7);
        return lvt7;
    }

    protected ChunkPos method_17432(ChunkGenerator<?> chunkGenerator, Random random, int i, int j, int k, int l) {
        return new ChunkPos(i + k, j + l);
    }

    protected abstract boolean method_17431(ChunkGenerator<?> chunkGenerator, Random random, int i, int j);

    protected abstract boolean method_17426(IWorld iWorld);

    protected abstract class_3992 method_17428(IWorld iWorld, ChunkGenerator<?> chunkGenerator, class_3812 random, int i, int j);

    protected abstract String method_17423();

    public abstract int method_17433();
}

