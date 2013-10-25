package net.minecraft.client.sound;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.sound.SoundEntry;
import net.minecraft.util.JsonHelper;
import org.apache.commons.lang3.Validate;

@Environment(EnvType.CLIENT)
public class SoundEntryDeserializer implements JsonDeserializer {
    public SoundEntry deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = JsonHelper.asObject(var1, "entry");
        SoundEntry var5 = new SoundEntry();
        var5.setReplace(JsonHelper.getBoolean(var4, "replace", false));
        SoundCategory var6 = SoundCategory.byName(JsonHelper.getString(var4, "category", SoundCategory.MASTER.getName()));
        var5.setCategory(var6);
        Validate.notNull(var6, "Invalid category");
        if (var4.has("sounds")) {
            JsonArray var7 = JsonHelper.getArray(var4, "sounds");

            for (int var8 = 0; var8 < var7.size(); var8++) {
                JsonElement var9 = var7.get(var8);
                class_1897 var10 = new class_1897();
                if (JsonHelper.isString(var9)) {
                    var10.method_7063(JsonHelper.asString(var9, "sound"));
                } else {
                    JsonObject var11 = JsonHelper.asObject(var9, "sound");
                    var10.method_7063(JsonHelper.getString(var11, "name"));
                    if (var11.has("type")) {
                        class_1898 var12 = class_1898.method_7071(JsonHelper.getString(var11, "type"));
                        Validate.notNull(var12, "Invalid type");
                        var10.method_7062(var12);
                    }

                    if (var11.has("volume")) {
                        float var13 = JsonHelper.getFloat(var11, "volume");
                        Validate.isTrue(var13 > 0.0F, "Invalid volume");
                        var10.method_7060(var13);
                    }

                    if (var11.has("pitch")) {
                        float var14 = JsonHelper.getFloat(var11, "pitch");
                        Validate.isTrue(var14 > 0.0F, "Invalid pitch");
                        var10.method_7066(var14);
                    }

                    if (var11.has("weight")) {
                        int var15 = JsonHelper.getInt(var11, "weight");
                        Validate.isTrue(var15 > 0, "Invalid weight");
                        var10.method_7061(var15);
                    }

                    if (var11.has("stream")) {
                        var10.method_7064(JsonHelper.getBoolean(var11, "stream"));
                    }
                }

                var5.getSounds().add(var10);
            }
        }

        return var5;
    }
}

