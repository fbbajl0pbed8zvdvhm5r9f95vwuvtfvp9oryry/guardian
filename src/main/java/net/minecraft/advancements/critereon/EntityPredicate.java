package net.minecraft.advancements.critereon;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditions;
import net.minecraft.world.level.storage.loot.predicates.LootItemEntityPropertyCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Team;

public class EntityPredicate {
    public static final EntityPredicate ANY = new EntityPredicate(
        EntityTypePredicate.ANY,
        DistancePredicate.ANY,
        LocationPredicate.ANY,
        LocationPredicate.ANY,
        MobEffectsPredicate.ANY,
        NbtPredicate.ANY,
        EntityFlagsPredicate.ANY,
        EntityEquipmentPredicate.ANY,
        EntitySubPredicate.ANY,
        null
    );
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

    private EntityPredicate(
        EntityTypePredicate entityType,
        DistancePredicate distanceToPlayer,
        LocationPredicate location,
        LocationPredicate steppingOnLocation,
        MobEffectsPredicate effects,
        NbtPredicate nbt,
        EntityFlagsPredicate flags,
        EntityEquipmentPredicate equipment,
        EntitySubPredicate subPredicate,
        @Nullable String team
    ) {
        this.entityType = entityType;
        this.distanceToPlayer = distanceToPlayer;
        this.location = location;
        this.steppingOnLocation = steppingOnLocation;
        this.effects = effects;
        this.nbt = nbt;
        this.flags = flags;
        this.equipment = equipment;
        this.subPredicate = subPredicate;
        this.passenger = this;
        this.vehicle = this;
        this.targetedEntity = this;
        this.team = team;
    }

    EntityPredicate(
        EntityTypePredicate entityType,
        DistancePredicate distanceToPlayer,
        LocationPredicate location,
        LocationPredicate steppingOnLocation,
        MobEffectsPredicate effects,
        NbtPredicate nbt,
        EntityFlagsPredicate flags,
        EntityEquipmentPredicate equipment,
        EntitySubPredicate subPredicate,
        EntityPredicate vehicle,
        EntityPredicate passenger,
        EntityPredicate targetedEntity,
        @Nullable String team
    ) {
        this.entityType = entityType;
        this.distanceToPlayer = distanceToPlayer;
        this.location = location;
        this.steppingOnLocation = steppingOnLocation;
        this.effects = effects;
        this.nbt = nbt;
        this.flags = flags;
        this.equipment = equipment;
        this.subPredicate = subPredicate;
        this.vehicle = vehicle;
        this.passenger = passenger;
        this.targetedEntity = targetedEntity;
        this.team = team;
    }

    public boolean matches(ServerPlayer player, @Nullable Entity entity) {
        return this.matches(player.getLevel(), player.position(), entity);
    }

    public boolean matches(ServerLevel level, @Nullable Vec3 position, @Nullable Entity entity) {
        if (this == ANY) {
            return true;
        }

        if (entity == null) {
            return false;
        }

        if (!this.entityType.matches(entity.getType())) {
            return false;
        }

        if (position == null) {
            if (this.distanceToPlayer != DistancePredicate.ANY) {
                return false;
            }
        } else if (!this.distanceToPlayer.matches(position.x, position.y, position.z, entity.getX(), entity.getY(), entity.getZ())) {
            return false;
        }

        if (!this.location.matches(level, entity.getX(), entity.getY(), entity.getZ())) {
            return false;
        }

        if (this.steppingOnLocation != LocationPredicate.ANY) {
            Vec3 vec3 = Vec3.atCenterOf(entity.getOnPosLegacy());
            if (!this.steppingOnLocation.matches(level, vec3.x(), vec3.y(), vec3.z())) {
                return false;
            }
        }

        if (!this.effects.matches(entity)) {
            return false;
        }

        if (!this.nbt.matches(entity)) {
            return false;
        }

        if (!this.flags.matches(entity)) {
            return false;
        }

        if (!this.equipment.matches(entity)) {
            return false;
        }

        if (!this.subPredicate.matches(entity, level, position)) {
            return false;
        }

        if (!this.vehicle.matches(level, position, entity.getVehicle())) {
            return false;
        }

        if (this.passenger != ANY && entity.getPassengers().stream().noneMatch(passenger -> this.passenger.matches(level, position, passenger))) {
            return false;
        }

        if (!this.targetedEntity.matches(level, position, entity instanceof Mob ? ((Mob)entity).getTarget() : null)) {
            return false;
        }

        if (this.team != null) {
            Team team = entity.getTeam();
            if (team == null || !this.team.equals(team.getName())) {
                return false;
            }
        }

        return true;
    }

    public static EntityPredicate fromJson(@Nullable JsonElement json) {
        if (json != null && !json.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(json, "entity");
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
            String string = GsonHelper.getAsString(jsonObject, "team", null);
            return new EntityPredicate.Builder()
                .entityType(entityTypePredicate)
                .distance(distancePredicate)
                .located(locationPredicate)
                .steppingOn(locationPredicate2)
                .effects(mobEffectsPredicate)
                .nbt(nbtPredicate)
                .flags(entityFlagsPredicate)
                .equipment(entityEquipmentPredicate)
                .subPredicate(entitySubPredicate)
                .team(string)
                .vehicle(entityPredicate)
                .passenger(entityPredicate2)
                .targetedEntity(entityPredicate3)
                .build();
        } else {
            return ANY;
        }
    }

    public JsonElement serializeToJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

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

    public static LootContext createContext(ServerPlayer player, Entity entity) {
        return new LootContext.Builder(player.getLevel())
            .withParameter(LootContextParams.THIS_ENTITY, entity)
            .withParameter(LootContextParams.ORIGIN, player.position())
            .withRandom(player.getRandom())
            .create(LootContextParamSets.ADVANCEMENT_ENTITY);
    }

    public static class Builder {
        private EntityTypePredicate entityType = EntityTypePredicate.ANY;
        private DistancePredicate distanceToPlayer = DistancePredicate.ANY;
        private LocationPredicate location = LocationPredicate.ANY;
        private LocationPredicate steppingOnLocation = LocationPredicate.ANY;
        private MobEffectsPredicate effects = MobEffectsPredicate.ANY;
        private NbtPredicate nbt = NbtPredicate.ANY;
        private EntityFlagsPredicate flags = EntityFlagsPredicate.ANY;
        private EntityEquipmentPredicate equipment = EntityEquipmentPredicate.ANY;
        private EntitySubPredicate subPredicate = EntitySubPredicate.ANY;
        private EntityPredicate vehicle = EntityPredicate.ANY;
        private EntityPredicate passenger = EntityPredicate.ANY;
        private EntityPredicate targetedEntity = EntityPredicate.ANY;
        @Nullable
        private String team;

        public static EntityPredicate.Builder entity() {
            return new EntityPredicate.Builder();
        }

        public EntityPredicate.Builder of(EntityType<?> entityType) {
            this.entityType = EntityTypePredicate.of(entityType);
            return this;
        }

        public EntityPredicate.Builder of(TagKey<EntityType<?>> entityTypeTag) {
            this.entityType = EntityTypePredicate.of(entityTypeTag);
            return this;
        }

        public EntityPredicate.Builder entityType(EntityTypePredicate entityType) {
            this.entityType = entityType;
            return this;
        }

        public EntityPredicate.Builder distance(DistancePredicate distanceToPlayer) {
            this.distanceToPlayer = distanceToPlayer;
            return this;
        }

        public EntityPredicate.Builder located(LocationPredicate location) {
            this.location = location;
            return this;
        }

        public EntityPredicate.Builder steppingOn(LocationPredicate steppingOnLocation) {
            this.steppingOnLocation = steppingOnLocation;
            return this;
        }

        public EntityPredicate.Builder effects(MobEffectsPredicate effects) {
            this.effects = effects;
            return this;
        }

        public EntityPredicate.Builder nbt(NbtPredicate nbt) {
            this.nbt = nbt;
            return this;
        }

        public EntityPredicate.Builder flags(EntityFlagsPredicate flags) {
            this.flags = flags;
            return this;
        }

        public EntityPredicate.Builder equipment(EntityEquipmentPredicate equipment) {
            this.equipment = equipment;
            return this;
        }

        public EntityPredicate.Builder subPredicate(EntitySubPredicate subPredicate) {
            this.subPredicate = subPredicate;
            return this;
        }

        public EntityPredicate.Builder vehicle(EntityPredicate vehicle) {
            this.vehicle = vehicle;
            return this;
        }

        public EntityPredicate.Builder passenger(EntityPredicate passenger) {
            this.passenger = passenger;
            return this;
        }

        public EntityPredicate.Builder targetedEntity(EntityPredicate targetedEntity) {
            this.targetedEntity = targetedEntity;
            return this;
        }

        public EntityPredicate.Builder team(@Nullable String team) {
            this.team = team;
            return this;
        }

        public EntityPredicate build() {
            return new EntityPredicate(
                this.entityType,
                this.distanceToPlayer,
                this.location,
                this.steppingOnLocation,
                this.effects,
                this.nbt,
                this.flags,
                this.equipment,
                this.subPredicate,
                this.vehicle,
                this.passenger,
                this.targetedEntity,
                this.team
            );
        }
    }

    public static class Composite {
        public static final EntityPredicate.Composite ANY = new EntityPredicate.Composite(new LootItemCondition[0]);
        private final LootItemCondition[] conditions;
        private final Predicate<LootContext> compositePredicates;

        private Composite(LootItemCondition[] conditions) {
            this.conditions = conditions;
            this.compositePredicates = LootItemConditions.andConditions(conditions);
        }

        public static EntityPredicate.Composite create(LootItemCondition... conditions) {
            return new EntityPredicate.Composite(conditions);
        }

        public static EntityPredicate.Composite fromJson(JsonObject json, String property, DeserializationContext context) {
            JsonElement jsonElement = json.get(property);
            return fromElement(property, context, jsonElement);
        }

        public static EntityPredicate.Composite[] fromJsonArray(JsonObject json, String property, DeserializationContext context) {
            JsonElement jsonElement = json.get(property);
            if (jsonElement != null && !jsonElement.isJsonNull()) {
                JsonArray jsonArray = GsonHelper.convertToJsonArray(jsonElement, property);
                EntityPredicate.Composite[] composites = new EntityPredicate.Composite[jsonArray.size()];

                for (int i = 0; i < jsonArray.size(); i++) {
                    composites[i] = fromElement(property + "[" + i + "]", context, jsonArray.get(i));
                }

                return composites;
            } else {
                return new EntityPredicate.Composite[0];
            }
        }

        private static EntityPredicate.Composite fromElement(String name, DeserializationContext context, @Nullable JsonElement json) {
            if (json != null && json.isJsonArray()) {
                LootItemCondition[] lootItemConditions = context.deserializeConditions(
                    json.getAsJsonArray(), context.getAdvancementId() + "/" + name, LootContextParamSets.ADVANCEMENT_ENTITY
                );
                return new EntityPredicate.Composite(lootItemConditions);
            } else {
                EntityPredicate entityPredicate = EntityPredicate.fromJson(json);
                return wrap(entityPredicate);
            }
        }

        public static EntityPredicate.Composite wrap(EntityPredicate entityCondition) {
            if (entityCondition == EntityPredicate.ANY) {
                return ANY;
            }

            LootItemCondition lootItemCondition = LootItemEntityPropertyCondition.hasProperties(LootContext.EntityTarget.THIS, entityCondition).build();
            return new EntityPredicate.Composite(new LootItemCondition[]{lootItemCondition});
        }

        public boolean matches(LootContext lootContext) {
            return this.compositePredicates.test(lootContext);
        }

        public JsonElement toJson(SerializationContext context) {
            return this.conditions.length == 0 ? JsonNull.INSTANCE : context.serializeConditions(this.conditions);
        }

        public static JsonElement toJson(EntityPredicate.Composite[] predicates, SerializationContext context) {
            if (predicates.length == 0) {
                return JsonNull.INSTANCE;
            }

            JsonArray jsonArray = new JsonArray();

            for (EntityPredicate.Composite composite : predicates) {
                jsonArray.add(composite.toJson(context));
            }

            return jsonArray;
        }
    }
}

