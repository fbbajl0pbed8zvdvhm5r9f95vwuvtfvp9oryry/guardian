package net.minecraft.server;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import java.util.List;

final class UserConverter__0725254 implements ProfileLookupCallback {
    UserConverter__0725254(MinecraftServer var1, List var2) {
        this.f_8832177 = var1;
        this.f_1851899 = var2;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.f_8832177.getGameProfileCache().add(var1);
        this.f_1851899.add(var1);
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        UserConverter.m_6886248().warn("Could not lookup user whitelist entry for " + var1.getName(), var2);
    }
}

