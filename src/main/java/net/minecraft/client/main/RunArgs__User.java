package net.minecraft.client.main;

import com.mojang.authlib.properties.PropertyMap;
import java.net.Proxy;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Session;

@Environment(EnvType.CLIENT)
public class RunArgs__User {
    public final Session session;
    public final PropertyMap userProperties;
    public final PropertyMap profileProperties;
    public final Proxy proxy;

    public RunArgs__User(Session var1, PropertyMap var2, PropertyMap var3, Proxy var4) {
        this.session = var1;
        this.userProperties = var2;
        this.profileProperties = var3;
        this.proxy = var4;
    }
}

