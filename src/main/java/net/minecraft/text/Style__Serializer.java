package net.minecraft.text;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;

public class Style__Serializer implements JsonDeserializer, JsonSerializer {
    public Style deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        if (var1.isJsonObject()) {
            Style var4 = new Style();
            JsonObject var5 = var1.getAsJsonObject();
            if (var5.has("bold")) {
                Style.setBold(var4, var5.get("bold").getAsBoolean());
            }

            if (var5.has("italic")) {
                Style.setItalic(var4, var5.get("italic").getAsBoolean());
            }

            if (var5.has("underlined")) {
                Style.setUnderline(var4, var5.get("underlined").getAsBoolean());
            }

            if (var5.has("strikethrough")) {
                Style.setStrikethrough(var4, var5.get("strikethrough").getAsBoolean());
            }

            if (var5.has("obfuscated")) {
                Style.setObfuscated(var4, var5.get("obfuscated").getAsBoolean());
            }

            if (var5.has("color")) {
                Style.setFormattingStyle(var4, var3.deserialize(var5.get("color"), Formatting.class));
            }

            return var4;
        } else {
            return null;
        }
    }

    public JsonElement serialize(Style var1, Type var2, JsonSerializationContext var3) {
        if (var1.isEmpty()) {
            return null;
        }

        JsonObject var4 = new JsonObject();
        if (Style.isBold(var1) != null) {
            var4.addProperty("bold", Style.isBold(var1));
        }

        if (Style.isItalic(var1) != null) {
            var4.addProperty("italic", Style.isItalic(var1));
        }

        if (Style.isUnderline(var1) != null) {
            var4.addProperty("underlined", Style.isUnderline(var1));
        }

        if (Style.isStrikethrough(var1) != null) {
            var4.addProperty("strikethrough", Style.isStrikethrough(var1));
        }

        if (Style.isObfuscated(var1) != null) {
            var4.addProperty("obfuscated", Style.isObfuscated(var1));
        }

        if (Style.getFormattingstyle(var1) != null) {
            var4.add("color", var3.serialize(Style.getFormattingstyle(var1)));
        }

        return var4;
    }
}

