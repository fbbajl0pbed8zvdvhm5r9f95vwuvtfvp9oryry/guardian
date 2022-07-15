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
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.apache.commons.lang3.mutable.MutableObject;

public interface CubicSpline<C, I extends ToFloatFunction<C>> extends ToFloatFunction<C> {
    @VisibleForDebug
    String parityString();

    CubicSpline<C, I> mapAll(CoordinateVisitor<I> var1);

    static <C, I extends ToFloatFunction<C>> Codec<CubicSpline<C, I>> codec(Codec<I> codec) {
        MutableObject<Codec<CubicSpline<C, I>>> mutableObject = new MutableObject();
        Codec<Point<C, I>> codec2 = RecordCodecBuilder.create((instance) -> {
            RecordCodecBuilder var10001 = Codec.FLOAT.fieldOf("location").forGetter(Point::location);
            Objects.requireNonNull(mutableObject);
            return instance.group(var10001, ExtraCodecs.lazyInitializedCodec(mutableObject::getValue).fieldOf("value").forGetter(Point::value), Codec.FLOAT.fieldOf("derivative").forGetter(Point::derivative)).apply(instance, (Function3)((f, cubicSpline, g) -> {
                record Point<C, I extends ToFloatFunction<C>>(float location, CubicSpline<C, I> value, float derivative) {
                    Point(float f, CubicSpline<C, I> cubicSpline, float g) {
                        this.location = f;
                        this.value = cubicSpline;
                        this.derivative = g;
                    }

                    public float location() {
                        return this.location;
                    }

                    public CubicSpline<C, I> value() {
                        return this.value;
                    }

                    public float derivative() {
                        return this.derivative;
                    }
                }

                return new Point(f, cubicSpline, g);
            }));
        });
        Codec<Multipoint<C, I>> codec3 = RecordCodecBuilder.create((instance) -> {
            return instance.group(codec.fieldOf("coordinate").forGetter(Multipoint::coordinate), ExtraCodecs.nonEmptyList(codec2.listOf()).fieldOf("points").forGetter((multipoint) -> {
                return IntStream.range(0, multipoint.locations.length).mapToObj((i) -> {
                    return new Point(multipoint.locations()[i], (CubicSpline)multipoint.values().get(i), multipoint.derivatives()[i]);
                }).toList();
            })).apply(instance, (BiFunction)((toFloatFunction, list) -> {
                float[] fs = new float[list.size()];
                ImmutableList.Builder<CubicSpline<C, I>> builder = ImmutableList.builder();
                float[] gs = new float[list.size()];

                for(int i = 0; i < list.size(); ++i) {
                    Point<C, I> lvt6 = (Point)list.get(i);
                    fs[i] = lvt6.location();
                    builder.add((Object)lvt6.value());
                    gs[i] = lvt6.derivative();
                }

                return CubicSpline.Multipoint.create(toFloatFunction, fs, builder.build(), gs);
            }));
        });
        mutableObject.setValue(Codec.either(Codec.FLOAT, codec3).xmap((either) -> {
            return (CubicSpline)either.map(Constant::new, (multipoint) -> {
                return multipoint;
            });
        }, (cubicSpline) -> {
            Either var10000;
            if (cubicSpline instanceof Constant<C, I> constant) {
                var10000 = Either.left(constant.value());
            } else {
                var10000 = Either.right((Multipoint)cubicSpline);
            }

            return var10000;
        }));
        return (Codec)mutableObject.getValue();
    }

    static <C, I extends ToFloatFunction<C>> CubicSpline<C, I> constant(float f) {
        return new Constant(f);
    }

    static <C, I extends ToFloatFunction<C>> Builder<C, I> builder(I toFloatFunction) {
        return new Builder(toFloatFunction);
    }

    static <C, I extends ToFloatFunction<C>> Builder<C, I> builder(I toFloatFunction, ToFloatFunction<Float> toFloatFunction2) {
        return new Builder(toFloatFunction, toFloatFunction2);
    }

    @VisibleForDebug
    public static record Constant<C, I extends ToFloatFunction<C>>(float value) implements CubicSpline<C, I> {
        public Constant(float f) {
            this.value = f;
        }

        public float apply(C object) {
            return this.value;
        }

        public String parityString() {
            return String.format(Locale.ROOT, "k=%.3f", this.value);
        }

        public float minValue() {
            return this.value;
        }

        public float maxValue() {
            return this.value;
        }

        public CubicSpline<C, I> mapAll(CoordinateVisitor<I> coordinateVisitor) {
            return this;
        }

        public float value() {
            return this.value;
        }
    }

    public static final class Builder<C, I extends ToFloatFunction<C>> {
        private final I coordinate;
        private final ToFloatFunction<Float> valueTransformer;
        private final FloatList locations;
        private final List<CubicSpline<C, I>> values;
        private final FloatList derivatives;

        protected Builder(I toFloatFunction) {
            this(toFloatFunction, ToFloatFunction.IDENTITY);
        }

        protected Builder(I toFloatFunction, ToFloatFunction<Float> toFloatFunction2) {
            this.locations = new FloatArrayList();
            this.values = Lists.newArrayList();
            this.derivatives = new FloatArrayList();
            this.coordinate = toFloatFunction;
            this.valueTransformer = toFloatFunction2;
        }

        public Builder<C, I> addPoint(float f, float g) {
            return this.addPoint(f, new Constant(this.valueTransformer.apply(g)), 0.0F);
        }

        public Builder<C, I> addPoint(float f, float g, float h) {
            return this.addPoint(f, new Constant(this.valueTransformer.apply(g)), h);
        }

        public Builder<C, I> addPoint(float f, CubicSpline<C, I> cubicSpline) {
            return this.addPoint(f, cubicSpline, 0.0F);
        }

        private Builder<C, I> addPoint(float f, CubicSpline<C, I> cubicSpline, float g) {
            if (!this.locations.isEmpty() && f <= this.locations.getFloat(this.locations.size() - 1)) {
                throw new IllegalArgumentException("Please register points in ascending order");
            } else {
                this.locations.add(f);
                this.values.add(cubicSpline);
                this.derivatives.add(g);
                return this;
            }
        }

        public CubicSpline<C, I> build() {
            if (this.locations.isEmpty()) {
                throw new IllegalStateException("No elements added");
            } else {
                return CubicSpline.Multipoint.create(this.coordinate, this.locations.toFloatArray(), ImmutableList.copyOf((Collection)this.values), this.derivatives.toFloatArray());
            }
        }
    }

    @VisibleForDebug
    public static record Multipoint<C, I extends ToFloatFunction<C>>(I coordinate, float[] locations, List<CubicSpline<C, I>> values, float[] derivatives, float minValue, float maxValue) implements CubicSpline<C, I> {
        public Multipoint(I toFloatFunction, float[] fs, List<CubicSpline<C, I>> list, float[] gs, float f, float g) {
            validateSizes(fs, list, gs);
            this.coordinate = toFloatFunction;
            this.locations = fs;
            this.values = list;
            this.derivatives = gs;
            this.minValue = f;
            this.maxValue = g;
        }

        static <C, I extends ToFloatFunction<C>> Multipoint<C, I> create(I toFloatFunction, float[] fs, List<CubicSpline<C, I>> list, float[] gs) {
            validateSizes(fs, list, gs);
            int i = fs.length - 1;
            float f = Float.POSITIVE_INFINITY;
            float g = Float.NEGATIVE_INFINITY;
            float h = toFloatFunction.minValue();
            float j = toFloatFunction.maxValue();
            float m;
            float p;
            if (h < fs[0]) {
                m = linearExtend(h, fs, ((CubicSpline)list.get(0)).minValue(), gs, 0);
                p = linearExtend(h, fs, ((CubicSpline)list.get(0)).maxValue(), gs, 0);
                f = Math.min(f, Math.min(m, p));
                g = Math.max(g, Math.max(m, p));
            }

            if (j > fs[i]) {
                m = linearExtend(j, fs, ((CubicSpline)list.get(i)).minValue(), gs, i);
                p = linearExtend(j, fs, ((CubicSpline)list.get(i)).maxValue(), gs, i);
                f = Math.min(f, Math.min(m, p));
                g = Math.max(g, Math.max(m, p));
            }

            CubicSpline cubicSpline;
            for(Iterator var31 = list.iterator(); var31.hasNext(); g = Math.max(g, cubicSpline.maxValue())) {
                cubicSpline = (CubicSpline)var31.next();
                f = Math.min(f, cubicSpline.minValue());
            }

            for(int o = 0; o < i; ++o) {
                p = fs[o];
                float q = fs[o + 1];
                float r = q - p;
                CubicSpline<C, I> cubicSpline2 = (CubicSpline)list.get(o);
                CubicSpline<C, I> cubicSpline3 = (CubicSpline)list.get(o + 1);
                float s = cubicSpline2.minValue();
                float t = cubicSpline2.maxValue();
                float u = cubicSpline3.minValue();
                float v = cubicSpline3.maxValue();
                float w = gs[o];
                float x = gs[o + 1];
                if (w != 0.0F || x != 0.0F) {
                    float y = w * r;
                    float z = x * r;
                    float ab = Math.min(s, u);
                    float bb = Math.max(t, v);
                    float cb = y - v + s;
                    float db = y - u + t;
                    float eb = -z + u - t;
                    float fb = -z + v - s;
                    float gb = Math.min(cb, eb);
                    float hb = Math.max(db, fb);
                    f = Math.min(f, ab + 0.25F * gb);
                    g = Math.max(g, bb + 0.25F * hb);
                }
            }

            return new Multipoint(toFloatFunction, fs, list, gs, f, g);
        }

        private static float linearExtend(float f, float[] fs, float g, float[] gs, int i) {
            float h = gs[i];
            return h == 0.0F ? g : g + h * (f - fs[i]);
        }

        private static <C, I extends ToFloatFunction<C>> void validateSizes(float[] fs, List<CubicSpline<C, I>> list, float[] gs) {
            if (fs.length == list.size() && fs.length == gs.length) {
                if (fs.length == 0) {
                    throw new IllegalArgumentException("Cannot create a multipoint spline with no points");
                }
            } else {
                throw new IllegalArgumentException("All lengths must be equal, got: " + fs.length + " " + list.size() + " " + gs.length);
            }
        }

        public float apply(C object) {
            float f = this.coordinate.apply(object);
            int i = findIntervalStart(this.locations, f);
            int j = this.locations.length - 1;
            if (i < 0) {
                return linearExtend(f, this.locations, ((CubicSpline)this.values.get(0)).apply(object), this.derivatives, 0);
            } else if (i == j) {
                return linearExtend(f, this.locations, ((CubicSpline)this.values.get(j)).apply(object), this.derivatives, j);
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

        private static int findIntervalStart(float[] fs, float f) {
            return Mth.binarySearch(0, fs.length, (i) -> {
                return f < fs[i];
            }) - 1;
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

        public CubicSpline<C, I> mapAll(CoordinateVisitor<I> coordinateVisitor) {
            return create((ToFloatFunction)coordinateVisitor.visit(this.coordinate), this.locations, this.values().stream().map((cubicSpline) -> {
                return cubicSpline.mapAll(coordinateVisitor);
            }).toList(), this.derivatives);
        }

        public I coordinate() {
            return this.coordinate;
        }

        public float[] locations() {
            return this.locations;
        }

        public List<CubicSpline<C, I>> values() {
            return this.values;
        }

        public float[] derivatives() {
            return this.derivatives;
        }

        public float minValue() {
            return this.minValue;
        }

        public float maxValue() {
            return this.maxValue;
        }
    }

    public interface CoordinateVisitor<I> {
        I visit(I var1);
    }
}

