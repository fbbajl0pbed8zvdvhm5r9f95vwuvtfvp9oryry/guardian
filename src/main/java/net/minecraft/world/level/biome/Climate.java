package net.minecraft.world.level.biome;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.DensityFunctions;

public class Climate {
    private static final boolean DEBUG_SLOW_BIOME_SEARCH = false;
    private static final float QUANTIZATION_FACTOR = 10000.0F;
    @VisibleForTesting
    protected static final int PARAMETER_COUNT = 7;

    public static TargetPoint target(float f, float g, float h, float i, float j, float k) {
        return new TargetPoint(quantizeCoord(f), quantizeCoord(g), quantizeCoord(h), quantizeCoord(i), quantizeCoord(j), quantizeCoord(k));
    }

    public static ParameterPoint parameters(float f, float g, float h, float i, float j, float k, float l) {
        return new ParameterPoint(Climate.Parameter.point(f), Climate.Parameter.point(g), Climate.Parameter.point(h), Climate.Parameter.point(i), Climate.Parameter.point(j), Climate.Parameter.point(k), quantizeCoord(l));
    }

    public static ParameterPoint parameters(Parameter parameter, Parameter parameter2, Parameter parameter3, Parameter parameter4, Parameter parameter5, Parameter parameter6, float f) {
        return new ParameterPoint(parameter, parameter2, parameter3, parameter4, parameter5, parameter6, quantizeCoord(f));
    }

    public static long quantizeCoord(float f) {
        return (long)(f * 10000.0F);
    }

    public static float unquantizeCoord(long l) {
        return (float)l / 10000.0F;
    }

    public static Sampler empty() {
        DensityFunction densityFunction = DensityFunctions.zero();
        return new Sampler(densityFunction, densityFunction, densityFunction, densityFunction, densityFunction, densityFunction, List.of());
    }

    public static BlockPos findSpawnPosition(List<ParameterPoint> list, Sampler sampler) {
        return (new SpawnFinder(list, sampler)).result.location();
    }

    public static record TargetPoint(long temperature, long humidity, long continentalness, long erosion, long depth, long weirdness) {
        public TargetPoint(long l, long m, long n, long o, long p, long q) {
            this.temperature = l;
            this.humidity = m;
            this.continentalness = n;
            this.erosion = o;
            this.depth = p;
            this.weirdness = q;
        }

        @VisibleForTesting
        protected long[] toParameterArray() {
            return new long[]{this.temperature, this.humidity, this.continentalness, this.erosion, this.depth, this.weirdness, 0L};
        }

        public long temperature() {
            return this.temperature;
        }

        public long humidity() {
            return this.humidity;
        }

        public long continentalness() {
            return this.continentalness;
        }

        public long erosion() {
            return this.erosion;
        }

        public long depth() {
            return this.depth;
        }

        public long weirdness() {
            return this.weirdness;
        }
    }

    public static record ParameterPoint(Parameter temperature, Parameter humidity, Parameter continentalness, Parameter erosion, Parameter depth, Parameter weirdness, long offset) {
        public static final Codec<ParameterPoint> CODEC = RecordCodecBuilder.create((instance) -> {
            return instance.group(Climate.Parameter.CODEC.fieldOf("temperature").forGetter((parameterPoint) -> {
                return parameterPoint.temperature;
            }), Climate.Parameter.CODEC.fieldOf("humidity").forGetter((parameterPoint) -> {
                return parameterPoint.humidity;
            }), Climate.Parameter.CODEC.fieldOf("continentalness").forGetter((parameterPoint) -> {
                return parameterPoint.continentalness;
            }), Climate.Parameter.CODEC.fieldOf("erosion").forGetter((parameterPoint) -> {
                return parameterPoint.erosion;
            }), Climate.Parameter.CODEC.fieldOf("depth").forGetter((parameterPoint) -> {
                return parameterPoint.depth;
            }), Climate.Parameter.CODEC.fieldOf("weirdness").forGetter((parameterPoint) -> {
                return parameterPoint.weirdness;
            }), Codec.floatRange(0.0F, 1.0F).fieldOf("offset").xmap(Climate::quantizeCoord, Climate::unquantizeCoord).forGetter((parameterPoint) -> {
                return parameterPoint.offset;
            })).apply(instance, (Function7)(ParameterPoint::new));
        });

        public ParameterPoint(Parameter parameter, Parameter parameter2, Parameter parameter3, Parameter parameter4, Parameter parameter5, Parameter parameter6, long l) {
            this.temperature = parameter;
            this.humidity = parameter2;
            this.continentalness = parameter3;
            this.erosion = parameter4;
            this.depth = parameter5;
            this.weirdness = parameter6;
            this.offset = l;
        }

        long fitness(TargetPoint targetPoint) {
            return Mth.square(this.temperature.distance(targetPoint.temperature)) + Mth.square(this.humidity.distance(targetPoint.humidity)) + Mth.square(this.continentalness.distance(targetPoint.continentalness)) + Mth.square(this.erosion.distance(targetPoint.erosion)) + Mth.square(this.depth.distance(targetPoint.depth)) + Mth.square(this.weirdness.distance(targetPoint.weirdness)) + Mth.square(this.offset);
        }

        protected List<Parameter> parameterSpace() {
            return ImmutableList.of(this.temperature, this.humidity, this.continentalness, this.erosion, this.depth, this.weirdness, new Parameter(this.offset, this.offset));
        }

        public Parameter temperature() {
            return this.temperature;
        }

        public Parameter humidity() {
            return this.humidity;
        }

        public Parameter continentalness() {
            return this.continentalness;
        }

        public Parameter erosion() {
            return this.erosion;
        }

        public Parameter depth() {
            return this.depth;
        }

        public Parameter weirdness() {
            return this.weirdness;
        }

        public long offset() {
            return this.offset;
        }
    }

    public static record Parameter(long min, long max) {
        public static final Codec<Parameter> CODEC = ExtraCodecs.intervalCodec(Codec.floatRange(-2.0F, 2.0F), "min", "max", (float_, float_2) -> {
            return float_.compareTo(float_2) > 0 ? DataResult.error(() -> {
                return "Cannon construct interval, min > max (" + float_ + " > " + float_2 + ")";
            }) : DataResult.success(new Parameter(Climate.quantizeCoord(float_), Climate.quantizeCoord(float_2)));
        }, (parameter) -> {
            return Climate.unquantizeCoord(parameter.min());
        }, (parameter) -> {
            return Climate.unquantizeCoord(parameter.max());
        });

        public Parameter(long l, long m) {
            this.min = l;
            this.max = m;
        }

        public static Parameter point(float f) {
            return span(f, f);
        }

        public static Parameter span(float f, float g) {
            if (f > g) {
                throw new IllegalArgumentException("min > max: " + f + " " + g);
            } else {
                return new Parameter(Climate.quantizeCoord(f), Climate.quantizeCoord(g));
            }
        }

        public static Parameter span(Parameter parameter, Parameter parameter2) {
            if (parameter.min() > parameter2.max()) {
                throw new IllegalArgumentException("min > max: " + parameter + " " + parameter2);
            } else {
                return new Parameter(parameter.min(), parameter2.max());
            }
        }

        public String toString() {
            return this.min == this.max ? String.format(Locale.ROOT, "%d", this.min) : String.format(Locale.ROOT, "[%d-%d]", this.min, this.max);
        }

        public long distance(long l) {
            long m = l - this.max;
            long n = this.min - l;
            return m > 0L ? m : Math.max(n, 0L);
        }

        public long distance(Parameter parameter) {
            long l = parameter.min() - this.max;
            long m = this.min - parameter.max();
            return l > 0L ? l : Math.max(m, 0L);
        }

        public Parameter span(@Nullable Parameter parameter) {
            return parameter == null ? this : new Parameter(Math.min(this.min, parameter.min()), Math.max(this.max, parameter.max()));
        }

        public long min() {
            return this.min;
        }

        public long max() {
            return this.max;
        }
    }

    public static record Sampler(DensityFunction temperature, DensityFunction humidity, DensityFunction continentalness, DensityFunction erosion, DensityFunction depth, DensityFunction weirdness, List<ParameterPoint> spawnTarget) {
        public Sampler(DensityFunction densityFunction, DensityFunction densityFunction2, DensityFunction densityFunction3, DensityFunction densityFunction4, DensityFunction densityFunction5, DensityFunction densityFunction6, List<ParameterPoint> list) {
            this.temperature = densityFunction;
            this.humidity = densityFunction2;
            this.continentalness = densityFunction3;
            this.erosion = densityFunction4;
            this.depth = densityFunction5;
            this.weirdness = densityFunction6;
            this.spawnTarget = list;
        }

        public TargetPoint sample(int i, int j, int k) {
            int l = QuartPos.toBlock(i);
            int m = QuartPos.toBlock(j);
            int n = QuartPos.toBlock(k);
            DensityFunction.SinglePointContext singlePointContext = new DensityFunction.SinglePointContext(l, m, n);
            return Climate.target((float)this.temperature.compute(singlePointContext), (float)this.humidity.compute(singlePointContext), (float)this.continentalness.compute(singlePointContext), (float)this.erosion.compute(singlePointContext), (float)this.depth.compute(singlePointContext), (float)this.weirdness.compute(singlePointContext));
        }

        public BlockPos findSpawnPosition() {
            return this.spawnTarget.isEmpty() ? BlockPos.ZERO : Climate.findSpawnPosition(this.spawnTarget, this);
        }

        public DensityFunction temperature() {
            return this.temperature;
        }

        public DensityFunction humidity() {
            return this.humidity;
        }

        public DensityFunction continentalness() {
            return this.continentalness;
        }

        public DensityFunction erosion() {
            return this.erosion;
        }

        public DensityFunction depth() {
            return this.depth;
        }

        public DensityFunction weirdness() {
            return this.weirdness;
        }

        public List<ParameterPoint> spawnTarget() {
            return this.spawnTarget;
        }
    }

    static class SpawnFinder {
        Result result;

        SpawnFinder(List<ParameterPoint> list, Sampler sampler) {
            this.result = getSpawnPositionAndFitness(list, sampler, 0, 0);
            this.radialSearch(list, sampler, 2048.0F, 512.0F);
            this.radialSearch(list, sampler, 512.0F, 32.0F);
        }

        private void radialSearch(List<ParameterPoint> list, Sampler sampler, float f, float g) {
            float h = 0.0F;
            float i = g;
            BlockPos blockPos = this.result.location();

            while(i <= f) {
                int j = blockPos.getX() + (int)(Math.sin((double)h) * (double)i);
                int k = blockPos.getZ() + (int)(Math.cos((double)h) * (double)i);
                Result result = getSpawnPositionAndFitness(list, sampler, j, k);
                if (result.fitness() < this.result.fitness()) {
                    this.result = result;
                }

                h += g / i;
                if ((double)h > 6.283185307179586) {
                    h = 0.0F;
                    i += g;
                }
            }

        }

        private static Result getSpawnPositionAndFitness(List<ParameterPoint> list, Sampler sampler, int i, int j) {
            double d = Mth.square(2500.0);
            int k = true;
            long l = (long)((double)Mth.square(10000.0F) * Math.pow((double)(Mth.square((long)i) + Mth.square((long)j)) / d, 2.0));
            TargetPoint targetPoint = sampler.sample(QuartPos.fromBlock(i), 0, QuartPos.fromBlock(j));
            TargetPoint targetPoint2 = new TargetPoint(targetPoint.temperature(), targetPoint.humidity(), targetPoint.continentalness(), targetPoint.erosion(), 0L, targetPoint.weirdness());
            long m = Long.MAX_VALUE;

            ParameterPoint parameterPoint;
            for(Iterator var13 = list.iterator(); var13.hasNext(); m = Math.min(m, parameterPoint.fitness(targetPoint2))) {
                parameterPoint = (ParameterPoint)var13.next();
            }

            return new Result(new BlockPos(i, 0, j), l + m);
        }

        private static record Result(BlockPos location, long fitness) {
            Result(BlockPos blockPos, long l) {
                this.location = blockPos;
                this.fitness = l;
            }

            public BlockPos location() {
                return this.location;
            }

            public long fitness() {
                return this.fitness;
            }
        }
    }

    public static class ParameterList<T> {
        private final List<Pair<ParameterPoint, T>> values;
        private final RTree<T> index;

        public static <T> Codec<ParameterList<T>> codec(MapCodec<T> mapCodec) {
            return ExtraCodecs.nonEmptyList(RecordCodecBuilder.create((instance) -> {
                return instance.group(Climate.ParameterPoint.CODEC.fieldOf("parameters").forGetter(Pair::getFirst), mapCodec.forGetter(Pair::getSecond)).apply(instance, (BiFunction)(Pair::of));
            }).listOf()).xmap(ParameterList::new, ParameterList::values);
        }

        public ParameterList(List<Pair<ParameterPoint, T>> list) {
            this.values = list;
            this.index = Climate.RTree.create(list);
        }

        public List<Pair<ParameterPoint, T>> values() {
            return this.values;
        }

        public T findValue(TargetPoint targetPoint) {
            return this.findValueIndex(targetPoint);
        }

        @VisibleForTesting
        public T findValueBruteForce(TargetPoint targetPoint) {
            Iterator<Pair<ParameterPoint, T>> iterator = this.values().iterator();
            Pair<ParameterPoint, T> pair = (Pair)iterator.next();
            long l = ((ParameterPoint)pair.getFirst()).fitness(targetPoint);
            T object = pair.getSecond();

            while(iterator.hasNext()) {
                Pair<ParameterPoint, T> pair2 = (Pair)iterator.next();
                long m = ((ParameterPoint)pair2.getFirst()).fitness(targetPoint);
                if (m < l) {
                    l = m;
                    object = pair2.getSecond();
                }
            }

            return object;
        }

        public T findValueIndex(TargetPoint targetPoint) {
            return this.findValueIndex(targetPoint, RTree.Node::distance);
        }

        protected T findValueIndex(TargetPoint targetPoint, DistanceMetric<T> distanceMetric) {
            return this.index.search(targetPoint, distanceMetric);
        }
    }

    protected static final class RTree<T> {
        private static final int CHILDREN_PER_NODE = 6;
        private final Node<T> root;
        private final ThreadLocal<Leaf<T>> lastResult = new ThreadLocal();

        private RTree(Node<T> node) {
            this.root = node;
        }

        public static <T> RTree<T> create(List<Pair<ParameterPoint, T>> list) {
            if (list.isEmpty()) {
                throw new IllegalArgumentException("Need at least one value to build the search tree.");
            } else {
                int i = ((ParameterPoint)((Pair)list.get(0)).getFirst()).parameterSpace().size();
                if (i != 7) {
                    throw new IllegalStateException("Expecting parameter space to be 7, got " + i);
                } else {
                    List<Leaf<T>> list2 = (List)list.stream().map((pair) -> {
                        return new Leaf((ParameterPoint)pair.getFirst(), pair.getSecond());
                    }).collect(Collectors.toCollection(ArrayList::new));
                    return new RTree(build(i, list2));
                }
            }
        }

        private static <T> Node<T> build(int i, List<? extends Node<T>> list) {
            if (list.isEmpty()) {
                throw new IllegalStateException("Need at least one child to build a node");
            } else if (list.size() == 1) {
                return (Node)list.get(0);
            } else if (list.size() <= 6) {
                list.sort(Comparator.comparingLong((node) -> {
                    long l = 0L;

                    for(int j = 0; j < i; ++j) {
                        Parameter parameter = node.parameterSpace[j];
                        l += Math.abs((parameter.min() + parameter.max()) / 2L);
                    }

                    return l;
                }));
                return new SubTree(list);
            } else {
                long l = Long.MAX_VALUE;
                int j = -1;
                List<SubTree<T>> list2 = null;

                for(int k = 0; k < i; ++k) {
                    sort(list, i, k, false);
                    List<SubTree<T>> list3 = bucketize(list);
                    long m = 0L;

                    SubTree subTree;
                    for(Iterator var10 = list3.iterator(); var10.hasNext(); m += cost(subTree.parameterSpace)) {
                        subTree = (SubTree)var10.next();
                    }

                    if (l > m) {
                        l = m;
                        j = k;
                        list2 = list3;
                    }
                }

                sort(list2, i, j, true);
                return new SubTree((List)list2.stream().map((subTreex) -> {
                    return build(i, Arrays.asList(subTreex.children));
                }).collect(Collectors.toList()));
            }
        }

        private static <T> void sort(List<? extends Node<T>> list, int i, int j, boolean bl) {
            Comparator<Node<T>> comparator = comparator(j, bl);

            for(int k = 1; k < i; ++k) {
                comparator = comparator.thenComparing(comparator((j + k) % i, bl));
            }

            list.sort(comparator);
        }

        private static <T> Comparator<Node<T>> comparator(int i, boolean bl) {
            return Comparator.comparingLong((node) -> {
                Parameter parameter = node.parameterSpace[i];
                long l = (parameter.min() + parameter.max()) / 2L;
                return bl ? Math.abs(l) : l;
            });
        }

        private static <T> List<SubTree<T>> bucketize(List<? extends Node<T>> list) {
            List<SubTree<T>> list2 = Lists.newArrayList();
            List<Node<T>> list3 = Lists.newArrayList();
            int i = (int)Math.pow(6.0, Math.floor(Math.log((double)list.size() - 0.01) / Math.log(6.0)));
            Iterator var4 = list.iterator();

            while(var4.hasNext()) {
                Node<T> node = (Node)var4.next();
                list3.add(node);
                if (list3.size() >= i) {
                    list2.add(new SubTree(list3));
                    list3 = Lists.newArrayList();
                }
            }

            if (!list3.isEmpty()) {
                list2.add(new SubTree(list3));
            }

            return list2;
        }

        private static long cost(Parameter[] parameters) {
            long l = 0L;
            Parameter[] var3 = parameters;
            int var4 = parameters.length;

            for(int var5 = 0; var5 < var4; ++var5) {
                Parameter parameter = var3[var5];
                l += Math.abs(parameter.max() - parameter.min());
            }

            return l;
        }

        static <T> List<Parameter> buildParameterSpace(List<? extends Node<T>> list) {
            if (list.isEmpty()) {
                throw new IllegalArgumentException("SubTree needs at least one child");
            } else {
                int i = true;
                List<Parameter> list2 = Lists.newArrayList();

                for(int j = 0; j < 7; ++j) {
                    list2.add((Object)null);
                }

                Iterator var6 = list.iterator();

                while(var6.hasNext()) {
                    Node<T> node = (Node)var6.next();

                    for(int k = 0; k < 7; ++k) {
                        list2.set(k, node.parameterSpace[k].span((Parameter)list2.get(k)));
                    }
                }

                return list2;
            }
        }

        public T search(TargetPoint targetPoint, DistanceMetric<T> distanceMetric) {
            long[] ls = targetPoint.toParameterArray();
            Leaf<T> leaf = this.root.search(ls, (Leaf)this.lastResult.get(), distanceMetric);
            this.lastResult.set(leaf);
            return leaf.value;
        }

        abstract static class Node<T> {
            protected final Parameter[] parameterSpace;

            protected Node(List<Parameter> list) {
                this.parameterSpace = (Parameter[])list.toArray(new Parameter[0]);
            }

            protected abstract Leaf<T> search(long[] var1, @Nullable Leaf<T> var2, DistanceMetric<T> var3);

            protected long distance(long[] ls) {
                long l = 0L;

                for(int i = 0; i < 7; ++i) {
                    l += Mth.square(this.parameterSpace[i].distance(ls[i]));
                }

                return l;
            }

            public String toString() {
                return Arrays.toString(this.parameterSpace);
            }
        }

        static final class SubTree<T> extends Node<T> {
            final Node<T>[] children;

            protected SubTree(List<? extends Node<T>> list) {
                this(Climate.RTree.buildParameterSpace(list), list);
            }

            protected SubTree(List<Parameter> list, List<? extends Node<T>> list2) {
                super(list);
                this.children = (Node[])list2.toArray(new Node[0]);
            }

            protected Leaf<T> search(long[] ls, @Nullable Leaf<T> leaf, DistanceMetric<T> distanceMetric) {
                long l = leaf == null ? Long.MAX_VALUE : distanceMetric.distance(leaf, ls);
                Leaf<T> leaf2 = leaf;
                Node[] var7 = this.children;
                int var8 = var7.length;

                for(int var9 = 0; var9 < var8; ++var9) {
                    Node<T> node = var7[var9];
                    long m = distanceMetric.distance(node, ls);
                    if (l > m) {
                        Leaf<T> leaf3 = node.search(ls, leaf2, distanceMetric);
                        long n = node == leaf3 ? m : distanceMetric.distance(leaf3, ls);
                        if (l > n) {
                            l = n;
                            leaf2 = leaf3;
                        }
                    }
                }

                return leaf2;
            }
        }

        private static final class Leaf<T> extends Node<T> {
            final T value;

            Leaf(ParameterPoint parameterPoint, T object) {
                super(parameterPoint.parameterSpace());
                this.value = object;
            }

            protected Leaf<T> search(long[] ls, @Nullable Leaf<T> leaf, DistanceMetric<T> distanceMetric) {
                return this;
            }
        }
    }

    interface DistanceMetric<T> {
        long distance(RTree.Node<T> var1, long[] var2);
    }
}

