package net.minecraft.server;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;

final class GameProfileCache__3022970 implements ProfileLookupCallback {
    GameProfileCache__3022970(GameProfile[] var1) {
        this.f_8729578 = var1;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.f_8729578[0] = var1;
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        this.f_8729578[0] = null;
    }
}

