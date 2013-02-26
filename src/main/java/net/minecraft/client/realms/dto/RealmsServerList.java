package net.minecraft.client.realms.dto;

import argo.jdom.JdomParser;
import argo.jdom.JsonNode;
import argo.jdom.JsonRootNode;
import argo.saj.InvalidSyntaxException;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsServerList extends ValueObject {
    public List servers;

    public static RealmsServerList parse(String var0) {
        RealmsServerList var1 = new RealmsServerList();
        var1.servers = new ArrayList();

        try {
            JsonRootNode var2 = new JdomParser().parse(var0);
            if (var2.isArrayNode("servers")) {
                for (JsonNode var4 : var2.getArrayNode("servers")) {
                    var1.servers.add(RealmsServer.parse(var4));
                }
            }
        } catch (InvalidSyntaxException var5) {
        } catch (IllegalArgumentException var6) {
        }

        return var1;
    }
}

