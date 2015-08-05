package net.minecraft.client.gui.screen.world;

import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConfirmationListener;
import net.minecraft.client.gui.screen.FatalErrorScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ListWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Formatting;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.WorldSaveInfo;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import net.minecraft.world.storage.exception.WorldStorageException;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SelectWorldScreen extends Screen implements ConfirmationListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final DateFormat dateFormat = new SimpleDateFormat();
    protected Screen parent;
    protected String title = "Select world";
    private boolean selected;
    private int selectedWorldId;
    private List<WorldSaveInfo> saves;
    private SelectWorldScreen.WorldListWidget worldList;
    private String worldText;
    private String conversionText;
    private String[] gameModeTexts = new String[4];
    private boolean delete;
    private boolean isInChildScreen;
    private String tooltip;
    private ButtonWidget deleteWorldButton;
    private ButtonWidget playSelectedWorldButton;
    private ButtonWidget renameWorldButton;
    private ButtonWidget recreateWorldButton;

    public SelectWorldScreen(Screen screen) {
        this.parent = screen;
    }

    @Override
    public void init() {
        this.title = I18n.translate("selectWorld.title");

        try {
            this.getSaves();
        } catch (WorldStorageException worldStorageException) {
            LOGGER.error("Couldn't load level list", worldStorageException);
            this.minecraft.openScreen(new FatalErrorScreen("Unable to load worlds", worldStorageException.getMessage()));
            return;
        }

        this.worldText = I18n.translate("selectWorld.world");
        this.conversionText = I18n.translate("selectWorld.conversion");
        this.gameModeTexts[WorldSettings.GameMode.SURVIVAL.getId()] = I18n.translate("gameMode.survival");
        this.gameModeTexts[WorldSettings.GameMode.CREATIVE.getId()] = I18n.translate("gameMode.creative");
        this.gameModeTexts[WorldSettings.GameMode.ADVENTURE.getId()] = I18n.translate("gameMode.adventure");
        this.gameModeTexts[WorldSettings.GameMode.SPECTATOR.getId()] = I18n.translate("gameMode.spectator");
        this.worldList = new SelectWorldScreen.WorldListWidget(this.minecraft);
        this.worldList.setScrollButtonIds(4, 5);
        this.addButtons();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.worldList.handleMouse();
    }

    private void getSaves() throws WorldStorageException {
        WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
        this.saves = worldStorageSource.getAll();
        Collections.sort(this.saves);
        this.selectedWorldId = -1;
    }

    protected String getSaveFileName(int i) {
        return this.saves.get(i).getSaveName();
    }

    protected String getWorldName(int i) {
        String string = this.saves.get(i).getName();
        if (StringUtils.isEmpty(string)) {
            string = I18n.translate("selectWorld.world") + " " + (i + 1);
        }

        return string;
    }

    public void addButtons() {
        this.buttons
            .add(this.playSelectedWorldButton = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 150, 20, I18n.translate("selectWorld.select")));
        this.buttons.add(new ButtonWidget(3, this.width / 2 + 4, this.height - 52, 150, 20, I18n.translate("selectWorld.create")));
        this.buttons.add(this.renameWorldButton = new ButtonWidget(6, this.width / 2 - 154, this.height - 28, 72, 20, I18n.translate("selectWorld.rename")));
        this.buttons.add(this.deleteWorldButton = new ButtonWidget(2, this.width / 2 - 76, this.height - 28, 72, 20, I18n.translate("selectWorld.delete")));
        this.buttons.add(this.recreateWorldButton = new ButtonWidget(7, this.width / 2 + 4, this.height - 28, 72, 20, I18n.translate("selectWorld.recreate")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 82, this.height - 28, 72, 20, I18n.translate("gui.cancel")));
        this.playSelectedWorldButton.active = false;
        this.deleteWorldButton.active = false;
        this.renameWorldButton.active = false;
        this.recreateWorldButton.active = false;
    }

    @Override
    protected void buttonClicked(ButtonWidget buttonWidget) {
        if (buttonWidget.active) {
            if (buttonWidget.id == 2) {
                this.delete = true;
                this.isInChildScreen = false;
                ConfirmScreen confirmScreen = getDeleteWarningPrompt(this, this.getWorldName(this.selectedWorldId), this.selectedWorldId);
                this.minecraft.openScreen(confirmScreen);
            } else if (buttonWidget.id == 1) {
                this.selectWorld(this.selectedWorldId);
            } else if (buttonWidget.id == 3) {
                this.minecraft.openScreen(new CreateWorldScreen(this));
            } else if (buttonWidget.id == 6) {
                this.minecraft.openScreen(new EditWorldScreen(this, this.getSaveFileName(this.selectedWorldId)));
            } else if (buttonWidget.id == 0) {
                this.minecraft.openScreen(this.parent);
            } else if (buttonWidget.id == 7) {
                CreateWorldScreen createWorldScreen = new CreateWorldScreen(this);
                WorldStorage worldStorage = this.minecraft.getWorldStorageSource().get(this.getSaveFileName(this.selectedWorldId), false);
                WorldData worldData = worldStorage.loadData();
                worldStorage.forceSave();
                createWorldScreen.copyWorld(worldData);
                this.minecraft.openScreen(createWorldScreen);
            } else {
                this.worldList.buttonClicked(buttonWidget);
            }
        }
    }

    private void selectWorld(int i) {
        WorldSaveInfo worldSaveInfo = this.saves.get(this.selectedWorldId);
        if (worldSaveInfo.isOutdated()) {
            this.isInChildScreen = true;
            this.delete = false;
            ConfirmScreen confirmScreen = getUpgradeWarningPrompt(this, worldSaveInfo.getVersionName(), this.selectedWorldId);
            this.minecraft.openScreen(confirmScreen);
        } else {
            this.joinWorld(i);
        }
    }

    public void joinWorld(int i) {
        this.minecraft.openScreen(null);
        if (!this.selected) {
            this.selected = true;
            String string = this.getSaveFileName(i);
            if (string == null) {
                string = "World" + i;
            }

            String string2 = this.getWorldName(i);
            if (string2 == null) {
                string2 = "World" + i;
            }

            if (this.minecraft.getWorldStorageSource().exists(string)) {
                this.minecraft.startGame(string, string2, null);
            }
        }
    }

    @Override
    public void confirmResult(boolean bl, int i) {
        if (this.isInChildScreen) {
            this.isInChildScreen = false;
            this.delete = false;
            this.minecraft.openScreen(this);
            if (bl) {
                this.joinWorld(i);
            }
        } else if (this.delete) {
            this.delete = false;
            this.isInChildScreen = false;
            if (bl) {
                WorldStorageSource worldStorageSource = this.minecraft.getWorldStorageSource();
                worldStorageSource.flush();
                worldStorageSource.delete(this.getSaveFileName(i));

                try {
                    this.getSaves();
                } catch (WorldStorageException worldStorageException) {
                    LOGGER.error("Couldn't load level list", worldStorageException);
                }
            }

            this.minecraft.openScreen(this);
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.tooltip = null;
        this.worldList.render(i, j, f);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        super.render(i, j, f);
        if (this.tooltip != null) {
            this.renderTooltip(Lists.newArrayList(Splitter.on("\n").split(this.tooltip)), i, j);
        }
    }

    public void setTooltip(String string) {
        this.tooltip = string;
    }

    public static ConfirmScreen getDeleteWarningPrompt(ConfirmationListener confirmationListener, String string, int i) {
        String string2 = I18n.translate("selectWorld.deleteQuestion");
        String string3 = "'" + string + "' " + I18n.translate("selectWorld.deleteWarning");
        String string4 = I18n.translate("selectWorld.deleteButton");
        String string5 = I18n.translate("gui.cancel");
        return new ConfirmScreen(confirmationListener, string2, string3, string4, string5, i);
    }

    private static ConfirmScreen getUpgradeWarningPrompt(ConfirmationListener confirmationListener, String string, int i) {
        String string2 = I18n.translate("selectWorld.versionQuestion");
        String string3 = I18n.translate("selectWorld.versionWarning", string);
        String string4 = I18n.translate("selectWorld.versionJoinButton");
        String string5 = I18n.translate("gui.cancel");
        return new ConfirmScreen(confirmationListener, string2, string3, string4, string5, i);
    }

    @Environment(EnvType.CLIENT)
    class WorldListWidget extends ListWidget {
        public WorldListWidget(Minecraft minecraft) {
            super(minecraft, SelectWorldScreen.this.width, SelectWorldScreen.this.height, 32, SelectWorldScreen.this.height - 64, 36);
        }

        @Override
        protected int size() {
            return SelectWorldScreen.this.saves.size();
        }

        @Override
        protected void entryClicked(int i, boolean bl, int j, int k) {
            SelectWorldScreen.this.selectedWorldId = i;
            boolean bl2 = SelectWorldScreen.this.selectedWorldId >= 0 && SelectWorldScreen.this.selectedWorldId < this.size();
            SelectWorldScreen.this.playSelectedWorldButton.active = bl2;
            SelectWorldScreen.this.deleteWorldButton.active = bl2;
            SelectWorldScreen.this.renameWorldButton.active = bl2;
            SelectWorldScreen.this.recreateWorldButton.active = bl2;
            if (bl && bl2) {
                SelectWorldScreen.this.selectWorld(i);
            }
        }

        @Override
        protected boolean isEntrySelected(int i) {
            return i == SelectWorldScreen.this.selectedWorldId;
        }

        @Override
        protected int getHeight() {
            return SelectWorldScreen.this.saves.size() * 36;
        }

        @Override
        protected void renderBackground() {
            SelectWorldScreen.this.renderBackground();
        }

        @Override
        protected void renderEntry(int i, int j, int k, int l, int m, int n) {
            WorldSaveInfo worldSaveInfo = SelectWorldScreen.this.saves.get(i);
            String string = worldSaveInfo.getName();
            if (StringUtils.isEmpty(string)) {
                string = SelectWorldScreen.this.worldText + " " + (i + 1);
            }

            String string2 = worldSaveInfo.getSaveName();
            string2 = string2 + " (" + SelectWorldScreen.this.dateFormat.format(new Date(worldSaveInfo.getLastPlayed()));
            string2 = string2 + ")";
            String string3 = "";
            if (worldSaveInfo.isSameVersion()) {
                string3 = SelectWorldScreen.this.conversionText + " " + string3;
            } else {
                string3 = SelectWorldScreen.this.gameModeTexts[worldSaveInfo.getGameMode().getId()];
                if (worldSaveInfo.isHardcore()) {
                    string3 = Formatting.DARK_RED + I18n.translate("gameMode.hardcore") + Formatting.RESET;
                }

                if (worldSaveInfo.areCheatsEnabled()) {
                    string3 = string3 + ", " + I18n.translate("selectWorld.cheats");
                }

                String string4 = worldSaveInfo.getVersionName();
                if (worldSaveInfo.markInWorldList()) {
                    if (worldSaveInfo.isOutdated()) {
                        string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + Formatting.RED + string4 + Formatting.RESET;
                    } else {
                        string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + Formatting.ITALIC + string4 + Formatting.RESET;
                    }
                } else {
                    string3 = string3 + ", " + I18n.translate("selectWorld.version") + " " + string4;
                }
            }

            SelectWorldScreen.this.drawString(SelectWorldScreen.this.textRenderer, string, j + 2, k + 1, 16777215);
            SelectWorldScreen.this.drawString(SelectWorldScreen.this.textRenderer, string2, j + 2, k + 12, 8421504);
            SelectWorldScreen.this.drawString(SelectWorldScreen.this.textRenderer, string3, j + 2, k + 12 + 10, 8421504);
            boolean bl = !worldSaveInfo.m_76527520();
            boolean bl2 = worldSaveInfo.m_18550249() - 100 > 0;
            if (bl || bl2) {
                int o = this.getRowWidth();
                int p = m - j;
                int q = n - k;
                Formatting formatting = Formatting.WHITE;
                if (n < this.height - 64 && p >= o - 12 && p <= o - 2 && q >= 0 && q <= 12) {
                    String string5;
                    if (bl2) {
                        formatting = Formatting.RED;
                        string5 = formatting.toString() + I18n.translate("selectWorld.tooltip.fromNewerVersion1") + "\n";
                        string5 = string5 + formatting.toString() + I18n.translate("selectWorld.tooltip.fromNewerVersion2");
                    } else {
                        formatting = Formatting.GOLD;
                        string5 = formatting.toString() + I18n.translate("selectWorld.tooltip.snapshot1") + "\n";
                        string5 = string5 + formatting.toString() + I18n.translate("selectWorld.tooltip.snapshot2");
                    }

                    SelectWorldScreen.this.setTooltip(string5 + Formatting.RESET.toString());
                }

                SelectWorldScreen.this.drawString(
                    SelectWorldScreen.this.textRenderer, formatting.toString() + Formatting.BOLD.toString() + "!", j + o - 8, k + 2, -1
                );
            }
        }
    }
}

