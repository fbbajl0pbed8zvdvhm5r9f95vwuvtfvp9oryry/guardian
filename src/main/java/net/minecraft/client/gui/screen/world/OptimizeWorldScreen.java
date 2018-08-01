package net.minecraft.client.gui.screen.world;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.ConfirmationListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.unmapped.C_7124129;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.storage.WorldStorageSource;

@Environment(EnvType.CLIENT)
public class OptimizeWorldScreen extends Screen {
    private static final Object2IntMap<DimensionType> f_1057317 = Utils.make(
        new Object2IntOpenCustomHashMap<>(Utils.identityStrategy()), object2IntOpenCustomHashMap -> {
            object2IntOpenCustomHashMap.put(DimensionType.OVERWORLD, -13408734);
            object2IntOpenCustomHashMap.put(DimensionType.NETHER, -10075085);
            object2IntOpenCustomHashMap.put(DimensionType.THE_END, -8943531);
            object2IntOpenCustomHashMap.defaultReturnValue(-2236963);
        }
    );
    private final ConfirmationListener f_9606486;
    private final C_7124129 f_5102854;

    public OptimizeWorldScreen(ConfirmationListener confirmationListener, String string, WorldStorageSource worldStorageSource) {
        this.f_9606486 = confirmationListener;
        this.f_5102854 = new C_7124129(string, worldStorageSource, worldStorageSource.getData(string));
    }

    @Override
    protected void init() {
        super.init();
        this.addButton(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 150, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                OptimizeWorldScreen.this.f_5102854.m_6518870();
                OptimizeWorldScreen.this.f_9606486.confirmResult(false, 0);
            }
        });
    }

    @Override
    public void tick() {
        if (this.f_5102854.m_2641793()) {
            this.f_9606486.confirmResult(true, 0);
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
            int o = 0;

            for (DimensionType dimensionType : DimensionType.getAll()) {
                int p = MathHelper.floor(this.f_5102854.m_6665550(dimensionType) * (l - k));
                fill(k + o, m, k + o + p, n, f_1057317.getInt(dimensionType));
                o += p;
            }

            int q = this.f_5102854.m_1405742() + this.f_5102854.m_8557384();
            this.drawCenteredString(
                this.textRenderer, q + " / " + this.f_5102854.m_2904849(), this.width / 2, m + 2 * this.textRenderer.fontHeight + 2, 10526880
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

