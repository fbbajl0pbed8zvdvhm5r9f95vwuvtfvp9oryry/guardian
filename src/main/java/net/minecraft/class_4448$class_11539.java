package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.exception.RealmsServiceException;

@FunctionalInterface
@Environment(EnvType.CLIENT)
public interface class_4448$class_11539<T> {
    T apply(RealmsClient realmsClient) throws RealmsServiceException;
}

