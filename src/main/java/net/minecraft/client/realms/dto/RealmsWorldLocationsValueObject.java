package net.minecraft.client.realms.dto;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsWorldLocationsValueObject {
    public List<RealmsWorldLocationValueObject> locations;
    public RealmsWorldLocationValueObject suggestion;
}

