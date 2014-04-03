package net.minecraft.server;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import java.util.List;

final class class_2127 implements ProfileLookupCallback {
    class_2127(MinecraftServer var1, List var2) {
        this.field_8996 = var1;
        this.field_8997 = var2;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.field_8996.getUserCache().add(var1);
        this.field_8997.add(var1);
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        ServerConfigHandler.method_8201().warn("Could not lookup user whitelist entry for " + var1.getName(), var2);
    }
}

