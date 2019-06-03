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
import net.minecraft.client.gui.GuiElement;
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
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_0818095;
import net.minecraft.unmapped.C_7960165;
import net.minecraft.unmapped.C_8068111;
import net.minecraft.unmapped.C_9169016;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.WorldStorageSource;

@Environment(EnvType.CLIENT)
public class TitleScreen extends Screen {
    public static final C_9169016 f_3637898 = new C_9169016(new Identifier("textures/gui/title/background/panorama"));
    private static final Identifier f_7357553 = new Identifier("textures/gui/title/background/panorama_overlay.png");
    private static final Identifier f_4583826 = new Identifier("textures/gui/accessibility.png");
    private final boolean f_0755202;
    @Nullable
    private String splashText;
    private C_0818095 buttonResetDemo;
    @Nullable
    private TitleScreen.C_7113161 f_1527794;
    private static final Identifier TITLE_LOCATION = new Identifier("textures/gui/title/minecraft.png");
    private static final Identifier EDITION_LOCATION = new Identifier("textures/gui/title/edition.png");
    private boolean realmsNotificationScreenCreated;
    private Screen realmsNotifScreen;
    private int copyrightTextWidth;
    private int copyrightTextX;
    private final C_7960165 PANORAMA_LOCATIONS = new C_7960165(f_3637898);
    private final boolean f_5187789;
    private long f_2125159;

    public TitleScreen() {
        this(false);
    }

    public TitleScreen(boolean bl) {
        super(new TranslatableText("narrator.screen.title"));
        this.f_5187789 = bl;
        this.f_0755202 = new Random().nextFloat() < 1.0E-4;
        if (!GLX.supportsOpenGL2() && !GLX.isNextGen()) {
            this.f_1527794 = new TitleScreen.C_7113161(
                new TranslatableText("title.oldgl.eol.line1").setFormatting(Formatting.RED).setFormatting(Formatting.BOLD),
                new TranslatableText("title.oldgl.eol.line2").setFormatting(Formatting.RED).setFormatting(Formatting.BOLD),
                "https://help.mojang.com/customer/portal/articles/325948?ref=game"
            );
        } else if (!GLX.supportsOpenGL32()) {
            this.f_1527794 = new TitleScreen.C_7113161(
                new TranslatableText("title.oldgl.deprecation.line1"),
                new TranslatableText("title.oldgl.deprecation.line2"),
                "https://help.mojang.com/customer/portal/articles/325948?ref=game"
            );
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

    public static CompletableFuture<Void> m_5550761(TextureManager textureManager, Executor executor) {
        return CompletableFuture.allOf(
            textureManager.m_1459817(TITLE_LOCATION, executor),
            textureManager.m_1459817(EDITION_LOCATION, executor),
            textureManager.m_1459817(f_7357553, executor),
            f_3637898.m_8132871(textureManager, executor)
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    protected void init() {
        if (this.splashText == null) {
            this.splashText = this.minecraft.m_0342558().m_3683814();
        }

        this.copyrightTextWidth = this.font.getWidth("Copyright Mojang AB. Do not distribute!");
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
                C_0818095.WIDGETS_LOCATION,
                256,
                256,
                c_0818095 -> this.minecraft.openScreen(new LanguageOptionsScreen(this, this.minecraft.options, this.minecraft.getLanguageManager())),
                I18n.translate("narrator.button.language")
            )
        );
        this.addButton(
            new C_0818095(
                this.width / 2 - 100,
                j + 72 + 12,
                98,
                20,
                I18n.translate("menu.options"),
                c_0818095 -> this.minecraft.openScreen(new OptionsScreen(this, this.minecraft.options))
            )
        );
        this.addButton(new C_0818095(this.width / 2 + 2, j + 72 + 12, 98, 20, I18n.translate("menu.quit"), c_0818095 -> this.minecraft.stop()));
        this.addButton(
            new TexturedButtonWidget(
                this.width / 2 + 104,
                j + 72 + 12,
                20,
                20,
                0,
                0,
                20,
                f_4583826,
                32,
                64,
                c_0818095 -> this.minecraft.openScreen(new C_8068111(this, this.minecraft.options)),
                I18n.translate("narrator.button.accessibility")
            )
        );
        if (this.f_1527794 != null) {
            this.f_1527794.m_5246958(j);
        }

        this.minecraft.setConnectedToRealms(false);
        if (this.minecraft.options.realmsNotifications && !this.realmsNotificationScreenCreated) {
            RealmsBridge realmsBridge = new RealmsBridge();
            this.realmsNotifScreen = realmsBridge.getNotificationScreen(this);
            this.realmsNotificationScreenCreated = true;
        }

        if (this.areRealmsNotificationsEnabled()) {
            this.realmsNotifScreen.init(this.minecraft, this.width, this.height);
        }
    }

    private void initWidgetsNormal(int i, int j) {
        this.addButton(
            new C_0818095(
                this.width / 2 - 100, i, 200, 20, I18n.translate("menu.singleplayer"), c_0818095 -> this.minecraft.openScreen(new SelectWorldScreen(this))
            )
        );
        this.addButton(
            new C_0818095(
                this.width / 2 - 100,
                i + j * 1,
                200,
                20,
                I18n.translate("menu.multiplayer"),
                c_0818095 -> this.minecraft.openScreen(new MultiplayerScreen(this))
            )
        );
        this.addButton(new C_0818095(this.width / 2 - 100, i + j * 2, 200, 20, I18n.translate("menu.online"), c_0818095 -> this.switchToRealms()));
    }

    private void initWidgetsDemo(int i, int j) {
        this.addButton(
            new C_0818095(
                this.width / 2 - 100,
                i,
                200,
                20,
                I18n.translate("menu.playdemo"),
                c_0818095 -> this.minecraft.startGame("Demo_World", "Demo_World", MinecraftServer.f_5739802)
            )
        );
        this.buttonResetDemo = this.addButton(
            new C_0818095(
                this.width / 2 - 100,
                i + j * 1,
                200,
                20,
                I18n.translate("menu.resetdemo"),
                c_0818095 -> {
                    WorldStorageSource worldStorageSourcex = this.minecraft.getWorldStorageSource();
                    WorldData worldDatax = worldStorageSourcex.needsConversion("Demo_World");
                    if (worldDatax != null) {
                        this.minecraft
                            .openScreen(
                                new ConfirmScreen(
                                    this::m_0081013,
                                    new TranslatableText("selectWorld.deleteQuestion"),
                                    new TranslatableText("selectWorld.deleteWarning", worldDatax.getName()),
                                    I18n.translate("selectWorld.deleteButton"),
                                    I18n.translate("gui.cancel")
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
        realmsBridge.switchToRealms(this);
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.f_2125159 == 0L && this.f_5187789) {
            this.f_2125159 = Utils.getTimeMillis();
        }

        float g = this.f_5187789 ? (float)(Utils.getTimeMillis() - this.f_2125159) / 1000.0F : 1.0F;
        fill(0, 0, this.width, this.height, -1);
        this.PANORAMA_LOCATIONS.m_3725073(f, MathHelper.clamp(g, 0.0F, 1.0F));
        int k = 274;
        int l = this.width / 2 - 137;
        int m = 30;
        this.minecraft.getTextureManager().bind(f_7357553);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, this.f_5187789 ? MathHelper.ceil(MathHelper.clamp(g, 0.0F, 1.0F)) : 1.0F);
        blit(0, 0, this.width, this.height, 0.0F, 0.0F, 16, 128, 16, 128);
        float h = this.f_5187789 ? MathHelper.clamp(g - 1.0F, 0.0F, 1.0F) : 1.0F;
        int n = MathHelper.ceil(h * 255.0F) << 24;
        if ((n & -67108864) != 0) {
            this.minecraft.getTextureManager().bind(TITLE_LOCATION);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, h);
            if (this.f_0755202) {
                this.blit(l + 0, 30, 0, 0, 99, 44);
                this.blit(l + 99, 30, 129, 0, 27, 44);
                this.blit(l + 99 + 26, 30, 126, 0, 3, 44);
                this.blit(l + 99 + 26 + 3, 30, 99, 0, 26, 44);
                this.blit(l + 155, 30, 0, 45, 155, 44);
            } else {
                this.blit(l + 0, 30, 0, 0, 155, 44);
                this.blit(l + 155, 30, 0, 45, 155, 44);
            }

            this.minecraft.getTextureManager().bind(EDITION_LOCATION);
            blit(l + 88, 67, 0.0F, 0.0F, 98, 14, 128, 16);
            if (this.splashText != null) {
                GlStateManager.pushMatrix();
                GlStateManager.translatef(this.width / 2 + 90, 70.0F, 0.0F);
                GlStateManager.rotatef(-20.0F, 0.0F, 0.0F, 1.0F);
                float o = 1.8F - MathHelper.abs(MathHelper.sin((float)(Utils.getTimeMillis() % 1000L) / 1000.0F * (float) (Math.PI * 2)) * 0.1F);
                o = o * 100.0F / (this.font.getWidth(this.splashText) + 32);
                GlStateManager.scalef(o, o, o);
                this.drawCenteredString(this.font, this.splashText, 0, -8, 16776960 | n);
                GlStateManager.popMatrix();
            }

            String string = "Minecraft " + SharedConstants.m_0171173().getName();
            if (this.minecraft.isDemo()) {
                string = string + " Demo";
            } else {
                string = string + ("release".equalsIgnoreCase(this.minecraft.getVersionType()) ? "" : "/" + this.minecraft.getVersionType());
            }

            this.drawString(this.font, string, 2, this.height - 10, 16777215 | n);
            this.drawString(this.font, "Copyright Mojang AB. Do not distribute!", this.copyrightTextX, this.height - 10, 16777215 | n);
            if (i > this.copyrightTextX && i < this.copyrightTextX + this.copyrightTextWidth && j > this.height - 10 && j < this.height) {
                fill(this.copyrightTextX, this.height - 1, this.copyrightTextX + this.copyrightTextWidth, this.height, 16777215 | n);
            }

            if (this.f_1527794 != null) {
                this.f_1527794.m_0123349(n);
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

        if (this.f_1527794 != null && this.f_1527794.m_4781421(d, e)) {
            return true;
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

    private void m_0081013(boolean bl) {
        if (bl) {
            WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
            worldStorageSource.delete("Demo_World");
        }

        this.minecraft.openScreen(this);
    }

    @Environment(EnvType.CLIENT)
    class C_7113161 {
        private int f_9930014;
        private int f_7140024;
        private int f_1275459;
        private int f_3103344;
        private int f_9459196;
        private final Text f_0599123;
        private final Text f_1243900;
        private final String f_5128453;

        public C_7113161(Text text, Text text2, String string) {
            this.f_0599123 = text;
            this.f_1243900 = text2;
            this.f_5128453 = string;
        }

        public void m_5246958(int i) {
            int j = TitleScreen.this.font.getWidth(this.f_0599123.getString());
            this.f_9930014 = TitleScreen.this.font.getWidth(this.f_1243900.getString());
            int k = Math.max(j, this.f_9930014);
            this.f_7140024 = (TitleScreen.this.width - k) / 2;
            this.f_1275459 = i - 24;
            this.f_3103344 = this.f_7140024 + k;
            this.f_9459196 = this.f_1275459 + 24;
        }

        public void m_0123349(int i) {
            GuiElement.fill(this.f_7140024 - 2, this.f_1275459 - 2, this.f_3103344 + 2, this.f_9459196 - 1, 1428160512);
            TitleScreen.this.drawString(TitleScreen.this.font, this.f_0599123.getFormattedString(), this.f_7140024, this.f_1275459, 16777215 | i);
            TitleScreen.this.drawString(
                TitleScreen.this.font, this.f_1243900.getFormattedString(), (TitleScreen.this.width - this.f_9930014) / 2, this.f_1275459 + 12, 16777215 | i
            );
        }

        public boolean m_4781421(double d, double e) {
            if (!StringUtils.isStringEmpty(this.f_5128453) && d >= this.f_7140024 && d <= this.f_3103344 && e >= this.f_1275459 && e <= this.f_9459196) {
                TitleScreen.this.minecraft.openScreen(new ConfirmChatLinkScreen(bl -> {
                    if (bl) {
                        Utils.getOS().openUri(this.f_5128453);
                    }

                    TitleScreen.this.minecraft.openScreen(TitleScreen.this);
                }, this.f_5128453, true));
                return true;
            } else {
                return false;
            }
        }
    }
}

