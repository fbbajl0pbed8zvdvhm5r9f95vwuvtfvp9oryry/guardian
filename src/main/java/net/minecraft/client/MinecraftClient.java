package net.minecraft.client;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.Proxy;
import java.net.SocketAddress;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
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
import net.minecraft.class_4716;
import net.minecraft.class_4717;
import net.minecraft.class_4718;
import net.minecraft.class_4719;
import net.minecraft.class_4720;
import net.minecraft.class_4721;
import net.minecraft.class_4722;
import net.minecraft.class_4723;
import net.minecraft.class_4725;
import net.minecraft.class_4726;
import net.minecraft.class_4727;
import net.minecraft.class_4728;
import net.minecraft.class_4729;
import net.minecraft.class_4730;
import net.minecraft.class_4731;
import net.minecraft.class_4732;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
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
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.BakedModelManager;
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
import net.minecraft.client.util.NullTwitchStream;
import net.minecraft.client.util.OperatingSystem;
import net.minecraft.client.util.ScreenshotUtils;
import net.minecraft.client.util.Session;
import net.minecraft.client.util.TwitchStreamProvider;
import net.minecraft.client.util.Window;
import net.minecraft.client.world.BuiltChunk;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeashKnotEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.player.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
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
import net.minecraft.util.MetricsData;
import net.minecraft.util.ThreadExecutor;
import net.minecraft.util.Util;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.BlockPos;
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
import org.apache.commons.io.IOUtils;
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
public class MinecraftClient implements ThreadExecutor, Snoopable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MOJANG_LOGO_TEXTURE = new Identifier("textures/gui/title/mojang.png");
    public static final boolean IS_MAC = Util.method_6318() == OperatingSystem.OSX;
    public static byte[] memoryReservedForCrash = new byte[10485760];
    private static final List DISPLAY_MODES = Lists.newArrayList(new DisplayMode(2560, 1600), new DisplayMode(2880, 1800));
    private final File resourcePackDir;
    private final PropertyMap twitchPropertyMap;
    private final PropertyMap sessionPropertyMap;
    private ServerInfo currentServerEntry;
    private TextureManager textureManager;
    private static MinecraftClient instance;
    public ClientPlayerInteractionManager interactionManager;
    private boolean fullscreen;
    private boolean glErrors = true;
    private boolean crashed;
    private CrashReport crashReport;
    public int width;
    public int height;
    private ClientTickTracker ticker = new ClientTickTracker(20.0F);
    private Snooper snooper = new Snooper("client", this, MinecraftServer.getTimeMillis());
    public ClientWorld world;
    public WorldRenderer worldRenderer;
    private EntityRenderDispatcher entityRenderDispatcher;
    private ItemRenderer itemRenderer;
    private HeldItemRenderer heldItemRenderer;
    public ClientPlayerEntity player;
    private Entity cameraEntity;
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
    private String serverAddress;
    private int serverPort;
    public boolean focused;
    long sysTime = getTime();
    private int joinPlayerCounter;
    public final MetricsData metricsData = new MetricsData();
    long nanoTime = System.nanoTime();
    private final boolean is64Bit;
    private final boolean isDemo;
    private ClientConnection clientConnection;
    private boolean isIntegratedServerRunning;
    public final Profiler profiler = new Profiler();
    private long f3CTime = -1L;
    private ReloadableResourceManager resourceManager;
    private final MetadataSerializer metadataSerializer = new MetadataSerializer();
    private final List resourcePacks = Lists.newArrayList();
    private final DefaultResourcePack defaultResourcePack;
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
    private long frameTime = 0L;
    private final Thread currentThread = Thread.currentThread();
    private BakedModelManager modelManager;
    private BlockRenderManager blockRenderManager;
    volatile boolean running = true;
    public String fpsDebugString = "";
    public boolean wireFrame = false;
    public boolean chunkPath = false;
    public boolean chunkVisibility = false;
    public boolean chunkCullingEnabled = true;
    long time = getTime();
    int fpsCounter;
    long debugTime = -1L;
    private String openProfilerSection = "root";

    public MinecraftClient(RunArgs var1) {
        instance = this;
        this.runDirectory = var1.field_10521.field_10528;
        this.assetDirectory = var1.field_10521.field_10530;
        this.resourcePackDir = var1.field_10521.field_10529;
        this.gameVersion = var1.field_10522.field_10533;
        this.twitchPropertyMap = var1.field_10519.field_10537;
        this.sessionPropertyMap = var1.field_10519.field_10538;
        this.defaultResourcePack = new DefaultResourcePack(new AssetsIndex(var1.field_10521.field_10530, var1.field_10521.field_10531).getIndex());
        this.networkProxy = var1.field_10519.field_10539 == null ? Proxy.NO_PROXY : var1.field_10519.field_10539;
        this.sessionService = new YggdrasilAuthenticationService(var1.field_10519.field_10539, UUID.randomUUID().toString()).createMinecraftSessionService();
        this.session = var1.field_10519.field_10536;
        LOGGER.info("Setting user: " + this.session.getUsername());
        LOGGER.info("(Session ID is " + this.session.getSessionId() + ")");
        this.isDemo = var1.field_10522.field_10532;
        this.width = var1.field_10520.field_10524 > 0 ? var1.field_10520.field_10524 : 1;
        this.height = var1.field_10520.field_10525 > 0 ? var1.field_10520.field_10525 : 1;
        this.tempWidth = var1.field_10520.field_10524;
        this.tempHeight = var1.field_10520.field_10525;
        this.fullscreen = var1.field_10520.field_10526;
        this.is64Bit = checkIs64Bit();
        this.server = new IntegratedServer(this);
        if (var1.field_10523.field_10534 != null) {
            this.serverAddress = var1.field_10523.field_10534;
            this.serverPort = var1.field_10523.field_10535;
        }

        ImageIO.setUseCache(false);
        Bootstrap.initialize();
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

    private void initializeGame() {
        this.options = new GameOptions(this, this.runDirectory);
        this.resourcePacks.add(this.defaultResourcePack);
        this.initializeTimerHackThread();
        if (this.options.overrideHeight > 0 && this.options.overrideWidth > 0) {
            this.width = this.options.overrideWidth;
            this.height = this.options.overrideHeight;
        }

        LOGGER.info("LWJGL Version: " + Sys.getVersion());
        this.setDefaultIcon();
        this.setDisplayBounds();
        this.setPixelFormat();
        GLX.createContext();
        this.fbo = new Framebuffer(this.width, this.height, true);
        this.fbo.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        this.registerMetadataSerializers();
        this.loader = new ResourcePackLoader(
            this.resourcePackDir, new File(this.runDirectory, "server-resource-packs"), this.defaultResourcePack, this.metadataSerializer, this.options
        );
        this.resourceManager = new ReloadableResourceManagerImpl(this.metadataSerializer);
        this.languageManager = new LanguageManager(this.metadataSerializer, this.options.language);
        this.resourceManager.registerListener(this.languageManager);
        this.reloadResources();
        this.textureManager = new TextureManager(this.resourceManager);
        this.resourceManager.registerListener(this.textureManager);
        this.loadLogo(this.textureManager);
        this.initializeStream();
        this.skinProvider = new PlayerSkinProvider(this.textureManager, new File(this.assetDirectory, "skins"), this.sessionService);
        this.currentSave = new AnvilLevelStorage(new File(this.runDirectory, "saves"));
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
        AchievementsAndCriterions.TAKING_INVENTORY.setStatFormatter(new class_4716(this));
        this.mouse = new MouseInput();
        this.setGlErrorMessage("Pre startup");
        GlStateManager.enableTexture();
        GlStateManager.shadeModel(7425);
        GlStateManager.clearDepth(1.0);
        GlStateManager.enableDepthTest();
        GlStateManager.depthFunc(515);
        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.cullFace(1029);
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        GlStateManager.matrixMode(5888);
        this.setGlErrorMessage("Startup");
        this.texture = new SpriteAtlasTexture("textures");
        this.texture.setMaxTextureSize(this.options.mipmapLevels);
        this.textureManager.loadTickableTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX, this.texture);
        this.textureManager.bindTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX);
        this.texture.setFilter(false, this.options.mipmapLevels > 0);
        this.modelManager = new BakedModelManager(this.texture);
        this.resourceManager.registerListener(this.modelManager);
        this.itemRenderer = new ItemRenderer(this.textureManager, this.modelManager);
        this.entityRenderDispatcher = new EntityRenderDispatcher(this.textureManager, this.itemRenderer);
        this.heldItemRenderer = new HeldItemRenderer(this);
        this.resourceManager.registerListener(this.itemRenderer);
        this.gameRenderer = new GameRenderer(this, this.resourceManager);
        this.resourceManager.registerListener(this.gameRenderer);
        this.blockRenderManager = new BlockRenderManager(this.modelManager.getModelShapes(), this.options);
        this.resourceManager.registerListener(this.blockRenderManager);
        this.worldRenderer = new WorldRenderer(this);
        this.resourceManager.registerListener(this.worldRenderer);
        this.notification = new AchievementNotification(this);
        GlStateManager.viewport(0, 0, this.width, this.height);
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
        } catch (OpenGLException var2) {
            this.options.vsync = false;
            this.options.save();
        }

        this.worldRenderer.setupEntityOutlineShader();
    }

    private void registerMetadataSerializers() {
        this.metadataSerializer.register(new TextureMetadataSerializer(), TextureResourceMetadata.class);
        this.metadataSerializer.register(new FontMetadataSerializer(), FontMetadata.class);
        this.metadataSerializer.register(new AnimationMetadataSerializer(), AnimationMetadata.class);
        this.metadataSerializer.register(new PackFormatMetadataSerializer(), ResourcePackMetadata.class);
        this.metadataSerializer.register(new LanguageMetadataSerializer(), LanguageResourceMetadata.class);
    }

    private void initializeStream() {
        try {
            this.twitchStreamProvider = new TwitchAuth(this, Iterables.getFirst(this.twitchPropertyMap.get("twitch_access_token"), null));
        } catch (Throwable var2) {
            this.twitchStreamProvider = new NullTwitchStream(var2);
            LOGGER.error("Couldn't initialize twitch stream");
        }
    }

    private void setPixelFormat() {
        Display.setResizable(true);
        Display.setTitle("Minecraft 1.8.2-pre2");

        try {
            Display.create(new PixelFormat().withDepthBits(24));
        } catch (LWJGLException var4) {
            LOGGER.error("Couldn't set pixel format", var4);

            try {
                Thread.sleep(1000L);
            } catch (InterruptedException var3) {
            }

            if (this.fullscreen) {
                this.updateDisplayMode();
            }

            Display.create();
        }
    }

    private void setDisplayBounds() {
        if (this.fullscreen) {
            Display.setFullscreen(true);
            DisplayMode var1 = Display.getDisplayMode();
            this.width = Math.max(1, var1.getWidth());
            this.height = Math.max(1, var1.getHeight());
        } else {
            Display.setDisplayMode(new DisplayMode(this.width, this.height));
        }
    }

    private void setDefaultIcon() {
        OperatingSystem var1 = Util.method_6318();
        if (var1 != OperatingSystem.OSX) {
            InputStream var2 = null;
            InputStream var3 = null;

            try {
                var2 = this.defaultResourcePack.openFile(new Identifier("icons/icon_16x16.png"));
                var3 = this.defaultResourcePack.openFile(new Identifier("icons/icon_32x32.png"));
                if (var2 != null && var3 != null) {
                    Display.setIcon(new ByteBuffer[]{this.readInputStreamAsImage(var2), this.readInputStreamAsImage(var3)});
                }
            } catch (IOException var8) {
                LOGGER.error("Couldn't set icon", var8);
            } finally {
                IOUtils.closeQuietly(var2);
                IOUtils.closeQuietly(var3);
            }
        }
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

    public String getGameVersion() {
        return this.gameVersion;
    }

    private void initializeTimerHackThread() {
        class_4725 var1 = new class_4725(this, "Timer hack thread");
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
        Bootstrap.println(var1.asString());
        if (var1.getFile() != null) {
            Bootstrap.println("#@!@# Game crashed! Crash report saved to: #@!@# " + var1.getFile());
            System.exit(-1);
        } else if (var1.writeToFile(var3)) {
            Bootstrap.println("#@!@# Game crashed! Crash report saved to: #@!@# " + var3.getAbsolutePath());
            System.exit(-1);
        } else {
            Bootstrap.println("#@?@# Game crashed! Crash report could not be saved. #@?@#");
            System.exit(-2);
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
        HashSet var1 = Sets.newHashSet();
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

    private void loadLogo(TextureManager var1) {
        Window var2 = new Window(this);
        int var3 = var2.getScaleFactor();
        Framebuffer var4 = new Framebuffer(var2.getWidth() * var3, var2.getHeight() * var3, true);
        var4.bind(false);
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0, var2.getWidth(), var2.getHeight(), 0.0, 1000.0, 3000.0);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        GlStateManager.translate(0.0F, 0.0F, -2000.0F);
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        GlStateManager.disableDepthTest();
        GlStateManager.enableTexture();
        InputStream var5 = null;

        try {
            var5 = this.defaultResourcePack.open(MOJANG_LOGO_TEXTURE);
            this.mojang = var1.registerDynamicTexture("logo", new NativeImageBackedTexture(ImageIO.read(var5)));
            var1.bindTexture(this.mojang);
        } catch (IOException var12) {
            LOGGER.error("Unable to load logo: " + MOJANG_LOGO_TEXTURE, var12);
        } finally {
            IOUtils.closeQuietly(var5);
        }

        Tessellator var6 = Tessellator.getInstance();
        BufferBuilder var7 = var6.getBuffer();
        var7.method_21806();
        var7.method_21807(16777215);
        var7.method_9728(0.0, this.height, 0.0, 0.0, 0.0);
        var7.method_9728(this.width, this.height, 0.0, 0.0, 0.0);
        var7.method_9728(this.width, 0.0, 0.0, 0.0, 0.0);
        var7.method_9728(0.0, 0.0, 0.0, 0.0, 0.0);
        var6.draw();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        var7.method_21807(16777215);
        short var8 = 256;
        short var9 = 256;
        this.method_9382((var2.getWidth() - var8) / 2, (var2.getHeight() - var9) / 2, 0, 0, var8, var9);
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        var4.unbind();
        var4.draw(var2.getWidth() * var3, var2.getHeight() * var3);
        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(516, 0.1F);
        this.updateDisplay();
    }

    public void method_9382(int var1, int var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;
        BufferBuilder var9 = Tessellator.getInstance().getBuffer();
        var9.method_21806();
        var9.method_9728(var1 + 0, var2 + var6, 0.0, (var3 + 0) * var7, (var4 + var6) * var8);
        var9.method_9728(var1 + var5, var2 + var6, 0.0, (var3 + var5) * var7, (var4 + var6) * var8);
        var9.method_9728(var1 + var5, var2 + 0, 0.0, (var3 + var5) * var7, (var4 + 0) * var8);
        var9.method_9728(var1 + 0, var2 + 0, 0.0, (var3 + 0) * var7, (var4 + 0) * var8);
        Tessellator.getInstance().draw();
    }

    public LevelStorageAccess getCurrentSave() {
        return this.currentSave;
    }

    public void setScreen(Screen var1) {
        if (this.currentScreen != null) {
            this.currentScreen.removed();
        }

        if (var1 == null && this.world == null) {
            var1 = new TitleScreen();
        } else if (var1 == null && this.player.getHealth() <= 0.0F) {
            var1 = new DeathScreen();
        }

        if (var1 instanceof TitleScreen) {
            this.options.debugEnabled = false;
            this.inGameHud.getChatHud().clear();
        }

        this.currentScreen = var1;
        if (var1 != null) {
            this.grabMouse();
            Window var2 = new Window(this);
            int var3 = var2.getWidth();
            int var4 = var2.getHeight();
            var1.init(this, var3, var4);
            this.skipGameRender = false;
        } else {
            this.soundManager.resumeAll();
            this.closeScreen();
        }
    }

    private void setGlErrorMessage(String var1) {
        if (this.glErrors) {
            int var2 = GL11.glGetError();
            if (var2 != 0) {
                String var3 = GLU.gluErrorString(var2);
                LOGGER.error("########## GL ERROR ##########");
                LOGGER.error("@ " + var1);
                LOGGER.error(var2 + ": " + var3);
            }
        }
    }

    public void stop() {
        try {
            this.twitchStreamProvider.stop();
            LOGGER.info("Stopping!");

            try {
                this.connect(null);
            } catch (Throwable var5) {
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

    private void runGameLoop() {
        long var1 = System.nanoTime();
        this.profiler.push("root");
        if (Display.isCreated() && Display.isCloseRequested()) {
            this.scheduleStop();
        }

        if (this.paused && this.world != null) {
            float var3 = this.ticker.tickDelta;
            this.ticker.tick();
            this.ticker.tickDelta = var3;
        } else {
            this.ticker.tick();
        }

        this.profiler.push("scheduledExecutables");
        synchronized (this.tasks) {
            while (!this.tasks.isEmpty()) {
                Util.executeTask((FutureTask)this.tasks.poll(), LOGGER);
            }
        }

        this.profiler.pop();
        long var11 = System.nanoTime();
        this.profiler.push("tick");

        for (int var5 = 0; var5 < this.ticker.ticksThisFrame; var5++) {
            this.tick();
        }

        this.profiler.swap("preRenderErrors");
        long var12 = System.nanoTime() - var11;
        this.setGlErrorMessage("Pre render");
        this.profiler.swap("sound");
        this.soundManager.updateListenerPosition(this.player, this.ticker.tickDelta);
        this.profiler.pop();
        this.profiler.push("render");
        GlStateManager.pushMatrix();
        GlStateManager.clear(16640);
        this.fbo.bind(true);
        this.profiler.push("display");
        GlStateManager.enableTexture();
        if (this.player != null && this.player.isInsideWall()) {
            this.options.perspective = 0;
        }

        this.profiler.pop();
        if (!this.skipGameRender) {
            this.profiler.swap("gameRenderer");
            this.gameRenderer.render(this.ticker.tickDelta, var1);
            this.profiler.pop();
        }

        this.profiler.pop();
        if (this.options.debugEnabled && this.options.debugProfilerEnabled && !this.options.hudHidden) {
            if (!this.profiler.enabled) {
                this.profiler.reset();
            }

            this.profiler.enabled = true;
            this.drawProfilerResults(var12);
        } else {
            this.profiler.enabled = false;
            this.debugTime = System.nanoTime();
        }

        this.notification.tick();
        this.fbo.unbind();
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        this.fbo.draw(this.width, this.height);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        this.gameRenderer.renderStreamIndicator(this.ticker.tickDelta);
        GlStateManager.popMatrix();
        this.profiler.push("root");
        this.updateDisplay();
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
        this.paused = this.isInSingleplayer() && this.currentScreen != null && this.currentScreen.shouldPauseGame() && !this.server.isPublished();
        long var7 = System.nanoTime();
        this.metricsData.pushSample(var7 - this.nanoTime);
        this.nanoTime = var7;

        while (getTime() >= this.time + 1000L) {
            currentFps = this.fpsCounter;
            this.fpsDebugString = String.format(
                "%d fps (%d chunk update%s) T: %s%s%s%s%s",
                currentFps,
                BuiltChunk.chunkUpdates,
                BuiltChunk.chunkUpdates != 1 ? "s" : "",
                this.options.maxFramerate == GameOption.FRAMERATE_LIMIT.method_6663() ? "inf" : this.options.maxFramerate,
                this.options.vsync ? " vsync" : "",
                this.options.fancyGraphics ? "" : " fast",
                this.options.cloudMode == 0 ? "" : (this.options.cloudMode == 1 ? " fast-clouds" : " fancy-clouds"),
                GLX.supportsVbo() ? " vbo" : ""
            );
            BuiltChunk.chunkUpdates = 0;
            this.time += 1000L;
            this.fpsCounter = 0;
            this.snooper.addCpuInfo();
            if (!this.snooper.isActive()) {
                this.snooper.setActive();
            }
        }

        if (this.isFramerateValid()) {
            this.profiler.push("fpslimit_wait");
            Display.sync(this.getMaxFramerate());
            this.profiler.pop();
        }

        this.profiler.pop();
    }

    public void updateDisplay() {
        this.profiler.push("display_update");
        Display.update();
        this.profiler.pop();
        this.updateWindow();
    }

    protected void updateWindow() {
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
            GlStateManager.clear(256);
            GlStateManager.matrixMode(5889);
            GlStateManager.enableColorMaterial();
            GlStateManager.loadIdentity();
            GlStateManager.ortho(0.0, this.width, this.height, 0.0, 1000.0, 3000.0);
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            GlStateManager.translate(0.0F, 0.0F, -2000.0F);
            GL11.glLineWidth(1.0F);
            GlStateManager.disableTexture();
            Tessellator var5 = Tessellator.getInstance();
            BufferBuilder var6 = var5.getBuffer();
            short var7 = 160;
            int var8 = this.width - var7 - 10;
            int var9 = this.height - var7 * 2;
            GlStateManager.enableBlend();
            var6.method_21806();
            var6.method_21800(0, 200);
            var6.method_9742(var8 - var7 * 1.1F, var9 - var7 * 0.6F - 16.0F, 0.0);
            var6.method_9742(var8 - var7 * 1.1F, var9 + var7 * 2, 0.0);
            var6.method_9742(var8 + var7 * 1.1F, var9 + var7 * 2, 0.0);
            var6.method_9742(var8 + var7 * 1.1F, var9 - var7 * 0.6F - 16.0F, 0.0);
            var5.draw();
            GlStateManager.disableBlend();
            double var10 = 0.0;

            for (int var12 = 0; var12 < var3.size(); var12++) {
                class_840 var13 = (class_840)var3.get(var12);
                int var14 = MathHelper.floor(var13.field_3095 / 4.0) + 1;
                var6.method_9737(6);
                var6.method_21807(var13.method_2361());
                var6.method_9742(var8, var9, 0.0);

                for (int var15 = var14; var15 >= 0; var15--) {
                    float var16 = (float)((var10 + var13.field_3095 * var15 / var14) * (float) Math.PI * 2.0 / 100.0);
                    float var17 = MathHelper.sin(var16) * var7;
                    float var18 = MathHelper.cos(var16) * var7 * 0.5F;
                    var6.method_9742(var8 + var17, var9 - var18, 0.0);
                }

                var5.draw();
                var6.method_9737(5);
                var6.method_21807((var13.method_2361() & 16711422) >> 1);

                for (int var26 = var14; var26 >= 0; var26--) {
                    float var32 = (float)((var10 + var13.field_3095 * var26 / var14) * (float) Math.PI * 2.0 / 100.0);
                    float var33 = MathHelper.sin(var32) * var7;
                    float var34 = MathHelper.cos(var32) * var7 * 0.5F;
                    var6.method_9742(var8 + var33, var9 - var34, 0.0);
                    var6.method_9742(var8 + var33, var9 - var34 + 10.0F, 0.0);
                }

                var5.draw();
                var10 += var13.field_3095;
            }

            DecimalFormat var19 = new DecimalFormat("##0.00");
            GlStateManager.enableTexture();
            String var20 = "";
            if (!var4.field_3097.equals("unspecified")) {
                var20 = var20 + "[0] ";
            }

            if (var4.field_3097.length() == 0) {
                var20 = var20 + "ROOT ";
            } else {
                var20 = var20 + var4.field_3097 + " ";
            }

            int var24 = 16777215;
            this.textRenderer.drawWithShadow(var20, var8 - var7, var9 - var7 / 2 - 16, var24);
            this.textRenderer
                .drawWithShadow(var20 = var19.format(var4.field_3096) + "%", var8 + var7 - this.textRenderer.getStringWidth(var20), var9 - var7 / 2 - 16, var24);

            for (int var23 = 0; var23 < var3.size(); var23++) {
                class_840 var25 = (class_840)var3.get(var23);
                String var27 = "";
                if (var25.field_3097.equals("unspecified")) {
                    var27 = var27 + "[?] ";
                } else {
                    var27 = var27 + "[" + (var23 + 1) + "] ";
                }

                var27 = var27 + var25.field_3097;
                this.textRenderer.drawWithShadow(var27, var8 - var7, var9 + var7 / 2 + var23 * 8 + 20, var25.method_2361());
                this.textRenderer
                    .drawWithShadow(
                        var27 = var19.format(var25.field_3095) + "%",
                        var8 + var7 - 50 - this.textRenderer.getStringWidth(var27),
                        var9 + var7 / 2 + var23 * 8 + 20,
                        var25.method_2361()
                    );
                this.textRenderer
                    .drawWithShadow(
                        var27 = var19.format(var25.field_3096) + "%",
                        var8 + var7 - this.textRenderer.getStringWidth(var27),
                        var9 + var7 / 2 + var23 * 8 + 20,
                        var25.method_2361()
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

        if (this.attackCooldown <= 0 && !this.player.isUsingItem()) {
            if (var1 && this.result != null && this.result.hitResult == HitResultType.BLOCK) {
                BlockPos var2 = this.result.getBlockPos();
                if (this.world.getBlockState(var2).getBlock().getMaterial() != Material.AIR
                    && this.interactionManager.updateBlockBreakingProgress(var2, this.result.direction)) {
                    this.particleManager.addBlockBreakingParticles(var2, this.result.direction);
                    this.player.swingHand();
                }
            } else {
                this.interactionManager.cancelBlockBreaking();
            }
        }
    }

    private void doAttack() {
        if (this.attackCooldown <= 0) {
            this.player.swingHand();
            if (this.result == null) {
                LOGGER.error("Null returned as 'hitResult', this shouldn't happen!");
                if (this.interactionManager.hasLimitedAttackSpeed()) {
                    this.attackCooldown = 10;
                }
            } else {
                switch (this.result.hitResult) {
                    case ENTITY:
                        this.interactionManager.attackEntity(this.player, this.result.entity);
                        break;
                    case BLOCK:
                        BlockPos var1 = this.result.getBlockPos();
                        if (this.world.getBlockState(var1).getBlock().getMaterial() != Material.AIR) {
                            this.interactionManager.attackBlock(var1, this.result.direction);
                            break;
                        }
                    case MISS:
                    default:
                        if (this.interactionManager.hasLimitedAttackSpeed()) {
                            this.attackCooldown = 10;
                        }
                }
            }
        }
    }

    private void doUse() {
        if (!this.interactionManager.isBreakingBlock()) {
            this.blockPlaceDelay = 4;
            boolean var1 = true;
            ItemStack var2 = this.player.inventory.getMainHandStack();
            if (this.result == null) {
                LOGGER.warn("Null returned as 'hitResult', this shouldn't happen!");
            } else {
                switch (this.result.hitResult) {
                    case ENTITY:
                        if (this.interactionManager.interactEntityAtLocation(this.player, this.result.entity, this.result)) {
                            var1 = false;
                        } else if (this.interactionManager.interactEntity(this.player, this.result.entity)) {
                            var1 = false;
                        }
                        break;
                    case BLOCK:
                        BlockPos var3 = this.result.getBlockPos();
                        if (this.world.getBlockState(var3).getBlock().getMaterial() != Material.AIR) {
                            int var4 = var2 != null ? var2.count : 0;
                            if (this.interactionManager.onRightClick(this.player, this.world, var2, var3, this.result.direction, this.result.pos)) {
                                var1 = false;
                                this.player.swingHand();
                            }

                            if (var2 == null) {
                                return;
                            }

                            if (var2.count == 0) {
                                this.player.inventory.main[this.player.inventory.selectedSlot] = null;
                            } else if (var2.count != var4 || this.interactionManager.hasCreativeInventory()) {
                                this.gameRenderer.firstPersonRenderer.resetEquipProgress();
                            }
                        }
                }
            }

            if (var1) {
                ItemStack var5 = this.player.inventory.getMainHandStack();
                if (var5 != null && this.interactionManager.interactItem(this.player, this.world, var5)) {
                    this.gameRenderer.firstPersonRenderer.resetEquipProgress2();
                }
            }
        }
    }

    public void toggleFullscreen() {
        try {
            this.fullscreen = !this.fullscreen;
            this.options.fullscreen = this.fullscreen;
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
            this.updateDisplay();
        } catch (Exception var2) {
            LOGGER.error("Couldn't toggle fullscreen", var2);
        }
    }

    private void onResolutionChanged(int var1, int var2) {
        this.width = Math.max(1, var1);
        this.height = Math.max(1, var2);
        if (this.currentScreen != null) {
            Window var3 = new Window(this);
            this.currentScreen.resize(this, var3.getWidth(), var3.getHeight());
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
        if (this.blockPlaceDelay > 0) {
            this.blockPlaceDelay--;
        }

        this.profiler.push("gui");
        if (!this.paused) {
            this.inGameHud.tick();
        }

        this.profiler.pop();
        this.gameRenderer.updateTargetedEntity(1.0F);
        this.profiler.push("gameMode");
        if (!this.paused && this.world != null) {
            this.interactionManager.tick();
        }

        this.profiler.swap("textures");
        if (!this.paused) {
            this.textureManager.tick();
        }

        if (this.currentScreen == null && this.player != null) {
            if (this.player.getHealth() <= 0.0F) {
                this.setScreen(null);
            } else if (this.player.isSleeping() && this.world != null) {
                this.setScreen(new SleepingChatScreen());
            }
        } else if (this.currentScreen != null && this.currentScreen instanceof SleepingChatScreen && !this.player.isSleeping()) {
            this.setScreen(null);
        }

        if (this.currentScreen != null) {
            this.attackCooldown = 10000;
        }

        if (this.currentScreen != null) {
            try {
                this.currentScreen.handleInput();
            } catch (Throwable var7) {
                CrashReport var2 = CrashReport.create(var7, "Updating screen events");
                CrashReportSection var3 = var2.addElement("Affected screen");
                var3.add("Screen name", new class_4726(this));
                throw new CrashException(var2);
            }

            if (this.currentScreen != null) {
                try {
                    this.currentScreen.tick();
                } catch (Throwable var6) {
                    CrashReport var12 = CrashReport.create(var6, "Ticking screen");
                    CrashReportSection var16 = var12.addElement("Affected screen");
                    var16.add("Screen name", new class_4727(this));
                    throw new CrashException(var12);
                }
            }
        }

        if (this.currentScreen == null || this.currentScreen.passEvents) {
            this.profiler.swap("mouse");

            while (Mouse.next()) {
                int var1 = Mouse.getEventButton();
                KeyBinding.setKeyPressed(var1 - 100, Mouse.getEventButtonState());
                if (Mouse.getEventButtonState()) {
                    if (this.player.isSpectator() && var1 == 2) {
                        this.inGameHud.getSpectatorHud().useSelectedCommand();
                    } else {
                        KeyBinding.onKeyPressed(var1 - 100);
                    }
                }

                long var13 = getTime() - this.sysTime;
                if (var13 <= 200L) {
                    int var4 = Mouse.getEventDWheel();
                    if (var4 != 0) {
                        if (this.player.isSpectator()) {
                            var4 = var4 < 0 ? -1 : 1;
                            if (this.inGameHud.getSpectatorHud().isOpen()) {
                                this.inGameHud.getSpectatorHud().cycleSlot(-var4);
                            } else {
                                float var5 = MathHelper.clamp(this.player.abilities.getFlySpeed() + var4 * 0.005F, 0.0F, 0.2F);
                                this.player.abilities.setFlySpeed(var5);
                            }
                        } else {
                            this.player.inventory.scrollInHotbar(var4);
                        }
                    }

                    if (this.currentScreen == null) {
                        if (!this.focused && Mouse.getEventButtonState()) {
                            this.closeScreen();
                        }
                    } else if (this.currentScreen != null) {
                        this.currentScreen.handleMouse();
                    }
                }
            }

            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }

            this.profiler.swap("keyboard");

            while (Keyboard.next()) {
                int var9 = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() + 256 : Keyboard.getEventKey();
                KeyBinding.setKeyPressed(var9, Keyboard.getEventKeyState());
                if (Keyboard.getEventKeyState()) {
                    KeyBinding.onKeyPressed(var9);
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
                    if (var9 == 62 && this.gameRenderer != null) {
                        this.gameRenderer.toggleShadersEnabled();
                    }

                    if (this.currentScreen != null) {
                        this.currentScreen.handleKeyboard();
                    } else {
                        if (var9 == 1) {
                            this.openGameMenuScreen();
                        }

                        if (var9 == 32 && Keyboard.isKeyDown(61) && this.inGameHud != null) {
                            this.inGameHud.getChatHud().clear();
                        }

                        if (var9 == 31 && Keyboard.isKeyDown(61)) {
                            this.reloadResources();
                        }

                        if (var9 == 17 && Keyboard.isKeyDown(61)) {
                        }

                        if (var9 == 18 && Keyboard.isKeyDown(61)) {
                        }

                        if (var9 == 47 && Keyboard.isKeyDown(61)) {
                        }

                        if (var9 == 38 && Keyboard.isKeyDown(61)) {
                        }

                        if (var9 == 22 && Keyboard.isKeyDown(61)) {
                        }

                        if (var9 == 20 && Keyboard.isKeyDown(61)) {
                            this.reloadResources();
                        }

                        if (var9 == 33 && Keyboard.isKeyDown(61)) {
                            this.options.setOption(GameOption.RENDER_DISTANCE, Screen.hasShiftDown() ? -1 : 1);
                        }

                        if (var9 == 30 && Keyboard.isKeyDown(61)) {
                            this.worldRenderer.reload();
                        }

                        if (var9 == 35 && Keyboard.isKeyDown(61)) {
                            this.options.advancedItemTooltips = !this.options.advancedItemTooltips;
                            this.options.save();
                        }

                        if (var9 == 48 && Keyboard.isKeyDown(61)) {
                            this.entityRenderDispatcher.setRenderHitboxes(!this.entityRenderDispatcher.getRenderHitboxes());
                        }

                        if (var9 == 25 && Keyboard.isKeyDown(61)) {
                            this.options.pauseOnLostFocus = !this.options.pauseOnLostFocus;
                            this.options.save();
                        }

                        if (var9 == 59) {
                            this.options.hudHidden = !this.options.hudHidden;
                        }

                        if (var9 == 61) {
                            this.options.debugEnabled = !this.options.debugEnabled;
                            this.options.debugProfilerEnabled = Screen.hasShiftDown();
                            this.options.debugFpsEnabled = Screen.hasAltDown();
                        }

                        if (this.options.togglePerspectiveKey.wasPressed()) {
                            this.options.perspective++;
                            if (this.options.perspective > 2) {
                                this.options.perspective = 0;
                            }

                            if (this.options.perspective == 0) {
                                this.gameRenderer.onCameraEntitySet(this.getCameraEntity());
                            } else if (this.options.perspective == 1) {
                                this.gameRenderer.onCameraEntitySet(null);
                            }

                            this.worldRenderer.scheduleTerrainUpdate();
                        }

                        if (this.options.smoothCameraKey.wasPressed()) {
                            this.options.smoothCameraEnabled = !this.options.smoothCameraEnabled;
                        }
                    }

                    if (this.options.debugEnabled && this.options.debugProfilerEnabled) {
                        if (var9 == 11) {
                            this.handleProfilerKeyPress(0);
                        }

                        for (int var14 = 0; var14 < 9; var14++) {
                            if (var9 == 2 + var14) {
                                this.handleProfilerKeyPress(var14 + 1);
                            }
                        }
                    }
                }
            }

            for (int var10 = 0; var10 < 9; var10++) {
                if (this.options.hotbarKeys[var10].wasPressed()) {
                    if (this.player.isSpectator()) {
                        this.inGameHud.getSpectatorHud().selectSlot(var10);
                    } else {
                        this.player.inventory.selectedSlot = var10;
                    }
                }
            }

            boolean var11 = this.options.field_7671 != ChatVisibility.HIDDEN;

            while (this.options.inventoryKey.wasPressed()) {
                if (this.interactionManager.hasRidingInventory()) {
                    this.player.openRidingInventory();
                } else {
                    this.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(class_2055.OPEN_INVENTORY_ACHIEVEMENT));
                    this.setScreen(new SurvivalInventoryScreen(this.player));
                }
            }

            while (this.options.dropKey.wasPressed()) {
                if (!this.player.isSpectator()) {
                    this.player.dropSelectedItem(Screen.hasControlDown());
                }
            }

            while (this.options.chatKey.wasPressed() && var11) {
                this.setScreen(new ChatScreen());
            }

            if (this.currentScreen == null && this.options.commandKey.wasPressed() && var11) {
                this.setScreen(new ChatScreen("/"));
            }

            if (this.player.isUsingItem()) {
                if (!this.options.useKey.isPressed()) {
                    this.interactionManager.stopUsingItem(this.player);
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

            if (this.options.useKey.isPressed() && this.blockPlaceDelay == 0 && !this.player.isUsingItem()) {
                this.doUse();
            }

            this.handleBlockBreaking(this.currentScreen == null && this.options.attackKey.isPressed() && this.focused);
        }

        if (this.world != null) {
            if (this.player != null) {
                this.joinPlayerCounter++;
                if (this.joinPlayerCounter == 30) {
                    this.joinPlayerCounter = 0;
                    this.world.loadEntity(this.player);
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
                if (this.world.getLightningTicksLeft() > 0) {
                    this.world.setLightningTicksLeft(this.world.getLightningTicksLeft() - 1);
                }

                this.world.tickEntities();
            }
        } else if (this.gameRenderer.areShadersSupported()) {
            this.gameRenderer.disableShader();
        }

        if (!this.paused) {
            this.musicTracker.tick();
            this.soundManager.tick();
        }

        if (this.world != null) {
            if (!this.paused) {
                this.world.setMobSpawning(this.world.getGlobalDifficulty() != Difficulty.PEACEFUL, true);

                try {
                    this.world.tick();
                } catch (Throwable var8) {
                    CrashReport var15 = CrashReport.create(var8, "Exception in world tick");
                    if (this.world == null) {
                        CrashReportSection var17 = var15.addElement("Affected level");
                        var17.add("Problem", "Level is null!");
                    } else {
                        this.world.addToCrashReport(var15);
                    }

                    throw new CrashException(var15);
                }
            }

            this.profiler.swap("animateTick");
            if (!this.paused && this.world != null) {
                this.world.spawnRandomParticles(MathHelper.floor(this.player.x), MathHelper.floor(this.player.y), MathHelper.floor(this.player.z));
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
        var12.send(new HandshakeC2SPacket(47, var11.toString(), 0, NetworkState.LOGIN));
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

            if (this.server != null && this.server.hasGameDir()) {
                this.server.stopRunning();
                this.server.setIntegratedInstance();
            }

            this.server = null;
            this.notification.reset();
            this.gameRenderer.getMapRenderer().clearStateTextures();
        }

        this.cameraEntity = null;
        this.clientConnection = null;
        if (this.loadingScreenRenderer != null) {
            this.loadingScreenRenderer.setTitleAndTask(var2);
            this.loadingScreenRenderer.setTask("");
        }

        if (var1 == null && this.world != null) {
            if (this.loader.getServerContainer() != null) {
                this.loader.clear();
                this.reloadResourcesConcurrently();
            }

            this.inGameHud.resetDebugHudChunk();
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

            if (this.player == null) {
                this.player = this.interactionManager.createPlayer(var1, new StatHandler());
                this.interactionManager.flipPlayer(this.player);
            }

            this.player.afterSpawn();
            var1.spawnEntity(this.player);
            this.player.input = new KeyboardInput(this.options);
            this.interactionManager.copyAbilities(this.player);
            this.cameraEntity = this.player;
        } else {
            this.currentSave.clearAll();
            this.player = null;
        }

        System.gc();
        this.sysTime = 0L;
    }

    public void setDimensionAndSpawn(int var1) {
        this.world.setDefaultSpawnClient();
        this.world.clearEntities();
        int var2 = 0;
        String var3 = null;
        if (this.player != null) {
            var2 = this.player.getEntityId();
            this.world.removeEntity(this.player);
            var3 = this.player.getServerBrand();
        }

        this.cameraEntity = null;
        ClientPlayerEntity var4 = this.player;
        this.player = this.interactionManager.createPlayer(this.world, this.player == null ? new StatHandler() : this.player.getStatHandler());
        this.player.getDataTracker().writeUpdatedEntries(var4.getDataTracker().getEntries());
        this.player.dimension = var1;
        this.cameraEntity = this.player;
        this.player.afterSpawn();
        this.player.setServerBrand(var3);
        this.world.spawnEntity(this.player);
        this.interactionManager.flipPlayer(this.player);
        this.player.input = new KeyboardInput(this.options);
        this.player.setEntityId(var2);
        this.interactionManager.copyAbilities(this.player);
        this.player.setReducedDebugInfo(var4.getReducedDebugInfo());
        if (this.currentScreen instanceof DeathScreen) {
            this.setScreen(null);
        }
    }

    public final boolean isDemo() {
        return this.isDemo;
    }

    public ClientPlayNetworkHandler getNetworkHandler() {
        return this.player != null ? this.player.networkHandler : null;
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
            boolean var1 = this.player.abilities.creativeMode;
            int var3 = 0;
            boolean var4 = false;
            BlockEntity var5 = null;
            Item var2;
            if (this.result.hitResult == HitResultType.BLOCK) {
                BlockPos var6 = this.result.getBlockPos();
                Block var7 = this.world.getBlockState(var6).getBlock();
                if (var7.getMaterial() == Material.AIR) {
                    return;
                }

                var2 = var7.getPickItem(this.world, var6);
                if (var2 == null) {
                    return;
                }

                if (var1 && Screen.hasControlDown()) {
                    var5 = this.world.getBlockEntity(var6);
                }

                Block var8 = var2 instanceof BlockItem && !var7.isFlowerPot() ? Block.getBlockFromItem(var2) : var7;
                var3 = var8.getMeta(this.world, var6);
                var4 = var2.isUnbreakable();
            } else {
                if (this.result.hitResult != HitResultType.ENTITY || this.result.entity == null || !var1) {
                    return;
                }

                if (this.result.entity instanceof PaintingEntity) {
                    var2 = Items.PAINTING;
                } else if (this.result.entity instanceof LeashKnotEntity) {
                    var2 = Items.LEAD;
                } else if (this.result.entity instanceof ItemFrameEntity) {
                    ItemFrameEntity var9 = (ItemFrameEntity)this.result.entity;
                    ItemStack var12 = var9.getHeldItemStack();
                    if (var12 == null) {
                        var2 = Items.ITEM_FRAME;
                    } else {
                        var2 = var12.getItem();
                        var3 = var12.getData();
                        var4 = true;
                    }
                } else if (this.result.entity instanceof AbstractMinecartEntity) {
                    AbstractMinecartEntity var10 = (AbstractMinecartEntity)this.result.entity;
                    switch (var10.method_11169()) {
                        case FURNACE:
                            var2 = Items.MINECART_WITH_FURNACE;
                            break;
                        case CHEST:
                            var2 = Items.MINECART_WITH_CHEST;
                            break;
                        case TNT:
                            var2 = Items.MINECART_WITH_TNT;
                            break;
                        case HOPPER:
                            var2 = Items.MINECART_WITH_HOPPER;
                            break;
                        case COMMAND_BLOCK:
                            var2 = Items.MINECART_WITH_COMMAND_BLOCK;
                            break;
                        default:
                            var2 = Items.MINECART;
                    }
                } else if (this.result.entity instanceof BoatEntity) {
                    var2 = Items.BOAT;
                } else if (this.result.entity instanceof ArmorStandEntity) {
                    var2 = Items.ARMOR_STAND;
                } else {
                    var2 = Items.SPAWN_EGG;
                    var3 = EntityType.getIdByEntity(this.result.entity);
                    var4 = true;
                    if (!EntityType.SPAWN_EGGS.containsKey(var3)) {
                        return;
                    }
                }
            }

            PlayerInventory var11 = this.player.inventory;
            if (var5 == null) {
                var11.addPickBlock(var2, var3, var4, var1);
            } else {
                ItemStack var13 = this.addBlockEntityNbt(var2, var3, var5);
                var11.setInvStack(var11.selectedSlot, var13);
            }

            if (var1) {
                int var14 = this.player.playerScreenHandler.slots.size() - 9 + var11.selectedSlot;
                this.interactionManager.clickCreativeStack(var11.getInvStack(var11.selectedSlot), var14);
            }
        }
    }

    private ItemStack addBlockEntityNbt(Item var1, int var2, BlockEntity var3) {
        ItemStack var4 = new ItemStack(var1, 1, var2);
        NbtCompound var5 = new NbtCompound();
        var3.toNbt(var5);
        if (var1 == Items.SKULL && var5.contains("Owner")) {
            NbtCompound var8 = var5.getCompound("Owner");
            NbtCompound var9 = new NbtCompound();
            var9.put("SkullOwner", var8);
            var4.setNbt(var9);
            return var4;
        } else {
            var4.putSubNbt("BlockEntityTag", var5);
            NbtCompound var6 = new NbtCompound();
            NbtList var7 = new NbtList();
            var7.add(new NbtString("(+NBT)"));
            var6.put("Lore", var7);
            var4.putSubNbt("display", var6);
            return var4;
        }
    }

    public CrashReport addSystemDetailsToCrashReport(CrashReport var1) {
        var1.getSystemDetailsSection().add("Launched Version", new class_4728(this));
        var1.getSystemDetailsSection().add("LWJGL", new class_4729(this));
        var1.getSystemDetailsSection().add("OpenGL", new class_4730(this));
        var1.getSystemDetailsSection().add("GL Caps", new class_4731(this));
        var1.getSystemDetailsSection().add("Using VBOs", new class_4732(this));
        var1.getSystemDetailsSection().add("Is Modded", new class_4717(this));
        var1.getSystemDetailsSection().add("Type", new class_4718(this));
        var1.getSystemDetailsSection().add("Resource Packs", new class_4719(this));
        var1.getSystemDetailsSection().add("Current Language", new class_4720(this));
        var1.getSystemDetailsSection().add("Profiler Position", new class_4721(this));
        if (this.world != null) {
            this.world.addToCrashReport(var1);
        }

        return var1;
    }

    public static MinecraftClient getInstance() {
        return instance;
    }

    public ListenableFuture reloadResourcesConcurrently() {
        return this.submit(new class_4722(this));
    }

    @Override
    public void addSnooperInfo(Snooper var1) {
        var1.addGameInfo("fps", currentFps);
        var1.addGameInfo("vsync_enabled", this.options.vsync);
        var1.addGameInfo("display_frequency", Display.getDisplayMode().getFrequency());
        var1.addGameInfo("display_type", this.fullscreen ? "fullscreen" : "windowed");
        var1.addGameInfo("run_time", (MinecraftServer.getTimeMillis() - var1.getStartTime()) / 60L * 1000L);
        String var2 = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN ? "little" : "big";
        var1.addGameInfo("endianness", var2);
        var1.addGameInfo("resource_packs", this.loader.getSelectedResourcePacks().size());
        int var3 = 0;

        for (class_1659 var5 : this.loader.getSelectedResourcePacks()) {
            var1.addGameInfo("resource_pack[" + var3++ + "]", var5.method_5914());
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

    public PropertyMap getTwitchPropertyMap() {
        return this.twitchPropertyMap;
    }

    public PropertyMap getSessionProperties() {
        if (this.sessionPropertyMap.isEmpty()) {
            GameProfile var1 = this.getSessionService().fillProfileProperties(this.session.getProfile(), false);
            this.sessionPropertyMap.putAll(var1.getProperties());
        }

        return this.sessionPropertyMap;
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

        if (this.player != null) {
            if (this.player.world.dimension instanceof TheNetherDimension) {
                return class_1905.NETHER;
            } else if (this.player.world.dimension instanceof TheEndDimension) {
                return BossBar.name != null && BossBar.framesToLive > 0 ? class_1905.END_BOSS : class_1905.END;
            } else {
                return this.player.abilities.creativeMode && this.player.abilities.allowFlying ? class_1905.CREATIVE : class_1905.GAME;
            }
        } else {
            return class_1905.MENU;
        }
    }

    public TwitchStreamProvider getTwitchStreamProvider() {
        return this.twitchStreamProvider;
    }

    public void handleKeyInput() {
        int var1 = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() : Keyboard.getEventKey();
        if (var1 != 0 && !Keyboard.isRepeatEvent()) {
            if (!(this.currentScreen instanceof ControlsOptionsScreen) || ((ControlsOptionsScreen)this.currentScreen).time <= getTime() - 20L) {
                if (Keyboard.getEventKeyState()) {
                    if (var1 == this.options.streamStartStopKey.getCode()) {
                        if (this.getTwitchStreamProvider().isLive()) {
                            this.getTwitchStreamProvider().stopStream();
                        } else if (this.getTwitchStreamProvider().isReady()) {
                            this.setScreen(new ConfirmScreen(new class_4723(this), I18n.translate("stream.confirm_start"), "", 0));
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

    public MinecraftSessionService getSessionService() {
        return this.sessionService;
    }

    public PlayerSkinProvider getSkinProvider() {
        return this.skinProvider;
    }

    public Entity getCameraEntity() {
        return this.cameraEntity;
    }

    public void setCameraEntity(Entity var1) {
        this.cameraEntity = var1;
        this.gameRenderer.onCameraEntitySet(var1);
    }

    public ListenableFuture execute(Callable var1) {
        Validate.notNull(var1);
        if (!this.isOnThread()) {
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

    @Override
    public ListenableFuture submit(Runnable var1) {
        Validate.notNull(var1);
        return this.execute(Executors.callable(var1));
    }

    @Override
    public boolean isOnThread() {
        return Thread.currentThread() == this.currentThread;
    }

    public BlockRenderManager getBlockRenderManager() {
        return this.blockRenderManager;
    }

    public EntityRenderDispatcher getEntityRenderManager() {
        return this.entityRenderDispatcher;
    }

    public ItemRenderer getItemRenderer() {
        return this.itemRenderer;
    }

    public HeldItemRenderer getHeldItemRenderer() {
        return this.heldItemRenderer;
    }

    public static int getCurrentFps() {
        return currentFps;
    }

    public MetricsData getMetricsData() {
        return this.metricsData;
    }

    public static Map getSessionInfoMap() {
        HashMap var0 = Maps.newHashMap();
        var0.put("X-Minecraft-Username", getInstance().getSession().getUsername());
        var0.put("X-Minecraft-UUID", getInstance().getSession().getUuid());
        var0.put("X-Minecraft-Version", "1.8.2-pre2");
        return var0;
    }
}

