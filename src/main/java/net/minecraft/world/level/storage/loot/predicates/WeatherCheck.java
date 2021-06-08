package net.minecraft.world.level.storage.loot.predicates;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.LootContext;

/**
 * A LootItemCondition that checks whether it currently raining or trhundering.
 * Both checks are optional.
 */
public class WeatherCheck implements LootItemCondition {
    @Nullable
    final Boolean isRaining;
    @Nullable
    final Boolean isThundering;

    WeatherCheck(@Nullable Boolean isRaining, @Nullable Boolean isThundering) {
        this.isRaining = isRaining;
        this.isThundering = isThundering;
    }

    @Override
    public LootItemConditionType getType() {
        return LootItemConditions.WEATHER_CHECK;
    }

    public boolean test(LootContext lootContext) {
        ServerLevel serverLevel = lootContext.getLevel();
        return this.isRaining != null && this.isRaining != serverLevel.isRaining()
            ? false
            : this.isThundering == null || this.isThundering == serverLevel.isThundering();
    }

    public static WeatherCheck.Builder weather() {
        return new WeatherCheck.Builder();
    }

    public static class Builder implements LootItemCondition.Builder {
        @Nullable
        private Boolean isRaining;
        @Nullable
        private Boolean isThundering;

        public WeatherCheck.Builder setRaining(@Nullable Boolean isRaining) {
            this.isRaining = isRaining;
            return this;
        }

        public WeatherCheck.Builder setThundering(@Nullable Boolean isThundering) {
            this.isThundering = isThundering;
            return this;
        }

        public WeatherCheck build() {
            return new WeatherCheck(this.isRaining, this.isThundering);
        }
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
}

