package net.minecraft.client.realms.dto;

import argo.jdom.JsonNode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ServerInvitationValueObject extends ValueObject {
    public String invitationId;
    public String worldName;
    public String worldOwnerName;

    public static ServerInvitationValueObject getInvitation(JsonNode var0) {
        ServerInvitationValueObject var1 = new ServerInvitationValueObject();

        try {
            var1.invitationId = var0.getStringValue("invitationId");
            var1.worldName = var0.getStringValue("worldName");
            var1.worldOwnerName = var0.getStringValue("worldOwnerName");
        } catch (Exception var3) {
        }

        return var1;
    }
}

