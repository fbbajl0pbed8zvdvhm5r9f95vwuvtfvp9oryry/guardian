package net.minecraft.advancement.criterion;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.JsonUtils;

public class DamagePredicate {
    public static final DamagePredicate ANY = DamagePredicate.Instance.damageInstance().build();
    private final NumberPredicate dealt;
    private final NumberPredicate taken;
    private final EntityPredicate entity;
    private final Boolean blocked;
    private final DamageSourcePredicate source;

    public DamagePredicate() {
        this.dealt = NumberPredicate.ANY;
        this.taken = NumberPredicate.ANY;
        this.entity = EntityPredicate.ANY;
        this.blocked = null;
        this.source = DamageSourcePredicate.ANY;
    }

    public DamagePredicate(
        NumberPredicate numberPredicate,
        NumberPredicate numberPredicate2,
        EntityPredicate entityPredicate,
        @Nullable Boolean boolean_,
        DamageSourcePredicate damageSourcePredicate
    ) {
        this.dealt = numberPredicate;
        this.taken = numberPredicate2;
        this.entity = entityPredicate;
        this.blocked = boolean_;
        this.source = damageSourcePredicate;
    }

    public boolean matches(ServerPlayerEntity serverPlayerEntity, DamageSource damageSource, float f, float g, boolean bl) {
        if (this == ANY) {
            return true;
        } else if (!this.dealt.matches(f)) {
            return false;
        } else if (!this.taken.matches(g)) {
            return false;
        } else if (!this.entity.matches(serverPlayerEntity, damageSource.getAttacker())) {
            return false;
        } else {
            return this.blocked != null && this.blocked != bl ? false : this.source.matches(serverPlayerEntity, damageSource);
        }
    }

    public static DamagePredicate fromJson(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "damage");
            NumberPredicate numberPredicate = NumberPredicate.fromJson(jsonObject.get("dealt"));
            NumberPredicate numberPredicate2 = NumberPredicate.fromJson(jsonObject.get("taken"));
            Boolean boolean_ = jsonObject.has("blocked") ? JsonUtils.getBoolean(jsonObject, "blocked") : null;
            EntityPredicate entityPredicate = EntityPredicate.fromJson(jsonObject.get("source_entity"));
            DamageSourcePredicate damageSourcePredicate = DamageSourcePredicate.fromJson(jsonObject.get("type"));
            return new DamagePredicate(numberPredicate, numberPredicate2, entityPredicate, boolean_, damageSourcePredicate);
        } else {
            return ANY;
        }
    }

    public JsonElement toJson() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        jsonObject.add("dealt", this.dealt.toJson());
        jsonObject.add("taken", this.taken.toJson());
        jsonObject.add("source_entity", this.entity.toJson());
        jsonObject.add("type", this.source.toJson());
        if (this.blocked != null) {
            jsonObject.addProperty("blocked", this.blocked);
        }

        return jsonObject;
    }

    public static class Instance {
        private NumberPredicate dealt = NumberPredicate.ANY;
        private NumberPredicate taken = NumberPredicate.ANY;
        private EntityPredicate entity = EntityPredicate.ANY;
        private Boolean blocked;
        private DamageSourcePredicate source = DamageSourcePredicate.ANY;

        public static DamagePredicate.Instance damageInstance() {
            return new DamagePredicate.Instance();
        }

        public DamagePredicate.Instance blocked(Boolean boolean_) {
            this.blocked = boolean_;
            return this;
        }

        public DamagePredicate.Instance type(DamageSourcePredicate.Instance instance) {
            this.source = instance.build();
            return this;
        }

        public DamagePredicate build() {
            return new DamagePredicate(this.dealt, this.taken, this.entity, this.blocked, this.source);
        }
    }
}

