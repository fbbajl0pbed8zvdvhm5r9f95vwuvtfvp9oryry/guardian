package net.minecraft.client.realms.dto;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ServerDataValueObject extends ValueObject {
    public String backupId;
    public Date lastModified;
    public long size;

    public static ServerDataValueObject getServerData(JsonElement var0) {
        JsonObject var1 = var0.getAsJsonObject();
        ServerDataValueObject var2 = new ServerDataValueObject();

        try {
            var2.backupId = var1.get("backupId").getAsString();
            var2.lastModified = new Date(Long.parseLong(var1.get("lastModifiedDate").getAsString()));
            var2.size = Long.parseLong(var1.get("size").getAsString());
        } catch (IllegalArgumentException var4) {
        }

        return var2;
    }
}

