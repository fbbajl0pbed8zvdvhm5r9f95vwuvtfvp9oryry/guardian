package net.minecraft.world.level.biome;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.CubicSpline;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.ToFloatFunction;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.level.levelgen.DensityFunction;
import org.jetbrains.annotations.VisibleForTesting;

public record TerrainShaper(CubicSpline<Point> offsetSampler, CubicSpline<Point> factorSampler, CubicSpline<Point> jaggednessSampler) {
    private static final Codec<CubicSpline<Point>> SPLINE_CODEC;
    public static final Codec<CubicSpline<PointCustom>> SPLINE_CUSTOM_CODEC;
    public static final Codec<TerrainShaper> CODEC;
    private static final float GLOBAL_OFFSET = -0.50375F;
    private static final ToFloatFunction<Float> NO_TRANSFORM;

    public TerrainShaper(CubicSpline<Point> cubicSpline, CubicSpline<Point> cubicSpline2, CubicSpline<Point> cubicSpline3) {
        this.offsetSampler = cubicSpline;
        this.factorSampler = cubicSpline2;
        this.jaggednessSampler = cubicSpline3;
    }

    private static float getAmplifiedOffset(float f) {
        return f < 0.0F ? f : f * 2.0F;
    }

    private static float getAmplifiedFactor(float f) {
        return 1.25F - 6.25F / (f + 5.0F);
    }

    private static float getAmplifiedJaggedness(float f) {
        return f * 2.0F;
    }

    public static TerrainShaper overworld(boolean bl) {
        ToFloatFunction<Float> toFloatFunction = bl ? TerrainShaper::getAmplifiedOffset : NO_TRANSFORM;
        ToFloatFunction<Float> toFloatFunction2 = bl ? TerrainShaper::getAmplifiedFactor : NO_TRANSFORM;
        ToFloatFunction<Float> toFloatFunction3 = bl ? TerrainShaper::getAmplifiedJaggedness : NO_TRANSFORM;
        CubicSpline<Point> cubicSpline = buildErosionOffsetSpline(-0.15F, 0.0F, 0.0F, 0.1F, 0.0F, -0.03F, false, false, toFloatFunction);
        CubicSpline<Point> cubicSpline2 = buildErosionOffsetSpline(-0.1F, 0.03F, 0.1F, 0.1F, 0.01F, -0.03F, false, false, toFloatFunction);
        CubicSpline<Point> cubicSpline3 = buildErosionOffsetSpline(-0.1F, 0.03F, 0.1F, 0.7F, 0.01F, -0.03F, true, true, toFloatFunction);
        CubicSpline<Point> cubicSpline4 = buildErosionOffsetSpline(-0.05F, 0.03F, 0.1F, 1.0F, 0.01F, 0.01F, true, true, toFloatFunction);
        float f = -0.51F;
        float g = -0.4F;
        float h = 0.1F;
        float i = -0.15F;
        CubicSpline<Point> cubicSpline5 = CubicSpline.builder(TerrainShaper.Coordinate.CONTINENTS, toFloatFunction).addPoint(-1.1F, 0.044F, 0.0F).addPoint(-1.02F, -0.2222F, 0.0F).addPoint(-0.51F, -0.2222F, 0.0F).addPoint(-0.44F, -0.12F, 0.0F).addPoint(-0.18F, -0.12F, 0.0F).addPoint(-0.16F, cubicSpline, 0.0F).addPoint(-0.15F, cubicSpline, 0.0F).addPoint(-0.1F, cubicSpline2, 0.0F).addPoint(0.25F, cubicSpline3, 0.0F).addPoint(1.0F, cubicSpline4, 0.0F).build();
        CubicSpline<Point> cubicSpline6 = CubicSpline.builder(TerrainShaper.Coordinate.CONTINENTS, NO_TRANSFORM).addPoint(-0.19F, 3.95F, 0.0F).addPoint(-0.15F, getErosionFactor(6.25F, true, NO_TRANSFORM), 0.0F).addPoint(-0.1F, getErosionFactor(5.47F, true, toFloatFunction2), 0.0F).addPoint(0.03F, getErosionFactor(5.08F, true, toFloatFunction2), 0.0F).addPoint(0.06F, getErosionFactor(4.69F, false, toFloatFunction2), 0.0F).build();
        float j = 0.65F;
        CubicSpline<Point> cubicSpline7 = CubicSpline.builder(TerrainShaper.Coordinate.CONTINENTS, toFloatFunction3).addPoint(-0.11F, 0.0F, 0.0F).addPoint(0.03F, buildErosionJaggednessSpline(1.0F, 0.5F, 0.0F, 0.0F, toFloatFunction3), 0.0F).addPoint(0.65F, buildErosionJaggednessSpline(1.0F, 1.0F, 1.0F, 0.0F, toFloatFunction3), 0.0F).build();
        return new TerrainShaper(cubicSpline5, cubicSpline6, cubicSpline7);
    }

    private static CubicSpline<Point> buildErosionJaggednessSpline(float f, float g, float h, float i, ToFloatFunction<Float> toFloatFunction) {
        float j = -0.5775F;
        CubicSpline<Point> cubicSpline = buildRidgeJaggednessSpline(f, h, toFloatFunction);
        CubicSpline<Point> cubicSpline2 = buildRidgeJaggednessSpline(g, i, toFloatFunction);
        return CubicSpline.builder(TerrainShaper.Coordinate.EROSION, toFloatFunction).addPoint(-1.0F, cubicSpline, 0.0F).addPoint(-0.78F, cubicSpline2, 0.0F).addPoint(-0.5775F, cubicSpline2, 0.0F).addPoint(-0.375F, 0.0F, 0.0F).build();
    }

    private static CubicSpline<Point> buildRidgeJaggednessSpline(float f, float g, ToFloatFunction<Float> toFloatFunction) {
        float h = peaksAndValleys(0.4F);
        float i = peaksAndValleys(0.56666666F);
        float j = (h + i) / 2.0F;
        CubicSpline.Builder<Point> builder = CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, toFloatFunction);
        builder.addPoint(h, 0.0F, 0.0F);
        if (g > 0.0F) {
            builder.addPoint(j, buildWeirdnessJaggednessSpline(g, toFloatFunction), 0.0F);
        } else {
            builder.addPoint(j, 0.0F, 0.0F);
        }

        if (f > 0.0F) {
            builder.addPoint(1.0F, buildWeirdnessJaggednessSpline(f, toFloatFunction), 0.0F);
        } else {
            builder.addPoint(1.0F, 0.0F, 0.0F);
        }

        return builder.build();
    }

    private static CubicSpline<Point> buildWeirdnessJaggednessSpline(float f, ToFloatFunction<Float> toFloatFunction) {
        float g = 0.63F * f;
        float h = 0.3F * f;
        return CubicSpline.builder(TerrainShaper.Coordinate.WEIRDNESS, toFloatFunction).addPoint(-0.01F, g, 0.0F).addPoint(0.01F, h, 0.0F).build();
    }

    private static CubicSpline<Point> getErosionFactor(float f, boolean bl, ToFloatFunction<Float> toFloatFunction) {
        CubicSpline<Point> cubicSpline = CubicSpline.builder(TerrainShaper.Coordinate.WEIRDNESS, toFloatFunction).addPoint(-0.2F, 6.3F, 0.0F).addPoint(0.2F, f, 0.0F).build();
        CubicSpline.Builder<Point> builder = CubicSpline.builder(TerrainShaper.Coordinate.EROSION, toFloatFunction).addPoint(-0.6F, cubicSpline, 0.0F).addPoint(-0.5F, CubicSpline.builder(TerrainShaper.Coordinate.WEIRDNESS, toFloatFunction).addPoint(-0.05F, 6.3F, 0.0F).addPoint(0.05F, 2.67F, 0.0F).build(), 0.0F).addPoint(-0.35F, cubicSpline, 0.0F).addPoint(-0.25F, cubicSpline, 0.0F).addPoint(-0.1F, CubicSpline.builder(TerrainShaper.Coordinate.WEIRDNESS, toFloatFunction).addPoint(-0.05F, 2.67F, 0.0F).addPoint(0.05F, 6.3F, 0.0F).build(), 0.0F).addPoint(0.03F, cubicSpline, 0.0F);
        CubicSpline cubicSpline2;
        CubicSpline cubicSpline3;
        if (bl) {
            cubicSpline2 = CubicSpline.builder(TerrainShaper.Coordinate.WEIRDNESS, toFloatFunction).addPoint(0.0F, f, 0.0F).addPoint(0.1F, 0.625F, 0.0F).build();
            cubicSpline3 = CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, toFloatFunction).addPoint(-0.9F, f, 0.0F).addPoint(-0.69F, cubicSpline2, 0.0F).build();
            builder.addPoint(0.35F, f, 0.0F).addPoint(0.45F, cubicSpline3, 0.0F).addPoint(0.55F, cubicSpline3, 0.0F).addPoint(0.62F, f, 0.0F);
        } else {
            cubicSpline2 = CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, toFloatFunction).addPoint(-0.7F, cubicSpline, 0.0F).addPoint(-0.15F, 1.37F, 0.0F).build();
            cubicSpline3 = CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, toFloatFunction).addPoint(0.45F, cubicSpline, 0.0F).addPoint(0.7F, 1.56F, 0.0F).build();
            builder.addPoint(0.05F, cubicSpline3, 0.0F).addPoint(0.4F, cubicSpline3, 0.0F).addPoint(0.45F, cubicSpline2, 0.0F).addPoint(0.55F, cubicSpline2, 0.0F).addPoint(0.58F, f, 0.0F);
        }

        return builder.build();
    }

    private static float calculateSlope(float f, float g, float h, float i) {
        return (g - f) / (i - h);
    }

    private static CubicSpline<Point> buildMountainRidgeSplineWithPoints(float f, boolean bl, ToFloatFunction<Float> toFloatFunction) {
        CubicSpline.Builder<Point> builder = CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, toFloatFunction);
        float g = -0.7F;
        float h = -1.0F;
        float i = mountainContinentalness(-1.0F, f, -0.7F);
        float j = 1.0F;
        float k = mountainContinentalness(1.0F, f, -0.7F);
        float l = calculateMountainRidgeZeroContinentalnessPoint(f);
        float m = -0.65F;
        float u;
        if (-0.65F < l && l < 1.0F) {
            u = mountainContinentalness(-0.65F, f, -0.7F);
            float o = -0.75F;
            float p = mountainContinentalness(-0.75F, f, -0.7F);
            float q = calculateSlope(i, p, -1.0F, -0.75F);
            builder.addPoint(-1.0F, i, q);
            builder.addPoint(-0.75F, p, 0.0F);
            builder.addPoint(-0.65F, u, 0.0F);
            float r = mountainContinentalness(l, f, -0.7F);
            float s = calculateSlope(r, k, l, 1.0F);
            float t = 0.01F;
            builder.addPoint(l - 0.01F, r, 0.0F);
            builder.addPoint(l, r, s);
            builder.addPoint(1.0F, k, s);
        } else {
            u = calculateSlope(i, k, -1.0F, 1.0F);
            if (bl) {
                builder.addPoint(-1.0F, Math.max(0.2F, i), 0.0F);
                builder.addPoint(0.0F, Mth.lerp(0.5F, i, k), u);
            } else {
                builder.addPoint(-1.0F, i, u);
            }

            builder.addPoint(1.0F, k, u);
        }

        return builder.build();
    }

    private static float mountainContinentalness(float f, float g, float h) {
        float i = 1.17F;
        float j = 0.46082947F;
        float k = 1.0F - (1.0F - g) * 0.5F;
        float l = 0.5F * (1.0F - g);
        float m = (f + 1.17F) * 0.46082947F;
        float n = m * k - l;
        return f < h ? Math.max(n, -0.2222F) : Math.max(n, 0.0F);
    }

    private static float calculateMountainRidgeZeroContinentalnessPoint(float f) {
        float g = 1.17F;
        float h = 0.46082947F;
        float i = 1.0F - (1.0F - f) * 0.5F;
        float j = 0.5F * (1.0F - f);
        return j / (0.46082947F * i) - 1.17F;
    }

    private static CubicSpline<Point> buildErosionOffsetSpline(float f, float g, float h, float i, float j, float k, boolean bl, boolean bl2, ToFloatFunction<Float> toFloatFunction) {
        float l = 0.6F;
        float m = 0.5F;
        float n = 0.5F;
        CubicSpline<Point> cubicSpline = buildMountainRidgeSplineWithPoints(Mth.lerp(i, 0.6F, 1.5F), bl2, toFloatFunction);
        CubicSpline<Point> cubicSpline2 = buildMountainRidgeSplineWithPoints(Mth.lerp(i, 0.6F, 1.0F), bl2, toFloatFunction);
        CubicSpline<Point> cubicSpline3 = buildMountainRidgeSplineWithPoints(i, bl2, toFloatFunction);
        CubicSpline<Point> cubicSpline4 = ridgeSpline(f - 0.15F, 0.5F * i, Mth.lerp(0.5F, 0.5F, 0.5F) * i, 0.5F * i, 0.6F * i, 0.5F, toFloatFunction);
        CubicSpline<Point> cubicSpline5 = ridgeSpline(f, j * i, g * i, 0.5F * i, 0.6F * i, 0.5F, toFloatFunction);
        CubicSpline<Point> cubicSpline6 = ridgeSpline(f, j, j, g, h, 0.5F, toFloatFunction);
        CubicSpline<Point> cubicSpline7 = ridgeSpline(f, j, j, g, h, 0.5F, toFloatFunction);
        CubicSpline<Point> cubicSpline8 = CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, toFloatFunction).addPoint(-1.0F, f, 0.0F).addPoint(-0.4F, cubicSpline6, 0.0F).addPoint(0.0F, h + 0.07F, 0.0F).build();
        CubicSpline<Point> cubicSpline9 = ridgeSpline(-0.02F, k, k, g, h, 0.0F, toFloatFunction);
        CubicSpline.Builder<Point> builder = CubicSpline.builder(TerrainShaper.Coordinate.EROSION, toFloatFunction).addPoint(-0.85F, cubicSpline, 0.0F).addPoint(-0.7F, cubicSpline2, 0.0F).addPoint(-0.4F, cubicSpline3, 0.0F).addPoint(-0.35F, cubicSpline4, 0.0F).addPoint(-0.1F, cubicSpline5, 0.0F).addPoint(0.2F, cubicSpline6, 0.0F);
        if (bl) {
            builder.addPoint(0.4F, cubicSpline7, 0.0F).addPoint(0.45F, cubicSpline8, 0.0F).addPoint(0.55F, cubicSpline8, 0.0F).addPoint(0.58F, cubicSpline7, 0.0F);
        }

        builder.addPoint(0.7F, cubicSpline9, 0.0F);
        return builder.build();
    }

    private static CubicSpline<Point> ridgeSpline(float f, float g, float h, float i, float j, float k, ToFloatFunction<Float> toFloatFunction) {
        float l = Math.max(0.5F * (g - f), k);
        float m = 5.0F * (h - g);
        return CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, toFloatFunction).addPoint(-1.0F, f, l).addPoint(-0.4F, g, Math.min(l, m)).addPoint(0.0F, h, m).addPoint(0.4F, i, 2.0F * (i - h)).addPoint(1.0F, j, 0.7F * (j - i)).build();
    }

    public void addDebugBiomesToVisualizeSplinePoints(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer) {
        Climate.Parameter parameter = Climate.Parameter.span(-1.0F, 1.0F);
        consumer.accept(Pair.of(Climate.parameters(parameter, parameter, parameter, parameter, Climate.Parameter.point(0.0F), parameter, 0.01F), Biomes.PLAINS));
        CubicSpline.Multipoint<Point> multipoint = (CubicSpline.Multipoint)buildErosionOffsetSpline(-0.15F, 0.0F, 0.0F, 0.1F, 0.0F, -0.03F, false, false, NO_TRANSFORM);
        ResourceKey<Biome> resourceKey = Biomes.DESERT;
        float[] var5 = multipoint.locations();
        int var6 = var5.length;

        int var7;
        Float float_2;
        for(var7 = 0; var7 < var6; ++var7) {
            float_2 = var5[var7];
            consumer.accept(Pair.of(Climate.parameters(parameter, parameter, parameter, Climate.Parameter.point(float_2), Climate.Parameter.point(0.0F), parameter, 0.0F), resourceKey));
            resourceKey = resourceKey == Biomes.DESERT ? Biomes.BADLANDS : Biomes.DESERT;
        }

        var5 = ((CubicSpline.Multipoint)this.offsetSampler).locations();
        var6 = var5.length;

        for(var7 = 0; var7 < var6; ++var7) {
            float_2 = var5[var7];
            consumer.accept(Pair.of(Climate.parameters(parameter, parameter, Climate.Parameter.point(float_2), parameter, Climate.Parameter.point(0.0F), parameter, 0.0F), Biomes.SNOWY_TAIGA));
        }

    }

    @VisibleForDebug
    public CubicSpline<Point> offsetSampler() {
        return this.offsetSampler;
    }

    @VisibleForDebug
    public CubicSpline<Point> factorSampler() {
        return this.factorSampler;
    }

    @VisibleForDebug
    public CubicSpline<Point> jaggednessSampler() {
        return this.jaggednessSampler;
    }

    public float offset(Point point) {
        return this.offsetSampler.apply(point) + -0.50375F;
    }

    public float factor(Point point) {
        return this.factorSampler.apply(point);
    }

    public float jaggedness(Point point) {
        return this.jaggednessSampler.apply(point);
    }

    public static Point makePoint(float f, float g, float h) {
        return new Point(f, g, peaksAndValleys(h), h);
    }

    public static PointCustom makePoint(DensityFunction.FunctionContext functionContext) {
        return new PointCustom(functionContext);
    }

    public static float peaksAndValleys(float f) {
        return -(Math.abs(Math.abs(f) - 0.6666667F) - 0.33333334F) * 3.0F;
    }

    static {
        SPLINE_CODEC = CubicSpline.codec(TerrainShaper.Coordinate.WIDE_CODEC);
        SPLINE_CUSTOM_CODEC = CubicSpline.codec(TerrainShaper.CoordinateCustom.WIDE_CODEC);
        CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(SPLINE_CODEC.fieldOf("offset").forGetter(TerrainShaper::offsetSampler), SPLINE_CODEC.fieldOf("factor").forGetter(TerrainShaper::factorSampler), SPLINE_CODEC.fieldOf("jaggedness").forGetter((terrainShaper) -> {
                return terrainShaper.jaggednessSampler;
            })).apply(instance, (Function3)(TerrainShaper::new));
        });
        NO_TRANSFORM = (float_) -> {
            return float_;
        };
    }

    @VisibleForTesting
    protected static enum Coordinate implements StringRepresentable, ToFloatFunction<Point> {
        CONTINENTS(Point::continents, "continents"),
        EROSION(Point::erosion, "erosion"),
        WEIRDNESS(Point::weirdness, "weirdness"),
        /** @deprecated */
        @Deprecated
        RIDGES(Point::ridges, "ridges");

        private static final Map<String, Coordinate> BY_NAME = (Map)Arrays.stream(values()).collect(Collectors.toMap(Coordinate::getSerializedName, (coordinate) -> {
            return coordinate;
        }));
        private static final Codec<Coordinate> CODEC;
        static final Codec<ToFloatFunction<Point>> WIDE_CODEC;
        private final ToFloatFunction<Point> reference;
        private final String name;

        private Coordinate(ToFloatFunction toFloatFunction, String string) {
            this.reference = toFloatFunction;
            this.name = string;
        }

        public String getSerializedName() {
            return this.name;
        }

        public String toString() {
            return this.name;
        }

        public float apply(Point point) {
            return this.reference.apply(point);
        }

        static {
            Supplier var10000 = Coordinate::values;
            Map var10001 = BY_NAME;
            Objects.requireNonNull(var10001);
            CODEC = StringRepresentable.fromEnum(var10000, var10001::get);
            WIDE_CODEC = CODEC.flatComapMap((coordinate) -> {
                return coordinate;
            }, (toFloatFunction) -> {
                DataResult var10000;
                if (toFloatFunction instanceof Coordinate coordinate) {
                    var10000 = DataResult.success(coordinate);
                } else {
                    var10000 = DataResult.error("Not a coordinate resolver: " + toFloatFunction);
                }

                return var10000;
            });
        }
    }

    public static record Point(float continents, float erosion, float ridges, float weirdness) {
        public Point(float f, float g, float h, float i) {
            this.continents = f;
            this.erosion = g;
            this.ridges = h;
            this.weirdness = i;
        }

        public float continents() {
            return this.continents;
        }

        public float erosion() {
            return this.erosion;
        }

        public float ridges() {
            return this.ridges;
        }

        public float weirdness() {
            return this.weirdness;
        }
    }

    public static record PointCustom(DensityFunction.FunctionContext context) {
        public PointCustom(DensityFunction.FunctionContext functionContext) {
            this.context = functionContext;
        }

        public DensityFunction.FunctionContext context() {
            return this.context;
        }
    }

    public static record CoordinateCustom(Holder<DensityFunction> function) implements ToFloatFunction<PointCustom> {
        static final Codec<ToFloatFunction<PointCustom>> WIDE_CODEC;

        public CoordinateCustom(Holder<DensityFunction> holder) {
            this.function = holder;
        }

        public float apply(PointCustom pointCustom) {
            return (float)((DensityFunction)this.function.value()).compute(pointCustom.context());
        }

        public CoordinateCustom mapAll(DensityFunction.Visitor visitor) {
            return new CoordinateCustom(new Holder.Direct(((DensityFunction)this.function.value()).mapAll(visitor)));
        }

        public Holder<DensityFunction> function() {
            return this.function;
        }

        static {
            WIDE_CODEC = DensityFunction.CODEC.flatComapMap(CoordinateCustom::new, (toFloatFunction) -> {
                DataResult var10000;
                if (toFloatFunction instanceof CoordinateCustom coordinateCustom) {
                    var10000 = DataResult.success(coordinateCustom.function());
                } else {
                    var10000 = DataResult.error("Not a coordinate resolver: " + toFloatFunction);
                }

                return var10000;
            });
        }
    }
}

