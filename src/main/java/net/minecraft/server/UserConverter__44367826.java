package net.minecraft.server;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
final class UserConverter__44367826 implements ProfileLookupCallback {
    UserConverter__44367826(MinecraftServer var1, Whitelist var2) {
        this.f_48759477 = var1;
        this.f_69993639 = var2;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.f_48759477.getGameProfileCache().add(var1);
        this.f_69993639.add(new WhitelistEntry(var1));
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        UserConverter.m_58866156().warn("Could not lookup user whitelist entry for " + var1.getName(), var2);
        if (!(var2 instanceof ProfileNotFoundException)) {
            throw new UserConverter__ConversionException("Could not request user " + var1.getName() + " from backend systems", var2, null);
        }
    }
}

