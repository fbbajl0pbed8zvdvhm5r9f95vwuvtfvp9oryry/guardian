package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class ItemUsedOnBlockTrigger extends SimpleCriterionTrigger<ItemUsedOnBlockTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("item_used_on_block");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public ItemUsedOnBlockTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        LocationPredicate locationPredicate = LocationPredicate.fromJson(json.get("location"));
        ItemPredicate itemPredicate = ItemPredicate.fromJson(json.get("item"));
        return new ItemUsedOnBlockTrigger.TriggerInstance(entityPredicate, locationPredicate, itemPredicate);
    }

    public void trigger(ServerPlayer player, BlockPos pos, ItemStack stack) {
        BlockState blockState = player.getLevel().getBlockState(pos);
        this.trigger(player, triggerInstance -> triggerInstance.matches(blockState, player.getLevel(), pos, stack));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final LocationPredicate location;
        private final ItemPredicate item;

        public TriggerInstance(EntityPredicate.Composite composite, LocationPredicate locationPredicate, ItemPredicate itemPredicate) {
            super(ItemUsedOnBlockTrigger.ID, composite);
            this.location = locationPredicate;
            this.item = itemPredicate;
        }

        public static ItemUsedOnBlockTrigger.TriggerInstance itemUsedOnBlock(LocationPredicate.Builder locationBuilder, ItemPredicate.Builder stackBuilder) {
            return new ItemUsedOnBlockTrigger.TriggerInstance(EntityPredicate.Composite.ANY, locationBuilder.build(), stackBuilder.build());
        }

        public boolean matches(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack) {
            return !this.location.matches(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) ? false : this.item.matches(stack);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("location", this.location.serializeToJson());
            jsonObject.add("item", this.item.serializeToJson());
            return jsonObject;
        }
    }
}

