package net.minecraft.text;

import com.google.common.collect.Lists;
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
import java.util.ArrayList;

public class Text__Serializer implements JsonDeserializer, JsonSerializer {
    public Text deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        Text var4 = new Text();
        JsonObject var5 = (JsonObject)var1;
        JsonElement var6 = var5.get("text");
        JsonElement var7 = var5.get("translate");
        JsonElement var8 = var5.get("color");
        JsonElement var9 = var5.get("bold");
        JsonElement var10 = var5.get("italic");
        JsonElement var11 = var5.get("underlined");
        JsonElement var12 = var5.get("obfuscated");
        if (var8 != null && var8.isJsonPrimitive()) {
            Formatting var13 = Formatting.byName(var8.getAsString());
            if (var13 == null || !var13.isColor()) {
                throw new JsonParseException("Given color (" + var8.getAsString() + ") is not a valid selection");
            }

            var4.setColor(var13);
        }

        if (var9 != null && var9.isJsonPrimitive()) {
            var4.setBold(var9.getAsBoolean());
        }

        if (var10 != null && var10.isJsonPrimitive()) {
            var4.setItalic(var10.getAsBoolean());
        }

        if (var11 != null && var11.isJsonPrimitive()) {
            var4.setUnderlined(var11.getAsBoolean());
        }

        if (var12 != null && var12.isJsonPrimitive()) {
            var4.setObfuscated(var12.getAsBoolean());
        }

        if (var6 != null) {
            if (var6.isJsonArray()) {
                for (JsonElement var15 : var6.getAsJsonArray()) {
                    if (var15.isJsonPrimitive()) {
                        var4.appendLiteral(var15.getAsString());
                    } else if (var15.isJsonObject()) {
                        var4.append(this.deserialize(var15, var2, var3));
                    }
                }
            } else if (var6.isJsonPrimitive()) {
                var4.appendLiteral(var6.getAsString());
            }
        } else if (var7 != null && var7.isJsonPrimitive()) {
            JsonElement var18 = var5.get("using");
            if (var18 != null) {
                if (var18.isJsonArray()) {
                    ArrayList var19 = Lists.newArrayList();

                    for (JsonElement var16 : var18.getAsJsonArray()) {
                        if (var16.isJsonPrimitive()) {
                            var19.add(var16.getAsString());
                        } else if (var16.isJsonObject()) {
                            var19.add(this.deserialize(var16, var2, var3));
                        }
                    }

                    var4.appendTranslatable(var7.getAsString(), var19.toArray());
                } else if (var18.isJsonPrimitive()) {
                    var4.appendTranslatable(var7.getAsString(), var18.getAsString());
                }
            } else {
                var4.appendTranslatable(var7.getAsString());
            }
        }

        return var4;
    }

    public JsonElement serialize(Text var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        if (var1.getColor() != null) {
            var4.addProperty("color", var1.getColor().getName());
        }

        if (var1.isBold() != null) {
            var4.addProperty("bold", var1.isBold());
        }

        if (var1.isItalic() != null) {
            var4.addProperty("italic", var1.isItalic());
        }

        if (var1.isUnderlined() != null) {
            var4.addProperty("underlined", var1.isUnderlined());
        }

        if (var1.isObfuscated() != null) {
            var4.addProperty("obfuscated", var1.isObfuscated());
        }

        if (var1.getText() != null) {
            var4.addProperty("text", var1.getText());
        } else if (var1.getTranslated() != null) {
            var4.addProperty("translate", var1.getTranslated());
            if (var1.getSiblings() != null && !var1.getSiblings().isEmpty()) {
                var4.add("using", this.serializeSiblings(var1, var2, var3));
            }
        } else if (var1.getSiblings() != null && !var1.getSiblings().isEmpty()) {
            var4.add("text", this.serializeSiblings(var1, var2, var3));
        }

        return var4;
    }

    private JsonArray serializeSiblings(Text var1, Type var2, JsonSerializationContext var3) {
        JsonArray var4 = new JsonArray();

        for (Text var6 : var1.getSiblings()) {
            if (var6.getText() != null) {
                var4.add(new JsonPrimitive(var6.getText()));
            } else {
                var4.add(this.serialize(var6, var2, var3));
            }
        }

        return var4;
    }
}

