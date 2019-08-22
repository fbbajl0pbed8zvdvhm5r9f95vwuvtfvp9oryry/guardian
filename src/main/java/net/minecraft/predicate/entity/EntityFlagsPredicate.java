package net.minecraft.predicate.entity;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.JsonHelper;

public class EntityFlagsPredicate {
    public static final EntityFlagsPredicate ANY = new EntityFlagsPredicate.Builder().build();
    @Nullable
    private final Boolean isOnFire;
    @Nullable
    private final Boolean isSneaking;
    @Nullable
    private final Boolean isSprinting;
    @Nullable
    private final Boolean isSwimming;
    @Nullable
    private final Boolean isBaby;

    public EntityFlagsPredicate(
        @Nullable Boolean boolean_, @Nullable Boolean boolean_2, @Nullable Boolean boolean_3, @Nullable Boolean boolean_4, @Nullable Boolean boolean_5
    ) {
        this.isOnFire = boolean_;
        this.isSneaking = boolean_2;
        this.isSprinting = boolean_3;
        this.isSwimming = boolean_4;
        this.isBaby = boolean_5;
    }

    public boolean test(Entity entity) {
        if (this.isOnFire != null && entity.isOnFire() != this.isOnFire) {
            return false;
        } else if (this.isSneaking != null && entity.isInSneakingPose() != this.isSneaking) {
            return false;
        } else if (this.isSprinting != null && entity.isSprinting() != this.isSprinting) {
            return false;
        } else {
            return this.isSwimming != null && entity.isSwimming() != this.isSwimming
                ? false
                : this.isBaby == null || !(entity instanceof LivingEntity) || ((LivingEntity)entity).isBaby() == this.isBaby;
        }
    }

    @Nullable
    private static Boolean deserializeBoolean(JsonObject jsonObject, String string) {
        return jsonObject.has(string) ? JsonHelper.getBoolean(jsonObject, string) : null;
    }

    public static EntityFlagsPredicate deserialize(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonHelper.asObject(jsonElement, "entity flags");
            Boolean boolean_ = deserializeBoolean(jsonObject, "is_on_fire");
            Boolean boolean_2 = deserializeBoolean(jsonObject, "is_sneaking");
            Boolean boolean_3 = deserializeBoolean(jsonObject, "is_sprinting");
            Boolean boolean_4 = deserializeBoolean(jsonObject, "is_swimming");
            Boolean boolean_5 = deserializeBoolean(jsonObject, "is_baby");
            return new EntityFlagsPredicate(boolean_, boolean_2, boolean_3, boolean_4, boolean_5);
        } else {
            return ANY;
        }
    }

    private void serializeBoolean(JsonObject jsonObject, String string, @Nullable Boolean boolean_) {
        if (boolean_ != null) {
            jsonObject.addProperty(string, boolean_);
        }
    }

    public JsonElement serialize() {
        if (this == ANY) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        this.serializeBoolean(jsonObject, "is_on_fire", this.isOnFire);
        this.serializeBoolean(jsonObject, "is_sneaking", this.isSneaking);
        this.serializeBoolean(jsonObject, "is_sprinting", this.isSprinting);
        this.serializeBoolean(jsonObject, "is_swimming", this.isSwimming);
        this.serializeBoolean(jsonObject, "is_baby", this.isBaby);
        return jsonObject;
    }

    public static class Builder {
        @Nullable
        private Boolean isOnFire;
        @Nullable
        private Boolean isSneaking;
        @Nullable
        private Boolean isSprinting;
        @Nullable
        private Boolean isSwimming;
        @Nullable
        private Boolean isBaby;

        public static EntityFlagsPredicate.Builder create() {
            return new EntityFlagsPredicate.Builder();
        }

        public EntityFlagsPredicate.Builder onFire(@Nullable Boolean boolean_) {
            this.isOnFire = boolean_;
            return this;
        }

        public EntityFlagsPredicate build() {
            return new EntityFlagsPredicate(this.isOnFire, this.isSneaking, this.isSprinting, this.isSwimming, this.isBaby);
        }
    }
}

