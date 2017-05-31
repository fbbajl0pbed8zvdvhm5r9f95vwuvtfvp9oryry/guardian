package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import com.google.common.hash.Hashing;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.common.util.concurrent.ListenableFutureTask;
import com.mojang.authlib.AuthenticationService;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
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
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Bootstrap;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.crafting.ClientRecipeBook;
import net.minecraft.client.entity.living.player.KeyboardInput;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.gui.chat.ChatGui;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.AdvancementsScreen;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.CreditsScreen;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.OutOfMemoryScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SleepingChatScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.inventory.menu.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.inventory.menu.SurvivalInventoryScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.options.ChatOptionsScreen;
import net.minecraft.client.gui.screen.options.ControlsOptionsScreen;
import net.minecraft.client.gui.toast.ToastGui;
import net.minecraft.client.main.RunArgs;
import net.minecraft.client.network.handler.ClientLoginNetworkHandler;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.ItemInHandRenderer;
import net.minecraft.client.render.ProgressRenderError;
import net.minecraft.client.render.ProgressRenderer;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.Window;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.world.RenderChunk;
import net.minecraft.client.render.world.WorldRenderer;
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
import net.minecraft.client.resource.pack.ResourcePack;
import net.minecraft.client.resource.pack.ResourcePacks;
import net.minecraft.client.resource.skin.SkinManager;
import net.minecraft.client.search.ReloadableIdSearchTree;
import net.minecraft.client.search.SearchRegistry;
import net.minecraft.client.search.SearchTree;
import net.minecraft.client.sound.MusicManager;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.color.BlockColors;
import net.minecraft.client.world.color.FoliageColorReloader;
import net.minecraft.client.world.color.GrassColorReloader;
import net.minecraft.client.world.color.ItemColors;
import net.minecraft.crafting.RecipeBook;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.LeadKnotEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.TooltipFlag;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.network.Connection;
import net.minecraft.network.NetworkProtocol;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.login.HelloC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerHandActionC2SPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.GameProfileCache;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.snooper.Snooper;
import net.minecraft.snooper.SnooperPopulator;
import net.minecraft.stat.PlayerStats;
import net.minecraft.text.Formatting;
import net.minecraft.text.KeyBindingText;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Style;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.BlockableEventLoop;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.Difficulty;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.dimension.NetherDimension;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.storage.AnvilWorldStorageSource;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.commons.io.Charsets;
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
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.OpenGLException;
import org.lwjgl.opengl.PixelFormat;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class Minecraft implements BlockableEventLoop, SnooperPopulator {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Identifier MOJANG_LOGO_LOCATION = new Identifier("textures/gui/title/mojang.png");
    public static final boolean IS_MAC = Utils.getOS() == Utils.OS.MACOS;
    public static byte[] MEMORY_RESERVED_FOR_CRASH = new byte[10485760];
    private static final List<DisplayMode> DISPLAY_MODES = Lists.newArrayList(new DisplayMode(2560, 1600), new DisplayMode(2880, 1800));
    private final File resourcePacksDir;
    private final PropertyMap userProperties;
    private final PropertyMap profileProperties;
    private ServerListEntry currentServerEntry;
    private TextureManager textureManager;
    private static Minecraft INSTANCE;
    private final DataFixerUpper dfu;
    public ClientPlayerInteractionManager interactionManager;
    private boolean fullscreen;
    private final boolean logGlErrors = true;
    private boolean crashed;
    private CrashReport crashReport;
    public int width;
    public int height;
    private boolean connectedToRealms;
    private final TickTimer timer = new TickTimer(20.0F);
    private final Snooper snooper = new Snooper("client", this, MinecraftServer.getTimeMillis());
    public ClientWorld world;
    public WorldRenderer worldRenderer;
    private EntityRenderDispatcher entityRenderDispatcher;
    private ItemRenderer itemRenderer;
    private ItemInHandRenderer itemInHandRenderer;
    public LocalClientPlayerEntity player;
    @Nullable
    private Entity camera;
    public Entity targetEntity;
    public ParticleManager particleManager;
    private SearchRegistry searchRegistry = new SearchRegistry();
    private final Session session;
    private boolean paused;
    private float pauseTickDelta;
    public TextRenderer textRenderer;
    public TextRenderer enchantingPhraseRenderer;
    @Nullable
    public Screen screen;
    public ProgressRenderer progressRenderer;
    public GameRenderer gameRenderer;
    public DebugRenderer debugRenderer;
    private int attackCooldown;
    private final int initWidth;
    private final int initHeight;
    @Nullable
    private IntegratedServer server;
    public GameGui gui;
    public boolean skipGameRender;
    public HitResult crosshairTarget;
    public GameOptions options;
    public HotbarManager hotbarManager;
    public Mouse mouse;
    public final File gameDir;
    private final File assetsDir;
    private final String gameVersion;
    private final String versionType;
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
    @Nullable
    private Connection connection;
    private boolean isIntegratedServerRunning;
    public final Profiler profiler = new Profiler();
    private long f3CTime = -1L;
    private ReloadableResourceManager resourceManager;
    private final ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry = new ResourceMetadataSerializerRegistry();
    private final List<ResourcePack> defaultResourcePacks = Lists.newArrayList();
    private final BuiltInResourcePack defaultResourcePack;
    private ResourcePacks resourcePacks;
    private LanguageManager languageManager;
    private BlockColors blockColors;
    private ItemColors itemColors;
    private RenderTarget renderTarget;
    private TextureAtlas blocksAtlas;
    private SoundManager soundManager;
    private MusicManager musicManager;
    private Identifier logoLocation;
    private final MinecraftSessionService sessionService;
    private SkinManager skinManager;
    private final Queue<FutureTask<?>> tasks = Queues.newArrayDeque();
    private final Thread thread = Thread.currentThread();
    private ModelManager modelManager;
    private BlockRenderDispatcher blockRenderer;
    private final ToastGui toasts;
    volatile boolean running = true;
    public String fpsDebugInfo = "";
    public boolean smartCull = true;
    private long timeAtLastSecond = getTime();
    private int fpsCounter;
    private boolean pendingDebugCrash;
    private final Tutorial tutorial;
    long timeAfterLastTick = -1L;
    private String openProfilerSection = "root";

    public Minecraft(RunArgs runArgs) {
        INSTANCE = this;
        this.gameDir = runArgs.location.gameDir;
        this.assetsDir = runArgs.location.assetsDir;
        this.resourcePacksDir = runArgs.location.resourcePacksDir;
        this.gameVersion = runArgs.game.version;
        this.versionType = runArgs.game.versionType;
        this.userProperties = runArgs.user.userProperties;
        this.profileProperties = runArgs.user.profileProperties;
        this.defaultResourcePack = new BuiltInResourcePack(runArgs.location.getAssetIndex());
        this.proxy = runArgs.user.proxy == null ? Proxy.NO_PROXY : runArgs.user.proxy;
        this.sessionService = new YggdrasilAuthenticationService(this.proxy, UUID.randomUUID().toString()).createMinecraftSessionService();
        this.session = runArgs.user.session;
        LOGGER.info("Setting user: {}", this.session.getUsername());
        LOGGER.debug("(Session ID is {})", this.session.getSessionId());
        this.demo = runArgs.game.demo;
        this.width = runArgs.display.width > 0 ? runArgs.display.width : 1;
        this.height = runArgs.display.height > 0 ? runArgs.display.height : 1;
        this.initWidth = runArgs.display.width;
        this.initHeight = runArgs.display.height;
        this.fullscreen = runArgs.display.fullscreen;
        this.is64Bit = checkIs64Bit();
        this.server = null;
        if (runArgs.server.ip != null) {
            this.startupServerAddress = runArgs.server.ip;
            this.startupServerPort = runArgs.server.port;
        }

        ImageIO.setUseCache(false);
        Locale.setDefault(Locale.ROOT);
        Bootstrap.init();
        KeyBindingText.KEY_RESOLVER = KeyBinding::createNameSupplier;
        this.dfu = DataFixes.createDataFixerUpper();
        this.toasts = new ToastGui(this);
        this.tutorial = new Tutorial(this);
    }

    public void run() {
        this.running = true;

        try {
            this.init();
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Initializing game");
            crashReport.addCategory("Initialization");
            this.gameCrashed(this.populateCrashReport(crashReport));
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
                    } catch (OutOfMemoryError outOfMemoryError) {
                        this.cleanHeap();
                        this.openScreen(new OutOfMemoryScreen());
                        System.gc();
                    }
                }

                return;
            } catch (ProgressRenderError var12) {
            } catch (CrashException crashException) {
                this.populateCrashReport(crashException.getReport());
                this.cleanHeap();
                LOGGER.fatal("Reported exception thrown!", crashException);
                this.gameCrashed(crashException.getReport());
            } catch (Throwable throwable2) {
                CrashReport crashReport2 = this.populateCrashReport(new CrashReport("Unexpected error", throwable2));
                this.cleanHeap();
                LOGGER.fatal("Unreported exception thrown!", throwable2);
                this.gameCrashed(crashReport2);
            }
        } finally {
            this.shutdown();
        }
    }

    private void init() throws LWJGLException {
        this.options = new GameOptions(this, this.gameDir);
        this.hotbarManager = new HotbarManager(this, this.gameDir);
        this.defaultResourcePacks.add(this.defaultResourcePack);
        this.initTimerHackThread();
        if (this.options.overrideHeight > 0 && this.options.overrideWidth > 0) {
            this.width = this.options.overrideWidth;
            this.height = this.options.overrideHeight;
        }

        LOGGER.info("LWJGL Version: {}", Sys.getVersion());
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
        this.skinManager = new SkinManager(this.textureManager, new File(this.assetsDir, "skins"), this.sessionService);
        this.worldStorageSource = new AnvilWorldStorageSource(new File(this.gameDir, "saves"), this.dfu);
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
        this.mouse = new Mouse();
        this.logGlError("Pre startup");
        GlStateManager.enableTexture();
        GlStateManager.shadeModel(7425);
        GlStateManager.clearDepth(1.0);
        GlStateManager.enableDepthTest();
        GlStateManager.depthFunc(515);
        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.cullFace(GlStateManager.CullFace.BACK);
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
        this.blockColors = BlockColors.create();
        this.itemColors = ItemColors.create(this.blockColors);
        this.itemRenderer = new ItemRenderer(this.textureManager, this.modelManager, this.itemColors);
        this.entityRenderDispatcher = new EntityRenderDispatcher(this.textureManager, this.itemRenderer);
        this.itemInHandRenderer = new ItemInHandRenderer(this);
        this.resourceManager.addListener(this.itemRenderer);
        this.gameRenderer = new GameRenderer(this, this.resourceManager);
        this.resourceManager.addListener(this.gameRenderer);
        this.blockRenderer = new BlockRenderDispatcher(this.modelManager.getModelShaper(), this.blockColors);
        this.resourceManager.addListener(this.blockRenderer);
        this.worldRenderer = new WorldRenderer(this);
        this.resourceManager.addListener(this.worldRenderer);
        this.initSearchRegistry();
        this.resourceManager.addListener(this.searchRegistry);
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
        this.debugRenderer = new DebugRenderer(this);
        if (this.options.fullscreen && !this.fullscreen) {
            this.toggleFullscreen();
        }

        try {
            Display.setVSyncEnabled(this.options.vsync);
        } catch (OpenGLException openGLException) {
            this.options.vsync = false;
            this.options.save();
        }

        this.worldRenderer.loadEntityOutline();
    }

    private void initSearchRegistry() {
        ReloadableIdSearchTree<ItemStack> reloadableIdSearchTree = new ReloadableIdSearchTree<>(
            itemStack -> itemStack.getTooltip(null, TooltipFlag.Default.NORMAL)
                .stream()
                .map(Formatting::strip)
                .map(String::trim)
                .filter(string -> !string.isEmpty())
                .collect(Collectors.toList()),
            itemStack -> Collections.singleton(Item.REGISTRY.getKey(itemStack.getItem()))
        );
        DefaultedList<ItemStack> defaultedList = DefaultedList.ofNull();

        for (Item item : Item.REGISTRY) {
            item.addToCreativeMenu(CreativeModeTab.SEARCH, defaultedList);
        }

        defaultedList.forEach(reloadableIdSearchTree::add);
        ReloadableIdSearchTree<RecipeCollection> reloadableIdSearchTree2 = new ReloadableIdSearchTree<>(
            recipeCollection -> recipeCollection.getRecipes()
                .stream()
                .flatMap(recipe -> recipe.getResult().getTooltip(null, TooltipFlag.Default.NORMAL).stream())
                .map(Formatting::strip)
                .map(String::trim)
                .filter(string -> !string.isEmpty())
                .collect(Collectors.toList()),
            recipeCollection -> recipeCollection.getRecipes()
                .stream()
                .map(recipe -> Item.REGISTRY.getKey(recipe.getResult().getItem()))
                .collect(Collectors.toList())
        );
        ClientRecipeBook.COLLECTIONS.forEach(reloadableIdSearchTree2::add);
        this.searchRegistry.register(SearchRegistry.CREATIVE_NAMES, reloadableIdSearchTree);
        this.searchRegistry.register(SearchRegistry.RECIPE_COLLECTIONS, reloadableIdSearchTree2);
    }

    private void initResourceMetadataSerializers() {
        this.resourceMetadataSerializerRegistry.register(new TextureMetadataSerializer(), TextureMetadata.class);
        this.resourceMetadataSerializerRegistry.register(new FontMetadataSerializer(), FontMetadata.class);
        this.resourceMetadataSerializerRegistry.register(new AnimationMetadataSerializer(), AnimationMetadata.class);
        this.resourceMetadataSerializerRegistry.register(new PackMetadataSerializer(), ResourcePackMetadata.class);
        this.resourceMetadataSerializerRegistry.register(new LanguageMetadataSerializer(), LanguageMetadata.class);
    }

    private void initDisplay() throws LWJGLException {
        Display.setResizable(true);
        Display.setTitle("Minecraft 1.12-pre7");

        try {
            Display.create(new PixelFormat().withDepthBits(24));
        } catch (LWJGLException lWJGLException) {
            LOGGER.error("Couldn't set pixel format", lWJGLException);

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

    private void initDisplayMode() throws LWJGLException {
        if (this.fullscreen) {
            Display.setFullscreen(true);
            DisplayMode displayMode = Display.getDisplayMode();
            this.width = Math.max(1, displayMode.getWidth());
            this.height = Math.max(1, displayMode.getHeight());
        } else {
            Display.setDisplayMode(new DisplayMode(this.width, this.height));
        }
    }

    private void initIcon() {
        Utils.OS oS = Utils.getOS();
        if (oS != Utils.OS.MACOS) {
            InputStream inputStream = null;
            InputStream inputStream2 = null;

            try {
                inputStream = this.defaultResourcePack.getAsset(new Identifier("icons/icon_16x16.png"));
                inputStream2 = this.defaultResourcePack.getAsset(new Identifier("icons/icon_32x32.png"));
                if (inputStream != null && inputStream2 != null) {
                    Display.setIcon(new ByteBuffer[]{this.readImageBuffer(inputStream), this.readImageBuffer(inputStream2)});
                }
            } catch (IOException iOException) {
                LOGGER.error("Couldn't set icon", iOException);
            } finally {
                IOUtils.closeQuietly(inputStream);
                IOUtils.closeQuietly(inputStream2);
            }
        }
    }

    private static boolean checkIs64Bit() {
        String[] strings = new String[]{"sun.arch.data.model", "com.ibm.vm.bitmode", "os.arch"};

        for (String string : strings) {
            String string2 = System.getProperty(string);
            if (string2 != null && string2.contains("64")) {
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

    public String getVersionType() {
        return this.versionType;
    }

    private void initTimerHackThread() {
        Thread thread = new Thread("Timer hack thread") {
            @Override
            public void run() {
                while (Minecraft.this.running) {
                    try {
                        Thread.sleep(2147483647L);
                    } catch (InterruptedException var2) {
                    }
                }
            }
        };
        thread.setDaemon(true);
        thread.start();
    }

    public void integratedServerCrashed(CrashReport crashReport) {
        this.crashed = true;
        this.crashReport = crashReport;
    }

    public void gameCrashed(CrashReport crashReport) {
        File file = new File(getInstance().gameDir, "crash-reports");
        File file2 = new File(file, "crash-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + "-client.txt");
        Bootstrap.sysout(crashReport.build());
        if (crashReport.getFile() != null) {
            Bootstrap.sysout("#@!@# Game crashed! Crash report saved to: #@!@# " + crashReport.getFile());
            System.exit(-1);
        } else if (crashReport.writeToFile(file2)) {
            Bootstrap.sysout("#@!@# Game crashed! Crash report saved to: #@!@# " + file2.getAbsolutePath());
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
        List<ResourcePack> list = Lists.newArrayList(this.defaultResourcePacks);
        if (this.server != null) {
            this.server.reloadResources();
        }

        for (ResourcePacks.Entry entry : this.resourcePacks.getApplied()) {
            list.add(entry.get());
        }

        if (this.resourcePacks.getServerPack() != null) {
            list.add(this.resourcePacks.getServerPack());
        }

        try {
            this.resourceManager.reload(list);
        } catch (RuntimeException runtimeException) {
            LOGGER.info("Caught error stitching, removing all assigned resourcepacks", runtimeException);
            list.clear();
            list.addAll(this.defaultResourcePacks);
            this.resourcePacks.apply(Collections.emptyList());
            this.resourceManager.reload(list);
            this.options.resourcePacks.clear();
            this.options.incompatibleResourcePacks.clear();
            this.options.save();
        }

        this.languageManager.reload(list);
        if (this.worldRenderer != null) {
            this.worldRenderer.reload();
        }
    }

    private ByteBuffer readImageBuffer(InputStream inputStream) throws IOException {
        BufferedImage bufferedImage = ImageIO.read(inputStream);
        int[] is = bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), null, 0, bufferedImage.getWidth());
        ByteBuffer byteBuffer = ByteBuffer.allocate(4 * is.length);

        for (int i : is) {
            byteBuffer.putInt(i << 8 | i >> 24 & 0xFF);
        }

        ((Buffer)byteBuffer).flip();
        return byteBuffer;
    }

    private void updateDisplayMode() throws LWJGLException {
        Set<DisplayMode> set = Sets.newHashSet();
        Collections.addAll(set, Display.getAvailableDisplayModes());
        DisplayMode displayMode = Display.getDesktopDisplayMode();
        if (!set.contains(displayMode) && Utils.getOS() == Utils.OS.MACOS) {
            for (DisplayMode displayMode2 : DISPLAY_MODES) {
                boolean bl = true;

                for (DisplayMode displayMode3 : set) {
                    if (displayMode3.getBitsPerPixel() == 32
                        && displayMode3.getWidth() == displayMode2.getWidth()
                        && displayMode3.getHeight() == displayMode2.getHeight()) {
                        bl = false;
                        break;
                    }
                }

                if (!bl) {
                    for (DisplayMode displayMode4 : set) {
                        if (displayMode4.getBitsPerPixel() == 32
                            && displayMode4.getWidth() == displayMode2.getWidth() / 2
                            && displayMode4.getHeight() == displayMode2.getHeight() / 2) {
                            displayMode = displayMode4;
                            break;
                        }
                    }
                }
            }
        }

        Display.setDisplayMode(displayMode);
        this.width = displayMode.getWidth();
        this.height = displayMode.getHeight();
    }

    private void renderLoadingScreen(TextureManager textureManager) {
        Window window = new Window(this);
        int i = window.getScale();
        RenderTarget renderTarget = new RenderTarget(window.getWidth() * i, window.getHeight() * i, true);
        renderTarget.bindWrite(false);
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        GlStateManager.ortho(0.0, window.getWidth(), window.getHeight(), 0.0, 1000.0, 3000.0);
        GlStateManager.matrixMode(5888);
        GlStateManager.loadIdentity();
        GlStateManager.translatef(0.0F, 0.0F, -2000.0F);
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        GlStateManager.disableDepthTest();
        GlStateManager.enableTexture();
        InputStream inputStream = null;

        try {
            inputStream = this.defaultResourcePack.getResource(MOJANG_LOGO_LOCATION);
            this.logoLocation = textureManager.register("logo", new DynamicTexture(ImageIO.read(inputStream)));
            textureManager.bind(this.logoLocation);
        } catch (IOException iOException) {
            LOGGER.error("Unable to load logo: {}", MOJANG_LOGO_LOCATION, iOException);
        } finally {
            IOUtils.closeQuietly(inputStream);
        }

        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(0.0, this.height, 0.0).texture(0.0, 0.0).color(255, 255, 255, 255).nextVertex();
        bufferBuilder.vertex(this.width, this.height, 0.0).texture(0.0, 0.0).color(255, 255, 255, 255).nextVertex();
        bufferBuilder.vertex(this.width, 0.0, 0.0).texture(0.0, 0.0).color(255, 255, 255, 255).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, 0.0).texture(0.0, 0.0).color(255, 255, 255, 255).nextVertex();
        tesselator.end();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        int j = 256;
        int k = 256;
        this.draw((window.getWidth() - 256) / 2, (window.getHeight() - 256) / 2, 0, 0, 256, 256, 255, 255, 255, 255);
        GlStateManager.disableLighting();
        GlStateManager.disableFog();
        renderTarget.unbindWrite();
        renderTarget.draw(window.getWidth() * i, window.getHeight() * i);
        GlStateManager.enableAlphaTest();
        GlStateManager.alphaFunc(516, 0.1F);
        this.updateDisplay();
    }

    public void draw(int i, int j, int k, int l, int m, int n, int o, int p, int q, int r) {
        BufferBuilder bufferBuilder = Tesselator.getInstance().getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        float f = 0.00390625F;
        float g = 0.00390625F;
        bufferBuilder.vertex(i, j + n, 0.0).texture(k * 0.00390625F, (l + n) * 0.00390625F).color(o, p, q, r).nextVertex();
        bufferBuilder.vertex(i + m, j + n, 0.0).texture((k + m) * 0.00390625F, (l + n) * 0.00390625F).color(o, p, q, r).nextVertex();
        bufferBuilder.vertex(i + m, j, 0.0).texture((k + m) * 0.00390625F, l * 0.00390625F).color(o, p, q, r).nextVertex();
        bufferBuilder.vertex(i, j, 0.0).texture(k * 0.00390625F, l * 0.00390625F).color(o, p, q, r).nextVertex();
        Tesselator.getInstance().end();
    }

    public WorldStorageSource getWorldStorageSource() {
        return this.worldStorageSource;
    }

    public void openScreen(@Nullable Screen screen) {
        if (this.screen != null) {
            this.screen.removed();
        }

        if (screen == null && this.world == null) {
            screen = new TitleScreen();
        } else if (screen == null && this.player.getHealth() <= 0.0F) {
            screen = new DeathScreen(null);
        }

        if (screen instanceof TitleScreen || screen instanceof MultiplayerScreen) {
            this.options.debugEnabled = false;
            this.gui.getChat().clear(true);
        }

        this.screen = screen;
        if (screen != null) {
            this.unlockMouse();
            KeyBinding.releaseAll();

            while (org.lwjgl.input.Mouse.next()) {
            }

            while (Keyboard.next()) {
            }

            Window window = new Window(this);
            int i = window.getWidth();
            int j = window.getHeight();
            screen.init(this, i, j);
            this.skipGameRender = false;
        } else {
            this.soundManager.resume();
            this.lockMouse();
        }
    }

    private void logGlError(String string) {
        int i = GlStateManager.getError();
        if (i != 0) {
            String string2 = GLU.gluErrorString(i);
            LOGGER.error("########## GL ERROR ##########");
            LOGGER.error("@ {}", string);
            LOGGER.error("{}: {}", i, string2);
        }
    }

    public void shutdown() {
        try {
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
        long l = System.nanoTime();
        this.profiler.push("root");
        if (Display.isCreated() && Display.isCloseRequested()) {
            this.stop();
        }

        this.timer.advance();
        this.profiler.push("scheduledExecutables");
        synchronized (this.tasks) {
            while (!this.tasks.isEmpty()) {
                Utils.run(this.tasks.poll(), LOGGER);
            }
        }

        this.profiler.pop();
        long m = System.nanoTime();
        this.profiler.push("tick");

        for (int i = 0; i < Math.min(10, this.timer.ticksThisFrame); i++) {
            this.tick();
        }

        this.profiler.swap("preRenderErrors");
        long n = System.nanoTime() - m;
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
        this.profiler.pop();
        if (!this.skipGameRender) {
            this.profiler.swap("gameRenderer");
            this.gameRenderer.render(this.paused ? this.pauseTickDelta : this.timer.partialTick, l);
            this.profiler.swap("toasts");
            this.toasts.render(new Window(this));
            this.profiler.pop();
        }

        this.profiler.pop();
        if (this.options.debugEnabled && this.options.debugProfilerEnabled && !this.options.hideGui) {
            if (!this.profiler.profiling) {
                this.profiler.reset();
            }

            this.profiler.profiling = true;
            this.renderProfilerChart(n);
        } else {
            this.profiler.profiling = false;
            this.timeAfterLastTick = System.nanoTime();
        }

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
        this.logGlError("Post render");
        this.fpsCounter++;
        boolean bl = this.isSingleplayer() && this.screen != null && this.screen.shouldPauseGame() && !this.server.isPublished();
        if (this.paused != bl) {
            if (this.paused) {
                this.pauseTickDelta = this.timer.partialTick;
            } else {
                this.timer.partialTick = this.pauseTickDelta;
            }

            this.paused = bl;
        }

        long o = System.nanoTime();
        this.frameTimeLogger.log(o - this.lastNanoTime);
        this.lastNanoTime = o;

        while (getTime() >= this.timeAtLastSecond + 1000L) {
            currentFps = this.fpsCounter;
            this.fpsDebugInfo = String.format(
                "%d fps (%d chunk update%s) T: %s%s%s%s%s",
                currentFps,
                RenderChunk.updateCounter,
                RenderChunk.updateCounter == 1 ? "" : "s",
                this.options.fpsLimit == GameOptions.Option.FRAMERATE_LIMIT.getMax() ? "inf" : this.options.fpsLimit,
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
            int i = this.width;
            int j = this.height;
            this.width = Display.getWidth();
            this.height = Display.getHeight();
            if (this.width != i || this.height != j) {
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
        return this.getMaxFramerate() < GameOptions.Option.FRAMERATE_LIMIT.getMax();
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

    private void selectProfilerChartSection(int i) {
        List<Profiler.Result> list = this.profiler.getResults(this.openProfilerSection);
        if (!list.isEmpty()) {
            Profiler.Result result = list.remove(0);
            if (i == 0) {
                if (!result.location.isEmpty()) {
                    int j = this.openProfilerSection.lastIndexOf(46);
                    if (j >= 0) {
                        this.openProfilerSection = this.openProfilerSection.substring(0, j);
                    }
                }
            } else if (--i < list.size() && !"unspecified".equals(list.get(i).location)) {
                if (!this.openProfilerSection.isEmpty()) {
                    this.openProfilerSection = this.openProfilerSection + ".";
                }

                this.openProfilerSection = this.openProfilerSection + list.get(i).location;
            }
        }
    }

    private void renderProfilerChart(long l) {
        if (this.profiler.profiling) {
            List<Profiler.Result> list = this.profiler.getResults(this.openProfilerSection);
            Profiler.Result result = list.remove(0);
            GlStateManager.clear(256);
            GlStateManager.matrixMode(5889);
            GlStateManager.enableColorMaterial();
            GlStateManager.loadIdentity();
            GlStateManager.ortho(0.0, this.width, this.height, 0.0, 1000.0, 3000.0);
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            GlStateManager.translatef(0.0F, 0.0F, -2000.0F);
            GlStateManager.lineWidth(1.0F);
            GlStateManager.disableTexture();
            Tesselator tesselator = Tesselator.getInstance();
            BufferBuilder bufferBuilder = tesselator.getBuffer();
            int i = 160;
            int j = this.width - 160 - 10;
            int k = this.height - 320;
            GlStateManager.enableBlend();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
            bufferBuilder.vertex(j - 176.0F, k - 96.0F - 16.0F, 0.0).color(200, 0, 0, 0).nextVertex();
            bufferBuilder.vertex(j - 176.0F, k + 320, 0.0).color(200, 0, 0, 0).nextVertex();
            bufferBuilder.vertex(j + 176.0F, k + 320, 0.0).color(200, 0, 0, 0).nextVertex();
            bufferBuilder.vertex(j + 176.0F, k - 96.0F - 16.0F, 0.0).color(200, 0, 0, 0).nextVertex();
            tesselator.end();
            GlStateManager.disableBlend();
            double d = 0.0;

            for (int m = 0; m < list.size(); m++) {
                Profiler.Result result2 = list.get(m);
                int n = MathHelper.floor(result2.percentageOfParent / 4.0) + 1;
                bufferBuilder.begin(6, DefaultVertexFormat.POSITION_COLOR);
                int o = result2.getColor();
                int p = o >> 16 & 0xFF;
                int q = o >> 8 & 0xFF;
                int r = o & 0xFF;
                bufferBuilder.vertex(j, k, 0.0).color(p, q, r, 255).nextVertex();

                for (int s = n; s >= 0; s--) {
                    float f = (float)((d + result2.percentageOfParent * s / n) * (float) (Math.PI * 2) / 100.0);
                    float g = MathHelper.sin(f) * 160.0F;
                    float h = MathHelper.cos(f) * 160.0F * 0.5F;
                    bufferBuilder.vertex(j + g, k - h, 0.0).color(p, q, r, 255).nextVertex();
                }

                tesselator.end();
                bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);

                for (int t = n; t >= 0; t--) {
                    float u = (float)((d + result2.percentageOfParent * t / n) * (float) (Math.PI * 2) / 100.0);
                    float v = MathHelper.sin(u) * 160.0F;
                    float w = MathHelper.cos(u) * 160.0F * 0.5F;
                    bufferBuilder.vertex(j + v, k - w, 0.0).color(p >> 1, q >> 1, r >> 1, 255).nextVertex();
                    bufferBuilder.vertex(j + v, k - w + 10.0F, 0.0).color(p >> 1, q >> 1, r >> 1, 255).nextVertex();
                }

                tesselator.end();
                d += result2.percentageOfParent;
            }

            DecimalFormat decimalFormat = new DecimalFormat("##0.00");
            GlStateManager.enableTexture();
            String string = "";
            if (!"unspecified".equals(result.location)) {
                string = string + "[0] ";
            }

            if (result.location.isEmpty()) {
                string = string + "ROOT ";
            } else {
                string = string + result.location + ' ';
            }

            int x = 16777215;
            this.textRenderer.drawWithShadow(string, j - 160, k - 80 - 16, 16777215);
            string = decimalFormat.format(result.percentageOfTotal) + "%";
            this.textRenderer.drawWithShadow(string, j + 160 - this.textRenderer.getWidth(string), k - 80 - 16, 16777215);

            for (int y = 0; y < list.size(); y++) {
                Profiler.Result result3 = list.get(y);
                StringBuilder stringBuilder = new StringBuilder();
                if ("unspecified".equals(result3.location)) {
                    stringBuilder.append("[?] ");
                } else {
                    stringBuilder.append("[").append(y + 1).append("] ");
                }

                String string2 = stringBuilder.append(result3.location).toString();
                this.textRenderer.drawWithShadow(string2, j - 160, k + 80 + y * 8 + 20, result3.getColor());
                string2 = decimalFormat.format(result3.percentageOfParent) + "%";
                this.textRenderer.drawWithShadow(string2, j + 160 - 50 - this.textRenderer.getWidth(string2), k + 80 + y * 8 + 20, result3.getColor());
                string2 = decimalFormat.format(result3.percentageOfTotal) + "%";
                this.textRenderer.drawWithShadow(string2, j + 160 - this.textRenderer.getWidth(string2), k + 80 + y * 8 + 20, result3.getColor());
            }
        }
    }

    public void stop() {
        this.running = false;
    }

    public void lockMouse() {
        if (Display.isActive()) {
            if (!this.focused) {
                if (!IS_MAC) {
                    KeyBinding.setAll();
                }

                this.focused = true;
                this.mouse.lock();
                this.openScreen(null);
                this.attackCooldown = 10000;
            }
        }
    }

    public void unlockMouse() {
        if (this.focused) {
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

    private void handleMouseDown(boolean bl) {
        if (!bl) {
            this.attackCooldown = 0;
        }

        if (this.attackCooldown <= 0 && !this.player.isUsingItem()) {
            if (bl && this.crosshairTarget != null && this.crosshairTarget.type == HitResult.Type.BLOCK) {
                BlockPos blockPos = this.crosshairTarget.getPos();
                if (this.world.getBlockState(blockPos).getMaterial() != Material.AIR
                    && this.interactionManager.tickBlockMining(blockPos, this.crosshairTarget.face)) {
                    this.particleManager.addBlockMiningParticles(blockPos, this.crosshairTarget.face);
                    this.player.swingArm(InteractionHand.MAIN_HAND);
                }
            } else {
                this.interactionManager.stopMiningBlock();
            }
        }
    }

    private void doAttack() {
        if (this.attackCooldown <= 0) {
            if (this.crosshairTarget == null) {
                LOGGER.error("Null returned as 'hitResult', this shouldn't happen!");
                if (this.interactionManager.hasAttackCooldown()) {
                    this.attackCooldown = 10;
                }
            } else if (!this.player.isRowing()) {
                switch (this.crosshairTarget.type) {
                    case ENTITY:
                        this.interactionManager.attackEntity(this.player, this.crosshairTarget.entity);
                        break;
                    case BLOCK:
                        BlockPos blockPos = this.crosshairTarget.getPos();
                        if (this.world.getBlockState(blockPos).getMaterial() != Material.AIR) {
                            this.interactionManager.startMiningBlock(blockPos, this.crosshairTarget.face);
                            break;
                        }
                    case MISS:
                        if (this.interactionManager.hasAttackCooldown()) {
                            this.attackCooldown = 10;
                        }

                        this.player.resetLastAttackedTicks();
                }

                this.player.swingArm(InteractionHand.MAIN_HAND);
            }
        }
    }

    private void doUse() {
        if (!this.interactionManager.isMiningBlock()) {
            this.useKeyCooldown = 4;
            if (!this.player.isRowing()) {
                if (this.crosshairTarget == null) {
                    LOGGER.warn("Null returned as 'hitResult', this shouldn't happen!");
                }

                for (InteractionHand interactionHand : InteractionHand.values()) {
                    ItemStack itemStack = this.player.getItemInHand(interactionHand);
                    if (this.crosshairTarget != null) {
                        switch (this.crosshairTarget.type) {
                            case ENTITY:
                                if (this.interactionManager.interactEntityAt(this.player, this.crosshairTarget.entity, this.crosshairTarget, interactionHand)
                                    == InteractionResult.SUCCESS) {
                                    return;
                                }

                                if (this.interactionManager.interactEntity(this.player, this.crosshairTarget.entity, interactionHand)
                                    == InteractionResult.SUCCESS) {
                                    return;
                                }
                                break;
                            case BLOCK:
                                BlockPos blockPos = this.crosshairTarget.getPos();
                                if (this.world.getBlockState(blockPos).getMaterial() != Material.AIR) {
                                    int i = itemStack.getSize();
                                    InteractionResult interactionResult = this.interactionManager
                                        .useBlock(this.player, this.world, blockPos, this.crosshairTarget.face, this.crosshairTarget.facePos, interactionHand);
                                    if (interactionResult == InteractionResult.SUCCESS) {
                                        this.player.swingArm(interactionHand);
                                        if (!itemStack.isEmpty() && (itemStack.getSize() != i || this.interactionManager.hasCreativeInventory())) {
                                            this.gameRenderer.itemInHandRenderer.onItemUsed(interactionHand);
                                        }

                                        return;
                                    }
                                }
                        }
                    }

                    if (!itemStack.isEmpty() && this.interactionManager.useItem(this.player, this.world, interactionHand) == InteractionResult.SUCCESS) {
                        this.gameRenderer.itemInHandRenderer.onItemUsed(interactionHand);
                        return;
                    }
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
        } catch (Exception exception) {
            LOGGER.error("Couldn't toggle fullscreen", exception);
        }
    }

    private void resize(int i, int j) {
        this.width = Math.max(1, i);
        this.height = Math.max(1, j);
        if (this.screen != null) {
            Window window = new Window(this);
            this.screen.resize(this, window.getWidth(), window.getHeight());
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

    public MusicManager getMusicManager() {
        return this.musicManager;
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
        this.tutorial.onLookAt(this.world, this.crosshairTarget);
        this.profiler.push("gameMode");
        if (!this.paused && this.world != null) {
            this.interactionManager.tick();
        }

        this.profiler.swap("textures");
        if (this.world != null) {
            this.textureManager.tick();
        }

        if (this.screen == null && this.player != null) {
            if (this.player.getHealth() <= 0.0F && !(this.screen instanceof DeathScreen)) {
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
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Updating screen events");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Affected screen");
                crashReportCategory.add("Screen name", new CrashReportDetail<String>() {
                    public String call() throws Exception {
                        return Minecraft.this.screen.getClass().getCanonicalName();
                    }
                });
                throw new CrashException(crashReport);
            }

            if (this.screen != null) {
                try {
                    this.screen.tick();
                } catch (Throwable throwable2) {
                    CrashReport crashReport2 = CrashReport.of(throwable2, "Ticking screen");
                    CrashReportCategory crashReportCategory2 = crashReport2.addCategory("Affected screen");
                    crashReportCategory2.add("Screen name", new CrashReportDetail<String>() {
                        public String call() throws Exception {
                            return Minecraft.this.screen.getClass().getCanonicalName();
                        }
                    });
                    throw new CrashException(crashReport2);
                }
            }
        }

        if (this.screen == null || this.screen.passEvents) {
            this.profiler.swap("mouse");
            this.handleMouseEvents();
            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }

            this.profiler.swap("keyboard");
            this.handleKeyboardEvents();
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
                this.tutorial.tick();

                try {
                    this.world.tick();
                } catch (Throwable throwable3) {
                    CrashReport crashReport3 = CrashReport.of(throwable3, "Exception in world tick");
                    if (this.world == null) {
                        CrashReportCategory crashReportCategory3 = crashReport3.addCategory("Affected level");
                        crashReportCategory3.add("Problem", "Level is null!");
                    } else {
                        this.world.populateCrashReport(crashReport3);
                    }

                    throw new CrashException(crashReport3);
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

    private void handleKeyboardEvents() {
        while (Keyboard.next()) {
            int i = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() + 256 : Keyboard.getEventKey();
            if (this.f3CTime > 0L) {
                if (getTime() - this.f3CTime >= 6000L) {
                    throw new CrashException(new CrashReport("Manually triggered debug crash", new Throwable()));
                }

                if (!Keyboard.isKeyDown(46) || !Keyboard.isKeyDown(61)) {
                    this.f3CTime = -1L;
                }
            } else if (Keyboard.isKeyDown(46) && Keyboard.isKeyDown(61)) {
                this.pendingDebugCrash = true;
                this.f3CTime = getTime();
            }

            this.handleGuiKeyBindings();
            if (this.screen != null) {
                this.screen.handleKeyboard();
            }

            boolean bl = Keyboard.getEventKeyState();
            if (bl) {
                if (i == 62 && this.gameRenderer != null) {
                    this.gameRenderer.disableShader();
                }

                boolean bl2 = false;
                if (this.screen == null) {
                    if (i == 1) {
                        this.pauseGame();
                    }

                    bl2 = Keyboard.isKeyDown(61) && this.handleDebugKey(i);
                    this.pendingDebugCrash |= bl2;
                    if (i == 59) {
                        this.options.hideGui = !this.options.hideGui;
                    }
                }

                if (bl2) {
                    KeyBinding.set(i, false);
                } else {
                    KeyBinding.set(i, true);
                    KeyBinding.click(i);
                }

                if (this.options.debugProfilerEnabled) {
                    if (i == 11) {
                        this.selectProfilerChartSection(0);
                    }

                    for (int j = 0; j < 9; j++) {
                        if (i == 2 + j) {
                            this.selectProfilerChartSection(j + 1);
                        }
                    }
                }
            } else {
                KeyBinding.set(i, false);
                if (i == 61) {
                    if (this.pendingDebugCrash) {
                        this.pendingDebugCrash = false;
                    } else {
                        this.options.debugEnabled = !this.options.debugEnabled;
                        this.options.debugProfilerEnabled = this.options.debugEnabled && Screen.isShiftDown();
                        this.options.debugTpsEnabled = this.options.debugEnabled && Screen.isAltDown();
                    }
                }
            }
        }

        this.handleKeyBindings();
    }

    private boolean handleDebugKey(int i) {
        if (i == 30) {
            this.worldRenderer.reload();
            this.addDebugChatMessage("debug.reload_chunks.message");
            return true;
        }

        if (i == 48) {
            boolean bl = !this.entityRenderDispatcher.shouldRenderHitboxes();
            this.entityRenderDispatcher.setRenderHitboxes(bl);
            this.addDebugChatMessage(bl ? "debug.show_hitboxes.on" : "debug.show_hitboxes.off");
            return true;
        }

        if (i == 32) {
            if (this.gui != null) {
                this.gui.getChat().clear(false);
            }

            return true;
        } else {
            if (i == 33) {
                this.options.set(GameOptions.Option.RENDER_DISTANCE, Screen.isShiftDown() ? -1 : 1);
                this.addDebugChatMessage("debug.cycle_renderdistance.message", this.options.viewDistance);
                return true;
            }

            if (i == 34) {
                boolean bl2 = this.debugRenderer.toggleRenderChunkBorders();
                this.addDebugChatMessage(bl2 ? "debug.chunk_boundaries.on" : "debug.chunk_boundaries.off");
                return true;
            }

            if (i == 35) {
                this.options.advancedItemTooltips = !this.options.advancedItemTooltips;
                this.addDebugChatMessage(this.options.advancedItemTooltips ? "debug.advanced_tooltips.on" : "debug.advanced_tooltips.off");
                this.options.save();
                return true;
            }

            if (i == 49) {
                if (!this.player.canUseCommand(2, "")) {
                    this.addDebugChatMessage("debug.creative_spectator.error");
                } else if (this.player.isCreative()) {
                    this.player.sendChat("/gamemode spectator");
                } else if (this.player.isSpectator()) {
                    this.player.sendChat("/gamemode creative");
                }

                return true;
            } else if (i == 25) {
                this.options.pauseOnUnfocus = !this.options.pauseOnUnfocus;
                this.options.save();
                this.addDebugChatMessage(this.options.pauseOnUnfocus ? "debug.pause_focus.on" : "debug.pause_focus.off");
                return true;
            } else if (i == 16) {
                this.addDebugChatMessage("debug.help.message");
                ChatGui chatGui = this.gui.getChat();
                chatGui.addMessage(new TranslatableText("debug.reload_chunks.help"));
                chatGui.addMessage(new TranslatableText("debug.show_hitboxes.help"));
                chatGui.addMessage(new TranslatableText("debug.clear_chat.help"));
                chatGui.addMessage(new TranslatableText("debug.cycle_renderdistance.help"));
                chatGui.addMessage(new TranslatableText("debug.chunk_boundaries.help"));
                chatGui.addMessage(new TranslatableText("debug.advanced_tooltips.help"));
                chatGui.addMessage(new TranslatableText("debug.creative_spectator.help"));
                chatGui.addMessage(new TranslatableText("debug.pause_focus.help"));
                chatGui.addMessage(new TranslatableText("debug.help.help"));
                chatGui.addMessage(new TranslatableText("debug.reload_resourcepacks.help"));
                return true;
            } else if (i == 20) {
                this.addDebugChatMessage("debug.reload_resourcepacks.message");
                this.reloadResources();
                return true;
            } else {
                return false;
            }
        }
    }

    private void handleKeyBindings() {
        while (this.options.togglePerspectiveKey.consumeClick()) {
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

        while (this.options.smoothCameraKey.consumeClick()) {
            this.options.smoothCamera = !this.options.smoothCamera;
        }

        for (int i = 0; i < 9; i++) {
            boolean bl = this.options.saveToolbarKey.isPressed();
            boolean bl2 = this.options.loadToolbarKey.isPressed();
            if (this.options.hotbarKeyBindings[i].consumeClick()) {
                if (this.player.isSpectator()) {
                    this.gui.getSpectatorGui().selectSlot(i);
                } else if (!this.player.isCreative() || this.screen != null || !bl2 && !bl) {
                    this.player.inventory.selectedSlot = i;
                } else {
                    CreativeInventoryScreen.saveOrLoadToolbar(this, i, bl2, bl);
                }
            }
        }

        while (this.options.inventoryKey.consumeClick()) {
            if (this.interactionManager.hasRidingInventory()) {
                this.player.openRidingInventory();
            } else {
                this.tutorial.onOpenInventory();
                this.openScreen(new SurvivalInventoryScreen(this.player));
            }
        }

        while (this.options.advancementsKey.consumeClick()) {
            this.openScreen(new AdvancementsScreen(this.player.networkHandler.getAdvancements()));
        }

        while (this.options.swapHandsKey.consumeClick()) {
            if (!this.player.isSpectator()) {
                this.getNetworkHandler()
                    .sendPacket(new PlayerHandActionC2SPacket(PlayerHandActionC2SPacket.Action.SWAP_HELD_ITEMS, BlockPos.ORIGIN, Direction.DOWN));
            }
        }

        while (this.options.dropKey.consumeClick()) {
            if (!this.player.isSpectator()) {
                this.player.dropItem(Screen.isControlDown());
            }
        }

        boolean bl3 = this.options.chatVisibility != PlayerEntity.ChatVisibility.HIDDEN;
        if (bl3) {
            while (this.options.chatKey.consumeClick()) {
                this.openScreen(new ChatScreen());
            }

            if (this.screen == null && this.options.commandKey.consumeClick()) {
                this.openScreen(new ChatScreen("/"));
            }
        }

        if (this.player.isUsingItem()) {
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

        if (this.options.useKey.isPressed() && this.useKeyCooldown == 0 && !this.player.isUsingItem()) {
            this.doUse();
        }

        this.handleMouseDown(this.screen == null && this.options.attackKey.isPressed() && this.focused);
    }

    private void handleMouseEvents() {
        while (org.lwjgl.input.Mouse.next()) {
            int i = org.lwjgl.input.Mouse.getEventButton();
            KeyBinding.set(i - 100, org.lwjgl.input.Mouse.getEventButtonState());
            if (org.lwjgl.input.Mouse.getEventButtonState()) {
                if (this.player.isSpectator() && i == 2) {
                    this.gui.getSpectatorGui().mouseMiddleClicked();
                } else {
                    KeyBinding.click(i - 100);
                }
            }

            long l = getTime() - this.lastTickTime;
            if (l <= 200L) {
                int j = org.lwjgl.input.Mouse.getEventDWheel();
                if (j != 0) {
                    if (this.player.isSpectator()) {
                        j = j < 0 ? -1 : 1;
                        if (this.gui.getSpectatorGui().isMenuActive()) {
                            this.gui.getSpectatorGui().mouseScrolled(-j);
                        } else {
                            float f = MathHelper.clamp(this.player.abilities.getFlySpeed() + j * 0.005F, 0.0F, 0.2F);
                            this.player.abilities.setFlySpeed(f);
                        }
                    } else {
                        this.player.inventory.scrollInHotbar(j);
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
    }

    private void addDebugChatMessage(String string, Object... objects) {
        this.gui
            .getChat()
            .addMessage(
                new LiteralText("")
                    .append(new TranslatableText("debug.prefix").setStyle(new Style().setColor(Formatting.YELLOW).setBold(true)))
                    .append(" ")
                    .append(new TranslatableText(string, objects))
            );
    }

    public void startGame(String string, String string2, @Nullable WorldSettings worldSettings) {
        this.setWorld(null);
        System.gc();
        WorldStorage worldStorage = this.worldStorageSource.get(string, false);
        WorldData worldData = worldStorage.loadData();
        if (worldData == null && worldSettings != null) {
            worldData = new WorldData(worldSettings, string);
            worldStorage.saveData(worldData);
        }

        if (worldSettings == null) {
            worldSettings = new WorldSettings(worldData);
        }

        try {
            YggdrasilAuthenticationService yggdrasilAuthenticationService = new YggdrasilAuthenticationService(this.proxy, UUID.randomUUID().toString());
            MinecraftSessionService minecraftSessionService = yggdrasilAuthenticationService.createMinecraftSessionService();
            GameProfileRepository gameProfileRepository = yggdrasilAuthenticationService.createProfileRepository();
            GameProfileCache gameProfileCache = new GameProfileCache(gameProfileRepository, new File(this.gameDir, MinecraftServer.USER_CACHE_FILE.getName()));
            SkullBlockEntity.setPlayerCache(gameProfileCache);
            SkullBlockEntity.setSessionService(minecraftSessionService);
            GameProfileCache.setOnlineMode(false);
            this.server = new IntegratedServer(
                this, string, string2, worldSettings, yggdrasilAuthenticationService, minecraftSessionService, gameProfileRepository, gameProfileCache
            );
            this.server.start();
            this.isIntegratedServerRunning = true;
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Starting integrated server");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Starting integrated server");
            crashReportCategory.add("Level ID", string);
            crashReportCategory.add("Level Name", string2);
            throw new CrashException(crashReport);
        }

        this.progressRenderer.progressStartNoAbort(I18n.translate("menu.loadingLevel"));

        while (!this.server.isLoading()) {
            String string3 = this.server.getLoadingStage();
            if (string3 != null) {
                this.progressRenderer.progressStage(I18n.translate(string3));
            } else {
                this.progressRenderer.progressStage("");
            }

            try {
                Thread.sleep(200L);
            } catch (InterruptedException var10) {
            }
        }

        this.openScreen(new ProgressScreen());
        SocketAddress socketAddress = this.server.getConnection().bindLocal();
        Connection connection = Connection.connectLocal(socketAddress);
        connection.setListener(new ClientLoginNetworkHandler(connection, this, null));
        connection.send(new HandshakeC2SPacket(334, socketAddress.toString(), 0, NetworkProtocol.LOGIN));
        connection.send(new HelloC2SPacket(this.getSession().getProfile()));
        this.connection = connection;
    }

    public void setWorld(@Nullable ClientWorld clientWorld) {
        this.setWorld(clientWorld, "");
    }

    public void setWorld(@Nullable ClientWorld clientWorld, String string) {
        if (clientWorld == null) {
            ClientPlayNetworkHandler clientPlayNetworkHandler = this.getNetworkHandler();
            if (clientPlayNetworkHandler != null) {
                clientPlayNetworkHandler.closeWorld();
            }

            if (this.server != null && this.server.hasGameDirectory()) {
                this.server.stop();
            }

            this.server = null;
            this.gameRenderer.clearState();
            this.interactionManager = null;
            NarratorChatListener.INSTANCE.clear();
        }

        this.camera = null;
        this.connection = null;
        if (this.progressRenderer != null) {
            this.progressRenderer.updateTitle(string);
            this.progressRenderer.progressStage("");
        }

        if (clientWorld == null && this.world != null) {
            this.resourcePacks.removeServerPack();
            this.gui.resetPlayerTabOverlay();
            this.setCurrentServerEntry(null);
            this.isIntegratedServerRunning = false;
        }

        this.soundManager.stop();
        this.world = clientWorld;
        if (this.worldRenderer != null) {
            this.worldRenderer.setWorld(clientWorld);
        }

        if (this.particleManager != null) {
            this.particleManager.setWorld(clientWorld);
        }

        BlockEntityRenderDispatcher.INSTANCE.setWorld(clientWorld);
        if (clientWorld != null) {
            if (!this.isIntegratedServerRunning) {
                AuthenticationService authenticationService = new YggdrasilAuthenticationService(this.proxy, UUID.randomUUID().toString());
                MinecraftSessionService minecraftSessionService = authenticationService.createMinecraftSessionService();
                GameProfileRepository gameProfileRepository = authenticationService.createProfileRepository();
                GameProfileCache gameProfileCache = new GameProfileCache(
                    gameProfileRepository, new File(this.gameDir, MinecraftServer.USER_CACHE_FILE.getName())
                );
                SkullBlockEntity.setPlayerCache(gameProfileCache);
                SkullBlockEntity.setSessionService(minecraftSessionService);
                GameProfileCache.setOnlineMode(false);
            }

            if (this.player == null) {
                this.player = this.interactionManager.createPlayer(clientWorld, new PlayerStats(), new ClientRecipeBook());
                this.interactionManager.initPlayer(this.player);
            }

            this.player.resetPos();
            clientWorld.addEntity(this.player);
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

    public void respawnPlayer(int i) {
        this.world.resetSpawnPoint();
        this.world.unloadEntities();
        int j = 0;
        String string = null;
        if (this.player != null) {
            j = this.player.getNetworkId();
            this.world.removeEntity(this.player);
            string = this.player.getServerBrand();
        }

        this.camera = null;
        LocalClientPlayerEntity localClientPlayerEntity = this.player;
        this.player = this.interactionManager
            .createPlayer(
                this.world,
                this.player == null ? new PlayerStats() : this.player.getStats(),
                this.player == null ? new RecipeBook() : this.player.getRecipeBook()
            );
        this.player.getSyncedData().update(localClientPlayerEntity.getSyncedData().getAll());
        this.player.dimension = i;
        this.camera = this.player;
        this.player.resetPos();
        this.player.setServerBrand(string);
        this.world.addEntity(this.player);
        this.interactionManager.initPlayer(this.player);
        this.player.input = new KeyboardInput(this.options);
        this.player.setNetworkId(j);
        this.interactionManager.adjustPlayer(this.player);
        this.player.setReducedDebugInfo(localClientPlayerEntity.hasReducedDebugInfo());
        if (this.screen instanceof DeathScreen) {
            this.openScreen(null);
        }
    }

    public final boolean isDemo() {
        return this.demo;
    }

    @Nullable
    public ClientPlayNetworkHandler getNetworkHandler() {
        return this.player == null ? null : this.player.networkHandler;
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
        if (this.crosshairTarget != null && this.crosshairTarget.type != HitResult.Type.MISS) {
            boolean bl = this.player.abilities.creativeMode;
            BlockEntity blockEntity = null;
            ItemStack itemStack;
            if (this.crosshairTarget.type == HitResult.Type.BLOCK) {
                BlockPos blockPos = this.crosshairTarget.getPos();
                BlockState blockState = this.world.getBlockState(blockPos);
                Block block = blockState.getBlock();
                if (blockState.getMaterial() == Material.AIR) {
                    return;
                }

                itemStack = block.getPickItem(this.world, blockPos, blockState);
                if (itemStack.isEmpty()) {
                    return;
                }

                if (bl && Screen.isControlDown() && block.hasBlockEntity()) {
                    blockEntity = this.world.getBlockEntity(blockPos);
                }
            } else {
                if (this.crosshairTarget.type != HitResult.Type.ENTITY || this.crosshairTarget.entity == null || !bl) {
                    return;
                }

                if (this.crosshairTarget.entity instanceof PaintingEntity) {
                    itemStack = new ItemStack(Items.PAINTING);
                } else if (this.crosshairTarget.entity instanceof LeadKnotEntity) {
                    itemStack = new ItemStack(Items.LEAD);
                } else if (this.crosshairTarget.entity instanceof ItemFrameEntity) {
                    ItemFrameEntity itemFrameEntity = (ItemFrameEntity)this.crosshairTarget.entity;
                    ItemStack itemStack4 = itemFrameEntity.getDisplayItem();
                    if (itemStack4.isEmpty()) {
                        itemStack = new ItemStack(Items.ITEM_FRAME);
                    } else {
                        itemStack = itemStack4.copy();
                    }
                } else if (this.crosshairTarget.entity instanceof MinecartEntity) {
                    MinecartEntity minecartEntity = (MinecartEntity)this.crosshairTarget.entity;
                    Item item;
                    switch (minecartEntity.getMinecartType()) {
                        case FURNACE:
                            item = Items.FURNACE_MINECART;
                            break;
                        case CHEST:
                            item = Items.CHEST_MINECART;
                            break;
                        case TNT:
                            item = Items.TNT_MINECART;
                            break;
                        case HOPPER:
                            item = Items.HOPPER_MINECART;
                            break;
                        case COMMAND_BLOCK:
                            item = Items.COMMAND_BLOCK_MINECART;
                            break;
                        default:
                            item = Items.MINECART;
                    }

                    itemStack = new ItemStack(item);
                } else if (this.crosshairTarget.entity instanceof BoatEntity) {
                    itemStack = new ItemStack(((BoatEntity)this.crosshairTarget.entity).asItem());
                } else if (this.crosshairTarget.entity instanceof ArmorStandEntity) {
                    itemStack = new ItemStack(Items.ARMOR_STAND);
                } else if (this.crosshairTarget.entity instanceof EnderCrystalEntity) {
                    itemStack = new ItemStack(Items.END_CRYSTAL);
                } else {
                    Identifier identifier = Entities.getKey(this.crosshairTarget.entity);
                    if (identifier == null || !Entities.SPAWN_EGG_DATA.containsKey(identifier)) {
                        return;
                    }

                    itemStack = new ItemStack(Items.SPAWN_EGG);
                    SpawnEggItem.writeTypeToNbt(itemStack, identifier);
                }
            }

            if (itemStack.isEmpty()) {
                String string = "";
                if (this.crosshairTarget.type == HitResult.Type.BLOCK) {
                    string = Block.REGISTRY.getKey(this.world.getBlockState(this.crosshairTarget.getPos()).getBlock()).toString();
                } else if (this.crosshairTarget.type == HitResult.Type.ENTITY) {
                    string = Entities.getKey(this.crosshairTarget.entity).toString();
                }

                LOGGER.warn("Picking on: [{}] {} gave null item", this.crosshairTarget.type, string);
            } else {
                PlayerInventory playerInventory = this.player.inventory;
                if (blockEntity != null) {
                    this.pickBlockEntity(itemStack, blockEntity);
                }

                int i = playerInventory.getSlot(itemStack);
                if (bl) {
                    playerInventory.selectSlot(itemStack);
                    this.interactionManager.addItemToCreativeMenu(this.player.getItemInHand(InteractionHand.MAIN_HAND), 36 + playerInventory.selectedSlot);
                } else if (i != -1) {
                    if (PlayerInventory.isValidSlot(i)) {
                        playerInventory.selectedSlot = i;
                    } else {
                        this.interactionManager.pickItem(i);
                    }
                }
            }
        }
    }

    private ItemStack pickBlockEntity(ItemStack itemStack, BlockEntity blockEntity) {
        NbtCompound nbtCompound = blockEntity.writeNbt(new NbtCompound());
        if (itemStack.getItem() == Items.SKULL && nbtCompound.contains("Owner")) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Owner");
            NbtCompound nbtCompound3 = new NbtCompound();
            nbtCompound3.put("SkullOwner", nbtCompound2);
            itemStack.setNbt(nbtCompound3);
            return itemStack;
        } else {
            itemStack.addToNbt("BlockEntityTag", nbtCompound);
            NbtCompound nbtCompound4 = new NbtCompound();
            NbtList nbtList = new NbtList();
            nbtList.addElement(new NbtString("(+NBT)"));
            nbtCompound4.put("Lore", nbtList);
            itemStack.addToNbt("display", nbtCompound4);
            return itemStack;
        }
    }

    public CrashReport populateCrashReport(CrashReport crashReport) {
        crashReport.getSystemDetails().add("Launched Version", new CrashReportDetail<String>() {
            public String call() {
                return Minecraft.this.gameVersion;
            }
        });
        crashReport.getSystemDetails().add("LWJGL", new CrashReportDetail<String>() {
            public String call() {
                return Sys.getVersion();
            }
        });
        crashReport.getSystemDetails().add("OpenGL", new CrashReportDetail<String>() {
            public String call() {
                return GlStateManager.getString(7937) + " GL version " + GlStateManager.getString(7938) + ", " + GlStateManager.getString(7936);
            }
        });
        crashReport.getSystemDetails().add("GL Caps", new CrashReportDetail<String>() {
            public String call() {
                return GLX.getGlCapsInfo();
            }
        });
        crashReport.getSystemDetails().add("Using VBOs", new CrashReportDetail<String>() {
            public String call() {
                return Minecraft.this.options.useVbo ? "Yes" : "No";
            }
        });
        crashReport.getSystemDetails()
            .add(
                "Is Modded",
                new CrashReportDetail<String>() {
                    public String call() throws Exception {
                        String string = ClientBrandRetriever.getClientModName();
                        if (!"vanilla".equals(string)) {
                            return "Definitely; Client brand changed to '" + string + "'";
                        } else {
                            return Minecraft.class.getSigners() == null
                                ? "Very likely; Jar signature invalidated"
                                : "Probably not. Jar signature remains and client brand is untouched.";
                        }
                    }
                }
            );
        crashReport.getSystemDetails().add("Type", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return "Client (map_client.txt)";
            }
        });
        crashReport.getSystemDetails().add("Resource Packs", new CrashReportDetail<String>() {
            public String call() throws Exception {
                StringBuilder stringBuilder = new StringBuilder();

                for (String string : Minecraft.this.options.resourcePacks) {
                    if (stringBuilder.length() > 0) {
                        stringBuilder.append(", ");
                    }

                    stringBuilder.append(string);
                    if (Minecraft.this.options.incompatibleResourcePacks.contains(string)) {
                        stringBuilder.append(" (incompatible)");
                    }
                }

                return stringBuilder.toString();
            }
        });
        crashReport.getSystemDetails().add("Current Language", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return Minecraft.this.languageManager.getLanguage().toString();
            }
        });
        crashReport.getSystemDetails().add("Profiler Position", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return Minecraft.this.profiler.profiling ? Minecraft.this.profiler.getCurrentLocation() : "N/A (disabled)";
            }
        });
        crashReport.getSystemDetails().add("CPU", new CrashReportDetail<String>() {
            public String call() {
                return GLX.getCpuInfo();
            }
        });
        if (this.world != null) {
            this.world.populateCrashReport(crashReport);
        }

        return crashReport;
    }

    public static Minecraft getInstance() {
        return INSTANCE;
    }

    public ListenableFuture<Object> reloadResourcesAsync() {
        return this.executeTask(new Runnable() {
            @Override
            public void run() {
                Minecraft.this.reloadResources();
            }
        });
    }

    @Override
    public void populateSnooper(Snooper snooper) {
        snooper.putDynamic("fps", currentFps);
        snooper.putDynamic("vsync_enabled", this.options.vsync);
        snooper.putDynamic("display_frequency", Display.getDisplayMode().getFrequency());
        snooper.putDynamic("display_type", this.fullscreen ? "fullscreen" : "windowed");
        snooper.putDynamic("run_time", (MinecraftServer.getTimeMillis() - snooper.getInitTime()) / 60L * 1000L);
        snooper.putDynamic("current_action", this.getCurrentAction());
        snooper.putDynamic("language", this.options.language == null ? "en_us" : this.options.language);
        String string = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN ? "little" : "big";
        snooper.putDynamic("endianness", string);
        snooper.putDynamic("subtitles", this.options.showSubtitles);
        snooper.putDynamic("touch", this.options.touchscreen ? "touch" : "mouse");
        snooper.putDynamic("resource_packs", this.resourcePacks.getApplied().size());
        int i = 0;

        for (ResourcePacks.Entry entry : this.resourcePacks.getApplied()) {
            snooper.putDynamic("resource_pack[" + i++ + "]", entry.getName());
        }

        if (this.server != null && this.server.getSnooper() != null) {
            snooper.putDynamic("snooper_partner", this.server.getSnooper().getToken());
        }
    }

    private String getCurrentAction() {
        if (this.server != null) {
            return this.server.isPublished() ? "hosting_lan" : "singleplayer";
        } else if (this.currentServerEntry != null) {
            return this.currentServerEntry.isLocal() ? "playing_lan" : "multiplayer";
        } else {
            return "out_of_game";
        }
    }

    @Override
    public void initSnooper(Snooper snooper) {
        snooper.putFixed("opengl_version", GlStateManager.getString(7938));
        snooper.putFixed("opengl_vendor", GlStateManager.getString(7936));
        snooper.putFixed("client_brand", ClientBrandRetriever.getClientModName());
        snooper.putFixed("launched_version", this.gameVersion);
        ContextCapabilities contextCapabilities = GLContext.getCapabilities();
        snooper.putFixed("gl_caps[ARB_arrays_of_arrays]", contextCapabilities.GL_ARB_arrays_of_arrays);
        snooper.putFixed("gl_caps[ARB_base_instance]", contextCapabilities.GL_ARB_base_instance);
        snooper.putFixed("gl_caps[ARB_blend_func_extended]", contextCapabilities.GL_ARB_blend_func_extended);
        snooper.putFixed("gl_caps[ARB_clear_buffer_object]", contextCapabilities.GL_ARB_clear_buffer_object);
        snooper.putFixed("gl_caps[ARB_color_buffer_float]", contextCapabilities.GL_ARB_color_buffer_float);
        snooper.putFixed("gl_caps[ARB_compatibility]", contextCapabilities.GL_ARB_compatibility);
        snooper.putFixed("gl_caps[ARB_compressed_texture_pixel_storage]", contextCapabilities.GL_ARB_compressed_texture_pixel_storage);
        snooper.putFixed("gl_caps[ARB_compute_shader]", contextCapabilities.GL_ARB_compute_shader);
        snooper.putFixed("gl_caps[ARB_copy_buffer]", contextCapabilities.GL_ARB_copy_buffer);
        snooper.putFixed("gl_caps[ARB_copy_image]", contextCapabilities.GL_ARB_copy_image);
        snooper.putFixed("gl_caps[ARB_depth_buffer_float]", contextCapabilities.GL_ARB_depth_buffer_float);
        snooper.putFixed("gl_caps[ARB_compute_shader]", contextCapabilities.GL_ARB_compute_shader);
        snooper.putFixed("gl_caps[ARB_copy_buffer]", contextCapabilities.GL_ARB_copy_buffer);
        snooper.putFixed("gl_caps[ARB_copy_image]", contextCapabilities.GL_ARB_copy_image);
        snooper.putFixed("gl_caps[ARB_depth_buffer_float]", contextCapabilities.GL_ARB_depth_buffer_float);
        snooper.putFixed("gl_caps[ARB_depth_clamp]", contextCapabilities.GL_ARB_depth_clamp);
        snooper.putFixed("gl_caps[ARB_depth_texture]", contextCapabilities.GL_ARB_depth_texture);
        snooper.putFixed("gl_caps[ARB_draw_buffers]", contextCapabilities.GL_ARB_draw_buffers);
        snooper.putFixed("gl_caps[ARB_draw_buffers_blend]", contextCapabilities.GL_ARB_draw_buffers_blend);
        snooper.putFixed("gl_caps[ARB_draw_elements_base_vertex]", contextCapabilities.GL_ARB_draw_elements_base_vertex);
        snooper.putFixed("gl_caps[ARB_draw_indirect]", contextCapabilities.GL_ARB_draw_indirect);
        snooper.putFixed("gl_caps[ARB_draw_instanced]", contextCapabilities.GL_ARB_draw_instanced);
        snooper.putFixed("gl_caps[ARB_explicit_attrib_location]", contextCapabilities.GL_ARB_explicit_attrib_location);
        snooper.putFixed("gl_caps[ARB_explicit_uniform_location]", contextCapabilities.GL_ARB_explicit_uniform_location);
        snooper.putFixed("gl_caps[ARB_fragment_layer_viewport]", contextCapabilities.GL_ARB_fragment_layer_viewport);
        snooper.putFixed("gl_caps[ARB_fragment_program]", contextCapabilities.GL_ARB_fragment_program);
        snooper.putFixed("gl_caps[ARB_fragment_shader]", contextCapabilities.GL_ARB_fragment_shader);
        snooper.putFixed("gl_caps[ARB_fragment_program_shadow]", contextCapabilities.GL_ARB_fragment_program_shadow);
        snooper.putFixed("gl_caps[ARB_framebuffer_object]", contextCapabilities.GL_ARB_framebuffer_object);
        snooper.putFixed("gl_caps[ARB_framebuffer_sRGB]", contextCapabilities.GL_ARB_framebuffer_sRGB);
        snooper.putFixed("gl_caps[ARB_geometry_shader4]", contextCapabilities.GL_ARB_geometry_shader4);
        snooper.putFixed("gl_caps[ARB_gpu_shader5]", contextCapabilities.GL_ARB_gpu_shader5);
        snooper.putFixed("gl_caps[ARB_half_float_pixel]", contextCapabilities.GL_ARB_half_float_pixel);
        snooper.putFixed("gl_caps[ARB_half_float_vertex]", contextCapabilities.GL_ARB_half_float_vertex);
        snooper.putFixed("gl_caps[ARB_instanced_arrays]", contextCapabilities.GL_ARB_instanced_arrays);
        snooper.putFixed("gl_caps[ARB_map_buffer_alignment]", contextCapabilities.GL_ARB_map_buffer_alignment);
        snooper.putFixed("gl_caps[ARB_map_buffer_range]", contextCapabilities.GL_ARB_map_buffer_range);
        snooper.putFixed("gl_caps[ARB_multisample]", contextCapabilities.GL_ARB_multisample);
        snooper.putFixed("gl_caps[ARB_multitexture]", contextCapabilities.GL_ARB_multitexture);
        snooper.putFixed("gl_caps[ARB_occlusion_query2]", contextCapabilities.GL_ARB_occlusion_query2);
        snooper.putFixed("gl_caps[ARB_pixel_buffer_object]", contextCapabilities.GL_ARB_pixel_buffer_object);
        snooper.putFixed("gl_caps[ARB_seamless_cube_map]", contextCapabilities.GL_ARB_seamless_cube_map);
        snooper.putFixed("gl_caps[ARB_shader_objects]", contextCapabilities.GL_ARB_shader_objects);
        snooper.putFixed("gl_caps[ARB_shader_stencil_export]", contextCapabilities.GL_ARB_shader_stencil_export);
        snooper.putFixed("gl_caps[ARB_shader_texture_lod]", contextCapabilities.GL_ARB_shader_texture_lod);
        snooper.putFixed("gl_caps[ARB_shadow]", contextCapabilities.GL_ARB_shadow);
        snooper.putFixed("gl_caps[ARB_shadow_ambient]", contextCapabilities.GL_ARB_shadow_ambient);
        snooper.putFixed("gl_caps[ARB_stencil_texturing]", contextCapabilities.GL_ARB_stencil_texturing);
        snooper.putFixed("gl_caps[ARB_sync]", contextCapabilities.GL_ARB_sync);
        snooper.putFixed("gl_caps[ARB_tessellation_shader]", contextCapabilities.GL_ARB_tessellation_shader);
        snooper.putFixed("gl_caps[ARB_texture_border_clamp]", contextCapabilities.GL_ARB_texture_border_clamp);
        snooper.putFixed("gl_caps[ARB_texture_buffer_object]", contextCapabilities.GL_ARB_texture_buffer_object);
        snooper.putFixed("gl_caps[ARB_texture_cube_map]", contextCapabilities.GL_ARB_texture_cube_map);
        snooper.putFixed("gl_caps[ARB_texture_cube_map_array]", contextCapabilities.GL_ARB_texture_cube_map_array);
        snooper.putFixed("gl_caps[ARB_texture_non_power_of_two]", contextCapabilities.GL_ARB_texture_non_power_of_two);
        snooper.putFixed("gl_caps[ARB_uniform_buffer_object]", contextCapabilities.GL_ARB_uniform_buffer_object);
        snooper.putFixed("gl_caps[ARB_vertex_blend]", contextCapabilities.GL_ARB_vertex_blend);
        snooper.putFixed("gl_caps[ARB_vertex_buffer_object]", contextCapabilities.GL_ARB_vertex_buffer_object);
        snooper.putFixed("gl_caps[ARB_vertex_program]", contextCapabilities.GL_ARB_vertex_program);
        snooper.putFixed("gl_caps[ARB_vertex_shader]", contextCapabilities.GL_ARB_vertex_shader);
        snooper.putFixed("gl_caps[EXT_bindable_uniform]", contextCapabilities.GL_EXT_bindable_uniform);
        snooper.putFixed("gl_caps[EXT_blend_equation_separate]", contextCapabilities.GL_EXT_blend_equation_separate);
        snooper.putFixed("gl_caps[EXT_blend_func_separate]", contextCapabilities.GL_EXT_blend_func_separate);
        snooper.putFixed("gl_caps[EXT_blend_minmax]", contextCapabilities.GL_EXT_blend_minmax);
        snooper.putFixed("gl_caps[EXT_blend_subtract]", contextCapabilities.GL_EXT_blend_subtract);
        snooper.putFixed("gl_caps[EXT_draw_instanced]", contextCapabilities.GL_EXT_draw_instanced);
        snooper.putFixed("gl_caps[EXT_framebuffer_multisample]", contextCapabilities.GL_EXT_framebuffer_multisample);
        snooper.putFixed("gl_caps[EXT_framebuffer_object]", contextCapabilities.GL_EXT_framebuffer_object);
        snooper.putFixed("gl_caps[EXT_framebuffer_sRGB]", contextCapabilities.GL_EXT_framebuffer_sRGB);
        snooper.putFixed("gl_caps[EXT_geometry_shader4]", contextCapabilities.GL_EXT_geometry_shader4);
        snooper.putFixed("gl_caps[EXT_gpu_program_parameters]", contextCapabilities.GL_EXT_gpu_program_parameters);
        snooper.putFixed("gl_caps[EXT_gpu_shader4]", contextCapabilities.GL_EXT_gpu_shader4);
        snooper.putFixed("gl_caps[EXT_multi_draw_arrays]", contextCapabilities.GL_EXT_multi_draw_arrays);
        snooper.putFixed("gl_caps[EXT_packed_depth_stencil]", contextCapabilities.GL_EXT_packed_depth_stencil);
        snooper.putFixed("gl_caps[EXT_paletted_texture]", contextCapabilities.GL_EXT_paletted_texture);
        snooper.putFixed("gl_caps[EXT_rescale_normal]", contextCapabilities.GL_EXT_rescale_normal);
        snooper.putFixed("gl_caps[EXT_separate_shader_objects]", contextCapabilities.GL_EXT_separate_shader_objects);
        snooper.putFixed("gl_caps[EXT_shader_image_load_store]", contextCapabilities.GL_EXT_shader_image_load_store);
        snooper.putFixed("gl_caps[EXT_shadow_funcs]", contextCapabilities.GL_EXT_shadow_funcs);
        snooper.putFixed("gl_caps[EXT_shared_texture_palette]", contextCapabilities.GL_EXT_shared_texture_palette);
        snooper.putFixed("gl_caps[EXT_stencil_clear_tag]", contextCapabilities.GL_EXT_stencil_clear_tag);
        snooper.putFixed("gl_caps[EXT_stencil_two_side]", contextCapabilities.GL_EXT_stencil_two_side);
        snooper.putFixed("gl_caps[EXT_stencil_wrap]", contextCapabilities.GL_EXT_stencil_wrap);
        snooper.putFixed("gl_caps[EXT_texture_3d]", contextCapabilities.GL_EXT_texture_3d);
        snooper.putFixed("gl_caps[EXT_texture_array]", contextCapabilities.GL_EXT_texture_array);
        snooper.putFixed("gl_caps[EXT_texture_buffer_object]", contextCapabilities.GL_EXT_texture_buffer_object);
        snooper.putFixed("gl_caps[EXT_texture_integer]", contextCapabilities.GL_EXT_texture_integer);
        snooper.putFixed("gl_caps[EXT_texture_lod_bias]", contextCapabilities.GL_EXT_texture_lod_bias);
        snooper.putFixed("gl_caps[EXT_texture_sRGB]", contextCapabilities.GL_EXT_texture_sRGB);
        snooper.putFixed("gl_caps[EXT_vertex_shader]", contextCapabilities.GL_EXT_vertex_shader);
        snooper.putFixed("gl_caps[EXT_vertex_weighting]", contextCapabilities.GL_EXT_vertex_weighting);
        snooper.putFixed("gl_caps[gl_max_vertex_uniforms]", GlStateManager.getInteger(35658));
        GlStateManager.getError();
        snooper.putFixed("gl_caps[gl_max_fragment_uniforms]", GlStateManager.getInteger(35657));
        GlStateManager.getError();
        snooper.putFixed("gl_caps[gl_max_vertex_attribs]", GlStateManager.getInteger(34921));
        GlStateManager.getError();
        snooper.putFixed("gl_caps[gl_max_vertex_texture_image_units]", GlStateManager.getInteger(35660));
        GlStateManager.getError();
        snooper.putFixed("gl_caps[gl_max_texture_image_units]", GlStateManager.getInteger(34930));
        GlStateManager.getError();
        snooper.putFixed("gl_caps[gl_max_array_texture_layers]", GlStateManager.getInteger(35071));
        GlStateManager.getError();
        snooper.putFixed("gl_max_texture_size", getMaxTextureSize());
        GameProfile gameProfile = this.session.getProfile();
        if (gameProfile != null && gameProfile.getId() != null) {
            snooper.putFixed("uuid", Hashing.sha1().hashBytes(gameProfile.getId().toString().getBytes(Charsets.ISO_8859_1)).toString());
        }
    }

    public static int getMaxTextureSize() {
        for (int i = 16384; i > 0; i >>= 1) {
            GlStateManager.texImage2D(32868, 0, 6408, i, i, 0, 6408, 5121, null);
            int j = GlStateManager.getTexLevelParameter(32868, 0, 4096);
            if (j != 0) {
                return i;
            }
        }

        return -1;
    }

    @Override
    public boolean isSnooperEnabled() {
        return this.options.snooperEnabled;
    }

    public void setCurrentServerEntry(ServerListEntry serverListEntry) {
        this.currentServerEntry = serverListEntry;
    }

    @Nullable
    public ServerListEntry getCurrentServerEntry() {
        return this.currentServerEntry;
    }

    public boolean isIntegratedServerRunning() {
        return this.isIntegratedServerRunning;
    }

    public boolean isSingleplayer() {
        return this.isIntegratedServerRunning && this.server != null;
    }

    @Nullable
    public IntegratedServer getServer() {
        return this.server;
    }

    public static void stopServer() {
        if (INSTANCE != null) {
            IntegratedServer integratedServer = INSTANCE.getServer();
            if (integratedServer != null) {
                integratedServer.shutdown();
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

    public PropertyMap getProfileProperties() {
        if (this.profileProperties.isEmpty()) {
            GameProfile gameProfile = this.getSessionService().fillProfileProperties(this.session.getProfile(), false);
            this.profileProperties.putAll(gameProfile.getProperties());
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

    public MusicManager.Music getMusicEnvironment() {
        if (this.screen instanceof CreditsScreen) {
            return MusicManager.Music.CREDITS;
        }

        if (this.player != null) {
            if (this.player.world.dimension instanceof NetherDimension) {
                return MusicManager.Music.NETHER;
            } else if (this.player.world.dimension instanceof TheEndDimension) {
                return this.gui.getBossEventOverlay().hasMusic() ? MusicManager.Music.END_BOSS : MusicManager.Music.END;
            } else {
                return this.player.abilities.creativeMode && this.player.abilities.canFly ? MusicManager.Music.CREATIVE : MusicManager.Music.GAME;
            }
        } else {
            return MusicManager.Music.MENU;
        }
    }

    public void handleGuiKeyBindings() {
        int i = Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() + 256 : Keyboard.getEventKey();
        if (i != 0 && !Keyboard.isRepeatEvent()) {
            if (!(this.screen instanceof ControlsOptionsScreen) || ((ControlsOptionsScreen)this.screen).time <= getTime() - 20L) {
                if (Keyboard.getEventKeyState()) {
                    if (i == this.options.fullscreenKey.getKeyCode()) {
                        this.toggleFullscreen();
                    } else if (i == this.options.screenshotKey.getKeyCode()) {
                        this.gui.getChat().addMessage(Screenshot.take(this.gameDir, this.width, this.height, this.renderTarget));
                    } else if (i == 48 && Screen.isControlDown() && (this.screen == null || this.screen != null && !this.screen.isFocused())) {
                        this.options.set(GameOptions.Option.NARRATOR, 1);
                        if (this.screen instanceof ChatOptionsScreen) {
                            ((ChatOptionsScreen)this.screen).updateNarratorButtonText();
                        }
                    }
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

    @Nullable
    public Entity getCamera() {
        return this.camera;
    }

    public void setCamera(Entity entity) {
        this.camera = entity;
        this.gameRenderer.updateShader(entity);
    }

    public <V> ListenableFuture<V> executeTask(Callable<V> callable) {
        Validate.notNull(callable);
        if (this.isOnSameThread()) {
            try {
                return Futures.immediateFuture(callable.call());
            } catch (Exception exception) {
                return Futures.immediateFailedCheckedFuture(exception);
            }
        } else {
            ListenableFutureTask<V> listenableFutureTask = ListenableFutureTask.create(callable);
            synchronized (this.tasks) {
                this.tasks.add(listenableFutureTask);
                return listenableFutureTask;
            }
        }
    }

    @Override
    public ListenableFuture<Object> executeTask(Runnable runnable) {
        Validate.notNull(runnable);
        return this.executeTask(Executors.callable(runnable));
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

    public <T> SearchTree<T> getSearchTree(SearchRegistry.Key<T> key) {
        return this.searchRegistry.getTree(key);
    }

    public static int getCurrentFps() {
        return currentFps;
    }

    public FrameTimeLogger getFrameTimeLogger() {
        return this.frameTimeLogger;
    }

    public boolean isConnectedToRealms() {
        return this.connectedToRealms;
    }

    public void setConnectedToRealms(boolean bl) {
        this.connectedToRealms = bl;
    }

    public DataFixerUpper getDataFixerUpper() {
        return this.dfu;
    }

    public float getPartialTick() {
        return this.timer.partialTick;
    }

    public float getTickDelta() {
        return this.timer.tickDelta;
    }

    public BlockColors getBlockColors() {
        return this.blockColors;
    }

    public boolean hasReducedDebugInfo() {
        return this.player != null && this.player.hasReducedDebugInfo() || this.options.reducedDebugInfo;
    }

    public ToastGui getToasts() {
        return this.toasts;
    }

    public Tutorial getTutorial() {
        return this.tutorial;
    }
}

