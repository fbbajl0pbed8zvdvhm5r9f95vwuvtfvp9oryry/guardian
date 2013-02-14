package net.minecraft.client;

import java.awt.BorderLayout;
import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Graphics;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.swing.JPanel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__1;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__10;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__11;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__12;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__13;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__14;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__15;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__1MinecraftAppletStub;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__2;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__3;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__4;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__5;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__6;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__8;
import net.minecraft.client.Minecraft$net.minecraft.client.Minecraft__9;
import net.minecraft.client.entity.mob.player.KeyboardInput;
import net.minecraft.client.entity.mob.player.LocalClientPlayerEntity;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.gui.ToastGui;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.FatalErrorScreen;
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
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.render.texture.TextureRegistry;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.render.world.RenderChunk;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.client.resource.ResourceDownloader;
import net.minecraft.client.resource.pack.TexturePacks;
import net.minecraft.client.sound.SoundEngine;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.client.world.color.WaterColors;
import net.minecraft.entity.Entities;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.PaintingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.locale.I18n;
import net.minecraft.locale.Language;
import net.minecraft.network.Connection;
import net.minecraft.network.LocalConnection;
import net.minecraft.network.packet.ChatMessagePacket;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.snooper.Snooper;
import net.minecraft.snooper.SnooperPopulator;
import net.minecraft.stat.PlayerStats;
import net.minecraft.stat.Stats;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.util.FileLogger;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.Logger;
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
public abstract class Minecraft implements Runnable, SnooperPopulator {
    public static byte[] MEMORY_RESERVED_FOR_CRASH = new byte[10485760];
    private final Logger logger;
    private ServerListEntry currentServerEntry;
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
    public MobEntity camera;
    public MobEntity targetEntity;
    public ParticleManager particleManager;
    public Session session = null;
    public String hostAddress;
    public Canvas canvas;
    public boolean appletMode = false;
    public volatile boolean paused = false;
    public TextureManager textureManager;
    public TextRenderer textRenderer;
    public TextRenderer enchantingPhraseRenderer;
    public Screen screen = null;
    public ProgressRenderer progressRenderer;
    public GameRenderer gameRenderer;
    private ResourceDownloader resourceDownloader;
    private int attackCooldown = 0;
    private int initWidth;
    private int initHeight;
    private IntegratedServer server;
    public ToastGui toast = new ToastGui(this);
    public GameGui gui;
    public boolean skipGameRender = false;
    public HitResult crosshairTarget = null;
    public GameOptions options;
    protected MinecraftApplet applet;
    public SoundEngine soundEngine = new SoundEngine();
    public Mouse mouse;
    public TexturePacks texturePacks;
    public File gameDir;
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
    private boolean demo;
    private Connection connection;
    private boolean isIntegratedServerRunning;
    public final Profiler profiler = new Profiler();
    private long f3CTime = -1L;
    private static File workingDirectory = null;
    public volatile boolean running = true;
    public String fpsDebugInfo = "";
    long timeAtLastSecond = getTime();
    int fpsCounter = 0;
    long timeAfterLastTick = -1L;
    private String openProfilerSection = "root";

    public Minecraft(Canvas var1, MinecraftApplet var2, int var3, int var4, boolean var5) {
        this.logger = new FileLogger("Minecraft-Client", " [CLIENT]", new File(getWorkingDirectory(), "output-client.log").getAbsolutePath());
        Stats.init();
        this.initHeight = var4;
        this.fullscreen = var5;
        this.applet = var2;
        ChatMessagePacket.MAX_LENGTH = 32767;
        this.initTimerHackThread();
        this.canvas = var1;
        this.width = var3;
        this.height = var4;
        this.fullscreen = var5;
        INSTANCE = this;
        TextureRegistry.init();
    }

    private void initTimerHackThread() {
        Minecraft__1 var1 = new Minecraft__1(this, "Timer hack thread");
        var1.setDaemon(true);
        var1.start();
    }

    public void integratedServerCrashed(CrashReport var1) {
        this.crashed = true;
        this.crashReport = var1;
    }

    public void gameCrashed(CrashReport var1) {
        this.crashed = true;
        this.handleCrash(var1);
    }

    public abstract void handleCrash(CrashReport crashReport);

    public void setStartupServer(String var1, int var2) {
        this.startupServerAddress = var1;
        this.startupServerPort = var2;
    }

    public void init() {
        if (this.canvas != null) {
            Graphics var1 = this.canvas.getGraphics();
            if (var1 != null) {
                var1.setColor(Color.BLACK);
                var1.fillRect(0, 0, this.width, this.height);
                var1.dispose();
            }

            Display.setParent(this.canvas);
        } else if (this.fullscreen) {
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

        Display.setTitle("Minecraft Minecraft 13w07a");
        this.getLogger().info("LWJGL Version: " + Sys.getVersion());

        try {
            Display.create(new PixelFormat().withDepthBits(24));
        } catch (LWJGLException var5) {
            var5.printStackTrace();

            try {
                Thread.sleep(1000L);
            } catch (InterruptedException var4) {
            }

            Display.create();
        }

        GLX.init();
        this.gameDir = getWorkingDirectory();
        this.worldStorageSource = new AnvilWorldStorageSource(new File(this.gameDir, "saves"));
        this.options = new GameOptions(this, this.gameDir);
        this.texturePacks = new TexturePacks(this.gameDir, this);
        this.textureManager = new TextureManager(this.texturePacks, this.options);
        this.renderLoadingScreen();
        this.textRenderer = new TextRenderer(this.options, "/font/default.png", this.textureManager, false);
        this.enchantingPhraseRenderer = new TextRenderer(this.options, "/font/alternate.png", this.textureManager, false);
        if (this.options.language != null) {
            Language.getInstance().loadLanguage(this.options.language, false);
            this.textRenderer.setUnicode(Language.getInstance().isUnicode());
            this.textRenderer.setBidirectional(Language.isRightToLeft(this.options.language));
        }

        WaterColors.set(this.textureManager.getColors("/misc/watercolor.png"));
        GrassColors.set(this.textureManager.getColors("/misc/grasscolor.png"));
        FoliageColors.set(this.textureManager.getColors("/misc/foliagecolor.png"));
        this.gameRenderer = new GameRenderer(this);
        EntityRenderDispatcher.INSTANCE.itemInHandRenderer = new ItemInHandRenderer(this);
        this.stats = new PlayerStats(this.session, this.gameDir);
        Achievements.OPEN_INVENTORY.setFormatter(new Minecraft__8(this));
        this.renderLoadingScreen();
        org.lwjgl.input.Mouse.create();
        this.mouse = new Mouse(this.canvas, this.options);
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
        this.worldRenderer = new WorldRenderer(this, this.textureManager);
        this.textureManager.init();
        GL11.glViewport(0, 0, this.width, this.height);
        this.particleManager = new ParticleManager(this.world, this.textureManager);

        try {
            this.resourceDownloader = new ResourceDownloader(this.gameDir, this);
            this.resourceDownloader.start();
        } catch (Exception var3) {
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
        Tesselator var2 = Tesselator.INSTANCE;
        GL11.glBindTexture(3553, this.textureManager.load("/title/mojang.png"));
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
        Display.swapBuffers();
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

    public static File getWorkingDirectory() {
        if (workingDirectory == null) {
            workingDirectory = getWorkingDirectory("minecraft");
        }

        return workingDirectory;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static File getWorkingDirectory(String var0) {
        String var1 = System.getProperty("user.home", ".");
        File var2;
        switch (getOs()) {
            case LINUX:
            case SOLARIS:
                var2 = new File(var1, '.' + var0 + '/');
                break;
            case WINDOWS:
                String var3 = System.getenv("APPDATA");
                if (var3 != null) {
                    var2 = new File(var3, "." + var0 + '/');
                } else {
                    var2 = new File(var1, '.' + var0 + '/');
                }
                break;
            case MACOS:
                var2 = new File(var1, "Library/Application Support/" + var0);
                break;
            default:
                var2 = new File(var1, var0 + '/');
        }

        if (!var2.exists() && !var2.mkdirs()) {
            throw new RuntimeException("The working directory could not be created: " + var2);
        } else {
            return var2;
        }
    }

    public static Minecraft__OS getOs() {
        String var0 = System.getProperty("os.name").toLowerCase();
        if (var0.contains("win")) {
            return Minecraft__OS.WINDOWS;
        } else if (var0.contains("mac")) {
            return Minecraft__OS.MACOS;
        } else if (var0.contains("solaris")) {
            return Minecraft__OS.SOLARIS;
        } else if (var0.contains("sunos")) {
            return Minecraft__OS.SOLARIS;
        } else if (var0.contains("linux")) {
            return Minecraft__OS.LINUX;
        } else {
            return var0.contains("unix") ? Minecraft__OS.LINUX : Minecraft__OS.UNKNOWN;
        }
    }

    public WorldStorageSource getWorldStorageSource() {
        return this.worldStorageSource;
    }

    public void openScreen(Screen var1) {
        if (!(this.screen instanceof FatalErrorScreen)) {
            if (this.screen != null) {
                this.screen.removed();
            }

            this.stats.save();
            if (var1 == null && this.world == null) {
                var1 = new TitleScreen();
            } else if (var1 == null && this.player.getHealth() <= 0) {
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

            try {
                if (this.resourceDownloader != null) {
                    this.resourceDownloader.shutdown();
                }
            } catch (Exception var9) {
            }

            this.getLogger().info("Stopping!");

            try {
                this.setWorld(null);
            } catch (Throwable var8) {
            }

            try {
                MemoryTracker.releaseLists();
            } catch (Throwable var7) {
            }

            this.soundEngine.close();
            org.lwjgl.input.Mouse.destroy();
            Keyboard.destroy();
        } finally {
            Display.destroy();
            if (!this.crashed) {
                System.exit(0);
            }
        }

        System.gc();
    }

    @Override
    public void run() {
        this.running = true;

        try {
            this.init();
        } catch (Exception var11) {
            var11.printStackTrace();
            this.gameCrashed(this.populateCrashReport(new CrashReport("Failed to start game", var11)));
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
                        this.textureManager.reload();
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
                CrashReport var2 = this.populateCrashReport(new CrashReport("Unexpected error", var14));
                this.cleanHeap();
                var14.printStackTrace();
                this.gameCrashed(var2);
            }
        } finally {
            this.shutdown();
        }
    }

    private void runGame() {
        if (this.applet != null && !this.applet.isActive()) {
            this.running = false;
        } else {
            Box.getPool().tick();
            if (this.world != null) {
                this.world.getVec3dPool().tick();
            }

            this.profiler.push("root");
            if (this.canvas == null && Display.isCloseRequested()) {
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
            if (this.canvas != null && !this.fullscreen && (this.canvas.getWidth() != this.width || this.canvas.getHeight() != this.height)) {
                this.width = this.canvas.getWidth();
                this.height = this.canvas.getHeight();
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
                this.gui.getChat().addMessage(Screenshot.take(workingDirectory, this.width, this.height));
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
                Display.setDisplayMode(Display.getDesktopDisplayMode());
                this.width = Display.getDisplayMode().getWidth();
                this.height = Display.getDisplayMode().getHeight();
                if (this.width <= 0) {
                    this.width = 1;
                }

                if (this.height <= 0) {
                    this.height = 1;
                }
            } else {
                if (this.canvas != null) {
                    this.width = this.canvas.getWidth();
                    this.height = this.canvas.getHeight();
                } else {
                    this.width = this.initWidth;
                    this.height = this.initHeight;
                }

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

        GL11.glBindTexture(3553, this.textureManager.load("/terrain.png"));
        this.profiler.swap("textures");
        if (!this.paused) {
            this.textureManager.tick();
        }

        if (this.screen == null && this.player != null) {
            if (this.player.getHealth() <= 0) {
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
            } catch (Throwable var6) {
                CrashReport var2 = CrashReport.of(var6, "Updating screen events");
                CrashReportCategory var3 = var2.addCategory("Affected screen");
                var3.add("Screen name", new Minecraft__9(this));
                throw new CrashException(var2);
            }

            if (this.screen != null) {
                try {
                    this.screen.particlesGui.tick();
                } catch (Throwable var5) {
                    CrashReport var12 = CrashReport.of(var5, "Ticking screen particles");
                    CrashReportCategory var15 = var12.addCategory("Affected screen");
                    var15.add("Screen name", new Minecraft__10(this));
                    throw new CrashException(var12);
                }

                try {
                    this.screen.tick();
                } catch (Throwable var4) {
                    CrashReport var13 = CrashReport.of(var4, "Ticking screen");
                    CrashReportCategory var16 = var13.addCategory("Affected screen");
                    var16.add("Screen name", new Minecraft__11(this));
                    throw new CrashException(var13);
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
                    int var17 = org.lwjgl.input.Mouse.getEventDWheel();
                    if (var17 != 0) {
                        this.player.inventory.scrollInHotbar(var17);
                        if (this.options.discreteScroll) {
                            if (var17 > 0) {
                                var17 = 1;
                            }

                            if (var17 < 0) {
                                var17 = -1;
                            }

                            this.options.totalDiscreteScroll += var17 * 0.25F;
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
                                this.textureManager.reload();
                                this.worldRenderer.reload();
                            }

                            if (Keyboard.getEventKey() == 33 && Keyboard.isKeyDown(61)) {
                                boolean var8 = Keyboard.isKeyDown(42) | Keyboard.isKeyDown(54);
                                this.options.set(GameOptions__Option.RENDER_DISTANCE, var8 ? -1 : 1);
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

                        for (int var9 = 0; var9 < 9; var9++) {
                            if (Keyboard.getEventKey() == 2 + var9) {
                                this.player.inventory.selectedSlot = var9;
                            }
                        }

                        if (this.options.debugEnabled && this.options.debugProfilerEnabled) {
                            if (Keyboard.getEventKey() == 11) {
                                this.selectProfilerChartSection(0);
                            }

                            for (int var10 = 0; var10 < 9; var10++) {
                                if (Keyboard.getEventKey() == 2 + var10) {
                                    this.selectProfilerChartSection(var10 + 1);
                                }
                            }
                        }
                    }
                }
            }

            boolean var11 = this.options.chatVisibility != 2;

            while (this.options.inventoryKey.consumeClick()) {
                this.openScreen(new SurvivalInventoryScreen(this.player));
            }

            while (this.options.dropKey.consumeClick()) {
                this.player.dropItem(Screen.isControlDown());
            }

            while (this.options.chatKey.consumeClick() && var11) {
                this.openScreen(new ChatScreen());
            }

            if (this.screen == null && this.options.commandKey.consumeClick() && var11) {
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
                } catch (Throwable var7) {
                    CrashReport var14 = CrashReport.of(var7, "Exception in world tick");
                    if (this.world == null) {
                        CrashReportCategory var18 = var14.addCategory("Affected level");
                        var18.add("Problem", "Level is null!");
                    } else {
                        this.world.populateCrashReport(var14);
                    }

                    throw new CrashException(var14);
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

        this.soundEngine = new SoundEngine();
        this.soundEngine.load(this.options);
        this.resourceDownloader.forceReload();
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
            this.progressRenderer.progressStart(var2);
            this.progressRenderer.progressStage("");
        }

        if (var1 == null && this.world != null) {
            if (this.texturePacks.hasServerTextures()) {
                this.texturePacks.removeServerTextures();
            }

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

    public void loadResource(String var1, File var2) {
        int var3 = var1.indexOf("/");
        String var4 = var1.substring(0, var3);
        var1 = var1.substring(var3 + 1);
        if (var4.equalsIgnoreCase("sound3")) {
            this.soundEngine.loadSound(var1, var2);
        } else if (var4.equalsIgnoreCase("streaming")) {
            this.soundEngine.loadRecord(var1, var2);
        } else if (var4.equalsIgnoreCase("music") || var4.equalsIgnoreCase("newmusic")) {
            this.soundEngine.loadMusic(var1, var2);
        } else if (var4.equalsIgnoreCase("lang")) {
            Language.getInstance().loadLanguageFromResource(var1, var2);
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

    void setDemo(boolean var1) {
        this.demo = var1;
    }

    public final boolean isDemo() {
        return this.demo;
    }

    public ClientNetworkHandler getNetworkHandler() {
        return this.player != null ? this.player.networkHandler : null;
    }

    public static void main(String[] var0) {
        HashMap var1 = new HashMap();
        boolean var2 = false;
        boolean var3 = true;
        boolean var4 = false;
        String var5 = "Player" + getTime() % 1000L;
        if (var0.length > 0) {
            var5 = var0[0];
        }

        String var6 = "-";
        if (var0.length > 1) {
            var6 = var0[1];
        }

        ArrayList var7 = new ArrayList();

        for (int var8 = 2; var8 < var0.length; var8++) {
            String var9 = var0[var8];
            String var10 = var8 == var0.length - 1 ? null : var0[var8 + 1];
            boolean var11 = false;
            if (var9.equals("-demo") || var9.equals("--demo")) {
                var2 = true;
            } else if (var9.equals("--applet")) {
                var3 = false;
            } else if (var9.equals("--password") && var10 != null) {
                String[] var12 = HttpUtil.checkLogin(null, var5, var10);
                if (var12 != null) {
                    var5 = var12[0];
                    var6 = var12[1];
                    var7.add("Logged in insecurely as " + var5);
                } else {
                    var7.add("Could not log in as " + var5 + " with given password");
                }

                var11 = true;
            }

            if (var11) {
                var8++;
            }
        }

        var1.put("demo", "" + var2);
        var1.put("stand-alone", "" + var3);
        var1.put("username", var5);
        var1.put("fullscreen", "" + var4);
        var1.put("sessionid", var6);
        Frame var14 = new Frame();
        var14.setTitle("Minecraft");
        var14.setBackground(Color.BLACK);
        JPanel var15 = new JPanel();
        var14.setLayout(new BorderLayout());
        var15.setPreferredSize(new Dimension(854, 480));
        var14.add(var15, "Center");
        var14.pack();
        var14.setLocationRelativeTo(null);
        var14.setVisible(true);
        var14.addWindowListener(new Minecraft__12());
        Minecraft__1MinecraftAppletStub var16 = new Minecraft__1MinecraftAppletStub(var1);
        MinecraftApplet var17 = new MinecraftApplet();
        var17.setStub(var16);
        var16.setLayout(new BorderLayout());
        var16.add(var17, "Center");
        var16.validate();
        var14.removeAll();
        var14.setLayout(new BorderLayout());
        var14.add(var16, "Center");
        var14.validate();
        var17.init();

        for (String var13 : var7) {
            getInstance().getLogger().info(var13);
        }

        var17.start();
        Runtime.getRuntime().addShutdownHook(new Minecraft__13());
    }

    public static boolean isDisplayGui() {
        return INSTANCE == null || !INSTANCE.options.hideGui;
    }

    public static boolean isFancyGraphicsEnabled() {
        return INSTANCE != null && INSTANCE.options.fancyGraphics;
    }

    public static boolean isAmbientOcclusionEnabled() {
        return INSTANCE != null && INSTANCE.options.ambientOcclusion;
    }

    public boolean isIllegalChatMessage(String var1) {
        return !var1.startsWith("/") ? false : false;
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
        var1.getSystemDetails().add("LWJGL", new Minecraft__14(this));
        var1.getSystemDetails().add("OpenGL", new Minecraft__15(this));
        var1.getSystemDetails().add("Is Modded", new Minecraft__2(this));
        var1.getSystemDetails().add("Type", new Minecraft__3(this));
        var1.getSystemDetails().add("Texture Pack", new Minecraft__4(this));
        var1.getSystemDetails().add("Profiler Position", new Minecraft__5(this));
        var1.getSystemDetails().add("Vec3 Pool Size", new Minecraft__6(this));
        if (this.world != null) {
            this.world.populateCrashReport(var1);
        }

        return var1;
    }

    public static Minecraft getInstance() {
        return INSTANCE;
    }

    public void markTexturesDirty() {
        this.reloadTextures = true;
    }

    @Override
    public void populateSnooper(Snooper var1) {
        var1.put("fps", currentFps);
        var1.put("texpack_name", this.texturePacks.getSelected().getName());
        var1.put("texpack_resolution", this.texturePacks.getSelected().getResolution());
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
        var1.put("applet", this.appletMode);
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

    private static int getMaxTextureSize() {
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

    @Override
    public Logger getLogger() {
        return this.logger;
    }
}

