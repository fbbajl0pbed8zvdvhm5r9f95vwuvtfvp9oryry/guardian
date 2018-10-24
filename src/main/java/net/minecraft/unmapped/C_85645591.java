package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import java.util.Map;
import net.minecraft.resource.Identifier;
import net.minecraft.util.JsonUtils;
import net.minecraft.world.gen.loot.RandomNumberBounds;

public class C_85645591 {
    private static final Map<Identifier, Class<? extends C_31499326>> f_63481212 = Maps.newHashMap();

    public static C_31499326 m_14066402(JsonElement jsonElement, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        if (jsonElement.isJsonPrimitive()) {
            return jsonDeserializationContext.deserialize(jsonElement, C_47931295.class);
        } else {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            String string = JsonUtils.getStringOrDefault(jsonObject, "type", C_31499326.f_45539706.toString());
            Class<? extends C_31499326> class_ = f_63481212.get(new Identifier(string));
            if (class_ == null) {
                throw new JsonParseException("Unknown generator: " + string);
            } else {
                return jsonDeserializationContext.deserialize(jsonObject, class_);
            }
        }
    }

    public static JsonElement m_04300368(C_31499326 c_31499326, JsonSerializationContext jsonSerializationContext) {
        JsonElement jsonElement = jsonSerializationContext.serialize(c_31499326);
        if (jsonElement.isJsonObject()) {
            jsonElement.getAsJsonObject().addProperty("type", c_31499326.m_97146588().toString());
        }

        return jsonElement;
    }

    static {
        f_63481212.put(C_31499326.f_45539706, RandomNumberBounds.class);
        f_63481212.put(C_31499326.f_51600594, C_76037924.class);
        f_63481212.put(C_31499326.f_18349335, C_47931295.class);
    }
}

