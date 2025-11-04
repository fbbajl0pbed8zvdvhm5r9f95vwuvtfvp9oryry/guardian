package net.minecraft;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancement.AdvancementCriterion;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.dynamic.Codecs;

public class class_12322 extends AbstractCriterion<class_12322.class_12323> {
    @Override
    public Codec<class_12322.class_12323> getConditionsCodec() {
        return class_12322.class_12323.CODEC;
    }

    public void method_76461(ServerPlayerEntity serverPlayerEntity, int i) {
        this.trigger(serverPlayerEntity, record -> record.method_76464(i));
    }

    public record class_12323(Optional<LootContextPredicate> player, Optional<Integer> count) implements AbstractCriterion.Conditions {
        public static final Codec<class_12322.class_12323> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    EntityPredicate.LOOT_CONTEXT_PREDICATE_CODEC.optionalFieldOf("player").forGetter(class_12322.class_12323::player),
                    Codecs.POSITIVE_INT.optionalFieldOf("count").forGetter(class_12322.class_12323::count)
                )
                .apply(instance, class_12322.class_12323::new)
        );

        public static AdvancementCriterion<class_12322.class_12323> method_76462(int i) {
            return Criteria.field_64256.create(new class_12322.class_12323(Optional.empty(), Optional.of(i)));
        }

        public boolean method_76464(int i) {
            return this.count.isEmpty() || i >= this.count.get();
        }
    }
}

