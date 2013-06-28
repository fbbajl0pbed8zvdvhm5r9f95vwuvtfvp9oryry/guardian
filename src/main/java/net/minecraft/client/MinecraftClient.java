package net.minecraft.client;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GLX;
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
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.Block;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.AchievementNotification;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.ConnectScreen;
import net.minecraft.client.gui.screen.DeathScreen;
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
import net.minecraft.client.resource.AnimationMetadata;
import net.minecraft.client.resource.AnimationMetadataSerializer;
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
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.util.AnError;
import net.minecraft.client.util.GlAllocationUtils;
import net.minecraft.client.util.OperatingSystem;
import net.minecraft.client.util.ScreenshotUtils;
import net.minecraft.client.util.Session;
import net.minecraft.client.util.Window;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.player.ControllablePlayerEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Connection;
import net.minecraft.network.IntegratedConnection;
import net.minecraft.resource.DefaultResourcePack;
import net.minecraft.resource.FoliageColorResourceReloadListener;
import net.minecraft.resource.GrassColorResourceReloadListener;
import net.minecraft.resource.ReloadableResourceManager;
import net.minecraft.resource.ReloadableResourceManagerImpl;
import net.minecraft.resource.ResourceManager;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.stat.StatHandler;
import net.minecraft.stat.Stats;
import net.minecraft.util.Identifier;
import net.minecraft.util.MetadataSerializer;
import net.minecraft.util.Util;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.client.ClientTypeProvider;
import net.minecraft.util.crash.provider.client.ClientVec3dPoolSizeProvider;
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
import net.minecraft.util.logging.LogManager;
import net.minecraft.util.logging.LogManagerImpl;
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
public class MinecraftClient implements Snoopable {
    private static final Identifier MOJANG_LOGO_TEXTURE = new Identifier("textures/gui/title/mojang.png");
    public static byte[] memoryReservedForCrash = new byte[10485760];
    private static final List DISPLAY_MODES = Lists.newArrayList(new DisplayMode(2560, 1600), new DisplayMode(2880, 1800));
    private final LogManager logManager;
    private final File resourcePackDir;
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
    public LivingEntity field_6280;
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
    public SoundSystem field_3759;
    public MouseInput mouse;
    public final File runDirectory;
    private final File assetDirectory;
    private final String gameVersion;
    private final Proxy networkProxy;
    private LevelStorageAccess currentSave;
    private static int currentFps;
    private int blockPlaceDelay;
    private boolean field_3789;
    public StatHandler field_3763;
    private String serverAddress;
    private int serverPort;
    boolean field_3764;
    public boolean focused;
    long sysTime = getTime();
    private int joinPlayerCounter;
    private final boolean isDemo;
    private Connection field_3796;
    private boolean isIntegratedServerRunning;
    public final Profiler profiler = new Profiler();
    private long f3CTime = -1L;
    private ReloadableResourceManager resourceManager;
    private final MetadataSerializer metadataSerializer = new MetadataSerializer();
    private List resourcePacks = Lists.newArrayList();
    private DefaultResourcePack defaultResourcePack;
    private ResourcePackLoader loader;
    private LanguageManager languageManager;
    volatile boolean running = true;
    public String fpsDebugString = "";
    long time = getTime();
    int fpsCounter;
    long debugTime = -1L;
    private String openProfilerSection = "root";

    public MinecraftClient(Session var1, int var2, int var3, boolean var4, boolean var5, File var6, File var7, File var8, Proxy var9, String var10) {
        instance = this;
        this.logManager = new LogManagerImpl("Minecraft-Client", " [CLIENT]", new File(var6, "output-client.log").getAbsolutePath());
        this.runDirectory = var6;
        this.assetDirectory = var7;
        this.resourcePackDir = var8;
        this.gameVersion = var10;
        this.defaultResourcePack = new DefaultResourcePack(this.assetDirectory);
        this.method_5574();
        this.networkProxy = var9;
        this.initializeTimerHackThread();
        this.session = var1;
        this.logManager.info("Setting user: " + var1.getUsername());
        this.logManager.info("(Session ID is " + var1.getSessionId() + ")");
        this.isDemo = var5;
        this.width = var2;
        this.height = var3;
        this.tempWidth = var2;
        this.tempHeight = var3;
        this.fullscreen = var4;
        ImageIO.setUseCache(false);
        Stats.method_2269();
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
        } else if (var1.method_5008(var3, this.getLogManager())) {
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
        Display.setTitle("Minecraft 1.6.1");
        this.getLogManager().info("LWJGL Version: " + Sys.getVersion());
        if (Util.method_6318() != OperatingSystem.MACOS) {
            try {
                Display.setIcon(
                    new ByteBuffer[]{
                        this.method_5578(new File(this.assetDirectory, "/icons/icon_16x16.png")),
                        this.method_5578(new File(this.assetDirectory, "/icons/icon_32x32.png"))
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

        GLX.createContext();
        this.notification = new AchievementNotification(this);
        this.metadataSerializer.register(new TextureMetadataSerializer(), TextureResourceMetadata.class);
        this.metadataSerializer.register(new FontMetadataSerializer(), FontMetadata.class);
        this.metadataSerializer.register(new AnimationMetadataSerializer(), AnimationMetadata.class);
        this.metadataSerializer.register(new PackFormatMetadataSerializer(), ResourcePackMetadata.class);
        this.metadataSerializer.register(new LanguageMetadataSerializer(), LanguageResourceMetadata.class);
        this.currentSave = new AnvilLevelStorage(new File(this.runDirectory, "saves"));
        this.loader = new ResourcePackLoader(this.resourcePackDir, this.defaultResourcePack, this.metadataSerializer, this.options);
        this.resourceManager = new ReloadableResourceManagerImpl(this.metadataSerializer);
        this.languageManager = new LanguageManager(this.metadataSerializer, this.options.language);
        this.resourceManager.registerListener(this.languageManager);
        this.reloadResources();
        this.textureManager = new TextureManager(this.resourceManager);
        this.resourceManager.registerListener(this.textureManager);
        this.field_3759 = new SoundSystem(this.resourceManager, this.options, this.assetDirectory);
        this.resourceManager.registerListener(this.field_3759);
        this.method_2915();
        this.textRenderer = new TextRenderer(this.options, new Identifier("textures/font/ascii.png"), this.textureManager, false);
        if (this.options.language != null) {
            this.textRenderer.setUnicode(this.languageManager.forcesUnicodeFont());
            this.textRenderer.setRightToLeft(this.languageManager.isRightToLeft());
        }

        this.shadowTextRenderer = new TextRenderer(this.options, new Identifier("textures/font/ascii_sga.png"), this.textureManager, false);
        this.resourceManager.registerListener(new GrassColorResourceReloadListener());
        this.resourceManager.registerListener(new FoliageColorResourceReloadListener());
        EntityRenderDispatcher.INSTANCE.heldItemRenderer = new HeldItemRenderer(this);
        this.gameRenderer = new GameRenderer(this);
        this.field_3763 = new StatHandler(this.session, this.runDirectory);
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
        this.textureManager.method_5848(SpriteAtlasTexture.BLOCK_ATLAS_TEX, new SpriteAtlasTexture(0, "textures/blocks/"));
        this.textureManager.method_5848(SpriteAtlasTexture.field_6557, new SpriteAtlasTexture(1, "textures/items/"));
        GL11.glViewport(0, 0, this.width, this.height);
        this.particleManager = new ParticleManager(this.world, this.textureManager);
        this.setGlErrorMessage("Post startup");
        this.inGameHud = new InGameHud(this);
        if (this.serverAddress != null) {
            this.setScreen(new ConnectScreen(new TitleScreen(), this, this.serverAddress, this.serverPort));
        } else {
            this.setScreen(new TitleScreen());
        }

        this.loadingScreenRenderer = new LoadingScreenRenderer(this);
        if (this.options.fullscreen && !this.fullscreen) {
            this.toggleFullscreen();
        }
    }

    public void reloadResources() {
        ArrayList var1 = Lists.newArrayList(this.resourcePacks);

        for (class_1659 var3 : this.loader.getSelectedResourcePacks()) {
            var1.add(var3.method_5913());
        }

        this.languageManager.reloadResourceLanguages(var1);
        this.resourceManager.reload(var1);
        if (this.worldRenderer != null) {
            this.worldRenderer.reload();
        }
    }

    private void method_5574() {
        this.resourcePacks.add(this.defaultResourcePack);
    }

    private ByteBuffer method_5578(File var1) {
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
        if (!var1.contains(var2) && Util.method_6318() == OperatingSystem.MACOS) {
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
        this.textureManager.bindTexture(MOJANG_LOGO_TEXTURE);
        Tessellator var2 = Tessellator.INSTANCE;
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
        Display.update();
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
            this.currentScreen.removed();
        }

        this.field_3763.method_1739();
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
            Window var2 = new Window(this.options, this.width, this.height);
            int var3 = var2.getWidth();
            int var4 = var2.getHeight();
            var1.init(this, var3, var4);
            this.skipGameRender = false;
        } else {
            this.closeScreen();
        }
    }

    private void setGlErrorMessage(String var1) {
        int var2 = GL11.glGetError();
        if (var2 != 0) {
            String var3 = GLU.gluErrorString(var2);
            this.getLogManager().severe("########## GL ERROR ##########");
            this.getLogManager().severe("@ " + var1);
            this.getLogManager().severe(var2 + ": " + var3);
        }
    }

    public void stop() {
        try {
            this.field_3763.method_1739();
            this.getLogManager().info("Stopping!");

            try {
                this.connect(null);
            } catch (Throwable var7) {
            }

            try {
                GlAllocationUtils.method_848();
            } catch (Throwable var6) {
            }

            this.field_3759.stop();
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

                    if (this.field_3789) {
                        this.field_3789 = false;
                        this.reloadResources();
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
                var13.printStackTrace();
                this.printCrashReport(var13.getReport());
            } catch (Throwable var14) {
                CrashReport var16 = this.addSystemDetailsToCrashReport(new CrashReport("Unexpected error", var14));
                this.cleanUpAfterCrash();
                var14.printStackTrace();
                this.printCrashReport(var16);
            }
        } finally {
            this.stop();
        }
    }

    private void runGameLoop() {
        Box.getLocalPool().tick();
        if (this.world != null) {
            this.world.getVectorPool().tick();
        }

        this.profiler.push("root");
        if (Display.isCloseRequested()) {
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
        this.field_3759.method_5989(this.field_3805, this.ticker.tickDelta);
        if (!this.paused) {
            this.field_3759.method_4377();
        }

        this.profiler.pop();
        this.profiler.push("render");
        this.profiler.push("display");
        GL11.glEnable(3553);
        if (!Keyboard.isKeyDown(65)) {
            Display.update();
        }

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
            this.drawProfilerResults(var7);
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
        if (!this.fullscreen && Display.wasResized()) {
            this.width = Display.getWidth();
            this.height = Display.getHeight();
            if (this.width <= 0) {
                this.width = 1;
            }

            if (this.height <= 0) {
                this.height = 1;
            }

            this.onResolutionChanged(this.width, this.height);
        }

        this.setGlErrorMessage("Post render");
        this.fpsCounter++;
        boolean var5 = this.paused;
        this.paused = this.isInSingleplayer() && this.currentScreen != null && this.currentScreen.shouldPauseGame() && !this.server.isPublished();
        if (this.isIntegratedServerRunning() && this.field_3805 != null && this.field_3805.field_1667 != null && this.paused != var5) {
            ((IntegratedConnection)this.field_3805.field_1667.method_1205()).setPaused(this.paused);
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

    private int getMaxFramerate() {
        return this.currentScreen != null && this.currentScreen instanceof TitleScreen ? 2 : this.options.maxFramerate;
    }

    public void cleanUpAfterCrash() {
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
                this.inGameHud.getChatHud().addMessage(ScreenshotUtils.method_886(this.runDirectory, this.width, this.height));
            }
        } else {
            this.field_3764 = false;
        }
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
                this.field_3759.method_4375();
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
                if (this.field_3805.method_4579(var3, var4, var5)) {
                    this.particleManager.method_1293(var3, var4, var5, this.result.side);
                    this.field_3805.swingHand();
                }
            } else {
                this.interactionManager.cancelBlockBreaking();
            }
        }
    }

    private void method_2941(int var1) {
        if (var1 != 0 || this.attackCooldown <= 0) {
            if (var1 == 0) {
                this.field_3805.swingHand();
            }

            if (var1 == 1) {
                this.blockPlaceDelay = 4;
            }

            boolean var2 = true;
            ItemStack var3 = this.field_3805.inventory.getMainHandStack();
            if (this.result == null) {
                if (var1 == 0 && this.interactionManager.hasLimitedAttackSpeed()) {
                    this.attackCooldown = 10;
                }
            } else if (this.result.hitResult == HitResultType.ENTITY) {
                if (var1 == 0) {
                    this.interactionManager.attackEntity(this.field_3805, this.result.entity);
                }

                if (var1 == 1 && this.interactionManager.interactEntity(this.field_3805, this.result.entity)) {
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
                    if (this.interactionManager.method_1229(this.field_3805, this.world, var3, var4, var5, var6, var7, this.result.pos)) {
                        var2 = false;
                        this.field_3805.swingHand();
                    }

                    if (var3 == null) {
                        return;
                    }

                    if (var3.count == 0) {
                        this.field_3805.inventory.main[this.field_3805.inventory.selectedSlot] = null;
                    } else if (var3.count != var8 || this.interactionManager.hasCreativeInventory()) {
                        this.gameRenderer.firstPersonRenderer.resetEquipProgress();
                    }
                }
            }

            if (var2 && var1 == 1) {
                ItemStack var9 = this.field_3805.inventory.getMainHandStack();
                if (var9 != null && this.interactionManager.interactItem(this.field_3805, this.world, var9)) {
                    this.gameRenderer.firstPersonRenderer.resetEquipProgress2();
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
            }

            Display.setFullscreen(this.fullscreen);
            Display.setVSyncEnabled(this.options.vsync);
            Display.update();
        } catch (Exception var2) {
            var2.printStackTrace();
        }
    }

    private void onResolutionChanged(int var1, int var2) {
        this.width = var1 <= 0 ? 1 : var1;
        this.height = var2 <= 0 ? 1 : var2;
        if (this.currentScreen != null) {
            Window var3 = new Window(this.options, var1, var2);
            int var4 = var3.getWidth();
            int var5 = var3.getHeight();
            this.currentScreen.init(this, var4, var5);
        }
    }

    public void tick() {
        if (this.blockPlaceDelay > 0) {
            this.blockPlaceDelay--;
        }

        this.profiler.push("stats");
        this.field_3763.method_1740();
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
                this.currentScreen.handleInput();
            } catch (Throwable var5) {
                CrashReport var2 = CrashReport.create(var5, "Updating screen events");
                CrashReportSection var3 = var2.addElement("Affected screen");
                var3.add("Screen name", new HandlingScreenNameProvider(this));
                throw new CrashException(var2);
            }

            if (this.currentScreen != null) {
                try {
                    this.currentScreen.tick();
                } catch (Throwable var4) {
                    CrashReport var11 = CrashReport.create(var4, "Ticking screen");
                    CrashReportSection var13 = var11.addElement("Affected screen");
                    var13.add("Screen name", new TickingScreenNameProvider(this));
                    throw new CrashException(var11);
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
                    int var14 = Mouse.getEventDWheel();
                    if (var14 != 0) {
                        this.field_3805.inventory.scrollInHotbar(var14);
                        if (this.options.field_953) {
                            if (var14 > 0) {
                                var14 = 1;
                            }

                            if (var14 < 0) {
                                var14 = -1;
                            }

                            this.options.field_956 += var14 * 0.25F;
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
                                this.reloadResources();
                            }

                            if (Keyboard.getEventKey() == 20 && Keyboard.isKeyDown(61)) {
                                this.reloadResources();
                            }

                            if (Keyboard.getEventKey() == 33 && Keyboard.isKeyDown(61)) {
                                boolean var7 = Keyboard.isKeyDown(42) | Keyboard.isKeyDown(54);
                                this.options.setOption(GameOption.RENDER_DISTANCE, var7 ? -1 : 1);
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

                        for (int var8 = 0; var8 < 9; var8++) {
                            if (Keyboard.getEventKey() == 2 + var8) {
                                this.field_3805.inventory.selectedSlot = var8;
                            }
                        }

                        if (this.options.debugEnabled && this.options.debugProfilerEnabled) {
                            if (Keyboard.getEventKey() == 11) {
                                this.handleProfilerKeyPress(0);
                            }

                            for (int var9 = 0; var9 < 9; var9++) {
                                if (Keyboard.getEventKey() == 2 + var9) {
                                    this.handleProfilerKeyPress(var9 + 1);
                                }
                            }
                        }
                    }
                }
            }

            boolean var10 = this.options.chatVisibility != 2;

            while (this.options.inventoryKey.wasPressed()) {
                if (this.interactionManager.hasRidingInventory()) {
                    this.field_3805.method_5712();
                } else {
                    this.setScreen(new SurvivalInventoryScreen(this.field_3805));
                }
            }

            while (this.options.dropKey.wasPressed()) {
                this.field_3805.dropSelectedItem(Screen.hasControlDown());
            }

            while (this.options.chatKey.wasPressed() && var10) {
                this.setScreen(new ChatScreen());
            }

            if (this.currentScreen == null && this.options.commandKey.wasPressed() && var10) {
                this.setScreen(new ChatScreen("/"));
            }

            if (this.field_3805.isUsingItem()) {
                if (!this.options.useKey.pressed) {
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
                    this.method_2941(0);
                }

                while (this.options.useKey.wasPressed()) {
                    this.method_2941(1);
                }

                while (this.options.pickItemKey.wasPressed()) {
                    this.doPick();
                }
            }

            if (this.options.useKey.pressed && this.blockPlaceDelay == 0 && !this.field_3805.isUsingItem()) {
                this.method_2941(1);
            }

            this.method_2925(0, this.currentScreen == null && this.options.attackKey.pressed && this.focused);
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

            if (!this.paused) {
                this.world.setMobSpawning(this.world.difficulty > 0, true);

                try {
                    this.world.tick();
                } catch (Throwable var6) {
                    CrashReport var12 = CrashReport.create(var6, "Exception in world tick");
                    if (this.world == null) {
                        CrashReportSection var15 = var12.addElement("Affected level");
                        var15.add("Problem", "Level is null!");
                    } else {
                        this.world.addToCrashReport(var12);
                    }

                    throw new CrashException(var12);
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
        } else if (this.field_3796 != null) {
            this.profiler.swap("pendingConnection");
            this.field_3796.applyQueuedPackets();
        }

        this.profiler.pop();
        this.sysTime = getTime();
    }

    public void method_2935(String var1, String var2, LevelInfo var3) {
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

        this.field_3763.method_1730(Stats.GAME_STARTED, 1);
        this.server = new IntegratedServer(this, var1, var2, var3);
        this.server.startServerThread();
        this.isIntegratedServerRunning = true;
        this.loadingScreenRenderer.setTitle(I18n.method_5933("menu.loadingLevel"));

        while (!this.server.isLoading()) {
            String var6 = this.server.getServerOperation();
            if (var6 != null) {
                this.loadingScreenRenderer.setTask(I18n.method_5933(var6));
            } else {
                this.loadingScreenRenderer.setTask("");
            }

            try {
                Thread.sleep(200L);
            } catch (InterruptedException var9) {
            }
        }

        this.setScreen(null);

        try {
            ClientLoopbackPlayNetworkHandler var10 = new ClientLoopbackPlayNetworkHandler(this, this.server);
            this.field_3796 = var10.method_1205();
        } catch (IOException var8) {
            this.printCrashReport(this.addSystemDetailsToCrashReport(new CrashReport("Connecting to integrated server", var8)));
        }
    }

    public void connect(ClientWorld var1) {
        this.connect(var1, "");
    }

    public void connect(ClientWorld var1, String var2) {
        this.field_3763.method_1739();
        if (var1 == null) {
            ClientLoopbackPlayNetworkHandler var3 = this.method_2960();
            if (var3 != null) {
                var3.method_1201();
            }

            if (this.field_3796 != null) {
                this.field_3796.close();
            }

            if (this.server != null) {
                this.server.stopRunning();
            }

            this.server = null;
        }

        this.field_6279 = null;
        this.field_3796 = null;
        if (this.loadingScreenRenderer != null) {
            this.loadingScreenRenderer.method_2366(var2);
            this.loadingScreenRenderer.setTask("");
        }

        if (var1 == null && this.world != null) {
            this.setCurrentServerEntry(null);
            this.isIntegratedServerRunning = false;
        }

        this.field_3759.method_1711(null, 0.0F, 0.0F, 0.0F);
        this.field_3759.stopAll();
        this.world = var1;
        if (var1 != null) {
            if (this.worldRenderer != null) {
                this.worldRenderer.setWorld(var1);
            }

            if (this.particleManager != null) {
                this.particleManager.setWorld(var1);
            }

            if (this.field_3805 == null) {
                this.field_3805 = this.interactionManager.method_1232(var1);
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
        if (this.field_3805 != null) {
            var2 = this.field_3805.id;
            this.world.removeEntity(this.field_3805);
        }

        this.field_6279 = null;
        this.field_3805 = this.interactionManager.method_1232(this.world);
        this.field_3805.dimension = var1;
        this.field_6279 = this.field_3805;
        this.field_3805.afterSpawn();
        this.world.spawnEntity(this.field_3805);
        this.interactionManager.flipPlayer(this.field_3805);
        this.field_3805.input = new KeyboardInput(this.options);
        this.field_3805.id = var2;
        this.interactionManager.copyAbilities(this.field_3805);
        if (this.currentScreen instanceof DeathScreen) {
            this.setScreen(null);
        }
    }

    public final boolean isDemo() {
        return this.isDemo;
    }

    public ClientLoopbackPlayNetworkHandler method_2960() {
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

    public boolean method_2943(String var1) {
        return false;
    }

    private void doPick() {
        if (this.result != null) {
            boolean var1 = this.field_3805.abilities.creativeMode;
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
                    if (var11.method_5417() == 2) {
                        var2 = Item.MINECART_FURNACE.id;
                    } else if (var11.method_5417() == 1) {
                        var2 = Item.MINECART_CHEST.id;
                    } else if (var11.method_5417() == 3) {
                        var2 = Item.MINECART_TNT.id;
                    } else if (var11.method_5417() == 5) {
                        var2 = Item.MINECART_HOPPER.id;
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

            this.field_3805.inventory.method_3124(var2, var3, var4, var1);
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
        var1.getSystemDetailsSection().add("Is Modded", new IsClientModdedProvider(this));
        var1.getSystemDetailsSection().add("Type", new ClientTypeProvider(this));
        var1.getSystemDetailsSection().add("Resource Pack", new ResourcePackProvider(this));
        var1.getSystemDetailsSection().add("Profiler Position", new ProfilerPositionProvider(this));
        var1.getSystemDetailsSection().add("Vec3 Pool Size", new ClientVec3dPoolSizeProvider(this));
        if (this.world != null) {
            this.world.addToCrashReport(var1);
        }

        return var1;
    }

    public static MinecraftClient getInstance() {
        return instance;
    }

    @Override
    public void addSnooperInfo(Snooper var1) {
        var1.addSnooper("fps", currentFps);
        var1.addSnooper("texpack_name", this.loader.method_5906());
        var1.addSnooper("vsync_enabled", this.options.vsync);
        var1.addSnooper("display_frequency", Display.getDisplayMode().getFrequency());
        var1.addSnooper("display_type", this.fullscreen ? "fullscreen" : "windowed");
        var1.addSnooper("run_time", (MinecraftServer.getTimeMillis() - var1.getStartTime()) / 60L * 1000L);
        if (this.server != null && this.server.getSnooper() != null) {
            var1.addSnooper("snooper_partner", this.server.getSnooper().getSnooperToken());
        }
    }

    @Override
    public void addSnooper(Snooper var1) {
        var1.addSnooper("opengl_version", GL11.glGetString(7938));
        var1.addSnooper("opengl_vendor", GL11.glGetString(7936));
        var1.addSnooper("client_brand", ClientBrandRetriever.getClientModName());
        var1.addSnooper("launched_version", this.gameVersion);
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

    @Override
    public LogManager getLogManager() {
        return this.logManager;
    }

    public Session getSession() {
        return this.session;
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
}

