package net.minecraft.client.twitch;

import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import com.mojang.authlib.properties.Property;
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
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEvent__Action;
import net.minecraft.text.Formatting;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEvent__Action;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.Utils__OS;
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
public class Twitch implements BroadcastController__Listener, TwitchChat__Listener, IngestTester__Listener, TwitchStream {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Marker MARKER = MarkerManager.getMarker("STREAM");
    private final BroadcastController broadcastController;
    private final TwitchChat chat;
    private String channel;
    private final Minecraft minecraft;
    private final Text title = new LiteralText("Twitch");
    private final Map chatUserInfo = Maps.newHashMap();
    private RenderTarget renderTarget;
    private boolean sendMetadata;
    private int targetFps = 30;
    private long f_69817501 = 0L;
    private boolean f_21255720 = false;
    private boolean loggedIn;
    private boolean paused;
    private boolean f_41730112;
    private TwitchStream__ErrorReason errorReason = TwitchStream__ErrorReason.ERROR;
    private static boolean f_13007754;

    public Twitch(Minecraft var1, Property var2) {
        this.minecraft = var1;
        this.broadcastController = new BroadcastController();
        this.chat = new TwitchChat();
        this.broadcastController.setListener(this);
        this.chat.setListener(this);
        this.broadcastController.m_71163364("nmt37qblda36pvonovdkbopzfzw3wlq");
        this.chat.m_10249476("nmt37qblda36pvonovdkbopzfzw3wlq");
        this.title.getStyle().setColor(Formatting.DARK_PURPLE);
        if (var2 != null && !Strings.isNullOrEmpty(var2.getValue()) && GLX.useFramebufferObjects) {
            Twitch__46965782 var3 = new Twitch__46965782(this, "Twitch authenticator", var2);
            var3.setDaemon(true);
            var3.start();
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
        int var1 = this.minecraft.options.streamChatEnabled;
        boolean var2 = this.channel != null && this.chat.isChannelConnected(this.channel);
        boolean var3 = this.chat.getState() == TwitchChat__State.INITIALIZED
            && (this.channel == null || this.chat.getChannelState(this.channel) == TwitchChat__ChannelState.DISCONNECTED);
        if (var1 == 2) {
            if (var2) {
                LOGGER.debug(MARKER, "Disconnecting from twitch chat per user options");
                this.chat.disconnectChannel(this.channel);
            }
        } else if (var1 == 1) {
            if (var3 && this.broadcastController.isLoggedIn()) {
                LOGGER.debug(MARKER, "Connecting to twitch chat per user options");
                this.connectChannel();
            }
        } else if (var1 == 0) {
            if (var2 && !this.isBroadcasting()) {
                LOGGER.debug(MARKER, "Disconnecting from twitch chat as user is no longer streaming");
                this.chat.disconnectChannel(this.channel);
            } else if (var3 && this.isBroadcasting()) {
                LOGGER.debug(MARKER, "Connecting to twitch chat as user is streaming");
                this.connectChannel();
            }
        }

        this.broadcastController.update();
        this.chat.update();
    }

    protected void connectChannel() {
        TwitchChat__State var1 = this.chat.getState();
        String var2 = this.broadcastController.getChannelInfo().name;
        this.channel = var2;
        if (var1 != TwitchChat__State.INITIALIZED) {
            LOGGER.warn("Invalid twitch chat state {}", new Object[]{var1});
        } else if (this.chat.getChannelState(this.channel) == TwitchChat__ChannelState.DISCONNECTED) {
            this.chat.connectChannel(var2);
        } else {
            LOGGER.warn("Invalid twitch chat state {}", new Object[]{var1});
        }
    }

    @Override
    public void submit() {
        if (this.broadcastController.isBroadcasting() && !this.broadcastController.isPaused()) {
            long var1 = System.nanoTime();
            long var3 = 1000000000 / this.targetFps;
            long var5 = var1 - this.f_69817501;
            boolean var7 = var5 >= var3;
            if (var7) {
                FrameBuffer var8 = this.broadcastController.pollFreeBuffer();
                RenderTarget var9 = this.minecraft.getRenderTarget();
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
                float var10 = this.renderTarget.viewWidth;
                float var11 = this.renderTarget.viewHeight;
                float var12 = (float)var9.viewWidth / var9.width;
                float var13 = (float)var9.viewHeight / var9.height;
                var9.bindRead();
                GL11.glTexParameterf(3553, 10241, 9729.0F);
                GL11.glTexParameterf(3553, 10240, 9729.0F);
                Tesselator var14 = Tesselator.getInstance();
                BufferBuilder var15 = var14.getBuffer();
                var15.begin();
                var15.vertex(0.0, var11, 0.0, 0.0, var13);
                var15.vertex(var10, var11, 0.0, var12, var13);
                var15.vertex(var10, 0.0, 0.0, var12, 0.0);
                var15.vertex(0.0, 0.0, 0.0, 0.0, 0.0);
                var14.end();
                var9.unbindRead();
                GlStateManager.popMatrix();
                GlStateManager.matrixMode(5889);
                GlStateManager.popMatrix();
                GlStateManager.matrixMode(5888);
                this.broadcastController.readPixels(var8);
                this.renderTarget.unbindWrite();
                this.broadcastController.submitTexturePointer(var8);
                this.f_69817501 = var1;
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
    public void sendActionMetadata(StreamMetadata var1, long var2) {
        if (this.isBroadcasting() && this.sendMetadata) {
            long var4 = this.broadcastController.getStreamTime();
            if (!this.broadcastController.sendActionMetadata(var1.getName(), var4 + var2, var1.getDescription(), var1.serialize())) {
                LOGGER.warn(MARKER, "Couldn't send stream metadata action at {}: {}", var4 + var2, var1);
            } else {
                LOGGER.debug(MARKER, "Sent stream metadata action at {}: {}", var4 + var2, var1);
            }
        }
    }

    @Override
    public void sendSpanMetadata(StreamMetadata var1, long var2, long var4) {
        if (this.isBroadcasting() && this.sendMetadata) {
            long var6 = this.broadcastController.getStreamTime();
            String var8 = var1.getDescription();
            String var9 = var1.serialize();
            long var10 = this.broadcastController.sendStartSpanMetadata(var1.getName(), var6 + var2, var8, var9);
            if (var10 < 0L) {
                LOGGER.warn(MARKER, "Could not send stream metadata sequence from {} to {}: {}", var6 + var2, var6 + var4, var1);
            } else if (this.broadcastController.sendEndSpanMetadata(var1.getName(), var6 + var4, var10, var8, var9)) {
                LOGGER.debug(MARKER, "Sent stream metadata sequence from {} to {}: {}", var6 + var2, var6 + var4, var1);
            } else {
                LOGGER.warn(MARKER, "Half-sent stream metadata sequence from {} to {}: {}", var6 + var2, var6 + var4, var1);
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
            float var1 = this.minecraft.options.streamSystemVolume;
            boolean var2 = this.paused || var1 <= 0.0F;
            this.broadcastController.setPlaybackVolume(var2 ? 0.0F : var1);
            this.broadcastController.setRecorderVolume(this.m_45342130() ? 0.0F : this.minecraft.options.streamMicVolume);
        }
    }

    @Override
    public void start() {
        GameOptions var1 = this.minecraft.options;
        VideoParams var2 = this.broadcastController
            .getVideoParams(
                m_19819309(var1.streamKbps),
                m_07155626(var1.streamFps),
                m_70909363(var1.streamBytesPerPixel),
                (float)this.minecraft.width / this.minecraft.height
            );
        switch (var1.streamCompression) {
            case 0:
                var2.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_LOW;
                break;
            case 1:
                var2.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_MEDIUM;
                break;
            case 2:
                var2.encodingCpuUsage = EncodingCpuUsage.TTV_ECU_HIGH;
        }

        if (this.renderTarget == null) {
            this.renderTarget = new RenderTarget(var2.outputWidth, var2.outputHeight, false);
        } else {
            this.renderTarget.resize(var2.outputWidth, var2.outputHeight);
        }

        if (var1.streamPreferredServer != null && var1.streamPreferredServer.length() > 0) {
            for (IngestServer var6 : this.getServers()) {
                if (var6.serverUrl.equals(var1.streamPreferredServer)) {
                    this.broadcastController.setDefaultServer(var6);
                    break;
                }
            }
        }

        this.targetFps = var2.targetFps;
        this.sendMetadata = var1.streamSendMetadata;
        this.broadcastController.start(var2);
        LOGGER.info(
            MARKER,
            "Streaming at {}/{} at {} kbps to {}",
            var2.outputWidth,
            var2.outputHeight,
            var2.maxKbps,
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
    public void requestAuthTokenCallback(ErrorCode var1, AuthToken var2) {
    }

    @Override
    public void loginCallback(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            LOGGER.debug(MARKER, "Login attempt successful");
            this.loggedIn = true;
        } else {
            LOGGER.warn(MARKER, "Login attempt unsuccessful: {} (error code {})", ErrorCode.getString(var1), var1.getValue());
            this.loggedIn = false;
        }
    }

    @Override
    public void getGameNameListCallback(ErrorCode var1, GameInfo[] var2) {
    }

    @Override
    public void broadcastStateChanged(BroadcastController__State var1) {
        LOGGER.debug(MARKER, "Broadcast state changed to {}", var1);
        if (var1 == BroadcastController__State.INITIALIZED) {
            this.broadcastController.setStatus(BroadcastController__State.AUTHENTICATED);
        }
    }

    @Override
    public void loggedOut() {
        LOGGER.info(MARKER, "Logged out of twitch");
    }

    @Override
    public void getStreamInfoCallback(StreamInfo var1) {
        LOGGER.debug(MARKER, "Stream info updated; {} viewers on stream ID {}", var1.viewers, var1.streamId);
    }

    @Override
    public void getIngestServersCallback(IngestList var1) {
    }

    @Override
    public void errorSubmittingFrame(ErrorCode var1) {
        LOGGER.warn(MARKER, "Issue submitting frame: {} (Error code {})", ErrorCode.getString(var1), var1.getValue());
        this.minecraft.gui.getChat().addMessage(new LiteralText("Issue streaming frame: " + var1 + " (" + ErrorCode.getString(var1) + ")"), 2);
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
    public void broadcastStartFailed(ErrorCode var1) {
        if (var1 == ErrorCode.TTV_EC_SOUNDFLOWER_NOT_INSTALLED) {
            TranslatableText var2 = new TranslatableText("stream.unavailable.soundflower.chat.link");
            var2.getStyle()
                .setClickEvent(
                    new ClickEvent(
                        ClickEvent__Action.OPEN_URL,
                        "https://help.mojang.com/customer/portal/articles/1374877-configuring-soundflower-for-streaming-on-apple-computers"
                    )
                );
            var2.getStyle().setUnderlined(true);
            TranslatableText var3 = new TranslatableText("stream.unavailable.soundflower.chat", var2);
            var3.getStyle().setColor(Formatting.DARK_RED);
            this.minecraft.gui.getChat().addMessage(var3);
        } else {
            TranslatableText var4 = new TranslatableText("stream.unavailable.unknown.chat", ErrorCode.getString(var1));
            var4.getStyle().setColor(Formatting.DARK_RED);
            this.minecraft.gui.getChat().addMessage(var4);
        }
    }

    @Override
    public void ingestStateChanged(IngestTester var1, IngestTester__State var2) {
        LOGGER.debug(MARKER, "Ingest test state changed to {}", var2);
        if (var2 == IngestTester__State.FINISHED) {
            this.f_21255720 = true;
        }
    }

    public static int m_07155626(float var0) {
        return MathHelper.floor(10.0F + var0 * 50.0F);
    }

    public static int m_19819309(float var0) {
        return MathHelper.floor(230.0F + var0 * 3270.0F);
    }

    public static float m_70909363(float var0) {
        return 0.1F + var0 * 0.1F;
    }

    @Override
    public IngestServer[] getServers() {
        return this.broadcastController.getServers().getServers();
    }

    @Override
    public void startIngestTesting() {
        IngestTester var1 = this.broadcastController.startIngestTesting();
        if (var1 != null) {
            var1.setListener(this);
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
    public void chatInitializationCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            LOGGER.error(MARKER, "Chat failed to initialize");
        }
    }

    @Override
    public void chatShutdownCallback(ErrorCode var1) {
        if (ErrorCode.failed(var1)) {
            LOGGER.error(MARKER, "Chat failed to shutdown");
        }
    }

    @Override
    public void chatStateChanged(TwitchChat__State var1) {
    }

    @Override
    public void m_12574327(String var1, ChatRawMessage[] var2) {
        for (ChatRawMessage var6 : var2) {
            this.m_89866582(var6.userName, var6);
            if (this.m_07153582(var6.modes, var6.subscriptions, this.minecraft.options.streamChatUserFilter)) {
                LiteralText var7 = new LiteralText(var6.userName);
                TranslatableText var8 = new TranslatableText(
                    "chat.stream." + (var6.action ? "emote" : "text"), this.title, var7, Formatting.strip(var6.message)
                );
                if (var6.action) {
                    var8.getStyle().setItalic(true);
                }

                LiteralText var9 = new LiteralText("");
                var9.append(new TranslatableText("stream.userinfo.chatTooltip"));

                for (Text var11 : TwitchUserInfoScreen.m_87876139(var6.modes, var6.subscriptions, null)) {
                    var9.append("\n");
                    var9.append(var11);
                }

                var7.getStyle().setHoverEvent(new HoverEvent(HoverEvent__Action.SHOW_TEXT, var9));
                var7.getStyle().setClickEvent(new ClickEvent(ClickEvent__Action.TWITCH_USER_INFO, var6.userName));
                this.minecraft.gui.getChat().addMessage(var8);
            }
        }
    }

    @Override
    public void m_36439368(String var1, ChatTokenizedMessage[] var2) {
    }

    private void m_89866582(String var1, ChatRawMessage var2) {
        ChatUserInfo var3 = (ChatUserInfo)this.chatUserInfo.get(var1);
        if (var3 == null) {
            var3 = new ChatUserInfo();
            var3.displayName = var1;
            this.chatUserInfo.put(var1, var3);
        }

        var3.subscriptions = var2.subscriptions;
        var3.modes = var2.modes;
        var3.nameColorARGB = var2.nameColorARGB;
    }

    private boolean m_07153582(Set var1, Set var2, int var3) {
        if (var1.contains(ChatUserMode.TTV_CHAT_USERMODE_BANNED)) {
            return false;
        } else if (var1.contains(ChatUserMode.TTV_CHAT_USERMODE_ADMINSTRATOR)) {
            return true;
        } else if (var1.contains(ChatUserMode.TTV_CHAT_USERMODE_MODERATOR)) {
            return true;
        } else if (var1.contains(ChatUserMode.TTV_CHAT_USERMODE_STAFF)) {
            return true;
        } else if (var3 == 0) {
            return true;
        } else {
            return var3 == 1 ? var2.contains(ChatUserSubscription.TTV_CHAT_USERSUB_SUBSCRIBER) : false;
        }
    }

    @Override
    public void chatChannelUserChangeCallback(String var1, ChatUserInfo[] var2, ChatUserInfo[] var3, ChatUserInfo[] var4) {
        for (ChatUserInfo var8 : var3) {
            this.chatUserInfo.remove(var8.displayName);
        }

        for (ChatUserInfo var15 : var4) {
            this.chatUserInfo.put(var15.displayName, var15);
        }

        for (ChatUserInfo var16 : var2) {
            this.chatUserInfo.put(var16.displayName, var16);
        }
    }

    @Override
    public void joinedChannel(String var1) {
        LOGGER.debug(MARKER, "Chat connected");
    }

    @Override
    public void leftChannel(String var1) {
        LOGGER.debug(MARKER, "Chat disconnected");
        this.chatUserInfo.clear();
    }

    @Override
    public void chatCleared(String var1, String var2) {
    }

    @Override
    public void prepareChatEmoticonDataCallback() {
    }

    @Override
    public void m_38405326() {
    }

    @Override
    public void m_08632131(String var1) {
    }

    @Override
    public void m_08272028(String var1) {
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
    public ChatUserInfo m_98822256(String var1) {
        return (ChatUserInfo)this.chatUserInfo.get(var1);
    }

    @Override
    public void m_60493283(String var1) {
        this.chat.m_24166999(this.channel, var1);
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
    public void m_81426620(boolean var1) {
        this.f_41730112 = var1;
        this.updateVolume();
    }

    @Override
    public boolean m_45342130() {
        boolean var1 = this.minecraft.options.streamMicToggleBehavior == 1;
        return this.paused || this.minecraft.options.streamMicVolume <= 0.0F || var1 != this.f_41730112;
    }

    @Override
    public TwitchStream__ErrorReason getErrorReason() {
        return this.errorReason;
    }

    static {
        try {
            if (Utils.getOS() == Utils__OS.WINDOWS) {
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
        } catch (Throwable var1) {
            f_13007754 = false;
        }
    }
}

