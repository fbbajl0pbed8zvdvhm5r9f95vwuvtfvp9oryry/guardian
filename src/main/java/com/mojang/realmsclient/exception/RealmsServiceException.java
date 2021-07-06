package com.mojang.realmsclient.exception;

import com.mojang.realmsclient.client.RealmsError;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.language.I18n;

@Environment(EnvType.CLIENT)
public class RealmsServiceException extends Exception {
    public final int httpResultCode;
    public final String httpResponseContent;
    public final int errorCode;
    public final String errorMsg;

    public RealmsServiceException(int httpResultCode, String httpResponseContent, RealmsError realmsError) {
        super(httpResponseContent);
        this.httpResultCode = httpResultCode;
        this.httpResponseContent = httpResponseContent;
        this.errorCode = realmsError.getErrorCode();
        this.errorMsg = realmsError.getErrorMessage();
    }

    public RealmsServiceException(int httpResultCode, String httpResponseContent, int errorCode, String errorMsg) {
        super(httpResponseContent);
        this.httpResultCode = httpResultCode;
        this.httpResponseContent = httpResponseContent;
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
    }

    @Override
    public String toString() {
        if (this.errorCode == -1) {
            return "Realms (" + this.httpResultCode + ") " + this.httpResponseContent;
        }

        String string = "mco.errorMessage." + this.errorCode;
        String string2 = I18n.get(string);
        return (string2.equals(string) ? this.errorMsg : string2) + " - " + this.errorCode;
    }
}

