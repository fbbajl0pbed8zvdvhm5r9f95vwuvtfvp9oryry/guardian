package net.minecraft.server;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
final class UserConverter__15880480 implements ProfileLookupCallback {
    UserConverter__15880480(MinecraftServer var1, Map var2, PlayerBans var3) {
        this.f_48571063 = var1;
        this.f_49902778 = var2;
        this.f_89735524 = var3;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.f_48571063.getGameProfileCache().add(var1);
        String[] var2 = (String[])this.f_49902778.get(var1.getName().toLowerCase(Locale.ROOT));
        if (var2 == null) {
            UserConverter.m_58866156().warn("Could not convert user banlist entry for " + var1.getName());
            throw new UserConverter__ConversionException("Profile not in the conversionlist", null);
        }

        Date var3 = var2.length > 1 ? UserConverter.m_73189841(var2[1], null) : null;
        String var4 = var2.length > 2 ? var2[2] : null;
        Date var5 = var2.length > 3 ? UserConverter.m_73189841(var2[3], null) : null;
        String var6 = var2.length > 4 ? var2[4] : null;
        this.f_89735524.add(new PlayerBanEntry(var1, var3, var4, var5, var6));
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        UserConverter.m_58866156().warn("Could not lookup user banlist entry for " + var1.getName(), var2);
        if (!(var2 instanceof ProfileNotFoundException)) {
            throw new UserConverter__ConversionException("Could not request user " + var1.getName() + " from backend systems", var2, null);
        }
    }
}

