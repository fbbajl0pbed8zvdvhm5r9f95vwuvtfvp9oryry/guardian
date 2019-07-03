package com.mojang.realmsclient.dto;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;
import net.minecraft.unmapped.C_91987563;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class Backup extends C_41700214 {
    private static final Logger f_67699661 = LogManager.getLogger();
    public String f_81624909;
    public Date f_81390288;
    public long f_22756075;
    private boolean f_31292848;
    public Map<String, String> f_49893662 = new HashMap<>();
    public Map<String, String> f_33278566 = new HashMap<>();

    public static Backup m_48240938(JsonElement jsonElement) {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        Backup backup = new Backup();

        try {
            backup.f_81624909 = C_91987563.m_42525823("backupId", jsonObject, "");
            backup.f_81390288 = C_91987563.m_37286894("lastModifiedDate", jsonObject);
            backup.f_22756075 = C_91987563.m_37025390("size", jsonObject, 0L);
            if (jsonObject.has("metadata")) {
                JsonObject jsonObject2 = jsonObject.getAsJsonObject("metadata");

                for (Entry<String, JsonElement> entry : jsonObject2.entrySet()) {
                    if (!entry.getValue().isJsonNull()) {
                        backup.f_49893662.put(m_91664124(entry.getKey()), entry.getValue().getAsString());
                    }
                }
            }
        } catch (Exception exception) {
            f_67699661.error("Could not parse Backup: " + exception.getMessage());
        }

        return backup;
    }

    private static String m_91664124(String string) {
        String[] strings = string.split("_");
        StringBuilder stringBuilder = new StringBuilder();

        for (String string2 : strings) {
            if (string2 != null && string2.length() >= 1) {
                if ("of".equals(string2)) {
                    stringBuilder.append(string2).append(" ");
                } else {
                    char c = Character.toUpperCase(string2.charAt(0));
                    stringBuilder.append(c).append(string2.substring(1, string2.length())).append(" ");
                }
            }
        }

        return stringBuilder.toString();
    }

    public boolean m_33239512() {
        return this.f_31292848;
    }

    public void m_93435925(boolean bl) {
        this.f_31292848 = bl;
    }
}

