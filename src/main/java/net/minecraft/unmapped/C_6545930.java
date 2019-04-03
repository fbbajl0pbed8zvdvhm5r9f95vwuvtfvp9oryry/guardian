package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.chat.NarratorChatListener;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.chunk.ChunkStatus;

@Environment(EnvType.CLIENT)
public class C_6545930 extends Screen {
    private final C_8192513 f_4190918;
    private long f_4338082 = -1L;
    private static final Object2IntMap<ChunkStatus> f_8798505 = Utils.make(new Object2IntOpenHashMap<>(), object2IntOpenHashMap -> {
        object2IntOpenHashMap.defaultReturnValue(0);
        object2IntOpenHashMap.put(ChunkStatus.EMPTY, 5526612);
        object2IntOpenHashMap.put(ChunkStatus.f_0220240, 10066329);
        object2IntOpenHashMap.put(ChunkStatus.f_1486285, 6250897);
        object2IntOpenHashMap.put(ChunkStatus.f_2737686, 8434258);
        object2IntOpenHashMap.put(ChunkStatus.f_9665686, 13750737);
        object2IntOpenHashMap.put(ChunkStatus.BASE, 7497737);
        object2IntOpenHashMap.put(ChunkStatus.CARVED, 7169628);
        object2IntOpenHashMap.put(ChunkStatus.LIQUID_CARVED, 3159410);
        object2IntOpenHashMap.put(ChunkStatus.DECORATED, 2213376);
        object2IntOpenHashMap.put(ChunkStatus.LIGHTED, 13421772);
        object2IntOpenHashMap.put(ChunkStatus.MOBS_SPAWNED, 15884384);
        object2IntOpenHashMap.put(ChunkStatus.FINALIZED, 15658734);
        object2IntOpenHashMap.put(ChunkStatus.FULL_CHUNK, 16777215);
    });

    public C_6545930(C_8192513 c_8192513) {
        super(NarratorChatListener.f_9799699);
        this.f_4190918 = c_8192513;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void removed() {
        NarratorChatListener.INSTANCE.m_5113231(I18n.translate("narrator.loading.done"));
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        String string = MathHelper.clamp(this.f_4190918.m_5530356(), 0, 100) + "%";
        long l = Utils.getTimeMillis();
        if (l - this.f_4338082 > 2000L) {
            this.f_4338082 = l;
            NarratorChatListener.INSTANCE.m_5113231(new TranslatableText("narrator.loading", string).getString());
        }

        int k = this.width / 2;
        int m = this.height / 2;
        int n = 30;
        m_8485703(this.f_4190918, k, m + 30, 2, 0);
        this.drawCenteredString(this.font, string, k, m - 9 / 2 - 30, 16777215);
    }

    public static void m_8485703(C_8192513 c_8192513, int i, int j, int k, int l) {
        int m = k + l;
        int n = c_8192513.m_7797441();
        int o = n * m - l;
        int p = c_8192513.m_4726422();
        int q = p * m - l;
        int r = i - q / 2;
        int s = j - q / 2;
        int t = o / 2 + 1;
        int u = -16772609;
        if (l != 0) {
            fill(i - t, j - t, i - t + 1, j + t, -16772609);
            fill(i + t - 1, j - t, i + t, j + t, -16772609);
            fill(i - t, j - t, i + t, j - t + 1, -16772609);
            fill(i - t, j + t - 1, i + t, j + t, -16772609);
        }

        for (int v = 0; v < p; v++) {
            for (int w = 0; w < p; w++) {
                ChunkStatus chunkStatus = c_8192513.m_0565415(v, w);
                int x = r + v * m;
                int y = s + w * m;
                fill(x, y, x + k, y + k, f_8798505.getInt(chunkStatus) | 0xFF000000);
            }
        }
    }
}

