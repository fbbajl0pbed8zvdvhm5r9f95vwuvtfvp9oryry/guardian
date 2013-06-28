package net.minecraft.client.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Session {
    private final String username;
    private final String field_1048;

    public Session(String var1, String var2) {
        this.username = var1;
        this.field_1048 = var2;
    }

    public String getUsername() {
        return this.username;
    }

    public String getSessionId() {
        return this.field_1048;
    }
}

