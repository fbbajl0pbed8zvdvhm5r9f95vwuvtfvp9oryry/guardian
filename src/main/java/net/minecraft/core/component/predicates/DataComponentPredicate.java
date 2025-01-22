package net.minecraft.core.component.predicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.registries.BuiltInRegistries;

public interface DataComponentPredicate {
    Codec<Map<DataComponentPredicate.Type<?>, DataComponentPredicate>> CODEC = Codec.dispatchedMap(
        BuiltInRegistries.DATA_COMPONENT_PREDICATE_TYPE.byNameCodec(), DataComponentPredicate.Type::codec
    );

    static MapCodec<DataComponentPredicate.Single<?>> singleCodec(String string) {
        return BuiltInRegistries.DATA_COMPONENT_PREDICATE_TYPE
            .byNameCodec()
            .dispatchMap(string, DataComponentPredicate.Single::type, DataComponentPredicate.Type::wrappedCodec);
    }

    boolean matches(DataComponentGetter dataComponentGetter);

    record Single<T extends DataComponentPredicate>(DataComponentPredicate.Type<T> type, T predicate) {
    }

    final class Type<T extends DataComponentPredicate> {
        private final Codec<T> codec;
        private final MapCodec<DataComponentPredicate.Single<T>> wrappedCodec;

        public Type(Codec<T> codec) {
            this.codec = codec;
            this.wrappedCodec = RecordCodecBuilder.mapCodec(
                instance -> instance.group(codec.fieldOf("value").forGetter(DataComponentPredicate.Single::predicate))
                    .apply(instance, dataComponentPredicate -> new DataComponentPredicate.Single<>(this, dataComponentPredicate))
            );
        }

        public Codec<T> codec() {
            return this.codec;
        }

        public MapCodec<DataComponentPredicate.Single<T>> wrappedCodec() {
            return this.wrappedCodec;
        }
    }
}

