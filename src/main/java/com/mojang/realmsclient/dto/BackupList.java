package com.mojang.realmsclient.dto;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_41700214;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class BackupList extends C_41700214 {
    private static final Logger f_26910721 = LogManager.getLogger();
    public List<Backup> f_77092495;

    public static BackupList m_31694066(String string) {
        JsonParser jsonParser = new JsonParser();
        BackupList backupList = new BackupList();
        backupList.f_77092495 = new ArrayList<>();

        try {
            JsonElement jsonElement = jsonParser.parse(string).getAsJsonObject().get("backups");
            if (jsonElement.isJsonArray()) {
                Iterator<JsonElement> iterator = jsonElement.getAsJsonArray().iterator();

                while (iterator.hasNext()) {
                    backupList.f_77092495.add(Backup.m_48240938(iterator.next()));
                }
            }
        } catch (Exception exception) {
            f_26910721.error("Could not parse BackupList: " + exception.getMessage());
        }

        return backupList;
    }
}

