package net.minecraft.client.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Session {
    public String username;
    public String field_1048;

    public Session(String var1, String var2) {
        this.username = var1;
        this.field_1048 = var2;
    }
}

