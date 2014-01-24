package net.minecraft.client.realms.dto;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ServerInvitationValueObject extends ValueObject {
    public String invitationId;
    public String worldName;
    public String worldOwnerName;

    public static ServerInvitationValueObject getInvitation(JsonObject var0) {
        ServerInvitationValueObject var1 = new ServerInvitationValueObject();

        try {
            var1.invitationId = var0.get("invitationId").getAsString();
            var1.worldName = var0.get("worldName").getAsString();
            var1.worldOwnerName = var0.get("worldOwnerName").getAsString();
        } catch (Exception var3) {
        }

        return var1;
    }
}

