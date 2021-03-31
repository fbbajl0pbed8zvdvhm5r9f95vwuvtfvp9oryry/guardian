package net.minecraft.world.level.storage.loot.predicates;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;

public class WeatherCheck implements LootItemCondition {
    @Nullable
    private final Boolean isRaining;
    @Nullable
    private final Boolean isThundering;

    private WeatherCheck(@Nullable Boolean boolean_, @Nullable Boolean boolean_2) {
        this.isRaining = boolean_;
        this.isThundering = boolean_2;
    }

    public LootItemConditionType getType() {
        return LootItemConditions.WEATHER_CHECK;
    }

    public boolean test(LootContext lootContext) {
        ServerLevel serverLevel = lootContext.getLevel();
        if (this.isRaining != null && this.isRaining != serverLevel.isRaining()) {
            return false;
        } else {
            return this.isThundering == null || this.isThundering == serverLevel.isThundering();
        }
    }

    public static Builder weather() {
        return new Builder();
    }

    public static class Serializer implements net.minecraft.world.level.storage.loot.Serializer<WeatherCheck> {
        public void serialize(JsonObject jsonObject, WeatherCheck weatherCheck, JsonSerializationContext jsonSerializationContext) {
            jsonObject.addProperty("raining", weatherCheck.isRaining);
            jsonObject.addProperty("thundering", weatherCheck.isThundering);
        }

        public WeatherCheck deserialize(JsonObject jsonObject, JsonDeserializationContext jsonDeserializationContext) {
            Boolean boolean_ = jsonObject.has("raining") ? GsonHelper.getAsBoolean(jsonObject, "raining") : null;
            Boolean boolean_2 = jsonObject.has("thundering") ? GsonHelper.getAsBoolean(jsonObject, "thundering") : null;
            return new WeatherCheck(boolean_, boolean_2);
        }
    }

    public static class Builder implements LootItemCondition.Builder {
        @Nullable
        private Boolean isRaining;
        @Nullable
        private Boolean isThundering;

        public Builder setRaining(@Nullable Boolean boolean_) {
            this.isRaining = boolean_;
            return this;
        }

        public Builder setThundering(@Nullable Boolean boolean_) {
            this.isThundering = boolean_;
            return this;
        }

        public WeatherCheck build() {
            return new WeatherCheck(this.isRaining, this.isThundering);
        }
    }
}

