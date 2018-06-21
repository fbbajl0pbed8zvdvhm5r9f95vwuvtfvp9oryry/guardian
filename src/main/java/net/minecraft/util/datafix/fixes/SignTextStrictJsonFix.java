package net.minecraft.util.datafix.fixes;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2367458;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_6128795;
import net.minecraft.unmapped.C_8215692;
import net.minecraft.util.JsonUtils;

public class SignTextStrictJsonFix extends C_6128795 {
    public static final Gson GSON = new GsonBuilder().registerTypeAdapter(Text.class, new JsonDeserializer<Text>() {
        public Text deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
            if (jsonElement.isJsonPrimitive()) {
                return new LiteralText(jsonElement.getAsString());
            }

            if (jsonElement.isJsonArray()) {
                JsonArray jsonArray = jsonElement.getAsJsonArray();
                Text text = null;

                for (JsonElement jsonElement2 : jsonArray) {
                    Text text2 = this.deserialize(jsonElement2, jsonElement2.getClass(), jsonDeserializationContext);
                    if (text == null) {
                        text = text2;
                    } else {
                        text.append(text2);
                    }
                }

                return text;
            } else {
                throw new JsonParseException("Don't know how to turn " + jsonElement + " into a Component");
            }
        }
    }).create();

    public SignTextStrictJsonFix(C_2367458 c_2367458, boolean bl) {
        super(c_2367458, bl, "BlockEntitySignTextStrictJsonFix", C_3580359.f_2715054, "Sign");
    }

    private C_8215692<?> fixLine(C_8215692<?> c_8215692, String string) {
        String string2 = c_8215692.m_6577351(string);
        Text text = null;
        if (!"null".equals(string2) && !StringUtils.isStringEmpty(string2)) {
            if (string2.charAt(0) == '"' && string2.charAt(string2.length() - 1) == '"'
                || string2.charAt(0) == '{' && string2.charAt(string2.length() - 1) == '}') {
                try {
                    text = JsonUtils.fromJson(GSON, string2, Text.class, true);
                    if (text == null) {
                        text = new LiteralText("");
                    }
                } catch (JsonParseException var8) {
                }

                if (text == null) {
                    try {
                        text = Text.Serializer.fromJson(string2);
                    } catch (JsonParseException var7) {
                    }
                }

                if (text == null) {
                    try {
                        text = Text.Serializer.fromJsonLenient(string2);
                    } catch (JsonParseException var6) {
                    }
                }

                if (text == null) {
                    text = new LiteralText(string2);
                }
            } else {
                text = new LiteralText(string2);
            }
        } else {
            text = new LiteralText("");
        }

        return c_8215692.m_8354728(string, c_8215692.m_7591689(Text.Serializer.toJson(text)));
    }

    @Override
    protected C_2062529<?> m_1233574(C_2062529<?> c_2062529) {
        return c_2062529.m_9613191(C_3580359.m_4619061(), c_8215692 -> {
            c_8215692 = this.fixLine(c_8215692, "Text1");
            c_8215692 = this.fixLine(c_8215692, "Text2");
            c_8215692 = this.fixLine(c_8215692, "Text3");
            return this.fixLine(c_8215692, "Text4");
        });
    }
}

