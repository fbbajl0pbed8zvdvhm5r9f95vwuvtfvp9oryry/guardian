package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEventAction;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEventAction;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class class_1988 implements JsonDeserializer, JsonSerializer {
    public Style deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        if (var1.isJsonObject()) {
            Style var4 = new Style();
            JsonObject var5 = var1.getAsJsonObject();
            if (var5 == null) {
                return null;
            }

            if (var5.has("bold")) {
                Style.method_7493(var4, var5.get("bold").getAsBoolean());
            }

            if (var5.has("italic")) {
                Style.method_7497(var4, var5.get("italic").getAsBoolean());
            }

            if (var5.has("underlined")) {
                Style.method_7501(var4, var5.get("underlined").getAsBoolean());
            }

            if (var5.has("strikethrough")) {
                Style.method_7505(var4, var5.get("strikethrough").getAsBoolean());
            }

            if (var5.has("obfuscated")) {
                Style.method_7509(var4, var5.get("obfuscated").getAsBoolean());
            }

            if (var5.has("color")) {
                Style.method_7490(var4, var3.deserialize(var5.get("color"), Formatting.class));
            }

            if (var5.has("insertion")) {
                Style.method_10620(var4, var5.get("insertion").getAsString());
            }

            if (var5.has("clickEvent")) {
                JsonObject var6 = var5.getAsJsonObject("clickEvent");
                if (var6 != null) {
                    JsonPrimitive var7 = var6.getAsJsonPrimitive("action");
                    ClickEventAction var8 = var7 == null ? null : ClickEventAction.byName(var7.getAsString());
                    JsonPrimitive var9 = var6.getAsJsonPrimitive("value");
                    String var10 = var9 == null ? null : var9.getAsString();
                    if (var8 != null && var10 != null && var8.isUserDefinable()) {
                        Style.method_7491(var4, new ClickEvent(var8, var10));
                    }
                }
            }

            if (var5.has("hoverEvent")) {
                JsonObject var11 = var5.getAsJsonObject("hoverEvent");
                if (var11 != null) {
                    JsonPrimitive var12 = var11.getAsJsonPrimitive("action");
                    HoverEventAction var13 = var12 == null ? null : HoverEventAction.byName(var12.getAsString());
                    Text var14 = var3.deserialize(var11.get("value"), Text.class);
                    if (var13 != null && var14 != null && var13.isUserDefinable()) {
                        Style.method_7492(var4, new HoverEvent(var13, var14));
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
        if (Style.method_7496(var1) != null) {
            var4.addProperty("bold", Style.method_7496(var1));
        }

        if (Style.method_7500(var1) != null) {
            var4.addProperty("italic", Style.method_7500(var1));
        }

        if (Style.method_7504(var1) != null) {
            var4.addProperty("underlined", Style.method_7504(var1));
        }

        if (Style.method_7508(var1) != null) {
            var4.addProperty("strikethrough", Style.method_7508(var1));
        }

        if (Style.method_7512(var1) != null) {
            var4.addProperty("obfuscated", Style.method_7512(var1));
        }

        if (Style.method_7514(var1) != null) {
            var4.add("color", var3.serialize(Style.method_7514(var1)));
        }

        if (Style.method_10622(var1) != null) {
            var4.add("insertion", var3.serialize(Style.method_10622(var1)));
        }

        if (Style.method_7516(var1) != null) {
            JsonObject var5 = new JsonObject();
            var5.addProperty("action", Style.method_7516(var1).getAction().getName());
            var5.addProperty("value", Style.method_7516(var1).getValue());
            var4.add("clickEvent", var5);
        }

        if (Style.method_7518(var1) != null) {
            JsonObject var6 = new JsonObject();
            var6.addProperty("action", Style.method_7518(var1).getAction().getName());
            var6.add("value", var3.serialize(Style.method_7518(var1).getValue()));
            var4.add("hoverEvent", var6);
        }

        return var4;
    }
}

