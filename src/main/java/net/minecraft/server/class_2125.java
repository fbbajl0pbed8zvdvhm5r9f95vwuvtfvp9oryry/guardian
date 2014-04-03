package net.minecraft.server;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
final class class_2125 implements ProfileLookupCallback {
    class_2125(MinecraftServer var1, OperatorList var2) {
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

