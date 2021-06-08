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

    public BredAnimalsTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        EntityPredicate.Composite composite = EntityPredicate.Composite.fromJson(json, "parent", conditionsParser);
        EntityPredicate.Composite composite2 = EntityPredicate.Composite.fromJson(json, "partner", conditionsParser);
        EntityPredicate.Composite composite3 = EntityPredicate.Composite.fromJson(json, "child", conditionsParser);
        return new BredAnimalsTrigger.TriggerInstance(entityPredicate, composite, composite2, composite3);
    }

    public void trigger(ServerPlayer serverPlayer, Animal animal, Animal animal2, @Nullable AgeableMob ageableMob) {
        LootContext lootContext = EntityPredicate.createContext(serverPlayer, animal);
        LootContext lootContext2 = EntityPredicate.createContext(serverPlayer, animal2);
        LootContext lootContext3 = ageableMob != null ? EntityPredicate.createContext(serverPlayer, ageableMob) : null;
        this.trigger(serverPlayer, triggerInstance -> triggerInstance.matches(lootContext, lootContext2, lootContext3));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final EntityPredicate.Composite parent;
        private final EntityPredicate.Composite partner;
        private final EntityPredicate.Composite child;

        public TriggerInstance(
            EntityPredicate.Composite composite,
            EntityPredicate.Composite composite2,
            EntityPredicate.Composite composite3,
            EntityPredicate.Composite composite4
        ) {
            super(BredAnimalsTrigger.ID, composite);
            this.parent = composite2;
            this.partner = composite3;
            this.child = composite4;
        }

        public static BredAnimalsTrigger.TriggerInstance bredAnimals() {
            return new BredAnimalsTrigger.TriggerInstance(
                EntityPredicate.Composite.ANY, EntityPredicate.Composite.ANY, EntityPredicate.Composite.ANY, EntityPredicate.Composite.ANY
            );
        }

        public static BredAnimalsTrigger.TriggerInstance bredAnimals(EntityPredicate.Builder builder) {
            return new BredAnimalsTrigger.TriggerInstance(
                EntityPredicate.Composite.ANY, EntityPredicate.Composite.ANY, EntityPredicate.Composite.ANY, EntityPredicate.Composite.wrap(builder.build())
            );
        }

        public static BredAnimalsTrigger.TriggerInstance bredAnimals(EntityPredicate parent, EntityPredicate partner, EntityPredicate child) {
            return new BredAnimalsTrigger.TriggerInstance(
                EntityPredicate.Composite.ANY,
                EntityPredicate.Composite.wrap(parent),
                EntityPredicate.Composite.wrap(partner),
                EntityPredicate.Composite.wrap(child)
            );
        }

        public boolean matches(LootContext parentContext, LootContext partnerContext, @Nullable LootContext childContext) {
            return this.child == EntityPredicate.Composite.ANY || childContext != null && this.child.matches(childContext)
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

