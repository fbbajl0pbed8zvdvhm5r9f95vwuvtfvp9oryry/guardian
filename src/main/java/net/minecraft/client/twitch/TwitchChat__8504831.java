package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.ErrorCode;
import tv.twitch.chat.IChatAPIListener;

@Environment(EnvType.CLIENT)
class TwitchChat__8504831 implements IChatAPIListener {
    TwitchChat__8504831(TwitchChat var1) {
        this.f_8950553 = var1;
    }

    @Override
    public void chatInitializationCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.f_8950553.chat.setMessageFlushInterval(this.f_8950553.f_2954995);
            this.f_8950553.chat.setUserChangeEventInterval(this.f_8950553.f_6131852);
            this.f_8950553.downloadEmoticonData();
            this.f_8950553.setState(TwitchChat__State.INITIALIZED);
        } else {
            this.f_8950553.setState(TwitchChat__State.UNINITIALIZED);
        }

        try {
            if (this.f_8950553.listener != null) {
                this.f_8950553.listener.chatInitializationCallback(var1);
            }
        } catch (Exception var3) {
            this.f_8950553.error(var3.toString());
        }
    }

    @Override
    public void chatShutdownCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            ErrorCode var2 = this.f_8950553.core.shutdown();
            if (ErrorCode.failed(var2)) {
                String var3 = ErrorCode.getString(var2);
                this.f_8950553.error(String.format("Error shutting down the Twitch sdk: %s", var3));
            }

            this.f_8950553.setState(TwitchChat__State.UNINITIALIZED);
        } else {
            this.f_8950553.setState(TwitchChat__State.INITIALIZED);
            this.f_8950553.error(String.format("Error shutting down Twith chat: %s", var1));
        }

        try {
            if (this.f_8950553.listener != null) {
                this.f_8950553.listener.chatShutdownCallback(var1);
            }
        } catch (Exception var4) {
            this.f_8950553.error(var4.toString());
        }
    }

    @Override
    public void chatEmoticonDataDownloadCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.f_8950553.prepareEmoticonData();
        }
    }
}

