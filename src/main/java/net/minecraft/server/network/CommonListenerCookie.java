package net.minecraft.server.network;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ClientInformation;

public record CommonListenerCookie(GameProfile gameProfile, int latency, ClientInformation clientInformation) {
    public CommonListenerCookie(GameProfile gameProfile, int i, ClientInformation clientInformation) {
        this.gameProfile = gameProfile;
        this.latency = i;
        this.clientInformation = clientInformation;
    }

    public static CommonListenerCookie createInitial(GameProfile gameProfile) {
        return new CommonListenerCookie(gameProfile, 0, ClientInformation.createDefault());
    }

    public GameProfile gameProfile() {
        return this.gameProfile;
    }

    public int latency() {
        return this.latency;
    }

    public ClientInformation clientInformation() {
        return this.clientInformation;
    }
}

