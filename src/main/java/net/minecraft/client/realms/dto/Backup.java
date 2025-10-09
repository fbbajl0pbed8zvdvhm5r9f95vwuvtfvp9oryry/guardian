package net.minecraft.client.realms.dto;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.util.JsonUtils;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class Backup extends ValueObject {
    private static final Logger LOGGER = LogUtils.getLogger();
    public final String backupId;
    public final Date lastModifiedDate;
    public final long size;
    public boolean uploadedVersion;
    public final Map<String, String> metadata;
    public final Map<String, String> changeList = new HashMap<>();

    private Backup(String string, Date date, long l, Map<String, String> map) {
        this.backupId = string;
        this.lastModifiedDate = date;
        this.size = l;
        this.metadata = map;
    }

    @Nullable
    public static Backup parse(JsonElement node) {
        JsonObject jsonObject = node.getAsJsonObject();

        try {
            String string = JsonUtils.getNullableStringOr("backupId", jsonObject, "");
            Date date = JsonUtils.getDateOr("lastModifiedDate", jsonObject);
            long l = JsonUtils.getLongOr("size", jsonObject, 0L);
            Map<String, String> map = new HashMap<>();
            if (jsonObject.has("metadata")) {
                JsonObject jsonObject2 = jsonObject.getAsJsonObject("metadata");

                for (Entry<String, JsonElement> entry : jsonObject2.entrySet()) {
                    if (!entry.getValue().isJsonNull()) {
                        map.put(entry.getKey(), entry.getValue().getAsString());
                    }
                }
            }

            return new Backup(string, date, l, map);
        } catch (Exception exception) {
            LOGGER.error("Could not parse Backup", exception);
            return null;
        }
    }
}

