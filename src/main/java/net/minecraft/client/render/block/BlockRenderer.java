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
import net.minecraft.util.math.Direction__AxisDirection;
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
    protected double[] faceShape = new double[Direction.values().length * 2];
    protected double[] textureDelta = new double[Direction.values().length * 2];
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
    private final BlockRenderer__AmbientOcclusionFace ambientOcclusionFace = new BlockRenderer__AmbientOcclusionFace(this);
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
    protected final double[] textureU = new double[4];
    protected final double[] textureV = new double[4];
    protected final double[] vertices = new double[6];
    protected BlockRenderer__Rotation[] faceRotations = new BlockRenderer__Rotation[6];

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
            this.faceShape[Direction.WEST.getId()] = var1;
            this.faceShape[Direction.EAST.getId()] = var7;
            this.faceShape[Direction.DOWN.getId()] = var3;
            this.faceShape[Direction.UP.getId()] = var9;
            this.faceShape[Direction.NORTH.getId()] = var5;
            this.faceShape[Direction.SOUTH.getId()] = var11;
            this.faceShape[Direction.values().length + Direction.WEST.getId()] = 1.0 - var1;
            this.faceShape[Direction.values().length + Direction.EAST.getId()] = 1.0 - var7;
            this.faceShape[Direction.values().length + Direction.DOWN.getId()] = 1.0 - var3;
            this.faceShape[Direction.values().length + Direction.UP.getId()] = 1.0 - var9;
            this.faceShape[Direction.values().length + Direction.NORTH.getId()] = 1.0 - var5;
            this.faceShape[Direction.values().length + Direction.SOUTH.getId()] = 1.0 - var11;
            this.textureDelta[Direction.WEST.getId()] = var1 * 16.0;
            this.textureDelta[Direction.EAST.getId()] = var7 * 16.0;
            this.textureDelta[Direction.DOWN.getId()] = var3 * 16.0;
            this.textureDelta[Direction.UP.getId()] = var9 * 16.0;
            this.textureDelta[Direction.NORTH.getId()] = var5 * 16.0;
            this.textureDelta[Direction.SOUTH.getId()] = var11 * 16.0;
            this.textureDelta[Direction.values().length + Direction.WEST.getId()] = 16.0 - this.textureDelta[Direction.WEST.getId()];
            this.textureDelta[Direction.values().length + Direction.EAST.getId()] = 16.0 - this.textureDelta[Direction.EAST.getId()];
            this.textureDelta[Direction.values().length + Direction.DOWN.getId()] = 16.0 - this.textureDelta[Direction.DOWN.getId()];
            this.textureDelta[Direction.values().length + Direction.UP.getId()] = 16.0 - this.textureDelta[Direction.UP.getId()];
            this.textureDelta[Direction.values().length + Direction.NORTH.getId()] = 16.0 - this.textureDelta[Direction.NORTH.getId()];
            this.textureDelta[Direction.values().length + Direction.SOUTH.getId()] = 16.0 - this.textureDelta[Direction.SOUTH.getId()];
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
            this.faceShape[Direction.WEST.getId()] = var1.getMinX();
            this.faceShape[Direction.EAST.getId()] = var1.getMaxX();
            this.faceShape[Direction.DOWN.getId()] = var1.getMinY();
            this.faceShape[Direction.UP.getId()] = var1.getMaxY();
            this.faceShape[Direction.NORTH.getId()] = var1.getMinZ();
            this.faceShape[Direction.SOUTH.getId()] = var1.getMaxZ();
            this.faceShape[Direction.values().length + Direction.WEST.getId()] = 1.0 - var1.getMinX();
            this.faceShape[Direction.values().length + Direction.EAST.getId()] = 1.0 - var1.getMaxX();
            this.faceShape[Direction.values().length + Direction.DOWN.getId()] = 1.0 - var1.getMinY();
            this.faceShape[Direction.values().length + Direction.UP.getId()] = 1.0 - var1.getMaxY();
            this.faceShape[Direction.values().length + Direction.NORTH.getId()] = 1.0 - var1.getMinZ();
            this.faceShape[Direction.values().length + Direction.SOUTH.getId()] = 1.0 - var1.getMaxZ();
            this.textureDelta[Direction.WEST.getId()] = var1.getMinX() * 16.0;
            this.textureDelta[Direction.EAST.getId()] = var1.getMaxX() * 16.0;
            this.textureDelta[Direction.DOWN.getId()] = var1.getMinY() * 16.0;
            this.textureDelta[Direction.UP.getId()] = var1.getMaxY() * 16.0;
            this.textureDelta[Direction.NORTH.getId()] = var1.getMinZ() * 16.0;
            this.textureDelta[Direction.SOUTH.getId()] = var1.getMaxZ() * 16.0;
            this.textureDelta[Direction.values().length + Direction.WEST.getId()] = 16.0 - this.textureDelta[Direction.WEST.getId()];
            this.textureDelta[Direction.values().length + Direction.EAST.getId()] = 16.0 - this.textureDelta[Direction.EAST.getId()];
            this.textureDelta[Direction.values().length + Direction.DOWN.getId()] = 16.0 - this.textureDelta[Direction.DOWN.getId()];
            this.textureDelta[Direction.values().length + Direction.UP.getId()] = 16.0 - this.textureDelta[Direction.UP.getId()];
            this.textureDelta[Direction.values().length + Direction.NORTH.getId()] = 16.0 - this.textureDelta[Direction.NORTH.getId()];
            this.textureDelta[Direction.values().length + Direction.SOUTH.getId()] = 16.0 - this.textureDelta[Direction.SOUTH.getId()];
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

    public void prepareInItemFrame(double var1, double var3, double var5, double var7, double var9, double var11) {
        this.faceShape[Direction.WEST.getId()] = var1;
        this.faceShape[Direction.EAST.getId()] = var7;
        this.faceShape[Direction.DOWN.getId()] = var3;
        this.faceShape[Direction.UP.getId()] = var9;
        this.faceShape[Direction.NORTH.getId()] = var5;
        this.faceShape[Direction.SOUTH.getId()] = var11;
        this.faceShape[Direction.values().length + Direction.WEST.getId()] = 1.0 - var1;
        this.faceShape[Direction.values().length + Direction.EAST.getId()] = 1.0 - var7;
        this.faceShape[Direction.values().length + Direction.DOWN.getId()] = 1.0 - var3;
        this.faceShape[Direction.values().length + Direction.UP.getId()] = 1.0 - var9;
        this.faceShape[Direction.values().length + Direction.NORTH.getId()] = 1.0 - var5;
        this.faceShape[Direction.values().length + Direction.SOUTH.getId()] = 1.0 - var11;
        this.textureDelta[Direction.WEST.getId()] = var1 * 16.0;
        this.textureDelta[Direction.EAST.getId()] = var7 * 16.0;
        this.textureDelta[Direction.DOWN.getId()] = var3 * 16.0;
        this.textureDelta[Direction.UP.getId()] = var9 * 16.0;
        this.textureDelta[Direction.NORTH.getId()] = var5 * 16.0;
        this.textureDelta[Direction.SOUTH.getId()] = var11 * 16.0;
        this.textureDelta[Direction.values().length + Direction.WEST.getId()] = 16.0 - this.textureDelta[Direction.WEST.getId()];
        this.textureDelta[Direction.values().length + Direction.EAST.getId()] = 16.0 - this.textureDelta[Direction.EAST.getId()];
        this.textureDelta[Direction.values().length + Direction.DOWN.getId()] = 16.0 - this.textureDelta[Direction.DOWN.getId()];
        this.textureDelta[Direction.values().length + Direction.UP.getId()] = 16.0 - this.textureDelta[Direction.UP.getId()];
        this.textureDelta[Direction.values().length + Direction.NORTH.getId()] = 16.0 - this.textureDelta[Direction.NORTH.getId()];
        this.textureDelta[Direction.values().length + Direction.SOUTH.getId()] = 16.0 - this.textureDelta[Direction.SOUTH.getId()];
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
        Tesselator var5 = Tesselator.INSTANCE;
        var5.begin();
        var5.brightness(var1.getLightColor(var2, var3));

        for (Direction var9 : Direction.values()) {
            BlockRenderer__AdjacencyData var10 = BlockRenderer__AdjacencyData.byDirection(var9);
            var5.color(
                BlockRenderer__AdjacencyData.m_95884598(var10), BlockRenderer__AdjacencyData.m_95884598(var10), BlockRenderer__AdjacencyData.m_95884598(var10)
            );
            this.tesselateFace(-0.5, -0.5, -0.5, this.getSprite(var1, var9, var4), var9);
        }

        var5.end();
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

        return Minecraft.isAmbientOcclusionEnabled() && var1.getLight() == 0
            ? this.tesselateWithAmbientOcclusion(var1, var2, var4, var5, var6, !this.maxAmbientOcclusion)
            : this.tesselateWithoutAmbientOcclusion(var1, var2, var4, var5, var6);
    }

    public boolean tesselateWithAmbientOcclusion(Block var1, BlockPos var2, float var3, float var4, float var5, boolean var6) {
        this.ambientOcclusion = true;
        boolean var7 = false;
        int var8 = var1.getLightColor(this.world, var2);
        Tesselator var9 = Tesselator.INSTANCE;
        var9.brightness(983055);

        for (Direction var13 : Direction.values()) {
            if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.offset(var13), var13)) {
                this.ambientOcclusionFace.compute(var1, var2, var13, var8, var3, var4, var5, var6);
                this.tesselateFace(var2, this.getSprite(var1, this.world, var2, var13), var13);
                Sprite var14 = var1.getModelSprite(this.world, var2, var13);
                if (var14 != null && fancyGraphics && !this.hasForcedSprite()) {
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
                    this.tesselateFace(var2, var14, var13);
                }

                var7 = true;
            }
        }

        this.ambientOcclusion = false;
        return var7;
    }

    public boolean tesselateWithoutAmbientOcclusion(Block var1, BlockPos var2, float var3, float var4, float var5) {
        this.ambientOcclusion = false;
        Tesselator var6 = Tesselator.INSTANCE;
        boolean var7 = false;
        int var8 = var1.getLightColor(this.world, var2);

        for (Direction var12 : Direction.values()) {
            if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.offset(var12), var12)) {
                BlockRenderer__AdjacencyData var13 = BlockRenderer__AdjacencyData.byDirection(var12);
                boolean var14 = var12.getAxisDirection() == Direction__AxisDirection.NEGATIVE && this.faceShape[var12.getId()] > 0.0;
                boolean var15 = var12.getAxisDirection() == Direction__AxisDirection.POSITIVE && this.faceShape[var12.getId()] < 1.0;
                var6.brightness(!var14 && !var15 ? var1.getLightColor(this.world, var2.offset(var12)) : var8);
                if (var1.hasColor(var12)) {
                    var6.color(
                        BlockRenderer__AdjacencyData.m_95884598(var13) * var3,
                        BlockRenderer__AdjacencyData.m_95884598(var13) * var4,
                        BlockRenderer__AdjacencyData.m_95884598(var13) * var5
                    );
                } else {
                    var6.color(
                        BlockRenderer__AdjacencyData.m_95884598(var13),
                        BlockRenderer__AdjacencyData.m_95884598(var13),
                        BlockRenderer__AdjacencyData.m_95884598(var13)
                    );
                }

                this.tesselateFace(var2, this.getSprite(var1, this.world, var2, var12), var12);
                Sprite var16 = var1.getModelSprite(this.world, var2, var12);
                if (var16 != null && fancyGraphics && !this.hasForcedSprite()) {
                    var6.color(
                        BlockRenderer__AdjacencyData.m_95884598(var13) * var3,
                        BlockRenderer__AdjacencyData.m_95884598(var13) * var4,
                        BlockRenderer__AdjacencyData.m_95884598(var13) * var5
                    );
                    this.tesselateFace(var2, var16, var12);
                }

                var7 = true;
            }
        }

        return var7;
    }

    protected void tesselateFace(BlockPos var1, Sprite var2, Direction var3) {
        this.tesselateFace(var1.getX(), var1.getY(), var1.getZ(), var2, var3);
    }

    protected void tesselateFace(double var1, double var3, double var5, Sprite var7, Direction var8) {
        BlockRenderer__TextureFace var9 = BlockRenderer__TextureFace.byDirection(var8);
        int var10 = var8.getId();
        BlockRenderer__BlockFace var11 = BlockRenderer__BlockFace.byDirection(var8);
        int[] var12 = BlockRenderer__BlockFace__Vertex.m_42026445(BlockRenderer__BlockFace.m_49438805(var11));
        int[] var13 = BlockRenderer__BlockFace__Vertex.m_42026445(BlockRenderer__BlockFace.m_48074892(var11));
        int[] var14 = BlockRenderer__BlockFace__Vertex.m_42026445(BlockRenderer__BlockFace.m_73591251(var11));
        int[] var15 = BlockRenderer__BlockFace__Vertex.m_42026445(BlockRenderer__BlockFace.m_69587546(var11));
        Tesselator var16 = Tesselator.INSTANCE;
        if (this.hasForcedSprite()) {
            var7 = this.forcedSprite;
        }

        BlockRenderer__TextureFace__Vertex var17 = BlockRenderer__TextureFace.m_27663803(var9);
        if (this.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_07445907(var17))] >= 0.0
            && this.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_47548468(var17))] <= 1.0) {
            this.textureU[0] = var7.getU(this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_07445907(var17))]);
            this.textureU[3] = var7.getU(this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_47548468(var17))]);
        } else {
            this.textureU[0] = var7.getUMin();
            this.textureU[3] = var7.getUMax();
        }

        if (this.f_45954551 && (var8 == Direction.NORTH || var8 == Direction.EAST)) {
            this.textureU[3] = var7.getU(16.0 - this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_07445907(var17))]);
            this.textureU[0] = var7.getU(16.0 - this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_47548468(var17))]);
        }

        if (this.renderFlipped && !var8.getAxis().isVertical()) {
            double var18 = this.textureU[0];
            this.textureU[0] = this.textureU[3];
            this.textureU[3] = var18;
        }

        this.textureU[1] = this.textureU[3];
        this.textureU[2] = this.textureU[0];
        if (this.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_95068176(var17))] >= 0.0
            && this.faceShape[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_62785256(var17))] <= 1.0) {
            this.textureV[0] = var7.getV(this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_95068176(var17))]);
            this.textureV[3] = var7.getV(this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_62785256(var17))]);
        } else {
            this.textureV[0] = var7.getVMin();
            this.textureV[3] = var7.getVMax();
        }

        this.textureV[1] = this.textureV[0];
        this.textureV[2] = this.textureV[3];
        if (this.faceRotations[var10] == BlockRenderer__Rotation.FLIP_CCW) {
            this.textureU[0] = var7.getU(
                this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_07445907(BlockRenderer__TextureFace.m_51612762(var9)))]
            );
            this.textureV[0] = var7.getV(
                this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_95068176(BlockRenderer__TextureFace.m_51612762(var9)))]
            );
            this.textureU[3] = var7.getU(
                this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_47548468(BlockRenderer__TextureFace.m_51612762(var9)))]
            );
            this.textureV[3] = var7.getV(
                this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_62785256(BlockRenderer__TextureFace.m_51612762(var9)))]
            );
        } else if (this.faceRotations[var10] == BlockRenderer__Rotation.FLIP_CW) {
            this.textureU[0] = var7.getU(
                this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_07445907(BlockRenderer__TextureFace.m_49617273(var9)))]
            );
            this.textureV[0] = var7.getV(
                this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_95068176(BlockRenderer__TextureFace.m_49617273(var9)))]
            );
            this.textureU[3] = var7.getU(
                this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_47548468(BlockRenderer__TextureFace.m_49617273(var9)))]
            );
            this.textureV[3] = var7.getV(
                this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_62785256(BlockRenderer__TextureFace.m_49617273(var9)))]
            );
        } else if (this.faceRotations[var10] == BlockRenderer__Rotation.FLIP_180) {
            this.textureU[0] = var7.getU(
                this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_07445907(BlockRenderer__TextureFace.m_44893920(var9)))]
            );
            this.textureV[0] = var7.getV(
                this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_95068176(BlockRenderer__TextureFace.m_44893920(var9)))]
            );
            this.textureU[3] = var7.getU(
                this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_47548468(BlockRenderer__TextureFace.m_44893920(var9)))]
            );
            this.textureV[3] = var7.getV(
                this.textureDelta[BlockRenderer__SizeData.m_55099223(BlockRenderer__TextureFace__Vertex.m_62785256(BlockRenderer__TextureFace.m_44893920(var9)))]
            );
            this.textureU[1] = this.textureU[3];
            this.textureU[2] = this.textureU[0];
            this.textureV[1] = this.textureV[0];
            this.textureV[2] = this.textureV[3];
        }

        if (this.faceRotations[var10] == BlockRenderer__TextureFace.m_13442956(var9)) {
            this.textureU[1] = this.textureU[0];
            this.textureU[2] = this.textureU[3];
            this.textureV[1] = this.textureV[0];
            this.textureV[2] = this.textureV[3];
            this.textureV[0] = this.textureV[3];
            this.textureV[3] = this.textureV[1];
        } else if (this.faceRotations[var10] == BlockRenderer__TextureFace.m_49538710(var9)) {
            this.textureU[1] = this.textureU[3];
            this.textureU[2] = this.textureU[0];
            this.textureU[0] = this.textureU[1];
            this.textureU[3] = this.textureU[2];
            this.textureV[1] = this.textureV[3];
            this.textureV[2] = this.textureV[0];
        }

        this.vertices[Direction.DOWN.getId()] = var3 + this.faceShape[Direction.DOWN.getId()];
        this.vertices[Direction.UP.getId()] = var3 + this.faceShape[Direction.UP.getId()];
        this.vertices[Direction.EAST.getId()] = var1 + this.faceShape[Direction.EAST.getId()];
        this.vertices[Direction.WEST.getId()] = var1 + this.faceShape[Direction.WEST.getId()];
        this.vertices[Direction.NORTH.getId()] = var5 + this.faceShape[Direction.NORTH.getId()];
        this.vertices[Direction.SOUTH.getId()] = var5 + this.faceShape[Direction.SOUTH.getId()];
        if (this.ambientOcclusion) {
            var16.color(this.vertex1R, this.vertex1G, this.vertex1B);
            var16.brightness(this.vertex1Brightness);
            var16.vertex(this.vertices[var12[0]], this.vertices[var12[1]], this.vertices[var12[2]], this.textureU[var12[3]], this.textureV[var12[3]]);
            var16.color(this.vertex2R, this.vertex2G, this.vertex2B);
            var16.brightness(this.vertex2Brightness);
            var16.vertex(this.vertices[var13[0]], this.vertices[var13[1]], this.vertices[var13[2]], this.textureU[var13[3]], this.textureV[var13[3]]);
            var16.color(this.vertex3R, this.vertex3G, this.vertex3B);
            var16.brightness(this.vertex3Brightness);
            var16.vertex(this.vertices[var14[0]], this.vertices[var14[1]], this.vertices[var14[2]], this.textureU[var14[3]], this.textureV[var14[3]]);
            var16.color(this.vertex4R, this.vertex4G, this.vertex4B);
            var16.brightness(this.vertex4Brightness);
            var16.vertex(this.vertices[var15[0]], this.vertices[var15[1]], this.vertices[var15[2]], this.textureU[var15[3]], this.textureV[var15[3]]);
        } else {
            var16.vertex(this.vertices[var12[0]], this.vertices[var12[1]], this.vertices[var12[2]], this.textureU[var12[3]], this.textureV[var12[3]]);
            var16.vertex(this.vertices[var13[0]], this.vertices[var13[1]], this.vertices[var13[2]], this.textureU[var13[3]], this.textureV[var13[3]]);
            var16.vertex(this.vertices[var14[0]], this.vertices[var14[1]], this.vertices[var14[2]], this.textureU[var14[3]], this.textureV[var14[3]]);
            var16.vertex(this.vertices[var15[0]], this.vertices[var15[1]], this.vertices[var15[2]], this.textureU[var15[3]], this.textureV[var15[3]]);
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
            var2 = Direction.SOUTH.getId();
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
        this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN, var2), Direction.DOWN);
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
        this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP, var2), Direction.UP);
        var4.end();
        if (var5 && this.updateColor) {
            GL11.glColor4f(var3, var3, var3, 1.0F);
        }

        var4.begin();
        var4.normal(0.0F, 0.0F, -1.0F);
        this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH, var2), Direction.NORTH);
        var4.end();
        var4.begin();
        var4.normal(0.0F, 0.0F, 1.0F);
        this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH, var2), Direction.SOUTH);
        var4.end();
        var4.begin();
        var4.normal(-1.0F, 0.0F, 0.0F);
        this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST, var2), Direction.WEST);
        var4.end();
        var4.begin();
        var4.normal(1.0F, 0.0F, 0.0F);
        this.tesselateFace(0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST, var2), Direction.EAST);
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

