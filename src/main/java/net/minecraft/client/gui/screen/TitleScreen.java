package net.minecraft.client.gui.screen;

import com.mojang.blaze3d.platform.GLX;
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
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.class_5000;
import net.minecraft.client.class_5008;
import net.minecraft.client.class_5029;
import net.minecraft.client.class_5058;
import net.minecraft.client.class_5084;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.options.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.gui.widget.LanguageButton;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.Session;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DemoServerWorld;
import net.minecraft.world.level.LevelProperties;
import net.minecraft.world.level.storage.LevelStorageAccess;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.Project;

@Environment(EnvType.CLIENT)
public class TitleScreen extends Screen implements IdentifiableBooleanConsumer {
    private static final AtomicInteger field_22542 = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Random RANDOM = new Random();
    private float minecraftRandomNumber;
    private String splashText;
    private ButtonWidget resetDemoButton;
    private int ticks;
    private NativeImageBackedTexture backgroundTexture;
    private boolean field_22543 = true;
    private static boolean field_22544;
    private static boolean field_22545;
    private final Object mutex = new Object();
    private String oldGl1;
    private String oldGl2;
    private String oldGlLink;
    private static final Identifier SPLASHES = new Identifier("texts/splashes.txt");
    private static final Identifier MINECRAFT_TITLE_TEXTURE = new Identifier("textures/gui/title/minecraft.png");
    private static final Identifier[] PANORAMA_CUBE_FACES = new Identifier[]{
        new Identifier("textures/gui/title/background/panorama_0.png"),
        new Identifier("textures/gui/title/background/panorama_1.png"),
        new Identifier("textures/gui/title/background/panorama_2.png"),
        new Identifier("textures/gui/title/background/panorama_3.png"),
        new Identifier("textures/gui/title/background/panorama_4.png"),
        new Identifier("textures/gui/title/background/panorama_5.png")
    };
    public static final String MORE_INFO_MESSAGE = "Please click " + Formatting.UNDERLINE + "here" + Formatting.RESET + " for more information.";
    private int oldGl2Width;
    private int oldGl1Width;
    private int oldGlLeft;
    private int oldGlTop;
    private int oldGlRight;
    private int oldGlBottom;
    private Identifier backgroundTextureId;
    private ButtonWidget field_22541;

    public TitleScreen() {
        this.oldGl2 = MORE_INFO_MESSAGE;
        this.splashText = "missingno";
        BufferedReader var1 = null;

        try {
            ArrayList var2 = new ArrayList();
            var1 = new BufferedReader(
                new InputStreamReader(MinecraftClient.getInstance().getResourceManager().getResource(SPLASHES).getInputStream(), Charsets.UTF_8)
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

        this.minecraftRandomNumber = RANDOM.nextFloat();
        this.oldGl1 = "";
        if (!GLContext.getCapabilities().OpenGL20 && !GLX.areShadersSupported()) {
            this.oldGl1 = I18n.translate("title.oldgl1");
            this.oldGl2 = I18n.translate("title.oldgl2");
            this.oldGlLink = "https://help.mojang.com/customer/portal/articles/325948?ref=game";
        }
    }

    @Override
    public void method_21936() {
        this.ticks++;
    }

    @Override
    public boolean method_21940() {
        return false;
    }

    @Override
    protected void method_21924(char var1, int var2) {
    }

    @Override
    public void method_21947() {
        this.backgroundTexture = new NativeImageBackedTexture(256, 256);
        this.backgroundTextureId = this.field_22534.getTextureManager().registerDynamicTexture("background", this.backgroundTexture);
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
        int var3 = this.field_22536 / 4 + 48;
        if (this.field_22534.isDemo()) {
            this.initWidgetsDemo(var3, 24);
        } else {
            this.initWidgetsNormal(var3, 24);
        }

        this.method_21951();
        this.field_22537.add(new ButtonWidget(0, this.field_22535 / 2 - 100, var3 + 72 + 12, 98, 20, I18n.translate("menu.options")));
        this.field_22537.add(new ButtonWidget(4, this.field_22535 / 2 + 2, var3 + 72 + 12, 98, 20, I18n.translate("menu.quit")));
        this.field_22537.add(new LanguageButton(5, this.field_22535 / 2 - 124, var3 + 72 + 12));
        synchronized (this.mutex) {
            this.oldGl1Width = this.field_22540.getStringWidth(this.oldGl1);
            this.oldGl2Width = this.field_22540.getStringWidth(this.oldGl2);
            int var5 = Math.max(this.oldGl1Width, this.oldGl2Width);
            this.oldGlLeft = (this.field_22535 - var5) / 2;
            this.oldGlTop = ((ButtonWidget)this.field_22537.get(0)).y - 24;
            this.oldGlRight = this.oldGlLeft + var5;
            this.oldGlBottom = this.oldGlTop + 24;
        }
    }

    private void method_21951() {
        if (this.field_22543) {
            if (!field_22544) {
                field_22544 = true;
                new class_5000(this, "MCO Availability Checker #" + field_22542.incrementAndGet()).start();
            } else if (field_22545) {
                this.method_21952();
            }
        }
    }

    private void method_21952() {
        this.field_22541.field_22512 = true;
    }

    private void initWidgetsNormal(int var1, int var2) {
        this.field_22537.add(new ButtonWidget(1, this.field_22535 / 2 - 100, var1, I18n.translate("menu.singleplayer")));
        this.field_22537.add(new ButtonWidget(2, this.field_22535 / 2 - 100, var1 + var2 * 1, I18n.translate("menu.multiplayer")));
        this.field_22537.add(this.field_22541 = new ButtonWidget(14, this.field_22535 / 2 - 100, var1 + var2 * 2, I18n.translate("menu.online")));
        this.field_22541.field_22512 = false;
    }

    private void initWidgetsDemo(int var1, int var2) {
        this.field_22537.add(new ButtonWidget(11, this.field_22535 / 2 - 100, var1, I18n.translate("menu.playdemo")));
        this.field_22537.add(this.resetDemoButton = new ButtonWidget(12, this.field_22535 / 2 - 100, var1 + var2 * 1, I18n.translate("menu.resetdemo")));
        LevelStorageAccess var3 = this.field_22534.getCurrentSave();
        LevelProperties var4 = var3.getLevelProperties("Demo_World");
        if (var4 == null) {
            this.resetDemoButton.field_22511 = false;
        }
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == 0) {
            this.field_22534.setScreen(new SettingsScreen(this, this.field_22534.options));
        }

        if (var1.id == 5) {
            this.field_22534.setScreen(new LanguageOptionsScreen(this, this.field_22534.options, this.field_22534.getLanguageManager()));
        }

        if (var1.id == 1) {
            this.field_22534.setScreen(new SelectWorldScreen(this));
        }

        if (var1.id == 2) {
            this.field_22534.setScreen(new MultiplayerScreen(this));
        }

        if (var1.id == 14 && this.field_22541.field_22512) {
            this.method_21953();
        }

        if (var1.id == 4) {
            this.field_22534.scheduleStop();
        }

        if (var1.id == 11) {
            this.field_22534.startIntegratedServer("Demo_World", "Demo_World", DemoServerWorld.INFO);
        }

        if (var1.id == 12) {
            LevelStorageAccess var2 = this.field_22534.getCurrentSave();
            LevelProperties var3 = var2.getLevelProperties("Demo_World");
            if (var3 != null) {
                ConfirmScreen var4 = SelectWorldScreen.createDeleteWarningScreen(this, var3.getLevelName(), 12);
                this.field_22534.setScreen(var4);
            }
        }
    }

    private void method_21953() {
        Session var1 = this.field_22534.getSession();
        class_5058 var2 = new class_5058(var1.getSessionId(), var1.getUsername(), "1.7.8", MinecraftClient.getInstance().getNetworkProxy());

        try {
            if (var2.method_22267()) {
                this.field_22534.setScreen(new class_5008(this));
            } else {
                this.field_22534.setScreen(new class_5029(this));
            }
        } catch (class_5084 var4) {
            LOGGER.error("Couldn't connect to realms");
        } catch (IOException var5) {
            LOGGER.error("Couldn't connect to realms");
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1 && var2 == 12) {
            LevelStorageAccess var6 = this.field_22534.getCurrentSave();
            var6.clearAll();
            var6.deleteLevel("Demo_World");
            this.field_22534.setScreen(this);
        } else if (var2 == 13) {
            if (var1) {
                try {
                    Class var3 = Class.forName("java.awt.Desktop");
                    Object var4 = var3.getMethod("getDesktop").invoke(null);
                    var3.getMethod("browse", URI.class).invoke(var4, new URI(this.oldGlLink));
                } catch (Throwable var5) {
                    LOGGER.error("Couldn't open link", var5);
                }
            }

            this.field_22534.setScreen(this);
        }
    }

    private void renderPanorama(int var1, int var2, float var3) {
        Tessellator var4 = Tessellator.INSTANCE;
        GL11.glMatrixMode(5889);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        Project.gluPerspective(120.0F, 1.0F, 0.05F, 10.0F);
        GL11.glMatrixMode(5888);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
        GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
        GL11.glEnable(3042);
        GL11.glDisable(3008);
        GL11.glDisable(2884);
        GL11.glDepthMask(false);
        GLX.glBlendFuncSeparate(770, 771, 1, 0);
        byte var5 = 8;

        for (int var6 = 0; var6 < var5 * var5; var6++) {
            GL11.glPushMatrix();
            float var7 = ((float)(var6 % var5) / var5 - 0.5F) / 64.0F;
            float var8 = ((float)(var6 / var5) / var5 - 0.5F) / 64.0F;
            float var9 = 0.0F;
            GL11.glTranslatef(var7, var8, var9);
            GL11.glRotatef(MathHelper.sin((this.ticks + var3) / 400.0F) * 25.0F + 20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-(this.ticks + var3) * 0.1F, 0.0F, 1.0F, 0.0F);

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

                this.field_22534.getTextureManager().bindTexture(PANORAMA_CUBE_FACES[var10]);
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
        GL11.glEnable(2929);
    }

    private void transformPanorama(float var1) {
        this.field_22534.getTextureManager().bindTexture(this.backgroundTextureId);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, 256, 256);
        GL11.glEnable(3042);
        GLX.glBlendFuncSeparate(770, 771, 1, 0);
        GL11.glColorMask(true, true, true, false);
        Tessellator var2 = Tessellator.INSTANCE;
        var2.begin();
        GL11.glDisable(3008);
        byte var3 = 3;

        for (int var4 = 0; var4 < var3; var4++) {
            var2.color(1.0F, 1.0F, 1.0F, 1.0F / (var4 + 1));
            int var5 = this.field_22535;
            int var6 = this.field_22536;
            float var7 = (var4 - var3 / 2) / 256.0F;
            var2.vertex(var5, var6, this.field_22506, 0.0F + var7, 1.0);
            var2.vertex(var5, 0.0, this.field_22506, 1.0F + var7, 1.0);
            var2.vertex(0.0, 0.0, this.field_22506, 1.0F + var7, 0.0);
            var2.vertex(0.0, var6, this.field_22506, 0.0F + var7, 0.0);
        }

        var2.end();
        GL11.glEnable(3008);
        GL11.glColorMask(true, true, true, true);
    }

    private void renderBackground(int var1, int var2, float var3) {
        this.field_22534.getFramebuffer().unbind();
        GL11.glViewport(0, 0, 256, 256);
        this.renderPanorama(var1, var2, var3);
        this.transformPanorama(var3);
        this.transformPanorama(var3);
        this.transformPanorama(var3);
        this.transformPanorama(var3);
        this.transformPanorama(var3);
        this.transformPanorama(var3);
        this.transformPanorama(var3);
        this.field_22534.getFramebuffer().bind(true);
        GL11.glViewport(0, 0, this.field_22534.width, this.field_22534.height);
        Tessellator var4 = Tessellator.INSTANCE;
        var4.begin();
        float var5 = this.field_22535 > this.field_22536 ? 120.0F / this.field_22535 : 120.0F / this.field_22536;
        float var6 = this.field_22536 * var5 / 256.0F;
        float var7 = this.field_22535 * var5 / 256.0F;
        var4.color(1.0F, 1.0F, 1.0F, 1.0F);
        int var8 = this.field_22535;
        int var9 = this.field_22536;
        var4.vertex(0.0, var9, this.field_22506, 0.5F - var6, 0.5F + var7);
        var4.vertex(var8, var9, this.field_22506, 0.5F - var6, 0.5F - var7);
        var4.vertex(var8, 0.0, this.field_22506, 0.5F + var6, 0.5F - var7);
        var4.vertex(0.0, 0.0, this.field_22506, 0.5F + var6, 0.5F + var7);
        var4.end();
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        GL11.glDisable(3008);
        this.renderBackground(var1, var2, var3);
        GL11.glEnable(3008);
        Tessellator var4 = Tessellator.INSTANCE;
        short var5 = 274;
        int var6 = this.field_22535 / 2 - var5 / 2;
        byte var7 = 30;
        this.method_21879(0, 0, this.field_22535, this.field_22536, -2130706433, 16777215);
        this.method_21879(0, 0, this.field_22535, this.field_22536, 0, Integer.MIN_VALUE);
        this.field_22534.getTextureManager().bindTexture(MINECRAFT_TITLE_TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.minecraftRandomNumber < 1.0E-4) {
            this.method_21883(var6 + 0, var7 + 0, 0, 0, 99, 44);
            this.method_21883(var6 + 99, var7 + 0, 129, 0, 27, 44);
            this.method_21883(var6 + 99 + 26, var7 + 0, 126, 0, 3, 44);
            this.method_21883(var6 + 99 + 26 + 3, var7 + 0, 99, 0, 26, 44);
            this.method_21883(var6 + 155, var7 + 0, 0, 45, 155, 44);
        } else {
            this.method_21883(var6 + 0, var7 + 0, 0, 0, 155, 44);
            this.method_21883(var6 + 155, var7 + 0, 0, 45, 155, 44);
        }

        var4.color(-1);
        GL11.glPushMatrix();
        GL11.glTranslatef(this.field_22535 / 2 + 90, 70.0F, 0.0F);
        GL11.glRotatef(-20.0F, 0.0F, 0.0F, 1.0F);
        float var8 = 1.8F - MathHelper.abs(MathHelper.sin((float)(MinecraftClient.getTime() % 1000L) / 1000.0F * (float) Math.PI * 2.0F) * 0.1F);
        var8 = var8 * 100.0F / (this.field_22540.getStringWidth(this.splashText) + 32);
        GL11.glScalef(var8, var8, var8);
        this.method_21881(this.field_22540, this.splashText, 0, -8, -256);
        GL11.glPopMatrix();
        String var9 = "Minecraft 1.7.8";
        if (this.field_22534.isDemo()) {
            var9 = var9 + " Demo";
        }

        this.method_21884(this.field_22540, var9, 2, this.field_22536 - 10, -1);
        String var10 = "Copyright Mojang AB. Do not distribute!";
        this.method_21884(this.field_22540, var10, this.field_22535 - this.field_22540.getStringWidth(var10) - 2, this.field_22536 - 10, -1);
        if (this.oldGl1 != null && this.oldGl1.length() > 0) {
            method_21878(this.oldGlLeft - 2, this.oldGlTop - 2, this.oldGlRight + 2, this.oldGlBottom - 1, 1428160512);
            this.method_21884(this.field_22540, this.oldGl1, this.oldGlLeft, this.oldGlTop, -1);
            this.method_21884(this.field_22540, this.oldGl2, (this.field_22535 - this.oldGl2Width) / 2, ((ButtonWidget)this.field_22537.get(0)).y - 12, -1);
        }

        super.method_21925(var1, var2, var3);
    }

    @Override
    protected void method_21926(int var1, int var2, int var3) {
        super.method_21926(var1, var2, var3);
        synchronized (this.mutex) {
            if (this.oldGl1.length() > 0 && var1 >= this.oldGlLeft && var1 <= this.oldGlRight && var2 >= this.oldGlTop && var2 <= this.oldGlBottom) {
                ConfirmChatLinkScreen var5 = new ConfirmChatLinkScreen(this, this.oldGlLink, 13, true);
                var5.disableWarning();
                this.field_22534.setScreen(var5);
            }
        }
    }
}

