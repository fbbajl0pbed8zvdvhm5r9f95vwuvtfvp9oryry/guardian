package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
class IngestTester__08641231 implements IStreamCallbacks {
    IngestTester__08641231(IngestTester var1) {
        this.f_10670706 = var1;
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
        this.f_10670706.f_82056931 = false;
        if (ErrorCode.succeeded(var1)) {
            this.f_10670706.f_27568408 = true;
            this.f_10670706.f_66087443 = System.currentTimeMillis();
            this.f_10670706.setState(IngestTester__State.CONNECTING_TO_SERVER);
        } else {
            this.f_10670706.f_02296298 = false;
            this.f_10670706.setState(IngestTester__State.DONE_TESTING_SERVER);
        }
    }

    @Override
    public void stopCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            System.out.println("IngestTester.stopCallback failed to stop - " + this.f_10670706.currentServer.serverName + ": " + var1.toString());
        }

        this.f_10670706.f_76624678 = false;
        this.f_10670706.f_27568408 = false;
        this.f_10670706.setState(IngestTester__State.DONE_TESTING_SERVER);
        this.f_10670706.currentServer = null;
        if (this.f_10670706.f_70288299) {
            this.f_10670706.setState(IngestTester__State.CANCELLING);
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

