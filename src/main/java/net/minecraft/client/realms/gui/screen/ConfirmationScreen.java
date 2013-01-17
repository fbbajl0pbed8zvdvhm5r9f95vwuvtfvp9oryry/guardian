package net.minecraft.client.realms.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.OptionButtonWidget;

@Environment(EnvType.CLIENT)
public class ConfirmationScreen extends ConfirmScreen {
    private String description;

    public ConfirmationScreen(Screen var1, String var2, String var3, String var4, int var5) {
        super(var1, var2, var3, var5);
        this.description = var4;
    }

    @Override
    public void init() {
        this.buttons.add(new OptionButtonWidget(0, this.width / 2 - 155, this.height / 6 + 112, this.confirmText));
        this.buttons.add(new OptionButtonWidget(1, this.width / 2 - 155 + 160, this.height / 6 + 112, this.abortText));
    }

    @Override
    public void render(int var1, int var2, float var3) {
        super.render(var1, var2, var3);
        this.drawCenteredString(this.textRenderer, this.description, this.width / 2, 110, 16777215);
    }
}

