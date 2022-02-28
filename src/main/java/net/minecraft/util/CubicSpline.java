package net.minecraft.util;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.apache.commons.lang3.mutable.MutableObject;

public interface CubicSpline<C> extends ToFloatFunction<C> {
    @VisibleForDebug
    String parityString();

    float min();

    float max();

    CubicSpline<C> mapAll(CubicSpline.CoordinateVisitor<C> coordinateVisitor);

    static <C> Codec<CubicSpline<C>> codec(Codec<ToFloatFunction<C>> codec) {
        MutableObject<Codec<CubicSpline<C>>> mutableObject = new MutableObject<>();

        record Point<C>(float location, CubicSpline<C> value, float derivative) {
        }

        Codec<Point<C>> codec2 = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.FLOAT.fieldOf("location").forGetter(Point::location),
                    ExtraCodecs.lazyInitializedCodec(mutableObject::getValue).fieldOf("value").forGetter(Point::value),
                    Codec.FLOAT.fieldOf("derivative").forGetter(Point::derivative)
                )
                .apply(instance, (f, cubicSpline, g) -> new Point<>(f, cubicSpline, g))
        );
        Codec<CubicSpline.Multipoint<C>> codec3 = RecordCodecBuilder.create(
            locations -> locations.group(
                    codec.fieldOf("coordinate").forGetter(CubicSpline.Multipoint::coordinate),
                    ExtraCodecs.nonEmptyList(codec2.listOf())
                        .fieldOf("points")
                        .forGetter(
                            multipoint -> IntStream.range(0, multipoint.locations.length)
                                .mapToObj(i -> new Point<>(multipoint.locations()[i], multipoint.values().get(i), multipoint.derivatives()[i]))
                                .toList()
                        )
                )
                .apply(locations, (coordinate, list) -> {
                    float[] fs = new float[list.size()];
                    ImmutableList.Builder<CubicSpline<C>> builder = ImmutableList.builder();
                    float[] gs = new float[list.size()];

                    for (int i = 0; i < list.size(); i++) {
                        Point<C> point = list.get(i);
                        fs[i] = point.location();
                        builder.add(point.value());
                        gs[i] = point.derivative();
                    }

                    return new CubicSpline.Multipoint<>(coordinate, fs, builder.build(), gs);
                })
        );
        mutableObject.setValue(
            Codec.either(Codec.FLOAT, codec3)
                .xmap(
                    either -> either.map(CubicSpline.Constant::new, multipoint -> multipoint),
                    cubicSpline -> cubicSpline instanceof CubicSpline.Constant<C> constant
                        ? Either.left(constant.value())
                        : Either.right((CubicSpline.Multipoint<C>)cubicSpline)
                )
        );
        return mutableObject.getValue();
    }

    static <C> CubicSpline<C> constant(float value) {
        return new CubicSpline.Constant<>(value);
    }

    static <C> CubicSpline.Builder<C> builder(ToFloatFunction<C> coordinate) {
        return new CubicSpline.Builder<>(coordinate);
    }

    static <C> CubicSpline.Builder<C> builder(ToFloatFunction<C> coordinate, ToFloatFunction<Float> valueTransformer) {
        return new CubicSpline.Builder<>(coordinate, valueTransformer);
    }

    final class Builder<C> {
        private final ToFloatFunction<C> coordinate;
        private final ToFloatFunction<Float> valueTransformer;
        private final FloatList locations = new FloatArrayList();
        private final List<CubicSpline<C>> values = Lists.newArrayList();
        private final FloatList derivatives = new FloatArrayList();

        protected Builder(ToFloatFunction<C> coordinate) {
            this(coordinate, float_ -> float_);
        }

        protected Builder(ToFloatFunction<C> coordinate, ToFloatFunction<Float> valueTransformer) {
            this.coordinate = coordinate;
            this.valueTransformer = valueTransformer;
        }

        public CubicSpline.Builder<C> addPoint(float location, float value, float derivative) {
            return this.addPoint(location, new CubicSpline.Constant<>(this.valueTransformer.apply(value)), derivative);
        }

        public CubicSpline.Builder<C> addPoint(float location, CubicSpline<C> value, float derivative) {
            if (!this.locations.isEmpty() && location <= this.locations.getFloat(this.locations.size() - 1)) {
                throw new IllegalArgumentException("Please register points in ascending order");
            }

            this.locations.add(location);
            this.values.add(value);
            this.derivatives.add(derivative);
            return this;
        }

        public CubicSpline<C> build() {
            if (this.locations.isEmpty()) {
                throw new IllegalStateException("No elements added");
            } else {
                return new CubicSpline.Multipoint<>(
                    this.coordinate, this.locations.toFloatArray(), ImmutableList.copyOf(this.values), this.derivatives.toFloatArray()
                );
            }
        }
    }

    @VisibleForDebug
    record Constant<C>(float value) implements CubicSpline<C> {
        @Override
        public float apply(C object) {
            return this.value;
        }

        @Override
        public String parityString() {
            return String.format("k=%.3f", this.value);
        }

        @Override
        public float min() {
            return this.value;
        }

        @Override
        public float max() {
            return this.value;
        }

        @Override
        public CubicSpline<C> mapAll(CubicSpline.CoordinateVisitor<C> coordinateVisitor) {
            return this;
        }
    }

    interface CoordinateVisitor<C> {
        ToFloatFunction<C> visit(ToFloatFunction<C> toFloatFunction);
    }

    @VisibleForDebug
    record Multipoint<C>(ToFloatFunction<C> coordinate, float[] locations, List<CubicSpline<C>> values, float[] derivatives) implements CubicSpline<C> {
        public Multipoint(ToFloatFunction<C> coordinate, float[] locations, List<CubicSpline<C>> values, float[] derivatives) {
            if (locations.length == values.size() && locations.length == derivatives.length) {
                this.coordinate = coordinate;
                this.locations = locations;
                this.values = values;
                this.derivatives = derivatives;
            } else {
                throw new IllegalArgumentException("All lengths must be equal, got: " + locations.length + " " + values.size() + " " + derivatives.length);
            }
        }

        @Override
        public float apply(C object) {
            float f = this.coordinate.apply(object);
            int i = Mth.binarySearch(0, this.locations.length, ix -> f < this.locations[ix]) - 1;
            int j = this.locations.length - 1;
            if (i < 0) {
                return this.values.get(0).apply(object) + this.derivatives[0] * (f - this.locations[0]);
            }

            if (i == j) {
                return this.values.get(j).apply(object) + this.derivatives[j] * (f - this.locations[j]);
            }

            float g = this.locations[i];
            float h = this.locations[i + 1];
            float k = (f - g) / (h - g);
            ToFloatFunction<C> toFloatFunction = this.values.get(i);
            ToFloatFunction<C> toFloatFunction2 = this.values.get(i + 1);
            float l = this.derivatives[i];
            float m = this.derivatives[i + 1];
            float n = toFloatFunction.apply(object);
            float o = toFloatFunction2.apply(object);
            float p = l * (h - g) - (o - n);
            float q = -m * (h - g) + (o - n);
            return Mth.lerp(k, n, o) + k * (1.0F - k) * Mth.lerp(k, p, q);
        }

        @VisibleForTesting
        @Override
        public String parityString() {
            return "Spline{coordinate="
                + this.coordinate
                + ", locations="
                + this.toString(this.locations)
                + ", derivatives="
                + this.toString(this.derivatives)
                + ", values="
                + this.values.stream().map(CubicSpline::parityString).collect(Collectors.joining(", ", "[", "]"))
                + "}";
        }

        private String toString(float[] fs) {
            return "["
                + IntStream.range(0, fs.length).mapToDouble(i -> fs[i]).mapToObj(d -> String.format(Locale.ROOT, "%.3f", d)).collect(Collectors.joining(", "))
                + "]";
        }

        @Override
        public float min() {
            return (float)this.values().stream().mapToDouble(CubicSpline::min).min().orElseThrow();
        }

        @Override
        public float max() {
            return (float)this.values().stream().mapToDouble(CubicSpline::max).max().orElseThrow();
        }

        @Override
        public CubicSpline<C> mapAll(CubicSpline.CoordinateVisitor<C> coordinateVisitor) {
            return new CubicSpline.Multipoint<>(
                coordinateVisitor.visit(this.coordinate),
                this.locations,
                this.values().stream().map(cubicSpline -> cubicSpline.mapAll(coordinateVisitor)).toList(),
                this.derivatives
            );
        }
    }
}

