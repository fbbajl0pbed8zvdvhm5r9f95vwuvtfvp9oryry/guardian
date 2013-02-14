package net.minecraft.client.realms.dto;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsWorldLocationValueObject extends ValueObject {
    public String locationId;
    public String locationName;
}

