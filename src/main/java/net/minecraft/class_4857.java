package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1921;
import net.minecraft.client.twitch.StreamController;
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
class class_4857 implements IStreamCallbacks {
    class_4857(StreamController var1) {
        this.field_11348 = var1;
    }

    @Override
    public void requestAuthTokenCallback(ErrorCode var1, AuthToken var2) {
        if (ErrorCode.succeeded(var1)) {
            this.field_11348.authToken = var2;
            this.field_11348.method_7161(class_1921.AUTHENTICATED);
        } else {
            this.field_11348.authToken.data = "";
            this.field_11348.method_7161(class_1921.INITIALIZED);
            String var3 = ErrorCode.getString(var1);
            this.field_11348.sendErrorMessage(String.format("RequestAuthTokenDoneCallback got failure: %s", var3));
        }

        try {
            if (this.field_11348.field_8238 != null) {
                this.field_11348.field_8238.method_7192(var1, var2);
            }
        } catch (Exception var4) {
            this.field_11348.sendErrorMessage(var4.toString());
        }
    }

    @Override
    public void loginCallback(ErrorCode var1, ChannelInfo var2) {
        if (ErrorCode.succeeded(var1)) {
            this.field_11348.channelInfo = var2;
            this.field_11348.method_7161(class_1921.LOGGED_IN);
            this.field_11348.loginSuccessful = true;
        } else {
            this.field_11348.method_7161(class_1921.INITIALIZED);
            this.field_11348.loginSuccessful = false;
            String var3 = ErrorCode.getString(var1);
            this.field_11348.sendErrorMessage(String.format("LoginCallback got failure: %s", var3));
        }

        try {
            if (this.field_11348.field_8238 != null) {
                this.field_11348.field_8238.method_7191(var1);
            }
        } catch (Exception var4) {
            this.field_11348.sendErrorMessage(var4.toString());
        }
    }

    @Override
    public void getIngestServersCallback(ErrorCode var1, IngestList var2) {
        if (ErrorCode.succeeded(var1)) {
            this.field_11348.ingestList = var2;
            this.field_11348.ingestServer = this.field_11348.ingestList.getDefaultServer();
            this.field_11348.method_7161(class_1921.RECEIVED_INGEST_SERVERS);

            try {
                if (this.field_11348.field_8238 != null) {
                    this.field_11348.field_8238.method_7194(var2);
                }
            } catch (Exception var4) {
                this.field_11348.sendErrorMessage(var4.toString());
            }
        } else {
            String var3 = ErrorCode.getString(var1);
            this.field_11348.sendErrorMessage(String.format("IngestListCallback got failure: %s", var3));
            this.field_11348.method_7161(class_1921.LOGGING_IN);
        }
    }

    @Override
    public void getUserInfoCallback(ErrorCode var1, UserInfo var2) {
        this.field_11348.userInfo = var2;
        if (ErrorCode.failed(var1)) {
            String var3 = ErrorCode.getString(var1);
            this.field_11348.sendErrorMessage(String.format("UserInfoDoneCallback got failure: %s", var3));
        }
    }

    @Override
    public void getStreamInfoCallback(ErrorCode var1, StreamInfo var2) {
        if (ErrorCode.succeeded(var1)) {
            this.field_11348.streamInfo = var2;

            try {
                if (this.field_11348.field_8238 != null) {
                    this.field_11348.field_8238.method_7195(var2);
                }
            } catch (Exception var4) {
                this.field_11348.sendErrorMessage(var4.toString());
            }
        } else {
            String var3 = ErrorCode.getString(var1);
            this.field_11348.sendWarnMessage(String.format("StreamInfoDoneCallback got failure: %s", var3));
        }
    }

    @Override
    public void getArchivingStateCallback(ErrorCode var1, ArchivingState var2) {
        this.field_11348.archivingState = var2;
        if (ErrorCode.failed(var1)) {
        }
    }

    @Override
    public void runCommercialCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.field_11348.sendWarnMessage(String.format("RunCommercialCallback got failure: %s", var2));
        }
    }

    @Override
    public void setStreamInfoCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.field_11348.sendWarnMessage(String.format("SetStreamInfoCallback got failure: %s", var2));
        }
    }

    @Override
    public void getGameNameListCallback(ErrorCode var1, GameInfoList var2) {
        if (ErrorCode.failed(var1)) {
            String var3 = ErrorCode.getString(var1);
            this.field_11348.sendErrorMessage(String.format("GameNameListCallback got failure: %s", var3));
        }

        try {
            if (this.field_11348.field_8238 != null) {
                this.field_11348.field_8238.method_7193(var1, var2 == null ? new GameInfo[0] : var2.list);
            }
        } catch (Exception var4) {
            this.field_11348.sendErrorMessage(var4.toString());
        }
    }

    @Override
    public void bufferUnlockCallback(long var1) {
        FrameBuffer var3 = FrameBuffer.lookupBuffer(var1);
        this.field_11348.field_8246.add(var3);
    }

    @Override
    public void startCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            try {
                if (this.field_11348.field_8238 != null) {
                    this.field_11348.field_8238.method_7196();
                }
            } catch (Exception var4) {
                this.field_11348.sendErrorMessage(var4.toString());
            }

            this.field_11348.method_7161(class_1921.BROADCASTING);
        } else {
            this.field_11348.videoParams = null;
            this.field_11348.audioParams = null;
            this.field_11348.method_7161(class_1921.READY_TO_BROADCAST);

            try {
                if (this.field_11348.field_8238 != null) {
                    this.field_11348.field_8238.method_7199(var1);
                }
            } catch (Exception var3) {
                this.field_11348.sendErrorMessage(var3.toString());
            }

            String var2 = ErrorCode.getString(var1);
            this.field_11348.sendErrorMessage(String.format("startCallback got failure: %s", var2));
        }
    }

    @Override
    public void stopCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.field_11348.videoParams = null;
            this.field_11348.audioParams = null;
            this.field_11348.method_7156();

            try {
                if (this.field_11348.field_8238 != null) {
                    this.field_11348.field_8238.method_7198();
                }
            } catch (Exception var3) {
                this.field_11348.sendErrorMessage(var3.toString());
            }

            if (this.field_11348.loginSuccessful) {
                this.field_11348.method_7161(class_1921.READY_TO_BROADCAST);
            } else {
                this.field_11348.method_7161(class_1921.INITIALIZED);
            }
        } else {
            this.field_11348.method_7161(class_1921.READY_TO_BROADCAST);
            String var2 = ErrorCode.getString(var1);
            this.field_11348.sendErrorMessage(String.format("stopCallback got failure: %s", var2));
        }
    }

    @Override
    public void sendActionMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.field_11348.sendErrorMessage(String.format("sendActionMetaDataCallback got failure: %s", var2));
        }
    }

    @Override
    public void sendStartSpanMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.field_11348.sendErrorMessage(String.format("sendStartSpanMetaDataCallback got failure: %s", var2));
        }
    }

    @Override
    public void sendEndSpanMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.field_11348.sendErrorMessage(String.format("sendEndSpanMetaDataCallback got failure: %s", var2));
        }
    }
}

