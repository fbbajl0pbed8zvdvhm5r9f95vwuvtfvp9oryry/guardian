package net.minecraft.advancements.critereon;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Team;

public class EntityPredicate {
    public static final EntityPredicate ANY;
    private final EntityTypePredicate entityType;
    private final DistancePredicate distanceToPlayer;
    private final LocationPredicate location;
    private final LocationPredicate steppingOnLocation;
    private final MobEffectsPredicate effects;
    private final NbtPredicate nbt;
    private final EntityFlagsPredicate flags;
    private final EntityEquipmentPredicate equipment;
    private final EntitySubPredicate subPredicate;
    private final EntityPredicate vehicle;
    private final EntityPredicate passenger;
    private final EntityPredicate targetedEntity;
    @Nullable
    private final String team;

    private EntityPredicate(EntityTypePredicate entityTypePredicate, DistancePredicate distancePredicate, LocationPredicate locationPredicate, LocationPredicate locationPredicate2, MobEffectsPredicate mobEffectsPredicate, NbtPredicate nbtPredicate, EntityFlagsPredicate entityFlagsPredicate, EntityEquipmentPredicate entityEquipmentPredicate, EntitySubPredicate entitySubPredicate, @Nullable String string) {
        this.entityType = entityTypePredicate;
        this.distanceToPlayer = distancePredicate;
        this.location = locationPredicate;
        this.steppingOnLocation = locationPredicate2;
        this.effects = mobEffectsPredicate;
        this.nbt = nbtPredicate;
        this.flags = entityFlagsPredicate;
        this.equipment = entityEquipmentPredicate;
        this.subPredicate = entitySubPredicate;
        this.passenger = this;
        this.vehicle = this;
        this.targetedEntity = this;
        this.team = string;
    }

    EntityPredicate(EntityTypePredicate entityTypePredicate, DistancePredicate distancePredicate, LocationPredicate locationPredicate, LocationPredicate locationPredicate2, MobEffectsPredicate mobEffectsPredicate, NbtPredicate nbtPredicate, EntityFlagsPredicate entityFlagsPredicate, EntityEquipmentPredicate entityEquipmentPredicate, EntitySubPredicate entitySubPredicate, EntityPredicate entityPredicate, EntityPredicate entityPredicate2, EntityPredicate entityPredicate3, @Nullable String string) {
        this.entityType = entityTypePredicate;
        this.distanceToPlayer = distancePredicate;
        this.location = locationPredicate;
        this.steppingOnLocation = locationPredicate2;
        this.effects = mobEffectsPredicate;
        this.nbt = nbtPredicate;
        this.flags = entityFlagsPredicate;
        this.equipment = entityEquipmentPredicate;
        this.subPredicate = entitySubPredicate;
        this.vehicle = entityPredicate;
        this.passenger = entityPredicate2;
        this.targetedEntity = entityPredicate3;
        this.team = string;
    }

    public static ContextAwarePredicate fromJson(JsonObject jsonObject, String string, DeserializationContext deserializationContext) {
        JsonElement jsonElement = jsonObject.get(string);
        return fromElement(string, deserializationContext, jsonElement);
    }

    public static ContextAwarePredicate[] fromJsonArray(JsonObject jsonObject, String string, DeserializationContext deserializationContext) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonArray jsonArray = GsonHelper.convertToJsonArray(jsonElement, string);
            ContextAwarePredicate[] contextAwarePredicates = new ContextAwarePredicate[jsonArray.size()];

            for(int i = 0; i < jsonArray.size(); ++i) {
                contextAwarePredicates[i] = fromElement(string + "[" + i + "]", deserializationContext, jsonArray.get(i));
            }

            return contextAwarePredicates;
        } else {
            return new ContextAwarePredicate[0];
        }
    }

    private static ContextAwarePredicate fromElement(String string, DeserializationContext deserializationContext, @Nullable JsonElement jsonElement) {
        ContextAwarePredicate contextAwarePredicate = ContextAwarePredicate.fromElement(string, deserializationContext, jsonElement, LootContextParamSets.ADVANCEMENT_ENTITY);
        if (contextAwarePredicate != null) {
            return contextAwarePredicate;
        } else {
            EntityPredicate entityPredicate = fromJson(jsonElement);
            return wrap(entityPredicate);
        }
    }

    public static ContextAwarePredicate wrap(EntityPredicate entityPredicate) {
        if (entityPredicate == ANY) {
            return ContextAwarePredicate.ANY;
        } else {
            LootItemCondition lootItemCondition = LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, entityPredicate).build();
            return new ContextAwarePredicate(new LootItemCondition[]{lootItemCondition});
        }
    }

    public boolean matches(ServerPlayer serverPlayer, @Nullable Entity entity) {
        return this.matches(serverPlayer.serverLevel(), serverPlayer.position(), entity);
    }

    public boolean matches(ServerLevel serverLevel, @Nullable Vec3 vec3, @Nullable Entity entity) {
        if (this == ANY) {
            return true;
        } else if (entity == null) {
            return false;
        } else if (!this.entityType.matches(entity.getType())) {
            return false;
        } else {
            if (vec3 == null) {
                if (this.distanceToPlayer != DistancePredicate.ANY) {
                    return false;
                }
            } else if (!this.distanceToPlayer.matches(vec3.x, vec3.y, vec3.z, entity.getX(), entity.getY(), entity.getZ())) {
                return false;
            }

            if (!this.location.matches(serverLevel, entity.getX(), entity.getY(), entity.getZ())) {
                return false;
            } else {
                if (this.steppingOnLocation != LocationPredicate.ANY) {
                    Vec3 vec32 = Vec3.atCenterOf(entity.getOnPos());
                    if (!this.steppingOnLocation.matches(serverLevel, vec32.x(), vec32.y(), vec32.z())) {
                        return false;
                    }
                }

                if (!this.effects.matches(entity)) {
                    return false;
                } else if (!this.nbt.matches(entity)) {
                    return false;
                } else if (!this.flags.matches(entity)) {
                    return false;
                } else if (!this.equipment.matches(entity)) {
                    return false;
                } else if (!this.subPredicate.matches(entity, serverLevel, vec3)) {
                    return false;
                } else if (!this.vehicle.matches(serverLevel, vec3, entity.getVehicle())) {
                    return false;
                } else if (this.passenger != ANY && entity.getPassengers().stream().noneMatch((entityx) -> {
                    return this.passenger.matches(serverLevel, vec3, entityx);
                })) {
                    return false;
                } else if (!this.targetedEntity.matches(serverLevel, vec3, entity instanceof Mob ? ((Mob)entity).getTarget() : null)) {
                    return false;
                } else {
                    if (this.team != null) {
                        Team team = entity.getTeam();
                        if (team == null || !this.team.equals(team.getName())) {
                            return false;
                        }
                    }

                    return true;
                }
            }
        }
    }

    public static EntityPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(jsonElement, "entity");
            EntityTypePredicate entityTypePredicate = EntityTypePredicate.fromJson(jsonObject.get("type"));
            DistancePredicate distancePredicate = DistancePredicate.fromJson(jsonObject.get("distance"));
            LocationPredicate locationPredicate = LocationPredicate.fromJson(jsonObject.get("location"));
            LocationPredicate locationPredicate2 = LocationPredicate.fromJson(jsonObject.get("stepping_on"));
            MobEffectsPredicate mobEffectsPredicate = MobEffectsPredicate.fromJson(jsonObject.get("effects"));
            NbtPredicate nbtPredicate = NbtPredicate.fromJson(jsonObject.get("nbt"));
            EntityFlagsPredicate entityFlagsPredicate = EntityFlagsPredicate.fromJson(jsonObject.get("flags"));
            EntityEquipmentPredicate entityEquipmentPredicate = EntityEquipmentPredicate.fromJson(jsonObject.get("equipment"));
            EntitySubPredicate entitySubPredicate = EntitySubPredicate.fromJson(jsonObject.get("type_specific"));
            EntityPredicate entityPredicate = fromJson(jsonObject.get("vehicle"));
            EntityPredicate entityPredicate2 = fromJson(jsonObject.get("passenger"));
            EntityPredicate entityPredicate3 = fromJson(jsonObject.get("targeted_entity"));
            String string = GsonHelper.getAsString(jsonObject, "team", (String)null);
            return (new Builder()).entityType(entityTypePredicate).distance(distancePredicate).located(locationPredicate).steppingOn(locationPredicate2).effects(mobEffectsPredicate).nbt(nbtPredicate).flags(entityFlagsPredicate).equipment(entityEquipmentPredicate).subPredicate(entitySubPredicate).team(string).vehicle(entityPredicate).passenger(entityPredicate2).targetedEntity(entityPredicate3).build();
        } else {
            return ANY;
        }
    }

    public JsonElement serializeToJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        } else {
            JsonObject jsonObject = new JsonObject();
            jsonObject.add("type", this.entityType.serializeToJson());
            jsonObject.add("distance", this.distanceToPlayer.serializeToJson());
            jsonObject.add("location", this.location.serializeToJson());
            jsonObject.add("stepping_on", this.steppingOnLocation.serializeToJson());
            jsonObject.add("effects", this.effects.serializeToJson());
            jsonObject.add("nbt", this.nbt.serializeToJson());
            jsonObject.add("flags", this.flags.serializeToJson());
            jsonObject.add("equipment", this.equipment.serializeToJson());
            jsonObject.add("type_specific", this.subPredicate.serialize());
            jsonObject.add("vehicle", this.vehicle.serializeToJson());
            jsonObject.add("passenger", this.passenger.serializeToJson());
            jsonObject.add("targeted_entity", this.targetedEntity.serializeToJson());
            jsonObject.addProperty("team", this.team);
            return jsonObject;
        }
    }

    public static LootContext createContext(ServerPlayer serverPlayer, Entity entity) {
        LootParams lootParams = (new LootParams.Builder(serverPlayer.serverLevel())).withParameter(LootContextParams.THIS_ENTITY, entity).withParameter(LootContextParams.ORIGIN, serverPlayer.position()).create(LootContextParamSets.ADVANCEMENT_ENTITY);
        return (new LootContext.Builder(lootParams)).create(LootTable.DEFAULT_RANDOM_SEQUENCE);
    }

    static {
        ANY = new EntityPredicate(EntityTypePredicate.ANY, DistancePredicate.ANY, LocationPredicate.ANY, LocationPredicate.ANY, MobEffectsPredicate.ANY, NbtPredicate.ANY, EntityFlagsPredicate.ANY, EntityEquipmentPredicate.ANY, EntitySubPredicate.ANY, (String)null);
    }

    public static class Builder {
        private EntityTypePredicate entityType;
        private DistancePredicate distanceToPlayer;
        private LocationPredicate location;
        private LocationPredicate steppingOnLocation;
        private MobEffectsPredicate effects;
        private NbtPredicate nbt;
        private EntityFlagsPredicate flags;
        private EntityEquipmentPredicate equipment;
        private EntitySubPredicate subPredicate;
        private EntityPredicate vehicle;
        private EntityPredicate passenger;
        private EntityPredicate targetedEntity;
        @Nullable
        private String team;

        public Builder() {
            this.entityType = EntityTypePredicate.ANY;
            this.distanceToPlayer = DistancePredicate.ANY;
            this.location = LocationPredicate.ANY;
            this.steppingOnLocation = LocationPredicate.ANY;
            this.effects = MobEffectsPredicate.ANY;
            this.nbt = NbtPredicate.ANY;
            this.flags = EntityFlagsPredicate.ANY;
            this.equipment = EntityEquipmentPredicate.ANY;
            this.subPredicate = EntitySubPredicate.ANY;
            this.vehicle = EntityPredicate.ANY;
            this.passenger = EntityPredicate.ANY;
            this.targetedEntity = EntityPredicate.ANY;
        }

        public static Builder entity() {
            return new Builder();
        }

        public Builder of(EntityType<?> entityType) {
            this.entityType = EntityTypePredicate.of(entityType);
            return this;
        }

        public Builder of(TagKey<EntityType<?>> tagKey) {
            this.entityType = EntityTypePredicate.of(tagKey);
            return this;
        }

        public Builder entityType(EntityTypePredicate entityTypePredicate) {
            this.entityType = entityTypePredicate;
            return this;
        }

        public Builder distance(DistancePredicate distancePredicate) {
            this.distanceToPlayer = distancePredicate;
            return this;
        }

        public Builder located(LocationPredicate locationPredicate) {
            this.location = locationPredicate;
            return this;
        }

        public Builder steppingOn(LocationPredicate locationPredicate) {
            this.steppingOnLocation = locationPredicate;
            return this;
        }

        public Builder effects(MobEffectsPredicate mobEffectsPredicate) {
            this.effects = mobEffectsPredicate;
            return this;
        }

        public Builder nbt(NbtPredicate nbtPredicate) {
            this.nbt = nbtPredicate;
            return this;
        }

        public Builder flags(EntityFlagsPredicate entityFlagsPredicate) {
            this.flags = entityFlagsPredicate;
            return this;
        }

        public Builder equipment(EntityEquipmentPredicate entityEquipmentPredicate) {
            this.equipment = entityEquipmentPredicate;
            return this;
        }

        public Builder subPredicate(EntitySubPredicate entitySubPredicate) {
            this.subPredicate = entitySubPredicate;
            return this;
        }

        public Builder vehicle(EntityPredicate entityPredicate) {
            this.vehicle = entityPredicate;
            return this;
        }

        public Builder passenger(EntityPredicate entityPredicate) {
            this.passenger = entityPredicate;
            return this;
        }

        public Builder targetedEntity(EntityPredicate entityPredicate) {
            this.targetedEntity = entityPredicate;
            return this;
        }

        public Builder team(@Nullable String string) {
            this.team = string;
            return this;
        }

        public EntityPredicate build() {
            return new EntityPredicate(this.entityType, this.distanceToPlayer, this.location, this.steppingOnLocation, this.effects, this.nbt, this.flags, this.equipment, this.subPredicate, this.vehicle, this.passenger, this.targetedEntity, this.team);
        }
    }
}

