package net.minecraft.client.gui.screen.world;

import java.io.File;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.unmapped.C_98440235;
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
    private static final Logger f_66042212 = LogManager.getLogger();
    private final Screen f_50009866;
    private final WorldData f_02975285;
    private final WorldStorage f_73279309;
    private final SavedDataStorage f_64570948;
    private C_98440235 f_87971317;
    private AnvilChunkStorage f_22760943;
    private AnvilChunkStorage f_69941026;
    private AnvilChunkStorage f_28154397;
    private float f_92546964;
    private float f_23618164;
    private float f_46582444;
    private int f_61314547;
    private int f_25474039;
    private int f_17910996;
    private float f_43316998;
    private long f_86963815;

    public OptimizeWorldScreen(Screen screen, String string, WorldStorageSource worldStorageSource) {
        this.f_50009866 = screen;
        this.f_02975285 = worldStorageSource.getData(string);
        this.f_73279309 = worldStorageSource.get(string, null);
        this.f_64570948 = new SavedDataStorage(this.f_73279309);
    }

    @Override
    protected void init() {
        super.init();
        this.addButton(new ButtonWidget(0, this.width / 2 - 100, this.height / 4 + 150, I18n.translate("gui.cancel")) {
            @Override
            public void click(double d, double e) {
                if (OptimizeWorldScreen.this.f_22760943 != null) {
                    OptimizeWorldScreen.this.f_22760943.flush();
                }

                if (OptimizeWorldScreen.this.f_69941026 != null) {
                    OptimizeWorldScreen.this.f_69941026.flush();
                }

                if (OptimizeWorldScreen.this.f_28154397 != null) {
                    OptimizeWorldScreen.this.f_28154397.flush();
                }

                OptimizeWorldScreen.this.f_64570948.save();
                OptimizeWorldScreen.this.f_73279309.forceSave();
                OptimizeWorldScreen.this.minecraft.openScreen(OptimizeWorldScreen.this.f_50009866);
            }
        });
    }

    @Override
    public void tick() {
        if (this.f_87971317 == null) {
            File file = this.f_73279309.getDirectory();
            this.f_87971317 = new C_98440235(file);
            this.f_87971317.m_88467754();
            this.f_22760943 = new AnvilChunkStorage(file, this.f_73279309.getDataFixer());
            this.f_69941026 = new AnvilChunkStorage(new File(file, "DIM-1"), this.f_73279309.getDataFixer());
            this.f_28154397 = new AnvilChunkStorage(new File(file, "DIM1"), this.f_73279309.getDataFixer());
            this.f_86963815 = Utils.getTimeMillis();
        } else {
            boolean bl = true;
            List<ChunkPos> list = this.f_87971317.m_13522879();
            List<ChunkPos> list2 = this.f_87971317.m_26147951();
            List<ChunkPos> list3 = this.f_87971317.m_58497869();
            int i = 20;
            long l = Utils.getTimeMillis();

            while (i-- > 0 && Utils.getTimeMillis() - l < 20L) {
                if (this.f_61314547 < list.size()) {
                    bl = false;
                    this.f_22760943.upgradeChunk(list.get(this.f_61314547++), DimensionType.OVERWORLD, this.f_64570948);
                }

                if (this.f_25474039 < list2.size()) {
                    bl = false;
                    this.f_69941026.upgradeChunk(list2.get(this.f_25474039++), DimensionType.NETHER, this.f_64570948);
                }

                if (this.f_17910996 < list3.size()) {
                    bl = false;
                    this.f_28154397.upgradeChunk(list3.get(this.f_17910996++), DimensionType.THE_END, this.f_64570948);
                }
            }

            float f = list.size() + list2.size() + list3.size();
            if (f > 0.0F) {
                this.f_92546964 = this.f_61314547 / f;
                this.f_23618164 = this.f_25474039 / f;
                this.f_46582444 = this.f_17910996 / f;
            } else {
                this.f_92546964 = 0.33333334F;
                this.f_23618164 = 0.33333334F;
                this.f_46582444 = 0.33333334F;
            }

            this.f_43316998 = this.f_92546964 + this.f_23618164 + this.f_46582444;
            if (bl) {
                this.f_86963815 = Utils.getTimeMillis() - this.f_86963815;
                f_66042212.info("World optimizaton finished after {} ms", this.f_86963815);
                this.f_22760943.flush();
                this.f_69941026.flush();
                this.f_28154397.flush();
                this.f_64570948.save();
                this.f_73279309.forceSave();
                this.minecraft.openScreen(this.f_50009866);
            }
        }
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.textRenderer, I18n.translate("optimizeWorld.title", this.f_02975285.getName()), this.width / 2, 20, 16777215);
        int k = this.width / 2 - 150;
        int l = this.width / 2 + 150;
        int m = this.height / 4 + 100;
        int n = m + 10;
        fill(k - 1, m - 1, l + 1, n + 1, -16777216);
        int o = MathHelper.floor(this.f_92546964 * (l - k));
        int p = MathHelper.floor(this.f_23618164 * (l - k));
        int q = MathHelper.floor(this.f_46582444 * (l - k));
        fill(k, m, k + q, n, -8943531);
        fill(k + q, m, k + q + p, n, -10075085);
        fill(k + q + p, m, k + q + p + o, n, -13408734);
        this.drawCenteredString(
            this.textRenderer, I18n.translate("optimizeWorld.stage.upgrading"), this.width / 2, m - this.textRenderer.fontHeight - 2, 10526880
        );
        if (this.f_87971317 != null) {
            int r = this.f_61314547 + this.f_25474039 + this.f_17910996;
            int s = this.f_87971317.m_13522879().size() + this.f_87971317.m_26147951().size() + this.f_87971317.m_58497869().size();
            this.drawCenteredString(this.textRenderer, r + " / " + s, this.width / 2, m + 2 * this.textRenderer.fontHeight + 2, 10526880);
        }

        this.drawCenteredString(
            this.textRenderer, MathHelper.floor(this.f_43316998 * 100.0F) + "%", this.width / 2, m + ((n - m) / 2 - this.textRenderer.fontHeight / 2), 10526880
        );
        super.render(i, j, f);
    }
}

