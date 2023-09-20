package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BeeNestDestroyedTrigger extends SimpleCriterionTrigger<BeeNestDestroyedTrigger.TriggerInstance> {
    public BeeNestDestroyedTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        Block block = deserializeBlock(json);
        Optional<ItemPredicate> optional = ItemPredicate.fromJson(json.get("item"));
        MinMaxBounds.Ints ints = MinMaxBounds.Ints.fromJson(json.get("num_bees_inside"));
        return new BeeNestDestroyedTrigger.TriggerInstance(player, block, optional, ints);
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
        private final Optional<ItemPredicate> item;
        private final MinMaxBounds.Ints numBees;

        public TriggerInstance(Optional<ContextAwarePredicate> player, @Nullable Block block, Optional<ItemPredicate> item, MinMaxBounds.Ints numBees) {
            super(player);
            this.block = block;
            this.item = item;
            this.numBees = numBees;
        }

        public static Criterion<BeeNestDestroyedTrigger.TriggerInstance> destroyedBeeNest(Block block, ItemPredicate.Builder item, MinMaxBounds.Ints numBees) {
            return CriteriaTriggers.BEE_NEST_DESTROYED
                .createCriterion(new BeeNestDestroyedTrigger.TriggerInstance(Optional.empty(), block, Optional.of(item.build()), numBees));
        }

        public boolean matches(BlockState state, ItemStack stack, int numBees) {
            if (this.block != null && !state.is(this.block)) {
                return false;
            } else {
                return this.item.isPresent() && !this.item.get().matches(stack) ? false : this.numBees.matches(numBees);
            }
        }

        @Override
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            if (this.block != null) {
                jsonObject.addProperty("block", BuiltInRegistries.BLOCK.getKey(this.block).toString());
            }

            this.item.ifPresent(itemPredicate -> jsonObject.add("item", itemPredicate.serializeToJson()));
            jsonObject.add("num_bees_inside", this.numBees.serializeToJson());
            return jsonObject;
        }
    }
}

