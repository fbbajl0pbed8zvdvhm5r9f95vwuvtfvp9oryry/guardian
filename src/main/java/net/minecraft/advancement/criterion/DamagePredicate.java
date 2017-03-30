package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.util.JsonUtils;

public class DamagePredicate {
    public static DamagePredicate ANY = new DamagePredicate();
    private final NumberPredicate dealt;
    private final NumberPredicate taken;
    private final EntityPredicate entity;
    private final Boolean blocked;
    private final Boolean f_25604324;
    private final Boolean f_59320097;
    private final Boolean f_86392767;
    private final Boolean f_00146625;
    private final Boolean f_12567627;
    private final Boolean f_79611834;
    private final Boolean f_88930831;

    public DamagePredicate() {
        this.dealt = NumberPredicate.ANY;
        this.taken = NumberPredicate.ANY;
        this.entity = EntityPredicate.ANY;
        this.blocked = null;
        this.f_25604324 = null;
        this.f_59320097 = null;
        this.f_86392767 = null;
        this.f_00146625 = null;
        this.f_12567627 = null;
        this.f_79611834 = null;
        this.f_88930831 = null;
    }

    public DamagePredicate(
        NumberPredicate numberPredicate,
        NumberPredicate numberPredicate2,
        EntityPredicate entityPredicate,
        @Nullable Boolean boolean_,
        @Nullable Boolean boolean_2,
        @Nullable Boolean boolean_3,
        @Nullable Boolean boolean_4,
        @Nullable Boolean boolean_5,
        @Nullable Boolean boolean_6,
        @Nullable Boolean boolean_7,
        @Nullable Boolean boolean_8
    ) {
        this.dealt = numberPredicate;
        this.taken = numberPredicate2;
        this.entity = entityPredicate;
        this.blocked = boolean_;
        this.f_25604324 = boolean_2;
        this.f_59320097 = boolean_3;
        this.f_86392767 = boolean_4;
        this.f_00146625 = boolean_5;
        this.f_12567627 = boolean_6;
        this.f_79611834 = boolean_7;
        this.f_88930831 = boolean_8;
    }

    public boolean matches(DamageSource damageSource, float f, float g, boolean bl) {
        if (this == ANY) {
            return true;
        } else if (!this.dealt.matches(f)) {
            return false;
        } else if (!this.taken.matches(g)) {
            return false;
        } else if (!this.entity.matches(damageSource.getAttacker())) {
            return false;
        } else if (this.blocked != null && this.blocked != bl) {
            return false;
        } else if (this.f_25604324 != null && this.f_25604324 != damageSource.isProjectile()) {
            return false;
        } else if (this.f_59320097 != null && this.f_59320097 != damageSource.isExplosive()) {
            return false;
        } else if (this.f_86392767 != null && this.f_86392767 != damageSource.bypassesArmor()) {
            return false;
        } else if (this.f_00146625 != null && this.f_00146625 != damageSource.isOutOfWorld()) {
            return false;
        } else if (this.f_12567627 != null && this.f_12567627 != damageSource.isUnblockable()) {
            return false;
        } else {
            return this.f_79611834 != null && this.f_79611834 != damageSource.isFire()
                ? false
                : this.f_88930831 == null || this.f_88930831 == damageSource.getMagic();
        }
    }

    public static DamagePredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "damage type");
            Boolean boolean_ = m_09713786(jsonObject, "is_projectile");
            Boolean boolean_2 = m_09713786(jsonObject, "is_explosion");
            Boolean boolean_3 = m_09713786(jsonObject, "bypasses_armor");
            Boolean boolean_4 = m_09713786(jsonObject, "bypasses_invulnerability");
            Boolean boolean_5 = m_09713786(jsonObject, "bypasses_magic");
            Boolean boolean_6 = m_09713786(jsonObject, "is_fire");
            Boolean boolean_7 = m_09713786(jsonObject, "is_magic");
            NumberPredicate numberPredicate = NumberPredicate.fromJson(jsonObject.get("dealt"));
            NumberPredicate numberPredicate2 = NumberPredicate.fromJson(jsonObject.get("taken"));
            Boolean boolean_8 = jsonObject.has("blocked") ? JsonUtils.getBoolean(jsonObject, "blocked") : null;
            EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("source_entity"));
            return new DamagePredicate(
                numberPredicate, numberPredicate2, entityPredicate, boolean_8, boolean_, boolean_2, boolean_3, boolean_4, boolean_5, boolean_6, boolean_7
            );
        } else {
            return ANY;
        }
    }

    @Nullable
    private static Boolean m_09713786(JsonObject jsonObject, String string) {
        return jsonObject.has(string) ? JsonUtils.getBoolean(jsonObject, string) : null;
    }
}

