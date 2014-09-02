package net.minecraft;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerConfigHandler;
import net.minecraft.server.Whitelist;
import net.minecraft.server.WhitelistEntry;
import net.minecraft.server.class_2130;

@Environment(EnvType.SERVER)
final class class_4963 implements ProfileLookupCallback {
    class_4963(MinecraftServer var1, Whitelist var2) {
        this.field_8994 = var1;
        this.field_8995 = var2;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.field_8994.getUserCache().add(var1);
        this.field_8995.add(new WhitelistEntry(var1));
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        ServerConfigHandler.method_8201().warn("Could not lookup user whitelist entry for " + var1.getName(), var2);
        if (!(var2 instanceof ProfileNotFoundException)) {
            throw new class_2130("Could not request user " + var1.getName() + " from backend systems", var2, null);
        }
    }
}

