package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class PlacedBlockTrigger extends SimpleCriterionTrigger<PlacedBlockTrigger.TriggerInstance> {
    private static final ResourceLocation ID = new ResourceLocation("placed_block");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public PlacedBlockTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        Block block = deserializeBlock(json);
        StatePropertiesPredicate statePropertiesPredicate = StatePropertiesPredicate.fromJson(json.get("state"));
        if (block != null) {
            statePropertiesPredicate.checkState(block.getStateDefinition(), string -> {
                throw new JsonSyntaxException("Block " + block + " has no property " + string + ":");
            });
        }

        LocationPredicate locationPredicate = LocationPredicate.fromJson(json.get("location"));
        ItemPredicate itemPredicate = ItemPredicate.fromJson(json.get("item"));
        return new PlacedBlockTrigger.TriggerInstance(entityPredicate, block, statePropertiesPredicate, locationPredicate, itemPredicate);
    }

    @Nullable
    private static Block deserializeBlock(JsonObject object) {
        if (object.has("block")) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(object, "block"));
            return Registry.BLOCK.getOptional(resourceLocation).orElseThrow(() -> new JsonSyntaxException("Unknown block type '" + resourceLocation + "'"));
        } else {
            return null;
        }
    }

    public void trigger(ServerPlayer player, BlockPos pos, ItemStack item) {
        BlockState blockState = player.getLevel().getBlockState(pos);
        this.trigger(player, triggerInstance -> triggerInstance.matches(blockState, pos, player.getLevel(), item));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final Block block;
        private final StatePropertiesPredicate state;
        private final LocationPredicate location;
        private final ItemPredicate item;

        public TriggerInstance(
            EntityPredicate.Composite composite,
            @Nullable Block block,
            StatePropertiesPredicate statePropertiesPredicate,
            LocationPredicate locationPredicate,
            ItemPredicate itemPredicate
        ) {
            super(PlacedBlockTrigger.ID, composite);
            this.block = block;
            this.state = statePropertiesPredicate;
            this.location = locationPredicate;
            this.item = itemPredicate;
        }

        public static PlacedBlockTrigger.TriggerInstance placedBlock(Block block) {
            return new PlacedBlockTrigger.TriggerInstance(
                EntityPredicate.Composite.ANY, block, StatePropertiesPredicate.ANY, LocationPredicate.ANY, ItemPredicate.ANY
            );
        }

        public boolean matches(BlockState state, BlockPos pos, ServerLevel level, ItemStack item) {
            if (this.block != null && !state.is(this.block)) {
                return false;
            } else if (!this.state.matches(state)) {
                return false;
            } else {
                return !this.location.matches(level, pos.getX(), pos.getY(), pos.getZ()) ? false : this.item.matches(item);
            }
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            if (this.block != null) {
                jsonObject.addProperty("block", Registry.BLOCK.getKey(this.block).toString());
            }

            jsonObject.add("state", this.state.serializeToJson());
            jsonObject.add("location", this.location.serializeToJson());
            jsonObject.add("item", this.item.serializeToJson());
            return jsonObject;
        }
    }
}

