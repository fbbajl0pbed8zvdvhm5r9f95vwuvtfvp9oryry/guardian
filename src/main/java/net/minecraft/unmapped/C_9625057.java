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
public class C_9625057 implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft f_7864599;
    private final Map<Integer, List<C_9625057.C_5463100>> f_3473789 = Maps.newHashMap();

    @Override
    public void m_9673565() {
        this.f_3473789.clear();
    }

    public void m_0761561(int i, List<C_9625057.C_5463100> list) {
        this.f_3473789.put(i, list);
    }

    public C_9625057(Minecraft minecraft) {
        this.f_7864599 = minecraft;
    }

    @Override
    public void render(long l) {
        Camera camera = this.f_7864599.gameRenderer.m_8594964();
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableTexture();
        BlockPos blockPos = new BlockPos(camera.m_0477329().x, 0.0, camera.m_0477329().z);
        this.f_3473789.forEach((integer, list) -> {
            for (int i = 0; i < list.size(); i++) {
                C_9625057.C_5463100 c_5463100 = list.get(i);
                if (blockPos.m_1062224(c_5463100.f_4120679, 160.0)) {
                    double d = c_5463100.f_4120679.getX() + 0.5;
                    double e = c_5463100.f_4120679.getY() + 2.0 + i * 0.25;
                    double f = c_5463100.f_4120679.getZ() + 0.5;
                    int j = c_5463100.f_5355666 ? -16711936 : -3355444;
                    DebugRenderer.m_5314584(c_5463100.f_5612417, d, e, f, j);
                }
            }
        });
        GlStateManager.enableDepthTest();
        GlStateManager.enableTexture();
        GlStateManager.popMatrix();
    }

    @Environment(EnvType.CLIENT)
    public static class C_5463100 {
        public final BlockPos f_4120679;
        public final int f_4179153;
        public final String f_5612417;
        public final boolean f_5355666;

        public C_5463100(BlockPos blockPos, int i, String string, boolean bl) {
            this.f_4120679 = blockPos;
            this.f_4179153 = i;
            this.f_5612417 = string;
            this.f_5355666 = bl;
        }
    }
}

