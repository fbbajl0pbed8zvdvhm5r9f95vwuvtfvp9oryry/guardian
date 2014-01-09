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
    protected final boolean f_09886733 = true;
    protected IngestTester__Listener listener = null;
    protected Stream stream = null;
    protected IngestList servers = null;
    protected IngestTester__State state = IngestTester__State.UNINITALIZED;
    protected long f_43586910 = 8000L;
    protected long f_72212777 = 1000L;
    protected long f_48970418 = 0L;
    protected RTMPState rtmpState = RTMPState.Invalid;
    protected VideoParams videoParams = null;
    protected AudioParams audioParams = null;
    protected long f_66087443 = 0L;
    protected List f_21130324 = null;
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
    protected boolean f_76624678 = false;

    public void setListener(IngestTester__Listener var1) {
        this.listener = var1;
    }

    public IngestServer m_94088754() {
        return this.currentServer;
    }

    public boolean m_18171794() {
        return this.state == IngestTester__State.FINISHED || this.state == IngestTester__State.CANCELLED || this.state == IngestTester__State.FAILED;
    }

    public float m_61103647() {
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
        this.f_76624678 = false;
        if (ErrorCode.succeeded(var1)) {
            this.setState(IngestTester__State.CONNECTING_TO_SERVER);
            this.f_66087443 = System.currentTimeMillis();
        } else {
            this.f_02296298 = false;
            this.setState(IngestTester__State.DONE_TESTING_SERVER);
        }
    }

    @Override
    public void stopCallback(ErrorCode var1) {
        this.f_76624678 = false;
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
                this.f_48970418 = var2;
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

        this.m_30689333();
        super.finalize();
    }

    public void init() {
        if (this.state == IngestTester__State.UNINITALIZED) {
            this.currentServerIndex = 0;
            this.f_70288299 = false;
            this.f_09644218 = false;
            this.f_89574917 = this.stream.getStatCallbacks();
            this.stream.setStatCallbacks(this);
            this.f_38010853 = this.stream.getStreamCallbacks();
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
            this.f_21130324 = Lists.newArrayList();
            byte var1 = 3;

            for (int var2 = 0; var2 < var1; var2++) {
                FrameBuffer var3 = this.stream.allocateFrameBuffer(this.videoParams.outputWidth * this.videoParams.outputHeight * 4);
                if (!var3.getIsValid()) {
                    this.m_30689333();
                    this.setState(IngestTester__State.FAILED);
                    return;
                }

                this.f_21130324.add(var3);
                this.stream.randomizeFrameBuffer(var3);
            }

            this.setState(IngestTester__State.STARTING);
            this.f_66087443 = System.currentTimeMillis();
        }
    }

    public void update() {
        if (!this.m_18171794() && this.state != IngestTester__State.UNINITALIZED) {
            if (!this.f_76624678) {
                if (this.f_70288299) {
                    this.setState(IngestTester__State.CANCELLED);
                }

                switch (this.state) {
                    case STARTING:
                    case DONE_TESTING_SERVER:
                        if (this.currentServer != null) {
                            if (!this.f_09644218 && this.f_02296298) {
                                this.stopTestingServer(this.currentServer);
                            } else {
                                this.currentServer.bitrateKbps = 0.0F;
                                this.f_66087443 = 0L;
                                this.f_76624678 = false;
                            }

                            this.currentServer = null;
                        } else if (!this.f_76624678 && this.m_57441460() >= this.f_72212777) {
                            this.f_66087443 = 0L;
                            this.f_09644218 = false;
                            this.f_02296298 = true;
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
                        this.m_62019770(this.currentServer);
                }

                this.m_87916743();
                if (this.state == IngestTester__State.CANCELLED || this.state == IngestTester__State.FINISHED) {
                    if (this.currentServer != null) {
                        if (this.state == IngestTester__State.CANCELLED) {
                            this.currentServer.bitrateKbps = 0.0F;
                        }

                        this.stopTestingServer(this.currentServer);
                        this.currentServer = null;
                    }

                    if (this.f_21130324 != null) {
                        this.m_30689333();
                    }
                }
            }
        }
    }

    public void m_11771811() {
        if (!this.m_18171794()) {
            this.f_70288299 = true;
        }
    }

    protected boolean startTestingServer(IngestServer var1) {
        this.f_02296298 = true;
        this.f_48970418 = 0L;
        this.rtmpState = RTMPState.Idle;
        this.currentServer = var1;
        this.setState(IngestTester__State.CONNECTING_TO_SERVER);
        this.f_76624678 = true;
        ErrorCode var2 = this.stream.start(this.videoParams, this.audioParams, var1, StartFlags.TTV_Start_BandwidthTest, true);
        if (ErrorCode.failed(var2)) {
            this.f_02296298 = false;
            this.setState(IngestTester__State.DONE_TESTING_SERVER);
            return false;
        } else {
            this.f_64916684 = this.f_48970418;
            var1.bitrateKbps = 0.0F;
            this.f_99333119 = 0;
            return true;
        }
    }

    protected void stopTestingServer(IngestServer var1) {
        this.f_76624678 = true;
        this.stream.stop(true);
        this.stream.pollStats();
    }

    protected long m_57441460() {
        return System.currentTimeMillis() - this.f_66087443;
    }

    protected void m_87916743() {
        float var1 = (float)this.m_57441460();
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
                this.progress = var1 / (float)this.f_43586910;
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

    protected boolean m_62019770(IngestServer var1) {
        if (this.f_09644218 || this.m_57441460() >= this.f_43586910) {
            this.setState(IngestTester__State.DONE_TESTING_SERVER);
            return true;
        }

        if (this.f_76624678) {
            return true;
        }

        ErrorCode var2 = this.stream.submitVideoFrame((FrameBuffer)this.f_21130324.get(this.f_99333119));
        if (ErrorCode.failed(var2)) {
            this.f_02296298 = false;
            this.setState(IngestTester__State.DONE_TESTING_SERVER);
            return false;
        }

        this.f_99333119 = (this.f_99333119 + 1) % this.f_21130324.size();
        this.stream.pollStats();
        if (this.rtmpState == RTMPState.SendVideo) {
            this.setState(IngestTester__State.TESTING_SERVER);
            long var3 = this.m_57441460();
            if (var3 > 0L && this.f_48970418 > this.f_64916684) {
                var1.bitrateKbps = (float)(this.f_48970418 * 8L) / (float)this.m_57441460();
                this.f_64916684 = this.f_48970418;
            }
        }

        return true;
    }

    protected void m_30689333() {
        this.currentServer = null;
        if (this.f_21130324 != null) {
            for (int var1 = 0; var1 < this.f_21130324.size(); var1++) {
                ((FrameBuffer)this.f_21130324.get(var1)).free();
            }

            this.f_21130324 = null;
        }

        if (this.stream.getStatCallbacks() == this) {
            this.stream.setStatCallbacks(this.f_89574917);
            this.f_89574917 = null;
        }

        if (this.stream.getStreamCallbacks() == this) {
            this.stream.setStreamCallbacks(this.f_38010853);
            this.f_38010853 = null;
        }
    }

    protected void setState(IngestTester__State var1) {
        if (var1 != this.state) {
            this.state = var1;
            if (this.listener != null) {
                this.listener.m_19553048(this, var1);
            }
        }
    }

    public int m_40490042() {
        return this.currentServerIndex;
    }
}

