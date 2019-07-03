package net.minecraft.unmapped;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.util.UUIDTypeAdapter;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.Realms;

@Environment(EnvType.CLIENT)
public class C_87704077 {
    private static final YggdrasilAuthenticationService f_65750537 = new YggdrasilAuthenticationService(Realms.m_88013691(), UUID.randomUUID().toString());
    private static final MinecraftSessionService f_81515554 = f_65750537.createMinecraftSessionService();
    public static LoadingCache<String, GameProfile> f_49241307 = CacheBuilder.newBuilder()
        .expireAfterWrite(60L, TimeUnit.MINUTES)
        .build(new CacheLoader<String, GameProfile>() {
            public GameProfile load(String string) throws Exception {
                GameProfile gameProfile = C_87704077.f_81515554.fillProfileProperties(new GameProfile(UUIDTypeAdapter.fromString(string), null), false);
                if (gameProfile == null) {
                    throw new Exception("Couldn't get profile");
                } else {
                    return gameProfile;
                }
            }
        });

    public static String m_55317023(String string) throws Exception {
        GameProfile gameProfile = f_49241307.get(string);
        return gameProfile.getName();
    }

    public static Map<Type, MinecraftProfileTexture> m_47565481(String string) {
        try {
            GameProfile gameProfile = f_49241307.get(string);
            return f_81515554.getTextures(gameProfile, false);
        } catch (Exception exception) {
            return new HashMap<>();
        }
    }

    public static void m_92527118(String string) {
        Realms.m_18263047(string);
    }

    public static String m_73338056(Long long_) {
        if (long_ < 0L) {
            return "right now";
        } else {
            long l = long_ / 1000L;
            if (l < 60L) {
                return (l == 1L ? "1 second" : l + " seconds") + " ago";
            } else if (l < 3600L) {
                long m = l / 60L;
                return (m == 1L ? "1 minute" : m + " minutes") + " ago";
            } else if (l < 86400L) {
                long n = l / 3600L;
                return (n == 1L ? "1 hour" : n + " hours") + " ago";
            } else {
                long o = l / 86400L;
                return (o == 1L ? "1 day" : o + " days") + " ago";
            }
        }
    }
}

