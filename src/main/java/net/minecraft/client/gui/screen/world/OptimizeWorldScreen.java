package net.minecraft.client.gui.screen.world;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.unmapped.C_63795010;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.storage.WorldStorageSource;

@Environment(EnvType.CLIENT)
public class OptimizeWorldScreen extends Screen {
    private final Screen f_50009866;
    private final C_63795010 f_74425895;

    public OptimizeWorldScreen(Screen screen, String string, WorldStorageSource worldStorageSource) {
        this.f_50009866 = screen;
        this.f_74425895 = new C_63795010(string, worldStorageSource, worldStorageSource.getData(string));
    }

    @Override
    protected void init() {
        super.init();
        this.addButton(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 150, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                OptimizeWorldScreen.this.f_74425895.m_67141268();
                OptimizeWorldScreen.this.minecraft.openScreen(OptimizeWorldScreen.this.f_50009866);
            }
        });
    }

    @Override
    public void tick() {
        if (this.f_74425895.m_39023156()) {
            this.minecraft.openScreen(this.f_50009866);
        }
    }

    @Override
    public void removed() {
        this.f_74425895.m_67141268();
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("optimizeWorld.title", this.f_74425895.m_14874332()), this.width / 2, 20, 16777215);
        int k = this.width / 2 - 150;
        int l = this.width / 2 + 150;
        int m = this.height / 4 + 100;
        int n = m + 10;
        this.drawCenteredString(
            this.textRenderer, this.f_74425895.m_25779707().getFormattedString(), this.width / 2, m - this.textRenderer.fontHeight - 2, 10526880
        );
        if (this.f_74425895.m_94735791() > 0) {
            fill(k - 1, m - 1, l + 1, n + 1, -16777216);
            this.drawString(this.textRenderer, I18n.translate("optimizeWorld.info.converted", this.f_74425895.m_63432642()), k, 40, 10526880);
            this.drawString(
                this.textRenderer,
                I18n.translate("optimizeWorld.info.skipped", this.f_74425895.m_44556679()),
                k,
                40 + this.textRenderer.fontHeight + 3,
                10526880
            );
            this.drawString(
                this.textRenderer,
                I18n.translate("optimizeWorld.info.total", this.f_74425895.m_94735791()),
                k,
                40 + (this.textRenderer.fontHeight + 3) * 2,
                10526880
            );
            int o = MathHelper.floor(this.f_74425895.m_98778909() * (l - k));
            int p = MathHelper.floor(this.f_74425895.m_48745211() * (l - k));
            int q = MathHelper.floor(this.f_74425895.m_41903857() * (l - k));
            fill(k, m, k + q, n, -8943531);
            fill(k + q, m, k + q + p, n, -10075085);
            fill(k + q + p, m, k + q + p + o, n, -13408734);
            int r = this.f_74425895.m_63432642() + this.f_74425895.m_44556679();
            this.drawCenteredString(
                this.textRenderer, r + " / " + this.f_74425895.m_94735791(), this.width / 2, m + 2 * this.textRenderer.fontHeight + 2, 10526880
            );
            this.drawCenteredString(
                this.textRenderer,
                MathHelper.floor(this.f_74425895.m_72882516() * 100.0F) + "%",
                this.width / 2,
                m + ((n - m) / 2 - this.textRenderer.fontHeight / 2),
                10526880
            );
        }

        super.render(i, j, f);
    }
}

