package net.minecraft.client.render.block;

import java.util.BitSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Block__OffsetType;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.render.vertex.BufferBuilder;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BakedQuad;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.WorldView;

@Environment(EnvType.CLIENT)
public class BlockModelRenderer {
    public boolean render(WorldView var1, BakedModel var2, BlockState var3, BlockPos var4, BufferBuilder var5) {
        Block var6 = var3.getBlock();
        var6.updateShape(var1, var4);
        return this.render(var1, var2, var3, var4, var5, true);
    }

    public boolean render(WorldView var1, BakedModel var2, BlockState var3, BlockPos var4, BufferBuilder var5, boolean var6) {
        boolean var7 = Minecraft.isAmbientOcclusionEnabled() && var3.getBlock().getLight() == 0 && var2.useAmbientOcclusion();

        try {
            Block var8 = var3.getBlock();
            return var7
                ? this.tesselateWithAmbientOcclusion(var1, var2, var8, var4, var5, var6)
                : this.tesselateWithoutAmbientOcclusion(var1, var2, var8, var4, var5, var6);
        } catch (Throwable var11) {
            CrashReport var9 = CrashReport.of(var11, "Tesselating block model");
            CrashReportCategory var10 = var9.addCategory("Block model being tesselated");
            CrashReportCategory.addBlockDetails(var10, var4, var3);
            var10.add("Using AO", var7);
            throw new CrashException(var9);
        }
    }

    public boolean tesselateWithAmbientOcclusion(WorldView var1, BakedModel var2, Block var3, BlockPos var4, BufferBuilder var5, boolean var6) {
        boolean var7 = false;
        var5.brightness(983055);
        float[] var8 = new float[Direction.values().length * 2];
        BitSet var9 = new BitSet(3);
        BlockModelRenderer__AmbientOcclusionFace var10 = new BlockModelRenderer__AmbientOcclusionFace(this);

        for (Direction var14 : Direction.values()) {
            List var15 = var2.getQuads(var14);
            if (!var15.isEmpty()) {
                BlockPos var16 = var4.offset(var14);
                if (!var6 || var3.shouldRenderFace(var1, var16, var14)) {
                    this.tesselateFaceWithAmbientOcclusion(var1, var3, var4, var5, var15, var8, var9, var10);
                    var7 = true;
                }
            }
        }

        List var17 = var2.getQuads();
        if (var17.size() > 0) {
            this.tesselateFaceWithAmbientOcclusion(var1, var3, var4, var5, var17, var8, var9, var10);
            var7 = true;
        }

        return var7;
    }

    public boolean tesselateWithoutAmbientOcclusion(WorldView var1, BakedModel var2, Block var3, BlockPos var4, BufferBuilder var5, boolean var6) {
        boolean var7 = false;
        BitSet var8 = new BitSet(3);

        for (Direction var12 : Direction.values()) {
            List var13 = var2.getQuads(var12);
            if (!var13.isEmpty()) {
                BlockPos var14 = var4.offset(var12);
                if (!var6 || var3.shouldRenderFace(var1, var14, var12)) {
                    int var15 = var3.getLightColor(var1, var14);
                    this.tesselateFaceWithoutAmbientOcclusion(var1, var3, var4, var12, var15, false, var5, var13, var8);
                    var7 = true;
                }
            }
        }

        List var16 = var2.getQuads();
        if (var16.size() > 0) {
            this.tesselateFaceWithoutAmbientOcclusion(var1, var3, var4, null, -1, true, var5, var16, var8);
            var7 = true;
        }

        return var7;
    }

    private void tesselateFaceWithAmbientOcclusion(
        WorldView var1, Block var2, BlockPos var3, BufferBuilder var4, List var5, float[] var6, BitSet var7, BlockModelRenderer__AmbientOcclusionFace var8
    ) {
        double var9 = var3.getX();
        double var11 = var3.getY();
        double var13 = var3.getZ();
        Block__OffsetType var15 = var2.getOffsetType();
        if (var15 != Block__OffsetType.NONE) {
            long var16 = MathHelper.hashCode(var3);
            var9 += ((float)(var16 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            var13 += ((float)(var16 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
            if (var15 == Block__OffsetType.XYZ) {
                var11 += ((float)(var16 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            }
        }

        for (BakedQuad var17 : var5) {
            this.computeFaceShape(var2, var17.getVertices(), var17.getFace(), var6, var7);
            var8.compute(var1, var2, var3, var17.getFace(), var6, var7);
            var4.vertices(var17.getVertices());
            var4.lightColor(
                BlockModelRenderer__AmbientOcclusionFace.m_94429572(var8)[0],
                BlockModelRenderer__AmbientOcclusionFace.m_94429572(var8)[1],
                BlockModelRenderer__AmbientOcclusionFace.m_94429572(var8)[2],
                BlockModelRenderer__AmbientOcclusionFace.m_94429572(var8)[3]
            );
            if (var17.hasTint()) {
                int var18 = var2.getColor(var1, var3, var17.getTintIndex());
                if (GameRenderer.anaglyphEnabled) {
                    var18 = TextureUtil.getAnaglyphColor(var18);
                }

                float var19 = (var18 >> 16 & 0xFF) / 255.0F;
                float var20 = (var18 >> 8 & 0xFF) / 255.0F;
                float var21 = (var18 & 0xFF) / 255.0F;
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[0] * var19,
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[0] * var20,
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[0] * var21,
                    4
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[1] * var19,
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[1] * var20,
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[1] * var21,
                    3
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[2] * var19,
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[2] * var20,
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[2] * var21,
                    2
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[3] * var19,
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[3] * var20,
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[3] * var21,
                    1
                );
            } else {
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[0],
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[0],
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[0],
                    4
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[1],
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[1],
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[1],
                    3
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[2],
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[2],
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[2],
                    2
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[3],
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[3],
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(var8)[3],
                    1
                );
            }

            var4.postPosition(var9, var11, var13);
        }
    }

    private void computeFaceShape(Block var1, int[] var2, Direction var3, float[] var4, BitSet var5) {
        float var6 = 32.0F;
        float var7 = 32.0F;
        float var8 = 32.0F;
        float var9 = -32.0F;
        float var10 = -32.0F;
        float var11 = -32.0F;

        for (int var12 = 0; var12 < 4; var12++) {
            float var13 = Float.intBitsToFloat(var2[var12 * 7]);
            float var14 = Float.intBitsToFloat(var2[var12 * 7 + 1]);
            float var15 = Float.intBitsToFloat(var2[var12 * 7 + 2]);
            var6 = Math.min(var6, var13);
            var7 = Math.min(var7, var14);
            var8 = Math.min(var8, var15);
            var9 = Math.max(var9, var13);
            var10 = Math.max(var10, var14);
            var11 = Math.max(var11, var15);
        }

        if (var4 != null) {
            var4[Direction.WEST.getId()] = var6;
            var4[Direction.EAST.getId()] = var9;
            var4[Direction.DOWN.getId()] = var7;
            var4[Direction.UP.getId()] = var10;
            var4[Direction.NORTH.getId()] = var8;
            var4[Direction.SOUTH.getId()] = var11;
            var4[Direction.WEST.getId() + Direction.values().length] = 1.0F - var6;
            var4[Direction.EAST.getId() + Direction.values().length] = 1.0F - var9;
            var4[Direction.DOWN.getId() + Direction.values().length] = 1.0F - var7;
            var4[Direction.UP.getId() + Direction.values().length] = 1.0F - var10;
            var4[Direction.NORTH.getId() + Direction.values().length] = 1.0F - var8;
            var4[Direction.SOUTH.getId() + Direction.values().length] = 1.0F - var11;
        }

        float var16 = 1.0E-4F;
        float var17 = 0.9999F;
        switch (var3) {
            case DOWN:
                var5.set(1, var6 >= 1.0E-4F || var8 >= 1.0E-4F || var9 <= 0.9999F || var11 <= 0.9999F);
                var5.set(0, (var7 < 1.0E-4F || var1.isCube()) && var7 == var10);
                break;
            case UP:
                var5.set(1, var6 >= 1.0E-4F || var8 >= 1.0E-4F || var9 <= 0.9999F || var11 <= 0.9999F);
                var5.set(0, (var10 > 0.9999F || var1.isCube()) && var7 == var10);
                break;
            case NORTH:
                var5.set(1, var6 >= 1.0E-4F || var7 >= 1.0E-4F || var9 <= 0.9999F || var10 <= 0.9999F);
                var5.set(0, (var8 < 1.0E-4F || var1.isCube()) && var8 == var11);
                break;
            case SOUTH:
                var5.set(1, var6 >= 1.0E-4F || var7 >= 1.0E-4F || var9 <= 0.9999F || var10 <= 0.9999F);
                var5.set(0, (var11 > 0.9999F || var1.isCube()) && var8 == var11);
                break;
            case WEST:
                var5.set(1, var7 >= 1.0E-4F || var8 >= 1.0E-4F || var10 <= 0.9999F || var11 <= 0.9999F);
                var5.set(0, (var6 < 1.0E-4F || var1.isCube()) && var6 == var9);
                break;
            case EAST:
                var5.set(1, var7 >= 1.0E-4F || var8 >= 1.0E-4F || var10 <= 0.9999F || var11 <= 0.9999F);
                var5.set(0, (var9 > 0.9999F || var1.isCube()) && var6 == var9);
        }
    }

    private void tesselateFaceWithoutAmbientOcclusion(
        WorldView var1, Block var2, BlockPos var3, Direction var4, int var5, boolean var6, BufferBuilder var7, List var8, BitSet var9
    ) {
        double var10 = var3.getX();
        double var12 = var3.getY();
        double var14 = var3.getZ();
        Block__OffsetType var16 = var2.getOffsetType();
        if (var16 != Block__OffsetType.NONE) {
            int var17 = var3.getX();
            int var18 = var3.getZ();
            long var19 = var17 * 3129871 ^ var18 * 116129781L;
            var19 = var19 * var19 * 42317861L + var19 * 11L;
            var10 += ((float)(var19 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            var14 += ((float)(var19 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
            if (var16 == Block__OffsetType.XYZ) {
                var12 += ((float)(var19 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            }
        }

        for (BakedQuad var24 : var8) {
            if (var6) {
                this.computeFaceShape(var2, var24.getVertices(), var24.getFace(), null, var9);
                var5 = var9.get(0) ? var2.getLightColor(var1, var3.offset(var24.getFace())) : var2.getLightColor(var1, var3);
            }

            var7.vertices(var24.getVertices());
            var7.lightColor(var5, var5, var5, var5);
            if (var24.hasTint()) {
                int var26 = var2.getColor(var1, var3, var24.getTintIndex());
                if (GameRenderer.anaglyphEnabled) {
                    var26 = TextureUtil.getAnaglyphColor(var26);
                }

                float var20 = (var26 >> 16 & 0xFF) / 255.0F;
                float var21 = (var26 >> 8 & 0xFF) / 255.0F;
                float var22 = (var26 & 0xFF) / 255.0F;
                var7.multiplyColor(var20, var21, var22, 4);
                var7.multiplyColor(var20, var21, var22, 3);
                var7.multiplyColor(var20, var21, var22, 2);
                var7.multiplyColor(var20, var21, var22, 1);
            }

            var7.postPosition(var10, var12, var14);
        }
    }

    public void render(BakedModel var1, float var2, float var3, float var4, float var5) {
        for (Direction var9 : Direction.values()) {
            this.renderQuads(var2, var3, var4, var5, var1.getQuads(var9));
        }

        this.renderQuads(var2, var3, var4, var5, var1.getQuads());
    }

    public void render(BakedModel var1, Block var2, int var3, float var4, boolean var5) {
        var2.resetShape();
        GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
        int var6 = var2.getMetadataForRendering(var3);
        if (var6 != -1) {
            var3 = var6;
        }

        int var7 = var2.getColor(var3);
        if (GameRenderer.anaglyphEnabled) {
            var7 = TextureUtil.getAnaglyphColor(var7);
        }

        float var8 = (var7 >> 16 & 0xFF) / 255.0F;
        float var9 = (var7 >> 8 & 0xFF) / 255.0F;
        float var10 = (var7 & 0xFF) / 255.0F;
        if (!var5) {
            GlStateManager.color4f(var4, var4, var4, 1.0F);
        }

        this.render(var1, var4, var8, var9, var10);
    }

    private void renderQuads(float var1, float var2, float var3, float var4, List var5) {
        Tesselator var6 = Tesselator.getInstance();
        BufferBuilder var7 = var6.getBuffer();

        for (BakedQuad var9 : var5) {
            var7.begin();
            var7.format(DefaultVertexFormat.BLOCK_NORMALS);
            var7.vertices(var9.getVertices());
            if (var9.hasTint()) {
                var7.setColor(var2 * var1, var3 * var1, var4 * var1, 1.0F, 4);
                var7.setColor(var2 * var1, var3 * var1, var4 * var1, 1.0F, 3);
                var7.setColor(var2 * var1, var3 * var1, var4 * var1, 1.0F, 2);
                var7.setColor(var2 * var1, var3 * var1, var4 * var1, 1.0F, 1);
            } else {
                var7.setColor(var1, var1, var1, 1.0F, 4);
                var7.setColor(var1, var1, var1, 1.0F, 3);
                var7.setColor(var1, var1, var1, 1.0F, 2);
                var7.setColor(var1, var1, var1, 1.0F, 1);
            }

            Vec3i var10 = var9.getFace().getNormal();
            var7.postNormal(var10.getX(), var10.getY(), var10.getZ());
            var6.end();
        }
    }
}

