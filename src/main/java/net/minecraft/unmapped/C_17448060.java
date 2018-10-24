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

public class C_17448060 implements LootEntityProperty {
    @Nullable
    private final Boolean f_06894437;
    @Nullable
    private final Boolean f_75428963;

    private C_17448060(@Nullable Boolean boolean_, @Nullable Boolean boolean_2) {
        this.f_06894437 = boolean_;
        this.f_75428963 = boolean_2;
    }

    public boolean test(LootContext lootContext) {
        ServerWorld serverWorld = lootContext.getWorld();
        return this.f_06894437 != null && this.f_06894437 != serverWorld.isRaining()
            ? false
            : this.f_75428963 == null || this.f_75428963 == serverWorld.isThundering();
    }

    public static class C_73681122 extends LootEntityProperty.C_76358819<C_17448060> {
        public C_73681122() {
            super(new Identifier("weather_check"), C_17448060.class);
        }

        public void m_63785635(JsonObject jsonObject, C_17448060 c_17448060, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("raining", c_17448060.f_06894437);
            jsonObject.addProperty("thundering", c_17448060.f_75428963);
        }

        public C_17448060 m_84000789(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            Boolean boolean_ = jsonObject.has("raining") ? JsonUtils.getBoolean(jsonObject, "raining") : null;
            Boolean boolean_2 = jsonObject.has("thundering") ? JsonUtils.getBoolean(jsonObject, "thundering") : null;
            return new C_17448060(boolean_, boolean_2);
        }
    }
}

