package net.minecraft.client.gui.screen.world;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.FatalErrorScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.locale.Language;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.storage.WorldSaveInfo;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import net.minecraft.world.storage.exception.WorldStorageException;

@Environment(EnvType.CLIENT)
public class SelectWorldScreen extends Screen {
    private final DateFormat dateFormat = new SimpleDateFormat();
    protected Screen parent;
    protected String title = "Select world";
    private boolean selected = false;
    private int selectedWorldId;
    private List saves;
    private SelectWorldScreen__WorldListWidget worldList;
    private String worldText;
    private String conversionText;
    private String[] gameModeTexts = new String[3];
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
        Language var1 = Language.getInstance();
        this.title = var1.translate("selectWorld.title");

        try {
            this.getSaves();
        } catch (WorldStorageException var3) {
            var3.printStackTrace();
            this.minecraft.openScreen(new FatalErrorScreen("Unable to load words", var3.getMessage()));
            return;
        }

        this.worldText = var1.translate("selectWorld.world");
        this.conversionText = var1.translate("selectWorld.conversion");
        this.gameModeTexts[WorldSettings__GameMode.SURVIVAL.getId()] = var1.translate("gameMode.survival");
        this.gameModeTexts[WorldSettings__GameMode.CREATIVE.getId()] = var1.translate("gameMode.creative");
        this.gameModeTexts[WorldSettings__GameMode.ADVENTURE.getId()] = var1.translate("gameMode.adventure");
        this.worldList = new SelectWorldScreen__WorldListWidget(this);
        this.worldList.setScrollButtonIds(this.buttons, 4, 5);
        this.addButtons();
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
            Language var3 = Language.getInstance();
            var2 = var3.translate("selectWorld.world") + " " + (var1 + 1);
        }

        return var2;
    }

    public void addButtons() {
        Language var1 = Language.getInstance();
        this.buttons
            .add(this.playSelectedWorldButton = new ButtonWidget(1, this.width / 2 - 154, this.height - 52, 150, 20, var1.translate("selectWorld.select")));
        this.buttons.add(new ButtonWidget(3, this.width / 2 + 4, this.height - 52, 150, 20, var1.translate("selectWorld.create")));
        this.buttons.add(this.renameWorldButton = new ButtonWidget(6, this.width / 2 - 154, this.height - 28, 72, 20, var1.translate("selectWorld.rename")));
        this.buttons.add(this.deleteWorldButton = new ButtonWidget(2, this.width / 2 - 76, this.height - 28, 72, 20, var1.translate("selectWorld.delete")));
        this.buttons.add(this.recreateWorldButton = new ButtonWidget(7, this.width / 2 + 4, this.height - 28, 72, 20, var1.translate("selectWorld.recreate")));
        this.buttons.add(new ButtonWidget(0, this.width / 2 + 82, this.height - 28, 72, 20, var1.translate("gui.cancel")));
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
                    ConfirmScreen var3 = createDeleteWorldConfirmationScreen(this, var2, this.selectedWorldId);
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
                    var5.printStackTrace();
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

    public static ConfirmScreen createDeleteWorldConfirmationScreen(Screen var0, String var1, int var2) {
        Language var3 = Language.getInstance();
        String var4 = var3.translate("selectWorld.deleteQuestion");
        String var5 = "'" + var1 + "' " + var3.translate("selectWorld.deleteWarning");
        String var6 = var3.translate("selectWorld.deleteButton");
        String var7 = var3.translate("gui.cancel");
        return new ConfirmScreen(var0, var4, var5, var6, var7, var2);
    }
}

