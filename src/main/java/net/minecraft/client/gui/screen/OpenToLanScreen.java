package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_0818095;
import net.minecraft.util.HttpUtil;
import net.minecraft.world.GameMode;

@Environment(EnvType.CLIENT)
public class OpenToLanScreen extends Screen {
    private final Screen parent;
    private C_0818095 allowCommandsButton;
    private C_0818095 gameModeButton;
    private String gameMode = "survival";
    private boolean allowCommands;

    public OpenToLanScreen(Screen screen) {
        super(new TranslatableText("lanServer.title"));
        this.parent = screen;
    }

    @Override
    protected void init() {
        this.addButton(new C_0818095(this.width / 2 - 155, this.height - 28, 150, 20, I18n.translate("lanServer.start"), c_0818095 -> {
            this.minecraft.openScreen(null);
            int i = HttpUtil.getLocalPort();
            Text text;
            if (this.minecraft.getServer().publish(GameMode.byKey(this.gameMode), this.allowCommands, i)) {
                text = new TranslatableText("commands.publish.started", i);
            } else {
                text = new TranslatableText("commands.publish.failed");
            }

            this.minecraft.gui.getChat().addMessage(text);
        }));
        this.addButton(
            new C_0818095(this.width / 2 + 5, this.height - 28, 150, 20, I18n.translate("gui.cancel"), c_0818095 -> this.minecraft.openScreen(this.parent))
        );
        this.gameModeButton = this.addButton(new C_0818095(this.width / 2 - 155, 100, 150, 20, I18n.translate("selectWorld.gameMode"), c_0818095 -> {
            if ("spectator".equals(this.gameMode)) {
                this.gameMode = "creative";
            } else if ("creative".equals(this.gameMode)) {
                this.gameMode = "adventure";
            } else if ("adventure".equals(this.gameMode)) {
                this.gameMode = "survival";
            } else {
                this.gameMode = "spectator";
            }

            this.updateButtonTexts();
        }));
        this.allowCommandsButton = this.addButton(new C_0818095(this.width / 2 + 5, 100, 150, 20, I18n.translate("selectWorld.allowCommands"), c_0818095 -> {
            this.allowCommands = !this.allowCommands;
            this.updateButtonTexts();
        }));
        this.updateButtonTexts();
    }

    private void updateButtonTexts() {
        this.gameModeButton.setMessage(I18n.translate("selectWorld.gameMode") + ": " + I18n.translate("selectWorld.gameMode." + this.gameMode));
        this.allowCommandsButton
            .setMessage(I18n.translate("selectWorld.allowCommands") + ' ' + I18n.translate(this.allowCommands ? "options.on" : "options.off"));
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.font, this.title.getFormattedString(), this.width / 2, 50, 16777215);
        this.drawCenteredString(this.font, I18n.translate("lanServer.otherPlayers"), this.width / 2, 82, 16777215);
        super.render(i, j, f);
    }
}

