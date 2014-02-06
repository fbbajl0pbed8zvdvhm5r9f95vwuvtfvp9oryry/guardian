package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.DefaultVertexFormat;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.client.resource.model.BakedModel;
import net.minecraft.client.resource.model.BakedModel__Quad;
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
        int var8 = this.world.getBlockMetadata(var2);

        for (Direction var12 : Direction.values()) {
            if (this.model.getQuads(var12) != null && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.offset(var12), var12))) {
                this.ambientOcclusionFace.compute(var1, var2, var12);
                this.tesselateFaceWithAmbientOcclusion(var1, var2, this.getSprite(var1, this.world, var2, var12), var12, var3, var4, var5);
                var6 = true;
            }
        }

        this.ambientOcclusion = false;
        return var6;
    }

    @Override
    public boolean tesselateWithoutAmbientOcclusion(Block var1, BlockPos var2, float var3, float var4, float var5) {
        this.ambientOcclusion = false;
        Tesselator var6 = Tesselator.INSTANCE;
        boolean var7 = false;
        int var8 = this.world.getBlockMetadata(var2);

        for (Direction var12 : Direction.values()) {
            if (this.model.getQuads(var12) != null) {
                BlockPos var13 = var2.offset(var12);
                if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var13, var12)) {
                    int var14 = var1.getLightColor(this.world, var13);
                    this.tesselateFaceWithoutAmbientOcclusion(var1, var2, this.getSprite(var1, this.world, var2, var12), var12, var3, var4, var5, var14);
                    var7 = true;
                }
            }
        }

        if (this.model.getQuads(null) != null) {
            int var15 = var1.getLightColor(this.world, var2);
            this.tesselateFaceWithoutAmbientOcclusion(var1, var2, null, null, var3, var4, var5, var15);
        }

        return var7;
    }

    private int tesselateFaceWithAmbientOcclusion(Block var1, BlockPos var2, Sprite var3, Direction var4, float var5, float var6, float var7) {
        Tesselator var8 = Tesselator.INSTANCE;
        if (this.hasForcedSprite()) {
            var3 = this.forcedSprite;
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

        BakedModel__Quad[] var20 = this.model.getQuads(var4);

        for (int var21 = 0; var21 < var20.length; var21++) {
            Sprite var22 = var3;
            if (var22 == null) {
                var22 = this.getSprite(var1, this.world, var2, var20[var21].getNormal());
            } else if (var20[var21].m_11858252() && fancyGraphics && !this.hasForcedSprite()) {
                var22 = var1.getModelSprite(this.world, var2, var20[var21].getNormal());
            } else if (var20[var21].m_11858252() && !fancyGraphics) {
                continue;
            }

            if (var22 != null) {
                var8.vertices(var20[var21].m_57809181());
                var8.position(this.vertex1Brightness, this.vertex2Brightness, this.vertex3Brightness, this.vertex4Brightness);
                if (var20[var21].hasTint()) {
                    var8.multiplyColor(this.vertex1R * var5, this.vertex1G * var6, this.vertex1B * var7, 4);
                    var8.multiplyColor(this.vertex2R * var5, this.vertex2G * var6, this.vertex2B * var7, 3);
                    var8.multiplyColor(this.vertex3R * var5, this.vertex3G * var6, this.vertex3B * var7, 2);
                    var8.multiplyColor(this.vertex4R * var5, this.vertex4G * var6, this.vertex4B * var7, 1);
                } else {
                    var8.multiplyColor(this.vertex1R, this.vertex1G, this.vertex1B, 4);
                    var8.multiplyColor(this.vertex2R, this.vertex2G, this.vertex2B, 3);
                    var8.multiplyColor(this.vertex3R, this.vertex3G, this.vertex3B, 2);
                    var8.multiplyColor(this.vertex4R, this.vertex4G, this.vertex4B, 1);
                }

                var8.postPosition(var9, var11, var13);
                var8.texture(var22);
            }
        }

        return var20.length;
    }

    private void tesselateFaceWithoutAmbientOcclusion(Block var1, BlockPos var2, Sprite var3, Direction var4, float var5, float var6, float var7, int var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.hasForcedSprite()) {
            var3 = this.forcedSprite;
        }

        double var10 = var2.getX();
        double var12 = var2.getY();
        double var14 = var2.getZ();
        if (this.model.isOffset()) {
            int var16 = var2.getX();
            int var17 = var2.getY();
            int var18 = var2.getZ();
            long var19 = var16 * 3129871 ^ var18 * 116129781L ^ var17;
            var19 = var19 * var19 * 42317861L + var19 * 11L;
            if (this.model.isOffsetX()) {
                var10 += ((float)(var19 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            }

            if (this.model.isOffsetY()) {
                var12 += ((float)(var19 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            }

            if (this.model.isOffsetZ()) {
                var14 += ((float)(var19 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
            }
        }

        BakedModel__Quad[] var21 = this.model.getQuads(var4);

        for (int var22 = 0; var22 < var21.length; var22++) {
            Sprite var23 = var3;
            if (var23 == null) {
                var23 = this.getSprite(var1, this.world, var2, var21[var22].getNormal());
            } else if (var21[var22].m_11858252() && fancyGraphics && !this.hasForcedSprite()) {
                var23 = var1.getModelSprite(this.world, var2, var21[var22].getNormal());
            } else if (var21[var22].m_11858252() && !fancyGraphics) {
                continue;
            }

            if (var23 != null) {
                var9.vertices(var21[var22].m_57809181());
                var9.position(var8, var8, var8, var8);
                if (var21[var22].hasTint()) {
                    var9.multiplyColor(var5, var6, var7, 4);
                    var9.multiplyColor(var5, var6, var7, 3);
                    var9.multiplyColor(var5, var6, var7, 2);
                    var9.multiplyColor(var5, var6, var7, 1);
                } else {
                    float var25 = var21[var22].m_13911788();
                    var9.multiplyColor(var25, var25, var25, 4);
                    var9.multiplyColor(var25, var25, var25, 3);
                    var9.multiplyColor(var25, var25, var25, 2);
                    var9.multiplyColor(var25, var25, var25, 1);
                }

                var9.postPosition(var10, var12, var14);
                var9.texture(var23);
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
        int var5 = var1.getMetadataForRendering();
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

        for (int var16 = 0; var16 < Direction.values().length + 1; var16++) {
            BakedModel__Quad[] var17 = this.model.getQuads(var16);

            for (int var18 = 0; var18 < var17.length; var18++) {
                Direction var13 = var17[var18].getNormal();
                Sprite var14 = this.getSprite(var1, var13, var2);
                if (!var17[var18].m_11858252()) {
                    var4.begin();
                    var4.format(DefaultVertexFormat.BLOCK_NORMALS);
                    var4.vertices(var17[var18].m_74111210());
                    if (var17[var18].hasTint()) {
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

                    var4.texture(var14);
                    if (var13 != null) {
                        Vec3i var15 = var13.getNormal();
                        var4.postNormal(var15.getX(), var15.getY(), var15.getZ());
                    }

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

