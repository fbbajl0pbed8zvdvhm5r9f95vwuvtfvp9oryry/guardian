package net.minecraft.client.twitch;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.ArchivingState;
import tv.twitch.broadcast.ChannelInfo;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.GameInfoList;
import tv.twitch.broadcast.IStreamCallbacks;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.UserInfo;

@Environment(EnvType.CLIENT)
class BroadcastController__07049663 implements IStreamCallbacks {
    BroadcastController__07049663(BroadcastController var1) {
        this.f_36556115 = var1;
    }

    @Override
    public void requestAuthTokenCallback(ErrorCode var1, AuthToken var2) {
        if (ErrorCode.succeeded(var1)) {
            this.f_36556115.token = var2;
            this.f_36556115.setStatus(BroadcastController__State.AUTHENTICATED);
        } else {
            this.f_36556115.token.data = "";
            this.f_36556115.setStatus(BroadcastController__State.INITIALIZED);
            String var3 = ErrorCode.getString(var1);
            this.f_36556115.error(String.format("RequestAuthTokenDoneCallback got failure: %s", var3));
        }

        try {
            if (this.f_36556115.listener != null) {
                this.f_36556115.listener.requestAuthTokenCallback(var1, var2);
            }
        } catch (Exception var4) {
            this.f_36556115.error(var4.toString());
        }
    }

    @Override
    public void loginCallback(ErrorCode var1, ChannelInfo var2) {
        if (ErrorCode.succeeded(var1)) {
            this.f_36556115.channelInfo = var2;
            this.f_36556115.setStatus(BroadcastController__State.LOGGED_IN);
            this.f_36556115.loggedIn = true;
        } else {
            this.f_36556115.setStatus(BroadcastController__State.INITIALIZED);
            this.f_36556115.loggedIn = false;
            String var3 = ErrorCode.getString(var1);
            this.f_36556115.error(String.format("LoginCallback got failure: %s", var3));
        }

        try {
            if (this.f_36556115.listener != null) {
                this.f_36556115.listener.loginCallback(var1);
            }
        } catch (Exception var4) {
            this.f_36556115.error(var4.toString());
        }
    }

    @Override
    public void getIngestServersCallback(ErrorCode var1, IngestList var2) {
        if (ErrorCode.succeeded(var1)) {
            this.f_36556115.servers = var2;
            this.f_36556115.defaultServer = this.f_36556115.servers.getDefaultServer();
            this.f_36556115.setStatus(BroadcastController__State.RECEIVED_INGEST_SERVERS);

            try {
                if (this.f_36556115.listener != null) {
                    this.f_36556115.listener.getIngestServersCallback(var2);
                }
            } catch (Exception var4) {
                this.f_36556115.error(var4.toString());
            }
        } else {
            String var3 = ErrorCode.getString(var1);
            this.f_36556115.error(String.format("IngestListCallback got failure: %s", var3));
            this.f_36556115.setStatus(BroadcastController__State.LOGGING_IN);
        }
    }

    @Override
    public void getUserInfoCallback(ErrorCode var1, UserInfo var2) {
        this.f_36556115.userInfo = var2;
        if (ErrorCode.failed(var1)) {
            String var3 = ErrorCode.getString(var1);
            this.f_36556115.error(String.format("UserInfoDoneCallback got failure: %s", var3));
        }
    }

    @Override
    public void getStreamInfoCallback(ErrorCode var1, StreamInfo var2) {
        if (ErrorCode.succeeded(var1)) {
            this.f_36556115.streamInfo = var2;

            try {
                if (this.f_36556115.listener != null) {
                    this.f_36556115.listener.getStreamInfoCallback(var2);
                }
            } catch (Exception var4) {
                this.f_36556115.error(var4.toString());
            }
        } else {
            String var3 = ErrorCode.getString(var1);
            this.f_36556115.warn(String.format("StreamInfoDoneCallback got failure: %s", var3));
        }
    }

    @Override
    public void getArchivingStateCallback(ErrorCode var1, ArchivingState var2) {
        this.f_36556115.archivingState = var2;
        if (ErrorCode.failed(var1)) {
        }
    }

    @Override
    public void runCommercialCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.f_36556115.warn(String.format("RunCommercialCallback got failure: %s", var2));
        }
    }

    @Override
    public void setStreamInfoCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.f_36556115.warn(String.format("SetStreamInfoCallback got failure: %s", var2));
        }
    }

    @Override
    public void getGameNameListCallback(ErrorCode var1, GameInfoList var2) {
        if (ErrorCode.failed(var1)) {
            String var3 = ErrorCode.getString(var1);
            this.f_36556115.error(String.format("GameNameListCallback got failure: %s", var3));
        }

        try {
            if (this.f_36556115.listener != null) {
                this.f_36556115.listener.getGameNameListCallback(var1, var2 == null ? new GameInfo[0] : var2.list);
            }
        } catch (Exception var4) {
            this.f_36556115.error(var4.toString());
        }
    }

    @Override
    public void bufferUnlockCallback(long var1) {
        FrameBuffer var3 = FrameBuffer.lookupBuffer(var1);
        this.f_36556115.freeBuffers.add(var3);
    }

    @Override
    public void startCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            try {
                if (this.f_36556115.listener != null) {
                    this.f_36556115.listener.broadcastStartCallback();
                }
            } catch (Exception var4) {
                this.f_36556115.error(var4.toString());
            }

            this.f_36556115.setStatus(BroadcastController__State.BROADCASTING);
        } else {
            this.f_36556115.videoParams = null;
            this.f_36556115.audioParams = null;
            this.f_36556115.setStatus(BroadcastController__State.READY_TO_BROADCAST);

            try {
                if (this.f_36556115.listener != null) {
                    this.f_36556115.listener.broadcastStartFailed(var1);
                }
            } catch (Exception var3) {
                this.f_36556115.error(var3.toString());
            }

            String var2 = ErrorCode.getString(var1);
            this.f_36556115.error(String.format("startCallback got failure: %s", var2));
        }
    }

    @Override
    public void stopCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.f_36556115.videoParams = null;
            this.f_36556115.audioParams = null;
            this.f_36556115.m_47280855();

            try {
                if (this.f_36556115.listener != null) {
                    this.f_36556115.listener.broadcastStopCallback();
                }
            } catch (Exception var3) {
                this.f_36556115.error(var3.toString());
            }

            if (this.f_36556115.loggedIn) {
                this.f_36556115.setStatus(BroadcastController__State.READY_TO_BROADCAST);
            } else {
                this.f_36556115.setStatus(BroadcastController__State.INITIALIZED);
            }
        } else {
            this.f_36556115.setStatus(BroadcastController__State.READY_TO_BROADCAST);
            String var2 = ErrorCode.getString(var1);
            this.f_36556115.error(String.format("stopCallback got failure: %s", var2));
        }
    }

    @Override
    public void sendActionMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.f_36556115.error(String.format("sendActionMetaDataCallback got failure: %s", var2));
        }
    }

    @Override
    public void sendStartSpanMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.f_36556115.error(String.format("sendStartSpanMetaDataCallback got failure: %s", var2));
        }
    }

    @Override
    public void sendEndSpanMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.f_36556115.error(String.format("sendEndSpanMetaDataCallback got failure: %s", var2));
        }
    }
}

