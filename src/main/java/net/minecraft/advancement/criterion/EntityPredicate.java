package net.minecraft.advancement.criterion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.JsonUtils;

public class EntityPredicate {
    public static final EntityPredicate ANY = new EntityPredicate(
        EntityTypePredicate.ANY, DistancePredicate.ANY, LocationPredicate.ANY, EffectsPredicate.ANY, NbtPredicate.ANY
    );
    public static final EntityPredicate[] ANY_ARRAY = new EntityPredicate[0];
    private final EntityTypePredicate id;
    private final DistancePredicate distance;
    private final LocationPredicate location;
    private final EffectsPredicate effects;
    private final NbtPredicate nbt;

    private EntityPredicate(
        EntityTypePredicate entityTypePredicate,
        DistancePredicate distancePredicate,
        LocationPredicate locationPredicate,
        EffectsPredicate effectsPredicate,
        NbtPredicate nbtPredicate
    ) {
        this.id = entityTypePredicate;
        this.distance = distancePredicate;
        this.location = locationPredicate;
        this.effects = effectsPredicate;
        this.nbt = nbtPredicate;
    }

    public boolean matches(ServerPlayerEntity serverPlayerEntity, @Nullable Entity entity) {
        if (this == ANY) {
            return true;
        } else if (entity == null) {
            return false;
        } else if (!this.id.matches(entity.getType())) {
            return false;
        } else if (!this.distance.matches(serverPlayerEntity.x, serverPlayerEntity.y, serverPlayerEntity.z, entity.x, entity.y, entity.z)) {
            return false;
        } else if (!this.location.matches(serverPlayerEntity.getServerWorld(), entity.x, entity.y, entity.z)) {
            return false;
        } else {
            return !this.effects.matches(entity) ? false : this.nbt.matches(entity);
        }
    }

    public static EntityPredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "entity");
            EntityTypePredicate entityTypePredicate = EntityTypePredicate.fromJson(jsonObject.get("type"));
            DistancePredicate distancePredicate = DistancePredicate.fromJson(jsonObject.get("distance"));
            LocationPredicate locationPredicate = LocationPredicate.fromJson(jsonObject.get("location"));
            EffectsPredicate effectsPredicate = EffectsPredicate.fromJson(jsonObject.get("effects"));
            NbtPredicate nbtPredicate = NbtPredicate.fromJson(jsonObject.get("nbt"));
            return new EntityPredicate.Builder()
                .type(entityTypePredicate)
                .distance(distancePredicate)
                .location(locationPredicate)
                .effects(effectsPredicate)
                .nbt(nbtPredicate)
                .build();
        } else {
            return ANY;
        }
    }

    public static EntityPredicate[] fromJsonArray(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonArray jsonArray = JsonUtils.asJsonArray(jsonElement, "entities");
            EntityPredicate[] entityPredicates = new EntityPredicate[jsonArray.size()];

            for (int i = 0; i < jsonArray.size(); i++) {
                entityPredicates[i] = fromJson(jsonArray.get(i));
            }

            return entityPredicates;
        } else {
            return ANY_ARRAY;
        }
    }

    public JsonElement toJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        jsonObject.add("type", this.id.toJson());
        jsonObject.add("distance", this.distance.toJson());
        jsonObject.add("location", this.location.toJson());
        jsonObject.add("effects", this.effects.toJson());
        jsonObject.add("nbt", this.nbt.toJson());
        return jsonObject;
    }

    public static JsonElement toJsonArray(EntityPredicate[] entityPredicates) {
        if (entityPredicates == ANY_ARRAY) {
            return JsonNull.INSTANCE;
        }

        JsonArray jsonArray = new JsonArray();

        for (int i = 0; i < entityPredicates.length; i++) {
            JsonElement jsonElement = entityPredicates[i].toJson();
            if (!jsonElement.isJsonNull()) {
                jsonArray.add(jsonElement);
            }
        }

        return jsonArray;
    }

    public static class Builder {
        private EntityTypePredicate type = EntityTypePredicate.ANY;
        private DistancePredicate distance = DistancePredicate.ANY;
        private LocationPredicate location = LocationPredicate.ANY;
        private EffectsPredicate effects = EffectsPredicate.ANY;
        private NbtPredicate nbt = NbtPredicate.ANY;

        public static EntityPredicate.Builder create() {
            return new EntityPredicate.Builder();
        }

        public EntityPredicate.Builder type(EntityType<?> entityType) {
            this.type = new EntityTypePredicate(entityType);
            return this;
        }

        public EntityPredicate.Builder type(EntityTypePredicate entityTypePredicate) {
            this.type = entityTypePredicate;
            return this;
        }

        public EntityPredicate.Builder distance(DistancePredicate distancePredicate) {
            this.distance = distancePredicate;
            return this;
        }

        public EntityPredicate.Builder location(LocationPredicate locationPredicate) {
            this.location = locationPredicate;
            return this;
        }

        public EntityPredicate.Builder effects(EffectsPredicate effectsPredicate) {
            this.effects = effectsPredicate;
            return this;
        }

        public EntityPredicate.Builder nbt(NbtPredicate nbtPredicate) {
            this.nbt = nbtPredicate;
            return this;
        }

        public EntityPredicate build() {
            return this.type == EntityTypePredicate.ANY
                    && this.distance == DistancePredicate.ANY
                    && this.location == LocationPredicate.ANY
                    && this.effects == EffectsPredicate.ANY
                    && this.nbt == NbtPredicate.ANY
                ? EntityPredicate.ANY
                : new EntityPredicate(this.type, this.distance, this.location, this.effects, this.nbt);
        }
    }
}

