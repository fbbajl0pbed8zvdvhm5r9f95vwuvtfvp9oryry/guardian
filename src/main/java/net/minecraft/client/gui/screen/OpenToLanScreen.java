package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.BaseText;
import net.minecraft.text.LiteralText;
import net.minecraft.text.TranslatableText;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class OpenToLanScreen extends Screen {
    private final Screen parent;
    private ButtonWidget allowCommandsButton;
    private ButtonWidget gameModeButton;
    private String gameMode = "survival";
    private boolean allowCommands;

    public OpenToLanScreen(Screen var1) {
        this.parent = var1;
    }

    @Override
    public void method_21947() {
        this.field_22537.clear();
        this.field_22537.add(new ButtonWidget(101, this.field_22535 / 2 - 155, this.field_22536 - 28, 150, 20, I18n.translate("lanServer.start")));
        this.field_22537.add(new ButtonWidget(102, this.field_22535 / 2 + 5, this.field_22536 - 28, 150, 20, I18n.translate("gui.cancel")));
        this.field_22537.add(this.gameModeButton = new ButtonWidget(104, this.field_22535 / 2 - 155, 100, 150, 20, I18n.translate("selectWorld.gameMode")));
        this.field_22537
            .add(this.allowCommandsButton = new ButtonWidget(103, this.field_22535 / 2 + 5, 100, 150, 20, I18n.translate("selectWorld.allowCommands")));
        this.updateButtonTexts();
    }

    private void updateButtonTexts() {
        this.gameModeButton.field_22510 = I18n.translate("selectWorld.gameMode") + " " + I18n.translate("selectWorld.gameMode." + this.gameMode);
        this.allowCommandsButton.field_22510 = I18n.translate("selectWorld.allowCommands") + " ";
        if (this.allowCommands) {
            this.allowCommandsButton.field_22510 = this.allowCommandsButton.field_22510 + I18n.translate("options.on");
        } else {
            this.allowCommandsButton.field_22510 = this.allowCommandsButton.field_22510 + I18n.translate("options.off");
        }
    }

    @Override
    protected void method_21930(ButtonWidget var1) {
        if (var1.id == 102) {
            this.field_22534.setScreen(this.parent);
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
            this.field_22534.setScreen(null);
            String var2 = this.field_22534.getServer().openToLAN(GameMode.setGameModeWithString(this.gameMode), this.allowCommands);
            BaseText var3;
            if (var2 != null) {
                var3 = new TranslatableText("commands.publish.started", var2);
            } else {
                var3 = new LiteralText("commands.publish.failed");
            }

            this.field_22534.inGameHud.getChatHud().addMessage(var3);
        }
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.method_21946();
        this.method_21881(this.field_22540, I18n.translate("lanServer.title"), this.field_22535 / 2, 50, 16777215);
        this.method_21881(this.field_22540, I18n.translate("lanServer.otherPlayers"), this.field_22535 / 2, 82, 16777215);
        super.method_21925(var1, var2, var3);
    }
}

