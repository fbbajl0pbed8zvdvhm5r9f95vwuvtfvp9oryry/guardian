package com.mojang.realmsclient.client;

import com.google.common.base.Strings;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.exception.RealmsHttpException;
import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.GsonHelper;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public interface RealmsError {
    Component NO_MESSAGE = Component.translatable("mco.errorMessage.noDetails");
    Logger LOGGER = LogUtils.getLogger();

    int errorCode();

    Component errorMessage();

    String logMessage();

    static RealmsError parse(int i, String string) {
        if (i == 429) {
            return RealmsError.CustomError.SERVICE_BUSY;
        } else if (Strings.isNullOrEmpty(string)) {
            return RealmsError.CustomError.noPayload(i);
        } else {
            try {
                JsonObject jsonObject = JsonParser.parseString(string).getAsJsonObject();
                String string2 = GsonHelper.getAsString(jsonObject, "reason", (String)null);
                String string3 = GsonHelper.getAsString(jsonObject, "errorMsg", (String)null);
                int j = GsonHelper.getAsInt(jsonObject, "errorCode", -1);
                if (string3 != null || string2 != null || j != -1) {
                    return new ErrorWithJsonPayload(i, j != -1 ? j : i, string2, string3);
                }
            } catch (Exception var6) {
                LOGGER.error((String)"Could not parse RealmsError", (Throwable)var6);
            }

            return new ErrorWithRawPayload(i, string);
        }
    }

    @Environment(EnvType.CLIENT)
    public static record CustomError(int httpCode, @Nullable Component payload) implements RealmsError {
        public static final CustomError SERVICE_BUSY = new CustomError(429, Component.translatable("mco.errorMessage.serviceBusy"));
        public static final Component RETRY_MESSAGE = Component.translatable("mco.errorMessage.retry");

        public CustomError(int i, @Nullable Component component) {
            this.httpCode = i;
            this.payload = component;
        }

        public static CustomError unknownCompatibilityResponse(String string) {
            return new CustomError(500, Component.translatable("mco.errorMessage.realmsService.unknownCompatibility", string));
        }

        public static CustomError connectivityError(RealmsHttpException realmsHttpException) {
            return new CustomError(500, Component.translatable("mco.errorMessage.realmsService.connectivity", realmsHttpException.getMessage()));
        }

        public static CustomError retry(int i) {
            return new CustomError(i, RETRY_MESSAGE);
        }

        public static CustomError noPayload(int i) {
            return new CustomError(i, (Component)null);
        }

        public int errorCode() {
            return this.httpCode;
        }

        public Component errorMessage() {
            return this.payload != null ? this.payload : NO_MESSAGE;
        }

        public String logMessage() {
            return this.payload != null ? String.format(Locale.ROOT, "Realms service error (%d) with message '%s'", this.httpCode, this.payload.getString()) : String.format(Locale.ROOT, "Realms service error (%d) with no payload", this.httpCode);
        }

        public int httpCode() {
            return this.httpCode;
        }

        @Nullable
        public Component payload() {
            return this.payload;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record ErrorWithJsonPayload(int httpCode, int code, @Nullable String reason, @Nullable String message) implements RealmsError {
        public ErrorWithJsonPayload(int i, int j, @Nullable String string, @Nullable String string2) {
            this.httpCode = i;
            this.code = j;
            this.reason = string;
            this.message = string2;
        }

        public int errorCode() {
            return this.code;
        }

        public Component errorMessage() {
            String string = "mco.errorMessage." + this.code;
            if (I18n.exists(string)) {
                return Component.translatable(string);
            } else {
                if (this.reason != null) {
                    String string2 = "mco.errorReason." + this.reason;
                    if (I18n.exists(string2)) {
                        return Component.translatable(string2);
                    }
                }

                return (Component)(this.message != null ? Component.literal(this.message) : NO_MESSAGE);
            }
        }

        public String logMessage() {
            return String.format(Locale.ROOT, "Realms service error (%d/%d/%s) with message '%s'", this.httpCode, this.code, this.reason, this.message);
        }

        public int httpCode() {
            return this.httpCode;
        }

        public int code() {
            return this.code;
        }

        @Nullable
        public String reason() {
            return this.reason;
        }

        @Nullable
        public String message() {
            return this.message;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record ErrorWithRawPayload(int httpCode, String payload) implements RealmsError {
        public ErrorWithRawPayload(int i, String string) {
            this.httpCode = i;
            this.payload = string;
        }

        public int errorCode() {
            return this.httpCode;
        }

        public Component errorMessage() {
            return Component.literal(this.payload);
        }

        public String logMessage() {
            return String.format(Locale.ROOT, "Realms service error (%d) with raw payload '%s'", this.httpCode, this.payload);
        }

        public int httpCode() {
            return this.httpCode;
        }

        public String payload() {
            return this.payload;
        }
    }

    @Environment(EnvType.CLIENT)
    public static record AuthenticationError(String message) implements RealmsError {
        public static final int ERROR_CODE = 401;

        public AuthenticationError(String string) {
            this.message = string;
        }

        public int errorCode() {
            return 401;
        }

        public Component errorMessage() {
            return Component.literal(this.message);
        }

        public String logMessage() {
            return String.format(Locale.ROOT, "Realms authentication error with message '%s'", this.message);
        }

        public String message() {
            return this.message;
        }
    }
}

