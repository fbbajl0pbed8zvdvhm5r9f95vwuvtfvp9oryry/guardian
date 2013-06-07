package net.minecraft.client.realms.dto;

import argo.jdom.JsonNode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ServerInfoValueObject extends ValueObject {
    public String serverId;
    public String serverName;
    public String serverVersion;
    public String serverAuthor;

    public static ServerInfoValueObject getServerInfo(JsonNode var0) {
        ServerInfoValueObject var1 = new ServerInfoValueObject();

        try {
            var1.serverId = var0.getNumberValue("id");
            var1.serverName = var0.getStringValue("name");
            var1.serverVersion = var0.getStringValue("version");
            var1.serverAuthor = var0.getStringValue("author");
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }
}

