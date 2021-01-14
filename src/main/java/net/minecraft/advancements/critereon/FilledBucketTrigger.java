package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class FilledBucketTrigger extends SimpleCriterionTrigger<FilledBucketTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("filled_bucket");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public FilledBucketTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        ItemPredicate itemPredicate = ItemPredicate.fromJson(json.get("item"));
        return new FilledBucketTrigger.TriggerInstance(entityPredicate, itemPredicate);
    }

    public void trigger(ServerPlayer player, ItemStack stack) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(stack));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ItemPredicate item;

        public TriggerInstance(EntityPredicate.Composite composite, ItemPredicate itemPredicate) {
            super(FilledBucketTrigger.ID, composite);
            this.item = itemPredicate;
        }

        public static FilledBucketTrigger.TriggerInstance filledBucket(ItemPredicate itemCondition) {
            return new FilledBucketTrigger.TriggerInstance(EntityPredicate.Composite.ANY, itemCondition);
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

