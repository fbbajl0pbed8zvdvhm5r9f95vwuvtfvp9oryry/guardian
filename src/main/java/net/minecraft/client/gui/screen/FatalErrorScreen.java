package net.minecraft.client.gui.screen;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_01559903;

@Environment(EnvType.CLIENT)
public class FatalErrorScreen extends Screen {
    private final String description;

    public FatalErrorScreen(Text text, String string) {
        super(text);
        this.description = string;
    }

    @Override
    protected void init() {
        super.init();
        this.addButton(new C_01559903(this.width / 2 - 100, 140, 200, 20, I18n.translate("gui.cancel"), c_01559903 -> this.minecraft.openScreen(null)));
    }

    @Override
    public void render(int i, int j, float f) {
        this.fillGradient(0, 0, this.width, this.height, -12574688, -11530224);
        this.drawCenteredString(this.textRenderer, this.f_89436361.getFormattedString(), this.width / 2, 90, 16777215);
        this.drawCenteredString(this.textRenderer, this.description, this.width / 2, 110, 16777215);
        super.render(i, j, f);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}

