package com.mojang.realmsclient;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsClientOutdatedScreen;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.RealmsParentalConsentScreen;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class RealmsAvailability {
    private static final Logger LOGGER = LogUtils.getLogger();
    @Nullable
    private static CompletableFuture<Result> future;

    public static CompletableFuture<Result> get() {
        if (future == null || shouldRefresh(future)) {
            future = check();
        }

        return future;
    }

    private static boolean shouldRefresh(CompletableFuture<Result> completableFuture) {
        Result result = (Result)completableFuture.getNow((Object)null);
        return result != null && result.exception() != null;
    }

    private static CompletableFuture<Result> check() {
        return CompletableFuture.supplyAsync(() -> {
            RealmsClient realmsClient = RealmsClient.create();

            try {
                if (realmsClient.clientCompatible() != RealmsClient.CompatibleVersionResponse.COMPATIBLE) {
                    return new Result(RealmsAvailability.Type.INCOMPATIBLE_CLIENT);
                } else {
                    return !realmsClient.hasParentalConsent() ? new Result(RealmsAvailability.Type.NEEDS_PARENTAL_CONSENT) : new Result(RealmsAvailability.Type.SUCCESS);
                }
            } catch (RealmsServiceException var2) {
                LOGGER.error((String)"Couldn't connect to realms", (Throwable)var2);
                return var2.realmsError.errorCode() == 401 ? new Result(RealmsAvailability.Type.AUTHENTICATION_ERROR) : new Result(var2);
            }
        }, Util.ioPool());
    }

    @Environment(EnvType.CLIENT)
    public static record Result(Type type, @Nullable RealmsServiceException exception) {
        public Result(Type type) {
            this(type, (RealmsServiceException)null);
        }

        public Result(RealmsServiceException realmsServiceException) {
            this(RealmsAvailability.Type.UNEXPECTED_ERROR, realmsServiceException);
        }

        public Result(Type type, @Nullable RealmsServiceException realmsServiceException) {
            this.type = type;
            this.exception = realmsServiceException;
        }

        @Nullable
        public Screen createErrorScreen(Screen screen) {
            Object var10000;
            switch (this.type) {
                case SUCCESS:
                    var10000 = null;
                    break;
                case INCOMPATIBLE_CLIENT:
                    var10000 = new RealmsClientOutdatedScreen(screen);
                    break;
                case NEEDS_PARENTAL_CONSENT:
                    var10000 = new RealmsParentalConsentScreen(screen);
                    break;
                case AUTHENTICATION_ERROR:
                    var10000 = new RealmsGenericErrorScreen(Component.translatable("mco.error.invalid.session.title"), Component.translatable("mco.error.invalid.session.message"), screen);
                    break;
                case UNEXPECTED_ERROR:
                    var10000 = new RealmsGenericErrorScreen((RealmsServiceException)Objects.requireNonNull(this.exception), screen);
                    break;
                default:
                    throw new IncompatibleClassChangeError();
            }

            return (Screen)var10000;
        }

        public Type type() {
            return this.type;
        }

        @Nullable
        public RealmsServiceException exception() {
            return this.exception;
        }
    }

    @Environment(EnvType.CLIENT)
    public static enum Type {
        SUCCESS,
        INCOMPATIBLE_CLIENT,
        NEEDS_PARENTAL_CONSENT,
        AUTHENTICATION_ERROR,
        UNEXPECTED_ERROR;
    }
}

