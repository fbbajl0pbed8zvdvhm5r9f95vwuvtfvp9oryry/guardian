package net.minecraft.client.realms.dto;

import argo.jdom.JsonNode;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsWorldLocationValueObject extends ValueObject {
    public String id;
    public String name;

    public static RealmsWorldLocationValueObject parse(JsonNode var0) {
        RealmsWorldLocationValueObject var1 = new RealmsWorldLocationValueObject();
        var1.id = var0.getStringValue("locationId");
        var1.name = var0.getStringValue("locationName");
        return var1;
    }

    public static RealmsWorldLocationValueObject parse(JsonNode var0, String var1) {
        RealmsWorldLocationValueObject var2 = new RealmsWorldLocationValueObject();
        var2.id = var0.getStringValue(var1, "locationId");
        var2.name = var0.getStringValue(var1, "locationName");
        return var2;
    }
}

