package net.minecraft.client.realms.dto;

import argo.jdom.JdomParser;
import argo.jdom.JsonNode;
import argo.jdom.JsonRootNode;
import argo.saj.InvalidSyntaxException;
import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class InvitesListValueObject extends ValueObject {
    public List invitesList = Lists.newArrayList();

    public static InvitesListValueObject executePendingInvites(String var0) {
        InvitesListValueObject var1 = new InvitesListValueObject();

        try {
            JsonRootNode var2 = new JdomParser().parse(var0);
            if (var2.isArrayNode("invites")) {
                for (JsonNode var4 : var2.getArrayNode("invites")) {
                    var1.invitesList.add(ServerInvitationValueObject.getInvitation(var4));
                }
            }
        } catch (InvalidSyntaxException var5) {
        }

        return var1;
    }
}

