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
    private final Boolean isProjectile;
    private final Boolean isExplosion;
    private final Boolean bypassesArmor;
    private final Boolean bypassesInvulnerability;
    private final Boolean bypassesMagic;
    private final Boolean isFire;
    private final Boolean isMagic;
    private final Boolean isLightning;
    private final EntityPredicate directEntity;
    private final EntityPredicate sourceEntity;

    public DamageSourcePredicate(
        @Nullable Boolean boolean_,
        @Nullable Boolean boolean_2,
        @Nullable Boolean boolean_3,
        @Nullable Boolean boolean_4,
        @Nullable Boolean boolean_5,
        @Nullable Boolean boolean_6,
        @Nullable Boolean boolean_7,
        @Nullable Boolean boolean_8,
        EntityPredicate entityPredicate,
        EntityPredicate entityPredicate2
    ) {
        this.isProjectile = boolean_;
        this.isExplosion = boolean_2;
        this.bypassesArmor = boolean_3;
        this.bypassesInvulnerability = boolean_4;
        this.bypassesMagic = boolean_5;
        this.isFire = boolean_6;
        this.isMagic = boolean_7;
        this.isLightning = boolean_8;
        this.directEntity = entityPredicate;
        this.sourceEntity = entityPredicate2;
    }

    public boolean matches(ServerPlayer player, DamageSource source) {
        return this.matches(player.getLevel(), player.position(), source);
    }

    public boolean matches(ServerLevel level, Vec3 vector, DamageSource source) {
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
            return !this.directEntity.matches(level, vector, source.getDirectEntity()) ? false : this.sourceEntity.matches(level, vector, source.getEntity());
        }
    }

    public static DamageSourcePredicate fromJson(@Nullable JsonElement element) {
        if (element != null && !element.isJsonNull()) {
            JsonObject jsonObject = GsonHelper.convertToJsonObject(element, "damage type");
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
    private static Boolean getOptionalBoolean(JsonObject object, String memberName) {
        return object.has(memberName) ? GsonHelper.getAsBoolean(object, memberName) : null;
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

    /**
     * Adds a property if the value is not null.
     */
    private void addOptionally(JsonObject obj, String key, @Nullable Boolean value) {
        if (value != null) {
            obj.addProperty(key, value);
        }
    }

    public static class Builder {
        private Boolean isProjectile;
        private Boolean isExplosion;
        private Boolean bypassesArmor;
        private Boolean bypassesInvulnerability;
        private Boolean bypassesMagic;
        private Boolean isFire;
        private Boolean isMagic;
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

        public DamageSourcePredicate.Builder isExplosion(Boolean boolean_) {
            this.isExplosion = boolean_;
            return this;
        }

        public DamageSourcePredicate.Builder bypassesArmor(Boolean boolean_) {
            this.bypassesArmor = boolean_;
            return this;
        }

        public DamageSourcePredicate.Builder bypassesInvulnerability(Boolean boolean_) {
            this.bypassesInvulnerability = boolean_;
            return this;
        }

        public DamageSourcePredicate.Builder bypassesMagic(Boolean boolean_) {
            this.bypassesMagic = boolean_;
            return this;
        }

        public DamageSourcePredicate.Builder isFire(Boolean boolean_) {
            this.isFire = boolean_;
            return this;
        }

        public DamageSourcePredicate.Builder isMagic(Boolean boolean_) {
            this.isMagic = boolean_;
            return this;
        }

        public DamageSourcePredicate.Builder isLightning(Boolean isLightning) {
            this.isLightning = isLightning;
            return this;
        }

        public DamageSourcePredicate.Builder direct(EntityPredicate entityPredicate) {
            this.directEntity = entityPredicate;
            return this;
        }

        public DamageSourcePredicate.Builder direct(EntityPredicate.Builder directEntity) {
            this.directEntity = directEntity.build();
            return this;
        }

        public DamageSourcePredicate.Builder source(EntityPredicate entityPredicate) {
            this.sourceEntity = entityPredicate;
            return this;
        }

        public DamageSourcePredicate.Builder source(EntityPredicate.Builder builder) {
            this.sourceEntity = builder.build();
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

