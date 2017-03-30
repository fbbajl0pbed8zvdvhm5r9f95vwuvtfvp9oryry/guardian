package net.minecraft.client.gui.screen.world;

import java.awt.image.BufferedImage;
import java.io.File;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.imageio.ImageIO;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConfirmationListener;
import net.minecraft.client.gui.screen.ProgressScreen;
import net.minecraft.client.gui.widget.EntryListWidget;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.instance.SimpleSoundInstance;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Formatting;
import net.minecraft.world.WorldData;
import net.minecraft.world.storage.WorldSaveInfo;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class WorldSelectionEntry implements EntryListWidget.Entry {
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
    private DynamicTexture icon;
    private long lastClickTime;

    public WorldSelectionEntry(WorldSelectionList worldSelectionList, WorldSaveInfo worldSaveInfo, WorldStorageSource worldStorageSource) {
        this.list = worldSelectionList;
        this.screen = worldSelectionList.getScreen();
        this.info = worldSaveInfo;
        this.minecraft = Minecraft.getInstance();
        this.iconLocation = new Identifier("worlds/" + worldSaveInfo.getSaveName() + "/icon");
        this.iconFile = worldStorageSource.getFile(worldSaveInfo.getSaveName(), "icon.png");
        if (!this.iconFile.isFile()) {
            this.iconFile = null;
        }

        this.loadIcon();
    }

    @Override
    public void render(int i, int j, int k, int l, int m, int n, int o, boolean bl, float f) {
        String string = this.info.getName();
        String string2 = this.info.getSaveName() + " (" + DATE_FORMAT.format(new Date(this.info.getLastPlayed())) + ")";
        String string3 = "";
        if (StringUtils.isEmpty(string)) {
            string = I18n.translate("selectWorld.world") + " " + (i + 1);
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

            String string4 = this.info.getVersionName();
            if (this.info.markInWorldList()) {
                if (this.info.isOutdated()) {
                    string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + Formatting.RED + string4 + Formatting.RESET;
                } else {
                    string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + Formatting.ITALIC + string4 + Formatting.RESET;
                }
            } else {
                string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + string4;
            }
        }

        this.minecraft.textRenderer.draw(string, j + 32 + 3, k + 1, 16777215);
        this.minecraft.textRenderer.draw(string2, j + 32 + 3, k + this.minecraft.textRenderer.fontHeight + 3, 8421504);
        this.minecraft.textRenderer.draw(string3, j + 32 + 3, k + this.minecraft.textRenderer.fontHeight + this.minecraft.textRenderer.fontHeight + 3, 8421504);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(this.icon != null ? this.iconLocation : ICON_MISSING_LOCATION);
        GlStateManager.enableBlend();
        GuiElement.drawTexture(j, k, 0.0F, 0.0F, 32, 32, 32.0F, 32.0F);
        GlStateManager.disableBlend();
        if (this.minecraft.options.touchscreen || bl) {
            this.minecraft.getTextureManager().bind(ICON_OVERLAY_LOCATION);
            GuiElement.fill(j, k, j + 32, k + 32, -1601138544);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            int p = n - j;
            int q = p < 32 ? 32 : 0;
            if (this.info.markInWorldList()) {
                GuiElement.drawTexture(j, k, 32.0F, q, 32, 32, 256.0F, 256.0F);
                if (this.info.isOutdated()) {
                    GuiElement.drawTexture(j, k, 96.0F, q, 32, 32, 256.0F, 256.0F);
                    if (p < 32) {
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
                    GuiElement.drawTexture(j, k, 64.0F, q, 32, 32, 256.0F, 256.0F);
                    if (p < 32) {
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
                GuiElement.drawTexture(j, k, 0.0F, q, 32, 32, 256.0F, 256.0F);
            }
        }
    }

    @Override
    public boolean mouseClicked(int i, int j, int k, int l, int m, int n) {
        this.list.select(i);
        if (m <= 32 && m < 32) {
            this.select();
            return true;
        } else if (Minecraft.getTime() - this.lastClickTime < 250L) {
            this.select();
            return true;
        } else {
            this.lastClickTime = Minecraft.getTime();
            return false;
        }
    }

    public void select() {
        if (this.info.isOutdated()) {
            this.minecraft
                .openScreen(
                    new ConfirmScreen(
                        new ConfirmationListener() {
                            @Override
                            public void confirmResult(boolean bl, int i) {
                                if (bl) {
                                    WorldSelectionEntry.this.join();
                                } else {
                                    WorldSelectionEntry.this.minecraft.openScreen(WorldSelectionEntry.this.screen);
                                }
                            }
                        },
                        I18n.translate("selectWorld.versionQuestion"),
                        I18n.translate("selectWorld.versionWarning", this.info.getVersionName()),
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
                    new ConfirmationListener() {
                        @Override
                        public void confirmResult(boolean bl, int i) {
                            if (bl) {
                                WorldSelectionEntry.this.minecraft.openScreen(new ProgressScreen());
                                WorldStorageSource worldStorageSource = WorldSelectionEntry.this.minecraft.getWorldStorageSource();
                                worldStorageSource.flush();
                                worldStorageSource.delete(WorldSelectionEntry.this.info.getSaveName());
                                WorldSelectionEntry.this.list.load();
                            }

                            WorldSelectionEntry.this.minecraft.openScreen(WorldSelectionEntry.this.screen);
                        }
                    },
                    I18n.translate("selectWorld.deleteQuestion"),
                    "'" + this.info.getName() + "' " + I18n.translate("selectWorld.deleteWarning"),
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
        this.minecraft.openScreen(new ProgressScreen());
        CreateWorldScreen createWorldScreen = new CreateWorldScreen(this.screen);
        WorldStorage worldStorage = this.minecraft.getWorldStorageSource().get(this.info.getSaveName(), false);
        WorldData worldData = worldStorage.loadData();
        worldStorage.forceSave();
        if (worldData != null) {
            createWorldScreen.copyWorld(worldData);
            this.minecraft.openScreen(createWorldScreen);
        }
    }

    private void join() {
        this.minecraft.getSoundManager().play(SimpleSoundInstance.of(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        if (this.minecraft.getWorldStorageSource().exists(this.info.getSaveName())) {
            this.minecraft.startGame(this.info.getSaveName(), this.info.getName(), null);
        }
    }

    private void loadIcon() {
        boolean bl = this.iconFile != null && this.iconFile.isFile();
        if (bl) {
            BufferedImage bufferedImage;
            try {
                bufferedImage = ImageIO.read(this.iconFile);
                Validate.validState(bufferedImage.getWidth() == 64, "Must be 64 pixels wide");
                Validate.validState(bufferedImage.getHeight() == 64, "Must be 64 pixels high");
            } catch (Throwable throwable) {
                LOGGER.error("Invalid icon for world {}", this.info.getSaveName(), throwable);
                this.iconFile = null;
                return;
            }

            if (this.icon == null) {
                this.icon = new DynamicTexture(bufferedImage.getWidth(), bufferedImage.getHeight());
                this.minecraft.getTextureManager().register(this.iconLocation, this.icon);
            }

            bufferedImage.getRGB(0, 0, bufferedImage.getWidth(), bufferedImage.getHeight(), this.icon.getPixels(), 0, bufferedImage.getWidth());
            this.icon.upload();
        } else if (!bl) {
            this.minecraft.getTextureManager().close(this.iconLocation);
            this.icon = null;
        }
    }

    @Override
    public void mouseReleased(int i, int j, int k, int l, int m, int n) {
    }

    @Override
    public void renderOutOfBounds(int i, int j, int k, float f) {
    }
}

