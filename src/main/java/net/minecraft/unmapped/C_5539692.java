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

public class C_5539692 {
    private static final Map<Identifier, Class<? extends C_1018704>> f_0808896 = Maps.newHashMap();

    public static C_1018704 m_3257235(JsonElement jsonElement, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        if (jsonElement.isJsonPrimitive()) {
            return jsonDeserializationContext.deserialize(jsonElement, C_8416772.class);
        } else {
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            String string = JsonUtils.getStringOrDefault(jsonObject, "type", C_1018704.f_3466732.toString());
            Class<? extends C_1018704> class_ = f_0808896.get(new Identifier(string));
            if (class_ == null) {
                throw new JsonParseException("Unknown generator: " + string);
            } else {
                return jsonDeserializationContext.deserialize(jsonObject, class_);
            }
        }
    }

    public static JsonElement m_2278500(C_1018704 c_1018704, JsonSerializationContext jsonSerializationContext) {
        JsonElement jsonElement = jsonSerializationContext.serialize(c_1018704);
        if (jsonElement.isJsonObject()) {
            jsonElement.getAsJsonObject().addProperty("type", c_1018704.m_0832449().toString());
        }

        return jsonElement;
    }

    static {
        f_0808896.put(C_1018704.f_3466732, RandomNumberBounds.class);
        f_0808896.put(C_1018704.f_1947263, C_2840221.class);
        f_0808896.put(C_1018704.f_1517870, C_8416772.class);
    }
}

