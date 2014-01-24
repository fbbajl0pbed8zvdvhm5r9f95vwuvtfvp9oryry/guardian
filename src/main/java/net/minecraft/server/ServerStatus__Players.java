package net.minecraft.server;

import com.mojang.authlib.GameProfile;

public class ServerStatus__Players {
    private final int max;
    private final int online;
    private GameProfile[] profiles;

    public ServerStatus__Players(int var1, int var2) {
        this.max = var1;
        this.online = var2;
    }

    public int getMax() {
        return this.max;
    }

    public int getOnline() {
        return this.online;
    }

    public GameProfile[] get() {
        return this.profiles;
    }

    public void set(GameProfile[] var1) {
        this.profiles = var1;
    }
}

