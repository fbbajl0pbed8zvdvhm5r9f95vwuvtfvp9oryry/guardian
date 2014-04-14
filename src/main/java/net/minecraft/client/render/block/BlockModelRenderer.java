package net.minecraft.client.render.block;

import java.util.BitSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.texture.Sprite;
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
    private BakedModel model;
    private BitSet shapeState = new BitSet(2);
    private final BlockModelRenderer__AmbientOcclusionFace ambientOcclusionFace = new BlockModelRenderer__AmbientOcclusionFace(this);

    @Override
    public boolean tesselateBlock(Block var1, BlockPos var2) {
        int var3 = var1.getColor(this.world, var2);
        float var4 = (var3 >> 16 & 0xFF) / 255.0F;
        float var5 = (var3 >> 8 & 0xFF) / 255.0F;
        float var6 = (var3 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var7 = (var4 * 30.0F + var5 * 59.0F + var6 * 11.0F) / 100.0F;
            float var8 = (var4 * 30.0F + var5 * 70.0F) / 100.0F;
            float var9 = (var4 * 30.0F + var6 * 70.0F) / 100.0F;
            var4 = var7;
            var5 = var8;
            var6 = var9;
        }

        boolean var12 = Minecraft.isAmbientOcclusionEnabled() && var1.getLight() == 0 && this.model.useAmbientOcclusion();

        try {
            return var12
                ? this.tesselateWithAmbientOcclusion(var1, var2, var4, var5, var6)
                : this.tesselateWithoutAmbientOcclusion(var1, var2, var4, var5, var6);
        } catch (Throwable var11) {
            CrashReport var13 = CrashReport.of(var11, "Tesselating block model");
            CrashReportCategory var10 = var13.addCategory("Block model being tesselated");
            CrashReportCategory.addBlockDetails(var10, var2, var1);
            var10.add("Using AO", var12);
            var10.add("Model", new BlockModelRenderer__01773578(this));
            throw new CrashException(var13);
        }
    }

    public boolean tesselateWithAmbientOcclusion(Block var1, BlockPos var2, float var3, float var4, float var5) {
        this.ambientOcclusion = true;
        boolean var6 = false;
        Tesselator var7 = Tesselator.INSTANCE;
        var7.brightness(983055);

        for (Direction var11 : Direction.values()) {
            if (this.model.getQuads(var11).size() != 0 && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.offset(var11), var11))) {
                this.tesselateFaceWithAmbientOcclusion(var1, var2, var11, var3, var4, var5);
                var6 = true;
            }
        }

        if (this.model.getQuads(null).size() > 0) {
            this.tesselateFaceWithAmbientOcclusion(var1, var2, null, var3, var4, var5);
            var6 = true;
        }

        this.ambientOcclusion = false;
        return var6;
    }

    @Override
    public boolean tesselateWithoutAmbientOcclusion(Block var1, BlockPos var2, float var3, float var4, float var5) {
        this.ambientOcclusion = false;
        boolean var6 = false;

        for (Direction var10 : Direction.values()) {
            if (this.model.getQuads(var10).size() != 0) {
                BlockPos var11 = var2.offset(var10);
                if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var11, var10)) {
                    int var12 = var1.getLightColor(this.world, var11);
                    this.tesselateFaceWithoutAmbientOcclusion(var1, var2, var10, var3, var4, var5, var12, false);
                    var6 = true;
                }
            }
        }

        if (this.model.getQuads(null).size() > 0) {
            this.tesselateFaceWithoutAmbientOcclusion(var1, var2, null, var3, var4, var5, -1, true);
            var6 = true;
        }

        return var6;
    }

    private void tesselateFaceWithAmbientOcclusion(Block var1, BlockPos var2, Direction var3, float var4, float var5, float var6) {
        Tesselator var7 = Tesselator.INSTANCE;
        Sprite var8 = null;
        if (this.hasForcedSprite()) {
            var8 = this.forcedSprite;
        }

        double var9 = var2.getX();
        double var11 = var2.getY();
        double var13 = var2.getZ();
        if (this.model.isOffset()) {
            int var15 = var2.getX();
            int var16 = var2.getY();
            int var17 = var2.getZ();
            long var18 = var15 * 3129871 ^ var17 * 116129781L ^ var16;
            var18 = var18 * var18 * 42317861L + var18 * 11L;
            if (this.model.isOffsetX()) {
                var9 += ((float)(var18 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            }

            if (this.model.isOffsetY()) {
                var11 += ((float)(var18 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            }

            if (this.model.isOffsetZ()) {
                var13 += ((float)(var18 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
            }
        }

        for (BakedQuad var22 : this.model.getQuads(var3)) {
            Sprite var24 = var8;
            if (var22.isOverlay() && fancyGraphics && !this.hasForcedSprite()) {
                var24 = var1.getModelSprite(this.world, var2, var22.getNormal());
            } else {
                if (var22.isOverlay() && !fancyGraphics) {
                    continue;
                }

                if (var24 == null) {
                    var24 = this.getSprite(var1, this.world, var2, var22.getNormal());
                }
            }

            this.computeFaceShape(var1, var22.getVertices(), var22.getFace());
            this.ambientOcclusionFace.compute(var1, var2, var22.getFace());
            if (var24 != null) {
                var7.vertices(var22.getVertices());
                var7.position(
                    BlockModelRenderer__AmbientOcclusionFace.m_94429572(this.ambientOcclusionFace)[0],
                    BlockModelRenderer__AmbientOcclusionFace.m_94429572(this.ambientOcclusionFace)[1],
                    BlockModelRenderer__AmbientOcclusionFace.m_94429572(this.ambientOcclusionFace)[2],
                    BlockModelRenderer__AmbientOcclusionFace.m_94429572(this.ambientOcclusionFace)[3]
                );
                if (var22.hasTint()) {
                    var7.multiplyColor(
                        BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[0] * var4,
                        BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[0] * var5,
                        BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[0] * var6,
                        4
                    );
                    var7.multiplyColor(
                        BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[1] * var4,
                        BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[1] * var5,
                        BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[1] * var6,
                        3
                    );
                    var7.multiplyColor(
                        BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[2] * var4,
                        BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[2] * var5,
                        BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[2] * var6,
                        2
                    );
                    var7.multiplyColor(
                        BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[3] * var4,
                        BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[3] * var5,
                        BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[3] * var6,
                        1
                    );
                } else {
                    var7.multiplyColor(
                        BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[0],
                        BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[0],
                        BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[0],
                        4
                    );
                    var7.multiplyColor(
                        BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[1],
                        BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[1],
                        BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[1],
                        3
                    );
                    var7.multiplyColor(
                        BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[2],
                        BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[2],
                        BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[2],
                        2
                    );
                    var7.multiplyColor(
                        BlockModelRenderer__AmbientOcclusionFace.m_34117213(this.ambientOcclusionFace)[3],
                        BlockModelRenderer__AmbientOcclusionFace.m_35158049(this.ambientOcclusionFace)[3],
                        BlockModelRenderer__AmbientOcclusionFace.m_46870125(this.ambientOcclusionFace)[3],
                        1
                    );
                }

                var7.postPosition(var9, var11, var13);
                var7.texture(var24);
            }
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
        float var15 = 15.9999F;
        switch (var3) {
            case DOWN:
                this.shapeState.set(1, var4 >= 1.0E-4F || var6 >= 1.0E-4F || var7 <= 15.9999F || var9 <= 15.9999F);
                this.shapeState.set(0, var5 < 1.0E-4F || var1.isCube());
                break;
            case UP:
                this.shapeState.set(1, var4 >= 1.0E-4F || var6 >= 1.0E-4F || var7 <= 15.9999F || var9 <= 15.9999F);
                this.shapeState.set(0, var8 > 15.9999F || var1.isCube());
                break;
            case NORTH:
                this.shapeState.set(1, var4 >= 1.0E-4F || var5 >= 1.0E-4F || var7 <= 15.9999F || var8 <= 15.9999F);
                this.shapeState.set(0, var6 < 1.0E-4F || var1.isCube());
                break;
            case SOUTH:
                this.shapeState.set(1, var4 >= 1.0E-4F || var5 >= 1.0E-4F || var7 <= 15.9999F || var8 <= 15.9999F);
                this.shapeState.set(0, var8 > 15.9999F || var1.isCube());
                break;
            case WEST:
                this.shapeState.set(1, var5 >= 1.0E-4F || var6 >= 1.0E-4F || var8 <= 15.9999F || var9 <= 15.9999F);
                this.shapeState.set(0, var4 < 1.0E-4F || var1.isCube());
                break;
            case EAST:
                this.shapeState.set(1, var5 >= 1.0E-4F || var6 >= 1.0E-4F || var8 <= 15.9999F || var9 <= 15.9999F);
                this.shapeState.set(0, var6 > 15.9999F || var1.isCube());
        }
    }

    private void tesselateFaceWithoutAmbientOcclusion(Block var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, boolean var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        Sprite var10 = null;
        if (this.hasForcedSprite()) {
            var10 = this.forcedSprite;
        }

        double var11 = var2.getX();
        double var13 = var2.getY();
        double var15 = var2.getZ();
        if (this.model.isOffset()) {
            int var17 = var2.getX();
            int var18 = var2.getY();
            int var19 = var2.getZ();
            long var20 = var17 * 3129871 ^ var19 * 116129781L ^ var18;
            var20 = var20 * var20 * 42317861L + var20 * 11L;
            if (this.model.isOffsetX()) {
                var11 += ((float)(var20 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            }

            if (this.model.isOffsetY()) {
                var13 += ((float)(var20 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            }

            if (this.model.isOffsetZ()) {
                var15 += ((float)(var20 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
            }
        }

        for (BakedQuad var24 : this.model.getQuads(var3)) {
            Sprite var26 = var10;
            if (var24.isOverlay() && fancyGraphics && !this.hasForcedSprite()) {
                var26 = var1.getModelSprite(this.world, var2, var24.getNormal());
            } else {
                if (var24.isOverlay() && !fancyGraphics) {
                    continue;
                }

                if (var26 == null) {
                    var26 = this.getSprite(var1, this.world, var2, var24.getNormal());
                }
            }

            if (var26 != null) {
                if (var8) {
                    this.computeFaceShape(var1, var24.getVertices(), var24.getFace());
                    var7 = this.shapeState.get(0) ? var1.getLightColor(this.world, var2.offset(var24.getFace())) : var1.getLightColor(this.world, var2);
                }

                var9.vertices(var24.getVertices());
                var9.position(var7, var7, var7, var7);
                if (var24.hasTint()) {
                    var9.multiplyColor(var4, var5, var6, 4);
                    var9.multiplyColor(var4, var5, var6, 3);
                    var9.multiplyColor(var4, var5, var6, 2);
                    var9.multiplyColor(var4, var5, var6, 1);
                }

                var9.postPosition(var11, var13, var15);
                var9.texture(var26);
            }
        }
    }

    @Override
    public void tesselateAsItem(Block var1, int var2, float var3) {
        this.prepare(var1);
        Tesselator var4 = Tesselator.INSTANCE;
        var1.resetShape();
        GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        int var5 = var1.getMetadataForRendering(var2);
        if (var5 != -1) {
            var2 = var5;
        }

        int var6 = var1.getColor(var2);
        float var7 = (var6 >> 16 & 0xFF) / 255.0F;
        float var8 = (var6 >> 8 & 0xFF) / 255.0F;
        float var9 = (var6 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var10 = (var7 * 30.0F + var8 * 59.0F + var9 * 11.0F) / 100.0F;
            float var11 = (var7 * 30.0F + var8 * 70.0F) / 100.0F;
            float var12 = (var7 * 30.0F + var9 * 70.0F) / 100.0F;
            var7 = var10;
            var8 = var11;
            var9 = var12;
        }

        GL11.glColor4f(var3, var3, var3, 1.0F);

        for (int var17 = 0; var17 < Direction.values().length + 1; var17++) {
            for (BakedQuad var13 : this.model.getQuads(var17)) {
                Direction var14 = var13.getNormal();
                Sprite var15 = this.getSprite(var1, var14, var2);
                if (!var13.isOverlay()) {
                    var4.begin();
                    var4.format(DefaultVertexFormat.BLOCK_NORMALS);
                    var4.vertices(var13.getVertices());
                    if (var13.hasTint()) {
                        var4.setColor(var7 * var3, var8 * var3, var9 * var3, 1, 4);
                        var4.setColor(var7 * var3, var8 * var3, var9 * var3, 1, 3);
                        var4.setColor(var7 * var3, var8 * var3, var9 * var3, 1, 2);
                        var4.setColor(var7 * var3, var8 * var3, var9 * var3, 1, 1);
                    } else {
                        var4.setColor(var3, var3, var3, 1, 4);
                        var4.setColor(var3, var3, var3, 1, 3);
                        var4.setColor(var3, var3, var3, 1, 2);
                        var4.setColor(var3, var3, var3, 1, 1);
                    }

                    var4.texture(var15);
                    Vec3i var16 = var14.getNormal();
                    var4.postNormal(var16.getX(), var16.getY(), var16.getZ());
                    var4.end();
                }
            }
        }

        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
    }

    public void setModel(BakedModel var1) {
        this.model = var1;
    }
}

