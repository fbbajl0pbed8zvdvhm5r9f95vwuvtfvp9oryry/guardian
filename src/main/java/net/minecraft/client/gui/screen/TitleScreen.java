package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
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
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.options.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.gui.widget.LanguageButton;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.realms.RealmsBridge;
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
    private static final AtomicInteger THREAD_ID = new AtomicInteger(0);
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Random RANDOM = new Random();
    private float minecraftRandomNumber;
    private String splashText;
    private ButtonWidget resetDemoButton;
    private int ticks;
    private NativeImageBackedTexture backgroundTexture;
    private boolean enabled = true;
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
    private ButtonWidget realmsButton;

    public TitleScreen() {
        this.oldGl2 = MORE_INFO_MESSAGE;
        this.splashText = "missingno";
        BufferedReader var1 = null;

        try {
            ArrayList var2 = Lists.newArrayList();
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
    public void tick() {
        this.ticks++;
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
        this.backgroundTexture = new NativeImageBackedTexture(256, 256);
        this.backgroundTextureId = this.client.getTextureManager().registerDynamicTexture("background", this.backgroundTexture);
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
        if (this.client.isDemo()) {
            this.initWidgetsDemo(var3, 24);
        } else {
            this.initWidgetsNormal(var3, 24);
        }

        this.buttons.add(new ButtonWidget(0, this.width / 2 - 100, var3 + 72 + 12, 98, 20, I18n.translate("menu.options")));
        this.buttons.add(new ButtonWidget(4, this.width / 2 + 2, var3 + 72 + 12, 98, 20, I18n.translate("menu.quit")));
        this.buttons.add(new LanguageButton(5, this.width / 2 - 124, var3 + 72 + 12));
        synchronized (this.mutex) {
            this.oldGl1Width = this.textRenderer.getStringWidth(this.oldGl1);
            this.oldGl2Width = this.textRenderer.getStringWidth(this.oldGl2);
            int var5 = Math.max(this.oldGl1Width, this.oldGl2Width);
            this.oldGlLeft = (this.width - var5) / 2;
            this.oldGlTop = ((ButtonWidget)this.buttons.get(0)).y - 24;
            this.oldGlRight = this.oldGlLeft + var5;
            this.oldGlBottom = this.oldGlTop + 24;
        }
    }

    private void initWidgetsNormal(int var1, int var2) {
        this.buttons.add(new ButtonWidget(1, this.width / 2 - 100, var1, I18n.translate("menu.singleplayer")));
        this.buttons.add(new ButtonWidget(2, this.width / 2 - 100, var1 + var2 * 1, I18n.translate("menu.multiplayer")));
        this.buttons.add(this.realmsButton = new ButtonWidget(14, this.width / 2 - 100, var1 + var2 * 2, I18n.translate("menu.online")));
    }

    private void initWidgetsDemo(int var1, int var2) {
        this.buttons.add(new ButtonWidget(11, this.width / 2 - 100, var1, I18n.translate("menu.playdemo")));
        this.buttons.add(this.resetDemoButton = new ButtonWidget(12, this.width / 2 - 100, var1 + var2 * 1, I18n.translate("menu.resetdemo")));
        LevelStorageAccess var3 = this.client.getCurrentSave();
        LevelProperties var4 = var3.getLevelProperties("Demo_World");
        if (var4 == null) {
            this.resetDemoButton.active = false;
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 0) {
            this.client.setScreen(new SettingsScreen(this, this.client.options));
        }

        if (var1.id == 5) {
            this.client.setScreen(new LanguageOptionsScreen(this, this.client.options, this.client.getLanguageManager()));
        }

        if (var1.id == 1) {
            this.client.setScreen(new SelectWorldScreen(this));
        }

        if (var1.id == 2) {
            this.client.setScreen(new MultiplayerScreen(this));
        }

        if (var1.id == 14 && this.realmsButton.visible) {
            this.switchToRealms();
        }

        if (var1.id == 4) {
            this.client.scheduleStop();
        }

        if (var1.id == 11) {
            this.client.startIntegratedServer("Demo_World", "Demo_World", DemoServerWorld.INFO);
        }

        if (var1.id == 12) {
            LevelStorageAccess var2 = this.client.getCurrentSave();
            LevelProperties var3 = var2.getLevelProperties("Demo_World");
            if (var3 != null) {
                ConfirmScreen var4 = SelectWorldScreen.createDeleteWarningScreen(this, var3.getLevelName(), 12);
                this.client.setScreen(var4);
            }
        }
    }

    private void switchToRealms() {
        RealmsBridge var1 = new RealmsBridge();
        var1.switchToRealms(this);
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (var1 && var2 == 12) {
            LevelStorageAccess var6 = this.client.getCurrentSave();
            var6.clearAll();
            var6.deleteLevel("Demo_World");
            this.client.setScreen(this);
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

            this.client.setScreen(this);
        }
    }

    private void renderPanorama(int var1, int var2, float var3) {
        Tessellator var4 = Tessellator.getInstance();
        BufferBuilder var5 = var4.getBuffer();
        GlStateManager.matrixMode(5889);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        Project.gluPerspective(120.0F, 1.0F, 0.05F, 10.0F);
        GlStateManager.matrixMode(5888);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.rotate(180.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F);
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
            GlStateManager.translate(var8, var9, var10);
            GlStateManager.rotate(MathHelper.sin((this.ticks + var3) / 400.0F) * 25.0F + 20.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotate(-(this.ticks + var3) * 0.1F, 0.0F, 1.0F, 0.0F);

            for (int var11 = 0; var11 < 6; var11++) {
                GlStateManager.pushMatrix();
                if (var11 == 1) {
                    GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
                }

                if (var11 == 2) {
                    GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
                }

                if (var11 == 3) {
                    GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
                }

                if (var11 == 4) {
                    GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
                }

                if (var11 == 5) {
                    GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
                }

                this.client.getTextureManager().bindTexture(PANORAMA_CUBE_FACES[var11]);
                var5.method_21806();
                var5.method_21800(16777215, 255 / (var7 + 1));
                float var12 = 0.0F;
                var5.method_9728(-1.0, -1.0, 1.0, 0.0F + var12, 0.0F + var12);
                var5.method_9728(1.0, -1.0, 1.0, 1.0F - var12, 0.0F + var12);
                var5.method_9728(1.0, 1.0, 1.0, 1.0F - var12, 1.0F - var12);
                var5.method_9728(-1.0, 1.0, 1.0, 0.0F + var12, 1.0F - var12);
                var4.method_9927();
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

    private void transformPanorama(float var1) {
        this.client.getTextureManager().bindTexture(this.backgroundTextureId);
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, 256, 256);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(770, 771, 1, 0);
        GlStateManager.colorMask(true, true, true, false);
        Tessellator var2 = Tessellator.getInstance();
        BufferBuilder var3 = var2.getBuffer();
        var3.method_21806();
        GlStateManager.disableAlphaTest();
        byte var4 = 3;

        for (int var5 = 0; var5 < var4; var5++) {
            var3.method_9731(1.0F, 1.0F, 1.0F, 1.0F / (var5 + 1));
            int var6 = this.width;
            int var7 = this.height;
            float var8 = (var5 - var4 / 2) / 256.0F;
            var3.method_9728(var6, var7, this.zOffset, 0.0F + var8, 1.0);
            var3.method_9728(var6, 0.0, this.zOffset, 1.0F + var8, 1.0);
            var3.method_9728(0.0, 0.0, this.zOffset, 1.0F + var8, 0.0);
            var3.method_9728(0.0, var7, this.zOffset, 0.0F + var8, 0.0);
        }

        var2.method_9927();
        GlStateManager.enableAlphaTest();
        GlStateManager.colorMask(true, true, true, true);
    }

    private void renderBackground(int var1, int var2, float var3) {
        this.client.getFramebuffer().unbind();
        GlStateManager.viewport(0, 0, 256, 256);
        this.renderPanorama(var1, var2, var3);
        this.transformPanorama(var3);
        this.transformPanorama(var3);
        this.transformPanorama(var3);
        this.transformPanorama(var3);
        this.transformPanorama(var3);
        this.transformPanorama(var3);
        this.transformPanorama(var3);
        this.client.getFramebuffer().bind(true);
        GlStateManager.viewport(0, 0, this.client.width, this.client.height);
        Tessellator var4 = Tessellator.getInstance();
        BufferBuilder var5 = var4.getBuffer();
        var5.method_21806();
        float var6 = this.width > this.height ? 120.0F / this.width : 120.0F / this.height;
        float var7 = this.height * var6 / 256.0F;
        float var8 = this.width * var6 / 256.0F;
        var5.method_9731(1.0F, 1.0F, 1.0F, 1.0F);
        int var9 = this.width;
        int var10 = this.height;
        var5.method_9728(0.0, var10, this.zOffset, 0.5F - var7, 0.5F + var8);
        var5.method_9728(var9, var10, this.zOffset, 0.5F - var7, 0.5F - var8);
        var5.method_9728(var9, 0.0, this.zOffset, 0.5F + var7, 0.5F - var8);
        var5.method_9728(0.0, 0.0, this.zOffset, 0.5F + var7, 0.5F + var8);
        var4.method_9927();
    }

    @Override
    public void render(int var1, int var2, float var3) {
        GlStateManager.disableAlphaTest();
        this.renderBackground(var1, var2, var3);
        GlStateManager.enableAlphaTest();
        Tessellator var4 = Tessellator.getInstance();
        BufferBuilder var5 = var4.getBuffer();
        short var6 = 274;
        int var7 = this.width / 2 - var6 / 2;
        byte var8 = 30;
        this.fillGradient(0, 0, this.width, this.height, -2130706433, 16777215);
        this.fillGradient(0, 0, this.width, this.height, 0, Integer.MIN_VALUE);
        this.client.getTextureManager().bindTexture(MINECRAFT_TITLE_TEXTURE);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.minecraftRandomNumber < 1.0E-4) {
            this.drawTexture(var7 + 0, var8 + 0, 0, 0, 99, 44);
            this.drawTexture(var7 + 99, var8 + 0, 129, 0, 27, 44);
            this.drawTexture(var7 + 99 + 26, var8 + 0, 126, 0, 3, 44);
            this.drawTexture(var7 + 99 + 26 + 3, var8 + 0, 99, 0, 26, 44);
            this.drawTexture(var7 + 155, var8 + 0, 0, 45, 155, 44);
        } else {
            this.drawTexture(var7 + 0, var8 + 0, 0, 0, 155, 44);
            this.drawTexture(var7 + 155, var8 + 0, 0, 45, 155, 44);
        }

        var5.method_21807(-1);
        GlStateManager.pushMatrix();
        GlStateManager.translate(this.width / 2 + 90, 70.0F, 0.0F);
        GlStateManager.rotate(-20.0F, 0.0F, 0.0F, 1.0F);
        float var9 = 1.8F - MathHelper.abs(MathHelper.sin((float)(MinecraftClient.getTime() % 1000L) / 1000.0F * (float) Math.PI * 2.0F) * 0.1F);
        var9 = var9 * 100.0F / (this.textRenderer.getStringWidth(this.splashText) + 32);
        GlStateManager.scale(var9, var9, var9);
        this.drawCenteredString(this.textRenderer, this.splashText, 0, -8, -256);
        GlStateManager.popMatrix();
        String var10 = "Minecraft 1.8.1-pre1";
        if (this.client.isDemo()) {
            var10 = var10 + " Demo";
        }

        this.drawWithShadow(this.textRenderer, var10, 2, this.height - 10, -1);
        String var11 = "Copyright Mojang AB. Do not distribute!";
        this.drawWithShadow(this.textRenderer, var11, this.width - this.textRenderer.getStringWidth(var11) - 2, this.height - 10, -1);
        if (this.oldGl1 != null && this.oldGl1.length() > 0) {
            fill(this.oldGlLeft - 2, this.oldGlTop - 2, this.oldGlRight + 2, this.oldGlBottom - 1, 1428160512);
            this.drawWithShadow(this.textRenderer, this.oldGl1, this.oldGlLeft, this.oldGlTop, -1);
            this.drawWithShadow(this.textRenderer, this.oldGl2, (this.width - this.oldGl2Width) / 2, ((ButtonWidget)this.buttons.get(0)).y - 12, -1);
        }

        super.render(var1, var2, var3);
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        synchronized (this.mutex) {
            if (this.oldGl1.length() > 0 && var1 >= this.oldGlLeft && var1 <= this.oldGlRight && var2 >= this.oldGlTop && var2 <= this.oldGlBottom) {
                ConfirmChatLinkScreen var5 = new ConfirmChatLinkScreen(this, this.oldGlLink, 13, true);
                var5.disableWarning();
                this.client.setScreen(var5);
            }
        }
    }
}

