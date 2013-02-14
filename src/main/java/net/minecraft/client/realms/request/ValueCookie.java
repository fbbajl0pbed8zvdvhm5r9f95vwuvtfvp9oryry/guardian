package net.minecraft.client.realms.request;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ValueCookie<A> extends Cookie<A> {
    private final A value;

    public ValueCookie(A var1) {
        this.value = (A)var1;
    }

    @Override
    public A getValue() {
        return this.value;
    }
}

