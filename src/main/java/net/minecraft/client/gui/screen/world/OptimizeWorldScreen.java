package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.unmapped.C_7124129;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.storage.WorldStorageSource;

@Environment(EnvType.CLIENT)
public class OptimizeWorldScreen extends Screen {
    private final Screen f_9606486;
    private final C_7124129 f_5102854;

    public OptimizeWorldScreen(Screen screen, String string, WorldStorageSource worldStorageSource) {
        this.f_9606486 = screen;
        this.f_5102854 = new C_7124129(string, worldStorageSource, worldStorageSource.getData(string));
    }

    @Override
    protected void init() {
        super.init();
        this.addButton(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 150, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                OptimizeWorldScreen.this.f_5102854.m_6518870();
                OptimizeWorldScreen.this.minecraft.openScreen(OptimizeWorldScreen.this.f_9606486);
            }
        });
    }

    @Override
    public void tick() {
        if (this.f_5102854.m_2641793()) {
            this.minecraft.openScreen(this.f_9606486);
        }
    }

    @Override
    public void removed() {
        this.f_5102854.m_6518870();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("optimizeWorld.title", this.f_5102854.m_2632896()), this.width / 2, 20, 16777215);
        int k = this.width / 2 - 150;
        int l = this.width / 2 + 150;
        int m = this.height / 4 + 100;
        int n = m + 10;
        this.drawCenteredString(
            this.textRenderer, this.f_5102854.m_5775778().getFormattedString(), this.width / 2, m - this.textRenderer.fontHeight - 2, 10526880
        );
        if (this.f_5102854.m_2904849() > 0) {
            fill(k - 1, m - 1, l + 1, n + 1, -16777216);
            this.drawString(this.textRenderer, I18n.translate("optimizeWorld.info.converted", this.f_5102854.m_1405742()), k, 40, 10526880);
            this.drawString(
                this.textRenderer, I18n.translate("optimizeWorld.info.skipped", this.f_5102854.m_8557384()), k, 40 + this.textRenderer.fontHeight + 3, 10526880
            );
            this.drawString(
                this.textRenderer,
                I18n.translate("optimizeWorld.info.total", this.f_5102854.m_2904849()),
                k,
                40 + (this.textRenderer.fontHeight + 3) * 2,
                10526880
            );
            int o = MathHelper.floor(this.f_5102854.m_9241630() * (l - k));
            int p = MathHelper.floor(this.f_5102854.m_1265852() * (l - k));
            int q = MathHelper.floor(this.f_5102854.m_4894882() * (l - k));
            fill(k, m, k + q, n, -8943531);
            fill(k + q, m, k + q + p, n, -10075085);
            fill(k + q + p, m, k + q + p + o, n, -13408734);
            int r = this.f_5102854.m_1405742() + this.f_5102854.m_8557384();
            this.drawCenteredString(
                this.textRenderer, r + " / " + this.f_5102854.m_2904849(), this.width / 2, m + 2 * this.textRenderer.fontHeight + 2, 10526880
            );
            this.drawCenteredString(
                this.textRenderer,
                MathHelper.floor(this.f_5102854.m_3941893() * 100.0F) + "%",
                this.width / 2,
                m + ((n - m) / 2 - this.textRenderer.fontHeight / 2),
                10526880
            );
        }

        super.render(i, j, f);
    }
}

