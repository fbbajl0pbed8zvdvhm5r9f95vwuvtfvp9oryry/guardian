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
public class BroadcastController {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final int f_69207050 = 30;
    protected final int f_08008719 = 3;
    private static final ThreadSafeBuffer<String> ERRORS = new ThreadSafeBuffer<>(String.class, 50);
    private String f_84390501 = null;
    protected BroadcastController.Listener listener = null;
    protected String f_24665713 = "";
    protected String f_70390053 = "";
    protected String f_80839554 = "";
    protected boolean f_27457718 = true;
    protected Core core = null;
    protected Stream stream = null;
    protected List<FrameBuffer> captureBuffers = Lists.newArrayList();
    protected List<FrameBuffer> freeBuffers = Lists.newArrayList();
    protected boolean authenticated = false;
    protected boolean loggedIn = false;
    protected boolean f_54882679 = false;
    protected BroadcastController.State status = BroadcastController.State.UNINITIALIZED;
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
    protected IStreamCallbacks f_78309460 = new IStreamCallbacks() {
        @Override
        public void requestAuthTokenCallback(ErrorCode errorCode, AuthToken authToken) {
            if (ErrorCode.succeeded(errorCode)) {
                BroadcastController.this.token = authToken;
                BroadcastController.this.setStatus(BroadcastController.State.AUTHENTICATED);
            } else {
                BroadcastController.this.token.data = "";
                BroadcastController.this.setStatus(BroadcastController.State.INITIALIZED);
                String string = ErrorCode.getString(errorCode);
                BroadcastController.this.error(String.format("RequestAuthTokenDoneCallback got failure: %s", string));
            }

            try {
                if (BroadcastController.this.listener != null) {
                    BroadcastController.this.listener.requestAuthTokenCallback(errorCode, authToken);
                }
            } catch (Exception exception) {
                BroadcastController.this.error(exception.toString());
            }
        }

        @Override
        public void loginCallback(ErrorCode errorCode, ChannelInfo channelInfo) {
            if (ErrorCode.succeeded(errorCode)) {
                BroadcastController.this.channelInfo = channelInfo;
                BroadcastController.this.setStatus(BroadcastController.State.LOGGED_IN);
                BroadcastController.this.loggedIn = true;
            } else {
                BroadcastController.this.setStatus(BroadcastController.State.INITIALIZED);
                BroadcastController.this.loggedIn = false;
                String string = ErrorCode.getString(errorCode);
                BroadcastController.this.error(String.format("LoginCallback got failure: %s", string));
            }

            try {
                if (BroadcastController.this.listener != null) {
                    BroadcastController.this.listener.loginCallback(errorCode);
                }
            } catch (Exception exception) {
                BroadcastController.this.error(exception.toString());
            }
        }

        @Override
        public void getIngestServersCallback(ErrorCode errorCode, IngestList ingestList) {
            if (ErrorCode.succeeded(errorCode)) {
                BroadcastController.this.servers = ingestList;
                BroadcastController.this.defaultServer = BroadcastController.this.servers.getDefaultServer();
                BroadcastController.this.setStatus(BroadcastController.State.RECEIVED_INGEST_SERVERS);

                try {
                    if (BroadcastController.this.listener != null) {
                        BroadcastController.this.listener.getIngestServersCallback(ingestList);
                    }
                } catch (Exception exception) {
                    BroadcastController.this.error(exception.toString());
                }
            } else {
                String string = ErrorCode.getString(errorCode);
                BroadcastController.this.error(String.format("IngestListCallback got failure: %s", string));
                BroadcastController.this.setStatus(BroadcastController.State.LOGGING_IN);
            }
        }

        @Override
        public void getUserInfoCallback(ErrorCode errorCode, UserInfo userInfo) {
            BroadcastController.this.userInfo = userInfo;
            if (ErrorCode.failed(errorCode)) {
                String string = ErrorCode.getString(errorCode);
                BroadcastController.this.error(String.format("UserInfoDoneCallback got failure: %s", string));
            }
        }

        @Override
        public void getStreamInfoCallback(ErrorCode errorCode, StreamInfo streamInfo) {
            if (ErrorCode.succeeded(errorCode)) {
                BroadcastController.this.streamInfo = streamInfo;

                try {
                    if (BroadcastController.this.listener != null) {
                        BroadcastController.this.listener.getStreamInfoCallback(streamInfo);
                    }
                } catch (Exception exception) {
                    BroadcastController.this.error(exception.toString());
                }
            } else {
                String string = ErrorCode.getString(errorCode);
                BroadcastController.this.warn(String.format("StreamInfoDoneCallback got failure: %s", string));
            }
        }

        @Override
        public void getArchivingStateCallback(ErrorCode errorCode, ArchivingState archivingState) {
            BroadcastController.this.archivingState = archivingState;
            if (ErrorCode.failed(errorCode)) {
            }
        }

        @Override
        public void runCommercialCallback(ErrorCode errorCode) {
            if (ErrorCode.failed(errorCode)) {
                String string = ErrorCode.getString(errorCode);
                BroadcastController.this.warn(String.format("RunCommercialCallback got failure: %s", string));
            }
        }

        @Override
        public void setStreamInfoCallback(ErrorCode errorCode) {
            if (ErrorCode.failed(errorCode)) {
                String string = ErrorCode.getString(errorCode);
                BroadcastController.this.warn(String.format("SetStreamInfoCallback got failure: %s", string));
            }
        }

        @Override
        public void getGameNameListCallback(ErrorCode errorCode, GameInfoList gameInfoList) {
            if (ErrorCode.failed(errorCode)) {
                String string = ErrorCode.getString(errorCode);
                BroadcastController.this.error(String.format("GameNameListCallback got failure: %s", string));
            }

            try {
                if (BroadcastController.this.listener != null) {
                    BroadcastController.this.listener.getGameNameListCallback(errorCode, gameInfoList == null ? new GameInfo[0] : gameInfoList.list);
                }
            } catch (Exception exception) {
                BroadcastController.this.error(exception.toString());
            }
        }

        @Override
        public void bufferUnlockCallback(long l) {
            FrameBuffer frameBuffer = FrameBuffer.lookupBuffer(l);
            BroadcastController.this.freeBuffers.add(frameBuffer);
        }

        @Override
        public void startCallback(ErrorCode errorCode) {
            if (ErrorCode.succeeded(errorCode)) {
                try {
                    if (BroadcastController.this.listener != null) {
                        BroadcastController.this.listener.broadcastStartCallback();
                    }
                } catch (Exception exception) {
                    BroadcastController.this.error(exception.toString());
                }

                BroadcastController.this.setStatus(BroadcastController.State.BROADCASTING);
            } else {
                BroadcastController.this.videoParams = null;
                BroadcastController.this.audioParams = null;
                BroadcastController.this.setStatus(BroadcastController.State.READY_TO_BROADCAST);

                try {
                    if (BroadcastController.this.listener != null) {
                        BroadcastController.this.listener.broadcastStartFailed(errorCode);
                    }
                } catch (Exception exception2) {
                    BroadcastController.this.error(exception2.toString());
                }

                String string = ErrorCode.getString(errorCode);
                BroadcastController.this.error(String.format("startCallback got failure: %s", string));
            }
        }

        @Override
        public void stopCallback(ErrorCode errorCode) {
            if (ErrorCode.succeeded(errorCode)) {
                BroadcastController.this.videoParams = null;
                BroadcastController.this.audioParams = null;
                BroadcastController.this.m_47280855();

                try {
                    if (BroadcastController.this.listener != null) {
                        BroadcastController.this.listener.broadcastStopCallback();
                    }
                } catch (Exception exception) {
                    BroadcastController.this.error(exception.toString());
                }

                if (BroadcastController.this.loggedIn) {
                    BroadcastController.this.setStatus(BroadcastController.State.READY_TO_BROADCAST);
                } else {
                    BroadcastController.this.setStatus(BroadcastController.State.INITIALIZED);
                }
            } else {
                BroadcastController.this.setStatus(BroadcastController.State.READY_TO_BROADCAST);
                String string = ErrorCode.getString(errorCode);
                BroadcastController.this.error(String.format("stopCallback got failure: %s", string));
            }
        }

        @Override
        public void sendActionMetaDataCallback(ErrorCode errorCode) {
            if (ErrorCode.failed(errorCode)) {
                String string = ErrorCode.getString(errorCode);
                BroadcastController.this.error(String.format("sendActionMetaDataCallback got failure: %s", string));
            }
        }

        @Override
        public void sendStartSpanMetaDataCallback(ErrorCode errorCode) {
            if (ErrorCode.failed(errorCode)) {
                String string = ErrorCode.getString(errorCode);
                BroadcastController.this.error(String.format("sendStartSpanMetaDataCallback got failure: %s", string));
            }
        }

        @Override
        public void sendEndSpanMetaDataCallback(ErrorCode errorCode) {
            if (ErrorCode.failed(errorCode)) {
                String string = ErrorCode.getString(errorCode);
                BroadcastController.this.error(String.format("sendEndSpanMetaDataCallback got failure: %s", string));
            }
        }
    };
    protected IStatCallbacks f_32741957 = new IStatCallbacks() {
        @Override
        public void statCallback(StatType statType, long l) {
        }
    };

    public void setListener(BroadcastController.Listener listener) {
        this.listener = listener;
    }

    public boolean isAuthenticated() {
        return this.authenticated;
    }

    public void m_71163364(String string) {
        this.f_24665713 = string;
    }

    public StreamInfo getStreamInfo() {
        return this.streamInfo;
    }

    public ChannelInfo getChannelInfo() {
        return this.channelInfo;
    }

    public boolean isBroadcasting() {
        return this.status == BroadcastController.State.BROADCASTING || this.status == BroadcastController.State.PAUSED;
    }

    public boolean isReadyToBroadcast() {
        return this.status == BroadcastController.State.READY_TO_BROADCAST;
    }

    public boolean isIngestTesting() {
        return this.status == BroadcastController.State.INGEST_TESTING;
    }

    public boolean isPaused() {
        return this.status == BroadcastController.State.PAUSED;
    }

    public boolean isLoggedIn() {
        return this.loggedIn;
    }

    public IngestServer getDefaultServer() {
        return this.defaultServer;
    }

    public void setDefaultServer(IngestServer ingestServer) {
        this.defaultServer = ingestServer;
    }

    public IngestList getServers() {
        return this.servers;
    }

    public void setRecorderVolume(float f) {
        this.stream.setVolume(AudioDeviceType.TTV_RECORDER_DEVICE, f);
    }

    public void setPlaybackVolume(float f) {
        this.stream.setVolume(AudioDeviceType.TTV_PLAYBACK_DEVICE, f);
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

    public ErrorCode getInitializationError() {
        return this.initializationError;
    }

    public BroadcastController() {
        this.core = Core.getInstance();
        if (Core.getInstance() == null) {
            this.core = new Core(new StandardCoreAPI());
        }

        this.stream = new Stream(new DesktopStreamAPI());
    }

    protected PixelFormat getPixelFormat() {
        return PixelFormat.TTV_PF_RGBA;
    }

    public boolean m_92086586() {
        if (this.authenticated) {
            return false;
        } else {
            this.stream.setStreamCallbacks(this.f_78309460);
            ErrorCode errorCode = this.core.initialize(this.f_24665713, System.getProperty("java.library.path"));
            if (!this.error(errorCode)) {
                this.stream.setStreamCallbacks(null);
                this.initializationError = errorCode;
                return false;
            } else {
                errorCode = this.core.setTraceLevel(MessageLevel.TTV_ML_ERROR);
                if (!this.error(errorCode)) {
                    this.stream.setStreamCallbacks(null);
                    this.core.shutdown();
                    this.initializationError = errorCode;
                    return false;
                } else if (ErrorCode.succeeded(errorCode)) {
                    this.authenticated = true;
                    this.setStatus(BroadcastController.State.INITIALIZED);
                    return true;
                } else {
                    this.initializationError = errorCode;
                    this.core.shutdown();
                    return false;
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
        ErrorCode errorCode = this.core.shutdown();
        this.error(errorCode);
        this.authenticated = false;
        this.f_54882679 = false;
        this.setStatus(BroadcastController.State.UNINITIALIZED);
        return true;
    }

    public void shutdown() {
        if (this.status != BroadcastController.State.UNINITIALIZED) {
            if (this.ingestTester != null) {
                this.ingestTester.m_11771811();
            }

            for (; this.ingestTester != null; this.update()) {
                try {
                    Thread.sleep(200L);
                } catch (Exception exception) {
                    this.error(exception.toString());
                }
            }

            this.m_31266866();
        }
    }

    public boolean authenticate(String string, AuthToken authToken) {
        if (this.isIngestTesting()) {
            return false;
        }

        this.init();
        if (string == null || string.isEmpty()) {
            this.error("Username must be valid");
            return false;
        }

        if (authToken != null && authToken.data != null && !authToken.data.isEmpty()) {
            this.username = string;
            this.token = authToken;
            if (this.isAuthenticated()) {
                this.setStatus(BroadcastController.State.AUTHENTICATED);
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
            } catch (Exception exception) {
                this.error(exception.toString());
            }
        }

        this.setStatus(BroadcastController.State.INITIALIZED);
        return true;
    }

    public boolean setStreamInfo(String string, String string2, String string3) {
        if (!this.loggedIn) {
            return false;
        }

        if (string == null || string.equals("")) {
            string = this.username;
        }

        if (string2 == null) {
            string2 = "";
        }

        if (string3 == null) {
            string3 = "";
        }

        StreamInfoForSetting streamInfoForSetting = new StreamInfoForSetting();
        streamInfoForSetting.streamTitle = string3;
        streamInfoForSetting.gameName = string2;
        ErrorCode errorCode = this.stream.setStreamInfo(this.token, string, streamInfoForSetting);
        this.error(errorCode);
        return ErrorCode.succeeded(errorCode);
    }

    public boolean runCommercial() {
        if (!this.isBroadcasting()) {
            return false;
        }

        ErrorCode errorCode = this.stream.runCommercial(this.token);
        this.error(errorCode);
        return ErrorCode.succeeded(errorCode);
    }

    public VideoParams getVideoParams(int i, int j, float f, float g) {
        int[] is = this.stream.getMaxResolution(i, j, f, g);
        VideoParams videoParams = new VideoParams();
        videoParams.maxKbps = i;
        videoParams.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
        videoParams.pixelFormat = this.getPixelFormat();
        videoParams.targetFps = j;
        videoParams.outputWidth = is[0];
        videoParams.outputHeight = is[1];
        videoParams.disableAdaptiveBitrate = false;
        videoParams.verticalFlip = false;
        return videoParams;
    }

    public boolean start(VideoParams videoParams) {
        if (videoParams != null && this.isReadyToBroadcast()) {
            this.videoParams = videoParams.clone();
            this.audioParams = new AudioParams();
            this.audioParams.audioEnabled = this.f_27457718 && this.m_72987458();
            this.audioParams.enableMicCapture = this.audioParams.audioEnabled;
            this.audioParams.enablePlaybackCapture = this.audioParams.audioEnabled;
            this.audioParams.enablePassthroughAudio = false;
            if (!this.allocateFrameBuffer()) {
                this.videoParams = null;
                this.audioParams = null;
                return false;
            } else {
                ErrorCode errorCode = this.stream.start(videoParams, this.audioParams, this.defaultServer, StartFlags.None, true);
                if (ErrorCode.failed(errorCode)) {
                    this.m_47280855();
                    String string = ErrorCode.getString(errorCode);
                    this.error(String.format("Error while starting to broadcast: %s", string));
                    this.videoParams = null;
                    this.audioParams = null;
                    return false;
                } else {
                    this.setStatus(BroadcastController.State.STARTING);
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
            ErrorCode errorCode = this.stream.stop(true);
            if (ErrorCode.failed(errorCode)) {
                String string = ErrorCode.getString(errorCode);
                this.error(String.format("Error while stopping the broadcast: %s", string));
                return false;
            } else {
                this.setStatus(BroadcastController.State.STOPPING);
                return ErrorCode.succeeded(errorCode);
            }
        }
    }

    public boolean pause() {
        if (!this.isBroadcasting()) {
            return false;
        }

        ErrorCode errorCode = this.stream.pauseVideo();
        if (ErrorCode.failed(errorCode)) {
            this.stop();
            String string = ErrorCode.getString(errorCode);
            this.error(String.format("Error pausing stream: %s\n", string));
        } else {
            this.setStatus(BroadcastController.State.PAUSED);
        }

        return ErrorCode.succeeded(errorCode);
    }

    public boolean resume() {
        if (!this.isPaused()) {
            return false;
        }

        this.setStatus(BroadcastController.State.BROADCASTING);
        return true;
    }

    public boolean sendActionMetadata(String string, long l, String string2, String string3) {
        ErrorCode errorCode = this.stream.sendActionMetaData(this.token, string, l, string2, string3);
        if (ErrorCode.failed(errorCode)) {
            String string4 = ErrorCode.getString(errorCode);
            this.error(String.format("Error while sending meta data: %s\n", string4));
            return false;
        } else {
            return true;
        }
    }

    public long sendStartSpanMetadata(String string, long l, String string2, String string3) {
        long m = this.stream.sendStartSpanMetaData(this.token, string, l, string2, string3);
        if (m == -1L) {
            this.error(String.format("Error in SendStartSpanMetaData\n"));
        }

        return m;
    }

    public boolean sendEndSpanMetadata(String string, long l, long m, String string2, String string3) {
        if (m == -1L) {
            this.error(String.format("Invalid sequence id: %d\n", m));
            return false;
        } else {
            ErrorCode errorCode = this.stream.sendEndSpanMetaData(this.token, string, l, m, string2, string3);
            if (ErrorCode.failed(errorCode)) {
                String string4 = ErrorCode.getString(errorCode);
                this.error(String.format("Error in SendStopSpanMetaData: %s\n", string4));
                return false;
            } else {
                return true;
            }
        }
    }

    protected void setStatus(BroadcastController.State state) {
        if (state != this.status) {
            this.status = state;

            try {
                if (this.listener != null) {
                    this.listener.broadcastStateChanged(state);
                }
            } catch (Exception exception) {
                this.error(exception.toString());
            }
        }
    }

    public void update() {
        if (this.stream != null && this.authenticated) {
            ErrorCode errorCode = this.stream.pollTasks();
            this.error(errorCode);
            if (this.isIngestTesting()) {
                this.ingestTester.update();
                if (this.ingestTester.m_18171794()) {
                    this.ingestTester = null;
                    this.setStatus(BroadcastController.State.READY_TO_BROADCAST);
                }
            }

            switch (this.status) {
                case AUTHENTICATED:
                    this.setStatus(BroadcastController.State.LOGGING_IN);
                    errorCode = this.stream.login(this.token);
                    if (ErrorCode.failed(errorCode)) {
                        String string = ErrorCode.getString(errorCode);
                        this.error(String.format("Error in TTV_Login: %s\n", string));
                    }
                    break;
                case LOGGED_IN:
                    this.setStatus(BroadcastController.State.FINDING_INGEST_SERVER);
                    errorCode = this.stream.getIngestServers(this.token);
                    if (ErrorCode.failed(errorCode)) {
                        this.setStatus(BroadcastController.State.LOGGED_IN);
                        String string2 = ErrorCode.getString(errorCode);
                        this.error(String.format("Error in TTV_GetIngestServers: %s\n", string2));
                    }
                    break;
                case RECEIVED_INGEST_SERVERS:
                    this.setStatus(BroadcastController.State.READY_TO_BROADCAST);
                    errorCode = this.stream.getUserInfo(this.token);
                    if (ErrorCode.failed(errorCode)) {
                        String string3 = ErrorCode.getString(errorCode);
                        this.error(String.format("Error in TTV_GetUserInfo: %s\n", string3));
                    }

                    this.fetchStreamInfo();
                    errorCode = this.stream.getArchivingState(this.token);
                    if (ErrorCode.failed(errorCode)) {
                        String string4 = ErrorCode.getString(errorCode);
                        this.error(String.format("Error in TTV_GetArchivingState: %s\n", string4));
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
        long l = System.nanoTime();
        long m = (l - this.f_76356195) / 1000000000L;
        if (m >= 30L) {
            this.f_76356195 = l;
            ErrorCode errorCode = this.stream.getStreamInfo(this.token, this.username);
            if (ErrorCode.failed(errorCode)) {
                String string = ErrorCode.getString(errorCode);
                this.error(String.format("Error in TTV_GetStreamInfo: %s", string));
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
        this.setStatus(BroadcastController.State.INGEST_TESTING);
        return this.ingestTester;
    }

    protected boolean allocateFrameBuffer() {
        for (int i = 0; i < 3; i++) {
            FrameBuffer frameBuffer = this.stream.allocateFrameBuffer(this.videoParams.outputWidth * this.videoParams.outputHeight * 4);
            if (!frameBuffer.getIsValid()) {
                this.error(String.format("Error while allocating frame buffer"));
                return false;
            }

            this.captureBuffers.add(frameBuffer);
            this.freeBuffers.add(frameBuffer);
        }

        return true;
    }

    protected void m_47280855() {
        for (int i = 0; i < this.captureBuffers.size(); i++) {
            FrameBuffer frameBuffer = this.captureBuffers.get(i);
            frameBuffer.free();
        }

        this.freeBuffers.clear();
        this.captureBuffers.clear();
    }

    public FrameBuffer pollFreeBuffer() {
        if (this.freeBuffers.size() == 0) {
            this.error(String.format("Out of free buffers, this should never happen"));
            return null;
        } else {
            FrameBuffer frameBuffer = this.freeBuffers.get(this.freeBuffers.size() - 1);
            this.freeBuffers.remove(this.freeBuffers.size() - 1);
            return frameBuffer;
        }
    }

    public void readPixels(FrameBuffer frameBuffer) {
        try {
            this.stream.captureFrameBuffer_ReadPixels(frameBuffer);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Trying to submit a frame to Twitch");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Broadcast State");
            crashReportCategory.add("Last reported errors", Arrays.toString(ERRORS.array()));
            crashReportCategory.add("Buffer", frameBuffer);
            crashReportCategory.add("Free buffer count", this.freeBuffers.size());
            crashReportCategory.add("Capture buffer count", this.captureBuffers.size());
            throw new CrashException(crashReport);
        }
    }

    public ErrorCode submitTexturePointer(FrameBuffer frameBuffer) {
        if (this.isPaused()) {
            this.resume();
        } else if (!this.isBroadcasting()) {
            return ErrorCode.TTV_EC_STREAM_NOT_STARTED;
        }

        ErrorCode errorCode = this.stream.submitVideoFrame(frameBuffer);
        if (errorCode != ErrorCode.TTV_EC_SUCCESS) {
            String string = ErrorCode.getString(errorCode);
            if (ErrorCode.succeeded(errorCode)) {
                this.warn(String.format("Warning in SubmitTexturePointer: %s\n", string));
            } else {
                this.error(String.format("Error in SubmitTexturePointer: %s\n", string));
                this.stop();
            }

            if (this.listener != null) {
                this.listener.errorSubmittingFrame(errorCode);
            }
        }

        return errorCode;
    }

    protected boolean error(ErrorCode errorCode) {
        if (ErrorCode.failed(errorCode)) {
            this.error(ErrorCode.getString(errorCode));
            return false;
        } else {
            return true;
        }
    }

    protected void error(String string) {
        this.f_84390501 = string;
        ERRORS.add("<Error> " + string);
        LOGGER.error(Twitch.MARKER, "[Broadcast controller] {}", string);
    }

    protected void warn(String string) {
        ERRORS.add("<Warning> " + string);
        LOGGER.warn(Twitch.MARKER, "[Broadcast controller] {}", string);
    }

    @Environment(EnvType.CLIENT)
    public interface Listener {
        void requestAuthTokenCallback(ErrorCode errorCode, AuthToken authToken);

        void loginCallback(ErrorCode errorCode);

        void getGameNameListCallback(ErrorCode errorCode, GameInfo[] gameInfos);

        void broadcastStateChanged(BroadcastController.State state);

        void loggedOut();

        void getStreamInfoCallback(StreamInfo streamInfo);

        void getIngestServersCallback(IngestList ingestList);

        void errorSubmittingFrame(ErrorCode errorCode);

        void broadcastStartCallback();

        void broadcastStopCallback();

        void broadcastStartFailed(ErrorCode errorCode);
    }

    @Environment(EnvType.CLIENT)
    public enum State {
        UNINITIALIZED,
        INITIALIZED,
        AUTHENTICATING,
        AUTHENTICATED,
        LOGGING_IN,
        LOGGED_IN,
        FINDING_INGEST_SERVER,
        RECEIVED_INGEST_SERVERS,
        READY_TO_BROADCAST,
        STARTING,
        BROADCASTING,
        STOPPING,
        PAUSED,
        INGEST_TESTING;
    }
}

