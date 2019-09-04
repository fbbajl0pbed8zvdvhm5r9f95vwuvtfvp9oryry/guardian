package com.mojang.realmsclient.dto;

import com.google.common.collect.Maps;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.realmsclient.util.JsonUtils;
import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class Backup extends ValueObject {
    private static final Logger LOGGER = LogManager.getLogger();
    public String backupId;
    public Date lastModifiedDate;
    public long size;
    private boolean uploadedVersion;
    public Map<String, String> metadata = Maps.newHashMap();
    public Map<String, String> changeList = Maps.newHashMap();

    public static Backup parse(JsonElement jsonElement) {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        Backup backup = new Backup();

        try {
            backup.backupId = JsonUtils.getStringOr("backupId", jsonObject, "");
            backup.lastModifiedDate = JsonUtils.getDateOr("lastModifiedDate", jsonObject);
            backup.size = JsonUtils.getLongOr("size", jsonObject, 0L);
            if (jsonObject.has("metadata")) {
                JsonObject jsonObject2 = jsonObject.getAsJsonObject("metadata");
                Set<Map.Entry<String, JsonElement>> set = jsonObject2.entrySet();
                Iterator var5 = set.iterator();

                while(var5.hasNext()) {
                    Map.Entry<String, JsonElement> entry = (Map.Entry)var5.next();
                    if (!((JsonElement)entry.getValue()).isJsonNull()) {
                        backup.metadata.put(format((String)entry.getKey()), ((JsonElement)entry.getValue()).getAsString());
                    }
                }
            }
        } catch (Exception var7) {
            LOGGER.error("Could not parse Backup: " + var7.getMessage());
        }

        return backup;
    }

    private static String format(String string) {
        String[] strings = string.split("_");
        StringBuilder stringBuilder = new StringBuilder();
        String[] var3 = strings;
        int var4 = strings.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            String string2 = var3[var5];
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

