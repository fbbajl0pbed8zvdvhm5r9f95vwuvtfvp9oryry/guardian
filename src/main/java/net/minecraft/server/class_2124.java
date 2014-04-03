package net.minecraft.server;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import com.mojang.authlib.yggdrasil.ProfileNotFoundException;
import java.text.ParseException;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.SERVER)
final class class_2124 implements ProfileLookupCallback {
    class_2124(MinecraftServer var1, Map var2, BannedPlayerList var3) {
        this.field_8989 = var1;
        this.field_8990 = var2;
        this.field_8991 = var3;
    }

    @Override
    public void onProfileLookupSucceeded(GameProfile var1) {
        this.field_8989.getUserCache().add(var1);
        String[] var2 = (String[])this.field_8990.get(var1.getName().toLowerCase(Locale.ROOT));
        if (var2 == null) {
            ServerConfigHandler.method_8201().warn("Could not convert user banlist entry for " + var1.getName());
            throw new class_2130("Profile not in the conversionlist", null);
        }

        try {
            Date var3 = var2.length > 1 ? BanEntry.DATE_FORMAT.parse(var2[1]) : null;
            String var4 = var2.length > 2 ? var2[2] : null;
            Date var5 = var2.length > 3 ? BanEntry.DATE_FORMAT.parse(var2[3]) : null;
            String var6 = var2.length > 4 ? var2[4] : null;
            this.field_8991.add(new BannedPlayerEntry(var1, var3, var4, var5, var6));
        } catch (ParseException var7) {
            ServerConfigHandler.method_8201().warn("Could not parse user banlist entry for " + var1.getName(), var7);
            this.field_8991.add(new BannedPlayerEntry(var1));
        }
    }

    @Override
    public void onProfileLookupFailed(GameProfile var1, Exception var2) {
        ServerConfigHandler.method_8201().warn("Could not lookup user banlist entry for " + var1.getName(), var2);
        if (!(var2 instanceof ProfileNotFoundException)) {
            throw new class_2130("Could not request user " + var1.getName() + " from backend systems", var2, null);
        }
    }
}

