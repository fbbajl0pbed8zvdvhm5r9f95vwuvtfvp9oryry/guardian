package net.minecraft.advancements.critereon;

import com.google.gson.JsonObject;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class LocationTrigger extends SimpleCriterionTrigger<LocationTrigger.TriggerInstance> {
    final ResourceLocation id;

    public LocationTrigger(ResourceLocation resourceLocation) {
        this.id = resourceLocation;
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    public LocationTrigger.TriggerInstance createInstance(JsonObject json, EntityPredicate.Composite entityPredicate, DeserializationContext conditionsParser) {
        JsonObject jsonObject = GsonHelper.getAsJsonObject(json, "location", json);
        LocationPredicate locationPredicate = LocationPredicate.fromJson(jsonObject);
        return new LocationTrigger.TriggerInstance(this.id, entityPredicate, locationPredicate);
    }

    public void trigger(ServerPlayer player) {
        this.trigger(player, triggerInstance -> triggerInstance.matches(player.getLevel(), player.getX(), player.getY(), player.getZ()));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        private final LocationPredicate location;

        public TriggerInstance(ResourceLocation resourceLocation, EntityPredicate.Composite composite, LocationPredicate locationPredicate) {
            super(resourceLocation, composite);
            this.location = locationPredicate;
        }

        public static LocationTrigger.TriggerInstance located(LocationPredicate location) {
            return new LocationTrigger.TriggerInstance(CriteriaTriggers.LOCATION.id, EntityPredicate.Composite.ANY, location);
        }

        public static LocationTrigger.TriggerInstance located(EntityPredicate entityPredicate) {
            return new LocationTrigger.TriggerInstance(CriteriaTriggers.LOCATION.id, EntityPredicate.Composite.wrap(entityPredicate), LocationPredicate.ANY);
        }

        public static LocationTrigger.TriggerInstance sleptInBed() {
            return new LocationTrigger.TriggerInstance(CriteriaTriggers.SLEPT_IN_BED.id, EntityPredicate.Composite.ANY, LocationPredicate.ANY);
        }

        public static LocationTrigger.TriggerInstance raidWon() {
            return new LocationTrigger.TriggerInstance(CriteriaTriggers.RAID_WIN.id, EntityPredicate.Composite.ANY, LocationPredicate.ANY);
        }

        public static LocationTrigger.TriggerInstance walkOnBlockWithEquipment(Block block, Item item) {
            return located(
                EntityPredicate.Builder.entity()
                    .equipment(EntityEquipmentPredicate.Builder.equipment().feet(ItemPredicate.Builder.item().of(item).build()).build())
                    .steppingOn(LocationPredicate.Builder.location().setBlock(BlockPredicate.Builder.block().of(block).build()).build())
                    .build()
            );
        }

        public boolean matches(ServerLevel level, double x, double y, double z) {
            return this.location.matches(level, x, y, z);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext conditions) {
            JsonObject jsonObject = super.serializeToJson(conditions);
            jsonObject.add("location", this.location.serializeToJson());
            return jsonObject;
        }
    }
}

