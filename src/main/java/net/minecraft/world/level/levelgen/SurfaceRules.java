package net.minecraft.world.level.levelgen;

import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.placement.CaveSurface;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class SurfaceRules {
    public static final ConditionSource ON_FLOOR;
    public static final ConditionSource UNDER_FLOOR;
    public static final ConditionSource DEEP_UNDER_FLOOR;
    public static final ConditionSource VERY_DEEP_UNDER_FLOOR;
    public static final ConditionSource ON_CEILING;
    public static final ConditionSource UNDER_CEILING;

    public static ConditionSource stoneDepthCheck(int i, boolean bl, CaveSurface caveSurface) {
        return new StoneDepthCheck(i, bl, 0, caveSurface);
    }

    public static ConditionSource stoneDepthCheck(int i, boolean bl, int j, CaveSurface caveSurface) {
        return new StoneDepthCheck(i, bl, j, caveSurface);
    }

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

    public static ConditionSource noiseCondition(ResourceKey<NormalNoise.NoiseParameters> resourceKey, double d) {
        return noiseCondition(resourceKey, d, Double.MAX_VALUE);
    }

    public static ConditionSource noiseCondition(ResourceKey<NormalNoise.NoiseParameters> resourceKey, double d, double e) {
        return new NoiseThresholdConditionSource(resourceKey, d, e);
    }

    public static ConditionSource verticalGradient(String string, VerticalAnchor verticalAnchor, VerticalAnchor verticalAnchor2) {
        return new VerticalGradientConditionSource(new ResourceLocation(string), verticalAnchor, verticalAnchor2);
    }

    public static ConditionSource steep() {
        return SurfaceRules.Steep.INSTANCE;
    }

    public static ConditionSource hole() {
        return SurfaceRules.Hole.INSTANCE;
    }

    public static ConditionSource abovePreliminarySurface() {
        return SurfaceRules.AbovePreliminarySurface.INSTANCE;
    }

    public static ConditionSource temperature() {
        return SurfaceRules.Temperature.INSTANCE;
    }

    public static RuleSource ifTrue(ConditionSource conditionSource, RuleSource ruleSource) {
        return new TestRuleSource(conditionSource, ruleSource);
    }

    public static RuleSource sequence(RuleSource... ruleSources) {
        if (ruleSources.length == 0) {
            throw new IllegalArgumentException("Need at least 1 rule for a sequence");
        } else {
            return new SequenceRuleSource(Arrays.asList(ruleSources));
        }
    }

    public static RuleSource state(BlockState blockState) {
        return new BlockRuleSource(blockState);
    }

    public static RuleSource bandlands() {
        return SurfaceRules.Bandlands.INSTANCE;
    }

    static <A> Codec<? extends A> register(Registry<Codec<? extends A>> registry, String string, KeyDispatchDataCodec<? extends A> keyDispatchDataCodec) {
        return (Codec)Registry.register(registry, (String)string, keyDispatchDataCodec.codec());
    }

    static {
        ON_FLOOR = stoneDepthCheck(0, false, CaveSurface.FLOOR);
        UNDER_FLOOR = stoneDepthCheck(0, true, CaveSurface.FLOOR);
        DEEP_UNDER_FLOOR = stoneDepthCheck(0, true, 6, CaveSurface.FLOOR);
        VERY_DEEP_UNDER_FLOOR = stoneDepthCheck(0, true, 30, CaveSurface.FLOOR);
        ON_CEILING = stoneDepthCheck(0, false, CaveSurface.CEILING);
        UNDER_CEILING = stoneDepthCheck(0, true, CaveSurface.CEILING);
    }

    private static record StoneDepthCheck(int offset, boolean addSurfaceDepth, int secondaryDepthRange, CaveSurface surfaceType) implements ConditionSource {
        static final KeyDispatchDataCodec<StoneDepthCheck> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(Codec.INT.fieldOf("offset").forGetter(StoneDepthCheck::offset), Codec.BOOL.fieldOf("add_surface_depth").forGetter(StoneDepthCheck::addSurfaceDepth), Codec.INT.fieldOf("secondary_depth_range").forGetter(StoneDepthCheck::secondaryDepthRange), CaveSurface.CODEC.fieldOf("surface_type").forGetter(StoneDepthCheck::surfaceType)).apply(instance, (Function4)(StoneDepthCheck::new));
        }));

        StoneDepthCheck(int i, boolean bl, int j, CaveSurface caveSurface) {
            this.offset = i;
            this.addSurfaceDepth = bl;
            this.secondaryDepthRange = j;
            this.surfaceType = caveSurface;
        }

        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(final Context context) {
            final boolean bl = this.surfaceType == CaveSurface.CEILING;

            class StoneDepthCondition extends LazyYCondition {
                StoneDepthCondition() {
                    super(context);
                }

                protected boolean compute() {
                    int i = bl ? this.context.stoneDepthBelow : this.context.stoneDepthAbove;
                    int j = StoneDepthCheck.this.addSurfaceDepth ? this.context.surfaceDepth : 0;
                    int k = StoneDepthCheck.this.secondaryDepthRange == 0 ? 0 : (int)Mth.map(this.context.getSurfaceSecondary(), -1.0, 1.0, 0.0, (double)StoneDepthCheck.this.secondaryDepthRange);
                    return i <= 1 + StoneDepthCheck.this.offset + j + k;
                }
            }

            return new StoneDepthCondition();
        }

        public int offset() {
            return this.offset;
        }

        public boolean addSurfaceDepth() {
            return this.addSurfaceDepth;
        }

        public int secondaryDepthRange() {
            return this.secondaryDepthRange;
        }

        public CaveSurface surfaceType() {
            return this.surfaceType;
        }
    }

    static record NotConditionSource(ConditionSource target) implements ConditionSource {
        static final KeyDispatchDataCodec<NotConditionSource> CODEC;

        NotConditionSource(ConditionSource conditionSource) {
            this.target = conditionSource;
        }

        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(Context context) {
            return new NotCondition((Condition)this.target.apply(context));
        }

        public ConditionSource target() {
            return this.target;
        }

        static {
            CODEC = KeyDispatchDataCodec.of(SurfaceRules.ConditionSource.CODEC.xmap(NotConditionSource::new, NotConditionSource::target).fieldOf("invert"));
        }
    }

    public interface ConditionSource extends Function<Context, Condition> {
        Codec<ConditionSource> CODEC = BuiltInRegistries.MATERIAL_CONDITION.byNameCodec().dispatch((conditionSource) -> {
            return conditionSource.codec().codec();
        }, Function.identity());

        static Codec<? extends ConditionSource> bootstrap(Registry<Codec<? extends ConditionSource>> registry) {
            SurfaceRules.register(registry, "biome", SurfaceRules.BiomeConditionSource.CODEC);
            SurfaceRules.register(registry, "noise_threshold", SurfaceRules.NoiseThresholdConditionSource.CODEC);
            SurfaceRules.register(registry, "vertical_gradient", SurfaceRules.VerticalGradientConditionSource.CODEC);
            SurfaceRules.register(registry, "y_above", SurfaceRules.YConditionSource.CODEC);
            SurfaceRules.register(registry, "water", SurfaceRules.WaterConditionSource.CODEC);
            SurfaceRules.register(registry, "temperature", SurfaceRules.Temperature.CODEC);
            SurfaceRules.register(registry, "steep", SurfaceRules.Steep.CODEC);
            SurfaceRules.register(registry, "not", SurfaceRules.NotConditionSource.CODEC);
            SurfaceRules.register(registry, "hole", SurfaceRules.Hole.CODEC);
            SurfaceRules.register(registry, "above_preliminary_surface", SurfaceRules.AbovePreliminarySurface.CODEC);
            return SurfaceRules.register(registry, "stone_depth", SurfaceRules.StoneDepthCheck.CODEC);
        }

        KeyDispatchDataCodec<? extends ConditionSource> codec();
    }

    private static record YConditionSource(VerticalAnchor anchor, int surfaceDepthMultiplier, boolean addStoneDepth) implements ConditionSource {
        static final KeyDispatchDataCodec<YConditionSource> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(VerticalAnchor.CODEC.fieldOf("anchor").forGetter(YConditionSource::anchor), Codec.intRange(-20, 20).fieldOf("surface_depth_multiplier").forGetter(YConditionSource::surfaceDepthMultiplier), Codec.BOOL.fieldOf("add_stone_depth").forGetter(YConditionSource::addStoneDepth)).apply(instance, (Function3)(YConditionSource::new));
        }));

        YConditionSource(VerticalAnchor verticalAnchor, int i, boolean bl) {
            this.anchor = verticalAnchor;
            this.surfaceDepthMultiplier = i;
            this.addStoneDepth = bl;
        }

        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(final Context context) {
            class YCondition extends LazyYCondition {
                YCondition() {
                    super(context);
                }

                protected boolean compute() {
                    return this.context.blockY + (YConditionSource.this.addStoneDepth ? this.context.stoneDepthAbove : 0) >= YConditionSource.this.anchor.resolveY(this.context.context) + this.context.surfaceDepth * YConditionSource.this.surfaceDepthMultiplier;
                }
            }

            return new YCondition();
        }

        public VerticalAnchor anchor() {
            return this.anchor;
        }

        public int surfaceDepthMultiplier() {
            return this.surfaceDepthMultiplier;
        }

        public boolean addStoneDepth() {
            return this.addStoneDepth;
        }
    }

    private static record WaterConditionSource(int offset, int surfaceDepthMultiplier, boolean addStoneDepth) implements ConditionSource {
        static final KeyDispatchDataCodec<WaterConditionSource> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(Codec.INT.fieldOf("offset").forGetter(WaterConditionSource::offset), Codec.intRange(-20, 20).fieldOf("surface_depth_multiplier").forGetter(WaterConditionSource::surfaceDepthMultiplier), Codec.BOOL.fieldOf("add_stone_depth").forGetter(WaterConditionSource::addStoneDepth)).apply(instance, (Function3)(WaterConditionSource::new));
        }));

        WaterConditionSource(int i, int j, boolean bl) {
            this.offset = i;
            this.surfaceDepthMultiplier = j;
            this.addStoneDepth = bl;
        }

        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(final Context context) {
            class WaterCondition extends LazyYCondition {
                WaterCondition() {
                    super(context);
                }

                protected boolean compute() {
                    return this.context.waterHeight == Integer.MIN_VALUE || this.context.blockY + (WaterConditionSource.this.addStoneDepth ? this.context.stoneDepthAbove : 0) >= this.context.waterHeight + WaterConditionSource.this.offset + this.context.surfaceDepth * WaterConditionSource.this.surfaceDepthMultiplier;
                }
            }

            return new WaterCondition();
        }

        public int offset() {
            return this.offset;
        }

        public int surfaceDepthMultiplier() {
            return this.surfaceDepthMultiplier;
        }

        public boolean addStoneDepth() {
            return this.addStoneDepth;
        }
    }

    private static final class BiomeConditionSource implements ConditionSource {
        static final KeyDispatchDataCodec<BiomeConditionSource> CODEC;
        private final List<ResourceKey<Biome>> biomes;
        final Predicate<ResourceKey<Biome>> biomeNameTest;

        BiomeConditionSource(List<ResourceKey<Biome>> list) {
            this.biomes = list;
            Set var10001 = Set.copyOf(list);
            Objects.requireNonNull(var10001);
            this.biomeNameTest = var10001::contains;
        }

        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(final Context context) {
            class BiomeCondition extends LazyYCondition {
                BiomeCondition() {
                    super(context);
                }

                protected boolean compute() {
                    return ((Holder)this.context.biome.get()).is(BiomeConditionSource.this.biomeNameTest);
                }
            }

            return new BiomeCondition();
        }

        public boolean equals(Object object) {
            if (this == object) {
                return true;
            } else if (object instanceof BiomeConditionSource) {
                BiomeConditionSource biomeConditionSource = (BiomeConditionSource)object;
                return this.biomes.equals(biomeConditionSource.biomes);
            } else {
                return false;
            }
        }

        public int hashCode() {
            return this.biomes.hashCode();
        }

        public String toString() {
            return "BiomeConditionSource[biomes=" + this.biomes + "]";
        }

        static {
            CODEC = KeyDispatchDataCodec.of(ResourceKey.codec(Registries.BIOME).listOf().fieldOf("biome_is").xmap(SurfaceRules::isBiome, (biomeConditionSource) -> {
                return biomeConditionSource.biomes;
            }));
        }
    }

    private static record NoiseThresholdConditionSource(ResourceKey<NormalNoise.NoiseParameters> noise, double minThreshold, double maxThreshold) implements ConditionSource {
        static final KeyDispatchDataCodec<NoiseThresholdConditionSource> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(ResourceKey.codec(Registries.NOISE).fieldOf("noise").forGetter(NoiseThresholdConditionSource::noise), Codec.DOUBLE.fieldOf("min_threshold").forGetter(NoiseThresholdConditionSource::minThreshold), Codec.DOUBLE.fieldOf("max_threshold").forGetter(NoiseThresholdConditionSource::maxThreshold)).apply(instance, (Function3)(NoiseThresholdConditionSource::new));
        }));

        NoiseThresholdConditionSource(ResourceKey<NormalNoise.NoiseParameters> resourceKey, double d, double e) {
            this.noise = resourceKey;
            this.minThreshold = d;
            this.maxThreshold = e;
        }

        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(final Context context) {
            final NormalNoise normalNoise = context.randomState.getOrCreateNoise(this.noise);

            class NoiseThresholdCondition extends LazyXZCondition {
                NoiseThresholdCondition() {
                    super(context);
                }

                protected boolean compute() {
                    double d = normalNoise.getValue((double)this.context.blockX, 0.0, (double)this.context.blockZ);
                    return d >= NoiseThresholdConditionSource.this.minThreshold && d <= NoiseThresholdConditionSource.this.maxThreshold;
                }
            }

            return new NoiseThresholdCondition();
        }

        public ResourceKey<NormalNoise.NoiseParameters> noise() {
            return this.noise;
        }

        public double minThreshold() {
            return this.minThreshold;
        }

        public double maxThreshold() {
            return this.maxThreshold;
        }
    }

    private static record VerticalGradientConditionSource(ResourceLocation randomName, VerticalAnchor trueAtAndBelow, VerticalAnchor falseAtAndAbove) implements ConditionSource {
        static final KeyDispatchDataCodec<VerticalGradientConditionSource> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(ResourceLocation.CODEC.fieldOf("random_name").forGetter(VerticalGradientConditionSource::randomName), VerticalAnchor.CODEC.fieldOf("true_at_and_below").forGetter(VerticalGradientConditionSource::trueAtAndBelow), VerticalAnchor.CODEC.fieldOf("false_at_and_above").forGetter(VerticalGradientConditionSource::falseAtAndAbove)).apply(instance, (Function3)(VerticalGradientConditionSource::new));
        }));

        VerticalGradientConditionSource(ResourceLocation resourceLocation, VerticalAnchor verticalAnchor, VerticalAnchor verticalAnchor2) {
            this.randomName = resourceLocation;
            this.trueAtAndBelow = verticalAnchor;
            this.falseAtAndAbove = verticalAnchor2;
        }

        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(final Context context) {
            final int i = this.trueAtAndBelow().resolveY(context.context);
            final int j = this.falseAtAndAbove().resolveY(context.context);
            final PositionalRandomFactory positionalRandomFactory = context.randomState.getOrCreateRandomFactory(this.randomName());

            class VerticalGradientCondition extends LazyYCondition {
                VerticalGradientCondition() {
                    super(context);
                }

                protected boolean compute() {
                    int ix = this.context.blockY;
                    if (ix <= i) {
                        return true;
                    } else if (ix >= j) {
                        return false;
                    } else {
                        double d = Mth.map((double)ix, (double)i, (double)j, 1.0, 0.0);
                        RandomSource randomSource = positionalRandomFactory.at(this.context.blockX, ix, this.context.blockZ);
                        return (double)randomSource.nextFloat() < d;
                    }
                }
            }

            return new VerticalGradientCondition();
        }

        public ResourceLocation randomName() {
            return this.randomName;
        }

        public VerticalAnchor trueAtAndBelow() {
            return this.trueAtAndBelow;
        }

        public VerticalAnchor falseAtAndAbove() {
            return this.falseAtAndAbove;
        }
    }

    private static enum Steep implements ConditionSource {
        INSTANCE;

        static final KeyDispatchDataCodec<Steep> CODEC = KeyDispatchDataCodec.of(MapCodec.unit((Object)INSTANCE));

        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(Context context) {
            return context.steep;
        }
    }

    private static enum Hole implements ConditionSource {
        INSTANCE;

        static final KeyDispatchDataCodec<Hole> CODEC = KeyDispatchDataCodec.of(MapCodec.unit((Object)INSTANCE));

        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(Context context) {
            return context.hole;
        }
    }

    private static enum AbovePreliminarySurface implements ConditionSource {
        INSTANCE;

        static final KeyDispatchDataCodec<AbovePreliminarySurface> CODEC = KeyDispatchDataCodec.of(MapCodec.unit((Object)INSTANCE));

        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(Context context) {
            return context.abovePreliminarySurface;
        }
    }

    private static enum Temperature implements ConditionSource {
        INSTANCE;

        static final KeyDispatchDataCodec<Temperature> CODEC = KeyDispatchDataCodec.of(MapCodec.unit((Object)INSTANCE));

        public KeyDispatchDataCodec<? extends ConditionSource> codec() {
            return CODEC;
        }

        public Condition apply(Context context) {
            return context.temperature;
        }
    }

    static record TestRuleSource(ConditionSource ifTrue, RuleSource thenRun) implements RuleSource {
        static final KeyDispatchDataCodec<TestRuleSource> CODEC = KeyDispatchDataCodec.of(RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(SurfaceRules.ConditionSource.CODEC.fieldOf("if_true").forGetter(TestRuleSource::ifTrue), SurfaceRules.RuleSource.CODEC.fieldOf("then_run").forGetter(TestRuleSource::thenRun)).apply(instance, (BiFunction)(TestRuleSource::new));
        }));

        TestRuleSource(ConditionSource conditionSource, RuleSource ruleSource) {
            this.ifTrue = conditionSource;
            this.thenRun = ruleSource;
        }

        public KeyDispatchDataCodec<? extends RuleSource> codec() {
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
        Codec<RuleSource> CODEC = BuiltInRegistries.MATERIAL_RULE.byNameCodec().dispatch((ruleSource) -> {
            return ruleSource.codec().codec();
        }, Function.identity());

        static Codec<? extends RuleSource> bootstrap(Registry<Codec<? extends RuleSource>> registry) {
            SurfaceRules.register(registry, "bandlands", SurfaceRules.Bandlands.CODEC);
            SurfaceRules.register(registry, "block", SurfaceRules.BlockRuleSource.CODEC);
            SurfaceRules.register(registry, "sequence", SurfaceRules.SequenceRuleSource.CODEC);
            return SurfaceRules.register(registry, "condition", SurfaceRules.TestRuleSource.CODEC);
        }

        KeyDispatchDataCodec<? extends RuleSource> codec();
    }

    static record SequenceRuleSource(List<RuleSource> sequence) implements RuleSource {
        static final KeyDispatchDataCodec<SequenceRuleSource> CODEC;

        SequenceRuleSource(List<RuleSource> list) {
            this.sequence = list;
        }

        public KeyDispatchDataCodec<? extends RuleSource> codec() {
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
            CODEC = KeyDispatchDataCodec.of(SurfaceRules.RuleSource.CODEC.listOf().xmap(SequenceRuleSource::new, SequenceRuleSource::sequence).fieldOf("sequence"));
        }
    }

    static record BlockRuleSource(BlockState resultState, StateRule rule) implements RuleSource {
        static final KeyDispatchDataCodec<BlockRuleSource> CODEC;

        BlockRuleSource(BlockState blockState) {
            this(blockState, new StateRule(blockState));
        }

        private BlockRuleSource(BlockState blockState, StateRule stateRule) {
            this.resultState = blockState;
            this.rule = stateRule;
        }

        public KeyDispatchDataCodec<? extends RuleSource> codec() {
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
            CODEC = KeyDispatchDataCodec.of(BlockState.CODEC.xmap(BlockRuleSource::new, BlockRuleSource::resultState).fieldOf("result_state"));
        }
    }

    private static enum Bandlands implements RuleSource {
        INSTANCE;

        static final KeyDispatchDataCodec<Bandlands> CODEC = KeyDispatchDataCodec.of(MapCodec.unit((Object)INSTANCE));

        public KeyDispatchDataCodec<? extends RuleSource> codec() {
            return CODEC;
        }

        public SurfaceRule apply(Context context) {
            SurfaceSystem var10000 = context.system;
            Objects.requireNonNull(var10000);
            return var10000::getBand;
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

    private abstract static class LazyYCondition extends LazyCondition {
        protected LazyYCondition(Context context) {
            super(context);
        }

        protected long getContextLastUpdate() {
            return this.context.lastUpdateY;
        }
    }

    private abstract static class LazyXZCondition extends LazyCondition {
        protected LazyXZCondition(Context context) {
            super(context);
        }

        protected long getContextLastUpdate() {
            return this.context.lastUpdateXZ;
        }
    }

    private abstract static class LazyCondition implements Condition {
        protected final Context context;
        private long lastUpdate;
        @Nullable
        Boolean result;

        protected LazyCondition(Context context) {
            this.context = context;
            this.lastUpdate = this.getContextLastUpdate() - 1L;
        }

        public boolean test() {
            long l = this.getContextLastUpdate();
            if (l == this.lastUpdate) {
                if (this.result == null) {
                    throw new IllegalStateException("Update triggered but the result is null");
                } else {
                    return this.result;
                }
            } else {
                this.lastUpdate = l;
                this.result = this.compute();
                return this.result;
            }
        }

        protected abstract long getContextLastUpdate();

        protected abstract boolean compute();
    }

    private interface Condition {
        boolean test();
    }

    protected static final class Context {
        private static final int HOW_FAR_BELOW_PRELIMINARY_SURFACE_LEVEL_TO_BUILD_SURFACE = 8;
        private static final int SURFACE_CELL_BITS = 4;
        private static final int SURFACE_CELL_SIZE = 16;
        private static final int SURFACE_CELL_MASK = 15;
        final SurfaceSystem system;
        final Condition temperature = new TemperatureHelperCondition(this);
        final Condition steep = new SteepMaterialCondition(this);
        final Condition hole = new HoleCondition(this);
        final Condition abovePreliminarySurface = new AbovePreliminarySurfaceCondition();
        final RandomState randomState;
        final ChunkAccess chunk;
        private final NoiseChunk noiseChunk;
        private final Function<BlockPos, Holder<Biome>> biomeGetter;
        final WorldGenerationContext context;
        private long lastPreliminarySurfaceCellOrigin = Long.MAX_VALUE;
        private final int[] preliminarySurfaceCache = new int[4];
        long lastUpdateXZ = -9223372036854775807L;
        int blockX;
        int blockZ;
        int surfaceDepth;
        private long lastSurfaceDepth2Update;
        private double surfaceSecondary;
        private long lastMinSurfaceLevelUpdate;
        private int minSurfaceLevel;
        long lastUpdateY;
        final BlockPos.MutableBlockPos pos;
        Supplier<Holder<Biome>> biome;
        int blockY;
        int waterHeight;
        int stoneDepthBelow;
        int stoneDepthAbove;

        protected Context(SurfaceSystem surfaceSystem, RandomState randomState, ChunkAccess chunkAccess, NoiseChunk noiseChunk, Function<BlockPos, Holder<Biome>> function, Registry<Biome> registry, WorldGenerationContext worldGenerationContext) {
            this.lastSurfaceDepth2Update = this.lastUpdateXZ - 1L;
            this.lastMinSurfaceLevelUpdate = this.lastUpdateXZ - 1L;
            this.lastUpdateY = -9223372036854775807L;
            this.pos = new BlockPos.MutableBlockPos();
            this.system = surfaceSystem;
            this.randomState = randomState;
            this.chunk = chunkAccess;
            this.noiseChunk = noiseChunk;
            this.biomeGetter = function;
            this.context = worldGenerationContext;
        }

        protected void updateXZ(int i, int j) {
            ++this.lastUpdateXZ;
            ++this.lastUpdateY;
            this.blockX = i;
            this.blockZ = j;
            this.surfaceDepth = this.system.getSurfaceDepth(i, j);
        }

        protected void updateY(int i, int j, int k, int l, int m, int n) {
            ++this.lastUpdateY;
            this.biome = Suppliers.memoize(() -> {
                return (Holder)this.biomeGetter.apply(this.pos.set(l, m, n));
            });
            this.blockY = m;
            this.waterHeight = k;
            this.stoneDepthBelow = j;
            this.stoneDepthAbove = i;
        }

        protected double getSurfaceSecondary() {
            if (this.lastSurfaceDepth2Update != this.lastUpdateXZ) {
                this.lastSurfaceDepth2Update = this.lastUpdateXZ;
                this.surfaceSecondary = this.system.getSurfaceSecondary(this.blockX, this.blockZ);
            }

            return this.surfaceSecondary;
        }

        private static int blockCoordToSurfaceCell(int i) {
            return i >> 4;
        }

        private static int surfaceCellToBlockCoord(int i) {
            return i << 4;
        }

        protected int getMinSurfaceLevel() {
            if (this.lastMinSurfaceLevelUpdate != this.lastUpdateXZ) {
                this.lastMinSurfaceLevelUpdate = this.lastUpdateXZ;
                int i = blockCoordToSurfaceCell(this.blockX);
                int j = blockCoordToSurfaceCell(this.blockZ);
                long l = ChunkPos.asLong(i, j);
                if (this.lastPreliminarySurfaceCellOrigin != l) {
                    this.lastPreliminarySurfaceCellOrigin = l;
                    this.preliminarySurfaceCache[0] = this.noiseChunk.preliminarySurfaceLevel(surfaceCellToBlockCoord(i), surfaceCellToBlockCoord(j));
                    this.preliminarySurfaceCache[1] = this.noiseChunk.preliminarySurfaceLevel(surfaceCellToBlockCoord(i + 1), surfaceCellToBlockCoord(j));
                    this.preliminarySurfaceCache[2] = this.noiseChunk.preliminarySurfaceLevel(surfaceCellToBlockCoord(i), surfaceCellToBlockCoord(j + 1));
                    this.preliminarySurfaceCache[3] = this.noiseChunk.preliminarySurfaceLevel(surfaceCellToBlockCoord(i + 1), surfaceCellToBlockCoord(j + 1));
                }

                int k = Mth.floor(Mth.lerp2((double)((float)(this.blockX & 15) / 16.0F), (double)((float)(this.blockZ & 15) / 16.0F), (double)this.preliminarySurfaceCache[0], (double)this.preliminarySurfaceCache[1], (double)this.preliminarySurfaceCache[2], (double)this.preliminarySurfaceCache[3]));
                this.minSurfaceLevel = k + this.surfaceDepth - 8;
            }

            return this.minSurfaceLevel;
        }

        private static class TemperatureHelperCondition extends LazyYCondition {
            TemperatureHelperCondition(Context context) {
                super(context);
            }

            protected boolean compute() {
                return ((Biome)((Holder)this.context.biome.get()).value()).coldEnoughToSnow(this.context.pos.set(this.context.blockX, this.context.blockY, this.context.blockZ));
            }
        }

        private static class SteepMaterialCondition extends LazyXZCondition {
            SteepMaterialCondition(Context context) {
                super(context);
            }

            protected boolean compute() {
                int i = this.context.blockX & 15;
                int j = this.context.blockZ & 15;
                int k = Math.max(j - 1, 0);
                int l = Math.min(j + 1, 15);
                ChunkAccess chunkAccess = this.context.chunk;
                int m = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, i, k);
                int n = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, i, l);
                if (n >= m + 4) {
                    return true;
                } else {
                    int o = Math.max(i - 1, 0);
                    int p = Math.min(i + 1, 15);
                    int q = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, o, j);
                    int r = chunkAccess.getHeight(Heightmap.Types.WORLD_SURFACE_WG, p, j);
                    return q >= r + 4;
                }
            }
        }

        private static final class HoleCondition extends LazyXZCondition {
            HoleCondition(Context context) {
                super(context);
            }

            protected boolean compute() {
                return this.context.surfaceDepth <= 0;
            }
        }

        private final class AbovePreliminarySurfaceCondition implements Condition {
            AbovePreliminarySurfaceCondition() {
            }

            public boolean test() {
                return Context.this.blockY >= Context.this.getMinSurfaceLevel();
            }
        }
    }
}

