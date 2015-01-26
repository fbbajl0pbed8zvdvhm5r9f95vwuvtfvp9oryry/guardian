package net.minecraft.client.twitch;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
public class IngestTester {
    protected IngestTester.Listener listener = null;
    protected Stream stream = null;
    protected IngestList servers = null;
    protected IngestTester.State state = IngestTester.State.UNINITALIZED;
    protected long f_43586910 = 8000L;
    protected long f_72212777 = 2000L;
    protected long f_48970418 = 0L;
    protected RTMPState rtmpState = RTMPState.Invalid;
    protected VideoParams videoParams = null;
    protected AudioParams audioParams = null;
    protected long f_66087443 = 0L;
    protected List<FrameBuffer> f_21130324 = null;
    protected boolean f_02296298 = false;
    protected IStreamCallbacks f_38010853 = null;
    protected IStatCallbacks f_89574917 = null;
    protected IngestServer currentServer = null;
    protected boolean f_70288299 = false;
    protected boolean f_09644218 = false;
    protected int currentServerIndex = -1;
    protected int f_99333119 = 0;
    protected long f_64916684 = 0L;
    protected float f_48506761 = 0.0F;
    protected float progress = 0.0F;
    protected boolean f_27568408 = false;
    protected boolean f_82056931 = false;
    protected boolean f_76624678 = false;
    protected IStreamCallbacks f_61048263 = new IStreamCallbacks() {
        @Override
        public void requestAuthTokenCallback(ErrorCode errorCode, AuthToken authToken) {
        }

        @Override
        public void loginCallback(ErrorCode errorCode, ChannelInfo channelInfo) {
        }

        @Override
        public void getIngestServersCallback(ErrorCode errorCode, IngestList ingestList) {
        }

        @Override
        public void getUserInfoCallback(ErrorCode errorCode, UserInfo userInfo) {
        }

        @Override
        public void getStreamInfoCallback(ErrorCode errorCode, StreamInfo streamInfo) {
        }

        @Override
        public void getArchivingStateCallback(ErrorCode errorCode, ArchivingState archivingState) {
        }

        @Override
        public void runCommercialCallback(ErrorCode errorCode) {
        }

        @Override
        public void setStreamInfoCallback(ErrorCode errorCode) {
        }

        @Override
        public void getGameNameListCallback(ErrorCode errorCode, GameInfoList gameInfoList) {
        }

        @Override
        public void bufferUnlockCallback(long l) {
        }

        @Override
        public void startCallback(ErrorCode errorCode) {
            IngestTester.this.f_82056931 = false;
            if (ErrorCode.succeeded(errorCode)) {
                IngestTester.this.f_27568408 = true;
                IngestTester.this.f_66087443 = System.currentTimeMillis();
                IngestTester.this.setState(IngestTester.State.CONNECTING_TO_SERVER);
            } else {
                IngestTester.this.f_02296298 = false;
                IngestTester.this.setState(IngestTester.State.DONE_TESTING_SERVER);
            }
        }

        @Override
        public void stopCallback(ErrorCode errorCode) {
            if (ErrorCode.failed(errorCode)) {
                System.out.println("IngestTester.stopCallback failed to stop - " + IngestTester.this.currentServer.serverName + ": " + errorCode.toString());
            }

            IngestTester.this.f_76624678 = false;
            IngestTester.this.f_27568408 = false;
            IngestTester.this.setState(IngestTester.State.DONE_TESTING_SERVER);
            IngestTester.this.currentServer = null;
            if (IngestTester.this.f_70288299) {
                IngestTester.this.setState(IngestTester.State.CANCELLING);
            }
        }

        @Override
        public void sendActionMetaDataCallback(ErrorCode errorCode) {
        }

        @Override
        public void sendStartSpanMetaDataCallback(ErrorCode errorCode) {
        }

        @Override
        public void sendEndSpanMetaDataCallback(ErrorCode errorCode) {
        }
    };
    protected IStatCallbacks statCallbacks = new IStatCallbacks() {
        @Override
        public void statCallback(StatType statType, long l) {
            switch (statType) {
                case TTV_ST_RTMPSTATE:
                    IngestTester.this.rtmpState = RTMPState.lookupValue((int)l);
                    break;
                case TTV_ST_RTMPDATASENT:
                    IngestTester.this.f_48970418 = l;
            }
        }
    };

    public void setListener(IngestTester.Listener listener) {
        this.listener = listener;
    }

    public IngestServer m_94088754() {
        return this.currentServer;
    }

    public int m_40490042() {
        return this.currentServerIndex;
    }

    public boolean m_18171794() {
        return this.state == IngestTester.State.FINISHED || this.state == IngestTester.State.CANCELLED || this.state == IngestTester.State.FAILED;
    }

    public float m_61103647() {
        return this.progress;
    }

    public IngestTester(Stream stream, IngestList ingestList) {
        this.stream = stream;
        this.servers = ingestList;
    }

    public void init() {
        if (this.state == IngestTester.State.UNINITALIZED) {
            this.currentServerIndex = 0;
            this.f_70288299 = false;
            this.f_09644218 = false;
            this.f_27568408 = false;
            this.f_82056931 = false;
            this.f_76624678 = false;
            this.f_89574917 = this.stream.getStatCallbacks();
            this.stream.setStatCallbacks(this.statCallbacks);
            this.f_38010853 = this.stream.getStreamCallbacks();
            this.stream.setStreamCallbacks(this.f_61048263);
            this.videoParams = new VideoParams();
            this.videoParams.targetFps = 60;
            this.videoParams.maxKbps = 3500;
            this.videoParams.outputWidth = 1280;
            this.videoParams.outputHeight = 720;
            this.videoParams.pixelFormat = PixelFormat.TTV_PF_BGRA;
            this.videoParams.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
            this.videoParams.disableAdaptiveBitrate = true;
            this.videoParams.verticalFlip = false;
            this.stream.getDefaultParams(this.videoParams);
            this.audioParams = new AudioParams();
            this.audioParams.audioEnabled = false;
            this.audioParams.enableMicCapture = false;
            this.audioParams.enablePlaybackCapture = false;
            this.audioParams.enablePassthroughAudio = false;
            this.f_21130324 = Lists.newArrayList();
            int i = 3;

            for (int j = 0; j < i; j++) {
                FrameBuffer frameBuffer = this.stream.allocateFrameBuffer(this.videoParams.outputWidth * this.videoParams.outputHeight * 4);
                if (!frameBuffer.getIsValid()) {
                    this.m_30689333();
                    this.setState(IngestTester.State.FAILED);
                    return;
                }

                this.f_21130324.add(frameBuffer);
                this.stream.randomizeFrameBuffer(frameBuffer);
            }

            this.setState(IngestTester.State.STARTING);
            this.f_66087443 = System.currentTimeMillis();
        }
    }

    public void update() {
        if (!this.m_18171794() && this.state != IngestTester.State.UNINITALIZED) {
            if (!this.f_82056931 && !this.f_76624678) {
                switch (this.state) {
                    case STARTING:
                    case DONE_TESTING_SERVER:
                        if (this.currentServer != null) {
                            if (this.f_09644218 || !this.f_02296298) {
                                this.currentServer.bitrateKbps = 0.0F;
                            }

                            this.stopTestingServer(this.currentServer);
                        } else {
                            this.f_66087443 = 0L;
                            this.f_09644218 = false;
                            this.f_02296298 = true;
                            if (this.state != IngestTester.State.STARTING) {
                                this.currentServerIndex++;
                            }

                            if (this.currentServerIndex < this.servers.getServers().length) {
                                this.currentServer = this.servers.getServers()[this.currentServerIndex];
                                this.startTestingServer(this.currentServer);
                            } else {
                                this.setState(IngestTester.State.FINISHED);
                            }
                        }
                        break;
                    case CONNECTING_TO_SERVER:
                    case TESTING_SERVER:
                        this.m_62019770(this.currentServer);
                        break;
                    case CANCELLING:
                        this.setState(IngestTester.State.CANCELLED);
                }

                this.m_87916743();
                if (this.state == IngestTester.State.CANCELLED || this.state == IngestTester.State.FINISHED) {
                    this.m_30689333();
                }
            }
        }
    }

    public void m_11771811() {
        if (!this.m_18171794() && !this.f_70288299) {
            this.f_70288299 = true;
            if (this.currentServer != null) {
                this.currentServer.bitrateKbps = 0.0F;
            }
        }
    }

    protected boolean startTestingServer(IngestServer ingestServer) {
        this.f_02296298 = true;
        this.f_48970418 = 0L;
        this.rtmpState = RTMPState.Idle;
        this.currentServer = ingestServer;
        this.f_82056931 = true;
        this.setState(IngestTester.State.CONNECTING_TO_SERVER);
        ErrorCode errorCode = this.stream.start(this.videoParams, this.audioParams, ingestServer, StartFlags.TTV_Start_BandwidthTest, true);
        if (ErrorCode.failed(errorCode)) {
            this.f_82056931 = false;
            this.f_02296298 = false;
            this.setState(IngestTester.State.DONE_TESTING_SERVER);
            return false;
        } else {
            this.f_64916684 = this.f_48970418;
            ingestServer.bitrateKbps = 0.0F;
            this.f_99333119 = 0;
            return true;
        }
    }

    protected void stopTestingServer(IngestServer ingestServer) {
        if (this.f_82056931) {
            this.f_09644218 = true;
        } else if (this.f_27568408) {
            this.f_76624678 = true;
            ErrorCode errorCode = this.stream.stop(true);
            if (ErrorCode.failed(errorCode)) {
                this.f_61048263.stopCallback(ErrorCode.TTV_EC_SUCCESS);
                System.out.println("Stop failed: " + errorCode.toString());
            }

            this.stream.pollStats();
        } else {
            this.f_61048263.stopCallback(ErrorCode.TTV_EC_SUCCESS);
        }
    }

    protected long m_57441460() {
        return System.currentTimeMillis() - this.f_66087443;
    }

    protected void m_87916743() {
        float f = (float)this.m_57441460();
        switch (this.state) {
            case STARTING:
            case CONNECTING_TO_SERVER:
            case UNINITALIZED:
            case FINISHED:
            case CANCELLED:
            case FAILED:
                this.progress = 0.0F;
                break;
            case DONE_TESTING_SERVER:
                this.progress = 1.0F;
                break;
            case TESTING_SERVER:
            case CANCELLING:
            default:
                this.progress = f / (float)this.f_43586910;
        }

        switch (this.state) {
            case FINISHED:
            case CANCELLED:
            case FAILED:
                this.f_48506761 = 1.0F;
                break;
            default:
                this.f_48506761 = (float)this.currentServerIndex / this.servers.getServers().length;
                this.f_48506761 = this.f_48506761 + this.progress / this.servers.getServers().length;
        }
    }

    protected boolean m_62019770(IngestServer ingestServer) {
        if (this.f_09644218 || this.f_70288299 || this.m_57441460() >= this.f_43586910) {
            this.setState(IngestTester.State.DONE_TESTING_SERVER);
            return true;
        }

        if (!this.f_82056931 && !this.f_76624678) {
            ErrorCode errorCode = this.stream.submitVideoFrame(this.f_21130324.get(this.f_99333119));
            if (ErrorCode.failed(errorCode)) {
                this.f_02296298 = false;
                this.setState(IngestTester.State.DONE_TESTING_SERVER);
                return false;
            }

            this.f_99333119 = (this.f_99333119 + 1) % this.f_21130324.size();
            this.stream.pollStats();
            if (this.rtmpState == RTMPState.SendVideo) {
                this.setState(IngestTester.State.TESTING_SERVER);
                long l = this.m_57441460();
                if (l > 0L && this.f_48970418 > this.f_64916684) {
                    ingestServer.bitrateKbps = (float)(this.f_48970418 * 8L) / (float)this.m_57441460();
                    this.f_64916684 = this.f_48970418;
                }
            }

            return true;
        } else {
            return true;
        }
    }

    protected void m_30689333() {
        this.currentServer = null;
        if (this.f_21130324 != null) {
            for (int i = 0; i < this.f_21130324.size(); i++) {
                this.f_21130324.get(i).free();
            }

            this.f_21130324 = null;
        }

        if (this.stream.getStatCallbacks() == this.statCallbacks) {
            this.stream.setStatCallbacks(this.f_89574917);
            this.f_89574917 = null;
        }

        if (this.stream.getStreamCallbacks() == this.f_61048263) {
            this.stream.setStreamCallbacks(this.f_38010853);
            this.f_38010853 = null;
        }
    }

    protected void setState(IngestTester.State state) {
        if (state != this.state) {
            this.state = state;
            if (this.listener != null) {
                this.listener.ingestStateChanged(this, state);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public interface Listener {
        void ingestStateChanged(IngestTester ingestTester, IngestTester.State state);
    }

    @Environment(EnvType.CLIENT)
    public enum State {
        UNINITALIZED,
        STARTING,
        CONNECTING_TO_SERVER,
        TESTING_SERVER,
        DONE_TESTING_SERVER,
        FINISHED,
        CANCELLING,
        CANCELLED,
        FAILED;
    }
}

