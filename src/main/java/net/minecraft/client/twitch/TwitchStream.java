package net.minecraft.client.twitch;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4863;
import net.minecraft.class_4864;
import net.minecraft.client.class_1929;
import net.minecraft.client.class_1930;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.AudioParams;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.IStreamCallbacks;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.PixelFormat;
import tv.twitch.broadcast.RTMPState;
import tv.twitch.broadcast.StartFlags;
import tv.twitch.broadcast.Stream;
import tv.twitch.broadcast.VideoParams;

@Environment(EnvType.CLIENT)
public class TwitchStream {
    protected class_1929 field_8303 = null;
    protected Stream stream = null;
    protected IngestList ingestList = null;
    protected class_1930 field_8306 = class_1930.UNINITALIZED;
    protected long maxTestTime = 8000L;
    protected long field_8308 = 2000L;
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
    protected boolean field_11384 = false;
    protected boolean field_11385 = false;
    protected boolean field_11386 = false;
    protected IStreamCallbacks streamCallbacks = new class_4863(this);
    protected IStatCallbacks statCallbacks = new class_4864(this);

    public void method_7224(class_1929 var1) {
        this.field_8303 = var1;
    }

    public IngestServer getIngestServer() {
        return this.ingestServer;
    }

    public int getAvailableServers() {
        return this.availableServers;
    }

    public boolean isNotBroadcasting() {
        return this.field_8306 == class_1930.FINISHED || this.field_8306 == class_1930.CANCELLED || this.field_8306 == class_1930.FAILED;
    }

    public float getTestCompletePercentage() {
        return this.testCompletePercentage;
    }

    public TwitchStream(Stream var1, IngestList var2) {
        this.stream = var1;
        this.ingestList = var2;
    }

    public void init() {
        if (this.field_8306 == class_1930.UNINITALIZED) {
            this.availableServers = 0;
            this.isShutdown = false;
            this.field_8320 = false;
            this.field_11384 = false;
            this.field_11385 = false;
            this.field_11386 = false;
            this.field_8317 = this.stream.getStatCallbacks();
            this.stream.setStatCallbacks(this.statCallbacks);
            this.field_8316 = this.stream.getStreamCallbacks();
            this.stream.setStreamCallbacks(this.streamCallbacks);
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
            this.audioArgs.enableMicCapture = false;
            this.audioArgs.enablePlaybackCapture = false;
            this.audioArgs.enablePassthroughAudio = false;
            this.frameBuffer = Lists.newArrayList();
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
            if (!this.field_11385 && !this.field_11386) {
                switch (this.field_8306) {
                    case STARTING:
                    case DONE_TESTING_SERVER:
                        if (this.ingestServer != null) {
                            if (this.field_8320 || !this.field_8315) {
                                this.ingestServer.bitrateKbps = 0.0F;
                            }

                            this.method_7227(this.ingestServer);
                        } else {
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
                        break;
                    case CANCELLING:
                        this.method_7225(class_1930.CANCELLED);
                }

                this.method_7236();
                if (this.field_8306 == class_1930.CANCELLED || this.field_8306 == class_1930.FINISHED) {
                    this.method_7237();
                }
            }
        }
    }

    public void shutdown() {
        if (!this.isNotBroadcasting() && !this.isShutdown) {
            this.isShutdown = true;
            if (this.ingestServer != null) {
                this.ingestServer.bitrateKbps = 0.0F;
            }
        }
    }

    protected boolean method_7226(IngestServer var1) {
        this.field_8315 = true;
        this.field_8309 = 0L;
        this.rtmpState = RTMPState.Idle;
        this.ingestServer = var1;
        this.field_11385 = true;
        this.method_7225(class_1930.CONNECTING_TO_SERVER);
        ErrorCode var2 = this.stream.start(this.videoArgs, this.audioArgs, var1, StartFlags.TTV_Start_BandwidthTest, true);
        if (ErrorCode.failed(var2)) {
            this.field_11385 = false;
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
        if (this.field_11385) {
            this.field_8320 = true;
        } else if (this.field_11384) {
            this.field_11386 = true;
            ErrorCode var2 = this.stream.stop(true);
            if (ErrorCode.failed(var2)) {
                this.streamCallbacks.stopCallback(ErrorCode.TTV_EC_SUCCESS);
                System.out.println("Stop failed: " + var2.toString());
            }

            this.stream.pollStats();
        } else {
            this.streamCallbacks.stopCallback(ErrorCode.TTV_EC_SUCCESS);
        }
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
            case CANCELLING:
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
        if (this.field_8320 || this.isShutdown || this.getTestingTime() >= this.maxTestTime) {
            this.method_7225(class_1930.DONE_TESTING_SERVER);
            return true;
        }

        if (!this.field_11385 && !this.field_11386) {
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
        } else {
            return true;
        }
    }

    protected void method_7237() {
        this.ingestServer = null;
        if (this.frameBuffer != null) {
            for (int var1 = 0; var1 < this.frameBuffer.size(); var1++) {
                ((FrameBuffer)this.frameBuffer.get(var1)).free();
            }

            this.frameBuffer = null;
        }

        if (this.stream.getStatCallbacks() == this.statCallbacks) {
            this.stream.setStatCallbacks(this.field_8317);
            this.field_8317 = null;
        }

        if (this.stream.getStreamCallbacks() == this.streamCallbacks) {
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
}

