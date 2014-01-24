package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BlockRenderer {
    public WorldView world;
    protected Sprite forcedSprite;
    protected boolean renderFlipped;
    protected boolean f_45954551;
    protected boolean renderFaceAlways;
    public static boolean fancyGraphics = true;
    public boolean updateColor = true;
    private boolean flipDepth = false;
    protected double minX;
    protected double maxX;
    protected double minY;
    protected double maxY;
    protected double minZ;
    protected double maxZ;
    private boolean inItemFrame;
    private boolean maxAmbientOcclusion;
    private final Minecraft minecraft;
    private boolean ambientOcclusion;
    private int vertex1Brightness;
    private int vertex2Brightness;
    private int vertex3Brightness;
    private int vertex4Brightness;
    private float vertex1R;
    private float vertex2R;
    private float vertex3R;
    private float vertex4R;
    private float vertex1G;
    private float vertex2G;
    private float vertex3G;
    private float vertex4G;
    private float vertex1B;
    private float vertex2B;
    private float vertex3B;
    private float vertex4B;
    protected int northFaceRotation;
    protected int southFaceRotation;
    protected int westFaceRotation;
    protected int eastFaceRotation;
    protected int topFaceRotation;
    protected int bottomFaceRotation;

    public BlockRenderer(WorldView var1) {
        this.world = var1;
        this.f_45954551 = false;
        this.renderFlipped = false;
        this.minecraft = Minecraft.getInstance();
    }

    public BlockRenderer() {
        this.minecraft = Minecraft.getInstance();
    }

    public void setWorld(WorldView var1) {
        this.world = var1;
    }

    public void setForcedSprite(Sprite var1) {
        this.forcedSprite = var1;
    }

    public void clearForcedSprite() {
        this.forcedSprite = null;
    }

    public boolean hasForcedSprite() {
        return this.forcedSprite != null;
    }

    public void prepare(double var1, double var3, double var5, double var7, double var9, double var11) {
        if (!this.inItemFrame) {
            this.minX = var1;
            this.maxX = var7;
            this.minY = var3;
            this.maxY = var9;
            this.minZ = var5;
            this.maxZ = var11;
            this.maxAmbientOcclusion = this.minecraft.options.ambientOcclusion >= 2
                && (this.minX > 0.0 || this.maxX < 1.0 || this.minY > 0.0 || this.maxY < 1.0 || this.minZ > 0.0 || this.maxZ < 1.0);
        }
    }

    public void prepare(Block var1) {
        if (!this.inItemFrame) {
            this.minX = var1.getMinX();
            this.maxX = var1.getMaxX();
            this.minY = var1.getMinY();
            this.maxY = var1.getMaxY();
            this.minZ = var1.getMinZ();
            this.maxZ = var1.getMaxZ();
            this.maxAmbientOcclusion = this.minecraft.options.ambientOcclusion >= 2
                && (this.minX > 0.0 || this.maxX < 1.0 || this.minY > 0.0 || this.maxY < 1.0 || this.minZ > 0.0 || this.maxZ < 1.0);
        }
    }

    public void prepareItemFrame(double var1, double var3, double var5, double var7, double var9, double var11) {
        this.minX = var1;
        this.maxX = var7;
        this.minY = var3;
        this.maxY = var9;
        this.minZ = var5;
        this.maxZ = var11;
        this.inItemFrame = true;
        this.maxAmbientOcclusion = this.minecraft.options.ambientOcclusion >= 2
            && (this.minX > 0.0 || this.maxX < 1.0 || this.minY > 0.0 || this.maxY < 1.0 || this.minZ > 0.0 || this.maxZ < 1.0);
    }

    public void clearInItemFrame() {
        this.inItemFrame = false;
    }

    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        var1.updateShape(this.world, var2);
        this.prepare(var1);
        return this.tesselateBlock(var1, var2);
    }

    public void tesselateTorch(Block var1, double var2, double var4, double var6, double var8, double var10, int var12) {
        Tesselator var13 = Tesselator.INSTANCE;
        Sprite var14 = this.getSprite(var1, Direction.DOWN, var12);
        if (this.hasForcedSprite()) {
            var14 = this.forcedSprite;
        }

        double var15 = var14.getUMin();
        double var17 = var14.getVMin();
        double var19 = var14.getUMax();
        double var21 = var14.getVMax();
        double var23 = var14.getU(7.0);
        double var25 = var14.getV(6.0);
        double var27 = var14.getU(9.0);
        double var29 = var14.getV(8.0);
        double var31 = var14.getU(7.0);
        double var33 = var14.getV(13.0);
        double var35 = var14.getU(9.0);
        double var37 = var14.getV(15.0);
        var2 += 0.5;
        var6 += 0.5;
        double var39 = var2 - 0.5;
        double var41 = var2 + 0.5;
        double var43 = var6 - 0.5;
        double var45 = var6 + 0.5;
        double var47 = 0.0625;
        double var49 = 0.625;
        var13.vertex(var2 + var8 * (1.0 - var49) - var47, var4 + var49, var6 + var10 * (1.0 - var49) - var47, var23, var25);
        var13.vertex(var2 + var8 * (1.0 - var49) - var47, var4 + var49, var6 + var10 * (1.0 - var49) + var47, var23, var29);
        var13.vertex(var2 + var8 * (1.0 - var49) + var47, var4 + var49, var6 + var10 * (1.0 - var49) + var47, var27, var29);
        var13.vertex(var2 + var8 * (1.0 - var49) + var47, var4 + var49, var6 + var10 * (1.0 - var49) - var47, var27, var25);
        var13.vertex(var2 + var47 + var8, var4, var6 - var47 + var10, var35, var33);
        var13.vertex(var2 + var47 + var8, var4, var6 + var47 + var10, var35, var37);
        var13.vertex(var2 - var47 + var8, var4, var6 + var47 + var10, var31, var37);
        var13.vertex(var2 - var47 + var8, var4, var6 - var47 + var10, var31, var33);
        var13.vertex(var2 - var47, var4 + 1.0, var43, var15, var17);
        var13.vertex(var2 - var47 + var8, var4 + 0.0, var43 + var10, var15, var21);
        var13.vertex(var2 - var47 + var8, var4 + 0.0, var45 + var10, var19, var21);
        var13.vertex(var2 - var47, var4 + 1.0, var45, var19, var17);
        var13.vertex(var2 + var47, var4 + 1.0, var45, var15, var17);
        var13.vertex(var2 + var8 + var47, var4 + 0.0, var45 + var10, var15, var21);
        var13.vertex(var2 + var8 + var47, var4 + 0.0, var43 + var10, var19, var21);
        var13.vertex(var2 + var47, var4 + 1.0, var43, var19, var17);
        var13.vertex(var39, var4 + 1.0, var6 + var47, var15, var17);
        var13.vertex(var39 + var8, var4 + 0.0, var6 + var47 + var10, var15, var21);
        var13.vertex(var41 + var8, var4 + 0.0, var6 + var47 + var10, var19, var21);
        var13.vertex(var41, var4 + 1.0, var6 + var47, var19, var17);
        var13.vertex(var41, var4 + 1.0, var6 - var47, var15, var17);
        var13.vertex(var41 + var8, var4 + 0.0, var6 - var47 + var10, var15, var21);
        var13.vertex(var39 + var8, var4 + 0.0, var6 - var47 + var10, var19, var21);
        var13.vertex(var39, var4 + 1.0, var6 - var47, var19, var17);
    }

    public void tesselateCross(Sprite var1, double var2, double var4, double var6, float var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.hasForcedSprite()) {
            var1 = this.forcedSprite;
        }

        double var10 = var1.getUMin();
        double var12 = var1.getVMin();
        double var14 = var1.getUMax();
        double var16 = var1.getVMax();
        double var18 = 0.45 * var8;
        double var20 = var2 + 0.5 - var18;
        double var22 = var2 + 0.5 + var18;
        double var24 = var6 + 0.5 - var18;
        double var26 = var6 + 0.5 + var18;
        var9.vertex(var20, var4 + var8, var24, var10, var12);
        var9.vertex(var20, var4 + 0.0, var24, var10, var16);
        var9.vertex(var22, var4 + 0.0, var26, var14, var16);
        var9.vertex(var22, var4 + var8, var26, var14, var12);
        var9.vertex(var22, var4 + var8, var26, var10, var12);
        var9.vertex(var22, var4 + 0.0, var26, var10, var16);
        var9.vertex(var20, var4 + 0.0, var24, var14, var16);
        var9.vertex(var20, var4 + var8, var24, var14, var12);
        var9.vertex(var20, var4 + var8, var26, var10, var12);
        var9.vertex(var20, var4 + 0.0, var26, var10, var16);
        var9.vertex(var22, var4 + 0.0, var24, var14, var16);
        var9.vertex(var22, var4 + var8, var24, var14, var12);
        var9.vertex(var22, var4 + var8, var24, var10, var12);
        var9.vertex(var22, var4 + 0.0, var24, var10, var16);
        var9.vertex(var20, var4 + 0.0, var26, var14, var16);
        var9.vertex(var20, var4 + var8, var26, var14, var12);
    }

    public void tesselateFallingBlock(Block var1, World var2, BlockPos var3, int var4) {
        float var5 = 0.5F;
        float var6 = 1.0F;
        float var7 = 0.8F;
        float var8 = 0.6F;
        Tesselator var9 = Tesselator.INSTANCE;
        var9.begin();
        var9.brightness(var1.getLightColor(var2, var3));
        var9.color(var5, var5, var5);
        this.tesselateBottomFace(var1, -0.5, -0.5, -0.5, this.getSprite(var1, Direction.DOWN, var4));
        var9.color(var6, var6, var6);
        this.tesselateTopFace(var1, -0.5, -0.5, -0.5, this.getSprite(var1, Direction.UP, var4));
        var9.color(var7, var7, var7);
        this.tesselateNorthFace(var1, -0.5, -0.5, -0.5, this.getSprite(var1, Direction.NORTH, var4));
        var9.color(var7, var7, var7);
        this.tesselateSouthFace(var1, -0.5, -0.5, -0.5, this.getSprite(var1, Direction.SOUTH, var4));
        var9.color(var8, var8, var8);
        this.tesselateWestFace(var1, -0.5, -0.5, -0.5, this.getSprite(var1, Direction.WEST, var4));
        var9.color(var8, var8, var8);
        this.tesselateEastFace(var1, -0.5, -0.5, -0.5, this.getSprite(var1, Direction.EAST, var4));
        var9.end();
    }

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

        if (!Minecraft.isAmbientOcclusionEnabled() || var1.getLight() != 0) {
            return this.tesselateWithoutAmbientOcclusion(var1, var2, var4, var5, var6);
        } else {
            return this.maxAmbientOcclusion
                ? this.tesselateWithMaxAmbientOcclusion(var1, var2, var4, var5, var6)
                : this.tesselateWithMinAmbientOcclusion(var1, var2, var4, var5, var6);
        }
    }

    public boolean tesselateWithMinAmbientOcclusion(Block var1, BlockPos var2, float var3, float var4, float var5) {
        this.ambientOcclusion = true;
        boolean var6 = false;
        float var7 = 0.0F;
        float var8 = 0.0F;
        float var9 = 0.0F;
        float var10 = 0.0F;
        boolean var11 = true;
        int var12 = var1.getLightColor(this.world, var2);
        Tesselator var13 = Tesselator.INSTANCE;
        var13.brightness(983055);
        if (this.hasForcedSprite()) {
            var11 = false;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.down(), Direction.DOWN)) {
            BlockPos var14 = var2;
            if (this.minY <= 0.0) {
                var14 = var14.down();
            }

            BlockPos var15 = var14.west();
            BlockPos var16 = var14.east();
            BlockPos var17 = var14.north();
            BlockPos var18 = var14.south();
            int var19 = var1.getLightColor(this.world, var15);
            int var20 = var1.getLightColor(this.world, var16);
            int var21 = var1.getLightColor(this.world, var17);
            int var22 = var1.getLightColor(this.world, var18);
            float var23 = this.world.getBlock(var15).getAmbientOcclusionLight();
            float var24 = this.world.getBlock(var16).getAmbientOcclusionLight();
            float var25 = this.world.getBlock(var17).getAmbientOcclusionLight();
            float var26 = this.world.getBlock(var18).getAmbientOcclusionLight();
            boolean var27 = this.world.getBlock(var15.down()).isTranslucent();
            boolean var28 = this.world.getBlock(var17.down()).isTranslucent();
            boolean var29 = this.world.getBlock(var18.down()).isTranslucent();
            boolean var30 = this.world.getBlock(var16.down()).isTranslucent();
            float var31;
            int var35;
            if (!var28 && !var27) {
                var31 = var23;
                var35 = var19;
            } else {
                var31 = this.world.getBlock(var15.north()).getAmbientOcclusionLight();
                var35 = var1.getLightColor(this.world, var15.north());
            }

            float var32;
            int var36;
            if (!var29 && !var27) {
                var32 = var23;
                var36 = var19;
            } else {
                var32 = this.world.getBlock(var15.south()).getAmbientOcclusionLight();
                var36 = var1.getLightColor(this.world, var15.south());
            }

            float var33;
            int var37;
            if (!var28 && !var30) {
                var33 = var24;
                var37 = var20;
            } else {
                var33 = this.world.getBlock(var16.north()).getAmbientOcclusionLight();
                var37 = var1.getLightColor(this.world, var16.north());
            }

            float var34;
            int var38;
            if (!var29 && !var30) {
                var34 = var24;
                var38 = var20;
            } else {
                var34 = this.world.getBlock(var16.south()).getAmbientOcclusionLight();
                var38 = var1.getLightColor(this.world, var16.south());
            }

            int var39 = var12;
            if (this.minY <= 0.0 || !this.world.getBlock(var2.down()).isSolidRender()) {
                var39 = var1.getLightColor(this.world, var2.down());
            }

            float var40 = this.world.getBlock(var2.down()).getAmbientOcclusionLight();
            var7 = (var26 + var23 + var32 + var40) / 4.0F;
            var8 = (var25 + var23 + var31 + var40) / 4.0F;
            var9 = (var25 + var24 + var33 + var40) / 4.0F;
            var10 = (var26 + var24 + var34 + var40) / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(var22, var19, var36, var39);
            this.vertex2Brightness = this.interpolateLightColor(var21, var19, var35, var39);
            this.vertex3Brightness = this.interpolateLightColor(var21, var20, var37, var39);
            this.vertex4Brightness = this.interpolateLightColor(var22, var20, var38, var39);
            if (var1.hasColor(Direction.DOWN) && var11) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3 * 0.5F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4 * 0.5F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5 * 0.5F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.5F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.5F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.5F;
            }

            this.vertex1R *= var7;
            this.vertex1G *= var7;
            this.vertex1B *= var7;
            this.vertex2R *= var8;
            this.vertex2G *= var8;
            this.vertex2B *= var8;
            this.vertex3R *= var9;
            this.vertex3G *= var9;
            this.vertex3B *= var9;
            this.vertex4R *= var10;
            this.vertex4G *= var10;
            this.vertex4B *= var10;
            this.tesselateBottomFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.DOWN));
            Sprite var41 = var1.getModelSprite(this.world, var2, Direction.DOWN);
            if (var41 != null && fancyGraphics && !this.hasForcedSprite()) {
                this.vertex1R *= var3;
                this.vertex2R *= var3;
                this.vertex3R *= var3;
                this.vertex4R *= var3;
                this.vertex1G *= var4;
                this.vertex2G *= var4;
                this.vertex3G *= var4;
                this.vertex4G *= var4;
                this.vertex1B *= var5;
                this.vertex2B *= var5;
                this.vertex3B *= var5;
                this.vertex4B *= var5;
                this.tesselateBottomFace(var1, var2, var41);
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.up(), Direction.UP)) {
            BlockPos var66 = var2;
            if (this.maxY >= 1.0) {
                var66 = var66.up();
            }

            BlockPos var71 = var66.west();
            BlockPos var76 = var66.east();
            BlockPos var81 = var66.north();
            BlockPos var86 = var66.south();
            int var91 = var1.getLightColor(this.world, var71);
            int var96 = var1.getLightColor(this.world, var76);
            int var101 = var1.getLightColor(this.world, var81);
            int var106 = var1.getLightColor(this.world, var86);
            float var111 = this.world.getBlock(var71).getAmbientOcclusionLight();
            float var116 = this.world.getBlock(var76).getAmbientOcclusionLight();
            float var121 = this.world.getBlock(var81).getAmbientOcclusionLight();
            float var126 = this.world.getBlock(var86).getAmbientOcclusionLight();
            boolean var131 = this.world.getBlock(var76.up()).isTranslucent();
            boolean var136 = this.world.getBlock(var71.up()).isTranslucent();
            boolean var141 = this.world.getBlock(var86.up()).isTranslucent();
            boolean var146 = this.world.getBlock(var81.up()).isTranslucent();
            float var151;
            int var171;
            if (!var146 && !var136) {
                var151 = var111;
                var171 = var91;
            } else {
                var151 = this.world.getBlock(var71.north()).getAmbientOcclusionLight();
                var171 = var1.getLightColor(this.world, var71.north());
            }

            float var161;
            int var181;
            if (!var146 && !var131) {
                var161 = var116;
                var181 = var96;
            } else {
                var161 = this.world.getBlock(var76.north()).getAmbientOcclusionLight();
                var181 = var1.getLightColor(this.world, var76.north());
            }

            float var156;
            int var176;
            if (!var141 && !var136) {
                var156 = var111;
                var176 = var91;
            } else {
                var156 = this.world.getBlock(var71.south()).getAmbientOcclusionLight();
                var176 = var1.getLightColor(this.world, var71.south());
            }

            float var166;
            int var186;
            if (!var141 && !var131) {
                var166 = var116;
                var186 = var96;
            } else {
                var166 = this.world.getBlock(var76.south()).getAmbientOcclusionLight();
                var186 = var1.getLightColor(this.world, var76.south());
            }

            int var191 = var12;
            if (this.maxY >= 1.0 || !this.world.getBlock(var2.up()).isSolidRender()) {
                var191 = var1.getLightColor(this.world, var2.up());
            }

            float var196 = this.world.getBlock(var2.up()).getAmbientOcclusionLight();
            var7 = (var126 + var116 + var166 + var196) / 4.0F;
            var8 = (var121 + var116 + var161 + var196) / 4.0F;
            var9 = (var121 + var111 + var151 + var196) / 4.0F;
            var10 = (var126 + var111 + var156 + var196) / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(var106, var96, var186, var191);
            this.vertex2Brightness = this.interpolateLightColor(var101, var96, var181, var191);
            this.vertex3Brightness = this.interpolateLightColor(var101, var91, var171, var191);
            this.vertex4Brightness = this.interpolateLightColor(var106, var91, var176, var191);
            if (var1.hasColor(Direction.UP) && var11) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 1.0F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 1.0F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 1.0F;
            }

            this.vertex1R *= var7;
            this.vertex1G *= var7;
            this.vertex1B *= var7;
            this.vertex2R *= var8;
            this.vertex2G *= var8;
            this.vertex2B *= var8;
            this.vertex3R *= var9;
            this.vertex3G *= var9;
            this.vertex3B *= var9;
            this.vertex4R *= var10;
            this.vertex4G *= var10;
            this.vertex4B *= var10;
            this.tesselateTopFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.UP));
            Sprite var201 = var1.getModelSprite(this.world, var2, Direction.UP);
            if (var201 != null && fancyGraphics && !this.hasForcedSprite()) {
                this.vertex1R *= var3;
                this.vertex2R *= var3;
                this.vertex3R *= var3;
                this.vertex4R *= var3;
                this.vertex1G *= var4;
                this.vertex2G *= var4;
                this.vertex3G *= var4;
                this.vertex4G *= var4;
                this.vertex1B *= var5;
                this.vertex2B *= var5;
                this.vertex3B *= var5;
                this.vertex4B *= var5;
                this.tesselateTopFace(var1, var2, var201);
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.north(), Direction.NORTH)) {
            BlockPos var67 = var2;
            if (this.minZ <= 0.0) {
                var67 = var67.north();
            }

            BlockPos var72 = var67.west();
            BlockPos var77 = var67.east();
            BlockPos var82 = var67.down();
            BlockPos var87 = var67.up();
            int var92 = var1.getLightColor(this.world, var72);
            int var97 = var1.getLightColor(this.world, var77);
            int var102 = var1.getLightColor(this.world, var82);
            int var107 = var1.getLightColor(this.world, var87);
            float var112 = this.world.getBlock(var72).getAmbientOcclusionLight();
            float var117 = this.world.getBlock(var77).getAmbientOcclusionLight();
            float var122 = this.world.getBlock(var82).getAmbientOcclusionLight();
            float var127 = this.world.getBlock(var87).getAmbientOcclusionLight();
            boolean var132 = this.world.getBlock(var77.north()).isTranslucent();
            boolean var137 = this.world.getBlock(var72.north()).isTranslucent();
            boolean var142 = this.world.getBlock(var87.north()).isTranslucent();
            boolean var147 = this.world.getBlock(var82.north()).isTranslucent();
            float var157;
            int var177;
            if (!var137 && !var147) {
                var157 = var112;
                var177 = var92;
            } else {
                var157 = this.world.getBlock(var72.down()).getAmbientOcclusionLight();
                var177 = var1.getLightColor(this.world, var72.down());
            }

            float var152;
            int var172;
            if (!var137 && !var142) {
                var152 = var112;
                var172 = var92;
            } else {
                var152 = this.world.getBlock(var72.up()).getAmbientOcclusionLight();
                var172 = var1.getLightColor(this.world, var72.up());
            }

            float var167;
            int var187;
            if (!var132 && !var147) {
                var167 = var117;
                var187 = var97;
            } else {
                var167 = this.world.getBlock(var77.down()).getAmbientOcclusionLight();
                var187 = var1.getLightColor(this.world, var77.down());
            }

            float var162;
            int var182;
            if (!var132 && !var142) {
                var162 = var117;
                var182 = var97;
            } else {
                var162 = this.world.getBlock(var77.up()).getAmbientOcclusionLight();
                var182 = var1.getLightColor(this.world, var77.up());
            }

            int var192 = var12;
            if (this.minZ <= 0.0 || !this.world.getBlock(var2.north()).isSolidRender()) {
                var192 = var1.getLightColor(this.world, var2.north());
            }

            float var197 = this.world.getBlock(var2.north()).getAmbientOcclusionLight();
            var7 = (var112 + var127 + var152 + var197) / 4.0F;
            var8 = (var117 + var127 + var162 + var197) / 4.0F;
            var9 = (var117 + var122 + var167 + var197) / 4.0F;
            var10 = (var112 + var122 + var157 + var197) / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(var92, var107, var172, var192);
            this.vertex2Brightness = this.interpolateLightColor(var97, var107, var182, var192);
            this.vertex3Brightness = this.interpolateLightColor(var97, var102, var187, var192);
            this.vertex4Brightness = this.interpolateLightColor(var92, var102, var177, var192);
            if (var1.hasColor(Direction.NORTH) && var11) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3 * 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4 * 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5 * 0.8F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.8F;
            }

            this.vertex1R *= var7;
            this.vertex1G *= var7;
            this.vertex1B *= var7;
            this.vertex2R *= var8;
            this.vertex2G *= var8;
            this.vertex2B *= var8;
            this.vertex3R *= var9;
            this.vertex3G *= var9;
            this.vertex3B *= var9;
            this.vertex4R *= var10;
            this.vertex4G *= var10;
            this.vertex4B *= var10;
            Sprite var202 = this.getSprite(var1, this.world, var2, Direction.NORTH);
            this.tesselateNorthFace(var1, var2, var202);
            var202 = var1.getModelSprite(this.world, var2, Direction.NORTH);
            if (var202 != null && fancyGraphics && !this.hasForcedSprite()) {
                this.vertex1R *= var3;
                this.vertex2R *= var3;
                this.vertex3R *= var3;
                this.vertex4R *= var3;
                this.vertex1G *= var4;
                this.vertex2G *= var4;
                this.vertex3G *= var4;
                this.vertex4G *= var4;
                this.vertex1B *= var5;
                this.vertex2B *= var5;
                this.vertex3B *= var5;
                this.vertex4B *= var5;
                this.tesselateNorthFace(var1, var2, var202);
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.south(), Direction.SOUTH)) {
            BlockPos var68 = var2;
            if (this.maxZ >= 1.0) {
                var68 = var68.south();
            }

            BlockPos var73 = var68.west();
            BlockPos var78 = var68.east();
            BlockPos var83 = var68.down();
            BlockPos var88 = var68.up();
            int var93 = var1.getLightColor(this.world, var73);
            int var98 = var1.getLightColor(this.world, var78);
            int var103 = var1.getLightColor(this.world, var83);
            int var108 = var1.getLightColor(this.world, var88);
            float var113 = this.world.getBlock(var73).getAmbientOcclusionLight();
            float var118 = this.world.getBlock(var78).getAmbientOcclusionLight();
            float var123 = this.world.getBlock(var83).getAmbientOcclusionLight();
            float var128 = this.world.getBlock(var88).getAmbientOcclusionLight();
            boolean var133 = this.world.getBlock(var78.south()).isTranslucent();
            boolean var138 = this.world.getBlock(var73.south()).isTranslucent();
            boolean var143 = this.world.getBlock(var88.south()).isTranslucent();
            boolean var148 = this.world.getBlock(var83.south()).isTranslucent();
            float var153;
            int var173;
            if (!var138 && !var148) {
                var153 = var113;
                var173 = var93;
            } else {
                var153 = this.world.getBlock(var73.down()).getAmbientOcclusionLight();
                var173 = var1.getLightColor(this.world, var73.down());
            }

            float var163;
            int var183;
            if (!var138 && !var143) {
                var163 = var113;
                var183 = var93;
            } else {
                var163 = this.world.getBlock(var73.up()).getAmbientOcclusionLight();
                var183 = var1.getLightColor(this.world, var73.up());
            }

            float var158;
            int var178;
            if (!var133 && !var148) {
                var158 = var118;
                var178 = var98;
            } else {
                var158 = this.world.getBlock(var78.down()).getAmbientOcclusionLight();
                var178 = var1.getLightColor(this.world, var78.down());
            }

            float var168;
            int var188;
            if (!var133 && !var143) {
                var168 = var118;
                var188 = var98;
            } else {
                var168 = this.world.getBlock(var78.up()).getAmbientOcclusionLight();
                var188 = var1.getLightColor(this.world, var78.up());
            }

            int var193 = var12;
            if (this.maxZ >= 1.0 || !this.world.getBlock(var2.south()).isSolidRender()) {
                var193 = var1.getLightColor(this.world, var2.south());
            }

            float var198 = this.world.getBlock(var2.south()).getAmbientOcclusionLight();
            var7 = (var113 + var128 + var163 + var198) / 4.0F;
            var8 = (var113 + var123 + var153 + var198) / 4.0F;
            var9 = (var118 + var123 + var158 + var198) / 4.0F;
            var10 = (var118 + var128 + var168 + var198) / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(var93, var108, var183, var193);
            this.vertex2Brightness = this.interpolateLightColor(var93, var103, var173, var193);
            this.vertex3Brightness = this.interpolateLightColor(var98, var103, var178, var193);
            this.vertex4Brightness = this.interpolateLightColor(var98, var108, var188, var193);
            if (var1.hasColor(Direction.SOUTH) && var11) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3 * 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4 * 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5 * 0.8F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.8F;
            }

            this.vertex1R *= var7;
            this.vertex1G *= var7;
            this.vertex1B *= var7;
            this.vertex2R *= var8;
            this.vertex2G *= var8;
            this.vertex2B *= var8;
            this.vertex3R *= var9;
            this.vertex3G *= var9;
            this.vertex3B *= var9;
            this.vertex4R *= var10;
            this.vertex4G *= var10;
            this.vertex4B *= var10;
            Sprite var204 = this.getSprite(var1, this.world, var2, Direction.SOUTH);
            this.tesselateSouthFace(var1, var2, var204);
            var204 = var1.getModelSprite(this.world, var2, Direction.SOUTH);
            if (var204 != null && fancyGraphics && !this.hasForcedSprite()) {
                this.vertex1R *= var3;
                this.vertex2R *= var3;
                this.vertex3R *= var3;
                this.vertex4R *= var3;
                this.vertex1G *= var4;
                this.vertex2G *= var4;
                this.vertex3G *= var4;
                this.vertex4G *= var4;
                this.vertex1B *= var5;
                this.vertex2B *= var5;
                this.vertex3B *= var5;
                this.vertex4B *= var5;
                this.tesselateSouthFace(var1, var2, var204);
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.west(), Direction.WEST)) {
            BlockPos var69 = var2;
            if (this.minX <= 0.0) {
                var69 = var69.west();
            }

            BlockPos var74 = var69.north();
            BlockPos var79 = var69.south();
            BlockPos var84 = var69.down();
            BlockPos var89 = var69.up();
            int var94 = var1.getLightColor(this.world, var74);
            int var99 = var1.getLightColor(this.world, var79);
            int var104 = var1.getLightColor(this.world, var84);
            int var109 = var1.getLightColor(this.world, var89);
            float var114 = this.world.getBlock(var74).getAmbientOcclusionLight();
            float var119 = this.world.getBlock(var79).getAmbientOcclusionLight();
            float var124 = this.world.getBlock(var84).getAmbientOcclusionLight();
            float var129 = this.world.getBlock(var89).getAmbientOcclusionLight();
            boolean var134 = this.world.getBlock(var89.west()).isTranslucent();
            boolean var139 = this.world.getBlock(var84.west()).isTranslucent();
            boolean var144 = this.world.getBlock(var74.west()).isTranslucent();
            boolean var149 = this.world.getBlock(var79.west()).isTranslucent();
            float var154;
            int var174;
            if (!var144 && !var139) {
                var154 = var114;
                var174 = var94;
            } else {
                var154 = this.world.getBlock(var74.down()).getAmbientOcclusionLight();
                var174 = var1.getLightColor(this.world, var74.down());
            }

            float var159;
            int var179;
            if (!var149 && !var139) {
                var159 = var119;
                var179 = var99;
            } else {
                var159 = this.world.getBlock(var79.down()).getAmbientOcclusionLight();
                var179 = var1.getLightColor(this.world, var79.down());
            }

            float var164;
            int var184;
            if (!var144 && !var134) {
                var164 = var114;
                var184 = var94;
            } else {
                var164 = this.world.getBlock(var74.up()).getAmbientOcclusionLight();
                var184 = var1.getLightColor(this.world, var74.up());
            }

            float var169;
            int var189;
            if (!var149 && !var134) {
                var169 = var119;
                var189 = var99;
            } else {
                var169 = this.world.getBlock(var79.up()).getAmbientOcclusionLight();
                var189 = var1.getLightColor(this.world, var79.up());
            }

            int var194 = var12;
            if (this.minX <= 0.0 || !this.world.getBlock(var2.west()).isSolidRender()) {
                var194 = var1.getLightColor(this.world, var2.west());
            }

            float var199 = this.world.getBlock(var2.west()).getAmbientOcclusionLight();
            var7 = (var119 + var129 + var169 + var199) / 4.0F;
            var8 = (var114 + var129 + var164 + var199) / 4.0F;
            var9 = (var114 + var124 + var154 + var199) / 4.0F;
            var10 = (var119 + var124 + var159 + var199) / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(var99, var109, var189, var194);
            this.vertex2Brightness = this.interpolateLightColor(var94, var109, var184, var194);
            this.vertex3Brightness = this.interpolateLightColor(var94, var104, var174, var194);
            this.vertex4Brightness = this.interpolateLightColor(var99, var104, var179, var194);
            if (var1.hasColor(Direction.WEST) && var11) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3 * 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4 * 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5 * 0.6F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.6F;
            }

            this.vertex1R *= var7;
            this.vertex1G *= var7;
            this.vertex1B *= var7;
            this.vertex2R *= var8;
            this.vertex2G *= var8;
            this.vertex2B *= var8;
            this.vertex3R *= var9;
            this.vertex3G *= var9;
            this.vertex3B *= var9;
            this.vertex4R *= var10;
            this.vertex4G *= var10;
            this.vertex4B *= var10;
            Sprite var206 = this.getSprite(var1, this.world, var2, Direction.WEST);
            this.tesselateWestFace(var1, var2, var206);
            var206 = var1.getModelSprite(this.world, var2, Direction.WEST);
            if (var206 != null && fancyGraphics && !this.hasForcedSprite()) {
                this.vertex1R *= var3;
                this.vertex2R *= var3;
                this.vertex3R *= var3;
                this.vertex4R *= var3;
                this.vertex1G *= var4;
                this.vertex2G *= var4;
                this.vertex3G *= var4;
                this.vertex4G *= var4;
                this.vertex1B *= var5;
                this.vertex2B *= var5;
                this.vertex3B *= var5;
                this.vertex4B *= var5;
                this.tesselateWestFace(var1, var2, var206);
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.east(), Direction.EAST)) {
            BlockPos var70 = var2;
            if (this.maxX >= 1.0) {
                var70 = var70.east();
            }

            BlockPos var75 = var70.north();
            BlockPos var80 = var70.south();
            BlockPos var85 = var70.down();
            BlockPos var90 = var70.up();
            int var95 = var1.getLightColor(this.world, var75);
            int var100 = var1.getLightColor(this.world, var80);
            int var105 = var1.getLightColor(this.world, var85);
            int var110 = var1.getLightColor(this.world, var90);
            float var115 = this.world.getBlock(var75).getAmbientOcclusionLight();
            float var120 = this.world.getBlock(var80).getAmbientOcclusionLight();
            float var125 = this.world.getBlock(var85).getAmbientOcclusionLight();
            float var130 = this.world.getBlock(var90).getAmbientOcclusionLight();
            boolean var135 = this.world.getBlock(var75.east()).isTranslucent();
            boolean var140 = this.world.getBlock(var80.east()).isTranslucent();
            boolean var145 = this.world.getBlock(var85.east()).isTranslucent();
            boolean var150 = this.world.getBlock(var90.east()).isTranslucent();
            float var155;
            int var175;
            if (!var145 && !var135) {
                var155 = var115;
                var175 = var95;
            } else {
                var155 = this.world.getBlock(var75.down()).getAmbientOcclusionLight();
                var175 = var1.getLightColor(this.world, var75.down());
            }

            float var160;
            int var180;
            if (!var145 && !var140) {
                var160 = var120;
                var180 = var100;
            } else {
                var160 = this.world.getBlock(var80.down()).getAmbientOcclusionLight();
                var180 = var1.getLightColor(this.world, var80.down());
            }

            float var165;
            int var185;
            if (!var150 && !var135) {
                var165 = var115;
                var185 = var95;
            } else {
                var165 = this.world.getBlock(var75.up()).getAmbientOcclusionLight();
                var185 = var1.getLightColor(this.world, var75.up());
            }

            float var170;
            int var190;
            if (!var150 && !var140) {
                var170 = var120;
                var190 = var100;
            } else {
                var170 = this.world.getBlock(var80.up()).getAmbientOcclusionLight();
                var190 = var1.getLightColor(this.world, var80.up());
            }

            int var195 = var12;
            if (this.maxX >= 1.0 || !this.world.getBlock(var2.east()).isSolidRender()) {
                var195 = var1.getLightColor(this.world, var2.east());
            }

            float var200 = this.world.getBlock(var2.east()).getAmbientOcclusionLight();
            var7 = (var120 + var125 + var160 + var200) / 4.0F;
            var8 = (var115 + var125 + var155 + var200) / 4.0F;
            var9 = (var115 + var130 + var165 + var200) / 4.0F;
            var10 = (var120 + var130 + var170 + var200) / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(var100, var105, var180, var195);
            this.vertex4Brightness = this.interpolateLightColor(var100, var110, var190, var195);
            this.vertex3Brightness = this.interpolateLightColor(var95, var110, var185, var195);
            this.vertex2Brightness = this.interpolateLightColor(var95, var105, var175, var195);
            if (var1.hasColor(Direction.EAST) && var11) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3 * 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4 * 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5 * 0.6F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.6F;
            }

            this.vertex1R *= var7;
            this.vertex1G *= var7;
            this.vertex1B *= var7;
            this.vertex2R *= var8;
            this.vertex2G *= var8;
            this.vertex2B *= var8;
            this.vertex3R *= var9;
            this.vertex3G *= var9;
            this.vertex3B *= var9;
            this.vertex4R *= var10;
            this.vertex4G *= var10;
            this.vertex4B *= var10;
            Sprite var208 = this.getSprite(var1, this.world, var2, Direction.EAST);
            this.tesselateEastFace(var1, var2, var208);
            var208 = var1.getModelSprite(this.world, var2, Direction.EAST);
            if (var208 != null && fancyGraphics && !this.hasForcedSprite()) {
                this.vertex1R *= var3;
                this.vertex2R *= var3;
                this.vertex3R *= var3;
                this.vertex4R *= var3;
                this.vertex1G *= var4;
                this.vertex2G *= var4;
                this.vertex3G *= var4;
                this.vertex4G *= var4;
                this.vertex1B *= var5;
                this.vertex2B *= var5;
                this.vertex3B *= var5;
                this.vertex4B *= var5;
                this.tesselateEastFace(var1, var2, var208);
            }

            var6 = true;
        }

        this.ambientOcclusion = false;
        return var6;
    }

    public boolean tesselateWithMaxAmbientOcclusion(Block var1, BlockPos var2, float var3, float var4, float var5) {
        this.ambientOcclusion = true;
        boolean var6 = false;
        float var7 = 0.0F;
        float var8 = 0.0F;
        float var9 = 0.0F;
        float var10 = 0.0F;
        boolean var11 = true;
        int var12 = var1.getLightColor(this.world, var2);
        Tesselator var13 = Tesselator.INSTANCE;
        var13.brightness(983055);
        if (this.hasForcedSprite()) {
            var11 = false;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.down(), Direction.DOWN)) {
            BlockPos var14 = var2;
            if (this.minY <= 0.0) {
                var14 = var14.down();
            }

            BlockPos var15 = var14.west();
            BlockPos var16 = var14.east();
            BlockPos var17 = var14.north();
            BlockPos var18 = var14.south();
            int var19 = var1.getLightColor(this.world, var15);
            int var20 = var1.getLightColor(this.world, var16);
            int var21 = var1.getLightColor(this.world, var17);
            int var22 = var1.getLightColor(this.world, var18);
            float var23 = this.world.getBlock(var15).getAmbientOcclusionLight();
            float var24 = this.world.getBlock(var16).getAmbientOcclusionLight();
            float var25 = this.world.getBlock(var17).getAmbientOcclusionLight();
            float var26 = this.world.getBlock(var18).getAmbientOcclusionLight();
            boolean var27 = this.world.getBlock(var15.down()).isTranslucent();
            boolean var28 = this.world.getBlock(var16.down()).isTranslucent();
            boolean var29 = this.world.getBlock(var17.down()).isTranslucent();
            boolean var30 = this.world.getBlock(var18.down()).isTranslucent();
            float var31;
            int var35;
            if (!var29 && !var27) {
                var31 = var23;
                var35 = var19;
            } else {
                var31 = this.world.getBlock(var15.north()).getAmbientOcclusionLight();
                var35 = var1.getLightColor(this.world, var15.north());
            }

            float var32;
            int var36;
            if (!var30 && !var27) {
                var32 = var23;
                var36 = var19;
            } else {
                var32 = this.world.getBlock(var15.south()).getAmbientOcclusionLight();
                var36 = var1.getLightColor(this.world, var15.south());
            }

            float var33;
            int var37;
            if (!var29 && !var28) {
                var33 = var24;
                var37 = var20;
            } else {
                var33 = this.world.getBlock(var16.north()).getAmbientOcclusionLight();
                var37 = var1.getLightColor(this.world, var16.north());
            }

            float var34;
            int var38;
            if (!var30 && !var28) {
                var34 = var24;
                var38 = var20;
            } else {
                var34 = this.world.getBlock(var16.south()).getAmbientOcclusionLight();
                var38 = var1.getLightColor(this.world, var16.south());
            }

            int var39 = var12;
            if (this.minY <= 0.0 || !this.world.getBlock(var2.down()).isSolidRender()) {
                var39 = var1.getLightColor(this.world, var2.down());
            }

            float var40 = this.world.getBlock(var2.down()).getAmbientOcclusionLight();
            var7 = (var26 + var23 + var32 + var40) / 4.0F;
            var8 = (var25 + var23 + var31 + var40) / 4.0F;
            var9 = (var25 + var24 + var33 + var40) / 4.0F;
            var10 = (var26 + var24 + var34 + var40) / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(var22, var19, var36, var39);
            this.vertex2Brightness = this.interpolateLightColor(var21, var19, var35, var39);
            this.vertex3Brightness = this.interpolateLightColor(var21, var20, var37, var39);
            this.vertex4Brightness = this.interpolateLightColor(var22, var20, var38, var39);
            if (var1.hasColor(Direction.DOWN) && var11) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3 * 0.5F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4 * 0.5F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5 * 0.5F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.5F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.5F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.5F;
            }

            this.vertex1R *= var7;
            this.vertex1G *= var7;
            this.vertex1B *= var7;
            this.vertex2R *= var8;
            this.vertex2G *= var8;
            this.vertex2B *= var8;
            this.vertex3R *= var9;
            this.vertex3G *= var9;
            this.vertex3B *= var9;
            this.vertex4R *= var10;
            this.vertex4G *= var10;
            this.vertex4B *= var10;
            this.tesselateBottomFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.DOWN));
            Sprite var41 = var1.getModelSprite(this.world, var2, Direction.DOWN);
            if (var41 != null && fancyGraphics && !this.hasForcedSprite()) {
                this.vertex1R *= var3;
                this.vertex2R *= var3;
                this.vertex3R *= var3;
                this.vertex4R *= var3;
                this.vertex1G *= var4;
                this.vertex2G *= var4;
                this.vertex3G *= var4;
                this.vertex4G *= var4;
                this.vertex1B *= var5;
                this.vertex2B *= var5;
                this.vertex3B *= var5;
                this.vertex4B *= var5;
                this.tesselateBottomFace(var1, var2, var41);
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.up(), Direction.UP)) {
            BlockPos var74 = var2;
            if (this.maxY >= 1.0) {
                var74 = var74.up();
            }

            BlockPos var79 = var74.west();
            BlockPos var84 = var74.east();
            BlockPos var89 = var74.north();
            BlockPos var94 = var74.south();
            int var99 = var1.getLightColor(this.world, var79);
            int var104 = var1.getLightColor(this.world, var84);
            int var109 = var1.getLightColor(this.world, var89);
            int var114 = var1.getLightColor(this.world, var94);
            float var119 = this.world.getBlock(var79).getAmbientOcclusionLight();
            float var124 = this.world.getBlock(var84).getAmbientOcclusionLight();
            float var129 = this.world.getBlock(var89).getAmbientOcclusionLight();
            float var134 = this.world.getBlock(var94).getAmbientOcclusionLight();
            boolean var139 = this.world.getBlock(var79.up()).isTranslucent();
            boolean var144 = this.world.getBlock(var84.up()).isTranslucent();
            boolean var149 = this.world.getBlock(var89.up()).isTranslucent();
            boolean var154 = this.world.getBlock(var94.up()).isTranslucent();
            float var159;
            int var179;
            if (!var149 && !var139) {
                var159 = var119;
                var179 = var99;
            } else {
                var159 = this.world.getBlock(var79.north()).getAmbientOcclusionLight();
                var179 = var1.getLightColor(this.world, var79.north());
            }

            float var169;
            int var189;
            if (!var149 && !var144) {
                var169 = var124;
                var189 = var104;
            } else {
                var169 = this.world.getBlock(var84.north()).getAmbientOcclusionLight();
                var189 = var1.getLightColor(this.world, var84.north());
            }

            float var164;
            int var184;
            if (!var154 && !var139) {
                var164 = var119;
                var184 = var99;
            } else {
                var164 = this.world.getBlock(var79.south()).getAmbientOcclusionLight();
                var184 = var1.getLightColor(this.world, var79.south());
            }

            float var174;
            int var194;
            if (!var154 && !var144) {
                var174 = var124;
                var194 = var104;
            } else {
                var174 = this.world.getBlock(var84.south()).getAmbientOcclusionLight();
                var194 = var1.getLightColor(this.world, var84.south());
            }

            int var199 = var12;
            if (this.maxY >= 1.0 || !this.world.getBlock(var2.up()).isSolidRender()) {
                var199 = var1.getLightColor(this.world, var2.up());
            }

            float var204 = this.world.getBlock(var2.up()).getAmbientOcclusionLight();
            var7 = (var134 + var124 + var174 + var204) / 4.0F;
            var8 = (var129 + var124 + var169 + var204) / 4.0F;
            var9 = (var129 + var119 + var159 + var204) / 4.0F;
            var10 = (var134 + var119 + var164 + var204) / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(var114, var104, var194, var199);
            this.vertex2Brightness = this.interpolateLightColor(var109, var104, var189, var199);
            this.vertex3Brightness = this.interpolateLightColor(var109, var99, var179, var199);
            this.vertex4Brightness = this.interpolateLightColor(var114, var99, var184, var199);
            if (var1.hasColor(Direction.UP) && var11) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 1.0F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 1.0F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 1.0F;
            }

            this.vertex1R *= var7;
            this.vertex1G *= var7;
            this.vertex1B *= var7;
            this.vertex2R *= var8;
            this.vertex2G *= var8;
            this.vertex2B *= var8;
            this.vertex3R *= var9;
            this.vertex3G *= var9;
            this.vertex3B *= var9;
            this.vertex4R *= var10;
            this.vertex4G *= var10;
            this.vertex4B *= var10;
            this.tesselateTopFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.UP));
            Sprite var209 = var1.getModelSprite(this.world, var2, Direction.UP);
            if (var209 != null && fancyGraphics && !this.hasForcedSprite()) {
                this.vertex1R *= var3;
                this.vertex2R *= var3;
                this.vertex3R *= var3;
                this.vertex4R *= var3;
                this.vertex1G *= var4;
                this.vertex2G *= var4;
                this.vertex3G *= var4;
                this.vertex4G *= var4;
                this.vertex1B *= var5;
                this.vertex2B *= var5;
                this.vertex3B *= var5;
                this.vertex4B *= var5;
                this.tesselateTopFace(var1, var2, var209);
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.north(), Direction.NORTH)) {
            BlockPos var75 = var2;
            if (this.minZ <= 0.0) {
                var75 = var75.north();
            }

            BlockPos var80 = var75.west();
            BlockPos var85 = var75.east();
            BlockPos var90 = var75.down();
            BlockPos var95 = var75.up();
            int var100 = var1.getLightColor(this.world, var80);
            int var105 = var1.getLightColor(this.world, var85);
            int var110 = var1.getLightColor(this.world, var90);
            int var115 = var1.getLightColor(this.world, var95);
            float var120 = this.world.getBlock(var80).getAmbientOcclusionLight();
            float var125 = this.world.getBlock(var85).getAmbientOcclusionLight();
            float var130 = this.world.getBlock(var90).getAmbientOcclusionLight();
            float var135 = this.world.getBlock(var95).getAmbientOcclusionLight();
            boolean var140 = this.world.getBlock(var80.north()).isTranslucent();
            boolean var145 = this.world.getBlock(var85.north()).isTranslucent();
            boolean var150 = this.world.getBlock(var90.north()).isTranslucent();
            boolean var155 = this.world.getBlock(var95.north()).isTranslucent();
            float var160;
            int var180;
            if (!var140 && !var150) {
                var160 = var120;
                var180 = var100;
            } else {
                var160 = this.world.getBlock(var80.down()).getAmbientOcclusionLight();
                var180 = var1.getLightColor(this.world, var80.down());
            }

            float var170;
            int var190;
            if (!var140 && !var155) {
                var170 = var120;
                var190 = var100;
            } else {
                var170 = this.world.getBlock(var80.up()).getAmbientOcclusionLight();
                var190 = var1.getLightColor(this.world, var80.up());
            }

            float var165;
            int var185;
            if (!var145 && !var150) {
                var165 = var125;
                var185 = var105;
            } else {
                var165 = this.world.getBlock(var85.down()).getAmbientOcclusionLight();
                var185 = var1.getLightColor(this.world, var85.down());
            }

            float var175;
            int var195;
            if (!var145 && !var155) {
                var175 = var125;
                var195 = var105;
            } else {
                var175 = this.world.getBlock(var85.up()).getAmbientOcclusionLight();
                var195 = var1.getLightColor(this.world, var85.up());
            }

            int var200 = var12;
            if (this.minZ <= 0.0 || !this.world.getBlock(var2.north()).isSolidRender()) {
                var200 = var1.getLightColor(this.world, var2.north());
            }

            float var205 = this.world.getBlock(var2.north()).getAmbientOcclusionLight();
            float var210 = (var120 + var135 + var170 + var205) / 4.0F;
            float var42 = (var125 + var135 + var175 + var205) / 4.0F;
            float var43 = (var125 + var130 + var165 + var205) / 4.0F;
            float var44 = (var120 + var130 + var160 + var205) / 4.0F;
            var7 = (float)(
                var210 * this.maxY * (1.0 - this.minX)
                    + var42 * this.maxY * this.minX
                    + var43 * (1.0 - this.maxY) * this.minX
                    + var44 * (1.0 - this.maxY) * (1.0 - this.minX)
            );
            var8 = (float)(
                var210 * this.maxY * (1.0 - this.maxX)
                    + var42 * this.maxY * this.maxX
                    + var43 * (1.0 - this.maxY) * this.maxX
                    + var44 * (1.0 - this.maxY) * (1.0 - this.maxX)
            );
            var9 = (float)(
                var210 * this.minY * (1.0 - this.maxX)
                    + var42 * this.minY * this.maxX
                    + var43 * (1.0 - this.minY) * this.maxX
                    + var44 * (1.0 - this.minY) * (1.0 - this.maxX)
            );
            var10 = (float)(
                var210 * this.minY * (1.0 - this.minX)
                    + var42 * this.minY * this.minX
                    + var43 * (1.0 - this.minY) * this.minX
                    + var44 * (1.0 - this.minY) * (1.0 - this.minX)
            );
            int var45 = this.interpolateLightColor(var100, var115, var190, var200);
            int var46 = this.interpolateLightColor(var105, var115, var195, var200);
            int var47 = this.interpolateLightColor(var105, var110, var185, var200);
            int var48 = this.interpolateLightColor(var100, var110, var180, var200);
            this.vertex1Brightness = this.getVertexBrightness(
                var45,
                var46,
                var47,
                var48,
                this.maxY * (1.0 - this.minX),
                this.maxY * this.minX,
                (1.0 - this.maxY) * this.minX,
                (1.0 - this.maxY) * (1.0 - this.minX)
            );
            this.vertex2Brightness = this.getVertexBrightness(
                var45,
                var46,
                var47,
                var48,
                this.maxY * (1.0 - this.maxX),
                this.maxY * this.maxX,
                (1.0 - this.maxY) * this.maxX,
                (1.0 - this.maxY) * (1.0 - this.maxX)
            );
            this.vertex3Brightness = this.getVertexBrightness(
                var45,
                var46,
                var47,
                var48,
                this.minY * (1.0 - this.maxX),
                this.minY * this.maxX,
                (1.0 - this.minY) * this.maxX,
                (1.0 - this.minY) * (1.0 - this.maxX)
            );
            this.vertex4Brightness = this.getVertexBrightness(
                var45,
                var46,
                var47,
                var48,
                this.minY * (1.0 - this.minX),
                this.minY * this.minX,
                (1.0 - this.minY) * this.minX,
                (1.0 - this.minY) * (1.0 - this.minX)
            );
            if (var1.hasColor(Direction.NORTH) && var11) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3 * 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4 * 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5 * 0.8F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.8F;
            }

            this.vertex1R *= var7;
            this.vertex1G *= var7;
            this.vertex1B *= var7;
            this.vertex2R *= var8;
            this.vertex2G *= var8;
            this.vertex2B *= var8;
            this.vertex3R *= var9;
            this.vertex3G *= var9;
            this.vertex3B *= var9;
            this.vertex4R *= var10;
            this.vertex4G *= var10;
            this.vertex4B *= var10;
            Sprite var49 = this.getSprite(var1, this.world, var2, Direction.NORTH);
            this.tesselateNorthFace(var1, var2, var49);
            var49 = var1.getModelSprite(this.world, var2, Direction.NORTH);
            if (var49 != null && fancyGraphics && !this.hasForcedSprite()) {
                this.vertex1R *= var3;
                this.vertex2R *= var3;
                this.vertex3R *= var3;
                this.vertex4R *= var3;
                this.vertex1G *= var4;
                this.vertex2G *= var4;
                this.vertex3G *= var4;
                this.vertex4G *= var4;
                this.vertex1B *= var5;
                this.vertex2B *= var5;
                this.vertex3B *= var5;
                this.vertex4B *= var5;
                this.tesselateNorthFace(var1, var2, var49);
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.south(), Direction.SOUTH)) {
            BlockPos var76 = var2;
            if (this.maxZ >= 1.0) {
                var76 = var76.south();
            }

            BlockPos var81 = var76.west();
            BlockPos var86 = var76.east();
            BlockPos var91 = var76.down();
            BlockPos var96 = var76.up();
            float var101 = this.world.getBlock(var81).getAmbientOcclusionLight();
            float var106 = this.world.getBlock(var86).getAmbientOcclusionLight();
            float var111 = this.world.getBlock(var91).getAmbientOcclusionLight();
            float var116 = this.world.getBlock(var96).getAmbientOcclusionLight();
            int var121 = var1.getLightColor(this.world, var81);
            int var126 = var1.getLightColor(this.world, var86);
            int var131 = var1.getLightColor(this.world, var91);
            int var136 = var1.getLightColor(this.world, var96);
            boolean var141 = this.world.getBlock(var86.south()).isTranslucent();
            boolean var146 = this.world.getBlock(var81.south()).isTranslucent();
            boolean var151 = this.world.getBlock(var96.south()).isTranslucent();
            boolean var156 = this.world.getBlock(var91.south()).isTranslucent();
            float var161;
            int var181;
            if (!var146 && !var156) {
                var161 = var101;
                var181 = var121;
            } else {
                var161 = this.world.getBlock(var81.down()).getAmbientOcclusionLight();
                var181 = var1.getLightColor(this.world, var81.down());
            }

            float var171;
            int var191;
            if (!var146 && !var151) {
                var171 = var101;
                var191 = var121;
            } else {
                var171 = this.world.getBlock(var81.up()).getAmbientOcclusionLight();
                var191 = var1.getLightColor(this.world, var81.up());
            }

            float var166;
            int var186;
            if (!var141 && !var156) {
                var166 = var106;
                var186 = var126;
            } else {
                var166 = this.world.getBlock(var86.down()).getAmbientOcclusionLight();
                var186 = var1.getLightColor(this.world, var86.down());
            }

            float var176;
            int var196;
            if (!var141 && !var151) {
                var176 = var106;
                var196 = var126;
            } else {
                var176 = this.world.getBlock(var86.up()).getAmbientOcclusionLight();
                var196 = var1.getLightColor(this.world, var86.up());
            }

            int var201 = var12;
            if (this.maxZ >= 1.0 || !this.world.getBlock(var2.south()).isSolidRender()) {
                var201 = var1.getLightColor(this.world, var2.south());
            }

            float var206 = this.world.getBlock(var2.south()).getAmbientOcclusionLight();
            float var211 = (var101 + var116 + var171 + var206) / 4.0F;
            float var214 = (var106 + var116 + var176 + var206) / 4.0F;
            float var217 = (var106 + var111 + var166 + var206) / 4.0F;
            float var220 = (var101 + var111 + var161 + var206) / 4.0F;
            var7 = (float)(
                var211 * this.maxY * (1.0 - this.minX)
                    + var214 * this.maxY * this.minX
                    + var217 * (1.0 - this.maxY) * this.minX
                    + var220 * (1.0 - this.maxY) * (1.0 - this.minX)
            );
            var8 = (float)(
                var211 * this.minY * (1.0 - this.minX)
                    + var214 * this.minY * this.minX
                    + var217 * (1.0 - this.minY) * this.minX
                    + var220 * (1.0 - this.minY) * (1.0 - this.minX)
            );
            var9 = (float)(
                var211 * this.minY * (1.0 - this.maxX)
                    + var214 * this.minY * this.maxX
                    + var217 * (1.0 - this.minY) * this.maxX
                    + var220 * (1.0 - this.minY) * (1.0 - this.maxX)
            );
            var10 = (float)(
                var211 * this.maxY * (1.0 - this.maxX)
                    + var214 * this.maxY * this.maxX
                    + var217 * (1.0 - this.maxY) * this.maxX
                    + var220 * (1.0 - this.maxY) * (1.0 - this.maxX)
            );
            int var223 = this.interpolateLightColor(var121, var136, var191, var201);
            int var226 = this.interpolateLightColor(var126, var136, var196, var201);
            int var229 = this.interpolateLightColor(var126, var131, var186, var201);
            int var232 = this.interpolateLightColor(var121, var131, var181, var201);
            this.vertex1Brightness = this.getVertexBrightness(
                var223,
                var232,
                var229,
                var226,
                this.maxY * (1.0 - this.minX),
                (1.0 - this.maxY) * (1.0 - this.minX),
                (1.0 - this.maxY) * this.minX,
                this.maxY * this.minX
            );
            this.vertex2Brightness = this.getVertexBrightness(
                var223,
                var232,
                var229,
                var226,
                this.minY * (1.0 - this.minX),
                (1.0 - this.minY) * (1.0 - this.minX),
                (1.0 - this.minY) * this.minX,
                this.minY * this.minX
            );
            this.vertex3Brightness = this.getVertexBrightness(
                var223,
                var232,
                var229,
                var226,
                this.minY * (1.0 - this.maxX),
                (1.0 - this.minY) * (1.0 - this.maxX),
                (1.0 - this.minY) * this.maxX,
                this.minY * this.maxX
            );
            this.vertex4Brightness = this.getVertexBrightness(
                var223,
                var232,
                var229,
                var226,
                this.maxY * (1.0 - this.maxX),
                (1.0 - this.maxY) * (1.0 - this.maxX),
                (1.0 - this.maxY) * this.maxX,
                this.maxY * this.maxX
            );
            if (var1.hasColor(Direction.SOUTH) && var11) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3 * 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4 * 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5 * 0.8F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.8F;
            }

            this.vertex1R *= var7;
            this.vertex1G *= var7;
            this.vertex1B *= var7;
            this.vertex2R *= var8;
            this.vertex2G *= var8;
            this.vertex2B *= var8;
            this.vertex3R *= var9;
            this.vertex3G *= var9;
            this.vertex3B *= var9;
            this.vertex4R *= var10;
            this.vertex4G *= var10;
            this.vertex4B *= var10;
            Sprite var236 = this.getSprite(var1, this.world, var2, Direction.SOUTH);
            this.tesselateSouthFace(var1, var2, var236);
            var236 = var1.getModelSprite(this.world, var2, Direction.SOUTH);
            if (var236 != null && fancyGraphics && !this.hasForcedSprite()) {
                this.vertex1R *= var3;
                this.vertex2R *= var3;
                this.vertex3R *= var3;
                this.vertex4R *= var3;
                this.vertex1G *= var4;
                this.vertex2G *= var4;
                this.vertex3G *= var4;
                this.vertex4G *= var4;
                this.vertex1B *= var5;
                this.vertex2B *= var5;
                this.vertex3B *= var5;
                this.vertex4B *= var5;
                this.tesselateSouthFace(var1, var2, var236);
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.west(), Direction.WEST)) {
            BlockPos var77 = var2;
            if (this.minX <= 0.0) {
                var77 = var77.west();
            }

            BlockPos var82 = var77.north();
            BlockPos var87 = var77.south();
            BlockPos var92 = var77.down();
            BlockPos var97 = var77.up();
            int var102 = var1.getLightColor(this.world, var82);
            int var107 = var1.getLightColor(this.world, var87);
            int var112 = var1.getLightColor(this.world, var92);
            int var117 = var1.getLightColor(this.world, var97);
            float var122 = this.world.getBlock(var82).getAmbientOcclusionLight();
            float var127 = this.world.getBlock(var87).getAmbientOcclusionLight();
            float var132 = this.world.getBlock(var92).getAmbientOcclusionLight();
            float var137 = this.world.getBlock(var97).getAmbientOcclusionLight();
            boolean var142 = this.world.getBlock(var77.west().north()).isTranslucent();
            boolean var147 = this.world.getBlock(var77.west().south()).isTranslucent();
            boolean var152 = this.world.getBlock(var77.west().down()).isTranslucent();
            boolean var157 = this.world.getBlock(var77.west().up()).isTranslucent();
            float var162;
            int var182;
            if (!var142 && !var152) {
                var162 = var122;
                var182 = var102;
            } else {
                var162 = this.world.getBlock(var82.down()).getAmbientOcclusionLight();
                var182 = var1.getLightColor(this.world, var82.down());
            }

            float var167;
            int var187;
            if (!var147 && !var152) {
                var167 = var127;
                var187 = var107;
            } else {
                var167 = this.world.getBlock(var87.down()).getAmbientOcclusionLight();
                var187 = var1.getLightColor(this.world, var87.down());
            }

            float var172;
            int var192;
            if (!var142 && !var157) {
                var172 = var122;
                var192 = var102;
            } else {
                var172 = this.world.getBlock(var82.up()).getAmbientOcclusionLight();
                var192 = var1.getLightColor(this.world, var82.up());
            }

            float var177;
            int var197;
            if (!var147 && !var157) {
                var177 = var127;
                var197 = var107;
            } else {
                var177 = this.world.getBlock(var87.up()).getAmbientOcclusionLight();
                var197 = var1.getLightColor(this.world, var87.up());
            }

            int var202 = var12;
            if (this.minX <= 0.0 || !this.world.getBlock(var2.west()).isSolidRender()) {
                var202 = var1.getLightColor(this.world, var2.west());
            }

            float var207 = this.world.getBlock(var2.west()).getAmbientOcclusionLight();
            float var212 = (var127 + var137 + var177 + var207) / 4.0F;
            float var215 = (var122 + var137 + var172 + var207) / 4.0F;
            float var218 = (var122 + var132 + var162 + var207) / 4.0F;
            float var221 = (var127 + var132 + var167 + var207) / 4.0F;
            var7 = (float)(
                var212 * this.maxY * this.maxZ
                    + var215 * this.maxY * (1.0 - this.maxZ)
                    + var218 * (1.0 - this.maxY) * (1.0 - this.maxZ)
                    + var221 * (1.0 - this.maxY) * this.maxZ
            );
            var8 = (float)(
                var212 * this.maxY * this.minZ
                    + var215 * this.maxY * (1.0 - this.minZ)
                    + var218 * (1.0 - this.maxY) * (1.0 - this.minZ)
                    + var221 * (1.0 - this.maxY) * this.minZ
            );
            var9 = (float)(
                var212 * this.minY * this.minZ
                    + var215 * this.minY * (1.0 - this.minZ)
                    + var218 * (1.0 - this.minY) * (1.0 - this.minZ)
                    + var221 * (1.0 - this.minY) * this.minZ
            );
            var10 = (float)(
                var212 * this.minY * this.maxZ
                    + var215 * this.minY * (1.0 - this.maxZ)
                    + var218 * (1.0 - this.minY) * (1.0 - this.maxZ)
                    + var221 * (1.0 - this.minY) * this.maxZ
            );
            int var224 = this.interpolateLightColor(var107, var117, var197, var202);
            int var227 = this.interpolateLightColor(var102, var117, var192, var202);
            int var230 = this.interpolateLightColor(var102, var112, var182, var202);
            int var233 = this.interpolateLightColor(var107, var112, var187, var202);
            this.vertex1Brightness = this.getVertexBrightness(
                var224,
                var227,
                var230,
                var233,
                this.maxY * this.maxZ,
                this.maxY * (1.0 - this.maxZ),
                (1.0 - this.maxY) * (1.0 - this.maxZ),
                (1.0 - this.maxY) * this.maxZ
            );
            this.vertex2Brightness = this.getVertexBrightness(
                var224,
                var227,
                var230,
                var233,
                this.maxY * this.minZ,
                this.maxY * (1.0 - this.minZ),
                (1.0 - this.maxY) * (1.0 - this.minZ),
                (1.0 - this.maxY) * this.minZ
            );
            this.vertex3Brightness = this.getVertexBrightness(
                var224,
                var227,
                var230,
                var233,
                this.minY * this.minZ,
                this.minY * (1.0 - this.minZ),
                (1.0 - this.minY) * (1.0 - this.minZ),
                (1.0 - this.minY) * this.minZ
            );
            this.vertex4Brightness = this.getVertexBrightness(
                var224,
                var227,
                var230,
                var233,
                this.minY * this.maxZ,
                this.minY * (1.0 - this.maxZ),
                (1.0 - this.minY) * (1.0 - this.maxZ),
                (1.0 - this.minY) * this.maxZ
            );
            if (var1.hasColor(Direction.WEST) && var11) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3 * 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4 * 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5 * 0.6F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.6F;
            }

            this.vertex1R *= var7;
            this.vertex1G *= var7;
            this.vertex1B *= var7;
            this.vertex2R *= var8;
            this.vertex2G *= var8;
            this.vertex2B *= var8;
            this.vertex3R *= var9;
            this.vertex3G *= var9;
            this.vertex3B *= var9;
            this.vertex4R *= var10;
            this.vertex4G *= var10;
            this.vertex4B *= var10;
            Sprite var238 = this.getSprite(var1, this.world, var2, Direction.WEST);
            this.tesselateWestFace(var1, var2, var238);
            var238 = var1.getModelSprite(this.world, var2, Direction.WEST);
            if (var238 != null && fancyGraphics && !this.hasForcedSprite()) {
                this.vertex1R *= var3;
                this.vertex2R *= var3;
                this.vertex3R *= var3;
                this.vertex4R *= var3;
                this.vertex1G *= var4;
                this.vertex2G *= var4;
                this.vertex3G *= var4;
                this.vertex4G *= var4;
                this.vertex1B *= var5;
                this.vertex2B *= var5;
                this.vertex3B *= var5;
                this.vertex4B *= var5;
                this.tesselateWestFace(var1, var2, var238);
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.east(), Direction.EAST)) {
            BlockPos var78 = var2;
            if (this.maxX >= 1.0) {
                var78 = var78.east();
            }

            BlockPos var83 = var78.north();
            BlockPos var88 = var78.south();
            BlockPos var93 = var78.down();
            BlockPos var98 = var78.up();
            int var103 = var1.getLightColor(this.world, var83);
            int var108 = var1.getLightColor(this.world, var88);
            int var113 = var1.getLightColor(this.world, var93);
            int var118 = var1.getLightColor(this.world, var98);
            float var123 = this.world.getBlock(var93).getAmbientOcclusionLight();
            float var128 = this.world.getBlock(var83).getAmbientOcclusionLight();
            float var133 = this.world.getBlock(var88).getAmbientOcclusionLight();
            float var138 = this.world.getBlock(var98).getAmbientOcclusionLight();
            boolean var143 = this.world.getBlock(var78.east().up()).isTranslucent();
            boolean var148 = this.world.getBlock(var78.east().down()).isTranslucent();
            boolean var153 = this.world.getBlock(var78.east().south()).isTranslucent();
            boolean var158 = this.world.getBlock(var78.east().north()).isTranslucent();
            float var163;
            int var183;
            if (!var148 && !var158) {
                var163 = var128;
                var183 = var103;
            } else {
                var163 = this.world.getBlock(var83.down()).getAmbientOcclusionLight();
                var183 = var1.getLightColor(this.world, var83.down());
            }

            float var168;
            int var188;
            if (!var148 && !var153) {
                var168 = var133;
                var188 = var108;
            } else {
                var168 = this.world.getBlock(var88.down()).getAmbientOcclusionLight();
                var188 = var1.getLightColor(this.world, var88.down());
            }

            float var173;
            int var193;
            if (!var143 && !var158) {
                var173 = var128;
                var193 = var103;
            } else {
                var173 = this.world.getBlock(var83.up()).getAmbientOcclusionLight();
                var193 = var1.getLightColor(this.world, var83.up());
            }

            float var178;
            int var198;
            if (!var143 && !var153) {
                var178 = var133;
                var198 = var108;
            } else {
                var178 = this.world.getBlock(var88.up()).getAmbientOcclusionLight();
                var198 = var1.getLightColor(this.world, var88.up());
            }

            int var203 = var12;
            if (this.maxX >= 1.0 || !this.world.getBlock(var2.east()).isSolidRender()) {
                var203 = var1.getLightColor(this.world, var2.east());
            }

            float var208 = this.world.getBlock(var2.east()).getAmbientOcclusionLight();
            float var213 = (var133 + var123 + var168 + var208) / 4.0F;
            float var216 = (var128 + var123 + var163 + var208) / 4.0F;
            float var219 = (var128 + var138 + var173 + var208) / 4.0F;
            float var222 = (var133 + var138 + var178 + var208) / 4.0F;
            var7 = (float)(
                var213 * (1.0 - this.minY) * this.maxZ
                    + var216 * (1.0 - this.minY) * (1.0 - this.maxZ)
                    + var219 * this.minY * (1.0 - this.maxZ)
                    + var222 * this.minY * this.maxZ
            );
            var8 = (float)(
                var213 * (1.0 - this.minY) * this.minZ
                    + var216 * (1.0 - this.minY) * (1.0 - this.minZ)
                    + var219 * this.minY * (1.0 - this.minZ)
                    + var222 * this.minY * this.minZ
            );
            var9 = (float)(
                var213 * (1.0 - this.maxY) * this.minZ
                    + var216 * (1.0 - this.maxY) * (1.0 - this.minZ)
                    + var219 * this.maxY * (1.0 - this.minZ)
                    + var222 * this.maxY * this.minZ
            );
            var10 = (float)(
                var213 * (1.0 - this.maxY) * this.maxZ
                    + var216 * (1.0 - this.maxY) * (1.0 - this.maxZ)
                    + var219 * this.maxY * (1.0 - this.maxZ)
                    + var222 * this.maxY * this.maxZ
            );
            int var225 = this.interpolateLightColor(var108, var113, var188, var203);
            int var228 = this.interpolateLightColor(var108, var118, var198, var203);
            int var231 = this.interpolateLightColor(var103, var118, var193, var203);
            int var234 = this.interpolateLightColor(var103, var113, var183, var203);
            this.vertex1Brightness = this.getVertexBrightness(
                var225,
                var234,
                var231,
                var228,
                (1.0 - this.minY) * this.maxZ,
                (1.0 - this.minY) * (1.0 - this.maxZ),
                this.minY * (1.0 - this.maxZ),
                this.minY * this.maxZ
            );
            this.vertex2Brightness = this.getVertexBrightness(
                var225,
                var234,
                var231,
                var228,
                (1.0 - this.minY) * this.minZ,
                (1.0 - this.minY) * (1.0 - this.minZ),
                this.minY * (1.0 - this.minZ),
                this.minY * this.minZ
            );
            this.vertex3Brightness = this.getVertexBrightness(
                var225,
                var234,
                var231,
                var228,
                (1.0 - this.maxY) * this.minZ,
                (1.0 - this.maxY) * (1.0 - this.minZ),
                this.maxY * (1.0 - this.minZ),
                this.maxY * this.minZ
            );
            this.vertex4Brightness = this.getVertexBrightness(
                var225,
                var234,
                var231,
                var228,
                (1.0 - this.maxY) * this.maxZ,
                (1.0 - this.maxY) * (1.0 - this.maxZ),
                this.maxY * (1.0 - this.maxZ),
                this.maxY * this.maxZ
            );
            if (var1.hasColor(Direction.EAST) && var11) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3 * 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4 * 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5 * 0.6F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.6F;
            }

            this.vertex1R *= var7;
            this.vertex1G *= var7;
            this.vertex1B *= var7;
            this.vertex2R *= var8;
            this.vertex2G *= var8;
            this.vertex2B *= var8;
            this.vertex3R *= var9;
            this.vertex3G *= var9;
            this.vertex3B *= var9;
            this.vertex4R *= var10;
            this.vertex4G *= var10;
            this.vertex4B *= var10;
            Sprite var240 = this.getSprite(var1, this.world, var2, Direction.EAST);
            this.tesselateEastFace(var1, var2, var240);
            var240 = var1.getModelSprite(this.world, var2, Direction.EAST);
            if (var240 != null && fancyGraphics && !this.hasForcedSprite()) {
                this.vertex1R *= var3;
                this.vertex2R *= var3;
                this.vertex3R *= var3;
                this.vertex4R *= var3;
                this.vertex1G *= var4;
                this.vertex2G *= var4;
                this.vertex3G *= var4;
                this.vertex4G *= var4;
                this.vertex1B *= var5;
                this.vertex2B *= var5;
                this.vertex3B *= var5;
                this.vertex4B *= var5;
                this.tesselateEastFace(var1, var2, var240);
            }

            var6 = true;
        }

        this.ambientOcclusion = false;
        return var6;
    }

    private int interpolateLightColor(int var1, int var2, int var3, int var4) {
        if (var1 == 0) {
            var1 = var4;
        }

        if (var2 == 0) {
            var2 = var4;
        }

        if (var3 == 0) {
            var3 = var4;
        }

        return var1 + var2 + var3 + var4 >> 2 & 16711935;
    }

    private int getVertexBrightness(int var1, int var2, int var3, int var4, double var5, double var7, double var9, double var11) {
        int var13 = (int)((var1 >> 16 & 0xFF) * var5 + (var2 >> 16 & 0xFF) * var7 + (var3 >> 16 & 0xFF) * var9 + (var4 >> 16 & 0xFF) * var11) & 0xFF;
        int var14 = (int)((var1 & 0xFF) * var5 + (var2 & 0xFF) * var7 + (var3 & 0xFF) * var9 + (var4 & 0xFF) * var11) & 0xFF;
        return var13 << 16 | var14;
    }

    public boolean tesselateWithoutAmbientOcclusion(Block var1, BlockPos var2, float var3, float var4, float var5) {
        this.ambientOcclusion = false;
        Tesselator var6 = Tesselator.INSTANCE;
        boolean var7 = false;
        float var8 = 0.5F;
        float var9 = 1.0F;
        float var10 = 0.8F;
        float var11 = 0.6F;
        float var12 = var9 * var3;
        float var13 = var9 * var4;
        float var14 = var9 * var5;
        float var15 = var8;
        float var16 = var10;
        float var17 = var11;
        float var18 = var8;
        float var19 = var10;
        float var20 = var11;
        float var21 = var8;
        float var22 = var10;
        float var23 = var11;
        if (var1 != Blocks.GRASS) {
            var15 *= var3;
            var16 *= var3;
            var17 *= var3;
            var18 *= var4;
            var19 *= var4;
            var20 *= var4;
            var21 *= var5;
            var22 *= var5;
            var23 *= var5;
        }

        int var24 = var1.getLightColor(this.world, var2);
        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.down(), Direction.DOWN)) {
            var6.brightness(this.minY > 0.0 ? var24 : var1.getLightColor(this.world, var2.down()));
            var6.color(var15, var18, var21);
            this.tesselateBottomFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.DOWN));
            Sprite var25 = var1.getModelSprite(this.world, var2, Direction.DOWN);
            if (var25 != null && fancyGraphics && !this.hasForcedSprite()) {
                var6.color(var15 * var3, var18 * var4, var21 * var5);
                this.tesselateBottomFace(var1, var2, var25);
            }

            var7 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.up(), Direction.UP)) {
            var6.brightness(this.maxY < 1.0 ? var24 : var1.getLightColor(this.world, var2.up()));
            var6.color(var12, var13, var14);
            this.tesselateTopFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.UP));
            Sprite var26 = var1.getModelSprite(this.world, var2, Direction.UP);
            if (var26 != null && fancyGraphics && !this.hasForcedSprite()) {
                var6.color(var12 * var3, var13 * var4, var14 * var5);
                this.tesselateNorthFace(var1, var2, var26);
            }

            var7 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.north(), Direction.NORTH)) {
            var6.brightness(this.minZ > 0.0 ? var24 : var1.getLightColor(this.world, var2.north()));
            var6.color(var16, var19, var22);
            Sprite var27 = this.getSprite(var1, this.world, var2, Direction.NORTH);
            this.tesselateNorthFace(var1, var2, var27);
            var27 = var1.getModelSprite(this.world, var2, Direction.NORTH);
            if (var27 != null && fancyGraphics && !this.hasForcedSprite()) {
                var6.color(var16 * var3, var19 * var4, var22 * var5);
                this.tesselateNorthFace(var1, var2, var27);
            }

            var7 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.south(), Direction.SOUTH)) {
            var6.brightness(this.maxZ < 1.0 ? var24 : var1.getLightColor(this.world, var2.south()));
            var6.color(var16, var19, var22);
            Sprite var29 = this.getSprite(var1, this.world, var2, Direction.SOUTH);
            this.tesselateSouthFace(var1, var2, var29);
            var29 = var1.getModelSprite(this.world, var2, Direction.SOUTH);
            if (var29 != null && fancyGraphics && !this.hasForcedSprite()) {
                var6.color(var16 * var3, var19 * var4, var22 * var5);
                this.tesselateSouthFace(var1, var2, var29);
            }

            var7 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.west(), Direction.WEST)) {
            var6.brightness(this.minX > 0.0 ? var24 : var1.getLightColor(this.world, var2.west()));
            var6.color(var17, var20, var23);
            Sprite var31 = this.getSprite(var1, this.world, var2, Direction.WEST);
            this.tesselateWestFace(var1, var2, var31);
            var31 = var1.getModelSprite(this.world, var2, Direction.WEST);
            if (var31 != null && fancyGraphics && !this.hasForcedSprite()) {
                var6.color(var17 * var3, var20 * var4, var23 * var5);
                this.tesselateWestFace(var1, var2, var31);
            }

            var7 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.east(), Direction.EAST)) {
            var6.brightness(this.maxX < 1.0 ? var24 : var1.getLightColor(this.world, var2.east()));
            var6.color(var17, var20, var23);
            Sprite var33 = this.getSprite(var1, this.world, var2, Direction.EAST);
            this.tesselateEastFace(var1, var2, var33);
            var33 = var1.getModelSprite(this.world, var2, Direction.EAST);
            if (var33 != null && fancyGraphics && !this.hasForcedSprite()) {
                var6.color(var17 * var3, var20 * var4, var23 * var5);
                this.tesselateEastFace(var1, var2, var33);
            }

            var7 = true;
        }

        return var7;
    }

    public void tesselateBottomFace(Block var1, BlockPos var2, Sprite var3) {
        this.tesselateBottomFace(var1, var2.getX(), var2.getY(), var2.getZ(), var3);
    }

    public void tesselateBottomFace(Block var1, double var2, double var4, double var6, Sprite var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.hasForcedSprite()) {
            var8 = this.forcedSprite;
        }

        double var10 = var8.getU(this.minX * 16.0);
        double var12 = var8.getU(this.maxX * 16.0);
        double var14 = var8.getV(this.minZ * 16.0);
        double var16 = var8.getV(this.maxZ * 16.0);
        if (this.minX < 0.0 || this.maxX > 1.0) {
            var10 = var8.getUMin();
            var12 = var8.getUMax();
        }

        if (this.minZ < 0.0 || this.maxZ > 1.0) {
            var14 = var8.getVMin();
            var16 = var8.getVMax();
        }

        double var18 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.bottomFaceRotation == 2) {
            var10 = var8.getU(this.minZ * 16.0);
            var14 = var8.getV(16.0 - this.maxX * 16.0);
            var12 = var8.getU(this.maxZ * 16.0);
            var16 = var8.getV(16.0 - this.minX * 16.0);
            var22 = var14;
            var24 = var16;
            var18 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.bottomFaceRotation == 1) {
            var10 = var8.getU(16.0 - this.maxZ * 16.0);
            var14 = var8.getV(this.minX * 16.0);
            var12 = var8.getU(16.0 - this.minZ * 16.0);
            var16 = var8.getV(this.maxX * 16.0);
            var18 = var12;
            var20 = var10;
            var10 = var18;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.bottomFaceRotation == 3) {
            var10 = var8.getU(16.0 - this.minX * 16.0);
            var12 = var8.getU(16.0 - this.maxX * 16.0);
            var14 = var8.getV(16.0 - this.minZ * 16.0);
            var16 = var8.getV(16.0 - this.maxZ * 16.0);
            var18 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.minX;
        double var28 = var2 + this.maxX;
        double var30 = var4 + this.minY;
        double var32 = var6 + this.minZ;
        double var34 = var6 + this.maxZ;
        if (this.flipDepth) {
            var26 = var2 + this.maxX;
            var28 = var2 + this.minX;
        }

        if (this.ambientOcclusion) {
            var9.color(this.vertex1R, this.vertex1G, this.vertex1B);
            var9.brightness(this.vertex1Brightness);
            var9.vertex(var26, var30, var34, var20, var24);
            var9.color(this.vertex2R, this.vertex2G, this.vertex2B);
            var9.brightness(this.vertex2Brightness);
            var9.vertex(var26, var30, var32, var10, var14);
            var9.color(this.vertex3R, this.vertex3G, this.vertex3B);
            var9.brightness(this.vertex3Brightness);
            var9.vertex(var28, var30, var32, var18, var22);
            var9.color(this.vertex4R, this.vertex4G, this.vertex4B);
            var9.brightness(this.vertex4Brightness);
            var9.vertex(var28, var30, var34, var12, var16);
        } else {
            var9.vertex(var26, var30, var34, var20, var24);
            var9.vertex(var26, var30, var32, var10, var14);
            var9.vertex(var28, var30, var32, var18, var22);
            var9.vertex(var28, var30, var34, var12, var16);
        }
    }

    public void tesselateTopFace(Block var1, BlockPos var2, Sprite var3) {
        this.tesselateTopFace(var1, var2.getX(), var2.getY(), var2.getZ(), var3);
    }

    public void tesselateTopFace(Block var1, double var2, double var4, double var6, Sprite var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.hasForcedSprite()) {
            var8 = this.forcedSprite;
        }

        double var10 = var8.getU(this.minX * 16.0);
        double var12 = var8.getU(this.maxX * 16.0);
        double var14 = var8.getV(this.minZ * 16.0);
        double var16 = var8.getV(this.maxZ * 16.0);
        if (this.minX < 0.0 || this.maxX > 1.0) {
            var10 = var8.getUMin();
            var12 = var8.getUMax();
        }

        if (this.minZ < 0.0 || this.maxZ > 1.0) {
            var14 = var8.getVMin();
            var16 = var8.getVMax();
        }

        double var18 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.topFaceRotation == 1) {
            var10 = var8.getU(this.minZ * 16.0);
            var14 = var8.getV(16.0 - this.maxX * 16.0);
            var12 = var8.getU(this.maxZ * 16.0);
            var16 = var8.getV(16.0 - this.minX * 16.0);
            var22 = var14;
            var24 = var16;
            var18 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.topFaceRotation == 2) {
            var10 = var8.getU(16.0 - this.maxZ * 16.0);
            var14 = var8.getV(this.minX * 16.0);
            var12 = var8.getU(16.0 - this.minZ * 16.0);
            var16 = var8.getV(this.maxX * 16.0);
            var18 = var12;
            var20 = var10;
            var10 = var18;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.topFaceRotation == 3) {
            var10 = var8.getU(16.0 - this.minX * 16.0);
            var12 = var8.getU(16.0 - this.maxX * 16.0);
            var14 = var8.getV(16.0 - this.minZ * 16.0);
            var16 = var8.getV(16.0 - this.maxZ * 16.0);
            var18 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.minX;
        double var28 = var2 + this.maxX;
        double var30 = var4 + this.maxY;
        double var32 = var6 + this.minZ;
        double var34 = var6 + this.maxZ;
        if (this.flipDepth) {
            var26 = var2 + this.maxX;
            var28 = var2 + this.minX;
        }

        if (this.ambientOcclusion) {
            var9.color(this.vertex1R, this.vertex1G, this.vertex1B);
            var9.brightness(this.vertex1Brightness);
            var9.vertex(var28, var30, var34, var12, var16);
            var9.color(this.vertex2R, this.vertex2G, this.vertex2B);
            var9.brightness(this.vertex2Brightness);
            var9.vertex(var28, var30, var32, var18, var22);
            var9.color(this.vertex3R, this.vertex3G, this.vertex3B);
            var9.brightness(this.vertex3Brightness);
            var9.vertex(var26, var30, var32, var10, var14);
            var9.color(this.vertex4R, this.vertex4G, this.vertex4B);
            var9.brightness(this.vertex4Brightness);
            var9.vertex(var26, var30, var34, var20, var24);
        } else {
            var9.vertex(var28, var30, var34, var12, var16);
            var9.vertex(var28, var30, var32, var18, var22);
            var9.vertex(var26, var30, var32, var10, var14);
            var9.vertex(var26, var30, var34, var20, var24);
        }
    }

    public void tesselateNorthFace(Block var1, BlockPos var2, Sprite var3) {
        this.tesselateNorthFace(var1, var2.getX(), var2.getY(), var2.getZ(), var3);
    }

    public void tesselateNorthFace(Block var1, double var2, double var4, double var6, Sprite var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.hasForcedSprite()) {
            var8 = this.forcedSprite;
        }

        double var10 = var8.getU(this.minX * 16.0);
        double var12 = var8.getU(this.maxX * 16.0);
        if (this.f_45954551) {
            var12 = var8.getU((1.0 - this.minX) * 16.0);
            var10 = var8.getU((1.0 - this.maxX) * 16.0);
        }

        double var14 = var8.getV(16.0 - this.maxY * 16.0);
        double var16 = var8.getV(16.0 - this.minY * 16.0);
        if (this.renderFlipped) {
            double var18 = var10;
            var10 = var12;
            var12 = var18;
        }

        if (this.minX < 0.0 || this.maxX > 1.0) {
            var10 = var8.getUMin();
            var12 = var8.getUMax();
        }

        if (this.minY < 0.0 || this.maxY > 1.0) {
            var14 = var8.getVMin();
            var16 = var8.getVMax();
        }

        double var40 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.northFaceRotation == 2) {
            var10 = var8.getU(this.minY * 16.0);
            var12 = var8.getU(this.maxY * 16.0);
            var14 = var8.getV(16.0 - this.minX * 16.0);
            var16 = var8.getV(16.0 - this.maxX * 16.0);
            var22 = var14;
            var24 = var16;
            var40 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.northFaceRotation == 1) {
            var10 = var8.getU(16.0 - this.maxY * 16.0);
            var12 = var8.getU(16.0 - this.minY * 16.0);
            var14 = var8.getV(this.maxX * 16.0);
            var16 = var8.getV(this.minX * 16.0);
            var40 = var12;
            var20 = var10;
            var10 = var40;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.northFaceRotation == 3) {
            var10 = var8.getU(16.0 - this.minX * 16.0);
            var12 = var8.getU(16.0 - this.maxX * 16.0);
            var14 = var8.getV(this.maxY * 16.0);
            var16 = var8.getV(this.minY * 16.0);
            var40 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.minX;
        double var28 = var2 + this.maxX;
        double var30 = var4 + this.minY;
        double var32 = var4 + this.maxY;
        double var34 = var6 + this.minZ;
        if (this.flipDepth) {
            var26 = var2 + this.maxX;
            var28 = var2 + this.minX;
        }

        if (this.ambientOcclusion) {
            var9.color(this.vertex1R, this.vertex1G, this.vertex1B);
            var9.brightness(this.vertex1Brightness);
            var9.vertex(var26, var32, var34, var40, var22);
            var9.color(this.vertex2R, this.vertex2G, this.vertex2B);
            var9.brightness(this.vertex2Brightness);
            var9.vertex(var28, var32, var34, var10, var14);
            var9.color(this.vertex3R, this.vertex3G, this.vertex3B);
            var9.brightness(this.vertex3Brightness);
            var9.vertex(var28, var30, var34, var20, var24);
            var9.color(this.vertex4R, this.vertex4G, this.vertex4B);
            var9.brightness(this.vertex4Brightness);
            var9.vertex(var26, var30, var34, var12, var16);
        } else {
            var9.vertex(var26, var32, var34, var40, var22);
            var9.vertex(var28, var32, var34, var10, var14);
            var9.vertex(var28, var30, var34, var20, var24);
            var9.vertex(var26, var30, var34, var12, var16);
        }
    }

    public void tesselateSouthFace(Block var1, BlockPos var2, Sprite var3) {
        this.tesselateSouthFace(var1, var2.getX(), var2.getY(), var2.getZ(), var3);
    }

    public void tesselateSouthFace(Block var1, double var2, double var4, double var6, Sprite var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.hasForcedSprite()) {
            var8 = this.forcedSprite;
        }

        double var10 = var8.getU(this.minX * 16.0);
        double var12 = var8.getU(this.maxX * 16.0);
        double var14 = var8.getV(16.0 - this.maxY * 16.0);
        double var16 = var8.getV(16.0 - this.minY * 16.0);
        if (this.renderFlipped) {
            double var18 = var10;
            var10 = var12;
            var12 = var18;
        }

        if (this.minX < 0.0 || this.maxX > 1.0) {
            var10 = var8.getUMin();
            var12 = var8.getUMax();
        }

        if (this.minY < 0.0 || this.maxY > 1.0) {
            var14 = var8.getVMin();
            var16 = var8.getVMax();
        }

        double var40 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.southFaceRotation == 1) {
            var10 = var8.getU(this.minY * 16.0);
            var16 = var8.getV(16.0 - this.minX * 16.0);
            var12 = var8.getU(this.maxY * 16.0);
            var14 = var8.getV(16.0 - this.maxX * 16.0);
            var22 = var14;
            var24 = var16;
            var40 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.southFaceRotation == 2) {
            var10 = var8.getU(16.0 - this.maxY * 16.0);
            var14 = var8.getV(this.minX * 16.0);
            var12 = var8.getU(16.0 - this.minY * 16.0);
            var16 = var8.getV(this.maxX * 16.0);
            var40 = var12;
            var20 = var10;
            var10 = var40;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.southFaceRotation == 3) {
            var10 = var8.getU(16.0 - this.minX * 16.0);
            var12 = var8.getU(16.0 - this.maxX * 16.0);
            var14 = var8.getV(this.maxY * 16.0);
            var16 = var8.getV(this.minY * 16.0);
            var40 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.minX;
        double var28 = var2 + this.maxX;
        double var30 = var4 + this.minY;
        double var32 = var4 + this.maxY;
        double var34 = var6 + this.maxZ;
        if (this.flipDepth) {
            var26 = var2 + this.maxX;
            var28 = var2 + this.minX;
        }

        if (this.ambientOcclusion) {
            var9.color(this.vertex1R, this.vertex1G, this.vertex1B);
            var9.brightness(this.vertex1Brightness);
            var9.vertex(var26, var32, var34, var10, var14);
            var9.color(this.vertex2R, this.vertex2G, this.vertex2B);
            var9.brightness(this.vertex2Brightness);
            var9.vertex(var26, var30, var34, var20, var24);
            var9.color(this.vertex3R, this.vertex3G, this.vertex3B);
            var9.brightness(this.vertex3Brightness);
            var9.vertex(var28, var30, var34, var12, var16);
            var9.color(this.vertex4R, this.vertex4G, this.vertex4B);
            var9.brightness(this.vertex4Brightness);
            var9.vertex(var28, var32, var34, var40, var22);
        } else {
            var9.vertex(var26, var32, var34, var10, var14);
            var9.vertex(var26, var30, var34, var20, var24);
            var9.vertex(var28, var30, var34, var12, var16);
            var9.vertex(var28, var32, var34, var40, var22);
        }
    }

    public void tesselateWestFace(Block var1, BlockPos var2, Sprite var3) {
        this.tesselateWestFace(var1, var2.getX(), var2.getY(), var2.getZ(), var3);
    }

    public void tesselateWestFace(Block var1, double var2, double var4, double var6, Sprite var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.hasForcedSprite()) {
            var8 = this.forcedSprite;
        }

        double var10 = var8.getU(this.minZ * 16.0);
        double var12 = var8.getU(this.maxZ * 16.0);
        double var14 = var8.getV(16.0 - this.maxY * 16.0);
        double var16 = var8.getV(16.0 - this.minY * 16.0);
        if (this.renderFlipped) {
            double var18 = var10;
            var10 = var12;
            var12 = var18;
        }

        if (this.minZ < 0.0 || this.maxZ > 1.0) {
            var10 = var8.getUMin();
            var12 = var8.getUMax();
        }

        if (this.minY < 0.0 || this.maxY > 1.0) {
            var14 = var8.getVMin();
            var16 = var8.getVMax();
        }

        double var40 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.eastFaceRotation == 1) {
            var10 = var8.getU(this.minY * 16.0);
            var14 = var8.getV(16.0 - this.maxZ * 16.0);
            var12 = var8.getU(this.maxY * 16.0);
            var16 = var8.getV(16.0 - this.minZ * 16.0);
            var22 = var14;
            var24 = var16;
            var40 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.eastFaceRotation == 2) {
            var10 = var8.getU(16.0 - this.maxY * 16.0);
            var14 = var8.getV(this.minZ * 16.0);
            var12 = var8.getU(16.0 - this.minY * 16.0);
            var16 = var8.getV(this.maxZ * 16.0);
            var40 = var12;
            var20 = var10;
            var10 = var40;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.eastFaceRotation == 3) {
            var10 = var8.getU(16.0 - this.minZ * 16.0);
            var12 = var8.getU(16.0 - this.maxZ * 16.0);
            var14 = var8.getV(this.maxY * 16.0);
            var16 = var8.getV(this.minY * 16.0);
            var40 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.minX;
        double var28 = var4 + this.minY;
        double var30 = var4 + this.maxY;
        double var32 = var6 + this.minZ;
        double var34 = var6 + this.maxZ;
        if (this.flipDepth) {
            var32 = var6 + this.maxZ;
            var34 = var6 + this.minZ;
        }

        if (this.ambientOcclusion) {
            var9.color(this.vertex1R, this.vertex1G, this.vertex1B);
            var9.brightness(this.vertex1Brightness);
            var9.vertex(var26, var30, var34, var40, var22);
            var9.color(this.vertex2R, this.vertex2G, this.vertex2B);
            var9.brightness(this.vertex2Brightness);
            var9.vertex(var26, var30, var32, var10, var14);
            var9.color(this.vertex3R, this.vertex3G, this.vertex3B);
            var9.brightness(this.vertex3Brightness);
            var9.vertex(var26, var28, var32, var20, var24);
            var9.color(this.vertex4R, this.vertex4G, this.vertex4B);
            var9.brightness(this.vertex4Brightness);
            var9.vertex(var26, var28, var34, var12, var16);
        } else {
            var9.vertex(var26, var30, var34, var40, var22);
            var9.vertex(var26, var30, var32, var10, var14);
            var9.vertex(var26, var28, var32, var20, var24);
            var9.vertex(var26, var28, var34, var12, var16);
        }
    }

    public void tesselateEastFace(Block var1, BlockPos var2, Sprite var3) {
        this.tesselateEastFace(var1, var2.getX(), var2.getY(), var2.getZ(), var3);
    }

    public void tesselateEastFace(Block var1, double var2, double var4, double var6, Sprite var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.hasForcedSprite()) {
            var8 = this.forcedSprite;
        }

        double var10 = var8.getU(this.minZ * 16.0);
        double var12 = var8.getU(this.maxZ * 16.0);
        if (this.f_45954551) {
            var12 = var8.getU((1.0 - this.minZ) * 16.0);
            var10 = var8.getU((1.0 - this.maxZ) * 16.0);
        }

        double var14 = var8.getV(16.0 - this.maxY * 16.0);
        double var16 = var8.getV(16.0 - this.minY * 16.0);
        if (this.renderFlipped) {
            double var18 = var10;
            var10 = var12;
            var12 = var18;
        }

        if (this.minZ < 0.0 || this.maxZ > 1.0) {
            var10 = var8.getUMin();
            var12 = var8.getUMax();
        }

        if (this.minY < 0.0 || this.maxY > 1.0) {
            var14 = var8.getVMin();
            var16 = var8.getVMax();
        }

        double var40 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.westFaceRotation == 2) {
            var10 = var8.getU(this.minY * 16.0);
            var14 = var8.getV(16.0 - this.minZ * 16.0);
            var12 = var8.getU(this.maxY * 16.0);
            var16 = var8.getV(16.0 - this.maxZ * 16.0);
            var22 = var14;
            var24 = var16;
            var40 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.westFaceRotation == 1) {
            var10 = var8.getU(16.0 - this.maxY * 16.0);
            var14 = var8.getV(this.maxZ * 16.0);
            var12 = var8.getU(16.0 - this.minY * 16.0);
            var16 = var8.getV(this.minZ * 16.0);
            var40 = var12;
            var20 = var10;
            var10 = var40;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.westFaceRotation == 3) {
            var10 = var8.getU(16.0 - this.minZ * 16.0);
            var12 = var8.getU(16.0 - this.maxZ * 16.0);
            var14 = var8.getV(this.maxY * 16.0);
            var16 = var8.getV(this.minY * 16.0);
            var40 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.maxX;
        double var28 = var4 + this.minY;
        double var30 = var4 + this.maxY;
        double var32 = var6 + this.minZ;
        double var34 = var6 + this.maxZ;
        if (this.flipDepth) {
            var32 = var6 + this.maxZ;
            var34 = var6 + this.minZ;
        }

        if (this.ambientOcclusion) {
            var9.color(this.vertex1R, this.vertex1G, this.vertex1B);
            var9.brightness(this.vertex1Brightness);
            var9.vertex(var26, var28, var34, var20, var24);
            var9.color(this.vertex2R, this.vertex2G, this.vertex2B);
            var9.brightness(this.vertex2Brightness);
            var9.vertex(var26, var28, var32, var12, var16);
            var9.color(this.vertex3R, this.vertex3G, this.vertex3B);
            var9.brightness(this.vertex3Brightness);
            var9.vertex(var26, var30, var32, var40, var22);
            var9.color(this.vertex4R, this.vertex4G, this.vertex4B);
            var9.brightness(this.vertex4Brightness);
            var9.vertex(var26, var30, var34, var10, var14);
        } else {
            var9.vertex(var26, var28, var34, var20, var24);
            var9.vertex(var26, var28, var32, var12, var16);
            var9.vertex(var26, var30, var32, var40, var22);
            var9.vertex(var26, var30, var34, var10, var14);
        }
    }

    protected void glColor(Block var1, int var2, float var3) {
        if (this.updateColor) {
            int var4 = var1.getColor(var2);
            if (var1 == Blocks.GRASS) {
                var4 = 16777215;
            }

            float var5 = (var4 >> 16 & 0xFF) / 255.0F;
            float var6 = (var4 >> 8 & 0xFF) / 255.0F;
            float var7 = (var4 & 0xFF) / 255.0F;
            GL11.glColor4f(var5 * var3, var6 * var3, var7 * var3, 1.0F);
        }
    }

    public void tesselateAsItem(Block var1, int var2, float var3) {
        Tesselator var4 = Tesselator.INSTANCE;
        boolean var5 = var1 == Blocks.GRASS;
        int var6 = var1.getRenderType();
        if (var1 == Blocks.DISPENSER || var1 == Blocks.DROPPER || var1 == Blocks.FURNACE) {
            var2 = 3;
        } else if (var6 == 16) {
            var2 = Direction.UP.getId();
        }

        this.glColor(var1, var2, var3);
        this.prepare(var1);
        var1.resetShape();
        this.prepare(var1);
        GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        var4.begin();
        var4.normal(0.0F, -1.0F, 0.0F);
        this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN, var2));
        var4.end();
        if (var5 && this.updateColor) {
            int var7 = var1.getColor(var2);
            float var8 = (var7 >> 16 & 0xFF) / 255.0F;
            float var9 = (var7 >> 8 & 0xFF) / 255.0F;
            float var10 = (var7 & 0xFF) / 255.0F;
            GL11.glColor4f(var8 * var3, var9 * var3, var10 * var3, 1.0F);
        }

        var4.begin();
        var4.normal(0.0F, 1.0F, 0.0F);
        this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP, var2));
        var4.end();
        if (var5 && this.updateColor) {
            GL11.glColor4f(var3, var3, var3, 1.0F);
        }

        var4.begin();
        var4.normal(0.0F, 0.0F, -1.0F);
        this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH, var2));
        var4.end();
        var4.begin();
        var4.normal(0.0F, 0.0F, 1.0F);
        this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH, var2));
        var4.end();
        var4.begin();
        var4.normal(-1.0F, 0.0F, 0.0F);
        this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST, var2));
        var4.end();
        var4.begin();
        var4.normal(1.0F, 0.0F, 0.0F);
        this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST, var2));
        var4.end();
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
    }

    public Sprite getSprite(Block var1, WorldView var2, BlockPos var3, Direction var4) {
        return this.getSpriteOrMissing(var1.getSprite(var2, var3, var4));
    }

    public Sprite getSprite(Block var1, Direction var2, int var3) {
        return this.getSpriteOrMissing(var1.getSprite(var2, var3));
    }

    public Sprite getSprite(Block var1, Direction var2) {
        return this.getSpriteOrMissing(var1.getSprite(var2));
    }

    public Sprite getTopSprite(Block var1) {
        return this.getSpriteOrMissing(var1.getSprite(Direction.UP));
    }

    public Sprite getSpriteOrMissing(Sprite var1) {
        if (var1 == null) {
            var1 = ((TextureAtlas)Minecraft.getInstance().getTextureManager().get(TextureAtlas.BLOCKS_LOCATION)).getSprite("missingno");
        }

        return var1;
    }
}

