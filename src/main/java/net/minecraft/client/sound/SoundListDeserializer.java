package net.minecraft.client.sound;

import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.Validate;

@Environment(EnvType.CLIENT)
public class SoundListDeserializer implements JsonDeserializer<SoundList> {
    public SoundList deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "entry");
        SoundList soundList = new SoundList();
        soundList.setReplacable(JsonUtils.getBooleanOrDefault(jsonObject, "replace", false));
        SoundCategory soundCategory = SoundCategory.byName(JsonUtils.getStringOrDefault(jsonObject, "category", SoundCategory.MASTER.getName()));
        soundList.setCategory(soundCategory);
        Validate.notNull(soundCategory, "Invalid category");
        if (jsonObject.has("subtitle")) {
            soundList.m_46355096(JsonUtils.getString(jsonObject, "subtitle"));
        }

        if (jsonObject.has("sounds")) {
            JsonArray jsonArray = JsonUtils.getJsonArray(jsonObject, "sounds");

            for (int i = 0; i < jsonArray.size(); i++) {
                JsonElement jsonElement2 = jsonArray.get(i);
                SoundList.Sound sound = new SoundList.Sound();
                if (JsonUtils.isString(jsonElement2)) {
                    sound.setName(JsonUtils.asString(jsonElement2, "sound"));
                } else {
                    JsonObject jsonObject2 = JsonUtils.asJsonObject(jsonElement2, "sound");
                    sound.setName(JsonUtils.getString(jsonObject2, "name"));
                    if (jsonObject2.has("type")) {
                        SoundList.Sound.Type type2 = SoundList.Sound.Type.byName(JsonUtils.getString(jsonObject2, "type"));
                        Validate.notNull(type2, "Invalid type");
                        sound.setType(type2);
                    }

                    if (jsonObject2.has("volume")) {
                        float f = JsonUtils.getFloat(jsonObject2, "volume");
                        Validate.isTrue(f > 0.0F, "Invalid volume");
                        sound.setVolume(f);
                    }

                    if (jsonObject2.has("pitch")) {
                        float g = JsonUtils.getFloat(jsonObject2, "pitch");
                        Validate.isTrue(g > 0.0F, "Invalid pitch");
                        sound.setPitch(g);
                    }

                    if (jsonObject2.has("weight")) {
                        int j = JsonUtils.getInteger(jsonObject2, "weight");
                        Validate.isTrue(j > 0, "Invalid weight");
                        sound.setWeight(j);
                    }

                    if (jsonObject2.has("stream")) {
                        sound.setStream(JsonUtils.getBoolean(jsonObject2, "stream"));
                    }
                }

                soundList.getSounds().add(sound);
            }
        }

        return soundList;
    }
}

