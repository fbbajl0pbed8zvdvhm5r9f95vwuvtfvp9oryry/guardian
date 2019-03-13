package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tessellator;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.debug.DebugRenderer;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.SectionPos;
import net.minecraft.util.registry.Registry;

@Environment(EnvType.CLIENT)
public class C_43995598 implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft f_23036658;
    private final Map<BlockPos, C_99937716> f_90893371 = Maps.newHashMap();
    private final Set<SectionPos> f_65039017 = Sets.newHashSet();

    public void m_16750555(BlockPos blockPos, Identifier identifier) {
        this.f_90893371.put(blockPos, Registry.f_08174034.getOrDefault(identifier));
    }

    public void m_34795915(BlockPos blockPos, Identifier identifier) {
        this.f_90893371.remove(blockPos);
    }

    public void m_77134721(SectionPos sectionPos) {
        this.f_65039017.add(sectionPos);
    }

    public void m_64885292(SectionPos sectionPos) {
        this.f_65039017.remove(sectionPos);
    }

    public C_43995598(Minecraft minecraft) {
        this.f_23036658 = minecraft;
    }

    @Override
    public void render(long l) {
        Camera camera = this.f_23036658.gameRenderer.m_96156592();
        double d = camera.m_10610650().x;
        double e = camera.m_10610650().y;
        double f = camera.m_10610650().z;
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
        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder bufferBuilder = tessellator.getBuffer();
        bufferBuilder.begin(5, DefaultVertexFormat.POSITION_COLOR);

        for (BlockPos blockPos2 : this.f_90893371.keySet()) {
            if (blockPos.distanceTo(blockPos2) < 160.0) {
                WorldRenderer.addVerticesForShape(
                    bufferBuilder,
                    blockPos2.getX() - d,
                    blockPos2.getY() - e,
                    blockPos2.getZ() - f,
                    blockPos2.getX() + 1.0F - d,
                    blockPos2.getY() + 1.0F - e,
                    blockPos2.getZ() + 1.0F - f,
                    0.2F,
                    0.2F,
                    1.0F,
                    0.5F
                );
            }
        }

        for (SectionPos sectionPos : this.f_65039017) {
            int i = SectionPos.sectionToBlockCoord(sectionPos.x()) + 8;
            int j = SectionPos.sectionToBlockCoord(sectionPos.y()) + 8;
            int k = SectionPos.sectionToBlockCoord(sectionPos.z()) + 8;
            if (blockPos.distanceTo(i, j, k) < 160.0) {
                WorldRenderer.addVerticesForShape(bufferBuilder, i - 2 - d, j - 2 - e, k - 2 - f, i + 2 - d, j + 2 - e, k + 2 - f, 0.2F, 1.0F, 0.2F, 0.2F);
            }
        }

        tessellator.end();

        for (BlockPos blockPos3 : this.f_90893371.keySet()) {
            if (blockPos.distanceTo(blockPos3) < 160.0) {
                DebugRenderer.m_47639228(
                    this.f_90893371.get(blockPos3).m_64680000(), blockPos3.getX() + 0.5, blockPos3.getY() + 1.5, blockPos3.getZ() + 0.5, -1
                );
            }
        }

        GlStateManager.enableDepth();
        GlStateManager.enableBoundTexture();
        GlStateManager.popMatrix();
    }
}

