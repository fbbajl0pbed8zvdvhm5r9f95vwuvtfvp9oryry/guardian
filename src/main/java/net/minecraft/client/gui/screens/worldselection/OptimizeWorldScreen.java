package net.minecraft.client.gui.screens.worldselection;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenCustomHashMap;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.util.Mth;
import net.minecraft.util.worldupdate.WorldUpgrader;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.LevelStorageSource;

@Environment(EnvType.CLIENT)
public class OptimizeWorldScreen extends Screen {
    private static final Object2IntMap<DimensionType> DIMENSION_COLORS = (Object2IntMap)Util.make(new Object2IntOpenCustomHashMap(Util.identityStrategy()), (object2IntOpenCustomHashMap) -> {
        object2IntOpenCustomHashMap.put(DimensionType.OVERWORLD, -13408734);
        object2IntOpenCustomHashMap.put(DimensionType.NETHER, -10075085);
        object2IntOpenCustomHashMap.put(DimensionType.THE_END, -8943531);
        object2IntOpenCustomHashMap.defaultReturnValue(-2236963);
    });
    private final BooleanConsumer callback;
    private final WorldUpgrader upgrader;

    public static OptimizeWorldScreen create(BooleanConsumer booleanConsumer, LevelStorageSource.LevelStorageAccess levelStorageAccess, boolean bl) {
        LevelData levelData = levelStorageAccess.getDataTag();
        return new OptimizeWorldScreen(booleanConsumer, levelStorageAccess, levelData, bl);
    }

    private OptimizeWorldScreen(BooleanConsumer booleanConsumer, LevelStorageSource.LevelStorageAccess levelStorageAccess, LevelData levelData, boolean bl) {
        super(new TranslatableComponent("optimizeWorld.title", new Object[]{levelData.getLevelName()}));
        this.callback = booleanConsumer;
        this.upgrader = new WorldUpgrader(levelStorageAccess, levelData, bl);
    }

    protected void init() {
        super.init();
        this.addButton(new Button(this.width / 2 - 100, this.height / 4 + 150, 200, 20, I18n.get("gui.cancel"), (button) -> {
            this.upgrader.cancel();
            this.callback.accept(false);
        }));
    }

    public void tick() {
        if (this.upgrader.isFinished()) {
            this.callback.accept(true);
        }

    }

    public void onClose() {
        this.callback.accept(false);
    }

    public void removed() {
        this.upgrader.cancel();
    }

    public void render(int i, int j, float f) {
        this.renderBackground();
        this.drawCenteredString(this.font, this.title.getColoredString(), this.width / 2, 20, 16777215);
        int k = this.width / 2 - 150;
        int l = this.width / 2 + 150;
        int m = this.height / 4 + 100;
        int n = m + 10;
        Font var10001 = this.font;
        String var10002 = this.upgrader.getStatus().getColoredString();
        int var10003 = this.width / 2;
        this.font.getClass();
        this.drawCenteredString(var10001, var10002, var10003, m - 9 - 2, 10526880);
        if (this.upgrader.getTotalChunks() > 0) {
            fill(k - 1, m - 1, l + 1, n + 1, -16777216);
            this.drawString(this.font, I18n.get("optimizeWorld.info.converted", this.upgrader.getConverted()), k, 40, 10526880);
            var10001 = this.font;
            var10002 = I18n.get("optimizeWorld.info.skipped", this.upgrader.getSkipped());
            this.font.getClass();
            this.drawString(var10001, var10002, k, 40 + 9 + 3, 10526880);
            var10001 = this.font;
            var10002 = I18n.get("optimizeWorld.info.total", this.upgrader.getTotalChunks());
            this.font.getClass();
            this.drawString(var10001, var10002, k, 40 + (9 + 3) * 2, 10526880);
            int o = 0;

            int p;
            for(Iterator var9 = DimensionType.getAllTypes().iterator(); var9.hasNext(); o += p) {
                DimensionType dimensionType = (DimensionType)var9.next();
                p = Mth.floor(this.upgrader.dimensionProgress(dimensionType) * (float)(l - k));
                fill(k + o, m, k + o + p, n, DIMENSION_COLORS.getInt(dimensionType));
            }

            int q = this.upgrader.getConverted() + this.upgrader.getSkipped();
            var10001 = this.font;
            var10002 = q + " / " + this.upgrader.getTotalChunks();
            var10003 = this.width / 2;
            this.font.getClass();
            this.drawCenteredString(var10001, var10002, var10003, m + 2 * 9 + 2, 10526880);
            var10001 = this.font;
            var10002 = Mth.floor(this.upgrader.getProgress() * 100.0F) + "%";
            var10003 = this.width / 2;
            int var10004 = m + (n - m) / 2;
            this.font.getClass();
            this.drawCenteredString(var10001, var10002, var10003, var10004 - 9 / 2, 10526880);
        }

        super.render(i, j, f);
    }
}

