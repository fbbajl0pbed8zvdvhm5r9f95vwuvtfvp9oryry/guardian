package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.ErrorCode;
import tv.twitch.chat.IChatAPIListener;

@Environment(EnvType.CLIENT)
class TwitchChat__90578183 implements IChatAPIListener {
    TwitchChat__90578183(TwitchChat var1) {
        this.f_85066333 = var1;
    }

    @Override
    public void chatInitializationCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.f_85066333.chat.setMessageFlushInterval(this.f_85066333.f_93526027);
            this.f_85066333.chat.setUserChangeEventInterval(this.f_85066333.f_75330054);
            this.f_85066333.downloadEmoticonData();
            this.f_85066333.setState(TwitchChat__State.INITIALIZED);
        } else {
            this.f_85066333.setState(TwitchChat__State.UNINITIALIZED);
        }

        try {
            if (this.f_85066333.listener != null) {
                this.f_85066333.listener.chatInitializationCallback(var1);
            }
        } catch (Exception var3) {
            this.f_85066333.error(var3.toString());
        }
    }

    @Override
    public void chatShutdownCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            ErrorCode var2 = this.f_85066333.core.shutdown();
            if (ErrorCode.failed(var2)) {
                String var3 = ErrorCode.getString(var2);
                this.f_85066333.error(String.format("Error shutting down the Twitch sdk: %s", var3));
            }

            this.f_85066333.setState(TwitchChat__State.UNINITIALIZED);
        } else {
            this.f_85066333.setState(TwitchChat__State.INITIALIZED);
            this.f_85066333.error(String.format("Error shutting down Twith chat: %s", var1));
        }

        try {
            if (this.f_85066333.listener != null) {
                this.f_85066333.listener.chatShutdownCallback(var1);
            }
        } catch (Exception var4) {
            this.f_85066333.error(var4.toString());
        }
    }

    @Override
    public void chatEmoticonDataDownloadCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.f_85066333.prepareEmoticonData();
        }
    }
}

