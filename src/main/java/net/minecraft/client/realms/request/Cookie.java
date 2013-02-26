package net.minecraft.client.realms.request;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class Cookie {
    public abstract Object getValue();

    public static ValueCookie of(Object var0) {
        return new ValueCookie(var0);
    }

    public static NoneCookie none() {
        return new NoneCookie();
    }
}

