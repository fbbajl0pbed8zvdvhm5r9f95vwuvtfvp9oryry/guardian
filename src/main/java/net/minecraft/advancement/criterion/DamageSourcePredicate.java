package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.JsonUtils;

public class DamageSourcePredicate {
    public static final DamageSourcePredicate ANY = new DamageSourcePredicate();
    private final Boolean projectile;
    private final Boolean explosion;
    private final Boolean bypassesArmor;
    private final Boolean bypassesInvulnerability;
    private final Boolean bypassesMagic;
    private final Boolean fire;
    private final Boolean magic;
    private final EntityPredicate direct;
    private final EntityPredicate source;

    public DamageSourcePredicate() {
        this.projectile = null;
        this.explosion = null;
        this.bypassesArmor = null;
        this.bypassesInvulnerability = null;
        this.bypassesMagic = null;
        this.fire = null;
        this.magic = null;
        this.direct = EntityPredicate.ANY;
        this.source = EntityPredicate.ANY;
    }

    public DamageSourcePredicate(
        @Nullable Boolean boolean_,
        @Nullable Boolean boolean_2,
        @Nullable Boolean boolean_3,
        @Nullable Boolean boolean_4,
        @Nullable Boolean boolean_5,
        @Nullable Boolean boolean_6,
        @Nullable Boolean boolean_7,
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
        this.direct = entityPredicate;
        this.source = entityPredicate2;
    }

    public boolean matches(ServerPlayerEntity serverPlayerEntity, DamageSource damageSource) {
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
        } else {
            return !this.direct.matches(serverPlayerEntity, damageSource.getSource())
                ? false
                : this.source.matches(serverPlayerEntity, damageSource.getAttacker());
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
            EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("direct_entity"));
            EntityPredicate entityPredicate2 = EntityPredicate.fromJson(jsonObject.get("source_entity"));
            return new DamageSourcePredicate(boolean_, boolean_2, boolean_3, boolean_4, boolean_5, boolean_6, boolean_7, entityPredicate, entityPredicate2);
        } else {
            return ANY;
        }
    }

    @Nullable
    private static Boolean parseOption(JsonObject jsonObject, String string) {
        return jsonObject.has(string) ? JsonUtils.getBoolean(jsonObject, string) : null;
    }
}

