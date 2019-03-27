package net.minecraft.client.gui.screen;

import com.google.common.util.concurrent.Runnables;
import com.mojang.blaze3d.platform.GLX;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.options.LanguageOptionsScreen;
import net.minecraft.client.gui.screen.options.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.realms.RealmsBridge;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Formatting;
import net.minecraft.text.StringUtils;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_01559903;
import net.minecraft.unmapped.C_21878629;
import net.minecraft.unmapped.C_33807222;
import net.minecraft.unmapped.C_95787742;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.WorldStorageSource;

@Environment(EnvType.CLIENT)
public class TitleScreen extends Screen {
    public static final C_21878629 f_45531244 = new C_21878629(new Identifier("textures/gui/title/background/panorama"));
    private static final Identifier f_14911031 = new Identifier("textures/gui/title/background/panorama_overlay.png");
    private static final Identifier f_35360694 = new Identifier("textures/gui/accessibility.png");
    private final boolean f_99269075;
    @Nullable
    private String splashText;
    private C_01559903 f_19177554;
    private C_01559903 buttonResetDemo;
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
    private static final Identifier TITLE_LOCATION = new Identifier("textures/gui/title/minecraft.png");
    private static final Identifier EDITION_LOCATION = new Identifier("textures/gui/title/edition.png");
    private boolean realmsNotificationScreenCreated;
    private Screen realmsNotifScreen;
    private int copyrightTextWidth;
    private int copyrightTextX;
    private final C_95787742 PANORAMA_LOCATIONS = new C_95787742(f_45531244);
    private boolean f_55805057;
    private long f_43332443;

    public TitleScreen() {
        this(false);
    }

    public TitleScreen(boolean bl) {
        super(new TranslatableText("narrator.screen.title"));
        this.f_55805057 = bl;
        this.f_99269075 = new Random().nextFloat() < 1.0E-4;
        this.outdatedGpuWarning = "";
        if (!GLX.isOpenGL20Avaliable() && !GLX.m_91786967()) {
            this.outdatedGpuWarning = I18n.translate("title.oldgl1");
            this.warningInfo = I18n.translate("title.oldgl2");
            this.warningInfoLink = "https://help.mojang.com/customer/portal/articles/325948?ref=game";
        }
    }

    private boolean areRealmsNotificationsEnabled() {
        return this.minecraft.options.realmsNotifications && this.realmsNotifScreen != null;
    }

    @Override
    public void tick() {
        if (this.areRealmsNotificationsEnabled()) {
            this.realmsNotifScreen.tick();
        }
    }

    public static CompletableFuture<Void> m_78408958(TextureManager textureManager, Executor executor) {
        return CompletableFuture.allOf(
            textureManager.m_22849642(TITLE_LOCATION, executor),
            textureManager.m_22849642(EDITION_LOCATION, executor),
            textureManager.m_22849642(f_14911031, executor),
            f_45531244.m_46348323(textureManager, executor)
        );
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
        if (this.splashText == null) {
            this.splashText = this.minecraft.m_59486877().m_86580999();
        }

        this.copyrightTextWidth = this.textRenderer.getWidth("Copyright Mojang AB. Do not distribute!");
        this.copyrightTextX = this.width - this.copyrightTextWidth - 2;
        int i = 24;
        int j = this.height / 4 + 48;
        if (this.minecraft.isDemo()) {
            this.initWidgetsDemo(j, 24);
        } else {
            this.initWidgetsNormal(j, 24);
        }

        this.addButton(
            new TexturedButtonWidget(
                this.width / 2 - 124,
                j + 72 + 12,
                20,
                20,
                0,
                106,
                20,
                C_01559903.WIDGETS_LOCATION,
                256,
                256,
                c_01559903 -> this.minecraft.openScreen(new LanguageOptionsScreen(this, this.minecraft.options, this.minecraft.getLanguageManager())),
                I18n.translate("narrator.button.language")
            )
        );
        this.f_19177554 = this.addButton(
            new C_01559903(
                this.width / 2 - 100,
                j + 72 + 12,
                98,
                20,
                I18n.translate("menu.options"),
                c_01559903 -> this.minecraft.openScreen(new OptionsScreen(this, this.minecraft.options))
            )
        );
        this.addButton(new C_01559903(this.width / 2 + 2, j + 72 + 12, 98, 20, I18n.translate("menu.quit"), c_01559903 -> this.minecraft.stop()));
        this.addButton(
            new TexturedButtonWidget(
                this.width / 2 + 104,
                j + 72 + 12,
                20,
                20,
                0,
                0,
                20,
                f_35360694,
                32,
                64,
                c_01559903 -> this.minecraft.openScreen(new C_33807222(this, this.minecraft.options)),
                I18n.translate("narrator.button.accessibility")
            )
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
        if (this.minecraft.options.realmsNotifications && !this.realmsNotificationScreenCreated) {
            RealmsBridge realmsBridge = new RealmsBridge();
            this.realmsNotifScreen = realmsBridge.createNotificationScreen(this);
            this.realmsNotificationScreenCreated = true;
        }

        if (this.areRealmsNotificationsEnabled()) {
            this.realmsNotifScreen.init(this.minecraft, this.width, this.height);
        }
    }

    private void initWidgetsNormal(int i, int j) {
        this.addButton(
            new C_01559903(
                this.width / 2 - 100, i, 200, 20, I18n.translate("menu.singleplayer"), c_01559903 -> this.minecraft.openScreen(new SelectWorldScreen(this))
            )
        );
        this.addButton(
            new C_01559903(
                this.width / 2 - 100,
                i + j * 1,
                200,
                20,
                I18n.translate("menu.multiplayer"),
                c_01559903 -> this.minecraft.openScreen(new MultiplayerScreen(this))
            )
        );
        this.addButton(new C_01559903(this.width / 2 - 100, i + j * 2, 200, 20, I18n.translate("menu.online"), c_01559903 -> this.switchToRealms()));
    }

    private void initWidgetsDemo(int i, int j) {
        this.addButton(
            new C_01559903(
                this.width / 2 - 100,
                i,
                200,
                20,
                I18n.translate("menu.playdemo"),
                c_01559903 -> this.minecraft.startGame("Demo_World", "Demo_World", MinecraftServer.f_99517375)
            )
        );
        this.buttonResetDemo = this.addButton(
            new C_01559903(
                this.width / 2 - 100,
                i + j * 1,
                200,
                20,
                I18n.translate("menu.resetdemo"),
                c_01559903 -> {
                    WorldStorageSource worldStorageSourcex = this.minecraft.getWorldStorageSource();
                    WorldData worldDatax = worldStorageSourcex.needsConversion("Demo_World");
                    if (worldDatax != null) {
                        this.minecraft
                            .openScreen(
                                new ConfirmScreen(
                                    this,
                                    new TranslatableText("selectWorld.deleteQuestion"),
                                    new TranslatableText("selectWorld.deleteWarning", worldDatax.getName()),
                                    I18n.translate("selectWorld.deleteButton"),
                                    I18n.translate("gui.cancel"),
                                    12
                                )
                            );
                    }
                }
            )
        );
        WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
        WorldData worldData = worldStorageSource.needsConversion("Demo_World");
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

    @Override
    public void render(int i, int j, float f) {
        if (this.f_43332443 == 0L && this.f_55805057) {
            this.f_43332443 = Utils.getTimeMillis();
        }

        float g = this.f_55805057 ? (float)(Utils.getTimeMillis() - this.f_43332443) / 1000.0F : 1.0F;
        fill(0, 0, this.width, this.height, -1);
        this.PANORAMA_LOCATIONS.m_22334914(f, MathHelper.clamp(g, 0.0F, 1.0F));
        int k = 274;
        int l = this.width / 2 - 137;
        int m = 30;
        this.minecraft.getTextureManager().bind(f_14911031);
        GlStateManager.enableBlend();
        GlStateManager.blendFactor(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(1.0F, 1.0F, 1.0F, this.f_55805057 ? MathHelper.ceil(MathHelper.clamp(g, 0.0F, 1.0F)) : 1.0F);
        drawTexture(0, 0, 0.0F, 0.0F, 16, 128, this.width, this.height, 16.0F, 128.0F);
        float h = this.f_55805057 ? MathHelper.clamp(g - 1.0F, 0.0F, 1.0F) : 1.0F;
        int n = MathHelper.ceil(h * 255.0F) << 24;
        if ((n & -67108864) != 0) {
            this.minecraft.getTextureManager().bind(TITLE_LOCATION);
            GlStateManager.color(1.0F, 1.0F, 1.0F, h);
            if (this.f_99269075) {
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
            if (this.splashText != null) {
                GlStateManager.pushMatrix();
                GlStateManager.translate(this.width / 2 + 90, 70.0F, 0.0F);
                GlStateManager.rotate(-20.0F, 0.0F, 0.0F, 1.0F);
                float o = 1.8F - MathHelper.abs(MathHelper.sin((float)(Utils.getTimeMillis() % 1000L) / 1000.0F * (float) (Math.PI * 2)) * 0.1F);
                o = o * 100.0F / (this.textRenderer.getWidth(this.splashText) + 32);
                GlStateManager.scale(o, o, o);
                this.drawCenteredString(this.textRenderer, this.splashText, 0, -8, 16776960 | n);
                GlStateManager.popMatrix();
            }

            String string = "Minecraft " + SharedConstants.m_66841122().getName();
            if (this.minecraft.isDemo()) {
                string = string + " Demo";
            } else {
                string = string + ("release".equalsIgnoreCase(this.minecraft.getVersionType()) ? "" : "/" + this.minecraft.getVersionType());
            }

            this.drawString(this.textRenderer, string, 2, this.height - 10, 16777215 | n);
            this.drawString(this.textRenderer, "Copyright Mojang AB. Do not distribute!", this.copyrightTextX, this.height - 10, 16777215 | n);
            if (i > this.copyrightTextX && i < this.copyrightTextX + this.copyrightTextWidth && j > this.height - 10 && j < this.height) {
                fill(this.copyrightTextX, this.height - 1, this.copyrightTextX + this.copyrightTextWidth, this.height, 16777215 | n);
            }

            if (this.outdatedGpuWarning != null && !this.outdatedGpuWarning.isEmpty()) {
                fill(this.x1 - 2, this.y1 - 2, this.x2 + 2, this.y2 - 1, 1428160512);
                this.drawString(this.textRenderer, this.outdatedGpuWarning, this.x1, this.y1, 16777215 | n);
                this.drawString(this.textRenderer, this.warningInfo, (this.width - this.warningTextWidth) / 2, this.y1 + 12, 16777215 | n);
            }

            for (ButtonWidget buttonWidget : this.buttons) {
                buttonWidget.setAlpha(h);
            }

            super.render(i, j, f);
            if (this.areRealmsNotificationsEnabled() && h >= 1.0F) {
                this.realmsNotifScreen.render(i, j, f);
            }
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
                this.minecraft.openScreen(confirmChatLinkScreen);
                return true;
            }
        }

        if (this.areRealmsNotificationsEnabled() && this.realmsNotifScreen.mouseClicked(d, e, i)) {
            return true;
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
    }
}

