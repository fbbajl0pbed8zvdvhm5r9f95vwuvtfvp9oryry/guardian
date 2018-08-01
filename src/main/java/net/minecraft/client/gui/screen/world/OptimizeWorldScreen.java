package net.minecraft.client.gui.screen.world;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmationListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.unmapped.C_63795010;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.storage.WorldStorageSource;

@Environment(EnvType.CLIENT)
public class OptimizeWorldScreen extends Screen {
    private static final Object2IntMap<DimensionType> f_68401313 = Utils.make(
        new Object2IntOpenCustomHashMap<>(Utils.identityStrategy()), object2IntOpenCustomHashMap -> {
            object2IntOpenCustomHashMap.put(DimensionType.OVERWORLD, -13408734);
            object2IntOpenCustomHashMap.put(DimensionType.NETHER, -10075085);
            object2IntOpenCustomHashMap.put(DimensionType.THE_END, -8943531);
            object2IntOpenCustomHashMap.defaultReturnValue(-2236963);
        }
    );
    private final ConfirmationListener f_50009866;
    private final C_63795010 f_74425895;

    public OptimizeWorldScreen(ConfirmationListener confirmationListener, String string, WorldStorageSource worldStorageSource) {
        this.f_50009866 = confirmationListener;
        this.f_74425895 = new C_63795010(string, worldStorageSource, worldStorageSource.getData(string));
    }

    @Override
    protected void init() {
        super.init();
        this.addButton(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 150, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                OptimizeWorldScreen.this.f_74425895.m_67141268();
                OptimizeWorldScreen.this.f_50009866.confirmResult(false, 0);
            }
        });
    }

    @Override
    public void tick() {
        if (this.f_74425895.m_39023156()) {
            this.f_50009866.confirmResult(true, 0);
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
            int o = 0;

            for (DimensionType dimensionType : DimensionType.getAll()) {
                int p = MathHelper.floor(this.f_74425895.m_34939460(dimensionType) * (l - k));
                fill(k + o, m, k + o + p, n, f_68401313.getInt(dimensionType));
                o += p;
            }

            int q = this.f_74425895.m_63432642() + this.f_74425895.m_44556679();
            this.drawCenteredString(
                this.textRenderer, q + " / " + this.f_74425895.m_94735791(), this.width / 2, m + 2 * this.textRenderer.fontHeight + 2, 10526880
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

