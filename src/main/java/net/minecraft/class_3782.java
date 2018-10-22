package net.minecraft;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.BitSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.server.world.ChunkGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.SingletonBiomeSource;

public abstract class class_3782<C extends class_3798> implements ChunkGenerator<C> {
    protected final IWorld field_18838;
    protected final long field_18839;
    protected final SingletonBiomeSource field_18840;
    protected final Map<class_3902<? extends class_3845>, Long2ObjectMap<class_3992>> field_18841 = Maps.newHashMap();
    protected final Map<class_3902<? extends class_3845>, Long2ObjectMap<LongSet>> field_18842 = Maps.newHashMap();

    public class_3782(IWorld iWorld, SingletonBiomeSource singletonBiomeSource) {
        this.field_18838 = iWorld;
        this.field_18839 = iWorld.method_3581();
        this.field_18840 = singletonBiomeSource;
    }

    @Override
    public void method_17019(class_4441 iWorld, class_3801.class_3802 enum_) {
        class_3812 random = new class_3812(this.field_18839);
        int i = 8;
        int j = iWorld.method_21286();
        int k = iWorld.method_21288();
        BitSet bitSet = iWorld.method_16347(j, k).method_16991(enum_);

        for (int l = j - 8; l <= j + 8; l++) {
            for (int m = k - 8; m <= k + 8; m++) {
                List<class_3973<?>> list = iWorld.method_3586()
                    .method_17046()
                    .method_17020()
                    .method_16480(new BlockPos(l * 16, 0, m * 16), null)
                    .method_16428(enum_);
                ListIterator<class_3973<?>> listIterator = list.listIterator();

                while (listIterator.hasNext()) {
                    int n = listIterator.nextIndex();
                    class_3973<?> lvt13 = listIterator.next();
                    random.method_17291(iWorld.method_16348().method_3581() + n, l, m);
                    if (lvt13.method_17598(iWorld, random, l, m, class_3845.field_19203)) {
                        lvt13.method_17599(iWorld, random, l, m, j, k, bitSet, class_3845.field_19203);
                    }
                }
            }
        }
    }

    @Nullable
    @Override
    public BlockPos method_3866(World world, String string, BlockPos blockPos, int i, boolean bl) {
        class_3902<?> lvt6 = class_3844.field_19152.get(string.toLowerCase(Locale.ROOT));
        return lvt6 != null ? lvt6.method_17425(world, this, blockPos, i, bl) : null;
    }

    protected void method_17028(class_3781 blockView, Random random) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int i = blockView.method_3920().getActualX();
        int j = blockView.method_3920().getActualZ();

        for (BlockPos blockPos : BlockPos.iterate(i, 0, j, i + 16, 0, j + 16)) {
            for (int k = 4; k >= 0; k--) {
                if (k <= random.nextInt(5)) {
                    blockView.method_16994(mutable.setPosition(blockPos.getX(), k, blockPos.getZ()), Blocks.BEDROCK.getDefaultState(), false);
                }
            }
        }
    }

    @Override
    public void method_17018(class_4441 iWorld) {
        FallingBlock.instantFall = true;
        int i = iWorld.method_21286();
        int j = iWorld.method_21288();
        int k = i * 16;
        int l = j * 16;
        BlockPos blockPos = new BlockPos(k, 0, l);
        Biome biome = iWorld.method_16347(i + 1, j + 1).method_17007()[0];
        class_3812 random = new class_3812();
        long m = random.method_17288(iWorld.method_3581(), k, l);

        for (class_3801.class_3803 enum_ : class_3801.class_3803.values()) {
            biome.method_16431(enum_, this, iWorld, m, random, blockPos);
        }

        FallingBlock.instantFall = false;
    }

    public void method_17029(class_3781 blockView, Biome[] biomes, class_3812 random, int i) {
        double d = 0.03125;
        ChunkPos chunkPos = blockView.method_3920();
        int j = chunkPos.getActualX();
        int k = chunkPos.getActualZ();
        double[] ds = this.method_17027(chunkPos.x, chunkPos.z);

        for (int l = 0; l < 16; l++) {
            for (int m = 0; m < 16; m++) {
                int n = j + l;
                int o = k + m;
                int p = blockView.method_16992(class_3804.class_3805.WORLD_SURFACE_WG, l, m) + 1;
                biomes[m * 16 + l]
                    .method_16438(
                        random,
                        blockView,
                        n,
                        o,
                        p,
                        ds[m * 16 + l],
                        this.method_17013().method_17231(),
                        this.method_17013().method_17232(),
                        i,
                        this.field_18838.method_3581()
                    );
            }
        }
    }

    @Override
    public abstract C method_17013();

    public abstract double[] method_17027(int i, int j);

    @Override
    public boolean method_17015(Biome biome, class_3902<? extends class_3845> lvt2) {
        return biome.method_16435(lvt2);
    }

    @Nullable
    @Override
    public class_3845 method_17021(Biome biome, class_3902<? extends class_3845> lvt2) {
        return biome.method_16441(lvt2);
    }

    @Override
    public SingletonBiomeSource method_17020() {
        return this.field_18840;
    }

    @Override
    public long method_17024() {
        return this.field_18839;
    }

    @Override
    public Long2ObjectMap<class_3992> method_17017(class_3902<? extends class_3845> lvt1) {
        return this.field_18841.computeIfAbsent(lvt1, lvt0 -> Long2ObjectMaps.synchronize(new class_3594<>(8192, 10000)));
    }

    @Override
    public Long2ObjectMap<LongSet> method_17022(class_3902<? extends class_3845> lvt1) {
        return this.field_18842.computeIfAbsent(lvt1, lvt0 -> Long2ObjectMaps.synchronize(new class_3594<>(8192, 10000)));
    }

    @Override
    public int method_17026() {
        return 256;
    }
}

