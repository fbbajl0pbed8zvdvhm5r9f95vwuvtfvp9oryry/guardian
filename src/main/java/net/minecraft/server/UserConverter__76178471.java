package net.minecraft.server;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
final class UserConverter__76178471 implements ProfileLookupCallback {
    UserConverter__76178471(MinecraftServer var1, Ops var2) {
        this.f_41940301 = var1;
        this.f_13970330 = var2;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.f_41940301.getGameProfileCache().add(var1);
        this.f_13970330.add(new OpEntry(var1, this.f_41940301.getOpPermissionLevel()));
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        UserConverter.m_58866156().warn("Could not lookup oplist entry for " + var1.getName(), var2);
        if (!(var2 instanceof ProfileNotFoundException)) {
            throw new UserConverter__ConversionException("Could not request user " + var1.getName() + " from backend systems", var2, null);
        }
    }
}

