package net.minecraft.util.collection;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import java.util.function.Function;

public interface Weighted {
    Weight getWeight();

    static <T> Weighted.Present<T> of(T data, int weight) {
        return new Weighted.Present<>(data, Weight.of(weight));
    }

    class Absent implements Weighted {
        private final Weight weight;

        public Absent(int weight) {
            this.weight = Weight.of(weight);
        }

        public Absent(Weight weight) {
            this.weight = weight;
        }

        @Override
        public Weight getWeight() {
            return this.weight;
        }
    }

    class Present<T> implements Weighted {
        private final T data;
        private final Weight weight;

        private Present(T data, Weight weight) {
            this.data = data;
            this.weight = weight;
        }

        public T getData() {
            return this.data;
        }

        @Override
        public Weight getWeight() {
            return this.weight;
        }

        public static <E> Codec<Weighted.Present<E>> createCodec(Codec<E> dataCodec) {
            return RecordCodecBuilder.create(
                instance -> instance.group(
                        dataCodec.fieldOf("data").forGetter((Function<Weighted.Present<E>, E>)(Weighted.Present::getData)),
                        Weight.CODEC.fieldOf("weight").forGetter(Weighted.Present::getWeight)
                    )
                    .apply(instance, (BiFunction<E, Weight, Weighted.Present<E>>)(Weighted.Present::new))
            );
        }
    }
}

