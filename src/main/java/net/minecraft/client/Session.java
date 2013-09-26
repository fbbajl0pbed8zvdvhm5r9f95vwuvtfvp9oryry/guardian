package net.minecraft.client;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Session {
    private final String username;
    private final String uuid;
    private final String id;
    private final String accessToken;

    public Session(String var1, String var2, String var3, String var4) {
        this.username = var1;
        this.uuid = var2;
        this.id = var3;
        this.accessToken = var4;
    }

    public String getUuid() {
        return this.uuid;
    }

    public String getUsername() {
        return this.username;
    }

    public String getId() {
        return this.id;
    }

    public String getAccessToken() {
        return this.accessToken;
    }

    public GameProfile getProfile() {
        return new GameProfile(this.getUuid(), this.getUsername());
    }
}

