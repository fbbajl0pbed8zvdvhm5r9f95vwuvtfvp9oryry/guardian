package net.minecraft.util;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.floats.FloatList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.apache.commons.lang3.mutable.MutableObject;

public interface CubicSpline<C> extends ToFloatFunction<C> {
    @VisibleForDebug
    String parityString();

    float min();

    float max();

    CubicSpline<C> mapAll(CoordinateVisitor<C> var1);

    static <C> Codec<CubicSpline<C>> codec(Codec<ToFloatFunction<C>> codec) {
        MutableObject<Codec<CubicSpline<C>>> mutableObject = new MutableObject();
        Codec<Point<C>> codec2 = RecordCodecBuilder.create((instance) -> {
            RecordCodecBuilder var10001 = Codec.FLOAT.fieldOf("location").forGetter(Point::location);
            Objects.requireNonNull(mutableObject);
            return instance.group(var10001, ExtraCodecs.lazyInitializedCodec(mutableObject::getValue).fieldOf("value").forGetter(Point::value), Codec.FLOAT.fieldOf("derivative").forGetter(Point::derivative)).apply(instance, (Function3)((f, cubicSpline, g) -> {
                record Point<C>(float location, CubicSpline<C> value, float derivative) {
                    Point(float f, CubicSpline<C> cubicSpline, float g) {
                        this.location = f;
                        this.value = cubicSpline;
                        this.derivative = g;
                    }

                    public float location() {
                        return this.location;
                    }

                    public CubicSpline<C> value() {
                        return this.value;
                    }

                    public float derivative() {
                        return this.derivative;
                    }
                }

                return new Point(f, cubicSpline, g);
            }));
        });
        Codec<Multipoint<C>> codec3 = RecordCodecBuilder.create((instance) -> {
            return instance.group(codec.fieldOf("coordinate").forGetter(Multipoint::coordinate), ExtraCodecs.nonEmptyList(codec2.listOf()).fieldOf("points").forGetter((multipoint) -> {
                return IntStream.range(0, multipoint.locations.length).mapToObj((i) -> {
                    return new Point(multipoint.locations()[i], (CubicSpline)multipoint.values().get(i), multipoint.derivatives()[i]);
                }).toList();
            })).apply(instance, (BiFunction)((toFloatFunction, list) -> {
                float[] fs = new float[list.size()];
                ImmutableList.Builder<CubicSpline<C>> builder = ImmutableList.builder();
                float[] gs = new float[list.size()];

                for(int i = 0; i < list.size(); ++i) {
                    Point<C> lvt6 = (Point)list.get(i);
                    fs[i] = lvt6.location();
                    builder.add((Object)lvt6.value());
                    gs[i] = lvt6.derivative();
                }

                return new Multipoint(toFloatFunction, fs, builder.build(), gs);
            }));
        });
        mutableObject.setValue(Codec.either(Codec.FLOAT, codec3).xmap((either) -> {
            return (CubicSpline)either.map(Constant::new, (multipoint) -> {
                return multipoint;
            });
        }, (cubicSpline) -> {
            Either var10000;
            if (cubicSpline instanceof Constant<C> constant) {
                var10000 = Either.left(constant.value());
            } else {
                var10000 = Either.right((Multipoint)cubicSpline);
            }

            return var10000;
        }));
        return (Codec)mutableObject.getValue();
    }

    static <C> CubicSpline<C> constant(float f) {
        return new Constant(f);
    }

    static <C> Builder<C> builder(ToFloatFunction<C> toFloatFunction) {
        return new Builder(toFloatFunction);
    }

    static <C> Builder<C> builder(ToFloatFunction<C> toFloatFunction, ToFloatFunction<Float> toFloatFunction2) {
        return new Builder(toFloatFunction, toFloatFunction2);
    }

    @VisibleForDebug
    public static record Constant<C>(float value) implements CubicSpline<C> {
        public Constant(float f) {
            this.value = f;
        }

        public float apply(C object) {
            return this.value;
        }

        public String parityString() {
            return String.format("k=%.3f", this.value);
        }

        public float min() {
            return this.value;
        }

        public float max() {
            return this.value;
        }

        public CubicSpline<C> mapAll(CoordinateVisitor<C> coordinateVisitor) {
            return this;
        }

        public float value() {
            return this.value;
        }
    }

    public static final class Builder<C> {
        private final ToFloatFunction<C> coordinate;
        private final ToFloatFunction<Float> valueTransformer;
        private final FloatList locations;
        private final List<CubicSpline<C>> values;
        private final FloatList derivatives;

        protected Builder(ToFloatFunction<C> toFloatFunction) {
            this(toFloatFunction, (float_) -> {
                return float_;
            });
        }

        protected Builder(ToFloatFunction<C> toFloatFunction, ToFloatFunction<Float> toFloatFunction2) {
            this.locations = new FloatArrayList();
            this.values = Lists.newArrayList();
            this.derivatives = new FloatArrayList();
            this.coordinate = toFloatFunction;
            this.valueTransformer = toFloatFunction2;
        }

        public Builder<C> addPoint(float f, float g, float h) {
            return this.addPoint(f, new Constant(this.valueTransformer.apply(g)), h);
        }

        public Builder<C> addPoint(float f, CubicSpline<C> cubicSpline, float g) {
            if (!this.locations.isEmpty() && f <= this.locations.getFloat(this.locations.size() - 1)) {
                throw new IllegalArgumentException("Please register points in ascending order");
            } else {
                this.locations.add(f);
                this.values.add(cubicSpline);
                this.derivatives.add(g);
                return this;
            }
        }

        public CubicSpline<C> build() {
            if (this.locations.isEmpty()) {
                throw new IllegalStateException("No elements added");
            } else {
                return new Multipoint(this.coordinate, this.locations.toFloatArray(), ImmutableList.copyOf((Collection)this.values), this.derivatives.toFloatArray());
            }
        }
    }

    @VisibleForDebug
    public static record Multipoint<C>(ToFloatFunction<C> coordinate, float[] locations, List<CubicSpline<C>> values, float[] derivatives) implements CubicSpline<C> {
        public Multipoint(ToFloatFunction<C> toFloatFunction, float[] fs, List<CubicSpline<C>> list, float[] gs) {
            if (fs.length == list.size() && fs.length == gs.length) {
                this.coordinate = toFloatFunction;
                this.locations = fs;
                this.values = list;
                this.derivatives = gs;
            } else {
                throw new IllegalArgumentException("All lengths must be equal, got: " + fs.length + " " + list.size() + " " + gs.length);
            }
        }

        public float apply(C object) {
            float f = this.coordinate.apply(object);
            int i = Mth.binarySearch(0, this.locations.length, (ix) -> {
                return f < this.locations[ix];
            }) - 1;
            int j = this.locations.length - 1;
            if (i < 0) {
                return ((CubicSpline)this.values.get(0)).apply(object) + this.derivatives[0] * (f - this.locations[0]);
            } else if (i == j) {
                return ((CubicSpline)this.values.get(j)).apply(object) + this.derivatives[j] * (f - this.locations[j]);
            } else {
                float g = this.locations[i];
                float h = this.locations[i + 1];
                float k = (f - g) / (h - g);
                ToFloatFunction<C> toFloatFunction = (ToFloatFunction)this.values.get(i);
                ToFloatFunction<C> toFloatFunction2 = (ToFloatFunction)this.values.get(i + 1);
                float l = this.derivatives[i];
                float m = this.derivatives[i + 1];
                float n = toFloatFunction.apply(object);
                float o = toFloatFunction2.apply(object);
                float p = l * (h - g) - (o - n);
                float q = -m * (h - g) + (o - n);
                float r = Mth.lerp(k, n, o) + k * (1.0F - k) * Mth.lerp(k, p, q);
                return r;
            }
        }

        @VisibleForTesting
        public String parityString() {
            ToFloatFunction var10000 = this.coordinate;
            return "Spline{coordinate=" + var10000 + ", locations=" + this.toString(this.locations) + ", derivatives=" + this.toString(this.derivatives) + ", values=" + (String)this.values.stream().map(CubicSpline::parityString).collect(Collectors.joining(", ", "[", "]")) + "}";
        }

        private String toString(float[] fs) {
            Stream var10000 = IntStream.range(0, fs.length).mapToDouble((i) -> {
                return (double)fs[i];
            }).mapToObj((d) -> {
                return String.format(Locale.ROOT, "%.3f", d);
            });
            return "[" + (String)var10000.collect(Collectors.joining(", ")) + "]";
        }

        public float min() {
            return (float)this.values().stream().mapToDouble(CubicSpline::min).min().orElseThrow();
        }

        public float max() {
            return (float)this.values().stream().mapToDouble(CubicSpline::max).max().orElseThrow();
        }

        public CubicSpline<C> mapAll(CoordinateVisitor<C> coordinateVisitor) {
            return new Multipoint(coordinateVisitor.visit(this.coordinate), this.locations, this.values().stream().map((cubicSpline) -> {
                return cubicSpline.mapAll(coordinateVisitor);
            }).toList(), this.derivatives);
        }

        public ToFloatFunction<C> coordinate() {
            return this.coordinate;
        }

        public float[] locations() {
            return this.locations;
        }

        public List<CubicSpline<C>> values() {
            return this.values;
        }

        public float[] derivatives() {
            return this.derivatives;
        }
    }

    public interface CoordinateVisitor<C> {
        ToFloatFunction<C> visit(ToFloatFunction<C> var1);
    }
}

