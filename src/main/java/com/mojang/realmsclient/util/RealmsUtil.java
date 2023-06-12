package com.mojang.realmsclient.util;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.util.UUIDTypeAdapter;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class RealmsUtil {
    static final MinecraftSessionService SESSION_SERVICE = Minecraft.getInstance().getMinecraftSessionService();
    private static final Component RIGHT_NOW = Component.translatable("mco.util.time.now");
    private static final LoadingCache<String, GameProfile> GAME_PROFILE_CACHE = CacheBuilder.newBuilder()
        .expireAfterWrite(60L, TimeUnit.MINUTES)
        .build(new CacheLoader<String, GameProfile>() {
            public GameProfile load(String uuid) {
                return RealmsUtil.SESSION_SERVICE.fillProfileProperties(new GameProfile(UUIDTypeAdapter.fromString(uuid), null), false);
            }
        });
    private static final int MINUTES = 60;
    private static final int HOURS = 3600;
    private static final int DAYS = 86400;

    public static String uuidToName(String profileUuid) {
        return GAME_PROFILE_CACHE.getUnchecked(profileUuid).getName();
    }

    public static GameProfile getGameProfile(String profileUuid) {
        return GAME_PROFILE_CACHE.getUnchecked(profileUuid);
    }

    public static Component convertToAgePresentation(long millis) {
        if (millis < 0L) {
            return RIGHT_NOW;
        } else {
            long l = millis / 1000L;
            if (l < 60L) {
                return Component.translatable("mco.time.secondsAgo", l);
            } else if (l < 3600L) {
                long m = l / 60L;
                return Component.translatable("mco.time.minutesAgo", m);
            } else if (l < 86400L) {
                long n = l / 3600L;
                return Component.translatable("mco.time.hoursAgo", n);
            } else {
                long o = l / 86400L;
                return Component.translatable("mco.time.daysAgo", o);
            }
        }
    }

    public static Component convertToAgePresentationFromInstant(Date date) {
        return convertToAgePresentation(System.currentTimeMillis() - date.getTime());
    }

    public static void renderPlayerFace(GuiGraphics graphics, int x, int y, int size, String playerUuid) {
        GameProfile gameProfile = getGameProfile(playerUuid);
        ResourceLocation resourceLocation = Minecraft.getInstance().getSkinManager().getInsecureSkinLocation(gameProfile);
        PlayerFaceRenderer.draw(graphics, resourceLocation, x, y, size);
    }
}

