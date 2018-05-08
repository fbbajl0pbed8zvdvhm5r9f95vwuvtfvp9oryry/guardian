package net.minecraft.client.sound;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.system.FileSoundContainer;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.Validate;

@Environment(EnvType.CLIENT)
public class SoundListDeserializer implements JsonDeserializer<FileSoundContainer> {
    public FileSoundContainer deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "entry");
        boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "replace", false);
        String string = JsonUtils.getStringOrDefault(jsonObject, "subtitle", null);
        List<Sound> list = this.deserializeSounds(jsonObject);
        return new FileSoundContainer(list, bl, string);
    }

    private List<Sound> deserializeSounds(JsonObject jsonObject) {
        List<Sound> list = Lists.newArrayList();
        if (jsonObject.has("sounds")) {
            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "sounds");

            for (int i = 0; i < jsonArray.size(); i++) {
                JsonElement jsonElement = jsonArray.get(i);
                if (JsonUtils.isString(jsonElement)) {
                    String string = JsonUtils.asString(jsonElement, "sound");
                    list.add(new Sound(string, 1.0F, 1.0F, 1, Sound.Type.FILE, false, false, 16));
                } else {
                    list.add(this.deserializeSound(JsonUtils.asJsonObject(jsonElement, "sound")));
                }
            }
        }

        return list;
    }

    private Sound deserializeSound(JsonObject jsonObject) {
        String string = JsonUtils.getString(jsonObject, "name");
        Sound.Type type = this.deserializeSoundType(jsonObject, Sound.Type.FILE);
        float f = JsonUtils.getFloatOrDefault(jsonObject, "volume", 1.0F);
        Validate.isTrue(f > 0.0F, "Invalid volume");
        float g = JsonUtils.getFloatOrDefault(jsonObject, "pitch", 1.0F);
        Validate.isTrue(g > 0.0F, "Invalid pitch");
        int i = JsonUtils.getIntegerOrDefault(jsonObject, "weight", 1);
        Validate.isTrue(i > 0, "Invalid weight");
        boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "preload", false);
        boolean bl2 = JsonUtils.getBooleanOrDefault(jsonObject, "stream", false);
        int j = JsonUtils.getIntegerOrDefault(jsonObject, "attenuation_distance", 16);
        return new Sound(string, f, g, i, type, bl2, bl, j);
    }

    private Sound.Type deserializeSoundType(JsonObject jsonObject, Sound.Type type) {
        Sound.Type type2 = type;
        if (jsonObject.has("type")) {
            type2 = Sound.Type.byId(JsonUtils.getString(jsonObject, "type"));
            Validate.notNull(type2, "Invalid type");
        }

        return type2;
    }
}

