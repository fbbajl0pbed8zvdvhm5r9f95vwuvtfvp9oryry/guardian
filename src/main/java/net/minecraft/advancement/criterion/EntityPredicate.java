package net.minecraft.advancement.criterion;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.living.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.tag.Tag;
import net.minecraft.unmapped.C_89228467;
import net.minecraft.unmapped.C_92011645;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.Vec3d;

public class EntityPredicate {
    public static final EntityPredicate ANY = new EntityPredicate(
        EntityTypePredicate.ANY,
        DistancePredicate.ANY,
        LocationPredicate.ANY,
        EffectsPredicate.ANY,
        NbtPredicate.ANY,
        C_89228467.f_99536657,
        C_92011645.f_79997391,
        null
    );
    public static final EntityPredicate[] ANY_ARRAY = new EntityPredicate[0];
    private final EntityTypePredicate id;
    private final DistancePredicate distance;
    private final LocationPredicate location;
    private final EffectsPredicate effects;
    private final NbtPredicate nbt;
    private final C_89228467 f_44321741;
    private final C_92011645 f_76482095;
    private final Identifier f_92683760;

    private EntityPredicate(
        EntityTypePredicate entityTypePredicate,
        DistancePredicate distancePredicate,
        LocationPredicate locationPredicate,
        EffectsPredicate effectsPredicate,
        NbtPredicate nbtPredicate,
        C_89228467 c_89228467,
        C_92011645 c_92011645,
        @Nullable Identifier identifier
    ) {
        this.id = entityTypePredicate;
        this.distance = distancePredicate;
        this.location = locationPredicate;
        this.effects = effectsPredicate;
        this.nbt = nbtPredicate;
        this.f_44321741 = c_89228467;
        this.f_76482095 = c_92011645;
        this.f_92683760 = identifier;
    }

    public boolean matches(ServerPlayerEntity serverPlayerEntity, @Nullable Entity entity) {
        return this.m_68359231(serverPlayerEntity.getServerWorld(), new Vec3d(serverPlayerEntity.x, serverPlayerEntity.y, serverPlayerEntity.z), entity);
    }

    public boolean m_68359231(ServerWorld serverWorld, Vec3d vec3d, @Nullable Entity entity) {
        if (this == ANY) {
            return true;
        } else if (entity == null) {
            return false;
        } else if (!this.id.matches(entity.getType())) {
            return false;
        } else if (!this.distance.matches(vec3d.x, vec3d.y, vec3d.z, entity.x, entity.y, entity.z)) {
            return false;
        } else if (!this.location.matches(serverWorld, entity.x, entity.y, entity.z)) {
            return false;
        } else if (!this.effects.matches(entity)) {
            return false;
        } else if (!this.nbt.matches(entity)) {
            return false;
        } else if (!this.f_44321741.m_15435107(entity)) {
            return false;
        } else {
            return !this.f_76482095.m_41173201(entity)
                ? false
                : this.f_92683760 == null || !(entity instanceof OcelotEntity) || ((OcelotEntity)entity).m_24382210().equals(this.f_92683760);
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
            C_89228467 c_89228467 = C_89228467.m_28034769(jsonObject.get("flags"));
            C_92011645 c_92011645 = C_92011645.m_70495435(jsonObject.get("equipment"));
            Identifier identifier = jsonObject.has("catType") ? new Identifier(JsonUtils.getString(jsonObject, "catType")) : null;
            return new EntityPredicate.Builder()
                .type(entityTypePredicate)
                .distance(distancePredicate)
                .location(locationPredicate)
                .effects(effectsPredicate)
                .nbt(nbtPredicate)
                .m_28551513(c_89228467)
                .m_16771517(c_92011645)
                .m_70199099(identifier)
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
        jsonObject.add("flags", this.f_44321741.m_67541263());
        jsonObject.add("equipment", this.f_76482095.m_49730386());
        if (this.f_92683760 != null) {
            jsonObject.addProperty("catType", this.f_92683760.toString());
        }

        return jsonObject;
    }

    public static JsonElement toJsonArray(EntityPredicate[] entityPredicates) {
        if (entityPredicates == ANY_ARRAY) {
            return JsonNull.INSTANCE;
        }

        JsonArray jsonArray = new JsonArray();

        for (EntityPredicate entityPredicate : entityPredicates) {
            JsonElement jsonElement = entityPredicate.toJson();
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
        private C_89228467 f_73170244 = C_89228467.f_99536657;
        private C_92011645 f_74268410 = C_92011645.f_79997391;
        @Nullable
        private Identifier f_36433149 = null;

        public static EntityPredicate.Builder create() {
            return new EntityPredicate.Builder();
        }

        public EntityPredicate.Builder type(EntityType<?> entityType) {
            this.type = EntityTypePredicate.m_98566789(entityType);
            return this;
        }

        public EntityPredicate.Builder m_39630675(Tag<EntityType<?>> tag) {
            this.type = EntityTypePredicate.m_16893240(tag);
            return this;
        }

        public EntityPredicate.Builder m_57655699(Identifier identifier) {
            this.f_36433149 = identifier;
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

        public EntityPredicate.Builder m_28551513(C_89228467 c_89228467) {
            this.f_73170244 = c_89228467;
            return this;
        }

        public EntityPredicate.Builder m_16771517(C_92011645 c_92011645) {
            this.f_74268410 = c_92011645;
            return this;
        }

        public EntityPredicate.Builder m_70199099(@Nullable Identifier identifier) {
            this.f_36433149 = identifier;
            return this;
        }

        public EntityPredicate build() {
            return new EntityPredicate(this.type, this.distance, this.location, this.effects, this.nbt, this.f_73170244, this.f_74268410, this.f_36433149);
        }
    }
}

