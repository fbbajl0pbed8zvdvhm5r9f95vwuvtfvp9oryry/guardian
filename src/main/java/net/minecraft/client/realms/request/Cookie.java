package net.minecraft.client.realms.request;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class Cookie<A> {
    public abstract A getValue();

    public static <A> ValueCookie<A> of(A var0) {
        return new ValueCookie<>((A)var0);
    }

    public static <A> NoneCookie<A> none() {
        return new NoneCookie<>();
    }
}

