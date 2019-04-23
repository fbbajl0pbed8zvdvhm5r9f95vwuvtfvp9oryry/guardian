package net.minecraft.client.render.debug;

import com.mojang.blaze3d.platform.GlStateManager;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SkyLightRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public SkyLightRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(long l) {
        Camera camera = this.minecraft.gameRenderer.m_96156592();
        World world = this.minecraft.world;
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableBoundTexture();
        BlockPos blockPos = new BlockPos(camera.m_10610650());
        LongSet longSet = new LongOpenHashSet();

        for (BlockPos blockPos2 : BlockPos.iterateRegion(blockPos.add(-10, -10, -10), blockPos.add(10, 10, 10))) {
            int i = world.getLight(LightType.SKY, blockPos2);
            float f = (15 - i) / 15.0F * 0.5F + 0.16F;
            int j = MathHelper.toRgb(f, 0.9F, 0.9F);
            long m = SectionPos.blockToSectionPos(blockPos2.toLong());
            if (longSet.add(m)) {
                DebugRenderer.m_05333228(
                    world.getChunkSource().m_42492483().m_83823253(LightType.SKY, SectionPos.fromLong(m)),
                    SectionPos.parseX(m) * 16 + 8,
                    SectionPos.parseY(m) * 16 + 8,
                    SectionPos.parseZ(m) * 16 + 8,
                    16711680,
                    0.3F
                );
            }

            if (i != 15) {
                DebugRenderer.m_47639228(String.valueOf(i), blockPos2.getX() + 0.5, blockPos2.getY() + 0.25, blockPos2.getZ() + 0.5, j);
            }
        }

        GlStateManager.enableBoundTexture();
        GlStateManager.popMatrix();
    }
}

