package net.minecraft.server;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import java.util.List;

final class UserConverter__92276164 implements ProfileLookupCallback {
    UserConverter__92276164(MinecraftServer var1, List var2) {
        this.f_56833366 = var1;
        this.f_62847577 = var2;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.f_56833366.getGameProfileCache().add(var1);
        this.f_62847577.add(var1);
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        UserConverter.m_58866156().warn("Could not lookup user whitelist entry for " + var1.getName(), var2);
    }
}

