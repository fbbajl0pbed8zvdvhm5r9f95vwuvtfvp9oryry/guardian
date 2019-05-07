package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.util.math.BlockPos;

@Environment(EnvType.CLIENT)
public class C_7187768 implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft f_7995931;
    private Collection<BlockPos> f_8493911 = Lists.newArrayList();

    public C_7187768(Minecraft minecraft) {
        this.f_7995931 = minecraft;
    }

    public void m_5057010(Collection<BlockPos> collection) {
        this.f_8493911 = collection;
    }

    @Override
    public void render(long l) {
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableTexture();
        this.m_5305193();
        GlStateManager.enableTexture();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private void m_5305193() {
        BlockPos blockPos = this.m_2614164().m_8495147();

        for (BlockPos blockPos2 : this.f_8493911) {
            if (blockPos.m_1062224(blockPos2, 160.0)) {
                m_1520688(blockPos2);
            }
        }
    }

    private static void m_1520688(BlockPos blockPos) {
        DebugRenderer.m_5181403(blockPos.add(-0.5, -0.5, -0.5), blockPos.add(1.5, 1.5, 1.5), 1.0F, 0.0F, 0.0F, 0.15F);
        int i = -65536;
        m_7181242("Raid center", blockPos, -65536);
    }

    private static void m_7181242(String string, BlockPos blockPos, int i) {
        double d = blockPos.getX() + 0.5;
        double e = blockPos.getY() + 1.3;
        double f = blockPos.getZ() + 0.5;
        DebugRenderer.renderText(string, d, e, f, i, 0.04F, true, 0.0F, true);
    }

    private Camera m_2614164() {
        return this.f_7995931.gameRenderer.m_8594964();
    }
}

