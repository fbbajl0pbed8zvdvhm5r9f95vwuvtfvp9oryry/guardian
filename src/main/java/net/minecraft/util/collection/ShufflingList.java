package net.minecraft.util.collection;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.util.math.random.Random;

public class ShufflingList<U> implements Iterable<U> {
    protected final List<ShufflingList.Entry<U>> entries;
    private final Random random = Random.create();

    public ShufflingList() {
        this.entries = Lists.newArrayList();
    }

    private ShufflingList(List<ShufflingList.Entry<U>> list) {
        this.entries = Lists.newArrayList(list);
    }

    public static <U> Codec<ShufflingList<U>> createCodec(Codec<U> codec) {
        return ShufflingList.Entry.createCodec(codec).listOf().xmap(ShufflingList::new, weightedList -> weightedList.entries);
    }

    public ShufflingList<U> add(U data, int weight) {
        this.entries.add(new ShufflingList.Entry<>(data, weight));
        return this;
    }

    public ShufflingList<U> shuffle() {
        this.entries.forEach(entry -> entry.setShuffledOrder(this.random.nextFloat()));
        this.entries.sort(Comparator.comparingDouble(ShufflingList.Entry::getShuffledOrder));
        return this;
    }

    public Stream<U> stream() {
        return this.entries.stream().map(ShufflingList.Entry::getElement);
    }

    @Override
    public Iterator<U> iterator() {
        return Iterators.transform(this.entries.iterator(), ShufflingList.Entry::getElement);
    }

    @Override
    public String toString() {
        return "ShufflingList[" + this.entries + "]";
    }

    public static class Entry<T> {
        final T data;
        final int weight;
        private double shuffledOrder;

        Entry(T data, int weight) {
            this.weight = weight;
            this.data = data;
        }

        private double getShuffledOrder() {
            return this.shuffledOrder;
        }

        void setShuffledOrder(float random) {
            this.shuffledOrder = -Math.pow(random, 1.0F / this.weight);
        }

        public T getElement() {
            return this.data;
        }

        public int getWeight() {
            return this.weight;
        }

        @Override
        public String toString() {
            return this.weight + ":" + this.data;
        }

        public static <E> Codec<ShufflingList.Entry<E>> createCodec(final Codec<E> codec) {
            return new Codec<ShufflingList.Entry<E>>() {
                @Override
                public <T> DataResult<Pair<ShufflingList.Entry<E>, T>> decode(DynamicOps<T> ops, T data) {
                    Dynamic<T> dynamic = new Dynamic<>(ops, data);
                    return dynamic.get("data")
                        .flatMap(codec::parse)
                        .map(datax -> new ShufflingList.Entry<>(datax, dynamic.get("weight").asInt(1)))
                        .map(entry -> Pair.of((ShufflingList.Entry<E>)entry, ops.empty()));
                }

                public <T> DataResult<T> encode(ShufflingList.Entry<E> entry, DynamicOps<T> dynamicOps, T object) {
                    return dynamicOps.mapBuilder()
                        .add("weight", dynamicOps.createInt(entry.weight))
                        .add("data", codec.encodeStart(dynamicOps, entry.data))
                        .build(object);
                }
            };
        }
    }
}

