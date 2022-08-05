package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class ItemInteractWithBlockTrigger extends SimpleCriterionTrigger<ItemInteractWithBlockTrigger.TriggerInstance> {
    final ResourceLocation id;

    public ItemInteractWithBlockTrigger(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    public ItemInteractWithBlockTrigger.TriggerInstance createInstance(JsonObject json, EntityPredicate.Composite player, DeserializationContext context) {
        LocationPredicate locationPredicate = LocationPredicate.fromJson(json.get("location"));
        ItemPredicate itemPredicate = ItemPredicate.fromJson(json.get("item"));
        return new ItemInteractWithBlockTrigger.TriggerInstance(this.id, player, locationPredicate, itemPredicate);
    }

    public void trigger(ServerPlayer player, BlockPos pos, ItemStack stack) {
        BlockState blockState = player.getLevel().getBlockState(pos);
        this.trigger(player, instance -> instance.matches(blockState, player.getLevel(), pos, stack));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final LocationPredicate location;
        private final ItemPredicate item;

        public TriggerInstance(ResourceLocation criterion, EntityPredicate.Composite player, LocationPredicate location, ItemPredicate item) {
            super(criterion, player);
            this.location = location;
            this.item = item;
        }

        public static ItemInteractWithBlockTrigger.TriggerInstance itemUsedOnBlock(LocationPredicate.Builder location, ItemPredicate.Builder item) {
            return new ItemInteractWithBlockTrigger.TriggerInstance(
                CriteriaTriggers.ITEM_USED_ON_BLOCK.id, EntityPredicate.Composite.ANY, location.build(), item.build()
            );
        }

        public static ItemInteractWithBlockTrigger.TriggerInstance allayDropItemOnBlock(LocationPredicate.Builder location, ItemPredicate.Builder item) {
            return new ItemInteractWithBlockTrigger.TriggerInstance(
                CriteriaTriggers.ALLAY_DROP_ITEM_ON_BLOCK.id, EntityPredicate.Composite.ANY, location.build(), item.build()
            );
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

