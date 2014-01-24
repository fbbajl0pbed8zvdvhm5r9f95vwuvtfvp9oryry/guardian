package net.minecraft.client.realms.dto;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ServerInfoValueObject extends ValueObject {
    public String serverId;
    public String serverName;
    public String serverVersion;
    public String serverAuthor;

    public static ServerInfoValueObject getServerInfo(JsonObject var0) {
        ServerInfoValueObject var1 = new ServerInfoValueObject();

        try {
            var1.serverId = var0.get("id").getAsString();
            var1.serverName = var0.get("name").getAsString();
            var1.serverVersion = var0.get("version").getAsString();
            var1.serverAuthor = var0.get("author").getAsString();
        } catch (IllegalArgumentException var3) {
        }

        return var1;
    }
}

