package net.minecraft.world.level.biome;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Consumer;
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

public record TerrainShaper(
    @VisibleForDebug CubicSpline<TerrainShaper.Point> offsetSampler,
    @VisibleForDebug CubicSpline<TerrainShaper.Point> factorSampler,
    @VisibleForDebug CubicSpline<TerrainShaper.Point> jaggednessSampler
) {
    private static final Codec<CubicSpline<TerrainShaper.Point>> SPLINE_CODEC = CubicSpline.codec(TerrainShaper.Coordinate.WIDE_CODEC);
    public static final Codec<CubicSpline<TerrainShaper.PointCustom>> SPLINE_CUSTOM_CODEC = CubicSpline.codec(TerrainShaper.CoordinateCustom.WIDE_CODEC);
    public static final Codec<TerrainShaper> CODEC = RecordCodecBuilder.create(
        codec -> codec.group(
                SPLINE_CODEC.fieldOf("offset").forGetter(TerrainShaper::offsetSampler),
                SPLINE_CODEC.fieldOf("factor").forGetter(TerrainShaper::factorSampler),
                SPLINE_CODEC.fieldOf("jaggedness").forGetter(shaper -> shaper.jaggednessSampler)
            )
            .apply(codec, TerrainShaper::new)
    );
    private static final float GLOBAL_OFFSET = -0.50375F;
    private static final ToFloatFunction<Float> NO_TRANSFORM = value -> value;

    private static float getAmplifiedOffset(float offset) {
        return offset < 0.0F ? offset : offset * 2.0F;
    }

    private static float getAmplifiedFactor(float factor) {
        return 1.25F - 6.25F / (factor + 5.0F);
    }

    private static float getAmplifiedJaggedness(float jaggedness) {
        return jaggedness * 2.0F;
    }

    public static TerrainShaper overworld(boolean transform) {
        ToFloatFunction<Float> toFloatFunction = transform ? TerrainShaper::getAmplifiedOffset : NO_TRANSFORM;
        ToFloatFunction<Float> toFloatFunction2 = transform ? TerrainShaper::getAmplifiedFactor : NO_TRANSFORM;
        ToFloatFunction<Float> toFloatFunction3 = transform ? TerrainShaper::getAmplifiedJaggedness : NO_TRANSFORM;
        CubicSpline<TerrainShaper.Point> cubicSpline = buildErosionOffsetSpline(-0.15F, 0.0F, 0.0F, 0.1F, 0.0F, -0.03F, false, false, toFloatFunction);
        CubicSpline<TerrainShaper.Point> cubicSpline2 = buildErosionOffsetSpline(-0.1F, 0.03F, 0.1F, 0.1F, 0.01F, -0.03F, false, false, toFloatFunction);
        CubicSpline<TerrainShaper.Point> cubicSpline3 = buildErosionOffsetSpline(-0.1F, 0.03F, 0.1F, 0.7F, 0.01F, -0.03F, true, true, toFloatFunction);
        CubicSpline<TerrainShaper.Point> cubicSpline4 = buildErosionOffsetSpline(-0.05F, 0.03F, 0.1F, 1.0F, 0.01F, 0.01F, true, true, toFloatFunction);
        float f = -0.51F;
        float g = -0.4F;
        float h = 0.1F;
        float i = -0.15F;
        CubicSpline<TerrainShaper.Point> cubicSpline5 = CubicSpline.builder(TerrainShaper.Coordinate.CONTINENTS, toFloatFunction)
            .addPoint(-1.1F, 0.044F, 0.0F)
            .addPoint(-1.02F, -0.2222F, 0.0F)
            .addPoint(-0.51F, -0.2222F, 0.0F)
            .addPoint(-0.44F, -0.12F, 0.0F)
            .addPoint(-0.18F, -0.12F, 0.0F)
            .addPoint(-0.16F, cubicSpline, 0.0F)
            .addPoint(-0.15F, cubicSpline, 0.0F)
            .addPoint(-0.1F, cubicSpline2, 0.0F)
            .addPoint(0.25F, cubicSpline3, 0.0F)
            .addPoint(1.0F, cubicSpline4, 0.0F)
            .build();
        CubicSpline<TerrainShaper.Point> cubicSpline6 = CubicSpline.builder(TerrainShaper.Coordinate.CONTINENTS, NO_TRANSFORM)
            .addPoint(-0.19F, 3.95F, 0.0F)
            .addPoint(-0.15F, getErosionFactor(6.25F, true, NO_TRANSFORM), 0.0F)
            .addPoint(-0.1F, getErosionFactor(5.47F, true, toFloatFunction2), 0.0F)
            .addPoint(0.03F, getErosionFactor(5.08F, true, toFloatFunction2), 0.0F)
            .addPoint(0.06F, getErosionFactor(4.69F, false, toFloatFunction2), 0.0F)
            .build();
        float j = 0.65F;
        CubicSpline<TerrainShaper.Point> cubicSpline7 = CubicSpline.builder(TerrainShaper.Coordinate.CONTINENTS, toFloatFunction3)
            .addPoint(-0.11F, 0.0F, 0.0F)
            .addPoint(0.03F, buildErosionJaggednessSpline(1.0F, 0.5F, 0.0F, 0.0F, toFloatFunction3), 0.0F)
            .addPoint(0.65F, buildErosionJaggednessSpline(1.0F, 1.0F, 1.0F, 0.0F, toFloatFunction3), 0.0F)
            .build();
        return new TerrainShaper(cubicSpline5, cubicSpline6, cubicSpline7);
    }

    private static CubicSpline<TerrainShaper.Point> buildErosionJaggednessSpline(
        float x, float y, float deltaX, float deltaY, ToFloatFunction<Float> outputMapper
    ) {
        float f = -0.5775F;
        CubicSpline<TerrainShaper.Point> cubicSpline = buildRidgeJaggednessSpline(x, deltaX, outputMapper);
        CubicSpline<TerrainShaper.Point> cubicSpline2 = buildRidgeJaggednessSpline(y, deltaY, outputMapper);
        return CubicSpline.builder(TerrainShaper.Coordinate.EROSION, outputMapper)
            .addPoint(-1.0F, cubicSpline, 0.0F)
            .addPoint(-0.78F, cubicSpline2, 0.0F)
            .addPoint(-0.5775F, cubicSpline2, 0.0F)
            .addPoint(-0.375F, 0.0F, 0.0F)
            .build();
    }

    private static CubicSpline<TerrainShaper.Point> buildRidgeJaggednessSpline(float point, float delta, ToFloatFunction<Float> outputMapper) {
        float f = peaksAndValleys(0.4F);
        float g = peaksAndValleys(0.56666666F);
        float h = (f + g) / 2.0F;
        CubicSpline.Builder<TerrainShaper.Point> builder = CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, outputMapper);
        builder.addPoint(f, 0.0F, 0.0F);
        if (delta > 0.0F) {
            builder.addPoint(h, buildWeirdnessJaggednessSpline(delta, outputMapper), 0.0F);
        } else {
            builder.addPoint(h, 0.0F, 0.0F);
        }

        if (point > 0.0F) {
            builder.addPoint(1.0F, buildWeirdnessJaggednessSpline(point, outputMapper), 0.0F);
        } else {
            builder.addPoint(1.0F, 0.0F, 0.0F);
        }

        return builder.build();
    }

    private static CubicSpline<TerrainShaper.Point> buildWeirdnessJaggednessSpline(float delta, ToFloatFunction<Float> outputMapper) {
        float f = 0.63F * delta;
        float g = 0.3F * delta;
        return CubicSpline.builder(TerrainShaper.Coordinate.WEIRDNESS, outputMapper).addPoint(-0.01F, f, 0.0F).addPoint(0.01F, g, 0.0F).build();
    }

    private static CubicSpline<TerrainShaper.Point> getErosionFactor(float y, boolean bl, ToFloatFunction<Float> outputMapper) {
        CubicSpline<TerrainShaper.Point> cubicSpline = CubicSpline.builder(TerrainShaper.Coordinate.WEIRDNESS, outputMapper)
            .addPoint(-0.2F, 6.3F, 0.0F)
            .addPoint(0.2F, y, 0.0F)
            .build();
        CubicSpline.Builder<TerrainShaper.Point> builder = CubicSpline.builder(TerrainShaper.Coordinate.EROSION, outputMapper)
            .addPoint(-0.6F, cubicSpline, 0.0F)
            .addPoint(
                -0.5F,
                CubicSpline.builder(TerrainShaper.Coordinate.WEIRDNESS, outputMapper).addPoint(-0.05F, 6.3F, 0.0F).addPoint(0.05F, 2.67F, 0.0F).build(),
                0.0F
            )
            .addPoint(-0.35F, cubicSpline, 0.0F)
            .addPoint(-0.25F, cubicSpline, 0.0F)
            .addPoint(
                -0.1F,
                CubicSpline.builder(TerrainShaper.Coordinate.WEIRDNESS, outputMapper).addPoint(-0.05F, 2.67F, 0.0F).addPoint(0.05F, 6.3F, 0.0F).build(),
                0.0F
            )
            .addPoint(0.03F, cubicSpline, 0.0F);
        if (bl) {
            CubicSpline<TerrainShaper.Point> cubicSpline2 = CubicSpline.builder(TerrainShaper.Coordinate.WEIRDNESS, outputMapper)
                .addPoint(0.0F, y, 0.0F)
                .addPoint(0.1F, 0.625F, 0.0F)
                .build();
            CubicSpline<TerrainShaper.Point> cubicSpline3 = CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, outputMapper)
                .addPoint(-0.9F, y, 0.0F)
                .addPoint(-0.69F, cubicSpline2, 0.0F)
                .build();
            builder.addPoint(0.35F, y, 0.0F).addPoint(0.45F, cubicSpline3, 0.0F).addPoint(0.55F, cubicSpline3, 0.0F).addPoint(0.62F, y, 0.0F);
        } else {
            CubicSpline<TerrainShaper.Point> cubicSpline4 = CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, outputMapper)
                .addPoint(-0.7F, cubicSpline, 0.0F)
                .addPoint(-0.15F, 1.37F, 0.0F)
                .build();
            CubicSpline<TerrainShaper.Point> cubicSpline5 = CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, outputMapper)
                .addPoint(0.45F, cubicSpline, 0.0F)
                .addPoint(0.7F, 1.56F, 0.0F)
                .build();
            builder.addPoint(0.05F, cubicSpline5, 0.0F)
                .addPoint(0.4F, cubicSpline5, 0.0F)
                .addPoint(0.45F, cubicSpline4, 0.0F)
                .addPoint(0.55F, cubicSpline4, 0.0F)
                .addPoint(0.58F, y, 0.0F);
        }

        return builder.build();
    }

    private static float calculateSlope(float f, float g, float h, float i) {
        return (g - f) / (i - h);
    }

    private static CubicSpline<TerrainShaper.Point> buildMountainRidgeSplineWithPoints(float delta, boolean bl, ToFloatFunction<Float> outputMapper) {
        CubicSpline.Builder<TerrainShaper.Point> builder = CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, outputMapper);
        float f = -0.7F;
        float g = -1.0F;
        float h = mountainContinentalness(-1.0F, delta, -0.7F);
        float i = 1.0F;
        float j = mountainContinentalness(1.0F, delta, -0.7F);
        float k = calculateMountainRidgeZeroContinentalnessPoint(delta);
        float l = -0.65F;
        if (-0.65F < k && k < 1.0F) {
            float m = mountainContinentalness(-0.65F, delta, -0.7F);
            float n = -0.75F;
            float o = mountainContinentalness(-0.75F, delta, -0.7F);
            float p = calculateSlope(h, o, -1.0F, -0.75F);
            builder.addPoint(-1.0F, h, p);
            builder.addPoint(-0.75F, o, 0.0F);
            builder.addPoint(-0.65F, m, 0.0F);
            float q = mountainContinentalness(k, delta, -0.7F);
            float r = calculateSlope(q, j, k, 1.0F);
            float s = 0.01F;
            builder.addPoint(k - 0.01F, q, 0.0F);
            builder.addPoint(k, q, r);
            builder.addPoint(1.0F, j, r);
        } else {
            float t = calculateSlope(h, j, -1.0F, 1.0F);
            if (bl) {
                builder.addPoint(-1.0F, Math.max(0.2F, h), 0.0F);
                builder.addPoint(0.0F, Mth.lerp(0.5F, h, j), t);
            } else {
                builder.addPoint(-1.0F, h, t);
            }

            builder.addPoint(1.0F, j, t);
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

    private static CubicSpline<TerrainShaper.Point> buildErosionOffsetSpline(
        float f, float g, float h, float i, float j, float k, boolean bl, boolean bl2, ToFloatFunction<Float> toFloatFunction
    ) {
        float l = 0.6F;
        float m = 0.5F;
        float n = 0.5F;
        CubicSpline<TerrainShaper.Point> cubicSpline = buildMountainRidgeSplineWithPoints(Mth.lerp(i, 0.6F, 1.5F), bl2, toFloatFunction);
        CubicSpline<TerrainShaper.Point> cubicSpline2 = buildMountainRidgeSplineWithPoints(Mth.lerp(i, 0.6F, 1.0F), bl2, toFloatFunction);
        CubicSpline<TerrainShaper.Point> cubicSpline3 = buildMountainRidgeSplineWithPoints(i, bl2, toFloatFunction);
        CubicSpline<TerrainShaper.Point> cubicSpline4 = ridgeSpline(
            f - 0.15F, 0.5F * i, Mth.lerp(0.5F, 0.5F, 0.5F) * i, 0.5F * i, 0.6F * i, 0.5F, toFloatFunction
        );
        CubicSpline<TerrainShaper.Point> cubicSpline5 = ridgeSpline(f, j * i, g * i, 0.5F * i, 0.6F * i, 0.5F, toFloatFunction);
        CubicSpline<TerrainShaper.Point> cubicSpline6 = ridgeSpline(f, j, j, g, h, 0.5F, toFloatFunction);
        CubicSpline<TerrainShaper.Point> cubicSpline7 = ridgeSpline(f, j, j, g, h, 0.5F, toFloatFunction);
        CubicSpline<TerrainShaper.Point> cubicSpline8 = CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, toFloatFunction)
            .addPoint(-1.0F, f, 0.0F)
            .addPoint(-0.4F, cubicSpline6, 0.0F)
            .addPoint(0.0F, h + 0.07F, 0.0F)
            .build();
        CubicSpline<TerrainShaper.Point> cubicSpline9 = ridgeSpline(-0.02F, k, k, g, h, 0.0F, toFloatFunction);
        CubicSpline.Builder<TerrainShaper.Point> builder = CubicSpline.builder(TerrainShaper.Coordinate.EROSION, toFloatFunction)
            .addPoint(-0.85F, cubicSpline, 0.0F)
            .addPoint(-0.7F, cubicSpline2, 0.0F)
            .addPoint(-0.4F, cubicSpline3, 0.0F)
            .addPoint(-0.35F, cubicSpline4, 0.0F)
            .addPoint(-0.1F, cubicSpline5, 0.0F)
            .addPoint(0.2F, cubicSpline6, 0.0F);
        if (bl) {
            builder.addPoint(0.4F, cubicSpline7, 0.0F)
                .addPoint(0.45F, cubicSpline8, 0.0F)
                .addPoint(0.55F, cubicSpline8, 0.0F)
                .addPoint(0.58F, cubicSpline7, 0.0F);
        }

        builder.addPoint(0.7F, cubicSpline9, 0.0F);
        return builder.build();
    }

    private static CubicSpline<TerrainShaper.Point> ridgeSpline(float f, float g, float h, float i, float j, float k, ToFloatFunction<Float> toFloatFunction) {
        float l = Math.max(0.5F * (g - f), k);
        float m = 5.0F * (h - g);
        return CubicSpline.builder(TerrainShaper.Coordinate.RIDGES, toFloatFunction)
            .addPoint(-1.0F, f, l)
            .addPoint(-0.4F, g, Math.min(l, m))
            .addPoint(0.0F, h, m)
            .addPoint(0.4F, i, 2.0F * (i - h))
            .addPoint(1.0F, j, 0.7F * (j - i))
            .build();
    }

    public void addDebugBiomesToVisualizeSplinePoints(Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> consumer) {
        Climate.Parameter parameter = Climate.Parameter.span(-1.0F, 1.0F);
        consumer.accept(Pair.of(Climate.parameters(parameter, parameter, parameter, parameter, Climate.Parameter.point(0.0F), parameter, 0.01F), Biomes.PLAINS));
        CubicSpline.Multipoint<TerrainShaper.Point> multipoint = (CubicSpline.Multipoint<TerrainShaper.Point>)buildErosionOffsetSpline(
            -0.15F, 0.0F, 0.0F, 0.1F, 0.0F, -0.03F, false, false, NO_TRANSFORM
        );
        ResourceKey<Biome> resourceKey = Biomes.DESERT;
        float[] var5 = multipoint.locations();
        int var6 = var5.length;

        for (int var7 = 0; var7 < var6; var7++) {
            Float float_ = var5[var7];
            consumer.accept(
                Pair.of(
                    Climate.parameters(parameter, parameter, parameter, Climate.Parameter.point(float_), Climate.Parameter.point(0.0F), parameter, 0.0F),
                    resourceKey
                )
            );
            resourceKey = resourceKey == Biomes.DESERT ? Biomes.BADLANDS : Biomes.DESERT;
        }

        var5 = ((CubicSpline.Multipoint)this.offsetSampler).locations();
        var6 = var5.length;

        for (int var11 = 0; var11 < var6; var11++) {
            Float float_2 = var5[var11];
            consumer.accept(
                Pair.of(
                    Climate.parameters(parameter, parameter, Climate.Parameter.point(float_2), parameter, Climate.Parameter.point(0.0F), parameter, 0.0F),
                    Biomes.SNOWY_TAIGA
                )
            );
        }
    }

    public float offset(TerrainShaper.Point point) {
        return this.offsetSampler.apply(point) + -0.50375F;
    }

    public float factor(TerrainShaper.Point point) {
        return this.factorSampler.apply(point);
    }

    public float jaggedness(TerrainShaper.Point point) {
        return this.jaggednessSampler.apply(point);
    }

    public static TerrainShaper.Point makePoint(float continents, float erosion, float weirdness) {
        return new TerrainShaper.Point(continents, erosion, peaksAndValleys(weirdness), weirdness);
    }

    public static TerrainShaper.PointCustom makePoint(DensityFunction.FunctionContext context) {
        return new TerrainShaper.PointCustom(context);
    }

    public static float peaksAndValleys(float f) {
        return -(Math.abs(Math.abs(f) - 0.6666667F) - 0.33333334F) * 3.0F;
    }

    @VisibleForTesting
    protected enum Coordinate implements StringRepresentable, ToFloatFunction<TerrainShaper.Point> {
        CONTINENTS(TerrainShaper.Point::continents, "continents"),
        EROSION(TerrainShaper.Point::erosion, "erosion"),
        WEIRDNESS(TerrainShaper.Point::weirdness, "weirdness"),
        @Deprecated
        RIDGES(TerrainShaper.Point::ridges, "ridges");

        private static final Map<String, TerrainShaper.Coordinate> BY_NAME = Arrays.stream(values())
            .collect(Collectors.toMap(TerrainShaper.Coordinate::getSerializedName, coordinate -> (TerrainShaper.Coordinate)coordinate));
        private static final Codec<TerrainShaper.Coordinate> CODEC = StringRepresentable.fromEnum(TerrainShaper.Coordinate::values, BY_NAME::get);
        static final Codec<ToFloatFunction<TerrainShaper.Point>> WIDE_CODEC = CODEC.flatComapMap(
            coordinate -> (ToFloatFunction<TerrainShaper.Point>)coordinate,
            value -> value instanceof TerrainShaper.Coordinate coordinate
                ? DataResult.success(coordinate)
                : DataResult.error("Not a coordinate resolver: " + value)
        );
        private final ToFloatFunction<TerrainShaper.Point> reference;
        private final String name;

        Coordinate(ToFloatFunction<TerrainShaper.Point> reference, String name) {
            this.reference = reference;
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }

        @Override
        public String toString() {
            return this.name;
        }

        public float apply(TerrainShaper.Point point) {
            return this.reference.apply(point);
        }
    }

    public record CoordinateCustom(Holder<DensityFunction> function) implements ToFloatFunction<TerrainShaper.PointCustom> {
        static final Codec<ToFloatFunction<TerrainShaper.PointCustom>> WIDE_CODEC = DensityFunction.CODEC
            .flatComapMap(
                TerrainShaper.CoordinateCustom::new,
                value -> value instanceof TerrainShaper.CoordinateCustom coordinateCustom
                    ? DataResult.success(coordinateCustom.function())
                    : DataResult.error("Not a coordinate resolver: " + value)
            );

        public float apply(TerrainShaper.PointCustom pointCustom) {
            return (float)this.function.value().compute(pointCustom.context());
        }

        public TerrainShaper.CoordinateCustom mapAll(DensityFunction.Visitor visitor) {
            return new TerrainShaper.CoordinateCustom(new Holder.Direct<>(this.function.value().mapAll(visitor)));
        }
    }

    public record Point(float continents, float erosion, float ridges, float weirdness) {
    }

    public record PointCustom(DensityFunction.FunctionContext context) {
    }
}

