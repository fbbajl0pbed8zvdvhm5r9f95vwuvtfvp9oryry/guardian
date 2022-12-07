package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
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
            return BuiltInRegistries.BLOCK
                .getOptional(resourceLocation)
                .orElseThrow(() -> new JsonSyntaxException("Unknown block type '" + resourceLocation + "'"));
        } else {
            return null;
        }
    }

    public void trigger(ServerPlayer player, BlockState state, ItemStack stack, int numBees) {
        this.trigger(player, instance -> instance.matches(state, stack, numBees));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        @Nullable
        private final Block block;
        private final ItemPredicate item;
        private final MinMaxBounds.Ints numBees;

        public TriggerInstance(EntityPredicate.Composite player, @Nullable Block block, ItemPredicate item, MinMaxBounds.Ints numBees) {
            super(BeeNestDestroyedTrigger.ID, player);
            this.block = block;
            this.item = item;
            this.numBees = numBees;
        }

        public static BeeNestDestroyedTrigger.TriggerInstance destroyedBeeNest(
            Block block, ItemPredicate.Builder itemPredicateBuilder, MinMaxBounds.Ints beesContained
        ) {
            return new BeeNestDestroyedTrigger.TriggerInstance(EntityPredicate.Composite.ANY, block, itemPredicateBuilder.build(), beesContained);
        }

        public boolean matches(BlockState state, ItemStack stack, int numBees) {
            if (this.block != null && !state.is(this.block)) {
                return false;
            } else {
                return !this.item.matches(stack) ? false : this.numBees.matches(numBees);
            }
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            if (this.block != null) {
                jsonObject.addProperty("block", BuiltInRegistries.BLOCK.getKey(this.block).toString());
            }

            jsonObject.add("item", this.item.serializeToJson());
            jsonObject.add("num_bees_inside", this.numBees.serializeToJson());
            return jsonObject;
        }
    }
}

