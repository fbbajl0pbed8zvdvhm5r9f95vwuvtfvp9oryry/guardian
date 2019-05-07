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
public class C_91001916 implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft f_82216789;
    private Collection<BlockPos> f_41632848 = Lists.newArrayList();

    public C_91001916(Minecraft minecraft) {
        this.f_82216789 = minecraft;
    }

    public void m_53351314(Collection<BlockPos> collection) {
        this.f_41632848 = collection;
    }

    @Override
    public void render(long l) {
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableBoundTexture();
        this.m_62200194();
        GlStateManager.enableBoundTexture();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private void m_62200194() {
        BlockPos blockPos = this.m_37813534().m_80425967();

        for (BlockPos blockPos2 : this.f_41632848) {
            if (blockPos.m_53847091(blockPos2, 160.0)) {
                m_72174018(blockPos2);
            }
        }
    }

    private static void m_72174018(BlockPos blockPos) {
        DebugRenderer.m_88592620(blockPos.add(-0.5, -0.5, -0.5), blockPos.add(1.5, 1.5, 1.5), 1.0F, 0.0F, 0.0F, 0.15F);
        int i = -65536;
        m_58019622("Raid center", blockPos, -65536);
    }

    private static void m_58019622(String string, BlockPos blockPos, int i) {
        double d = blockPos.getX() + 0.5;
        double e = blockPos.getY() + 1.3;
        double f = blockPos.getZ() + 0.5;
        DebugRenderer.renderText(string, d, e, f, i, 0.04F, true, 0.0F, true);
    }

    private Camera m_37813534() {
        return this.f_82216789.gameRenderer.m_96156592();
    }
}

