package net.minecraft.world.level.levelgen;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.doubles.Double2DoubleFunction;
import java.util.Arrays;
import net.minecraft.util.Mth;
import net.minecraft.util.ToFloatFunction;
import net.minecraft.world.level.biome.TerrainShaper;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import org.slf4j.Logger;

public final class DensityFunctions {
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

    public static DensityFunction mappedNoise(NormalNoise normalNoise, @Deprecated double d, double e, double f, double g) {
        return mapFromUnitTo(new Noise(normalNoise, d, e), f, g);
    }

    public static DensityFunction mappedNoise(NormalNoise normalNoise, double d, double e, double f) {
        return mapFromUnitTo(new Noise(normalNoise, 1.0, d), e, f);
    }

    public static DensityFunction mappedNoise(NormalNoise normalNoise, double d, double e) {
        return mapFromUnitTo(new Noise(normalNoise, 1.0, 1.0), d, e);
    }

    public static DensityFunction shiftedNoise2d(DensityFunction densityFunction, DensityFunction densityFunction2, double d, NormalNoise normalNoise) {
        return new ShiftedNoise(densityFunction, zero(), densityFunction2, d, 0.0, normalNoise);
    }

    public static DensityFunction noise(NormalNoise normalNoise) {
        return new Noise(normalNoise);
    }

    public static DensityFunction noise(NormalNoise normalNoise, double d, double e) {
        return new Noise(normalNoise, d, e);
    }

    public static DensityFunction noise(NormalNoise normalNoise, double d) {
        return new Noise(normalNoise, d);
    }

    public static DensityFunction rangeChoice(DensityFunction densityFunction, double d, double e, DensityFunction densityFunction2, DensityFunction densityFunction3) {
        return new RangeChoice(densityFunction, d, e, densityFunction2, densityFunction3);
    }

    public static DensityFunction shiftA(NormalNoise normalNoise) {
        return new ShiftA(normalNoise);
    }

    public static DensityFunction shiftB(NormalNoise normalNoise) {
        return new ShiftB(normalNoise);
    }

    public static DensityFunction shift0(NormalNoise normalNoise) {
        return new Shift0(normalNoise);
    }

    public static DensityFunction shift1(NormalNoise normalNoise) {
        return new Shift1(normalNoise);
    }

    public static DensityFunction shift2(NormalNoise normalNoise) {
        return new Shift2(normalNoise);
    }

    public static DensityFunction blendDensity(DensityFunction densityFunction) {
        return new BlendDensity(densityFunction);
    }

    public static DensityFunction endIslands(long l) {
        return new EndIslandDensityFunction(l);
    }

    public static DensityFunction weirdScaledSampler(DensityFunction densityFunction, NormalNoise normalNoise, Double2DoubleFunction double2DoubleFunction, double d) {
        return new WeirdScaledSampler(densityFunction, normalNoise, double2DoubleFunction, d);
    }

    public static DensityFunction slide(NoiseSettings noiseSettings, DensityFunction densityFunction) {
        return new Slide(noiseSettings, densityFunction);
    }

    public static DensityFunction add(DensityFunction densityFunction, DensityFunction densityFunction2) {
        return DensityFunctions.Ap2.create(DensityFunctions.Ap2.Type.ADD, densityFunction, densityFunction2);
    }

    public static DensityFunction mul(DensityFunction densityFunction, DensityFunction densityFunction2) {
        return DensityFunctions.Ap2.create(DensityFunctions.Ap2.Type.MUL, densityFunction, densityFunction2);
    }

    public static DensityFunction min(DensityFunction densityFunction, DensityFunction densityFunction2) {
        return DensityFunctions.Ap2.create(DensityFunctions.Ap2.Type.MIN, densityFunction, densityFunction2);
    }

    public static DensityFunction max(DensityFunction densityFunction, DensityFunction densityFunction2) {
        return DensityFunctions.Ap2.create(DensityFunctions.Ap2.Type.MAX, densityFunction, densityFunction2);
    }

    public static DensityFunction terrainShaperSpline(DensityFunction densityFunction, DensityFunction densityFunction2, DensityFunction densityFunction3, ToFloatFunction<TerrainShaper.Point> toFloatFunction, double d, double e) {
        return new TerrainShaperSpline(densityFunction, densityFunction2, densityFunction3, toFloatFunction, d, e);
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

    protected static DensityFunction map(DensityFunction densityFunction, Mapped.Type type) {
        return (new Mapped(type, densityFunction, 0.0, 0.0)).mapAll((densityFunctionx) -> {
            return densityFunctionx;
        });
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

    protected static record Marker(Type type, DensityFunction function) implements DensityFunction {
        protected Marker(Type type, DensityFunction densityFunction) {
            this.type = type;
            this.function = densityFunction;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.function.compute(functionContext);
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            this.function.fillArray(ds, contextProvider);
        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(new Marker(this.type, this.function.mapAll(visitor)));
        }

        public double minValue() {
            return this.function.minValue();
        }

        public double maxValue() {
            return this.function.maxValue();
        }

        public Type type() {
            return this.type;
        }

        public DensityFunction function() {
            return this.function;
        }

        static enum Type {
            Interpolated,
            FlatCache,
            Cache2D,
            CacheOnce,
            CacheAllInCell;
        }
    }

    private static record Noise(NormalNoise noise, double xzScale, double yScale) implements DensityFunction.SimpleFunction {
        public Noise(NormalNoise normalNoise, double d) {
            this(normalNoise, 1.0, d);
        }

        public Noise(NormalNoise normalNoise) {
            this(normalNoise, 1.0, 1.0);
        }

        Noise(NormalNoise normalNoise, @Deprecated double d, double e) {
            this.noise = normalNoise;
            this.xzScale = d;
            this.yScale = e;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.noise.getValue((double)functionContext.blockX() * this.xzScale, (double)functionContext.blockY() * this.yScale, (double)functionContext.blockZ() * this.xzScale);
        }

        public double minValue() {
            return -this.maxValue();
        }

        public double maxValue() {
            return this.noise.maxValue();
        }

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
    }

    static record ShiftedNoise(DensityFunction shiftX, DensityFunction shiftY, DensityFunction shiftZ, double xzScale, double yScale, NormalNoise noise) implements DensityFunction {
        ShiftedNoise(DensityFunction densityFunction, DensityFunction densityFunction2, DensityFunction densityFunction3, double d, double e, NormalNoise normalNoise) {
            this.shiftX = densityFunction;
            this.shiftY = densityFunction2;
            this.shiftZ = densityFunction3;
            this.xzScale = d;
            this.yScale = e;
            this.noise = normalNoise;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            double d = (double)functionContext.blockX() * this.xzScale + this.shiftX.compute(functionContext);
            double e = (double)functionContext.blockY() * this.yScale + this.shiftY.compute(functionContext);
            double f = (double)functionContext.blockZ() * this.xzScale + this.shiftZ.compute(functionContext);
            return this.noise.getValue(d, e, f);
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(ds, this);
        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(new ShiftedNoise(this.shiftX.mapAll(visitor), this.shiftY.mapAll(visitor), this.shiftZ.mapAll(visitor), this.xzScale, this.yScale, this.noise));
        }

        public double minValue() {
            return -this.maxValue();
        }

        public double maxValue() {
            return this.noise.maxValue();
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

        public NormalNoise noise() {
            return this.noise;
        }
    }

    private static record RangeChoice(DensityFunction input, double minInclusive, double maxExclusive, DensityFunction whenInRange, DensityFunction whenOutOfRange) implements DensityFunction {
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
    }

    static record ShiftA(NormalNoise offsetNoise) implements ShiftNoise {
        ShiftA(NormalNoise normalNoise) {
            this.offsetNoise = normalNoise;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.compute((double)functionContext.blockX(), 0.0, (double)functionContext.blockZ());
        }

        public NormalNoise offsetNoise() {
            return this.offsetNoise;
        }
    }

    static record ShiftB(NormalNoise offsetNoise) implements ShiftNoise {
        ShiftB(NormalNoise normalNoise) {
            this.offsetNoise = normalNoise;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.compute((double)functionContext.blockZ(), (double)functionContext.blockX(), 0.0);
        }

        public NormalNoise offsetNoise() {
            return this.offsetNoise;
        }
    }

    static record Shift0(NormalNoise offsetNoise) implements ShiftNoise {
        Shift0(NormalNoise normalNoise) {
            this.offsetNoise = normalNoise;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.compute((double)functionContext.blockX(), (double)functionContext.blockY(), (double)functionContext.blockZ());
        }

        public NormalNoise offsetNoise() {
            return this.offsetNoise;
        }
    }

    static record Shift1(NormalNoise offsetNoise) implements ShiftNoise {
        Shift1(NormalNoise normalNoise) {
            this.offsetNoise = normalNoise;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.compute((double)functionContext.blockY(), (double)functionContext.blockZ(), (double)functionContext.blockX());
        }

        public NormalNoise offsetNoise() {
            return this.offsetNoise;
        }
    }

    static record Shift2(NormalNoise offsetNoise) implements ShiftNoise {
        Shift2(NormalNoise normalNoise) {
            this.offsetNoise = normalNoise;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return this.compute((double)functionContext.blockZ(), (double)functionContext.blockX(), (double)functionContext.blockY());
        }

        public NormalNoise offsetNoise() {
            return this.offsetNoise;
        }
    }

    private static record BlendDensity(DensityFunction input) implements TransformerWithContext {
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

        public DensityFunction input() {
            return this.input;
        }
    }

    private static final class EndIslandDensityFunction implements DensityFunction.SimpleFunction {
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
    }

    static record WeirdScaledSampler(DensityFunction input, NormalNoise noise, Double2DoubleFunction rarityValueMapper, double maxRarity) implements TransformerWithContext {
        WeirdScaledSampler(DensityFunction densityFunction, NormalNoise normalNoise, Double2DoubleFunction double2DoubleFunction, double d) {
            this.input = densityFunction;
            this.noise = normalNoise;
            this.rarityValueMapper = double2DoubleFunction;
            this.maxRarity = d;
        }

        public double transform(DensityFunction.FunctionContext functionContext, double d) {
            double e = this.rarityValueMapper.get(d);
            return e * Math.abs(this.noise.getValue((double)functionContext.blockX() / e, (double)functionContext.blockY() / e, (double)functionContext.blockZ() / e));
        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            this.input.mapAll(visitor);
            return (DensityFunction)visitor.apply(new WeirdScaledSampler(this.input.mapAll(visitor), this.noise, this.rarityValueMapper, this.maxRarity));
        }

        public double minValue() {
            return 0.0;
        }

        public double maxValue() {
            return this.maxRarity * this.noise.maxValue();
        }

        public DensityFunction input() {
            return this.input;
        }

        public NormalNoise noise() {
            return this.noise;
        }

        public Double2DoubleFunction rarityValueMapper() {
            return this.rarityValueMapper;
        }

        public double maxRarity() {
            return this.maxRarity;
        }
    }

    private static record Slide(NoiseSettings settings, DensityFunction input) implements TransformerWithContext {
        Slide(NoiseSettings noiseSettings, DensityFunction densityFunction) {
            this.settings = noiseSettings;
            this.input = densityFunction;
        }

        public double transform(DensityFunction.FunctionContext functionContext, double d) {
            return NoiseRouterData.applySlide(this.settings, d, (double)functionContext.blockY());
        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(new Slide(this.settings, this.input.mapAll(visitor)));
        }

        public double minValue() {
            return Math.min(this.input.minValue(), Math.min(this.settings.bottomSlideSettings().target(), this.settings.topSlideSettings().target()));
        }

        public double maxValue() {
            return Math.max(this.input.maxValue(), Math.max(this.settings.bottomSlideSettings().target(), this.settings.topSlideSettings().target()));
        }

        public NoiseSettings settings() {
            return this.settings;
        }

        public DensityFunction input() {
            return this.input;
        }
    }

    private static record Ap2(Type type, DensityFunction f1, DensityFunction f2, double minValue, double maxValue) implements DensityFunction {
        private static final Logger LOGGER = LogUtils.getLogger();

        private Ap2(Type type, DensityFunction densityFunction, DensityFunction densityFunction2, double d, double e) {
            this.type = type;
            this.f1 = densityFunction;
            this.f2 = densityFunction2;
            this.minValue = d;
            this.maxValue = e;
        }

        public static DensityFunction create(Type type, DensityFunction densityFunction, DensityFunction densityFunction2) {
            double d = densityFunction.minValue();
            double e = densityFunction2.minValue();
            double f = densityFunction.maxValue();
            double g = densityFunction2.maxValue();
            if (type == DensityFunctions.Ap2.Type.MIN || type == DensityFunctions.Ap2.Type.MAX) {
                boolean bl = d >= g;
                boolean bl2 = e >= f;
                if (bl || bl2) {
                    LOGGER.warn("Creating a " + type + " function between two non-overlapping inputs: " + densityFunction + " and " + densityFunction2);
                    if (type == DensityFunctions.Ap2.Type.MIN) {
                        return bl2 ? densityFunction : densityFunction2;
                    }

                    return bl2 ? densityFunction2 : densityFunction;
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
            if (type == DensityFunctions.Ap2.Type.MUL || type == DensityFunctions.Ap2.Type.ADD) {
                Constant constant2;
                if (densityFunction instanceof Constant) {
                    constant2 = (Constant)densityFunction;
                    return new MulOrAdd(type == DensityFunctions.Ap2.Type.ADD ? DensityFunctions.MulOrAdd.Type.ADD : DensityFunctions.MulOrAdd.Type.MUL, densityFunction2, h, i, constant2.value);
                }

                if (densityFunction2 instanceof Constant) {
                    constant2 = (Constant)densityFunction2;
                    return new MulOrAdd(type == DensityFunctions.Ap2.Type.ADD ? DensityFunctions.MulOrAdd.Type.ADD : DensityFunctions.MulOrAdd.Type.MUL, densityFunction, h, i, constant2.value);
                }
            }

            return new Ap2(type, densityFunction, densityFunction2, h, i);
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            double d = this.f1.compute(functionContext);
            double var10000;
            switch (this.type) {
                case ADD:
                    var10000 = d + this.f2.compute(functionContext);
                    break;
                case MAX:
                    var10000 = d > this.f2.maxValue() ? d : Math.max(d, this.f2.compute(functionContext));
                    break;
                case MIN:
                    var10000 = d < this.f2.minValue() ? d : Math.min(d, this.f2.compute(functionContext));
                    break;
                case MUL:
                    var10000 = d == 0.0 ? 0.0 : d * this.f2.compute(functionContext);
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return var10000;
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            this.f1.fillArray(ds, contextProvider);
            int k;
            double f;
            double e;
            switch (this.type) {
                case ADD:
                    double[] es = new double[ds.length];
                    this.f2.fillArray(es, contextProvider);

                    for(int i = 0; i < ds.length; ++i) {
                        ds[i] += es[i];
                    }

                    return;
                case MAX:
                    e = this.f2.maxValue();

                    for(k = 0; k < ds.length; ++k) {
                        f = ds[k];
                        ds[k] = f > e ? f : Math.max(f, this.f2.compute(contextProvider.forIndex(k)));
                    }

                    return;
                case MIN:
                    e = this.f2.minValue();

                    for(k = 0; k < ds.length; ++k) {
                        f = ds[k];
                        ds[k] = f < e ? f : Math.min(f, this.f2.compute(contextProvider.forIndex(k)));
                    }

                    return;
                case MUL:
                    for(int j = 0; j < ds.length; ++j) {
                        double d = ds[j];
                        ds[j] = d == 0.0 ? 0.0 : d * this.f2.compute(contextProvider.forIndex(j));
                    }
            }

        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(create(this.type, this.f1.mapAll(visitor), this.f2.mapAll(visitor)));
        }

        public double minValue() {
            return this.minValue;
        }

        public double maxValue() {
            return this.maxValue;
        }

        public Type type() {
            return this.type;
        }

        public DensityFunction f1() {
            return this.f1;
        }

        public DensityFunction f2() {
            return this.f2;
        }

        static enum Type {
            ADD,
            MUL,
            MIN,
            MAX;
        }
    }

    static record TerrainShaperSpline(DensityFunction continentalness, DensityFunction erosion, DensityFunction weirdness, ToFloatFunction<TerrainShaper.Point> spline, double minValue, double maxValue) implements DensityFunction {
        TerrainShaperSpline(DensityFunction densityFunction, DensityFunction densityFunction2, DensityFunction densityFunction3, ToFloatFunction<TerrainShaper.Point> toFloatFunction, double d, double e) {
            this.continentalness = densityFunction;
            this.erosion = densityFunction2;
            this.weirdness = densityFunction3;
            this.spline = toFloatFunction;
            this.minValue = d;
            this.maxValue = e;
        }

        public double compute(DensityFunction.FunctionContext functionContext) {
            return Mth.clamp((double)this.spline.apply(TerrainShaper.makePoint((float)this.continentalness.compute(functionContext), (float)this.erosion.compute(functionContext), (float)this.weirdness.compute(functionContext))), this.minValue, this.maxValue);
        }

        public void fillArray(double[] ds, DensityFunction.ContextProvider contextProvider) {
            for(int i = 0; i < ds.length; ++i) {
                ds[i] = this.compute(contextProvider.forIndex(i));
            }

        }

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            return (DensityFunction)visitor.apply(new TerrainShaperSpline(this.continentalness.mapAll(visitor), this.erosion.mapAll(visitor), this.weirdness.mapAll(visitor), this.spline, this.minValue, this.maxValue));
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

        public ToFloatFunction<TerrainShaper.Point> spline() {
            return this.spline;
        }

        public double minValue() {
            return this.minValue;
        }

        public double maxValue() {
            return this.maxValue;
        }
    }

    static record Constant(double value) implements DensityFunction.SimpleFunction {
        static final Constant ZERO = new Constant(0.0);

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

        public double value() {
            return this.value;
        }
    }

    static record YClampedGradient(int fromY, int toY, double fromValue, double toValue) implements DensityFunction.SimpleFunction {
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
    }

    protected static record Mapped(Type type, DensityFunction input, double minValue, double maxValue) implements PureTransformer {
        protected Mapped(Type type, DensityFunction densityFunction, double d, double e) {
            this.type = type;
            this.input = densityFunction;
            this.minValue = d;
            this.maxValue = e;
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

        public DensityFunction mapAll(DensityFunction.Visitor visitor) {
            DensityFunction densityFunction = this.input.mapAll(visitor);
            double d = densityFunction.minValue();
            double e = transform(this.type, d);
            double f = transform(this.type, densityFunction.maxValue());
            return this.type != DensityFunctions.Mapped.Type.ABS && this.type != DensityFunctions.Mapped.Type.SQUARE ? new Mapped(this.type, densityFunction, e, f) : new Mapped(this.type, densityFunction, Math.max(0.0, d), Math.max(e, f));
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

        static enum Type {
            ABS,
            SQUARE,
            CUBE,
            HALF_NEGATIVE,
            QUARTER_NEGATIVE,
            SQUEEZE;
        }
    }

    protected static enum BlendAlpha implements DensityFunction.SimpleFunction {
        INSTANCE;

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
    }

    protected static enum BlendOffset implements DensityFunction.SimpleFunction {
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

    private static record MulOrAdd(Type type, DensityFunction input, double minValue, double maxValue, double argument) implements PureTransformer {
        MulOrAdd(Type type, DensityFunction densityFunction, double d, double e, double f) {
            this.type = type;
            this.input = densityFunction;
            this.minValue = d;
            this.maxValue = e;
            this.argument = f;
        }

        public double transform(double d) {
            double var10000;
            switch (this.type) {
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
            if (this.type == DensityFunctions.MulOrAdd.Type.ADD) {
                h = d + this.argument;
                k = e + this.argument;
            } else if (this.argument >= 0.0) {
                h = d * this.argument;
                k = e * this.argument;
            } else {
                h = e * this.argument;
                k = d * this.argument;
            }

            return new MulOrAdd(this.type, densityFunction, h, k, this.argument);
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

        public double argument() {
            return this.argument;
        }

        static enum Type {
            MUL,
            ADD;
        }
    }

    protected static record Clamp(DensityFunction input, double minValue, double maxValue) implements PureTransformer {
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

        public DensityFunction input() {
            return this.input;
        }

        public double minValue() {
            return this.minValue;
        }

        public double maxValue() {
            return this.maxValue;
        }
    }

    interface ShiftNoise extends DensityFunction.SimpleFunction {
        NormalNoise offsetNoise();

        default double minValue() {
            return -this.maxValue();
        }

        default double maxValue() {
            return this.offsetNoise().maxValue() * 4.0;
        }

        default double compute(double d, double e, double f) {
            return this.offsetNoise().getValue(d * 0.25, e * 0.25, f * 0.25) * 4.0;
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

