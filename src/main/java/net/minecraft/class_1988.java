package net.minecraft;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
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

            if (var5.has("clickEvent")) {
                JsonObject var6 = var5.getAsJsonObject("clickEvent");
                ClickEventAction var7 = ClickEventAction.byName(var6.getAsJsonPrimitive("action").getAsString());
                String var8 = var6.getAsJsonPrimitive("value").getAsString();
                if (var7 != null && var8 != null && var7.isUserDefinable()) {
                    Style.method_7491(var4, new ClickEvent(var7, var8));
                }
            }

            if (var5.has("hoverEvent")) {
                JsonObject var9 = var5.getAsJsonObject("hoverEvent");
                HoverEventAction var10 = HoverEventAction.byName(var9.getAsJsonPrimitive("action").getAsString());
                Text var11 = var3.deserialize(var9.get("value"), Text.class);
                if (var10 != null && var11 != null && var10.isUserDefinable()) {
                    Style.method_7492(var4, new HoverEvent(var10, var11));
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

