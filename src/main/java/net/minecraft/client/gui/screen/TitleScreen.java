package net.minecraft.client.gui.screen;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Random;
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
import net.minecraft.client.render.pipeline.RenderTarget;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.server.world.DemoServerWorld;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.commons.io.Charsets;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.Project;

@Environment(EnvType.CLIENT)
public class TitleScreen extends Screen {
    private static final Random RANDOM = new Random();
    private float ticks;
    private String splashText;
    private ButtonWidget buttonResetDemo;
    private int time;
    private DynamicTexture defualtBackgroundImage;
    private RenderTarget[] f_00388225;
    private int f_43306493;
    private boolean realmsEnabled = true;
    private static boolean isRealmsChecked;
    private static boolean isRealmsAvailable;
    private final Object threadedLock = new Object();
    private String outdatedGpuWarning;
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
        this.splashText = "missingno";
        BufferedReader var1 = null;

        try {
            ArrayList var2 = new ArrayList();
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

            do {
                this.splashText = (String)var2.get(RANDOM.nextInt(var2.size()));
            } while (this.splashText.hashCode() == 125780783);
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
        String var14 = System.getProperty("os_architecture");
        String var16 = System.getProperty("java_version");
        if ("ppc".equalsIgnoreCase(var14)) {
            this.outdatedGpuWarning = "" + Formatting.BOLD + "Notice!" + Formatting.RESET + " PowerPC compatibility will be dropped in Minecraft 1.6";
            this.warningInfoLink = "http://tinyurl.com/javappc";
        } else if (var16 != null && var16.startsWith("1.5")) {
            this.outdatedGpuWarning = "" + Formatting.BOLD + "Notice!" + Formatting.RESET + " Java 1.5 compatibility will be dropped in Minecraft 1.6";
            this.warningInfoLink = "http://tinyurl.com/javappc";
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
        if (GLX.useFramebufferObjects) {
            this.f_43306493 = 0;
            this.f_00388225 = new RenderTarget[2];
            this.f_00388225[0] = new RenderTarget(256, 256, false);
            this.f_00388225[1] = new RenderTarget(256, 256, false);
        } else {
            this.defualtBackgroundImage = new DynamicTexture(256, 256);
            this.backgroundLocation = this.minecraft.getTextureManager().register("background", this.defualtBackgroundImage);
        }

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
            this.warningTextWidth = this.textRenderer.getWidth(MORE_INFO);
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
                new TitleScreen__58878537(this).start();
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
                ConfirmScreen var4 = SelectWorldScreen.createDeleteWorldConfirmationScreen(this, var3.getName(), 12);
                this.minecraft.openScreen(var4);
            }
        }
    }

    private void openRealmsScreen() {
        Session var1 = this.minecraft.getSession();
        RealmsClient var2 = new RealmsClient(var1.getId(), var1.getUsername(), "13w37a", Minecraft.getInstance().getNetworkProxy());

        try {
            if (var2.clientOutdated()) {
                this.minecraft.openScreen(new OutdatedVersionScreen(this));
            } else {
                this.minecraft.openScreen(new RealmsMainScreen(this));
            }
        } catch (RealmsException var4) {
            this.minecraft.getLogger().severe(var4.toString());
        } catch (IOException var5) {
            this.minecraft.getLogger().severe(var5.getLocalizedMessage());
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
                    var5.printStackTrace();
                }
            }

            this.minecraft.openScreen(this);
        }
    }

    private void drawBackgroundBase(int var1, int var2, float var3) {
        if (GLX.useFramebufferObjects) {
            this.f_00388225[1 - this.f_43306493].bindWrite();
        }

        Tesselator var4 = Tesselator.INSTANCE;
        GL11.glMatrixMode(5889);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        Project.gluPerspective(120.0F, 1.0F, 0.05F, 10.0F);
        GL11.glMatrixMode(5888);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
        if (GLX.useFramebufferObjects) {
            GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
        }

        GL11.glEnable(3042);
        GL11.glDisable(3008);
        GL11.glDisable(2884);
        GL11.glDepthMask(false);
        GLX.blendFuncSeparate(770, 771, 1, 0);
        byte var5 = 8;

        for (int var6 = 0; var6 < var5 * var5; var6++) {
            GL11.glPushMatrix();
            float var7 = ((float)(var6 % var5) / var5 - 0.5F) / 64.0F;
            float var8 = ((float)(var6 / var5) / var5 - 0.5F) / 64.0F;
            float var9 = 0.0F;
            GL11.glTranslatef(var7, var8, var9);
            GL11.glRotatef(MathHelper.sin((this.time + var3) / 400.0F) * 25.0F + 20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-(this.time + var3) * 0.1F, 0.0F, 1.0F, 0.0F);

            for (int var10 = 0; var10 < 6; var10++) {
                GL11.glPushMatrix();
                if (var10 == 1) {
                    GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                }

                if (var10 == 2) {
                    GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                if (var10 == 3) {
                    GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
                }

                if (var10 == 4) {
                    GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
                }

                if (var10 == 5) {
                    GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                }

                this.minecraft.getTextureManager().bind(PANORAMA_LOCATIONS[var10]);
                var4.begin();
                var4.color(16777215, 255 / (var6 + 1));
                float var11 = 0.0F;
                var4.vertex(-1.0, -1.0, 1.0, 0.0F + var11, 0.0F + var11);
                var4.vertex(1.0, -1.0, 1.0, 1.0F - var11, 0.0F + var11);
                var4.vertex(1.0, 1.0, 1.0, 1.0F - var11, 1.0F - var11);
                var4.vertex(-1.0, 1.0, 1.0, 0.0F + var11, 1.0F - var11);
                var4.end();
                GL11.glPopMatrix();
            }

            GL11.glPopMatrix();
            GL11.glColorMask(true, true, true, false);
        }

        var4.offset(0.0, 0.0, 0.0);
        GL11.glColorMask(true, true, true, true);
        GL11.glMatrixMode(5889);
        GL11.glPopMatrix();
        GL11.glMatrixMode(5888);
        GL11.glPopMatrix();
        GL11.glDepthMask(true);
        GL11.glEnable(2884);
        GL11.glEnable(3008);
        GL11.glEnable(2929);
        if (GLX.useFramebufferObjects) {
            this.f_00388225[1 - this.f_43306493].unbindWrite();
        }
    }

    private void drawBackgroundImage(float var1) {
        if (GLX.useFramebufferObjects) {
            this.f_00388225[1 - this.f_43306493].bindRead();
            this.f_00388225[this.f_43306493].bindWrite();
        } else {
            this.minecraft.getTextureManager().bind(this.backgroundLocation);
            GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, 256, 256);
        }

        GL11.glEnable(3042);
        GLX.blendFuncSeparate(770, 771, 1, 0);
        GL11.glColorMask(true, true, true, false);
        Tesselator var2 = Tesselator.INSTANCE;
        var2.begin();
        byte var3 = 3;

        for (int var4 = 0; var4 < var3; var4++) {
            var2.color(1.0F, 1.0F, 1.0F, 1.0F / (var4 + 1));
            int var5 = this.width;
            int var6 = this.height;
            float var7 = (var4 - var3 / 2) / 256.0F;
            var2.vertex(var5, var6, this.drawOffset, 0.0F + var7, 1.0);
            var2.vertex(var5, 0.0, this.drawOffset, 1.0F + var7, 1.0);
            var2.vertex(0.0, 0.0, this.drawOffset, 1.0F + var7, 0.0);
            var2.vertex(0.0, var6, this.drawOffset, 0.0F + var7, 0.0);
        }

        var2.end();
        GL11.glColorMask(true, true, true, true);
        if (GLX.useFramebufferObjects) {
            this.f_00388225[this.f_43306493].unbindWrite();
            this.f_43306493 = 1 - this.f_43306493;
        }
    }

    private void drawBackground(int var1, int var2, float var3) {
        if (GLX.useFramebufferObjects) {
            this.f_43306493 = 0;
            this.drawBackgroundBase(var1, var2, var3);
            this.f_43306493 = 1;
            this.drawBackgroundBase(var1, var2, var3);
        } else {
            GL11.glViewport(0, 0, 256, 256);
            this.drawBackgroundBase(var1, var2, var3);
        }

        GL11.glDisable(3553);
        GL11.glEnable(3553);
        this.drawBackgroundImage(var3);
        this.drawBackgroundImage(var3);
        this.drawBackgroundImage(var3);
        this.drawBackgroundImage(var3);
        this.drawBackgroundImage(var3);
        this.drawBackgroundImage(var3);
        this.drawBackgroundImage(var3);
        this.drawBackgroundImage(var3);
        if (GLX.useFramebufferObjects) {
            this.f_00388225[1 - this.f_43306493].bindRead();
            this.minecraft.getRenderTarget().bindWrite();
        }

        GL11.glViewport(0, 0, this.minecraft.width, this.minecraft.height);
        Tesselator var4 = Tesselator.INSTANCE;
        var4.begin();
        GL11.glDisable(3042);
        float var5 = this.width > this.height ? 120.0F / this.width : 120.0F / this.height;
        float var6 = this.height * var5 / 256.0F;
        float var7 = this.width * var5 / 256.0F;
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        var4.color(1.0F, 1.0F, 1.0F, 1.0F);
        int var8 = this.width;
        int var9 = this.height;
        var4.vertex(0.0, var9, this.drawOffset, 0.5F - var6, 0.5F + var7);
        var4.vertex(var8, var9, this.drawOffset, 0.5F - var6, 0.5F - var7);
        var4.vertex(var8, 0.0, this.drawOffset, 0.5F + var6, 0.5F - var7);
        var4.vertex(0.0, 0.0, this.drawOffset, 0.5F + var6, 0.5F + var7);
        var4.end();
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.drawBackground(var1, var2, var3);
        Tesselator var4 = Tesselator.INSTANCE;
        short var5 = 274;
        int var6 = this.width / 2 - var5 / 2;
        byte var7 = 30;
        this.fillGradient(0, 0, this.width, this.height, -2130706433, 16777215);
        this.fillGradient(0, 0, this.width, this.height, 0, Integer.MIN_VALUE);
        this.minecraft.getTextureManager().bind(TITLE_LOCATION);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.ticks < 1.0E-4) {
            this.drawTexture(var6 + 0, var7 + 0, 0, 0, 99, 44);
            this.drawTexture(var6 + 99, var7 + 0, 129, 0, 27, 44);
            this.drawTexture(var6 + 99 + 26, var7 + 0, 126, 0, 3, 44);
            this.drawTexture(var6 + 99 + 26 + 3, var7 + 0, 99, 0, 26, 44);
            this.drawTexture(var6 + 155, var7 + 0, 0, 45, 155, 44);
        } else {
            this.drawTexture(var6 + 0, var7 + 0, 0, 0, 155, 44);
            this.drawTexture(var6 + 155, var7 + 0, 0, 45, 155, 44);
        }

        var4.color(-1);
        GL11.glPushMatrix();
        GL11.glTranslatef(this.width / 2 + 90, 70.0F, 0.0F);
        GL11.glRotatef(-20.0F, 0.0F, 0.0F, 1.0F);
        float var8 = 1.8F - MathHelper.abs(MathHelper.sin((float)(Minecraft.getTime() % 1000L) / 1000.0F * (float) Math.PI * 2.0F) * 0.1F);
        var8 = var8 * 100.0F / (this.textRenderer.getWidth(this.splashText) + 32);
        GL11.glScalef(var8, var8, var8);
        this.drawCenteredString(this.textRenderer, this.splashText, 0, -8, -256);
        GL11.glPopMatrix();
        String var9 = "Minecraft 13w37a";
        if (this.minecraft.isDemo()) {
            var9 = var9 + " Demo";
        }

        this.drawString(this.textRenderer, var9, 2, this.height - 10, -1);
        String var10 = "Copyright Mojang AB. Do not distribute!";
        this.drawString(this.textRenderer, var10, this.width - this.textRenderer.getWidth(var10) - 2, this.height - 10, -1);
        if (this.outdatedGpuWarning != null && this.outdatedGpuWarning.length() > 0) {
            fill(this.x1 - 2, this.y1 - 2, this.x2 + 2, this.y2 - 1, 1428160512);
            this.drawString(this.textRenderer, this.outdatedGpuWarning, this.x1, this.y1, -1);
            this.drawString(this.textRenderer, MORE_INFO, (this.width - this.warningTextWidth) / 2, ((ButtonWidget)this.buttons.get(0)).y - 12, -1);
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

