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
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.entity.living.player.KeyboardInput;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.BossBar;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.gui.ToastGui;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.CreditsScreen;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.OutOfMemoryScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SleepingChatScreen;
import net.minecraft.client.gui.screen.StreamUnavailableScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.inventory.menu.SurvivalInventoryScreen;
import net.minecraft.client.gui.screen.options.ControlsOptionsScreen;
import net.minecraft.client.main.RunArgs;
import net.minecraft.client.network.handler.ClientLoginNetworkHandler;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.GameOptions__Option;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.ItemInHandRenderer;
import net.minecraft.client.render.ProgressRenderError;
import net.minecraft.client.render.ProgressRenderer;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.world.RenderChunk;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.resource.AssetIndex;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.client.resource.manager.ReloadableResourceManager;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.SimpleReloadableResourceManager;
import net.minecraft.client.resource.metadata.AnimationMetadata;
import net.minecraft.client.resource.metadata.FontMetadata;
import net.minecraft.client.resource.metadata.LanguageMetadata;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.client.resource.metadata.ResourcePackMetadata;
import net.minecraft.client.resource.metadata.TextureMetadata;
import net.minecraft.client.resource.metadata.serializer.AnimationMetadataSerializer;
import net.minecraft.client.resource.metadata.serializer.FontMetadataSerializer;
import net.minecraft.client.resource.metadata.serializer.LanguageMetadataSerializer;
import net.minecraft.client.resource.metadata.serializer.PackMetadataSerializer;
import net.minecraft.client.resource.metadata.serializer.TextureMetadataSerializer;
import net.minecraft.client.resource.model.ModelManager;
import net.minecraft.client.resource.pack.BuiltInResourcePack;
import net.minecraft.client.resource.pack.ResourcePacks;
import net.minecraft.client.resource.pack.ResourcePacks__Entry;
import net.minecraft.client.resource.skin.SkinManager;
import net.minecraft.client.sound.MusicManager;
import net.minecraft.client.sound.MusicManager__Music;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.client.twitch.ErrorTwitchStream;
import net.minecraft.client.twitch.Twitch;
import net.minecraft.client.twitch.TwitchStream;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.color.FoliageColorReloader;
import net.minecraft.client.world.color.GrassColorReloader;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.player.PlayerEntity__ChatVisibility;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket__Status;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.snooper.Snooper;
import net.minecraft.snooper.SnooperPopulator;
import net.minecraft.stat.PlayerStats;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.text.LiteralText;
import net.minecraft.util.BlockableEventLoop;
import net.minecraft.util.Utils;
import net.minecraft.util.Utils__OS;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.profiler.Profiler__Result;
import net.minecraft.world.Difficulty;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.dimension.NetherDimension;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.storage.AnvilWorldStorageSource;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.LWJGLException;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.OpenGLException;
import org.lwjgl.opengl.PixelFormat;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class Minecraft implements BlockableEventLoop, SnooperPopulator {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MOJANG_LOGO_LOCATION = new Identifier("textures/gui/title/mojang.png");
    public static final boolean IS_MAC = Utils.getOS() == Utils__OS.MACOS;
    public static byte[] MEMORY_RESERVED_FOR_CRASH = new byte[10485760];
    private static final List DISPLAY_MODES = Lists.newArrayList(new DisplayMode(2560, 1600), new DisplayMode(2880, 1800));
    private final File resourcePacksDir;
    private final PropertyMap userProperties;
    private final PropertyMap profileProperties;
    private ServerListEntry currentServerEntry;
    private TextureManager textureManager;
    private static Minecraft INSTANCE;
    public ClientPlayerInteractionManager interactionManager;
    private boolean fullscreen;
    private boolean logGlErrors = true;
    private boolean crashed;
    private CrashReport crashReport;
    public int width;
    public int height;
    private TickTimer timer = new TickTimer(20.0F);
    private Snooper snooper = new Snooper("client", this, MinecraftServer.getTimeMillis());
    public ClientWorld world;
    public WorldRenderer worldRenderer;
    private EntityRenderDispatcher entityRenderDispatcher;
    private ItemRenderer itemRenderer;
    private ItemInHandRenderer itemInHandRenderer;
    public LocalClientPlayerEntity player;
    private Entity camera;
    public Entity targetEntity;
    public ParticleManager particleManager;
    private final Session session;
    private boolean paused;
    public TextRenderer textRenderer;
    public TextRenderer enchantingPhraseRenderer;
    public Screen screen;
    public ProgressRenderer progressRenderer;
    public GameRenderer gameRenderer;
    private int attackCooldown;
    private int initWidth;
    private int initHeight;
    private IntegratedServer server;
    public ToastGui toast;
    public GameGui gui;
    public boolean skipGameRender;
    public HitResult crosshairTarget;
    public GameOptions options;
    public Mouse mouse;
    public final File gameDir;
    private final File assetsDir;
    private final String gameVersion;
    private final Proxy proxy;
    private WorldStorageSource worldStorageSource;
    private static int currentFps;
    private int useKeyCooldown;
    private String startupServerAddress;
    private int startupServerPort;
    public boolean focused;
    long lastTickTime = getTime();
    private int joinPlayerCounter;
    public final FrameTimeLogger frameTimeLogger = new FrameTimeLogger();
    long lastNanoTime = System.nanoTime();
    private final boolean is64Bit;
    private final boolean demo;
    private Connection connection;
    private boolean isIntegratedServerRunning;
    public final Profiler profiler = new Profiler();
    private long f3CTime = -1L;
    private ReloadableResourceManager resourceManager;
    private final ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry = new ResourceMetadataSerializerRegistry();
    private final List defaultResourcePacks = Lists.newArrayList();
    private final BuiltInResourcePack defaultResourcePack;
    private ResourcePacks resourcePacks;
    private LanguageManager languageManager;
    private TwitchStream twitchStream;
    private RenderTarget renderTarget;
    private TextureAtlas blocksAtlas;
    private SoundManager soundManager;
    private MusicManager musicManager;
    private Identifier logoLocation;
    private final MinecraftSessionService sessionService;
    private SkinManager skinManager;
    private final Queue tasks = Queues.newArrayDeque();
    private long f_10473752 = 0L;
    private final Thread thread = Thread.currentThread();
    private ModelManager modelManager;
    private BlockRenderDispatcher blockRenderer;
    volatile boolean running = true;
    public String fpsDebugInfo = "";
    public boolean f_68391016 = false;
    public boolean f_63838485 = false;
    public boolean f_89931322 = false;
    public boolean smartCull = true;
    long timeAtLastSecond = getTime();
    int fpsCounter;
    long timeAfterLastTick = -1L;
    private String openProfilerSection = "root";

    public Minecraft(RunArgs var1) {
        INSTANCE = this;
        this.gameDir = var1.location.gameDir;
        this.assetsDir = var1.location.assetsDir;
        this.resourcePacksDir = var1.location.resourcePacksDir;
        this.gameVersion = var1.game.version;
        this.userProperties = var1.user.userProperties;
        this.profileProperties = var1.user.profileProperties;
        this.defaultResourcePack = new BuiltInResourcePack(new AssetIndex(var1.location.assetsDir, var1.location.assetIndex).getIndex());
        this.proxy = var1.user.proxy == null ? Proxy.NO_PROXY : var1.user.proxy;
        this.sessionService = new YggdrasilAuthenticationService(var1.user.proxy, UUID.randomUUID().toString()).createMinecraftSessionService();
        this.session = var1.user.session;
        LOGGER.info("Setting user: " + this.session.getUsername());
        LOGGER.info("(Session ID is " + this.session.getSessionId() + ")");
        this.demo = var1.game.demo;
        this.width = var1.display.width > 0 ? var1.display.width : 1;
        this.height = var1.display.height > 0 ? var1.display.height : 1;
        this.initWidth = var1.display.width;
        this.initHeight = var1.display.height;
        this.fullscreen = var1.display.fullscreen;
        this.is64Bit = checkIs64Bit();
        this.server = new IntegratedServer(this);
        if (var1.server.ip != null) {
            this.startupServerAddress = var1.server.ip;
            this.startupServerPort = var1.server.port;
        }

        ImageIO.setUseCache(false);
        Bootstrap.init();
    }

    public void run() {
        this.running = true;

        try {
            this.init();
        } catch (Throwable var11) {
            CrashReport var2 = CrashReport.of(var11, "Initializing game");
            var2.addCategory("Initialization");
            this.gameCrashed(this.populateCrashReport(var2));
            return;
        }

        try {
            try {
                while (this.running) {
                    if (this.crashed && this.crashReport != null) {
                        this.gameCrashed(this.crashReport);
                        return;
                    }

                    try {
                        this.runGame();
                    } catch (OutOfMemoryError var10) {
                        this.cleanHeap();
                        this.openScreen(new OutOfMemoryScreen());
                        System.gc();
                    }
                }

                return;
            } catch (ProgressRenderError var12) {
            } catch (CrashException var13) {
                this.populateCrashReport(var13.getReport());
                this.cleanHeap();
                LOGGER.fatal("Reported exception thrown!", var13);
                this.gameCrashed(var13.getReport());
            } catch (Throwable var14) {
                CrashReport var16 = this.populateCrashReport(new CrashReport("Unexpected error", var14));
                this.cleanHeap();
                LOGGER.fatal("Unreported exception thrown!", var14);
                this.gameCrashed(var16);
            }
        } finally {
            this.shutdown();
        }
    }

    private void init() {
        this.options = new GameOptions(this, this.gameDir);
        this.defaultResourcePacks.add(this.defaultResourcePack);
        this.initTimerHackThread();
        if (this.options.overrideHeight > 0 && this.options.overrideWidth > 0) {
            this.width = this.options.overrideWidth;
            this.height = this.options.overrideHeight;
        }

        LOGGER.info("LWJGL Version: " + Sys.getVersion());
        this.initIcon();
        this.initDisplayMode();
        this.initDisplay();
        GLX.init();
        this.renderTarget = new RenderTarget(this.width, this.height, true);
        this.renderTarget.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        this.initResourceMetadataSerializers();
        this.resourcePacks = new ResourcePacks(
            this.resourcePacksDir,
            new File(this.gameDir, "server-resource-packs"),
            this.defaultResourcePack,
            this.resourceMetadataSerializerRegistry,
            this.options
        );
        this.resourceManager = new SimpleReloadableResourceManager(this.resourceMetadataSerializerRegistry);
        this.languageManager = new LanguageManager(this.resourceMetadataSerializerRegistry, this.options.language);
        this.resourceManager.addListener(this.languageManager);
        this.reloadResources();
        this.textureManager = new TextureManager(this.resourceManager);
        this.resourceManager.addListener(this.textureManager);
        this.renderLoadingScreen(this.textureManager);
        this.initTwitchStream();
        this.skinManager = new SkinManager(this.textureManager, new File(this.assetsDir, "skins"), this.sessionService);
        this.worldStorageSource = new AnvilWorldStorageSource(new File(this.gameDir, "saves"));
        this.soundManager = new SoundManager(this.resourceManager, this.options);
        this.resourceManager.addListener(this.soundManager);
        this.musicManager = new MusicManager(this);
        this.textRenderer = new TextRenderer(this.options, new Identifier("textures/font/ascii.png"), this.textureManager, false);
        if (this.options.language != null) {
            this.textRenderer.setUnicode(this.isUnicode());
            this.textRenderer.setBidirectional(this.languageManager.isBidirectional());
        }

        this.enchantingPhraseRenderer = new TextRenderer(this.options, new Identifier("textures/font/ascii_sga.png"), this.textureManager, false);
        this.resourceManager.addListener(this.textRenderer);
        this.resourceManager.addListener(this.enchantingPhraseRenderer);
        this.resourceManager.addListener(new GrassColorReloader());
        this.resourceManager.addListener(new FoliageColorReloader());
        Achievements.OPEN_INVENTORY.setFormatter(new Minecraft__59268710(this));
        this.mouse = new Mouse();
        this.logGlError("Pre startup");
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
        this.logGlError("Startup");
        this.blocksAtlas = new TextureAtlas("textures");
        this.blocksAtlas.setMaxMipLevel(this.options.mipmapLevels);
        this.textureManager.register(TextureAtlas.BLOCKS_LOCATION, this.blocksAtlas);
        this.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
        this.blocksAtlas.setFilter(false, this.options.mipmapLevels > 0);
        this.modelManager = new ModelManager(this.blocksAtlas);
        this.resourceManager.addListener(this.modelManager);
        this.itemRenderer = new ItemRenderer(this.textureManager, this.modelManager);
        this.entityRenderDispatcher = new EntityRenderDispatcher(this.textureManager, this.itemRenderer);
        this.itemInHandRenderer = new ItemInHandRenderer(this);
        this.resourceManager.addListener(this.itemRenderer);
        this.gameRenderer = new GameRenderer(this, this.resourceManager);
        this.resourceManager.addListener(this.gameRenderer);
        this.blockRenderer = new BlockRenderDispatcher(this.modelManager.getModelShaper(), this.options);
        this.resourceManager.addListener(this.blockRenderer);
        this.worldRenderer = new WorldRenderer(this);
        this.resourceManager.addListener(this.worldRenderer);
        this.toast = new ToastGui(this);
        GlStateManager.viewport(0, 0, this.width, this.height);
        this.particleManager = new ParticleManager(this.world, this.textureManager);
        this.logGlError("Post startup");
        this.gui = new GameGui(this);
        if (this.startupServerAddress != null) {
            this.openScreen(new ConnectScreen(new TitleScreen(), this, this.startupServerAddress, this.startupServerPort));
        } else {
            this.openScreen(new TitleScreen());
        }

        this.textureManager.close(this.logoLocation);
        this.logoLocation = null;
        this.progressRenderer = new ProgressRenderer(this);
        if (this.options.fullscreen && !this.fullscreen) {
            this.toggleFullscreen();
        }

        try {
            Display.setVSyncEnabled(this.options.vsync);
        } catch (OpenGLException var2) {
            this.options.vsync = false;
            this.options.save();
        }

        this.worldRenderer.loadEntityOutline();
    }

    private void initResourceMetadataSerializers() {
        this.resourceMetadataSerializerRegistry.register(new TextureMetadataSerializer(), TextureMetadata.class);
        this.resourceMetadataSerializerRegistry.register(new FontMetadataSerializer(), FontMetadata.class);
        this.resourceMetadataSerializerRegistry.register(new AnimationMetadataSerializer(), AnimationMetadata.class);
        this.resourceMetadataSerializerRegistry.register(new PackMetadataSerializer(), ResourcePackMetadata.class);
        this.resourceMetadataSerializerRegistry.register(new LanguageMetadataSerializer(), LanguageMetadata.class);
    }

    private void initTwitchStream() {
        try {
            this.twitchStream = new Twitch(this, Iterables.getFirst(this.userProperties.get("twitch_access_token"), null));
        } catch (Throwable var2) {
            this.twitchStream = new ErrorTwitchStream(var2);
            LOGGER.error("Couldn't initialize twitch stream");
        }
    }

    private void initDisplay() {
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

    private void initDisplayMode() {
        if (this.fullscreen) {
            Display.setFullscreen(true);
            DisplayMode var1 = Display.getDisplayMode();
            this.width = Math.max(1, var1.getWidth());
            this.height = Math.max(1, var1.getHeight());
        } else {
            Display.setDisplayMode(new DisplayMode(this.width, this.height));
        }
    }

    private void initIcon() {
        Utils__OS var1 = Utils.getOS();
        if (var1 != Utils__OS.MACOS) {
            InputStream var2 = null;
            InputStream var3 = null;

            try {
                var2 = this.defaultResourcePack.getAsset(new Identifier("icons/icon_16x16.png"));
                var3 = this.defaultResourcePack.getAsset(new Identifier("icons/icon_32x32.png"));
                if (var2 != null && var3 != null) {
                    Display.setIcon(new ByteBuffer[]{this.readImageBuffer(var2), this.readImageBuffer(var3)});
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

    public RenderTarget getRenderTarget() {
        return this.renderTarget;
    }

    public String getGameVersion() {
        return this.gameVersion;
    }

    private void initTimerHackThread() {
        Minecraft__32171470 var1 = new Minecraft__32171470(this, "Timer hack thread");
        var1.setDaemon(true);
        var1.start();
    }

    public void integratedServerCrashed(CrashReport var1) {
        this.crashed = true;
        this.crashReport = var1;
    }

    public void gameCrashed(CrashReport var1) {
        File var2 = new File(getInstance().gameDir, "crash-reports");
        File var3 = new File(var2, "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-client.txt");
        Bootstrap.sysout(var1.build());
        if (var1.getFile() != null) {
            Bootstrap.sysout("#@!@# Game crashed! Crash report saved to: #@!@# " + var1.getFile());
            System.exit(-1);
        } else if (var1.writeToFile(var3)) {
            Bootstrap.sysout("#@!@# Game crashed! Crash report saved to: #@!@# " + var3.getAbsolutePath());
            System.exit(-1);
        } else {
            Bootstrap.sysout("#@?@# Game crashed! Crash report could not be saved. #@?@#");
            System.exit(-2);
        }
    }

    public boolean isUnicode() {
        return this.languageManager.isUnicode() || this.options.forceUnicodeFont;
    }

    public void reloadResources() {
        ArrayList var1 = Lists.newArrayList(this.defaultResourcePacks);

        for (ResourcePacks__Entry var3 : this.resourcePacks.getApplied()) {
            var1.add(var3.get());
        }

        if (this.resourcePacks.getServerPack() != null) {
            var1.add(this.resourcePacks.getServerPack());
        }

        try {
            this.resourceManager.reload(var1);
        } catch (RuntimeException var4) {
            LOGGER.info("Caught error stitching, removing all assigned resourcepacks", var4);
            var1.clear();
            var1.addAll(this.defaultResourcePacks);
            this.resourcePacks.apply(Collections.emptyList());
            this.resourceManager.reload(var1);
            this.options.resourcePacks.clear();
            this.options.save();
        }

        this.languageManager.reload(var1);
        if (this.worldRenderer != null) {
            this.worldRenderer.reload();
        }
    }

    private ByteBuffer readImageBuffer(InputStream var1) {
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
        if (!var1.contains(var2) && Utils.getOS() == Utils__OS.MACOS) {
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

    private void renderLoadingScreen(TextureManager var1) {
        Window var2 = new Window(this);
        int var3 = var2.getScale();
        RenderTarget var4 = new RenderTarget(var2.getWidth() * var3, var2.getHeight() * var3, true);
        var4.bindWrite(false);
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0, var2.getWidth(), var2.getHeight(), 0.0, 1000.0, 3000.0);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        GlStateManager.translatef(0.0F, 0.0F, -2000.0F);
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        GlStateManager.disableDepthTest();
        GlStateManager.enableTexture();
        InputStream var5 = null;

        try {
            var5 = this.defaultResourcePack.getResource(MOJANG_LOGO_LOCATION);
            this.logoLocation = var1.register("logo", new DynamicTexture(ImageIO.read(var5)));
            var1.bind(this.logoLocation);
        } catch (IOException var12) {
            LOGGER.error("Unable to load logo: " + MOJANG_LOGO_LOCATION, var12);
        } finally {
            IOUtils.closeQuietly(var5);
        }

        Tesselator var6 = Tesselator.getInstance();
        BufferBuilder var7 = var6.getBuffer();
        var7.begin();
        var7.color(16777215);
        var7.vertex(0.0, this.height, 0.0, 0.0, 0.0);
        var7.vertex(this.width, this.height, 0.0, 0.0, 0.0);
        var7.vertex(this.width, 0.0, 0.0, 0.0, 0.0);
        var7.vertex(0.0, 0.0, 0.0, 0.0, 0.0);
        var6.end();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        var7.color(16777215);
        short var8 = 256;
        short var9 = 256;
        this.draw((var2.getWidth() - var8) / 2, (var2.getHeight() - var9) / 2, 0, 0, var8, var9);
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        var4.unbindWrite();
        var4.draw(var2.getWidth() * var3, var2.getHeight() * var3);
        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(516, 0.1F);
        this.updateDisplay();
    }

    public void draw(int var1, int var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;
        BufferBuilder var9 = Tesselator.getInstance().getBuffer();
        var9.begin();
        var9.vertex(var1 + 0, var2 + var6, 0.0, (var3 + 0) * var7, (var4 + var6) * var8);
        var9.vertex(var1 + var5, var2 + var6, 0.0, (var3 + var5) * var7, (var4 + var6) * var8);
        var9.vertex(var1 + var5, var2 + 0, 0.0, (var3 + var5) * var7, (var4 + 0) * var8);
        var9.vertex(var1 + 0, var2 + 0, 0.0, (var3 + 0) * var7, (var4 + 0) * var8);
        Tesselator.getInstance().end();
    }

    public WorldStorageSource getWorldStorageSource() {
        return this.worldStorageSource;
    }

    public void openScreen(Screen var1) {
        if (this.screen != null) {
            this.screen.removed();
        }

        if (var1 == null && this.world == null) {
            var1 = new TitleScreen();
        } else if (var1 == null && this.player.getHealth() <= 0.0F) {
            var1 = new DeathScreen();
        }

        if (var1 instanceof TitleScreen) {
            this.options.debugEnabled = false;
            this.gui.getChat().clear();
        }

        this.screen = var1;
        if (var1 != null) {
            this.unlockMouse();
            Window var2 = new Window(this);
            int var3 = var2.getWidth();
            int var4 = var2.getHeight();
            var1.init(this, var3, var4);
            this.skipGameRender = false;
        } else {
            this.soundManager.resume();
            this.lockMouse();
        }
    }

    private void logGlError(String var1) {
        if (this.logGlErrors) {
            int var2 = GL11.glGetError();
            if (var2 != 0) {
                String var3 = GLU.gluErrorString(var2);
                LOGGER.error("########## GL ERROR ##########");
                LOGGER.error("@ " + var1);
                LOGGER.error(var2 + ": " + var3);
            }
        }
    }

    public void shutdown() {
        try {
            this.twitchStream.shutdown();
            LOGGER.info("Stopping!");

            try {
                this.setWorld(null);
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

    private void runGame() {
        long var1 = System.nanoTime();
        this.profiler.push("root");
        if (Display.isCreated() && Display.isCloseRequested()) {
            this.stop();
        }

        if (this.paused && this.world != null) {
            float var3 = this.timer.partialTick;
            this.timer.advance();
            this.timer.partialTick = var3;
        } else {
            this.timer.advance();
        }

        this.profiler.push("scheduledExecutables");
        synchronized (this.tasks) {
            while (!this.tasks.isEmpty()) {
                Utils.run((FutureTask)this.tasks.poll(), LOGGER);
            }
        }

        this.profiler.pop();
        long var11 = System.nanoTime();
        this.profiler.push("tick");

        for (int var5 = 0; var5 < this.timer.ticksThisFrame; var5++) {
            this.tick();
        }

        this.profiler.swap("preRenderErrors");
        long var12 = System.nanoTime() - var11;
        this.logGlError("Pre render");
        this.profiler.swap("sound");
        this.soundManager.updateListener(this.player, this.timer.partialTick);
        this.profiler.pop();
        this.profiler.push("render");
        GlStateManager.pushMatrix();
        GlStateManager.clear(16640);
        this.renderTarget.bindWrite(true);
        this.profiler.push("display");
        GlStateManager.enableTexture();
        if (this.player != null && this.player.isInWall()) {
            this.options.perspective = 0;
        }

        this.profiler.pop();
        if (!this.skipGameRender) {
            this.profiler.swap("gameRenderer");
            this.gameRenderer.render(this.timer.partialTick, var1);
            this.profiler.pop();
        }

        this.profiler.pop();
        if (this.options.debugEnabled && this.options.debugProfilerEnabled && !this.options.hideGui) {
            if (!this.profiler.profiling) {
                this.profiler.reset();
            }

            this.profiler.profiling = true;
            this.renderProfilerChart(var12);
        } else {
            this.profiler.profiling = false;
            this.timeAfterLastTick = System.nanoTime();
        }

        this.toast.render();
        this.renderTarget.unbindWrite();
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        this.renderTarget.draw(this.width, this.height);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        this.gameRenderer.renderStreamOverlay(this.timer.partialTick);
        GlStateManager.popMatrix();
        this.profiler.push("root");
        this.updateDisplay();
        Thread.yield();
        this.profiler.push("stream");
        this.profiler.push("update");
        this.twitchStream.update();
        this.profiler.swap("submit");
        this.twitchStream.submit();
        this.profiler.pop();
        this.profiler.pop();
        this.logGlError("Post render");
        this.fpsCounter++;
        this.paused = this.isSingleplayer() && this.screen != null && this.screen.shouldPauseGame() && !this.server.isPublished();
        long var7 = System.nanoTime();
        this.frameTimeLogger.log(var7 - this.lastNanoTime);
        this.lastNanoTime = var7;

        while (getTime() >= this.timeAtLastSecond + 1000L) {
            currentFps = this.fpsCounter;
            this.fpsDebugInfo = String.format(
                "%d fps (%d chunk update%s) T: %s%s%s%s%s",
                currentFps,
                RenderChunk.updateCounter,
                RenderChunk.updateCounter != 1 ? "s" : "",
                this.options.fpsLimit == GameOptions__Option.FRAMERATE_LIMIT.getMax() ? "inf" : this.options.fpsLimit,
                this.options.vsync ? " vsync" : "",
                this.options.fancyGraphics ? "" : " fast",
                this.options.cloudRenderMode == 0 ? "" : (this.options.cloudRenderMode == 1 ? " fast-clouds" : " fancy-clouds"),
                GLX.useVbo() ? " vbo" : ""
            );
            RenderChunk.updateCounter = 0;
            this.timeAtLastSecond += 1000L;
            this.fpsCounter = 0;
            this.snooper.populate();
            if (!this.snooper.isInitialized()) {
                this.snooper.init();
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

                this.resize(this.width, this.height);
            }
        }
    }

    public int getMaxFramerate() {
        return this.world == null && this.screen != null ? 30 : this.options.fpsLimit;
    }

    public boolean isFramerateValid() {
        return this.getMaxFramerate() < GameOptions__Option.FRAMERATE_LIMIT.getMax();
    }

    public void cleanHeap() {
        try {
            MEMORY_RESERVED_FOR_CRASH = new byte[0];
            this.worldRenderer.releaseGlLists();
        } catch (Throwable var3) {
        }

        try {
            System.gc();
            this.setWorld(null);
        } catch (Throwable var2) {
        }

        System.gc();
    }

    private void selectProfilerChartSection(int var1) {
        List var2 = this.profiler.getResults(this.openProfilerSection);
        if (var2 != null && !var2.isEmpty()) {
            Profiler__Result var3 = (Profiler__Result)var2.remove(0);
            if (var1 == 0) {
                if (var3.location.length() > 0) {
                    int var4 = this.openProfilerSection.lastIndexOf(".");
                    if (var4 >= 0) {
                        this.openProfilerSection = this.openProfilerSection.substring(0, var4);
                    }
                }
            } else if (--var1 < var2.size() && !((Profiler__Result)var2.get(var1)).location.equals("unspecified")) {
                if (this.openProfilerSection.length() > 0) {
                    this.openProfilerSection = this.openProfilerSection + ".";
                }

                this.openProfilerSection = this.openProfilerSection + ((Profiler__Result)var2.get(var1)).location;
            }
        }
    }

    private void renderProfilerChart(long var1) {
        if (this.profiler.profiling) {
            List var3 = this.profiler.getResults(this.openProfilerSection);
            Profiler__Result var4 = (Profiler__Result)var3.remove(0);
            GlStateManager.clear(256);
            GlStateManager.matrixMode(5889);
            GlStateManager.enableColorMaterial();
            GlStateManager.loadIdentity();
            GlStateManager.ortho(0.0, this.width, this.height, 0.0, 1000.0, 3000.0);
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            GlStateManager.translatef(0.0F, 0.0F, -2000.0F);
            GL11.glLineWidth(1.0F);
            GlStateManager.disableTexture();
            Tesselator var5 = Tesselator.getInstance();
            BufferBuilder var6 = var5.getBuffer();
            short var7 = 160;
            int var8 = this.width - var7 - 10;
            int var9 = this.height - var7 * 2;
            GlStateManager.enableBlend();
            var6.begin();
            var6.color(0, 200);
            var6.vertex(var8 - var7 * 1.1F, var9 - var7 * 0.6F - 16.0F, 0.0);
            var6.vertex(var8 - var7 * 1.1F, var9 + var7 * 2, 0.0);
            var6.vertex(var8 + var7 * 1.1F, var9 + var7 * 2, 0.0);
            var6.vertex(var8 + var7 * 1.1F, var9 - var7 * 0.6F - 16.0F, 0.0);
            var5.end();
            GlStateManager.disableBlend();
            double var10 = 0.0;

            for (int var12 = 0; var12 < var3.size(); var12++) {
                Profiler__Result var13 = (Profiler__Result)var3.get(var12);
                int var14 = MathHelper.floor(var13.percentageOfParent / 4.0) + 1;
                var6.begin(6);
                var6.color(var13.getColor());
                var6.vertex(var8, var9, 0.0);

                for (int var15 = var14; var15 >= 0; var15--) {
                    float var16 = (float)((var10 + var13.percentageOfParent * var15 / var14) * (float) Math.PI * 2.0 / 100.0);
                    float var17 = MathHelper.sin(var16) * var7;
                    float var18 = MathHelper.cos(var16) * var7 * 0.5F;
                    var6.vertex(var8 + var17, var9 - var18, 0.0);
                }

                var5.end();
                var6.begin(5);
                var6.color((var13.getColor() & 16711422) >> 1);

                for (int var26 = var14; var26 >= 0; var26--) {
                    float var32 = (float)((var10 + var13.percentageOfParent * var26 / var14) * (float) Math.PI * 2.0 / 100.0);
                    float var33 = MathHelper.sin(var32) * var7;
                    float var34 = MathHelper.cos(var32) * var7 * 0.5F;
                    var6.vertex(var8 + var33, var9 - var34, 0.0);
                    var6.vertex(var8 + var33, var9 - var34 + 10.0F, 0.0);
                }

                var5.end();
                var10 += var13.percentageOfParent;
            }

            DecimalFormat var19 = new DecimalFormat("##0.00");
            GlStateManager.enableTexture();
            String var20 = "";
            if (!var4.location.equals("unspecified")) {
                var20 = var20 + "[0] ";
            }

            if (var4.location.length() == 0) {
                var20 = var20 + "ROOT ";
            } else {
                var20 = var20 + var4.location + " ";
            }

            int var24 = 16777215;
            this.textRenderer.drawWithShadow(var20, var8 - var7, var9 - var7 / 2 - 16, var24);
            this.textRenderer
                .drawWithShadow(
                    var20 = var19.format(var4.percentageOfTotal) + "%", var8 + var7 - this.textRenderer.getWidth(var20), var9 - var7 / 2 - 16, var24
                );

            for (int var23 = 0; var23 < var3.size(); var23++) {
                Profiler__Result var25 = (Profiler__Result)var3.get(var23);
                String var27 = "";
                if (var25.location.equals("unspecified")) {
                    var27 = var27 + "[?] ";
                } else {
                    var27 = var27 + "[" + (var23 + 1) + "] ";
                }

                var27 = var27 + var25.location;
                this.textRenderer.drawWithShadow(var27, var8 - var7, var9 + var7 / 2 + var23 * 8 + 20, var25.getColor());
                this.textRenderer
                    .drawWithShadow(
                        var27 = var19.format(var25.percentageOfParent) + "%",
                        var8 + var7 - 50 - this.textRenderer.getWidth(var27),
                        var9 + var7 / 2 + var23 * 8 + 20,
                        var25.getColor()
                    );
                this.textRenderer
                    .drawWithShadow(
                        var27 = var19.format(var25.percentageOfTotal) + "%",
                        var8 + var7 - this.textRenderer.getWidth(var27),
                        var9 + var7 / 2 + var23 * 8 + 20,
                        var25.getColor()
                    );
            }
        }
    }

    public void stop() {
        this.running = false;
    }

    public void lockMouse() {
        if (Display.isActive()) {
            if (!this.focused) {
                this.focused = true;
                this.mouse.lock();
                this.openScreen(null);
                this.attackCooldown = 10000;
            }
        }
    }

    public void unlockMouse() {
        if (this.focused) {
            KeyBinding.releaseAll();
            this.focused = false;
            this.mouse.unlock();
        }
    }

    public void pauseGame() {
        if (this.screen == null) {
            this.openScreen(new GameMenuScreen());
            if (this.isSingleplayer() && !this.server.isPublished()) {
                this.soundManager.pause();
            }
        }
    }

    private void handleMouseDown(boolean var1) {
        if (!var1) {
            this.attackCooldown = 0;
        }

        if (this.attackCooldown <= 0 && !this.player.hasItemInUse()) {
            if (var1 && this.crosshairTarget != null && this.crosshairTarget.type == HitResult__Type.BLOCK) {
                BlockPos var2 = this.crosshairTarget.getPos();
                if (this.world.getBlockState(var2).getBlock().getMaterial() != Material.AIR
                    && this.interactionManager.tickBlockMining(var2, this.crosshairTarget.face)) {
                    this.particleManager.addBlockMiningParticles(var2, this.crosshairTarget.face);
                    this.player.swingArm();
                }
            } else {
                this.interactionManager.stopMiningBlock();
            }
        }
    }

    private void doAttack() {
        if (this.attackCooldown <= 0) {
            this.player.swingArm();
            if (this.crosshairTarget == null) {
                LOGGER.error("Null returned as 'hitResult', this shouldn't happen!");
                if (this.interactionManager.hasAttackCooldown()) {
                    this.attackCooldown = 10;
                }
            } else {
                switch (this.crosshairTarget.type) {
                    case ENTITY:
                        this.interactionManager.attackEntity(this.player, this.crosshairTarget.entity);
                        break;
                    case BLOCK:
                        BlockPos var1 = this.crosshairTarget.getPos();
                        if (this.world.getBlockState(var1).getBlock().getMaterial() != Material.AIR) {
                            this.interactionManager.startMiningBlock(var1, this.crosshairTarget.face);
                            break;
                        }
                    case MISS:
                    default:
                        if (this.interactionManager.hasAttackCooldown()) {
                            this.attackCooldown = 10;
                        }
                }
            }
        }
    }

    private void doUse() {
        if (!this.interactionManager.isMiningBlock()) {
            this.useKeyCooldown = 4;
            boolean var1 = true;
            ItemStack var2 = this.player.inventory.getSelectedItem();
            if (this.crosshairTarget == null) {
                LOGGER.warn("Null returned as 'hitResult', this shouldn't happen!");
            } else {
                switch (this.crosshairTarget.type) {
                    case ENTITY:
                        if (this.interactionManager.interactEntityAt(this.player, this.crosshairTarget.entity, this.crosshairTarget)) {
                            var1 = false;
                        } else if (this.interactionManager.interactEntity(this.player, this.crosshairTarget.entity)) {
                            var1 = false;
                        }
                        break;
                    case BLOCK:
                        BlockPos var3 = this.crosshairTarget.getPos();
                        if (this.world.getBlockState(var3).getBlock().getMaterial() != Material.AIR) {
                            int var4 = var2 != null ? var2.size : 0;
                            if (this.interactionManager.useBlock(this.player, this.world, var2, var3, this.crosshairTarget.face, this.crosshairTarget.facePos)) {
                                var1 = false;
                                this.player.swingArm();
                            }

                            if (var2 == null) {
                                return;
                            }

                            if (var2.size == 0) {
                                this.player.inventory.items[this.player.inventory.selectedSlot] = null;
                            } else if (var2.size != var4 || this.interactionManager.hasCreativeInventory()) {
                                this.gameRenderer.itemInHandRenderer.onBlockUsed();
                            }
                        }
                }
            }

            if (var1) {
                ItemStack var5 = this.player.inventory.getSelectedItem();
                if (var5 != null && this.interactionManager.useItem(this.player, this.world, var5)) {
                    this.gameRenderer.itemInHandRenderer.onItemUsed();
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
                Display.setDisplayMode(new DisplayMode(this.initWidth, this.initHeight));
                this.width = this.initWidth;
                this.height = this.initHeight;
                if (this.width <= 0) {
                    this.width = 1;
                }

                if (this.height <= 0) {
                    this.height = 1;
                }
            }

            if (this.screen != null) {
                this.resize(this.width, this.height);
            } else {
                this.onResolutionChanged();
            }

            Display.setFullscreen(this.fullscreen);
            Display.setVSyncEnabled(this.options.vsync);
            this.updateDisplay();
        } catch (Exception var2) {
            LOGGER.error("Couldn't toggle fullscreen", var2);
        }
    }

    private void resize(int var1, int var2) {
        this.width = Math.max(1, var1);
        this.height = Math.max(1, var2);
        if (this.screen != null) {
            Window var3 = new Window(this);
            this.screen.resize(this, var3.getWidth(), var3.getHeight());
        }

        this.progressRenderer = new ProgressRenderer(this);
        this.onResolutionChanged();
    }

    private void onResolutionChanged() {
        this.renderTarget.resize(this.width, this.height);
        if (this.gameRenderer != null) {
            this.gameRenderer.onResolutionChanged(this.width, this.height);
        }
    }

    public void tick() {
        if (this.useKeyCooldown > 0) {
            this.useKeyCooldown--;
        }

        this.profiler.push("gui");
        if (!this.paused) {
            this.gui.tick();
        }

        this.profiler.pop();
        this.gameRenderer.pick(1.0F);
        this.profiler.push("gameMode");
        if (!this.paused && this.world != null) {
            this.interactionManager.tick();
        }

        this.profiler.swap("textures");
        if (!this.paused) {
            this.textureManager.tick();
        }

        if (this.screen == null && this.player != null) {
            if (this.player.getHealth() <= 0.0F) {
                this.openScreen(null);
            } else if (this.player.isSleeping() && this.world != null) {
                this.openScreen(new SleepingChatScreen());
            }
        } else if (this.screen != null && this.screen instanceof SleepingChatScreen && !this.player.isSleeping()) {
            this.openScreen(null);
        }

        if (this.screen != null) {
            this.attackCooldown = 10000;
        }

        if (this.screen != null) {
            try {
                this.screen.handleInputs();
            } catch (Throwable var7) {
                CrashReport var2 = CrashReport.of(var7, "Updating screen events");
                CrashReportCategory var3 = var2.addCategory("Affected screen");
                var3.add("Screen name", new Minecraft__35945227(this));
                throw new CrashException(var2);
            }

            if (this.screen != null) {
                try {
                    this.screen.tick();
                } catch (Throwable var6) {
                    CrashReport var12 = CrashReport.of(var6, "Ticking screen");
                    CrashReportCategory var16 = var12.addCategory("Affected screen");
                    var16.add("Screen name", new Minecraft__32094868(this));
                    throw new CrashException(var12);
                }
            }
        }

        if (this.screen == null || this.screen.passEvents) {
            this.profiler.swap("mouse");

            while (org.lwjgl.input.Mouse.next()) {
                int var1 = org.lwjgl.input.Mouse.getEventButton();
                KeyBinding.set(var1 - 100, org.lwjgl.input.Mouse.getEventButtonState());
                if (org.lwjgl.input.Mouse.getEventButtonState()) {
                    if (this.player.isSpectator() && var1 == 2) {
                        this.gui.getSpectatorGui().mouseMiddleClicked();
                    } else {
                        KeyBinding.click(var1 - 100);
                    }
                }

                long var13 = getTime() - this.lastTickTime;
                if (var13 <= 200L) {
                    int var4 = org.lwjgl.input.Mouse.getEventDWheel();
                    if (var4 != 0) {
                        if (this.player.isSpectator()) {
                            var4 = var4 < 0 ? -1 : 1;
                            if (this.gui.getSpectatorGui().isMenuActive()) {
                                this.gui.getSpectatorGui().mouseScrolled(-var4);
                            } else {
                                float var5 = MathHelper.clamp(this.player.abilities.getFlySpeed() + var4 * 0.005F, 0.0F, 0.2F);
                                this.player.abilities.setFlySpeed(var5);
                            }
                        } else {
                            this.player.inventory.scrollInHotbar(var4);
                        }
                    }

                    if (this.screen == null) {
                        if (!this.focused && org.lwjgl.input.Mouse.getEventButtonState()) {
                            this.lockMouse();
                        }
                    } else if (this.screen != null) {
                        this.screen.handleMouse();
                    }
                }
            }

            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }

            this.profiler.swap("keyboard");

            while (Keyboard.next()) {
                int var9 = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() + 256 : Keyboard.getEventKey();
                KeyBinding.set(var9, Keyboard.getEventKeyState());
                if (Keyboard.getEventKeyState()) {
                    KeyBinding.click(var9);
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

                this.handleGuiKeyBindings();
                if (Keyboard.getEventKeyState()) {
                    if (var9 == 62 && this.gameRenderer != null) {
                        this.gameRenderer.disableShader();
                    }

                    if (this.screen != null) {
                        this.screen.handleKeyboard();
                    } else {
                        if (var9 == 1) {
                            this.pauseGame();
                        }

                        if (var9 == 32 && Keyboard.isKeyDown(61) && this.gui != null) {
                            this.gui.getChat().clear();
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
                            this.options.set(GameOptions__Option.RENDER_DISTANCE, Screen.isShiftDown() ? -1 : 1);
                        }

                        if (var9 == 30 && Keyboard.isKeyDown(61)) {
                            this.worldRenderer.reload();
                        }

                        if (var9 == 35 && Keyboard.isKeyDown(61)) {
                            this.options.advancedItemTooltips = !this.options.advancedItemTooltips;
                            this.options.save();
                        }

                        if (var9 == 48 && Keyboard.isKeyDown(61)) {
                            this.entityRenderDispatcher.setRenderHitboxes(!this.entityRenderDispatcher.shouldRenderHitboxes());
                        }

                        if (var9 == 25 && Keyboard.isKeyDown(61)) {
                            this.options.pauseOnUnfocus = !this.options.pauseOnUnfocus;
                            this.options.save();
                        }

                        if (var9 == 59) {
                            this.options.hideGui = !this.options.hideGui;
                        }

                        if (var9 == 61) {
                            this.options.debugEnabled = !this.options.debugEnabled;
                            this.options.debugProfilerEnabled = Screen.isShiftDown();
                            this.options.debugTpsEnabled = Screen.isAltDown();
                        }

                        if (this.options.togglePerspectiveKey.consumeClick()) {
                            this.options.perspective++;
                            if (this.options.perspective > 2) {
                                this.options.perspective = 0;
                            }

                            if (this.options.perspective == 0) {
                                this.gameRenderer.updateShader(this.getCamera());
                            } else if (this.options.perspective == 1) {
                                this.gameRenderer.updateShader(null);
                            }

                            this.worldRenderer.onViewChanged();
                        }

                        if (this.options.smoothCameraKey.consumeClick()) {
                            this.options.smoothCamera = !this.options.smoothCamera;
                        }
                    }

                    if (this.options.debugEnabled && this.options.debugProfilerEnabled) {
                        if (var9 == 11) {
                            this.selectProfilerChartSection(0);
                        }

                        for (int var14 = 0; var14 < 9; var14++) {
                            if (var9 == 2 + var14) {
                                this.selectProfilerChartSection(var14 + 1);
                            }
                        }
                    }
                }
            }

            for (int var10 = 0; var10 < 9; var10++) {
                if (this.options.hotbarKeyBindings[var10].consumeClick()) {
                    if (this.player.isSpectator()) {
                        this.gui.getSpectatorGui().selectSlot(var10);
                    } else {
                        this.player.inventory.selectedSlot = var10;
                    }
                }
            }

            boolean var11 = this.options.chatVisibility != PlayerEntity__ChatVisibility.HIDDEN;

            while (this.options.inventoryKey.consumeClick()) {
                if (this.interactionManager.hasRidingInventory()) {
                    this.player.openRidingInventory();
                } else {
                    this.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket__Status.OPEN_INVENTORY_ACHIEVEMENT));
                    this.openScreen(new SurvivalInventoryScreen(this.player));
                }
            }

            while (this.options.dropKey.consumeClick()) {
                if (!this.player.isSpectator()) {
                    this.player.dropItem(Screen.isControlDown());
                }
            }

            while (this.options.chatKey.consumeClick() && var11) {
                this.openScreen(new ChatScreen());
            }

            if (this.screen == null && this.options.commandKey.consumeClick() && var11) {
                this.openScreen(new ChatScreen("/"));
            }

            if (this.player.hasItemInUse()) {
                if (!this.options.useKey.isPressed()) {
                    this.interactionManager.stopUsingHand(this.player);
                }

                while (this.options.attackKey.consumeClick()) {
                }

                while (this.options.useKey.consumeClick()) {
                }

                while (this.options.pickItemKey.consumeClick()) {
                }
            } else {
                while (this.options.attackKey.consumeClick()) {
                    this.doAttack();
                }

                while (this.options.useKey.consumeClick()) {
                    this.doUse();
                }

                while (this.options.pickItemKey.consumeClick()) {
                    this.doPick();
                }
            }

            if (this.options.useKey.isPressed() && this.useKeyCooldown == 0 && !this.player.hasItemInUse()) {
                this.doUse();
            }

            this.handleMouseDown(this.screen == null && this.options.attackKey.isPressed() && this.focused);
        }

        if (this.world != null) {
            if (this.player != null) {
                this.joinPlayerCounter++;
                if (this.joinPlayerCounter == 30) {
                    this.joinPlayerCounter = 0;
                    this.world.addEntityAlways(this.player);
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
                if (this.world.getLightningCooldown() > 0) {
                    this.world.setLightningCooldown(this.world.getLightningCooldown() - 1);
                }

                this.world.tickEntities();
            }
        } else if (this.gameRenderer.hasShader()) {
            this.gameRenderer.closeShader();
        }

        if (!this.paused) {
            this.musicManager.tick();
            this.soundManager.tick();
        }

        if (this.world != null) {
            if (!this.paused) {
                this.world.setAllowedMobSpawns(this.world.getDifficulty() != Difficulty.PEACEFUL, true);

                try {
                    this.world.tick();
                } catch (Throwable var8) {
                    CrashReport var15 = CrashReport.of(var8, "Exception in world tick");
                    if (this.world == null) {
                        CrashReportCategory var17 = var15.addCategory("Affected level");
                        var17.add("Problem", "Level is null!");
                    } else {
                        this.world.populateCrashReport(var15);
                    }

                    throw new CrashException(var15);
                }
            }

            this.profiler.swap("animateTick");
            if (!this.paused && this.world != null) {
                this.world.doRandomDisplayTicks(MathHelper.floor(this.player.x), MathHelper.floor(this.player.y), MathHelper.floor(this.player.z));
            }

            this.profiler.swap("particles");
            if (!this.paused) {
                this.particleManager.tick();
            }
        } else if (this.connection != null) {
            this.profiler.swap("pendingConnection");
            this.connection.tick();
        }

        this.profiler.pop();
        this.lastTickTime = getTime();
    }

    public void startGame(String var1, String var2, WorldSettings var3) {
        this.setWorld(null);
        System.gc();
        WorldStorage var4 = this.worldStorageSource.get(var1, false);
        WorldData var5 = var4.loadData();
        if (var5 == null && var3 != null) {
            var5 = new WorldData(var3, var1);
            var4.saveData(var5);
        }

        if (var3 == null) {
            var3 = new WorldSettings(var5);
        }

        try {
            this.server = new IntegratedServer(this, var1, var2, var3);
            this.server.start();
            this.isIntegratedServerRunning = true;
        } catch (Throwable var10) {
            CrashReport var7 = CrashReport.of(var10, "Starting integrated server");
            CrashReportCategory var8 = var7.addCategory("Starting integrated server");
            var8.add("Level ID", var1);
            var8.add("Level Name", var2);
            throw new CrashException(var7);
        }

        this.progressRenderer.progressStartNoAbort(I18n.translate("menu.loadingLevel"));

        while (!this.server.isLoading()) {
            String var6 = this.server.getLoadingStage();
            if (var6 != null) {
                this.progressRenderer.progressStage(I18n.translate(var6));
            } else {
                this.progressRenderer.progressStage("");
            }

            try {
                Thread.sleep(200L);
            } catch (InterruptedException var9) {
            }
        }

        this.openScreen(null);
        SocketAddress var11 = this.server.getConnection().bindLocal();
        Connection var12 = Connection.connectLocal(var11);
        var12.setListener(new ClientLoginNetworkHandler(var12, this, null));
        var12.send(new HandshakeC2SPacket(47, var11.toString(), 0, NetworkProtocol.LOGIN));
        var12.send(new HelloC2SPacket(this.getSession().getProfile()));
        this.connection = var12;
    }

    public void setWorld(ClientWorld var1) {
        this.setWorld(var1, "");
    }

    public void setWorld(ClientWorld var1, String var2) {
        if (var1 == null) {
            ClientPlayNetworkHandler var3 = this.getNetworkHandler();
            if (var3 != null) {
                var3.closeWorld();
            }

            if (this.server != null && this.server.hasGameDirectory()) {
                this.server.stop();
                this.server.resetInstance();
            }

            this.server = null;
            this.toast.clear();
            this.gameRenderer.getMapRenderer().clearStateTextures();
        }

        this.camera = null;
        this.connection = null;
        if (this.progressRenderer != null) {
            this.progressRenderer.updateTitle(var2);
            this.progressRenderer.progressStage("");
        }

        if (var1 == null && this.world != null) {
            if (this.resourcePacks.getServerPack() != null) {
                this.resourcePacks.removeServerPack();
                this.reloadResourcesAsync();
            }

            this.gui.resetPlayerTabOverlay();
            this.setCurrentServerEntry(null);
            this.isIntegratedServerRunning = false;
        }

        this.soundManager.stop();
        this.world = var1;
        if (var1 != null) {
            if (this.worldRenderer != null) {
                this.worldRenderer.setWorld(var1);
            }

            if (this.particleManager != null) {
                this.particleManager.setWorld(var1);
            }

            if (this.player == null) {
                this.player = this.interactionManager.createPlayer(var1, new PlayerStats());
                this.interactionManager.initPlayer(this.player);
            }

            this.player.resetPos();
            var1.addEntity(this.player);
            this.player.input = new KeyboardInput(this.options);
            this.interactionManager.adjustPlayer(this.player);
            this.camera = this.player;
        } else {
            this.worldStorageSource.flush();
            this.player = null;
        }

        System.gc();
        this.lastTickTime = 0L;
    }

    public void respawnPlayer(int var1) {
        this.world.resetSpawnPoint();
        this.world.unloadEntities();
        int var2 = 0;
        String var3 = null;
        if (this.player != null) {
            var2 = this.player.getNetworkId();
            this.world.removeEntity(this.player);
            var3 = this.player.getServerBrand();
        }

        this.camera = null;
        LocalClientPlayerEntity var4 = this.player;
        this.player = this.interactionManager.createPlayer(this.world, this.player == null ? new PlayerStats() : this.player.getStats());
        this.player.getSyncedData().update(var4.getSyncedData().getAll());
        this.player.dimension = var1;
        this.camera = this.player;
        this.player.resetPos();
        this.player.setServerBrand(var3);
        this.world.addEntity(this.player);
        this.interactionManager.initPlayer(this.player);
        this.player.input = new KeyboardInput(this.options);
        this.player.setNetworkId(var2);
        this.interactionManager.adjustPlayer(this.player);
        this.player.setReducedDebugInfo(var4.hasReducedDebugInfo());
        if (this.screen instanceof DeathScreen) {
            this.openScreen(null);
        }
    }

    public final boolean isDemo() {
        return this.demo;
    }

    public ClientPlayNetworkHandler getNetworkHandler() {
        return this.player != null ? this.player.networkHandler : null;
    }

    public static boolean isDisplayGui() {
        return INSTANCE == null || !INSTANCE.options.hideGui;
    }

    public static boolean isFancyGraphicsEnabled() {
        return INSTANCE != null && INSTANCE.options.fancyGraphics;
    }

    public static boolean isAmbientOcclusionEnabled() {
        return INSTANCE != null && INSTANCE.options.ambientOcclusion != 0;
    }

    private void doPick() {
        if (this.crosshairTarget != null) {
            boolean var1 = this.player.abilities.creativeMode;
            int var3 = 0;
            boolean var4 = false;
            BlockEntity var5 = null;
            Item var2;
            if (this.crosshairTarget.type == HitResult__Type.BLOCK) {
                BlockPos var6 = this.crosshairTarget.getPos();
                Block var7 = this.world.getBlockState(var6).getBlock();
                if (var7.getMaterial() == Material.AIR) {
                    return;
                }

                var2 = var7.getPickItem(this.world, var6);
                if (var2 == null) {
                    return;
                }

                if (var1 && Screen.isControlDown()) {
                    var5 = this.world.getBlockEntity(var6);
                }

                Block var8 = var2 instanceof BlockItem && !var7.hasPickItemMetadata() ? Block.byItem(var2) : var7;
                var3 = var8.getPickItemMetadata(this.world, var6);
                var4 = var2.hasCustomData();
            } else {
                if (this.crosshairTarget.type != HitResult__Type.ENTITY || this.crosshairTarget.entity == null || !var1) {
                    return;
                }

                if (this.crosshairTarget.entity instanceof PaintingEntity) {
                    var2 = Items.PAINTING;
                } else if (this.crosshairTarget.entity instanceof LeadKnotEntity) {
                    var2 = Items.LEAD;
                } else if (this.crosshairTarget.entity instanceof ItemFrameEntity) {
                    ItemFrameEntity var9 = (ItemFrameEntity)this.crosshairTarget.entity;
                    ItemStack var12 = var9.getDisplayItem();
                    if (var12 == null) {
                        var2 = Items.ITEM_FRAME;
                    } else {
                        var2 = var12.getItem();
                        var3 = var12.getMetadata();
                        var4 = true;
                    }
                } else if (this.crosshairTarget.entity instanceof MinecartEntity) {
                    MinecartEntity var10 = (MinecartEntity)this.crosshairTarget.entity;
                    switch (var10.getMinecartType()) {
                        case FURNACE:
                            var2 = Items.FURNACE_MINECART;
                            break;
                        case CHEST:
                            var2 = Items.CHEST_MINECART;
                            break;
                        case TNT:
                            var2 = Items.TNT_MINECART;
                            break;
                        case HOPPER:
                            var2 = Items.HOPPER_MINECART;
                            break;
                        case COMMAND_BLOCK:
                            var2 = Items.COMMAND_BLOCK_MINECART;
                            break;
                        default:
                            var2 = Items.MINECART;
                    }
                } else if (this.crosshairTarget.entity instanceof BoatEntity) {
                    var2 = Items.BOAT;
                } else if (this.crosshairTarget.entity instanceof ArmorStandEntity) {
                    var2 = Items.ARMOR_STAND;
                } else {
                    var2 = Items.SPAWN_EGG;
                    var3 = Entities.getId(this.crosshairTarget.entity);
                    var4 = true;
                    if (!Entities.SPAWN_EGG_DATA.containsKey(var3)) {
                        return;
                    }
                }
            }

            PlayerInventory var11 = this.player.inventory;
            if (var5 == null) {
                var11.selectSlot(var2, var3, var4, var1);
            } else {
                ItemStack var13 = this.pickBlockEntity(var2, var3, var5);
                var11.setItem(var11.selectedSlot, var13);
            }

            if (var1) {
                int var14 = this.player.playerMenu.slots.size() - 9 + var11.selectedSlot;
                this.interactionManager.addItemToCreativeMenu(var11.getItem(var11.selectedSlot), var14);
            }
        }
    }

    private ItemStack pickBlockEntity(Item var1, int var2, BlockEntity var3) {
        ItemStack var4 = new ItemStack(var1, 1, var2);
        NbtCompound var5 = new NbtCompound();
        var3.writeNbt(var5);
        if (var1 == Items.SKULL && var5.contains("Owner")) {
            NbtCompound var8 = var5.getCompound("Owner");
            NbtCompound var9 = new NbtCompound();
            var9.put("SkullOwner", var8);
            var4.setNbt(var9);
            return var4;
        } else {
            var4.addToNbt("BlockEntityTag", var5);
            NbtCompound var6 = new NbtCompound();
            NbtList var7 = new NbtList();
            var7.addElement(new NbtString("(+NBT)"));
            var6.put("Lore", var7);
            var4.addToNbt("display", var6);
            return var4;
        }
    }

    public CrashReport populateCrashReport(CrashReport var1) {
        var1.getSystemDetails().add("Launched Version", new Minecraft__86688674(this));
        var1.getSystemDetails().add("LWJGL", new Minecraft__88313426(this));
        var1.getSystemDetails().add("OpenGL", new Minecraft__30387532(this));
        var1.getSystemDetails().add("GL Caps", new Minecraft__84885419(this));
        var1.getSystemDetails().add("Using VBOs", new Minecraft__51136794(this));
        var1.getSystemDetails().add("Is Modded", new Minecraft__40298869(this));
        var1.getSystemDetails().add("Type", new Minecraft__89336762(this));
        var1.getSystemDetails().add("Resource Packs", new Minecraft__06710648(this));
        var1.getSystemDetails().add("Current Language", new Minecraft__59179332(this));
        var1.getSystemDetails().add("Profiler Position", new Minecraft__33963373(this));
        if (this.world != null) {
            this.world.populateCrashReport(var1);
        }

        return var1;
    }

    public static Minecraft getInstance() {
        return INSTANCE;
    }

    public ListenableFuture reloadResourcesAsync() {
        return this.executeTask(new Minecraft__02814693(this));
    }

    @Override
    public void populateSnooper(Snooper var1) {
        var1.putDynamic("fps", currentFps);
        var1.putDynamic("vsync_enabled", this.options.vsync);
        var1.putDynamic("display_frequency", Display.getDisplayMode().getFrequency());
        var1.putDynamic("display_type", this.fullscreen ? "fullscreen" : "windowed");
        var1.putDynamic("run_time", (MinecraftServer.getTimeMillis() - var1.getInitTime()) / 60L * 1000L);
        String var2 = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN ? "little" : "big";
        var1.putDynamic("endianness", var2);
        var1.putDynamic("resource_packs", this.resourcePacks.getApplied().size());
        int var3 = 0;

        for (ResourcePacks__Entry var5 : this.resourcePacks.getApplied()) {
            var1.putDynamic("resource_pack[" + var3++ + "]", var5.getName());
        }

        if (this.server != null && this.server.getSnooper() != null) {
            var1.putDynamic("snooper_partner", this.server.getSnooper().getToken());
        }
    }

    @Override
    public void initSnooper(Snooper var1) {
        var1.putFixed("opengl_version", GL11.glGetString(7938));
        var1.putFixed("opengl_vendor", GL11.glGetString(7936));
        var1.putFixed("client_brand", ClientBrandRetriever.getClientModName());
        var1.putFixed("launched_version", this.gameVersion);
        ContextCapabilities var2 = GLContext.getCapabilities();
        var1.putFixed("gl_caps[ARB_arrays_of_arrays]", var2.GL_ARB_arrays_of_arrays);
        var1.putFixed("gl_caps[ARB_base_instance]", var2.GL_ARB_base_instance);
        var1.putFixed("gl_caps[ARB_blend_func_extended]", var2.GL_ARB_blend_func_extended);
        var1.putFixed("gl_caps[ARB_clear_buffer_object]", var2.GL_ARB_clear_buffer_object);
        var1.putFixed("gl_caps[ARB_color_buffer_float]", var2.GL_ARB_color_buffer_float);
        var1.putFixed("gl_caps[ARB_compatibility]", var2.GL_ARB_compatibility);
        var1.putFixed("gl_caps[ARB_compressed_texture_pixel_storage]", var2.GL_ARB_compressed_texture_pixel_storage);
        var1.putFixed("gl_caps[ARB_compute_shader]", var2.GL_ARB_compute_shader);
        var1.putFixed("gl_caps[ARB_copy_buffer]", var2.GL_ARB_copy_buffer);
        var1.putFixed("gl_caps[ARB_copy_image]", var2.GL_ARB_copy_image);
        var1.putFixed("gl_caps[ARB_depth_buffer_float]", var2.GL_ARB_depth_buffer_float);
        var1.putFixed("gl_caps[ARB_compute_shader]", var2.GL_ARB_compute_shader);
        var1.putFixed("gl_caps[ARB_copy_buffer]", var2.GL_ARB_copy_buffer);
        var1.putFixed("gl_caps[ARB_copy_image]", var2.GL_ARB_copy_image);
        var1.putFixed("gl_caps[ARB_depth_buffer_float]", var2.GL_ARB_depth_buffer_float);
        var1.putFixed("gl_caps[ARB_depth_clamp]", var2.GL_ARB_depth_clamp);
        var1.putFixed("gl_caps[ARB_depth_texture]", var2.GL_ARB_depth_texture);
        var1.putFixed("gl_caps[ARB_draw_buffers]", var2.GL_ARB_draw_buffers);
        var1.putFixed("gl_caps[ARB_draw_buffers_blend]", var2.GL_ARB_draw_buffers_blend);
        var1.putFixed("gl_caps[ARB_draw_elements_base_vertex]", var2.GL_ARB_draw_elements_base_vertex);
        var1.putFixed("gl_caps[ARB_draw_indirect]", var2.GL_ARB_draw_indirect);
        var1.putFixed("gl_caps[ARB_draw_instanced]", var2.GL_ARB_draw_instanced);
        var1.putFixed("gl_caps[ARB_explicit_attrib_location]", var2.GL_ARB_explicit_attrib_location);
        var1.putFixed("gl_caps[ARB_explicit_uniform_location]", var2.GL_ARB_explicit_uniform_location);
        var1.putFixed("gl_caps[ARB_fragment_layer_viewport]", var2.GL_ARB_fragment_layer_viewport);
        var1.putFixed("gl_caps[ARB_fragment_program]", var2.GL_ARB_fragment_program);
        var1.putFixed("gl_caps[ARB_fragment_shader]", var2.GL_ARB_fragment_shader);
        var1.putFixed("gl_caps[ARB_fragment_program_shadow]", var2.GL_ARB_fragment_program_shadow);
        var1.putFixed("gl_caps[ARB_framebuffer_object]", var2.GL_ARB_framebuffer_object);
        var1.putFixed("gl_caps[ARB_framebuffer_sRGB]", var2.GL_ARB_framebuffer_sRGB);
        var1.putFixed("gl_caps[ARB_geometry_shader4]", var2.GL_ARB_geometry_shader4);
        var1.putFixed("gl_caps[ARB_gpu_shader5]", var2.GL_ARB_gpu_shader5);
        var1.putFixed("gl_caps[ARB_half_float_pixel]", var2.GL_ARB_half_float_pixel);
        var1.putFixed("gl_caps[ARB_half_float_vertex]", var2.GL_ARB_half_float_vertex);
        var1.putFixed("gl_caps[ARB_instanced_arrays]", var2.GL_ARB_instanced_arrays);
        var1.putFixed("gl_caps[ARB_map_buffer_alignment]", var2.GL_ARB_map_buffer_alignment);
        var1.putFixed("gl_caps[ARB_map_buffer_range]", var2.GL_ARB_map_buffer_range);
        var1.putFixed("gl_caps[ARB_multisample]", var2.GL_ARB_multisample);
        var1.putFixed("gl_caps[ARB_multitexture]", var2.GL_ARB_multitexture);
        var1.putFixed("gl_caps[ARB_occlusion_query2]", var2.GL_ARB_occlusion_query2);
        var1.putFixed("gl_caps[ARB_pixel_buffer_object]", var2.GL_ARB_pixel_buffer_object);
        var1.putFixed("gl_caps[ARB_seamless_cube_map]", var2.GL_ARB_seamless_cube_map);
        var1.putFixed("gl_caps[ARB_shader_objects]", var2.GL_ARB_shader_objects);
        var1.putFixed("gl_caps[ARB_shader_stencil_export]", var2.GL_ARB_shader_stencil_export);
        var1.putFixed("gl_caps[ARB_shader_texture_lod]", var2.GL_ARB_shader_texture_lod);
        var1.putFixed("gl_caps[ARB_shadow]", var2.GL_ARB_shadow);
        var1.putFixed("gl_caps[ARB_shadow_ambient]", var2.GL_ARB_shadow_ambient);
        var1.putFixed("gl_caps[ARB_stencil_texturing]", var2.GL_ARB_stencil_texturing);
        var1.putFixed("gl_caps[ARB_sync]", var2.GL_ARB_sync);
        var1.putFixed("gl_caps[ARB_tessellation_shader]", var2.GL_ARB_tessellation_shader);
        var1.putFixed("gl_caps[ARB_texture_border_clamp]", var2.GL_ARB_texture_border_clamp);
        var1.putFixed("gl_caps[ARB_texture_buffer_object]", var2.GL_ARB_texture_buffer_object);
        var1.putFixed("gl_caps[ARB_texture_cube_map]", var2.GL_ARB_texture_cube_map);
        var1.putFixed("gl_caps[ARB_texture_cube_map_array]", var2.GL_ARB_texture_cube_map_array);
        var1.putFixed("gl_caps[ARB_texture_non_power_of_two]", var2.GL_ARB_texture_non_power_of_two);
        var1.putFixed("gl_caps[ARB_uniform_buffer_object]", var2.GL_ARB_uniform_buffer_object);
        var1.putFixed("gl_caps[ARB_vertex_blend]", var2.GL_ARB_vertex_blend);
        var1.putFixed("gl_caps[ARB_vertex_buffer_object]", var2.GL_ARB_vertex_buffer_object);
        var1.putFixed("gl_caps[ARB_vertex_program]", var2.GL_ARB_vertex_program);
        var1.putFixed("gl_caps[ARB_vertex_shader]", var2.GL_ARB_vertex_shader);
        var1.putFixed("gl_caps[EXT_bindable_uniform]", var2.GL_EXT_bindable_uniform);
        var1.putFixed("gl_caps[EXT_blend_equation_separate]", var2.GL_EXT_blend_equation_separate);
        var1.putFixed("gl_caps[EXT_blend_func_separate]", var2.GL_EXT_blend_func_separate);
        var1.putFixed("gl_caps[EXT_blend_minmax]", var2.GL_EXT_blend_minmax);
        var1.putFixed("gl_caps[EXT_blend_subtract]", var2.GL_EXT_blend_subtract);
        var1.putFixed("gl_caps[EXT_draw_instanced]", var2.GL_EXT_draw_instanced);
        var1.putFixed("gl_caps[EXT_framebuffer_multisample]", var2.GL_EXT_framebuffer_multisample);
        var1.putFixed("gl_caps[EXT_framebuffer_object]", var2.GL_EXT_framebuffer_object);
        var1.putFixed("gl_caps[EXT_framebuffer_sRGB]", var2.GL_EXT_framebuffer_sRGB);
        var1.putFixed("gl_caps[EXT_geometry_shader4]", var2.GL_EXT_geometry_shader4);
        var1.putFixed("gl_caps[EXT_gpu_program_parameters]", var2.GL_EXT_gpu_program_parameters);
        var1.putFixed("gl_caps[EXT_gpu_shader4]", var2.GL_EXT_gpu_shader4);
        var1.putFixed("gl_caps[EXT_multi_draw_arrays]", var2.GL_EXT_multi_draw_arrays);
        var1.putFixed("gl_caps[EXT_packed_depth_stencil]", var2.GL_EXT_packed_depth_stencil);
        var1.putFixed("gl_caps[EXT_paletted_texture]", var2.GL_EXT_paletted_texture);
        var1.putFixed("gl_caps[EXT_rescale_normal]", var2.GL_EXT_rescale_normal);
        var1.putFixed("gl_caps[EXT_separate_shader_objects]", var2.GL_EXT_separate_shader_objects);
        var1.putFixed("gl_caps[EXT_shader_image_load_store]", var2.GL_EXT_shader_image_load_store);
        var1.putFixed("gl_caps[EXT_shadow_funcs]", var2.GL_EXT_shadow_funcs);
        var1.putFixed("gl_caps[EXT_shared_texture_palette]", var2.GL_EXT_shared_texture_palette);
        var1.putFixed("gl_caps[EXT_stencil_clear_tag]", var2.GL_EXT_stencil_clear_tag);
        var1.putFixed("gl_caps[EXT_stencil_two_side]", var2.GL_EXT_stencil_two_side);
        var1.putFixed("gl_caps[EXT_stencil_wrap]", var2.GL_EXT_stencil_wrap);
        var1.putFixed("gl_caps[EXT_texture_3d]", var2.GL_EXT_texture_3d);
        var1.putFixed("gl_caps[EXT_texture_array]", var2.GL_EXT_texture_array);
        var1.putFixed("gl_caps[EXT_texture_buffer_object]", var2.GL_EXT_texture_buffer_object);
        var1.putFixed("gl_caps[EXT_texture_integer]", var2.GL_EXT_texture_integer);
        var1.putFixed("gl_caps[EXT_texture_lod_bias]", var2.GL_EXT_texture_lod_bias);
        var1.putFixed("gl_caps[EXT_texture_sRGB]", var2.GL_EXT_texture_sRGB);
        var1.putFixed("gl_caps[EXT_vertex_shader]", var2.GL_EXT_vertex_shader);
        var1.putFixed("gl_caps[EXT_vertex_weighting]", var2.GL_EXT_vertex_weighting);
        var1.putFixed("gl_caps[gl_max_vertex_uniforms]", GL11.glGetInteger(35658));
        GL11.glGetError();
        var1.putFixed("gl_caps[gl_max_fragment_uniforms]", GL11.glGetInteger(35657));
        GL11.glGetError();
        var1.putFixed("gl_caps[gl_max_vertex_attribs]", GL11.glGetInteger(34921));
        GL11.glGetError();
        var1.putFixed("gl_caps[gl_max_vertex_texture_image_units]", GL11.glGetInteger(35660));
        GL11.glGetError();
        var1.putFixed("gl_caps[gl_max_texture_image_units]", GL11.glGetInteger(34930));
        GL11.glGetError();
        var1.putFixed("gl_caps[gl_max_texture_image_units]", GL11.glGetInteger(35071));
        GL11.glGetError();
        var1.putFixed("gl_max_texture_size", getMaxTextureSize());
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
        return this.options.snooperEnabled;
    }

    public void setCurrentServerEntry(ServerListEntry var1) {
        this.currentServerEntry = var1;
    }

    public ServerListEntry getCurrentServerEntry() {
        return this.currentServerEntry;
    }

    public boolean isIntegratedServerRunning() {
        return this.isIntegratedServerRunning;
    }

    public boolean isSingleplayer() {
        return this.isIntegratedServerRunning && this.server != null;
    }

    public IntegratedServer getServer() {
        return this.server;
    }

    public static void stopServer() {
        if (INSTANCE != null) {
            IntegratedServer var0 = INSTANCE.getServer();
            if (var0 != null) {
                var0.shutdown();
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

    public PropertyMap getUserProperties() {
        return this.userProperties;
    }

    public PropertyMap getProfileProperties() {
        if (this.profileProperties.isEmpty()) {
            GameProfile var1 = this.getSessionService().fillProfileProperties(this.session.getProfile(), false);
            this.profileProperties.putAll(var1.getProperties());
        }

        return this.profileProperties;
    }

    public Proxy getNetworkProxy() {
        return this.proxy;
    }

    public TextureManager getTextureManager() {
        return this.textureManager;
    }

    public ResourceManager getResourceManager() {
        return this.resourceManager;
    }

    public ResourcePacks getResourcePacks() {
        return this.resourcePacks;
    }

    public LanguageManager getLanguageManager() {
        return this.languageManager;
    }

    public TextureAtlas getBlocksAtlas() {
        return this.blocksAtlas;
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

    public MusicManager__Music getMusicEnvironment() {
        if (this.screen instanceof CreditsScreen) {
            return MusicManager__Music.CREDITS;
        }

        if (this.player != null) {
            if (this.player.world.dimension instanceof NetherDimension) {
                return MusicManager__Music.NETHER;
            } else if (this.player.world.dimension instanceof TheEndDimension) {
                return BossBar.name != null && BossBar.timer > 0 ? MusicManager__Music.END_BOSS : MusicManager__Music.END;
            } else {
                return this.player.abilities.creativeMode && this.player.abilities.canFly ? MusicManager__Music.CREATIVE : MusicManager__Music.GAME;
            }
        } else {
            return MusicManager__Music.MENU;
        }
    }

    public TwitchStream getTwitchStream() {
        return this.twitchStream;
    }

    public void handleGuiKeyBindings() {
        int var1 = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() : Keyboard.getEventKey();
        if (var1 != 0 && !Keyboard.isRepeatEvent()) {
            if (!(this.screen instanceof ControlsOptionsScreen) || ((ControlsOptionsScreen)this.screen).time <= getTime() - 20L) {
                if (Keyboard.getEventKeyState()) {
                    if (var1 == this.options.streamStartStopKey.getKeyCode()) {
                        if (this.getTwitchStream().isBroadcasting()) {
                            this.getTwitchStream().stop();
                        } else if (this.getTwitchStream().isReadyToBroadcast()) {
                            this.openScreen(new ConfirmScreen(new Minecraft__26826859(this), I18n.translate("stream.confirm_start"), "", 0));
                        } else if (!this.getTwitchStream().m_47846141() || !this.getTwitchStream().canBroadcast()) {
                            StreamUnavailableScreen.m_90754652(this.screen);
                        } else if (this.world != null) {
                            this.gui.getChat().addMessage(new LiteralText("Not ready to start streaming yet!"));
                        }
                    } else if (var1 == this.options.streamPauseKey.getKeyCode()) {
                        if (this.getTwitchStream().isBroadcasting()) {
                            if (this.getTwitchStream().isPaused()) {
                                this.getTwitchStream().resume();
                            } else {
                                this.getTwitchStream().pause();
                            }
                        }
                    } else if (var1 == this.options.streamCommercialKey.getKeyCode()) {
                        if (this.getTwitchStream().isBroadcasting()) {
                            this.getTwitchStream().runCommercial();
                        }
                    } else if (var1 == this.options.streamToggleMicKey.getKeyCode()) {
                        this.twitchStream.m_81426620(true);
                    } else if (var1 == this.options.fullscreenKey.getKeyCode()) {
                        this.toggleFullscreen();
                    } else if (var1 == this.options.screenshotKey.getKeyCode()) {
                        this.gui.getChat().addMessage(Screenshot.take(this.gameDir, this.width, this.height, this.renderTarget));
                    }
                } else if (var1 == this.options.streamToggleMicKey.getKeyCode()) {
                    this.twitchStream.m_81426620(false);
                }
            }
        }
    }

    public MinecraftSessionService getSessionService() {
        return this.sessionService;
    }

    public SkinManager getSkinManager() {
        return this.skinManager;
    }

    public Entity getCamera() {
        return this.camera;
    }

    public void setCamera(Entity var1) {
        this.camera = var1;
        this.gameRenderer.updateShader(var1);
    }

    public ListenableFuture executeTask(Callable var1) {
        Validate.notNull(var1);
        if (!this.isOnSameThread()) {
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
    public ListenableFuture executeTask(Runnable var1) {
        Validate.notNull(var1);
        return this.executeTask(Executors.callable(var1));
    }

    @Override
    public boolean isOnSameThread() {
        return Thread.currentThread() == this.thread;
    }

    public BlockRenderDispatcher getBlockRenderDispatcher() {
        return this.blockRenderer;
    }

    public EntityRenderDispatcher getEntityRenderDispatcher() {
        return this.entityRenderDispatcher;
    }

    public ItemRenderer getItemRenderer() {
        return this.itemRenderer;
    }

    public ItemInHandRenderer getItemInHandRenderer() {
        return this.itemInHandRenderer;
    }

    public static int getCurrentFps() {
        return currentFps;
    }

    public FrameTimeLogger getFrameTimeLogger() {
        return this.frameTimeLogger;
    }

    public static Map getHttpRequestProperties() {
        HashMap var0 = Maps.newHashMap();
        var0.put("X-Minecraft-Username", getInstance().getSession().getUsername());
        var0.put("X-Minecraft-UUID", getInstance().getSession().getUuid());
        var0.put("X-Minecraft-Version", "1.8.2-pre2");
        return var0;
    }
}

