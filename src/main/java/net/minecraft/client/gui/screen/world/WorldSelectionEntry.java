package net.minecraft.client.gui.screen.world;

import com.google.common.hash.Hashing;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.NativeImage;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_52910124;
import net.minecraft.util.Utils;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.WorldSaveInfo;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public final class WorldSelectionEntry extends EntryListWidget.Entry<WorldSelectionEntry> implements AutoCloseable {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final DateFormat DATE_FORMAT = new SimpleDateFormat();
    private static final Identifier ICON_MISSING_LOCATION = new Identifier("textures/misc/unknown_server.png");
    private static final Identifier ICON_OVERLAY_LOCATION = new Identifier("textures/gui/world_selection.png");
    private final Minecraft minecraft;
    private final SelectWorldScreen screen;
    private final WorldSaveInfo info;
    private final Identifier iconLocation;
    private final WorldSelectionList list;
    private File iconFile;
    @Nullable
    private final DynamicTexture icon;
    private long lastClickTime;

    public WorldSelectionEntry(WorldSelectionList worldSelectionList, WorldSaveInfo worldSaveInfo, WorldStorageSource worldStorageSource) {
        this.list = worldSelectionList;
        this.screen = worldSelectionList.getScreen();
        this.info = worldSaveInfo;
        this.minecraft = Minecraft.getInstance();
        this.iconLocation = new Identifier("worlds/" + Hashing.sha1().hashUnencodedChars(worldSaveInfo.getSaveName()) + "/icon");
        this.iconFile = worldStorageSource.getFile(worldSaveInfo.getSaveName(), "icon.png");
        if (!this.iconFile.isFile()) {
            this.iconFile = null;
        }

        this.icon = this.loadIcon();
    }

    @Override
    public void render(int i, int j, int k, int l, boolean bl, float f) {
        int m = this.getY();
        int n = this.getX();
        String string = this.info.getName();
        String string2 = this.info.getSaveName() + " (" + DATE_FORMAT.format(new Date(this.info.getLastPlayed())) + ")";
        String string3 = "";
        if (StringUtils.isEmpty(string)) {
            string = I18n.translate("selectWorld.world") + " " + (this.getIndex() + 1);
        }

        if (this.info.isSameVersion()) {
            string3 = I18n.translate("selectWorld.conversion") + " " + string3;
        } else {
            string3 = I18n.translate("gameMode." + this.info.getGameMode().getKey());
            if (this.info.isHardcore()) {
                string3 = Formatting.DARK_RED + I18n.translate("gameMode.hardcore") + Formatting.RESET;
            }

            if (this.info.areCheatsEnabled()) {
                string3 = string3 + ", " + I18n.translate("selectWorld.cheats");
            }

            String string4 = this.info.getVersionName().getFormattedString();
            if (this.info.markInWorldList()) {
                if (this.info.isTooNew()) {
                    string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + Formatting.RED + string4 + Formatting.RESET;
                } else {
                    string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + Formatting.ITALIC + string4 + Formatting.RESET;
                }
            } else {
                string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + string4;
            }
        }

        this.minecraft.textRenderer.draw(string, n + 32 + 3, m + 1, 16777215);
        this.minecraft.textRenderer.draw(string2, n + 32 + 3, m + this.minecraft.textRenderer.fontHeight + 3, 8421504);
        this.minecraft.textRenderer.draw(string3, n + 32 + 3, m + this.minecraft.textRenderer.fontHeight + this.minecraft.textRenderer.fontHeight + 3, 8421504);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(this.icon != null ? this.iconLocation : ICON_MISSING_LOCATION);
        GlStateManager.enableBlend();
        GuiElement.drawTexture(n, m, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
        GlStateManager.disableBlend();
        if (this.minecraft.options.touchscreen || bl) {
            this.minecraft.getTextureManager().bind(ICON_OVERLAY_LOCATION);
            GuiElement.fill(n, m, n + 32, m + 32, -1601138544);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int o = k - n;
            int p = o < 32 ? 32 : 0;
            if (this.info.markInWorldList()) {
                GuiElement.drawTexture(n, m, 32.0F, p, 32, 32, 256.0F, 256.0F);
                if (this.info.isOldCustomizedWorld()) {
                    GuiElement.drawTexture(n, m, 96.0F, p, 32, 32, 256.0F, 256.0F);
                    if (o < 32) {
                        Text text = new TranslatableText("selectWorld.tooltip.unsupported", this.info.getVersionName()).setFormatting(Formatting.RED);
                        this.screen.setTooltip(this.minecraft.textRenderer.insertLineBreaks(text.getFormattedString(), 175));
                    }
                } else if (this.info.isTooNew()) {
                    GuiElement.drawTexture(n, m, 96.0F, p, 32, 32, 256.0F, 256.0F);
                    if (o < 32) {
                        this.screen
                            .setTooltip(
                                Formatting.RED
                                    + I18n.translate("selectWorld.tooltip.fromNewerVersion1")
                                    + "\n"
                                    + Formatting.RED
                                    + I18n.translate("selectWorld.tooltip.fromNewerVersion2")
                            );
                    }
                } else {
                    GuiElement.drawTexture(n, m, 64.0F, p, 32, 32, 256.0F, 256.0F);
                    if (o < 32) {
                        this.screen
                            .setTooltip(
                                Formatting.GOLD
                                    + I18n.translate("selectWorld.tooltip.snapshot1")
                                    + "\n"
                                    + Formatting.GOLD
                                    + I18n.translate("selectWorld.tooltip.snapshot2")
                            );
                    }
                }
            } else {
                GuiElement.drawTexture(n, m, 0.0F, p, 32, 32, 256.0F, 256.0F);
            }
        }
    }

    @Override
    public boolean mouseClicked(double d, double e, int i) {
        this.list.select(this.getIndex());
        if (d - this.getX() <= 32.0) {
            this.select();
            return true;
        } else if (Utils.getTimeMillis() - this.lastClickTime < 250L) {
            this.select();
            return true;
        } else {
            this.lastClickTime = Utils.getTimeMillis();
            return false;
        }
    }

    public void select() {
        if (this.info.isOutdated() || this.info.isOldCustomizedWorld()) {
            String string = I18n.translate("selectWorld.backupQuestion");
            String string2 = I18n.translate("selectWorld.backupWarning", this.info.getVersionName().getFormattedString(), "1.13-pre8");
            if (this.info.isOldCustomizedWorld()) {
                string = I18n.translate("selectWorld.backupQuestion.customized");
                string2 = I18n.translate("selectWorld.backupWarning.customized");
            }

            this.minecraft.openScreen(new ConfirmScreen((bl, i) -> {
                if (bl) {
                    String stringx = this.info.getSaveName();
                    EditWorldScreen.m_32128473(this.minecraft.getWorldStorageSource(), stringx);
                }

                this.join();
            }, string, string2, I18n.translate("selectWorld.backupJoinConfirmButton"), I18n.translate("selectWorld.backupJoinSkipButton"), 0) {
                @Override
                protected void init() {
                    super.init();
                    this.addButton(new ButtonWidget(1, this.width / 2 - 155 + 80, this.height / 6 + 120, 150, 20, I18n.translate("gui.cancel")) {
                        @Override
                        public void click(double d, double e) {
                            minecraft.openScreen(WorldSelectionEntry.this.screen);
                        }
                    });
                }

                @Override
                public boolean keyPressed(int i, int j, int k) {
                    if (i == 256) {
                        this.minecraft.openScreen(WorldSelectionEntry.this.screen);
                        return true;
                    } else {
                        return super.keyPressed(i, j, k);
                    }
                }
            });
        } else if (this.info.isTooNew()) {
            this.minecraft
                .openScreen(
                    new ConfirmScreen(
                        (bl, i) -> {
                            if (bl) {
                                try {
                                    this.join();
                                } catch (Exception exception) {
                                    LOGGER.error("Failure to open 'future world'", exception);
                                    this.minecraft
                                        .openScreen(
                                            new C_52910124(
                                                () -> this.minecraft.openScreen(this.screen),
                                                new TranslatableText("selectWorld.futureworld.error.title"),
                                                new TranslatableText("selectWorld.futureworld.error.text")
                                            )
                                        );
                                }
                            } else {
                                this.minecraft.openScreen(this.screen);
                            }
                        },
                        I18n.translate("selectWorld.versionQuestion"),
                        I18n.translate("selectWorld.versionWarning", this.info.getVersionName().getFormattedString()),
                        I18n.translate("selectWorld.versionJoinButton"),
                        I18n.translate("gui.cancel"),
                        0
                    )
                );
        } else {
            this.join();
        }
    }

    public void delete() {
        this.minecraft
            .openScreen(
                new ConfirmScreen(
                    (bl, i) -> {
                        if (bl) {
                            this.minecraft.openScreen(new ProgressScreen());
                            WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
                            worldStorageSource.flush();
                            worldStorageSource.delete(this.info.getSaveName());
                            this.list.load();
                        }

                        this.minecraft.openScreen(this.screen);
                    },
                    I18n.translate("selectWorld.deleteQuestion"),
                    I18n.translate("selectWorld.deleteWarning", this.info.getName()),
                    I18n.translate("selectWorld.deleteButton"),
                    I18n.translate("gui.cancel"),
                    0
                )
            );
    }

    public void edit() {
        this.minecraft.openScreen(new EditWorldScreen(this.screen, this.info.getSaveName()));
    }

    public void recreate() {
        try {
            this.minecraft.openScreen(new ProgressScreen());
            CreateWorldScreen createWorldScreen = new CreateWorldScreen(this.screen);
            WorldStorage worldStorage = this.minecraft.getWorldStorageSource().get(this.info.getSaveName(), null);
            WorldData worldData = worldStorage.loadData();
            worldStorage.forceSave();
            if (worldData != null) {
                createWorldScreen.copyWorld(worldData);
                if (this.info.isOldCustomizedWorld()) {
                    this.minecraft
                        .openScreen(
                            new ConfirmScreen(
                                (bl, i) -> {
                                    if (bl) {
                                        this.minecraft.openScreen(createWorldScreen);
                                    } else {
                                        this.minecraft.openScreen(this.screen);
                                    }
                                },
                                I18n.translate("selectWorld.recreate.customized.title"),
                                I18n.translate("selectWorld.recreate.customized.text"),
                                I18n.translate("gui.proceed"),
                                I18n.translate("gui.cancel"),
                                0
                            )
                        );
                } else {
                    this.minecraft.openScreen(createWorldScreen);
                }
            }
        } catch (Exception exception) {
            LOGGER.error("Unable to recreate world", exception);
            this.minecraft
                .openScreen(
                    new C_52910124(
                        () -> this.minecraft.openScreen(this.screen),
                        new TranslatableText("selectWorld.recreate.error.title"),
                        new TranslatableText("selectWorld.recreate.error.text")
                    )
                );
        }
    }

    private void join() {
        this.minecraft.getSoundManager().play(SimpleSoundInstance.of(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        if (this.minecraft.getWorldStorageSource().exists(this.info.getSaveName())) {
            this.minecraft.startGame(this.info.getSaveName(), this.info.getName(), null);
        }
    }

    @Nullable
    private DynamicTexture loadIcon() {
        boolean bl = this.iconFile != null && this.iconFile.isFile();
        if (bl) {
            try (InputStream inputStream = new FileInputStream(this.iconFile)) {
                NativeImage nativeImage = NativeImage.read(inputStream);
                Validate.validState(nativeImage.getWidth() == 64, "Must be 64 pixels wide");
                Validate.validState(nativeImage.getHeight() == 64, "Must be 64 pixels high");
                DynamicTexture dynamicTexture = new DynamicTexture(nativeImage);
                this.minecraft.getTextureManager().register(this.iconLocation, dynamicTexture);
                return dynamicTexture;
            } catch (Throwable throwable) {
                LOGGER.error("Invalid icon for world {}", this.info.getSaveName(), throwable);
                this.iconFile = null;
                return null;
            }
        } else {
            this.minecraft.getTextureManager().close(this.iconLocation);
            return null;
        }
    }

    @Override
    public void close() {
        if (this.icon != null) {
            this.icon.close();
        }
    }

    @Override
    public void renderOutOfBounds(float f) {
    }
}

