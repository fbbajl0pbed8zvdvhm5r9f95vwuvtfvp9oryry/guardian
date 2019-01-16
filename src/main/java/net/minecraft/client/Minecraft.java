package net.minecraft.client;

import com.google.common.collect.Queues;
import com.mojang.authlib.AuthenticationService;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.PropertyMap;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.platform.WindowCallbacks;
import com.mojang.blaze3d.platform.WindowOptions;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import com.mojang.datafixers.DataFixer;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.Proxy;
import java.net.SocketAddress;
import java.nio.ByteOrder;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Bootstrap;
import net.minecraft.SharedConstants;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.crafting.ClientRecipeBook;
import net.minecraft.client.entity.living.player.KeyboardInput;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.ContainerEventHandler;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.gui.GuiEventListener;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.AdvancementsScreen;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.CreditsScreen;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.GenericDirtMessageScreen;
import net.minecraft.client.gui.screen.OutOfMemoryScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SleepingChatScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.inventory.menu.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.inventory.menu.SurvivalInventoryScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.toast.ToastGui;
import net.minecraft.client.main.RunArgs;
import net.minecraft.client.network.handler.ClientLoginNetworkHandler;
import net.minecraft.client.network.handler.ClientPlayNetworkHandler;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.options.ServerListEntry;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.ItemInHandRenderer;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.block.BlockModelShaper;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.block.RenderType;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureAtlasSprite;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.world.RenderChunk;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.ModelManager;
import net.minecraft.client.resource.pack.LegacyResourcePackAdapter;
import net.minecraft.client.resource.pack.ResourcePacks;
import net.minecraft.client.resource.pack.UnopenedResourcePack;
import net.minecraft.client.resource.skin.SkinManager;
import net.minecraft.client.search.ReloadableIdSearchTree;
import net.minecraft.client.search.SearchRegistry;
import net.minecraft.client.sound.MusicManager;
import net.minecraft.client.sound.system.SoundManager;
import net.minecraft.client.tutorial.Tutorial;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.color.BlockColors;
import net.minecraft.client.world.color.FoliageColorReloader;
import net.minecraft.client.world.color.GrassColorReloader;
import net.minecraft.client.world.color.ItemColors;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.EnderCrystalEntity;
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
import net.minecraft.item.SkullItem;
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
import net.minecraft.resource.manager.ReloadableResourceManager;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.resource.manager.SimpleReloadableResourceManager;
import net.minecraft.resource.pack.Pack;
import net.minecraft.resource.pack.PackType;
import net.minecraft.resource.pack.repository.DirectoryRepositorySource;
import net.minecraft.resource.pack.repository.PackRepository;
import net.minecraft.resource.pack.repository.UnopenedPack;
import net.minecraft.server.GameProfileCache;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.snooper.Snooper;
import net.minecraft.snooper.SnooperPopulator;
import net.minecraft.stat.PlayerStats;
import net.minecraft.tag.ItemTags;
import net.minecraft.text.Formatting;
import net.minecraft.text.KeyBindingText;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_22463526;
import net.minecraft.unmapped.C_25970914;
import net.minecraft.unmapped.C_26729904;
import net.minecraft.unmapped.C_43624480;
import net.minecraft.unmapped.C_46236334;
import net.minecraft.unmapped.C_46916402;
import net.minecraft.unmapped.C_56360206;
import net.minecraft.unmapped.C_63290426;
import net.minecraft.unmapped.C_67120990;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.unmapped.C_77704617;
import net.minecraft.unmapped.C_78821150;
import net.minecraft.unmapped.C_85689233;
import net.minecraft.unmapped.C_94984965;
import net.minecraft.util.BlockableEventLoop;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.datafix.DataFixes;
import net.minecraft.util.logging.UncaughtExceptionLogger;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.Difficulty;
import net.minecraft.world.EntityHitResult;
import net.minecraft.world.HitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.dimension.NetherDimension;
import net.minecraft.world.dimension.TheEndDimension;
import net.minecraft.world.storage.AnvilWorldStorageSource;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class Minecraft extends BlockableEventLoop<Runnable> implements SnooperPopulator, WindowCallbacks, ContainerEventHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final boolean IS_MAC = Utils.getOS() == Utils.OperatingSystem.MAC_OS_X;
    public static final Identifier DEFAULT_FONT_LOCATION = new Identifier("default");
    public static final Identifier ALT_FONT_LOCATION = new Identifier("alt");
    public static byte[] MEMORY_RESERVED_FOR_CRASH = new byte[10485760];
    private static int f_08985350 = -1;
    private final File resourcePacksDir;
    private final PropertyMap profileProperties;
    private final WindowOptions display;
    private ServerListEntry currentServerEntry;
    private TextureManager textureManager;
    private static Minecraft INSTANCE;
    private final DataFixer dfu;
    public ClientPlayerInteractionManager interactionManager;
    private C_77704617 screenManager;
    public Window window;
    private boolean crashed;
    private CrashReport crashReport;
    private boolean connectedToRealms;
    private final TickTimer timer = new TickTimer(20.0F, 0L);
    private final Snooper snooper = new Snooper("client", this, Utils.getTimeMillis());
    public ClientWorld world;
    public WorldRenderer worldRenderer;
    private EntityRenderDispatcher entityRenderDispatcher;
    private ItemRenderer itemRenderer;
    private ItemInHandRenderer itemInHandRenderer;
    public LocalClientPlayerEntity player;
    @Nullable
    private Entity camera;
    @Nullable
    public Entity targetEntity;
    public ParticleManager particleManager;
    private final SearchRegistry searchRegistry = new SearchRegistry();
    private final Session session;
    private boolean paused;
    private float pauseTickDelta;
    public TextRenderer textRenderer;
    @Nullable
    public Screen screen;
    public GameRenderer gameRenderer;
    public DebugRenderer debugRenderer;
    protected int attackCooldown;
    @Nullable
    private IntegratedServer server;
    private final AtomicReference<C_94984965> f_76806326 = new AtomicReference<>();
    public GameGui gui;
    public boolean skipGameRender;
    public HitResult crosshairTarget;
    public GameOptions options;
    private HotbarManager hotbarManager;
    public MouseHandler mouseHandler;
    public KeyboardHandler keyboardHandler;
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
    private int joinPlayerCounter;
    public final FrameTimeLogger frameTimeLogger = new FrameTimeLogger();
    private long f_42507907 = Utils.getTimeNanos();
    private final boolean is64Bit;
    private final boolean demo;
    @Nullable
    private Connection connection;
    private boolean isIntegratedServerRunning;
    private final C_78821150 profiler = new C_78821150(() -> this.timer.ticksThisFrame);
    private ReloadableResourceManager resourceManager;
    private final ResourcePacks resourcePacks;
    private final PackRepository<UnopenedResourcePack> packRepository;
    private LanguageManager languageManager;
    private BlockColors blockColors;
    private ItemColors itemColors;
    private RenderTarget renderTarget;
    private TextureAtlas blocksAtlas;
    private SoundManager soundManager;
    private MusicManager musicManager;
    private FontManager fontManager;
    private final MinecraftSessionService sessionService;
    private SkinManager skinManager;
    private final Thread thread = Thread.currentThread();
    private ModelManager modelManager;
    private BlockRenderDispatcher blockRenderer;
    private final ToastGui toasts;
    private final C_56360206 f_46043779 = new C_56360206(this);
    private volatile boolean running = true;
    public String fpsDebugInfo = "";
    public boolean smartCull = true;
    private long f_13023707;
    private int fpsCounter;
    private final Tutorial tutorial;
    private boolean focussed;
    private final Queue<Runnable> f_34849904 = Queues.newConcurrentLinkedQueue();
    private String openProfilerSection = "root";

    public Minecraft(RunArgs runArgs) {
        this.display = runArgs.display;
        INSTANCE = this;
        this.gameDir = runArgs.location.gameDir;
        this.assetsDir = runArgs.location.assetsDir;
        this.resourcePacksDir = runArgs.location.resourcePacksDir;
        this.gameVersion = runArgs.game.version;
        this.versionType = runArgs.game.versionType;
        this.profileProperties = runArgs.user.profileProperties;
        this.resourcePacks = new ResourcePacks(new File(this.gameDir, "server-resource-packs"), runArgs.location.getAssetIndex());
        this.packRepository = new PackRepository<>((string, bl, supplier, pack, packMetadataSection, position) -> {
            Supplier<Pack> supplier2;
            if (packMetadataSection.getFormat() < SharedConstants.m_66841122().getPackVersion()) {
                supplier2 = () -> new LegacyResourcePackAdapter((Pack)supplier.get(), LegacyResourcePackAdapter.PATCHES);
            } else {
                supplier2 = supplier;
            }

            return new UnopenedResourcePack(string, bl, supplier2, pack, packMetadataSection, position);
        });
        this.packRepository.addSource(this.resourcePacks);
        this.packRepository.addSource(new DirectoryRepositorySource(this.resourcePacksDir));
        this.proxy = runArgs.user.proxy == null ? Proxy.NO_PROXY : runArgs.user.proxy;
        this.sessionService = new YggdrasilAuthenticationService(this.proxy, UUID.randomUUID().toString()).createMinecraftSessionService();
        this.session = runArgs.user.session;
        LOGGER.info("Setting user: {}", this.session.getUsername());
        LOGGER.debug("(Session ID is {})", this.session.getSessionId());
        this.demo = runArgs.game.demo;
        this.is64Bit = checkIs64Bit();
        this.server = null;
        if (runArgs.server.ip != null) {
            this.startupServerAddress = runArgs.server.ip;
            this.startupServerPort = runArgs.server.port;
        }

        Bootstrap.init();
        Bootstrap.m_55361936();
        KeyBindingText.KEY_RESOLVER = KeyBinding::createNameSupplier;
        this.dfu = DataFixes.getDataFixer();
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
                        this.m_79405552(true);
                    } catch (OutOfMemoryError outOfMemoryError) {
                        this.cleanHeap();
                        this.openScreen(new OutOfMemoryScreen());
                        System.gc();
                    }
                }

                return;
            } catch (CrashException crashException) {
                this.populateCrashReport(crashException.getReport());
                this.cleanHeap();
                LOGGER.fatal("Reported exception thrown!", crashException);
                this.gameCrashed(crashException.getReport());
            } catch (Throwable throwable2) {
                CrashReport crashReport2 = this.populateCrashReport(new CrashReport("Unexpected error", throwable2));
                LOGGER.fatal("Unreported exception thrown!", throwable2);
                this.cleanHeap();
                this.gameCrashed(crashReport2);
            }
        } finally {
            this.shutdown();
        }
    }

    private void init() {
        this.options = new GameOptions(this, this.gameDir);
        this.hotbarManager = new HotbarManager(this.gameDir, this.dfu);
        this.initTimerHackThread();
        LOGGER.info("LWJGL Version: {}", GLX.getVersion());
        WindowOptions windowOptions = this.display;
        if (this.options.overrideHeight > 0 && this.options.overrideWidth > 0) {
            windowOptions = new WindowOptions(
                this.options.overrideWidth,
                this.options.overrideHeight,
                windowOptions.preferredVideoModeWidth,
                windowOptions.preferredVideoModeHeight,
                windowOptions.fullscreen
            );
        }

        LongSupplier longSupplier = GLX.initGlfw();
        if (longSupplier != null) {
            Utils.time = longSupplier;
        }

        this.screenManager = new C_77704617(this);
        this.window = this.screenManager.m_61158324(windowOptions, this.options.fullscreenResolution, "Minecraft " + SharedConstants.m_66841122().getName());
        this.onFocusChange(true);

        try {
            InputStream inputStream = this.getResourcePacks().getDefaultPack().getResource(PackType.CLIENT_RESOURCES, new Identifier("icons/icon_16x16.png"));
            InputStream inputStream2 = this.getResourcePacks().getDefaultPack().getResource(PackType.CLIENT_RESOURCES, new Identifier("icons/icon_32x32.png"));
            this.window.setIcon(inputStream, inputStream2);
        } catch (IOException iOException) {
            LOGGER.error("Couldn't set icon", iOException);
        }

        this.window.setMaxFps(this.options.fpsLimit);
        this.mouseHandler = new MouseHandler(this);
        this.mouseHandler.setup(this.window.getWindow());
        this.keyboardHandler = new KeyboardHandler(this);
        this.keyboardHandler.setup(this.window.getWindow());
        GLX.init();
        C_67120990.m_46012449(this.options.glDebugVerbosity, false);
        this.renderTarget = new RenderTarget(this.window.getWidth(), this.window.getHeight(), true, IS_MAC);
        this.renderTarget.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        this.resourceManager = new SimpleReloadableResourceManager(PackType.CLIENT_RESOURCES);
        this.languageManager = new LanguageManager(this.options.language);
        this.resourceManager.addListener(this.languageManager);
        this.options.loadResourcePacks(this.packRepository);
        this.reloadResources();
        this.textureManager = new TextureManager(this.resourceManager);
        this.resourceManager.addListener(this.textureManager);
        this.onFramebufferResize();
        this.openScreen(new C_43624480());
        this.m_37524083();
        this.skinManager = new SkinManager(this.textureManager, new File(this.assetsDir, "skins"), this.sessionService);
        this.worldStorageSource = new AnvilWorldStorageSource(this.gameDir.toPath().resolve("saves"), this.gameDir.toPath().resolve("backups"), this.dfu);
        this.soundManager = new SoundManager(this.resourceManager, this.options);
        this.resourceManager.addListener(this.soundManager);
        this.musicManager = new MusicManager(this);
        this.fontManager = new FontManager(this.textureManager, this.isUnicode());
        this.resourceManager.addListener(this.fontManager);
        this.textRenderer = this.fontManager.getFont(DEFAULT_FONT_LOCATION);
        if (this.options.language != null) {
            this.textRenderer.setBidirectional(this.languageManager.isBidirectional());
        }

        this.resourceManager.addListener(new GrassColorReloader());
        this.resourceManager.addListener(new FoliageColorReloader());
        this.window.setGlErrorSection("Startup");
        GlStateManager.enableBoundTexture();
        GlStateManager.shadeModel(7425);
        GlStateManager.clearDepth(1.0);
        GlStateManager.enableDepth();
        GlStateManager.depthFunc(515);
        GlStateManager.enableAlphaFunc();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.setCullFace(GlStateManager.CullFace.BACK);
        GlStateManager.matrixMode(5889);
        GlStateManager.loadIdentity();
        GlStateManager.matrixMode(5888);
        this.window.setGlErrorSection("Post startup");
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
        this.entityRenderDispatcher = new EntityRenderDispatcher(this.textureManager, this.itemRenderer, this.resourceManager);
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
        GlStateManager.viewport(0, 0, this.window.getWidth(), this.window.getHeight());
        this.particleManager = new ParticleManager(this.world, this.textureManager);
        this.gui = new GameGui(this);
        if (this.startupServerAddress != null) {
            this.openScreen(new ConnectScreen(new TitleScreen(), this, this.startupServerAddress, this.startupServerPort));
        } else {
            this.openScreen(new TitleScreen());
        }

        this.debugRenderer = new DebugRenderer(this);
        GLX.setErrorCallback(this::m_35961997);
        if (this.options.fullscreen && !this.window.isFullscreen()) {
            this.window.toggleFullscreen();
            this.options.fullscreen = this.window.isFullscreen();
        }

        this.window.setVsync(this.options.vsync);
        this.window.setDefaultGlErrorCallback();
        this.worldRenderer.loadEntityOutline();
        if (SharedConstants.isDevelopment) {
            this.m_09234973();
        }
    }

    private void initSearchRegistry() {
        C_22463526<ItemStack> c_22463526 = new C_22463526<>(
            itemStack -> itemStack.getTooltip(null, TooltipFlag.Default.NORMAL)
                .stream()
                .map(text -> Formatting.strip(text.getString()).trim())
                .filter(string -> !string.isEmpty()),
            itemStack -> Stream.of(Registry.ITEM.getKey(itemStack.getItem()))
        );
        ReloadableIdSearchTree<ItemStack> reloadableIdSearchTree = new ReloadableIdSearchTree<>(
            itemStack -> ItemTags.getAll().getMatching(itemStack.getItem()).stream()
        );
        DefaultedList<ItemStack> defaultedList = DefaultedList.ofNull();

        for (Item item : Registry.ITEM) {
            item.addToCreativeMenu(CreativeModeTab.SEARCH, defaultedList);
        }

        defaultedList.forEach(itemStack -> {
            c_22463526.add(itemStack);
            reloadableIdSearchTree.add(itemStack);
        });
        C_22463526<RecipeCollection> c_224635262 = new C_22463526<>(
            recipeCollection -> recipeCollection.getRecipes()
                .stream()
                .flatMap(recipe -> recipe.getResult().getTooltip(null, TooltipFlag.Default.NORMAL).stream())
                .map(text -> Formatting.strip(text.getString()).trim())
                .filter(string -> !string.isEmpty()),
            recipeCollection -> recipeCollection.getRecipes().stream().map(recipe -> Registry.ITEM.getKey(recipe.getResult().getItem()))
        );
        this.searchRegistry.register(SearchRegistry.CREATIVE_NAMES, c_22463526);
        this.searchRegistry.register(SearchRegistry.f_61090001, reloadableIdSearchTree);
        this.searchRegistry.register(SearchRegistry.RECIPE_COLLECTIONS, c_224635262);
    }

    private void m_35961997(int i, long l) {
        this.options.vsync = false;
        this.options.save();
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
        thread.setUncaughtExceptionHandler(new UncaughtExceptionLogger(LOGGER));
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
        return this.options.forceUnicodeFont;
    }

    public void reloadResources() {
        this.packRepository.reload();
        List<Pack> list = this.packRepository.getSelected().stream().map(UnopenedPack::build).collect(Collectors.toList());
        if (this.server != null) {
            this.server.reloadResources();
        }

        try {
            this.resourceManager.reload(list);
        } catch (RuntimeException runtimeException) {
            LOGGER.info("Caught error stitching, removing all assigned resourcepacks", runtimeException);
            this.packRepository.select(Collections.emptyList());
            List<Pack> list2 = this.packRepository.getSelected().stream().map(UnopenedPack::build).collect(Collectors.toList());
            this.resourceManager.reload(list2);
            this.options.resourcePacks.clear();
            this.options.incompatibleResourcePacks.clear();
            this.options.save();
        }

        this.languageManager.reload(list);
        if (this.worldRenderer != null) {
            this.worldRenderer.reload();
        }
    }

    private void m_09234973() {
        boolean bl = false;
        BlockModelShaper blockModelShaper = this.getBlockRenderDispatcher().getModelShaper();
        BakedModel bakedModel = blockModelShaper.getManager().getMissingModel();

        for (Block block : Registry.BLOCK) {
            for (BlockState blockState : block.stateDefinition().all()) {
                if (blockState.getRenderType() == RenderType.MODEL) {
                    BakedModel bakedModel2 = blockModelShaper.getModel(blockState);
                    if (bakedModel2 == bakedModel) {
                        LOGGER.debug("Missing model for: {}", blockState);
                        bl = true;
                    }
                }
            }
        }

        TextureAtlasSprite textureAtlasSprite = bakedModel.getParticleIcon();

        for (Block block2 : Registry.BLOCK) {
            for (BlockState blockState2 : block2.stateDefinition().all()) {
                TextureAtlasSprite textureAtlasSprite2 = blockModelShaper.getParticleIcon(blockState2);
                if (!blockState2.isAir() && textureAtlasSprite2 == textureAtlasSprite) {
                    LOGGER.debug("Missing particle icon for: {}", blockState2);
                    bl = true;
                }
            }
        }

        DefaultedList<ItemStack> defaultedList = DefaultedList.ofNull();

        for (Item item : Registry.ITEM) {
            defaultedList.clear();
            item.addToCreativeMenu(CreativeModeTab.SEARCH, defaultedList);

            for (ItemStack itemStack : defaultedList) {
                String string = new TranslatableText(itemStack.getTranslationKey()).getString();
                if (string.toLowerCase(Locale.ROOT).equals(string)) {
                    LOGGER.debug("Missing translation for: {} {} {}", itemStack, itemStack.getTranslationKey(), itemStack.getItem());
                    bl = true;
                }
            }
        }

        bl |= C_46236334.m_00453105();
        if (bl) {
            throw new IllegalStateException("Your game data is foobar, fix the errors above!");
        }
    }

    private void m_37524083() {
        this.window.setupGuiState(IS_MAC);
        this.screen.render(0, 0, 0.0F);
        this.onFullscreenChange(false);
    }

    public void draw(int i, int j, int k, int l, int m, int n, int o, int p, int q, int r) {
        BufferBuilder bufferBuilder = Tessellator.getInstance().getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        float f = 0.00390625F;
        float g = 0.00390625F;
        bufferBuilder.vertex(i, j + n, 0.0).texture(k * 0.00390625F, (l + n) * 0.00390625F).color(o, p, q, r).nextVertex();
        bufferBuilder.vertex(i + m, j + n, 0.0).texture((k + m) * 0.00390625F, (l + n) * 0.00390625F).color(o, p, q, r).nextVertex();
        bufferBuilder.vertex(i + m, j, 0.0).texture((k + m) * 0.00390625F, l * 0.00390625F).color(o, p, q, r).nextVertex();
        bufferBuilder.vertex(i, j, 0.0).texture(k * 0.00390625F, l * 0.00390625F).color(o, p, q, r).nextVertex();
        Tessellator.getInstance().end();
    }

    public WorldStorageSource getWorldStorageSource() {
        return this.worldStorageSource;
    }

    @Nullable
    @Override
    public GuiEventListener getFocused() {
        return this.screen;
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
            this.mouseHandler.releaseMouse();
            KeyBinding.releaseAll();
            screen.init(this, this.window.getGuiScaledWidth(), this.window.getGuiScaledHeight());
            this.skipGameRender = false;
        } else {
            this.soundManager.resume();
            this.mouseHandler.grabMouse();
        }
    }

    public void shutdown() {
        try {
            LOGGER.info("Stopping!");

            try {
                if (this.world != null) {
                    this.world.disconnect();
                }

                this.setWorld(null);
            } catch (Throwable var5) {
            }

            if (this.screen != null) {
                this.screen.removed();
            }

            this.blocksAtlas.clear();
            this.textRenderer.close();
            this.gameRenderer.close();
            this.worldRenderer.close();
            this.soundManager.close();
        } finally {
            this.screenManager.close();
            this.window.close();
            Utils.time = System::nanoTime;
            if (!this.crashed) {
                System.exit(0);
            }
        }

        System.gc();
    }

    private void m_79405552(boolean bl) {
        this.window.setGlErrorSection("Pre render");
        long l = Utils.getTimeNanos();
        this.profiler.start();
        if (GLX.shouldWindowClose(this.window)) {
            this.stop();
        }

        Runnable runnable;
        while ((runnable = this.f_34849904.poll()) != null) {
            runnable.run();
        }

        if (bl) {
            this.timer.advance(Utils.getTimeMillis());
            this.profiler.push("scheduledExecutables");
            this.runAllTasks();
            this.profiler.pop();
        }

        long m = Utils.getTimeNanos();
        this.profiler.push("tick");
        if (bl) {
            for (int i = 0; i < Math.min(10, this.timer.ticksThisFrame); i++) {
                this.tick();
            }
        }

        this.mouseHandler.turnPlayer();
        this.window.setGlErrorSection("Render");
        GLX.m_02537969();
        long n = Utils.getTimeNanos() - m;
        this.profiler.swap("sound");
        this.soundManager.updateListener(this.player, this.timer.partialTick);
        this.profiler.pop();
        this.profiler.push("render");
        GlStateManager.pushMatrix();
        GlStateManager.clear(16640, IS_MAC);
        this.renderTarget.bindWrite(true);
        this.profiler.push("display");
        GlStateManager.enableBoundTexture();
        this.profiler.pop();
        if (!this.skipGameRender) {
            this.profiler.swap("gameRenderer");
            this.gameRenderer.render(this.paused ? this.pauseTickDelta : this.timer.partialTick, l, bl);
            this.profiler.swap("toasts");
            this.toasts.render();
            this.profiler.pop();
        }

        this.profiler.stop();
        if (this.options.debugEnabled && this.options.debugProfilerEnabled && !this.options.hideGui) {
            this.profiler.m_84934006().m_46542442();
            this.renderProfilerChart();
        } else {
            this.profiler.m_84934006().m_56379009();
        }

        this.renderTarget.unbindWrite();
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        this.renderTarget.draw(this.window.getWidth(), this.window.getHeight());
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        this.gameRenderer.renderStreamOverlay(this.timer.partialTick);
        GlStateManager.popMatrix();
        this.profiler.start();
        this.onFullscreenChange(true);
        Thread.yield();
        this.window.setGlErrorSection("Post render");
        this.fpsCounter++;
        boolean bl2 = this.isSingleplayer() && this.screen != null && this.screen.shouldPauseGame() && !this.server.isPublished();
        if (this.paused != bl2) {
            if (this.paused) {
                this.pauseTickDelta = this.timer.partialTick;
            } else {
                this.timer.partialTick = this.pauseTickDelta;
            }

            this.paused = bl2;
        }

        long o = Utils.getTimeNanos();
        this.frameTimeLogger.log(o - this.f_42507907);
        this.f_42507907 = o;

        while (Utils.getTimeMillis() >= this.f_13023707 + 1000L) {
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
                GLX.m_14995630() ? " vbo" : ""
            );
            RenderChunk.updateCounter = 0;
            this.f_13023707 += 1000L;
            this.fpsCounter = 0;
            this.snooper.populate();
            if (!this.snooper.isInitialized()) {
                this.snooper.init();
            }
        }

        this.profiler.stop();
    }

    @Override
    public void onFullscreenChange(boolean bl) {
        this.profiler.push("display_update");
        this.window.updateDisplay(this.options.fullscreen);
        this.profiler.pop();
        if (bl && this.isMaxFpsUnderFramerateLimitOption()) {
            this.profiler.push("fpslimit_wait");
            this.window.waitFpsLimit();
            this.profiler.pop();
        }
    }

    @Override
    public void onFramebufferResize() {
        int i = this.window.calculateScale(this.options.guiScale, this.isUnicode());
        this.window.m_12091137(i);
        if (this.screen != null) {
            this.screen.resize(this, this.window.getGuiScaledWidth(), this.window.getGuiScaledHeight());
        }

        RenderTarget renderTarget = this.getRenderTarget();
        if (renderTarget != null) {
            renderTarget.resize(this.window.getWidth(), this.window.getHeight(), IS_MAC);
        }

        if (this.gameRenderer != null) {
            this.gameRenderer.onResolutionChanged(this.window.getWidth(), this.window.getHeight());
        }

        if (this.mouseHandler != null) {
            this.mouseHandler.setIgnoreFirstMove();
        }
    }

    private int getMaxFps() {
        return this.world == null && this.screen != null ? 60 : this.window.getMaxFps();
    }

    private boolean isMaxFpsUnderFramerateLimitOption() {
        return this.getMaxFps() < GameOptions.Option.FRAMERATE_LIMIT.getMax();
    }

    public void cleanHeap() {
        try {
            MEMORY_RESERVED_FOR_CRASH = new byte[0];
            this.worldRenderer.releaseGlLists();
        } catch (Throwable var3) {
        }

        try {
            System.gc();
            if (this.isSingleplayer()) {
                this.server.stop(true);
            }

            this.setWorld(null, new GenericDirtMessageScreen(I18n.translate("menu.savingLevel")));
        } catch (Throwable var2) {
        }

        System.gc();
    }

    void selectProfilerChartSection(int i) {
        C_63290426 c_63290426 = this.profiler.m_84934006().m_31863081();
        List<C_85689233> list = c_63290426.m_83593755(this.openProfilerSection);
        if (!list.isEmpty()) {
            C_85689233 c_85689233 = list.remove(0);
            if (i == 0) {
                if (!c_85689233.f_40174212.isEmpty()) {
                    int j = this.openProfilerSection.lastIndexOf(46);
                    if (j >= 0) {
                        this.openProfilerSection = this.openProfilerSection.substring(0, j);
                    }
                }
            } else if (--i < list.size() && !"unspecified".equals(list.get(i).f_40174212)) {
                if (!this.openProfilerSection.isEmpty()) {
                    this.openProfilerSection = this.openProfilerSection + ".";
                }

                this.openProfilerSection = this.openProfilerSection + list.get(i).f_40174212;
            }
        }
    }

    private void renderProfilerChart() {
        if (this.profiler.m_84934006().m_65203176()) {
            C_63290426 c_63290426 = this.profiler.m_84934006().m_31863081();
            List<C_85689233> list = c_63290426.m_83593755(this.openProfilerSection);
            C_85689233 c_85689233 = list.remove(0);
            GlStateManager.clear(256, IS_MAC);
            GlStateManager.matrixMode(5889);
            GlStateManager.enableColorMaterial();
            GlStateManager.loadIdentity();
            GlStateManager.ortho(0.0, this.window.getWidth(), this.window.getHeight(), 0.0, 1000.0, 3000.0);
            GlStateManager.matrixMode(5888);
            GlStateManager.loadIdentity();
            GlStateManager.translate(0.0F, 0.0F, -2000.0F);
            GlStateManager.lineWidth(1.0F);
            GlStateManager.disableBoundTexture();
            Tessellator tessellator = Tessellator.getInstance();
            BufferBuilder bufferBuilder = tessellator.getBuffer();
            int i = 160;
            int j = this.window.getWidth() - 160 - 10;
            int k = this.window.getHeight() - 320;
            GlStateManager.enableBlend();
            bufferBuilder.begin(7, DefaultVertexFormat.POSITION_COLOR);
            bufferBuilder.vertex(j - 176.0F, k - 96.0F - 16.0F, 0.0).color(200, 0, 0, 0).nextVertex();
            bufferBuilder.vertex(j - 176.0F, k + 320, 0.0).color(200, 0, 0, 0).nextVertex();
            bufferBuilder.vertex(j + 176.0F, k + 320, 0.0).color(200, 0, 0, 0).nextVertex();
            bufferBuilder.vertex(j + 176.0F, k - 96.0F - 16.0F, 0.0).color(200, 0, 0, 0).nextVertex();
            tessellator.end();
            GlStateManager.disableBlend();
            double d = 0.0;

            for (int l = 0; l < list.size(); l++) {
                C_85689233 c_856892332 = list.get(l);
                int m = MathHelper.floor(c_856892332.f_72924365 / 4.0) + 1;
                bufferBuilder.begin(6, DefaultVertexFormat.POSITION_COLOR);
                int n = c_856892332.m_63772912();
                int o = n >> 16 & 0xFF;
                int p = n >> 8 & 0xFF;
                int q = n & 0xFF;
                bufferBuilder.vertex(j, k, 0.0).color(o, p, q, 255).nextVertex();

                for (int r = m; r >= 0; r--) {
                    float f = (float)((d + c_856892332.f_72924365 * r / m) * (float) (Math.PI * 2) / 100.0);
                    float g = MathHelper.sin(f) * 160.0F;
                    float h = MathHelper.cos(f) * 160.0F * 0.5F;
                    bufferBuilder.vertex(j + g, k - h, 0.0).color(o, p, q, 255).nextVertex();
                }

                tessellator.end();
                bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);

                for (int s = m; s >= 0; s--) {
                    float t = (float)((d + c_856892332.f_72924365 * s / m) * (float) (Math.PI * 2) / 100.0);
                    float u = MathHelper.sin(t) * 160.0F;
                    float v = MathHelper.cos(t) * 160.0F * 0.5F;
                    bufferBuilder.vertex(j + u, k - v, 0.0).color(o >> 1, p >> 1, q >> 1, 255).nextVertex();
                    bufferBuilder.vertex(j + u, k - v + 10.0F, 0.0).color(o >> 1, p >> 1, q >> 1, 255).nextVertex();
                }

                tessellator.end();
                d += c_856892332.f_72924365;
            }

            DecimalFormat decimalFormat = new DecimalFormat("##0.00");
            decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT));
            GlStateManager.enableBoundTexture();
            String string = "";
            if (!"unspecified".equals(c_85689233.f_40174212)) {
                string = string + "[0] ";
            }

            if (c_85689233.f_40174212.isEmpty()) {
                string = string + "ROOT ";
            } else {
                string = string + c_85689233.f_40174212 + ' ';
            }

            int w = 16777215;
            this.textRenderer.drawWithShadow(string, j - 160, k - 80 - 16, 16777215);
            string = decimalFormat.format(c_85689233.f_35958236) + "%";
            this.textRenderer.drawWithShadow(string, j + 160 - this.textRenderer.getWidth(string), k - 80 - 16, 16777215);

            for (int x = 0; x < list.size(); x++) {
                C_85689233 c_856892333 = list.get(x);
                StringBuilder stringBuilder = new StringBuilder();
                if ("unspecified".equals(c_856892333.f_40174212)) {
                    stringBuilder.append("[?] ");
                } else {
                    stringBuilder.append("[").append(x + 1).append("] ");
                }

                String string2 = stringBuilder.append(c_856892333.f_40174212).toString();
                this.textRenderer.drawWithShadow(string2, j - 160, k + 80 + x * 8 + 20, c_856892333.m_63772912());
                string2 = decimalFormat.format(c_856892333.f_72924365) + "%";
                this.textRenderer.drawWithShadow(string2, j + 160 - 50 - this.textRenderer.getWidth(string2), k + 80 + x * 8 + 20, c_856892333.m_63772912());
                string2 = decimalFormat.format(c_856892333.f_35958236) + "%";
                this.textRenderer.drawWithShadow(string2, j + 160 - this.textRenderer.getWidth(string2), k + 80 + x * 8 + 20, c_856892333.m_63772912());
            }
        }
    }

    public void stop() {
        this.running = false;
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
            if (bl && this.crosshairTarget != null && this.crosshairTarget.getType() == HitResult.Type.BLOCK) {
                BlockHitResult blockHitResult = (BlockHitResult)this.crosshairTarget;
                BlockPos blockPos = blockHitResult.getPos();
                if (!this.world.getBlockState(blockPos).isAir()) {
                    Direction direction = blockHitResult.getFace();
                    if (this.interactionManager.tickBlockMining(blockPos, direction)) {
                        this.particleManager.addBlockMiningParticles(blockPos, direction);
                        this.player.swingArm(InteractionHand.MAIN_HAND);
                    }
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
                switch (this.crosshairTarget.getType()) {
                    case ENTITY:
                        this.interactionManager.attackEntity(this.player, ((EntityHitResult)this.crosshairTarget).getEntity());
                        break;
                    case BLOCK:
                        BlockHitResult blockHitResult = (BlockHitResult)this.crosshairTarget;
                        BlockPos blockPos = blockHitResult.getPos();
                        if (!this.world.getBlockState(blockPos).isAir()) {
                            this.interactionManager.startMiningBlock(blockPos, blockHitResult.getFace());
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
                        switch (this.crosshairTarget.getType()) {
                            case ENTITY:
                                EntityHitResult entityHitResult = (EntityHitResult)this.crosshairTarget;
                                Entity entity = entityHitResult.getEntity();
                                if (this.interactionManager.interactEntityAt(this.player, entity, entityHitResult, interactionHand)
                                    == InteractionResult.SUCCESS) {
                                    return;
                                }

                                if (this.interactionManager.interactEntity(this.player, entity, interactionHand) == InteractionResult.SUCCESS) {
                                    return;
                                }
                                break;
                            case BLOCK:
                                BlockHitResult blockHitResult = (BlockHitResult)this.crosshairTarget;
                                int i = itemStack.getSize();
                                InteractionResult interactionResult = this.interactionManager
                                    .useBlock(this.player, this.world, interactionHand, blockHitResult);
                                if (interactionResult == InteractionResult.SUCCESS) {
                                    this.player.swingArm(interactionHand);
                                    if (!itemStack.isEmpty() && (itemStack.getSize() != i || this.interactionManager.hasCreativeInventory())) {
                                        this.gameRenderer.itemInHandRenderer.onItemUsed(interactionHand);
                                    }

                                    return;
                                }

                                if (interactionResult == InteractionResult.FAIL) {
                                    return;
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
            Screen.wrapScreenError(() -> this.screen.tick(), "Ticking screen", this.screen.getClass().getCanonicalName());
        }

        if (!this.options.debugEnabled) {
            this.gui.m_05966955();
        }

        if (this.screen == null || this.screen.passEvents) {
            this.profiler.swap("GLFW events");
            GLX.m_02537969();
            this.handleKeyBindings();
            if (this.attackCooldown > 0) {
                this.attackCooldown--;
            }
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
                    this.world.tick(() -> true);
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.of(throwable, "Exception in world tick");
                    if (this.world == null) {
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Affected level");
                        crashReportCategory.add("Problem", "Level is null!");
                    } else {
                        this.world.populateCrashReport(crashReport);
                    }

                    throw new CrashException(crashReport);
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

        this.profiler.swap("keyboard");
        this.keyboardHandler.tick();
        this.profiler.pop();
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

        this.handleMouseDown(this.screen == null && this.options.attackKey.isPressed() && this.mouseHandler.isMouseGrabbed());
    }

    public void startGame(String string, String string2, @Nullable WorldSettings worldSettings) {
        this.setWorld(null);
        System.gc();
        WorldStorage worldStorage = this.worldStorageSource.get(string, null);
        WorldData worldData = worldStorage.loadData();
        if (worldData == null && worldSettings != null) {
            worldData = new WorldData(worldSettings, string);
            worldStorage.saveData(worldData);
        }

        if (worldSettings == null) {
            worldSettings = new WorldSettings(worldData);
        }

        this.f_76806326.set(null);

        try {
            YggdrasilAuthenticationService yggdrasilAuthenticationService = new YggdrasilAuthenticationService(this.proxy, UUID.randomUUID().toString());
            MinecraftSessionService minecraftSessionService = yggdrasilAuthenticationService.createMinecraftSessionService();
            GameProfileRepository gameProfileRepository = yggdrasilAuthenticationService.createProfileRepository();
            GameProfileCache gameProfileCache = new GameProfileCache(gameProfileRepository, new File(this.gameDir, MinecraftServer.USER_CACHE_FILE.getName()));
            SkullBlockEntity.setPlayerCache(gameProfileCache);
            SkullBlockEntity.setSessionService(minecraftSessionService);
            GameProfileCache.setOnlineMode(false);
            this.server = new IntegratedServer(
                this, string, string2, worldSettings, yggdrasilAuthenticationService, minecraftSessionService, gameProfileRepository, gameProfileCache, i -> {
                    C_94984965 c_94984965 = new C_94984965(i + 0);
                    c_94984965.m_31723376();
                    this.f_76806326.set(c_94984965);
                    return new C_25970914(c_94984965, this.f_34849904::add);
                }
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

        while (this.f_76806326.get() == null) {
            Thread.yield();
        }

        C_26729904 c_26729904 = new C_26729904(this.f_76806326.get());
        this.openScreen(c_26729904);

        while (!this.server.isLoading()) {
            c_26729904.tick();
            this.m_79405552(false);

            try {
                Thread.sleep(16L);
            } catch (InterruptedException var10) {
            }

            if (this.crashed && this.crashReport != null) {
                this.gameCrashed(this.crashReport);
                return;
            }
        }

        SocketAddress socketAddress = this.server.getConnection().bindLocal();
        Connection connection = Connection.connectLocal(socketAddress);
        connection.setListener(new ClientLoginNetworkHandler(connection, this, null, text -> {}));
        connection.send(new HandshakeC2SPacket(socketAddress.toString(), 0, NetworkProtocol.LOGIN));
        connection.send(new HelloC2SPacket(this.getSession().getProfile()));
        this.connection = connection;
    }

    public void setWorld(@Nullable ClientWorld clientWorld) {
        ProgressScreen progressScreen = new ProgressScreen();
        if (clientWorld != null) {
            progressScreen.progressStartNoAbort(new TranslatableText("connect.joining"));
        }

        this.setWorld(clientWorld, progressScreen);
    }

    public void setWorld(@Nullable ClientWorld clientWorld, Screen screen) {
        IntegratedServer integratedServer = this.server;
        if (clientWorld == null) {
            ClientPlayNetworkHandler clientPlayNetworkHandler = this.getNetworkHandler();
            if (clientPlayNetworkHandler != null) {
                this.tasks.clear();
                clientPlayNetworkHandler.closeWorld();
            }

            this.server = null;
            this.gameRenderer.clearState();
            this.interactionManager = null;
            NarratorChatListener.INSTANCE.clear();
        }

        this.musicManager.stopPlaying();
        this.soundManager.stop();
        this.camera = null;
        this.connection = null;
        this.openScreen(screen);
        this.m_79405552(false);
        if (clientWorld == null && this.world != null) {
            if (integratedServer != null) {
                while (!integratedServer.m_40208563()) {
                    this.m_79405552(false);
                }
            }

            this.resourcePacks.removeServerPack();
            this.gui.resetPlayerTabOverlay();
            this.setCurrentServerEntry(null);
            this.isIntegratedServerRunning = false;
            this.f_46043779.m_87511964();
        }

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
                this.player = this.interactionManager.createPlayer(clientWorld, new PlayerStats(), new ClientRecipeBook(clientWorld.getCraftingManager()));
                this.interactionManager.initPlayer(this.player);
                if (this.server != null) {
                    this.server.setLocalPlayerUuid(this.player.getUuid());
                }
            }

            this.player.resetPos();
            clientWorld.addEntity(this.player);
            this.player.input = new KeyboardInput(this.options);
            this.interactionManager.adjustPlayer(this.player);
            this.camera = this.player;
        } else {
            this.player = null;
        }

        System.gc();
    }

    public void respawnPlayer(DimensionType dimensionType) {
        this.world.resetSpawnPoint();
        this.world.unloadEntities();
        int i = 0;
        String string = null;
        if (this.player != null) {
            i = this.player.getNetworkId();
            this.world.removeEntity(this.player);
            string = this.player.getServerBrand();
        }

        this.camera = null;
        LocalClientPlayerEntity localClientPlayerEntity = this.player;
        this.player = this.interactionManager
            .createPlayer(
                this.world,
                this.player == null ? new PlayerStats() : this.player.getStats(),
                this.player == null ? new ClientRecipeBook(new CraftingManager()) : this.player.getRecipeBook()
            );
        this.player.getSyncedData().update(localClientPlayerEntity.getSyncedData().getAll());
        this.player.dimension = dimensionType;
        this.camera = this.player;
        this.player.resetPos();
        this.player.setServerBrand(string);
        this.world.addEntity(this.player);
        this.interactionManager.initPlayer(this.player);
        this.player.input = new KeyboardInput(this.options);
        this.player.setNetworkId(i);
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
        if (this.crosshairTarget != null && this.crosshairTarget.getType() != HitResult.Type.MISS) {
            boolean bl = this.player.abilities.creativeMode;
            BlockEntity blockEntity = null;
            HitResult.Type type = this.crosshairTarget.getType();
            ItemStack itemStack;
            if (type == HitResult.Type.BLOCK) {
                BlockPos blockPos = ((BlockHitResult)this.crosshairTarget).getPos();
                BlockState blockState = this.world.getBlockState(blockPos);
                Block block = blockState.getBlock();
                if (blockState.isAir()) {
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
                if (type != HitResult.Type.ENTITY || !bl) {
                    return;
                }

                Entity entity = ((EntityHitResult)this.crosshairTarget).getEntity();
                if (entity instanceof PaintingEntity) {
                    itemStack = new ItemStack(Items.PAINTING);
                } else if (entity instanceof LeadKnotEntity) {
                    itemStack = new ItemStack(Items.LEAD);
                } else if (entity instanceof ItemFrameEntity) {
                    ItemFrameEntity itemFrameEntity = (ItemFrameEntity)entity;
                    ItemStack itemStack4 = itemFrameEntity.getDisplayItem();
                    if (itemStack4.isEmpty()) {
                        itemStack = new ItemStack(Items.ITEM_FRAME);
                    } else {
                        itemStack = itemStack4.copy();
                    }
                } else if (entity instanceof MinecartEntity) {
                    MinecartEntity minecartEntity = (MinecartEntity)entity;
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
                } else if (entity instanceof BoatEntity) {
                    itemStack = new ItemStack(((BoatEntity)entity).asItem());
                } else if (entity instanceof ArmorStandEntity) {
                    itemStack = new ItemStack(Items.ARMOR_STAND);
                } else if (entity instanceof EnderCrystalEntity) {
                    itemStack = new ItemStack(Items.END_CRYSTAL);
                } else {
                    SpawnEggItem spawnEggItem = SpawnEggItem.byType(entity.getType());
                    if (spawnEggItem == null) {
                        return;
                    }

                    itemStack = new ItemStack(spawnEggItem);
                }
            }

            if (itemStack.isEmpty()) {
                String string = "";
                if (type == HitResult.Type.BLOCK) {
                    string = Registry.BLOCK.getKey(this.world.getBlockState(((BlockHitResult)this.crosshairTarget).getPos()).getBlock()).toString();
                } else if (type == HitResult.Type.ENTITY) {
                    string = Registry.ENTITY_TYPE.getKey(((EntityHitResult)this.crosshairTarget).getEntity().getType()).toString();
                }

                LOGGER.warn("Picking on: [{}] {} gave null item", type, string);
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
        if (itemStack.getItem() instanceof SkullItem && nbtCompound.contains("Owner")) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Owner");
            itemStack.getOrCreateNbt().put("SkullOwner", nbtCompound2);
            return itemStack;
        } else {
            itemStack.addToNbt("BlockEntityTag", nbtCompound);
            NbtCompound nbtCompound3 = new NbtCompound();
            NbtList nbtList = new NbtList();
            nbtList.add(new NbtString("\"(+NBT)\""));
            nbtCompound3.put("Lore", nbtList);
            itemStack.addToNbt("display", nbtCompound3);
            return itemStack;
        }
    }

    public CrashReport populateCrashReport(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = crashReport.getSystemDetails();
        crashReportCategory.add("Launched Version", () -> this.gameVersion);
        crashReportCategory.add("LWJGL", GLX::getVersion);
        crashReportCategory.add("OpenGL", GLX::getCurrentContextVersion);
        crashReportCategory.add("GL Caps", GLX::getStatusMessage);
        crashReportCategory.add("Using VBOs", () -> "Yes");
        crashReportCategory.add(
            "Is Modded",
            () -> {
                String string = ClientBrandRetriever.getClientModName();
                if (!"vanilla".equals(string)) {
                    return "Definitely; Client brand changed to '" + string + "'";
                } else {
                    return Minecraft.class.getSigners() == null
                        ? "Very likely; Jar signature invalidated"
                        : "Probably not. Jar signature remains and client brand is untouched.";
                }
            }
        );
        crashReportCategory.add("Type", "Client (map_client.txt)");
        crashReportCategory.add("Resource Packs", () -> {
            StringBuilder stringBuilder = new StringBuilder();

            for (String string : this.options.resourcePacks) {
                if (stringBuilder.length() > 0) {
                    stringBuilder.append(", ");
                }

                stringBuilder.append(string);
                if (this.options.incompatibleResourcePacks.contains(string)) {
                    stringBuilder.append(" (incompatible)");
                }
            }

            return stringBuilder.toString();
        });
        crashReportCategory.add("Current Language", () -> this.languageManager.getLanguage().toString());
        crashReportCategory.add("CPU", GLX::m_24812603);
        if (this.world != null) {
            this.world.populateCrashReport(crashReport);
        }

        return crashReport;
    }

    public static Minecraft getInstance() {
        return INSTANCE;
    }

    public CompletableFuture<Object> reloadResourcesAsync() {
        return this.submitAsync(this::reloadResources);
    }

    @Override
    public void populateSnooper(Snooper snooper) {
        snooper.putDynamic("fps", currentFps);
        snooper.putDynamic("vsync_enabled", this.options.vsync);
        int i = GLX.getRefreshRateOfMonitor(this.window);
        snooper.putDynamic("display_frequency", i);
        snooper.putDynamic("display_type", this.window.isFullscreen() ? "fullscreen" : "windowed");
        snooper.putDynamic("run_time", (Utils.getTimeMillis() - snooper.getInitTime()) / 60L * 1000L);
        snooper.putDynamic("current_action", this.getCurrentAction());
        snooper.putDynamic("language", this.options.language == null ? "en_us" : this.options.language);
        String string = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN ? "little" : "big";
        snooper.putDynamic("endianness", string);
        snooper.putDynamic("subtitles", this.options.showSubtitles);
        snooper.putDynamic("touch", this.options.touchscreen ? "touch" : "mouse");
        int j = 0;

        for (UnopenedResourcePack unopenedResourcePack : this.packRepository.getSelected()) {
            if (!unopenedResourcePack.isRequired() && !unopenedResourcePack.isFixed()) {
                snooper.putDynamic("resource_pack[" + j++ + "]", unopenedResourcePack.getId());
            }
        }

        snooper.putDynamic("resource_packs", j);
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

    public static int getMaxTextureSize() {
        if (f_08985350 == -1) {
            for (int i = 16384; i > 0; i >>= 1) {
                GlStateManager.texImage2D(32868, 0, 6408, i, i, 0, 6408, 5121, null);
                int j = GlStateManager.getTexLevelParam(32868, 0, 4096);
                if (j != 0) {
                    f_08985350 = i;
                    return i;
                }
            }
        }

        return f_08985350;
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

    public Snooper getSnooper() {
        return this.snooper;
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

    public PackRepository<UnopenedResourcePack> getPackRepository() {
        return this.packRepository;
    }

    public ResourcePacks getResourcePacks() {
        return this.resourcePacks;
    }

    public File m_48041393() {
        return this.resourcePacksDir;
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
        } else if (this.player == null) {
            return MusicManager.Music.MENU;
        } else if (this.player.world.dimension instanceof NetherDimension) {
            return MusicManager.Music.NETHER;
        } else if (this.player.world.dimension instanceof TheEndDimension) {
            return this.gui.getBossEventOverlay().hasMusic() ? MusicManager.Music.END_BOSS : MusicManager.Music.END;
        } else {
            Biome.BiomeCategory biomeCategory = this.player.world.getBiome(new BlockPos(this.player.x, this.player.y, this.player.z)).getBiomeCategory();
            if (!this.musicManager.isPlaying(MusicManager.Music.UNDER_WATER)
                && (
                    !this.player.isSubmergedInWater()
                        || this.musicManager.isPlaying(MusicManager.Music.GAME)
                        || biomeCategory != Biome.BiomeCategory.OCEAN && biomeCategory != Biome.BiomeCategory.RIVER
                )) {
                return this.player.abilities.creativeMode && this.player.abilities.canFly ? MusicManager.Music.CREATIVE : MusicManager.Music.GAME;
            } else {
                return MusicManager.Music.UNDER_WATER;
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

    @Override
    public boolean isOnSameThread() {
        return Thread.currentThread() == this.thread;
    }

    @Override
    protected Runnable wrapTask(Runnable runnable) {
        return runnable;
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

    public <T> C_46916402<T> getSearchTree(SearchRegistry.Key<T> key) {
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

    public DataFixer getDataFixerUpper() {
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

    public boolean isFullscreen() {
        return this.focussed;
    }

    public HotbarManager getHotbarManager() {
        return this.hotbarManager;
    }

    public ModelManager getModelManager() {
        return this.modelManager;
    }

    public FontManager getFontManager() {
        return this.fontManager;
    }

    @Override
    public void onFocusChange(boolean bl) {
        this.focussed = bl;
    }

    public C_74621486 m_04248554() {
        return this.profiler;
    }

    public C_56360206 m_10931271() {
        return this.f_46043779;
    }
}

