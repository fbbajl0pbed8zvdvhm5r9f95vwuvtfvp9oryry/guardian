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
public class RealmsWorldLocationsValueObject {
    public List locations;
    public RealmsWorldLocationValueObject suggestion;

    public static RealmsWorldLocationsValueObject parse(String var0) {
        RealmsWorldLocationsValueObject var1 = new RealmsWorldLocationsValueObject();
        var1.locations = new ArrayList();

        try {
            JsonRootNode var2 = new JdomParser().parse(var0);
            if (var2.isArrayNode("locations")) {
                for (JsonNode var4 : var2.getArrayNode("locations")) {
                    var1.locations.add(RealmsWorldLocationValueObject.parse(var4));
                }
            }

            var1.suggestion = RealmsWorldLocationValueObject.parse(var2, "suggestion");
        } catch (InvalidSyntaxException var5) {
        } catch (IllegalArgumentException var6) {
        }

        return var1;
    }
}

