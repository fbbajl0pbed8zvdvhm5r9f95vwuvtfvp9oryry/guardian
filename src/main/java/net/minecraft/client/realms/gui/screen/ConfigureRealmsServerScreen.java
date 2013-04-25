package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.realms.dto.RealmsServer;
import net.minecraft.locale.Language;
import org.lwjgl.input.Keyboard;

@Environment(EnvType.CLIENT)
public class ConfigureRealmsServerScreen extends Screen {
    private Screen parent;
    private RealmsServer server;
    private TextFieldWidget nameField;
    private final int resetButtonId = 1;
    private final int cancelButtonId = 2;
    private ButtonWidget resetButton;

    public ConfigureRealmsServerScreen(Screen var1, RealmsServer var2) {
        this.parent = var1;
        this.server = var2;
    }

    @Override
    public void tick() {
        this.nameField.tick();
    }

    @Override
    public void init() {
        Language var1 = Language.getInstance();
        Keyboard.enableRepeatEvents(true);
        this.buttons.clear();
        this.buttons
            .add(this.resetButton = new ButtonWidget(1, this.width / 2 - 100, this.height / 4 + 96 + 12, var1.translate("mco.configure.world.buttons.reset")));
        this.buttons.add(new ButtonWidget(2, this.width / 2 - 100, this.height / 4 + 120 + 12, var1.translate("gui.cancel")));
        this.nameField = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 109, 200, 20);
        this.nameField.setFocused(true);
        this.nameField.setMaxLength(32);
        this.nameField.setText("");
    }

    @Override
    public void removed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    protected void keyPressed(char var1, int var2) {
        this.nameField.keyPressed(var1, var2);
        if (var1 == '\r') {
            this.buttonClicked(this.resetButton);
        }
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.active) {
            if (var1.id == 2) {
                this.minecraft.openScreen(this.parent);
            } else if (var1.id == 1) {
                ConfigureRealmsServerScreen__ResetWorldTask var2 = new ConfigureRealmsServerScreen__ResetWorldTask(
                    this, this.server.id, this.nameField.getText()
                );
                RealmsLoadingScreen var3 = new RealmsLoadingScreen(this.minecraft, this.parent, var2);
                var3.start();
                this.minecraft.openScreen(var3);
            }
        }
    }

    @Override
    protected void mouseClicked(int var1, int var2, int var3) {
        super.mouseClicked(var1, var2, var3);
        this.nameField.mouseClicked(var1, var2, var3);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        Language var4 = Language.getInstance();
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, var4.translate("mco.reset.world.title"), this.width / 2, 17, 16777215);
        this.drawCenteredString(this.textRenderer, var4.translate("mco.reset.world.warning"), this.width / 2, 66, 16711680);
        this.drawString(this.textRenderer, var4.translate("mco.reset.world.seed"), this.width / 2 - 100, 96, 10526880);
        this.nameField.render();
        super.render(var1, var2, var3);
    }
}

