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
class BroadcastController__1540420 implements IStreamCallbacks {
    BroadcastController__1540420(BroadcastController var1) {
        this.f_3392983 = var1;
    }

    @Override
    public void requestAuthTokenCallback(ErrorCode var1, AuthToken var2) {
        if (ErrorCode.succeeded(var1)) {
            this.f_3392983.token = var2;
            this.f_3392983.setStatus(BroadcastController__State.AUTHENTICATED);
        } else {
            this.f_3392983.token.data = "";
            this.f_3392983.setStatus(BroadcastController__State.INITIALIZED);
            String var3 = ErrorCode.getString(var1);
            this.f_3392983.error(String.format("RequestAuthTokenDoneCallback got failure: %s", var3));
        }

        try {
            if (this.f_3392983.listener != null) {
                this.f_3392983.listener.requestAuthTokenCallback(var1, var2);
            }
        } catch (Exception var4) {
            this.f_3392983.error(var4.toString());
        }
    }

    @Override
    public void loginCallback(ErrorCode var1, ChannelInfo var2) {
        if (ErrorCode.succeeded(var1)) {
            this.f_3392983.channelInfo = var2;
            this.f_3392983.setStatus(BroadcastController__State.LOGGED_IN);
            this.f_3392983.loggedIn = true;
        } else {
            this.f_3392983.setStatus(BroadcastController__State.INITIALIZED);
            this.f_3392983.loggedIn = false;
            String var3 = ErrorCode.getString(var1);
            this.f_3392983.error(String.format("LoginCallback got failure: %s", var3));
        }

        try {
            if (this.f_3392983.listener != null) {
                this.f_3392983.listener.loginCallback(var1);
            }
        } catch (Exception var4) {
            this.f_3392983.error(var4.toString());
        }
    }

    @Override
    public void getIngestServersCallback(ErrorCode var1, IngestList var2) {
        if (ErrorCode.succeeded(var1)) {
            this.f_3392983.servers = var2;
            this.f_3392983.defaultServer = this.f_3392983.servers.getDefaultServer();
            this.f_3392983.setStatus(BroadcastController__State.RECEIVED_INGEST_SERVERS);

            try {
                if (this.f_3392983.listener != null) {
                    this.f_3392983.listener.getIngestServersCallback(var2);
                }
            } catch (Exception var4) {
                this.f_3392983.error(var4.toString());
            }
        } else {
            String var3 = ErrorCode.getString(var1);
            this.f_3392983.error(String.format("IngestListCallback got failure: %s", var3));
            this.f_3392983.setStatus(BroadcastController__State.LOGGING_IN);
        }
    }

    @Override
    public void getUserInfoCallback(ErrorCode var1, UserInfo var2) {
        this.f_3392983.userInfo = var2;
        if (ErrorCode.failed(var1)) {
            String var3 = ErrorCode.getString(var1);
            this.f_3392983.error(String.format("UserInfoDoneCallback got failure: %s", var3));
        }
    }

    @Override
    public void getStreamInfoCallback(ErrorCode var1, StreamInfo var2) {
        if (ErrorCode.succeeded(var1)) {
            this.f_3392983.streamInfo = var2;

            try {
                if (this.f_3392983.listener != null) {
                    this.f_3392983.listener.getStreamInfoCallback(var2);
                }
            } catch (Exception var4) {
                this.f_3392983.error(var4.toString());
            }
        } else {
            String var3 = ErrorCode.getString(var1);
            this.f_3392983.warn(String.format("StreamInfoDoneCallback got failure: %s", var3));
        }
    }

    @Override
    public void getArchivingStateCallback(ErrorCode var1, ArchivingState var2) {
        this.f_3392983.archivingState = var2;
        if (ErrorCode.failed(var1)) {
        }
    }

    @Override
    public void runCommercialCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.f_3392983.warn(String.format("RunCommercialCallback got failure: %s", var2));
        }
    }

    @Override
    public void setStreamInfoCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.f_3392983.warn(String.format("SetStreamInfoCallback got failure: %s", var2));
        }
    }

    @Override
    public void getGameNameListCallback(ErrorCode var1, GameInfoList var2) {
        if (ErrorCode.failed(var1)) {
            String var3 = ErrorCode.getString(var1);
            this.f_3392983.error(String.format("GameNameListCallback got failure: %s", var3));
        }

        try {
            if (this.f_3392983.listener != null) {
                this.f_3392983.listener.getGameNameListCallback(var1, var2 == null ? new GameInfo[0] : var2.list);
            }
        } catch (Exception var4) {
            this.f_3392983.error(var4.toString());
        }
    }

    @Override
    public void bufferUnlockCallback(long var1) {
        FrameBuffer var3 = FrameBuffer.lookupBuffer(var1);
        this.f_3392983.freeBuffers.add(var3);
    }

    @Override
    public void startCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            try {
                if (this.f_3392983.listener != null) {
                    this.f_3392983.listener.broadcastStartCallback();
                }
            } catch (Exception var4) {
                this.f_3392983.error(var4.toString());
            }

            this.f_3392983.setStatus(BroadcastController__State.BROADCASTING);
        } else {
            this.f_3392983.videoParams = null;
            this.f_3392983.audioParams = null;
            this.f_3392983.setStatus(BroadcastController__State.READY_TO_BROADCAST);

            try {
                if (this.f_3392983.listener != null) {
                    this.f_3392983.listener.broadcastStartFailed(var1);
                }
            } catch (Exception var3) {
                this.f_3392983.error(var3.toString());
            }

            String var2 = ErrorCode.getString(var1);
            this.f_3392983.error(String.format("startCallback got failure: %s", var2));
        }
    }

    @Override
    public void stopCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.f_3392983.videoParams = null;
            this.f_3392983.audioParams = null;
            this.f_3392983.m_5595691();

            try {
                if (this.f_3392983.listener != null) {
                    this.f_3392983.listener.broadcastStopCallback();
                }
            } catch (Exception var3) {
                this.f_3392983.error(var3.toString());
            }

            if (this.f_3392983.loggedIn) {
                this.f_3392983.setStatus(BroadcastController__State.READY_TO_BROADCAST);
            } else {
                this.f_3392983.setStatus(BroadcastController__State.INITIALIZED);
            }
        } else {
            this.f_3392983.setStatus(BroadcastController__State.READY_TO_BROADCAST);
            String var2 = ErrorCode.getString(var1);
            this.f_3392983.error(String.format("stopCallback got failure: %s", var2));
        }
    }

    @Override
    public void sendActionMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.f_3392983.error(String.format("sendActionMetaDataCallback got failure: %s", var2));
        }
    }

    @Override
    public void sendStartSpanMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.f_3392983.error(String.format("sendStartSpanMetaDataCallback got failure: %s", var2));
        }
    }

    @Override
    public void sendEndSpanMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.f_3392983.error(String.format("sendEndSpanMetaDataCallback got failure: %s", var2));
        }
    }
}

