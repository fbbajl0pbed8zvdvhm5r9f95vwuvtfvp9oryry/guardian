package net.minecraft.client.realms.request;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NoneCookie<A> extends Cookie<A> {
    @Override
    public A getValue() {
        throw new RuntimeException("None has no value");
    }
}

