package net.minecraft;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerConfigHandler;

final class class_4964 implements ProfileLookupCallback {
    class_4964(MinecraftServer var1, List var2) {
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

