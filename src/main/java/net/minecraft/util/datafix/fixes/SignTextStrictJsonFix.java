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
import net.minecraft.unmapped.C_16776919;
import net.minecraft.unmapped.C_17592268;
import net.minecraft.unmapped.C_22499196;
import net.minecraft.unmapped.C_32811432;
import net.minecraft.unmapped.C_44893374;
import net.minecraft.util.JsonUtils;

public class SignTextStrictJsonFix extends C_44893374 {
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

    public SignTextStrictJsonFix(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl, "BlockEntitySignTextStrictJsonFix", C_17592268.f_52617100, "Sign");
    }

    private C_22499196<?> fixLine(C_22499196<?> c_22499196, String string) {
        String string2 = c_22499196.m_54032749(string);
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

        return c_22499196.m_19569765(string, c_22499196.m_87124683(Text.Serializer.toJson(text)));
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return c_32811432.m_21880976(C_17592268.m_72489512(), c_22499196 -> {
            c_22499196 = this.fixLine(c_22499196, "Text1");
            c_22499196 = this.fixLine(c_22499196, "Text2");
            c_22499196 = this.fixLine(c_22499196, "Text3");
            return this.fixLine(c_22499196, "Text4");
        });
    }
}

