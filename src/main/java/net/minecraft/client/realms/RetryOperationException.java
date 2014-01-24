package net.minecraft.client.realms;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RetryOperationException extends RealmsException {
    public final int retryAfterAmountInSeconds;

    public RetryOperationException(int var1) {
        super(503, "Retry operation", -1, "");
        this.retryAfterAmountInSeconds = var1;
    }
}

