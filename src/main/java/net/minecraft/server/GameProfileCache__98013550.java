package net.minecraft.server;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;

final class GameProfileCache__98013550 implements ProfileLookupCallback {
    GameProfileCache__98013550(GameProfile[] var1) {
        this.f_50495408 = var1;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.f_50495408[0] = var1;
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        this.f_50495408[0] = null;
    }
}

