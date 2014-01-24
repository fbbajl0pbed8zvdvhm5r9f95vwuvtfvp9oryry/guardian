package net.minecraft.client.twitch;

import com.google.common.collect.Lists;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.ThreadSafeBuffer;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import tv.twitch.AuthToken;
import tv.twitch.Core;
import tv.twitch.ErrorCode;
import tv.twitch.MessageLevel;
import tv.twitch.StandardCoreAPI;
import tv.twitch.VideoEncoder;
import tv.twitch.broadcast.ArchivingState;
import tv.twitch.broadcast.AudioDeviceType;
import tv.twitch.broadcast.AudioParams;
import tv.twitch.broadcast.ChannelInfo;
import tv.twitch.broadcast.DesktopStreamAPI;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.GameInfoList;
import tv.twitch.broadcast.IStatCallbacks;
import tv.twitch.broadcast.IStreamCallbacks;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.PixelFormat;
import tv.twitch.broadcast.StartFlags;
import tv.twitch.broadcast.StatType;
import tv.twitch.broadcast.Stream;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.StreamInfoForSetting;
import tv.twitch.broadcast.UserInfo;
import tv.twitch.broadcast.VideoParams;

@Environment(EnvType.CLIENT)
public class BroadcastController implements IStatCallbacks, IStreamCallbacks {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final int f_69207050 = 30;
    protected final int f_08008719 = 3;
    private static final ThreadSafeBuffer ERRORS = new ThreadSafeBuffer(String.class, 50);
    private String f_84390501 = null;
    protected BroadcastController__Listener listener = null;
    protected String f_24665713 = "";
    protected String f_70390053 = "";
    protected String f_80839554 = "";
    protected boolean f_27457718 = true;
    protected Core core = null;
    protected Stream stream = null;
    protected List captureBuffers = Lists.newArrayList();
    protected List freeBuffers = Lists.newArrayList();
    protected boolean authenticated = false;
    protected boolean loggedIn = false;
    protected boolean f_54882679 = false;
    protected BroadcastController__State status = BroadcastController__State.UNINITIALIZED;
    protected String username = null;
    protected VideoParams videoParams = null;
    protected AudioParams audioParams = null;
    protected IngestList servers = new IngestList(new IngestServer[0]);
    protected IngestServer defaultServer = null;
    protected AuthToken token = new AuthToken();
    protected ChannelInfo channelInfo = new ChannelInfo();
    protected UserInfo userInfo = new UserInfo();
    protected StreamInfo streamInfo = new StreamInfo();
    protected ArchivingState archivingState = new ArchivingState();
    protected long f_76356195 = 0L;
    protected IngestTester ingestTester = null;
    private ErrorCode initializationError;

    @Override
    public void requestAuthTokenCallback(ErrorCode var1, AuthToken var2) {
        if (ErrorCode.succeeded(var1)) {
            this.token = var2;
            this.setStatus(BroadcastController__State.AUTHENTICATED);
        } else {
            this.token.data = "";
            this.setStatus(BroadcastController__State.INITIALIZED);
            String var3 = ErrorCode.getString(var1);
            this.error(String.format("RequestAuthTokenDoneCallback got failure: %s", var3));
        }

        try {
            if (this.listener != null) {
                this.listener.requestAuthTokenCallback(var1, var2);
            }
        } catch (Exception var4) {
            this.error(var4.toString());
        }
    }

    @Override
    public void loginCallback(ErrorCode var1, ChannelInfo var2) {
        if (ErrorCode.succeeded(var1)) {
            this.channelInfo = var2;
            this.setStatus(BroadcastController__State.LOGGED_IN);
            this.loggedIn = true;
        } else {
            this.setStatus(BroadcastController__State.INITIALIZED);
            this.loggedIn = false;
            String var3 = ErrorCode.getString(var1);
            this.error(String.format("LoginCallback got failure: %s", var3));
        }

        try {
            if (this.listener != null) {
                this.listener.loginCallback(var1);
            }
        } catch (Exception var4) {
            this.error(var4.toString());
        }
    }

    @Override
    public void getIngestServersCallback(ErrorCode var1, IngestList var2) {
        if (ErrorCode.succeeded(var1)) {
            this.servers = var2;
            this.defaultServer = this.servers.getDefaultServer();
            this.setStatus(BroadcastController__State.RECEIVED_INGEST_SERVERS);

            try {
                if (this.listener != null) {
                    this.listener.getIngestServersCallback(var2);
                }
            } catch (Exception var4) {
                this.error(var4.toString());
            }
        } else {
            String var3 = ErrorCode.getString(var1);
            this.error(String.format("IngestListCallback got failure: %s", var3));
            this.setStatus(BroadcastController__State.LOGGING_IN);
        }
    }

    @Override
    public void getUserInfoCallback(ErrorCode var1, UserInfo var2) {
        this.userInfo = var2;
        if (ErrorCode.failed(var1)) {
            String var3 = ErrorCode.getString(var1);
            this.error(String.format("UserInfoDoneCallback got failure: %s", var3));
        }
    }

    @Override
    public void getStreamInfoCallback(ErrorCode var1, StreamInfo var2) {
        if (ErrorCode.succeeded(var1)) {
            this.streamInfo = var2;

            try {
                if (this.listener != null) {
                    this.listener.getStreamInfoCallback(var2);
                }
            } catch (Exception var4) {
                this.error(var4.toString());
            }
        } else {
            String var3 = ErrorCode.getString(var1);
            this.warn(String.format("StreamInfoDoneCallback got failure: %s", var3));
        }
    }

    @Override
    public void getArchivingStateCallback(ErrorCode var1, ArchivingState var2) {
        this.archivingState = var2;
        if (ErrorCode.failed(var1)) {
        }
    }

    @Override
    public void runCommercialCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.warn(String.format("RunCommercialCallback got failure: %s", var2));
        }
    }

    @Override
    public void setStreamInfoCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.warn(String.format("SetStreamInfoCallback got failure: %s", var2));
        }
    }

    @Override
    public void getGameNameListCallback(ErrorCode var1, GameInfoList var2) {
        if (ErrorCode.failed(var1)) {
            String var3 = ErrorCode.getString(var1);
            this.error(String.format("GameNameListCallback got failure: %s", var3));
        }

        try {
            if (this.listener != null) {
                this.listener.getGameNameListCallback(var1, var2 == null ? new GameInfo[0] : var2.list);
            }
        } catch (Exception var4) {
            this.error(var4.toString());
        }
    }

    @Override
    public void bufferUnlockCallback(long var1) {
        FrameBuffer var3 = FrameBuffer.lookupBuffer(var1);
        this.freeBuffers.add(var3);
    }

    @Override
    public void startCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            try {
                if (this.listener != null) {
                    this.listener.broadcastStartCallback();
                }
            } catch (Exception var3) {
                this.error(var3.toString());
            }

            this.setStatus(BroadcastController__State.BROADCASTING);
        } else {
            this.videoParams = null;
            this.audioParams = null;
            this.setStatus(BroadcastController__State.READY_TO_BROADCAST);
            String var2 = ErrorCode.getString(var1);
            this.listener.broadcastStartFailed(var1);
            this.error(String.format("startCallback got failure: %s", var2));
        }
    }

    @Override
    public void stopCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.videoParams = null;
            this.audioParams = null;
            this.m_47280855();

            try {
                if (this.listener != null) {
                    this.listener.broadcastStopCallback();
                }
            } catch (Exception var3) {
                this.error(var3.toString());
            }

            if (this.loggedIn) {
                this.setStatus(BroadcastController__State.READY_TO_BROADCAST);
            } else {
                this.setStatus(BroadcastController__State.INITIALIZED);
            }
        } else {
            this.setStatus(BroadcastController__State.READY_TO_BROADCAST);
            String var2 = ErrorCode.getString(var1);
            this.error(String.format("stopCallback got failure: %s", var2));
        }
    }

    @Override
    public void sendActionMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            this.warn("Failed sending action metadata: " + ErrorCode.getString(var1));
        }
    }

    @Override
    public void sendStartSpanMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            this.warn("Failed sending span metadata start: " + ErrorCode.getString(var1));
        }
    }

    @Override
    public void sendEndSpanMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            this.warn("Failed sending span metadata end: " + ErrorCode.getString(var1));
        }
    }

    @Override
    public void statCallback(StatType var1, long var2) {
    }

    public void setListener(BroadcastController__Listener var1) {
        this.listener = var1;
    }

    public boolean isAuthenticated() {
        return this.authenticated;
    }

    public void m_71163364(String var1) {
        this.f_24665713 = var1;
    }

    public StreamInfo getStreamInfo() {
        return this.streamInfo;
    }

    public ChannelInfo getChannelInfo() {
        return this.channelInfo;
    }

    public boolean isBroadcasting() {
        return this.status == BroadcastController__State.BROADCASTING || this.status == BroadcastController__State.PAUSED;
    }

    public boolean isReadyToBroadcast() {
        return this.status == BroadcastController__State.READY_TO_BROADCAST;
    }

    public boolean isIngestTesting() {
        return this.status == BroadcastController__State.INGEST_TESTING;
    }

    public boolean isPaused() {
        return this.status == BroadcastController__State.PAUSED;
    }

    public boolean isLoggedIn() {
        return this.loggedIn;
    }

    public IngestServer getDefaultServer() {
        return this.defaultServer;
    }

    public void setDefaultServer(IngestServer var1) {
        this.defaultServer = var1;
    }

    public IngestList getServers() {
        return this.servers;
    }

    public void setRecorderVolume(float var1) {
        this.stream.setVolume(AudioDeviceType.TTV_RECORDER_DEVICE, var1);
    }

    public void setPlaybackVolume(float var1) {
        this.stream.setVolume(AudioDeviceType.TTV_PLAYBACK_DEVICE, var1);
    }

    public IngestTester getIngestTester() {
        return this.ingestTester;
    }

    public long getStreamTime() {
        return this.stream.getStreamTime();
    }

    protected boolean m_72987458() {
        return true;
    }

    public BroadcastController() {
        this.core = new Core(new StandardCoreAPI());
        this.stream = new Stream(new DesktopStreamAPI());
    }

    protected PixelFormat getPixelFormat() {
        return PixelFormat.TTV_PF_RGBA;
    }

    public boolean m_92086586() {
        if (this.authenticated) {
            return false;
        } else {
            ErrorCode var1 = this.core.initialize(this.f_24665713, VideoEncoder.TTV_VID_ENC_DEFAULT, System.getProperty("java.library.path"));
            if (!this.error(var1)) {
                this.initializationError = var1;
                return false;
            } else {
                this.stream.setStreamCallbacks(this);
                if (!this.error(var1)) {
                    this.stream.setStreamCallbacks(null);
                    this.initializationError = var1;
                    return false;
                } else {
                    var1 = this.core.setTraceLevel(MessageLevel.TTV_ML_ERROR);
                    if (!this.error(var1)) {
                        this.stream.setStreamCallbacks(null);
                        this.initializationError = var1;
                        return false;
                    } else if (ErrorCode.succeeded(var1)) {
                        this.authenticated = true;
                        this.setStatus(BroadcastController__State.INITIALIZED);
                        return true;
                    } else {
                        this.initializationError = var1;
                        return false;
                    }
                }
            }
        }
    }

    public boolean m_31266866() {
        if (!this.authenticated) {
            return true;
        }

        if (this.isIngestTesting()) {
            return false;
        }

        this.f_54882679 = true;
        this.init();
        this.stream.setStreamCallbacks(null);
        this.stream.setStatCallbacks(null);
        ErrorCode var1 = this.core.shutdown();
        this.error(var1);
        this.authenticated = false;
        this.f_54882679 = false;
        this.setStatus(BroadcastController__State.UNINITIALIZED);
        return true;
    }

    public boolean authenticate(String var1, AuthToken var2) {
        if (this.isIngestTesting()) {
            return false;
        }

        this.init();
        if (var1 == null || var1.isEmpty()) {
            this.error("Username must be valid");
            return false;
        }

        if (var2 != null && var2.data != null && !var2.data.isEmpty()) {
            this.username = var1;
            this.token = var2;
            if (this.isAuthenticated()) {
                this.setStatus(BroadcastController__State.AUTHENTICATED);
            }

            return true;
        } else {
            this.error("Auth token must be valid");
            return false;
        }
    }

    public boolean init() {
        if (this.isIngestTesting()) {
            return false;
        }

        if (this.isBroadcasting()) {
            this.stream.stop(false);
        }

        this.username = "";
        this.token = new AuthToken();
        if (!this.loggedIn) {
            return false;
        }

        this.loggedIn = false;
        if (!this.f_54882679) {
            try {
                if (this.listener != null) {
                    this.listener.loggedOut();
                }
            } catch (Exception var2) {
                this.error(var2.toString());
            }
        }

        this.setStatus(BroadcastController__State.INITIALIZED);
        return true;
    }

    public boolean setStreamInfo(String var1, String var2, String var3) {
        if (!this.loggedIn) {
            return false;
        }

        if (var1 == null || var1.equals("")) {
            var1 = this.username;
        }

        if (var2 == null) {
            var2 = "";
        }

        if (var3 == null) {
            var3 = "";
        }

        StreamInfoForSetting var4 = new StreamInfoForSetting();
        var4.streamTitle = var3;
        var4.gameName = var2;
        ErrorCode var5 = this.stream.setStreamInfo(this.token, var1, var4);
        this.error(var5);
        return ErrorCode.succeeded(var5);
    }

    public boolean runCommercial() {
        if (!this.isBroadcasting()) {
            return false;
        }

        ErrorCode var1 = this.stream.runCommercial(this.token);
        this.error(var1);
        return ErrorCode.succeeded(var1);
    }

    public VideoParams getVideoParams(int var1, int var2, float var3, float var4) {
        int[] var5 = this.stream.getMaxResolution(var1, var2, var3, var4);
        VideoParams var6 = new VideoParams();
        var6.maxKbps = var1;
        var6.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
        var6.pixelFormat = this.getPixelFormat();
        var6.targetFps = var2;
        var6.outputWidth = var5[0];
        var6.outputHeight = var5[1];
        var6.disableAdaptiveBitrate = false;
        var6.verticalFlip = false;
        return var6;
    }

    public boolean start(VideoParams var1) {
        if (var1 != null && this.isReadyToBroadcast()) {
            this.videoParams = var1.clone();
            this.audioParams = new AudioParams();
            this.audioParams.audioEnabled = this.f_27457718 && this.m_72987458();
            if (!this.allocateFrameBuffer()) {
                this.videoParams = null;
                this.audioParams = null;
                return false;
            } else {
                ErrorCode var2 = this.stream.start(var1, this.audioParams, this.defaultServer, StartFlags.None, true);
                if (ErrorCode.failed(var2)) {
                    this.m_47280855();
                    String var3 = ErrorCode.getString(var2);
                    this.error(String.format("Error while starting to broadcast: %s", var3));
                    this.videoParams = null;
                    this.audioParams = null;
                    return false;
                } else {
                    this.setStatus(BroadcastController__State.STARTING);
                    return true;
                }
            }
        } else {
            return false;
        }
    }

    public boolean stop() {
        if (!this.isBroadcasting()) {
            return false;
        } else {
            ErrorCode var1 = this.stream.stop(true);
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.error(String.format("Error while stopping the broadcast: %s", var2));
                return false;
            } else {
                this.setStatus(BroadcastController__State.STOPPING);
                return ErrorCode.succeeded(var1);
            }
        }
    }

    public boolean pause() {
        if (!this.isBroadcasting()) {
            return false;
        }

        ErrorCode var1 = this.stream.pauseVideo();
        if (ErrorCode.failed(var1)) {
            this.stop();
            String var2 = ErrorCode.getString(var1);
            this.error(String.format("Error pausing stream: %s\n", var2));
        } else {
            this.setStatus(BroadcastController__State.PAUSED);
        }

        return ErrorCode.succeeded(var1);
    }

    public boolean resume() {
        if (!this.isPaused()) {
            return false;
        }

        this.setStatus(BroadcastController__State.BROADCASTING);
        return true;
    }

    public boolean sendActionMetadata(String var1, long var2, String var4, String var5) {
        ErrorCode var6 = this.stream.sendActionMetaData(this.token, var1, var2, var4, var5);
        if (ErrorCode.failed(var6)) {
            String var7 = ErrorCode.getString(var6);
            this.error(String.format("Error while sending meta data: %s\n", var7));
            return false;
        } else {
            return true;
        }
    }

    public long sendStartSpanMetadata(String var1, long var2, String var4, String var5) {
        long var6 = this.stream.sendStartSpanMetaData(this.token, var1, var2, var4, var5);
        if (var6 == -1L) {
            this.error(String.format("Error in SendStartSpanMetaData\n"));
        }

        return var6;
    }

    public boolean sendEndSpanMetadata(String var1, long var2, long var4, String var6, String var7) {
        if (var4 == -1L) {
            this.error(String.format("Invalid sequence id: %d\n", var4));
            return false;
        } else {
            ErrorCode var8 = this.stream.sendEndSpanMetaData(this.token, var1, var2, var4, var6, var7);
            if (ErrorCode.failed(var8)) {
                String var9 = ErrorCode.getString(var8);
                this.error(String.format("Error in SendStopSpanMetaData: %s\n", var9));
                return false;
            } else {
                return true;
            }
        }
    }

    protected void setStatus(BroadcastController__State var1) {
        if (var1 != this.status) {
            this.status = var1;

            try {
                if (this.listener != null) {
                    this.listener.broadcastStateChanged(var1);
                }
            } catch (Exception var3) {
                this.error(var3.toString());
            }
        }
    }

    public void update() {
        if (this.stream != null && this.authenticated) {
            ErrorCode var1 = this.stream.pollTasks();
            this.error(var1);
            if (this.isIngestTesting()) {
                this.ingestTester.update();
                if (this.ingestTester.m_18171794()) {
                    this.ingestTester = null;
                    this.setStatus(BroadcastController__State.READY_TO_BROADCAST);
                }
            }

            switch (this.status) {
                case AUTHENTICATED:
                    this.setStatus(BroadcastController__State.LOGGING_IN);
                    var1 = this.stream.login(this.token);
                    if (ErrorCode.failed(var1)) {
                        String var9 = ErrorCode.getString(var1);
                        this.error(String.format("Error in TTV_Login: %s\n", var9));
                    }
                    break;
                case LOGGED_IN:
                    this.setStatus(BroadcastController__State.FINDING_INGEST_SERVER);
                    var1 = this.stream.getIngestServers(this.token);
                    if (ErrorCode.failed(var1)) {
                        this.setStatus(BroadcastController__State.LOGGED_IN);
                        String var8 = ErrorCode.getString(var1);
                        this.error(String.format("Error in TTV_GetIngestServers: %s\n", var8));
                    }
                    break;
                case RECEIVED_INGEST_SERVERS:
                    this.setStatus(BroadcastController__State.READY_TO_BROADCAST);
                    var1 = this.stream.getUserInfo(this.token);
                    if (ErrorCode.failed(var1)) {
                        String var2 = ErrorCode.getString(var1);
                        this.error(String.format("Error in TTV_GetUserInfo: %s\n", var2));
                    }

                    this.fetchStreamInfo();
                    var1 = this.stream.getArchivingState(this.token);
                    if (ErrorCode.failed(var1)) {
                        String var7 = ErrorCode.getString(var1);
                        this.error(String.format("Error in TTV_GetArchivingState: %s\n", var7));
                    }
                case STARTING:
                case STOPPING:
                case FINDING_INGEST_SERVER:
                case AUTHENTICATING:
                case INITIALIZED:
                case UNINITIALIZED:
                case INGEST_TESTING:
                default:
                    break;
                case PAUSED:
                case BROADCASTING:
                    this.fetchStreamInfo();
            }
        }
    }

    protected void fetchStreamInfo() {
        long var1 = System.nanoTime();
        long var3 = (var1 - this.f_76356195) / 1000000000L;
        if (var3 >= 30L) {
            this.f_76356195 = var1;
            ErrorCode var5 = this.stream.getStreamInfo(this.token, this.username);
            if (ErrorCode.failed(var5)) {
                String var6 = ErrorCode.getString(var5);
                this.error(String.format("Error in TTV_GetStreamInfo: %s", var6));
            }
        }
    }

    public IngestTester startIngestTesting() {
        if (!this.isReadyToBroadcast() || this.servers == null) {
            return null;
        }

        if (this.isIngestTesting()) {
            return null;
        }

        this.ingestTester = new IngestTester(this.stream, this.servers);
        this.ingestTester.init();
        this.setStatus(BroadcastController__State.INGEST_TESTING);
        return this.ingestTester;
    }

    protected boolean allocateFrameBuffer() {
        for (int var1 = 0; var1 < 3; var1++) {
            FrameBuffer var2 = this.stream.allocateFrameBuffer(this.videoParams.outputWidth * this.videoParams.outputHeight * 4);
            if (!var2.getIsValid()) {
                this.error(String.format("Error while allocating frame buffer"));
                return false;
            }

            this.captureBuffers.add(var2);
            this.freeBuffers.add(var2);
        }

        return true;
    }

    protected void m_47280855() {
        for (int var1 = 0; var1 < this.captureBuffers.size(); var1++) {
            FrameBuffer var2 = (FrameBuffer)this.captureBuffers.get(var1);
            var2.free();
        }

        this.freeBuffers.clear();
        this.captureBuffers.clear();
    }

    public FrameBuffer pollFreeBuffer() {
        if (this.freeBuffers.size() == 0) {
            this.error(String.format("Out of free buffers, this should never happen"));
            return null;
        } else {
            FrameBuffer var1 = (FrameBuffer)this.freeBuffers.get(this.freeBuffers.size() - 1);
            this.freeBuffers.remove(this.freeBuffers.size() - 1);
            return var1;
        }
    }

    public void readPixels(FrameBuffer var1) {
        try {
            this.stream.captureFrameBuffer_ReadPixels(var1);
        } catch (Throwable var5) {
            CrashReport var3 = CrashReport.of(var5, "Trying to submit a frame to Twitch");
            CrashReportCategory var4 = var3.addCategory("Broadcast State");
            var4.add("Last reported errors", Arrays.toString(ERRORS.array()));
            var4.add("Buffer", var1);
            var4.add("Free buffer count", this.freeBuffers.size());
            var4.add("Capture buffer count", this.captureBuffers.size());
            throw new CrashException(var3);
        }
    }

    public ErrorCode submitTexturePointer(FrameBuffer var1) {
        if (this.isPaused()) {
            this.resume();
        } else if (!this.isBroadcasting()) {
            return ErrorCode.TTV_EC_STREAM_NOT_STARTED;
        }

        ErrorCode var2 = this.stream.submitVideoFrame(var1);
        if (var2 != ErrorCode.TTV_EC_SUCCESS) {
            String var3 = ErrorCode.getString(var2);
            if (ErrorCode.succeeded(var2)) {
                this.warn(String.format("Warning in SubmitTexturePointer: %s\n", var3));
            } else {
                this.error(String.format("Error in SubmitTexturePointer: %s\n", var3));
                this.stop();
            }

            if (this.listener != null) {
                this.listener.errorSubmittingFrame(var2);
            }
        }

        return var2;
    }

    protected boolean error(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            this.error(ErrorCode.getString(var1));
            return false;
        } else {
            return true;
        }
    }

    protected void error(String var1) {
        this.f_84390501 = var1;
        ERRORS.add("<Error> " + var1);
        LOGGER.error(Twitch.MARKER, "[Broadcast controller] {}", var1);
    }

    protected void warn(String var1) {
        ERRORS.add("<Warning> " + var1);
        LOGGER.warn(Twitch.MARKER, "[Broadcast controller] {}", var1);
    }

    public ErrorCode getInitializationError() {
        return this.initializationError;
    }
}

