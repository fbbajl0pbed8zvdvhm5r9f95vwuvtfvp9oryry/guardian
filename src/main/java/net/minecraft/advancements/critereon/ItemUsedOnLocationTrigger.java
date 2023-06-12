package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.Arrays;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;

public class ItemUsedOnLocationTrigger extends SimpleCriterionTrigger<ItemUsedOnLocationTrigger.TriggerInstance> {
    final ResourceLocation id;

    public ItemUsedOnLocationTrigger(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    public ItemUsedOnLocationTrigger.TriggerInstance createInstance(
        JsonObject json, ContextAwarePredicate predicate, DeserializationContext deserializationContext
    ) {
        ContextAwarePredicate contextAwarePredicate = ContextAwarePredicate.fromElement(
            "location", deserializationContext, json.get("location"), LootContextParamSets.ADVANCEMENT_LOCATION
        );
        if (contextAwarePredicate == null) {
            throw new JsonParseException("Failed to parse 'location' field");
        } else {
            return new ItemUsedOnLocationTrigger.TriggerInstance(this.id, predicate, contextAwarePredicate);
        }
    }

    public void trigger(ServerPlayer player, BlockPos pos, ItemStack stack) {
        ServerLevel serverLevel = player.serverLevel();
        BlockState blockState = serverLevel.getBlockState(pos);
        LootParams lootParams = new LootParams.Builder(serverLevel)
            .withParameter(LootContextParams.ORIGIN, pos.getCenter())
            .withParameter(LootContextParams.THIS_ENTITY, player)
            .withParameter(LootContextParams.BLOCK_STATE, blockState)
            .withParameter(LootContextParams.TOOL, stack)
            .create(LootContextParamSets.ADVANCEMENT_LOCATION);
        LootContext lootContext = new LootContext.Builder(lootParams).create(null);
        this.trigger(player, triggerInstance -> triggerInstance.matches(lootContext));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final ContextAwarePredicate location;

        public TriggerInstance(ResourceLocation criterion, ContextAwarePredicate player, ContextAwarePredicate location) {
            super(criterion, player);
            this.location = location;
        }

        public static ItemUsedOnLocationTrigger.TriggerInstance placedBlock(Block block) {
            ContextAwarePredicate contextAwarePredicate = ContextAwarePredicate.create(
                LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).build()
            );
            return new ItemUsedOnLocationTrigger.TriggerInstance(CriteriaTriggers.PLACED_BLOCK.id, ContextAwarePredicate.ANY, contextAwarePredicate);
        }

        public static ItemUsedOnLocationTrigger.TriggerInstance placedBlock(LootItemCondition.Builder... conditions) {
            ContextAwarePredicate contextAwarePredicate = ContextAwarePredicate.create(
                Arrays.stream(conditions).map(LootItemCondition.Builder::build).toArray(LootItemCondition[]::new)
            );
            return new ItemUsedOnLocationTrigger.TriggerInstance(CriteriaTriggers.PLACED_BLOCK.id, ContextAwarePredicate.ANY, contextAwarePredicate);
        }

        private static ItemUsedOnLocationTrigger.TriggerInstance itemUsedOnLocation(
            LocationPredicate.Builder locationPredicate, ItemPredicate.Builder itemPredicate, ResourceLocation criterion
        ) {
            ContextAwarePredicate contextAwarePredicate = ContextAwarePredicate.create(
                LocationCheck.checkLocation(locationPredicate).build(), MatchTool.toolMatches(itemPredicate).build()
            );
            return new ItemUsedOnLocationTrigger.TriggerInstance(criterion, ContextAwarePredicate.ANY, contextAwarePredicate);
        }

        public static ItemUsedOnLocationTrigger.TriggerInstance itemUsedOnBlock(
            LocationPredicate.Builder locationPredicate, ItemPredicate.Builder itemPredicate
        ) {
            return itemUsedOnLocation(locationPredicate, itemPredicate, CriteriaTriggers.ITEM_USED_ON_BLOCK.id);
        }

        public static ItemUsedOnLocationTrigger.TriggerInstance allayDropItemOnBlock(
            LocationPredicate.Builder locationPredicate, ItemPredicate.Builder itemPredicate
        ) {
            return itemUsedOnLocation(locationPredicate, itemPredicate, CriteriaTriggers.ALLAY_DROP_ITEM_ON_BLOCK.id);
        }

        public boolean matches(LootContext context) {
            return this.location.matches(context);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("location", this.location.toJson(conditions));
            return jsonObject;
        }
    }
}

