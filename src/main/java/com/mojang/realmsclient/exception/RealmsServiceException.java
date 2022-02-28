package com.mojang.realmsclient.exception;

import com.mojang.realmsclient.client.RealmsError;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.language.I18n;

@Environment(EnvType.CLIENT)
public class RealmsServiceException extends Exception {
    public final int httpResultCode;
    public final String rawResponse;
    @Nullable
    public final RealmsError realmsError;

    public RealmsServiceException(int httpResultCode, String httpResponseContent, RealmsError realmsError) {
        super(httpResponseContent);
        this.httpResultCode = httpResultCode;
        this.rawResponse = httpResponseContent;
        this.realmsError = realmsError;
    }

    public RealmsServiceException(int httpResultCode, String rawResponse) {
        super(rawResponse);
        this.httpResultCode = httpResultCode;
        this.rawResponse = rawResponse;
        this.realmsError = null;
    }

    @Override
    public String toString() {
        if (this.realmsError != null) {
            String string = "mco.errorMessage." + this.realmsError.getErrorCode();
            String string2 = I18n.exists(string) ? I18n.get(string) : this.realmsError.getErrorMessage();
            return "Realms service error (%d/%d) %s".formatted(this.httpResultCode, this.realmsError.getErrorCode(), string2);
        } else {
            return "Realms service error (%d) %s".formatted(this.httpResultCode, this.rawResponse);
        }
    }

    public int realmsErrorCodeOrDefault(int defaultErrorCode) {
        return this.realmsError != null ? this.realmsError.getErrorCode() : defaultErrorCode;
    }
}

