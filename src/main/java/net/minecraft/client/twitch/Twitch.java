package net.minecraft.client.twitch;

import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.TwitchUserInfoScreen;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.lwjgl.opengl.GL11;
import tv.twitch.AuthToken;
import tv.twitch.ErrorCode;
import tv.twitch.broadcast.EncodingCpuUsage;
import tv.twitch.broadcast.FrameBuffer;
import tv.twitch.broadcast.GameInfo;
import tv.twitch.broadcast.IngestList;
import tv.twitch.broadcast.IngestServer;
import tv.twitch.broadcast.StreamInfo;
import tv.twitch.broadcast.VideoParams;
import tv.twitch.chat.ChatRawMessage;
import tv.twitch.chat.ChatTokenizedMessage;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.ChatUserMode;
import tv.twitch.chat.ChatUserSubscription;

@Environment(EnvType.CLIENT)
public class Twitch implements BroadcastController.Listener, TwitchChat.Listener, IngestTester.Listener, TwitchStream {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Marker MARKER = MarkerManager.getMarker("STREAM");
    private final BroadcastController broadcastController;
    private final TwitchChat chat;
    private String channel;
    private final Minecraft minecraft;
    private final Text title = new LiteralText("Twitch");
    private final Map<String, ChatUserInfo> chatUserInfo = Maps.newHashMap();
    private RenderTarget renderTarget;
    private boolean sendMetadata;
    private int targetFps = 30;
    private long f_69817501 = 0L;
    private boolean f_21255720 = false;
    private boolean loggedIn;
    private boolean paused;
    private boolean f_41730112;
    private TwitchStream.ErrorReason errorReason = TwitchStream.ErrorReason.ERROR;
    private static boolean f_13007754;

    public Twitch(Minecraft minecraft, final Property property) {
        this.minecraft = minecraft;
        this.broadcastController = new BroadcastController();
        this.chat = new TwitchChat();
        this.broadcastController.setListener(this);
        this.chat.setListener(this);
        this.broadcastController.m_71163364("nmt37qblda36pvonovdkbopzfzw3wlq");
        this.chat.m_10249476("nmt37qblda36pvonovdkbopzfzw3wlq");
        this.title.getStyle().setColor(Formatting.DARK_PURPLE);
        if (property != null && !Strings.isNullOrEmpty(property.getValue()) && GLX.useFramebufferObjects) {
            Thread thread = new Thread("Twitch authenticator") {
                @Override
                public void run() {
                    try {
                        URL uRL = new URL("https://api.twitch.tv/kraken?oauth_token=" + URLEncoder.encode(property.getValue(), "UTF-8"));
                        String string = HttpUtil.getUrlContents(uRL);
                        JsonObject jsonObject = JsonUtils.asJsonObject(new JsonParser().parse(string), "Response");
                        JsonObject jsonObject2 = JsonUtils.getJsonObject(jsonObject, "token");
                        if (JsonUtils.getBoolean(jsonObject2, "valid")) {
                            String string2 = JsonUtils.getString(jsonObject2, "user_name");
                            Twitch.LOGGER.debug(Twitch.MARKER, "Authenticated with twitch; username is {}", string2);
                            AuthToken authToken = new AuthToken();
                            authToken.data = property.getValue();
                            Twitch.this.broadcastController.authenticate(string2, authToken);
                            Twitch.this.chat.setUserName(string2);
                            Twitch.this.chat.setAuthToken(authToken);
                            Runtime.getRuntime().addShutdownHook(new Thread("Twitch shutdown hook") {
                                @Override
                                public void run() {
                                    Twitch.this.shutdown();
                                }
                            });
                            Twitch.this.broadcastController.m_92086586();
                            Twitch.this.chat.m_11239587();
                        } else {
                            Twitch.this.errorReason = TwitchStream.ErrorReason.INVALID_TOKEN;
                            Twitch.LOGGER.error(Twitch.MARKER, "Given twitch access token is invalid");
                        }
                    } catch (IOException iOException) {
                        Twitch.this.errorReason = TwitchStream.ErrorReason.ERROR;
                        Twitch.LOGGER.error(Twitch.MARKER, "Could not authenticate with twitch", iOException);
                    }
                }
            };
            thread.setDaemon(true);
            thread.start();
        }
    }

    @Override
    public void shutdown() {
        LOGGER.debug(MARKER, "Shutdown streaming");
        this.broadcastController.shutdown();
        this.chat.shutdown();
    }

    @Override
    public void update() {
        int i = this.minecraft.options.streamChatEnabled;
        boolean bl = this.channel != null && this.chat.isChannelConnected(this.channel);
        boolean bl2 = this.chat.getState() == TwitchChat.State.INITIALIZED
            && (this.channel == null || this.chat.getChannelState(this.channel) == TwitchChat.ChannelState.DISCONNECTED);
        if (i == 2) {
            if (bl) {
                LOGGER.debug(MARKER, "Disconnecting from twitch chat per user options");
                this.chat.disconnectChannel(this.channel);
            }
        } else if (i == 1) {
            if (bl2 && this.broadcastController.isLoggedIn()) {
                LOGGER.debug(MARKER, "Connecting to twitch chat per user options");
                this.connectChannel();
            }
        } else if (i == 0) {
            if (bl && !this.isBroadcasting()) {
                LOGGER.debug(MARKER, "Disconnecting from twitch chat as user is no longer streaming");
                this.chat.disconnectChannel(this.channel);
            } else if (bl2 && this.isBroadcasting()) {
                LOGGER.debug(MARKER, "Connecting to twitch chat as user is streaming");
                this.connectChannel();
            }
        }

        this.broadcastController.update();
        this.chat.update();
    }

    protected void connectChannel() {
        TwitchChat.State state = this.chat.getState();
        String string = this.broadcastController.getChannelInfo().name;
        this.channel = string;
        if (state != TwitchChat.State.INITIALIZED) {
            LOGGER.warn("Invalid twitch chat state {}", new Object[]{state});
        } else if (this.chat.getChannelState(this.channel) == TwitchChat.ChannelState.DISCONNECTED) {
            this.chat.connectChannel(string);
        } else {
            LOGGER.warn("Invalid twitch chat state {}", new Object[]{state});
        }
    }

    @Override
    public void submit() {
        if (this.broadcastController.isBroadcasting() && !this.broadcastController.isPaused()) {
            long l = System.nanoTime();
            long m = 1000000000 / this.targetFps;
            long n = l - this.f_69817501;
            boolean bl = n >= m;
            if (bl) {
                FrameBuffer frameBuffer = this.broadcastController.pollFreeBuffer();
                RenderTarget renderTarget = this.minecraft.getRenderTarget();
                this.renderTarget.bindWrite(true);
                GlStateManager.matrixMode(5889);
                GlStateManager.pushMatrix();
                GlStateManager.loadIdentity();
                GlStateManager.ortho(0.0, this.renderTarget.viewWidth, this.renderTarget.viewHeight, 0.0, 1000.0, 3000.0);
                GlStateManager.matrixMode(5888);
                GlStateManager.pushMatrix();
                GlStateManager.loadIdentity();
                GlStateManager.translatef(0.0F, 0.0F, -2000.0F);
                GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                GlStateManager.viewport(0, 0, this.renderTarget.viewWidth, this.renderTarget.viewHeight);
                GlStateManager.enableTexture();
                GlStateManager.disableAlphaTest();
                GlStateManager.disableBlend();
                float f = this.renderTarget.viewWidth;
                float g = this.renderTarget.viewHeight;
                float h = (float)renderTarget.viewWidth / renderTarget.width;
                float i = (float)renderTarget.viewHeight / renderTarget.height;
                renderTarget.bindRead();
                GL11.glTexParameterf(3553, 10241, 9729.0F);
                GL11.glTexParameterf(3553, 10240, 9729.0F);
                Tesselator tesselator = Tesselator.getInstance();
                BufferBuilder bufferBuilder = tesselator.getBuffer();
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX);
                bufferBuilder.vertex(0.0, g, 0.0).texture(0.0, i).nextVertex();
                bufferBuilder.vertex(f, g, 0.0).texture(h, i).nextVertex();
                bufferBuilder.vertex(f, 0.0, 0.0).texture(h, 0.0).nextVertex();
                bufferBuilder.vertex(0.0, 0.0, 0.0).texture(0.0, 0.0).nextVertex();
                tesselator.end();
                renderTarget.unbindRead();
                GlStateManager.popMatrix();
                GlStateManager.matrixMode(5889);
                GlStateManager.popMatrix();
                GlStateManager.matrixMode(5888);
                this.broadcastController.readPixels(frameBuffer);
                this.renderTarget.unbindWrite();
                this.broadcastController.submitTexturePointer(frameBuffer);
                this.f_69817501 = l;
            }
        }
    }

    @Override
    public boolean canBroadcast() {
        return this.broadcastController.isLoggedIn();
    }

    @Override
    public boolean isReadyToBroadcast() {
        return this.broadcastController.isReadyToBroadcast();
    }

    @Override
    public boolean isBroadcasting() {
        return this.broadcastController.isBroadcasting();
    }

    @Override
    public void sendActionMetadata(StreamMetadata streamMetadata, long l) {
        if (this.isBroadcasting() && this.sendMetadata) {
            long m = this.broadcastController.getStreamTime();
            if (!this.broadcastController.sendActionMetadata(streamMetadata.getName(), m + l, streamMetadata.getDescription(), streamMetadata.serialize())) {
                LOGGER.warn(MARKER, "Couldn't send stream metadata action at {}: {}", m + l, streamMetadata);
            } else {
                LOGGER.debug(MARKER, "Sent stream metadata action at {}: {}", m + l, streamMetadata);
            }
        }
    }

    @Override
    public void sendSpanMetadata(StreamMetadata streamMetadata, long l, long m) {
        if (this.isBroadcasting() && this.sendMetadata) {
            long n = this.broadcastController.getStreamTime();
            String string = streamMetadata.getDescription();
            String string2 = streamMetadata.serialize();
            long o = this.broadcastController.sendStartSpanMetadata(streamMetadata.getName(), n + l, string, string2);
            if (o < 0L) {
                LOGGER.warn(MARKER, "Could not send stream metadata sequence from {} to {}: {}", n + l, n + m, streamMetadata);
            } else if (this.broadcastController.sendEndSpanMetadata(streamMetadata.getName(), n + m, o, string, string2)) {
                LOGGER.debug(MARKER, "Sent stream metadata sequence from {} to {}: {}", n + l, n + m, streamMetadata);
            } else {
                LOGGER.warn(MARKER, "Half-sent stream metadata sequence from {} to {}: {}", n + l, n + m, streamMetadata);
            }
        }
    }

    @Override
    public boolean isPaused() {
        return this.broadcastController.isPaused();
    }

    @Override
    public void runCommercial() {
        if (this.broadcastController.runCommercial()) {
            LOGGER.debug(MARKER, "Requested commercial from Twitch");
        } else {
            LOGGER.warn(MARKER, "Could not request commercial from Twitch");
        }
    }

    @Override
    public void pause() {
        this.broadcastController.pause();
        this.paused = true;
        this.updateVolume();
    }

    @Override
    public void resume() {
        this.broadcastController.resume();
        this.paused = false;
        this.updateVolume();
    }

    @Override
    public void updateVolume() {
        if (this.isBroadcasting()) {
            float f = this.minecraft.options.streamSystemVolume;
            boolean bl = this.paused || f <= 0.0F;
            this.broadcastController.setPlaybackVolume(bl ? 0.0F : f);
            this.broadcastController.setRecorderVolume(this.m_45342130() ? 0.0F : this.minecraft.options.streamMicVolume);
        }
    }

    @Override
    public void start() {
        GameOptions gameOptions = this.minecraft.options;
        VideoParams videoParams = this.broadcastController
            .getVideoParams(
                m_19819309(gameOptions.streamKbps),
                m_07155626(gameOptions.streamFps),
                m_70909363(gameOptions.streamBytesPerPixel),
                (float)this.minecraft.width / this.minecraft.height
            );
        switch (gameOptions.streamCompression) {
            case 0:
                videoParams.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_LOW;
                break;
            case 1:
                videoParams.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_MEDIUM;
                break;
            case 2:
                videoParams.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
        }

        if (this.renderTarget == null) {
            this.renderTarget = new RenderTarget(videoParams.outputWidth, videoParams.outputHeight, false);
        } else {
            this.renderTarget.resize(videoParams.outputWidth, videoParams.outputHeight);
        }

        if (gameOptions.streamPreferredServer != null && gameOptions.streamPreferredServer.length() > 0) {
            for (IngestServer ingestServer : this.getServers()) {
                if (ingestServer.serverUrl.equals(gameOptions.streamPreferredServer)) {
                    this.broadcastController.setDefaultServer(ingestServer);
                    break;
                }
            }
        }

        this.targetFps = videoParams.targetFps;
        this.sendMetadata = gameOptions.streamSendMetadata;
        this.broadcastController.start(videoParams);
        LOGGER.info(
            MARKER,
            "Streaming at {}/{} at {} kbps to {}",
            videoParams.outputWidth,
            videoParams.outputHeight,
            videoParams.maxKbps,
            this.broadcastController.getDefaultServer().serverUrl
        );
        this.broadcastController.setStreamInfo(null, "Minecraft", null);
    }

    @Override
    public void stop() {
        if (this.broadcastController.stop()) {
            LOGGER.info(MARKER, "Stopped streaming to Twitch");
        } else {
            LOGGER.warn(MARKER, "Could not stop streaming to Twitch");
        }
    }

    @Override
    public void requestAuthTokenCallback(ErrorCode errorCode, AuthToken authToken) {
    }

    @Override
    public void loginCallback(ErrorCode errorCode) {
        if (ErrorCode.succeeded(errorCode)) {
            LOGGER.debug(MARKER, "Login attempt successful");
            this.loggedIn = true;
        } else {
            LOGGER.warn(MARKER, "Login attempt unsuccessful: {} (error code {})", ErrorCode.getString(errorCode), errorCode.getValue());
            this.loggedIn = false;
        }
    }

    @Override
    public void getGameNameListCallback(ErrorCode errorCode, GameInfo[] gameInfos) {
    }

    @Override
    public void broadcastStateChanged(BroadcastController.State state) {
        LOGGER.debug(MARKER, "Broadcast state changed to {}", state);
        if (state == BroadcastController.State.INITIALIZED) {
            this.broadcastController.setStatus(BroadcastController.State.AUTHENTICATED);
        }
    }

    @Override
    public void loggedOut() {
        LOGGER.info(MARKER, "Logged out of twitch");
    }

    @Override
    public void getStreamInfoCallback(StreamInfo streamInfo) {
        LOGGER.debug(MARKER, "Stream info updated; {} viewers on stream ID {}", streamInfo.viewers, streamInfo.streamId);
    }

    @Override
    public void getIngestServersCallback(IngestList ingestList) {
    }

    @Override
    public void errorSubmittingFrame(ErrorCode errorCode) {
        LOGGER.warn(MARKER, "Issue submitting frame: {} (Error code {})", ErrorCode.getString(errorCode), errorCode.getValue());
        this.minecraft.gui.getChat().addMessage(new LiteralText("Issue streaming frame: " + errorCode + " (" + ErrorCode.getString(errorCode) + ")"), 2);
    }

    @Override
    public void broadcastStartCallback() {
        this.updateVolume();
        LOGGER.info(MARKER, "Broadcast to Twitch has started");
    }

    @Override
    public void broadcastStopCallback() {
        LOGGER.info(MARKER, "Broadcast to Twitch has stopped");
    }

    @Override
    public void broadcastStartFailed(ErrorCode errorCode) {
        if (errorCode == ErrorCode.TTV_EC_SOUNDFLOWER_NOT_INSTALLED) {
            Text text = new TranslatableText("stream.unavailable.soundflower.chat.link");
            text.getStyle()
                .setClickEvent(
                    new ClickEvent(
                        ClickEvent.Action.OPEN_URL,
                        "https://help.mojang.com/customer/portal/articles/1374877-configuring-soundflower-for-streaming-on-apple-computers"
                    )
                );
            text.getStyle().setUnderlined(true);
            Text text2 = new TranslatableText("stream.unavailable.soundflower.chat", text);
            text2.getStyle().setColor(Formatting.DARK_RED);
            this.minecraft.gui.getChat().addMessage(text2);
        } else {
            Text text3 = new TranslatableText("stream.unavailable.unknown.chat", ErrorCode.getString(errorCode));
            text3.getStyle().setColor(Formatting.DARK_RED);
            this.minecraft.gui.getChat().addMessage(text3);
        }
    }

    @Override
    public void ingestStateChanged(IngestTester ingestTester, IngestTester.State state) {
        LOGGER.debug(MARKER, "Ingest test state changed to {}", state);
        if (state == IngestTester.State.FINISHED) {
            this.f_21255720 = true;
        }
    }

    public static int m_07155626(float f) {
        return MathHelper.floor(10.0F + f * 50.0F);
    }

    public static int m_19819309(float f) {
        return MathHelper.floor(230.0F + f * 3270.0F);
    }

    public static float m_70909363(float f) {
        return 0.1F + f * 0.1F;
    }

    @Override
    public IngestServer[] getServers() {
        return this.broadcastController.getServers().getServers();
    }

    @Override
    public void startIngestTesting() {
        IngestTester ingestTester = this.broadcastController.startIngestTesting();
        if (ingestTester != null) {
            ingestTester.setListener(this);
        }
    }

    @Override
    public IngestTester getIngestTester() {
        return this.broadcastController.getIngestTester();
    }

    @Override
    public boolean isIngestTesting() {
        return this.broadcastController.isIngestTesting();
    }

    @Override
    public int getViewerCount() {
        return this.isBroadcasting() ? this.broadcastController.getStreamInfo().viewers : 0;
    }

    @Override
    public void chatInitializationCallback(ErrorCode errorCode) {
        if (ErrorCode.failed(errorCode)) {
            LOGGER.error(MARKER, "Chat failed to initialize");
        }
    }

    @Override
    public void chatShutdownCallback(ErrorCode errorCode) {
        if (ErrorCode.failed(errorCode)) {
            LOGGER.error(MARKER, "Chat failed to shutdown");
        }
    }

    @Override
    public void chatStateChanged(TwitchChat.State state) {
    }

    @Override
    public void m_12574327(String string, ChatRawMessage[] chatRawMessages) {
        for (ChatRawMessage chatRawMessage : chatRawMessages) {
            this.m_89866582(chatRawMessage.userName, chatRawMessage);
            if (this.m_07153582(chatRawMessage.modes, chatRawMessage.subscriptions, this.minecraft.options.streamChatUserFilter)) {
                Text text = new LiteralText(chatRawMessage.userName);
                Text text2 = new TranslatableText(
                    "chat.stream." + (chatRawMessage.action ? "emote" : "text"), this.title, text, Formatting.strip(chatRawMessage.message)
                );
                if (chatRawMessage.action) {
                    text2.getStyle().setItalic(true);
                }

                Text text3 = new LiteralText("");
                text3.append(new TranslatableText("stream.userinfo.chatTooltip"));

                for (Text text4 : TwitchUserInfoScreen.m_87876139(chatRawMessage.modes, chatRawMessage.subscriptions, null)) {
                    text3.append("\n");
                    text3.append(text4);
                }

                text.getStyle().setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, text3));
                text.getStyle().setClickEvent(new ClickEvent(ClickEvent.Action.TWITCH_USER_INFO, chatRawMessage.userName));
                this.minecraft.gui.getChat().addMessage(text2);
            }
        }
    }

    @Override
    public void m_36439368(String string, ChatTokenizedMessage[] chatTokenizedMessages) {
    }

    private void m_89866582(String string, ChatRawMessage chatRawMessage) {
        ChatUserInfo chatUserInfo = this.chatUserInfo.get(string);
        if (chatUserInfo == null) {
            chatUserInfo = new ChatUserInfo();
            chatUserInfo.displayName = string;
            this.chatUserInfo.put(string, chatUserInfo);
        }

        chatUserInfo.subscriptions = chatRawMessage.subscriptions;
        chatUserInfo.modes = chatRawMessage.modes;
        chatUserInfo.nameColorARGB = chatRawMessage.nameColorARGB;
    }

    private boolean m_07153582(Set<ChatUserMode> set, Set<ChatUserSubscription> set2, int i) {
        if (set.contains(ChatUserMode.TTV_CHAT_USERMODE_BANNED)) {
            return false;
        } else if (set.contains(ChatUserMode.TTV_CHAT_USERMODE_ADMINSTRATOR)) {
            return true;
        } else if (set.contains(ChatUserMode.TTV_CHAT_USERMODE_MODERATOR)) {
            return true;
        } else if (set.contains(ChatUserMode.TTV_CHAT_USERMODE_STAFF)) {
            return true;
        } else if (i == 0) {
            return true;
        } else {
            return i == 1 ? set2.contains(ChatUserSubscription.TTV_CHAT_USERSUB_SUBSCRIBER) : false;
        }
    }

    @Override
    public void chatChannelUserChangeCallback(String string, ChatUserInfo[] chatUserInfos, ChatUserInfo[] chatUserInfos2, ChatUserInfo[] chatUserInfos3) {
        for (ChatUserInfo chatUserInfo : chatUserInfos2) {
            this.chatUserInfo.remove(chatUserInfo.displayName);
        }

        for (ChatUserInfo chatUserInfo2 : chatUserInfos3) {
            this.chatUserInfo.put(chatUserInfo2.displayName, chatUserInfo2);
        }

        for (ChatUserInfo chatUserInfo3 : chatUserInfos) {
            this.chatUserInfo.put(chatUserInfo3.displayName, chatUserInfo3);
        }
    }

    @Override
    public void joinedChannel(String string) {
        LOGGER.debug(MARKER, "Chat connected");
    }

    @Override
    public void leftChannel(String string) {
        LOGGER.debug(MARKER, "Chat disconnected");
        this.chatUserInfo.clear();
    }

    @Override
    public void chatCleared(String string, String string2) {
    }

    @Override
    public void prepareChatEmoticonDataCallback() {
    }

    @Override
    public void m_38405326() {
    }

    @Override
    public void m_08632131(String string) {
    }

    @Override
    public void m_08272028(String string) {
    }

    @Override
    public boolean m_78750311() {
        return this.channel != null && this.channel.equals(this.broadcastController.getChannelInfo().name);
    }

    @Override
    public String getChannel() {
        return this.channel;
    }

    @Override
    public ChatUserInfo m_98822256(String string) {
        return this.chatUserInfo.get(string);
    }

    @Override
    public void m_60493283(String string) {
        this.chat.m_24166999(this.channel, string);
    }

    @Override
    public boolean m_47846141() {
        return f_13007754 && this.broadcastController.isAuthenticated();
    }

    @Override
    public ErrorCode m_95287937() {
        return !f_13007754 ? ErrorCode.TTV_EC_OS_TOO_OLD : this.broadcastController.getInitializationError();
    }

    @Override
    public boolean isLoggedIn() {
        return this.loggedIn;
    }

    @Override
    public void m_81426620(boolean bl) {
        this.f_41730112 = bl;
        this.updateVolume();
    }

    @Override
    public boolean m_45342130() {
        boolean bl = this.minecraft.options.streamMicToggleBehavior == 1;
        return this.paused || this.minecraft.options.streamMicVolume <= 0.0F || bl != this.f_41730112;
    }

    @Override
    public TwitchStream.ErrorReason getErrorReason() {
        return this.errorReason;
    }

    static {
        try {
            if (Utils.getOS() == Utils.OS.WINDOWS) {
                System.loadLibrary("avutil-ttv-51");
                System.loadLibrary("swresample-ttv-0");
                System.loadLibrary("libmp3lame-ttv");
                if (System.getProperty("os.arch").contains("64")) {
                    System.loadLibrary("libmfxsw64");
                } else {
                    System.loadLibrary("libmfxsw32");
                }
            }

            f_13007754 = true;
        } catch (Throwable throwable) {
            f_13007754 = false;
        }
    }
}

