package net.minecraft.advancements.critereon;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;

public class DamageSourcePredicate {
    public static final DamageSourcePredicate ANY = DamageSourcePredicate.Builder.damageType().build();
    @Nullable
    private final Boolean isProjectile;
    @Nullable
    private final Boolean isExplosion;
    @Nullable
    private final Boolean bypassesArmor;
    @Nullable
    private final Boolean bypassesInvulnerability;
    @Nullable
    private final Boolean bypassesMagic;
    @Nullable
    private final Boolean isFire;
    @Nullable
    private final Boolean isMagic;
    @Nullable
    private final Boolean isLightning;
    private final EntityPredicate directEntity;
    private final EntityPredicate sourceEntity;

    public DamageSourcePredicate(
        @Nullable Boolean isProjectile,
        @Nullable Boolean isExplosion,
        @Nullable Boolean bypassesArmor,
        @Nullable Boolean bypassesInvulnerability,
        @Nullable Boolean bypassesMagic,
        @Nullable Boolean isFire,
        @Nullable Boolean isMagic,
        @Nullable Boolean isLightning,
        EntityPredicate directEntity,
        EntityPredicate sourceEntity
    ) {
        this.isProjectile = isProjectile;
        this.isExplosion = isExplosion;
        this.bypassesArmor = bypassesArmor;
        this.bypassesInvulnerability = bypassesInvulnerability;
        this.bypassesMagic = bypassesMagic;
        this.isFire = isFire;
        this.isMagic = isMagic;
        this.isLightning = isLightning;
        this.directEntity = directEntity;
        this.sourceEntity = sourceEntity;
    }

    public boolean matches(ServerPlayer player, DamageSource source) {
        return this.matches(player.getLevel(), player.position(), source);
    }

    public boolean matches(ServerLevel level, Vec3 position, DamageSource source) {
        if (this == ANY) {
            return true;
        } else if (this.isProjectile != null && this.isProjectile != source.isProjectile()) {
            return false;
        } else if (this.isExplosion != null && this.isExplosion != source.isExplosion()) {
            return false;
        } else if (this.bypassesArmor != null && this.bypassesArmor != source.isBypassArmor()) {
            return false;
        } else if (this.bypassesInvulnerability != null && this.bypassesInvulnerability != source.isBypassInvul()) {
            return false;
        } else if (this.bypassesMagic != null && this.bypassesMagic != source.isBypassMagic()) {
            return false;
        } else if (this.isFire != null && this.isFire != source.isFire()) {
            return false;
        } else if (this.isMagic != null && this.isMagic != source.isMagic()) {
            return false;
        } else if (this.isLightning != null && this.isLightning != (source == DamageSource.LIGHTNING_BOLT)) {
            return false;
        } else {
            return !this.directEntity.matches(level, position, source.getDirectEntity())
                ? false
                : this.sourceEntity.matches(level, position, source.getEntity());
        }
    }

    public static DamageSourcePredicate fromJson(@Nullable JsonElement json) {
        if (json != null && !json.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(json, "damage type");
            Boolean boolean_ = getOptionalBoolean(jsonObject, "is_projectile");
            Boolean boolean_2 = getOptionalBoolean(jsonObject, "is_explosion");
            Boolean boolean_3 = getOptionalBoolean(jsonObject, "bypasses_armor");
            Boolean boolean_4 = getOptionalBoolean(jsonObject, "bypasses_invulnerability");
            Boolean boolean_5 = getOptionalBoolean(jsonObject, "bypasses_magic");
            Boolean boolean_6 = getOptionalBoolean(jsonObject, "is_fire");
            Boolean boolean_7 = getOptionalBoolean(jsonObject, "is_magic");
            Boolean boolean_8 = getOptionalBoolean(jsonObject, "is_lightning");
            EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("direct_entity"));
            EntityPredicate entityPredicate2 = EntityPredicate.fromJson(jsonObject.get("source_entity"));
            return new DamageSourcePredicate(
                boolean_, boolean_2, boolean_3, boolean_4, boolean_5, boolean_6, boolean_7, boolean_8, entityPredicate, entityPredicate2
            );
        } else {
            return ANY;
        }
    }

    @Nullable
    private static Boolean getOptionalBoolean(JsonObject json, String property) {
        return json.has(property) ? GsonHelper.getAsBoolean(json, property) : null;
    }

    public JsonElement serializeToJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        this.addOptionally(jsonObject, "is_projectile", this.isProjectile);
        this.addOptionally(jsonObject, "is_explosion", this.isExplosion);
        this.addOptionally(jsonObject, "bypasses_armor", this.bypassesArmor);
        this.addOptionally(jsonObject, "bypasses_invulnerability", this.bypassesInvulnerability);
        this.addOptionally(jsonObject, "bypasses_magic", this.bypassesMagic);
        this.addOptionally(jsonObject, "is_fire", this.isFire);
        this.addOptionally(jsonObject, "is_magic", this.isMagic);
        this.addOptionally(jsonObject, "is_lightning", this.isLightning);
        jsonObject.add("direct_entity", this.directEntity.serializeToJson());
        jsonObject.add("source_entity", this.sourceEntity.serializeToJson());
        return jsonObject;
    }

    private void addOptionally(JsonObject json, String property, @Nullable Boolean value) {
        if (value != null) {
            json.addProperty(property, value);
        }
    }

    public static class Builder {
        @Nullable
        private Boolean isProjectile;
        @Nullable
        private Boolean isExplosion;
        @Nullable
        private Boolean bypassesArmor;
        @Nullable
        private Boolean bypassesInvulnerability;
        @Nullable
        private Boolean bypassesMagic;
        @Nullable
        private Boolean isFire;
        @Nullable
        private Boolean isMagic;
        @Nullable
        private Boolean isLightning;
        private EntityPredicate directEntity = EntityPredicate.ANY;
        private EntityPredicate sourceEntity = EntityPredicate.ANY;

        public static DamageSourcePredicate.Builder damageType() {
            return new DamageSourcePredicate.Builder();
        }

        public DamageSourcePredicate.Builder isProjectile(Boolean isProjectile) {
            this.isProjectile = isProjectile;
            return this;
        }

        public DamageSourcePredicate.Builder isExplosion(Boolean isExplosion) {
            this.isExplosion = isExplosion;
            return this;
        }

        public DamageSourcePredicate.Builder bypassesArmor(Boolean bypassesArmor) {
            this.bypassesArmor = bypassesArmor;
            return this;
        }

        public DamageSourcePredicate.Builder bypassesInvulnerability(Boolean bypassesInvulnerability) {
            this.bypassesInvulnerability = bypassesInvulnerability;
            return this;
        }

        public DamageSourcePredicate.Builder bypassesMagic(Boolean bypassesMagic) {
            this.bypassesMagic = bypassesMagic;
            return this;
        }

        public DamageSourcePredicate.Builder isFire(Boolean isFire) {
            this.isFire = isFire;
            return this;
        }

        public DamageSourcePredicate.Builder isMagic(Boolean isMagic) {
            this.isMagic = isMagic;
            return this;
        }

        public DamageSourcePredicate.Builder isLightning(Boolean isLightning) {
            this.isLightning = isLightning;
            return this;
        }

        public DamageSourcePredicate.Builder direct(EntityPredicate directEntity) {
            this.directEntity = directEntity;
            return this;
        }

        public DamageSourcePredicate.Builder direct(EntityPredicate.Builder directEntity) {
            this.directEntity = directEntity.build();
            return this;
        }

        public DamageSourcePredicate.Builder source(EntityPredicate sourceEntity) {
            this.sourceEntity = sourceEntity;
            return this;
        }

        public DamageSourcePredicate.Builder source(EntityPredicate.Builder sourceEntity) {
            this.sourceEntity = sourceEntity.build();
            return this;
        }

        public DamageSourcePredicate build() {
            return new DamageSourcePredicate(
                this.isProjectile,
                this.isExplosion,
                this.bypassesArmor,
                this.bypassesInvulnerability,
                this.bypassesMagic,
                this.isFire,
                this.isMagic,
                this.isLightning,
                this.directEntity,
                this.sourceEntity
            );
        }
    }
}

