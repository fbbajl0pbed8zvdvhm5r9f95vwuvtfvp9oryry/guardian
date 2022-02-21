package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function6;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.doubles.Double2DoubleFunction;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.util.CubicSpline;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.ToFloatFunction;
import net.minecraft.world.level.biome.TerrainShaper;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import org.slf4j.Logger;

public final class DensityFunctions {
    private static final Codec<DensityFunction> CODEC;
    protected static final double MAX_REASONABLE_NOISE_VALUE = 1000000.0;
    static final Codec<Double> NOISE_VALUE_CODEC;
    public static final Codec<DensityFunction> DIRECT_CODEC;

    public static Codec<? extends DensityFunction> bootstrap(Registry<Codec<? extends DensityFunction>> registry) {
        register(registry, "blend_alpha", DensityFunctions.BlendAlpha.CODEC);
        register(registry, "blend_offset", DensityFunctions.BlendOffset.CODEC);
        register(registry, "beardifier", DensityFunctions.BeardifierMarker.CODEC);
        register(registry, "old_blended_noise", BlendedNoise.CODEC);
        Marker.Type[] var1 = DensityFunctions.Marker.Type.values();
        int var2 = var1.length;

        int var3;
        for(var3 = 0; var3 < var2; ++var3) {
            Marker.Type type = var1[var3];
            register(registry, type.getSerializedName(), type.codec);
        }

        register(registry, "noise", DensityFunctions.Noise.CODEC);
        register(registry, "end_islands", DensityFunctions.EndIslandDensityFunction.CODEC);
        register(registry, "weird_scaled_sampler", DensityFunctions.WeirdScaledSampler.CODEC);
        register(registry, "shifted_noise", DensityFunctions.ShiftedNoise.CODEC);
        register(registry, "range_choice", DensityFunctions.RangeChoice.CODEC);
        register(registry, "shift_a", DensityFunctions.ShiftA.CODEC);
        register(registry, "shift_b", DensityFunctions.ShiftB.CODEC);
        register(registry, "shift", DensityFunctions.Shift.CODEC);
        register(registry, "blend_density", DensityFunctions.BlendDensity.CODEC);
        register(registry, "clamp", DensityFunctions.Clamp.CODEC);
        Mapped.Type[] var5 = DensityFunctions.Mapped.Type.values();
        var2 = var5.length;

        for(var3 = 0; var3 < var2; ++var3) {
            Mapped.Type type2 = var5[var3];
            register(registry, type2.getSerializedName(), type2.codec);
        }

        register(registry, "slide", DensityFunctions.Slide.CODEC);
        TwoArgumentSimpleFunction.Type[] var6 = DensityFunctions.TwoArgumentSimpleFunction.Type.values();
        var2 = var6.length;

        for(var3 = 0; var3 < var2; ++var3) {
            TwoArgumentSimpleFunction.Type type3 = var6[var3];
            register(registry, type3.getSerializedName(), type3.codec);
        }

        register(registry, "spline", DensityFunctions.Spline.CODEC);
        register(registry, "terrain_shaper_spline", DensityFunctions.TerrainShaperSpline.CODEC);
        register(registry, "constant", DensityFunctions.Constant.CODEC);
        return register(registry, "y_clamped_gradient", DensityFunctions.YClampedGradient.CODEC);
    }

    private static Codec<? extends DensityFunction> register(Registry<Codec<? extends DensityFunction>> registry, String string, Codec<? extends DensityFunction> codec) {
        return (Codec)Registry.register(registry, (String)string, codec);
    }

    static <A, O> Codec<O> singleArgumentCodec(Codec<A> codec, Function<A, O> function, Function<O, A> function2) {
        return codec.fieldOf("argument").xmap(function, function2).codec();
    }

    static <O> Codec<O> singleFunctionArgumentCodec(Function<DensityFunction, O> function, Function<O, DensityFunction> function2) {
        return singleArgumentCodec(DensityFunction.HOLDER_HELPER_CODEC, function, function2);
    }

    static <O> Codec<O> doubleFunctionArgumentCodec(BiFunction<DensityFunction, DensityFunction, O> biFunction, Function<O, DensityFunction> function, Function<O, DensityFunction> function2) {
        return RecordCodecBuilder.create((instance) -> {
            return instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("argument1").forGetter(function), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("argument2").forGetter(function2)).apply(instance, (BiFunction)biFunction);
        });
    }

    static <O> Codec<O> makeCodec(MapCodec<O> mapCodec) {
        return mapCodec.codec();
    }

    private DensityFunctions() {
    }

    public static DensityFunction interpolated(DensityFunction densityFunction) {
        return new Marker(DensityFunctions.Marker.Type.Interpolated, densityFunction);
    }

    public static DensityFunction flatCache(DensityFunction densityFunction) {
        return new Marker(DensityFunctions.Marker.Type.FlatCache, densityFunction);
    }

    public static DensityFunction cache2d(DensityFunction densityFunction) {
        return new Marker(DensityFunctions.Marker.Type.Cache2D, densityFunction);
    }

    public static DensityFunction cacheOnce(DensityFunction densityFunction) {
        return new Marker(DensityFunctions.Marker.Type.CacheOnce, densityFunction);
    }

    public static DensityFunction cacheAllInCell(DensityFunction densityFunction) {
        return new Marker(DensityFunctions.Marker.Type.CacheAllInCell, densityFunction);
    }

    public static DensityFunction mappedNoise(Holder<NormalNoise.NoiseParameters> holder, @Deprecated double d, double e, double f, double g) {
        return mapFromUnitTo(new Noise(holder, (NormalNoise)null, d, e), f, g);
    }

    public static DensityFunction mappedNoise(Holder<NormalNoise.NoiseParameters> holder, double d, double e, double f) {
        return mappedNoise(holder, 1.0, d, e, f);
    }

    public static DensityFunction mappedNoise(Holder<NormalNoise.NoiseParameters> holder, double d, double e) {
        return mappedNoise(holder, 1.0, 1.0, d, e);
    }

    public static DensityFunction shiftedNoise2d(DensityFunction densityFunction, DensityFunction densityFunction2, double d, Holder<NormalNoise.NoiseParameters> holder) {
        return new ShiftedNoise(densityFunction, zero(), densityFunction2, d, 0.0, holder, (NormalNoise)null);
    }

    public static DensityFunction noise(Holder<NormalNoise.NoiseParameters> holder) {
        return noise(holder, 1.0, 1.0);
    }

    public static DensityFunction noise(Holder<NormalNoise.NoiseParameters> holder, double d, double e) {
        return new Noise(holder, (NormalNoise)null, d, e);
    }

    public static DensityFunction noise(Holder<NormalNoise.NoiseParameters> holder, double d) {
        return noise(holder, 1.0, d);
    }

    public static DensityFunction rangeChoice(DensityFunction densityFunction, double d, double e, DensityFunction densityFunction2, DensityFunction densityFunction3) {
        return new RangeChoice(densityFunction, d, e, densityFunction2, densityFunction3);
    }

    public static DensityFunction shiftA(Holder<NormalNoise.NoiseParameters> holder) {
        return new ShiftA(holder, (NormalNoise)null);
    }

    public static DensityFunction shiftB(Holder<NormalNoise.NoiseParameters> holder) {
        return new ShiftB(holder, (NormalNoise)null);
    }

    public static DensityFunction shift(Holder<NormalNoise.NoiseParameters> holder) {
        return new Shift(holder, (NormalNoise)null);
    }

    public static DensityFunction blendDensity(DensityFunction densityFunction) {
        return new BlendDensity(densityFunction);
    }

    public static DensityFunction endIslands(long l) {
        return new EndIslandDensityFunction(l);
    }

    public static DensityFunction weirdScaledSampler(DensityFunction densityFunction, Holder<NormalNoise.NoiseParameters> holder, WeirdScaledSampler.RarityValueMapper rarityValueMapper) {
        return new WeirdScaledSampler(densityFunction, holder, (NormalNoise)null, rarityValueMapper);
    }

    public static DensityFunction slide(NoiseSettings noiseSettings, DensityFunction densityFunction) {
        return new Slide(noiseSettings, densityFunction);
    }

    public static DensityFunction add(DensityFunction densityFunction, DensityFunction densityFunction2) {
        return DensityFunctions.TwoArgumentSimpleFunction.create(DensityFunctions.TwoArgumentSimpleFunction.Type.ADD, densityFunction, densityFunction2);
    }

    public static DensityFunction mul(DensityFunction densityFunction, DensityFunction densityFunction2) {
        return DensityFunctions.TwoArgumentSimpleFunction.create(DensityFunctions.TwoArgumentSimpleFunction.Type.MUL, densityFunction, densityFunction2);
    }

    public static DensityFunction min(DensityFunction densityFunction, DensityFunction densityFunction2) {
        return DensityFunctions.TwoArgumentSimpleFunction.create(DensityFunctions.TwoArgumentSimpleFunction.Type.MIN, densityFunction, densityFunction2);
    }

    public static DensityFunction max(DensityFunction densityFunction, DensityFunction densityFunction2) {
        return DensityFunctions.TwoArgumentSimpleFunction.create(DensityFunctions.TwoArgumentSimpleFunction.Type.MAX, densityFunction, densityFunction2);
    }

    public static DensityFunction terrainShaperSpline(DensityFunction densityFunction, DensityFunction densityFunction2, DensityFunction densityFunction3, TerrainShaperSpline.SplineType splineType, double d, double e) {
        return new TerrainShaperSpline(densityFunction, densityFunction2, densityFunction3, (TerrainShaper)null, splineType, d, e);
    }

    public static DensityFunction zero() {
        return DensityFunctions.Constant.ZERO;
    }

    public static DensityFunction constant(double d) {
        return new Constant(d);
    }

    public static DensityFunction yClampedGradient(int i, int j, double d, double e) {
        return new YClampedGradient(i, j, d, e);
    }

    public static DensityFunction map(DensityFunction densityFunction, Mapped.Type type) {
        return DensityFunctions.Mapped.create(type, densityFunction);
    }

    private static DensityFunction mapFromUnitTo(DensityFunction densityFunction, double d, double e) {
        double f = (d + e) * 0.5;
        double g = (e - d) * 0.5;
        return add(constant(f), mul(constant(g), densityFunction));
    }

    public static DensityFunction blendAlpha() {
        return DensityFunctions.BlendAlpha.INSTANCE;
    }

    public static DensityFunction blendOffset() {
        return DensityFunctions.BlendOffset.INSTANCE;
    }

    public static DensityFunction lerp(DensityFunction densityFunction, DensityFunction densityFunction2, DensityFunction densityFunction3) {
        DensityFunction densityFunction4 = cacheOnce(densityFunction);
        DensityFunction densityFunction5 = add(mul(densityFunction4, constant(-1.0)), constant(1.0));
        return add(mul(densityFunction2, densityFunction5), mul(densityFunction3, densityFunction4));
    }

    static {
        CODEC = Registry.DENSITY_FUNCTION_TYPES.byNameCodec().dispatch(DensityFunction::codec, Function.identity());
        NOISE_VALUE_CODEC = Codec.doubleRange(-1000000.0, 1000000.0);
        DIRECT_CODEC = Codec.either(NOISE_VALUE_CODEC, CODEC).xmap((either) -> {
            return (DensityFunction)either.map(DensityFunctions::constant, Function.identity());
        }, (densityFunction) -> {
            if (densityFunction instanceof Constant constant) {
                return Either.left(constant.value());
            } else {
                return Either.right(densityFunction);
            }
        });
    }

    protected static enum BlendAlpha implements DensityFunction.SimpleFunction {
        INSTANCE;

        public static final Codec<DensityFunction> CODEC = Codec.unit((Object)INSTANCE);

        public double compute(DensityFunction.FunctionContext functionContext) {
            return 1.0;
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            Arrays.fill(ds, 1.0);
        }

        public double minValue() {
            return 1.0;
        }

        public double maxValue() {
            return 1.0;
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }
    }

    protected static enum BlendOffset implements DensityFunction.SimpleFunction {
        INSTANCE;

        public static final Codec<DensityFunction> CODEC = Codec.unit((Object)INSTANCE);

        public double compute(DensityFunction.FunctionContext functionContext) {
            return 0.0;
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            Arrays.fill(ds, 0.0);
        }

        public double minValue() {
            return 0.0;
        }

        public double maxValue() {
            return 0.0;
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }
    }

    protected static enum BeardifierMarker implements BeardifierOrMarker {
        INSTANCE;

        public double compute(DensityFunction.FunctionContext functionContext) {
            return 0.0;
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            Arrays.fill(ds, 0.0);
        }

        public double minValue() {
            return 0.0;
        }

        public double maxValue() {
            return 0.0;
        }
    }

    protected static record Marker(Type type, DensityFunction wrapped) implements MarkerOrMarked {
        protected Marker(Type type, DensityFunction densityFunction) {
            this.type = type;
            this.wrapped = densityFunction;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.wrapped.compute(functionContext);
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            this.wrapped.fillArray(ds, contextProvider);
        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(new Marker(this.type, this.wrapped.mapAll(visitor)));
        }

        public double minValue() {
            return this.wrapped.minValue();
        }

        public double maxValue() {
            return this.wrapped.maxValue();
        }

        public Type type() {
            return this.type;
        }

        public DensityFunction wrapped() {
            return this.wrapped;
        }

        static enum Type implements StringRepresentable {
            Interpolated("interpolated"),
            FlatCache("flat_cache"),
            Cache2D("cache_2d"),
            CacheOnce("cache_once"),
            CacheAllInCell("cache_all_in_cell");

            private final String name;
            final Codec<MarkerOrMarked> codec = DensityFunctions.singleFunctionArgumentCodec((densityFunction) -> {
                return new Marker(this, densityFunction);
            }, MarkerOrMarked::wrapped);

            private Type(String string) {
                this.name = string;
            }

            public String getSerializedName() {
                return this.name;
            }
        }
    }

    protected static record Noise(Holder<NormalNoise.NoiseParameters> noiseData, @Nullable NormalNoise noise, double xzScale, double yScale) implements DensityFunction.SimpleFunction {
        public static final MapCodec<Noise> DATA_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(NormalNoise.NoiseParameters.CODEC.fieldOf("noise").forGetter(Noise::noiseData), Codec.DOUBLE.fieldOf("xz_scale").forGetter(Noise::xzScale), Codec.DOUBLE.fieldOf("y_scale").forGetter(Noise::yScale)).apply(instance, (Function3)(Noise::createUnseeded));
        });
        public static final Codec<Noise> CODEC;

        protected Noise(Holder<NormalNoise.NoiseParameters> holder, @Nullable NormalNoise normalNoise, @Deprecated double d, double e) {
            this.noiseData = holder;
            this.noise = normalNoise;
            this.xzScale = d;
            this.yScale = e;
        }

        public static Noise createUnseeded(Holder<NormalNoise.NoiseParameters> holder, @Deprecated double d, double e) {
            return new Noise(holder, (NormalNoise)null, d, e);
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.noise == null ? 0.0 : this.noise.getValue((double)functionContext.blockX() * this.xzScale, (double)functionContext.blockY() * this.yScale, (double)functionContext.blockZ() * this.xzScale);
        }

        public double minValue() {
            return -this.maxValue();
        }

        public double maxValue() {
            return this.noise == null ? 2.0 : this.noise.maxValue();
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        public Holder<NormalNoise.NoiseParameters> noiseData() {
            return this.noiseData;
        }

        @Nullable
        public NormalNoise noise() {
            return this.noise;
        }

        /** @deprecated */
        @Deprecated
        public double xzScale() {
            return this.xzScale;
        }

        public double yScale() {
            return this.yScale;
        }

        static {
            CODEC = DensityFunctions.makeCodec(DATA_CODEC);
        }
    }

    protected static final class EndIslandDensityFunction implements DensityFunction.SimpleFunction {
        public static final Codec<EndIslandDensityFunction> CODEC = Codec.unit((Object)(new EndIslandDensityFunction(0L)));
        final SimplexNoise islandNoise;

        public EndIslandDensityFunction(long l) {
            RandomSource randomSource = new LegacyRandomSource(l);
            randomSource.consumeCount(17292);
            this.islandNoise = new SimplexNoise(randomSource);
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return ((double)TheEndBiomeSource.getHeightValue(this.islandNoise, functionContext.blockX() / 8, functionContext.blockZ() / 8) - 8.0) / 128.0;
        }

        public double minValue() {
            return -0.84375;
        }

        public double maxValue() {
            return 0.5625;
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }
    }

    protected static record WeirdScaledSampler(DensityFunction input, Holder<NormalNoise.NoiseParameters> noiseData, @Nullable NormalNoise noise, RarityValueMapper rarityValueMapper) implements TransformerWithContext {
        private static final MapCodec<WeirdScaledSampler> DATA_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input").forGetter(WeirdScaledSampler::input), NormalNoise.NoiseParameters.CODEC.fieldOf("noise").forGetter(WeirdScaledSampler::noiseData), DensityFunctions.WeirdScaledSampler.RarityValueMapper.CODEC.fieldOf("rarity_value_mapper").forGetter(WeirdScaledSampler::rarityValueMapper)).apply(instance, (Function3)(WeirdScaledSampler::createUnseeded));
        });
        public static final Codec<WeirdScaledSampler> CODEC;

        protected WeirdScaledSampler(DensityFunction densityFunction, Holder<NormalNoise.NoiseParameters> holder, @Nullable NormalNoise normalNoise, RarityValueMapper rarityValueMapper) {
            this.input = densityFunction;
            this.noiseData = holder;
            this.noise = normalNoise;
            this.rarityValueMapper = rarityValueMapper;
        }

        public static WeirdScaledSampler createUnseeded(DensityFunction densityFunction, Holder<NormalNoise.NoiseParameters> holder, RarityValueMapper rarityValueMapper) {
            return new WeirdScaledSampler(densityFunction, holder, (NormalNoise)null, rarityValueMapper);
        }

        public double transform(DensityFunction.FunctionContext functionContext, double d) {
            if (this.noise == null) {
                return 0.0;
            } else {
                double e = this.rarityValueMapper.mapper.get(d);
                return e * Math.abs(this.noise.getValue((double)functionContext.blockX() / e, (double)functionContext.blockY() / e, (double)functionContext.blockZ() / e));
            }
        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            this.input.mapAll(visitor);
            return (DensityFunction)visitor.apply(new WeirdScaledSampler(this.input.mapAll(visitor), this.noiseData, this.noise, this.rarityValueMapper));
        }

        public double minValue() {
            return 0.0;
        }

        public double maxValue() {
            return this.rarityValueMapper.maxRarity * (this.noise == null ? 2.0 : this.noise.maxValue());
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        public DensityFunction input() {
            return this.input;
        }

        public Holder<NormalNoise.NoiseParameters> noiseData() {
            return this.noiseData;
        }

        @Nullable
        public NormalNoise noise() {
            return this.noise;
        }

        public RarityValueMapper rarityValueMapper() {
            return this.rarityValueMapper;
        }

        static {
            CODEC = DensityFunctions.makeCodec(DATA_CODEC);
        }

        public static enum RarityValueMapper implements StringRepresentable {
            TYPE1("type_1", NoiseRouterData.QuantizedSpaghettiRarity::getSpaghettiRarity3D, 2.0),
            TYPE2("type_2", NoiseRouterData.QuantizedSpaghettiRarity::getSphaghettiRarity2D, 3.0);

            private static final Map<String, RarityValueMapper> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(RarityValueMapper::getSerializedName, (rarityValueMapper) -> {
                return rarityValueMapper;
            }));
            public static final Codec<RarityValueMapper> CODEC;
            private final String name;
            final Double2DoubleFunction mapper;
            final double maxRarity;

            private RarityValueMapper(String string, Double2DoubleFunction double2DoubleFunction, double d) {
                this.name = string;
                this.mapper = double2DoubleFunction;
                this.maxRarity = d;
            }

            public String getSerializedName() {
                return this.name;
            }

            static {
                Supplier var10000 = RarityValueMapper::values;
                Map var10001 = BY_NAME;
                Objects.requireNonNull(var10001);
                CODEC = StringRepresentable.fromEnum(var10000, var10001::get);
            }
        }
    }

    protected static record ShiftedNoise(DensityFunction shiftX, DensityFunction shiftY, DensityFunction shiftZ, double xzScale, double yScale, Holder<NormalNoise.NoiseParameters> noiseData, @Nullable NormalNoise noise) implements DensityFunction {
        private static final MapCodec<ShiftedNoise> DATA_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("shift_x").forGetter(ShiftedNoise::shiftX), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("shift_y").forGetter(ShiftedNoise::shiftY), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("shift_z").forGetter(ShiftedNoise::shiftZ), Codec.DOUBLE.fieldOf("xz_scale").forGetter(ShiftedNoise::xzScale), Codec.DOUBLE.fieldOf("y_scale").forGetter(ShiftedNoise::yScale), NormalNoise.NoiseParameters.CODEC.fieldOf("noise").forGetter(ShiftedNoise::noiseData)).apply(instance, (Function6)(ShiftedNoise::createUnseeded));
        });
        public static final Codec<ShiftedNoise> CODEC;

        protected ShiftedNoise(DensityFunction densityFunction, DensityFunction densityFunction2, DensityFunction densityFunction3, double d, double e, Holder<NormalNoise.NoiseParameters> holder, @Nullable NormalNoise normalNoise) {
            this.shiftX = densityFunction;
            this.shiftY = densityFunction2;
            this.shiftZ = densityFunction3;
            this.xzScale = d;
            this.yScale = e;
            this.noiseData = holder;
            this.noise = normalNoise;
        }

        public static ShiftedNoise createUnseeded(DensityFunction densityFunction, DensityFunction densityFunction2, DensityFunction densityFunction3, double d, double e, Holder<NormalNoise.NoiseParameters> holder) {
            return new ShiftedNoise(densityFunction, densityFunction2, densityFunction3, d, e, holder, (NormalNoise)null);
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            if (this.noise == null) {
                return 0.0;
            } else {
                double d = (double)functionContext.blockX() * this.xzScale + this.shiftX.compute(functionContext);
                double e = (double)functionContext.blockY() * this.yScale + this.shiftY.compute(functionContext);
                double f = (double)functionContext.blockZ() * this.xzScale + this.shiftZ.compute(functionContext);
                return this.noise.getValue(d, e, f);
            }
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(ds, this);
        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(new ShiftedNoise(this.shiftX.mapAll(visitor), this.shiftY.mapAll(visitor), this.shiftZ.mapAll(visitor), this.xzScale, this.yScale, this.noiseData, this.noise));
        }

        public double minValue() {
            return -this.maxValue();
        }

        public double maxValue() {
            return this.noise == null ? 2.0 : this.noise.maxValue();
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        public DensityFunction shiftX() {
            return this.shiftX;
        }

        public DensityFunction shiftY() {
            return this.shiftY;
        }

        public DensityFunction shiftZ() {
            return this.shiftZ;
        }

        public double xzScale() {
            return this.xzScale;
        }

        public double yScale() {
            return this.yScale;
        }

        public Holder<NormalNoise.NoiseParameters> noiseData() {
            return this.noiseData;
        }

        @Nullable
        public NormalNoise noise() {
            return this.noise;
        }

        static {
            CODEC = DensityFunctions.makeCodec(DATA_CODEC);
        }
    }

    private static record RangeChoice(DensityFunction input, double minInclusive, double maxExclusive, DensityFunction whenInRange, DensityFunction whenOutOfRange) implements DensityFunction {
        public static final MapCodec<RangeChoice> DATA_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("input").forGetter(RangeChoice::input), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("min_inclusive").forGetter(RangeChoice::minInclusive), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("max_exclusive").forGetter(RangeChoice::maxExclusive), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("when_in_range").forGetter(RangeChoice::whenInRange), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("when_out_of_range").forGetter(RangeChoice::whenOutOfRange)).apply(instance, (Function5)(RangeChoice::new));
        });
        public static final Codec<RangeChoice> CODEC;

        RangeChoice(DensityFunction densityFunction, double d, double e, DensityFunction densityFunction2, DensityFunction densityFunction3) {
            this.input = densityFunction;
            this.minInclusive = d;
            this.maxExclusive = e;
            this.whenInRange = densityFunction2;
            this.whenOutOfRange = densityFunction3;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            double d = this.input.compute(functionContext);
            return d >= this.minInclusive && d < this.maxExclusive ? this.whenInRange.compute(functionContext) : this.whenOutOfRange.compute(functionContext);
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            this.input.fillArray(ds, contextProvider);

            for(int i = 0; i < ds.length; ++i) {
                double d = ds[i];
                if (d >= this.minInclusive && d < this.maxExclusive) {
                    ds[i] = this.whenInRange.compute(contextProvider.forIndex(i));
                } else {
                    ds[i] = this.whenOutOfRange.compute(contextProvider.forIndex(i));
                }
            }

        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(new RangeChoice(this.input.mapAll(visitor), this.minInclusive, this.maxExclusive, this.whenInRange.mapAll(visitor), this.whenOutOfRange.mapAll(visitor)));
        }

        public double minValue() {
            return Math.min(this.whenInRange.minValue(), this.whenOutOfRange.minValue());
        }

        public double maxValue() {
            return Math.max(this.whenInRange.maxValue(), this.whenOutOfRange.maxValue());
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        public DensityFunction input() {
            return this.input;
        }

        public double minInclusive() {
            return this.minInclusive;
        }

        public double maxExclusive() {
            return this.maxExclusive;
        }

        public DensityFunction whenInRange() {
            return this.whenInRange;
        }

        public DensityFunction whenOutOfRange() {
            return this.whenOutOfRange;
        }

        static {
            CODEC = DensityFunctions.makeCodec(DATA_CODEC);
        }
    }

    protected static record ShiftA(Holder<NormalNoise.NoiseParameters> noiseData, @Nullable NormalNoise offsetNoise) implements ShiftNoise {
        static final Codec<ShiftA> CODEC;

        protected ShiftA(Holder<NormalNoise.NoiseParameters> holder, @Nullable NormalNoise normalNoise) {
            this.noiseData = holder;
            this.offsetNoise = normalNoise;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.compute((double)functionContext.blockX(), 0.0, (double)functionContext.blockZ());
        }

        public ShiftNoise withNewNoise(NormalNoise normalNoise) {
            return new ShiftA(this.noiseData, normalNoise);
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        public Holder<NormalNoise.NoiseParameters> noiseData() {
            return this.noiseData;
        }

        @Nullable
        public NormalNoise offsetNoise() {
            return this.offsetNoise;
        }

        static {
            CODEC = DensityFunctions.singleArgumentCodec(NormalNoise.NoiseParameters.CODEC, (holder) -> {
                return new ShiftA(holder, (NormalNoise)null);
            }, ShiftA::noiseData);
        }
    }

    protected static record ShiftB(Holder<NormalNoise.NoiseParameters> noiseData, @Nullable NormalNoise offsetNoise) implements ShiftNoise {
        static final Codec<ShiftB> CODEC;

        protected ShiftB(Holder<NormalNoise.NoiseParameters> holder, @Nullable NormalNoise normalNoise) {
            this.noiseData = holder;
            this.offsetNoise = normalNoise;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.compute((double)functionContext.blockZ(), (double)functionContext.blockX(), 0.0);
        }

        public ShiftNoise withNewNoise(NormalNoise normalNoise) {
            return new ShiftB(this.noiseData, normalNoise);
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        public Holder<NormalNoise.NoiseParameters> noiseData() {
            return this.noiseData;
        }

        @Nullable
        public NormalNoise offsetNoise() {
            return this.offsetNoise;
        }

        static {
            CODEC = DensityFunctions.singleArgumentCodec(NormalNoise.NoiseParameters.CODEC, (holder) -> {
                return new ShiftB(holder, (NormalNoise)null);
            }, ShiftB::noiseData);
        }
    }

    private static record Shift(Holder<NormalNoise.NoiseParameters> noiseData, @Nullable NormalNoise offsetNoise) implements ShiftNoise {
        static final Codec<Shift> CODEC;

        Shift(Holder<NormalNoise.NoiseParameters> holder, @Nullable NormalNoise normalNoise) {
            this.noiseData = holder;
            this.offsetNoise = normalNoise;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.compute((double)functionContext.blockX(), (double)functionContext.blockY(), (double)functionContext.blockZ());
        }

        public ShiftNoise withNewNoise(NormalNoise normalNoise) {
            return new Shift(this.noiseData, normalNoise);
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        public Holder<NormalNoise.NoiseParameters> noiseData() {
            return this.noiseData;
        }

        @Nullable
        public NormalNoise offsetNoise() {
            return this.offsetNoise;
        }

        static {
            CODEC = DensityFunctions.singleArgumentCodec(NormalNoise.NoiseParameters.CODEC, (holder) -> {
                return new Shift(holder, (NormalNoise)null);
            }, Shift::noiseData);
        }
    }

    private static record BlendDensity(DensityFunction input) implements TransformerWithContext {
        static final Codec<BlendDensity> CODEC = DensityFunctions.singleFunctionArgumentCodec(BlendDensity::new, BlendDensity::input);

        BlendDensity(DensityFunction densityFunction) {
            this.input = densityFunction;
        }

        public double transform(DensityFunction.FunctionContext functionContext, double d) {
            return functionContext.getBlender().blendDensity(functionContext, d);
        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(new BlendDensity(this.input.mapAll(visitor)));
        }

        public double minValue() {
            return Double.NEGATIVE_INFINITY;
        }

        public double maxValue() {
            return Double.POSITIVE_INFINITY;
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        public DensityFunction input() {
            return this.input;
        }
    }

    protected static record Clamp(DensityFunction input, double minValue, double maxValue) implements PureTransformer {
        private static final MapCodec<Clamp> DATA_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(DensityFunction.DIRECT_CODEC.fieldOf("input").forGetter(Clamp::input), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("min").forGetter(Clamp::minValue), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("max").forGetter(Clamp::maxValue)).apply(instance, (Function3)(Clamp::new));
        });
        public static final Codec<Clamp> CODEC;

        protected Clamp(DensityFunction densityFunction, double d, double e) {
            this.input = densityFunction;
            this.minValue = d;
            this.maxValue = e;
        }

        public double transform(double d) {
            return Mth.clamp(d, this.minValue, this.maxValue);
        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return new Clamp(this.input.mapAll(visitor), this.minValue, this.maxValue);
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        public DensityFunction input() {
            return this.input;
        }

        public double minValue() {
            return this.minValue;
        }

        public double maxValue() {
            return this.maxValue;
        }

        static {
            CODEC = DensityFunctions.makeCodec(DATA_CODEC);
        }
    }

    protected static record Mapped(Type type, DensityFunction input, double minValue, double maxValue) implements PureTransformer {
        protected Mapped(Type type, DensityFunction densityFunction, double d, double e) {
            this.type = type;
            this.input = densityFunction;
            this.minValue = d;
            this.maxValue = e;
        }

        public static Mapped create(Type type, DensityFunction densityFunction) {
            double d = densityFunction.minValue();
            double e = transform(type, d);
            double f = transform(type, densityFunction.maxValue());
            return type != DensityFunctions.Mapped.Type.ABS && type != DensityFunctions.Mapped.Type.SQUARE ? new Mapped(type, densityFunction, e, f) : new Mapped(type, densityFunction, Math.max(0.0, d), Math.max(e, f));
        }

        private static double transform(Type type, double d) {
            double var10000;
            switch (type) {
                case ABS:
                    var10000 = Math.abs(d);
                    break;
                case SQUARE:
                    var10000 = d * d;
                    break;
                case CUBE:
                    var10000 = d * d * d;
                    break;
                case HALF_NEGATIVE:
                    var10000 = d > 0.0 ? d : d * 0.5;
                    break;
                case QUARTER_NEGATIVE:
                    var10000 = d > 0.0 ? d : d * 0.25;
                    break;
                case SQUEEZE:
                    double e = Mth.clamp(d, -1.0, 1.0);
                    var10000 = e / 2.0 - e * e * e / 24.0;
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return var10000;
        }

        public double transform(double d) {
            return transform(this.type, d);
        }

        public Mapped mapAll(DensityFunction.Visitor visitor) {
            return create(this.type, this.input.mapAll(visitor));
        }

        public Codec<? extends DensityFunction> codec() {
            return this.type.codec;
        }

        public Type type() {
            return this.type;
        }

        public DensityFunction input() {
            return this.input;
        }

        public double minValue() {
            return this.minValue;
        }

        public double maxValue() {
            return this.maxValue;
        }

        static enum Type implements StringRepresentable {
            ABS("abs"),
            SQUARE("square"),
            CUBE("cube"),
            HALF_NEGATIVE("half_negative"),
            QUARTER_NEGATIVE("quarter_negative"),
            SQUEEZE("squeeze");

            private final String name;
            final Codec<Mapped> codec = DensityFunctions.singleFunctionArgumentCodec((densityFunction) -> {
                return DensityFunctions.Mapped.create(this, densityFunction);
            }, Mapped::input);

            private Type(String string) {
                this.name = string;
            }

            public String getSerializedName() {
                return this.name;
            }
        }
    }

    protected static record Slide(@Nullable NoiseSettings settings, DensityFunction input) implements TransformerWithContext {
        public static final Codec<Slide> CODEC = DensityFunctions.singleFunctionArgumentCodec((densityFunction) -> {
            return new Slide((NoiseSettings)null, densityFunction);
        }, Slide::input);

        protected Slide(@Nullable NoiseSettings noiseSettings, DensityFunction densityFunction) {
            this.settings = noiseSettings;
            this.input = densityFunction;
        }

        public double transform(DensityFunction.FunctionContext functionContext, double d) {
            return this.settings == null ? d : NoiseRouterData.applySlide(this.settings, d, (double)functionContext.blockY());
        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(new Slide(this.settings, this.input.mapAll(visitor)));
        }

        public double minValue() {
            return this.settings == null ? this.input.minValue() : Math.min(this.input.minValue(), Math.min(this.settings.bottomSlideSettings().target(), this.settings.topSlideSettings().target()));
        }

        public double maxValue() {
            return this.settings == null ? this.input.maxValue() : Math.max(this.input.maxValue(), Math.max(this.settings.bottomSlideSettings().target(), this.settings.topSlideSettings().target()));
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        @Nullable
        public NoiseSettings settings() {
            return this.settings;
        }

        public DensityFunction input() {
            return this.input;
        }
    }

    interface TwoArgumentSimpleFunction extends DensityFunction {
        Logger LOGGER = LogUtils.getLogger();

        static TwoArgumentSimpleFunction create(Type type, DensityFunction densityFunction, DensityFunction densityFunction2) {
            double d = densityFunction.minValue();
            double e = densityFunction2.minValue();
            double f = densityFunction.maxValue();
            double g = densityFunction2.maxValue();
            if (type == DensityFunctions.TwoArgumentSimpleFunction.Type.MIN || type == DensityFunctions.TwoArgumentSimpleFunction.Type.MAX) {
                boolean bl = d >= g;
                boolean bl2 = e >= f;
                if (bl || bl2) {
                    LOGGER.warn("Creating a " + type + " function between two non-overlapping inputs: " + densityFunction + " and " + densityFunction2);
                }
            }

            double var10000;
            switch (type) {
                case ADD:
                    var10000 = d + e;
                    break;
                case MAX:
                    var10000 = Math.max(d, e);
                    break;
                case MIN:
                    var10000 = Math.min(d, e);
                    break;
                case MUL:
                    var10000 = d > 0.0 && e > 0.0 ? d * e : (f < 0.0 && g < 0.0 ? f * g : Math.min(d * g, f * e));
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            double h = var10000;
            switch (type) {
                case ADD:
                    var10000 = f + g;
                    break;
                case MAX:
                    var10000 = Math.max(f, g);
                    break;
                case MIN:
                    var10000 = Math.min(f, g);
                    break;
                case MUL:
                    var10000 = d > 0.0 && e > 0.0 ? f * g : (f < 0.0 && g < 0.0 ? d * e : Math.max(d * e, f * g));
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            double i = var10000;
            if (type == DensityFunctions.TwoArgumentSimpleFunction.Type.MUL || type == DensityFunctions.TwoArgumentSimpleFunction.Type.ADD) {
                Constant constant2;
                if (densityFunction instanceof Constant) {
                    constant2 = (Constant)densityFunction;
                    return new MulOrAdd(type == DensityFunctions.TwoArgumentSimpleFunction.Type.ADD ? DensityFunctions.MulOrAdd.Type.ADD : DensityFunctions.MulOrAdd.Type.MUL, densityFunction2, h, i, constant2.value);
                }

                if (densityFunction2 instanceof Constant) {
                    constant2 = (Constant)densityFunction2;
                    return new MulOrAdd(type == DensityFunctions.TwoArgumentSimpleFunction.Type.ADD ? DensityFunctions.MulOrAdd.Type.ADD : DensityFunctions.MulOrAdd.Type.MUL, densityFunction, h, i, constant2.value);
                }
            }

            return new Ap2(type, densityFunction, densityFunction2, h, i);
        }

        Type type();

        DensityFunction argument1();

        DensityFunction argument2();

        default Codec<? extends DensityFunction> codec() {
            return this.type().codec;
        }

        public static enum Type implements StringRepresentable {
            ADD("add"),
            MUL("mul"),
            MIN("min"),
            MAX("max");

            final Codec<TwoArgumentSimpleFunction> codec = DensityFunctions.doubleFunctionArgumentCodec((densityFunction, densityFunction2) -> {
                return DensityFunctions.TwoArgumentSimpleFunction.create(this, densityFunction, densityFunction2);
            }, TwoArgumentSimpleFunction::argument1, TwoArgumentSimpleFunction::argument2);
            private final String name;

            private Type(String string) {
                this.name = string;
            }

            public String getSerializedName() {
                return this.name;
            }
        }
    }

    public static record Spline(CubicSpline<TerrainShaper.PointCustom> spline, double minValue, double maxValue) implements DensityFunction {
        private static final MapCodec<Spline> DATA_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(TerrainShaper.SPLINE_CUSTOM_CODEC.fieldOf("spline").forGetter(Spline::spline), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("min_value").forGetter(Spline::minValue), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("max_value").forGetter(Spline::maxValue)).apply(instance, (Function3)(Spline::new));
        });
        public static final Codec<Spline> CODEC;

        public Spline(CubicSpline<TerrainShaper.PointCustom> cubicSpline, double d, double e) {
            this.spline = cubicSpline;
            this.minValue = d;
            this.maxValue = e;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return Mth.clamp((double)this.spline.apply(TerrainShaper.makePoint(functionContext)), this.minValue, this.maxValue);
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(ds, this);
        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(new Spline(this.spline.mapAll((toFloatFunction) -> {
                Object var10000;
                if (toFloatFunction instanceof TerrainShaper.CoordinateCustom coordinateCustom) {
                    var10000 = coordinateCustom.mapAll(visitor);
                } else {
                    var10000 = toFloatFunction;
                }

                return (ToFloatFunction)var10000;
            }), this.minValue, this.maxValue));
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        public CubicSpline<TerrainShaper.PointCustom> spline() {
            return this.spline;
        }

        public double minValue() {
            return this.minValue;
        }

        public double maxValue() {
            return this.maxValue;
        }

        static {
            CODEC = DensityFunctions.makeCodec(DATA_CODEC);
        }
    }

    /** @deprecated */
    @Deprecated
    public static record TerrainShaperSpline(DensityFunction continentalness, DensityFunction erosion, DensityFunction weirdness, @Nullable TerrainShaper shaper, SplineType spline, double minValue, double maxValue) implements DensityFunction {
        private static final MapCodec<TerrainShaperSpline> DATA_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(DensityFunction.HOLDER_HELPER_CODEC.fieldOf("continentalness").forGetter(TerrainShaperSpline::continentalness), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("erosion").forGetter(TerrainShaperSpline::erosion), DensityFunction.HOLDER_HELPER_CODEC.fieldOf("weirdness").forGetter(TerrainShaperSpline::weirdness), DensityFunctions.TerrainShaperSpline.SplineType.CODEC.fieldOf("spline").forGetter(TerrainShaperSpline::spline), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("min_value").forGetter(TerrainShaperSpline::minValue), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("max_value").forGetter(TerrainShaperSpline::maxValue)).apply(instance, (Function6)(TerrainShaperSpline::createUnseeded));
        });
        public static final Codec<TerrainShaperSpline> CODEC;

        public TerrainShaperSpline(DensityFunction densityFunction, DensityFunction densityFunction2, DensityFunction densityFunction3, @Nullable TerrainShaper terrainShaper, SplineType splineType, double d, double e) {
            this.continentalness = densityFunction;
            this.erosion = densityFunction2;
            this.weirdness = densityFunction3;
            this.shaper = terrainShaper;
            this.spline = splineType;
            this.minValue = d;
            this.maxValue = e;
        }

        public static TerrainShaperSpline createUnseeded(DensityFunction densityFunction, DensityFunction densityFunction2, DensityFunction densityFunction3, SplineType splineType, double d, double e) {
            return new TerrainShaperSpline(densityFunction, densityFunction2, densityFunction3, (TerrainShaper)null, splineType, d, e);
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.shaper == null ? 0.0 : Mth.clamp((double)this.spline.spline.apply(this.shaper, TerrainShaper.makePoint((float)this.continentalness.compute(functionContext), (float)this.erosion.compute(functionContext), (float)this.weirdness.compute(functionContext))), this.minValue, this.maxValue);
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            for(int i = 0; i < ds.length; ++i) {
                ds[i] = this.compute(contextProvider.forIndex(i));
            }

        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(new TerrainShaperSpline(this.continentalness.mapAll(visitor), this.erosion.mapAll(visitor), this.weirdness.mapAll(visitor), this.shaper, this.spline, this.minValue, this.maxValue));
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        public DensityFunction continentalness() {
            return this.continentalness;
        }

        public DensityFunction erosion() {
            return this.erosion;
        }

        public DensityFunction weirdness() {
            return this.weirdness;
        }

        @Nullable
        public TerrainShaper shaper() {
            return this.shaper;
        }

        public SplineType spline() {
            return this.spline;
        }

        public double minValue() {
            return this.minValue;
        }

        public double maxValue() {
            return this.maxValue;
        }

        static {
            CODEC = DensityFunctions.makeCodec(DATA_CODEC);
        }

        public static enum SplineType implements StringRepresentable {
            OFFSET("offset", TerrainShaper::offset),
            FACTOR("factor", TerrainShaper::factor),
            JAGGEDNESS("jaggedness", TerrainShaper::jaggedness);

            private static final Map<String, SplineType> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(SplineType::getSerializedName, (splineType) -> {
                return splineType;
            }));
            public static final Codec<SplineType> CODEC;
            private final String name;
            final Spline spline;

            private SplineType(String string, Spline spline) {
                this.name = string;
                this.spline = spline;
            }

            public String getSerializedName() {
                return this.name;
            }

            static {
                Supplier var10000 = SplineType::values;
                Map var10001 = BY_NAME;
                Objects.requireNonNull(var10001);
                CODEC = StringRepresentable.fromEnum(var10000, var10001::get);
            }
        }

        interface Spline {
            float apply(TerrainShaper var1, TerrainShaper.Point var2);
        }
    }

    private static record Constant(double value) implements DensityFunction.SimpleFunction {
        static final Codec<Constant> CODEC;
        static final Constant ZERO;

        Constant(double d) {
            this.value = d;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.value;
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            Arrays.fill(ds, this.value);
        }

        public double minValue() {
            return this.value;
        }

        public double maxValue() {
            return this.value;
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        public double value() {
            return this.value;
        }

        static {
            CODEC = DensityFunctions.singleArgumentCodec(DensityFunctions.NOISE_VALUE_CODEC, Constant::new, Constant::value);
            ZERO = new Constant(0.0);
        }
    }

    static record YClampedGradient(int fromY, int toY, double fromValue, double toValue) implements DensityFunction.SimpleFunction {
        private static final MapCodec<YClampedGradient> DATA_CODEC = RecordCodecBuilder.mapCodec((instance) -> {
            return instance.group(Codec.intRange(DimensionType.MIN_Y * 2, DimensionType.MAX_Y * 2).fieldOf("from_y").forGetter(YClampedGradient::fromY), Codec.intRange(DimensionType.MIN_Y * 2, DimensionType.MAX_Y * 2).fieldOf("to_y").forGetter(YClampedGradient::toY), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("from_value").forGetter(YClampedGradient::fromValue), DensityFunctions.NOISE_VALUE_CODEC.fieldOf("to_value").forGetter(YClampedGradient::toValue)).apply(instance, (Function4)(YClampedGradient::new));
        });
        public static final Codec<YClampedGradient> CODEC;

        YClampedGradient(int i, int j, double d, double e) {
            this.fromY = i;
            this.toY = j;
            this.fromValue = d;
            this.toValue = e;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return Mth.clampedMap((double)functionContext.blockY(), (double)this.fromY, (double)this.toY, this.fromValue, this.toValue);
        }

        public double minValue() {
            return Math.min(this.fromValue, this.toValue);
        }

        public double maxValue() {
            return Math.max(this.fromValue, this.toValue);
        }

        public Codec<? extends DensityFunction> codec() {
            return CODEC;
        }

        public int fromY() {
            return this.fromY;
        }

        public int toY() {
            return this.toY;
        }

        public double fromValue() {
            return this.fromValue;
        }

        public double toValue() {
            return this.toValue;
        }

        static {
            CODEC = DensityFunctions.makeCodec(DATA_CODEC);
        }
    }

    private static record Ap2(TwoArgumentSimpleFunction.Type type, DensityFunction argument1, DensityFunction argument2, double minValue, double maxValue) implements TwoArgumentSimpleFunction {
        Ap2(TwoArgumentSimpleFunction.Type type, DensityFunction densityFunction, DensityFunction densityFunction2, double d, double e) {
            this.type = type;
            this.argument1 = densityFunction;
            this.argument2 = densityFunction2;
            this.minValue = d;
            this.maxValue = e;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            double d = this.argument1.compute(functionContext);
            double var10000;
            switch (this.type) {
                case ADD:
                    var10000 = d + this.argument2.compute(functionContext);
                    break;
                case MAX:
                    var10000 = d > this.argument2.maxValue() ? d : Math.max(d, this.argument2.compute(functionContext));
                    break;
                case MIN:
                    var10000 = d < this.argument2.minValue() ? d : Math.min(d, this.argument2.compute(functionContext));
                    break;
                case MUL:
                    var10000 = d == 0.0 ? 0.0 : d * this.argument2.compute(functionContext);
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return var10000;
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            this.argument1.fillArray(ds, contextProvider);
            int k;
            double f;
            double e;
            switch (this.type) {
                case ADD:
                    double[] es = new double[ds.length];
                    this.argument2.fillArray(es, contextProvider);

                    for(int i = 0; i < ds.length; ++i) {
                        ds[i] += es[i];
                    }

                    return;
                case MAX:
                    e = this.argument2.maxValue();

                    for(k = 0; k < ds.length; ++k) {
                        f = ds[k];
                        ds[k] = f > e ? f : Math.max(f, this.argument2.compute(contextProvider.forIndex(k)));
                    }

                    return;
                case MIN:
                    e = this.argument2.minValue();

                    for(k = 0; k < ds.length; ++k) {
                        f = ds[k];
                        ds[k] = f < e ? f : Math.min(f, this.argument2.compute(contextProvider.forIndex(k)));
                    }

                    return;
                case MUL:
                    for(int j = 0; j < ds.length; ++j) {
                        double d = ds[j];
                        ds[j] = d == 0.0 ? 0.0 : d * this.argument2.compute(contextProvider.forIndex(j));
                    }
            }

        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(DensityFunctions.TwoArgumentSimpleFunction.create(this.type, this.argument1.mapAll(visitor), this.argument2.mapAll(visitor)));
        }

        public double minValue() {
            return this.minValue;
        }

        public double maxValue() {
            return this.maxValue;
        }

        public TwoArgumentSimpleFunction.Type type() {
            return this.type;
        }

        public DensityFunction argument1() {
            return this.argument1;
        }

        public DensityFunction argument2() {
            return this.argument2;
        }
    }

    private static record MulOrAdd(Type specificType, DensityFunction input, double minValue, double maxValue, double argument) implements TwoArgumentSimpleFunction, PureTransformer {
        MulOrAdd(Type type, DensityFunction densityFunction, double d, double e, double f) {
            this.specificType = type;
            this.input = densityFunction;
            this.minValue = d;
            this.maxValue = e;
            this.argument = f;
        }

        public TwoArgumentSimpleFunction.Type type() {
            return this.specificType == DensityFunctions.MulOrAdd.Type.MUL ? DensityFunctions.TwoArgumentSimpleFunction.Type.MUL : DensityFunctions.TwoArgumentSimpleFunction.Type.ADD;
        }

        public DensityFunction argument1() {
            return DensityFunctions.constant(this.argument);
        }

        public DensityFunction argument2() {
            return this.input;
        }

        public double transform(double d) {
            double var10000;
            switch (this.specificType) {
                case MUL:
                    var10000 = d * this.argument;
                    break;
                case ADD:
                    var10000 = d + this.argument;
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return var10000;
        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            DensityFunction densityFunction = this.input.mapAll(visitor);
            double d = densityFunction.minValue();
            double e = densityFunction.maxValue();
            double h;
            double k;
            if (this.specificType == DensityFunctions.MulOrAdd.Type.ADD) {
                h = d + this.argument;
                k = e + this.argument;
            } else if (this.argument >= 0.0) {
                h = d * this.argument;
                k = e * this.argument;
            } else {
                h = e * this.argument;
                k = d * this.argument;
            }

            return new MulOrAdd(this.specificType, densityFunction, h, k, this.argument);
        }

        public Type specificType() {
            return this.specificType;
        }

        public DensityFunction input() {
            return this.input;
        }

        public double minValue() {
            return this.minValue;
        }

        public double maxValue() {
            return this.maxValue;
        }

        public double argument() {
            return this.argument;
        }

        static enum Type {
            MUL,
            ADD;
        }
    }

    interface ShiftNoise extends DensityFunction.SimpleFunction {
        Holder<NormalNoise.NoiseParameters> noiseData();

        @Nullable
        NormalNoise offsetNoise();

        default double minValue() {
            return -this.maxValue();
        }

        default double maxValue() {
            NormalNoise normalNoise = this.offsetNoise();
            return (normalNoise == null ? 2.0 : normalNoise.maxValue()) * 4.0;
        }

        default double compute(double d, double e, double f) {
            NormalNoise normalNoise = this.offsetNoise();
            return normalNoise == null ? 0.0 : normalNoise.getValue(d * 0.25, e * 0.25, f * 0.25) * 4.0;
        }

        ShiftNoise withNewNoise(NormalNoise var1);
    }

    public interface MarkerOrMarked extends DensityFunction {
        Marker.Type type();

        DensityFunction wrapped();

        default Codec<? extends DensityFunction> codec() {
            return this.type().codec;
        }
    }

    protected static record HolderHolder(Holder<DensityFunction> function) implements DensityFunction {
        protected HolderHolder(Holder<DensityFunction> holder) {
            this.function = holder;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return ((DensityFunction)this.function.value()).compute(functionContext);
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            ((DensityFunction)this.function.value()).fillArray(ds, contextProvider);
        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(new HolderHolder(new Holder.Direct(((DensityFunction)this.function.value()).mapAll(visitor))));
        }

        public double minValue() {
            return ((DensityFunction)this.function.value()).minValue();
        }

        public double maxValue() {
            return ((DensityFunction)this.function.value()).maxValue();
        }

        public Codec<? extends DensityFunction> codec() {
            throw new UnsupportedOperationException("Calling .codec() on HolderHolder");
        }

        public Holder<DensityFunction> function() {
            return this.function;
        }
    }

    public interface BeardifierOrMarker extends DensityFunction.SimpleFunction {
        Codec<DensityFunction> CODEC = Codec.unit((Object)DensityFunctions.BeardifierMarker.INSTANCE);

        default Codec<? extends DensityFunction> codec() {
            return CODEC;
        }
    }

    private interface PureTransformer extends DensityFunction {
        DensityFunction input();

        default double compute(DensityFunction.FunctionContext functionContext) {
            return this.transform(this.input().compute(functionContext));
        }

        default void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            this.input().fillArray(ds, contextProvider);

            for(int i = 0; i < ds.length; ++i) {
                ds[i] = this.transform(ds[i]);
            }

        }

        double transform(double var1);
    }

    private interface TransformerWithContext extends DensityFunction {
        DensityFunction input();

        default double compute(DensityFunction.FunctionContext functionContext) {
            return this.transform(functionContext, this.input().compute(functionContext));
        }

        default void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            this.input().fillArray(ds, contextProvider);

            for(int i = 0; i < ds.length; ++i) {
                ds[i] = this.transform(contextProvider.forIndex(i), ds[i]);
            }

        }

        double transform(DensityFunction.FunctionContext var1, double var2);
    }
}

