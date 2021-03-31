package com.mojang.realmsclient.util;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.util.UUIDTypeAdapter;
import java.util.Date;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public class RealmsUtil {
    private static final YggdrasilAuthenticationService AUTHENTICATION_SERVICE = new YggdrasilAuthenticationService(Minecraft.getInstance().getProxy());
    private static final MinecraftSessionService SESSION_SERVICE;
    public static LoadingCache<String, GameProfile> gameProfileCache;
    private static final int MINUTES = 60;
    private static final int HOURS = 3600;
    private static final int DAYS = 86400;

    public static String uuidToName(String string) throws Exception {
        GameProfile gameProfile = (GameProfile)gameProfileCache.get(string);
        return gameProfile.getName();
    }

    public static Map<MinecraftProfileTexture.Type, MinecraftProfileTexture> getTextures(String string) {
        try {
            GameProfile gameProfile = (GameProfile)gameProfileCache.get(string);
            return SESSION_SERVICE.getTextures(gameProfile, false);
        } catch (Exception var2) {
            return Maps.newHashMap();
        }
    }

    public static String convertToAgePresentation(long l) {
        if (l < 0L) {
            return "right now";
        } else {
            long m = l / 1000L;
            if (m < 60L) {
                return (m == 1L ? "1 second" : m + " seconds") + " ago";
            } else {
                long p;
                if (m < 3600L) {
                    p = m / 60L;
                    return (p == 1L ? "1 minute" : p + " minutes") + " ago";
                } else if (m < 86400L) {
                    p = m / 3600L;
                    return (p == 1L ? "1 hour" : p + " hours") + " ago";
                } else {
                    p = m / 86400L;
                    return (p == 1L ? "1 day" : p + " days") + " ago";
                }
            }
        }
    }

    public static String convertToAgePresentationFromInstant(Date date) {
        return convertToAgePresentation(System.currentTimeMillis() - date.getTime());
    }

    static {
        SESSION_SERVICE = AUTHENTICATION_SERVICE.createMinecraftSessionService();
        gameProfileCache = CacheBuilder.newBuilder().expireAfterWrite(60L, TimeUnit.MINUTES).build(new CacheLoader<String, GameProfile>() {
            public GameProfile load(String string) throws Exception {
                GameProfile gameProfile = RealmsUtil.SESSION_SERVICE.fillProfileProperties(new GameProfile(UUIDTypeAdapter.fromString(string), (String)null), false);
                if (gameProfile == null) {
                    throw new Exception("Couldn't get profile");
                } else {
                    return gameProfile;
                }
            }
        });
    }
}

