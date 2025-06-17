package com.mojang.realmsclient.util;

import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.exception.RealmsServiceException;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsUtil {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component RIGHT_NOW = Component.translatable("mco.util.time.now");
    private static final int MINUTES = 60;
    private static final int HOURS = 3600;
    private static final int DAYS = 86400;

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

    public static void renderPlayerFace(GuiGraphics guiGraphics, int x, int y, int size, UUID playerUuid) {
        Minecraft minecraft = Minecraft.getInstance();
        ProfileResult profileResult = minecraft.getMinecraftSessionService().fetchProfile(playerUuid, false);
        PlayerSkin playerSkin = profileResult != null ? minecraft.getSkinManager().getInsecureSkin(profileResult.profile()) : DefaultPlayerSkin.get(playerUuid);
        PlayerFaceRenderer.draw(guiGraphics, playerSkin, x, y, size);
    }

    public static <T> CompletableFuture<T> supplyAsync(RealmsUtil.RealmsIoFunction<T> action, @Nullable Consumer<RealmsServiceException> onError) {
        return CompletableFuture.supplyAsync(() -> {
            RealmsClient realmsClient = RealmsClient.getOrCreate();

            try {
                return action.apply(realmsClient);
            } catch (Throwable throwable) {
                if (throwable instanceof RealmsServiceException realmsServiceException) {
                    if (onError != null) {
                        onError.accept(realmsServiceException);
                    }
                } else {
                    LOGGER.error("Unhandled exception", throwable);
                }

                throw new RuntimeException(throwable);
            }
        }, Util.nonCriticalIoPool());
    }

    public static CompletableFuture<Void> runAsync(RealmsUtil.RealmsIoConsumer action, @Nullable Consumer<RealmsServiceException> onError) {
        return supplyAsync(action, onError);
    }

    public static Consumer<RealmsServiceException> openScreenOnFailure(Function<RealmsServiceException, Screen> screenSupplier) {
        Minecraft minecraft = Minecraft.getInstance();
        return realmsServiceException -> minecraft.execute(() -> minecraft.setScreen(screenSupplier.apply(realmsServiceException)));
    }

    public static Consumer<RealmsServiceException> openScreenAndLogOnFailure(Function<RealmsServiceException, Screen> screenSupplier, String errorMessage) {
        return openScreenOnFailure(screenSupplier).andThen(realmsServiceException -> LOGGER.error(errorMessage, realmsServiceException));
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface RealmsIoConsumer extends RealmsUtil.RealmsIoFunction<Void> {
        void accept(RealmsClient client) throws RealmsServiceException;

        default Void apply(RealmsClient client) throws RealmsServiceException {
            this.accept(client);
            return null;
        }
    }

    @FunctionalInterface
    @Environment(EnvType.CLIENT)
    public interface RealmsIoFunction<T> {
        T apply(RealmsClient client) throws RealmsServiceException;
    }
}

