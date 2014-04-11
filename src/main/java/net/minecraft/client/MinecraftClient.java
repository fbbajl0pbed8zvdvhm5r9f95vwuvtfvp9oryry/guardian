package net.minecraft.client;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.blaze3d.platform.GLX;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.Proxy;
import java.net.SocketAddress;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Bootstrap;
import net.minecraft.class_2055;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.AchievementNotification;
import net.minecraft.client.gui.hud.ChatVisibility;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.CreditsScreen;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.OutOfMemoryScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SleepingChatScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.TwitchErrorScreen;
import net.minecraft.client.gui.screen.ingame.SurvivalInventoryScreen;
import net.minecraft.client.gui.screen.options.ControlsOptionsScreen;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.network.ClientLoginNetworkHandler;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.GameOption;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.ClientTickTracker;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.LoadingScreenRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.resource.AnimationMetadata;
import net.minecraft.client.resource.AnimationMetadataSerializer;
import net.minecraft.client.resource.AssetsIndex;
import net.minecraft.client.resource.FontMetadata;
import net.minecraft.client.resource.FontMetadataSerializer;
import net.minecraft.client.resource.LanguageMetadataSerializer;
import net.minecraft.client.resource.PackFormatMetadataSerializer;
import net.minecraft.client.resource.ResourcePackLoader;
import net.minecraft.client.resource.ResourcePackMetadata;
import net.minecraft.client.resource.TextureMetadataSerializer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.client.resource.metadata.LanguageResourceMetadata;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.client.sound.MusicTracker;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.client.sound.class_1905;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.texture.PlayerSkinProvider;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.twitch.TwitchAuth;
import net.minecraft.client.util.AnError;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.client.util.NullTwitchStream;
import net.minecraft.client.util.OperatingSystem;
import net.minecraft.client.util.ScreenshotUtils;
import net.minecraft.client.util.Session;
import net.minecraft.client.util.TwitchStreamProvider;
import net.minecraft.client.util.Window;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.player.ControllablePlayerEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.LoginHelloC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.resource.DefaultResourcePack;
import net.minecraft.resource.FoliageColorResourceReloadListener;
import net.minecraft.resource.GrassColorResourceReloadListener;
import net.minecraft.resource.ReloadableResourceManager;
import net.minecraft.resource.ReloadableResourceManagerImpl;
import net.minecraft.resource.ResourceManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.stat.StatHandler;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import net.minecraft.util.MetadataSerializer;
import net.minecraft.util.Util;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.client.ClientTypeProvider;
import net.minecraft.util.crash.provider.client.ClientVec3dPoolSizeProvider;
import net.minecraft.util.crash.provider.client.CurrentLanguageProvider;
import net.minecraft.util.crash.provider.client.HandlingScreenNameProvider;
import net.minecraft.util.crash.provider.client.IsClientModdedProvider;
import net.minecraft.util.crash.provider.client.LWJGLProvider;
import net.minecraft.util.crash.provider.client.LaunchedVersionProvider;
import net.minecraft.util.crash.provider.client.OpenGLProvider;
import net.minecraft.util.crash.provider.client.ProfilerPositionProvider;
import net.minecraft.util.crash.provider.client.ResourcePackProvider;
import net.minecraft.util.crash.provider.client.TickingScreenNameProvider;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.profiler.class_840;
import net.minecraft.util.snooper.Snoopable;
import net.minecraft.util.snooper.Snooper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.SaveHandler;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.dimension.TheNetherDimension;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.LevelProperties;
import net.minecraft.world.level.storage.AnvilLevelStorage;
import net.minecraft.world.level.storage.LevelStorageAccess;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.LWJGLException;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.OpenGLException;
import org.lwjgl.opengl.PixelFormat;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class MinecraftClient implements Snoopable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MOJANG_LOGO_TEXTURE = new Identifier("textures/gui/title/mojang.png");
    public static final boolean IS_MAC = Util.method_6318() == OperatingSystem.OSX;
    public static byte[] memoryReservedForCrash = new byte[10485760];
    private static final List DISPLAY_MODES = Lists.newArrayList(new DisplayMode(2560, 1600), new DisplayMode(2880, 1800));
    private final File resourcePackDir;
    private final Multimap field_7618;
    private ServerInfo currentServerEntry;
    private TextureManager textureManager;
    private static MinecraftClient instance;
    public ClientPlayerInteractionManager interactionManager;
    private boolean fullscreen;
    private boolean crashed;
    private CrashReport crashReport;
    public int width;
    public int height;
    private ClientTickTracker ticker = new ClientTickTracker(20.0F);
    private Snooper snooper = new Snooper("client", this, MinecraftServer.getTimeMillis());
    public ClientWorld world;
    public WorldRenderer worldRenderer;
    public ControllablePlayerEntity field_3805;
    public LivingEntity field_6279;
    public Entity targetedEntity;
    public ParticleManager particleManager;
    private final Session session;
    private boolean paused;
    public TextRenderer textRenderer;
    public TextRenderer shadowTextRenderer;
    public Screen currentScreen;
    public LoadingScreenRenderer loadingScreenRenderer;
    public GameRenderer gameRenderer;
    private int attackCooldown;
    private int tempWidth;
    private int tempHeight;
    private IntegratedServer server;
    public AchievementNotification notification;
    public InGameHud inGameHud;
    public boolean skipGameRender;
    public BlockHitResult result;
    public GameOptions options;
    public MouseInput mouse;
    public final File runDirectory;
    private final File assetDirectory;
    private final String gameVersion;
    private final Proxy networkProxy;
    private LevelStorageAccess currentSave;
    private static int currentFps;
    private int blockPlaceDelay;
    private boolean field_3789;
    private String serverAddress;
    private int serverPort;
    public boolean focused;
    long sysTime = getTime();
    private int joinPlayerCounter;
    private final boolean is64Bit;
    private final boolean isDemo;
    private ClientConnection clientConnection;
    private boolean isIntegratedServerRunning;
    public final Profiler profiler = new Profiler();
    private long f3CTime = -1L;
    private ReloadableResourceManager resourceManager;
    private final MetadataSerializer metadataSerializer = new MetadataSerializer();
    private List resourcePacks = Lists.newArrayList();
    private DefaultResourcePack defaultResourcePack;
    private ResourcePackLoader loader;
    private LanguageManager languageManager;
    private TwitchStreamProvider twitchStreamProvider;
    private Framebuffer fbo;
    private SpriteAtlasTexture texture;
    private SoundManager soundManager;
    private MusicTracker musicTracker;
    private Identifier mojang;
    private final MinecraftSessionService sessionService;
    private PlayerSkinProvider skinProvider;
    private final Queue tasks = Queues.newArrayDeque();
    private final Thread currentThread = Thread.currentThread();
    volatile boolean running = true;
    public String fpsDebugString = "";
    long time = getTime();
    int fpsCounter;
    long debugTime = -1L;
    private String openProfilerSection = "root";

    public MinecraftClient(
        Session var1, int var2, int var3, boolean var4, boolean var5, File var6, File var7, File var8, Proxy var9, String var10, Multimap var11, String var12
    ) {
        instance = this;
        this.runDirectory = var6;
        this.assetDirectory = var7;
        this.resourcePackDir = var8;
        this.gameVersion = var10;
        this.field_7618 = var11;
        this.defaultResourcePack = new DefaultResourcePack(new AssetsIndex(var7, var12).getIndex());
        this.method_5574();
        this.networkProxy = var9 == null ? Proxy.NO_PROXY : var9;
        this.sessionService = new YggdrasilAuthenticationService(var9, UUID.randomUUID().toString()).createMinecraftSessionService();
        this.initializeTimerHackThread();
        this.session = var1;
        LOGGER.info("Setting user: " + var1.getUsername());
        LOGGER.info("(Session ID is " + var1.getSessionId() + ")");
        this.isDemo = var5;
        this.width = var2;
        this.height = var3;
        this.tempWidth = var2;
        this.tempHeight = var3;
        this.fullscreen = var4;
        this.is64Bit = checkIs64Bit();
        ImageIO.setUseCache(false);
        Bootstrap.initialize();
    }

    private static boolean checkIs64Bit() {
        String[] var0 = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

        for (String var4 : var0) {
            String var5 = System.getProperty(var4);
            if (var5 != null && var5.contains("64")) {
                return true;
            }
        }

        return false;
    }

    public Framebuffer getFramebuffer() {
        return this.fbo;
    }

    private void initializeTimerHackThread() {
        TimerHackThread var1 = new TimerHackThread(this, "Timer hack thread");
        var1.setDaemon(true);
        var1.start();
    }

    public void crash(CrashReport var1) {
        this.crashed = true;
        this.crashReport = var1;
    }

    public void printCrashReport(CrashReport var1) {
        File var2 = new File(getInstance().runDirectory, "crash-reports");
        File var3 = new File(var2, "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-client.txt");
        System.out.println(var1.asString());
        if (var1.getFile() != null) {
            System.out.println("#@!@# Game crashed! Crash report saved to: #@!@# " + var1.getFile());
            System.exit(-1);
        } else if (var1.writeToFile(var3)) {
            System.out.println("#@!@# Game crashed! Crash report saved to: #@!@# " + var3.getAbsolutePath());
            System.exit(-1);
        } else {
            System.out.println("#@?@# Game crashed! Crash report could not be saved. #@?@#");
            System.exit(-2);
        }
    }

    public void method_2933(String var1, int var2) {
        this.serverAddress = var1;
        this.serverPort = var2;
    }

    private void initializeGame() {
        this.options = new GameOptions(this, this.runDirectory);
        if (this.options.overrideHeight > 0 && this.options.overrideWidth > 0) {
            this.width = this.options.overrideWidth;
            this.height = this.options.overrideHeight;
        }

        if (this.fullscreen) {
            Display.setFullscreen(true);
            this.width = Display.getDisplayMode().getWidth();
            this.height = Display.getDisplayMode().getHeight();
            if (this.width <= 0) {
                this.width = 1;
            }

            if (this.height <= 0) {
                this.height = 1;
            }
        } else {
            Display.setDisplayMode(new DisplayMode(this.width, this.height));
        }

        Display.setResizable(true);
        Display.setTitle("Minecraft 1.7.8");
        LOGGER.info("LWJGL Version: " + Sys.getVersion());
        OperatingSystem var1 = Util.method_6318();
        if (var1 != OperatingSystem.OSX) {
            try {
                InputStream var2 = this.defaultResourcePack.openFile(new Identifier("icons/icon_16x16.png"));
                InputStream var3 = this.defaultResourcePack.openFile(new Identifier("icons/icon_32x32.png"));
                if (var2 != null && var3 != null) {
                    Display.setIcon(new ByteBuffer[]{this.readInputStreamAsImage(var2), this.readInputStreamAsImage(var3)});
                }
            } catch (IOException var8) {
                LOGGER.error("Couldn't set icon", var8);
            }
        }

        try {
            Display.create(new PixelFormat().withDepthBits(24));
        } catch (LWJGLException var7) {
            LOGGER.error("Couldn't set pixel format", var7);

            try {
                Thread.sleep(1000L);
            } catch (InterruptedException var6) {
            }

            if (this.fullscreen) {
                this.updateDisplayMode();
            }

            Display.create();
        }

        GLX.createContext();

        try {
            this.twitchStreamProvider = new TwitchAuth(this, Iterables.getFirst(this.field_7618.get("twitch_access_token"), null));
        } catch (Throwable var5) {
            this.twitchStreamProvider = new NullTwitchStream(var5);
            LOGGER.error("Couldn't initialize twitch stream");
        }

        this.fbo = new Framebuffer(this.width, this.height, true);
        this.fbo.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        this.notification = new AchievementNotification(this);
        this.metadataSerializer.register(new TextureMetadataSerializer(), TextureResourceMetadata.class);
        this.metadataSerializer.register(new FontMetadataSerializer(), FontMetadata.class);
        this.metadataSerializer.register(new AnimationMetadataSerializer(), AnimationMetadata.class);
        this.metadataSerializer.register(new PackFormatMetadataSerializer(), ResourcePackMetadata.class);
        this.metadataSerializer.register(new LanguageMetadataSerializer(), LanguageResourceMetadata.class);
        this.currentSave = new AnvilLevelStorage(new File(this.runDirectory, "saves"));
        this.loader = new ResourcePackLoader(
            this.resourcePackDir, new File(this.runDirectory, "server-resource-packs"), this.defaultResourcePack, this.metadataSerializer, this.options
        );
        this.resourceManager = new ReloadableResourceManagerImpl(this.metadataSerializer);
        this.languageManager = new LanguageManager(this.metadataSerializer, this.options.language);
        this.resourceManager.registerListener(this.languageManager);
        this.reloadResources();
        this.textureManager = new TextureManager(this.resourceManager);
        this.resourceManager.registerListener(this.textureManager);
        this.skinProvider = new PlayerSkinProvider(this.textureManager, new File(this.assetDirectory, "skins"), this.sessionService);
        this.method_2915();
        this.soundManager = new SoundManager(this.resourceManager, this.options);
        this.resourceManager.registerListener(this.soundManager);
        this.musicTracker = new MusicTracker(this);
        this.textRenderer = new TextRenderer(this.options, new Identifier("textures/font/ascii.png"), this.textureManager, false);
        if (this.options.language != null) {
            this.textRenderer.setUnicode(this.forcesUnicodeFont());
            this.textRenderer.setRightToLeft(this.languageManager.isRightToLeft());
        }

        this.shadowTextRenderer = new TextRenderer(this.options, new Identifier("textures/font/ascii_sga.png"), this.textureManager, false);
        this.resourceManager.registerListener(this.textRenderer);
        this.resourceManager.registerListener(this.shadowTextRenderer);
        this.resourceManager.registerListener(new GrassColorResourceReloadListener());
        this.resourceManager.registerListener(new FoliageColorResourceReloadListener());
        EntityRenderDispatcher.INSTANCE.heldItemRenderer = new HeldItemRenderer(this);
        this.gameRenderer = new GameRenderer(this, this.resourceManager);
        this.resourceManager.registerListener(this.gameRenderer);
        AchievementsAndCriterions.TAKING_INVENTORY.setStatFormatter(new class_334(this));
        this.mouse = new MouseInput();
        this.setGlErrorMessage("Pre startup");
        GL11.glEnable(3553);
        GL11.glShadeModel(7425);
        GL11.glClearDepth(1.0);
        GL11.glEnable(2929);
        GL11.glDepthFunc(515);
        GL11.glEnable(3008);
        GL11.glAlphaFunc(516, 0.1F);
        GL11.glCullFace(1029);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glMatrixMode(5888);
        this.setGlErrorMessage("Startup");
        this.worldRenderer = new WorldRenderer(this);
        this.texture = new SpriteAtlasTexture(0, "textures/blocks");
        this.texture.method_7004(this.options.field_7638);
        this.texture.setMaxTextureSize(this.options.mipmapLevels);
        this.textureManager.method_5848(SpriteAtlasTexture.BLOCK_ATLAS_TEX, this.texture);
        this.textureManager.method_5848(SpriteAtlasTexture.field_6557, new SpriteAtlasTexture(1, "textures/items"));
        GL11.glViewport(0, 0, this.width, this.height);
        this.particleManager = new ParticleManager(this.world, this.textureManager);
        this.setGlErrorMessage("Post startup");
        this.inGameHud = new InGameHud(this);
        if (this.serverAddress != null) {
            this.setScreen(new ConnectScreen(new TitleScreen(), this, this.serverAddress, this.serverPort));
        } else {
            this.setScreen(new TitleScreen());
        }

        this.textureManager.close(this.mojang);
        this.mojang = null;
        this.loadingScreenRenderer = new LoadingScreenRenderer(this);
        if (this.options.fullscreen && !this.fullscreen) {
            this.toggleFullscreen();
        }

        try {
            Display.setVSyncEnabled(this.options.vsync);
        } catch (OpenGLException var4) {
            this.options.vsync = false;
            this.options.save();
        }
    }

    public boolean forcesUnicodeFont() {
        return this.languageManager.forcesUnicodeFont() || this.options.forcesUnicodeFont;
    }

    public void reloadResources() {
        ArrayList var1 = Lists.newArrayList(this.resourcePacks);

        for (class_1659 var3 : this.loader.getSelectedResourcePacks()) {
            var1.add(var3.method_5913());
        }

        if (this.loader.getServerContainer() != null) {
            var1.add(this.loader.getServerContainer());
        }

        try {
            this.resourceManager.reload(var1);
        } catch (RuntimeException var4) {
            LOGGER.info("Caught error stitching, removing all assigned resourcepacks", var4);
            var1.clear();
            var1.addAll(this.resourcePacks);
            this.loader.setSelectedResourcePacks(Collections.emptyList());
            this.resourceManager.reload(var1);
            this.options.resourcePacks.clear();
            this.options.save();
        }

        this.languageManager.reloadResourceLanguages(var1);
        if (this.worldRenderer != null) {
            this.worldRenderer.reload();
        }
    }

    private void method_5574() {
        this.resourcePacks.add(this.defaultResourcePack);
    }

    private ByteBuffer readInputStreamAsImage(InputStream var1) {
        BufferedImage var2 = ImageIO.read(var1);
        int[] var3 = var2.getRGB(0, 0, var2.getWidth(), var2.getHeight(), null, 0, var2.getWidth());
        ByteBuffer var4 = ByteBuffer.allocate(4 * var3.length);

        for (int var8 : var3) {
            var4.putInt(var8 << 8 | var8 >> 24 & 0xFF);
        }

        ((Buffer)var4).flip();
        return var4;
    }

    private void updateDisplayMode() {
        HashSet var1 = new HashSet();
        Collections.addAll(var1, Display.getAvailableDisplayModes());
        DisplayMode var2 = Display.getDesktopDisplayMode();
        if (!var1.contains(var2) && Util.method_6318() == OperatingSystem.OSX) {
            for (DisplayMode var4 : DISPLAY_MODES) {
                boolean var5 = true;

                for (DisplayMode var7 : var1) {
                    if (var7.getBitsPerPixel() == 32 && var7.getWidth() == var4.getWidth() && var7.getHeight() == var4.getHeight()) {
                        var5 = false;
                        break;
                    }
                }

                if (!var5) {
                    for (DisplayMode var9 : var1) {
                        if (var9.getBitsPerPixel() == 32 && var9.getWidth() == var4.getWidth() / 2 && var9.getHeight() == var4.getHeight() / 2) {
                            var2 = var9;
                            break;
                        }
                    }
                }
            }
        }

        Display.setDisplayMode(var2);
        this.width = var2.getWidth();
        this.height = var2.getHeight();
    }

    private void method_2915() {
        Window var1 = new Window(this, this.width, this.height);
        int var2 = var1.getScaleFactor();
        Framebuffer var3 = new Framebuffer(var1.getWidth() * var2, var1.getHeight() * var2, true);
        var3.bind(false);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, var1.getWidth(), var1.getHeight(), 0.0, 1000.0, 3000.0);
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        GL11.glDisable(2929);
        GL11.glEnable(3553);

        try {
            this.mojang = this.textureManager
                .registerDynamicTexture("logo", new NativeImageBackedTexture(ImageIO.read(this.defaultResourcePack.open(MOJANG_LOGO_TEXTURE))));
            this.textureManager.bindTexture(this.mojang);
        } catch (IOException var7) {
            LOGGER.error("Unable to load logo: " + MOJANG_LOGO_TEXTURE, var7);
        }

        Tessellator var4 = Tessellator.INSTANCE;
        var4.begin();
        var4.color(16777215);
        var4.vertex(0.0, this.height, 0.0, 0.0, 0.0);
        var4.vertex(this.width, this.height, 0.0, 0.0, 0.0);
        var4.vertex(this.width, 0.0, 0.0, 0.0, 0.0);
        var4.vertex(0.0, 0.0, 0.0, 0.0, 0.0);
        var4.end();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        var4.color(16777215);
        short var5 = 256;
        short var6 = 256;
        this.method_2924((var1.getWidth() - var5) / 2, (var1.getHeight() - var6) / 2, 0, 0, var5, var6);
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        var3.unbind();
        var3.draw(var1.getWidth() * var2, var1.getHeight() * var2);
        GL11.glEnable(3008);
        GL11.glAlphaFunc(516, 0.1F);
        GL11.glFlush();
        this.method_6648();
    }

    public void method_2924(int var1, int var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;
        Tessellator var9 = Tessellator.INSTANCE;
        var9.begin();
        var9.vertex(var1 + 0, var2 + var6, 0.0, (var3 + 0) * var7, (var4 + var6) * var8);
        var9.vertex(var1 + var5, var2 + var6, 0.0, (var3 + var5) * var7, (var4 + var6) * var8);
        var9.vertex(var1 + var5, var2 + 0, 0.0, (var3 + var5) * var7, (var4 + 0) * var8);
        var9.vertex(var1 + 0, var2 + 0, 0.0, (var3 + 0) * var7, (var4 + 0) * var8);
        var9.end();
    }

    public LevelStorageAccess getCurrentSave() {
        return this.currentSave;
    }

    public void setScreen(Screen var1) {
        if (this.currentScreen != null) {
            this.currentScreen.method_21933();
        }

        if (var1 == null && this.world == null) {
            var1 = new TitleScreen();
        } else if (var1 == null && this.field_3805.getHealth() <= 0.0F) {
            var1 = new DeathScreen();
        }

        if (var1 instanceof TitleScreen) {
            this.options.debugEnabled = false;
            this.inGameHud.getChatHud().clear();
        }

        this.currentScreen = var1;
        if (var1 != null) {
            this.grabMouse();
            Window var2 = new Window(this, this.width, this.height);
            int var3 = var2.getWidth();
            int var4 = var2.getHeight();
            var1.method_21929(this, var3, var4);
            this.skipGameRender = false;
        } else {
            this.soundManager.resumeAll();
            this.closeScreen();
        }
    }

    private void setGlErrorMessage(String var1) {
        int var2 = GL11.glGetError();
        if (var2 != 0) {
            String var3 = GLU.gluErrorString(var2);
            LOGGER.error("########## GL ERROR ##########");
            LOGGER.error("@ " + var1);
            LOGGER.error(var2 + ": " + var3);
        }
    }

    public void stop() {
        try {
            this.twitchStreamProvider.stop();
            LOGGER.info("Stopping!");

            try {
                this.connect(null);
            } catch (Throwable var7) {
            }

            try {
                GlAllocationUtils.method_848();
            } catch (Throwable var6) {
            }

            this.soundManager.close();
        } finally {
            Display.destroy();
            if (!this.crashed) {
                System.exit(0);
            }
        }

        System.gc();
    }

    public void run() {
        this.running = true;

        try {
            this.initializeGame();
        } catch (Throwable var11) {
            CrashReport var2 = CrashReport.create(var11, "Initializing game");
            var2.addElement("Initialization");
            this.printCrashReport(this.addSystemDetailsToCrashReport(var2));
            return;
        }

        try {
            try {
                while (this.running) {
                    if (this.crashed && this.crashReport != null) {
                        this.printCrashReport(this.crashReport);
                        return;
                    }

                    try {
                        this.runGameLoop();
                    } catch (OutOfMemoryError var10) {
                        this.cleanUpAfterCrash();
                        this.setScreen(new OutOfMemoryScreen());
                        System.gc();
                    }
                }

                return;
            } catch (AnError var12) {
            } catch (CrashException var13) {
                this.addSystemDetailsToCrashReport(var13.getReport());
                this.cleanUpAfterCrash();
                LOGGER.fatal("Reported exception thrown!", var13);
                this.printCrashReport(var13.getReport());
            } catch (Throwable var14) {
                CrashReport var16 = this.addSystemDetailsToCrashReport(new CrashReport("Unexpected error", var14));
                this.cleanUpAfterCrash();
                LOGGER.fatal("Unreported exception thrown!", var14);
                this.printCrashReport(var16);
            }
        } finally {
            this.stop();
        }
    }

    private void runGameLoop() {
        this.profiler.push("root");
        if (Display.isCreated() && Display.isCloseRequested()) {
            this.scheduleStop();
        }

        if (this.paused && this.world != null) {
            float var1 = this.ticker.tickDelta;
            this.ticker.tick();
            this.ticker.tickDelta = var1;
        } else {
            this.ticker.tick();
        }

        if ((this.world == null || this.currentScreen == null) && this.field_3789) {
            this.field_3789 = false;
            this.reloadResources();
        }

        long var5 = System.nanoTime();
        this.profiler.push("tick");

        for (int var3 = 0; var3 < this.ticker.ticksThisFrame; var3++) {
            this.tick();
        }

        this.profiler.swap("preRenderErrors");
        long var6 = System.nanoTime() - var5;
        this.setGlErrorMessage("Pre render");
        BlockRenderer.field_2047 = this.options.fancyGraphics;
        this.profiler.swap("sound");
        this.soundManager.updateListenerPosition(this.field_3805, this.ticker.tickDelta);
        this.profiler.pop();
        this.profiler.push("render");
        GL11.glPushMatrix();
        GL11.glClear(16640);
        this.fbo.bind(true);
        this.profiler.push("display");
        GL11.glEnable(3553);
        if (this.field_3805 != null && this.field_3805.isInsideWall()) {
            this.options.perspective = 0;
        }

        this.profiler.pop();
        if (!this.skipGameRender) {
            this.profiler.swap("gameRenderer");
            this.gameRenderer.renderGui(this.ticker.tickDelta);
            this.profiler.pop();
        }

        GL11.glFlush();
        this.profiler.pop();
        if (!Display.isActive() && this.fullscreen) {
            this.toggleFullscreen();
        }

        if (this.options.debugEnabled && this.options.debugProfilerEnabled) {
            if (!this.profiler.enabled) {
                this.profiler.reset();
            }

            this.profiler.enabled = true;
            this.drawProfilerResults(var6);
        } else {
            this.profiler.enabled = false;
            this.debugTime = System.nanoTime();
        }

        this.notification.tick();
        this.fbo.unbind();
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        this.fbo.draw(this.width, this.height);
        GL11.glPopMatrix();
        GL11.glPushMatrix();
        this.gameRenderer.renderStreamIndicator(this.ticker.tickDelta);
        GL11.glPopMatrix();
        this.profiler.push("root");
        this.method_6648();
        Thread.yield();
        this.profiler.push("stream");
        this.profiler.push("update");
        this.twitchStreamProvider.update();
        this.profiler.swap("submit");
        this.twitchStreamProvider.submit();
        this.profiler.pop();
        this.profiler.pop();
        this.setGlErrorMessage("Post render");
        this.fpsCounter++;
        this.paused = this.isInSingleplayer() && this.currentScreen != null && this.currentScreen.method_21940() && !this.server.isPublished();

        while (getTime() >= this.time + 1000L) {
            currentFps = this.fpsCounter;
            this.fpsDebugString = currentFps + " fps, " + BufferBuilder.field_1780 + " chunk updates";
            BufferBuilder.field_1780 = 0;
            this.time += 1000L;
            this.fpsCounter = 0;
            this.snooper.addCpuInfo();
            if (!this.snooper.isActive()) {
                this.snooper.setActive();
            }
        }

        this.profiler.pop();
        if (this.isFramerateValid()) {
            Display.sync(this.getMaxFramerate());
        }
    }

    public void method_6648() {
        Display.update();
        if (!this.fullscreen && Display.wasResized()) {
            int var1 = this.width;
            int var2 = this.height;
            this.width = Display.getWidth();
            this.height = Display.getHeight();
            if (this.width != var1 || this.height != var2) {
                if (this.width <= 0) {
                    this.width = 1;
                }

                if (this.height <= 0) {
                    this.height = 1;
                }

                this.onResolutionChanged(this.width, this.height);
            }
        }
    }

    public int getMaxFramerate() {
        return this.world == null && this.currentScreen != null ? 30 : this.options.maxFramerate;
    }

    public boolean isFramerateValid() {
        return this.getMaxFramerate() < GameOption.FRAMERATE_LIMIT.method_6663();
    }

    public void cleanUpAfterCrash() {
        try {
            memoryReservedForCrash = new byte[0];
            this.worldRenderer.cleanUp();
        } catch (Throwable var4) {
        }

        try {
            System.gc();
        } catch (Throwable var3) {
        }

        try {
            System.gc();
            this.connect(null);
        } catch (Throwable var2) {
        }

        System.gc();
    }

    private void handleProfilerKeyPress(int var1) {
        List var2 = this.profiler.getData(this.openProfilerSection);
        if (var2 != null && !var2.isEmpty()) {
            class_840 var3 = (class_840)var2.remove(0);
            if (var1 == 0) {
                if (var3.field_3097.length() > 0) {
                    int var4 = this.openProfilerSection.lastIndexOf(".");
                    if (var4 >= 0) {
                        this.openProfilerSection = this.openProfilerSection.substring(0, var4);
                    }
                }
            } else if (--var1 < var2.size() && !((class_840)var2.get(var1)).field_3097.equals("unspecified")) {
                if (this.openProfilerSection.length() > 0) {
                    this.openProfilerSection = this.openProfilerSection + ".";
                }

                this.openProfilerSection = this.openProfilerSection + ((class_840)var2.get(var1)).field_3097;
            }
        }
    }

    private void drawProfilerResults(long var1) {
        if (this.profiler.enabled) {
            List var3 = this.profiler.getData(this.openProfilerSection);
            class_840 var4 = (class_840)var3.remove(0);
            GL11.glClear(256);
            GL11.glMatrixMode(5889);
            GL11.glEnable(2903);
            GL11.glLoadIdentity();
            GL11.glOrtho(0.0, this.width, this.height, 0.0, 1000.0, 3000.0);
            GL11.glMatrixMode(5888);
            GL11.glLoadIdentity();
            GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
            GL11.glLineWidth(1.0F);
            GL11.glDisable(3553);
            Tessellator var5 = Tessellator.INSTANCE;
            short var6 = 160;
            int var7 = this.width - var6 - 10;
            int var8 = this.height - var6 * 2;
            GL11.glEnable(3042);
            var5.begin();
            var5.color(0, 200);
            var5.vertex(var7 - var6 * 1.1F, var8 - var6 * 0.6F - 16.0F, 0.0);
            var5.vertex(var7 - var6 * 1.1F, var8 + var6 * 2, 0.0);
            var5.vertex(var7 + var6 * 1.1F, var8 + var6 * 2, 0.0);
            var5.vertex(var7 + var6 * 1.1F, var8 - var6 * 0.6F - 16.0F, 0.0);
            var5.end();
            GL11.glDisable(3042);
            double var9 = 0.0;

            for (int var11 = 0; var11 < var3.size(); var11++) {
                class_840 var12 = (class_840)var3.get(var11);
                int var13 = MathHelper.floor(var12.field_3095 / 4.0) + 1;
                var5.begin(6);
                var5.color(var12.method_2361());
                var5.vertex(var7, var8, 0.0);

                for (int var14 = var13; var14 >= 0; var14--) {
                    float var15 = (float)((var9 + var12.field_3095 * var14 / var13) * (float) Math.PI * 2.0 / 100.0);
                    float var16 = MathHelper.sin(var15) * var6;
                    float var17 = MathHelper.cos(var15) * var6 * 0.5F;
                    var5.vertex(var7 + var16, var8 - var17, 0.0);
                }

                var5.end();
                var5.begin(5);
                var5.color((var12.method_2361() & 16711422) >> 1);

                for (int var25 = var13; var25 >= 0; var25--) {
                    float var31 = (float)((var9 + var12.field_3095 * var25 / var13) * (float) Math.PI * 2.0 / 100.0);
                    float var32 = MathHelper.sin(var31) * var6;
                    float var33 = MathHelper.cos(var31) * var6 * 0.5F;
                    var5.vertex(var7 + var32, var8 - var33, 0.0);
                    var5.vertex(var7 + var32, var8 - var33 + 10.0F, 0.0);
                }

                var5.end();
                var9 += var12.field_3095;
            }

            DecimalFormat var18 = new DecimalFormat("##0.00");
            GL11.glEnable(3553);
            String var19 = "";
            if (!var4.field_3097.equals("unspecified")) {
                var19 = var19 + "[0] ";
            }

            if (var4.field_3097.length() == 0) {
                var19 = var19 + "ROOT ";
            } else {
                var19 = var19 + var4.field_3097 + " ";
            }

            int var23 = 16777215;
            this.textRenderer.method_956(var19, var7 - var6, var8 - var6 / 2 - 16, var23);
            this.textRenderer
                .method_956(var19 = var18.format(var4.field_3096) + "%", var7 + var6 - this.textRenderer.getStringWidth(var19), var8 - var6 / 2 - 16, var23);

            for (int var22 = 0; var22 < var3.size(); var22++) {
                class_840 var24 = (class_840)var3.get(var22);
                String var26 = "";
                if (var24.field_3097.equals("unspecified")) {
                    var26 = var26 + "[?] ";
                } else {
                    var26 = var26 + "[" + (var22 + 1) + "] ";
                }

                var26 = var26 + var24.field_3097;
                this.textRenderer.method_956(var26, var7 - var6, var8 + var6 / 2 + var22 * 8 + 20, var24.method_2361());
                this.textRenderer
                    .method_956(
                        var26 = var18.format(var24.field_3095) + "%",
                        var7 + var6 - 50 - this.textRenderer.getStringWidth(var26),
                        var8 + var6 / 2 + var22 * 8 + 20,
                        var24.method_2361()
                    );
                this.textRenderer
                    .method_956(
                        var26 = var18.format(var24.field_3096) + "%",
                        var7 + var6 - this.textRenderer.getStringWidth(var26),
                        var8 + var6 / 2 + var22 * 8 + 20,
                        var24.method_2361()
                    );
            }
        }
    }

    public void scheduleStop() {
        this.running = false;
    }

    public void closeScreen() {
        if (Display.isActive()) {
            if (!this.focused) {
                this.focused = true;
                this.mouse.lockMouse();
                this.setScreen(null);
                this.attackCooldown = 10000;
            }
        }
    }

    public void grabMouse() {
        if (this.focused) {
            KeyBinding.releaseAllKeys();
            this.focused = false;
            this.mouse.grabMouse();
        }
    }

    public void openGameMenuScreen() {
        if (this.currentScreen == null) {
            this.setScreen(new GameMenuScreen());
            if (this.isInSingleplayer() && !this.server.isPublished()) {
                this.soundManager.pauseAll();
            }
        }
    }

    private void handleBlockBreaking(boolean var1) {
        if (!var1) {
            this.attackCooldown = 0;
        }

        if (this.attackCooldown <= 0) {
            if (var1 && this.result != null && this.result.hitResult == HitResultType.BLOCK) {
                int var2 = this.result.x;
                int var3 = this.result.y;
                int var4 = this.result.z;
                if (this.world.getBlock(var2, var3, var4).getMaterial() != Material.AIR) {
                    this.interactionManager.method_1239(var2, var3, var4, this.result.side);
                    if (this.field_3805.method_4579(var2, var3, var4)) {
                        this.particleManager.method_1293(var2, var3, var4, this.result.side);
                        this.field_3805.swingHand();
                    }
                }
            } else {
                this.interactionManager.cancelBlockBreaking();
            }
        }
    }

    private void doAttack() {
        if (this.attackCooldown <= 0) {
            this.field_3805.swingHand();
            if (this.result == null) {
                LOGGER.error("Null returned as 'hitResult', this shouldn't happen!");
                if (this.interactionManager.hasLimitedAttackSpeed()) {
                    this.attackCooldown = 10;
                }
            } else {
                switch (this.result.hitResult) {
                    case ENTITY:
                        this.interactionManager.attackEntity(this.field_3805, this.result.entity);
                        break;
                    case BLOCK:
                        int var1 = this.result.x;
                        int var2 = this.result.y;
                        int var3 = this.result.z;
                        if (this.world.getBlock(var1, var2, var3).getMaterial() == Material.AIR) {
                            if (this.interactionManager.hasLimitedAttackSpeed()) {
                                this.attackCooldown = 10;
                            }
                        } else {
                            this.interactionManager.method_1235(var1, var2, var3, this.result.side);
                        }
                }
            }
        }
    }

    private void doUse() {
        this.blockPlaceDelay = 4;
        boolean var1 = true;
        ItemStack var2 = this.field_3805.inventory.getMainHandStack();
        if (this.result == null) {
            LOGGER.warn("Null returned as 'hitResult', this shouldn't happen!");
        } else {
            switch (this.result.hitResult) {
                case ENTITY:
                    if (this.interactionManager.interactEntity(this.field_3805, this.result.entity)) {
                        var1 = false;
                    }
                    break;
                case BLOCK:
                    int var3 = this.result.x;
                    int var4 = this.result.y;
                    int var5 = this.result.z;
                    if (this.world.getBlock(var3, var4, var5).getMaterial() != Material.AIR) {
                        int var6 = var2 != null ? var2.count : 0;
                        if (this.interactionManager.method_1229(this.field_3805, this.world, var2, var3, var4, var5, this.result.side, this.result.pos)) {
                            var1 = false;
                            this.field_3805.swingHand();
                        }

                        if (var2 == null) {
                            return;
                        }

                        if (var2.count == 0) {
                            this.field_3805.inventory.main[this.field_3805.inventory.selectedSlot] = null;
                        } else if (var2.count != var6 || this.interactionManager.hasCreativeInventory()) {
                            this.gameRenderer.firstPersonRenderer.resetEquipProgress();
                        }
                    }
            }
        }

        if (var1) {
            ItemStack var7 = this.field_3805.inventory.getMainHandStack();
            if (var7 != null && this.interactionManager.interactItem(this.field_3805, this.world, var7)) {
                this.gameRenderer.firstPersonRenderer.resetEquipProgress2();
            }
        }
    }

    public void toggleFullscreen() {
        try {
            this.fullscreen = !this.fullscreen;
            if (this.fullscreen) {
                this.updateDisplayMode();
                this.width = Display.getDisplayMode().getWidth();
                this.height = Display.getDisplayMode().getHeight();
                if (this.width <= 0) {
                    this.width = 1;
                }

                if (this.height <= 0) {
                    this.height = 1;
                }
            } else {
                Display.setDisplayMode(new DisplayMode(this.tempWidth, this.tempHeight));
                this.width = this.tempWidth;
                this.height = this.tempHeight;
                if (this.width <= 0) {
                    this.width = 1;
                }

                if (this.height <= 0) {
                    this.height = 1;
                }
            }

            if (this.currentScreen != null) {
                this.onResolutionChanged(this.width, this.height);
            } else {
                this.resizeFramebuffer();
            }

            Display.setFullscreen(this.fullscreen);
            Display.setVSyncEnabled(this.options.vsync);
            this.method_6648();
        } catch (Exception var2) {
            LOGGER.error("Couldn't toggle fullscreen", var2);
        }
    }

    private void onResolutionChanged(int var1, int var2) {
        this.width = var1 <= 0 ? 1 : var1;
        this.height = var2 <= 0 ? 1 : var2;
        if (this.currentScreen != null) {
            Window var3 = new Window(this, var1, var2);
            int var4 = var3.getWidth();
            int var5 = var3.getHeight();
            this.currentScreen.method_21929(this, var4, var5);
        }

        this.loadingScreenRenderer = new LoadingScreenRenderer(this);
        this.resizeFramebuffer();
    }

    private void resizeFramebuffer() {
        this.fbo.resize(this.width, this.height);
        if (this.gameRenderer != null) {
            this.gameRenderer.onResized(this.width, this.height);
        }
    }

    public void tick() {
        this.profiler.push("scheduledExecutables");
        synchronized (this.tasks) {
            while (!this.tasks.isEmpty()) {
                ((FutureTask)this.tasks.poll()).run();
            }
        }

        this.profiler.pop();
        if (this.blockPlaceDelay > 0) {
            this.blockPlaceDelay--;
        }

        this.profiler.push("gui");
        if (!this.paused) {
            this.inGameHud.tick();
        }

        this.profiler.swap("pick");
        this.gameRenderer.updateTargetedEntity(1.0F);
        this.profiler.swap("gameMode");
        if (!this.paused && this.world != null) {
            this.interactionManager.tick();
        }

        this.profiler.swap("textures");
        if (!this.paused) {
            this.textureManager.tick();
        }

        if (this.currentScreen == null && this.field_3805 != null) {
            if (this.field_3805.getHealth() <= 0.0F) {
                this.setScreen(null);
            } else if (this.field_3805.isSleeping() && this.world != null) {
                this.setScreen(new SleepingChatScreen());
            }
        } else if (this.currentScreen != null && this.currentScreen instanceof SleepingChatScreen && !this.field_3805.isSleeping()) {
            this.setScreen(null);
        }

        if (this.currentScreen != null) {
            this.attackCooldown = 10000;
        }

        if (this.currentScreen != null) {
            try {
                this.currentScreen.method_21942();
            } catch (Throwable var6) {
                CrashReport var2 = CrashReport.create(var6, "Updating screen events");
                CrashReportSection var3 = var2.addElement("Affected screen");
                var3.add("Screen name", new HandlingScreenNameProvider(this));
                throw new CrashException(var2);
            }

            if (this.currentScreen != null) {
                try {
                    this.currentScreen.method_21936();
                } catch (Throwable var5) {
                    CrashReport var14 = CrashReport.create(var5, "Ticking screen");
                    CrashReportSection var17 = var14.addElement("Affected screen");
                    var17.add("Screen name", new TickingScreenNameProvider(this));
                    throw new CrashException(var14);
                }
            }
        }

        if (this.currentScreen == null || this.currentScreen.field_22539) {
            this.profiler.swap("mouse");

            while (Mouse.next()) {
                int var9 = Mouse.getEventButton();
                KeyBinding.setKeyPressed(var9 - 100, Mouse.getEventButtonState());
                if (Mouse.getEventButtonState()) {
                    KeyBinding.onKeyPressed(var9 - 100);
                }

                long var15 = getTime() - this.sysTime;
                if (var15 <= 200L) {
                    int var4 = Mouse.getEventDWheel();
                    if (var4 != 0) {
                        this.field_3805.inventory.scrollInHotbar(var4);
                        if (this.options.field_953) {
                            if (var4 > 0) {
                                var4 = 1;
                            }

                            if (var4 < 0) {
                                var4 = -1;
                            }

                            this.options.field_956 += var4 * 0.25F;
                        }
                    }

                    if (this.currentScreen == null) {
                        if (!this.focused && Mouse.getEventButtonState()) {
                            this.closeScreen();
                        }
                    } else if (this.currentScreen != null) {
                        this.currentScreen.method_21938();
                    }
                }
            }

            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }

            this.profiler.swap("keyboard");

            while (Keyboard.next()) {
                KeyBinding.setKeyPressed(Keyboard.getEventKey(), Keyboard.getEventKeyState());
                if (Keyboard.getEventKeyState()) {
                    KeyBinding.onKeyPressed(Keyboard.getEventKey());
                }

                if (this.f3CTime > 0L) {
                    if (getTime() - this.f3CTime >= 6000L) {
                        throw new CrashException(new CrashReport("Manually triggered debug crash", new Throwable()));
                    }

                    if (!Keyboard.isKeyDown(46) || !Keyboard.isKeyDown(61)) {
                        this.f3CTime = -1L;
                    }
                } else if (Keyboard.isKeyDown(46) && Keyboard.isKeyDown(61)) {
                    this.f3CTime = getTime();
                }

                this.handleKeyInput();
                if (Keyboard.getEventKeyState()) {
                    if (Keyboard.getEventKey() == 62 && this.gameRenderer != null) {
                        this.gameRenderer.disableShader();
                    }

                    if (this.currentScreen != null) {
                        this.currentScreen.method_21943();
                    } else {
                        if (Keyboard.getEventKey() == 1) {
                            this.openGameMenuScreen();
                        }

                        if (Keyboard.getEventKey() == 31 && Keyboard.isKeyDown(61)) {
                            this.reloadResources();
                        }

                        if (Keyboard.getEventKey() == 20 && Keyboard.isKeyDown(61)) {
                            this.reloadResources();
                        }

                        if (Keyboard.getEventKey() == 33 && Keyboard.isKeyDown(61)) {
                            boolean var10 = Keyboard.isKeyDown(42) | Keyboard.isKeyDown(54);
                            this.options.setOption(GameOption.RENDER_DISTANCE, var10 ? -1 : 1);
                        }

                        if (Keyboard.getEventKey() == 30 && Keyboard.isKeyDown(61)) {
                            this.worldRenderer.reload();
                        }

                        if (Keyboard.getEventKey() == 35 && Keyboard.isKeyDown(61)) {
                            this.options.advancedItemTooltips = !this.options.advancedItemTooltips;
                            this.options.save();
                        }

                        if (Keyboard.getEventKey() == 48 && Keyboard.isKeyDown(61)) {
                            EntityRenderDispatcher.renderHitboxes = !EntityRenderDispatcher.renderHitboxes;
                        }

                        if (Keyboard.getEventKey() == 25 && Keyboard.isKeyDown(61)) {
                            this.options.pauseOnLostFocus = !this.options.pauseOnLostFocus;
                            this.options.save();
                        }

                        if (Keyboard.getEventKey() == 59) {
                            this.options.hudHidden = !this.options.hudHidden;
                        }

                        if (Keyboard.getEventKey() == 61) {
                            this.options.debugEnabled = !this.options.debugEnabled;
                            this.options.debugProfilerEnabled = Screen.method_21945();
                        }

                        if (this.options.togglePerspectiveKey.wasPressed()) {
                            this.options.perspective++;
                            if (this.options.perspective > 2) {
                                this.options.perspective = 0;
                            }
                        }

                        if (this.options.smoothCameraKey.wasPressed()) {
                            this.options.smoothCameraEnabled = !this.options.smoothCameraEnabled;
                        }
                    }

                    if (this.options.debugEnabled && this.options.debugProfilerEnabled) {
                        if (Keyboard.getEventKey() == 11) {
                            this.handleProfilerKeyPress(0);
                        }

                        for (int var11 = 0; var11 < 9; var11++) {
                            if (Keyboard.getEventKey() == 2 + var11) {
                                this.handleProfilerKeyPress(var11 + 1);
                            }
                        }
                    }
                }
            }

            for (int var12 = 0; var12 < 9; var12++) {
                if (this.options.hotbarKeys[var12].wasPressed()) {
                    this.field_3805.inventory.selectedSlot = var12;
                }
            }

            boolean var13 = this.options.field_7671 != ChatVisibility.HIDDEN;

            while (this.options.inventoryKey.wasPressed()) {
                if (this.interactionManager.hasRidingInventory()) {
                    this.field_3805.method_5712();
                } else {
                    this.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(class_2055.OPEN_INVENTORY_ACHIEVEMENT));
                    this.setScreen(new SurvivalInventoryScreen(this.field_3805));
                }
            }

            while (this.options.dropKey.wasPressed()) {
                this.field_3805.dropSelectedItem(Screen.method_21944());
            }

            while (this.options.chatKey.wasPressed() && var13) {
                this.setScreen(new ChatScreen());
            }

            if (this.currentScreen == null && this.options.commandKey.wasPressed() && var13) {
                this.setScreen(new ChatScreen("/"));
            }

            if (this.field_3805.isUsingItem()) {
                if (!this.options.useKey.isPressed()) {
                    this.interactionManager.stopUsingItem(this.field_3805);
                }

                while (this.options.attackKey.wasPressed()) {
                }

                while (this.options.useKey.wasPressed()) {
                }

                while (this.options.pickItemKey.wasPressed()) {
                }
            } else {
                while (this.options.attackKey.wasPressed()) {
                    this.doAttack();
                }

                while (this.options.useKey.wasPressed()) {
                    this.doUse();
                }

                while (this.options.pickItemKey.wasPressed()) {
                    this.doPick();
                }
            }

            if (this.options.useKey.isPressed() && this.blockPlaceDelay == 0 && !this.field_3805.isUsingItem()) {
                this.doUse();
            }

            this.handleBlockBreaking(this.currentScreen == null && this.options.attackKey.isPressed() && this.focused);
        }

        if (this.world != null) {
            if (this.field_3805 != null) {
                this.joinPlayerCounter++;
                if (this.joinPlayerCounter == 30) {
                    this.joinPlayerCounter = 0;
                    this.world.loadEntity(this.field_3805);
                }
            }

            this.profiler.swap("gameRenderer");
            if (!this.paused) {
                this.gameRenderer.tick();
            }

            this.profiler.swap("levelRenderer");
            if (!this.paused) {
                this.worldRenderer.tick();
            }

            this.profiler.swap("level");
            if (!this.paused) {
                if (this.world.field_4553 > 0) {
                    this.world.field_4553--;
                }

                this.world.tickEntities();
            }
        }

        if (!this.paused) {
            this.musicTracker.tick();
            this.soundManager.tick();
        }

        if (this.world != null) {
            if (!this.paused) {
                this.world.setMobSpawning(this.world.difficulty != Difficulty.PEACEFUL, true);

                try {
                    this.world.tick();
                } catch (Throwable var7) {
                    CrashReport var16 = CrashReport.create(var7, "Exception in world tick");
                    if (this.world == null) {
                        CrashReportSection var18 = var16.addElement("Affected level");
                        var18.add("Problem", "Level is null!");
                    } else {
                        this.world.addToCrashReport(var16);
                    }

                    throw new CrashException(var16);
                }
            }

            this.profiler.swap("animateTick");
            if (!this.paused && this.world != null) {
                this.world.spawnRandomParticles(MathHelper.floor(this.field_3805.x), MathHelper.floor(this.field_3805.y), MathHelper.floor(this.field_3805.z));
            }

            this.profiler.swap("particles");
            if (!this.paused) {
                this.particleManager.tick();
            }
        } else if (this.clientConnection != null) {
            this.profiler.swap("pendingConnection");
            this.clientConnection.tick();
        }

        this.profiler.pop();
        this.sysTime = getTime();
    }

    public void startIntegratedServer(String var1, String var2, LevelInfo var3) {
        this.connect(null);
        System.gc();
        SaveHandler var4 = this.currentSave.createSaveHandler(var1, false);
        LevelProperties var5 = var4.getLevelProperties();
        if (var5 == null && var3 != null) {
            var5 = new LevelProperties(var3, var1);
            var4.saveWorld(var5);
        }

        if (var3 == null) {
            var3 = new LevelInfo(var5);
        }

        try {
            this.server = new IntegratedServer(this, var1, var2, var3);
            this.server.startServerThread();
            this.isIntegratedServerRunning = true;
        } catch (Throwable var10) {
            CrashReport var7 = CrashReport.create(var10, "Starting integrated server");
            CrashReportSection var8 = var7.addElement("Starting integrated server");
            var8.add("Level ID", var1);
            var8.add("Level Name", var2);
            throw new CrashException(var7);
        }

        this.loadingScreenRenderer.setTitle(I18n.translate("menu.loadingLevel"));

        while (!this.server.isLoading()) {
            String var6 = this.server.getServerOperation();
            if (var6 != null) {
                this.loadingScreenRenderer.setTask(I18n.translate(var6));
            } else {
                this.loadingScreenRenderer.setTask("");
            }

            try {
                Thread.sleep(200L);
            } catch (InterruptedException var9) {
            }
        }

        this.setScreen(null);
        SocketAddress var11 = this.server.getNetworkIo().bindLocal();
        ClientConnection var12 = ClientConnection.connectLocal(var11);
        var12.setPacketListener(new ClientLoginNetworkHandler(var12, this, null));
        var12.send(new HandshakeC2SPacket(5, var11.toString(), 0, NetworkState.LOGIN));
        var12.send(new LoginHelloC2SPacket(this.getSession().getProfile()));
        this.clientConnection = var12;
    }

    public void connect(ClientWorld var1) {
        this.connect(var1, "");
    }

    public void connect(ClientWorld var1, String var2) {
        if (var1 == null) {
            ClientPlayNetworkHandler var3 = this.getNetworkHandler();
            if (var3 != null) {
                var3.clearWorld();
            }

            if (this.server != null) {
                this.server.stopRunning();
            }

            this.server = null;
            this.notification.reset();
            this.gameRenderer.getMapRenderer().clearStateTextures();
        }

        this.field_6279 = null;
        this.clientConnection = null;
        if (this.loadingScreenRenderer != null) {
            this.loadingScreenRenderer.setTitleAndTask(var2);
            this.loadingScreenRenderer.setTask("");
        }

        if (var1 == null && this.world != null) {
            if (this.loader.getServerContainer() != null) {
                this.method_6624();
            }

            this.loader.clear();
            this.setCurrentServerEntry(null);
            this.isIntegratedServerRunning = false;
        }

        this.soundManager.stopAll();
        this.world = var1;
        if (var1 != null) {
            if (this.worldRenderer != null) {
                this.worldRenderer.setWorld(var1);
            }

            if (this.particleManager != null) {
                this.particleManager.setWorld(var1);
            }

            if (this.field_3805 == null) {
                this.field_3805 = this.interactionManager.method_1232(var1, new StatHandler());
                this.interactionManager.flipPlayer(this.field_3805);
            }

            this.field_3805.afterSpawn();
            var1.spawnEntity(this.field_3805);
            this.field_3805.input = new KeyboardInput(this.options);
            this.interactionManager.copyAbilities(this.field_3805);
            this.field_6279 = this.field_3805;
        } else {
            this.currentSave.clearAll();
            this.field_3805 = null;
        }

        System.gc();
        this.sysTime = 0L;
    }

    public String method_2955() {
        return this.worldRenderer.getChunksDebugString();
    }

    public String method_2956() {
        return this.worldRenderer.getEntitiesDebugString();
    }

    public String method_2957() {
        return this.world.getDebugString();
    }

    public String method_2958() {
        return "P: " + this.particleManager.getDebugString() + ". T: " + this.world.addDetailsToCrashReport();
    }

    public void setDimensionAndSpawn(int var1) {
        this.world.setDefaultSpawnClient();
        this.world.clearEntities();
        int var2 = 0;
        String var3 = null;
        if (this.field_3805 != null) {
            var2 = this.field_3805.getEntityId();
            this.world.removeEntity(this.field_3805);
            var3 = this.field_3805.method_5713();
        }

        this.field_6279 = null;
        this.field_3805 = this.interactionManager.method_1232(this.world, this.field_3805 == null ? new StatHandler() : this.field_3805.method_6844());
        this.field_3805.dimension = var1;
        this.field_6279 = this.field_3805;
        this.field_3805.afterSpawn();
        this.field_3805.method_5711(var3);
        this.world.spawnEntity(this.field_3805);
        this.interactionManager.flipPlayer(this.field_3805);
        this.field_3805.input = new KeyboardInput(this.options);
        this.field_3805.setEntityId(var2);
        this.interactionManager.copyAbilities(this.field_3805);
        if (this.currentScreen instanceof DeathScreen) {
            this.setScreen(null);
        }
    }

    public final boolean isDemo() {
        return this.isDemo;
    }

    public ClientPlayNetworkHandler getNetworkHandler() {
        return this.field_3805 != null ? this.field_3805.field_1667 : null;
    }

    public static boolean isHudEnabled() {
        return instance == null || !instance.options.hudHidden;
    }

    public static boolean isFancyGraphicsEnabled() {
        return instance != null && instance.options.fancyGraphics;
    }

    public static boolean isAmbientOcclusionEnabled() {
        return instance != null && instance.options.ao != 0;
    }

    private void doPick() {
        if (this.result != null) {
            boolean var1 = this.field_3805.abilities.creativeMode;
            int var3 = 0;
            boolean var4 = false;
            Item var2;
            if (this.result.hitResult == HitResultType.BLOCK) {
                int var5 = this.result.x;
                int var6 = this.result.y;
                int var7 = this.result.z;
                Block var8 = this.world.getBlock(var5, var6, var7);
                if (var8.getMaterial() == Material.AIR) {
                    return;
                }

                var2 = var8.method_407(this.world, var5, var6, var7);
                if (var2 == null) {
                    return;
                }

                var4 = var2.isUnbreakable();
                Block var9 = var2 instanceof BlockItem && !var8.isFlowerPot() ? Block.getBlockFromItem(var2) : var8;
                var3 = var9.method_463(this.world, var5, var6, var7);
            } else {
                if (this.result.hitResult != HitResultType.ENTITY || this.result.entity == null || !var1) {
                    return;
                }

                if (this.result.entity instanceof PaintingEntity) {
                    var2 = Items.PAINTING;
                } else if (this.result.entity instanceof LeashKnotEntity) {
                    var2 = Items.LEAD;
                } else if (this.result.entity instanceof ItemFrameEntity) {
                    ItemFrameEntity var10 = (ItemFrameEntity)this.result.entity;
                    ItemStack var13 = var10.getHeldItemStack();
                    if (var13 == null) {
                        var2 = Items.ITEM_FRAME;
                    } else {
                        var2 = var13.getItem();
                        var3 = var13.getData();
                        var4 = true;
                    }
                } else if (this.result.entity instanceof AbstractMinecartEntity) {
                    AbstractMinecartEntity var11 = (AbstractMinecartEntity)this.result.entity;
                    if (var11.method_5417() == 2) {
                        var2 = Items.MINECART_WITH_FURNACE;
                    } else if (var11.method_5417() == 1) {
                        var2 = Items.MINECART_WITH_CHEST;
                    } else if (var11.method_5417() == 3) {
                        var2 = Items.MINECART_WITH_TNT;
                    } else if (var11.method_5417() == 5) {
                        var2 = Items.MINECART_WITH_HOPPER;
                    } else if (var11.method_5417() == 6) {
                        var2 = Items.MINECART_WITH_COMMAND_BLOCK;
                    } else {
                        var2 = Items.MINECART;
                    }
                } else if (this.result.entity instanceof BoatEntity) {
                    var2 = Items.BOAT;
                } else {
                    var2 = Items.SPAWN_EGG;
                    var3 = EntityType.getIdByEntity(this.result.entity);
                    var4 = true;
                    if (var3 <= 0 || !EntityType.field_3267.containsKey(var3)) {
                        return;
                    }
                }
            }

            this.field_3805.inventory.addPickBlock(var2, var3, var4, var1);
            if (var1) {
                int var12 = this.field_3805.playerScreenHandler.slots.size() - 9 + this.field_3805.inventory.selectedSlot;
                this.interactionManager.clickCreativeStack(this.field_3805.inventory.getInvStack(this.field_3805.inventory.selectedSlot), var12);
            }
        }
    }

    public CrashReport addSystemDetailsToCrashReport(CrashReport var1) {
        var1.getSystemDetailsSection().add("Launched Version", new LaunchedVersionProvider(this));
        var1.getSystemDetailsSection().add("LWJGL", new LWJGLProvider(this));
        var1.getSystemDetailsSection().add("OpenGL", new OpenGLProvider(this));
        var1.getSystemDetailsSection().add("GL Caps", new class_1795(this));
        var1.getSystemDetailsSection().add("Is Modded", new IsClientModdedProvider(this));
        var1.getSystemDetailsSection().add("Type", new ClientTypeProvider(this));
        var1.getSystemDetailsSection().add("Resource Packs", new ResourcePackProvider(this));
        var1.getSystemDetailsSection().add("Current Language", new CurrentLanguageProvider(this));
        var1.getSystemDetailsSection().add("Profiler Position", new ProfilerPositionProvider(this));
        var1.getSystemDetailsSection().add("Vec3 Pool Size", new ClientVec3dPoolSizeProvider(this));
        var1.getSystemDetailsSection().add("Anisotropic Filtering", new class_1791(this));
        if (this.world != null) {
            this.world.addToCrashReport(var1);
        }

        return var1;
    }

    public static MinecraftClient getInstance() {
        return instance;
    }

    public void method_6624() {
        this.field_3789 = true;
    }

    @Override
    public void addSnooperInfo(Snooper var1) {
        var1.addGameInfo("fps", currentFps);
        var1.addGameInfo("vsync_enabled", this.options.vsync);
        var1.addGameInfo("display_frequency", Display.getDisplayMode().getFrequency());
        var1.addGameInfo("display_type", this.fullscreen ? "fullscreen" : "windowed");
        var1.addGameInfo("run_time", (MinecraftServer.getTimeMillis() - var1.getStartTime()) / 60L * 1000L);
        var1.addGameInfo("resource_packs", this.loader.getSelectedResourcePacks().size());
        int var2 = 0;

        for (class_1659 var4 : this.loader.getSelectedResourcePacks()) {
            var1.addGameInfo("resource_pack[" + var2++ + "]", var4.method_5914());
        }

        if (this.server != null && this.server.getSnooper() != null) {
            var1.addGameInfo("snooper_partner", this.server.getSnooper().getSnooperToken());
        }
    }

    @Override
    public void addSnooper(Snooper var1) {
        var1.addSystemInfo("opengl_version", GL11.glGetString(7938));
        var1.addSystemInfo("opengl_vendor", GL11.glGetString(7936));
        var1.addSystemInfo("client_brand", ClientBrandRetriever.getClientModName());
        var1.addSystemInfo("launched_version", this.gameVersion);
        ContextCapabilities var2 = GLContext.getCapabilities();
        var1.addSystemInfo("gl_caps[ARB_arrays_of_arrays]", var2.GL_ARB_arrays_of_arrays);
        var1.addSystemInfo("gl_caps[ARB_base_instance]", var2.GL_ARB_base_instance);
        var1.addSystemInfo("gl_caps[ARB_blend_func_extended]", var2.GL_ARB_blend_func_extended);
        var1.addSystemInfo("gl_caps[ARB_clear_buffer_object]", var2.GL_ARB_clear_buffer_object);
        var1.addSystemInfo("gl_caps[ARB_color_buffer_float]", var2.GL_ARB_color_buffer_float);
        var1.addSystemInfo("gl_caps[ARB_compatibility]", var2.GL_ARB_compatibility);
        var1.addSystemInfo("gl_caps[ARB_compressed_texture_pixel_storage]", var2.GL_ARB_compressed_texture_pixel_storage);
        var1.addSystemInfo("gl_caps[ARB_compute_shader]", var2.GL_ARB_compute_shader);
        var1.addSystemInfo("gl_caps[ARB_copy_buffer]", var2.GL_ARB_copy_buffer);
        var1.addSystemInfo("gl_caps[ARB_copy_image]", var2.GL_ARB_copy_image);
        var1.addSystemInfo("gl_caps[ARB_depth_buffer_float]", var2.GL_ARB_depth_buffer_float);
        var1.addSystemInfo("gl_caps[ARB_compute_shader]", var2.GL_ARB_compute_shader);
        var1.addSystemInfo("gl_caps[ARB_copy_buffer]", var2.GL_ARB_copy_buffer);
        var1.addSystemInfo("gl_caps[ARB_copy_image]", var2.GL_ARB_copy_image);
        var1.addSystemInfo("gl_caps[ARB_depth_buffer_float]", var2.GL_ARB_depth_buffer_float);
        var1.addSystemInfo("gl_caps[ARB_depth_clamp]", var2.GL_ARB_depth_clamp);
        var1.addSystemInfo("gl_caps[ARB_depth_texture]", var2.GL_ARB_depth_texture);
        var1.addSystemInfo("gl_caps[ARB_draw_buffers]", var2.GL_ARB_draw_buffers);
        var1.addSystemInfo("gl_caps[ARB_draw_buffers_blend]", var2.GL_ARB_draw_buffers_blend);
        var1.addSystemInfo("gl_caps[ARB_draw_elements_base_vertex]", var2.GL_ARB_draw_elements_base_vertex);
        var1.addSystemInfo("gl_caps[ARB_draw_indirect]", var2.GL_ARB_draw_indirect);
        var1.addSystemInfo("gl_caps[ARB_draw_instanced]", var2.GL_ARB_draw_instanced);
        var1.addSystemInfo("gl_caps[ARB_explicit_attrib_location]", var2.GL_ARB_explicit_attrib_location);
        var1.addSystemInfo("gl_caps[ARB_explicit_uniform_location]", var2.GL_ARB_explicit_uniform_location);
        var1.addSystemInfo("gl_caps[ARB_fragment_layer_viewport]", var2.GL_ARB_fragment_layer_viewport);
        var1.addSystemInfo("gl_caps[ARB_fragment_program]", var2.GL_ARB_fragment_program);
        var1.addSystemInfo("gl_caps[ARB_fragment_shader]", var2.GL_ARB_fragment_shader);
        var1.addSystemInfo("gl_caps[ARB_fragment_program_shadow]", var2.GL_ARB_fragment_program_shadow);
        var1.addSystemInfo("gl_caps[ARB_framebuffer_object]", var2.GL_ARB_framebuffer_object);
        var1.addSystemInfo("gl_caps[ARB_framebuffer_sRGB]", var2.GL_ARB_framebuffer_sRGB);
        var1.addSystemInfo("gl_caps[ARB_geometry_shader4]", var2.GL_ARB_geometry_shader4);
        var1.addSystemInfo("gl_caps[ARB_gpu_shader5]", var2.GL_ARB_gpu_shader5);
        var1.addSystemInfo("gl_caps[ARB_half_float_pixel]", var2.GL_ARB_half_float_pixel);
        var1.addSystemInfo("gl_caps[ARB_half_float_vertex]", var2.GL_ARB_half_float_vertex);
        var1.addSystemInfo("gl_caps[ARB_instanced_arrays]", var2.GL_ARB_instanced_arrays);
        var1.addSystemInfo("gl_caps[ARB_map_buffer_alignment]", var2.GL_ARB_map_buffer_alignment);
        var1.addSystemInfo("gl_caps[ARB_map_buffer_range]", var2.GL_ARB_map_buffer_range);
        var1.addSystemInfo("gl_caps[ARB_multisample]", var2.GL_ARB_multisample);
        var1.addSystemInfo("gl_caps[ARB_multitexture]", var2.GL_ARB_multitexture);
        var1.addSystemInfo("gl_caps[ARB_occlusion_query2]", var2.GL_ARB_occlusion_query2);
        var1.addSystemInfo("gl_caps[ARB_pixel_buffer_object]", var2.GL_ARB_pixel_buffer_object);
        var1.addSystemInfo("gl_caps[ARB_seamless_cube_map]", var2.GL_ARB_seamless_cube_map);
        var1.addSystemInfo("gl_caps[ARB_shader_objects]", var2.GL_ARB_shader_objects);
        var1.addSystemInfo("gl_caps[ARB_shader_stencil_export]", var2.GL_ARB_shader_stencil_export);
        var1.addSystemInfo("gl_caps[ARB_shader_texture_lod]", var2.GL_ARB_shader_texture_lod);
        var1.addSystemInfo("gl_caps[ARB_shadow]", var2.GL_ARB_shadow);
        var1.addSystemInfo("gl_caps[ARB_shadow_ambient]", var2.GL_ARB_shadow_ambient);
        var1.addSystemInfo("gl_caps[ARB_stencil_texturing]", var2.GL_ARB_stencil_texturing);
        var1.addSystemInfo("gl_caps[ARB_sync]", var2.GL_ARB_sync);
        var1.addSystemInfo("gl_caps[ARB_tessellation_shader]", var2.GL_ARB_tessellation_shader);
        var1.addSystemInfo("gl_caps[ARB_texture_border_clamp]", var2.GL_ARB_texture_border_clamp);
        var1.addSystemInfo("gl_caps[ARB_texture_buffer_object]", var2.GL_ARB_texture_buffer_object);
        var1.addSystemInfo("gl_caps[ARB_texture_cube_map]", var2.GL_ARB_texture_cube_map);
        var1.addSystemInfo("gl_caps[ARB_texture_cube_map_array]", var2.GL_ARB_texture_cube_map_array);
        var1.addSystemInfo("gl_caps[ARB_texture_non_power_of_two]", var2.GL_ARB_texture_non_power_of_two);
        var1.addSystemInfo("gl_caps[ARB_uniform_buffer_object]", var2.GL_ARB_uniform_buffer_object);
        var1.addSystemInfo("gl_caps[ARB_vertex_blend]", var2.GL_ARB_vertex_blend);
        var1.addSystemInfo("gl_caps[ARB_vertex_buffer_object]", var2.GL_ARB_vertex_buffer_object);
        var1.addSystemInfo("gl_caps[ARB_vertex_program]", var2.GL_ARB_vertex_program);
        var1.addSystemInfo("gl_caps[ARB_vertex_shader]", var2.GL_ARB_vertex_shader);
        var1.addSystemInfo("gl_caps[EXT_bindable_uniform]", var2.GL_EXT_bindable_uniform);
        var1.addSystemInfo("gl_caps[EXT_blend_equation_separate]", var2.GL_EXT_blend_equation_separate);
        var1.addSystemInfo("gl_caps[EXT_blend_func_separate]", var2.GL_EXT_blend_func_separate);
        var1.addSystemInfo("gl_caps[EXT_blend_minmax]", var2.GL_EXT_blend_minmax);
        var1.addSystemInfo("gl_caps[EXT_blend_subtract]", var2.GL_EXT_blend_subtract);
        var1.addSystemInfo("gl_caps[EXT_draw_instanced]", var2.GL_EXT_draw_instanced);
        var1.addSystemInfo("gl_caps[EXT_framebuffer_multisample]", var2.GL_EXT_framebuffer_multisample);
        var1.addSystemInfo("gl_caps[EXT_framebuffer_object]", var2.GL_EXT_framebuffer_object);
        var1.addSystemInfo("gl_caps[EXT_framebuffer_sRGB]", var2.GL_EXT_framebuffer_sRGB);
        var1.addSystemInfo("gl_caps[EXT_geometry_shader4]", var2.GL_EXT_geometry_shader4);
        var1.addSystemInfo("gl_caps[EXT_gpu_program_parameters]", var2.GL_EXT_gpu_program_parameters);
        var1.addSystemInfo("gl_caps[EXT_gpu_shader4]", var2.GL_EXT_gpu_shader4);
        var1.addSystemInfo("gl_caps[EXT_multi_draw_arrays]", var2.GL_EXT_multi_draw_arrays);
        var1.addSystemInfo("gl_caps[EXT_packed_depth_stencil]", var2.GL_EXT_packed_depth_stencil);
        var1.addSystemInfo("gl_caps[EXT_paletted_texture]", var2.GL_EXT_paletted_texture);
        var1.addSystemInfo("gl_caps[EXT_rescale_normal]", var2.GL_EXT_rescale_normal);
        var1.addSystemInfo("gl_caps[EXT_separate_shader_objects]", var2.GL_EXT_separate_shader_objects);
        var1.addSystemInfo("gl_caps[EXT_shader_image_load_store]", var2.GL_EXT_shader_image_load_store);
        var1.addSystemInfo("gl_caps[EXT_shadow_funcs]", var2.GL_EXT_shadow_funcs);
        var1.addSystemInfo("gl_caps[EXT_shared_texture_palette]", var2.GL_EXT_shared_texture_palette);
        var1.addSystemInfo("gl_caps[EXT_stencil_clear_tag]", var2.GL_EXT_stencil_clear_tag);
        var1.addSystemInfo("gl_caps[EXT_stencil_two_side]", var2.GL_EXT_stencil_two_side);
        var1.addSystemInfo("gl_caps[EXT_stencil_wrap]", var2.GL_EXT_stencil_wrap);
        var1.addSystemInfo("gl_caps[EXT_texture_3d]", var2.GL_EXT_texture_3d);
        var1.addSystemInfo("gl_caps[EXT_texture_array]", var2.GL_EXT_texture_array);
        var1.addSystemInfo("gl_caps[EXT_texture_buffer_object]", var2.GL_EXT_texture_buffer_object);
        var1.addSystemInfo("gl_caps[EXT_texture_filter_anisotropic]", var2.GL_EXT_texture_filter_anisotropic);
        var1.addSystemInfo("gl_caps[EXT_texture_integer]", var2.GL_EXT_texture_integer);
        var1.addSystemInfo("gl_caps[EXT_texture_lod_bias]", var2.GL_EXT_texture_lod_bias);
        var1.addSystemInfo("gl_caps[EXT_texture_sRGB]", var2.GL_EXT_texture_sRGB);
        var1.addSystemInfo("gl_caps[EXT_vertex_shader]", var2.GL_EXT_vertex_shader);
        var1.addSystemInfo("gl_caps[EXT_vertex_weighting]", var2.GL_EXT_vertex_weighting);
        var1.addSystemInfo("gl_caps[gl_max_vertex_uniforms]", GL11.glGetInteger(35658));
        GL11.glGetError();
        var1.addSystemInfo("gl_caps[gl_max_fragment_uniforms]", GL11.glGetInteger(35657));
        GL11.glGetError();
        var1.addSystemInfo("gl_caps[gl_max_vertex_attribs]", GL11.glGetInteger(34921));
        GL11.glGetError();
        var1.addSystemInfo("gl_caps[gl_max_vertex_texture_image_units]", GL11.glGetInteger(35660));
        GL11.glGetError();
        var1.addSystemInfo("gl_caps[gl_max_texture_image_units]", GL11.glGetInteger(34930));
        GL11.glGetError();
        var1.addSystemInfo("gl_caps[gl_max_texture_image_units]", GL11.glGetInteger(35071));
        GL11.glGetError();
        var1.addSystemInfo("gl_max_texture_size", getMaxTextureSize());
    }

    public static int getMaxTextureSize() {
        for (short var0 = 16384; var0 > 0; var0 >>= 1) {
            GL11.glTexImage2D(32868, 0, 6408, var0, var0, 0, 6408, 5121, (ByteBuffer)null);
            int var1 = GL11.glGetTexLevelParameteri(32868, 0, 4096);
            if (var1 != 0) {
                return var0;
            }
        }

        return -1;
    }

    @Override
    public boolean isSnooperEnabled() {
        return this.options.snopperEnabled;
    }

    public void setCurrentServerEntry(ServerInfo var1) {
        this.currentServerEntry = var1;
    }

    public ServerInfo getCurrentServerEntry() {
        return this.currentServerEntry;
    }

    public boolean isIntegratedServerRunning() {
        return this.isIntegratedServerRunning;
    }

    public boolean isInSingleplayer() {
        return this.isIntegratedServerRunning && this.server != null;
    }

    public IntegratedServer getServer() {
        return this.server;
    }

    public static void stopServer() {
        if (instance != null) {
            IntegratedServer var0 = instance.getServer();
            if (var0 != null) {
                var0.stopServer();
            }
        }
    }

    public Snooper getSnooper() {
        return this.snooper;
    }

    public static long getTime() {
        return Sys.getTime() * 1000L / Sys.getTimerResolution();
    }

    public boolean isFullscreen() {
        return this.fullscreen;
    }

    public Session getSession() {
        return this.session;
    }

    public Multimap method_6626() {
        return this.field_7618;
    }

    public Proxy getNetworkProxy() {
        return this.networkProxy;
    }

    public TextureManager getTextureManager() {
        return this.textureManager;
    }

    public ResourceManager getResourceManager() {
        return this.resourceManager;
    }

    public ResourcePackLoader getResourcePackLoader() {
        return this.loader;
    }

    public LanguageManager getLanguageManager() {
        return this.languageManager;
    }

    public SpriteAtlasTexture getSpriteAtlasTexture() {
        return this.texture;
    }

    public boolean is64Bit() {
        return this.is64Bit;
    }

    public boolean isPaused() {
        return this.paused;
    }

    public SoundManager getSoundManager() {
        return this.soundManager;
    }

    public class_1905 method_6631() {
        if (this.currentScreen instanceof CreditsScreen) {
            return class_1905.CREDITS;
        }

        if (this.field_3805 != null) {
            if (this.field_3805.world.dimension instanceof TheNetherDimension) {
                return class_1905.NETHER;
            } else if (this.field_3805.world.dimension instanceof TheEndDimension) {
                return BossBar.name != null && BossBar.framesToLive > 0 ? class_1905.END_BOSS : class_1905.END;
            } else {
                return this.field_3805.abilities.creativeMode && this.field_3805.abilities.allowFlying ? class_1905.CREATIVE : class_1905.GAME;
            }
        } else {
            return class_1905.MENU;
        }
    }

    public TwitchStreamProvider getTwitchStreamProvider() {
        return this.twitchStreamProvider;
    }

    public void handleKeyInput() {
        int var1 = Keyboard.getEventKey();
        if (var1 != 0 && !Keyboard.isRepeatEvent()) {
            if (!(this.currentScreen instanceof ControlsOptionsScreen) || ((ControlsOptionsScreen)this.currentScreen).time <= getTime() - 20L) {
                if (Keyboard.getEventKeyState()) {
                    if (var1 == this.options.streamStartStopKey.getCode()) {
                        if (this.getTwitchStreamProvider().isLive()) {
                            this.getTwitchStreamProvider().stopStream();
                        } else if (this.getTwitchStreamProvider().isReady()) {
                            this.setScreen(new ConfirmScreen(new class_1792(this), I18n.translate("stream.confirm_start"), "", 0));
                        } else if (!this.getTwitchStreamProvider().isRunning() || !this.getTwitchStreamProvider().isLoginSuccessful()) {
                            TwitchErrorScreen.openNew(this.currentScreen);
                        } else if (this.world != null) {
                            this.inGameHud.getChatHud().addMessage(new LiteralText("Not ready to start streaming yet!"));
                        }
                    } else if (var1 == this.options.streamPauseUnpauseKey.getCode()) {
                        if (this.getTwitchStreamProvider().isLive()) {
                            if (this.getTwitchStreamProvider().isPaused()) {
                                this.getTwitchStreamProvider().resumeBroadcast();
                            } else {
                                this.getTwitchStreamProvider().pauseBroadcast();
                            }
                        }
                    } else if (var1 == this.options.streamCommercialKey.getCode()) {
                        if (this.getTwitchStreamProvider().isLive()) {
                            this.getTwitchStreamProvider().requestCommercial();
                        }
                    } else if (var1 == this.options.streamToggleMicKey.getCode()) {
                        this.twitchStreamProvider.toggleMic(true);
                    } else if (var1 == this.options.fullscreenKey.getCode()) {
                        this.toggleFullscreen();
                    } else if (var1 == this.options.screenshotKey.getCode()) {
                        this.inGameHud.getChatHud().addMessage(ScreenshotUtils.saveScreenshot(this.runDirectory, this.width, this.height, this.fbo));
                    }
                } else if (var1 == this.options.streamToggleMicKey.getCode()) {
                    this.twitchStreamProvider.toggleMic(false);
                }
            }
        }
    }

    public ListenableFuture execute(Callable var1) {
        Validate.notNull(var1);
        if (!this.method_6640()) {
            ListenableFutureTask var2 = ListenableFutureTask.create(var1);
            synchronized (this.tasks) {
                this.tasks.add(var2);
                return var2;
            }
        } else {
            try {
                return Futures.immediateFuture(var1.call());
            } catch (Exception var6) {
                return Futures.immediateFailedCheckedFuture(var6);
            }
        }
    }

    public ListenableFuture method_6635(Runnable var1) {
        Validate.notNull(var1);
        return this.execute(Executors.callable(var1));
    }

    public boolean method_6640() {
        return Thread.currentThread() == this.currentThread;
    }

    public MinecraftSessionService getSessionService() {
        return this.sessionService;
    }

    public PlayerSkinProvider getSkinProvider() {
        return this.skinProvider;
    }
}

