package net.minecraft.client.twitch;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1921;
import net.minecraft.client.class_1922;
import net.minecraft.util.ThreadSafeBound;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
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
public class StreamController implements IStatCallbacks, IStreamCallbacks {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final int field_8236 = 30;
    protected final int field_8237 = 3;
    private static final ThreadSafeBound THREAD_SAFE_BOUND = new ThreadSafeBound(String.class, 50);
    private String message = null;
    protected class_1922 field_8238 = null;
    protected String clientId = "";
    protected String field_8240 = "";
    protected String field_8241 = "";
    protected boolean field_8242 = true;
    protected Core core = null;
    protected Stream stream = null;
    protected List field_8245 = new ArrayList();
    protected List field_8246 = new ArrayList();
    protected boolean running = false;
    protected boolean loginSuccessful = false;
    protected boolean shuttingDown = false;
    protected class_1921 field_8250 = class_1921.UNINITIALIZED;
    protected String username = null;
    protected VideoParams videoParams = null;
    protected AudioParams audioParams = null;
    protected IngestList ingestList = new IngestList(new IngestServer[0]);
    protected IngestServer ingestServer = null;
    protected AuthToken authToken = new AuthToken();
    protected ChannelInfo channelInfo = new ChannelInfo();
    protected UserInfo userInfo = new UserInfo();
    protected StreamInfo streamInfo = new StreamInfo();
    protected ArchivingState archivingState = new ArchivingState();
    protected long field_8261 = 0L;
    protected TwitchStream twitchStream = null;
    private ErrorCode errorCode;

    @Override
    public void requestAuthTokenCallback(ErrorCode var1, AuthToken var2) {
        if (ErrorCode.succeeded(var1)) {
            this.authToken = var2;
            this.method_7161(class_1921.AUTHENTICATED);
        } else {
            this.authToken.data = "";
            this.method_7161(class_1921.INITIALIZED);
            String var3 = ErrorCode.getString(var1);
            this.sendErrorMessage(String.format("RequestAuthTokenDoneCallback got failure: %s", var3));
        }

        try {
            if (this.field_8238 != null) {
                this.field_8238.method_7192(var1, var2);
            }
        } catch (Exception var4) {
            this.sendErrorMessage(var4.toString());
        }
    }

    @Override
    public void loginCallback(ErrorCode var1, ChannelInfo var2) {
        if (ErrorCode.succeeded(var1)) {
            this.channelInfo = var2;
            this.method_7161(class_1921.LOGGED_IN);
            this.loginSuccessful = true;
        } else {
            this.method_7161(class_1921.INITIALIZED);
            this.loginSuccessful = false;
            String var3 = ErrorCode.getString(var1);
            this.sendErrorMessage(String.format("LoginCallback got failure: %s", var3));
        }

        try {
            if (this.field_8238 != null) {
                this.field_8238.method_7191(var1);
            }
        } catch (Exception var4) {
            this.sendErrorMessage(var4.toString());
        }
    }

    @Override
    public void getIngestServersCallback(ErrorCode var1, IngestList var2) {
        if (ErrorCode.succeeded(var1)) {
            this.ingestList = var2;
            this.ingestServer = this.ingestList.getDefaultServer();
            this.method_7161(class_1921.RECEIVED_INGEST_SERVERS);

            try {
                if (this.field_8238 != null) {
                    this.field_8238.method_7194(var2);
                }
            } catch (Exception var4) {
                this.sendErrorMessage(var4.toString());
            }
        } else {
            String var3 = ErrorCode.getString(var1);
            this.sendErrorMessage(String.format("IngestListCallback got failure: %s", var3));
            this.method_7161(class_1921.LOGGING_IN);
        }
    }

    @Override
    public void getUserInfoCallback(ErrorCode var1, UserInfo var2) {
        this.userInfo = var2;
        if (ErrorCode.failed(var1)) {
            String var3 = ErrorCode.getString(var1);
            this.sendErrorMessage(String.format("UserInfoDoneCallback got failure: %s", var3));
        }
    }

    @Override
    public void getStreamInfoCallback(ErrorCode var1, StreamInfo var2) {
        if (ErrorCode.succeeded(var1)) {
            this.streamInfo = var2;

            try {
                if (this.field_8238 != null) {
                    this.field_8238.method_7195(var2);
                }
            } catch (Exception var4) {
                this.sendErrorMessage(var4.toString());
            }
        } else {
            String var3 = ErrorCode.getString(var1);
            this.sendWarnMessage(String.format("StreamInfoDoneCallback got failure: %s", var3));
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
            this.sendWarnMessage(String.format("RunCommercialCallback got failure: %s", var2));
        }
    }

    @Override
    public void setStreamInfoCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            String var2 = ErrorCode.getString(var1);
            this.sendWarnMessage(String.format("SetStreamInfoCallback got failure: %s", var2));
        }
    }

    @Override
    public void getGameNameListCallback(ErrorCode var1, GameInfoList var2) {
        if (ErrorCode.failed(var1)) {
            String var3 = ErrorCode.getString(var1);
            this.sendErrorMessage(String.format("GameNameListCallback got failure: %s", var3));
        }

        try {
            if (this.field_8238 != null) {
                this.field_8238.method_7193(var1, var2 == null ? new GameInfo[0] : var2.list);
            }
        } catch (Exception var4) {
            this.sendErrorMessage(var4.toString());
        }
    }

    @Override
    public void bufferUnlockCallback(long var1) {
        FrameBuffer var3 = FrameBuffer.lookupBuffer(var1);
        this.field_8246.add(var3);
    }

    @Override
    public void startCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            try {
                if (this.field_8238 != null) {
                    this.field_8238.method_7196();
                }
            } catch (Exception var3) {
                this.sendErrorMessage(var3.toString());
            }

            this.method_7161(class_1921.BROADCASTING);
        } else {
            this.videoParams = null;
            this.audioParams = null;
            this.method_7161(class_1921.READY_TO_BROADCAST);
            String var2 = ErrorCode.getString(var1);
            this.field_8238.method_7199(var1);
            this.sendErrorMessage(String.format("startCallback got failure: %s", var2));
        }
    }

    @Override
    public void stopCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            this.videoParams = null;
            this.audioParams = null;
            this.method_7156();

            try {
                if (this.field_8238 != null) {
                    this.field_8238.method_7198();
                }
            } catch (Exception var3) {
                this.sendErrorMessage(var3.toString());
            }

            if (this.loginSuccessful) {
                this.method_7161(class_1921.READY_TO_BROADCAST);
            } else {
                this.method_7161(class_1921.INITIALIZED);
            }
        } else {
            this.method_7161(class_1921.READY_TO_BROADCAST);
            String var2 = ErrorCode.getString(var1);
            this.sendErrorMessage(String.format("stopCallback got failure: %s", var2));
        }
    }

    @Override
    public void sendActionMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            this.sendWarnMessage("Failed sending action metadata: " + ErrorCode.getString(var1));
        }
    }

    @Override
    public void sendStartSpanMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            this.sendWarnMessage("Failed sending span metadata start: " + ErrorCode.getString(var1));
        }
    }

    @Override
    public void sendEndSpanMetaDataCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            this.sendWarnMessage("Failed sending span metadata end: " + ErrorCode.getString(var1));
        }
    }

    @Override
    public void statCallback(StatType var1, long var2) {
    }

    public void method_7162(class_1922 var1) {
        this.field_8238 = var1;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void setClientId(String var1) {
        this.clientId = var1;
    }

    public StreamInfo getStreamInfo() {
        return this.streamInfo;
    }

    public ChannelInfo getChannelInfo() {
        return this.channelInfo;
    }

    public boolean isLive() {
        return this.field_8250 == class_1921.BROADCASTING || this.field_8250 == class_1921.PAUSED;
    }

    public boolean isReady() {
        return this.field_8250 == class_1921.READY_TO_BROADCAST;
    }

    public boolean isTesting() {
        return this.field_8250 == class_1921.INGEST_TESTING;
    }

    public boolean isPaused() {
        return this.field_8250 == class_1921.PAUSED;
    }

    public boolean isLoginSuccessful() {
        return this.loginSuccessful;
    }

    public IngestServer getIngestServer() {
        return this.ingestServer;
    }

    public void setIngestServer(IngestServer var1) {
        this.ingestServer = var1;
    }

    public IngestList getIngestList() {
        return this.ingestList;
    }

    public void setRecorderVolume(float var1) {
        this.stream.setVolume(AudioDeviceType.TTV_RECORDER_DEVICE, var1);
    }

    public void setPlaybackVolume(float var1) {
        this.stream.setVolume(AudioDeviceType.TTV_PLAYBACK_DEVICE, var1);
    }

    public TwitchStream getTwitchStream() {
        return this.twitchStream;
    }

    public long getStreamTime() {
        return this.stream.getStreamTime();
    }

    protected boolean method_7187() {
        return true;
    }

    public StreamController() {
        this.core = new Core(new StandardCoreAPI());
        this.stream = new Stream(new DesktopStreamAPI());
    }

    protected PixelFormat getPixelFormat() {
        return PixelFormat.TTV_PF_RGBA;
    }

    public boolean start() {
        if (this.running) {
            return false;
        } else {
            ErrorCode var1 = this.core.initialize(this.clientId, VideoEncoder.TTV_VID_ENC_DEFAULT, System.getProperty("java.library.path"));
            if (!this.wasSuccessful(var1)) {
                this.errorCode = var1;
                return false;
            } else {
                this.stream.setStreamCallbacks(this);
                if (!this.wasSuccessful(var1)) {
                    this.stream.setStreamCallbacks(null);
                    this.errorCode = var1;
                    return false;
                } else {
                    var1 = this.core.setTraceLevel(MessageLevel.TTV_ML_ERROR);
                    if (!this.wasSuccessful(var1)) {
                        this.stream.setStreamCallbacks(null);
                        this.errorCode = var1;
                        return false;
                    } else if (ErrorCode.succeeded(var1)) {
                        this.running = true;
                        this.method_7161(class_1921.INITIALIZED);
                        return true;
                    } else {
                        this.errorCode = var1;
                        return false;
                    }
                }
            }
        }
    }

    public boolean shutdown() {
        if (!this.running) {
            return true;
        }

        if (this.isTesting()) {
            return false;
        }

        this.shuttingDown = true;
        this.stopStream();
        this.stream.setStreamCallbacks(null);
        this.stream.setStatCallbacks(null);
        ErrorCode var1 = this.core.shutdown();
        this.wasSuccessful(var1);
        this.running = false;
        this.shuttingDown = false;
        this.method_7161(class_1921.UNINITIALIZED);
        return true;
    }

    public boolean setAuthentication(String var1, AuthToken var2) {
        if (this.isTesting()) {
            return false;
        }

        this.stopStream();
        if (var1 == null || var1.isEmpty()) {
            this.sendErrorMessage("Username must be valid");
            return false;
        }

        if (var2 != null && var2.data != null && !var2.data.isEmpty()) {
            this.username = var1;
            this.authToken = var2;
            if (this.isRunning()) {
                this.method_7161(class_1921.AUTHENTICATED);
            }

            return true;
        } else {
            this.sendErrorMessage("Auth token must be valid");
            return false;
        }
    }

    public boolean stopStream() {
        if (this.isTesting()) {
            return false;
        }

        if (this.isLive()) {
            this.stream.stop(false);
        }

        this.username = "";
        this.authToken = new AuthToken();
        if (!this.loginSuccessful) {
            return false;
        }

        this.loginSuccessful = false;
        if (!this.shuttingDown) {
            try {
                if (this.field_8238 != null) {
                    this.field_8238.method_7189();
                }
            } catch (Exception var2) {
                this.sendErrorMessage(var2.toString());
            }
        }

        this.method_7161(class_1921.INITIALIZED);
        return true;
    }

    public boolean setStreamInfo(String var1, String var2, String var3) {
        if (!this.loginSuccessful) {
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
        ErrorCode var5 = this.stream.setStreamInfo(this.authToken, var1, var4);
        this.wasSuccessful(var5);
        return ErrorCode.succeeded(var5);
    }

    public boolean requestCommercial() {
        if (!this.isLive()) {
            return false;
        }

        ErrorCode var1 = this.stream.runCommercial(this.authToken);
        this.wasSuccessful(var1);
        return ErrorCode.succeeded(var1);
    }

    public VideoParams setProperties(int var1, int var2, float var3, float var4) {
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

    public boolean setVideoParams(VideoParams var1) {
        if (var1 != null && this.isReady()) {
            this.videoParams = var1.clone();
            this.audioParams = new AudioParams();
            this.audioParams.audioEnabled = this.field_8242 && this.method_7187();
            if (!this.method_7155()) {
                this.videoParams = null;
                this.audioParams = null;
                return false;
            } else {
                ErrorCode var2 = this.stream.start(var1, this.audioParams, this.ingestServer, StartFlags.None, true);
                if (ErrorCode.failed(var2)) {
                    this.method_7156();
                    String var3 = ErrorCode.getString(var2);
                    this.sendErrorMessage(String.format("Error while starting to broadcast: %s", var3));
                    this.videoParams = null;
                    this.audioParams = null;
                    return false;
                } else {
                    this.method_7161(class_1921.STARTING);
                    return true;
                }
            }
        } else {
            return false;
        }
    }

    public boolean stopBroadcast() {
        if (!this.isLive()) {
            return false;
        } else {
            ErrorCode var1 = this.stream.stop(true);
            if (ErrorCode.failed(var1)) {
                String var2 = ErrorCode.getString(var1);
                this.sendErrorMessage(String.format("Error while stopping the broadcast: %s", var2));
                return false;
            } else {
                this.method_7161(class_1921.STOPPING);
                return ErrorCode.succeeded(var1);
            }
        }
    }

    public boolean pauseBroadcast() {
        if (!this.isLive()) {
            return false;
        }

        ErrorCode var1 = this.stream.pauseVideo();
        if (ErrorCode.failed(var1)) {
            this.stopBroadcast();
            String var2 = ErrorCode.getString(var1);
            this.sendErrorMessage(String.format("Error pausing stream: %s\n", var2));
        } else {
            this.method_7161(class_1921.PAUSED);
        }

        return ErrorCode.succeeded(var1);
    }

    public boolean resumeBroadcast() {
        if (!this.isPaused()) {
            return false;
        }

        this.method_7161(class_1921.BROADCASTING);
        return true;
    }

    public boolean method_7164(String var1, long var2, String var4, String var5) {
        ErrorCode var6 = this.stream.sendActionMetaData(this.authToken, var1, var2, var4, var5);
        if (ErrorCode.failed(var6)) {
            String var7 = ErrorCode.getString(var6);
            this.sendErrorMessage(String.format("Error while sending meta data: %s\n", var7));
            return false;
        } else {
            return true;
        }
    }

    protected void method_7161(class_1921 var1) {
        if (var1 != this.field_8250) {
            this.field_8250 = var1;

            try {
                if (this.field_8238 != null) {
                    this.field_8238.method_7190(var1);
                }
            } catch (Exception var3) {
                this.sendErrorMessage(var3.toString());
            }
        }
    }

    public void method_7152() {
        if (this.stream != null && this.running) {
            ErrorCode var1 = this.stream.pollTasks();
            this.wasSuccessful(var1);
            if (this.isTesting()) {
                this.twitchStream.method_7233();
                if (this.twitchStream.isNotBroadcasting()) {
                    this.twitchStream = null;
                    this.method_7161(class_1921.READY_TO_BROADCAST);
                }
            }

            switch (this.field_8250) {
                case AUTHENTICATED:
                    this.method_7161(class_1921.LOGGING_IN);
                    var1 = this.stream.login(this.authToken);
                    if (ErrorCode.failed(var1)) {
                        String var9 = ErrorCode.getString(var1);
                        this.sendErrorMessage(String.format("Error in TTV_Login: %s\n", var9));
                    }
                    break;
                case LOGGED_IN:
                    this.method_7161(class_1921.FINDING_INGEST_SERVER);
                    var1 = this.stream.getIngestServers(this.authToken);
                    if (ErrorCode.failed(var1)) {
                        this.method_7161(class_1921.LOGGED_IN);
                        String var8 = ErrorCode.getString(var1);
                        this.sendErrorMessage(String.format("Error in TTV_GetIngestServers: %s\n", var8));
                    }
                    break;
                case RECEIVED_INGEST_SERVERS:
                    this.method_7161(class_1921.READY_TO_BROADCAST);
                    var1 = this.stream.getUserInfo(this.authToken);
                    if (ErrorCode.failed(var1)) {
                        String var2 = ErrorCode.getString(var1);
                        this.sendErrorMessage(String.format("Error in TTV_GetUserInfo: %s\n", var2));
                    }

                    this.method_7153();
                    var1 = this.stream.getArchivingState(this.authToken);
                    if (ErrorCode.failed(var1)) {
                        String var7 = ErrorCode.getString(var1);
                        this.sendErrorMessage(String.format("Error in TTV_GetArchivingState: %s\n", var7));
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
                    this.method_7153();
            }
        }
    }

    protected void method_7153() {
        long var1 = System.nanoTime();
        long var3 = (var1 - this.field_8261) / 1000000000L;
        if (var3 >= 30L) {
            this.field_8261 = var1;
            ErrorCode var5 = this.stream.getStreamInfo(this.authToken, this.username);
            if (ErrorCode.failed(var5)) {
                String var6 = ErrorCode.getString(var5);
                this.sendErrorMessage(String.format("Error in TTV_GetStreamInfo: %s", var6));
            }
        }
    }

    public TwitchStream getStream() {
        if (!this.isReady() || this.ingestList == null) {
            return null;
        }

        if (this.isTesting()) {
            return null;
        }

        this.twitchStream = new TwitchStream(this.stream, this.ingestList);
        this.twitchStream.init();
        this.method_7161(class_1921.INGEST_TESTING);
        return this.twitchStream;
    }

    protected boolean method_7155() {
        for (int var1 = 0; var1 < 3; var1++) {
            FrameBuffer var2 = this.stream.allocateFrameBuffer(this.videoParams.outputWidth * this.videoParams.outputHeight * 4);
            if (!var2.getIsValid()) {
                this.sendErrorMessage(String.format("Error while allocating frame buffer"));
                return false;
            }

            this.field_8245.add(var2);
            this.field_8246.add(var2);
        }

        return true;
    }

    protected void method_7156() {
        for (int var1 = 0; var1 < this.field_8245.size(); var1++) {
            FrameBuffer var2 = (FrameBuffer)this.field_8245.get(var1);
            var2.free();
        }

        this.field_8246.clear();
        this.field_8245.clear();
    }

    public FrameBuffer method_7157() {
        if (this.field_8246.size() == 0) {
            this.sendErrorMessage(String.format("Out of free buffers, this should never happen"));
            return null;
        } else {
            FrameBuffer var1 = (FrameBuffer)this.field_8246.get(this.field_8246.size() - 1);
            this.field_8246.remove(this.field_8246.size() - 1);
            return var1;
        }
    }

    public void method_7168(FrameBuffer var1) {
        try {
            this.stream.captureFrameBuffer_ReadPixels(var1);
        } catch (Throwable var5) {
            CrashReport var3 = CrashReport.create(var5, "Trying to submit a frame to Twitch");
            CrashReportSection var4 = var3.addElement("Broadcast State");
            var4.add("Last reported errors", Arrays.toString(THREAD_SAFE_BOUND.copyAndGetData()));
            var4.add("Buffer", var1);
            var4.add("Free buffer count", this.field_8246.size());
            var4.add("Capture buffer count", this.field_8245.size());
            throw new CrashException(var3);
        }
    }

    public ErrorCode method_7173(FrameBuffer var1) {
        if (this.isPaused()) {
            this.resumeBroadcast();
        } else if (!this.isLive()) {
            return ErrorCode.TTV_EC_STREAM_NOT_STARTED;
        }

        ErrorCode var2 = this.stream.submitVideoFrame(var1);
        if (var2 != ErrorCode.TTV_EC_SUCCESS) {
            String var3 = ErrorCode.getString(var2);
            if (ErrorCode.succeeded(var2)) {
                this.sendWarnMessage(String.format("Warning in SubmitTexturePointer: %s\n", var3));
            } else {
                this.sendErrorMessage(String.format("Error in SubmitTexturePointer: %s\n", var3));
                this.stopBroadcast();
            }

            if (this.field_8238 != null) {
                this.field_8238.method_7197(var2);
            }
        }

        return var2;
    }

    protected boolean wasSuccessful(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            this.sendErrorMessage(ErrorCode.getString(var1));
            return false;
        } else {
            return true;
        }
    }

    protected void sendErrorMessage(String var1) {
        this.message = var1;
        THREAD_SAFE_BOUND.add("<Error> " + var1);
        LOGGER.error(TwitchAuth.streamMarker, "[Broadcast controller] {}", var1);
    }

    protected void sendWarnMessage(String var1) {
        THREAD_SAFE_BOUND.add("<Warning> " + var1);
        LOGGER.warn(TwitchAuth.streamMarker, "[Broadcast controller] {}", var1);
    }

    public ErrorCode getErrorCode() {
        return this.errorCode;
    }
}

