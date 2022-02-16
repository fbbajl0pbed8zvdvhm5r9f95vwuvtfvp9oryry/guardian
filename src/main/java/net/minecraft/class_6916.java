package net.minecraft;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.doubles.Double2DoubleFunction;
import java.util.Arrays;
import net.minecraft.util.function.ToFloatFunction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.DoublePerlinNoiseSampler;
import net.minecraft.util.math.noise.SimplexNoiseSampler;
import net.minecraft.world.biome.source.TheEndBiomeSource;
import net.minecraft.world.biome.source.util.VanillaTerrainParameters;
import net.minecraft.world.gen.chunk.GenerationShapeConfig;
import net.minecraft.world.gen.random.AbstractRandom;
import net.minecraft.world.gen.random.AtomicSimpleRandom;
import org.slf4j.Logger;

public final class class_6916 {
    private class_6916() {
    }

    public static class_6910 method_40483(class_6910 lvt0) {
        return new class_6916.class_6927(class_6916.class_6927.class_6928.INTERPOLATED, lvt0);
    }

    public static class_6910 method_40499(class_6910 lvt0) {
        return new class_6916.class_6927(class_6916.class_6927.class_6928.FLAT_CACHE, lvt0);
    }

    public static class_6910 method_40504(class_6910 lvt0) {
        return new class_6916.class_6927(class_6916.class_6927.class_6928.CACHE2D, lvt0);
    }

    public static class_6910 method_40507(class_6910 lvt0) {
        return new class_6916.class_6927(class_6916.class_6927.class_6928.CACHE_ONCE, lvt0);
    }

    public static class_6910 method_40510(class_6910 lvt0) {
        return new class_6916.class_6927(class_6916.class_6927.class_6928.CACHE_ALL_IN_CELL, lvt0);
    }

    public static class_6910 method_40497(DoublePerlinNoiseSampler doublePerlinNoiseSampler, @Deprecated double d, double e, double f, double g) {
        return method_40484(new class_6916.class_6931(doublePerlinNoiseSampler, d, e), f, g);
    }

    public static class_6910 method_40496(DoublePerlinNoiseSampler doublePerlinNoiseSampler, double d, double e, double f) {
        return method_40484(new class_6916.class_6931(doublePerlinNoiseSampler, 1.0, d), e, f);
    }

    public static class_6910 method_40495(DoublePerlinNoiseSampler doublePerlinNoiseSampler, double d, double e) {
        return method_40484(new class_6916.class_6931(doublePerlinNoiseSampler, 1.0, 1.0), d, e);
    }

    public static class_6910 method_40487(class_6910 lvt0, class_6910 lvt1, double d, DoublePerlinNoiseSampler doublePerlinNoiseSampler) {
        return new class_6916.class_6940(lvt0, method_40479(), lvt1, d, 0.0, doublePerlinNoiseSampler);
    }

    public static class_6910 method_40493(DoublePerlinNoiseSampler doublePerlinNoiseSampler) {
        return new class_6916.class_6931(doublePerlinNoiseSampler);
    }

    public static class_6910 method_40502(DoublePerlinNoiseSampler doublePerlinNoiseSampler, double d, double e) {
        return new class_6916.class_6931(doublePerlinNoiseSampler, d, e);
    }

    public static class_6910 method_40494(DoublePerlinNoiseSampler doublePerlinNoiseSampler, double d) {
        return new class_6916.class_6931(doublePerlinNoiseSampler, d);
    }

    public static class_6910 method_40485(class_6910 lvt0, double d, double e, class_6910 lvt5, class_6910 lvt6) {
        return new class_6916.class_6933(lvt0, d, e, lvt5, lvt6);
    }

    public static class_6910 method_40501(DoublePerlinNoiseSampler doublePerlinNoiseSampler) {
        return new class_6916.class_6937(doublePerlinNoiseSampler);
    }

    public static class_6910 method_40506(DoublePerlinNoiseSampler doublePerlinNoiseSampler) {
        return new class_6916.class_6938(doublePerlinNoiseSampler);
    }

    public static class_6910 method_40509(DoublePerlinNoiseSampler doublePerlinNoiseSampler) {
        return new class_6916.class_6934(doublePerlinNoiseSampler);
    }

    public static class_6910 method_40511(DoublePerlinNoiseSampler doublePerlinNoiseSampler) {
        return new class_6916.class_6935(doublePerlinNoiseSampler);
    }

    public static class_6910 method_40513(DoublePerlinNoiseSampler doublePerlinNoiseSampler) {
        return new class_6916.class_6936(doublePerlinNoiseSampler);
    }

    public static class_6910 method_40512(class_6910 lvt0) {
        return new class_6916.class_6920(lvt0);
    }

    public static class_6910 method_40482(long l) {
        return new class_6916.class_6924(l);
    }

    public static class_6910 method_40491(
        class_6910 lvt0, DoublePerlinNoiseSampler doublePerlinNoiseSampler, Double2DoubleFunction double2DoubleFunction, double d
    ) {
        return new class_6916.class_6944(lvt0, doublePerlinNoiseSampler, double2DoubleFunction, d);
    }

    public static class_6910 method_40492(GenerationShapeConfig generationShapeConfig, class_6910 lvt1) {
        return new class_6916.class_6941(generationShapeConfig, lvt1);
    }

    public static class_6910 method_40486(class_6910 lvt0, class_6910 lvt1) {
        return class_6916.class_6917.method_40515(class_6916.class_6917.class_6918.ADD, lvt0, lvt1);
    }

    public static class_6910 method_40500(class_6910 lvt0, class_6910 lvt1) {
        return class_6916.class_6917.method_40515(class_6916.class_6917.class_6918.MUL, lvt0, lvt1);
    }

    public static class_6910 method_40505(class_6910 lvt0, class_6910 lvt1) {
        return class_6916.class_6917.method_40515(class_6916.class_6917.class_6918.MIN, lvt0, lvt1);
    }

    public static class_6910 method_40508(class_6910 lvt0, class_6910 lvt1) {
        return class_6916.class_6917.method_40515(class_6916.class_6917.class_6918.MAX, lvt0, lvt1);
    }

    public static class_6910 method_40489(
        class_6910 lvt0, class_6910 lvt1, class_6910 lvt2, ToFloatFunction<VanillaTerrainParameters.NoisePoint> toFloatFunction, double d, double e
    ) {
        return new class_6916.class_6942(lvt0, lvt1, lvt2, toFloatFunction, d, e);
    }

    public static class_6910 method_40479() {
        return class_6916.class_6923.field_36553;
    }

    public static class_6910 method_40480(double d) {
        return new class_6916.class_6923(d);
    }

    public static class_6910 method_40481(int i, int j, double d, double e) {
        return new class_6916.class_6945(i, j, d, e);
    }

    protected static class_6910 method_40490(class_6910 lvt0, class_6916.class_6925.class_6926 enum_) {
        return new class_6916.class_6925(enum_, lvt0, 0.0, 0.0).method_40469(lvt0x -> lvt0x);
    }

    private static class_6910 method_40484(class_6910 lvt0, double d, double e) {
        double f = (d + e) * 0.5;
        double g = (e - d) * 0.5;
        return method_40486(method_40480(f), method_40500(method_40480(g), lvt0));
    }

    public static class_6910 method_40498() {
        return class_6916.class_6919.INSTANCE;
    }

    public static class_6910 method_40503() {
        return class_6916.class_6921.INSTANCE;
    }

    public static class_6910 method_40488(class_6910 lvt0, class_6910 lvt1, class_6910 lvt2) {
        class_6910 lvt3 = method_40507(lvt0);
        class_6910 lvt4 = method_40486(method_40500(lvt3, method_40480(-1.0)), method_40480(1.0));
        return method_40486(method_40500(lvt1, lvt4), method_40500(lvt2, lvt3));
    }

    record class_6917(class_6916.class_6917.class_6918 type, class_6910 f1, class_6910 f2, double minValue, double maxValue) implements class_6910 {
        private static final Logger field_36543 = LogUtils.getLogger();

        public static class_6910 method_40515(class_6916.class_6917.class_6918 enum_, class_6910 lvt1, class_6910 lvt2) {
            double d = lvt1.minValue();
            double e = lvt2.minValue();
            double f = lvt1.maxValue();
            double g = lvt2.maxValue();
            if (enum_ == class_6916.class_6917.class_6918.MIN || enum_ == class_6916.class_6917.class_6918.MAX) {
                boolean bl = d >= g;
                boolean bl2 = e >= f;
                if (bl || bl2) {
                    field_36543.warn("Creating a " + enum_ + " function between two non-overlapping inputs: " + lvt1 + " and " + lvt2);
                    if (enum_ == class_6916.class_6917.class_6918.MIN) {
                        return bl2 ? lvt1 : lvt2;
                    } else {
                        return bl2 ? lvt2 : lvt1;
                    }
                }
            }
            double h = switch (enum_) {
                case ADD -> d + e;
                case MAX -> Math.max(d, e);
                case MIN -> Math.min(d, e);
                case MUL -> d > 0.0 && e > 0.0 ? d * e : (f < 0.0 && g < 0.0 ? f * g : Math.min(d * g, f * e));
            };

            double i = switch (enum_) {
                case ADD -> f + g;
                case MAX -> Math.max(f, g);
                case MIN -> Math.min(f, g);
                case MUL -> d > 0.0 && e > 0.0 ? f * g : (f < 0.0 && g < 0.0 ? d * e : Math.max(d * e, f * g));
            };
            if (enum_ == class_6916.class_6917.class_6918.MUL || enum_ == class_6916.class_6917.class_6918.ADD) {
                if (lvt1 instanceof class_6916.class_6923 record) {
                    return new class_6916.class_6929(
                        enum_ == class_6916.class_6917.class_6918.ADD ? class_6916.class_6929.class_6930.ADD : class_6916.class_6929.class_6930.MUL,
                        lvt2,
                        h,
                        i,
                        record.value
                    );
                }

                if (lvt2 instanceof class_6916.class_6923 record2) {
                    return new class_6916.class_6929(
                        enum_ == class_6916.class_6917.class_6918.ADD ? class_6916.class_6929.class_6930.ADD : class_6916.class_6929.class_6930.MUL,
                        lvt1,
                        h,
                        i,
                        record2.value
                    );
                }
            }

            return new class_6916.class_6917(enum_, lvt1, lvt2, h, i);
        }

        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            double d = this.f1.method_40464(lvt1);

            return switch (this.type) {
                case ADD -> d + this.f2.method_40464(lvt1);
                case MAX -> d > this.f2.maxValue() ? d : Math.max(d, this.f2.method_40464(lvt1));
                case MIN -> d < this.f2.minValue() ? d : Math.min(d, this.f2.method_40464(lvt1));
                case MUL -> d == 0.0 ? 0.0 : d * this.f2.method_40464(lvt1);
            };
        }

        @Override
        public void method_40470(double[] ds, class_6910.class_6911 lvt2) {
            this.f1.method_40470(ds, lvt2);
            switch (this.type) {
                case ADD:
                    double[] es = new double[ds.length];
                    this.f2.method_40470(es, lvt2);

                    for (int i = 0; i < ds.length; i++) {
                        ds[i] += es[i];
                    }
                    break;
                case MAX:
                    double g = this.f2.maxValue();

                    for (int l = 0; l < ds.length; l++) {
                        double h = ds[l];
                        ds[l] = h > g ? h : Math.max(h, this.f2.method_40464(lvt2.method_40477(l)));
                    }
                    break;
                case MIN:
                    double e = this.f2.minValue();

                    for (int k = 0; k < ds.length; k++) {
                        double f = ds[k];
                        ds[k] = f < e ? f : Math.min(f, this.f2.method_40464(lvt2.method_40477(k)));
                    }
                    break;
                case MUL:
                    for (int j = 0; j < ds.length; j++) {
                        double d = ds[j];
                        ds[j] = d == 0.0 ? 0.0 : d * this.f2.method_40464(lvt2.method_40477(j));
                    }
            }
        }

        @Override
        public class_6910 method_40469(class_6910.class_6915 function) {
            return function.apply(method_40515(this.type, this.f1.method_40469(function), this.f2.method_40469(function)));
        }

        enum class_6918 {
            ADD,
            MUL,
            MIN,
            MAX;
        }
    }

    protected enum class_6919 implements class_6910.class_6913 {
        INSTANCE;

        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            return 1.0;
        }

        @Override
        public void method_40470(double[] ds, class_6910.class_6911 lvt2) {
            Arrays.fill(ds, 1.0);
        }

        @Override
        public double minValue() {
            return 1.0;
        }

        @Override
        public double maxValue() {
            return 1.0;
        }
    }

    record class_6920(class_6910 input) implements class_6916.class_6943 {
        @Override
        public double method_40518(class_6910.class_6912 lvt1, double d) {
            return lvt1.getBlender().method_39338(lvt1, d);
        }

        @Override
        public class_6910 method_40469(class_6910.class_6915 function) {
            return function.apply(new class_6916.class_6920(this.input.method_40469(function)));
        }

        @Override
        public double minValue() {
            return Double.NEGATIVE_INFINITY;
        }

        @Override
        public double maxValue() {
            return Double.POSITIVE_INFINITY;
        }
    }

    protected enum class_6921 implements class_6910.class_6913 {
        INSTANCE;

        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            return 0.0;
        }

        @Override
        public void method_40470(double[] ds, class_6910.class_6911 lvt2) {
            Arrays.fill(ds, 0.0);
        }

        @Override
        public double minValue() {
            return 0.0;
        }

        @Override
        public double maxValue() {
            return 0.0;
        }
    }

    protected record class_6922(class_6910 input, double minValue, double maxValue) implements class_6916.class_6932 {
        @Override
        public double method_40520(double d) {
            return MathHelper.clamp(d, this.minValue, this.maxValue);
        }

        @Override
        public class_6910 method_40469(class_6910.class_6915 function) {
            return new class_6916.class_6922(this.input.method_40469(function), this.minValue, this.maxValue);
        }
    }

    record class_6923(double value) implements class_6910.class_6913 {
        static final class_6916.class_6923 field_36553 = new class_6916.class_6923(0.0);

        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            return this.value;
        }

        @Override
        public void method_40470(double[] ds, class_6910.class_6911 lvt2) {
            Arrays.fill(ds, this.value);
        }

        @Override
        public double minValue() {
            return this.value;
        }

        @Override
        public double maxValue() {
            return this.value;
        }
    }

    static final class class_6924 implements class_6910.class_6913 {
        final SimplexNoiseSampler field_36554;

        public class_6924(long l) {
            AbstractRandom abstractRandom = new AtomicSimpleRandom(l);
            abstractRandom.skip(17292);
            this.field_36554 = new SimplexNoiseSampler(abstractRandom);
        }

        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            return (TheEndBiomeSource.getNoiseAt(this.field_36554, lvt1.blockX() / 8, lvt1.blockZ() / 8) - 8.0) / 128.0;
        }

        @Override
        public double minValue() {
            return -0.84375;
        }

        @Override
        public double maxValue() {
            return 0.5625;
        }
    }

    protected record class_6925(class_6916.class_6925.class_6926 type, class_6910 input, double minValue, double maxValue) implements class_6916.class_6932 {
        private static double method_40521(class_6916.class_6925.class_6926 enum_, double d) {
            return switch (enum_) {
                case ABS -> Math.abs(d);
                case SQUARE -> d * d;
                case CUBE -> d * d * d;
                case HALF_NEGATIVE -> d > 0.0 ? d : d * 0.5;
                case QUARTER_NEGATIVE -> d > 0.0 ? d : d * 0.25;
                case SQUEEZE -> {
                    double e = MathHelper.clamp(d, -1.0, 1.0);
                    yield e / 2.0 - e * e * e / 24.0;
                }
            };
        }

        @Override
        public double method_40520(double d) {
            return method_40521(this.type, d);
        }

        @Override
        public class_6910 method_40469(class_6910.class_6915 function) {
            class_6910 lvt2 = this.input.method_40469(function);
            double d = lvt2.minValue();
            double e = method_40521(this.type, d);
            double f = method_40521(this.type, lvt2.maxValue());
            return this.type != class_6916.class_6925.class_6926.ABS && this.type != class_6916.class_6925.class_6926.SQUARE
                ? new class_6916.class_6925(this.type, lvt2, e, f)
                : new class_6916.class_6925(this.type, lvt2, Math.max(0.0, d), Math.max(e, f));
        }

        enum class_6926 {
            ABS,
            SQUARE,
            CUBE,
            HALF_NEGATIVE,
            QUARTER_NEGATIVE,
            SQUEEZE;
        }
    }

    protected record class_6927(class_6916.class_6927.class_6928 type, class_6910 function) implements class_6910 {
        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            return this.function.method_40464(lvt1);
        }

        @Override
        public void method_40470(double[] ds, class_6910.class_6911 lvt2) {
            this.function.method_40470(ds, lvt2);
        }

        @Override
        public class_6910 method_40469(class_6910.class_6915 function) {
            return function.apply(new class_6916.class_6927(this.type, this.function.method_40469(function)));
        }

        @Override
        public double minValue() {
            return this.function.minValue();
        }

        @Override
        public double maxValue() {
            return this.function.maxValue();
        }

        enum class_6928 {
            INTERPOLATED,
            FLAT_CACHE,
            CACHE2D,
            CACHE_ONCE,
            CACHE_ALL_IN_CELL;
        }
    }

    record class_6929(class_6916.class_6929.class_6930 type, class_6910 input, double minValue, double maxValue, double argument)
        implements class_6916.class_6932 {
        @Override
        public double method_40520(double d) {
            return switch (this.type) {
                case MUL -> d * this.argument;
                case ADD -> d + this.argument;
            };
        }

        @Override
        public class_6910 method_40469(class_6910.class_6915 function) {
            class_6910 lvt2 = this.input.method_40469(function);
            double d = lvt2.minValue();
            double e = lvt2.maxValue();
            double f;
            double g;
            if (this.type == class_6916.class_6929.class_6930.ADD) {
                f = d + this.argument;
                g = e + this.argument;
            } else if (this.argument >= 0.0) {
                f = d * this.argument;
                g = e * this.argument;
            } else {
                f = e * this.argument;
                g = d * this.argument;
            }

            return new class_6916.class_6929(this.type, lvt2, f, g, this.argument);
        }

        enum class_6930 {
            MUL,
            ADD;
        }
    }

    record class_6931(DoublePerlinNoiseSampler noise, @Deprecated double xzScale, double yScale) implements class_6910.class_6913 {
        public class_6931(DoublePerlinNoiseSampler doublePerlinNoiseSampler, double d) {
            this(doublePerlinNoiseSampler, 1.0, d);
        }

        public class_6931(DoublePerlinNoiseSampler doublePerlinNoiseSampler) {
            this(doublePerlinNoiseSampler, 1.0, 1.0);
        }

        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            return this.noise.sample(lvt1.blockX() * this.xzScale, lvt1.blockY() * this.yScale, lvt1.blockZ() * this.xzScale);
        }

        @Override
        public double minValue() {
            return -this.maxValue();
        }

        @Override
        public double maxValue() {
            return this.noise.method_40554();
        }
    }

    interface class_6932 extends class_6910 {
        class_6910 input();

        @Override
        default double method_40464(class_6910.class_6912 lvt1) {
            return this.method_40520(this.input().method_40464(lvt1));
        }

        @Override
        default void method_40470(double[] ds, class_6910.class_6911 lvt2) {
            this.input().method_40470(ds, lvt2);

            for (int i = 0; i < ds.length; i++) {
                ds[i] = this.method_40520(ds[i]);
            }
        }

        double method_40520(double d);
    }

    record class_6933(class_6910 input, double minInclusive, double maxExclusive, class_6910 whenInRange, class_6910 whenOutOfRange) implements class_6910 {
        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            double d = this.input.method_40464(lvt1);
            return d >= this.minInclusive && d < this.maxExclusive ? this.whenInRange.method_40464(lvt1) : this.whenOutOfRange.method_40464(lvt1);
        }

        @Override
        public void method_40470(double[] ds, class_6910.class_6911 lvt2) {
            this.input.method_40470(ds, lvt2);

            for (int i = 0; i < ds.length; i++) {
                double d = ds[i];
                if (d >= this.minInclusive && d < this.maxExclusive) {
                    ds[i] = this.whenInRange.method_40464(lvt2.method_40477(i));
                } else {
                    ds[i] = this.whenOutOfRange.method_40464(lvt2.method_40477(i));
                }
            }
        }

        @Override
        public class_6910 method_40469(class_6910.class_6915 function) {
            return function.apply(
                new class_6916.class_6933(
                    this.input.method_40469(function),
                    this.minInclusive,
                    this.maxExclusive,
                    this.whenInRange.method_40469(function),
                    this.whenOutOfRange.method_40469(function)
                )
            );
        }

        @Override
        public double minValue() {
            return Math.min(this.whenInRange.minValue(), this.whenOutOfRange.minValue());
        }

        @Override
        public double maxValue() {
            return Math.max(this.whenInRange.maxValue(), this.whenOutOfRange.maxValue());
        }
    }

    record class_6934(DoublePerlinNoiseSampler offsetNoise) implements class_6916.class_6939 {
        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            return this.method_40525(lvt1.blockX(), lvt1.blockY(), lvt1.blockZ());
        }
    }

    record class_6935(DoublePerlinNoiseSampler offsetNoise) implements class_6916.class_6939 {
        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            return this.method_40525(lvt1.blockY(), lvt1.blockZ(), lvt1.blockX());
        }
    }

    record class_6936(DoublePerlinNoiseSampler offsetNoise) implements class_6916.class_6939 {
        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            return this.method_40525(lvt1.blockZ(), lvt1.blockX(), lvt1.blockY());
        }
    }

    record class_6937(DoublePerlinNoiseSampler offsetNoise) implements class_6916.class_6939 {
        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            return this.method_40525(lvt1.blockX(), 0.0, lvt1.blockZ());
        }
    }

    record class_6938(DoublePerlinNoiseSampler offsetNoise) implements class_6916.class_6939 {
        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            return this.method_40525(lvt1.blockZ(), lvt1.blockX(), 0.0);
        }
    }

    interface class_6939 extends class_6910.class_6913 {
        DoublePerlinNoiseSampler offsetNoise();

        @Override
        default double minValue() {
            return -this.maxValue();
        }

        @Override
        default double maxValue() {
            return this.offsetNoise().method_40554() * 4.0;
        }

        default double method_40525(double d, double e, double f) {
            return this.offsetNoise().sample(d * 0.25, e * 0.25, f * 0.25) * 4.0;
        }
    }

    record class_6940(class_6910 shiftX, class_6910 shiftY, class_6910 shiftZ, double xzScale, double yScale, DoublePerlinNoiseSampler noise)
        implements class_6910 {
        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            double d = lvt1.blockX() * this.xzScale + this.shiftX.method_40464(lvt1);
            double e = lvt1.blockY() * this.yScale + this.shiftY.method_40464(lvt1);
            double f = lvt1.blockZ() * this.xzScale + this.shiftZ.method_40464(lvt1);
            return this.noise.sample(d, e, f);
        }

        @Override
        public void method_40470(double[] ds, class_6910.class_6911 lvt2) {
            lvt2.method_40478(ds, this);
        }

        @Override
        public class_6910 method_40469(class_6910.class_6915 function) {
            return function.apply(
                new class_6916.class_6940(
                    this.shiftX.method_40469(function),
                    this.shiftY.method_40469(function),
                    this.shiftZ.method_40469(function),
                    this.xzScale,
                    this.yScale,
                    this.noise
                )
            );
        }

        @Override
        public double minValue() {
            return -this.maxValue();
        }

        @Override
        public double maxValue() {
            return this.noise.method_40554();
        }
    }

    record class_6941(GenerationShapeConfig settings, class_6910 input) implements class_6916.class_6943 {
        @Override
        public double method_40518(class_6910.class_6912 lvt1, double d) {
            return class_6954.method_40542(this.settings, d, lvt1.blockY());
        }

        @Override
        public class_6910 method_40469(class_6910.class_6915 function) {
            return function.apply(new class_6916.class_6941(this.settings, this.input.method_40469(function)));
        }

        @Override
        public double minValue() {
            return Math.min(this.input.minValue(), Math.min(this.settings.bottomSlide().target(), this.settings.topSlide().target()));
        }

        @Override
        public double maxValue() {
            return Math.max(this.input.maxValue(), Math.max(this.settings.bottomSlide().target(), this.settings.topSlide().target()));
        }
    }

    record class_6942(
        class_6910 continentalness,
        class_6910 erosion,
        class_6910 weirdness,
        ToFloatFunction<VanillaTerrainParameters.NoisePoint> spline,
        double minValue,
        double maxValue
    ) implements class_6910 {
        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            return MathHelper.clamp(
                this.spline
                    .apply(
                        VanillaTerrainParameters.createNoisePoint(
                            (float)this.continentalness.method_40464(lvt1), (float)this.erosion.method_40464(lvt1), (float)this.weirdness.method_40464(lvt1)
                        )
                    ),
                this.minValue,
                this.maxValue
            );
        }

        @Override
        public void method_40470(double[] ds, class_6910.class_6911 lvt2) {
            for (int i = 0; i < ds.length; i++) {
                ds[i] = this.method_40464(lvt2.method_40477(i));
            }
        }

        @Override
        public class_6910 method_40469(class_6910.class_6915 function) {
            return function.apply(
                new class_6916.class_6942(
                    this.continentalness.method_40469(function),
                    this.erosion.method_40469(function),
                    this.weirdness.method_40469(function),
                    this.spline,
                    this.minValue,
                    this.maxValue
                )
            );
        }
    }

    interface class_6943 extends class_6910 {
        class_6910 input();

        @Override
        default double method_40464(class_6910.class_6912 lvt1) {
            return this.method_40518(lvt1, this.input().method_40464(lvt1));
        }

        @Override
        default void method_40470(double[] ds, class_6910.class_6911 lvt2) {
            this.input().method_40470(ds, lvt2);

            for (int i = 0; i < ds.length; i++) {
                ds[i] = this.method_40518(lvt2.method_40477(i), ds[i]);
            }
        }

        double method_40518(class_6910.class_6912 var1, double d);
    }

    record class_6944(class_6910 input, DoublePerlinNoiseSampler noise, Double2DoubleFunction rarityValueMapper, double maxRarity)
        implements class_6916.class_6943 {
        @Override
        public double method_40518(class_6910.class_6912 lvt1, double d) {
            double e = this.rarityValueMapper.get(d);
            return e * Math.abs(this.noise.sample(lvt1.blockX() / e, lvt1.blockY() / e, lvt1.blockZ() / e));
        }

        @Override
        public class_6910 method_40469(class_6910.class_6915 function) {
            this.input.method_40469(function);
            return function.apply(new class_6916.class_6944(this.input.method_40469(function), this.noise, this.rarityValueMapper, this.maxRarity));
        }

        @Override
        public double minValue() {
            return 0.0;
        }

        @Override
        public double maxValue() {
            return this.maxRarity * this.noise.method_40554();
        }
    }

    record class_6945(int fromY, int toY, double fromValue, double toValue) implements class_6910.class_6913 {
        @Override
        public double method_40464(class_6910.class_6912 lvt1) {
            return MathHelper.clampedLerpFromProgress(lvt1.blockY(), this.fromY, this.toY, this.fromValue, this.toValue);
        }

        @Override
        public double minValue() {
            return Math.min(this.fromValue, this.toValue);
        }

        @Override
        public double maxValue() {
            return Math.max(this.fromValue, this.toValue);
        }
    }
}

