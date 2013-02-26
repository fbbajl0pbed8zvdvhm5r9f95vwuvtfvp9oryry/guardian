package net.minecraft.client.realms.request;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NoneCookie extends Cookie {
    @Override
    public Object getValue() {
        throw new RuntimeException("None has no value");
    }
}

