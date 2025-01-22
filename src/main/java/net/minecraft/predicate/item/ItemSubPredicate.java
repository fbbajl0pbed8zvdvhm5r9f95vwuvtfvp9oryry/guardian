package net.minecraft.predicate.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import net.minecraft.component.ComponentsAccess;
import net.minecraft.registry.Registries;

public interface ItemSubPredicate {
    Codec<Map<ItemSubPredicate.Type<?>, ItemSubPredicate>> PREDICATES_MAP_CODEC = Codec.dispatchedMap(
        Registries.DATA_COMPONENT_PREDICATE_TYPE.getCodec(), ItemSubPredicate.Type::getPredicateCodec
    );

    static MapCodec<ItemSubPredicate.TypedSubPredicate<?>> createCodec(String predicateFieldName) {
        return Registries.DATA_COMPONENT_PREDICATE_TYPE
            .getCodec()
            .dispatchMap(predicateFieldName, ItemSubPredicate.TypedSubPredicate::type, ItemSubPredicate.Type::getTypedCodec);
    }

    boolean test(ComponentsAccess components);

    final class Type<T extends ItemSubPredicate> {
        private final Codec<T> predicateCodec;
        private final MapCodec<ItemSubPredicate.TypedSubPredicate<T>> typedCodec;

        public Type(Codec<T> predicateCodec) {
            this.predicateCodec = predicateCodec;
            this.typedCodec = RecordCodecBuilder.mapCodec(
                instance -> instance.group(predicateCodec.fieldOf("value").forGetter(ItemSubPredicate.TypedSubPredicate::predicate))
                    .apply(instance, predicate -> new ItemSubPredicate.TypedSubPredicate<>(this, predicate))
            );
        }

        public Codec<T> getPredicateCodec() {
            return this.predicateCodec;
        }

        public MapCodec<ItemSubPredicate.TypedSubPredicate<T>> getTypedCodec() {
            return this.typedCodec;
        }
    }

    record TypedSubPredicate<T extends ItemSubPredicate>(ItemSubPredicate.Type<T> type, T predicate) {
    }
}

