package net.minecraft.unmapped;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.JsonUtils;

public class C_6168363 {
    public static final C_6168363 f_0299142 = new C_6168363.C_1845864().m_0125530();
    @Nullable
    private final Boolean f_9394442;
    @Nullable
    private final Boolean f_6611527;
    @Nullable
    private final Boolean f_6430035;
    @Nullable
    private final Boolean f_7864478;
    @Nullable
    private final Boolean f_8419252;

    public C_6168363(
        @Nullable Boolean boolean_, @Nullable Boolean boolean_2, @Nullable Boolean boolean_3, @Nullable Boolean boolean_4, @Nullable Boolean boolean_5
    ) {
        this.f_9394442 = boolean_;
        this.f_6611527 = boolean_2;
        this.f_6430035 = boolean_3;
        this.f_7864478 = boolean_4;
        this.f_8419252 = boolean_5;
    }

    public boolean m_7168623(Entity entity) {
        if (this.f_9394442 != null && entity.isOnFire() != this.f_9394442) {
            return false;
        } else if (this.f_6611527 != null && entity.isSneaking() != this.f_6611527) {
            return false;
        } else if (this.f_6430035 != null && entity.isSprinting() != this.f_6430035) {
            return false;
        } else {
            return this.f_7864478 != null && entity.isSwimming() != this.f_7864478
                ? false
                : this.f_8419252 == null || !(entity instanceof LivingEntity) || ((LivingEntity)entity).isBaby() == this.f_8419252;
        }
    }

    @Nullable
    private static Boolean m_6887775(JsonObject jsonObject, String string) {
        return jsonObject.has(string) ? JsonUtils.getBoolean(jsonObject, string) : null;
    }

    public static C_6168363 m_3267330(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "entity flags");
            Boolean boolean_ = m_6887775(jsonObject, "is_on_fire");
            Boolean boolean_2 = m_6887775(jsonObject, "is_sneaking");
            Boolean boolean_3 = m_6887775(jsonObject, "is_sprinting");
            Boolean boolean_4 = m_6887775(jsonObject, "is_swimming");
            Boolean boolean_5 = m_6887775(jsonObject, "is_baby");
            return new C_6168363(boolean_, boolean_2, boolean_3, boolean_4, boolean_5);
        } else {
            return f_0299142;
        }
    }

    private void m_9235711(JsonObject jsonObject, String string, @Nullable Boolean boolean_) {
        if (boolean_ != null) {
            jsonObject.addProperty(string, boolean_);
        }
    }

    public JsonElement m_1302361() {
        if (this == f_0299142) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        this.m_9235711(jsonObject, "is_on_fire", this.f_9394442);
        this.m_9235711(jsonObject, "is_sneaking", this.f_6611527);
        this.m_9235711(jsonObject, "is_sprinting", this.f_6430035);
        this.m_9235711(jsonObject, "is_swimming", this.f_7864478);
        this.m_9235711(jsonObject, "is_baby", this.f_8419252);
        return jsonObject;
    }

    public static class C_1845864 {
        @Nullable
        private Boolean f_3850768;
        @Nullable
        private Boolean f_0469913;
        @Nullable
        private Boolean f_7626808;
        @Nullable
        private Boolean f_2648272;
        @Nullable
        private Boolean f_3717919;

        public static C_6168363.C_1845864 m_1507369() {
            return new C_6168363.C_1845864();
        }

        public C_6168363.C_1845864 m_0727589(@Nullable Boolean boolean_) {
            this.f_3850768 = boolean_;
            return this;
        }

        public C_6168363 m_0125530() {
            return new C_6168363(this.f_3850768, this.f_0469913, this.f_7626808, this.f_2648272, this.f_3717919);
        }
    }
}

