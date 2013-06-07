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
public class WorldTemplateValueObject extends ValueObject {
    public List templateList;

    public static WorldTemplateValueObject getTemplateList(String var0) {
        WorldTemplateValueObject var1 = new WorldTemplateValueObject();
        var1.templateList = new ArrayList();

        try {
            JsonRootNode var2 = new JdomParser().parse(var0);
            if (var2.isArrayNode("templates")) {
                for (JsonNode var4 : var2.getArrayNode("templates")) {
                    var1.templateList.add(ServerInfoValueObject.getServerInfo(var4));
                }
            }
        } catch (InvalidSyntaxException var5) {
        } catch (IllegalArgumentException var6) {
        }

        return var1;
    }
}

