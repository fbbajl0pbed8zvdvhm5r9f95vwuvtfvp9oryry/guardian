package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.Vec3d;

public class DamageSourcePredicate {
    public static final DamageSourcePredicate ANY = DamageSourcePredicate.Instance.damageType().build();
    private final Boolean projectile;
    private final Boolean explosion;
    private final Boolean bypassesArmor;
    private final Boolean bypassesInvulnerability;
    private final Boolean bypassesMagic;
    private final Boolean fire;
    private final Boolean magic;
    private final Boolean f_35227738;
    private final EntityPredicate direct;
    private final EntityPredicate source;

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
        this.projectile = boolean_;
        this.explosion = boolean_2;
        this.bypassesArmor = boolean_3;
        this.bypassesInvulnerability = boolean_4;
        this.bypassesMagic = boolean_5;
        this.fire = boolean_6;
        this.magic = boolean_7;
        this.f_35227738 = boolean_8;
        this.direct = entityPredicate;
        this.source = entityPredicate2;
    }

    public boolean matches(ServerPlayerEntity serverPlayerEntity, DamageSource damageSource) {
        return this.m_23326386(serverPlayerEntity.getServerWorld(), new Vec3d(serverPlayerEntity.x, serverPlayerEntity.y, serverPlayerEntity.z), damageSource);
    }

    public boolean m_23326386(ServerWorld serverWorld, Vec3d vec3d, DamageSource damageSource) {
        if (this == ANY) {
            return true;
        } else if (this.projectile != null && this.projectile != damageSource.isProjectile()) {
            return false;
        } else if (this.explosion != null && this.explosion != damageSource.isExplosive()) {
            return false;
        } else if (this.bypassesArmor != null && this.bypassesArmor != damageSource.bypassesArmor()) {
            return false;
        } else if (this.bypassesInvulnerability != null && this.bypassesInvulnerability != damageSource.isOutOfWorld()) {
            return false;
        } else if (this.bypassesMagic != null && this.bypassesMagic != damageSource.isUnblockable()) {
            return false;
        } else if (this.fire != null && this.fire != damageSource.isFire()) {
            return false;
        } else if (this.magic != null && this.magic != damageSource.getMagic()) {
            return false;
        } else if (this.f_35227738 != null && this.f_35227738 != (damageSource == DamageSource.LIGHTNING_BOLT)) {
            return false;
        } else {
            return !this.direct.m_68359231(serverWorld, vec3d, damageSource.getSource())
                ? false
                : this.source.m_68359231(serverWorld, vec3d, damageSource.getAttacker());
        }
    }

    public static DamageSourcePredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "damage type");
            Boolean boolean_ = parseOption(jsonObject, "is_projectile");
            Boolean boolean_2 = parseOption(jsonObject, "is_explosion");
            Boolean boolean_3 = parseOption(jsonObject, "bypasses_armor");
            Boolean boolean_4 = parseOption(jsonObject, "bypasses_invulnerability");
            Boolean boolean_5 = parseOption(jsonObject, "bypasses_magic");
            Boolean boolean_6 = parseOption(jsonObject, "is_fire");
            Boolean boolean_7 = parseOption(jsonObject, "is_magic");
            Boolean boolean_8 = parseOption(jsonObject, "is_lightning");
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
    private static Boolean parseOption(JsonObject jsonObject, String string) {
        return jsonObject.has(string) ? JsonUtils.getBoolean(jsonObject, string) : null;
    }

    public JsonElement toJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        this.addOption(jsonObject, "is_projectile", this.projectile);
        this.addOption(jsonObject, "is_explosion", this.explosion);
        this.addOption(jsonObject, "bypasses_armor", this.bypassesArmor);
        this.addOption(jsonObject, "bypasses_invulnerability", this.bypassesInvulnerability);
        this.addOption(jsonObject, "bypasses_magic", this.bypassesMagic);
        this.addOption(jsonObject, "is_fire", this.fire);
        this.addOption(jsonObject, "is_magic", this.magic);
        this.addOption(jsonObject, "is_lightning", this.f_35227738);
        jsonObject.add("direct_entity", this.direct.toJson());
        jsonObject.add("source_entity", this.source.toJson());
        return jsonObject;
    }

    private void addOption(JsonObject jsonObject, String string, @Nullable Boolean boolean_) {
        if (boolean_ != null) {
            jsonObject.addProperty(string, boolean_);
        }
    }

    public static class Instance {
        private Boolean projectile;
        private Boolean explosion;
        private Boolean bypassesArmor;
        private Boolean bypassesInvulnerability;
        private Boolean bypassesMagic;
        private Boolean fire;
        private Boolean magic;
        private Boolean f_59396058;
        private EntityPredicate directEntity = EntityPredicate.ANY;
        private EntityPredicate sourceEntity = EntityPredicate.ANY;

        public static DamageSourcePredicate.Instance damageType() {
            return new DamageSourcePredicate.Instance();
        }

        public DamageSourcePredicate.Instance projectile(Boolean boolean_) {
            this.projectile = boolean_;
            return this;
        }

        public DamageSourcePredicate.Instance m_74251591(Boolean boolean_) {
            this.f_59396058 = boolean_;
            return this;
        }

        public DamageSourcePredicate.Instance direct(EntityPredicate.Builder builder) {
            this.directEntity = builder.build();
            return this;
        }

        public DamageSourcePredicate build() {
            return new DamageSourcePredicate(
                this.projectile,
                this.explosion,
                this.bypassesArmor,
                this.bypassesInvulnerability,
                this.bypassesMagic,
                this.fire,
                this.magic,
                this.f_59396058,
                this.directEntity,
                this.sourceEntity
            );
        }
    }
}

