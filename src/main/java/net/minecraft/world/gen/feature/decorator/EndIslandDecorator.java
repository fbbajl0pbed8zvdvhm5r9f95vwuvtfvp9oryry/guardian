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
import net.minecraft.unmapped.C_2799107;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;

public class EndIslandDecorator extends Feature<C_2799107> {
    private static final LoadingCache<Long, List<EndIslandDecorator.C_2547748>> PILLAR_CACHE = CacheBuilder.newBuilder()
        .expireAfterWrite(5L, TimeUnit.MINUTES)
        .build(new EndIslandDecorator.PillarCacheLoader());

    public EndIslandDecorator(Function<Dynamic<?>, ? extends C_2799107> function) {
        super(function);
    }

    public static List<EndIslandDecorator.C_2547748> getPillars(WorldAccess worldAccess) {
        Random random = new Random(worldAccess.getSeed());
        long l = random.nextLong() & 65535L;
        return PILLAR_CACHE.getUnchecked(l);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        C_2799107 c_2799107
    ) {
        List<EndIslandDecorator.C_2547748> list = c_2799107.m_2923712();
        if (list.isEmpty()) {
            list = getPillars(worldAccess);
        }

        for (EndIslandDecorator.C_2547748 c_2547748 : list) {
            if (c_2547748.m_2103691(blockPos)) {
                this.m_6288810(worldAccess, random, c_2799107, c_2547748);
            }
        }

        return true;
    }

    private void m_6288810(WorldAccess worldAccess, Random random, C_2799107 c_2799107, EndIslandDecorator.C_2547748 c_2547748) {
        int i = c_2547748.m_0138107();

        for (BlockPos blockPos : BlockPos.iterateRegion(
            new BlockPos(c_2547748.m_9921332() - i, 0, c_2547748.m_7270325() - i),
            new BlockPos(c_2547748.m_9921332() + i, c_2547748.m_1248177() + 10, c_2547748.m_7270325() + i)
        )) {
            if (blockPos.m_1062224(new BlockPos(c_2547748.m_9921332(), blockPos.getY(), c_2547748.m_7270325()), i) && blockPos.getY() < c_2547748.m_1248177()) {
                this.setBlockState(worldAccess, blockPos, Blocks.OBSIDIAN.defaultState());
            } else if (blockPos.getY() > 65) {
                this.setBlockState(worldAccess, blockPos, Blocks.AIR.defaultState());
            }
        }

        if (c_2547748.m_5404576()) {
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
                                worldAccess, mutable.set(c_2547748.m_9921332() + m, c_2547748.m_1248177() + o, c_2547748.m_7270325() + n), blockState
                            );
                        }
                    }
                }
            }
        }

        EnderCrystalEntity enderCrystalEntity = EntityType.ENDER_CRYSTAL.create(worldAccess.getWorld());
        enderCrystalEntity.setBeamTarget(c_2799107.m_0932009());
        enderCrystalEntity.setInvulnerable(c_2799107.m_8504640());
        enderCrystalEntity.setPositionAndAngles(
            c_2547748.m_9921332() + 0.5F, c_2547748.m_1248177() + 1, c_2547748.m_7270325() + 0.5F, random.nextFloat() * 360.0F, 0.0F
        );
        worldAccess.addEntity(enderCrystalEntity);
        this.setBlockState(worldAccess, new BlockPos(c_2547748.m_9921332(), c_2547748.m_1248177(), c_2547748.m_7270325()), Blocks.BEDROCK.defaultState());
    }

    public static class C_2547748 {
        private final int f_1565504;
        private final int f_8751483;
        private final int f_7337916;
        private final int f_6110661;
        private final boolean f_5869724;
        private final Box f_3527244;

        public C_2547748(int i, int j, int k, int l, boolean bl) {
            this.f_1565504 = i;
            this.f_8751483 = j;
            this.f_7337916 = k;
            this.f_6110661 = l;
            this.f_5869724 = bl;
            this.f_3527244 = new Box(i - k, 0.0, j - k, i + k, 256.0, j + k);
        }

        public boolean m_2103691(BlockPos blockPos) {
            return blockPos.getX() >> 4 == this.f_1565504 >> 4 && blockPos.getZ() >> 4 == this.f_8751483 >> 4;
        }

        public int m_9921332() {
            return this.f_1565504;
        }

        public int m_7270325() {
            return this.f_8751483;
        }

        public int m_0138107() {
            return this.f_7337916;
        }

        public int m_1248177() {
            return this.f_6110661;
        }

        public boolean m_5404576() {
            return this.f_5869724;
        }

        public Box m_9269918() {
            return this.f_3527244;
        }

        <T> Dynamic<T> m_8864395(DynamicOps<T> dynamicOps) {
            Builder<T, T> builder = ImmutableMap.builder();
            builder.put(dynamicOps.createString("centerX"), dynamicOps.createInt(this.f_1565504));
            builder.put(dynamicOps.createString("centerZ"), dynamicOps.createInt(this.f_8751483));
            builder.put(dynamicOps.createString("radius"), dynamicOps.createInt(this.f_7337916));
            builder.put(dynamicOps.createString("height"), dynamicOps.createInt(this.f_6110661));
            builder.put(dynamicOps.createString("guarded"), dynamicOps.createBoolean(this.f_5869724));
            return new Dynamic<>(dynamicOps, dynamicOps.createMap(builder.build()));
        }

        public static <T> EndIslandDecorator.C_2547748 m_5009190(Dynamic<T> dynamic) {
            return new EndIslandDecorator.C_2547748(
                dynamic.get("centerX").asInt(0),
                dynamic.get("centerZ").asInt(0),
                dynamic.get("radius").asInt(0),
                dynamic.get("height").asInt(0),
                dynamic.get("guarded").asBoolean(false)
            );
        }
    }

    static class PillarCacheLoader extends CacheLoader<Long, List<EndIslandDecorator.C_2547748>> {
        private PillarCacheLoader() {
        }

        public List<EndIslandDecorator.C_2547748> load(Long long_) {
            List<Integer> list = IntStream.range(0, 10).boxed().collect(Collectors.toList());
            Collections.shuffle(list, new Random(long_));
            List<EndIslandDecorator.C_2547748> list2 = Lists.newArrayList();

            for (int i = 0; i < 10; i++) {
                int j = MathHelper.floor(42.0 * Math.cos(2.0 * (-Math.PI + (Math.PI / 10) * i)));
                int k = MathHelper.floor(42.0 * Math.sin(2.0 * (-Math.PI + (Math.PI / 10) * i)));
                int l = list.get(i);
                int m = 2 + l / 3;
                int n = 76 + l * 3;
                boolean bl = l == 1 || l == 2;
                list2.add(new EndIslandDecorator.C_2547748(j, k, m, n, bl));
            }

            return list2;
        }
    }
}

