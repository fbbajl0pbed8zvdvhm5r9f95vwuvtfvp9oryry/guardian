package net.minecraft.client.gui.screen.world;

import java.io.File;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.unmapped.C_4786921;
import net.minecraft.util.Utils;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldData;
import net.minecraft.world.chunk.storage.AnvilChunkStorage;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.storage.SavedDataStorage;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.WorldStorageSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class OptimizeWorldScreen extends Screen {
    private static final Logger f_1689957 = LogManager.getLogger();
    private final Screen f_9606486;
    private final WorldData f_0535339;
    private final WorldStorage f_8062791;
    private final SavedDataStorage f_1166754;
    private C_4786921 f_1689173;
    private AnvilChunkStorage f_2045889;
    private AnvilChunkStorage f_3633458;
    private AnvilChunkStorage f_3026800;
    private float f_7539011;
    private float f_4697257;
    private float f_0436136;
    private int f_9201459;
    private int f_3472145;
    private int f_9914270;
    private float f_0047865;
    private long f_9654596;

    public OptimizeWorldScreen(Screen screen, String string, WorldStorageSource worldStorageSource) {
        this.f_9606486 = screen;
        this.f_0535339 = worldStorageSource.getData(string);
        this.f_8062791 = worldStorageSource.get(string, null);
        this.f_1166754 = new SavedDataStorage(this.f_8062791);
    }

    @Override
    protected void init() {
        super.init();
        this.addButton(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 150, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                if (OptimizeWorldScreen.this.f_2045889 != null) {
                    OptimizeWorldScreen.this.f_2045889.flush();
                }

                if (OptimizeWorldScreen.this.f_3633458 != null) {
                    OptimizeWorldScreen.this.f_3633458.flush();
                }

                if (OptimizeWorldScreen.this.f_3026800 != null) {
                    OptimizeWorldScreen.this.f_3026800.flush();
                }

                OptimizeWorldScreen.this.f_1166754.save();
                OptimizeWorldScreen.this.f_8062791.forceSave();
                OptimizeWorldScreen.this.minecraft.openScreen(OptimizeWorldScreen.this.f_9606486);
            }
        });
    }

    @Override
    public void tick() {
        if (this.f_1689173 == null) {
            File file = this.f_8062791.getDirectory();
            this.f_1689173 = new C_4786921(file);
            this.f_1689173.m_3260371();
            this.f_2045889 = new AnvilChunkStorage(file, this.f_8062791.getDataFixer());
            this.f_3633458 = new AnvilChunkStorage(new File(file, "DIM-1"), this.f_8062791.getDataFixer());
            this.f_3026800 = new AnvilChunkStorage(new File(file, "DIM1"), this.f_8062791.getDataFixer());
            this.f_9654596 = Utils.getTimeMillis();
        } else {
            boolean bl = true;
            List<ChunkPos> list = this.f_1689173.m_5105553();
            List<ChunkPos> list2 = this.f_1689173.m_0019748();
            List<ChunkPos> list3 = this.f_1689173.m_4203847();
            int i = 20;
            long l = Utils.getTimeMillis();

            while (i-- > 0 && Utils.getTimeMillis() - l < 20L) {
                if (this.f_9201459 < list.size()) {
                    bl = false;
                    this.f_2045889.upgradeChunk(list.get(this.f_9201459++), DimensionType.OVERWORLD, this.f_1166754);
                }

                if (this.f_3472145 < list2.size()) {
                    bl = false;
                    this.f_3633458.upgradeChunk(list2.get(this.f_3472145++), DimensionType.NETHER, this.f_1166754);
                }

                if (this.f_9914270 < list3.size()) {
                    bl = false;
                    this.f_3026800.upgradeChunk(list3.get(this.f_9914270++), DimensionType.THE_END, this.f_1166754);
                }
            }

            float f = list.size() + list2.size() + list3.size();
            if (f > 0.0F) {
                this.f_7539011 = this.f_9201459 / f;
                this.f_4697257 = this.f_3472145 / f;
                this.f_0436136 = this.f_9914270 / f;
            } else {
                this.f_7539011 = 0.33333334F;
                this.f_4697257 = 0.33333334F;
                this.f_0436136 = 0.33333334F;
            }

            this.f_0047865 = this.f_7539011 + this.f_4697257 + this.f_0436136;
            if (bl) {
                this.f_9654596 = Utils.getTimeMillis() - this.f_9654596;
                f_1689957.info("World optimizaton finished after {} ms", this.f_9654596);
                this.f_2045889.flush();
                this.f_3633458.flush();
                this.f_3026800.flush();
                this.f_1166754.save();
                this.f_8062791.forceSave();
                this.minecraft.openScreen(this.f_9606486);
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("optimizeWorld.title", this.f_0535339.getName()), this.width / 2, 20, 16777215);
        int k = this.width / 2 - 150;
        int l = this.width / 2 + 150;
        int m = this.height / 4 + 100;
        int n = m + 10;
        fill(k - 1, m - 1, l + 1, n + 1, -16777216);
        int o = MathHelper.floor(this.f_7539011 * (l - k));
        int p = MathHelper.floor(this.f_4697257 * (l - k));
        int q = MathHelper.floor(this.f_0436136 * (l - k));
        fill(k, m, k + q, n, -8943531);
        fill(k + q, m, k + q + p, n, -10075085);
        fill(k + q + p, m, k + q + p + o, n, -13408734);
        this.drawCenteredString(
            this.textRenderer, I18n.translate("optimizeWorld.stage.upgrading"), this.width / 2, m - this.textRenderer.fontHeight - 2, 10526880
        );
        if (this.f_1689173 != null) {
            int r = this.f_9201459 + this.f_3472145 + this.f_9914270;
            int s = this.f_1689173.m_5105553().size() + this.f_1689173.m_0019748().size() + this.f_1689173.m_4203847().size();
            this.drawCenteredString(this.textRenderer, r + " / " + s, this.width / 2, m + 2 * this.textRenderer.fontHeight + 2, 10526880);
        }

        this.drawCenteredString(
            this.textRenderer, MathHelper.floor(this.f_0047865 * 100.0F) + "%", this.width / 2, m + ((n - m) / 2 - this.textRenderer.fontHeight / 2), 10526880
        );
        super.render(i, j, f);
    }
}

