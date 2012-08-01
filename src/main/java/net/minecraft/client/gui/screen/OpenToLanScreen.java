package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.Language;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class OpenToLanScreen extends Screen {
    private final Screen parent;
    private ButtonWidget allowCommandsButton;
    private ButtonWidget gameModeButton;
    private String gameMode = "survival";
    private boolean allowCommands = false;

    public OpenToLanScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void init() {
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(101, this.width / 2 - 155, this.height - 28, 150, 20, CommonI18n.translate("lanServer.start")));
        this.buttons.add(new ButtonWidget(102, this.width / 2 + 5, this.height - 28, 150, 20, CommonI18n.translate("gui.cancel")));
        this.buttons.add(this.gameModeButton = new ButtonWidget(104, this.width / 2 - 155, 100, 150, 20, CommonI18n.translate("selectWorld.gameMode")));
        this.buttons.add(this.allowCommandsButton = new ButtonWidget(103, this.width / 2 + 5, 100, 150, 20, CommonI18n.translate("selectWorld.allowCommands")));
        this.updateButtonTexts();
    }

    private void updateButtonTexts() {
        Language var1 = Language.getInstance();
        this.gameModeButton.message = var1.translate("selectWorld.gameMode") + " " + var1.translate("selectWorld.gameMode." + this.gameMode);
        this.allowCommandsButton.message = var1.translate("selectWorld.allowCommands") + " ";
        if (this.allowCommands) {
            this.allowCommandsButton.message = this.allowCommandsButton.message + var1.translate("options.on");
        } else {
            this.allowCommandsButton.message = this.allowCommandsButton.message + var1.translate("options.off");
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 102) {
            this.mc.openScreen(this.parent);
        } else if (var1.id == 104) {
            if (this.gameMode.equals("survival")) {
                this.gameMode = "creative";
            } else if (this.gameMode.equals("creative")) {
                this.gameMode = "adventure";
            } else {
                this.gameMode = "survival";
            }

            this.updateButtonTexts();
        } else if (var1.id == 103) {
            this.allowCommands = !this.allowCommands;
            this.updateButtonTexts();
        } else if (var1.id == 101) {
            this.mc.openScreen(null);
            String var2 = this.mc.getServer().openToLAN(GameMode.setGameModeWithString(this.gameMode), this.allowCommands);
            String var3 = "";
            if (var2 != null) {
                var3 = this.mc.playerEntity.translate("commands.publish.started", var2);
            } else {
                var3 = this.mc.playerEntity.translate("commands.publish.failed");
            }

            this.mc.inGameHud.getChatHud().addMessage(var3);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, CommonI18n.translate("lanServer.title"), this.width / 2, 50, 16777215);
        this.drawCenteredString(this.textRenderer, CommonI18n.translate("lanServer.otherPlayers"), this.width / 2, 82, 16777215);
        super.render(var1, var2, var3);
    }
}

