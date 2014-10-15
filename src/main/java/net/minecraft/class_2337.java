package net.minecraft;

import com.mojang.authlib.properties.PropertyMap;
import java.net.Proxy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.Session;

@Environment(EnvType.CLIENT)
public class class_2337 {
    public final Session field_10536;
    public final PropertyMap field_10537;
    public final PropertyMap field_10538;
    public final Proxy field_10539;

    public class_2337(Session var1, PropertyMap var2, PropertyMap var3, Proxy var4) {
        this.field_10536 = var1;
        this.field_10537 = var2;
        this.field_10538 = var3;
        this.field_10539 = var4;
    }
}

