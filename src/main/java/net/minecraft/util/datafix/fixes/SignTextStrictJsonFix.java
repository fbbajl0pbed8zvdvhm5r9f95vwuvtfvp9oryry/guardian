package net.minecraft.util.datafix.fixes;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.function.Function;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringUtils;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_17592268;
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

    public SignTextStrictJsonFix(int i, boolean bl) {
        super(i, bl, "BlockEntitySignTextStrictJsonFix", C_17592268.f_52617100, "Sign");
    }

    private void fixLine(NbtCompound nbtCompound, String string) {
        String string2 = nbtCompound.getString(string);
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

        nbtCompound.putString(string, Text.Serializer.toJson(text));
    }

    @Override
    protected C_32811432<?> m_25970257(C_32811432<?> c_32811432) {
        return this.m_48005154(c_32811432, nbtCompound -> {
            this.fixLine(nbtCompound, "Text1");
            this.fixLine(nbtCompound, "Text2");
            this.fixLine(nbtCompound, "Text3");
            this.fixLine(nbtCompound, "Text4");
            return nbtCompound;
        });
    }

    private C_32811432<?> m_48005154(C_32811432<?> c_32811432, Function<NbtCompound, NbtCompound> function) {
        return c_32811432.m_21880976(C_17592268.m_30097819().m_83153719(), function, false);
    }
}

