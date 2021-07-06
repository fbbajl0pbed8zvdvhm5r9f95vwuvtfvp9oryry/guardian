package com.mojang.realmsclient.exception;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RetryCallException extends RealmsServiceException {
    public static final int DEFAULT_DELAY = 5;
    public final int delaySeconds;

    public RetryCallException(int retryAfter, int httpResultCode) {
        super(httpResultCode, "Retry operation", -1, "");
        if (retryAfter >= 0 && retryAfter <= 120) {
            this.delaySeconds = retryAfter;
        } else {
            this.delaySeconds = 5;
        }
    }
}

