package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.realms.RealmsException;

@Environment(EnvType.CLIENT)
public class C_5486983 extends Screen {
    private final RealmsException f_1548385;
    private final Screen f_0319553;
    private String f_8528228;
    private String f_0970800;

    public C_5486983(RealmsException var1, Screen var2) {
        this.f_1548385 = var1;
        this.f_0319553 = var2;
        this.m_8485163(var1);
    }

    private void m_8485163(RealmsException var1) {
        if (var1.errorCode != -1) {
            this.f_8528228 = "Realms (" + var1.errorCode + "):";
            this.f_0970800 = var1.f_7918620;
        } else {
            this.f_8528228 = "An error occurred (" + var1.responseCode + "):";
            this.f_0970800 = var1.error;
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
            this.minecraft.openScreen(this.f_0319553);
        }
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, this.f_8528228, this.width / 2, 80, 16777215);
        this.drawCenteredString(this.textRenderer, this.f_0970800, this.width / 2, 100, 16711680);
        super.render(var1, var2, var3);
    }
}

