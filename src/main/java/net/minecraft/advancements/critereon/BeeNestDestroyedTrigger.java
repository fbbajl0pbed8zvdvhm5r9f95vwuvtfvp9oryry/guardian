package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BeeNestDestroyedTrigger extends SimpleCriterionTrigger<BeeNestDestroyedTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("bee_nest_destroyed");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public BeeNestDestroyedTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        Block block = deserializeBlock(json);
        ItemPredicate itemPredicate = ItemPredicate.fromJson(json.get("item"));
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(json.get("num_bees_inside"));
        return new BeeNestDestroyedTrigger.TriggerInstance(entityPredicate, block, itemPredicate, ints);
    }

    @Nullable
    private static Block deserializeBlock(JsonObject json) {
        if (json.has("block")) {
            ResourceLocation resourceLocation = new ResourceLocation(GsonHelper.getAsString(json, "block"));
            return Registry.BLOCK.getOptional(resourceLocation).orElseThrow(() -> new JsonSyntaxException("Unknown block type '" + resourceLocation + "'"));
        } else {
            return null;
        }
    }

    public void trigger(ServerPlayer serverPlayer, BlockState blockState, ItemStack itemStack, int i) {
        this.trigger(serverPlayer, triggerInstance -> triggerInstance.matches(blockState, itemStack, i));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        @Nullable
        private final Block block;
        private final ItemPredicate item;
        private final MinMaxBounds.Ints numBees;

        public TriggerInstance(EntityPredicate.Composite composite, @Nullable Block block, ItemPredicate itemPredicate, MinMaxBounds.Ints ints) {
            super(BeeNestDestroyedTrigger.ID, composite);
            this.block = block;
            this.item = itemPredicate;
            this.numBees = ints;
        }

        public static BeeNestDestroyedTrigger.TriggerInstance destroyedBeeNest(
            Block block, ItemPredicate.Builder itemConditionBuilder, MinMaxBounds.Ints beesContained
        ) {
            return new BeeNestDestroyedTrigger.TriggerInstance(EntityPredicate.Composite.ANY, block, itemConditionBuilder.build(), beesContained);
        }

        public boolean matches(BlockState blockState, ItemStack itemStack, int i) {
            if (this.block != null && !blockState.is(this.block)) {
                return false;
            } else {
                return !this.item.matches(itemStack) ? false : this.numBees.matches(i);
            }
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            if (this.block != null) {
                jsonObject.addProperty("block", Registry.BLOCK.getKey(this.block).toString());
            }

            jsonObject.add("item", this.item.serializeToJson());
            jsonObject.add("num_bees_inside", this.numBees.serializeToJson());
            return jsonObject;
        }
    }
}

