package net.minecraft.client;

import com.google.common.collect.Lists;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.Proxy;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.entity.living.player.KeyboardInput;
import net.minecraft.client.entity.living.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.gui.ToastGui;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.OutOfMemoryScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SleepingChatScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.inventory.menu.SurvivalInventoryScreen;
import net.minecraft.client.network.handler.ClientNetworkHandler;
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
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.world.RenderChunk;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.manager.ReloadableResourceManager;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.client.resource.manager.SimpleReloadableResourceManager;
import net.minecraft.client.resource.metadata.AnimationMetadata;
import net.minecraft.client.resource.metadata.FontMetadata;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.client.resource.metadata.ResourcePackMetadata;
import net.minecraft.client.resource.metadata.TextureMetadata;
import net.minecraft.client.resource.metadata.serializer.AnimationMetadataSerializer;
import net.minecraft.client.resource.metadata.serializer.FontMetadataSerializer;
import net.minecraft.client.resource.metadata.serializer.PackMetadataSerializer;
import net.minecraft.client.resource.metadata.serializer.TextureMetadataSerializer;
import net.minecraft.client.resource.pack.BuiltInResourcePack;
import net.minecraft.client.resource.pack.ResourcePacks;
import net.minecraft.client.resource.pack.ResourcePacks__Entry;
import net.minecraft.client.sound.SoundEngine;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.entity.Entities;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.locale.Language;
import net.minecraft.network.Connection;
import net.minecraft.network.LocalConnection;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.snooper.Snooper;
import net.minecraft.snooper.SnooperPopulator;
import net.minecraft.stat.PlayerStats;
import net.minecraft.stat.Stats;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.FileLogger;
import net.minecraft.util.Logger;
import net.minecraft.util.Utils;
import net.minecraft.util.Utils__OS;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.profiler.Profiler__Result;
import net.minecraft.world.HitResult;
import net.minecraft.world.HitResult__Type;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.AnvilWorldStorageSource;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import org.lwjgl.LWJGLException;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.PixelFormat;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public class Minecraft implements SnooperPopulator {
    private static final Identifier MOJANG_LOGO_LOCATION = new Identifier("textures/gui/title/mojang.png");
    public static byte[] MEMORY_RESERVED_FOR_CRASH = new byte[10485760];
    private static final List DISPLAY_MODES = Lists.newArrayList(new DisplayMode(2560, 1600), new DisplayMode(2880, 1800));
    private final Logger logger;
    private ServerListEntry currentServerEntry;
    private TextureManager textureManager;
    private static Minecraft INSTANCE;
    public ClientPlayerInteractionManager interactionManager;
    private boolean fullscreen = false;
    private boolean crashed = false;
    private CrashReport crashReport;
    public int width;
    public int height;
    private TickTimer timer = new TickTimer(20.0F);
    private Snooper snooper = new Snooper("client", this);
    public ClientWorld world;
    public WorldRenderer worldRenderer;
    public LocalClientPlayerEntity player;
    public LivingEntity camera;
    public LivingEntity targetEntity;
    public ParticleManager particleManager;
    private final Session session;
    private boolean paused = false;
    public TextRenderer textRenderer;
    public TextRenderer enchantingPhraseRenderer;
    public Screen screen = null;
    public ProgressRenderer progressRenderer;
    public GameRenderer gameRenderer;
    private int attackCooldown = 0;
    private int initWidth;
    private int initHeight;
    private IntegratedServer server;
    public ToastGui toast;
    public GameGui gui;
    public boolean skipGameRender = false;
    public HitResult crosshairTarget = null;
    public GameOptions options;
    public SoundEngine soundEngine;
    public Mouse mouse;
    public final File gameDir;
    private final File assetsDir;
    private final String gameVersion;
    private final Proxy proxy;
    private WorldStorageSource worldStorageSource;
    private static int currentFps;
    private int useKeyCooldown = 0;
    private boolean reloadTextures;
    public PlayerStats stats;
    private String startupServerAddress;
    private int startupServerPort;
    boolean screenshotKeyDown = false;
    public boolean focused = false;
    long lastTickTime = getTime();
    private int joinPlayerCounter = 0;
    private final boolean demo;
    private Connection connection;
    private boolean isIntegratedServerRunning;
    public final Profiler profiler = new Profiler();
    private long f3CTime = -1L;
    private ReloadableResourceManager resourceManager;
    private final ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry = new ResourceMetadataSerializerRegistry();
    private List defaultResourcePacks = Lists.newArrayList();
    private BuiltInResourcePack defaultResourcePack;
    private ResourcePacks resourcePacks;
    volatile boolean running = true;
    public String fpsDebugInfo = "";
    long timeAtLastSecond = getTime();
    int fpsCounter = 0;
    long timeAfterLastTick = -1L;
    private String openProfilerSection = "root";

    public Minecraft(Session var1, int var2, int var3, boolean var4, boolean var5, File var6, File var7, Proxy var8, String var9) {
        INSTANCE = this;
        this.logger = new FileLogger("Minecraft-Client", " [CLIENT]", new File(var6, "output-client.log").getAbsolutePath());
        this.gameDir = var6;
        this.assetsDir = var7 == null ? new File(var6, "assets") : var7;
        this.gameVersion = var9;
        this.defaultResourcePack = new BuiltInResourcePack(this.assetsDir);
        this.addDefaultResourcePacks();
        this.proxy = var8;
        this.initTimerHackThread();
        this.session = var1;
        this.logger.info("Setting user: " + var1.getUsername());
        this.logger.info("(Session ID is " + var1.getId() + ")");
        this.demo = var5;
        this.width = var2;
        this.height = var3;
        this.initWidth = var2;
        this.initHeight = var3;
        this.fullscreen = var4;
        ImageIO.setUseCache(false);
        Stats.init();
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
        System.out.println(var1.build());
        if (var1.getFile() != null) {
            System.out.println("#@!@# Game crashed! Crash report saved to: #@!@# " + var1.getFile());
            System.exit(-1);
        } else if (var1.writeToFile(var3, this.getLogger())) {
            System.out.println("#@!@# Game crashed! Crash report saved to: #@!@# " + var3.getAbsolutePath());
            System.exit(-1);
        } else {
            System.out.println("#@?@# Game crashed! Crash report could not be saved. #@?@#");
            System.exit(-2);
        }
    }

    public void setStartupServer(String var1, int var2) {
        this.startupServerAddress = var1;
        this.startupServerPort = var2;
    }

    private void init() {
        this.options = new GameOptions(this, this.gameDir);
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
        Display.setTitle("Minecraft 13w24a");
        this.getLogger().info("LWJGL Version: " + Sys.getVersion());
        if (Utils.getOS() != Utils__OS.MACOS) {
            try {
                Display.setIcon(
                    new ByteBuffer[]{
                        this.readImageBuffer(new File(this.assetsDir, "/icons/icon_16x16.png")),
                        this.readImageBuffer(new File(this.assetsDir, "/icons/icon_32x32.png"))
                    }
                );
            } catch (IOException var5) {
                var5.printStackTrace();
            }
        }

        try {
            Display.create(new PixelFormat().withDepthBits(24));
        } catch (LWJGLException var4) {
            var4.printStackTrace();

            try {
                Thread.sleep(1000L);
            } catch (InterruptedException var3) {
            }

            if (this.fullscreen) {
                this.updateDisplayMode();
            }

            Display.create();
        }

        GLX.init();
        this.toast = new ToastGui(this);
        this.resourceMetadataSerializerRegistry.register(new TextureMetadataSerializer(), TextureMetadata.class);
        this.resourceMetadataSerializerRegistry.register(new FontMetadataSerializer(), FontMetadata.class);
        this.resourceMetadataSerializerRegistry.register(new AnimationMetadataSerializer(), AnimationMetadata.class);
        this.resourceMetadataSerializerRegistry.register(new PackMetadataSerializer(), ResourcePackMetadata.class);
        this.worldStorageSource = new AnvilWorldStorageSource(new File(this.gameDir, "saves"));
        this.resourcePacks = new ResourcePacks(
            new File(this.gameDir, "resourcepacks"), this.defaultResourcePack, this.resourceMetadataSerializerRegistry, this.options
        );
        this.resourceManager = new SimpleReloadableResourceManager(this.resourceMetadataSerializerRegistry);
        this.reloadResources();
        this.textureManager = new TextureManager(this.resourceManager);
        this.resourceManager.addListener(this.textureManager);
        this.soundEngine = new SoundEngine(this.resourceManager);
        this.renderLoadingScreen();
        this.textRenderer = new TextRenderer(this.options, new Identifier("textures/font/ascii.png"), this.textureManager, false);
        this.enchantingPhraseRenderer = new TextRenderer(this.options, new Identifier("textures/font/ascii_sga.png"), this.textureManager, false);
        GrassColors.set(TextureUtil.getPixels(this.resourceManager, new Identifier("textures/colormap/grass.png")));
        FoliageColors.set(TextureUtil.getPixels(this.resourceManager, new Identifier("textures/colormap/foliage.png")));
        EntityRenderDispatcher.INSTANCE.itemInHandRenderer = new ItemInHandRenderer(this);
        this.gameRenderer = new GameRenderer(this);
        this.stats = new PlayerStats(this.session, this.gameDir);
        Achievements.OPEN_INVENTORY.setFormatter(new Minecraft__59268710(this));
        this.mouse = new Mouse();
        this.logGlError("Pre startup");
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
        this.logGlError("Startup");
        this.soundEngine.load(this.options);
        this.worldRenderer = new WorldRenderer(this);
        this.textureManager.register(TextureAtlas.BLOCKS_LOCATION, new TextureAtlas(0, "textures/blocks/"));
        this.textureManager.register(TextureAtlas.ITEMS_LOCATION, new TextureAtlas(1, "textures/items/"));
        GL11.glViewport(0, 0, this.width, this.height);
        this.particleManager = new ParticleManager(this.world, this.textureManager);
        this.loadAssets();
        if (this.options.language != null) {
            Language.getInstance().loadLanguage(this.options.language, false);
            this.textRenderer.setUnicode(Language.getInstance().isUnicode());
            this.textRenderer.setBidirectional(Language.isRightToLeft(this.options.language));
        }

        this.logGlError("Post startup");
        this.gui = new GameGui(this);
        if (this.startupServerAddress != null) {
            this.openScreen(new ConnectScreen(new TitleScreen(), this, this.startupServerAddress, this.startupServerPort));
        } else {
            this.openScreen(new TitleScreen());
        }

        this.progressRenderer = new ProgressRenderer(this);
        if (this.options.fullscreen && !this.fullscreen) {
            this.toggleFullscreen();
        }
    }

    public void reloadResources() {
        ArrayList var1 = Lists.newArrayList(this.defaultResourcePacks);

        for (ResourcePacks__Entry var3 : this.resourcePacks.getApplied()) {
            var1.add(var3.get());
        }

        this.resourceManager.reload(var1);
    }

    private void addDefaultResourcePacks() {
        this.defaultResourcePacks.add(this.defaultResourcePack);
    }

    private ByteBuffer readImageBuffer(File var1) {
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
        if (!var1.contains(var2) && Utils.getOS().equals(Utils__OS.MACOS)) {
            for (DisplayMode var4 : DISPLAY_MODES) {
                boolean var5 = false;

                for (DisplayMode var7 : var1) {
                    if (var7.getBitsPerPixel() == 32 && var7.getWidth() == var4.getWidth() && var7.getHeight() == var4.getHeight()) {
                        var5 = true;
                        break;
                    }
                }

                if (var5) {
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

    private void renderLoadingScreen() {
        Window var1 = new Window(this.options, this.width, this.height);
        GL11.glClear(16640);
        GL11.glMatrixMode(5889);
        GL11.glLoadIdentity();
        GL11.glOrtho(0.0, var1.getScaledWidth(), var1.getScaledHeight(), 0.0, 1000.0, 3000.0);
        GL11.glMatrixMode(5888);
        GL11.glLoadIdentity();
        GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
        GL11.glViewport(0, 0, this.width, this.height);
        GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
        GL11.glDisable(2896);
        GL11.glEnable(3553);
        GL11.glDisable(2912);
        this.textureManager.bind(MOJANG_LOGO_LOCATION);
        Tesselator var2 = Tesselator.INSTANCE;
        var2.begin();
        var2.color(16777215);
        var2.vertex(0.0, this.height, 0.0, 0.0, 0.0);
        var2.vertex(this.width, this.height, 0.0, 0.0, 0.0);
        var2.vertex(this.width, 0.0, 0.0, 0.0, 0.0);
        var2.vertex(0.0, 0.0, 0.0, 0.0, 0.0);
        var2.end();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        var2.color(16777215);
        short var3 = 256;
        short var4 = 256;
        this.draw((var1.getWidth() - var3) / 2, (var1.getHeight() - var4) / 2, 0, 0, var3, var4);
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        GL11.glEnable(3008);
        GL11.glAlphaFunc(516, 0.1F);
        Display.update();
    }

    public void draw(int var1, int var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.00390625F;
        float var8 = 0.00390625F;
        Tesselator var9 = Tesselator.INSTANCE;
        var9.begin();
        var9.vertex(var1 + 0, var2 + var6, 0.0, (var3 + 0) * var7, (var4 + var6) * var8);
        var9.vertex(var1 + var5, var2 + var6, 0.0, (var3 + var5) * var7, (var4 + var6) * var8);
        var9.vertex(var1 + var5, var2 + 0, 0.0, (var3 + var5) * var7, (var4 + 0) * var8);
        var9.vertex(var1 + 0, var2 + 0, 0.0, (var3 + 0) * var7, (var4 + 0) * var8);
        var9.end();
    }

    public WorldStorageSource getWorldStorageSource() {
        return this.worldStorageSource;
    }

    public void openScreen(Screen var1) {
        if (this.screen != null) {
            this.screen.removed();
        }

        this.stats.save();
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
            Window var2 = new Window(this.options, this.width, this.height);
            int var3 = var2.getWidth();
            int var4 = var2.getHeight();
            var1.init(this, var3, var4);
            this.skipGameRender = false;
        } else {
            this.lockMouse();
        }
    }

    private void logGlError(String var1) {
        int var2 = GL11.glGetError();
        if (var2 != 0) {
            String var3 = GLU.gluErrorString(var2);
            this.getLogger().severe("########## GL ERROR ##########");
            this.getLogger().severe("@ " + var1);
            this.getLogger().severe(var2 + ": " + var3);
        }
    }

    public void shutdown() {
        try {
            this.stats.save();
            this.getLogger().info("Stopping!");

            try {
                this.setWorld(null);
            } catch (Throwable var7) {
            }

            try {
                MemoryTracker.releaseLists();
            } catch (Throwable var6) {
            }

            this.soundEngine.close();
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

                    if (this.reloadTextures) {
                        this.reloadTextures = false;
                        this.reloadResources();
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
                var13.printStackTrace();
                this.gameCrashed(var13.getReport());
            } catch (Throwable var14) {
                CrashReport var16 = this.populateCrashReport(new CrashReport("Unexpected error", var14));
                this.cleanHeap();
                var14.printStackTrace();
                this.gameCrashed(var16);
            }
        } finally {
            this.shutdown();
        }
    }

    private void runGame() {
        Box.getPool().tick();
        if (this.world != null) {
            this.world.getVec3dPool().tick();
        }

        this.profiler.push("root");
        if (Display.isCloseRequested()) {
            this.stop();
        }

        if (this.paused && this.world != null) {
            float var1 = this.timer.partialTick;
            this.timer.advance();
            this.timer.partialTick = var1;
        } else {
            this.timer.advance();
        }

        long var6 = System.nanoTime();
        this.profiler.push("tick");

        for (int var3 = 0; var3 < this.timer.ticksThisFrame; var3++) {
            this.tick();
        }

        this.profiler.swap("preRenderErrors");
        long var7 = System.nanoTime() - var6;
        this.logGlError("Pre render");
        BlockRenderer.fancyGraphics = this.options.fancyGraphics;
        this.profiler.swap("sound");
        this.soundEngine.update(this.player, this.timer.partialTick);
        if (!this.paused) {
            this.soundEngine.tickDelayedEvents();
        }

        this.profiler.pop();
        this.profiler.push("render");
        this.profiler.push("display");
        GL11.glEnable(3553);
        if (!Keyboard.isKeyDown(65)) {
            Display.update();
        }

        if (this.player != null && this.player.isInWall()) {
            this.options.perspective = 0;
        }

        this.profiler.pop();
        if (!this.skipGameRender) {
            this.profiler.swap("gameRenderer");
            this.gameRenderer.render(this.timer.partialTick);
            this.profiler.pop();
        }

        GL11.glFlush();
        this.profiler.pop();
        if (!Display.isActive() && this.fullscreen) {
            this.toggleFullscreen();
        }

        if (this.options.debugEnabled && this.options.debugProfilerEnabled) {
            if (!this.profiler.profiling) {
                this.profiler.reset();
            }

            this.profiler.profiling = true;
            this.renderProfilerChart(var7);
        } else {
            this.profiler.profiling = false;
            this.timeAfterLastTick = System.nanoTime();
        }

        this.toast.render();
        this.profiler.push("root");
        Thread.yield();
        if (Keyboard.isKeyDown(65)) {
            Display.update();
        }

        this.handleScreenshotKey();
        if (!this.fullscreen && Display.wasResized()) {
            this.width = Display.getWidth();
            this.height = Display.getHeight();
            if (this.width <= 0) {
                this.width = 1;
            }

            if (this.height <= 0) {
                this.height = 1;
            }

            this.resize(this.width, this.height);
        }

        this.logGlError("Post render");
        this.fpsCounter++;
        boolean var5 = this.paused;
        this.paused = this.isSingleplayer() && this.screen != null && this.screen.shouldPauseGame() && !this.server.isPublished();
        if (this.isIntegratedServerRunning() && this.player != null && this.player.networkHandler != null && this.paused != var5) {
            ((LocalConnection)this.player.networkHandler.getConnection()).setPaused(this.paused);
        }

        while (getTime() >= this.timeAtLastSecond + 1000L) {
            currentFps = this.fpsCounter;
            this.fpsDebugInfo = currentFps + " fps, " + RenderChunk.updateCounter + " chunk updates";
            RenderChunk.updateCounter = 0;
            this.timeAtLastSecond += 1000L;
            this.fpsCounter = 0;
            this.snooper.populate();
            if (!this.snooper.isInitialized()) {
                this.snooper.init();
            }
        }

        this.profiler.pop();
        if (this.getMaxFramerate() > 0) {
            Display.sync(GameRenderer.getTargetFrameRate(this.getMaxFramerate()));
        }
    }

    private int getMaxFramerate() {
        return this.screen != null && this.screen instanceof TitleScreen ? 2 : this.options.fpsLimit;
    }

    public void cleanHeap() {
        try {
            MEMORY_RESERVED_FOR_CRASH = new byte[0];
            this.worldRenderer.releaseGlLists();
        } catch (Throwable var4) {
        }

        try {
            System.gc();
            Box.getPool().clear();
            this.world.getVec3dPool().clear();
        } catch (Throwable var3) {
        }

        try {
            System.gc();
            this.setWorld(null);
        } catch (Throwable var2) {
        }

        System.gc();
    }

    private void handleScreenshotKey() {
        if (Keyboard.isKeyDown(60)) {
            if (!this.screenshotKeyDown) {
                this.screenshotKeyDown = true;
                this.gui.getChat().addMessage(Screenshot.take(this.gameDir, this.width, this.height));
            }
        } else {
            this.screenshotKeyDown = false;
        }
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
            Tesselator var5 = Tesselator.INSTANCE;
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
                Profiler__Result var12 = (Profiler__Result)var3.get(var11);
                int var13 = MathHelper.floor(var12.percentageOfParent / 4.0) + 1;
                var5.begin(6);
                var5.color(var12.getColor());
                var5.vertex(var7, var8, 0.0);

                for (int var14 = var13; var14 >= 0; var14--) {
                    float var15 = (float)((var9 + var12.percentageOfParent * var14 / var13) * (float) Math.PI * 2.0 / 100.0);
                    float var16 = MathHelper.sin(var15) * var6;
                    float var17 = MathHelper.cos(var15) * var6 * 0.5F;
                    var5.vertex(var7 + var16, var8 - var17, 0.0);
                }

                var5.end();
                var5.begin(5);
                var5.color((var12.getColor() & 16711422) >> 1);

                for (int var25 = var13; var25 >= 0; var25--) {
                    float var31 = (float)((var9 + var12.percentageOfParent * var25 / var13) * (float) Math.PI * 2.0 / 100.0);
                    float var32 = MathHelper.sin(var31) * var6;
                    float var33 = MathHelper.cos(var31) * var6 * 0.5F;
                    var5.vertex(var7 + var32, var8 - var33, 0.0);
                    var5.vertex(var7 + var32, var8 - var33 + 10.0F, 0.0);
                }

                var5.end();
                var9 += var12.percentageOfParent;
            }

            DecimalFormat var18 = new DecimalFormat("##0.00");
            GL11.glEnable(3553);
            String var19 = "";
            if (!var4.location.equals("unspecified")) {
                var19 = var19 + "[0] ";
            }

            if (var4.location.length() == 0) {
                var19 = var19 + "ROOT ";
            } else {
                var19 = var19 + var4.location + " ";
            }

            int var23 = 16777215;
            this.textRenderer.drawWithShadow(var19, var7 - var6, var8 - var6 / 2 - 16, var23);
            this.textRenderer
                .drawWithShadow(
                    var19 = var18.format(var4.percentageOfTotal) + "%", var7 + var6 - this.textRenderer.getWidth(var19), var8 - var6 / 2 - 16, var23
                );

            for (int var22 = 0; var22 < var3.size(); var22++) {
                Profiler__Result var24 = (Profiler__Result)var3.get(var22);
                String var26 = "";
                if (var24.location.equals("unspecified")) {
                    var26 = var26 + "[?] ";
                } else {
                    var26 = var26 + "[" + (var22 + 1) + "] ";
                }

                var26 = var26 + var24.location;
                this.textRenderer.drawWithShadow(var26, var7 - var6, var8 + var6 / 2 + var22 * 8 + 20, var24.getColor());
                this.textRenderer
                    .drawWithShadow(
                        var26 = var18.format(var24.percentageOfParent) + "%",
                        var7 + var6 - 50 - this.textRenderer.getWidth(var26),
                        var8 + var6 / 2 + var22 * 8 + 20,
                        var24.getColor()
                    );
                this.textRenderer
                    .drawWithShadow(
                        var26 = var18.format(var24.percentageOfTotal) + "%",
                        var7 + var6 - this.textRenderer.getWidth(var26),
                        var8 + var6 / 2 + var22 * 8 + 20,
                        var24.getColor()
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
                this.soundEngine.pause();
            }
        }
    }

    private void handleMouseDown(int var1, boolean var2) {
        if (!var2) {
            this.attackCooldown = 0;
        }

        if (var1 != 0 || this.attackCooldown <= 0) {
            if (var2 && this.crosshairTarget != null && this.crosshairTarget.type == HitResult__Type.BLOCK && var1 == 0) {
                int var3 = this.crosshairTarget.x;
                int var4 = this.crosshairTarget.y;
                int var5 = this.crosshairTarget.z;
                this.interactionManager.tickBlockMining(var3, var4, var5, this.crosshairTarget.face);
                if (this.player.canMineBlock(var3, var4, var5)) {
                    this.particleManager.handleBlockMining(var3, var4, var5, this.crosshairTarget.face);
                    this.player.swingArm();
                }
            } else {
                this.interactionManager.stopMiningBlock();
            }
        }
    }

    private void handleMouseClick(int var1) {
        if (var1 != 0 || this.attackCooldown <= 0) {
            if (var1 == 0) {
                this.player.swingArm();
            }

            if (var1 == 1) {
                this.useKeyCooldown = 4;
            }

            boolean var2 = true;
            ItemStack var3 = this.player.inventory.getSelectedItem();
            if (this.crosshairTarget == null) {
                if (var1 == 0 && this.interactionManager.hasAttackCooldown()) {
                    this.attackCooldown = 10;
                }
            } else if (this.crosshairTarget.type == HitResult__Type.ENTITY) {
                if (var1 == 0) {
                    this.interactionManager.attackEntity(this.player, this.crosshairTarget.entity);
                }

                if (var1 == 1 && this.interactionManager.interactEntity(this.player, this.crosshairTarget.entity)) {
                    var2 = false;
                }
            } else if (this.crosshairTarget.type == HitResult__Type.BLOCK) {
                int var4 = this.crosshairTarget.x;
                int var5 = this.crosshairTarget.y;
                int var6 = this.crosshairTarget.z;
                int var7 = this.crosshairTarget.face;
                if (var1 == 0) {
                    this.interactionManager.startMiningBlock(var4, var5, var6, this.crosshairTarget.face);
                } else {
                    int var8 = var3 != null ? var3.size : 0;
                    if (this.interactionManager.useBlock(this.player, this.world, var3, var4, var5, var6, var7, this.crosshairTarget.facePos)) {
                        var2 = false;
                        this.player.swingArm();
                    }

                    if (var3 == null) {
                        return;
                    }

                    if (var3.size == 0) {
                        this.player.inventory.items[this.player.inventory.selectedSlot] = null;
                    } else if (var3.size != var8 || this.interactionManager.hasCreativeInventory()) {
                        this.gameRenderer.itemInHandRenderer.onBlockUsed();
                    }
                }
            }

            if (var2 && var1 == 1) {
                ItemStack var9 = this.player.inventory.getSelectedItem();
                if (var9 != null && this.interactionManager.useItem(this.player, this.world, var9)) {
                    this.gameRenderer.itemInHandRenderer.onItemUsed();
                }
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
            }

            Display.setFullscreen(this.fullscreen);
            Display.setVSyncEnabled(this.options.vsync);
            Display.update();
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    private void resize(int var1, int var2) {
        this.width = var1 <= 0 ? 1 : var1;
        this.height = var2 <= 0 ? 1 : var2;
        if (this.screen != null) {
            Window var3 = new Window(this.options, var1, var2);
            int var4 = var3.getWidth();
            int var5 = var3.getHeight();
            this.screen.init(this, var4, var5);
        }
    }

    public void tick() {
        if (this.useKeyCooldown > 0) {
            this.useKeyCooldown--;
        }

        this.profiler.push("stats");
        this.stats.tick();
        this.profiler.swap("gui");
        if (!this.paused) {
            this.gui.tick();
        }

        this.profiler.swap("pick");
        this.gameRenderer.pick(1.0F);
        this.profiler.swap("gameMode");
        if (!this.paused && this.world != null) {
            this.interactionManager.tick();
        }

        this.textureManager.bind(TextureAtlas.BLOCKS_LOCATION);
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
            } catch (Throwable var5) {
                CrashReport var2 = CrashReport.of(var5, "Updating screen events");
                CrashReportCategory var3 = var2.addCategory("Affected screen");
                var3.add("Screen name", new Minecraft__35945227(this));
                throw new CrashException(var2);
            }

            if (this.screen != null) {
                try {
                    this.screen.tick();
                } catch (Throwable var4) {
                    CrashReport var11 = CrashReport.of(var4, "Ticking screen");
                    CrashReportCategory var13 = var11.addCategory("Affected screen");
                    var13.add("Screen name", new Minecraft__32094868(this));
                    throw new CrashException(var11);
                }
            }
        }

        if (this.screen == null || this.screen.passEvents) {
            this.profiler.swap("mouse");

            while (org.lwjgl.input.Mouse.next()) {
                KeyBinding.set(org.lwjgl.input.Mouse.getEventButton() - 100, org.lwjgl.input.Mouse.getEventButtonState());
                if (org.lwjgl.input.Mouse.getEventButtonState()) {
                    KeyBinding.click(org.lwjgl.input.Mouse.getEventButton() - 100);
                }

                long var1 = getTime() - this.lastTickTime;
                if (var1 <= 200L) {
                    int var14 = org.lwjgl.input.Mouse.getEventDWheel();
                    if (var14 != 0) {
                        this.player.inventory.scrollInHotbar(var14);
                        if (this.options.discreteScroll) {
                            if (var14 > 0) {
                                var14 = 1;
                            }

                            if (var14 < 0) {
                                var14 = -1;
                            }

                            this.options.totalDiscreteScroll += var14 * 0.25F;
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
                KeyBinding.set(Keyboard.getEventKey(), Keyboard.getEventKeyState());
                if (Keyboard.getEventKeyState()) {
                    KeyBinding.click(Keyboard.getEventKey());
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

                if (Keyboard.getEventKeyState()) {
                    if (Keyboard.getEventKey() == 87) {
                        this.toggleFullscreen();
                    } else {
                        if (this.screen != null) {
                            this.screen.handleKeyboard();
                        } else {
                            if (Keyboard.getEventKey() == 1) {
                                this.pauseGame();
                            }

                            if (Keyboard.getEventKey() == 31 && Keyboard.isKeyDown(61)) {
                                this.forceReload();
                            }

                            if (Keyboard.getEventKey() == 20 && Keyboard.isKeyDown(61)) {
                                this.reloadResources();
                                this.worldRenderer.reload();
                            }

                            if (Keyboard.getEventKey() == 33 && Keyboard.isKeyDown(61)) {
                                boolean var7 = Keyboard.isKeyDown(42) | Keyboard.isKeyDown(54);
                                this.options.set(GameOptions__Option.RENDER_DISTANCE, var7 ? -1 : 1);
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
                                this.options.pauseOnUnfocus = !this.options.pauseOnUnfocus;
                                this.options.save();
                            }

                            if (Keyboard.getEventKey() == 59) {
                                this.options.hideGui = !this.options.hideGui;
                            }

                            if (Keyboard.getEventKey() == 61) {
                                this.options.debugEnabled = !this.options.debugEnabled;
                                this.options.debugProfilerEnabled = Screen.isShiftDown();
                            }

                            if (Keyboard.getEventKey() == 63) {
                                this.options.perspective++;
                                if (this.options.perspective > 2) {
                                    this.options.perspective = 0;
                                }
                            }

                            if (Keyboard.getEventKey() == 66) {
                                this.options.smoothCamera = !this.options.smoothCamera;
                            }
                        }

                        for (int var8 = 0; var8 < 9; var8++) {
                            if (Keyboard.getEventKey() == 2 + var8) {
                                this.player.inventory.selectedSlot = var8;
                            }
                        }

                        if (this.options.debugEnabled && this.options.debugProfilerEnabled) {
                            if (Keyboard.getEventKey() == 11) {
                                this.selectProfilerChartSection(0);
                            }

                            for (int var9 = 0; var9 < 9; var9++) {
                                if (Keyboard.getEventKey() == 2 + var9) {
                                    this.selectProfilerChartSection(var9 + 1);
                                }
                            }
                        }
                    }
                }
            }

            boolean var10 = this.options.chatVisibility != 2;

            while (this.options.inventoryKey.consumeClick()) {
                if (this.interactionManager.hasRidingInventory()) {
                    this.player.openRidingInventory();
                } else {
                    this.openScreen(new SurvivalInventoryScreen(this.player));
                }
            }

            while (this.options.dropKey.consumeClick()) {
                this.player.dropItem(Screen.isControlDown());
            }

            while (this.options.chatKey.consumeClick() && var10) {
                this.openScreen(new ChatScreen());
            }

            if (this.screen == null && this.options.commandKey.consumeClick() && var10) {
                this.openScreen(new ChatScreen("/"));
            }

            if (this.player.hasItemInUse()) {
                if (!this.options.useKey.pressed) {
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
                    this.handleMouseClick(0);
                }

                while (this.options.useKey.consumeClick()) {
                    this.handleMouseClick(1);
                }

                while (this.options.pickItemKey.consumeClick()) {
                    this.doPick();
                }
            }

            if (this.options.useKey.pressed && this.useKeyCooldown == 0 && !this.player.hasItemInUse()) {
                this.handleMouseClick(1);
            }

            this.handleMouseDown(0, this.screen == null && this.options.attackKey.pressed && this.focused);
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
                if (this.world.lightningCooldown > 0) {
                    this.world.lightningCooldown--;
                }

                this.world.tickEntities();
            }

            if (!this.paused) {
                this.world.setAllowedMobSpawns(this.world.difficulty > 0, true);

                try {
                    this.world.tick();
                } catch (Throwable var6) {
                    CrashReport var12 = CrashReport.of(var6, "Exception in world tick");
                    if (this.world == null) {
                        CrashReportCategory var15 = var12.addCategory("Affected level");
                        var15.add("Problem", "Level is null!");
                    } else {
                        this.world.populateCrashReport(var12);
                    }

                    throw new CrashException(var12);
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

    private void forceReload() {
        this.getLogger().info("FORCING RELOAD!");
        if (this.soundEngine != null) {
            this.soundEngine.stop();
        }

        this.soundEngine = new SoundEngine(this.resourceManager);
        this.soundEngine.load(this.options);
    }

    public void startGame(String var1, String var2, WorldSettings var3) {
        this.setWorld(null);
        System.gc();
        WorldStorage var4 = this.worldStorageSource.get(var1, false);
        WorldData var5 = var4.loadData();
        if (var5 == null && var3 != null) {
            this.stats.increment(Stats.WORLDS_CREATED, 1);
            var5 = new WorldData(var3, var1);
            var4.saveData(var5);
        }

        if (var3 == null) {
            var3 = new WorldSettings(var5);
        }

        this.stats.increment(Stats.GAMES_STARTED, 1);
        this.server = new IntegratedServer(this, var1, var2, var3);
        this.server.start();
        this.isIntegratedServerRunning = true;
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

        try {
            ClientNetworkHandler var10 = new ClientNetworkHandler(this, this.server);
            this.connection = var10.getConnection();
        } catch (IOException var8) {
            this.gameCrashed(this.populateCrashReport(new CrashReport("Connecting to integrated server", var8)));
        }
    }

    public void setWorld(ClientWorld var1) {
        this.setWorld(var1, "");
    }

    public void setWorld(ClientWorld var1, String var2) {
        this.stats.save();
        if (var1 == null) {
            ClientNetworkHandler var3 = this.getNetworkHandler();
            if (var3 != null) {
                var3.closeWorld();
            }

            if (this.connection != null) {
                this.connection.stop();
            }

            if (this.server != null) {
                this.server.stop();
            }

            this.server = null;
        }

        this.camera = null;
        this.connection = null;
        if (this.progressRenderer != null) {
            this.progressRenderer.m_82026900(var2);
            this.progressRenderer.progressStage("");
        }

        if (var1 == null && this.world != null) {
            this.setCurrentServerEntry(null);
            this.isIntegratedServerRunning = false;
        }

        this.soundEngine.playRecord(null, 0.0F, 0.0F, 0.0F);
        this.soundEngine.stop();
        this.world = var1;
        if (var1 != null) {
            if (this.worldRenderer != null) {
                this.worldRenderer.setWorld(var1);
            }

            if (this.particleManager != null) {
                this.particleManager.setWorld(var1);
            }

            if (this.player == null) {
                this.player = this.interactionManager.createPlayer(var1);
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

    public void loadAssets() {
        if (this.assetsDir.isDirectory()) {
            this.loadResources(this.assetsDir.listFiles());
        }
    }

    private void loadResources(File[] var1) {
        for (File var5 : var1) {
            if (var5.isDirectory()) {
                this.loadResources(var5.listFiles());
            } else {
                this.loadResource(var5);
            }
        }
    }

    public void loadResource(File var1) {
        String var2 = this.assetsDir.toURI().relativize(var1.toURI()).getPath();
        int var3 = var2.indexOf("/");
        if (var3 != -1) {
            String var4 = var2.substring(0, var3);
            var2 = var2.substring(var3 + 1);
            if (var2.toLowerCase().endsWith(".ogg")) {
                if (var4.equalsIgnoreCase("sound")) {
                    this.soundEngine.loadSound(var2);
                } else if (var4.equalsIgnoreCase("records")) {
                    this.soundEngine.loadRecord(var2);
                } else if (var4.equalsIgnoreCase("music")) {
                    this.soundEngine.loadMusic(var2);
                }
            } else if (var2.toLowerCase().endsWith(".lang") && var4.equalsIgnoreCase("lang")) {
                Language.getInstance().loadLanguageFromResource(var2, var1);
            }
        }
    }

    public String getRenderChunkDebugInfo() {
        return this.worldRenderer.getChunkDebugInfo();
    }

    public String getRenderEntityDebugInfo() {
        return this.worldRenderer.getEntityDebugInfo();
    }

    public String getChunkSourceDebugInfo() {
        return this.world.getChunkSourceDebugInfo();
    }

    public String getWorldDebugInfo() {
        return "P: " + this.particleManager.getDebugInfo() + ". T: " + this.world.getDebugInfo();
    }

    public void respawnPlayer(int var1) {
        this.world.resetSpawnPoint();
        this.world.unloadEntities();
        int var2 = 0;
        if (this.player != null) {
            var2 = this.player.networkId;
            this.world.removeEntity(this.player);
        }

        this.camera = null;
        this.player = this.interactionManager.createPlayer(this.world);
        this.player.dimension = var1;
        this.camera = this.player;
        this.player.resetPos();
        this.world.addEntity(this.player);
        this.interactionManager.initPlayer(this.player);
        this.player.input = new KeyboardInput(this.options);
        this.player.networkId = var2;
        this.interactionManager.adjustPlayer(this.player);
        if (this.screen instanceof DeathScreen) {
            this.openScreen(null);
        }
    }

    public final boolean isDemo() {
        return this.demo;
    }

    public ClientNetworkHandler getNetworkHandler() {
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

    public boolean isIllegalChatMessage(String var1) {
        return false;
    }

    private void doPick() {
        if (this.crosshairTarget != null) {
            boolean var1 = this.player.abilities.creativeMode;
            int var3 = 0;
            boolean var4 = false;
            int var2;
            if (this.crosshairTarget.type == HitResult__Type.BLOCK) {
                int var5 = this.crosshairTarget.x;
                int var6 = this.crosshairTarget.y;
                int var7 = this.crosshairTarget.z;
                Block var8 = Block.BY_ID[this.world.getBlock(var5, var6, var7)];
                if (var8 == null) {
                    return;
                }

                var2 = var8.getPickItem(this.world, var5, var6, var7);
                if (var2 == 0) {
                    return;
                }

                var4 = Item.BY_ID[var2].hasCustomData();
                int var9 = var2 < 256 && !Block.BY_ID[var8.id].hasPickItemMetadata() ? var2 : var8.id;
                var3 = Block.BY_ID[var9].getPickItemMetadata(this.world, var5, var6, var7);
            } else {
                if (this.crosshairTarget.type != HitResult__Type.ENTITY || this.crosshairTarget.entity == null || !var1) {
                    return;
                }

                if (this.crosshairTarget.entity instanceof PaintingEntity) {
                    var2 = Item.PAINTING.id;
                } else if (this.crosshairTarget.entity instanceof ItemFrameEntity) {
                    ItemFrameEntity var10 = (ItemFrameEntity)this.crosshairTarget.entity;
                    if (var10.getDisplayItem() == null) {
                        var2 = Item.ITEM_FRAME.id;
                    } else {
                        var2 = var10.getDisplayItem().id;
                        var3 = var10.getDisplayItem().getMetadata();
                        var4 = true;
                    }
                } else if (this.crosshairTarget.entity instanceof MinecartEntity) {
                    MinecartEntity var11 = (MinecartEntity)this.crosshairTarget.entity;
                    if (var11.getMinecartType() == 2) {
                        var2 = Item.FURNACE_MINECART.id;
                    } else if (var11.getMinecartType() == 1) {
                        var2 = Item.CHEST_MINECART.id;
                    } else if (var11.getMinecartType() == 3) {
                        var2 = Item.TNT_MINECART.id;
                    } else if (var11.getMinecartType() == 5) {
                        var2 = Item.HOPPER_MINECART.id;
                    } else {
                        var2 = Item.MINECART.id;
                    }
                } else if (this.crosshairTarget.entity instanceof BoatEntity) {
                    var2 = Item.BOAT.id;
                } else {
                    var2 = Item.SPAWN_EGG.id;
                    var3 = Entities.getId(this.crosshairTarget.entity);
                    var4 = true;
                    if (var3 <= 0 || !Entities.SPAWN_EGG_DATA.containsKey(var3)) {
                        return;
                    }
                }
            }

            this.player.inventory.selectSlot(var2, var3, var4, var1);
            if (var1) {
                int var12 = this.player.playerMenu.slots.size() - 9 + this.player.inventory.selectedSlot;
                this.interactionManager.addItemToCreativeMenu(this.player.inventory.getItem(this.player.inventory.selectedSlot), var12);
            }
        }
    }

    public CrashReport populateCrashReport(CrashReport var1) {
        var1.getSystemDetails().add("Launched Version", new Minecraft__86688674(this));
        var1.getSystemDetails().add("LWJGL", new Minecraft__88313426(this));
        var1.getSystemDetails().add("OpenGL", new Minecraft__30387532(this));
        var1.getSystemDetails().add("Is Modded", new Minecraft__40298869(this));
        var1.getSystemDetails().add("Type", new Minecraft__89336762(this));
        var1.getSystemDetails().add("Texture Pack", new Minecraft__06710648(this));
        var1.getSystemDetails().add("Profiler Position", new Minecraft__33963373(this));
        var1.getSystemDetails().add("Vec3 Pool Size", new Minecraft__00835103(this));
        if (this.world != null) {
            this.world.populateCrashReport(var1);
        }

        return var1;
    }

    public static Minecraft getInstance() {
        return INSTANCE;
    }

    @Override
    public void populateSnooper(Snooper var1) {
        var1.put("fps", currentFps);
        var1.put("texpack_name", this.resourcePacks.getTopAppliedName());
        var1.put("vsync_enabled", this.options.vsync);
        var1.put("display_frequency", Display.getDisplayMode().getFrequency());
        var1.put("display_type", this.fullscreen ? "fullscreen" : "windowed");
        if (this.server != null && this.server.getSnooper() != null) {
            var1.put("snooper_partner", this.server.getSnooper().getToken());
        }
    }

    @Override
    public void initSnooper(Snooper var1) {
        var1.put("opengl_version", GL11.glGetString(7938));
        var1.put("opengl_vendor", GL11.glGetString(7936));
        var1.put("client_brand", ClientBrandRetriever.getClientModName());
        var1.put("launched_version", this.gameVersion);
        ContextCapabilities var2 = GLContext.getCapabilities();
        var1.put("gl_caps[ARB_multitexture]", var2.GL_ARB_multitexture);
        var1.put("gl_caps[ARB_multisample]", var2.GL_ARB_multisample);
        var1.put("gl_caps[ARB_texture_cube_map]", var2.GL_ARB_texture_cube_map);
        var1.put("gl_caps[ARB_vertex_blend]", var2.GL_ARB_vertex_blend);
        var1.put("gl_caps[ARB_matrix_palette]", var2.GL_ARB_matrix_palette);
        var1.put("gl_caps[ARB_vertex_program]", var2.GL_ARB_vertex_program);
        var1.put("gl_caps[ARB_vertex_shader]", var2.GL_ARB_vertex_shader);
        var1.put("gl_caps[ARB_fragment_program]", var2.GL_ARB_fragment_program);
        var1.put("gl_caps[ARB_fragment_shader]", var2.GL_ARB_fragment_shader);
        var1.put("gl_caps[ARB_shader_objects]", var2.GL_ARB_shader_objects);
        var1.put("gl_caps[ARB_vertex_buffer_object]", var2.GL_ARB_vertex_buffer_object);
        var1.put("gl_caps[ARB_framebuffer_object]", var2.GL_ARB_framebuffer_object);
        var1.put("gl_caps[ARB_pixel_buffer_object]", var2.GL_ARB_pixel_buffer_object);
        var1.put("gl_caps[ARB_uniform_buffer_object]", var2.GL_ARB_uniform_buffer_object);
        var1.put("gl_caps[ARB_texture_non_power_of_two]", var2.GL_ARB_texture_non_power_of_two);
        var1.put("gl_caps[gl_max_vertex_uniforms]", GL11.glGetInteger(35658));
        var1.put("gl_caps[gl_max_fragment_uniforms]", GL11.glGetInteger(35657));
        var1.put("gl_max_texture_size", getMaxTextureSize());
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

    @Override
    public Logger getLogger() {
        return this.logger;
    }

    public Session getSession() {
        return this.session;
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
}

