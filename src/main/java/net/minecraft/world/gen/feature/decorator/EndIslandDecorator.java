package net.minecraft.world.gen.feature.decorator;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.ImmutableMap.Builder;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.block.Blocks;
import net.minecraft.block.IronBarsBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.unmapped.C_24859560;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class EndIslandDecorator extends Feature<C_24859560> {
    private static final LoadingCache<Long, List<EndIslandDecorator.C_52940601>> PILLAR_CACHE = CacheBuilder.newBuilder()
        .expireAfterWrite(5L, TimeUnit.MINUTES)
        .build(new EndIslandDecorator.PillarCacheLoader());

    public EndIslandDecorator(Function<Dynamic<?>, ? extends C_24859560> function) {
        super(function);
    }

    public static List<EndIslandDecorator.C_52940601> getPillars(WorldAccess worldAccess) {
        Random random = new Random(worldAccess.getSeed());
        long l = random.nextLong() & 65535L;
        return PILLAR_CACHE.getUnchecked(l);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        C_24859560 c_24859560
    ) {
        List<EndIslandDecorator.C_52940601> list = c_24859560.m_41737680();
        if (list.isEmpty()) {
            list = getPillars(worldAccess);
        }

        for (EndIslandDecorator.C_52940601 c_52940601 : list) {
            if (c_52940601.m_32776394(blockPos)) {
                this.m_43997525(worldAccess, random, c_24859560, c_52940601);
            }
        }

        return true;
    }

    private void m_43997525(WorldAccess worldAccess, Random random, C_24859560 c_24859560, EndIslandDecorator.C_52940601 c_52940601) {
        int i = c_52940601.m_15707100();

        for (BlockPos blockPos : BlockPos.iterateRegion(
            new BlockPos(c_52940601.m_86529852() - i, 0, c_52940601.m_55769364() - i),
            new BlockPos(c_52940601.m_86529852() + i, c_52940601.m_44688874() + 10, c_52940601.m_55769364() + i)
        )) {
            if (blockPos.m_53847091(new BlockPos(c_52940601.m_86529852(), blockPos.getY(), c_52940601.m_55769364()), i)
                && blockPos.getY() < c_52940601.m_44688874()) {
                this.setBlockState(worldAccess, blockPos, Blocks.OBSIDIAN.defaultState());
            } else if (blockPos.getY() > 65) {
                this.setBlockState(worldAccess, blockPos, Blocks.AIR.defaultState());
            }
        }

        if (c_52940601.m_42315784()) {
            int j = -2;
            int k = 2;
            int l = 3;
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int m = -2; m <= 2; m++) {
                for (int n = -2; n <= 2; n++) {
                    for (int o = 0; o <= 3; o++) {
                        boolean bl = MathHelper.abs(m) == 2;
                        boolean bl2 = MathHelper.abs(n) == 2;
                        boolean bl3 = o == 3;
                        if (bl || bl2 || bl3) {
                            boolean bl4 = m == -2 || m == 2 || bl3;
                            boolean bl5 = n == -2 || n == 2 || bl3;
                            BlockState blockState = Blocks.IRON_BARS
                                .defaultState()
                                .set(IronBarsBlock.NORTH, bl4 && n != -2)
                                .set(IronBarsBlock.SOUTH, bl4 && n != 2)
                                .set(IronBarsBlock.WEST, bl5 && m != -2)
                                .set(IronBarsBlock.EAST, bl5 && m != 2);
                            this.setBlockState(
                                worldAccess, mutable.set(c_52940601.m_86529852() + m, c_52940601.m_44688874() + o, c_52940601.m_55769364() + n), blockState
                            );
                        }
                    }
                }
            }
        }

        EnderCrystalEntity enderCrystalEntity = EntityType.ENDER_CRYSTAL.create(worldAccess.getWorld());
        enderCrystalEntity.setBeamTarget(c_24859560.m_74509942());
        enderCrystalEntity.setInvulnerable(c_24859560.m_51264554());
        enderCrystalEntity.setPositionAndAngles(
            c_52940601.m_86529852() + 0.5F, c_52940601.m_44688874() + 1, c_52940601.m_55769364() + 0.5F, random.nextFloat() * 360.0F, 0.0F
        );
        worldAccess.addEntity(enderCrystalEntity);
        this.setBlockState(worldAccess, new BlockPos(c_52940601.m_86529852(), c_52940601.m_44688874(), c_52940601.m_55769364()), Blocks.BEDROCK.defaultState());
    }

    public static class C_52940601 {
        private final int f_68635184;
        private final int f_67550380;
        private final int f_52959875;
        private final int f_73037032;
        private final boolean f_13470538;
        private final Box f_54379092;

        public C_52940601(int i, int j, int k, int l, boolean bl) {
            this.f_68635184 = i;
            this.f_67550380 = j;
            this.f_52959875 = k;
            this.f_73037032 = l;
            this.f_13470538 = bl;
            this.f_54379092 = new Box(i - k, 0.0, j - k, i + k, 256.0, j + k);
        }

        public boolean m_32776394(BlockPos blockPos) {
            return blockPos.getX() >> 4 == this.f_68635184 >> 4 && blockPos.getZ() >> 4 == this.f_67550380 >> 4;
        }

        public int m_86529852() {
            return this.f_68635184;
        }

        public int m_55769364() {
            return this.f_67550380;
        }

        public int m_15707100() {
            return this.f_52959875;
        }

        public int m_44688874() {
            return this.f_73037032;
        }

        public boolean m_42315784() {
            return this.f_13470538;
        }

        public Box m_22815084() {
            return this.f_54379092;
        }

        <T> Dynamic<T> m_16252835(DynamicOps<T> dynamicOps) {
            Builder<T, T> builder = ImmutableMap.builder();
            builder.put(dynamicOps.createString("centerX"), dynamicOps.createInt(this.f_68635184));
            builder.put(dynamicOps.createString("centerZ"), dynamicOps.createInt(this.f_67550380));
            builder.put(dynamicOps.createString("radius"), dynamicOps.createInt(this.f_52959875));
            builder.put(dynamicOps.createString("height"), dynamicOps.createInt(this.f_73037032));
            builder.put(dynamicOps.createString("guarded"), dynamicOps.createBoolean(this.f_13470538));
            return new Dynamic<>(dynamicOps, dynamicOps.createMap(builder.build()));
        }

        public static <T> EndIslandDecorator.C_52940601 m_79311788(Dynamic<T> dynamic) {
            return new EndIslandDecorator.C_52940601(
                dynamic.get("centerX").asInt(0),
                dynamic.get("centerZ").asInt(0),
                dynamic.get("radius").asInt(0),
                dynamic.get("height").asInt(0),
                dynamic.get("guarded").asBoolean(false)
            );
        }
    }

    static class PillarCacheLoader extends CacheLoader<Long, List<EndIslandDecorator.C_52940601>> {
        private PillarCacheLoader() {
        }

        public List<EndIslandDecorator.C_52940601> load(Long long_) {
            List<Integer> list = IntStream.range(0, 10).boxed().collect(Collectors.toList());
            Collections.shuffle(list, new Random(long_));
            List<EndIslandDecorator.C_52940601> list2 = Lists.newArrayList();

            for (int i = 0; i < 10; i++) {
                int j = MathHelper.floor(42.0 * Math.cos(2.0 * (-Math.PI + (Math.PI / 10) * i)));
                int k = MathHelper.floor(42.0 * Math.sin(2.0 * (-Math.PI + (Math.PI / 10) * i)));
                int l = list.get(i);
                int m = 2 + l / 3;
                int n = 76 + l * 3;
                boolean bl = l == 1 || l == 2;
                list2.add(new EndIslandDecorator.C_52940601(j, k, m, n, bl));
            }

            return list2;
        }
    }
}

