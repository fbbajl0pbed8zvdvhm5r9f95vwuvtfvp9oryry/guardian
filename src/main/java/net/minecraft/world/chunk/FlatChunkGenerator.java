package net.minecraft.world.chunk;

import com.google.common.collect.Lists;
import java.util.BitSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.class_3781;
import net.minecraft.class_3782;
import net.minecraft.class_3786;
import net.minecraft.class_3801;
import net.minecraft.class_3804;
import net.minecraft.class_3810;
import net.minecraft.class_3812;
import net.minecraft.class_3821;
import net.minecraft.class_3844;
import net.minecraft.class_3845;
import net.minecraft.class_3902;
import net.minecraft.class_3917;
import net.minecraft.class_3973;
import net.minecraft.class_4441;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityCategory;
import net.minecraft.gen.surfacebuilder.SurfaceBuilder;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.SingletonBiomeSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class FlatChunkGenerator extends class_3782<class_3917> {
    private static final Logger field_18989 = LogManager.getLogger();
    private final class_3917 field_18990;
    private final Biome field_18991;
    private final class_3810 field_18992 = new class_3810();

    public FlatChunkGenerator(IWorld iWorld, SingletonBiomeSource singletonBiomeSource, class_3917 lvt3) {
        super(iWorld, singletonBiomeSource);
        this.field_18990 = lvt3;
        this.field_18991 = this.method_17237();
    }

    private Biome method_17237() {
        Biome biome = this.field_18990.method_17497();
        FlatChunkGenerator.class_3800 biome2 = new FlatChunkGenerator.class_3800(
            biome.getSurfaceBuilder(),
            biome.getPrecipitation(),
            biome.getCategory(),
            biome.getDepth(),
            biome.getVariationModifier(),
            biome.getTemperature(),
            biome.getRainfall(),
            biome.getWaterColor(),
            biome.method_16447(),
            biome.getParent()
        );
        Map<String, Map<String, String>> map = this.field_18990.method_17498();

        for (String string : map.keySet()) {
            class_3821<?, ?>[] lvt6 = class_3917.field_19307.get(string);
            if (lvt6 != null) {
                for (class_3821<?, ?> lvt10 : lvt6) {
                    biome2.method_16432(class_3917.field_19306.get(lvt10), lvt10);
                    class_3844<?> lvt11 = lvt10.method_17312();
                    if (lvt11 instanceof class_3902) {
                        class_3845 lvt12 = biome.method_16441((class_3902<?>)lvt11);
                        biome2.method_16436((class_3902)lvt11, lvt12 != null ? lvt12 : class_3917.field_19308.get(lvt10));
                    }
                }
            }
        }

        boolean bl = (!this.field_18990.method_17502() || biome == Biomes.VOID) && map.containsKey("decoration");
        if (bl) {
            List<class_3801.class_3803> list = Lists.newArrayList();
            list.add(class_3801.class_3803.UNDERGROUND_STRUCTURES);
            list.add(class_3801.class_3803.SURFACE_STRUCTURES);

            for (class_3801.class_3803 enum_ : class_3801.class_3803.values()) {
                if (!list.contains(enum_)) {
                    for (class_3821<?, ?> lvt11 : biome.method_16430(enum_)) {
                        biome2.method_16432(enum_, lvt11);
                    }
                }
            }
        }

        return biome2;
    }

    @Override
    public void method_17016(class_3781 blockView) {
        ChunkPos chunkPos = blockView.method_3920();
        int i = chunkPos.x;
        int j = chunkPos.z;
        Biome[] biomes = this.field_18840.method_11540(i * 16, j * 16, 16, 16);
        blockView.method_16999(biomes);
        this.method_17235(i, j, blockView);
        blockView.method_17000(class_3804.class_3805.WORLD_SURFACE_WG, class_3804.class_3805.OCEAN_FLOOR_WG);
        blockView.method_16990(class_3786.BASE);
    }

    @Override
    public void method_17019(class_4441 iWorld, class_3801.class_3802 enum_) {
        int i = 8;
        int j = iWorld.method_21286();
        int k = iWorld.method_21288();
        BitSet bitSet = new BitSet(65536);
        class_3812 random = new class_3812();

        for (int l = j - 8; l <= j + 8; l++) {
            for (int m = k - 8; m <= k + 8; m++) {
                List<class_3973<?>> list = this.field_18991.method_16428(class_3801.class_3802.AIR);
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

    public class_3917 method_17236() {
        return this.field_18990;
    }

    @Override
    public double[] method_17027(int i, int j) {
        return new double[0];
    }

    @Override
    public int method_17025() {
        class_3781 blockView = this.field_18838.method_16347(0, 0);
        return blockView.method_16992(class_3804.class_3805.MOTION_BLOCKING, 8, 8);
    }

    @Override
    public void method_17018(class_4441 iWorld) {
        int i = iWorld.method_21286();
        int j = iWorld.method_21288();
        int k = i * 16;
        int l = j * 16;
        BlockPos blockPos = new BlockPos(k, 0, l);
        class_3812 random = new class_3812();
        long m = random.method_17288(iWorld.method_3581(), k, l);

        for (class_3801.class_3803 enum_ : class_3801.class_3803.values()) {
            this.field_18991.method_16431(enum_, this, iWorld, m, random, blockPos);
        }
    }

    @Override
    public void method_17023(class_4441 iWorld) {
    }

    public void method_17235(int i, int j, class_3781 blockView) {
        BlockState[] blockStates = this.field_18990.method_17475();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int k = 0; k < blockStates.length; k++) {
            BlockState blockState = blockStates[k];
            if (blockState != null) {
                for (int l = 0; l < 16; l++) {
                    for (int m = 0; m < 16; m++) {
                        blockView.method_16994(mutable.setPosition(l, k, m), blockState, false);
                    }
                }
            }
        }
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(EntityCategory category, BlockPos pos) {
        Biome biome = this.field_18838.method_8577(pos);
        return biome.getSpawnEntries(category);
    }

    @Override
    public int method_17014(World world, boolean bl, boolean bl2) {
        int i = 0;
        return i + this.field_18992.method_17278(world, bl, bl2);
    }

    @Override
    public boolean method_17015(Biome biome, class_3902<? extends class_3845> lvt2) {
        return this.field_18991.method_16435(lvt2);
    }

    @Nullable
    @Override
    public class_3845 method_17021(Biome biome, class_3902<? extends class_3845> lvt2) {
        return this.field_18991.method_16441(lvt2);
    }

    @Nullable
    @Override
    public BlockPos method_3866(World world, String string, BlockPos blockPos, int i, boolean bl) {
        return !this.field_18990.method_17498().keySet().contains(string) ? null : super.method_3866(world, string, blockPos, i, bl);
    }

    class class_3800 extends Biome {
        protected class_3800(
            SurfaceBuilder<?> surfaceBuilder,
            Biome.Precipitation precipitation,
            Biome.Category category,
            float f,
            float g,
            float h,
            float i,
            int j,
            int k,
            String string
        ) {
            super(
                new Biome.Builder()
                    .setSurfaceBuilder(surfaceBuilder)
                    .setPrecipitation(precipitation)
                    .setCategory(category)
                    .setDepth(f)
                    .setScale(g)
                    .setTemperature(h)
                    .setDownfall(i)
                    .setWaterColor(j)
                    .setWaterFogColor(k)
                    .setParent(string)
            );
        }
    }
}

