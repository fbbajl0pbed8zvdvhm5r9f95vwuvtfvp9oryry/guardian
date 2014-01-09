package net.minecraft.client.realms;

import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.dto.ServerDataValueObject;

@Environment(EnvType.CLIENT)
public class BackupList {
    public List backupList;

    public static BackupList getBackups(String var0) {
        JsonParser var1 = new JsonParser();
        BackupList var2 = new BackupList();
        var2.backupList = Lists.newArrayList();

        try {
            JsonElement var3 = var1.parse(var0).getAsJsonObject().get("backups");
            if (var3.isJsonArray()) {
                Iterator var4 = var3.getAsJsonArray().iterator();

                while (var4.hasNext()) {
                    var2.backupList.add(ServerDataValueObject.getServerData((JsonElement)var4.next()));
                }
            }
        } catch (JsonIOException var5) {
        } catch (JsonSyntaxException var6) {
        }

        return var2;
    }
}

