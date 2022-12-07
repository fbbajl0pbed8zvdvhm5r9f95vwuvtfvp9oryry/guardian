package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class SlideDownBlockTrigger extends SimpleCriterionTrigger<SlideDownBlockTrigger.TriggerInstance> {
    static final ResourceLocation ID = new ResourceLocation("slide_down_block");

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    public SlideDownBlockTrigger.TriggerInstance createInstance(
        JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser
    ) {
        Block block = deserializeBlock(json);
        StatePropertiesPredicate statePropertiesPredicate = StatePropertiesPredicate.fromJson(json.get("state"));
        if (block != null) {
            statePropertiesPredicate.checkState(block.getStateDefinition(), property -> {
                throw new JsonSyntaxException("Block " + block + " has no property " + property);
            });
        }

        return new SlideDownBlockTrigger.TriggerInstance(entityPredicate, block, statePropertiesPredicate);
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
        this.trigger(player, instance -> instance.matches(state));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        @Nullable
        private final Block block;
        private final StatePropertiesPredicate state;

        public TriggerInstance(EntityPredicate.Composite player, @Nullable Block block, StatePropertiesPredicate state) {
            super(SlideDownBlockTrigger.ID, player);
            this.block = block;
            this.state = state;
        }

        public static SlideDownBlockTrigger.TriggerInstance slidesDownBlock(Block block) {
            return new SlideDownBlockTrigger.TriggerInstance(EntityPredicate.Composite.ANY, block, StatePropertiesPredicate.ANY);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            if (this.block != null) {
                jsonObject.addProperty("block", BuiltInRegistries.BLOCK.getKey(this.block).toString());
            }

            jsonObject.add("state", this.state.serializeToJson());
            return jsonObject;
        }

        public boolean matches(BlockState state) {
            return this.block != null && !state.is(this.block) ? false : this.state.matches(state);
        }
    }
}

