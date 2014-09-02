package net.minecraft.client.gui.screen.world;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientException;
import net.minecraft.client.class_392;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.FatalErrorScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.IdentifiableBooleanConsumer;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.world.GameMode;
import net.minecraft.world.SaveHandler;
import net.minecraft.world.level.LevelProperties;
import net.minecraft.world.level.storage.LevelStorageAccess;
import net.minecraft.world.level.storage.LevelSummary;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class SelectWorldScreen extends Screen implements IdentifiableBooleanConsumer {
    private static final Logger LOGGER = LogManager.getLogger();
    private final DateFormat dateFormat = new SimpleDateFormat();
    protected Screen parent;
    protected String title = "Select world";
    private boolean joinedWorld;
    private int selectedWorld;
    private List worlds;
    private class_392 field_1267;
    private String defaultWorldName;
    private String mustConvertText;
    private String[] gameModeTexts = new String[4];
    private boolean confimingDelete;
    private ButtonWidget deleteButton;
    private ButtonWidget selectButton;
    private ButtonWidget renameButton;
    private ButtonWidget recreateButton;

    public SelectWorldScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        this.title = I18n.translate("selectWorld.title");

        try {
            this.loadWorlds();
        } catch (ClientException var2) {
            LOGGER.error("Couldn't load level list", var2);
            this.client.setScreen(new FatalErrorScreen("Unable to load worlds", var2.getMessage()));
            return;
        }

        this.defaultWorldName = I18n.translate("selectWorld.world");
        this.mustConvertText = I18n.translate("selectWorld.conversion");
        this.gameModeTexts[GameMode.SURVIVAL.getGameModeId()] = I18n.translate("gameMode.survival");
        this.gameModeTexts[GameMode.CREATIVE.getGameModeId()] = I18n.translate("gameMode.creative");
        this.gameModeTexts[GameMode.ADVENTURE.getGameModeId()] = I18n.translate("gameMode.adventure");
        this.gameModeTexts[GameMode.SPECTATOR.getGameModeId()] = I18n.translate("gameMode.spectator");
        this.field_1267 = new class_392(this, this.client);
        this.field_1267.setButtonIds(4, 5);
        this.initButtons();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.field_1267.handleMouse();
    }

    private void loadWorlds() {
        LevelStorageAccess var1 = this.client.getCurrentSave();
        this.worlds = var1.getLevelList();
        Collections.sort(this.worlds);
        this.selectedWorld = -1;
    }

    protected String getWorldFileName(int var1) {
        return ((LevelSummary)this.worlds.get(var1)).getFileName();
    }

    protected String getWorldName(int var1) {
        String var2 = ((LevelSummary)this.worlds.get(var1)).getDisplayName();
        if (StringUtils.isEmpty(var2)) {
            var2 = I18n.translate("selectWorld.world") + " " + (var1 + 1);
        }

        return var2;
    }

    public void initButtons() {
        this.buttons.add(this.selectButton = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 150, 20, I18n.translate("selectWorld.select")));
        this.buttons.add(new ButtonWidget(3, this.width / 2 + 4, this.height - 52, 150, 20, I18n.translate("selectWorld.create")));
        this.buttons.add(this.renameButton = new ButtonWidget(6, this.width / 2 - 154, this.height - 28, 72, 20, I18n.translate("selectWorld.rename")));
        this.buttons.add(this.deleteButton = new ButtonWidget(2, this.width / 2 - 76, this.height - 28, 72, 20, I18n.translate("selectWorld.delete")));
        this.buttons.add(this.recreateButton = new ButtonWidget(7, this.width / 2 + 4, this.height - 28, 72, 20, I18n.translate("selectWorld.recreate")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 82, this.height - 28, 72, 20, I18n.translate("gui.cancel")));
        this.selectButton.active = false;
        this.deleteButton.active = false;
        this.renameButton.active = false;
        this.recreateButton.active = false;
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 2) {
                String var2 = this.getWorldName(this.selectedWorld);
                if (var2 != null) {
                    this.confimingDelete = true;
                    ConfirmScreen var3 = createDeleteWarningScreen(this, var2, this.selectedWorld);
                    this.client.setScreen(var3);
                }
            } else if (var1.id == 1) {
                this.joinWorld(this.selectedWorld);
            } else if (var1.id == 3) {
                this.client.setScreen(new CreateWorldScreen(this));
            } else if (var1.id == 6) {
                this.client.setScreen(new EditWorldScreen(this, this.getWorldFileName(this.selectedWorld)));
            } else if (var1.id == 0) {
                this.client.setScreen(this.parent);
            } else if (var1.id == 7) {
                CreateWorldScreen var5 = new CreateWorldScreen(this);
                SaveHandler var6 = this.client.getCurrentSave().createSaveHandler(this.getWorldFileName(this.selectedWorld), false);
                LevelProperties var4 = var6.getLevelProperties();
                var6.clear();
                var5.copyWorld(var4);
                this.client.setScreen(var5);
            } else {
                this.field_1267.buttonClicked(var1);
            }
        }
    }

    public void joinWorld(int var1) {
        this.client.setScreen(null);
        if (!this.joinedWorld) {
            this.joinedWorld = true;
            String var2 = this.getWorldFileName(var1);
            if (var2 == null) {
                var2 = "World" + var1;
            }

            String var3 = this.getWorldName(var1);
            if (var3 == null) {
                var3 = "World" + var1;
            }

            if (this.client.getCurrentSave().levelExists(var2)) {
                this.client.startIntegratedServer(var2, var3, null);
            }
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (this.confimingDelete) {
            this.confimingDelete = false;
            if (var1) {
                LevelStorageAccess var3 = this.client.getCurrentSave();
                var3.clearAll();
                var3.deleteLevel(this.getWorldFileName(var2));

                try {
                    this.loadWorlds();
                } catch (ClientException var5) {
                    LOGGER.error("Couldn't load level list", var5);
                }
            }

            this.client.setScreen(this);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.field_1267.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }

    public static ConfirmScreen createDeleteWarningScreen(IdentifiableBooleanConsumer var0, String var1, int var2) {
        String var3 = I18n.translate("selectWorld.deleteQuestion");
        String var4 = "'" + var1 + "' " + I18n.translate("selectWorld.deleteWarning");
        String var5 = I18n.translate("selectWorld.deleteButton");
        String var6 = I18n.translate("gui.cancel");
        return new ConfirmScreen(var0, var3, var4, var5, var6, var2);
    }
}

