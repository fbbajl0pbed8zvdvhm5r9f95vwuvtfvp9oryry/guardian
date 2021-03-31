package net.minecraft.util.random;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;

public interface WeightedEntry {
    Weight getWeight();

    static <T> Wrapper<T> wrap(T object, int i) {
        return new Wrapper(object, Weight.of(i));
    }

    public static class Wrapper<T> implements WeightedEntry {
        private final T data;
        private final Weight weight;

        private Wrapper(T object, Weight weight) {
            this.data = object;
            this.weight = weight;
        }

        public T getData() {
            return this.data;
        }

        public Weight getWeight() {
            return this.weight;
        }

        public static <E> Codec<Wrapper<E>> codec(Codec<E> codec) {
            return RecordCodecBuilder.create((instance) -> {
                return instance.group(codec.fieldOf("data").forGetter(Wrapper::getData), Weight.CODEC.fieldOf("weight").forGetter(Wrapper::getWeight)).apply(instance, (BiFunction)(Wrapper::new));
            });
        }
    }

    public static class IntrusiveBase implements WeightedEntry {
        private final Weight weight;

        public IntrusiveBase(int i) {
            this.weight = Weight.of(i);
        }

        public IntrusiveBase(Weight weight) {
            this.weight = weight;
        }

        public Weight getWeight() {
            return this.weight;
        }
    }
}

