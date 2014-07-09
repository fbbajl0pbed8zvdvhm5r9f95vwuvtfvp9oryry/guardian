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

@Environment(EnvType.CLIENT)
public class BlockModelRenderer extends BlockRenderer {
    protected boolean renderFaceAlways;
    private BakedModel model;
    private BitSet shapeState = new BitSet(3);
    private final BlockModelRenderer__AmbientOcclusionFace ambientOcclusionFace = new BlockModelRenderer__AmbientOcclusionFace(this);

    public void setRenderFaceAlways(boolean var1) {
        this.renderFaceAlways = var1;
    }

    @Override
    public boolean tesselateInWorld(BlockState var1, BlockPos var2, BufferBuilder var3) {
        Block var4 = var1.getBlock();
        var4.updateShape(this.world, var2);
        this.prepare(var4);
        return this.tesselateBlock(var1, var2, var3);
    }

    @Override
    public boolean tesselateBlock(BlockState var1, BlockPos var2, BufferBuilder var3) {
        boolean var4 = Minecraft.isAmbientOcclusionEnabled() && var1.getBlock().getLight() == 0 && this.model.useAmbientOcclusion();

        try {
            Block var5 = var1.getBlock();
            return var4 ? this.tesselateWithAmbientOcclusion(var5, var2, var3) : this.tesselateWithoutAmbientOcclusion(var5, var2, var3);
        } catch (Throwable var8) {
            CrashReport var6 = CrashReport.of(var8, "Tesselating block model");
            CrashReportCategory var7 = var6.addCategory("Block model being tesselated");
            CrashReportCategory.addBlockDetails(var7, var2, var1);
            var7.add("Using AO", var4);
            throw new CrashException(var6);
        }
    }

    public boolean tesselateWithAmbientOcclusion(Block var1, BlockPos var2, BufferBuilder var3) {
        this.ambientOcclusion = true;
        boolean var4 = false;
        var3.brightness(983055);

        for (Direction var8 : Direction.values()) {
            if (!this.model.getQuads(var8).isEmpty()) {
                BlockPos var9 = var2.offset(var8);
                if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var9, var8)) {
                    this.tesselateFaceWithAmbientOcclusion(var1, var2, var8, var3);
                    var4 = true;
                }
            }
        }

        if (this.model.getQuads(null).size() > 0) {
            this.tesselateFaceWithAmbientOcclusion(var1, var2, null, var3);
            var4 = true;
        }

        this.ambientOcclusion = false;
        return var4;
    }

    public boolean tesselateWithoutAmbientOcclusion(Block var1, BlockPos var2, BufferBuilder var3) {
        this.ambientOcclusion = false;
        boolean var4 = false;

        for (Direction var8 : Direction.values()) {
            if (!this.model.getQuads(var8).isEmpty()) {
                BlockPos var9 = var2.offset(var8);
                if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var9, var8)) {
                    int var10 = var1.getLightColor(this.world, var9);
                    this.tesselateFaceWithoutAmbientOcclusion(var1, var2, var8, var10, false, var3);
                    var4 = true;
                }
            }
        }

        if (this.model.getQuads(null).size() > 0) {
            this.tesselateFaceWithoutAmbientOcclusion(var1, var2, null, -1, true, var3);
            var4 = true;
        }

        return var4;
    }

    private void tesselateFaceWithAmbientOcclusion(Block var1, BlockPos var2, Direction var3, BufferBuilder var4) {
        double var5 = var2.getX();
        double var7 = var2.getY();
        double var9 = var2.getZ();
        Block__OffsetType var11 = var1.getOffsetType();
        if (var11 != Block__OffsetType.NONE) {
            long var12 = MathHelper.hashCode(var2);
            var5 += ((float)(var12 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            var9 += ((float)(var12 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
            if (var11 == Block__OffsetType.XYZ) {
                var7 += ((float)(var12 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            }
        }

        for (BakedQuad var14 : this.model.getQuads(var3)) {
            this.computeFaceShape(var1, var14.getVertices(), var14.getFace());
            this.ambientOcclusionFace.compute(var1, var2, var14.getFace());
            var4.vertices(var14.getVertices());
            var4.lightColor(
                BlockModelRenderer__AmbientOcclusionFace.m_94429572(this.ambientOcclusionFace)[0],
                BlockModelRenderer__AmbientOcclusionFace.m_94429572(this.ambientOcclusionFace)[1],
                BlockModelRenderer__AmbientOcclusionFace.m_94429572(this.ambientOcclusionFace)[2],
                BlockModelRenderer__AmbientOcclusionFace.m_94429572(this.ambientOcclusionFace)[3]
            );
            if (var14.hasTint()) {
                int var15 = var1.getColor(this.world, var2, var14.getTintIndex());
                if (GameRenderer.anaglyphEnabled) {
                    var15 = TextureUtil.getAnaglyphColor(var15);
                }

                float var16 = (var15 >> 16 & 0xFF) / 255.0F;
                float var17 = (var15 >> 8 & 0xFF) / 255.0F;
                float var18 = (var15 & 0xFF) / 255.0F;
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[0] * var16,
                    BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[0] * var17,
                    BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[0] * var18,
                    4
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[1] * var16,
                    BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[1] * var17,
                    BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[1] * var18,
                    3
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[2] * var16,
                    BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[2] * var17,
                    BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[2] * var18,
                    2
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[3] * var16,
                    BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[3] * var17,
                    BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[3] * var18,
                    1
                );
            } else {
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[0],
                    BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[0],
                    BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[0],
                    4
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[1],
                    BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[1],
                    BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[1],
                    3
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[2],
                    BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[2],
                    BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[2],
                    2
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[3],
                    BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[3],
                    BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[3],
                    1
                );
            }

            var4.postPosition(var5, var7, var9);
        }
    }

    private void computeFaceShape(Block var1, int[] var2, Direction var3) {
        float var4 = 32.0F;
        float var5 = 32.0F;
        float var6 = 32.0F;
        float var7 = -32.0F;
        float var8 = -32.0F;
        float var9 = -32.0F;

        for (int var10 = 0; var10 < 4; var10++) {
            float var11 = Float.intBitsToFloat(var2[var10 * 7]);
            float var12 = Float.intBitsToFloat(var2[var10 * 7 + 1]);
            float var13 = Float.intBitsToFloat(var2[var10 * 7 + 2]);
            var4 = Math.min(var4, var11);
            var5 = Math.min(var5, var12);
            var6 = Math.min(var6, var13);
            var7 = Math.max(var7, var11);
            var8 = Math.max(var8, var12);
            var9 = Math.max(var9, var13);
        }

        this.faceShape[Direction.WEST.getId()] = var4;
        this.faceShape[Direction.EAST.getId()] = var7;
        this.faceShape[Direction.DOWN.getId()] = var5;
        this.faceShape[Direction.UP.getId()] = var8;
        this.faceShape[Direction.NORTH.getId()] = var6;
        this.faceShape[Direction.SOUTH.getId()] = var9;
        this.faceShape[Direction.WEST.getId() + Direction.values().length] = 1.0F - var4;
        this.faceShape[Direction.EAST.getId() + Direction.values().length] = 1.0F - var7;
        this.faceShape[Direction.DOWN.getId() + Direction.values().length] = 1.0F - var5;
        this.faceShape[Direction.UP.getId() + Direction.values().length] = 1.0F - var8;
        this.faceShape[Direction.NORTH.getId() + Direction.values().length] = 1.0F - var6;
        this.faceShape[Direction.SOUTH.getId() + Direction.values().length] = 1.0F - var9;
        float var14 = 1.0E-4F;
        float var15 = 0.9999F;
        switch (var3) {
            case DOWN:
                this.shapeState.set(1, var4 >= 1.0E-4F || var6 >= 1.0E-4F || var7 <= 0.9999F || var9 <= 0.9999F);
                this.shapeState.set(0, (var5 < 1.0E-4F || var1.isCube()) && var5 == var8);
                break;
            case UP:
                this.shapeState.set(1, var4 >= 1.0E-4F || var6 >= 1.0E-4F || var7 <= 0.9999F || var9 <= 0.9999F);
                this.shapeState.set(0, (var8 > 0.9999F || var1.isCube()) && var5 == var8);
                break;
            case NORTH:
                this.shapeState.set(1, var4 >= 1.0E-4F || var5 >= 1.0E-4F || var7 <= 0.9999F || var8 <= 0.9999F);
                this.shapeState.set(0, (var6 < 1.0E-4F || var1.isCube()) && var6 == var9);
                break;
            case SOUTH:
                this.shapeState.set(1, var4 >= 1.0E-4F || var5 >= 1.0E-4F || var7 <= 0.9999F || var8 <= 0.9999F);
                this.shapeState.set(0, (var9 > 0.9999F || var1.isCube()) && var6 == var9);
                break;
            case WEST:
                this.shapeState.set(1, var5 >= 1.0E-4F || var6 >= 1.0E-4F || var8 <= 0.9999F || var9 <= 0.9999F);
                this.shapeState.set(0, (var4 < 1.0E-4F || var1.isCube()) && var4 == var7);
                break;
            case EAST:
                this.shapeState.set(1, var5 >= 1.0E-4F || var6 >= 1.0E-4F || var8 <= 0.9999F || var9 <= 0.9999F);
                this.shapeState.set(0, (var7 > 0.9999F || var1.isCube()) && var4 == var7);
        }
    }

    private void tesselateFaceWithoutAmbientOcclusion(Block var1, BlockPos var2, Direction var3, int var4, boolean var5, BufferBuilder var6) {
        double var7 = var2.getX();
        double var9 = var2.getY();
        double var11 = var2.getZ();
        Block__OffsetType var13 = var1.getOffsetType();
        if (var13 != Block__OffsetType.NONE) {
            int var14 = var2.getX();
            int var15 = var2.getZ();
            long var16 = var14 * 3129871 ^ var15 * 116129781L;
            var16 = var16 * var16 * 42317861L + var16 * 11L;
            var7 += ((float)(var16 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            var11 += ((float)(var16 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
            if (var13 == Block__OffsetType.XYZ) {
                var9 += ((float)(var16 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            }
        }

        for (BakedQuad var24 : this.model.getQuads(var3)) {
            if (var5) {
                this.computeFaceShape(var1, var24.getVertices(), var24.getFace());
                var4 = this.shapeState.get(0) ? var1.getLightColor(this.world, var2.offset(var24.getFace())) : var1.getLightColor(this.world, var2);
            }

            var6.vertices(var24.getVertices());
            var6.lightColor(var4, var4, var4, var4);
            if (var24.hasTint()) {
                int var17 = var1.getColor(this.world, var2, var24.getTintIndex());
                if (GameRenderer.anaglyphEnabled) {
                    var17 = TextureUtil.getAnaglyphColor(var17);
                }

                float var18 = (var17 >> 16 & 0xFF) / 255.0F;
                float var19 = (var17 >> 8 & 0xFF) / 255.0F;
                float var20 = (var17 & 0xFF) / 255.0F;
                var6.multiplyColor(var18, var19, var20, 4);
                var6.multiplyColor(var18, var19, var20, 3);
                var6.multiplyColor(var18, var19, var20, 2);
                var6.multiplyColor(var18, var19, var20, 1);
            }

            var6.postPosition(var7, var9, var11);
        }
    }

    public void render(BakedModel var1, float var2, float var3, float var4, float var5) {
        for (Direction var9 : Direction.values()) {
            this.renderQuads(var2, var3, var4, var5, var1.getQuads(var9));
        }

        this.renderQuads(var2, var3, var4, var5, var1.getQuads(null));
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.prepare(var1);
        var1.resetShape();
        GlStateManager.rotatef(90.0F, 0.0F, 1.0F, 0.0F);
        int var4 = var1.getMetadataForRendering(var2);
        if (var4 != -1) {
            var2 = var4;
        }

        int var5 = var1.getColor(var2);
        if (GameRenderer.anaglyphEnabled) {
            var5 = TextureUtil.getAnaglyphColor(var5);
        }

        float var6 = (var5 >> 16 & 0xFF) / 255.0F;
        float var7 = (var5 >> 8 & 0xFF) / 255.0F;
        float var8 = (var5 & 0xFF) / 255.0F;
        if (!this.colored) {
            GlStateManager.color4f(var3, var3, var3, 1.0F);
        }

        this.render(this.model, var3, var6, var7, var8);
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

    public void setModel(BakedModel var1) {
        this.model = var1;
    }
}

