package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1925;
import net.minecraft.client.twitch.Twitch;
import tv.twitch.ErrorCode;
import tv.twitch.chat.IChatAPIListener;

@Environment(EnvType.CLIENT)
class class_4861 implements IChatAPIListener {
    class_4861(Twitch var1) {
        this.field_11358 = var1;
    }

    @Override
    public void chatInitializationCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.field_11358.chat.setMessageFlushInterval(this.field_11358.messageFlushInterval);
            this.field_11358.chat.setUserChangeEventInterval(this.field_11358.userChangeEventInterval);
            this.field_11358.method_7216();
            this.field_11358.method_10438(class_1925.INITIALIZED);
        } else {
            this.field_11358.method_10438(class_1925.UNINITIALIZED);
        }

        try {
            if (this.field_11358.field_8278 != null) {
                this.field_11358.field_8278.method_10467(var1);
            }
        } catch (Exception var3) {
            this.field_11358.logError(var3.toString());
        }
    }

    @Override
    public void chatShutdownCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            ErrorCode var2 = this.field_11358.core.shutdown();
            if (ErrorCode.failed(var2)) {
                String var3 = ErrorCode.getString(var2);
                this.field_11358.logError(String.format("Error shutting down the Twitch sdk: %s", var3));
            }

            this.field_11358.method_10438(class_1925.UNINITIALIZED);
        } else {
            this.field_11358.method_10438(class_1925.INITIALIZED);
            this.field_11358.logError(String.format("Error shutting down Twith chat: %s", var1));
        }

        try {
            if (this.field_11358.field_8278 != null) {
                this.field_11358.field_8278.method_10469(var1);
            }
        } catch (Exception var4) {
            this.field_11358.logError(var4.toString());
        }
    }

    @Override
    public void chatEmoticonDataDownloadCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.field_11358.method_7217();
        }
    }
}

