package net.minecraft.client.twitch;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GLX;
import java.util.HashSet;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_1921;
import net.minecraft.client.class_1922;
import net.minecraft.client.class_1925;
import net.minecraft.client.class_1926;
import net.minecraft.client.class_1929;
import net.minecraft.client.class_1930;
import net.minecraft.client.class_1932;
import net.minecraft.client.class_1934;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.screen.StreamUtilitiesScreen;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.util.OperatingSystem;
import net.minecraft.client.util.TwitchStreamProvider;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEventAction;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.HoverEventAction;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import org.apache.logging.log4j.core.helpers.Strings;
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
import tv.twitch.chat.ChatMessage;
import tv.twitch.chat.ChatUserInfo;
import tv.twitch.chat.ChatUserMode;
import tv.twitch.chat.ChatUserSubscription;

@Environment(EnvType.CLIENT)
public class TwitchAuth implements class_1922, class_1926, class_1929, TwitchStreamProvider {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Marker streamMarker = MarkerManager.getMarker("STREAM");
    private final StreamController streamController;
    private final Twitch twitch;
    private final MinecraftClient client;
    private final Text twitchText = new LiteralText("Twitch");
    private final Map twitchChat = Maps.newHashMap();
    private Framebuffer framebuffer;
    private boolean streamSendMetadata;
    private int targetFps = 30;
    private long field_8351 = 0L;
    private boolean streamFinished = false;
    private boolean loggedIn;
    private boolean paused;
    private boolean micEnabled;
    private class_1932 field_8356;
    private static boolean initialized;

    public TwitchAuth(MinecraftClient var1, String var2) {
        this.client = var1;
        this.streamController = new StreamController();
        this.twitch = new Twitch();
        this.streamController.method_7162(this);
        this.twitch.method_7200(this);
        this.streamController.setClientId("nmt37qblda36pvonovdkbopzfzw3wlq");
        this.twitch.setClientId("nmt37qblda36pvonovdkbopzfzw3wlq");
        this.twitchText.getStyle().setFormatting(Formatting.DARK_PURPLE);
        if (Strings.isNotEmpty(var2) && GLX.advanced) {
            class_1934 var3 = new class_1934(this, "Twitch authenticator", var2);
            var3.setDaemon(true);
            var3.start();
        }
    }

    @Override
    public void stop() {
        LOGGER.debug(streamMarker, "Shutdown streaming");
        this.streamController.shutdown();
        this.twitch.stopChat();
    }

    @Override
    public void update() {
        int var1 = this.client.options.streamChatEnabled;
        class_1925 var2 = this.twitch.method_7209();
        if (var1 == 2) {
            if (var2 == class_1925.CONNECTED) {
                LOGGER.debug(streamMarker, "Disconnecting from twitch chat per user options");
                this.twitch.method_7210();
            }
        } else if (var1 == 1) {
            if ((var2 == class_1925.DISCONNECTED || var2 == class_1925.UNINITIALIZED) && this.streamController.isLoginSuccessful()) {
                LOGGER.debug(streamMarker, "Connecting to twitch chat per user options");
                this.method_7269();
            }
        } else if (var1 == 0) {
            if ((var2 == class_1925.DISCONNECTED || var2 == class_1925.UNINITIALIZED) && this.isLive()) {
                LOGGER.debug(streamMarker, "Connecting to twitch chat as user is streaming");
                this.method_7269();
            } else if (var2 == class_1925.CONNECTED && !this.isLive()) {
                LOGGER.debug(streamMarker, "Disconnecting from twitch chat as user is no longer streaming");
                this.twitch.method_7210();
            }
        }

        this.streamController.method_7152();
        this.twitch.flushChatEvents();
    }

    protected void method_7269() {
        class_1925 var1 = this.twitch.method_7209();
        String var2 = this.streamController.getChannelInfo().name;
        if (var1 == class_1925.UNINITIALIZED) {
            this.twitch.method_7206(var2);
            this.twitch.field_8280 = var2;
        } else if (var1 == class_1925.DISCONNECTED) {
            this.twitch.method_7205(var2);
        } else {
            LOGGER.warn("Invalid twitch chat state {}", new Object[]{var1});
        }
    }

    @Override
    public void submit() {
        if (this.streamController.isLive() && !this.streamController.isPaused()) {
            long var1 = System.nanoTime();
            long var3 = 1000000000 / this.targetFps;
            long var5 = var1 - this.field_8351;
            boolean var7 = var5 >= var3;
            if (var7) {
                FrameBuffer var8 = this.streamController.method_7157();
                Framebuffer var9 = this.client.getFramebuffer();
                this.framebuffer.bind(true);
                GL11.glMatrixMode(5889);
                GL11.glPushMatrix();
                GL11.glLoadIdentity();
                GL11.glOrtho(0.0, this.framebuffer.viewportWidth, this.framebuffer.viewportHeight, 0.0, 1000.0, 3000.0);
                GL11.glMatrixMode(5888);
                GL11.glPushMatrix();
                GL11.glLoadIdentity();
                GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glViewport(0, 0, this.framebuffer.viewportWidth, this.framebuffer.viewportHeight);
                GL11.glEnable(3553);
                GL11.glDisable(3008);
                GL11.glDisable(3042);
                float var10 = this.framebuffer.viewportWidth;
                float var11 = this.framebuffer.viewportHeight;
                float var12 = (float)var9.viewportWidth / var9.textureWidth;
                float var13 = (float)var9.viewportHeight / var9.textureHeight;
                var9.beginRead();
                GL11.glTexParameterf(3553, 10241, 9729.0F);
                GL11.glTexParameterf(3553, 10240, 9729.0F);
                Tessellator var14 = Tessellator.INSTANCE;
                var14.begin();
                var14.vertex(0.0, var11, 0.0, 0.0, var13);
                var14.vertex(var10, var11, 0.0, var12, var13);
                var14.vertex(var10, 0.0, 0.0, var12, 0.0);
                var14.vertex(0.0, 0.0, 0.0, 0.0, 0.0);
                var14.end();
                var9.endRead();
                GL11.glPopMatrix();
                GL11.glMatrixMode(5889);
                GL11.glPopMatrix();
                GL11.glMatrixMode(5888);
                this.streamController.method_7168(var8);
                this.framebuffer.unbind();
                this.streamController.method_7173(var8);
                this.field_8351 = var1;
            }
        }
    }

    @Override
    public boolean isLoginSuccessful() {
        return this.streamController.isLoginSuccessful();
    }

    @Override
    public boolean isReady() {
        return this.streamController.isReady();
    }

    @Override
    public boolean isLive() {
        return this.streamController.isLive();
    }

    @Override
    public void method_7248(StreamMetadata var1, long var2) {
        if (this.isLive() && this.streamSendMetadata) {
            long var4 = this.streamController.getStreamTime();
            if (!this.streamController.method_7164(var1.getName(), var4 + var2, var1.getDescription(), var1.toJson())) {
                LOGGER.warn(streamMarker, "Couldn't send stream metadata action at {}: {}", var4 + var2, var1);
            } else {
                LOGGER.debug(streamMarker, "Sent stream metadata action at {}: {}", var4 + var2, var1);
            }
        }
    }

    @Override
    public boolean isPaused() {
        return this.streamController.isPaused();
    }

    @Override
    public void requestCommercial() {
        if (this.streamController.requestCommercial()) {
            LOGGER.debug(streamMarker, "Requested commercial from Twitch");
        } else {
            LOGGER.warn(streamMarker, "Could not request commercial from Twitch");
        }
    }

    @Override
    public void pauseBroadcast() {
        this.streamController.pauseBroadcast();
        this.paused = true;
        this.setStreamVolume();
    }

    @Override
    public void resumeBroadcast() {
        this.streamController.resumeBroadcast();
        this.paused = false;
        this.setStreamVolume();
    }

    @Override
    public void setStreamVolume() {
        if (this.isLive()) {
            float var1 = this.client.options.streamSystemVolume;
            boolean var2 = this.paused || var1 <= 0.0F;
            this.streamController.setPlaybackVolume(var2 ? 0.0F : var1);
            this.streamController.setRecorderVolume(this.isMuted() ? 0.0F : this.client.options.streamMicVolume);
        }
    }

    @Override
    public void initializeStreamProperties() {
        GameOptions var1 = this.client.options;
        VideoParams var2 = this.streamController
            .setProperties(
                setStreamBitrate(var1.streamKbps),
                setStreamFps(var1.streamFps),
                setStreamBytesPerPixel(var1.streamBytesPerPixel),
                (float)this.client.width / this.client.height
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

        if (this.framebuffer == null) {
            this.framebuffer = new Framebuffer(var2.outputWidth, var2.outputHeight, false);
        } else {
            this.framebuffer.resize(var2.outputWidth, var2.outputHeight);
        }

        if (var1.currentTexturePackName != null && var1.currentTexturePackName.length() > 0) {
            for (IngestServer var6 : this.getIngestServers()) {
                if (var6.serverUrl.equals(var1.currentTexturePackName)) {
                    this.streamController.setIngestServer(var6);
                    break;
                }
            }
        }

        this.targetFps = var2.targetFps;
        this.streamSendMetadata = var1.streamSendMetadata;
        this.streamController.setVideoParams(var2);
        LOGGER.info(
            streamMarker,
            "Streaming at {}/{} at {} kbps to {}",
            var2.outputWidth,
            var2.outputHeight,
            var2.maxKbps,
            this.streamController.getIngestServer().serverUrl
        );
        this.streamController.setStreamInfo(null, "Minecraft", null);
    }

    @Override
    public void stopStream() {
        if (this.streamController.stopBroadcast()) {
            LOGGER.info(streamMarker, "Stopped streaming to Twitch");
        } else {
            LOGGER.warn(streamMarker, "Could not stop streaming to Twitch");
        }
    }

    @Override
    public void method_7192(ErrorCode var1, AuthToken var2) {
    }

    @Override
    public void method_7191(ErrorCode var1) {
        if (ErrorCode.succeeded(var1)) {
            LOGGER.debug(streamMarker, "Login attempt successful");
            this.loggedIn = true;
        } else {
            LOGGER.warn(streamMarker, "Login attempt unsuccessful: {} (error code {})", ErrorCode.getString(var1), var1.getValue());
            this.loggedIn = false;
        }
    }

    @Override
    public void method_7193(ErrorCode var1, GameInfo[] var2) {
    }

    @Override
    public void method_7190(class_1921 var1) {
        LOGGER.debug(streamMarker, "Broadcast state changed to {}", var1);
        if (var1 == class_1921.INITIALIZED) {
            this.streamController.method_7161(class_1921.AUTHENTICATED);
        }
    }

    @Override
    public void method_7189() {
        LOGGER.info(streamMarker, "Logged out of twitch");
    }

    @Override
    public void method_7195(StreamInfo var1) {
        LOGGER.debug(streamMarker, "Stream info updated; {} viewers on stream ID {}", var1.viewers, var1.streamId);
    }

    @Override
    public void method_7194(IngestList var1) {
    }

    @Override
    public void method_7197(ErrorCode var1) {
        LOGGER.warn(streamMarker, "Issue submitting frame: {} (Error code {})", ErrorCode.getString(var1), var1.getValue());
        this.client.inGameHud.getChatHud().addMessage(new LiteralText("Issue streaming frame: " + var1 + " (" + ErrorCode.getString(var1) + ")"), 2);
    }

    @Override
    public void method_7196() {
        this.setStreamVolume();
        LOGGER.info(streamMarker, "Broadcast to Twitch has started");
    }

    @Override
    public void method_7198() {
        LOGGER.info(streamMarker, "Broadcast to Twitch has stopped");
    }

    @Override
    public void method_7199(ErrorCode var1) {
        if (var1 == ErrorCode.TTV_EC_SOUNDFLOWER_NOT_INSTALLED) {
            TranslatableText var2 = new TranslatableText("stream.unavailable.soundflower.chat.link");
            var2.getStyle()
                .setClickEvent(
                    new ClickEvent(
                        ClickEventAction.OPEN_URL,
                        "https://help.mojang.com/customer/portal/articles/1374877-configuring-soundflower-for-streaming-on-apple-computers"
                    )
                );
            var2.getStyle().setUnderline(true);
            TranslatableText var3 = new TranslatableText("stream.unavailable.soundflower.chat", var2);
            var3.getStyle().setFormatting(Formatting.DARK_RED);
            this.client.inGameHud.getChatHud().addMessage(var3);
        } else {
            TranslatableText var4 = new TranslatableText("stream.unavailable.unknown.chat", ErrorCode.getString(var1));
            var4.getStyle().setFormatting(Formatting.DARK_RED);
            this.client.inGameHud.getChatHud().addMessage(var4);
        }
    }

    @Override
    public void method_7239(TwitchStream var1, class_1930 var2) {
        LOGGER.debug(streamMarker, "Ingest test state changed to {}", var2);
        if (var2 == class_1930.FINISHED) {
            this.streamFinished = true;
        }
    }

    public static int setStreamFps(float var0) {
        return MathHelper.floor(10.0F + var0 * 50.0F);
    }

    public static int setStreamBitrate(float var0) {
        return MathHelper.floor(230.0F + var0 * 3270.0F);
    }

    public static float setStreamBytesPerPixel(float var0) {
        return 0.1F + var0 * 0.1F;
    }

    @Override
    public IngestServer[] getIngestServers() {
        return this.streamController.getIngestList().getServers();
    }

    @Override
    public boolean method_22427() {
        return this.streamFinished;
    }

    @Override
    public void setStreamListener() {
        TwitchStream var1 = this.streamController.getStream();
        if (var1 != null) {
            var1.method_7224(this);
        }
    }

    @Override
    public TwitchStream getTwitchStream() {
        return this.streamController.getTwitchStream();
    }

    @Override
    public boolean isTesting() {
        return this.streamController.isTesting();
    }

    @Override
    public int getViewerCount() {
        return this.isLive() ? this.streamController.getStreamInfo().viewers : 0;
    }

    @Override
    public void method_7219(ChatMessage[] var1) {
        for (ChatMessage var5 : var1) {
            this.method_7274(var5.userName, var5);
            if (this.method_7275(var5.modes, var5.subscriptions, this.client.options.streamChatUserFilter)) {
                LiteralText var6 = new LiteralText(var5.userName);
                TranslatableText var7 = new TranslatableText(
                    "chat.stream." + (var5.action ? "emote" : "text"), this.twitchText, var6, Formatting.strip(var5.message)
                );
                if (var5.action) {
                    var7.getStyle().setItalic(true);
                }

                LiteralText var8 = new LiteralText("");
                var8.append(new TranslatableText("stream.userinfo.chatTooltip"));

                for (Text var10 : StreamUtilitiesScreen.getDisplayTexts(var5.modes, var5.subscriptions, null)) {
                    var8.append("\n");
                    var8.append(var10);
                }

                var6.getStyle().setHoverEvent(new HoverEvent(HoverEventAction.SHOW_TEXT, var8));
                var6.getStyle().setClickEvent(new ClickEvent(ClickEventAction.TWITCH_USER_INFO, var5.userName));
                this.client.inGameHud.getChatHud().addMessage(var7);
            }
        }
    }

    private void method_7274(String var1, ChatMessage var2) {
        ChatUserInfo var3 = (ChatUserInfo)this.twitchChat.get(var1);
        if (var3 == null) {
            var3 = new ChatUserInfo();
            var3.displayName = var1;
            this.twitchChat.put(var1, var3);
        }

        var3.subscriptions = var2.subscriptions;
        var3.modes = var2.modes;
        var3.emoticonSet = var2.emoticonSet;
        var3.nameColorARGB = var2.nameColorARGB;
    }

    private boolean method_7275(HashSet var1, HashSet var2, int var3) {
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
    public void method_7220(ChatUserInfo[] var1, ChatUserInfo[] var2, ChatUserInfo[] var3) {
        for (ChatUserInfo var7 : var2) {
            this.twitchChat.remove(var7.displayName);
        }

        for (ChatUserInfo var14 : var3) {
            this.twitchChat.put(var14.displayName, var14);
        }

        for (ChatUserInfo var15 : var1) {
            this.twitchChat.put(var15.displayName, var15);
        }
    }

    @Override
    public void method_7221() {
        LOGGER.debug(streamMarker, "Chat connected");
    }

    @Override
    public void method_7222() {
        LOGGER.debug(streamMarker, "Chat disconnected");
        this.twitchChat.clear();
    }

    @Override
    public void method_7223() {
    }

    @Override
    public boolean isChannelNameSet() {
        return this.twitch.method_7203() && this.twitch.field_8280.equals(this.streamController.getChannelInfo().name);
    }

    @Override
    public String getCurrentChannelName() {
        return this.twitch.field_8280;
    }

    @Override
    public ChatUserInfo getUserInfo(String var1) {
        return (ChatUserInfo)this.twitchChat.get(var1);
    }

    @Override
    public void sendChatMessage(String var1) {
        this.twitch.method_7207(var1);
    }

    @Override
    public boolean isRunning() {
        return initialized && this.streamController.isRunning();
    }

    @Override
    public ErrorCode getErrorCode() {
        return !initialized ? ErrorCode.TTV_EC_OS_TOO_OLD : this.streamController.getErrorCode();
    }

    @Override
    public boolean isLoggedIn() {
        return this.loggedIn;
    }

    @Override
    public void toggleMic(boolean var1) {
        this.micEnabled = var1;
        this.setStreamVolume();
    }

    @Override
    public boolean isMuted() {
        boolean var1 = this.client.options.streamMicToggleBehavior == 1;
        return this.paused || this.client.options.streamMicVolume <= 0.0F || var1 != this.micEnabled;
    }

    @Override
    public class_1932 method_7247() {
        return this.field_8356;
    }

    static {
        try {
            if (Util.method_6318() == OperatingSystem.WINDOWS) {
                System.loadLibrary("avutil-ttv-51");
                System.loadLibrary("swresample-ttv-0");
                System.loadLibrary("libmp3lame-ttv");
                if (System.getProperty("os.arch").contains("64")) {
                    System.loadLibrary("libmfxsw64");
                } else {
                    System.loadLibrary("libmfxsw32");
                }
            }

            initialized = true;
        } catch (Throwable var1) {
            initialized = false;
        }
    }
}

