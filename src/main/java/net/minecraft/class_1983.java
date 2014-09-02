package net.minecraft;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.Map.Entry;
import net.minecraft.text.BaseText;
import net.minecraft.text.LiteralText;
import net.minecraft.text.ScoreText;
import net.minecraft.text.SelectorText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.LowercaseEnumTypeAdapterFactory;

public class class_1983 implements JsonDeserializer, JsonSerializer {
    private static final Gson field_8485;

    public Text deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        if (var1.isJsonPrimitive()) {
            return new LiteralText(var1.getAsString());
        }

        if (!var1.isJsonObject()) {
            if (var1.isJsonArray()) {
                JsonArray var11 = var1.getAsJsonArray();
                Text var12 = null;

                for (JsonElement var17 : var11) {
                    Text var18 = this.deserialize(var17, var17.getClass(), var3);
                    if (var12 == null) {
                        var12 = var18;
                    } else {
                        var12.append(var18);
                    }
                }

                return var12;
            } else {
                throw new JsonParseException("Don't know how to turn " + var1.toString() + " into a Component");
            }
        } else {
            JsonObject var4 = var1.getAsJsonObject();
            BaseText var5;
            if (var4.has("text")) {
                var5 = new LiteralText(var4.get("text").getAsString());
            } else if (var4.has("translate")) {
                String var6 = var4.get("translate").getAsString();
                if (var4.has("with")) {
                    JsonArray var7 = var4.getAsJsonArray("with");
                    Object[] var8 = new Object[var7.size()];

                    for (int var9 = 0; var9 < var8.length; var9++) {
                        var8[var9] = this.deserialize(var7.get(var9), var2, var3);
                        if (var8[var9] instanceof LiteralText) {
                            LiteralText var10 = (LiteralText)var8[var9];
                            if (var10.getStyle().isEmpty() && var10.getSiblings().isEmpty()) {
                                var8[var9] = var10.getRawString();
                            }
                        }
                    }

                    var5 = new TranslatableText(var6, var8);
                } else {
                    var5 = new TranslatableText(var6);
                }
            } else if (var4.has("score")) {
                JsonObject var13 = var4.getAsJsonObject("score");
                if (!var13.has("name") || !var13.has("objective")) {
                    throw new JsonParseException("A score component needs a least a name and an objective");
                }

                var5 = new ScoreText(JsonHelper.getString(var13, "name"), JsonHelper.getString(var13, "objective"));
                if (var13.has("value")) {
                    ((ScoreText)var5).setScore(JsonHelper.getString(var13, "value"));
                }
            } else {
                if (!var4.has("selector")) {
                    throw new JsonParseException("Don't know how to turn " + var1.toString() + " into a Component");
                }

                var5 = new SelectorText(JsonHelper.getString(var4, "selector"));
            }

            if (var4.has("extra")) {
                JsonArray var14 = var4.getAsJsonArray("extra");
                if (var14.size() <= 0) {
                    throw new JsonParseException("Unexpected empty array of components");
                }

                for (int var16 = 0; var16 < var14.size(); var16++) {
                    var5.append(this.deserialize(var14.get(var16), var2, var3));
                }
            }

            var5.setStyle(var3.deserialize(var1, Style.class));
            return var5;
        }
    }

    private void method_7478(Style var1, JsonObject var2, JsonSerializationContext var3) {
        JsonElement var4 = var3.serialize(var1);
        if (var4.isJsonObject()) {
            JsonObject var5 = (JsonObject)var4;

            for (Entry var7 : var5.entrySet()) {
                var2.add((String)var7.getKey(), (JsonElement)var7.getValue());
            }
        }
    }

    public JsonElement serialize(Text var1, Type var2, JsonSerializationContext var3) {
        if (var1 instanceof LiteralText && var1.getStyle().isEmpty() && var1.getSiblings().isEmpty()) {
            return new JsonPrimitive(((LiteralText)var1).getRawString());
        }

        JsonObject var4 = new JsonObject();
        if (!var1.getStyle().isEmpty()) {
            this.method_7478(var1.getStyle(), var4, var3);
        }

        if (!var1.getSiblings().isEmpty()) {
            JsonArray var5 = new JsonArray();

            for (Text var7 : var1.getSiblings()) {
                var5.add(this.serialize(var7, var7.getClass(), var3));
            }

            var4.add("extra", var5);
        }

        if (var1 instanceof LiteralText) {
            var4.addProperty("text", ((LiteralText)var1).getRawString());
        } else if (var1 instanceof TranslatableText) {
            TranslatableText var11 = (TranslatableText)var1;
            var4.addProperty("translate", var11.getKey());
            if (var11.getArgs() != null && var11.getArgs().length > 0) {
                JsonArray var14 = new JsonArray();

                for (Object var10 : var11.getArgs()) {
                    if (var10 instanceof Text) {
                        var14.add(this.serialize((Text)var10, var10.getClass(), var3));
                    } else {
                        var14.add(new JsonPrimitive(String.valueOf(var10)));
                    }
                }

                var4.add("with", var14);
            }
        } else if (var1 instanceof ScoreText) {
            ScoreText var12 = (ScoreText)var1;
            JsonObject var15 = new JsonObject();
            var15.addProperty("name", var12.getName());
            var15.addProperty("objective", var12.getObjective());
            var15.addProperty("value", var12.computeValue());
            var4.add("score", var15);
        } else {
            if (!(var1 instanceof SelectorText)) {
                throw new IllegalArgumentException("Don't know how to serialize " + var1 + " as a Component");
            }

            SelectorText var13 = (SelectorText)var1;
            var4.addProperty("selector", var13.getPattern());
        }

        return var4;
    }

    public static String method_7476(Text var0) {
        return field_8485.toJson(var0);
    }

    public static Text method_7479(String var0) {
        return field_8485.fromJson(var0, Text.class);
    }

    static {
        GsonBuilder var0 = new GsonBuilder();
        var0.registerTypeHierarchyAdapter(Text.class, new class_1983());
        var0.registerTypeHierarchyAdapter(Style.class, new class_1988());
        var0.registerTypeAdapterFactory(new LowercaseEnumTypeAdapterFactory());
        field_8485 = var0.create();
    }
}

