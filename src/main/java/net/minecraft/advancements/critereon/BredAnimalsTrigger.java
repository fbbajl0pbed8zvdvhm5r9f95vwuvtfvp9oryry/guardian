package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.storage.loot.LootContext;

public class BredAnimalsTrigger extends SimpleCriterionTrigger<BredAnimalsTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("bred_animals");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public BredAnimalsTrigger.TriggerInstance createInstance(JsonObject json, ContextAwarePredicate predicate, DeserializationContext deserializationContext) {
        ContextAwarePredicate contextAwarePredicate = EntityPredicate.fromJson(json, "parent", deserializationContext);
        ContextAwarePredicate contextAwarePredicate2 = EntityPredicate.fromJson(json, "partner", deserializationContext);
        ContextAwarePredicate contextAwarePredicate3 = EntityPredicate.fromJson(json, "child", deserializationContext);
        return new BredAnimalsTrigger.TriggerInstance(predicate, contextAwarePredicate, contextAwarePredicate2, contextAwarePredicate3);
    }

    public void trigger(ServerPlayer player, Animal parent, Animal partner, @Nullable AgeableMob child) {
        LootContext lootContext = EntityPredicate.createContext(player, parent);
        LootContext lootContext2 = EntityPredicate.createContext(player, partner);
        LootContext lootContext3 = child != null ? EntityPredicate.createContext(player, child) : null;
        this.trigger(player, instance -> instance.matches(lootContext, lootContext2, lootContext3));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ContextAwarePredicate parent;
        private final ContextAwarePredicate partner;
        private final ContextAwarePredicate child;

        public TriggerInstance(ContextAwarePredicate player, ContextAwarePredicate parent, ContextAwarePredicate partner, ContextAwarePredicate child) {
            super(BredAnimalsTrigger.ID, player);
            this.parent = parent;
            this.partner = partner;
            this.child = child;
        }

        public static BredAnimalsTrigger.TriggerInstance bredAnimals() {
            return new BredAnimalsTrigger.TriggerInstance(
                ContextAwarePredicate.ANY, ContextAwarePredicate.ANY, ContextAwarePredicate.ANY, ContextAwarePredicate.ANY
            );
        }

        public static BredAnimalsTrigger.TriggerInstance bredAnimals(EntityPredicate.Builder childBuilder) {
            return new BredAnimalsTrigger.TriggerInstance(
                ContextAwarePredicate.ANY, ContextAwarePredicate.ANY, ContextAwarePredicate.ANY, EntityPredicate.wrap(childBuilder.build())
            );
        }

        public static BredAnimalsTrigger.TriggerInstance bredAnimals(EntityPredicate parent, EntityPredicate partner, EntityPredicate child) {
            return new BredAnimalsTrigger.TriggerInstance(
                ContextAwarePredicate.ANY, EntityPredicate.wrap(parent), EntityPredicate.wrap(partner), EntityPredicate.wrap(child)
            );
        }

        public boolean matches(LootContext parentContext, LootContext partnerContext, @Nullable LootContext childContext) {
            return this.child == ContextAwarePredicate.ANY || childContext != null && this.child.matches(childContext)
                ? this.parent.matches(parentContext) && this.partner.matches(partnerContext)
                    || this.parent.matches(partnerContext) && this.partner.matches(parentContext)
                : false;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("parent", this.parent.toJson(conditions));
            jsonObject.add("partner", this.partner.toJson(conditions));
            jsonObject.add("child", this.child.toJson(conditions));
            return jsonObject;
        }
    }
}

