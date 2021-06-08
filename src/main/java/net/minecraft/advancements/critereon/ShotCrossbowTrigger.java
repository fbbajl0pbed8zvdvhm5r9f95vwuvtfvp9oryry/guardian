package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class ShotCrossbowTrigger extends SimpleCriterionTrigger<ShotCrossbowTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("shot_crossbow");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public ShotCrossbowTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(json.get("item"));
        return new ShotCrossbowTrigger.TriggerInstance(entityPredicate, itemPredicate);
    }

    public void trigger(ServerPlayer shooter, ItemStack stack) {
        this.trigger(shooter, triggerInstance -> triggerInstance.matches(stack));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate item;

        public TriggerInstance(EntityPredicate.Composite composite, ItemPredicate itemPredicate) {
            super(ShotCrossbowTrigger.ID, composite);
            this.item = itemPredicate;
        }

        public static ShotCrossbowTrigger.TriggerInstance shotCrossbow(ItemPredicate itemPredicate) {
            return new ShotCrossbowTrigger.TriggerInstance(EntityPredicate.Composite.ANY, itemPredicate);
        }

        public static ShotCrossbowTrigger.TriggerInstance shotCrossbow(ItemLike itemProvider) {
            return new ShotCrossbowTrigger.TriggerInstance(EntityPredicate.Composite.ANY, ItemPredicate.Builder.item().of(itemProvider).build());
        }

        public boolean matches(ItemStack stack) {
            return this.item.matches(stack);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("item", this.item.serializeToJson());
            return jsonObject;
        }
    }
}

