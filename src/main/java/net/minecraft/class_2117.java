package net.minecraft;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;

final class class_2117 implements ProfileLookupCallback {
    class_2117(GameProfile[] var1) {
        this.field_8979 = var1;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.field_8979[0] = var1;
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        this.field_8979[0] = null;
    }
}

