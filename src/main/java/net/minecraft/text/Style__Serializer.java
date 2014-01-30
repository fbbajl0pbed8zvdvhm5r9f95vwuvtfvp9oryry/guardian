package net.minecraft.text;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;

public class Style__Serializer implements JsonDeserializer, JsonSerializer {
    public Style deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        if (var1.isJsonObject()) {
            Style var4 = new Style();
            JsonObject var5 = var1.getAsJsonObject();
            if (var5 == null) {
                return null;
            }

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

            if (var5.has("insertion")) {
                Style.m_69326397(var4, var5.get("insertion").getAsString());
            }

            if (var5.has("clickEvent")) {
                JsonObject var6 = var5.getAsJsonObject("clickEvent");
                if (var6 != null) {
                    JsonPrimitive var7 = var6.getAsJsonPrimitive("action");
                    ClickEvent__Action var8 = var7 == null ? null : ClickEvent__Action.byKey(var7.getAsString());
                    JsonPrimitive var9 = var6.getAsJsonPrimitive("value");
                    String var10 = var9 == null ? null : var9.getAsString();
                    if (var8 != null && var10 != null && var8.allowFromRemoteSource()) {
                        Style.setClickEvent(var4, new ClickEvent(var8, var10));
                    }
                }
            }

            if (var5.has("hoverEvent")) {
                JsonObject var11 = var5.getAsJsonObject("hoverEvent");
                if (var11 != null) {
                    JsonPrimitive var12 = var11.getAsJsonPrimitive("action");
                    HoverEvent__Action var13 = var12 == null ? null : HoverEvent__Action.byKey(var12.getAsString());
                    Text var14 = var3.deserialize(var11.get("value"), Text.class);
                    if (var13 != null && var14 != null && var13.allowFromRemoteSource()) {
                        Style.setHoverEvent(var4, new HoverEvent(var13, var14));
                    }
                }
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

        if (Style.m_02696298(var1) != null) {
            var4.add("insertion", var3.serialize(Style.m_02696298(var1)));
        }

        if (Style.getClickEvent(var1) != null) {
            JsonObject var5 = new JsonObject();
            var5.addProperty("action", Style.getClickEvent(var1).getAction().getKey());
            var5.addProperty("value", Style.getClickEvent(var1).getValue());
            var4.add("clickEvent", var5);
        }

        if (Style.getHoverEvent(var1) != null) {
            JsonObject var6 = new JsonObject();
            var6.addProperty("action", Style.getHoverEvent(var1).getAction().getKey());
            var6.add("value", var3.serialize(Style.getHoverEvent(var1).getValue()));
            var4.add("hoverEvent", var6);
        }

        return var4;
    }
}

