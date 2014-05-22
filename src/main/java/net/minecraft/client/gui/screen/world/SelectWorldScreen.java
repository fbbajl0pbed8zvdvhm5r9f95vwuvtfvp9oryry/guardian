package net.minecraft.client.gui.screen.world;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.ConfirmationListener;
import net.minecraft.client.gui.screen.FatalErrorScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.storage.WorldSaveInfo;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import net.minecraft.world.storage.exception.WorldStorageException;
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
    private List saves;
    private SelectWorldScreen__WorldListWidget worldList;
    private String worldText;
    private String conversionText;
    private String[] gameModeTexts = new String[4];
    private boolean isInChildScreen;
    private ButtonWidget deleteWorldButton;
    private ButtonWidget playSelectedWorldButton;
    private ButtonWidget renameWorldButton;
    private ButtonWidget recreateWorldButton;

    public SelectWorldScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        this.title = I18n.translate("selectWorld.title");

        try {
            this.getSaves();
        } catch (WorldStorageException var2) {
            LOGGER.error("Couldn't load level list", var2);
            this.minecraft.openScreen(new FatalErrorScreen("Unable to load worlds", var2.getMessage()));
            return;
        }

        this.worldText = I18n.translate("selectWorld.world");
        this.conversionText = I18n.translate("selectWorld.conversion");
        this.gameModeTexts[WorldSettings__GameMode.SURVIVAL.getId()] = I18n.translate("gameMode.survival");
        this.gameModeTexts[WorldSettings__GameMode.CREATIVE.getId()] = I18n.translate("gameMode.creative");
        this.gameModeTexts[WorldSettings__GameMode.ADVENTURE.getId()] = I18n.translate("gameMode.adventure");
        this.gameModeTexts[WorldSettings__GameMode.SPECTATOR.getId()] = I18n.translate("gameMode.spectator");
        this.worldList = new SelectWorldScreen__WorldListWidget(this, this.minecraft);
        this.worldList.setScrollButtonIds(4, 5);
        this.addButtons();
    }

    @Override
    public void handleMouse() {
        super.handleMouse();
        this.worldList.handleMouse();
    }

    private void getSaves() {
        WorldStorageSource var1 = this.minecraft.getWorldStorageSource();
        this.saves = var1.getAll();
        Collections.sort(this.saves);
        this.selectedWorldId = -1;
    }

    protected String getSaveFileName(int var1) {
        return ((WorldSaveInfo)this.saves.get(var1)).getSaveName();
    }

    protected String getWorldName(int var1) {
        String var2 = ((WorldSaveInfo)this.saves.get(var1)).getName();
        if (var2 == null || MathHelper.isEmpty(var2)) {
            var2 = I18n.translate("selectWorld.world") + " " + (var1 + 1);
        }

        return var2;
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
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 2) {
                String var2 = this.getWorldName(this.selectedWorldId);
                if (var2 != null) {
                    this.isInChildScreen = true;
                    ConfirmScreen var3 = getDeleteWarningPrompt(this, var2, this.selectedWorldId);
                    this.minecraft.openScreen(var3);
                }
            } else if (var1.id == 1) {
                this.selectWorld(this.selectedWorldId);
            } else if (var1.id == 3) {
                this.minecraft.openScreen(new CreateWorldScreen(this));
            } else if (var1.id == 6) {
                this.minecraft.openScreen(new EditWorldScreen(this, this.getSaveFileName(this.selectedWorldId)));
            } else if (var1.id == 0) {
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 7) {
                CreateWorldScreen var5 = new CreateWorldScreen(this);
                WorldStorage var6 = this.minecraft.getWorldStorageSource().get(this.getSaveFileName(this.selectedWorldId), false);
                WorldData var4 = var6.loadData();
                var6.forceSave();
                var5.copyWorld(var4);
                this.minecraft.openScreen(var5);
            } else {
                this.worldList.buttonClicked(var1);
            }
        }
    }

    public void selectWorld(int var1) {
        this.minecraft.openScreen(null);
        if (!this.selected) {
            this.selected = true;
            String var2 = this.getSaveFileName(var1);
            if (var2 == null) {
                var2 = "World" + var1;
            }

            String var3 = this.getWorldName(var1);
            if (var3 == null) {
                var3 = "World" + var1;
            }

            if (this.minecraft.getWorldStorageSource().exists(var2)) {
                this.minecraft.startGame(var2, var3, null);
            }
        }
    }

    @Override
    public void confirmResult(boolean var1, int var2) {
        if (this.isInChildScreen) {
            this.isInChildScreen = false;
            if (var1) {
                WorldStorageSource var3 = this.minecraft.getWorldStorageSource();
                var3.flush();
                var3.delete(this.getSaveFileName(var2));

                try {
                    this.getSaves();
                } catch (WorldStorageException var5) {
                    LOGGER.error("Couldn't load level list", var5);
                }
            }

            this.minecraft.openScreen(this);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.worldList.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.title, this.width / 2, 20, 16777215);
        super.render(var1, var2, var3);
    }

    public static ConfirmScreen getDeleteWarningPrompt(ConfirmationListener var0, String var1, int var2) {
        String var3 = I18n.translate("selectWorld.deleteQuestion");
        String var4 = "'" + var1 + "' " + I18n.translate("selectWorld.deleteWarning");
        String var5 = I18n.translate("selectWorld.deleteButton");
        String var6 = I18n.translate("gui.cancel");
        return new ConfirmScreen(var0, var3, var4, var5, var6, var2);
    }
}

