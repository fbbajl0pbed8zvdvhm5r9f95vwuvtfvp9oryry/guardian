package net.minecraft.text;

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
import net.minecraft.util.LowercaseEnumTypeAdapterFactory;

public class Text__Serializer implements JsonDeserializer, JsonSerializer {
    private static final Gson GSON;

    private void m_7592774(JsonElement var1, Text var2, JsonDeserializationContext var3) {
        Style var4 = var3.deserialize(var1, Style.class);
        if (var4 != null) {
            var2.getStyle().set(var4);
        }
    }

    public Text deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        if (var1.isJsonPrimitive()) {
            return new LiteralText(var1.getAsString());
        }

        if (!var1.isJsonObject()) {
            if (var1.isJsonArray()) {
                JsonArray var11 = var1.getAsJsonArray();
                Text var12 = null;

                for (JsonElement var16 : var11) {
                    Text var17 = this.deserialize(var16, var16.getClass(), var3);
                    if (var12 == null) {
                        var12 = var17;
                    } else {
                        var12.append(var17);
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
            } else {
                if (!var4.has("translate")) {
                    throw new JsonParseException("Don't know how to turn " + var1.toString() + " into a Component");
                }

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
            }

            if (var4.has("extra")) {
                JsonArray var13 = var4.getAsJsonArray("extra");
                if (var13.size() <= 0) {
                    throw new JsonParseException("Unexpected empty array of components");
                }

                for (int var15 = 0; var15 < var13.size(); var15++) {
                    var5.append(this.deserialize(var13.get(var15), var2, var3));
                }
            }

            this.m_7592774(var1, var5, var3);
            return var5;
        }
    }

    private void addStyle(Style var1, JsonObject var2, JsonSerializationContext var3) {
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
            this.addStyle(var1.getStyle(), var4, var3);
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
        } else {
            if (!(var1 instanceof TranslatableText)) {
                throw new IllegalArgumentException("Don't know how to serialize " + var1 + " as a Component");
            }

            TranslatableText var11 = (TranslatableText)var1;
            var4.addProperty("translate", var11.getKey());
            if (var11.getArgs() != null && var11.getArgs().length > 0) {
                JsonArray var12 = new JsonArray();

                for (Object var10 : var11.getArgs()) {
                    if (var10 instanceof Text) {
                        var12.add(this.serialize((Text)var10, var10.getClass(), var3));
                    } else {
                        var12.add(new JsonPrimitive(String.valueOf(var10)));
                    }
                }

                var4.add("with", var12);
            }
        }

        return var4;
    }

    public static String toJson(Text var0) {
        return GSON.toJson(var0);
    }

    public static Text fromJson(String var0) {
        return GSON.fromJson(var0, Text.class);
    }

    static {
        GsonBuilder var0 = new GsonBuilder();
        var0.registerTypeHierarchyAdapter(Text.class, new Text__Serializer());
        var0.registerTypeHierarchyAdapter(Style.class, new Style__Serializer());
        var0.registerTypeAdapterFactory(new LowercaseEnumTypeAdapterFactory());
        GSON = var0.create();
    }
}

