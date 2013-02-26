package net.minecraft.client.realms.request;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ValueCookie extends Cookie {
    private final Object value;

    public ValueCookie(Object var1) {
        this.value = var1;
    }

    @Override
    public Object getValue() {
        return this.value;
    }
}

