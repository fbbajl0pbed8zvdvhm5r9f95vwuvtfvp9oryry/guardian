package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Session;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.options.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.options.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.LanguageButton;
import net.minecraft.client.realms.RealmsClient;
import net.minecraft.client.realms.RealmsException;
import net.minecraft.client.realms.gui.screen.OutdatedVersionScreen;
import net.minecraft.client.realms.gui.screen.RealmsMainScreen;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.DemoServerWorld;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.Project;

@Environment(EnvType.CLIENT)
public class TitleScreen extends Screen implements ConfirmationListener {
    private static final AtomicInteger mcoAvailabilityCheckerCount = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Random RANDOM = new Random();
    private float ticks;
    private String splashText;
    private ButtonWidget buttonResetDemo;
    private int time;
    private DynamicTexture defualtBackgroundImage;
    private boolean realmsEnabled = true;
    private static boolean isRealmsChecked;
    private static boolean isRealmsAvailable;
    private final Object threadedLock = new Object();
    private String outdatedGpuWarning;
    private String warningInfo;
    private String warningInfoLink;
    private static final Identifier SPLASHES_LOCATION = new Identifier("texts/splashes.txt");
    private static final Identifier TITLE_LOCATION = new Identifier("textures/gui/title/minecraft.png");
    private static final Identifier[] PANORAMA_LOCATIONS = new Identifier[]{
        new Identifier("textures/gui/title/background/panorama_0.png"),
        new Identifier("textures/gui/title/background/panorama_1.png"),
        new Identifier("textures/gui/title/background/panorama_2.png"),
        new Identifier("textures/gui/title/background/panorama_3.png"),
        new Identifier("textures/gui/title/background/panorama_4.png"),
        new Identifier("textures/gui/title/background/panorama_5.png")
    };
    public static final String MORE_INFO = "Please click " + Formatting.UNDERLINE + "here" + Formatting.RESET + " for more information.";
    private int warningTextWidth;
    private int outdatedGpuTextWidth;
    private int x1;
    private int y1;
    private int x2;
    private int y2;
    private Identifier backgroundLocation;
    private ButtonWidget realmsButton;

    public TitleScreen() {
        this.warningInfo = MORE_INFO;
        this.splashText = "missingno";
        BufferedReader var1 = null;

        try {
            ArrayList var2 = Lists.newArrayList();
            var1 = new BufferedReader(
                new InputStreamReader(Minecraft.getInstance().getResourceManager().getResource(SPLASHES_LOCATION).asStream(), Charsets.UTF_8)
            );

            String var3;
            while ((var3 = var1.readLine()) != null) {
                var3 = var3.trim();
                if (!var3.isEmpty()) {
                    var2.add(var3);
                }
            }

            if (!var2.isEmpty()) {
                do {
                    this.splashText = (String)var2.get(RANDOM.nextInt(var2.size()));
                } while (this.splashText.hashCode() == 125780783);
            }
        } catch (IOException var12) {
        } finally {
            if (var1 != null) {
                try {
                    var1.close();
                } catch (IOException var11) {
                }
            }
        }

        this.ticks = RANDOM.nextFloat();
        this.outdatedGpuWarning = "";
        if (!GLContext.getCapabilities().OpenGL20 && !GLX.isNextGen()) {
            this.outdatedGpuWarning = I18n.translate("title.oldgl1");
            this.warningInfo = I18n.translate("title.oldgl2");
            this.warningInfoLink = "https://help.mojang.com/customer/portal/articles/325948?ref=game";
        }
    }

    @Override
    public void tick() {
        this.time++;
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    @Override
    protected void keyPressed(char var1, int var2) {
    }

    @Override
    public void init() {
        this.defualtBackgroundImage = new DynamicTexture(256, 256);
        this.backgroundLocation = this.minecraft.getTextureManager().register("background", this.defualtBackgroundImage);
        Calendar var1 = Calendar.getInstance();
        var1.setTime(new Date());
        if (var1.get(2) + 1 == 11 && var1.get(5) == 9) {
            this.splashText = "Happy birthday, ez!";
        } else if (var1.get(2) + 1 == 6 && var1.get(5) == 1) {
            this.splashText = "Happy birthday, Notch!";
        } else if (var1.get(2) + 1 == 12 && var1.get(5) == 24) {
            this.splashText = "Merry X-mas!";
        } else if (var1.get(2) + 1 == 1 && var1.get(5) == 1) {
            this.splashText = "Happy new year!";
        } else if (var1.get(2) + 1 == 10 && var1.get(5) == 31) {
            this.splashText = "OOoooOOOoooo! Spooky!";
        }

        byte var2 = 24;
        int var3 = this.height / 4 + 48;
        if (this.minecraft.isDemo()) {
            this.initWidgetsDemo(var3, 24);
        } else {
            this.initWidgetsNormal(var3, 24);
        }

        this.checkRealmsAvailability();
        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, var3 + 72 + 12, 98, 20, I18n.translate("menu.options")));
        this.buttons.add(new ButtonWidget(4, this.width / 2 + 2, var3 + 72 + 12, 98, 20, I18n.translate("menu.quit")));
        this.buttons.add(new LanguageButton(5, this.width / 2 - 124, var3 + 72 + 12));
        synchronized (this.threadedLock) {
            this.outdatedGpuTextWidth = this.textRenderer.getWidth(this.outdatedGpuWarning);
            this.warningTextWidth = this.textRenderer.getWidth(this.warningInfo);
            int var5 = Math.max(this.outdatedGpuTextWidth, this.warningTextWidth);
            this.x1 = (this.width - var5) / 2;
            this.y1 = ((ButtonWidget)this.buttons.get(0)).y - 24;
            this.x2 = this.x1 + var5;
            this.y2 = this.y1 + 24;
        }
    }

    private void checkRealmsAvailability() {
        if (this.realmsEnabled) {
            if (!isRealmsChecked) {
                isRealmsChecked = true;
                new TitleScreen__58878537(this, "MCO Availability Checker #" + mcoAvailabilityCheckerCount.incrementAndGet()).start();
            } else if (isRealmsAvailable) {
                this.setRealmsButtonVisible();
            }
        }
    }

    private void setRealmsButtonVisible() {
        this.realmsButton.visible = true;
    }

    private void initWidgetsNormal(int var1, int var2) {
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, var1, I18n.translate("menu.singleplayer")));
        this.buttons.add(new ButtonWidget(2, this.width / 2 - 100, var1 + var2 * 1, I18n.translate("menu.multiplayer")));
        this.buttons.add(this.realmsButton = new ButtonWidget(14, this.width / 2 - 100, var1 + var2 * 2, I18n.translate("menu.online")));
        this.realmsButton.visible = false;
    }

    private void initWidgetsDemo(int var1, int var2) {
        this.buttons.add(new ButtonWidget(11, this.width / 2 - 100, var1, I18n.translate("menu.playdemo")));
        this.buttons.add(this.buttonResetDemo = new ButtonWidget(12, this.width / 2 - 100, var1 + var2 * 1, I18n.translate("menu.resetdemo")));
        WorldStorageSource var3 = this.minecraft.getWorldStorageSource();
        WorldData var4 = var3.getData("Demo_World");
        if (var4 == null) {
            this.buttonResetDemo.active = false;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.minecraft.openScreen(new OptionsScreen(this, this.minecraft.options));
        }

        if (var1.id == 5) {
            this.minecraft.openScreen(new LanguageOptionsScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()));
        }

        if (var1.id == 1) {
            this.minecraft.openScreen(new SelectWorldScreen(this));
        }

        if (var1.id == 2) {
            this.minecraft.openScreen(new MultiplayerScreen(this));
        }

        if (var1.id == 14 && this.realmsButton.visible) {
            this.openRealmsScreen();
        }

        if (var1.id == 4) {
            this.minecraft.stop();
        }

        if (var1.id == 11) {
            this.minecraft.startGame("Demo_World", "Demo_World", DemoServerWorld.SETTINGS);
        }

        if (var1.id == 12) {
            WorldStorageSource var2 = this.minecraft.getWorldStorageSource();
            WorldData var3 = var2.getData("Demo_World");
            if (var3 != null) {
                ConfirmScreen var4 = SelectWorldScreen.getDeleteWarningPrompt(this, var3.getName(), 12);
                this.minecraft.openScreen(var4);
            }
        }
    }

    private void openRealmsScreen() {
        Session var1 = this.minecraft.getSession();
        RealmsClient var2 = new RealmsClient(var1.getSessionId(), var1.getUsername(), "14w28a", Minecraft.getInstance().getNetworkProxy());

        try {
            if (var2.clientOutdated()) {
                this.minecraft.openScreen(new OutdatedVersionScreen(this));
            } else {
                this.minecraft.openScreen(new RealmsMainScreen(this));
            }
        } catch (RealmsException var4) {
            LOGGER.error("Couldn't connect to realms");
        } catch (IOException var5) {
            LOGGER.error("Couldn't connect to realms");
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1 && var2 == 12) {
            WorldStorageSource var6 = this.minecraft.getWorldStorageSource();
            var6.flush();
            var6.delete("Demo_World");
            this.minecraft.openScreen(this);
        } else if (var2 == 13) {
            if (var1) {
                try {
                    Class var3 = Class.forName("java.awt.Desktop");
                    Object var4 = var3.getMethod("getDesktop").invoke(null);
                    var3.getMethod("browse", URI.class).invoke(var4, new URI(this.warningInfoLink));
                } catch (Throwable var5) {
                    LOGGER.error("Couldn't open link", var5);
                }
            }

            this.minecraft.openScreen(this);
        }
    }

    private void drawBackgroundBase(int var1, int var2, float var3) {
        Tesselator var4 = Tesselator.getInstance();
        BufferBuilder var5 = var4.getBuffer();
        GlStateManager.matrixMode(5889);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        Project.gluPerspective(120.0F, 1.0F, 0.05F, 10.0F);
        GlStateManager.matrixMode(5888);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.rotatef(180.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotatef(90.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.enableBlend();
        GlStateManager.disableAlphaTest();
        GlStateManager.disableCull();
        GlStateManager.depthMask(false);
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        byte var6 = 8;

        for (int var7 = 0; var7 < var6 * var6; var7++) {
            GlStateManager.pushMatrix();
            float var8 = ((float)(var7 % var6) / var6 - 0.5F) / 64.0F;
            float var9 = ((float)(var7 / var6) / var6 - 0.5F) / 64.0F;
            float var10 = 0.0F;
            GlStateManager.translatef(var8, var9, var10);
            GlStateManager.rotatef(MathHelper.sin((this.time + var3) / 400.0F) * 25.0F + 20.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(-(this.time + var3) * 0.1F, 0.0F, 1.0F, 0.0F);

            for (int var11 = 0; var11 < 6; var11++) {
                GlStateManager.pushMatrix();
                if (var11 == 1) {
                    GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
                }

                if (var11 == 2) {
                    GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                if (var11 == 3) {
                    GlStateManager.rotatef(-90.0F, 0.0F, 1.0F, 0.0F);
                }

                if (var11 == 4) {
                    GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                }

                if (var11 == 5) {
                    GlStateManager.rotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                }

                this.minecraft.getTextureManager().bind(PANORAMA_LOCATIONS[var11]);
                var5.begin();
                var5.color(16777215, 255 / (var7 + 1));
                float var12 = 0.0F;
                var5.vertex(-1.0, -1.0, 1.0, 0.0F + var12, 0.0F + var12);
                var5.vertex(1.0, -1.0, 1.0, 1.0F - var12, 0.0F + var12);
                var5.vertex(1.0, 1.0, 1.0, 1.0F - var12, 1.0F - var12);
                var5.vertex(-1.0, 1.0, 1.0, 0.0F + var12, 1.0F - var12);
                var4.end();
                GlStateManager.popMatrix();
            }

            GlStateManager.popMatrix();
            GlStateManager.colorMask(true, true, true, false);
        }

        var5.offset(0.0, 0.0, 0.0);
        GlStateManager.colorMask(true, true, true, true);
        GlStateManager.matrixMode(5889);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(5888);
        GlStateManager.popMatrix();
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableDepthTest();
    }

    private void drawBackgroundImage(float var1) {
        this.minecraft.getTextureManager().bind(this.backgroundLocation);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, 256, 256);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.colorMask(true, true, true, false);
        Tesselator var2 = Tesselator.getInstance();
        BufferBuilder var3 = var2.getBuffer();
        var3.begin();
        GlStateManager.disableAlphaTest();
        byte var4 = 3;

        for (int var5 = 0; var5 < var4; var5++) {
            var3.color(1.0F, 1.0F, 1.0F, 1.0F / (var5 + 1));
            int var6 = this.width;
            int var7 = this.height;
            float var8 = (var5 - var4 / 2) / 256.0F;
            var3.vertex(var6, var7, this.drawOffset, 0.0F + var8, 1.0);
            var3.vertex(var6, 0.0, this.drawOffset, 1.0F + var8, 1.0);
            var3.vertex(0.0, 0.0, this.drawOffset, 1.0F + var8, 0.0);
            var3.vertex(0.0, var7, this.drawOffset, 0.0F + var8, 0.0);
        }

        var2.end();
        GlStateManager.enableAlphaTest();
        GlStateManager.colorMask(true, true, true, true);
    }

    private void drawBackground(int var1, int var2, float var3) {
        this.minecraft.getRenderTarget().unbindWrite();
        GlStateManager.viewport(0, 0, 256, 256);
        this.drawBackgroundBase(var1, var2, var3);
        this.drawBackgroundImage(var3);
        this.drawBackgroundImage(var3);
        this.drawBackgroundImage(var3);
        this.drawBackgroundImage(var3);
        this.drawBackgroundImage(var3);
        this.drawBackgroundImage(var3);
        this.drawBackgroundImage(var3);
        this.minecraft.getRenderTarget().bindWrite(true);
        GlStateManager.viewport(0, 0, this.minecraft.width, this.minecraft.height);
        Tesselator var4 = Tesselator.getInstance();
        BufferBuilder var5 = var4.getBuffer();
        var5.begin();
        float var6 = this.width > this.height ? 120.0F / this.width : 120.0F / this.height;
        float var7 = this.height * var6 / 256.0F;
        float var8 = this.width * var6 / 256.0F;
        var5.color(1.0F, 1.0F, 1.0F, 1.0F);
        int var9 = this.width;
        int var10 = this.height;
        var5.vertex(0.0, var10, this.drawOffset, 0.5F - var7, 0.5F + var8);
        var5.vertex(var9, var10, this.drawOffset, 0.5F - var7, 0.5F - var8);
        var5.vertex(var9, 0.0, this.drawOffset, 0.5F + var7, 0.5F - var8);
        var5.vertex(0.0, 0.0, this.drawOffset, 0.5F + var7, 0.5F + var8);
        var4.end();
    }

    @Override
    public void render(int var1, int var2, float var3) {
        GlStateManager.disableAlphaTest();
        this.drawBackground(var1, var2, var3);
        GlStateManager.enableAlphaTest();
        Tesselator var4 = Tesselator.getInstance();
        BufferBuilder var5 = var4.getBuffer();
        short var6 = 274;
        int var7 = this.width / 2 - var6 / 2;
        byte var8 = 30;
        this.fillGradient(0, 0, this.width, this.height, -2130706433, 16777215);
        this.fillGradient(0, 0, this.width, this.height, 0, Integer.MIN_VALUE);
        this.minecraft.getTextureManager().bind(TITLE_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.ticks < 1.0E-4) {
            this.drawTexture(var7 + 0, var8 + 0, 0, 0, 99, 44);
            this.drawTexture(var7 + 99, var8 + 0, 129, 0, 27, 44);
            this.drawTexture(var7 + 99 + 26, var8 + 0, 126, 0, 3, 44);
            this.drawTexture(var7 + 99 + 26 + 3, var8 + 0, 99, 0, 26, 44);
            this.drawTexture(var7 + 155, var8 + 0, 0, 45, 155, 44);
        } else {
            this.drawTexture(var7 + 0, var8 + 0, 0, 0, 155, 44);
            this.drawTexture(var7 + 155, var8 + 0, 0, 45, 155, 44);
        }

        var5.color(-1);
        GlStateManager.pushMatrix();
        GlStateManager.translatef(this.width / 2 + 90, 70.0F, 0.0F);
        GlStateManager.rotatef(-20.0F, 0.0F, 0.0F, 1.0F);
        float var9 = 1.8F - MathHelper.abs(MathHelper.sin((float)(Minecraft.getTime() % 1000L) / 1000.0F * (float) Math.PI * 2.0F) * 0.1F);
        var9 = var9 * 100.0F / (this.textRenderer.getWidth(this.splashText) + 32);
        GlStateManager.scalef(var9, var9, var9);
        this.drawCenteredString(this.textRenderer, this.splashText, 0, -8, -256);
        GlStateManager.popMatrix();
        String var10 = "Minecraft 14w28a";
        if (this.minecraft.isDemo()) {
            var10 = var10 + " Demo";
        }

        this.drawString(this.textRenderer, var10, 2, this.height - 10, -1);
        String var11 = "Copyright Mojang AB. Do not distribute!";
        this.drawString(this.textRenderer, var11, this.width - this.textRenderer.getWidth(var11) - 2, this.height - 10, -1);
        if (this.outdatedGpuWarning != null && this.outdatedGpuWarning.length() > 0) {
            fill(this.x1 - 2, this.y1 - 2, this.x2 + 2, this.y2 - 1, 1428160512);
            this.drawString(this.textRenderer, this.outdatedGpuWarning, this.x1, this.y1, -1);
            this.drawString(this.textRenderer, this.warningInfo, (this.width - this.warningTextWidth) / 2, ((ButtonWidget)this.buttons.get(0)).y - 12, -1);
        }

        super.render(var1, var2, var3);
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        synchronized (this.threadedLock) {
            if (this.outdatedGpuWarning.length() > 0 && var1 >= this.x1 && var1 <= this.x2 && var2 >= this.y1 && var2 <= this.y2) {
                ConfirmChatLinkScreen var5 = new ConfirmChatLinkScreen(this, this.warningInfoLink, 13, true);
                var5.noWarning();
                this.minecraft.openScreen(var5);
            }
        }
    }
}

