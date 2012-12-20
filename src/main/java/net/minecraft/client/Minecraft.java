package net.minecraft.client;

import com.mojang.blaze3d.platform.GLX;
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
import java.util.HashMap;
import java.util.List;
import javax.swing.JPanel;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.client.color.world.FoliageColors;
import net.minecraft.client.color.world.GrassColors;
import net.minecraft.client.color.world.WaterColors;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.AchievementNotification;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.FatalErrorScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.OutOfMemoryScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SleepingChatScreen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.ingame.SurvivalInventoryScreen;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.network.ClientLoopbackPlayNetworkHandler;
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
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.texture.ClockSprite;
import net.minecraft.client.texture.CompassSprite;
import net.minecraft.client.texture.TexturePackManager;
import net.minecraft.client.util.AnError;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.client.util.NetworkUtils;
import net.minecraft.client.util.OperatingSystem;
import net.minecraft.client.util.ScreenshotUtils;
import net.minecraft.client.util.Session;
import net.minecraft.client.util.Window;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.ControllablePlayerEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Connection;
import net.minecraft.network.IntegratedConnection;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.stat.StatHandler;
import net.minecraft.stat.Stats;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Language;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.client.ClientTypeProvider;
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
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.util.profiler.class_840;
import net.minecraft.util.snooper.Snoopable;
import net.minecraft.util.snooper.Snooper;
import net.minecraft.world.SaveHandler;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.LevelProperties;
import net.minecraft.world.level.storage.AnvilLevelStorage;
import net.minecraft.world.level.storage.LevelStorageAccess;
import org.lwjgl.LWJGLException;
import org.lwjgl.Sys;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.DisplayMode;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.PixelFormat;
import org.lwjgl.util.glu.GLU;

@Environment(EnvType.CLIENT)
public abstract class Minecraft implements Runnable, Snoopable {
    public static byte[] memoryReservedForCrash = new byte[10485760];
    private ServerInfo currentServerEntry;
    private static Minecraft instance;
    public ClientPlayerInteractionManager interactionManager;
    private boolean windowFocused = false;
    private boolean crashed = false;
    private CrashReport crashReport;
    public int width;
    public int height;
    private ClientTickTracker ticker = new ClientTickTracker(20.0F);
    private Snooper snooper = new Snooper("client", this);
    public ClientWorld world;
    public WorldRenderer worldRenderer;
    public ControllablePlayerEntity playerEntity;
    public MobEntity cameraEntity;
    public ParticleManager particleManager;
    public Session session = null;
    public String host;
    public Canvas canvas;
    public boolean isApplet = false;
    public volatile boolean paused = false;
    public TextureManager textureManager;
    public TextRenderer textRenderer;
    public TextRenderer shadowTextRenderer;
    public Screen currentScreen = null;
    public LoadingScreenRenderer loadingScreenRenderer;
    public GameRenderer gameRenderer;
    private ResourceDownloadThread resourceDownloadThread;
    private int attackCooldown = 0;
    private int tempWidth;
    private int tempHeight;
    private IntegratedServer server;
    public AchievementNotification notification = new AchievementNotification(this);
    public InGameHud inGameHud;
    public boolean skipGameRender = false;
    public BlockHitResult result = null;
    public GameOptions options;
    protected MinecraftApplet applet;
    public SoundSystem soundSystem = new SoundSystem();
    public MouseInput mouse;
    public TexturePackManager texturePackManager;
    public File runDirectory;
    private LevelStorageAccess currentSave;
    private static int currentFps;
    private int blockPlaceDelay = 0;
    private boolean field_3789;
    public StatHandler statHandler;
    private String serverAddress;
    private int serverPort;
    private class_590 field_3792 = new class_590();
    private class_587 field_3793 = new class_587();
    boolean field_3764 = false;
    public boolean focused = false;
    long sysTime = getTime();
    private int joinPlayerCounter = 0;
    private boolean isDemo;
    private Connection connection;
    private boolean isIntegratedServerRunning;
    public final Profiler profiler = new Profiler();
    private long f3CTime = -1L;
    private static File gameFolder = null;
    public volatile boolean running = true;
    public String fpsDebugString = "";
    long time = getTime();
    int fpsCounter = 0;
    long debugTime = -1L;
    private String openProfilerSection = "root";

    public Minecraft(Canvas var1, MinecraftApplet var2, int var3, int var4, boolean var5) {
        Stats.method_2269();
        this.tempHeight = var4;
        this.windowFocused = var5;
        this.applet = var2;
        ChatMessageS2CPacket.maxSize = 32767;
        this.initializeTimerHackThread();
        this.canvas = var1;
        this.width = var3;
        this.height = var4;
        this.windowFocused = var5;
        instance = this;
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
        this.crashed = true;
        this.onCrash(var1);
    }

    public abstract void onCrash(CrashReport report);

    public void setServer(String var1, int var2) {
        this.serverAddress = var1;
        this.serverPort = var2;
    }

    public void initializeGame() {
        if (this.canvas != null) {
            Graphics var1 = this.canvas.getGraphics();
            if (var1 != null) {
                var1.setColor(Color.BLACK);
                var1.fillRect(0, 0, this.width, this.height);
                var1.dispose();
            }

            Display.setParent(this.canvas);
        } else if (this.windowFocused) {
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

        Display.setTitle("Minecraft Minecraft 1.4.6");
        System.out.println("LWJGL Version: " + Sys.getVersion());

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

        GLX.createContext();
        this.runDirectory = getGameFolder();
        this.currentSave = new AnvilLevelStorage(new File(this.runDirectory, "saves"));
        this.options = new GameOptions(this, this.runDirectory);
        this.texturePackManager = new TexturePackManager(this.runDirectory, this);
        this.textureManager = new TextureManager(this.texturePackManager, this.options);
        this.method_2915();
        this.textRenderer = new TextRenderer(this.options, "/font/default.png", this.textureManager, false);
        this.shadowTextRenderer = new TextRenderer(this.options, "/font/alternate.png", this.textureManager, false);
        if (this.options.language != null) {
            Language.getInstance().setCode(this.options.language);
            this.textRenderer.setUnicode(Language.getInstance().method_638());
            this.textRenderer.setRightToLeft(Language.hasSpecialCharacters(this.options.language));
        }

        WaterColors.setColorMap(this.textureManager.getTexturePackResource("/misc/watercolor.png"));
        GrassColors.setColorMap(this.textureManager.getTexturePackResource("/misc/grasscolor.png"));
        FoliageColors.setColorMap(this.textureManager.getTexturePackResource("/misc/foliagecolor.png"));
        this.gameRenderer = new GameRenderer(this);
        EntityRenderDispatcher.INSTANCE.heldItemRenderer = new HeldItemRenderer(this);
        this.statHandler = new StatHandler(this.session, this.runDirectory);
        AchievementsAndCriterions.TAKING_INVENTORY.setStatFormatter(new class_334(this));
        this.method_2915();
        Mouse.create();
        this.mouse = new MouseInput(this.canvas, this.options);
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
        this.soundSystem.reload(this.options);
        this.textureManager.method_1416(this.field_3793);
        this.textureManager.method_1416(this.field_3792);
        this.textureManager.method_1416(new NetherPortalSprite());
        this.textureManager.method_1416(new CompassSprite(this));
        this.textureManager.method_1416(new ClockSprite(this));
        this.textureManager.method_1416(new class_589());
        this.textureManager.method_1416(new class_586());
        this.textureManager.method_1416(new FireSprite(0));
        this.textureManager.method_1416(new FireSprite(1));
        this.worldRenderer = new WorldRenderer(this, this.textureManager);
        GL11.glViewport(0, 0, this.width, this.height);
        this.particleManager = new ParticleManager(this.world, this.textureManager);

        try {
            this.resourceDownloadThread = new ResourceDownloadThread(this.runDirectory, this);
            this.resourceDownloadThread.start();
        } catch (Exception var3) {
        }

        this.setGlErrorMessage("Post startup");
        this.inGameHud = new InGameHud(this);
        if (this.serverAddress != null) {
            this.openScreen(new ConnectScreen(this, this.serverAddress, this.serverPort));
        } else {
            this.openScreen(new TitleScreen());
        }

        this.loadingScreenRenderer = new LoadingScreenRenderer(this);
        if (this.options.fullscreen && !this.windowFocused) {
            this.toggleFullscreen();
        }
    }

    private void method_2915() {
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
        Tessellator var2 = Tessellator.INSTANCE;
        GL11.glBindTexture(3553, this.textureManager.getTextureFromPath("/title/mojang.png"));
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
        this.method_2924((var1.getWidth() - var3) / 2, (var1.getHeight() - var4) / 2, 0, 0, var3, var4);
        GL11.glDisable(2896);
        GL11.glDisable(2912);
        GL11.glEnable(3008);
        GL11.glAlphaFunc(516, 0.1F);
        Display.swapBuffers();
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

    public static File getGameFolder() {
        if (gameFolder == null) {
            gameFolder = findFolder("minecraft");
        }

        return gameFolder;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public static File findFolder(String var0) {
        String var1 = System.getProperty("user.home", ".");
        File var2;
        switch (method_2940()) {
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

    public static OperatingSystem method_2940() {
        String var0 = System.getProperty("os.name").toLowerCase();
        if (var0.contains("win")) {
            return OperatingSystem.WINDOWS;
        } else if (var0.contains("mac")) {
            return OperatingSystem.MACOS;
        } else if (var0.contains("solaris")) {
            return OperatingSystem.SOLARIS;
        } else if (var0.contains("sunos")) {
            return OperatingSystem.SOLARIS;
        } else if (var0.contains("linux")) {
            return OperatingSystem.LINUX;
        } else {
            return var0.contains("unix") ? OperatingSystem.LINUX : OperatingSystem.UNKNOWN;
        }
    }

    public LevelStorageAccess getCurrentSave() {
        return this.currentSave;
    }

    public void openScreen(Screen var1) {
        if (!(this.currentScreen instanceof FatalErrorScreen)) {
            if (this.currentScreen != null) {
                this.currentScreen.removed();
            }

            this.statHandler.method_1739();
            if (var1 == null && this.world == null) {
                var1 = new TitleScreen();
            } else if (var1 == null && this.playerEntity.method_2600() <= 0) {
                var1 = new DeathScreen();
            }

            if (var1 instanceof TitleScreen) {
                this.options.debugEnabled = false;
                this.inGameHud.getChatHud().clear();
            }

            this.currentScreen = var1;
            if (var1 != null) {
                this.grabMouse();
                Window var2 = new Window(this.options, this.width, this.height);
                int var3 = var2.getWidth();
                int var4 = var2.getHeight();
                var1.method_1028(this, var3, var4);
                this.skipGameRender = false;
            } else {
                this.closeScreen();
            }
        }
    }

    private void setGlErrorMessage(String var1) {
        int var2 = GL11.glGetError();
        if (var2 != 0) {
            String var3 = GLU.gluErrorString(var2);
            System.out.println("########## GL ERROR ##########");
            System.out.println("@ " + var1);
            System.out.println(var2 + ": " + var3);
        }
    }

    public void stop() {
        try {
            this.statHandler.method_1739();

            try {
                if (this.resourceDownloadThread != null) {
                    this.resourceDownloadThread.method_803();
                }
            } catch (Exception var9) {
            }

            System.out.println("Stopping!");

            try {
                this.connect(null);
            } catch (Throwable var8) {
            }

            try {
                GlAllocationUtils.method_848();
            } catch (Throwable var7) {
            }

            this.soundSystem.stop();
            Mouse.destroy();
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
            this.initializeGame();
        } catch (Exception var11) {
            var11.printStackTrace();
            this.printCrashReport(this.addSystemDetailsToCrashReport(new CrashReport("Failed to start game", var11)));
            return;
        }

        try {
            try {
                while (this.running) {
                    if (this.crashed && this.crashReport != null) {
                        this.printCrashReport(this.crashReport);
                        return;
                    }

                    if (this.field_3789) {
                        this.field_3789 = false;
                        this.textureManager.updateAnaglyph3D();
                    }

                    try {
                        this.runGameLoop();
                    } catch (OutOfMemoryError var10) {
                        this.cleanHeap();
                        this.openScreen(new OutOfMemoryScreen());
                        System.gc();
                    }
                }

                return;
            } catch (AnError var12) {
            } catch (CrashException var13) {
                this.addSystemDetailsToCrashReport(var13.getReport());
                this.cleanHeap();
                var13.printStackTrace();
                this.printCrashReport(var13.getReport());
            } catch (Throwable var14) {
                CrashReport var2 = this.addSystemDetailsToCrashReport(new CrashReport("Unexpected error", var14));
                this.cleanHeap();
                var14.printStackTrace();
                this.printCrashReport(var2);
            }
        } finally {
            this.stop();
        }
    }

    private void runGameLoop() {
        if (this.applet != null && !this.applet.isActive()) {
            this.running = false;
        } else {
            Box.getLocalPool().tick();
            if (this.world != null) {
                this.world.getVectorPool().tick();
            }

            this.profiler.push("root");
            if (this.canvas == null && Display.isCloseRequested()) {
                this.scheduleStop();
            }

            if (this.paused && this.world != null) {
                float var1 = this.ticker.tickDelta;
                this.ticker.tick();
                this.ticker.tickDelta = var1;
            } else {
                this.ticker.tick();
            }

            long var6 = System.nanoTime();
            this.profiler.push("tick");

            for (int var3 = 0; var3 < this.ticker.ticksThisFrame; var3++) {
                this.tick();
            }

            this.profiler.swap("preRenderErrors");
            long var7 = System.nanoTime() - var6;
            this.setGlErrorMessage("Pre render");
            BlockRenderer.field_2047 = this.options.fancyGraphics;
            this.profiler.swap("sound");
            this.soundSystem.updateListener(this.playerEntity, this.ticker.tickDelta);
            if (!this.paused) {
                this.soundSystem.method_4377();
            }

            this.profiler.pop();
            this.profiler.push("render");
            this.profiler.push("display");
            GL11.glEnable(3553);
            if (!Keyboard.isKeyDown(65)) {
                Display.update();
            }

            if (this.playerEntity != null && this.playerEntity.isInsideWall()) {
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
            if (!Display.isActive() && this.windowFocused) {
                this.toggleFullscreen();
            }

            if (this.options.debugEnabled && this.options.debugProfilerEnabled) {
                if (!this.profiler.enabled) {
                    this.profiler.reset();
                }

                this.profiler.enabled = true;
                this.method_2926(var7);
            } else {
                this.profiler.enabled = false;
                this.debugTime = System.nanoTime();
            }

            this.notification.tick();
            this.profiler.push("root");
            Thread.yield();
            if (Keyboard.isKeyDown(65)) {
                Display.update();
            }

            this.method_2917();
            if (this.canvas != null && !this.windowFocused && (this.canvas.getWidth() != this.width || this.canvas.getHeight() != this.height)) {
                this.width = this.canvas.getWidth();
                this.height = this.canvas.getHeight();
                if (this.width <= 0) {
                    this.width = 1;
                }

                if (this.height <= 0) {
                    this.height = 1;
                }

                this.method_2923(this.width, this.height);
            }

            this.setGlErrorMessage("Post render");
            this.fpsCounter++;
            boolean var5 = this.paused;
            this.paused = this.isInSingleplayer() && this.currentScreen != null && this.currentScreen.shouldPauseGame() && !this.server.isPublished();
            if (this.isIntegratedServerRunning() && this.playerEntity != null && this.playerEntity.field_1667 != null && this.paused != var5) {
                ((IntegratedConnection)this.playerEntity.field_1667.method_1205()).setPaused(this.paused);
            }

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
            if (this.getMaxFramerate() > 0) {
                Display.sync(GameRenderer.method_1328(this.getMaxFramerate()));
            }
        }
    }

    private int getMaxFramerate() {
        return this.currentScreen != null && this.currentScreen instanceof TitleScreen ? 2 : this.options.maxFramerate;
    }

    public void cleanHeap() {
        try {
            memoryReservedForCrash = new byte[0];
            this.worldRenderer.cleanUp();
        } catch (Throwable var4) {
        }

        try {
            System.gc();
            Box.getLocalPool().clear();
            this.world.getVectorPool().clear();
        } catch (Throwable var3) {
        }

        try {
            System.gc();
            this.connect(null);
        } catch (Throwable var2) {
        }

        System.gc();
    }

    private void method_2917() {
        if (Keyboard.isKeyDown(60)) {
            if (!this.field_3764) {
                this.field_3764 = true;
                this.inGameHud.getChatHud().addMessage(ScreenshotUtils.method_886(gameFolder, this.width, this.height));
            }
        } else {
            this.field_3764 = false;
        }
    }

    private void method_2938(int var1) {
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

    private void method_2926(long var1) {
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
                this.openScreen(null);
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
            this.openScreen(new GameMenuScreen());
            if (this.isInSingleplayer() && !this.server.isPublished()) {
                this.soundSystem.method_4375();
            }
        }
    }

    private void method_2925(int var1, boolean var2) {
        if (!var2) {
            this.attackCooldown = 0;
        }

        if (var1 != 0 || this.attackCooldown <= 0) {
            if (var2 && this.result != null && this.result.hitResult == HitResultType.TILE && var1 == 0) {
                int var3 = this.result.x;
                int var4 = this.result.y;
                int var5 = this.result.z;
                this.interactionManager.method_1239(var3, var4, var5, this.result.side);
                if (this.playerEntity.method_4579(var3, var4, var5)) {
                    this.particleManager.method_1293(var3, var4, var5, this.result.side);
                    this.playerEntity.method_3207();
                }
            } else {
                this.interactionManager.cancelBlockBreaking();
            }
        }
    }

    private void method_2941(int var1) {
        if (var1 != 0 || this.attackCooldown <= 0) {
            if (var1 == 0) {
                this.playerEntity.method_3207();
            }

            if (var1 == 1) {
                this.blockPlaceDelay = 4;
            }

            boolean var2 = true;
            ItemStack var3 = this.playerEntity.inventory.getMainHandStack();
            if (this.result == null) {
                if (var1 == 0 && this.interactionManager.hasLimitedAttackSpeed()) {
                    this.attackCooldown = 10;
                }
            } else if (this.result.hitResult == HitResultType.ENTITY) {
                if (var1 == 0) {
                    this.interactionManager.attackEntity(this.playerEntity, this.result.entity);
                }

                if (var1 == 1 && this.interactionManager.interactEntity(this.playerEntity, this.result.entity)) {
                    var2 = false;
                }
            } else if (this.result.hitResult == HitResultType.TILE) {
                int var4 = this.result.x;
                int var5 = this.result.y;
                int var6 = this.result.z;
                int var7 = this.result.side;
                if (var1 == 0) {
                    this.interactionManager.method_1235(var4, var5, var6, this.result.side);
                } else {
                    int var8 = var3 != null ? var3.count : 0;
                    if (this.interactionManager.method_1229(this.playerEntity, this.world, var3, var4, var5, var6, var7, this.result.pos)) {
                        var2 = false;
                        this.playerEntity.method_3207();
                    }

                    if (var3 == null) {
                        return;
                    }

                    if (var3.count == 0) {
                        this.playerEntity.inventory.main[this.playerEntity.inventory.selectedSlot] = null;
                    } else if (var3.count != var8 || this.interactionManager.hasCreativeInventory()) {
                        this.gameRenderer.firstPersonRenderer.resetEquipProgress();
                    }
                }
            }

            if (var2 && var1 == 1) {
                ItemStack var9 = this.playerEntity.inventory.getMainHandStack();
                if (var9 != null && this.interactionManager.interactItem(this.playerEntity, this.world, var9)) {
                    this.gameRenderer.firstPersonRenderer.resetEquipProgress2();
                }
            }
        }
    }

    public void toggleFullscreen() {
        try {
            this.windowFocused = !this.windowFocused;
            if (this.windowFocused) {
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
                    this.width = this.tempWidth;
                    this.height = this.tempHeight;
                }

                if (this.width <= 0) {
                    this.width = 1;
                }

                if (this.height <= 0) {
                    this.height = 1;
                }
            }

            if (this.currentScreen != null) {
                this.method_2923(this.width, this.height);
            }

            Display.setFullscreen(this.windowFocused);
            Display.setVSyncEnabled(this.options.vsync);
            Display.update();
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    private void method_2923(int var1, int var2) {
        this.width = var1 <= 0 ? 1 : var1;
        this.height = var2 <= 0 ? 1 : var2;
        if (this.currentScreen != null) {
            Window var3 = new Window(this.options, var1, var2);
            int var4 = var3.getWidth();
            int var5 = var3.getHeight();
            this.currentScreen.method_1028(this, var4, var5);
        }
    }

    public void tick() {
        if (this.blockPlaceDelay > 0) {
            this.blockPlaceDelay--;
        }

        this.profiler.push("stats");
        this.statHandler.method_1740();
        this.profiler.swap("gui");
        if (!this.paused) {
            this.inGameHud.tick();
        }

        this.profiler.swap("pick");
        this.gameRenderer.updateTargetedEntity(1.0F);
        this.profiler.swap("gameMode");
        if (!this.paused && this.world != null) {
            this.interactionManager.tick();
        }

        GL11.glBindTexture(3553, this.textureManager.getTextureFromPath("/terrain.png"));
        this.profiler.swap("textures");
        if (!this.paused) {
            this.textureManager.method_1414();
        }

        if (this.currentScreen == null && this.playerEntity != null) {
            if (this.playerEntity.method_2600() <= 0) {
                this.openScreen(null);
            } else if (this.playerEntity.method_2641() && this.world != null) {
                this.openScreen(new SleepingChatScreen());
            }
        } else if (this.currentScreen != null && this.currentScreen instanceof SleepingChatScreen && !this.playerEntity.method_2641()) {
            this.openScreen(null);
        }

        if (this.currentScreen != null) {
            this.attackCooldown = 10000;
        }

        if (this.currentScreen != null) {
            try {
                this.currentScreen.handleInput();
            } catch (Throwable var6) {
                CrashReport var2 = CrashReport.create(var6, "Updating screen events");
                CrashReportSection var3 = var2.addElement("Affected screen");
                var3.add("Screen name", new HandlingScreenNameProvider(this));
                throw new CrashException(var2);
            }

            if (this.currentScreen != null) {
                try {
                    this.currentScreen.field_1235.method_1164();
                } catch (Throwable var5) {
                    CrashReport var12 = CrashReport.create(var5, "Ticking screen particles");
                    CrashReportSection var15 = var12.addElement("Affected screen");
                    var15.add("Screen name", new TickingScreenNameProvider(this));
                    throw new CrashException(var12);
                }

                try {
                    this.currentScreen.tick();
                } catch (Throwable var4) {
                    CrashReport var13 = CrashReport.create(var4, "Ticking screen");
                    CrashReportSection var16 = var13.addElement("Affected screen");
                    var16.add("Screen name", new LaunchedVersionProvider(this));
                    throw new CrashException(var13);
                }
            }
        }

        if (this.currentScreen == null || this.currentScreen.passEvents) {
            this.profiler.swap("mouse");

            while (Mouse.next()) {
                KeyBinding.setKeyPressed(Mouse.getEventButton() - 100, Mouse.getEventButtonState());
                if (Mouse.getEventButtonState()) {
                    KeyBinding.onKeyPressed(Mouse.getEventButton() - 100);
                }

                long var1 = getTime() - this.sysTime;
                if (var1 <= 200L) {
                    int var17 = Mouse.getEventDWheel();
                    if (var17 != 0) {
                        this.playerEntity.inventory.scrollInHotbar(var17);
                        if (this.options.field_953) {
                            if (var17 > 0) {
                                var17 = 1;
                            }

                            if (var17 < 0) {
                                var17 = -1;
                            }

                            this.options.field_956 += var17 * 0.25F;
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

                if (Keyboard.getEventKeyState()) {
                    if (Keyboard.getEventKey() == 87) {
                        this.toggleFullscreen();
                    } else {
                        if (this.currentScreen != null) {
                            this.currentScreen.handleKeyboardInput();
                        } else {
                            if (Keyboard.getEventKey() == 1) {
                                this.openGameMenuScreen();
                            }

                            if (Keyboard.getEventKey() == 31 && Keyboard.isKeyDown(61)) {
                                this.forceReload();
                            }

                            if (Keyboard.getEventKey() == 20 && Keyboard.isKeyDown(61)) {
                                this.textureManager.updateAnaglyph3D();
                            }

                            if (Keyboard.getEventKey() == 33 && Keyboard.isKeyDown(61)) {
                                boolean var8 = Keyboard.isKeyDown(42) | Keyboard.isKeyDown(54);
                                this.options.setOption(GameOption.RENDER_DISTANCE, var8 ? -1 : 1);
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
                                this.options.debugProfilerEnabled = Screen.hasShiftDown();
                            }

                            if (Keyboard.getEventKey() == 63) {
                                this.options.perspective++;
                                if (this.options.perspective > 2) {
                                    this.options.perspective = 0;
                                }
                            }

                            if (Keyboard.getEventKey() == 66) {
                                this.options.smoothCameraEnabled = !this.options.smoothCameraEnabled;
                            }
                        }

                        for (int var9 = 0; var9 < 9; var9++) {
                            if (Keyboard.getEventKey() == 2 + var9) {
                                this.playerEntity.inventory.selectedSlot = var9;
                            }
                        }

                        if (this.options.debugEnabled && this.options.debugProfilerEnabled) {
                            if (Keyboard.getEventKey() == 11) {
                                this.method_2938(0);
                            }

                            for (int var10 = 0; var10 < 9; var10++) {
                                if (Keyboard.getEventKey() == 2 + var10) {
                                    this.method_2938(var10 + 1);
                                }
                            }
                        }
                    }
                }
            }

            boolean var11 = this.options.chatVisibility != 2;

            while (this.options.inventoryKey.wasPressed()) {
                this.openScreen(new SurvivalInventoryScreen(this.playerEntity));
            }

            while (this.options.dropKey.wasPressed()) {
                this.playerEntity.dropSelectedItem(Screen.hasControlDown());
            }

            while (this.options.chatKey.wasPressed() && var11) {
                this.openScreen(new ChatScreen());
            }

            if (this.currentScreen == null && this.options.commandKey.wasPressed() && var11) {
                this.openScreen(new ChatScreen("/"));
            }

            if (this.playerEntity.isUsingItem()) {
                if (!this.options.useKey.pressed) {
                    this.interactionManager.stopUsingItem(this.playerEntity);
                }

                while (this.options.attackKey.wasPressed()) {
                }

                while (this.options.useKey.wasPressed()) {
                }

                while (this.options.pickItemKey.wasPressed()) {
                }
            } else {
                while (this.options.attackKey.wasPressed()) {
                    this.method_2941(0);
                }

                while (this.options.useKey.wasPressed()) {
                    this.method_2941(1);
                }

                while (this.options.pickItemKey.wasPressed()) {
                    this.doPick();
                }
            }

            if (this.options.useKey.pressed && this.blockPlaceDelay == 0 && !this.playerEntity.isUsingItem()) {
                this.method_2941(1);
            }

            this.method_2925(0, this.currentScreen == null && this.options.attackKey.pressed && this.focused);
        }

        if (this.world != null) {
            if (this.playerEntity != null) {
                this.joinPlayerCounter++;
                if (this.joinPlayerCounter == 30) {
                    this.joinPlayerCounter = 0;
                    this.world.loadEntity(this.playerEntity);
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

            if (!this.paused) {
                this.world.setMobSpawning(this.world.difficulty > 0, true);

                try {
                    this.world.tick();
                } catch (Throwable var7) {
                    CrashReport var14 = CrashReport.create(var7, "Exception in world tick");
                    if (this.world == null) {
                        CrashReportSection var18 = var14.addElement("Affected level");
                        var18.add("Problem", "Level is null!");
                    } else {
                        this.world.addToCrashReport(var14);
                    }

                    throw new CrashException(var14);
                }
            }

            this.profiler.swap("animateTick");
            if (!this.paused && this.world != null) {
                this.world
                    .spawnRandomParticles(MathHelper.floor(this.playerEntity.x), MathHelper.floor(this.playerEntity.y), MathHelper.floor(this.playerEntity.z));
            }

            this.profiler.swap("particles");
            if (!this.paused) {
                this.particleManager.tick();
            }
        } else if (this.connection != null) {
            this.profiler.swap("pendingConnection");
            this.connection.applyQueuedPackets();
        }

        this.profiler.pop();
        this.sysTime = getTime();
    }

    private void forceReload() {
        System.out.println("FORCING RELOAD!");
        if (this.soundSystem != null) {
            this.soundSystem.stopAll();
        }

        this.soundSystem = new SoundSystem();
        this.soundSystem.reload(this.options);
        this.resourceDownloadThread.reload();
    }

    public void method_2935(String var1, String var2, LevelInfo var3) {
        this.connect(null);
        System.gc();
        SaveHandler var4 = this.currentSave.createSaveHandler(var1, false);
        LevelProperties var5 = var4.getLevelProperties();
        if (var5 == null && var3 != null) {
            this.statHandler.method_1730(Stats.WORLDS_CREATED, 1);
            var5 = new LevelProperties(var3, var1);
            var4.saveWorld(var5);
        }

        if (var3 == null) {
            var3 = new LevelInfo(var5);
        }

        this.statHandler.method_1730(Stats.GAME_STARTED, 1);
        this.server = new IntegratedServer(this, var1, var2, var3);
        this.server.startServerThread();
        this.isIntegratedServerRunning = true;
        this.loadingScreenRenderer.setTitle(CommonI18n.translate("menu.loadingLevel"));

        while (!this.server.isLoading()) {
            String var6 = this.server.getServerOperation();
            if (var6 != null) {
                this.loadingScreenRenderer.setTask(CommonI18n.translate(var6));
            } else {
                this.loadingScreenRenderer.setTask("");
            }

            try {
                Thread.sleep(200L);
            } catch (InterruptedException var9) {
            }
        }

        this.openScreen(null);

        try {
            ClientLoopbackPlayNetworkHandler var10 = new ClientLoopbackPlayNetworkHandler(this, this.server);
            this.connection = var10.method_1205();
        } catch (IOException var8) {
            this.printCrashReport(this.addSystemDetailsToCrashReport(new CrashReport("Connecting to integrated server", var8)));
        }
    }

    public void connect(ClientWorld var1) {
        this.connect(var1, "");
    }

    public void connect(ClientWorld var1, String var2) {
        this.statHandler.method_1739();
        if (var1 == null) {
            ClientLoopbackPlayNetworkHandler var3 = this.method_2960();
            if (var3 != null) {
                var3.method_1201();
            }

            if (this.connection != null) {
                this.connection.close();
            }

            if (this.server != null) {
                this.server.stopRunning();
            }

            this.server = null;
        }

        this.cameraEntity = null;
        this.connection = null;
        if (this.loadingScreenRenderer != null) {
            this.loadingScreenRenderer.setTitleAndTask(var2);
            this.loadingScreenRenderer.setTask("");
        }

        if (var1 == null && this.world != null) {
            if (this.texturePackManager.isDownloadingTexturePack()) {
                this.texturePackManager.method_1685();
            }

            this.setCurrentServerEntry(null);
            this.isIntegratedServerRunning = false;
        }

        this.soundSystem.method_1711(null, 0.0F, 0.0F, 0.0F);
        this.soundSystem.stopAll();
        this.world = var1;
        if (var1 != null) {
            if (this.worldRenderer != null) {
                this.worldRenderer.setWorld(var1);
            }

            if (this.particleManager != null) {
                this.particleManager.setWorld(var1);
            }

            if (this.playerEntity == null) {
                this.playerEntity = this.interactionManager.method_1232(var1);
                this.interactionManager.flipPlayer(this.playerEntity);
            }

            this.playerEntity.afterSpawn();
            var1.spawnEntity(this.playerEntity);
            this.playerEntity.input = new KeyboardInput(this.options);
            this.interactionManager.copyAbilities(this.playerEntity);
            this.cameraEntity = this.playerEntity;
        } else {
            this.currentSave.clearAll();
            this.playerEntity = null;
        }

        System.gc();
        this.sysTime = 0L;
    }

    public void method_2934(String var1, File var2) {
        int var3 = var1.indexOf("/");
        String var4 = var1.substring(0, var3);
        var1 = var1.substring(var3 + 1);
        if (var4.equalsIgnoreCase("sound3")) {
            this.soundSystem.getSound(var1, var2);
        } else if (var4.equalsIgnoreCase("streaming")) {
            this.soundSystem.getBackgroundMusic(var1, var2);
        } else if (var4.equalsIgnoreCase("music") || var4.equalsIgnoreCase("newmusic")) {
            this.soundSystem.getMusic(var1, var2);
        }
    }

    public String getChunkDebugString() {
        return this.worldRenderer.getChunksDebugString();
    }

    public String getEntitiesDebugString() {
        return this.worldRenderer.getEntitiesDebugString();
    }

    public String getWorldDebugString() {
        return this.world.getDebugString();
    }

    public String getParticleDebugString() {
        return "P: " + this.particleManager.getDebugString() + ". T: " + this.world.addDetailsToCrashReport();
    }

    public void method_2922(int var1) {
        this.world.setDefaultSpawnClient();
        this.world.clearEntities();
        int var2 = 0;
        if (this.playerEntity != null) {
            var2 = this.playerEntity.id;
            this.world.removeEntity(this.playerEntity);
        }

        this.cameraEntity = null;
        this.playerEntity = this.interactionManager.method_1232(this.world);
        this.playerEntity.dimension = var1;
        this.cameraEntity = this.playerEntity;
        this.playerEntity.afterSpawn();
        this.world.spawnEntity(this.playerEntity);
        this.interactionManager.flipPlayer(this.playerEntity);
        this.playerEntity.input = new KeyboardInput(this.options);
        this.playerEntity.id = var2;
        this.interactionManager.copyAbilities(this.playerEntity);
        if (this.currentScreen instanceof DeathScreen) {
            this.openScreen(null);
        }
    }

    void setDemo(boolean var1) {
        this.isDemo = var1;
    }

    public final boolean isDemo() {
        return this.isDemo;
    }

    public ClientLoopbackPlayNetworkHandler method_2960() {
        return this.playerEntity != null ? this.playerEntity.field_1667 : null;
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

        for (int var7 = 2; var7 < var0.length; var7++) {
            String var8 = var0[var7];
            String var9 = var7 == var0.length - 1 ? null : var0[var7 + 1];
            boolean var10 = false;
            if (var8.equals("-demo") || var8.equals("--demo")) {
                var2 = true;
            } else if (var8.equals("--applet")) {
                var3 = false;
            } else if (var8.equals("--password") && var9 != null) {
                String[] var11 = NetworkUtils.method_4414(var5, var9);
                if (var11 != null) {
                    var5 = var11[0];
                    var6 = var11[1];
                    System.out.println("Logged in insecurely as " + var5 + " - sessionId is " + var6);
                } else {
                    System.out.println("Could not log in as " + var5 + " with given password");
                }

                var10 = true;
            }

            if (var10) {
                var7++;
            }
        }

        var1.put("demo", "" + var2);
        var1.put("stand-alone", "" + var3);
        var1.put("username", var5);
        var1.put("fullscreen", "" + var4);
        var1.put("sessionid", var6);
        Frame var12 = new Frame();
        var12.setTitle("Minecraft");
        var12.setBackground(Color.BLACK);
        JPanel var13 = new JPanel();
        var12.setLayout(new BorderLayout());
        var13.setPreferredSize(new Dimension(854, 480));
        var12.add(var13, "Center");
        var12.pack();
        var12.setLocationRelativeTo(null);
        var12.setVisible(true);
        var12.addWindowListener(new MinecraftWindowEventListener());
        MinecraftAppletStub var14 = new MinecraftAppletStub(var1);
        MinecraftApplet var15 = new MinecraftApplet();
        var15.setStub(var14);
        var14.setLayout(new BorderLayout());
        var14.add(var15, "Center");
        var14.validate();
        var12.removeAll();
        var12.setLayout(new BorderLayout());
        var12.add(var14, "Center");
        var12.validate();
        var15.init();
        var15.start();
        Runtime.getRuntime().addShutdownHook(new MinecraftShutdownHook());
    }

    public static boolean isHudEnabled() {
        return instance == null || !instance.options.hudHidden;
    }

    public static boolean isFancyGraphicsEnabled() {
        return instance != null && instance.options.fancyGraphics;
    }

    public static boolean isAmbientOcclusionEnabled() {
        return instance != null && instance.options.ambientOcculsion;
    }

    public static boolean isDebugEnabled() {
        return instance != null && instance.options.debugEnabled;
    }

    public boolean isCommand(String var1) {
        return !var1.startsWith("/") ? false : false;
    }

    private void doPick() {
        if (this.result != null) {
            boolean var1 = this.playerEntity.abilities.creativeMode;
            int var3 = 0;
            boolean var4 = false;
            int var2;
            if (this.result.hitResult == HitResultType.TILE) {
                int var5 = this.result.x;
                int var6 = this.result.y;
                int var7 = this.result.z;
                Block var8 = Block.BLOCKS[this.world.getBlock(var5, var6, var7)];
                if (var8 == null) {
                    return;
                }

                var2 = var8.method_407(this.world, var5, var6, var7);
                if (var2 == 0) {
                    return;
                }

                var4 = Item.ITEMS[var2].isUnbreakable();
                int var9 = var2 < 256 && !Block.BLOCKS[var8.id].isFlowerPot() ? var2 : var8.id;
                var3 = Block.BLOCKS[var9].method_463(this.world, var5, var6, var7);
            } else {
                if (this.result.hitResult != HitResultType.ENTITY || this.result.entity == null || !var1) {
                    return;
                }

                if (this.result.entity instanceof PaintingEntity) {
                    var2 = Item.PAINTING.id;
                } else if (this.result.entity instanceof ItemFrameEntity) {
                    ItemFrameEntity var10 = (ItemFrameEntity)this.result.entity;
                    if (var10.getHeldItemStack() == null) {
                        var2 = Item.ITEM_FRAME.id;
                    } else {
                        var2 = var10.getHeldItemStack().id;
                        var3 = var10.getHeldItemStack().getData();
                        var4 = true;
                    }
                } else if (this.result.entity instanceof AbstractMinecartEntity) {
                    AbstractMinecartEntity var11 = (AbstractMinecartEntity)this.result.entity;
                    if (var11.field_3897 == 2) {
                        var2 = Item.MINECART_FURNACE.id;
                    } else if (var11.field_3897 == 1) {
                        var2 = Item.MINECART_CHEST.id;
                    } else {
                        var2 = Item.MINECART.id;
                    }
                } else if (this.result.entity instanceof BoatEntity) {
                    var2 = Item.BOAT.id;
                } else {
                    var2 = Item.SPAWN_EGG.id;
                    var3 = EntityType.getIdByEntity(this.result.entity);
                    var4 = true;
                    if (var3 <= 0 || !EntityType.field_3267.containsKey(var3)) {
                        return;
                    }
                }
            }

            this.playerEntity.inventory.method_3124(var2, var3, var4, var1);
            if (var1) {
                int var12 = this.playerEntity.playerScreenHandler.slots.size() - 9 + this.playerEntity.inventory.selectedSlot;
                this.interactionManager.clickCreativeStack(this.playerEntity.inventory.getInvStack(this.playerEntity.inventory.selectedSlot), var12);
            }
        }
    }

    public CrashReport addSystemDetailsToCrashReport(CrashReport var1) {
        var1.getSystemDetailsSection().add("LWJGL", new LWJGLProvider(this));
        var1.getSystemDetailsSection().add("OpenGL", new OpenGLProvider(this));
        var1.getSystemDetailsSection().add("Is Modded", new IsClientModdedProvider(this));
        var1.getSystemDetailsSection().add("Type", new ClientTypeProvider(this));
        var1.getSystemDetailsSection().add("Texture Pack", new ResourcePackProvider(this));
        var1.getSystemDetailsSection().add("Profiler Position", new CurrentLanguageProvider(this));
        var1.getSystemDetailsSection().add("Vec3 Pool Size", new ProfilerPositionProvider(this));
        if (this.world != null) {
            this.world.addToCrashReport(var1);
        }

        return var1;
    }

    public static Minecraft getMinecraft() {
        return instance;
    }

    public void method_2966() {
        this.field_3789 = true;
    }

    @Override
    public void addSnooperInfo(Snooper var1) {
        var1.addSnooper("fps", currentFps);
        var1.addSnooper("texpack_name", this.texturePackManager.getCurrentTexturePack().getName());
        var1.addSnooper("texpack_resolution", this.texturePackManager.getCurrentTexturePack().getResolution());
        var1.addSnooper("vsync_enabled", this.options.vsync);
        var1.addSnooper("display_frequency", Display.getDisplayMode().getFrequency());
        var1.addSnooper("display_type", this.windowFocused ? "fullscreen" : "windowed");
        if (this.server != null && this.server.getSnooper() != null) {
            var1.addSnooper("snooper_partner", this.server.getSnooper().getSnooperToken());
        }
    }

    @Override
    public void addSnooper(Snooper var1) {
        var1.addSnooper("opengl_version", GL11.glGetString(7938));
        var1.addSnooper("opengl_vendor", GL11.glGetString(7936));
        var1.addSnooper("client_brand", ClientBrandRetriever.getClientModName());
        var1.addSnooper("applet", this.isApplet);
        ContextCapabilities var2 = GLContext.getCapabilities();
        var1.addSnooper("gl_caps[ARB_multitexture]", var2.GL_ARB_multitexture);
        var1.addSnooper("gl_caps[ARB_multisample]", var2.GL_ARB_multisample);
        var1.addSnooper("gl_caps[ARB_texture_cube_map]", var2.GL_ARB_texture_cube_map);
        var1.addSnooper("gl_caps[ARB_vertex_blend]", var2.GL_ARB_vertex_blend);
        var1.addSnooper("gl_caps[ARB_matrix_palette]", var2.GL_ARB_matrix_palette);
        var1.addSnooper("gl_caps[ARB_vertex_program]", var2.GL_ARB_vertex_program);
        var1.addSnooper("gl_caps[ARB_vertex_shader]", var2.GL_ARB_vertex_shader);
        var1.addSnooper("gl_caps[ARB_fragment_program]", var2.GL_ARB_fragment_program);
        var1.addSnooper("gl_caps[ARB_fragment_shader]", var2.GL_ARB_fragment_shader);
        var1.addSnooper("gl_caps[ARB_shader_objects]", var2.GL_ARB_shader_objects);
        var1.addSnooper("gl_caps[ARB_vertex_buffer_object]", var2.GL_ARB_vertex_buffer_object);
        var1.addSnooper("gl_caps[ARB_framebuffer_object]", var2.GL_ARB_framebuffer_object);
        var1.addSnooper("gl_caps[ARB_pixel_buffer_object]", var2.GL_ARB_pixel_buffer_object);
        var1.addSnooper("gl_caps[ARB_uniform_buffer_object]", var2.GL_ARB_uniform_buffer_object);
        var1.addSnooper("gl_caps[ARB_texture_non_power_of_two]", var2.GL_ARB_texture_non_power_of_two);
        var1.addSnooper("gl_caps[gl_max_vertex_uniforms]", GL11.glGetInteger(35658));
        var1.addSnooper("gl_caps[gl_max_fragment_uniforms]", GL11.glGetInteger(35657));
        var1.addSnooper("gl_max_texture_size", getMaxTextureSize());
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
        return this.options.snopperEnabled;
    }

    public void setCurrentServerEntry(ServerInfo var1) {
        this.currentServerEntry = var1;
    }

    public ServerInfo getCurrentServerEntryInfo() {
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

    public boolean isWindowFocused() {
        return this.windowFocused;
    }
}

