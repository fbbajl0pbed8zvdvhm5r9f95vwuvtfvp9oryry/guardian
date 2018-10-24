package net.minecraft.unmapped;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.util.JsonUtils;

public class C_89228467 {
    public static final C_89228467 f_99536657 = new C_89228467.C_21009309().m_21922300();
    @Nullable
    private final Boolean f_41486427;
    @Nullable
    private final Boolean f_33749140;
    @Nullable
    private final Boolean f_72840190;
    @Nullable
    private final Boolean f_32951722;
    @Nullable
    private final Boolean f_33638885;

    public C_89228467(
        @Nullable Boolean boolean_, @Nullable Boolean boolean_2, @Nullable Boolean boolean_3, @Nullable Boolean boolean_4, @Nullable Boolean boolean_5
    ) {
        this.f_41486427 = boolean_;
        this.f_33749140 = boolean_2;
        this.f_72840190 = boolean_3;
        this.f_32951722 = boolean_4;
        this.f_33638885 = boolean_5;
    }

    public boolean m_15435107(Entity entity) {
        if (this.f_41486427 != null && entity.isOnFire() != this.f_41486427) {
            return false;
        } else if (this.f_33749140 != null && entity.isSneaking() != this.f_33749140) {
            return false;
        } else if (this.f_72840190 != null && entity.isSprinting() != this.f_72840190) {
            return false;
        } else {
            return this.f_32951722 != null && entity.isSwimming() != this.f_32951722
                ? false
                : this.f_33638885 == null || !(entity instanceof LivingEntity) || ((LivingEntity)entity).isBaby() == this.f_33638885;
        }
    }

    @Nullable
    private static Boolean m_38374443(JsonObject jsonObject, String string) {
        return jsonObject.has(string) ? JsonUtils.getBoolean(jsonObject, string) : null;
    }

    public static C_89228467 m_28034769(@Nullable JsonElement jsonElement) {
        if (jsonElement != null && !jsonElement.isJsonNull()) {
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "entity flags");
            Boolean boolean_ = m_38374443(jsonObject, "is_on_fire");
            Boolean boolean_2 = m_38374443(jsonObject, "is_sneaking");
            Boolean boolean_3 = m_38374443(jsonObject, "is_sprinting");
            Boolean boolean_4 = m_38374443(jsonObject, "is_swimming");
            Boolean boolean_5 = m_38374443(jsonObject, "is_baby");
            return new C_89228467(boolean_, boolean_2, boolean_3, boolean_4, boolean_5);
        } else {
            return f_99536657;
        }
    }

    private void m_43699442(JsonObject jsonObject, String string, @Nullable Boolean boolean_) {
        if (boolean_ != null) {
            jsonObject.addProperty(string, boolean_);
        }
    }

    public JsonElement m_67541263() {
        if (this == f_99536657) {
            return JsonNull.INSTANCE;
        }

        JsonObject jsonObject = new JsonObject();
        this.m_43699442(jsonObject, "is_on_fire", this.f_41486427);
        this.m_43699442(jsonObject, "is_sneaking", this.f_33749140);
        this.m_43699442(jsonObject, "is_sprinting", this.f_72840190);
        this.m_43699442(jsonObject, "is_swimming", this.f_32951722);
        this.m_43699442(jsonObject, "is_baby", this.f_33638885);
        return jsonObject;
    }

    public static class C_21009309 {
        @Nullable
        private Boolean f_73101648;
        @Nullable
        private Boolean f_46897589;
        @Nullable
        private Boolean f_18659089;
        @Nullable
        private Boolean f_02512159;
        @Nullable
        private Boolean f_53474180;

        public static C_89228467.C_21009309 m_19420146() {
            return new C_89228467.C_21009309();
        }

        public C_89228467.C_21009309 m_20016786(@Nullable Boolean boolean_) {
            this.f_73101648 = boolean_;
            return this;
        }

        public C_89228467 m_21922300() {
            return new C_89228467(this.f_73101648, this.f_46897589, this.f_18659089, this.f_02512159, this.f_53474180);
        }
    }
}

