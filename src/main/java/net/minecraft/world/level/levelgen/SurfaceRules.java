package net.minecraft.world.level.levelgen;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class SurfaceRules {
    public static final ConditionSource ON_FLOOR;
    public static final ConditionSource UNDER_FLOOR;
    public static final ConditionSource UNDER_CEILING;

    public static ConditionSource not(ConditionSource conditionSource) {
        return new NotConditionSource(conditionSource);
    }

    public static ConditionSource yBlockCheck(VerticalAnchor verticalAnchor, int i) {
        return new YConditionSource(verticalAnchor, i, false);
    }

    public static ConditionSource yStartCheck(VerticalAnchor verticalAnchor, int i) {
        return new YConditionSource(verticalAnchor, i, true);
    }

    public static ConditionSource waterBlockCheck(int i, int j) {
        return new WaterConditionSource(i, j, false);
    }

    public static ConditionSource waterStartCheck(int i, int j) {
        return new WaterConditionSource(i, j, true);
    }

    @SafeVarargs
    public static ConditionSource isBiome(ResourceKey<Biome>... resourceKeys) {
        return isBiome(List.of(resourceKeys));
    }

    private static BiomeConditionSource isBiome(List<ResourceKey<Biome>> list) {
        return new BiomeConditionSource(list);
    }

    public static ConditionSource noiseCondition(String string, NormalNoise.NoiseParameters noiseParameters, double d) {
        return noiseCondition(string, noiseParameters, d, Double.POSITIVE_INFINITY);
    }

    public static ConditionSource noiseCondition(String string, NormalNoise.NoiseParameters noiseParameters, double d, double e) {
        return new NoiseThresholdConditionSource(string, noiseParameters, d, e);
    }

    public static ConditionSource steep() {
        return SurfaceRules.Steep.INSTANCE;
    }

    public static ConditionSource hole() {
        return SurfaceRules.Hole.INSTANCE;
    }

    public static ConditionSource temperature() {
        return SurfaceRules.Temperature.INSTANCE;
    }

    public static RuleSource ifTrue(ConditionSource conditionSource, RuleSource ruleSource) {
        return new TestRuleSource(conditionSource, ruleSource);
    }

    public static RuleSource sequence(RuleSource ruleSource, RuleSource... ruleSources) {
        return new SequenceRuleSource(Stream.concat(Stream.of(ruleSource), Arrays.stream(ruleSources)).toList());
    }

    public static RuleSource state(BlockState blockState) {
        return new BlockRuleSource(blockState);
    }

    public static RuleSource bandlands() {
        return SurfaceRules.Bandlands.INSTANCE;
    }

    static {
        ON_FLOOR = new StoneDepthCheck(false, CaveSurface.FLOOR);
        UNDER_FLOOR = new StoneDepthCheck(true, CaveSurface.FLOOR);
        UNDER_CEILING = new StoneDepthCheck(true, CaveSurface.CEILING);
    }

    static record NotConditionSource(ConditionSource target) implements ConditionSource {
        static final Codec<NotConditionSource> CODEC;

        NotConditionSource(ConditionSource conditionSource) {
            this.target = conditionSource;
        }

        public Codec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(Context context) {
            return new NotCondition((Condition)this.target.apply(context));
        }

        public ConditionSource target() {
            return this.target;
        }

        static {
            CODEC = SurfaceRules.ConditionSource.CODEC.xmap(NotConditionSource::new, NotConditionSource::target).fieldOf("invert").codec();
        }
    }

    public interface ConditionSource extends Function<Context, Condition> {
        Codec<ConditionSource> CODEC = Registry.CONDITION.dispatch(ConditionSource::codec, Function.identity());

        static Codec<? extends ConditionSource> bootstrap() {
            Registry.register(Registry.CONDITION, (String)"biome", SurfaceRules.BiomeConditionSource.CODEC);
            Registry.register(Registry.CONDITION, (String)"noise_threshold", SurfaceRules.NoiseThresholdConditionSource.CODEC);
            Registry.register(Registry.CONDITION, (String)"y_above", SurfaceRules.YConditionSource.CODEC);
            Registry.register(Registry.CONDITION, (String)"water", SurfaceRules.WaterConditionSource.CODEC);
            Registry.register(Registry.CONDITION, (String)"temperature", SurfaceRules.Temperature.CODEC);
            Registry.register(Registry.CONDITION, (String)"steep", SurfaceRules.Steep.CODEC);
            Registry.register(Registry.CONDITION, (String)"not", SurfaceRules.NotConditionSource.CODEC);
            Registry.register(Registry.CONDITION, (String)"hole", SurfaceRules.Hole.CODEC);
            Registry.register(Registry.CONDITION, (String)"stone_depth", SurfaceRules.StoneDepthCheck.CODEC);
            return (Codec)Registry.CONDITION.iterator().next();
        }

        Codec<? extends ConditionSource> codec();
    }

    private static record YConditionSource(VerticalAnchor anchor, int runDepthMultiplier, boolean addStoneDepth) implements ConditionSource {
        static final Codec<YConditionSource> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(VerticalAnchor.CODEC.fieldOf("anchor").forGetter(YConditionSource::anchor), Codec.intRange(-20, 20).fieldOf("run_depth_multiplier").forGetter(YConditionSource::runDepthMultiplier), Codec.BOOL.fieldOf("add_stone_depth").forGetter(YConditionSource::addStoneDepth)).apply(instance, (Function3)(YConditionSource::new));
        });

        YConditionSource(VerticalAnchor verticalAnchor, int i, boolean bl) {
            this.anchor = verticalAnchor;
            this.runDepthMultiplier = i;
            this.addStoneDepth = bl;
        }

        public Codec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(final Context context) {
            class YCondition extends EagerCondition<YConditionState> {
                protected boolean compute(YConditionState yConditionState) {
                    return yConditionState.blockY + (YConditionSource.this.addStoneDepth ? yConditionState.stoneDepthAbove : 0) >= YConditionSource.this.anchor.resolveY(context.context) + yConditionState.runDepth * YConditionSource.this.runDepthMultiplier;
                }
            }

            YCondition lvt2 = new YCondition();
            context.yConditions.add(lvt2);
            return lvt2;
        }

        public VerticalAnchor anchor() {
            return this.anchor;
        }

        public int runDepthMultiplier() {
            return this.runDepthMultiplier;
        }

        public boolean addStoneDepth() {
            return this.addStoneDepth;
        }
    }

    private static record WaterConditionSource(int offset, int runDepthMultiplier, boolean addStoneDepth) implements ConditionSource {
        static final Codec<WaterConditionSource> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.INT.fieldOf("offset").forGetter(WaterConditionSource::offset), Codec.intRange(-20, 20).fieldOf("run_depth_multiplier").forGetter(WaterConditionSource::runDepthMultiplier), Codec.BOOL.fieldOf("add_stone_depth").forGetter(WaterConditionSource::addStoneDepth)).apply(instance, (Function3)(WaterConditionSource::new));
        });

        WaterConditionSource(int i, int j, boolean bl) {
            this.offset = i;
            this.runDepthMultiplier = j;
            this.addStoneDepth = bl;
        }

        public Codec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(Context context) {
            class WaterCondition extends EagerCondition<YConditionState> {
                protected boolean compute(YConditionState yConditionState) {
                    return yConditionState.waterHeight == Integer.MIN_VALUE || yConditionState.blockY + (WaterConditionSource.this.addStoneDepth ? yConditionState.stoneDepthAbove : 0) >= yConditionState.waterHeight + WaterConditionSource.this.offset + yConditionState.runDepth * WaterConditionSource.this.runDepthMultiplier;
                }
            }

            WaterCondition lvt2 = new WaterCondition();
            context.yConditions.add(lvt2);
            return lvt2;
        }

        public int offset() {
            return this.offset;
        }

        public int runDepthMultiplier() {
            return this.runDepthMultiplier;
        }

        public boolean addStoneDepth() {
            return this.addStoneDepth;
        }
    }

    private static record BiomeConditionSource(List<ResourceKey<Biome>> biomes) implements ConditionSource {
        static final Codec<BiomeConditionSource> CODEC;

        BiomeConditionSource(List<ResourceKey<Biome>> list) {
            this.biomes = list;
        }

        public Codec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(Context context) {
            final Set<ResourceKey<Biome>> set = Set.copyOf(this.biomes);

            class BiomeCondition extends EagerCondition<ResourceKey<Biome>> {
                protected boolean compute(ResourceKey<Biome> resourceKey) {
                    return set.contains(resourceKey);
                }
            }

            BiomeCondition lvt3 = new BiomeCondition();
            context.biomeConditions.add(lvt3);
            return lvt3;
        }

        public List<ResourceKey<Biome>> biomes() {
            return this.biomes;
        }

        static {
            CODEC = ResourceKey.codec(Registry.BIOME_REGISTRY).listOf().fieldOf("biome_is").xmap(SurfaceRules::isBiome, BiomeConditionSource::biomes).codec();
        }
    }

    private static record NoiseThresholdConditionSource(String name, NormalNoise.NoiseParameters noise, double minThreshold, double maxThreshold) implements ConditionSource {
        static final Codec<NoiseThresholdConditionSource> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.STRING.fieldOf("name").forGetter(NoiseThresholdConditionSource::name), NormalNoise.NoiseParameters.CODEC.fieldOf("noise").forGetter(NoiseThresholdConditionSource::noise), Codec.DOUBLE.fieldOf("min_threshold").forGetter(NoiseThresholdConditionSource::minThreshold), Codec.DOUBLE.fieldOf("max_threshold").forGetter(NoiseThresholdConditionSource::maxThreshold)).apply(instance, (Function4)(NoiseThresholdConditionSource::new));
        });

        NoiseThresholdConditionSource(String string, NormalNoise.NoiseParameters noiseParameters, double d, double e) {
            this.name = string;
            this.noise = noiseParameters;
            this.minThreshold = d;
            this.maxThreshold = e;
        }

        public Codec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(Context context) {
            final NormalNoise normalNoise = context.system.getOrCreateNoise(this.name, this.noise);

            class NoiseThresholdCondition extends LazyCondition<NoiseThresholdConditionState> {
                protected boolean compute(NoiseThresholdConditionState noiseThresholdConditionState) {
                    double d = normalNoise.getValue((double)noiseThresholdConditionState.blockX, 0.0, (double)noiseThresholdConditionState.blockZ);
                    return d >= NoiseThresholdConditionSource.this.minThreshold && d <= NoiseThresholdConditionSource.this.maxThreshold;
                }
            }

            NoiseThresholdCondition lvt3 = new NoiseThresholdCondition();
            context.noiseThresholdConditions.add(lvt3);
            return lvt3;
        }

        public String name() {
            return this.name;
        }

        public NormalNoise.NoiseParameters noise() {
            return this.noise;
        }

        public double minThreshold() {
            return this.minThreshold;
        }

        public double maxThreshold() {
            return this.maxThreshold;
        }
    }

    private static enum Steep implements ConditionSource {
        INSTANCE;

        static final Codec<Steep> CODEC = Codec.unit((Object)INSTANCE);

        public Codec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(Context context) {
            return context.steep;
        }
    }

    private static enum Hole implements ConditionSource {
        INSTANCE;

        static final Codec<Hole> CODEC = Codec.unit((Object)INSTANCE);

        public Codec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(Context context) {
            return context.hole;
        }
    }

    private static enum Temperature implements ConditionSource {
        INSTANCE;

        static final Codec<Temperature> CODEC = Codec.unit((Object)INSTANCE);

        public Codec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(Context context) {
            return context.temperature;
        }
    }

    static record TestRuleSource(ConditionSource ifTrue, RuleSource thenRun) implements RuleSource {
        static final Codec<TestRuleSource> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(SurfaceRules.ConditionSource.CODEC.fieldOf("if_true").forGetter(TestRuleSource::ifTrue), SurfaceRules.RuleSource.CODEC.fieldOf("then_run").forGetter(TestRuleSource::thenRun)).apply(instance, (BiFunction)(TestRuleSource::new));
        });

        TestRuleSource(ConditionSource conditionSource, RuleSource ruleSource) {
            this.ifTrue = conditionSource;
            this.thenRun = ruleSource;
        }

        public Codec<? extends RuleSource> codec() {
            return CODEC;
        }

        public SurfaceRule apply(Context context) {
            return new TestRule((Condition)this.ifTrue.apply(context), (SurfaceRule)this.thenRun.apply(context));
        }

        public ConditionSource ifTrue() {
            return this.ifTrue;
        }

        public RuleSource thenRun() {
            return this.thenRun;
        }
    }

    public interface RuleSource extends Function<Context, SurfaceRule> {
        Codec<RuleSource> CODEC = Registry.RULE.dispatch(RuleSource::codec, Function.identity());

        static Codec<? extends RuleSource> bootstrap() {
            Registry.register(Registry.RULE, (String)"bandlands", SurfaceRules.Bandlands.CODEC);
            Registry.register(Registry.RULE, (String)"block", SurfaceRules.BlockRuleSource.CODEC);
            Registry.register(Registry.RULE, (String)"sequence", SurfaceRules.SequenceRuleSource.CODEC);
            Registry.register(Registry.RULE, (String)"condition", SurfaceRules.TestRuleSource.CODEC);
            return (Codec)Registry.RULE.iterator().next();
        }

        Codec<? extends RuleSource> codec();
    }

    static record SequenceRuleSource(List<RuleSource> sequence) implements RuleSource {
        static final Codec<SequenceRuleSource> CODEC;

        SequenceRuleSource(List<RuleSource> list) {
            this.sequence = list;
        }

        public Codec<? extends RuleSource> codec() {
            return CODEC;
        }

        public SurfaceRule apply(Context context) {
            if (this.sequence.size() == 1) {
                return (SurfaceRule)((RuleSource)this.sequence.get(0)).apply(context);
            } else {
                ImmutableList.Builder<SurfaceRule> builder = ImmutableList.builder();
                Iterator var3 = this.sequence.iterator();

                while(var3.hasNext()) {
                    RuleSource ruleSource = (RuleSource)var3.next();
                    builder.add((Object)((SurfaceRule)ruleSource.apply(context)));
                }

                return new SequenceRule(builder.build());
            }
        }

        public List<RuleSource> sequence() {
            return this.sequence;
        }

        static {
            CODEC = SurfaceRules.RuleSource.CODEC.listOf().xmap(SequenceRuleSource::new, SequenceRuleSource::sequence).fieldOf("sequence").codec();
        }
    }

    static record BlockRuleSource(BlockState resultState, StateRule rule) implements RuleSource {
        static final Codec<BlockRuleSource> CODEC;

        BlockRuleSource(BlockState blockState) {
            this(blockState, new StateRule(blockState));
        }

        private BlockRuleSource(BlockState blockState, StateRule stateRule) {
            this.resultState = blockState;
            this.rule = stateRule;
        }

        public Codec<? extends RuleSource> codec() {
            return CODEC;
        }

        public SurfaceRule apply(Context context) {
            return this.rule;
        }

        public BlockState resultState() {
            return this.resultState;
        }

        public StateRule rule() {
            return this.rule;
        }

        static {
            CODEC = BlockState.CODEC.xmap(BlockRuleSource::new, BlockRuleSource::resultState).fieldOf("result_state").codec();
        }
    }

    private static enum Bandlands implements RuleSource {
        INSTANCE;

        static final Codec<Bandlands> CODEC = Codec.unit((Object)INSTANCE);

        public Codec<? extends RuleSource> codec() {
            return CODEC;
        }

        public SurfaceRule apply(Context context) {
            SurfaceSystem var10000 = context.system;
            Objects.requireNonNull(var10000);
            return var10000::getBand;
        }
    }

    private static record StoneDepthCheck(boolean addRunDepth, CaveSurface surfaceType) implements ConditionSource {
        static final Codec<StoneDepthCheck> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Codec.BOOL.fieldOf("add_run_depth").forGetter(StoneDepthCheck::addRunDepth), CaveSurface.CODEC.fieldOf("surface_type").forGetter(StoneDepthCheck::surfaceType)).apply(instance, (BiFunction)(StoneDepthCheck::new));
        });

        StoneDepthCheck(boolean bl, CaveSurface caveSurface) {
            this.addRunDepth = bl;
            this.surfaceType = caveSurface;
        }

        public Codec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(Context context) {
            final boolean bl = this.surfaceType == CaveSurface.CEILING;

            class StoneDepthCondition extends EagerCondition<YConditionState> {
                protected boolean compute(YConditionState yConditionState) {
                    return (bl ? yConditionState.stoneDepthBelow : yConditionState.stoneDepthAbove) <= 1 + (StoneDepthCheck.this.addRunDepth ? yConditionState.runDepth : 0);
                }
            }

            StoneDepthCondition lvt3 = new StoneDepthCondition();
            context.yConditions.add(lvt3);
            if (bl) {
                context.hasCeilingRules = true;
            }

            return lvt3;
        }

        public boolean addRunDepth() {
            return this.addRunDepth;
        }

        public CaveSurface surfaceType() {
            return this.surfaceType;
        }
    }

    private static record SequenceRule(List<SurfaceRule> rules) implements SurfaceRule {
        SequenceRule(List<SurfaceRule> list) {
            this.rules = list;
        }

        @Nullable
        public BlockState tryApply(int i, int j, int k) {
            Iterator var4 = this.rules.iterator();

            BlockState blockState;
            do {
                if (!var4.hasNext()) {
                    return null;
                }

                SurfaceRule surfaceRule = (SurfaceRule)var4.next();
                blockState = surfaceRule.tryApply(i, j, k);
            } while(blockState == null);

            return blockState;
        }

        public List<SurfaceRule> rules() {
            return this.rules;
        }
    }

    private static record TestRule(Condition condition, SurfaceRule followup) implements SurfaceRule {
        TestRule(Condition condition, SurfaceRule surfaceRule) {
            this.condition = condition;
            this.followup = surfaceRule;
        }

        @Nullable
        public BlockState tryApply(int i, int j, int k) {
            return !this.condition.test() ? null : this.followup.tryApply(i, j, k);
        }

        public Condition condition() {
            return this.condition;
        }

        public SurfaceRule followup() {
            return this.followup;
        }
    }

    private static record StateRule(BlockState state) implements SurfaceRule {
        StateRule(BlockState blockState) {
            this.state = blockState;
        }

        public BlockState tryApply(int i, int j, int k) {
            return this.state;
        }

        public BlockState state() {
            return this.state;
        }
    }

    protected interface SurfaceRule {
        @Nullable
        BlockState tryApply(int var1, int var2, int var3);
    }

    private static record NoiseThresholdConditionState(int blockX, int blockZ) {
        NoiseThresholdConditionState(int i, int j) {
            this.blockX = i;
            this.blockZ = j;
        }

        public int blockX() {
            return this.blockX;
        }

        public int blockZ() {
            return this.blockZ;
        }
    }

    static record YConditionState(int blockY, int stoneDepthAbove, int stoneDepthBelow, int runDepth, int waterHeight) {
        YConditionState(int i, int j, int k, int l, int m) {
            this.blockY = i;
            this.stoneDepthAbove = j;
            this.stoneDepthBelow = k;
            this.runDepth = l;
            this.waterHeight = m;
        }

        public int blockY() {
            return this.blockY;
        }

        public int stoneDepthAbove() {
            return this.stoneDepthAbove;
        }

        public int stoneDepthBelow() {
            return this.stoneDepthBelow;
        }

        public int runDepth() {
            return this.runDepth;
        }

        public int waterHeight() {
            return this.waterHeight;
        }
    }

    private static record NotCondition(Condition target) implements Condition {
        NotCondition(Condition condition) {
            this.target = condition;
        }

        public boolean test() {
            return !this.target.test();
        }

        public Condition target() {
            return this.target;
        }
    }

    private abstract static class LazyCondition<S> implements UpdatableCondition<S> {
        @Nullable
        private S state;
        @Nullable
        Boolean result;

        LazyCondition() {
        }

        public void update(S object) {
            this.state = object;
            this.result = null;
        }

        public boolean test() {
            if (this.result == null) {
                if (this.state == null) {
                    throw new IllegalStateException("Calling test without update");
                }

                this.result = this.compute(this.state);
            }

            return this.result;
        }

        protected abstract boolean compute(S var1);
    }

    private abstract static class EagerCondition<S> implements UpdatableCondition<S> {
        boolean state = false;

        EagerCondition() {
        }

        public void update(S object) {
            this.state = this.compute(object);
        }

        public boolean test() {
            return this.state;
        }

        protected abstract boolean compute(S var1);
    }

    private interface UpdatableCondition<S> extends Condition {
        void update(S var1);
    }

    private interface Condition {
        boolean test();
    }

    protected static final class Context {
        final SurfaceSystem system;
        final UpdatableCondition<TemperatureHelperCondition.State> temperature = new TemperatureHelperCondition();
        final UpdatableCondition<SteepMaterialCondition.State> steep = new SteepMaterialCondition();
        final UpdatableCondition<Integer> hole = new HoleCondition();
        final List<UpdatableCondition<ResourceKey<Biome>>> biomeConditions = new ObjectArrayList();
        final List<UpdatableCondition<NoiseThresholdConditionState>> noiseThresholdConditions = new ObjectArrayList();
        final List<UpdatableCondition<YConditionState>> yConditions = new ObjectArrayList();
        boolean hasCeilingRules;
        final WorldGenerationContext context;

        protected Context(SurfaceSystem surfaceSystem, WorldGenerationContext worldGenerationContext) {
            this.system = surfaceSystem;
            this.context = worldGenerationContext;
        }

        protected void updateXZ(ChunkAccess chunkAccess, int i, int j, int k) {
            NoiseThresholdConditionState noiseThresholdConditionState = new NoiseThresholdConditionState(i, j);
            Iterator var6 = this.noiseThresholdConditions.iterator();

            while(var6.hasNext()) {
                UpdatableCondition<NoiseThresholdConditionState> updatableCondition = (UpdatableCondition)var6.next();
                updatableCondition.update(noiseThresholdConditionState);
            }

            this.steep.update(new SteepMaterialCondition.State(chunkAccess, i, j));
            this.hole.update(k);
        }

        protected void updateY(ResourceKey<Biome> resourceKey, Biome biome, int i, int j, int k, int l, int m, int n, int o) {
            Iterator var10 = this.biomeConditions.iterator();

            while(var10.hasNext()) {
                UpdatableCondition<ResourceKey<Biome>> updatableCondition = (UpdatableCondition)var10.next();
                updatableCondition.update(resourceKey);
            }

            YConditionState yConditionState = new YConditionState(n, j, k, i, l);
            Iterator var14 = this.yConditions.iterator();

            while(var14.hasNext()) {
                UpdatableCondition<YConditionState> updatableCondition2 = (UpdatableCondition)var14.next();
                updatableCondition2.update(yConditionState);
            }

            this.temperature.update(new TemperatureHelperCondition.State(biome, m, n, o));
        }

        protected boolean hasCeilingRules() {
            return this.hasCeilingRules;
        }

        private static class TemperatureHelperCondition extends LazyCondition<State> {
            TemperatureHelperCondition() {
            }

            protected boolean compute(State state) {
                return state.biome.getTemperature(new BlockPos(state.blockX, state.blockY, state.blockZ)) < 0.15F;
            }

            private static record State(Biome biome, int blockX, int blockY, int blockZ) {
                State(Biome biome, int i, int j, int k) {
                    this.biome = biome;
                    this.blockX = i;
                    this.blockY = j;
                    this.blockZ = k;
                }

                public Biome biome() {
                    return this.biome;
                }

                public int blockX() {
                    return this.blockX;
                }

                public int blockY() {
                    return this.blockY;
                }

                public int blockZ() {
                    return this.blockZ;
                }
            }
        }

        private static class SteepMaterialCondition extends LazyCondition<State> {
            SteepMaterialCondition() {
            }

            protected boolean compute(State state) {
                int i = state.blockX & 15;
                int j = state.blockZ & 15;
                int k = Math.max(j - 1, 0);
                int l = Math.min(j + 1, 15);
                int m = state.chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, i, k);
                int n = state.chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, i, l);
                if (n >= m + 4) {
                    return true;
                } else {
                    int o = Math.max(i - 1, 0);
                    int p = Math.min(i + 1, 15);
                    int q = state.chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, o, j);
                    int r = state.chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, p, j);
                    return q >= r + 4;
                }
            }

            private static record State(ChunkAccess chunk, int blockX, int blockZ) {
                State(ChunkAccess chunkAccess, int i, int j) {
                    this.chunk = chunkAccess;
                    this.blockX = i;
                    this.blockZ = j;
                }

                public ChunkAccess chunk() {
                    return this.chunk;
                }

                public int blockX() {
                    return this.blockX;
                }

                public int blockZ() {
                    return this.blockZ;
                }
            }
        }

        private static final class HoleCondition extends EagerCondition<Integer> {
            HoleCondition() {
            }

            protected boolean compute(Integer integer) {
                return integer <= 0;
            }
        }
    }
}

