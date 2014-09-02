package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1930;
import net.minecraft.client.twitch.TwitchStream;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.ArchivingState;
import tv.twitch.broadcast.ChannelInfo;
import tv.twitch.broadcast.GameInfoList;
import tv.twitch.broadcast.IStreamCallbacks;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.UserInfo;

@Environment(EnvType.CLIENT)
class class_4863 implements IStreamCallbacks {
    class_4863(TwitchStream var1) {
        this.field_11387 = var1;
    }

    @Override
    public void requestAuthTokenCallback(ErrorCode var1, AuthToken var2) {
    }

    @Override
    public void loginCallback(ErrorCode var1, ChannelInfo var2) {
    }

    @Override
    public void getIngestServersCallback(ErrorCode var1, IngestList var2) {
    }

    @Override
    public void getUserInfoCallback(ErrorCode var1, UserInfo var2) {
    }

    @Override
    public void getStreamInfoCallback(ErrorCode var1, StreamInfo var2) {
    }

    @Override
    public void getArchivingStateCallback(ErrorCode var1, ArchivingState var2) {
    }

    @Override
    public void runCommercialCallback(ErrorCode var1) {
    }

    @Override
    public void setStreamInfoCallback(ErrorCode var1) {
    }

    @Override
    public void getGameNameListCallback(ErrorCode var1, GameInfoList var2) {
    }

    @Override
    public void bufferUnlockCallback(long var1) {
    }

    @Override
    public void startCallback(ErrorCode var1) {
        this.field_11387.field_11385 = false;
        if (ErrorCode.succeeded(var1)) {
            this.field_11387.field_11384 = true;
            this.field_11387.startTestTime = System.currentTimeMillis();
            this.field_11387.method_7225(class_1930.CONNECTING_TO_SERVER);
        } else {
            this.field_11387.field_8315 = false;
            this.field_11387.method_7225(class_1930.DONE_TESTING_SERVER);
        }
    }

    @Override
    public void stopCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            System.out.println("IngestTester.stopCallback failed to stop - " + this.field_11387.ingestServer.serverName + ": " + var1.toString());
        }

        this.field_11387.field_11386 = false;
        this.field_11387.field_11384 = false;
        this.field_11387.method_7225(class_1930.DONE_TESTING_SERVER);
        this.field_11387.ingestServer = null;
        if (this.field_11387.isShutdown) {
            this.field_11387.method_7225(class_1930.CANCELLING);
        }
    }

    @Override
    public void sendActionMetaDataCallback(ErrorCode var1) {
    }

    @Override
    public void sendStartSpanMetaDataCallback(ErrorCode var1) {
    }

    @Override
    public void sendEndSpanMetaDataCallback(ErrorCode var1) {
    }
}

