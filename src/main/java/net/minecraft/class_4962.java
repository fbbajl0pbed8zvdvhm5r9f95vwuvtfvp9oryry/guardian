package net.minecraft;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.OperatorEntry;
import net.minecraft.server.OperatorList;
import net.minecraft.server.ServerConfigHandler;
import net.minecraft.server.class_2130;

@Environment(EnvType.SERVER)
final class class_4962 implements ProfileLookupCallback {
    class_4962(MinecraftServer var1, OperatorList var2) {
        this.field_8992 = var1;
        this.field_8993 = var2;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.field_8992.getUserCache().add(var1);
        this.field_8993.add(new OperatorEntry(var1, this.field_8992.getOpPermissionLevel()));
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        ServerConfigHandler.method_8201().warn("Could not lookup oplist entry for " + var1.getName(), var2);
        if (!(var2 instanceof ProfileNotFoundException)) {
            throw new class_2130("Could not request user " + var1.getName() + " from backend systems", var2, null);
        }
    }
}

