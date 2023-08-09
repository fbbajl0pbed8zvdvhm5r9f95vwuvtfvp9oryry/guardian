package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import java.util.Optional;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class PlayerTrigger extends SimpleCriterionTrigger<TriggerInstance> {
    final ResourceLocation id;

    public PlayerTrigger(ResourceLocation resourceLocation) {
        this.id = resourceLocation;
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public TriggerInstance createInstance(JsonObject jsonObject, Optional<ContextAwarePredicate> optional, DeserializationContext deserializationContext) {
        return new TriggerInstance(this.id, optional);
    }

    public void trigger(ServerPlayer serverPlayer) {
        this.trigger(serverPlayer, (triggerInstance) -> {
            return true;
        });
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        public TriggerInstance(ResourceLocation resourceLocation, Optional<ContextAwarePredicate> optional) {
            super(resourceLocation, optional);
        }

        public static TriggerInstance located(LocationPredicate.Builder builder) {
            return new TriggerInstance(CriteriaTriggers.LOCATION.id, EntityPredicate.wrap(EntityPredicate.Builder.entity().located(builder)));
        }

        public static TriggerInstance located(Optional<EntityPredicate> optional) {
            return new TriggerInstance(CriteriaTriggers.LOCATION.id, EntityPredicate.wrap(optional));
        }

        public static TriggerInstance sleptInBed() {
            return new TriggerInstance(CriteriaTriggers.SLEPT_IN_BED.id, Optional.empty());
        }

        public static TriggerInstance raidWon() {
            return new TriggerInstance(CriteriaTriggers.RAID_WIN.id, Optional.empty());
        }

        public static TriggerInstance avoidVibration() {
            return new TriggerInstance(CriteriaTriggers.AVOID_VIBRATION.id, Optional.empty());
        }

        public static TriggerInstance tick() {
            return new TriggerInstance(CriteriaTriggers.TICK.id, Optional.empty());
        }

        public static TriggerInstance walkOnBlockWithEquipment(Block block, Item item) {
            return located(EntityPredicate.Builder.entity().equipment(EntityEquipmentPredicate.Builder.equipment().feet(ItemPredicate.Builder.item().of(item))).steppingOn(LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block().of(block))).build());
        }
    }
}

