package net.minecraft.client.realms.dto;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RealmsSubscriptionValueObject extends ValueObject {
    public long startDate;
    public int daysLeft;
}

