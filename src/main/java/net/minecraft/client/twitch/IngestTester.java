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
public class IngestTester implements IStatCallbacks, IStreamCallbacks {
    protected final boolean f_6940329 = true;
    protected IngestTester__Listener listener = null;
    protected Stream stream = null;
    protected IngestList servers = null;
    protected IngestTester__State state = IngestTester__State.UNINITALIZED;
    protected long f_1253051 = 8000L;
    protected long f_8059168 = 1000L;
    protected long f_3206753 = 0L;
    protected RTMPState rtmpState = RTMPState.Invalid;
    protected VideoParams videoParams = null;
    protected AudioParams audioParams = null;
    protected long f_8968290 = 0L;
    protected List f_3182503 = null;
    protected boolean f_7881613 = false;
    protected IStreamCallbacks f_8136025 = null;
    protected IStatCallbacks f_7527648 = null;
    protected IngestServer currentServer = null;
    protected boolean f_0838846 = false;
    protected boolean f_2355741 = false;
    protected int currentServerIndex = -1;
    protected int f_9883386 = 0;
    protected long f_5132760 = 0L;
    protected float f_6099674 = 0.0F;
    protected float progress = 0.0F;
    protected boolean f_8624031 = false;

    public void setListener(IngestTester__Listener var1) {
        this.listener = var1;
    }

    public IngestServer m_4296079() {
        return this.currentServer;
    }

    public boolean m_3456887() {
        return this.state == IngestTester__State.FINISHED || this.state == IngestTester__State.CANCELLED || this.state == IngestTester__State.FAILED;
    }

    public float m_7651052() {
        return this.progress;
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
        this.f_8624031 = false;
        if (ErrorCode.succeeded(var1)) {
            this.setState(IngestTester__State.CONNECTING_TO_SERVER);
            this.f_8968290 = System.currentTimeMillis();
        } else {
            this.f_7881613 = false;
            this.setState(IngestTester__State.DONE_TESTING_SERVER);
        }
    }

    @Override
    public void stopCallback(ErrorCode var1) {
        this.f_8624031 = false;
        this.setState(IngestTester__State.DONE_TESTING_SERVER);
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
                this.f_3206753 = var2;
        }
    }

    public IngestTester(Stream var1, IngestList var2) {
        this.stream = var1;
        this.servers = var2;
    }

    @Override
    protected void finalize() {
        if (this.currentServer != null) {
            this.stopTestingServer(this.currentServer);
        }

        this.m_8673432();
        super.finalize();
    }

    public void init() {
        if (this.state == IngestTester__State.UNINITALIZED) {
            this.currentServerIndex = 0;
            this.f_0838846 = false;
            this.f_2355741 = false;
            this.f_7527648 = this.stream.getStatCallbacks();
            this.stream.setStatCallbacks(this);
            this.f_8136025 = this.stream.getStreamCallbacks();
            this.stream.setStreamCallbacks(this);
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
            this.f_3182503 = Lists.newArrayList();
            byte var1 = 3;

            for (int var2 = 0; var2 < var1; var2++) {
                FrameBuffer var3 = this.stream.allocateFrameBuffer(this.videoParams.outputWidth * this.videoParams.outputHeight * 4);
                if (!var3.getIsValid()) {
                    this.m_8673432();
                    this.setState(IngestTester__State.FAILED);
                    return;
                }

                this.f_3182503.add(var3);
                this.stream.randomizeFrameBuffer(var3);
            }

            this.setState(IngestTester__State.STARTING);
            this.f_8968290 = System.currentTimeMillis();
        }
    }

    public void update() {
        if (!this.m_3456887() && this.state != IngestTester__State.UNINITALIZED) {
            if (!this.f_8624031) {
                if (this.f_0838846) {
                    this.setState(IngestTester__State.CANCELLED);
                }

                switch (this.state) {
                    case STARTING:
                    case DONE_TESTING_SERVER:
                        if (this.currentServer != null) {
                            if (!this.f_2355741 && this.f_7881613) {
                                this.stopTestingServer(this.currentServer);
                            } else {
                                this.currentServer.bitrateKbps = 0.0F;
                                this.f_8968290 = 0L;
                                this.f_8624031 = false;
                            }

                            this.currentServer = null;
                        } else if (!this.f_8624031 && this.m_7654688() >= this.f_8059168) {
                            this.f_8968290 = 0L;
                            this.f_2355741 = false;
                            this.f_7881613 = true;
                            if (this.state != IngestTester__State.STARTING) {
                                this.currentServerIndex++;
                            }

                            if (this.currentServerIndex < this.servers.getServers().length) {
                                this.currentServer = this.servers.getServers()[this.currentServerIndex];
                                this.startTestingServer(this.currentServer);
                            } else {
                                this.setState(IngestTester__State.FINISHED);
                            }
                        }
                        break;
                    case CONNECTING_TO_SERVER:
                    case TESTING_SERVER:
                        this.m_1557837(this.currentServer);
                }

                this.m_7789247();
                if (this.state == IngestTester__State.CANCELLED || this.state == IngestTester__State.FINISHED) {
                    if (this.currentServer != null) {
                        if (this.state == IngestTester__State.CANCELLED) {
                            this.currentServer.bitrateKbps = 0.0F;
                        }

                        this.stopTestingServer(this.currentServer);
                        this.currentServer = null;
                    }

                    if (this.f_3182503 != null) {
                        this.m_8673432();
                    }
                }
            }
        }
    }

    public void m_3952819() {
        if (!this.m_3456887()) {
            this.f_0838846 = true;
        }
    }

    protected boolean startTestingServer(IngestServer var1) {
        this.f_7881613 = true;
        this.f_3206753 = 0L;
        this.rtmpState = RTMPState.Idle;
        this.currentServer = var1;
        this.setState(IngestTester__State.CONNECTING_TO_SERVER);
        this.f_8624031 = true;
        ErrorCode var2 = this.stream.start(this.videoParams, this.audioParams, var1, StartFlags.TTV_Start_BandwidthTest, true);
        if (ErrorCode.failed(var2)) {
            this.f_7881613 = false;
            this.setState(IngestTester__State.DONE_TESTING_SERVER);
            return false;
        } else {
            this.f_5132760 = this.f_3206753;
            var1.bitrateKbps = 0.0F;
            this.f_9883386 = 0;
            return true;
        }
    }

    protected void stopTestingServer(IngestServer var1) {
        this.f_8624031 = true;
        this.stream.stop(true);
        this.stream.pollStats();
    }

    protected long m_7654688() {
        return System.currentTimeMillis() - this.f_8968290;
    }

    protected void m_7789247() {
        float var1 = (float)this.m_7654688();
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
            default:
                this.progress = var1 / (float)this.f_1253051;
        }

        switch (this.state) {
            case FINISHED:
            case CANCELLED:
            case FAILED:
                this.f_6099674 = 1.0F;
                break;
            default:
                this.f_6099674 = (float)this.currentServerIndex / this.servers.getServers().length;
                this.f_6099674 = this.f_6099674 + this.progress / this.servers.getServers().length;
        }
    }

    protected boolean m_1557837(IngestServer var1) {
        if (this.f_2355741 || this.m_7654688() >= this.f_1253051) {
            this.setState(IngestTester__State.DONE_TESTING_SERVER);
            return true;
        }

        if (this.f_8624031) {
            return true;
        }

        ErrorCode var2 = this.stream.submitVideoFrame((FrameBuffer)this.f_3182503.get(this.f_9883386));
        if (ErrorCode.failed(var2)) {
            this.f_7881613 = false;
            this.setState(IngestTester__State.DONE_TESTING_SERVER);
            return false;
        }

        this.f_9883386 = (this.f_9883386 + 1) % this.f_3182503.size();
        this.stream.pollStats();
        if (this.rtmpState == RTMPState.SendVideo) {
            this.setState(IngestTester__State.TESTING_SERVER);
            long var3 = this.m_7654688();
            if (var3 > 0L && this.f_3206753 > this.f_5132760) {
                var1.bitrateKbps = (float)(this.f_3206753 * 8L) / (float)this.m_7654688();
                this.f_5132760 = this.f_3206753;
            }
        }

        return true;
    }

    protected void m_8673432() {
        this.currentServer = null;
        if (this.f_3182503 != null) {
            for (int var1 = 0; var1 < this.f_3182503.size(); var1++) {
                ((FrameBuffer)this.f_3182503.get(var1)).free();
            }

            this.f_3182503 = null;
        }

        if (this.stream.getStatCallbacks() == this) {
            this.stream.setStatCallbacks(this.f_7527648);
            this.f_7527648 = null;
        }

        if (this.stream.getStreamCallbacks() == this) {
            this.stream.setStreamCallbacks(this.f_8136025);
            this.f_8136025 = null;
        }
    }

    protected void setState(IngestTester__State var1) {
        if (var1 != this.state) {
            this.state = var1;
            if (this.listener != null) {
                this.listener.m_6945775(this, var1);
            }
        }
    }

    public int m_5896257() {
        return this.currentServerIndex;
    }
}

