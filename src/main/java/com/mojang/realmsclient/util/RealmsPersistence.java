package com.mojang.realmsclient.util;

import com.google.gson.annotations.SerializedName;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.dto.GuardedSerializer;
import com.mojang.realmsclient.dto.ReflectionBasedSerialization;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsPersistence {
    private static final String FILE_NAME = "realms_persistence.json";
    private static final GuardedSerializer GSON = new GuardedSerializer();
    private static final Logger LOGGER = LogUtils.getLogger();

    public RealmsPersistenceData read() {
        return readFile();
    }

    public void save(RealmsPersistenceData realmsPersistenceData) {
        writeFile(realmsPersistenceData);
    }

    public static RealmsPersistenceData readFile() {
        File file = getPathToData();

        try {
            String string = FileUtils.readFileToString(file, StandardCharsets.UTF_8);
            RealmsPersistenceData realmsPersistenceData = (RealmsPersistenceData)GSON.fromJson(string, RealmsPersistenceData.class);
            if (realmsPersistenceData != null) {
                return realmsPersistenceData;
            }
        } catch (FileNotFoundException var3) {
        } catch (Exception var4) {
            LOGGER.warn((String)"Failed to read Realms storage {}", (Object)file, (Object)var4);
        }

        return new RealmsPersistenceData();
    }

    public static void writeFile(RealmsPersistenceData realmsPersistenceData) {
        File file = getPathToData();

        try {
            FileUtils.writeStringToFile(file, GSON.toJson((ReflectionBasedSerialization)realmsPersistenceData), StandardCharsets.UTF_8);
        } catch (IOException var3) {
        }

    }

    private static File getPathToData() {
        return new File(Minecraft.getInstance().gameDirectory, "realms_persistence.json");
    }

    @Environment(EnvType.CLIENT)
    public static class RealmsPersistenceData implements ReflectionBasedSerialization {
        @SerializedName("newsLink")
        public String newsLink;
        @SerializedName("hasUnreadNews")
        public boolean hasUnreadNews;
    }
}

