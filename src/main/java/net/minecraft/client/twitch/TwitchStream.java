package net.minecraft.client.twitch;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1929;
import net.minecraft.client.class_1930;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.ArchivingState;
import tv.twitch.broadcast.AudioParams;
import tv.twitch.broadcast.ChannelInfo;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.GameInfoList;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.IStreamCallbacks;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.PixelFormat;
import tv.twitch.broadcast.RTMPState;
import tv.twitch.broadcast.StartFlags;
import tv.twitch.broadcast.StatType;
import tv.twitch.broadcast.Stream;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.UserInfo;
import tv.twitch.broadcast.VideoParams;

@Environment(EnvType.CLIENT)
public class TwitchStream implements IStatCallbacks, IStreamCallbacks {
    protected final boolean field_8302 = true;
    protected class_1929 field_8303 = null;
    protected Stream stream = null;
    protected IngestList ingestList = null;
    protected class_1930 field_8306 = class_1930.UNINITALIZED;
    protected long maxTestTime = 8000L;
    protected long field_8308 = 1000L;
    protected long field_8309 = 0L;
    protected RTMPState rtmpState = RTMPState.Invalid;
    protected VideoParams videoArgs = null;
    protected AudioParams audioArgs = null;
    protected long startTestTime = 0L;
    protected List frameBuffer = null;
    protected boolean field_8315 = false;
    protected IStreamCallbacks field_8316 = null;
    protected IStatCallbacks field_8317 = null;
    protected IngestServer ingestServer = null;
    protected boolean isShutdown = false;
    protected boolean field_8320 = false;
    protected int availableServers = -1;
    protected int field_8322 = 0;
    protected long field_8323 = 0L;
    protected float field_8324 = 0.0F;
    protected float testCompletePercentage = 0.0F;
    protected boolean field_8326 = false;

    public void method_7224(class_1929 var1) {
        this.field_8303 = var1;
    }

    public IngestServer getIngestServer() {
        return this.ingestServer;
    }

    public boolean isNotBroadcasting() {
        return this.field_8306 == class_1930.FINISHED || this.field_8306 == class_1930.CANCELLED || this.field_8306 == class_1930.FAILED;
    }

    public float getTestCompletePercentage() {
        return this.testCompletePercentage;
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
        this.field_8326 = false;
        if (ErrorCode.succeeded(var1)) {
            this.method_7225(class_1930.CONNECTING_TO_SERVER);
            this.startTestTime = System.currentTimeMillis();
        } else {
            this.field_8315 = false;
            this.method_7225(class_1930.DONE_TESTING_SERVER);
        }
    }

    @Override
    public void stopCallback(ErrorCode var1) {
        this.field_8326 = false;
        this.method_7225(class_1930.DONE_TESTING_SERVER);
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

    @Override
    public void statCallback(StatType var1, long var2) {
        switch (var1) {
            case TTV_ST_RTMPSTATE:
                this.rtmpState = RTMPState.lookupValue((int)var2);
                break;
            case TTV_ST_RTMPDATASENT:
                this.field_8309 = var2;
        }
    }

    public TwitchStream(Stream var1, IngestList var2) {
        this.stream = var1;
        this.ingestList = var2;
    }

    @Override
    protected void finalize() {
        if (this.ingestServer != null) {
            this.method_7227(this.ingestServer);
        }

        this.method_7237();
        super.finalize();
    }

    public void init() {
        if (this.field_8306 == class_1930.UNINITALIZED) {
            this.availableServers = 0;
            this.isShutdown = false;
            this.field_8320 = false;
            this.field_8317 = this.stream.getStatCallbacks();
            this.stream.setStatCallbacks(this);
            this.field_8316 = this.stream.getStreamCallbacks();
            this.stream.setStreamCallbacks(this);
            this.videoArgs = new VideoParams();
            this.videoArgs.targetFps = 60;
            this.videoArgs.maxKbps = 3500;
            this.videoArgs.outputWidth = 1280;
            this.videoArgs.outputHeight = 720;
            this.videoArgs.pixelFormat = PixelFormat.TTV_PF_BGRA;
            this.videoArgs.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
            this.videoArgs.disableAdaptiveBitrate = true;
            this.videoArgs.verticalFlip = false;
            this.stream.getDefaultParams(this.videoArgs);
            this.audioArgs = new AudioParams();
            this.audioArgs.audioEnabled = false;
            this.frameBuffer = new ArrayList();
            byte var1 = 3;

            for (int var2 = 0; var2 < var1; var2++) {
                FrameBuffer var3 = this.stream.allocateFrameBuffer(this.videoArgs.outputWidth * this.videoArgs.outputHeight * 4);
                if (!var3.getIsValid()) {
                    this.method_7237();
                    this.method_7225(class_1930.FAILED);
                    return;
                }

                this.frameBuffer.add(var3);
                this.stream.randomizeFrameBuffer(var3);
            }

            this.method_7225(class_1930.STARTING);
            this.startTestTime = System.currentTimeMillis();
        }
    }

    public void method_7233() {
        if (!this.isNotBroadcasting() && this.field_8306 != class_1930.UNINITALIZED) {
            if (!this.field_8326) {
                if (this.isShutdown) {
                    this.method_7225(class_1930.CANCELLED);
                }

                switch (this.field_8306) {
                    case STARTING:
                    case DONE_TESTING_SERVER:
                        if (this.ingestServer != null) {
                            if (!this.field_8320 && this.field_8315) {
                                this.method_7227(this.ingestServer);
                            } else {
                                this.ingestServer.bitrateKbps = 0.0F;
                                this.startTestTime = 0L;
                                this.field_8326 = false;
                            }

                            this.ingestServer = null;
                        } else if (!this.field_8326 && this.getTestingTime() >= this.field_8308) {
                            this.startTestTime = 0L;
                            this.field_8320 = false;
                            this.field_8315 = true;
                            if (this.field_8306 != class_1930.STARTING) {
                                this.availableServers++;
                            }

                            if (this.availableServers < this.ingestList.getServers().length) {
                                this.ingestServer = this.ingestList.getServers()[this.availableServers];
                                this.method_7226(this.ingestServer);
                            } else {
                                this.method_7225(class_1930.FINISHED);
                            }
                        }
                        break;
                    case CONNECTING_TO_SERVER:
                    case TESTING_SERVER:
                        this.method_7229(this.ingestServer);
                }

                this.method_7236();
                if (this.field_8306 == class_1930.CANCELLED || this.field_8306 == class_1930.FINISHED) {
                    if (this.ingestServer != null) {
                        if (this.field_8306 == class_1930.CANCELLED) {
                            this.ingestServer.bitrateKbps = 0.0F;
                        }

                        this.method_7227(this.ingestServer);
                        this.ingestServer = null;
                    }

                    if (this.frameBuffer != null) {
                        this.method_7237();
                    }
                }
            }
        }
    }

    public void shutdown() {
        if (!this.isNotBroadcasting()) {
            this.isShutdown = true;
        }
    }

    protected boolean method_7226(IngestServer var1) {
        this.field_8315 = true;
        this.field_8309 = 0L;
        this.rtmpState = RTMPState.Idle;
        this.ingestServer = var1;
        this.method_7225(class_1930.CONNECTING_TO_SERVER);
        this.field_8326 = true;
        ErrorCode var2 = this.stream.start(this.videoArgs, this.audioArgs, var1, StartFlags.TTV_Start_BandwidthTest, true);
        if (ErrorCode.failed(var2)) {
            this.field_8315 = false;
            this.method_7225(class_1930.DONE_TESTING_SERVER);
            return false;
        } else {
            this.field_8323 = this.field_8309;
            var1.bitrateKbps = 0.0F;
            this.field_8322 = 0;
            return true;
        }
    }

    protected void method_7227(IngestServer var1) {
        this.field_8326 = true;
        this.stream.stop(true);
        this.stream.pollStats();
    }

    protected long getTestingTime() {
        return System.currentTimeMillis() - this.startTestTime;
    }

    protected void method_7236() {
        float var1 = (float)this.getTestingTime();
        switch (this.field_8306) {
            case STARTING:
            case CONNECTING_TO_SERVER:
            case UNINITALIZED:
            case FINISHED:
            case CANCELLED:
            case FAILED:
                this.testCompletePercentage = 0.0F;
                break;
            case DONE_TESTING_SERVER:
                this.testCompletePercentage = 1.0F;
                break;
            case TESTING_SERVER:
            default:
                this.testCompletePercentage = var1 / (float)this.maxTestTime;
        }

        switch (this.field_8306) {
            case FINISHED:
            case CANCELLED:
            case FAILED:
                this.field_8324 = 1.0F;
                break;
            default:
                this.field_8324 = (float)this.availableServers / this.ingestList.getServers().length;
                this.field_8324 = this.field_8324 + this.testCompletePercentage / this.ingestList.getServers().length;
        }
    }

    protected boolean method_7229(IngestServer var1) {
        if (this.field_8320 || this.getTestingTime() >= this.maxTestTime) {
            this.method_7225(class_1930.DONE_TESTING_SERVER);
            return true;
        }

        if (this.field_8326) {
            return true;
        }

        ErrorCode var2 = this.stream.submitVideoFrame((FrameBuffer)this.frameBuffer.get(this.field_8322));
        if (ErrorCode.failed(var2)) {
            this.field_8315 = false;
            this.method_7225(class_1930.DONE_TESTING_SERVER);
            return false;
        }

        this.field_8322 = (this.field_8322 + 1) % this.frameBuffer.size();
        this.stream.pollStats();
        if (this.rtmpState == RTMPState.SendVideo) {
            this.method_7225(class_1930.TESTING_SERVER);
            long var3 = this.getTestingTime();
            if (var3 > 0L && this.field_8309 > this.field_8323) {
                var1.bitrateKbps = (float)(this.field_8309 * 8L) / (float)this.getTestingTime();
                this.field_8323 = this.field_8309;
            }
        }

        return true;
    }

    protected void method_7237() {
        this.ingestServer = null;
        if (this.frameBuffer != null) {
            for (int var1 = 0; var1 < this.frameBuffer.size(); var1++) {
                ((FrameBuffer)this.frameBuffer.get(var1)).free();
            }

            this.frameBuffer = null;
        }

        if (this.stream.getStatCallbacks() == this) {
            this.stream.setStatCallbacks(this.field_8317);
            this.field_8317 = null;
        }

        if (this.stream.getStreamCallbacks() == this) {
            this.stream.setStreamCallbacks(this.field_8316);
            this.field_8316 = null;
        }
    }

    protected void method_7225(class_1930 var1) {
        if (var1 != this.field_8306) {
            this.field_8306 = var1;
            if (this.field_8303 != null) {
                this.field_8303.method_7239(this, var1);
            }
        }
    }

    public int getAvailableServers() {
        return this.availableServers;
    }
}

