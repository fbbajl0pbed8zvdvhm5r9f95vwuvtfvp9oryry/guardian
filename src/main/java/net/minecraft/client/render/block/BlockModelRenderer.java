package net.minecraft.client.render.block;

import java.util.BitSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.texture.TextureUtil;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BakedQuad;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3i;
import org.lwjgl.opengl.GL11;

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
    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateBlock(var1, var2);
    }

    @Override
    public boolean tesselateBlock(Block var1, BlockPos var2) {
        boolean var3 = Minecraft.isAmbientOcclusionEnabled() && var1.getLight() == 0 && this.model.useAmbientOcclusion();

        try {
            return var3 ? this.tesselateWithAmbientOcclusion(var1, var2) : this.tesselateWithoutAmbientOcclusion(var1, var2);
        } catch (Throwable var7) {
            CrashReport var5 = CrashReport.of(var7, "Tesselating block model");
            CrashReportCategory var6 = var5.addCategory("Block model being tesselated");
            CrashReportCategory.addBlockDetails(var6, var2, var1);
            var6.add("Using AO", var3);
            throw new CrashException(var5);
        }
    }

    public boolean tesselateWithAmbientOcclusion(Block var1, BlockPos var2) {
        this.ambientOcclusion = true;
        boolean var3 = false;
        Tesselator var4 = Tesselator.INSTANCE;
        var4.brightness(983055);

        for (Direction var8 : Direction.values()) {
            if (!this.model.getQuads(var8).isEmpty()) {
                BlockPos var9 = var2.offset(var8);
                if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var9, var8)) {
                    this.tesselateFaceWithAmbientOcclusion(var1, var2, var8);
                    var3 = true;
                }
            }
        }

        if (this.model.getQuads(null).size() > 0) {
            this.tesselateFaceWithAmbientOcclusion(var1, var2, null);
            var3 = true;
        }

        this.ambientOcclusion = false;
        return var3;
    }

    public boolean tesselateWithoutAmbientOcclusion(Block var1, BlockPos var2) {
        this.ambientOcclusion = false;
        boolean var3 = false;

        for (Direction var7 : Direction.values()) {
            if (!this.model.getQuads(var7).isEmpty()) {
                BlockPos var8 = var2.offset(var7);
                if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var8, var7)) {
                    int var9 = var1.getLightColor(this.world, var8);
                    this.tesselateFaceWithoutAmbientOcclusion(var1, var2, var7, var9, false);
                    var3 = true;
                }
            }
        }

        if (this.model.getQuads(null).size() > 0) {
            this.tesselateFaceWithoutAmbientOcclusion(var1, var2, null, -1, true);
            var3 = true;
        }

        return var3;
    }

    private void tesselateFaceWithAmbientOcclusion(Block var1, BlockPos var2, Direction var3) {
        Tesselator var4 = Tesselator.INSTANCE;
        double var5 = var2.getX();
        double var7 = var2.getY();
        double var9 = var2.getZ();
        if (this.model.isOffset()) {
            int var11 = var2.getX();
            int var12 = var2.getZ();
            long var13 = var11 * 3129871 ^ var12 * 116129781L;
            var13 = var13 * var13 * 42317861L + var13 * 11L;
            if (this.model.isOffsetX()) {
                var5 += ((float)(var13 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            }

            if (this.model.isOffsetY()) {
                var7 += ((float)(var13 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            }

            if (this.model.isOffsetZ()) {
                var9 += ((float)(var13 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
            }
        }

        for (BakedQuad var21 : this.model.getQuads(var3)) {
            this.computeFaceShape(var1, var21.getVertices(), var21.getFace());
            this.ambientOcclusionFace.compute(var1, var2, var21.getFace());
            var4.vertices(var21.getVertices());
            var4.position(
                BlockModelRenderer__AmbientOcclusionFace.m_94429572(this.ambientOcclusionFace)[0],
                BlockModelRenderer__AmbientOcclusionFace.m_94429572(this.ambientOcclusionFace)[1],
                BlockModelRenderer__AmbientOcclusionFace.m_94429572(this.ambientOcclusionFace)[2],
                BlockModelRenderer__AmbientOcclusionFace.m_94429572(this.ambientOcclusionFace)[3]
            );
            if (var21.hasTint()) {
                int var14 = var1.getColor(this.world, var2, var21.getTintIndex());
                if (GameRenderer.anaglyphEnabled) {
                    var14 = TextureUtil.getAnaglyphColor(var14);
                }

                float var15 = (var14 >> 16 & 0xFF) / 255.0F;
                float var16 = (var14 >> 8 & 0xFF) / 255.0F;
                float var17 = (var14 & 0xFF) / 255.0F;
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[0] * var15,
                    BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[0] * var16,
                    BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[0] * var17,
                    4
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[1] * var15,
                    BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[1] * var16,
                    BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[1] * var17,
                    3
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[2] * var15,
                    BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[2] * var16,
                    BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[2] * var17,
                    2
                );
                var4.multiplyColor(
                    BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[3] * var15,
                    BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[3] * var16,
                    BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[3] * var17,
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

    private void tesselateFaceWithoutAmbientOcclusion(Block var1, BlockPos var2, Direction var3, int var4, boolean var5) {
        Tesselator var6 = Tesselator.INSTANCE;
        double var7 = var2.getX();
        double var9 = var2.getY();
        double var11 = var2.getZ();
        if (this.model.isOffset()) {
            int var13 = var2.getX();
            int var14 = var2.getZ();
            long var15 = var13 * 3129871 ^ var14 * 116129781L;
            var15 = var15 * var15 * 42317861L + var15 * 11L;
            if (this.model.isOffsetX()) {
                var7 += ((float)(var15 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            }

            if (this.model.isOffsetY()) {
                var9 += ((float)(var15 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            }

            if (this.model.isOffsetZ()) {
                var11 += ((float)(var15 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
            }
        }

        for (BakedQuad var23 : this.model.getQuads(var3)) {
            if (var5) {
                this.computeFaceShape(var1, var23.getVertices(), var23.getFace());
                var4 = this.shapeState.get(0) ? var1.getLightColor(this.world, var2.offset(var23.getFace())) : var1.getLightColor(this.world, var2);
            }

            var6.vertices(var23.getVertices());
            var6.position(var4, var4, var4, var4);
            if (var23.hasTint()) {
                int var16 = var1.getColor(this.world, var2, var23.getTintIndex());
                if (GameRenderer.anaglyphEnabled) {
                    var16 = TextureUtil.getAnaglyphColor(var16);
                }

                float var17 = (var16 >> 16 & 0xFF) / 255.0F;
                float var18 = (var16 >> 8 & 0xFF) / 255.0F;
                float var19 = (var16 & 0xFF) / 255.0F;
                var6.multiplyColor(var17, var18, var19, 4);
                var6.multiplyColor(var17, var18, var19, 3);
                var6.multiplyColor(var17, var18, var19, 2);
                var6.multiplyColor(var17, var18, var19, 1);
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
        GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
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
            GL11.glColor4f(var3, var3, var3, 1.0F);
        }

        this.render(this.model, var3, var6, var7, var8);
    }

    private void renderQuads(float var1, float var2, float var3, float var4, List var5) {
        Tesselator var6 = Tesselator.INSTANCE;

        for (BakedQuad var8 : var5) {
            var6.begin();
            var6.format(DefaultVertexFormat.BLOCK_NORMALS);
            var6.vertices(var8.getVertices());
            if (var8.hasTint()) {
                var6.setColor(var2 * var1, var3 * var1, var4 * var1, 1.0F, 4);
                var6.setColor(var2 * var1, var3 * var1, var4 * var1, 1.0F, 3);
                var6.setColor(var2 * var1, var3 * var1, var4 * var1, 1.0F, 2);
                var6.setColor(var2 * var1, var3 * var1, var4 * var1, 1.0F, 1);
            } else {
                var6.setColor(var1, var1, var1, 1.0F, 4);
                var6.setColor(var1, var1, var1, 1.0F, 3);
                var6.setColor(var1, var1, var1, 1.0F, 2);
                var6.setColor(var1, var1, var1, 1.0F, 1);
            }

            Vec3i var9 = var8.getFace().getNormal();
            var6.postNormal(var9.getX(), var9.getY(), var9.getZ());
            var6.end();
        }
    }

    public void setModel(BakedModel var1) {
        this.model = var1;
    }
}

