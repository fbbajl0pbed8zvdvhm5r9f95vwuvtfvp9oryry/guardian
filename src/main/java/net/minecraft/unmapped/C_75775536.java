package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class C_75775536 implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft f_20419471;
    private final Map<Integer, List<C_75775536.C_52051088>> f_93644898 = Maps.newHashMap();

    @Override
    public void m_04721891() {
        this.f_93644898.clear();
    }

    public void m_41244966(int i, List<C_75775536.C_52051088> list) {
        this.f_93644898.put(i, list);
    }

    public C_75775536(Minecraft minecraft) {
        this.f_20419471 = minecraft;
    }

    @Override
    public void render(long l) {
        Camera camera = this.f_20419471.gameRenderer.m_96156592();
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableBoundTexture();
        BlockPos blockPos = new BlockPos(camera.m_10610650().x, 0.0, camera.m_10610650().z);
        this.f_93644898.forEach((integer, list) -> {
            for (int i = 0; i < list.size(); i++) {
                C_75775536.C_52051088 c_52051088 = list.get(i);
                if (blockPos.m_53847091(c_52051088.f_97466120, 160.0)) {
                    double d = c_52051088.f_97466120.getX() + 0.5;
                    double e = c_52051088.f_97466120.getY() + 2.0 + i * 0.25;
                    double f = c_52051088.f_97466120.getZ() + 0.5;
                    int j = c_52051088.f_43405767 ? -16711936 : -3355444;
                    DebugRenderer.m_47639228(c_52051088.f_36271887, d, e, f, j);
                }
            }
        });
        GlStateManager.enableDepth();
        GlStateManager.enableBoundTexture();
        GlStateManager.popMatrix();
    }

    @Environment(EnvType.CLIENT)
    public static class C_52051088 {
        public final BlockPos f_97466120;
        public final int f_32539732;
        public final String f_36271887;
        public final boolean f_43405767;

        public C_52051088(BlockPos blockPos, int i, String string, boolean bl) {
            this.f_97466120 = blockPos;
            this.f_32539732 = i;
            this.f_36271887 = string;
            this.f_43405767 = bl;
        }
    }
}

