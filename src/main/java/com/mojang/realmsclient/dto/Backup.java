package com.mojang.realmsclient.dto;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_0192857;
import net.minecraft.unmapped.C_0849979;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class Backup extends C_0192857 {
    private static final Logger LOGGER = LogManager.getLogger();
    public String backupId;
    public Date lastModifiedDate;
    public long size;
    private boolean uploadedVersion;
    public Map<String, String> metadata = new HashMap<>();
    public Map<String, String> changeList = new HashMap<>();

    public static Backup parse(JsonElement jsonElement) {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        Backup backup = new Backup();

        try {
            backup.backupId = C_0849979.m_9812910("backupId", jsonObject, "");
            backup.lastModifiedDate = C_0849979.m_4762863("lastModifiedDate", jsonObject);
            backup.size = C_0849979.m_5983320("size", jsonObject, 0L);
            if (jsonObject.has("metadata")) {
                JsonObject jsonObject2 = jsonObject.getAsJsonObject("metadata");

                for (Entry<String, JsonElement> entry : jsonObject2.entrySet()) {
                    if (!entry.getValue().isJsonNull()) {
                        backup.metadata.put(format(entry.getKey()), entry.getValue().getAsString());
                    }
                }
            }
        } catch (Exception exception) {
            LOGGER.error("Could not parse Backup: " + exception.getMessage());
        }

        return backup;
    }

    private static String format(String string) {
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

    public boolean isUploadedVersion() {
        return this.uploadedVersion;
    }

    public void setUploadedVersion(boolean bl) {
        this.uploadedVersion = bl;
    }
}

