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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class SlideDownBlockTrigger extends SimpleCriterionTrigger<SlideDownBlockTrigger.TriggerInstance> {
    public SlideDownBlockTrigger.TriggerInstance createInstance(
        JsonObject json, Optional<ContextAwarePredicate> player, DeserializationContext deserializationContext
    ) {
        Block block = deserializeBlock(json);
        Optional<StatePropertiesPredicate> optional = StatePropertiesPredicate.fromJson(json.get("state"));
        if (block != null) {
            optional.ifPresent(statePropertiesPredicate -> statePropertiesPredicate.checkState(block.getStateDefinition(), property -> {
                throw new JsonSyntaxException("Block " + block + " has no property " + property);
            }));
        }

        return new SlideDownBlockTrigger.TriggerInstance(player, block, optional);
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

    public void trigger(ServerPlayer player, BlockState state) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(state));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        @Nullable
        private final Block block;
        private final Optional<StatePropertiesPredicate> state;

        public TriggerInstance(Optional<ContextAwarePredicate> player, @Nullable Block block, Optional<StatePropertiesPredicate> state) {
            super(player);
            this.block = block;
            this.state = state;
        }

        public static Criterion<SlideDownBlockTrigger.TriggerInstance> slidesDownBlock(Block block) {
            return CriteriaTriggers.HONEY_BLOCK_SLIDE.createCriterion(new SlideDownBlockTrigger.TriggerInstance(Optional.empty(), block, Optional.empty()));
        }

        @Override
        public JsonObject serializeToJson() {
            JsonObject jsonObject = super.serializeToJson();
            if (this.block != null) {
                jsonObject.addProperty("block", BuiltInRegistries.BLOCK.getKey(this.block).toString());
            }

            this.state.ifPresent(statePropertiesPredicate -> jsonObject.add("state", statePropertiesPredicate.serializeToJson()));
            return jsonObject;
        }

        public boolean matches(BlockState state) {
            return this.block != null && !state.is(this.block) ? false : !this.state.isPresent() || this.state.get().matches(state);
        }
    }
}

