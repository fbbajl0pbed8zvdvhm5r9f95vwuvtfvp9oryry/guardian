package net.minecraft.unmapped;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_3861833 implements LootEntityProperty {
    @Nullable
    private final Boolean f_0830862;
    @Nullable
    private final Boolean f_0263350;

    private C_3861833(@Nullable Boolean boolean_, @Nullable Boolean boolean_2) {
        this.f_0830862 = boolean_;
        this.f_0263350 = boolean_2;
    }

    public boolean test(LootContext lootContext) {
        ServerWorld serverWorld = lootContext.getWorld();
        return this.f_0830862 != null && this.f_0830862 != serverWorld.isRaining()
            ? false
            : this.f_0263350 == null || this.f_0263350 == serverWorld.isThundering();
    }

    public static class C_7627944 extends LootEntityProperty.C_8711434<C_3861833> {
        public C_7627944() {
            super(new Identifier("weather_check"), C_3861833.class);
        }

        public void m_7088413(JsonObject jsonObject, C_3861833 c_3861833, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("raining", c_3861833.f_0830862);
            jsonObject.addProperty("thundering", c_3861833.f_0263350);
        }

        public C_3861833 m_6542729(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            Boolean boolean_ = jsonObject.has("raining") ? JsonUtils.getBoolean(jsonObject, "raining") : null;
            Boolean boolean_2 = jsonObject.has("thundering") ? JsonUtils.getBoolean(jsonObject, "thundering") : null;
            return new C_3861833(boolean_, boolean_2);
        }
    }
}

