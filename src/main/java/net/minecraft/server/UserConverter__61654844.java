package net.minecraft.server;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import java.io.File;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.dedicated.DedicatedServer;

@Environment(EnvType.SERVER)
final class UserConverter__61654844 implements ProfileLookupCallback {
    UserConverter__61654844(DedicatedServer var1, File var2, File var3, File var4, String[] var5) {
        this.f_06163564 = var1;
        this.f_60036895 = var2;
        this.f_62375027 = var3;
        this.f_38715816 = var4;
        this.f_92752558 = var5;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.f_06163564.getGameProfileCache().add(var1);
        UUID var2 = var1.getId();
        if (var2 == null) {
            throw new UserConverter__ConversionException("Missing UUID for user profile " + var1.getName(), null);
        }

        this.convertPlayerFile(this.f_60036895, this.getPlayerFileName(var1), var2.toString());
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        UserConverter.m_58866156().warn("Could not lookup user uuid for " + var1.getName(), var2);
        if (var2 instanceof ProfileNotFoundException) {
            String var3 = this.getPlayerFileName(var1);
            this.convertPlayerFile(this.f_62375027, var3, var3);
        } else {
            throw new UserConverter__ConversionException("Could not request user " + var1.getName() + " from backend systems", var2, null);
        }
    }

    private void convertPlayerFile(File var1, String var2, String var3) {
        File var4 = new File(this.f_38715816, var2 + ".dat");
        File var5 = new File(var1, var3 + ".dat");
        UserConverter.m_10384571(var1);
        if (!var4.renameTo(var5)) {
            throw new UserConverter__ConversionException("Could not convert file for " + var2, null);
        }
    }

    private String getPlayerFileName(GameProfile var1) {
        String var2 = null;

        for (int var3 = 0; var3 < this.f_92752558.length; var3++) {
            if (this.f_92752558[var3] != null && this.f_92752558[var3].equalsIgnoreCase(var1.getName())) {
                var2 = this.f_92752558[var3];
                break;
            }
        }

        if (var2 == null) {
            throw new UserConverter__ConversionException("Could not find the filename for " + var1.getName() + " anymore", null);
        } else {
            return var2;
        }
    }
}

