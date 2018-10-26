package net.minecraft.client.render.debug;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class SkyLightRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;

    public SkyLightRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(float f, long l) {
        PlayerEntity playerEntity = this.minecraft.player;
        World world = this.minecraft.world;
        double d = playerEntity.prevX + (playerEntity.x - playerEntity.prevX) * f;
        double e = playerEntity.prevY + (playerEntity.y - playerEntity.prevY) * f;
        double g = playerEntity.prevZ + (playerEntity.z - playerEntity.prevZ) * f;
        GlStateManager.m_55305366();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableTexture();
        BlockPos blockPos = new BlockPos(playerEntity.x, playerEntity.y, playerEntity.z);
        Iterable<BlockPos> iterable = BlockPos.iterateRegion(blockPos.add(-10, -10, -10), blockPos.add(10, 10, 10));
        LongSet longSet = new LongOpenHashSet();

        for (BlockPos blockPos2 : iterable) {
            int i = world.getLight(LightType.SKY, blockPos2);
            float h = (15 - i) / 15.0F * 0.5F + 0.16F;
            int j = MathHelper.toRgb(h, 0.9F, 0.9F);
            long m = BlockPos.blockToSectionPos(blockPos2.toLong());
            if (longSet.add(m)) {
                DebugRenderer.renderText(
                    world.getChunkSource().m_42492483().m_83823253(LightType.SKY, BlockPos.fromLong(m)),
                    BlockPos.parseX(m) + 8,
                    BlockPos.parseY(m) + 8,
                    BlockPos.parseZ(m) + 8,
                    1.0F,
                    16711680,
                    0.3F
                );
            }

            if (i != 15) {
                DebugRenderer.m_47639228(String.valueOf(i), blockPos2.getX() + 0.5, blockPos2.getY() + 0.25, blockPos2.getZ() + 0.5, 1.0F, j);
            }
        }

        GlStateManager.enableTexture();
        GlStateManager.m_23590488();
    }
}

