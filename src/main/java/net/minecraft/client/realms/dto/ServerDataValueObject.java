package net.minecraft.client.realms.dto;

import argo.jdom.JsonNode;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ServerDataValueObject extends ValueObject {
    public String backupId;
    public Date lastModified;
    public long size;

    public static ServerDataValueObject getServerData(JsonNode var0) {
        ServerDataValueObject var1 = new ServerDataValueObject();

        try {
            var1.backupId = var0.getStringValue("backupId");
            var1.lastModified = new Date(Long.parseLong(var0.getNumberValue("lastModifiedDate")));
            var1.size = Long.parseLong(var0.getNumberValue("size"));
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }
}

