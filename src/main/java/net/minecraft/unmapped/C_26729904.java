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
public class C_26729904 extends Screen {
    private final C_94984965 f_86391506;
    private long f_10023197 = -1L;
    private static final Object2IntMap<ChunkStatus> f_21777858 = Utils.make(new Object2IntOpenHashMap<>(), object2IntOpenHashMap -> {
        object2IntOpenHashMap.defaultReturnValue(0);
        object2IntOpenHashMap.put(ChunkStatus.EMPTY, 5526612);
        object2IntOpenHashMap.put(ChunkStatus.STRUCTURE_STARTS, 10066329);
        object2IntOpenHashMap.put(ChunkStatus.STRUCTURE_REFERENCES, 6250897);
        object2IntOpenHashMap.put(ChunkStatus.BIOMES, 8434258);
        object2IntOpenHashMap.put(ChunkStatus.NOISE, 13750737);
        object2IntOpenHashMap.put(ChunkStatus.BASE, 7497737);
        object2IntOpenHashMap.put(ChunkStatus.CARVED, 7169628);
        object2IntOpenHashMap.put(ChunkStatus.LIQUID_CARVED, 3159410);
        object2IntOpenHashMap.put(ChunkStatus.DECORATED, 2213376);
        object2IntOpenHashMap.put(ChunkStatus.LIGHTED, 13421772);
        object2IntOpenHashMap.put(ChunkStatus.MOBS_SPAWNED, 15884384);
        object2IntOpenHashMap.put(ChunkStatus.FINALIZED, 15658734);
        object2IntOpenHashMap.put(ChunkStatus.FULL_CHUNK, 16777215);
    });

    public C_26729904(C_94984965 c_94984965) {
        super(NarratorChatListener.f_24725610);
        this.f_86391506 = c_94984965;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void removed() {
        NarratorChatListener.INSTANCE.m_23498058(I18n.translate("narrator.loading.done"));
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        String string = MathHelper.clamp(this.f_86391506.m_92737831(), 0, 100) + "%";
        long l = Utils.getTimeMillis();
        if (l - this.f_10023197 > 2000L) {
            this.f_10023197 = l;
            NarratorChatListener.INSTANCE.m_23498058(new TranslatableText("narrator.loading", string).getString());
        }

        int k = this.width / 2;
        int m = this.height / 2;
        int n = 30;
        m_15436410(this.f_86391506, k, m + 30, 2, 0);
        this.drawCenteredString(this.textRenderer, string, k, m - 9 / 2 - 30, 16777215);
    }

    public static void m_15436410(C_94984965 c_94984965, int i, int j, int k, int l) {
        int m = k + l;
        int n = c_94984965.m_48620274();
        int o = n * m - l;
        int p = c_94984965.m_15936803();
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
                ChunkStatus chunkStatus = c_94984965.m_19575953(v, w);
                int x = r + v * m;
                int y = s + w * m;
                fill(x, y, x + k, y + k, f_21777858.getInt(chunkStatus) | 0xFF000000);
            }
        }
    }
}

