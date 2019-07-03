package net.minecraft.unmapped;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class C_91987563 {
    public static String m_42525823(String string, JsonObject jsonObject, String string2) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement != null) {
            return jsonElement.isJsonNull() ? string2 : jsonElement.getAsString();
        } else {
            return string2;
        }
    }

    public static int m_95040923(String string, JsonObject jsonObject, int i) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement != null) {
            return jsonElement.isJsonNull() ? i : jsonElement.getAsInt();
        } else {
            return i;
        }
    }

    public static long m_37025390(String string, JsonObject jsonObject, long l) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement != null) {
            return jsonElement.isJsonNull() ? l : jsonElement.getAsLong();
        } else {
            return l;
        }
    }

    public static boolean m_26843440(String string, JsonObject jsonObject, boolean bl) {
        JsonElement jsonElement = jsonObject.get(string);
        if (jsonElement != null) {
            return jsonElement.isJsonNull() ? bl : jsonElement.getAsBoolean();
        } else {
            return bl;
        }
    }

    public static Date m_37286894(String string, JsonObject jsonObject) {
        JsonElement jsonElement = jsonObject.get(string);
        return jsonElement != null ? new Date(Long.parseLong(jsonElement.getAsString())) : new Date();
    }
}

