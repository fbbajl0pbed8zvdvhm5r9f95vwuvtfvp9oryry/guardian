package net.minecraft.client.gui.screen;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.Runnables;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.options.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.options.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.LanguageButton;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.math.Matrix4f;
import net.minecraft.client.render.platform.GLX;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.realms.RealmsBridge;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.server.world.DemoServerWorld;
import net.minecraft.text.Formatting;
import net.minecraft.text.StringUtils;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.commons.io.IOUtils;
import org.lwjgl.opengl.GL;

@Environment(EnvType.CLIENT)
public class TitleScreen extends Screen {
    private static final Random RANDOM = new Random();
    private final float ticks;
    private String splashText;
    private ButtonWidget f_19177554;
    private ButtonWidget buttonResetDemo;
    private float renderTicks;
    private DynamicTexture defualtBackgroundImage;
    private final Object threadedLock = new Object();
    public static final String MORE_INFO = "Please click " + Formatting.UNDERLINE + "here" + Formatting.RESET + " for more information.";
    private int warningTextWidth;
    private int outdatedGpuTextWidth;
    private int x1;
    private int y1;
    private int x2;
    private int y2;
    private String outdatedGpuWarning;
    private String warningInfo = MORE_INFO;
    private String warningInfoLink;
    private static final Identifier SPLASHES_LOCATION = new Identifier("texts/splashes.txt");
    private static final Identifier TITLE_LOCATION = new Identifier("textures/gui/title/minecraft.png");
    private static final Identifier EDITION_LOCATION = new Identifier("textures/gui/title/edition.png");
    private static final Identifier[] PANORAMA_LOCATIONS = new Identifier[]{
        new Identifier("textures/gui/title/background/panorama_0.png"),
        new Identifier("textures/gui/title/background/panorama_1.png"),
        new Identifier("textures/gui/title/background/panorama_2.png"),
        new Identifier("textures/gui/title/background/panorama_3.png"),
        new Identifier("textures/gui/title/background/panorama_4.png"),
        new Identifier("textures/gui/title/background/panorama_5.png")
    };
    private Identifier backgroundLocation;
    private ButtonWidget realmsButton;
    private boolean realmsNotificationScreenCreated;
    private Screen realmsNotifScreen;
    private int copyrightTextWidth;
    private int copyrightTextX;

    public TitleScreen() {
        this.splashText = "missingno";
        Resource resource = null;

        try {
            List<String> list = Lists.newArrayList();
            resource = Minecraft.getInstance().getResourceManager().getResource(SPLASHES_LOCATION);
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(resource.asStream(), StandardCharsets.UTF_8));

            String string;
            while ((string = bufferedReader.readLine()) != null) {
                string = string.trim();
                if (!string.isEmpty()) {
                    list.add(string);
                }
            }

            if (!list.isEmpty()) {
                do {
                    this.splashText = list.get(RANDOM.nextInt(list.size()));
                } while (this.splashText.hashCode() == 125780783);
            }
        } catch (IOException var8) {
        } finally {
            IOUtils.closeQuietly(resource);
        }

        this.ticks = RANDOM.nextFloat();
        this.outdatedGpuWarning = "";
        if (!GL.getCapabilities().OpenGL20 && !GLX.isNextGen()) {
            this.outdatedGpuWarning = I18n.translate("title.oldgl1");
            this.warningInfo = I18n.translate("title.oldgl2");
            this.warningInfoLink = "https://help.mojang.com/customer/portal/articles/325948?ref=game";
        }
    }

    private boolean areRealmsNotificationsEnabled() {
        return Minecraft.getInstance().options.getBoolean(GameOptions.Option.REALMS_NOTIFICATIONS) && this.realmsNotifScreen != null;
    }

    @Override
    public void tick() {
        if (this.areRealmsNotificationsEnabled()) {
            this.realmsNotifScreen.tick();
        }
    }

    @Override
    public boolean shouldPauseGame() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void init() {
        this.defualtBackgroundImage = new DynamicTexture(256, 256, false);
        this.backgroundLocation = this.minecraft.getTextureManager().register("background", this.defualtBackgroundImage);
        this.copyrightTextWidth = this.textRenderer.getWidth("Copyright Mojang AB. Do not distribute!");
        this.copyrightTextX = this.width - this.copyrightTextWidth - 2;
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(new Date());
        if (calendar.get(2) + 1 == 12 && calendar.get(5) == 24) {
            this.splashText = "Merry X-mas!";
        } else if (calendar.get(2) + 1 == 1 && calendar.get(5) == 1) {
            this.splashText = "Happy new year!";
        } else if (calendar.get(2) + 1 == 10 && calendar.get(5) == 31) {
            this.splashText = "OOoooOOOoooo! Spooky!";
        }

        int i = 24;
        int j = this.height / 4 + 48;
        if (this.minecraft.isDemo()) {
            this.initWidgetsDemo(j, 24);
        } else {
            this.initWidgetsNormal(j, 24);
        }

        this.f_19177554 = this.addButton(new ButtonWidget(0, this.width / 2 - 100, j + 72 + 12, 98, 20, I18n.translate("menu.options")) {
            @Override
            public void click(double d, double e) {
                TitleScreen.this.minecraft.openScreen(new OptionsScreen(TitleScreen.this, TitleScreen.this.minecraft.options));
            }
        });
        this.addButton(new ButtonWidget(4, this.width / 2 + 2, j + 72 + 12, 98, 20, I18n.translate("menu.quit")) {
            @Override
            public void click(double d, double e) {
                TitleScreen.this.minecraft.stop();
            }
        });
        this.addButton(
            new LanguageButton(5, this.width / 2 - 124, j + 72 + 12) {
                @Override
                public void click(double d, double e) {
                    TitleScreen.this.minecraft
                        .openScreen(
                            new LanguageOptionsScreen(TitleScreen.this, TitleScreen.this.minecraft.options, TitleScreen.this.minecraft.getLanguageManager())
                        );
                }
            }
        );
        synchronized (this.threadedLock) {
            this.outdatedGpuTextWidth = this.textRenderer.getWidth(this.outdatedGpuWarning);
            this.warningTextWidth = this.textRenderer.getWidth(this.warningInfo);
            int k = Math.max(this.outdatedGpuTextWidth, this.warningTextWidth);
            this.x1 = (this.width - k) / 2;
            this.y1 = j - 24;
            this.x2 = this.x1 + k;
            this.y2 = this.y1 + 24;
        }

        this.minecraft.setConnectedToRealms(false);
        if (Minecraft.getInstance().options.getBoolean(GameOptions.Option.REALMS_NOTIFICATIONS) && !this.realmsNotificationScreenCreated) {
            RealmsBridge realmsBridge = new RealmsBridge();
            this.realmsNotifScreen = realmsBridge.createNotificationScreen(this);
            this.realmsNotificationScreenCreated = true;
        }

        if (this.areRealmsNotificationsEnabled()) {
            this.realmsNotifScreen.init(this.minecraft, this.width, this.height);
        }
    }

    private void initWidgetsNormal(int i, int j) {
        this.addButton(new ButtonWidget(1, this.width / 2 - 100, i, I18n.translate("menu.singleplayer")) {
            @Override
            public void click(double d, double e) {
                TitleScreen.this.minecraft.openScreen(new SelectWorldScreen(TitleScreen.this));
            }
        });
        this.addButton(new ButtonWidget(2, this.width / 2 - 100, i + j * 1, I18n.translate("menu.multiplayer")) {
            @Override
            public void click(double d, double e) {
                TitleScreen.this.minecraft.openScreen(new MultiplayerScreen(TitleScreen.this));
            }
        });
        this.realmsButton = this.addButton(new ButtonWidget(14, this.width / 2 - 100, i + j * 2, I18n.translate("menu.online")) {
            @Override
            public void click(double d, double e) {
                TitleScreen.this.switchToRealms();
            }
        });
    }

    private void initWidgetsDemo(int i, int j) {
        this.addButton(new ButtonWidget(11, this.width / 2 - 100, i, I18n.translate("menu.playdemo")) {
            @Override
            public void click(double d, double e) {
                TitleScreen.this.minecraft.startGame("Demo_World", "Demo_World", DemoServerWorld.SETTINGS);
            }
        });
        this.buttonResetDemo = this.addButton(
            new ButtonWidget(12, this.width / 2 - 100, i + j * 1, I18n.translate("menu.resetdemo")) {
                @Override
                public void click(double d, double e) {
                    WorldStorageSource worldStorageSource = TitleScreen.this.minecraft.getWorldStorageSource();
                    WorldData worldData = worldStorageSource.getData("Demo_World");
                    if (worldData != null) {
                        TitleScreen.this.minecraft
                            .openScreen(
                                new ConfirmScreen(
                                    TitleScreen.this,
                                    I18n.translate("selectWorld.deleteQuestion"),
                                    "'" + worldData.getName() + "' " + I18n.translate("selectWorld.deleteWarning"),
                                    I18n.translate("selectWorld.deleteButton"),
                                    I18n.translate("gui.cancel"),
                                    12
                                )
                            );
                    }
                }
            }
        );
        WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
        WorldData worldData = worldStorageSource.getData("Demo_World");
        if (worldData == null) {
            this.buttonResetDemo.active = false;
        }
    }

    private void switchToRealms() {
        RealmsBridge realmsBridge = new RealmsBridge();
        realmsBridge.createMainMenuScreen(this);
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        if (bl && i == 12) {
            WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
            worldStorageSource.flush();
            worldStorageSource.delete("Demo_World");
            this.minecraft.openScreen(this);
        } else if (i == 12) {
            this.minecraft.openScreen(this);
        } else if (i == 13) {
            if (bl) {
                Utils.getOS().openUri(this.warningInfoLink);
            }

            this.minecraft.openScreen(this);
        }
    }

    private void drawBackgroundBase(int i, int j, float f) {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        GlStateManager.matrixMode(5889);
        GlStateManager.pushMatrix();
        GlStateManager.loadIdentity();
        GlStateManager.multMatrix(Matrix4f.m_73986996(120.0, 1.0F, 0.05F, 10.0F));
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
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        int k = 8;

        for (int l = 0; l < 64; l++) {
            GlStateManager.pushMatrix();
            float g = (l % 8 / 8.0F - 0.5F) / 64.0F;
            float h = (l / 8 / 8.0F - 0.5F) / 64.0F;
            float m = 0.0F;
            GlStateManager.translatef(g, h, 0.0F);
            GlStateManager.rotatef(MathHelper.sin(this.renderTicks / 400.0F) * 25.0F + 20.0F, 1.0F, 0.0F, 0.0F);
            GlStateManager.rotatef(-this.renderTicks * 0.1F, 0.0F, 1.0F, 0.0F);

            for (int n = 0; n < 6; n++) {
                GlStateManager.pushMatrix();
                if (n == 1) {
                    GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
                }

                if (n == 2) {
                    GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                }

                if (n == 3) {
                    GlStateManager.rotatef(-90.0F, 0.0F, 1.0F, 0.0F);
                }

                if (n == 4) {
                    GlStateManager.rotatef(90.0F, 1.0F, 0.0F, 0.0F);
                }

                if (n == 5) {
                    GlStateManager.rotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                }

                this.minecraft.getTextureManager().bind(PANORAMA_LOCATIONS[n]);
                bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
                int o = 255 / (l + 1);
                float p = 0.0F;
                bufferBuilder.vertex(-1.0, -1.0, 1.0).texture(0.0, 0.0).color(255, 255, 255, o).nextVertex();
                bufferBuilder.vertex(1.0, -1.0, 1.0).texture(1.0, 0.0).color(255, 255, 255, o).nextVertex();
                bufferBuilder.vertex(1.0, 1.0, 1.0).texture(1.0, 1.0).color(255, 255, 255, o).nextVertex();
                bufferBuilder.vertex(-1.0, 1.0, 1.0).texture(0.0, 1.0).color(255, 255, 255, o).nextVertex();
                tesselator.end();
                GlStateManager.popMatrix();
            }

            GlStateManager.popMatrix();
            GlStateManager.colorMask(true, true, true, false);
        }

        bufferBuilder.offset(0.0, 0.0, 0.0);
        GlStateManager.colorMask(true, true, true, true);
        GlStateManager.matrixMode(5889);
        GlStateManager.popMatrix();
        GlStateManager.matrixMode(5888);
        GlStateManager.popMatrix();
        GlStateManager.depthMask(true);
        GlStateManager.enableCull();
        GlStateManager.enableDepthTest();
    }

    private void drawBackgroundImage() {
        this.minecraft.getTextureManager().bind(this.backgroundLocation);
        GlStateManager.texParameter(3553, 10241, 9729);
        GlStateManager.texParameter(3553, 10240, 9729);
        GlStateManager.copyTexSubImage2D(3553, 0, 0, 0, 0, 0, 256, 256);
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.colorMask(true, true, true, false);
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        GlStateManager.disableAlphaTest();
        int i = 3;

        for (int j = 0; j < 3; j++) {
            float f = 1.0F / (j + 1);
            int k = this.width;
            int l = this.height;
            float g = (j - 1) / 256.0F;
            bufferBuilder.vertex(k, l, this.drawOffset).texture(0.0F + g, 1.0).color(1.0F, 1.0F, 1.0F, f).nextVertex();
            bufferBuilder.vertex(k, 0.0, this.drawOffset).texture(1.0F + g, 1.0).color(1.0F, 1.0F, 1.0F, f).nextVertex();
            bufferBuilder.vertex(0.0, 0.0, this.drawOffset).texture(1.0F + g, 0.0).color(1.0F, 1.0F, 1.0F, f).nextVertex();
            bufferBuilder.vertex(0.0, l, this.drawOffset).texture(0.0F + g, 0.0).color(1.0F, 1.0F, 1.0F, f).nextVertex();
        }

        tesselator.end();
        GlStateManager.enableAlphaTest();
        GlStateManager.colorMask(true, true, true, true);
    }

    private void drawBackground(int i, int j, float f) {
        this.minecraft.getRenderTarget().unbindWrite();
        GlStateManager.viewport(0, 0, 256, 256);
        this.drawBackgroundBase(i, j, f);
        this.drawBackgroundImage();
        this.drawBackgroundImage();
        this.drawBackgroundImage();
        this.drawBackgroundImage();
        this.drawBackgroundImage();
        this.drawBackgroundImage();
        this.drawBackgroundImage();
        this.minecraft.getRenderTarget().bindWrite(true);
        GlStateManager.viewport(0, 0, this.minecraft.window.getWidth(), this.minecraft.window.getHeight());
        float g = 120.0F / (this.width > this.height ? this.width : this.height);
        float h = this.height * g / 256.0F;
        float k = this.width * g / 256.0F;
        int l = this.width;
        int m = this.height;
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder bufferBuilder = tesselator.getBuffer();
        bufferBuilder.begin(7, DefaultVertexFormat.POSITION_TEX_COLOR);
        bufferBuilder.vertex(0.0, m, this.drawOffset).texture(0.5F - h, 0.5F + k).color(1.0F, 1.0F, 1.0F, 1.0F).nextVertex();
        bufferBuilder.vertex(l, m, this.drawOffset).texture(0.5F - h, 0.5F - k).color(1.0F, 1.0F, 1.0F, 1.0F).nextVertex();
        bufferBuilder.vertex(l, 0.0, this.drawOffset).texture(0.5F + h, 0.5F - k).color(1.0F, 1.0F, 1.0F, 1.0F).nextVertex();
        bufferBuilder.vertex(0.0, 0.0, this.drawOffset).texture(0.5F + h, 0.5F + k).color(1.0F, 1.0F, 1.0F, 1.0F).nextVertex();
        tesselator.end();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderTicks += f;
        GlStateManager.disableAlphaTest();
        this.drawBackground(i, j, f);
        GlStateManager.enableAlphaTest();
        int k = 274;
        int l = this.width / 2 - 137;
        int m = 30;
        this.fillGradient(0, 0, this.width, this.height, -2130706433, 16777215);
        this.fillGradient(0, 0, this.width, this.height, 0, Integer.MIN_VALUE);
        this.minecraft.getTextureManager().bind(TITLE_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.ticks < 1.0E-4) {
            this.drawTexture(l + 0, 30, 0, 0, 99, 44);
            this.drawTexture(l + 99, 30, 129, 0, 27, 44);
            this.drawTexture(l + 99 + 26, 30, 126, 0, 3, 44);
            this.drawTexture(l + 99 + 26 + 3, 30, 99, 0, 26, 44);
            this.drawTexture(l + 155, 30, 0, 45, 155, 44);
        } else {
            this.drawTexture(l + 0, 30, 0, 0, 155, 44);
            this.drawTexture(l + 155, 30, 0, 45, 155, 44);
        }

        this.minecraft.getTextureManager().bind(EDITION_LOCATION);
        drawTexture(l + 88, 67, 0.0F, 0.0F, 98, 14, 128.0F, 16.0F);
        GlStateManager.pushMatrix();
        GlStateManager.translatef(this.width / 2 + 90, 70.0F, 0.0F);
        GlStateManager.rotatef(-20.0F, 0.0F, 0.0F, 1.0F);
        float g = 1.8F - MathHelper.abs(MathHelper.sin((float)(Minecraft.getTime() % 1000L) / 1000.0F * (float) (Math.PI * 2)) * 0.1F);
        g = g * 100.0F / (this.textRenderer.getWidth(this.splashText) + 32);
        GlStateManager.scalef(g, g, g);
        this.drawCenteredString(this.textRenderer, this.splashText, 0, -8, -256);
        GlStateManager.popMatrix();
        String string = "Minecraft 17w43a";
        if (this.minecraft.isDemo()) {
            string = string + " Demo";
        } else {
            string = string + ("release".equalsIgnoreCase(this.minecraft.getVersionType()) ? "" : "/" + this.minecraft.getVersionType());
        }

        this.drawString(this.textRenderer, string, 2, this.height - 10, -1);
        this.drawString(this.textRenderer, "Copyright Mojang AB. Do not distribute!", this.copyrightTextX, this.height - 10, -1);
        if (i > this.copyrightTextX && i < this.copyrightTextX + this.copyrightTextWidth && j > this.height - 10 && j < this.height) {
            fill(this.copyrightTextX, this.height - 1, this.copyrightTextX + this.copyrightTextWidth, this.height, -1);
        }

        if (this.outdatedGpuWarning != null && !this.outdatedGpuWarning.isEmpty()) {
            fill(this.x1 - 2, this.y1 - 2, this.x2 + 2, this.y2 - 1, 1428160512);
            this.drawString(this.textRenderer, this.outdatedGpuWarning, this.x1, this.y1, -1);
            this.drawString(this.textRenderer, this.warningInfo, (this.width - this.warningTextWidth) / 2, this.y1 + 12, -1);
        }

        super.render(i, j, f);
        if (this.areRealmsNotificationsEnabled()) {
            this.realmsNotifScreen.render(i, j, f);
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        if (super.mouseClicked(d, e, i)) {
            return true;
        }

        synchronized (this.threadedLock) {
            if (!this.outdatedGpuWarning.isEmpty()
                && !StringUtils.isStringEmpty(this.warningInfoLink)
                && d >= this.x1
                && d <= this.x2
                && e >= this.y1
                && e <= this.y2) {
                ConfirmChatLinkScreen confirmChatLinkScreen = new ConfirmChatLinkScreen(this, this.warningInfoLink, 13, true);
                confirmChatLinkScreen.noWarning();
                this.minecraft.openScreen(confirmChatLinkScreen);
                return true;
            }
        }

        if (this.areRealmsNotificationsEnabled()) {
            return this.realmsNotifScreen.mouseClicked(d, e, i);
        }

        if (d > this.copyrightTextX && d < this.copyrightTextX + this.copyrightTextWidth && e > this.height - 10 && e < this.height) {
            this.minecraft.openScreen(new CreditsScreen(false, Runnables.doNothing()));
        }

        return false;
    }

    @Override
    public void removed() {
        if (this.realmsNotifScreen != null) {
            this.realmsNotifScreen.removed();
        }

        this.defualtBackgroundImage.close();
    }
}

