package net.minecraft;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import java.io.File;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.ServerConfigHandler;
import net.minecraft.server.class_2130;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;

@Environment(EnvType.SERVER)
final class class_4965 implements ProfileLookupCallback {
    class_4965(MinecraftDedicatedServer var1, File var2, File var3, File var4, String[] var5) {
        this.field_8998 = var1;
        this.field_8999 = var2;
        this.field_9000 = var3;
        this.field_9001 = var4;
        this.field_9002 = var5;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.field_8998.getUserCache().add(var1);
        UUID var2 = var1.getId();
        if (var2 == null) {
            throw new class_2130("Missing UUID for user profile " + var1.getName(), (class_4960)null);
        }

        this.method_8221(this.field_8999, this.method_8220(var1), var2.toString());
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        ServerConfigHandler.method_8201().warn("Could not lookup user uuid for " + var1.getName(), var2);
        if (var2 instanceof ProfileNotFoundException) {
            String var3 = this.method_8220(var1);
            this.method_8221(this.field_9000, var3, var3);
        } else {
            throw new class_2130("Could not request user " + var1.getName() + " from backend systems", var2, null);
        }
    }

    private void method_8221(File var1, String var2, String var3) {
        File var4 = new File(this.field_9001, var2 + ".dat");
        File var5 = new File(var1, var3 + ".dat");
        ServerConfigHandler.method_8202(var1);
        if (!var4.renameTo(var5)) {
            throw new class_2130("Could not convert file for " + var2, (class_4960)null);
        }
    }

    private String method_8220(GameProfile var1) {
        String var2 = null;

        for (int var3 = 0; var3 < this.field_9002.length; var3++) {
            if (this.field_9002[var3] != null && this.field_9002[var3].equalsIgnoreCase(var1.getName())) {
                var2 = this.field_9002[var3];
                break;
            }
        }

        if (var2 == null) {
            throw new class_2130("Could not find the filename for " + var1.getName() + " anymore", (class_4960)null);
        } else {
            return var2;
        }
    }
}

