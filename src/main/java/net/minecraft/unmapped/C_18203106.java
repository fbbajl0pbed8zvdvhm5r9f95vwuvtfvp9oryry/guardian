package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
public class C_18203106 extends Screen {
    private final RealmsException f_70995388;
    private final Screen f_65862979;
    private String f_44410845;
    private String f_42513820;

    public C_18203106(RealmsException var1, Screen var2) {
        this.f_70995388 = var1;
        this.f_65862979 = var2;
        this.m_78308076(var1);
    }

    private void m_78308076(RealmsException var1) {
        if (var1.errorCode != -1) {
            this.f_44410845 = "Realms (" + var1.errorCode + "):";
            this.f_42513820 = var1.f_60442179;
        } else {
            this.f_44410845 = "An error occurred (" + var1.responseCode + "):";
            this.f_42513820 = var1.error;
        }
    }

    @Override
    public void init() {
        this.buttons.clear();
        this.buttons.add(new ButtonWidget(10, this.width / 2 - 100, this.height - 52, 200, 20, "Ok"));
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void buttonClicked(ButtonWidget var1) {
        if (var1.id == 10) {
            this.minecraft.openScreen(this.f_65862979);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_44410845, this.width / 2, 80, 16777215);
        this.drawCenteredString(this.textRenderer, this.f_42513820, this.width / 2, 100, 16711680);
        super.render(var1, var2, var3);
    }
}

