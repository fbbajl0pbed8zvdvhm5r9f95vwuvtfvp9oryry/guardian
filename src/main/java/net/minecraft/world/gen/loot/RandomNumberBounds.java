package net.minecraft.world.gen.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Random;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_31499326;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.math.MathHelper;

public class RandomNumberBounds implements C_31499326 {
    private final float min;
    private final float max;

    public RandomNumberBounds(float f, float g) {
        this.min = f;
        this.max = g;
    }

    public RandomNumberBounds(float f) {
        this.min = f;
        this.max = f;
    }

    public static RandomNumberBounds between(float f, float g) {
        return new RandomNumberBounds(f, g);
    }

    public float getMin() {
        return this.min;
    }

    public float getMax() {
        return this.max;
    }

    @Override
    public int getInt(Random random) {
        return MathHelper.nextInt(random, MathHelper.floor(this.min), MathHelper.floor(this.max));
    }

    public float getFloat(Random random) {
        return MathHelper.nextFloat(random, this.min, this.max);
    }

    public boolean contains(int i) {
        return i <= this.max && i >= this.min;
    }

    @Override
    public Identifier m_97146588() {
        return f_45539706;
    }

    public static class Serializer implements JsonDeserializer<RandomNumberBounds>, JsonSerializer<RandomNumberBounds> {
        public RandomNumberBounds deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            if (JsonUtils.isNumber(jsonElement)) {
                return new RandomNumberBounds(JsonUtils.asFloat(jsonElement, "value"));
            }

            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "value");
            float f = JsonUtils.getFloat(jsonObject, "min");
            float g = JsonUtils.getFloat(jsonObject, "max");
            return new RandomNumberBounds(f, g);
        }

        public JsonElement serialize(RandomNumberBounds randomNumberBounds, Type type, JsonSerializationContext jsonSerializationContext) {
            if (randomNumberBounds.min == randomNumberBounds.max) {
                return new JsonPrimitive(randomNumberBounds.min);
            }

            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("min", randomNumberBounds.min);
            jsonObject.addProperty("max", randomNumberBounds.max);
            return jsonObject;
        }
    }
}

