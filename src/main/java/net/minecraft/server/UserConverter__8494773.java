package net.minecraft.server;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
final class UserConverter__8494773 implements ProfileLookupCallback {
    UserConverter__8494773(MinecraftServer var1, Ops var2) {
        this.f_3957924 = var1;
        this.f_3561987 = var2;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.f_3957924.getGameProfileCache().add(var1);
        this.f_3561987.add(new OpEntry(var1, this.f_3957924.getOpPermissionLevel()));
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        UserConverter.m_6886248().warn("Could not lookup oplist entry for " + var1.getName(), var2);
        if (!(var2 instanceof ProfileNotFoundException)) {
            throw new UserConverter__ConversionException("Could not request user " + var1.getName() + " from backend systems", var2, null);
        }
    }
}

