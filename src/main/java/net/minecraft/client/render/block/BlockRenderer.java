package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BeaconBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BrewingStandBlock;
import net.minecraft.block.CauldronBlock;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.ComparatorBlock;
import net.minecraft.block.DiodeBlock;
import net.minecraft.block.DragonEggBlock;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.TripwireBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.entity.BlockEntityItemRenderer;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BlockRenderer {
    public WorldView world;
    private int forcedSprite = -1;
    private boolean renderFlipped = false;
    private boolean renderFaceAlways = false;
    public static boolean fancyGraphics = true;
    public boolean updateColor = true;
    private double minX;
    private double maxX;
    private double minY;
    private double maxY;
    private double minZ;
    private double maxZ;
    private boolean inItemFrame = false;
    private int northFaceRotation = 0;
    private int southFaceRotation = 0;
    private int westFaceRotation = 0;
    private int eastFaceRotation = 0;
    private int topFaceRotation = 0;
    private int bottomFaceRotation = 0;
    private boolean ambientOcclusion;
    private float centerAmbientOcclusionLight;
    private float westFaceAmbientOcclusionLight;
    private float bottomFaceAmbientOcclusionLight;
    private float northFaceAmbientOcclusionLight;
    private float eastFaceAmbientOcclusionLight;
    private float topFaceAmbientOcclusionLight;
    private float southFaceAmbientOcclusionLight;
    private float bottomNorthWestVertexAmbientOcclusionLight;
    private float bottomWestEdgeAmbientOcclusionLight;
    private float bottomSouthWestVertexAmbientOcclusionLight;
    private float bottomNorthEdgeAmbientOcclusionLight;
    private float bottomSouthEdgeAmbientOcclusionLight;
    private float bottomNorthEastVertexAmbientOcclusionLight;
    private float bottomEastEdgeAmbientOcclusionLight;
    private float bottomSouthEastVertexAmbientOcclusionLight;
    private float topNorthWestVertexAmbientOcclusionLight;
    private float topWestEdgeAmbientOcclusionLight;
    private float topSouthWestVertexAmbientOcclusionLight;
    private float topNorthEdgeAmbientOcclusionLight;
    private float topNorthEastVertexAmbientOcclusionLight;
    private float topEastEdgeAmbientOcclusionLight;
    private float topSouthEdgeAmbientOcclusionLight;
    private float topSouthEastVertexAmbientOcclusionLight;
    private float northWestEdgeAmbientOcclusionLight;
    private float northEastEdgeAmbientOcclusionLight;
    private float southWestEdgeAmbientOcclusionLight;
    private float southEastEdgeAmbientOcclusionLight;
    private int bottomNorthWestVertexLightColor;
    private int bottomWestEdgeLightColor;
    private int bottomSouthWestVertexLightColor;
    private int bottomNorthEdgeLightColor;
    private int bottomSouthEdgeLightColor;
    private int bottomNorthEastVertexLightColor;
    private int bottomEastEdgeLightColor;
    private int bottomSouthEastVertexLightColor;
    private int topNorthWestVertexLightColor;
    private int topWestEdgeLightColor;
    private int topSouthWestVertexLightColor;
    private int topNorthEdgeLightColor;
    private int topNorthEastVertexLightColor;
    private int topEastEdgeLightColor;
    private int topSouthEdgeLightColor;
    private int topSouthEastVertexLightColor;
    private int northWestEdgeLightColor;
    private int northEastEdgeLightColor;
    private int southWestEdgeLightColor;
    private int southEastEdgeLightColor;
    private int ambientOcclusionLevel = 1;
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
    private boolean topNorthEdgeTranslucent;
    private boolean topEastEdgeTranslucent;
    private boolean topWestEdgeTranslucent;
    private boolean topSouthEdgeTranslucent;
    private boolean northWestEdgeTranslucent;
    private boolean southEastEdgeTranslucent;
    private boolean southWestEdgeTranslucent;
    private boolean northEastEdgeTranslucent;
    private boolean bottomNorthEdgeTranslucent;
    private boolean bottomEastEdgeTranslucent;
    private boolean bottomWestEdgeTranslucent;
    private boolean bottomSouthEdgeTranslucent;

    public BlockRenderer(WorldView var1) {
        this.world = var1;
    }

    public BlockRenderer() {
    }

    public void setForcedSprite(int var1) {
        this.forcedSprite = var1;
    }

    public void clearForcedSprite() {
        this.forcedSprite = -1;
    }

    public void prepare(double var1, double var3, double var5, double var7, double var9, double var11) {
        if (!this.inItemFrame) {
            this.minX = var1;
            this.maxX = var7;
            this.minY = var3;
            this.maxY = var9;
            this.minZ = var5;
            this.maxZ = var11;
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
    }

    public void clearInItemFrame() {
        this.inItemFrame = false;
    }

    public void renderMiningProgress(Block var1, int var2, int var3, int var4, int var5) {
        this.forcedSprite = var5;
        this.tesselateInWorld(var1, var2, var3, var4);
        this.forcedSprite = -1;
    }

    public void renderMovingBlock(Block var1, int var2, int var3, int var4) {
        this.renderFaceAlways = true;
        this.tesselateInWorld(var1, var2, var3, var4);
        this.renderFaceAlways = false;
    }

    public boolean tesselateInWorld(Block var1, int var2, int var3, int var4) {
        int var5 = var1.getRenderType();
        var1.updateShape(this.world, var2, var3, var4);
        this.prepare(var1);
        if (var5 == 0) {
            return this.tesselateBlock(var1, var2, var3, var4);
        } else if (var5 == 31) {
            return this.tesselateAxisBlock(var1, var2, var3, var4);
        } else if (var5 == 4) {
            return this.tesselateLiquid(var1, var2, var3, var4);
        } else if (var5 == 13) {
            return this.tesselateCactus(var1, var2, var3, var4);
        } else if (var5 == 1) {
            return this.tesselateCross(var1, var2, var3, var4);
        } else if (var5 == 19) {
            return this.tesselateStem(var1, var2, var3, var4);
        } else if (var5 == 23) {
            return this.tesselateLilyPad(var1, var2, var3, var4);
        } else if (var5 == 6) {
            return this.tesselatePlant(var1, var2, var3, var4);
        } else if (var5 == 2) {
            return this.tesselateTorch(var1, var2, var3, var4);
        } else if (var5 == 3) {
            return this.tesselateFire(var1, var2, var3, var4);
        } else if (var5 == 5) {
            return this.tesselateRedstoneWire(var1, var2, var3, var4);
        } else if (var5 == 8) {
            return this.tesselateLadder(var1, var2, var3, var4);
        } else if (var5 == 7) {
            return this.tesselateDoor(var1, var2, var3, var4);
        } else if (var5 == 9) {
            return this.tesselateRail((AbstractRailBlock)var1, var2, var3, var4);
        } else if (var5 == 10) {
            return this.tesselateStairs((StairsBlock)var1, var2, var3, var4);
        } else if (var5 == 27) {
            return this.tesselateDragonEgg((DragonEggBlock)var1, var2, var3, var4);
        } else if (var5 == 11) {
            return this.tesselateFence((FenceBlock)var1, var2, var3, var4);
        } else if (var5 == 32) {
            return this.tesselateWall((WallBlock)var1, var2, var3, var4);
        } else if (var5 == 12) {
            return this.tesselateLever(var1, var2, var3, var4);
        } else if (var5 == 29) {
            return this.tesselateTripwireHook(var1, var2, var3, var4);
        } else if (var5 == 30) {
            return this.tesselateTripwire(var1, var2, var3, var4);
        } else if (var5 == 14) {
            return this.tesselateBed(var1, var2, var3, var4);
        } else if (var5 == 15) {
            return this.tesselateRepeater((RepeaterBlock)var1, var2, var3, var4);
        } else if (var5 == 36) {
            return this.tesselateDiode((DiodeBlock)var1, var2, var3, var4);
        } else if (var5 == 37) {
            return this.tesselateComparator((ComparatorBlock)var1, var2, var3, var4);
        } else if (var5 == 16) {
            return this.tesselatePistonBase(var1, var2, var3, var4, false);
        } else if (var5 == 17) {
            return this.tesselatePistonHead(var1, var2, var3, var4, true);
        } else if (var5 == 18) {
            return this.tesselatePaneBlock((PaneBlock)var1, var2, var3, var4);
        } else if (var5 == 20) {
            return this.tesselateVine(var1, var2, var3, var4);
        } else if (var5 == 21) {
            return this.tesselateFenceGate((FenceGateBlock)var1, var2, var3, var4);
        } else if (var5 == 24) {
            return this.tesselateCauldron((CauldronBlock)var1, var2, var3, var4);
        } else if (var5 == 33) {
            return this.tesselateFlowerPot((FlowerPotBlock)var1, var2, var3, var4);
        } else if (var5 == 35) {
            return this.tesselateAnvil((AnvilBlock)var1, var2, var3, var4);
        } else if (var5 == 25) {
            return this.tesselateBrewingStand((BrewingStandBlock)var1, var2, var3, var4);
        } else if (var5 == 26) {
            return this.tesselateEndPortalFrame(var1, var2, var3, var4);
        } else if (var5 == 28) {
            return this.tesselateCocoa((CocoaBlock)var1, var2, var3, var4);
        } else if (var5 == 34) {
            return this.tesselateBeacon((BeaconBlock)var1, var2, var3, var4);
        } else {
            return var5 == 38 ? this.tesselateHopper((HopperBlock)var1, var2, var3, var4) : false;
        }
    }

    private boolean tesselateEndPortalFrame(Block var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlockMetadata(var2, var3, var4);
        int var6 = var5 & 3;
        if (var6 == 0) {
            this.topFaceRotation = 3;
        } else if (var6 == 3) {
            this.topFaceRotation = 1;
        } else if (var6 == 1) {
            this.topFaceRotation = 2;
        }

        if (!EndPortalFrameBlock.hasEye(var5)) {
            this.prepare(0.0, 0.0, 0.0, 1.0, 0.8125, 1.0);
            this.tesselateBlock(var1, var2, var3, var4);
            this.topFaceRotation = 0;
            return true;
        } else {
            this.renderFaceAlways = true;
            this.prepare(0.0, 0.0, 0.0, 1.0, 0.8125, 1.0);
            this.tesselateBlock(var1, var2, var3, var4);
            this.forcedSprite = 174;
            this.prepare(0.25, 0.8125, 0.25, 0.75, 1.0, 0.75);
            this.tesselateBlock(var1, var2, var3, var4);
            this.renderFaceAlways = false;
            this.clearForcedSprite();
            this.topFaceRotation = 0;
            return true;
        }
    }

    private boolean tesselateBed(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        int var7 = BedBlock.getFacing(var6);
        boolean var8 = BedBlock.isHeadOfBed(var6);
        float var9 = 0.5F;
        float var10 = 1.0F;
        float var11 = 0.8F;
        float var12 = 0.6F;
        float var13 = var10;
        float var14 = var10;
        float var15 = var10;
        float var16 = var9;
        float var17 = var11;
        float var18 = var12;
        float var19 = var9;
        float var20 = var11;
        float var21 = var12;
        float var22 = var9;
        float var23 = var11;
        float var24 = var12;
        int var25 = var1.getLightColor(this.world, var2, var3, var4);
        var5.brightness(var25);
        var5.color(var16, var19, var22);
        int var27 = var1.getSprite(this.world, var2, var3, var4, 0);
        int var28 = (var27 & 15) << 4;
        int var29 = var27 & 240;
        double var30 = var28 / 256.0F;
        double var32 = (var28 + 16 - 0.01) / 256.0;
        double var34 = var29 / 256.0F;
        double var36 = (var29 + 16 - 0.01) / 256.0;
        double var38 = var2 + this.minX;
        double var40 = var2 + this.maxX;
        double var42 = var3 + this.minY + 0.1875;
        double var44 = var4 + this.minZ;
        double var46 = var4 + this.maxZ;
        var5.vertex(var38, var42, var46, var30, var36);
        var5.vertex(var38, var42, var44, var30, var34);
        var5.vertex(var40, var42, var44, var32, var34);
        var5.vertex(var40, var42, var46, var32, var36);
        var5.brightness(var1.getLightColor(this.world, var2, var3 + 1, var4));
        var5.color(var13, var14, var15);
        var27 = var1.getSprite(this.world, var2, var3, var4, 1);
        var28 = (var27 & 15) << 4;
        var29 = var27 & 240;
        var30 = var28 / 256.0F;
        var32 = (var28 + 16 - 0.01) / 256.0;
        var34 = var29 / 256.0F;
        var36 = (var29 + 16 - 0.01) / 256.0;
        var38 = var30;
        var40 = var32;
        var42 = var34;
        var44 = var34;
        var46 = var30;
        double var48 = var32;
        double var50 = var36;
        double var52 = var36;
        if (var7 == 0) {
            var40 = var30;
            var42 = var36;
            var46 = var32;
            var52 = var34;
        } else if (var7 == 2) {
            var38 = var32;
            var44 = var36;
            var48 = var30;
            var50 = var34;
        } else if (var7 == 3) {
            var38 = var32;
            var44 = var36;
            var48 = var30;
            var50 = var34;
            var40 = var30;
            var42 = var36;
            var46 = var32;
            var52 = var34;
        }

        double var54 = var2 + this.minX;
        double var56 = var2 + this.maxX;
        double var58 = var3 + this.maxY;
        double var60 = var4 + this.minZ;
        double var62 = var4 + this.maxZ;
        var5.vertex(var56, var58, var62, var46, var50);
        var5.vertex(var56, var58, var60, var38, var42);
        var5.vertex(var54, var58, var60, var40, var44);
        var5.vertex(var54, var58, var62, var48, var52);
        int var64 = Facings.TO_DIR[var7];
        if (var8) {
            var64 = Facings.TO_DIR[Facings.OPPOSITE[var7]];
        }

        byte var65 = 4;
        switch (var7) {
            case 0:
                var65 = 5;
                break;
            case 1:
                var65 = 3;
            case 2:
            default:
                break;
            case 3:
                var65 = 2;
        }

        if (var64 != 2 && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 - 1, 2))) {
            var5.brightness(this.minZ > 0.0 ? var25 : var1.getLightColor(this.world, var2, var3, var4 - 1));
            var5.color(var17, var20, var23);
            this.renderFlipped = var65 == 2;
            this.tesselateNorthFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 2));
        }

        if (var64 != 3 && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 + 1, 3))) {
            var5.brightness(this.maxZ < 1.0 ? var25 : var1.getLightColor(this.world, var2, var3, var4 + 1));
            var5.color(var17, var20, var23);
            this.renderFlipped = var65 == 3;
            this.tesselateSouthFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 3));
        }

        if (var64 != 4 && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 - 1, var3, var4, 4))) {
            var5.brightness(this.minZ > 0.0 ? var25 : var1.getLightColor(this.world, var2 - 1, var3, var4));
            var5.color(var18, var21, var24);
            this.renderFlipped = var65 == 4;
            this.tesselateWestFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 4));
        }

        if (var64 != 5 && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 + 1, var3, var4, 5))) {
            var5.brightness(this.maxZ < 1.0 ? var25 : var1.getLightColor(this.world, var2 + 1, var3, var4));
            var5.color(var18, var21, var24);
            this.renderFlipped = var65 == 5;
            this.tesselateEastFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 5));
        }

        this.renderFlipped = false;
        return true;
    }

    private boolean tesselateBrewingStand(BrewingStandBlock var1, int var2, int var3, int var4) {
        this.prepare(0.4375, 0.0, 0.4375, 0.5625, 0.875, 0.5625);
        this.tesselateBlock(var1, var2, var3, var4);
        this.forcedSprite = 156;
        this.prepare(0.5625, 0.0, 0.3125, 0.9375, 0.125, 0.6875);
        this.tesselateBlock(var1, var2, var3, var4);
        this.prepare(0.125, 0.0, 0.0625, 0.5, 0.125, 0.4375);
        this.tesselateBlock(var1, var2, var3, var4);
        this.prepare(0.125, 0.0, 0.5625, 0.5, 0.125, 0.9375);
        this.tesselateBlock(var1, var2, var3, var4);
        this.clearForcedSprite();
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var6 = 1.0F;
        int var7 = var1.getColor(this.world, var2, var3, var4);
        float var8 = (var7 >> 16 & 0xFF) / 255.0F;
        float var9 = (var7 >> 8 & 0xFF) / 255.0F;
        float var10 = (var7 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var11 = (var8 * 30.0F + var9 * 59.0F + var10 * 11.0F) / 100.0F;
            float var12 = (var8 * 30.0F + var9 * 70.0F) / 100.0F;
            float var13 = (var8 * 30.0F + var10 * 70.0F) / 100.0F;
            var8 = var11;
            var9 = var12;
            var10 = var13;
        }

        var5.color(var6 * var8, var6 * var9, var6 * var10);
        int var34 = var1.getSprite(0, 0);
        if (this.forcedSprite >= 0) {
            var34 = this.forcedSprite;
        }

        int var35 = (var34 & 15) << 4;
        int var36 = var34 & 240;
        double var14 = var36 / 256.0F;
        double var16 = (var36 + 15.99F) / 256.0F;
        int var18 = this.world.getBlockMetadata(var2, var3, var4);

        for (int var19 = 0; var19 < 3; var19++) {
            double var20 = var19 * Math.PI * 2.0 / 3.0 + (Math.PI / 2);
            double var22 = (var35 + 8.0F) / 256.0F;
            double var24 = (var35 + 15.99F) / 256.0F;
            if ((var18 & 1 << var19) != 0) {
                var22 = (var35 + 7.99F) / 256.0F;
                var24 = (var35 + 0.0F) / 256.0F;
            }

            double var26 = var2 + 0.5;
            double var28 = var2 + 0.5 + Math.sin(var20) * 8.0 / 16.0;
            double var30 = var4 + 0.5;
            double var32 = var4 + 0.5 + Math.cos(var20) * 8.0 / 16.0;
            var5.vertex(var26, var3 + 1, var30, var22, var14);
            var5.vertex(var26, var3 + 0, var30, var22, var16);
            var5.vertex(var28, var3 + 0, var32, var24, var16);
            var5.vertex(var28, var3 + 1, var32, var24, var14);
            var5.vertex(var28, var3 + 1, var32, var24, var14);
            var5.vertex(var28, var3 + 0, var32, var24, var16);
            var5.vertex(var26, var3 + 0, var30, var22, var16);
            var5.vertex(var26, var3 + 1, var30, var22, var14);
        }

        var1.resetShape();
        return true;
    }

    private boolean tesselateCauldron(CauldronBlock var1, int var2, int var3, int var4) {
        this.tesselateBlock(var1, var2, var3, var4);
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var6 = 1.0F;
        int var7 = var1.getColor(this.world, var2, var3, var4);
        float var8 = (var7 >> 16 & 0xFF) / 255.0F;
        float var9 = (var7 >> 8 & 0xFF) / 255.0F;
        float var10 = (var7 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var11 = (var8 * 30.0F + var9 * 59.0F + var10 * 11.0F) / 100.0F;
            float var12 = (var8 * 30.0F + var9 * 70.0F) / 100.0F;
            float var13 = (var8 * 30.0F + var10 * 70.0F) / 100.0F;
            var8 = var11;
            var9 = var12;
            var10 = var13;
        }

        var5.color(var6 * var8, var6 * var9, var6 * var10);
        short var16 = 154;
        float var17 = 0.125F;
        this.tesselateEastFace(var1, var2 - 1.0F + var17, var3, var4, var16);
        this.tesselateWestFace(var1, var2 + 1.0F - var17, var3, var4, var16);
        this.tesselateSouthFace(var1, var2, var3, var4 - 1.0F + var17, var16);
        this.tesselateNorthFace(var1, var2, var3, var4 + 1.0F - var17, var16);
        short var18 = 139;
        this.tesselateTopFace(var1, var2, var3 - 1.0F + 0.25F, var4, var18);
        this.tesselateBottomFace(var1, var2, var3 + 1.0F - 0.75F, var4, var18);
        int var14 = this.world.getBlockMetadata(var2, var3, var4);
        if (var14 > 0) {
            short var15 = 205;
            if (var14 > 3) {
                var14 = 3;
            }

            this.tesselateTopFace(var1, var2, var3 - 1.0F + (6.0F + var14 * 3.0F) / 16.0F, var4, var15);
        }

        return true;
    }

    private boolean tesselateFlowerPot(FlowerPotBlock var1, int var2, int var3, int var4) {
        this.tesselateBlock(var1, var2, var3, var4);
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var6 = 1.0F;
        int var7 = var1.getColor(this.world, var2, var3, var4);
        int var8 = var1.getSprite(0);
        float var9 = (var7 >> 16 & 0xFF) / 255.0F;
        float var10 = (var7 >> 8 & 0xFF) / 255.0F;
        float var11 = (var7 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var12 = (var9 * 30.0F + var10 * 59.0F + var11 * 11.0F) / 100.0F;
            float var13 = (var9 * 30.0F + var10 * 70.0F) / 100.0F;
            float var14 = (var9 * 30.0F + var11 * 70.0F) / 100.0F;
            var9 = var12;
            var10 = var13;
            var11 = var14;
        }

        var5.color(var6 * var9, var6 * var10, var6 * var11);
        float var23 = 0.1865F;
        this.tesselateEastFace(var1, var2 - 0.5F + var23, var3, var4, var8);
        this.tesselateWestFace(var1, var2 + 0.5F - var23, var3, var4, var8);
        this.tesselateSouthFace(var1, var2, var3, var4 - 0.5F + var23, var8);
        this.tesselateNorthFace(var1, var2, var3, var4 + 0.5F - var23, var8);
        this.tesselateTopFace(var1, var2, var3 - 0.5F + var23 + 0.1875F, var4, Block.DIRT.sprite);
        int var24 = this.world.getBlockMetadata(var2, var3, var4);
        if (var24 != 0) {
            float var25 = 0.0F;
            float var15 = 4.0F;
            float var16 = 0.0F;
            PlantBlock var17 = null;
            switch (var24) {
                case 1:
                    var17 = Block.RED_FLOWER;
                    break;
                case 2:
                    var17 = Block.YELLOW_FLOWER;
                case 3:
                case 4:
                case 5:
                case 6:
                default:
                    break;
                case 7:
                    var17 = Block.RED_MUSHROOM;
                    break;
                case 8:
                    var17 = Block.BROWN_MUSHROOM;
            }

            var5.addOffset(var25 / 16.0F, var15 / 16.0F, var16 / 16.0F);
            if (var17 != null) {
                this.tesselateInWorld(var17, var2, var3, var4);
            } else if (var24 == 9) {
                this.renderFaceAlways = true;
                float var18 = 0.125F;
                this.prepare(0.5F - var18, 0.0, 0.5F - var18, 0.5F + var18, 0.25, 0.5F + var18);
                this.tesselateBlock(Block.CACTUS, var2, var3, var4);
                this.prepare(0.5F - var18, 0.25, 0.5F - var18, 0.5F + var18, 0.5, 0.5F + var18);
                this.tesselateBlock(Block.CACTUS, var2, var3, var4);
                this.prepare(0.5F - var18, 0.5, 0.5F - var18, 0.5F + var18, 0.75, 0.5F + var18);
                this.tesselateBlock(Block.CACTUS, var2, var3, var4);
                this.renderFaceAlways = false;
                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var24 == 3) {
                this.tesselateCross(Block.SAPLING, 0, var2, var3, var4, 0.75F);
            } else if (var24 == 5) {
                this.tesselateCross(Block.SAPLING, 2, var2, var3, var4, 0.75F);
            } else if (var24 == 4) {
                this.tesselateCross(Block.SAPLING, 1, var2, var3, var4, 0.75F);
            } else if (var24 == 6) {
                this.tesselateCross(Block.SAPLING, 3, var2, var3, var4, 0.75F);
            } else if (var24 == 11) {
                var7 = Block.TALLGRASS.getColor(this.world, var2, var3, var4);
                var9 = (var7 >> 16 & 0xFF) / 255.0F;
                var10 = (var7 >> 8 & 0xFF) / 255.0F;
                var11 = (var7 & 0xFF) / 255.0F;
                var5.color(var6 * var9, var6 * var10, var6 * var11);
                this.tesselateCross(Block.TALLGRASS, 2, var2, var3, var4, 0.75F);
            } else if (var24 == 10) {
                this.tesselateCross(Block.DEADBUSH, 2, var2, var3, var4, 0.75F);
            }

            var5.addOffset(-var25 / 16.0F, -var15 / 16.0F, -var16 / 16.0F);
        }

        return true;
    }

    private boolean tesselateAnvil(AnvilBlock var1, int var2, int var3, int var4) {
        return this.tesselateAnvil(var1, var2, var3, var4, this.world.getBlockMetadata(var2, var3, var4));
    }

    public boolean tesselateAnvil(AnvilBlock var1, int var2, int var3, int var4, int var5) {
        Tesselator var6 = Tesselator.INSTANCE;
        var6.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var7 = 1.0F;
        int var8 = var1.getColor(this.world, var2, var3, var4);
        float var9 = (var8 >> 16 & 0xFF) / 255.0F;
        float var10 = (var8 >> 8 & 0xFF) / 255.0F;
        float var11 = (var8 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var12 = (var9 * 30.0F + var10 * 59.0F + var11 * 11.0F) / 100.0F;
            float var13 = (var9 * 30.0F + var10 * 70.0F) / 100.0F;
            float var14 = (var9 * 30.0F + var11 * 70.0F) / 100.0F;
            var9 = var12;
            var10 = var13;
            var11 = var14;
        }

        var6.color(var7 * var9, var7 * var10, var7 * var11);
        return this.tesselateAnvil(var1, var2, var3, var4, var5, false);
    }

    private boolean tesselateAnvil(AnvilBlock var1, int var2, int var3, int var4, int var5, boolean var6) {
        int var7 = var6 ? 0 : var5 & 3;
        boolean var8 = false;
        float var9 = 0.0F;
        switch (var7) {
            case 0:
                this.westFaceRotation = 2;
                this.eastFaceRotation = 1;
                this.topFaceRotation = 3;
                this.bottomFaceRotation = 3;
                break;
            case 1:
                this.northFaceRotation = 1;
                this.southFaceRotation = 2;
                this.topFaceRotation = 2;
                this.bottomFaceRotation = 1;
                var8 = true;
                break;
            case 2:
                this.westFaceRotation = 1;
                this.eastFaceRotation = 2;
                break;
            case 3:
                this.northFaceRotation = 2;
                this.southFaceRotation = 1;
                this.topFaceRotation = 1;
                this.bottomFaceRotation = 2;
                var8 = true;
        }

        var9 = this.tesselateAnvilPart(var1, var2, var3, var4, 0, var9, 0.75F, 0.25F, 0.75F, var8, var6, var5);
        var9 = this.tesselateAnvilPart(var1, var2, var3, var4, 1, var9, 0.5F, 0.0625F, 0.625F, var8, var6, var5);
        var9 = this.tesselateAnvilPart(var1, var2, var3, var4, 2, var9, 0.25F, 0.3125F, 0.5F, var8, var6, var5);
        var9 = this.tesselateAnvilPart(var1, var2, var3, var4, 3, var9, 0.625F, 0.375F, 1.0F, var8, var6, var5);
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.northFaceRotation = 0;
        this.southFaceRotation = 0;
        this.westFaceRotation = 0;
        this.eastFaceRotation = 0;
        this.topFaceRotation = 0;
        this.bottomFaceRotation = 0;
        return true;
    }

    private float tesselateAnvilPart(
        AnvilBlock var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, float var9, boolean var10, boolean var11, int var12
    ) {
        if (var10) {
            float var13 = var7;
            var7 = var9;
            var9 = var13;
        }

        var7 /= 2.0F;
        var9 /= 2.0F;
        var1.currentRenderPart = var5;
        this.prepare(0.5F - var7, var6, 0.5F - var9, 0.5F + var7, var6 + var8, 0.5F + var9);
        if (var11) {
            Tesselator var16 = Tesselator.INSTANCE;
            var16.begin();
            var16.normal(0.0F, -1.0F, 0.0F);
            this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, var1.getSprite(0, var12));
            var16.end();
            var16.begin();
            var16.normal(0.0F, 1.0F, 0.0F);
            this.tesselateTopFace(var1, 0.0, 0.0, 0.0, var1.getSprite(1, var12));
            var16.end();
            var16.begin();
            var16.normal(0.0F, 0.0F, -1.0F);
            this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(2, var12));
            var16.end();
            var16.begin();
            var16.normal(0.0F, 0.0F, 1.0F);
            this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(3, var12));
            var16.end();
            var16.begin();
            var16.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateWestFace(var1, 0.0, 0.0, 0.0, var1.getSprite(4, var12));
            var16.end();
            var16.begin();
            var16.normal(1.0F, 0.0F, 0.0F);
            this.tesselateEastFace(var1, 0.0, 0.0, 0.0, var1.getSprite(5, var12));
            var16.end();
        } else {
            this.tesselateBlock(var1, var2, var3, var4);
        }

        return var6 + var8;
    }

    public boolean tesselateTorch(Block var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlockMetadata(var2, var3, var4);
        Tesselator var6 = Tesselator.INSTANCE;
        var6.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var6.color(1.0F, 1.0F, 1.0F);
        double var7 = 0.4F;
        double var9 = 0.5 - var7;
        double var11 = 0.2F;
        if (var5 == 1) {
            this.tesselateTorch(var1, var2 - var9, var3 + var11, var4, -var7, 0.0);
        } else if (var5 == 2) {
            this.tesselateTorch(var1, var2 + var9, var3 + var11, var4, var7, 0.0);
        } else if (var5 == 3) {
            this.tesselateTorch(var1, var2, var3 + var11, var4 - var9, 0.0, -var7);
        } else if (var5 == 4) {
            this.tesselateTorch(var1, var2, var3 + var11, var4 + var9, 0.0, var7);
        } else {
            this.tesselateTorch(var1, var2, var3, var4, 0.0, 0.0);
        }

        return true;
    }

    private boolean tesselateRepeater(RepeaterBlock var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlockMetadata(var2, var3, var4);
        int var6 = var5 & 3;
        int var7 = (var5 & 12) >> 2;
        Tesselator var8 = Tesselator.INSTANCE;
        var8.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var8.color(1.0F, 1.0F, 1.0F);
        double var9 = -0.1875;
        boolean var11 = var1.isLocked(this.world, var2, var3, var4, var5);
        double var12 = 0.0;
        double var14 = 0.0;
        double var16 = 0.0;
        double var18 = 0.0;
        switch (var6) {
            case 0:
                var18 = -0.3125;
                var14 = RepeaterBlock.RANDOM_DISPLAY[var7];
                break;
            case 1:
                var16 = 0.3125;
                var12 = -RepeaterBlock.RANDOM_DISPLAY[var7];
                break;
            case 2:
                var18 = 0.3125;
                var14 = -RepeaterBlock.RANDOM_DISPLAY[var7];
                break;
            case 3:
                var16 = -0.3125;
                var12 = RepeaterBlock.RANDOM_DISPLAY[var7];
        }

        if (!var11) {
            this.tesselateTorch(var1, var2 + var12, var3 + var9, var4 + var14, 0.0, 0.0);
        } else {
            this.setForcedSprite(17);
            byte var20 = 16;
            byte var21 = 16;
            float var22 = 2.0F;
            float var23 = 14.0F;
            float var24 = 7.0F;
            float var25 = 9.0F;
            switch (var6) {
                case 1:
                case 3:
                    var22 = 7.0F;
                    var23 = 9.0F;
                    var24 = 2.0F;
                    var25 = 14.0F;
                case 0:
                case 2:
                default:
                    this.prepare(
                        var22 / 16.0F + (float)var12, 0.125, var24 / 16.0F + (float)var14, var23 / 16.0F + (float)var12, 0.25, var25 / 16.0F + (float)var14
                    );
                    var8.vertex(var2 + var22 / 16.0F + var12, var3 + 0.25F, var4 + var24 / 16.0F + var14, (var20 + var22) / 256.0F, (var21 + var24) / 256.0F);
                    var8.vertex(var2 + var22 / 16.0F + var12, var3 + 0.25F, var4 + var25 / 16.0F + var14, (var20 + var22) / 256.0F, (var21 + var25) / 256.0F);
                    var8.vertex(var2 + var23 / 16.0F + var12, var3 + 0.25F, var4 + var25 / 16.0F + var14, (var20 + var23) / 256.0F, (var21 + var25) / 256.0F);
                    var8.vertex(var2 + var23 / 16.0F + var12, var3 + 0.25F, var4 + var24 / 16.0F + var14, (var20 + var23) / 256.0F, (var21 + var24) / 256.0F);
                    this.tesselateBlock(var1, var2, var3, var4);
                    this.prepare(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
                    this.clearForcedSprite();
            }
        }

        var8.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var8.color(1.0F, 1.0F, 1.0F);
        this.tesselateTorch(var1, var2 + var16, var3 + var9, var4 + var18, 0.0, 0.0);
        this.tesselateDiode(var1, var2, var3, var4);
        return true;
    }

    private boolean tesselateComparator(ComparatorBlock var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        int var7 = var6 & 3;
        double var8 = 0.0;
        double var10 = -0.1875;
        double var12 = 0.0;
        double var14 = 0.0;
        double var16 = 0.0;
        int var18;
        if (var1.isInCompareMode(var6)) {
            var18 = Block.REDSTONE_TORCH.getSprite(0);
        } else {
            var10 -= 0.1875;
            var18 = Block.UNLIT_REDSTONE_TORCH.getSprite(0);
        }

        switch (var7) {
            case 0:
                var12 = -0.3125;
                var16 = 1.0;
                break;
            case 1:
                var8 = 0.3125;
                var14 = -1.0;
                break;
            case 2:
                var12 = 0.3125;
                var16 = -1.0;
                break;
            case 3:
                var8 = -0.3125;
                var14 = 1.0;
        }

        this.tesselateTorch(var1, var2 + 0.25 * var14 + 0.1875 * var16, var3 - 0.1875F, var4 + 0.25 * var16 + 0.1875 * var14, 0.0, 0.0);
        this.tesselateTorch(var1, var2 + 0.25 * var14 + -0.1875 * var16, var3 - 0.1875F, var4 + 0.25 * var16 + -0.1875 * var14, 0.0, 0.0);
        this.setForcedSprite(var18);
        this.tesselateTorch(var1, var2 + var8, var3 + var10, var4 + var12, 0.0, 0.0);
        this.clearForcedSprite();
        this.tesselateDiodeBase(var1, var2, var3, var4, var7);
        return true;
    }

    private boolean tesselateDiode(DiodeBlock var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        this.tesselateDiodeBase(var1, var2, var3, var4, this.world.getBlockMetadata(var2, var3, var4) & 3);
        return true;
    }

    private void tesselateDiodeBase(DiodeBlock var1, int var2, int var3, int var4, int var5) {
        Tesselator var6 = Tesselator.INSTANCE;
        int var7 = var1.getSprite(1);
        int var8 = (var7 & 15) << 4;
        int var9 = var7 & 240;
        this.tesselateBlock(var1, var2, var3, var4);
        var6.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var6.color(1.0F, 1.0F, 1.0F);
        double var10 = var8 / 256.0F;
        double var12 = (var8 + 15.99F) / 256.0F;
        double var14 = var9 / 256.0F;
        double var16 = (var9 + 15.99F) / 256.0F;
        double var18 = 0.125;
        double var20 = var2 + 1;
        double var22 = var2 + 1;
        double var24 = var2 + 0;
        double var26 = var2 + 0;
        double var28 = var4 + 0;
        double var30 = var4 + 1;
        double var32 = var4 + 1;
        double var34 = var4 + 0;
        double var36 = var3 + var18;
        if (var5 == 2) {
            var20 = var22 = var2 + 0;
            var24 = var26 = var2 + 1;
            var28 = var34 = var4 + 1;
            var30 = var32 = var4 + 0;
        } else if (var5 == 3) {
            var20 = var26 = var2 + 0;
            var22 = var24 = var2 + 1;
            var28 = var30 = var4 + 0;
            var32 = var34 = var4 + 1;
        } else if (var5 == 1) {
            var20 = var26 = var2 + 1;
            var22 = var24 = var2 + 0;
            var28 = var30 = var4 + 1;
            var32 = var34 = var4 + 0;
        }

        var6.vertex(var26, var36, var34, var10, var14);
        var6.vertex(var24, var36, var32, var10, var16);
        var6.vertex(var22, var36, var30, var12, var16);
        var6.vertex(var20, var36, var28, var12, var14);
    }

    public void renderExtendedPistonBase(Block var1, int var2, int var3, int var4) {
        this.renderFaceAlways = true;
        this.tesselatePistonBase(var1, var2, var3, var4, true);
        this.renderFaceAlways = false;
    }

    private boolean tesselatePistonBase(Block var1, int var2, int var3, int var4, boolean var5) {
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        boolean var7 = var5 || (var6 & 8) != 0;
        int var8 = PistonBaseBlock.getFacing(var6);
        if (var7) {
            switch (var8) {
                case 0:
                    this.northFaceRotation = 3;
                    this.southFaceRotation = 3;
                    this.westFaceRotation = 3;
                    this.eastFaceRotation = 3;
                    this.prepare(0.0, 0.25, 0.0, 1.0, 1.0, 1.0);
                    break;
                case 1:
                    this.prepare(0.0, 0.0, 0.0, 1.0, 0.75, 1.0);
                    break;
                case 2:
                    this.westFaceRotation = 1;
                    this.eastFaceRotation = 2;
                    this.prepare(0.0, 0.0, 0.25, 1.0, 1.0, 1.0);
                    break;
                case 3:
                    this.westFaceRotation = 2;
                    this.eastFaceRotation = 1;
                    this.topFaceRotation = 3;
                    this.bottomFaceRotation = 3;
                    this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 0.75);
                    break;
                case 4:
                    this.northFaceRotation = 1;
                    this.southFaceRotation = 2;
                    this.topFaceRotation = 2;
                    this.bottomFaceRotation = 1;
                    this.prepare(0.25, 0.0, 0.0, 1.0, 1.0, 1.0);
                    break;
                case 5:
                    this.northFaceRotation = 2;
                    this.southFaceRotation = 1;
                    this.topFaceRotation = 1;
                    this.bottomFaceRotation = 2;
                    this.prepare(0.0, 0.0, 0.0, 0.75, 1.0, 1.0);
            }

            this.tesselateBlock(var1, var2, var3, var4);
            this.northFaceRotation = 0;
            this.southFaceRotation = 0;
            this.westFaceRotation = 0;
            this.eastFaceRotation = 0;
            this.topFaceRotation = 0;
            this.bottomFaceRotation = 0;
            this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        } else {
            switch (var8) {
                case 0:
                    this.northFaceRotation = 3;
                    this.southFaceRotation = 3;
                    this.westFaceRotation = 3;
                    this.eastFaceRotation = 3;
                case 1:
                default:
                    break;
                case 2:
                    this.westFaceRotation = 1;
                    this.eastFaceRotation = 2;
                    break;
                case 3:
                    this.westFaceRotation = 2;
                    this.eastFaceRotation = 1;
                    this.topFaceRotation = 3;
                    this.bottomFaceRotation = 3;
                    break;
                case 4:
                    this.northFaceRotation = 1;
                    this.southFaceRotation = 2;
                    this.topFaceRotation = 2;
                    this.bottomFaceRotation = 1;
                    break;
                case 5:
                    this.northFaceRotation = 2;
                    this.southFaceRotation = 1;
                    this.topFaceRotation = 1;
                    this.bottomFaceRotation = 2;
            }

            this.tesselateBlock(var1, var2, var3, var4);
            this.northFaceRotation = 0;
            this.southFaceRotation = 0;
            this.westFaceRotation = 0;
            this.eastFaceRotation = 0;
            this.topFaceRotation = 0;
            this.bottomFaceRotation = 0;
        }

        return true;
    }

    private void tesselatePistonSideX(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        int var16 = 108;
        if (this.forcedSprite >= 0) {
            var16 = this.forcedSprite;
        }

        int var17 = (var16 & 15) << 4;
        int var18 = var16 & 240;
        Tesselator var19 = Tesselator.INSTANCE;
        double var20 = (var17 + 0) / 256.0F;
        double var22 = (var18 + 0) / 256.0F;
        double var24 = (var17 + var14 - 0.01) / 256.0;
        double var26 = (var18 + 4.0F - 0.01) / 256.0;
        var19.color(var13, var13, var13);
        var19.vertex(var1, var7, var9, var24, var22);
        var19.vertex(var1, var5, var9, var20, var22);
        var19.vertex(var3, var5, var11, var20, var26);
        var19.vertex(var3, var7, var11, var24, var26);
    }

    private void tesselatePistonSideY(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        int var16 = 108;
        if (this.forcedSprite >= 0) {
            var16 = this.forcedSprite;
        }

        int var17 = (var16 & 15) << 4;
        int var18 = var16 & 240;
        Tesselator var19 = Tesselator.INSTANCE;
        double var20 = (var17 + 0) / 256.0F;
        double var22 = (var18 + 0) / 256.0F;
        double var24 = (var17 + var14 - 0.01) / 256.0;
        double var26 = (var18 + 4.0F - 0.01) / 256.0;
        var19.color(var13, var13, var13);
        var19.vertex(var1, var5, var11, var24, var22);
        var19.vertex(var1, var5, var9, var20, var22);
        var19.vertex(var3, var7, var9, var20, var26);
        var19.vertex(var3, var7, var11, var24, var26);
    }

    private void tesselatePistonSideZ(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        int var16 = 108;
        if (this.forcedSprite >= 0) {
            var16 = this.forcedSprite;
        }

        int var17 = (var16 & 15) << 4;
        int var18 = var16 & 240;
        Tesselator var19 = Tesselator.INSTANCE;
        double var20 = (var17 + 0) / 256.0F;
        double var22 = (var18 + 0) / 256.0F;
        double var24 = (var17 + var14 - 0.01) / 256.0;
        double var26 = (var18 + 4.0F - 0.01) / 256.0;
        var19.color(var13, var13, var13);
        var19.vertex(var3, var5, var9, var24, var22);
        var19.vertex(var1, var5, var9, var20, var22);
        var19.vertex(var1, var7, var11, var20, var26);
        var19.vertex(var3, var7, var11, var24, var26);
    }

    public void renderPistonHead(Block var1, int var2, int var3, int var4, boolean var5) {
        this.renderFaceAlways = true;
        this.tesselatePistonHead(var1, var2, var3, var4, var5);
        this.renderFaceAlways = false;
    }

    private boolean tesselatePistonHead(Block var1, int var2, int var3, int var4, boolean var5) {
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        int var7 = PistonHeadBlock.getFacing(var6);
        float var11 = var1.getBrightness(this.world, var2, var3, var4);
        float var12 = var5 ? 1.0F : 0.5F;
        double var13 = var5 ? 16.0 : 8.0;
        switch (var7) {
            case 0:
                this.northFaceRotation = 3;
                this.southFaceRotation = 3;
                this.westFaceRotation = 3;
                this.eastFaceRotation = 3;
                this.prepare(0.0, 0.0, 0.0, 1.0, 0.25, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.tesselatePistonSideX(var2 + 0.375F, var2 + 0.625F, var3 + 0.25F, var3 + 0.25F + var12, var4 + 0.625F, var4 + 0.625F, var11 * 0.8F, var13);
                this.tesselatePistonSideX(var2 + 0.625F, var2 + 0.375F, var3 + 0.25F, var3 + 0.25F + var12, var4 + 0.375F, var4 + 0.375F, var11 * 0.8F, var13);
                this.tesselatePistonSideX(var2 + 0.375F, var2 + 0.375F, var3 + 0.25F, var3 + 0.25F + var12, var4 + 0.375F, var4 + 0.625F, var11 * 0.6F, var13);
                this.tesselatePistonSideX(var2 + 0.625F, var2 + 0.625F, var3 + 0.25F, var3 + 0.25F + var12, var4 + 0.625F, var4 + 0.375F, var11 * 0.6F, var13);
                break;
            case 1:
                this.prepare(0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.tesselatePistonSideX(
                    var2 + 0.375F, var2 + 0.625F, var3 - 0.25F + 1.0F - var12, var3 - 0.25F + 1.0F, var4 + 0.625F, var4 + 0.625F, var11 * 0.8F, var13
                );
                this.tesselatePistonSideX(
                    var2 + 0.625F, var2 + 0.375F, var3 - 0.25F + 1.0F - var12, var3 - 0.25F + 1.0F, var4 + 0.375F, var4 + 0.375F, var11 * 0.8F, var13
                );
                this.tesselatePistonSideX(
                    var2 + 0.375F, var2 + 0.375F, var3 - 0.25F + 1.0F - var12, var3 - 0.25F + 1.0F, var4 + 0.375F, var4 + 0.625F, var11 * 0.6F, var13
                );
                this.tesselatePistonSideX(
                    var2 + 0.625F, var2 + 0.625F, var3 - 0.25F + 1.0F - var12, var3 - 0.25F + 1.0F, var4 + 0.625F, var4 + 0.375F, var11 * 0.6F, var13
                );
                break;
            case 2:
                this.westFaceRotation = 1;
                this.eastFaceRotation = 2;
                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 0.25);
                this.tesselateBlock(var1, var2, var3, var4);
                this.tesselatePistonSideY(var2 + 0.375F, var2 + 0.375F, var3 + 0.625F, var3 + 0.375F, var4 + 0.25F, var4 + 0.25F + var12, var11 * 0.6F, var13);
                this.tesselatePistonSideY(var2 + 0.625F, var2 + 0.625F, var3 + 0.375F, var3 + 0.625F, var4 + 0.25F, var4 + 0.25F + var12, var11 * 0.6F, var13);
                this.tesselatePistonSideY(var2 + 0.375F, var2 + 0.625F, var3 + 0.375F, var3 + 0.375F, var4 + 0.25F, var4 + 0.25F + var12, var11 * 0.5F, var13);
                this.tesselatePistonSideY(var2 + 0.625F, var2 + 0.375F, var3 + 0.625F, var3 + 0.625F, var4 + 0.25F, var4 + 0.25F + var12, var11, var13);
                break;
            case 3:
                this.westFaceRotation = 2;
                this.eastFaceRotation = 1;
                this.topFaceRotation = 3;
                this.bottomFaceRotation = 3;
                this.prepare(0.0, 0.0, 0.75, 1.0, 1.0, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.tesselatePistonSideY(
                    var2 + 0.375F, var2 + 0.375F, var3 + 0.625F, var3 + 0.375F, var4 - 0.25F + 1.0F - var12, var4 - 0.25F + 1.0F, var11 * 0.6F, var13
                );
                this.tesselatePistonSideY(
                    var2 + 0.625F, var2 + 0.625F, var3 + 0.375F, var3 + 0.625F, var4 - 0.25F + 1.0F - var12, var4 - 0.25F + 1.0F, var11 * 0.6F, var13
                );
                this.tesselatePistonSideY(
                    var2 + 0.375F, var2 + 0.625F, var3 + 0.375F, var3 + 0.375F, var4 - 0.25F + 1.0F - var12, var4 - 0.25F + 1.0F, var11 * 0.5F, var13
                );
                this.tesselatePistonSideY(
                    var2 + 0.625F, var2 + 0.375F, var3 + 0.625F, var3 + 0.625F, var4 - 0.25F + 1.0F - var12, var4 - 0.25F + 1.0F, var11, var13
                );
                break;
            case 4:
                this.northFaceRotation = 1;
                this.southFaceRotation = 2;
                this.topFaceRotation = 2;
                this.bottomFaceRotation = 1;
                this.prepare(0.0, 0.0, 0.0, 0.25, 1.0, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.tesselatePistonSideZ(var2 + 0.25F, var2 + 0.25F + var12, var3 + 0.375F, var3 + 0.375F, var4 + 0.625F, var4 + 0.375F, var11 * 0.5F, var13);
                this.tesselatePistonSideZ(var2 + 0.25F, var2 + 0.25F + var12, var3 + 0.625F, var3 + 0.625F, var4 + 0.375F, var4 + 0.625F, var11, var13);
                this.tesselatePistonSideZ(var2 + 0.25F, var2 + 0.25F + var12, var3 + 0.375F, var3 + 0.625F, var4 + 0.375F, var4 + 0.375F, var11 * 0.6F, var13);
                this.tesselatePistonSideZ(var2 + 0.25F, var2 + 0.25F + var12, var3 + 0.625F, var3 + 0.375F, var4 + 0.625F, var4 + 0.625F, var11 * 0.6F, var13);
                break;
            case 5:
                this.northFaceRotation = 2;
                this.southFaceRotation = 1;
                this.topFaceRotation = 1;
                this.bottomFaceRotation = 2;
                this.prepare(0.75, 0.0, 0.0, 1.0, 1.0, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.tesselatePistonSideZ(
                    var2 - 0.25F + 1.0F - var12, var2 - 0.25F + 1.0F, var3 + 0.375F, var3 + 0.375F, var4 + 0.625F, var4 + 0.375F, var11 * 0.5F, var13
                );
                this.tesselatePistonSideZ(
                    var2 - 0.25F + 1.0F - var12, var2 - 0.25F + 1.0F, var3 + 0.625F, var3 + 0.625F, var4 + 0.375F, var4 + 0.625F, var11, var13
                );
                this.tesselatePistonSideZ(
                    var2 - 0.25F + 1.0F - var12, var2 - 0.25F + 1.0F, var3 + 0.375F, var3 + 0.625F, var4 + 0.375F, var4 + 0.375F, var11 * 0.6F, var13
                );
                this.tesselatePistonSideZ(
                    var2 - 0.25F + 1.0F - var12, var2 - 0.25F + 1.0F, var3 + 0.625F, var3 + 0.375F, var4 + 0.625F, var4 + 0.625F, var11 * 0.6F, var13
                );
        }

        this.northFaceRotation = 0;
        this.southFaceRotation = 0;
        this.westFaceRotation = 0;
        this.eastFaceRotation = 0;
        this.topFaceRotation = 0;
        this.bottomFaceRotation = 0;
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return true;
    }

    public boolean tesselateLever(Block var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlockMetadata(var2, var3, var4);
        int var6 = var5 & 7;
        boolean var7 = (var5 & 8) > 0;
        Tesselator var8 = Tesselator.INSTANCE;
        boolean var9 = this.forcedSprite >= 0;
        if (!var9) {
            this.forcedSprite = Block.COBBLESTONE.sprite;
        }

        float var10 = 0.25F;
        float var11 = 0.1875F;
        float var12 = 0.1875F;
        if (var6 == 5) {
            this.prepare(0.5F - var11, 0.0, 0.5F - var10, 0.5F + var11, var12, 0.5F + var10);
        } else if (var6 == 6) {
            this.prepare(0.5F - var10, 0.0, 0.5F - var11, 0.5F + var10, var12, 0.5F + var11);
        } else if (var6 == 4) {
            this.prepare(0.5F - var11, 0.5F - var10, 1.0F - var12, 0.5F + var11, 0.5F + var10, 1.0);
        } else if (var6 == 3) {
            this.prepare(0.5F - var11, 0.5F - var10, 0.0, 0.5F + var11, 0.5F + var10, var12);
        } else if (var6 == 2) {
            this.prepare(1.0F - var12, 0.5F - var10, 0.5F - var11, 1.0, 0.5F + var10, 0.5F + var11);
        } else if (var6 == 1) {
            this.prepare(0.0, 0.5F - var10, 0.5F - var11, var12, 0.5F + var10, 0.5F + var11);
        } else if (var6 == 0) {
            this.prepare(0.5F - var10, 1.0F - var12, 0.5F - var11, 0.5F + var10, 1.0, 0.5F + var11);
        } else if (var6 == 7) {
            this.prepare(0.5F - var11, 1.0F - var12, 0.5F - var10, 0.5F + var11, 1.0, 0.5F + var10);
        }

        this.tesselateBlock(var1, var2, var3, var4);
        if (!var9) {
            this.forcedSprite = -1;
        }

        var8.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var13 = 1.0F;
        if (Block.LIGHT[var1.id] > 0) {
            var13 = 1.0F;
        }

        var8.color(var13, var13, var13);
        int var14 = var1.getSprite(0);
        if (this.forcedSprite >= 0) {
            var14 = this.forcedSprite;
        }

        int var15 = (var14 & 15) << 4;
        int var16 = var14 & 240;
        float var17 = var15 / 256.0F;
        float var18 = (var15 + 15.99F) / 256.0F;
        float var19 = var16 / 256.0F;
        float var20 = (var16 + 15.99F) / 256.0F;
        Vec3d[] var21 = new Vec3d[8];
        float var22 = 0.0625F;
        float var23 = 0.0625F;
        float var24 = 0.625F;
        var21[0] = this.world.getVec3dPool().create(-var22, 0.0, -var23);
        var21[1] = this.world.getVec3dPool().create(var22, 0.0, -var23);
        var21[2] = this.world.getVec3dPool().create(var22, 0.0, var23);
        var21[3] = this.world.getVec3dPool().create(-var22, 0.0, var23);
        var21[4] = this.world.getVec3dPool().create(-var22, var24, -var23);
        var21[5] = this.world.getVec3dPool().create(var22, var24, -var23);
        var21[6] = this.world.getVec3dPool().create(var22, var24, var23);
        var21[7] = this.world.getVec3dPool().create(-var22, var24, var23);

        for (int var25 = 0; var25 < 8; var25++) {
            if (var7) {
                var21[var25].z -= 0.0625;
                var21[var25].rotateX((float) Math.PI * 2.0F / 9.0F);
            } else {
                var21[var25].z += 0.0625;
                var21[var25].rotateX((float) -Math.PI * 2.0F / 9.0F);
            }

            if (var6 == 0 || var6 == 7) {
                var21[var25].rotateZ((float) Math.PI);
            }

            if (var6 == 6 || var6 == 0) {
                var21[var25].rotateY((float) (Math.PI / 2));
            }

            if (var6 > 0 && var6 < 5) {
                var21[var25].y -= 0.375;
                var21[var25].rotateX((float) (Math.PI / 2));
                if (var6 == 4) {
                    var21[var25].rotateY(0.0F);
                }

                if (var6 == 3) {
                    var21[var25].rotateY((float) Math.PI);
                }

                if (var6 == 2) {
                    var21[var25].rotateY((float) (Math.PI / 2));
                }

                if (var6 == 1) {
                    var21[var25].rotateY((float) (-Math.PI / 2));
                }

                var21[var25].x += var2 + 0.5;
                var21[var25].y += var3 + 0.5F;
                var21[var25].z += var4 + 0.5;
            } else if (var6 != 0 && var6 != 7) {
                var21[var25].x += var2 + 0.5;
                var21[var25].y += var3 + 0.125F;
                var21[var25].z += var4 + 0.5;
            } else {
                var21[var25].x += var2 + 0.5;
                var21[var25].y += var3 + 0.875F;
                var21[var25].z += var4 + 0.5;
            }
        }

        Vec3d var30 = null;
        Vec3d var26 = null;
        Vec3d var27 = null;
        Vec3d var28 = null;

        for (int var29 = 0; var29 < 6; var29++) {
            if (var29 == 0) {
                var17 = (var15 + 7) / 256.0F;
                var18 = (var15 + 9 - 0.01F) / 256.0F;
                var19 = (var16 + 6) / 256.0F;
                var20 = (var16 + 8 - 0.01F) / 256.0F;
            } else if (var29 == 2) {
                var17 = (var15 + 7) / 256.0F;
                var18 = (var15 + 9 - 0.01F) / 256.0F;
                var19 = (var16 + 6) / 256.0F;
                var20 = (var16 + 16 - 0.01F) / 256.0F;
            }

            if (var29 == 0) {
                var30 = var21[0];
                var26 = var21[1];
                var27 = var21[2];
                var28 = var21[3];
            } else if (var29 == 1) {
                var30 = var21[7];
                var26 = var21[6];
                var27 = var21[5];
                var28 = var21[4];
            } else if (var29 == 2) {
                var30 = var21[1];
                var26 = var21[0];
                var27 = var21[4];
                var28 = var21[5];
            } else if (var29 == 3) {
                var30 = var21[2];
                var26 = var21[1];
                var27 = var21[5];
                var28 = var21[6];
            } else if (var29 == 4) {
                var30 = var21[3];
                var26 = var21[2];
                var27 = var21[6];
                var28 = var21[7];
            } else if (var29 == 5) {
                var30 = var21[0];
                var26 = var21[3];
                var27 = var21[7];
                var28 = var21[4];
            }

            var8.vertex(var30.x, var30.y, var30.z, var17, var20);
            var8.vertex(var26.x, var26.y, var26.z, var18, var20);
            var8.vertex(var27.x, var27.y, var27.z, var18, var19);
            var8.vertex(var28.x, var28.y, var28.z, var17, var19);
        }

        return true;
    }

    public boolean tesselateTripwireHook(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        int var7 = var6 & 3;
        boolean var8 = (var6 & 4) == 4;
        boolean var9 = (var6 & 8) == 8;
        boolean var10 = !this.world.hasSolidTop(var2, var3 - 1, var4);
        boolean var11 = this.forcedSprite >= 0;
        if (!var11) {
            this.forcedSprite = Block.PLANKS.sprite;
        }

        float var12 = 0.25F;
        float var13 = 0.125F;
        float var14 = 0.125F;
        float var15 = 0.3F - var12;
        float var16 = 0.3F + var12;
        if (var7 == 2) {
            this.prepare(0.5F - var13, var15, 1.0F - var14, 0.5F + var13, var16, 1.0);
        } else if (var7 == 0) {
            this.prepare(0.5F - var13, var15, 0.0, 0.5F + var13, var16, var14);
        } else if (var7 == 1) {
            this.prepare(1.0F - var14, var15, 0.5F - var13, 1.0, var16, 0.5F + var13);
        } else if (var7 == 3) {
            this.prepare(0.0, var15, 0.5F - var13, var14, var16, 0.5F + var13);
        }

        this.tesselateBlock(var1, var2, var3, var4);
        if (!var11) {
            this.forcedSprite = -1;
        }

        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var17 = 1.0F;
        if (Block.LIGHT[var1.id] > 0) {
            var17 = 1.0F;
        }

        var5.color(var17, var17, var17);
        int var18 = var1.getSprite(0);
        if (this.forcedSprite >= 0) {
            var18 = this.forcedSprite;
        }

        int var19 = (var18 & 15) << 4;
        int var20 = var18 & 240;
        float var21 = var19 / 256.0F;
        float var22 = (var19 + 15.99F) / 256.0F;
        float var23 = var20 / 256.0F;
        float var24 = (var20 + 15.99F) / 256.0F;
        Vec3d[] var25 = new Vec3d[8];
        float var26 = 0.046875F;
        float var27 = 0.046875F;
        float var28 = 0.3125F;
        var25[0] = this.world.getVec3dPool().create(-var26, 0.0, -var27);
        var25[1] = this.world.getVec3dPool().create(var26, 0.0, -var27);
        var25[2] = this.world.getVec3dPool().create(var26, 0.0, var27);
        var25[3] = this.world.getVec3dPool().create(-var26, 0.0, var27);
        var25[4] = this.world.getVec3dPool().create(-var26, var28, -var27);
        var25[5] = this.world.getVec3dPool().create(var26, var28, -var27);
        var25[6] = this.world.getVec3dPool().create(var26, var28, var27);
        var25[7] = this.world.getVec3dPool().create(-var26, var28, var27);

        for (int var29 = 0; var29 < 8; var29++) {
            var25[var29].z += 0.0625;
            if (var9) {
                var25[var29].rotateX((float) (Math.PI / 6));
                var25[var29].y -= 0.4375;
            } else if (var8) {
                var25[var29].rotateX(0.08726647F);
                var25[var29].y -= 0.4375;
            } else {
                var25[var29].rotateX((float) -Math.PI * 2.0F / 9.0F);
                var25[var29].y -= 0.375;
            }

            var25[var29].rotateX((float) (Math.PI / 2));
            if (var7 == 2) {
                var25[var29].rotateY(0.0F);
            }

            if (var7 == 0) {
                var25[var29].rotateY((float) Math.PI);
            }

            if (var7 == 1) {
                var25[var29].rotateY((float) (Math.PI / 2));
            }

            if (var7 == 3) {
                var25[var29].rotateY((float) (-Math.PI / 2));
            }

            var25[var29].x += var2 + 0.5;
            var25[var29].y += var3 + 0.3125F;
            var25[var29].z += var4 + 0.5;
        }

        Vec3d var62 = null;
        Vec3d var30 = null;
        Vec3d var31 = null;
        Vec3d var32 = null;
        byte var33 = 7;
        byte var34 = 9;
        byte var35 = 9;
        byte var36 = 16;

        for (int var37 = 0; var37 < 6; var37++) {
            if (var37 == 0) {
                var62 = var25[0];
                var30 = var25[1];
                var31 = var25[2];
                var32 = var25[3];
                var21 = (var19 + var33) / 256.0F;
                var22 = (var19 + var34) / 256.0F;
                var23 = (var20 + var35) / 256.0F;
                var24 = (var20 + var35 + 2) / 256.0F;
            } else if (var37 == 1) {
                var62 = var25[7];
                var30 = var25[6];
                var31 = var25[5];
                var32 = var25[4];
            } else if (var37 == 2) {
                var62 = var25[1];
                var30 = var25[0];
                var31 = var25[4];
                var32 = var25[5];
                var21 = (var19 + var33) / 256.0F;
                var22 = (var19 + var34) / 256.0F;
                var23 = (var20 + var35) / 256.0F;
                var24 = (var20 + var36) / 256.0F;
            } else if (var37 == 3) {
                var62 = var25[2];
                var30 = var25[1];
                var31 = var25[5];
                var32 = var25[6];
            } else if (var37 == 4) {
                var62 = var25[3];
                var30 = var25[2];
                var31 = var25[6];
                var32 = var25[7];
            } else if (var37 == 5) {
                var62 = var25[0];
                var30 = var25[3];
                var31 = var25[7];
                var32 = var25[4];
            }

            var5.vertex(var62.x, var62.y, var62.z, var21, var24);
            var5.vertex(var30.x, var30.y, var30.z, var22, var24);
            var5.vertex(var31.x, var31.y, var31.z, var22, var23);
            var5.vertex(var32.x, var32.y, var32.z, var21, var23);
        }

        float var63 = 0.09375F;
        float var38 = 0.09375F;
        float var39 = 0.03125F;
        var25[0] = this.world.getVec3dPool().create(-var63, 0.0, -var38);
        var25[1] = this.world.getVec3dPool().create(var63, 0.0, -var38);
        var25[2] = this.world.getVec3dPool().create(var63, 0.0, var38);
        var25[3] = this.world.getVec3dPool().create(-var63, 0.0, var38);
        var25[4] = this.world.getVec3dPool().create(-var63, var39, -var38);
        var25[5] = this.world.getVec3dPool().create(var63, var39, -var38);
        var25[6] = this.world.getVec3dPool().create(var63, var39, var38);
        var25[7] = this.world.getVec3dPool().create(-var63, var39, var38);

        for (int var40 = 0; var40 < 8; var40++) {
            var25[var40].z += 0.21875;
            if (var9) {
                var25[var40].y -= 0.09375;
                var25[var40].z -= 0.1625;
                var25[var40].rotateX(0.0F);
            } else if (var8) {
                var25[var40].y += 0.015625;
                var25[var40].z -= 0.171875;
                var25[var40].rotateX(0.17453294F);
            } else {
                var25[var40].rotateX(0.87266463F);
            }

            if (var7 == 2) {
                var25[var40].rotateY(0.0F);
            }

            if (var7 == 0) {
                var25[var40].rotateY((float) Math.PI);
            }

            if (var7 == 1) {
                var25[var40].rotateY((float) (Math.PI / 2));
            }

            if (var7 == 3) {
                var25[var40].rotateY((float) (-Math.PI / 2));
            }

            var25[var40].x += var2 + 0.5;
            var25[var40].y += var3 + 0.3125F;
            var25[var40].z += var4 + 0.5;
        }

        byte var64 = 5;
        byte var41 = 11;
        byte var42 = 3;
        byte var43 = 9;

        for (int var44 = 0; var44 < 6; var44++) {
            if (var44 == 0) {
                var62 = var25[0];
                var30 = var25[1];
                var31 = var25[2];
                var32 = var25[3];
                var21 = (var19 + var64) / 256.0F;
                var22 = (var19 + var41) / 256.0F;
                var23 = (var20 + var42) / 256.0F;
                var24 = (var20 + var43) / 256.0F;
            } else if (var44 == 1) {
                var62 = var25[7];
                var30 = var25[6];
                var31 = var25[5];
                var32 = var25[4];
            } else if (var44 == 2) {
                var62 = var25[1];
                var30 = var25[0];
                var31 = var25[4];
                var32 = var25[5];
                var21 = (var19 + var64) / 256.0F;
                var22 = (var19 + var41) / 256.0F;
                var23 = (var20 + var42) / 256.0F;
                var24 = (var20 + var42 + 2) / 256.0F;
            } else if (var44 == 3) {
                var62 = var25[2];
                var30 = var25[1];
                var31 = var25[5];
                var32 = var25[6];
            } else if (var44 == 4) {
                var62 = var25[3];
                var30 = var25[2];
                var31 = var25[6];
                var32 = var25[7];
            } else if (var44 == 5) {
                var62 = var25[0];
                var30 = var25[3];
                var31 = var25[7];
                var32 = var25[4];
            }

            var5.vertex(var62.x, var62.y, var62.z, var21, var24);
            var5.vertex(var30.x, var30.y, var30.z, var22, var24);
            var5.vertex(var31.x, var31.y, var31.z, var22, var23);
            var5.vertex(var32.x, var32.y, var32.z, var21, var23);
        }

        if (var8) {
            double var65 = var25[0].y;
            float var46 = 0.03125F;
            float var47 = 0.5F - var46 / 2.0F;
            float var48 = var47 + var46;
            int var49 = (Block.TRIPWIRE.sprite & 15) << 4;
            int var50 = Block.TRIPWIRE.sprite & 240;
            double var51 = var49 / 256.0F;
            double var53 = (var49 + 16) / 256.0F;
            double var55 = (var50 + (var8 ? 2 : 0)) / 256.0F;
            double var57 = (var50 + (var8 ? 4 : 2)) / 256.0F;
            double var59 = (var10 ? 3.5F : 1.5F) / 16.0;
            var17 = var1.getBrightness(this.world, var2, var3, var4) * 0.75F;
            var5.color(var17, var17, var17);
            if (var7 == 2) {
                var5.vertex(var2 + var47, var3 + var59, var4 + 0.25, var51, var55);
                var5.vertex(var2 + var48, var3 + var59, var4 + 0.25, var51, var57);
                var5.vertex(var2 + var48, var3 + var59, var4, var53, var57);
                var5.vertex(var2 + var47, var3 + var59, var4, var53, var55);
                var5.vertex(var2 + var47, var65, var4 + 0.5, var51, var55);
                var5.vertex(var2 + var48, var65, var4 + 0.5, var51, var57);
                var5.vertex(var2 + var48, var3 + var59, var4 + 0.25, var53, var57);
                var5.vertex(var2 + var47, var3 + var59, var4 + 0.25, var53, var55);
            } else if (var7 == 0) {
                var5.vertex(var2 + var47, var3 + var59, var4 + 0.75, var51, var55);
                var5.vertex(var2 + var48, var3 + var59, var4 + 0.75, var51, var57);
                var5.vertex(var2 + var48, var65, var4 + 0.5, var53, var57);
                var5.vertex(var2 + var47, var65, var4 + 0.5, var53, var55);
                var5.vertex(var2 + var47, var3 + var59, var4 + 1, var51, var55);
                var5.vertex(var2 + var48, var3 + var59, var4 + 1, var51, var57);
                var5.vertex(var2 + var48, var3 + var59, var4 + 0.75, var53, var57);
                var5.vertex(var2 + var47, var3 + var59, var4 + 0.75, var53, var55);
            } else if (var7 == 1) {
                var5.vertex(var2, var3 + var59, var4 + var48, var51, var57);
                var5.vertex(var2 + 0.25, var3 + var59, var4 + var48, var53, var57);
                var5.vertex(var2 + 0.25, var3 + var59, var4 + var47, var53, var55);
                var5.vertex(var2, var3 + var59, var4 + var47, var51, var55);
                var5.vertex(var2 + 0.25, var3 + var59, var4 + var48, var51, var57);
                var5.vertex(var2 + 0.5, var65, var4 + var48, var53, var57);
                var5.vertex(var2 + 0.5, var65, var4 + var47, var53, var55);
                var5.vertex(var2 + 0.25, var3 + var59, var4 + var47, var51, var55);
            } else {
                var5.vertex(var2 + 0.5, var65, var4 + var48, var51, var57);
                var5.vertex(var2 + 0.75, var3 + var59, var4 + var48, var53, var57);
                var5.vertex(var2 + 0.75, var3 + var59, var4 + var47, var53, var55);
                var5.vertex(var2 + 0.5, var65, var4 + var47, var51, var55);
                var5.vertex(var2 + 0.75, var3 + var59, var4 + var48, var51, var57);
                var5.vertex(var2 + 1, var3 + var59, var4 + var48, var53, var57);
                var5.vertex(var2 + 1, var3 + var59, var4 + var47, var53, var55);
                var5.vertex(var2 + 0.75, var3 + var59, var4 + var47, var51, var55);
            }
        }

        return true;
    }

    public boolean tesselateTripwire(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = var1.getSprite(0);
        int var7 = this.world.getBlockMetadata(var2, var3, var4);
        boolean var8 = (var7 & 4) == 4;
        boolean var9 = (var7 & 2) == 2;
        if (this.forcedSprite >= 0) {
            var6 = this.forcedSprite;
        }

        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var10 = var1.getBrightness(this.world, var2, var3, var4) * 0.75F;
        var5.color(var10, var10, var10);
        int var11 = (var6 & 15) << 4;
        int var12 = var6 & 240;
        double var13 = var11 / 256.0F;
        double var15 = (var11 + 16) / 256.0F;
        double var17 = (var12 + (var8 ? 2 : 0)) / 256.0F;
        double var19 = (var12 + (var8 ? 4 : 2)) / 256.0F;
        double var21 = (var9 ? 3.5F : 1.5F) / 16.0;
        boolean var23 = TripwireBlock.shouldConnectTo(this.world, var2, var3, var4, var7, 1);
        boolean var24 = TripwireBlock.shouldConnectTo(this.world, var2, var3, var4, var7, 3);
        boolean var25 = TripwireBlock.shouldConnectTo(this.world, var2, var3, var4, var7, 2);
        boolean var26 = TripwireBlock.shouldConnectTo(this.world, var2, var3, var4, var7, 0);
        float var27 = 0.03125F;
        float var28 = 0.5F - var27 / 2.0F;
        float var29 = var28 + var27;
        if (!var25 && !var24 && !var26 && !var23) {
            var25 = true;
            var26 = true;
        }

        if (var25) {
            var5.vertex(var2 + var28, var3 + var21, var4 + 0.25, var13, var17);
            var5.vertex(var2 + var29, var3 + var21, var4 + 0.25, var13, var19);
            var5.vertex(var2 + var29, var3 + var21, var4, var15, var19);
            var5.vertex(var2 + var28, var3 + var21, var4, var15, var17);
            var5.vertex(var2 + var28, var3 + var21, var4, var15, var17);
            var5.vertex(var2 + var29, var3 + var21, var4, var15, var19);
            var5.vertex(var2 + var29, var3 + var21, var4 + 0.25, var13, var19);
            var5.vertex(var2 + var28, var3 + var21, var4 + 0.25, var13, var17);
        }

        if (var25 || var26 && !var24 && !var23) {
            var5.vertex(var2 + var28, var3 + var21, var4 + 0.5, var13, var17);
            var5.vertex(var2 + var29, var3 + var21, var4 + 0.5, var13, var19);
            var5.vertex(var2 + var29, var3 + var21, var4 + 0.25, var15, var19);
            var5.vertex(var2 + var28, var3 + var21, var4 + 0.25, var15, var17);
            var5.vertex(var2 + var28, var3 + var21, var4 + 0.25, var15, var17);
            var5.vertex(var2 + var29, var3 + var21, var4 + 0.25, var15, var19);
            var5.vertex(var2 + var29, var3 + var21, var4 + 0.5, var13, var19);
            var5.vertex(var2 + var28, var3 + var21, var4 + 0.5, var13, var17);
        }

        if (var26 || var25 && !var24 && !var23) {
            var5.vertex(var2 + var28, var3 + var21, var4 + 0.75, var13, var17);
            var5.vertex(var2 + var29, var3 + var21, var4 + 0.75, var13, var19);
            var5.vertex(var2 + var29, var3 + var21, var4 + 0.5, var15, var19);
            var5.vertex(var2 + var28, var3 + var21, var4 + 0.5, var15, var17);
            var5.vertex(var2 + var28, var3 + var21, var4 + 0.5, var15, var17);
            var5.vertex(var2 + var29, var3 + var21, var4 + 0.5, var15, var19);
            var5.vertex(var2 + var29, var3 + var21, var4 + 0.75, var13, var19);
            var5.vertex(var2 + var28, var3 + var21, var4 + 0.75, var13, var17);
        }

        if (var26) {
            var5.vertex(var2 + var28, var3 + var21, var4 + 1, var13, var17);
            var5.vertex(var2 + var29, var3 + var21, var4 + 1, var13, var19);
            var5.vertex(var2 + var29, var3 + var21, var4 + 0.75, var15, var19);
            var5.vertex(var2 + var28, var3 + var21, var4 + 0.75, var15, var17);
            var5.vertex(var2 + var28, var3 + var21, var4 + 0.75, var15, var17);
            var5.vertex(var2 + var29, var3 + var21, var4 + 0.75, var15, var19);
            var5.vertex(var2 + var29, var3 + var21, var4 + 1, var13, var19);
            var5.vertex(var2 + var28, var3 + var21, var4 + 1, var13, var17);
        }

        if (var23) {
            var5.vertex(var2, var3 + var21, var4 + var29, var13, var19);
            var5.vertex(var2 + 0.25, var3 + var21, var4 + var29, var15, var19);
            var5.vertex(var2 + 0.25, var3 + var21, var4 + var28, var15, var17);
            var5.vertex(var2, var3 + var21, var4 + var28, var13, var17);
            var5.vertex(var2, var3 + var21, var4 + var28, var13, var17);
            var5.vertex(var2 + 0.25, var3 + var21, var4 + var28, var15, var17);
            var5.vertex(var2 + 0.25, var3 + var21, var4 + var29, var15, var19);
            var5.vertex(var2, var3 + var21, var4 + var29, var13, var19);
        }

        if (var23 || var24 && !var25 && !var26) {
            var5.vertex(var2 + 0.25, var3 + var21, var4 + var29, var13, var19);
            var5.vertex(var2 + 0.5, var3 + var21, var4 + var29, var15, var19);
            var5.vertex(var2 + 0.5, var3 + var21, var4 + var28, var15, var17);
            var5.vertex(var2 + 0.25, var3 + var21, var4 + var28, var13, var17);
            var5.vertex(var2 + 0.25, var3 + var21, var4 + var28, var13, var17);
            var5.vertex(var2 + 0.5, var3 + var21, var4 + var28, var15, var17);
            var5.vertex(var2 + 0.5, var3 + var21, var4 + var29, var15, var19);
            var5.vertex(var2 + 0.25, var3 + var21, var4 + var29, var13, var19);
        }

        if (var24 || var23 && !var25 && !var26) {
            var5.vertex(var2 + 0.5, var3 + var21, var4 + var29, var13, var19);
            var5.vertex(var2 + 0.75, var3 + var21, var4 + var29, var15, var19);
            var5.vertex(var2 + 0.75, var3 + var21, var4 + var28, var15, var17);
            var5.vertex(var2 + 0.5, var3 + var21, var4 + var28, var13, var17);
            var5.vertex(var2 + 0.5, var3 + var21, var4 + var28, var13, var17);
            var5.vertex(var2 + 0.75, var3 + var21, var4 + var28, var15, var17);
            var5.vertex(var2 + 0.75, var3 + var21, var4 + var29, var15, var19);
            var5.vertex(var2 + 0.5, var3 + var21, var4 + var29, var13, var19);
        }

        if (var24) {
            var5.vertex(var2 + 0.75, var3 + var21, var4 + var29, var13, var19);
            var5.vertex(var2 + 1, var3 + var21, var4 + var29, var15, var19);
            var5.vertex(var2 + 1, var3 + var21, var4 + var28, var15, var17);
            var5.vertex(var2 + 0.75, var3 + var21, var4 + var28, var13, var17);
            var5.vertex(var2 + 0.75, var3 + var21, var4 + var28, var13, var17);
            var5.vertex(var2 + 1, var3 + var21, var4 + var28, var15, var17);
            var5.vertex(var2 + 1, var3 + var21, var4 + var29, var15, var19);
            var5.vertex(var2 + 0.75, var3 + var21, var4 + var29, var13, var19);
        }

        return true;
    }

    public boolean tesselateFire(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = var1.getSprite(0);
        if (this.forcedSprite >= 0) {
            var6 = this.forcedSprite;
        }

        var5.color(1.0F, 1.0F, 1.0F);
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        int var7 = (var6 & 15) << 4;
        int var8 = var6 & 240;
        double var9 = var7 / 256.0F;
        double var11 = (var7 + 15.99F) / 256.0F;
        double var13 = var8 / 256.0F;
        double var15 = (var8 + 15.99F) / 256.0F;
        float var17 = 1.4F;
        if (!this.world.hasSolidTop(var2, var3 - 1, var4) && !Block.FIRE.isFlammable(this.world, var2, var3 - 1, var4)) {
            float var59 = 0.2F;
            float var19 = 0.0625F;
            if ((var2 + var3 + var4 & 1) == 1) {
                var9 = var7 / 256.0F;
                var11 = (var7 + 15.99F) / 256.0F;
                var13 = (var8 + 16) / 256.0F;
                var15 = (var8 + 15.99F + 16.0F) / 256.0F;
            }

            if ((var2 / 2 + var3 / 2 + var4 / 2 & 1) == 1) {
                double var61 = var11;
                var11 = var9;
                var9 = var61;
            }

            if (Block.FIRE.isFlammable(this.world, var2 - 1, var3, var4)) {
                var5.vertex(var2 + var59, var3 + var17 + var19, var4 + 1, var11, var13);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1, var11, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + var59, var3 + var17 + var19, var4 + 0, var9, var13);
                var5.vertex(var2 + var59, var3 + var17 + var19, var4 + 0, var9, var13);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1, var11, var15);
                var5.vertex(var2 + var59, var3 + var17 + var19, var4 + 1, var11, var13);
            }

            if (Block.FIRE.isFlammable(this.world, var2 + 1, var3, var4)) {
                var5.vertex(var2 + 1 - var59, var3 + var17 + var19, var4 + 0, var9, var13);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 1, var11, var15);
                var5.vertex(var2 + 1 - var59, var3 + var17 + var19, var4 + 1, var11, var13);
                var5.vertex(var2 + 1 - var59, var3 + var17 + var19, var4 + 1, var11, var13);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 1, var11, var15);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 1 - var59, var3 + var17 + var19, var4 + 0, var9, var13);
            }

            if (Block.FIRE.isFlammable(this.world, var2, var3, var4 - 1)) {
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + var59, var11, var13);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var11, var15);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + var59, var9, var13);
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + var59, var9, var13);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var11, var15);
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + var59, var11, var13);
            }

            if (Block.FIRE.isFlammable(this.world, var2, var3, var4 + 1)) {
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + 1 - var59, var9, var13);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 1 - 0, var9, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1 - 0, var11, var15);
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + 1 - var59, var11, var13);
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + 1 - var59, var11, var13);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1 - 0, var11, var15);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 1 - 0, var9, var15);
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + 1 - var59, var9, var13);
            }

            if (Block.FIRE.isFlammable(this.world, var2, var3 + 1, var4)) {
                double var62 = var2 + 0.5 + 0.5;
                double var64 = var2 + 0.5 - 0.5;
                double var66 = var4 + 0.5 + 0.5;
                double var68 = var4 + 0.5 - 0.5;
                double var70 = var2 + 0.5 - 0.5;
                double var72 = var2 + 0.5 + 0.5;
                double var74 = var4 + 0.5 - 0.5;
                double var34 = var4 + 0.5 + 0.5;
                var9 = var7 / 256.0F;
                var11 = (var7 + 15.99F) / 256.0F;
                var13 = var8 / 256.0F;
                var15 = (var8 + 15.99F) / 256.0F;
                var3++;
                var17 = -0.2F;
                if ((var2 + var3 + var4 & 1) == 0) {
                    var5.vertex(var70, var3 + var17, var4 + 0, var11, var13);
                    var5.vertex(var62, var3 + 0, var4 + 0, var11, var15);
                    var5.vertex(var62, var3 + 0, var4 + 1, var9, var15);
                    var5.vertex(var70, var3 + var17, var4 + 1, var9, var13);
                    var9 = var7 / 256.0F;
                    var11 = (var7 + 15.99F) / 256.0F;
                    var13 = (var8 + 16) / 256.0F;
                    var15 = (var8 + 15.99F + 16.0F) / 256.0F;
                    var5.vertex(var72, var3 + var17, var4 + 1, var11, var13);
                    var5.vertex(var64, var3 + 0, var4 + 1, var11, var15);
                    var5.vertex(var64, var3 + 0, var4 + 0, var9, var15);
                    var5.vertex(var72, var3 + var17, var4 + 0, var9, var13);
                } else {
                    var5.vertex(var2 + 0, var3 + var17, var34, var11, var13);
                    var5.vertex(var2 + 0, var3 + 0, var68, var11, var15);
                    var5.vertex(var2 + 1, var3 + 0, var68, var9, var15);
                    var5.vertex(var2 + 1, var3 + var17, var34, var9, var13);
                    var9 = var7 / 256.0F;
                    var11 = (var7 + 15.99F) / 256.0F;
                    var13 = (var8 + 16) / 256.0F;
                    var15 = (var8 + 15.99F + 16.0F) / 256.0F;
                    var5.vertex(var2 + 1, var3 + var17, var74, var11, var13);
                    var5.vertex(var2 + 1, var3 + 0, var66, var11, var15);
                    var5.vertex(var2 + 0, var3 + 0, var66, var9, var15);
                    var5.vertex(var2 + 0, var3 + var17, var74, var9, var13);
                }
            }
        } else {
            double var18 = var2 + 0.5 + 0.2;
            double var20 = var2 + 0.5 - 0.2;
            double var22 = var4 + 0.5 + 0.2;
            double var24 = var4 + 0.5 - 0.2;
            double var26 = var2 + 0.5 - 0.3;
            double var28 = var2 + 0.5 + 0.3;
            double var30 = var4 + 0.5 - 0.3;
            double var32 = var4 + 0.5 + 0.3;
            var5.vertex(var26, var3 + var17, var4 + 1, var11, var13);
            var5.vertex(var18, var3 + 0, var4 + 1, var11, var15);
            var5.vertex(var18, var3 + 0, var4 + 0, var9, var15);
            var5.vertex(var26, var3 + var17, var4 + 0, var9, var13);
            var5.vertex(var28, var3 + var17, var4 + 0, var11, var13);
            var5.vertex(var20, var3 + 0, var4 + 0, var11, var15);
            var5.vertex(var20, var3 + 0, var4 + 1, var9, var15);
            var5.vertex(var28, var3 + var17, var4 + 1, var9, var13);
            var9 = var7 / 256.0F;
            var11 = (var7 + 15.99F) / 256.0F;
            var13 = (var8 + 16) / 256.0F;
            var15 = (var8 + 15.99F + 16.0F) / 256.0F;
            var5.vertex(var2 + 1, var3 + var17, var32, var11, var13);
            var5.vertex(var2 + 1, var3 + 0, var24, var11, var15);
            var5.vertex(var2 + 0, var3 + 0, var24, var9, var15);
            var5.vertex(var2 + 0, var3 + var17, var32, var9, var13);
            var5.vertex(var2 + 0, var3 + var17, var30, var11, var13);
            var5.vertex(var2 + 0, var3 + 0, var22, var11, var15);
            var5.vertex(var2 + 1, var3 + 0, var22, var9, var15);
            var5.vertex(var2 + 1, var3 + var17, var30, var9, var13);
            var18 = var2 + 0.5 - 0.5;
            var20 = var2 + 0.5 + 0.5;
            var22 = var4 + 0.5 - 0.5;
            var24 = var4 + 0.5 + 0.5;
            var26 = var2 + 0.5 - 0.4;
            var28 = var2 + 0.5 + 0.4;
            var30 = var4 + 0.5 - 0.4;
            var32 = var4 + 0.5 + 0.4;
            var5.vertex(var26, var3 + var17, var4 + 0, var9, var13);
            var5.vertex(var18, var3 + 0, var4 + 0, var9, var15);
            var5.vertex(var18, var3 + 0, var4 + 1, var11, var15);
            var5.vertex(var26, var3 + var17, var4 + 1, var11, var13);
            var5.vertex(var28, var3 + var17, var4 + 1, var9, var13);
            var5.vertex(var20, var3 + 0, var4 + 1, var9, var15);
            var5.vertex(var20, var3 + 0, var4 + 0, var11, var15);
            var5.vertex(var28, var3 + var17, var4 + 0, var11, var13);
            var9 = var7 / 256.0F;
            var11 = (var7 + 15.99F) / 256.0F;
            var13 = var8 / 256.0F;
            var15 = (var8 + 15.99F) / 256.0F;
            var5.vertex(var2 + 0, var3 + var17, var32, var9, var13);
            var5.vertex(var2 + 0, var3 + 0, var24, var9, var15);
            var5.vertex(var2 + 1, var3 + 0, var24, var11, var15);
            var5.vertex(var2 + 1, var3 + var17, var32, var11, var13);
            var5.vertex(var2 + 1, var3 + var17, var30, var9, var13);
            var5.vertex(var2 + 1, var3 + 0, var22, var9, var15);
            var5.vertex(var2 + 0, var3 + 0, var22, var11, var15);
            var5.vertex(var2 + 0, var3 + var17, var30, var11, var13);
        }

        return true;
    }

    public boolean tesselateRedstoneWire(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        int var7 = var1.getSprite(1, var6);
        if (this.forcedSprite >= 0) {
            var7 = this.forcedSprite;
        }

        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var8 = 1.0F;
        float var9 = var6 / 15.0F;
        float var10 = var9 * 0.6F + 0.4F;
        if (var6 == 0) {
            var10 = 0.3F;
        }

        float var11 = var9 * var9 * 0.7F - 0.5F;
        float var12 = var9 * var9 * 0.6F - 0.7F;
        if (var11 < 0.0F) {
            var11 = 0.0F;
        }

        if (var12 < 0.0F) {
            var12 = 0.0F;
        }

        var5.color(var10, var11, var12);
        int var13 = (var7 & 15) << 4;
        int var14 = var7 & 240;
        double var15 = var13 / 256.0F;
        double var17 = (var13 + 15.99F) / 256.0F;
        double var19 = var14 / 256.0F;
        double var21 = (var14 + 15.99F) / 256.0F;
        boolean var29 = RedstoneWireBlock.shouldConnectTo(this.world, var2 - 1, var3, var4, 1)
            || !this.world.isSolidBlock(var2 - 1, var3, var4) && RedstoneWireBlock.shouldConnectTo(this.world, var2 - 1, var3 - 1, var4, -1);
        boolean var30 = RedstoneWireBlock.shouldConnectTo(this.world, var2 + 1, var3, var4, 3)
            || !this.world.isSolidBlock(var2 + 1, var3, var4) && RedstoneWireBlock.shouldConnectTo(this.world, var2 + 1, var3 - 1, var4, -1);
        boolean var31 = RedstoneWireBlock.shouldConnectTo(this.world, var2, var3, var4 - 1, 2)
            || !this.world.isSolidBlock(var2, var3, var4 - 1) && RedstoneWireBlock.shouldConnectTo(this.world, var2, var3 - 1, var4 - 1, -1);
        boolean var32 = RedstoneWireBlock.shouldConnectTo(this.world, var2, var3, var4 + 1, 0)
            || !this.world.isSolidBlock(var2, var3, var4 + 1) && RedstoneWireBlock.shouldConnectTo(this.world, var2, var3 - 1, var4 + 1, -1);
        if (!this.world.isSolidBlock(var2, var3 + 1, var4)) {
            if (this.world.isSolidBlock(var2 - 1, var3, var4) && RedstoneWireBlock.shouldConnectTo(this.world, var2 - 1, var3 + 1, var4, -1)) {
                var29 = true;
            }

            if (this.world.isSolidBlock(var2 + 1, var3, var4) && RedstoneWireBlock.shouldConnectTo(this.world, var2 + 1, var3 + 1, var4, -1)) {
                var30 = true;
            }

            if (this.world.isSolidBlock(var2, var3, var4 - 1) && RedstoneWireBlock.shouldConnectTo(this.world, var2, var3 + 1, var4 - 1, -1)) {
                var31 = true;
            }

            if (this.world.isSolidBlock(var2, var3, var4 + 1) && RedstoneWireBlock.shouldConnectTo(this.world, var2, var3 + 1, var4 + 1, -1)) {
                var32 = true;
            }
        }

        float var34 = var2 + 0;
        float var35 = var2 + 1;
        float var36 = var4 + 0;
        float var37 = var4 + 1;
        byte var38 = 0;
        if ((var29 || var30) && !var31 && !var32) {
            var38 = 1;
        }

        if ((var31 || var32) && !var30 && !var29) {
            var38 = 2;
        }

        if (var38 != 0) {
            var15 = (var13 + 16) / 256.0F;
            var17 = (var13 + 16 + 15.99F) / 256.0F;
            var19 = var14 / 256.0F;
            var21 = (var14 + 15.99F) / 256.0F;
        }

        if (var38 == 0) {
            if (!var29) {
                var34 += 0.3125F;
            }

            if (!var29) {
                var15 += 0.01953125;
            }

            if (!var30) {
                var35 -= 0.3125F;
            }

            if (!var30) {
                var17 -= 0.01953125;
            }

            if (!var31) {
                var36 += 0.3125F;
            }

            if (!var31) {
                var19 += 0.01953125;
            }

            if (!var32) {
                var37 -= 0.3125F;
            }

            if (!var32) {
                var21 -= 0.01953125;
            }

            var5.vertex(var35, var3 + 0.015625, var37, var17, var21);
            var5.vertex(var35, var3 + 0.015625, var36, var17, var19);
            var5.vertex(var34, var3 + 0.015625, var36, var15, var19);
            var5.vertex(var34, var3 + 0.015625, var37, var15, var21);
            var5.color(var8, var8, var8);
            var5.vertex(var35, var3 + 0.015625, var37, var17, var21 + 0.0625);
            var5.vertex(var35, var3 + 0.015625, var36, var17, var19 + 0.0625);
            var5.vertex(var34, var3 + 0.015625, var36, var15, var19 + 0.0625);
            var5.vertex(var34, var3 + 0.015625, var37, var15, var21 + 0.0625);
        } else if (var38 == 1) {
            var5.vertex(var35, var3 + 0.015625, var37, var17, var21);
            var5.vertex(var35, var3 + 0.015625, var36, var17, var19);
            var5.vertex(var34, var3 + 0.015625, var36, var15, var19);
            var5.vertex(var34, var3 + 0.015625, var37, var15, var21);
            var5.color(var8, var8, var8);
            var5.vertex(var35, var3 + 0.015625, var37, var17, var21 + 0.0625);
            var5.vertex(var35, var3 + 0.015625, var36, var17, var19 + 0.0625);
            var5.vertex(var34, var3 + 0.015625, var36, var15, var19 + 0.0625);
            var5.vertex(var34, var3 + 0.015625, var37, var15, var21 + 0.0625);
        } else if (var38 == 2) {
            var5.vertex(var35, var3 + 0.015625, var37, var17, var21);
            var5.vertex(var35, var3 + 0.015625, var36, var15, var21);
            var5.vertex(var34, var3 + 0.015625, var36, var15, var19);
            var5.vertex(var34, var3 + 0.015625, var37, var17, var19);
            var5.color(var8, var8, var8);
            var5.vertex(var35, var3 + 0.015625, var37, var17, var21 + 0.0625);
            var5.vertex(var35, var3 + 0.015625, var36, var15, var21 + 0.0625);
            var5.vertex(var34, var3 + 0.015625, var36, var15, var19 + 0.0625);
            var5.vertex(var34, var3 + 0.015625, var37, var17, var19 + 0.0625);
        }

        if (!this.world.isSolidBlock(var2, var3 + 1, var4)) {
            var15 = (var13 + 16) / 256.0F;
            var17 = (var13 + 16 + 15.99F) / 256.0F;
            var19 = var14 / 256.0F;
            var21 = (var14 + 15.99F) / 256.0F;
            if (this.world.isSolidBlock(var2 - 1, var3, var4) && this.world.getBlock(var2 - 1, var3 + 1, var4) == Block.REDSTONE_WIRE.id) {
                var5.color(var8 * var10, var8 * var11, var8 * var12);
                var5.vertex(var2 + 0.015625, var3 + 1 + 0.021875F, var4 + 1, var17, var19);
                var5.vertex(var2 + 0.015625, var3 + 0, var4 + 1, var15, var19);
                var5.vertex(var2 + 0.015625, var3 + 0, var4 + 0, var15, var21);
                var5.vertex(var2 + 0.015625, var3 + 1 + 0.021875F, var4 + 0, var17, var21);
                var5.color(var8, var8, var8);
                var5.vertex(var2 + 0.015625, var3 + 1 + 0.021875F, var4 + 1, var17, var19 + 0.0625);
                var5.vertex(var2 + 0.015625, var3 + 0, var4 + 1, var15, var19 + 0.0625);
                var5.vertex(var2 + 0.015625, var3 + 0, var4 + 0, var15, var21 + 0.0625);
                var5.vertex(var2 + 0.015625, var3 + 1 + 0.021875F, var4 + 0, var17, var21 + 0.0625);
            }

            if (this.world.isSolidBlock(var2 + 1, var3, var4) && this.world.getBlock(var2 + 1, var3 + 1, var4) == Block.REDSTONE_WIRE.id) {
                var5.color(var8 * var10, var8 * var11, var8 * var12);
                var5.vertex(var2 + 1 - 0.015625, var3 + 0, var4 + 1, var15, var21);
                var5.vertex(var2 + 1 - 0.015625, var3 + 1 + 0.021875F, var4 + 1, var17, var21);
                var5.vertex(var2 + 1 - 0.015625, var3 + 1 + 0.021875F, var4 + 0, var17, var19);
                var5.vertex(var2 + 1 - 0.015625, var3 + 0, var4 + 0, var15, var19);
                var5.color(var8, var8, var8);
                var5.vertex(var2 + 1 - 0.015625, var3 + 0, var4 + 1, var15, var21 + 0.0625);
                var5.vertex(var2 + 1 - 0.015625, var3 + 1 + 0.021875F, var4 + 1, var17, var21 + 0.0625);
                var5.vertex(var2 + 1 - 0.015625, var3 + 1 + 0.021875F, var4 + 0, var17, var19 + 0.0625);
                var5.vertex(var2 + 1 - 0.015625, var3 + 0, var4 + 0, var15, var19 + 0.0625);
            }

            if (this.world.isSolidBlock(var2, var3, var4 - 1) && this.world.getBlock(var2, var3 + 1, var4 - 1) == Block.REDSTONE_WIRE.id) {
                var5.color(var8 * var10, var8 * var11, var8 * var12);
                var5.vertex(var2 + 1, var3 + 0, var4 + 0.015625, var15, var21);
                var5.vertex(var2 + 1, var3 + 1 + 0.021875F, var4 + 0.015625, var17, var21);
                var5.vertex(var2 + 0, var3 + 1 + 0.021875F, var4 + 0.015625, var17, var19);
                var5.vertex(var2 + 0, var3 + 0, var4 + 0.015625, var15, var19);
                var5.color(var8, var8, var8);
                var5.vertex(var2 + 1, var3 + 0, var4 + 0.015625, var15, var21 + 0.0625);
                var5.vertex(var2 + 1, var3 + 1 + 0.021875F, var4 + 0.015625, var17, var21 + 0.0625);
                var5.vertex(var2 + 0, var3 + 1 + 0.021875F, var4 + 0.015625, var17, var19 + 0.0625);
                var5.vertex(var2 + 0, var3 + 0, var4 + 0.015625, var15, var19 + 0.0625);
            }

            if (this.world.isSolidBlock(var2, var3, var4 + 1) && this.world.getBlock(var2, var3 + 1, var4 + 1) == Block.REDSTONE_WIRE.id) {
                var5.color(var8 * var10, var8 * var11, var8 * var12);
                var5.vertex(var2 + 1, var3 + 1 + 0.021875F, var4 + 1 - 0.015625, var17, var19);
                var5.vertex(var2 + 1, var3 + 0, var4 + 1 - 0.015625, var15, var19);
                var5.vertex(var2 + 0, var3 + 0, var4 + 1 - 0.015625, var15, var21);
                var5.vertex(var2 + 0, var3 + 1 + 0.021875F, var4 + 1 - 0.015625, var17, var21);
                var5.color(var8, var8, var8);
                var5.vertex(var2 + 1, var3 + 1 + 0.021875F, var4 + 1 - 0.015625, var17, var19 + 0.0625);
                var5.vertex(var2 + 1, var3 + 0, var4 + 1 - 0.015625, var15, var19 + 0.0625);
                var5.vertex(var2 + 0, var3 + 0, var4 + 1 - 0.015625, var15, var21 + 0.0625);
                var5.vertex(var2 + 0, var3 + 1 + 0.021875F, var4 + 1 - 0.015625, var17, var21 + 0.0625);
            }
        }

        return true;
    }

    public boolean tesselateRail(AbstractRailBlock var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        int var7 = var1.getSprite(0, var6);
        if (this.forcedSprite >= 0) {
            var7 = this.forcedSprite;
        }

        if (var1.isAlwaysStraight()) {
            var6 &= 7;
        }

        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        int var8 = (var7 & 15) << 4;
        int var9 = var7 & 240;
        double var10 = var8 / 256.0F;
        double var12 = (var8 + 15.99F) / 256.0F;
        double var14 = var9 / 256.0F;
        double var16 = (var9 + 15.99F) / 256.0F;
        double var18 = 0.0625;
        double var20 = var2 + 1;
        double var22 = var2 + 1;
        double var24 = var2 + 0;
        double var26 = var2 + 0;
        double var28 = var4 + 0;
        double var30 = var4 + 1;
        double var32 = var4 + 1;
        double var34 = var4 + 0;
        double var36 = var3 + var18;
        double var38 = var3 + var18;
        double var40 = var3 + var18;
        double var42 = var3 + var18;
        if (var6 == 1 || var6 == 2 || var6 == 3 || var6 == 7) {
            var20 = var26 = var2 + 1;
            var22 = var24 = var2 + 0;
            var28 = var30 = var4 + 1;
            var32 = var34 = var4 + 0;
        } else if (var6 == 8) {
            var20 = var22 = var2 + 0;
            var24 = var26 = var2 + 1;
            var28 = var34 = var4 + 1;
            var30 = var32 = var4 + 0;
        } else if (var6 == 9) {
            var20 = var26 = var2 + 0;
            var22 = var24 = var2 + 1;
            var28 = var30 = var4 + 0;
            var32 = var34 = var4 + 1;
        }

        if (var6 == 2 || var6 == 4) {
            var36++;
            var42++;
        } else if (var6 == 3 || var6 == 5) {
            var38++;
            var40++;
        }

        var5.vertex(var20, var36, var28, var12, var14);
        var5.vertex(var22, var38, var30, var12, var16);
        var5.vertex(var24, var40, var32, var10, var16);
        var5.vertex(var26, var42, var34, var10, var14);
        var5.vertex(var26, var42, var34, var10, var14);
        var5.vertex(var24, var40, var32, var10, var16);
        var5.vertex(var22, var38, var30, var12, var16);
        var5.vertex(var20, var36, var28, var12, var14);
        return true;
    }

    public boolean tesselateLadder(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = var1.getSprite(0);
        if (this.forcedSprite >= 0) {
            var6 = this.forcedSprite;
        }

        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var7 = 1.0F;
        var5.color(var7, var7, var7);
        int var22 = (var6 & 15) << 4;
        int var8 = var6 & 240;
        double var9 = var22 / 256.0F;
        double var11 = (var22 + 15.99F) / 256.0F;
        double var13 = var8 / 256.0F;
        double var15 = (var8 + 15.99F) / 256.0F;
        int var17 = this.world.getBlockMetadata(var2, var3, var4);
        double var18 = 0.0;
        double var20 = 0.05F;
        if (var17 == 5) {
            var5.vertex(var2 + var20, var3 + 1 + var18, var4 + 1 + var18, var9, var13);
            var5.vertex(var2 + var20, var3 + 0 - var18, var4 + 1 + var18, var9, var15);
            var5.vertex(var2 + var20, var3 + 0 - var18, var4 + 0 - var18, var11, var15);
            var5.vertex(var2 + var20, var3 + 1 + var18, var4 + 0 - var18, var11, var13);
        }

        if (var17 == 4) {
            var5.vertex(var2 + 1 - var20, var3 + 0 - var18, var4 + 1 + var18, var11, var15);
            var5.vertex(var2 + 1 - var20, var3 + 1 + var18, var4 + 1 + var18, var11, var13);
            var5.vertex(var2 + 1 - var20, var3 + 1 + var18, var4 + 0 - var18, var9, var13);
            var5.vertex(var2 + 1 - var20, var3 + 0 - var18, var4 + 0 - var18, var9, var15);
        }

        if (var17 == 3) {
            var5.vertex(var2 + 1 + var18, var3 + 0 - var18, var4 + var20, var11, var15);
            var5.vertex(var2 + 1 + var18, var3 + 1 + var18, var4 + var20, var11, var13);
            var5.vertex(var2 + 0 - var18, var3 + 1 + var18, var4 + var20, var9, var13);
            var5.vertex(var2 + 0 - var18, var3 + 0 - var18, var4 + var20, var9, var15);
        }

        if (var17 == 2) {
            var5.vertex(var2 + 1 + var18, var3 + 1 + var18, var4 + 1 - var20, var9, var13);
            var5.vertex(var2 + 1 + var18, var3 + 0 - var18, var4 + 1 - var20, var9, var15);
            var5.vertex(var2 + 0 - var18, var3 + 0 - var18, var4 + 1 - var20, var11, var15);
            var5.vertex(var2 + 0 - var18, var3 + 1 + var18, var4 + 1 - var20, var11, var13);
        }

        return true;
    }

    public boolean tesselateVine(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = var1.getSprite(0);
        if (this.forcedSprite >= 0) {
            var6 = this.forcedSprite;
        }

        float var7 = 1.0F;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        int var8 = var1.getColor(this.world, var2, var3, var4);
        float var9 = (var8 >> 16 & 0xFF) / 255.0F;
        float var10 = (var8 >> 8 & 0xFF) / 255.0F;
        float var11 = (var8 & 0xFF) / 255.0F;
        var5.color(var7 * var9, var7 * var10, var7 * var11);
        var8 = (var6 & 15) << 4;
        int var22 = var6 & 240;
        double var23 = var8 / 256.0F;
        double var12 = (var8 + 15.99F) / 256.0F;
        double var14 = var22 / 256.0F;
        double var16 = (var22 + 15.99F) / 256.0F;
        double var18 = 0.05F;
        int var20 = this.world.getBlockMetadata(var2, var3, var4);
        if ((var20 & 2) != 0) {
            var5.vertex(var2 + var18, var3 + 1, var4 + 1, var23, var14);
            var5.vertex(var2 + var18, var3 + 0, var4 + 1, var23, var16);
            var5.vertex(var2 + var18, var3 + 0, var4 + 0, var12, var16);
            var5.vertex(var2 + var18, var3 + 1, var4 + 0, var12, var14);
            var5.vertex(var2 + var18, var3 + 1, var4 + 0, var12, var14);
            var5.vertex(var2 + var18, var3 + 0, var4 + 0, var12, var16);
            var5.vertex(var2 + var18, var3 + 0, var4 + 1, var23, var16);
            var5.vertex(var2 + var18, var3 + 1, var4 + 1, var23, var14);
        }

        if ((var20 & 8) != 0) {
            var5.vertex(var2 + 1 - var18, var3 + 0, var4 + 1, var12, var16);
            var5.vertex(var2 + 1 - var18, var3 + 1, var4 + 1, var12, var14);
            var5.vertex(var2 + 1 - var18, var3 + 1, var4 + 0, var23, var14);
            var5.vertex(var2 + 1 - var18, var3 + 0, var4 + 0, var23, var16);
            var5.vertex(var2 + 1 - var18, var3 + 0, var4 + 0, var23, var16);
            var5.vertex(var2 + 1 - var18, var3 + 1, var4 + 0, var23, var14);
            var5.vertex(var2 + 1 - var18, var3 + 1, var4 + 1, var12, var14);
            var5.vertex(var2 + 1 - var18, var3 + 0, var4 + 1, var12, var16);
        }

        if ((var20 & 4) != 0) {
            var5.vertex(var2 + 1, var3 + 0, var4 + var18, var12, var16);
            var5.vertex(var2 + 1, var3 + 1, var4 + var18, var12, var14);
            var5.vertex(var2 + 0, var3 + 1, var4 + var18, var23, var14);
            var5.vertex(var2 + 0, var3 + 0, var4 + var18, var23, var16);
            var5.vertex(var2 + 0, var3 + 0, var4 + var18, var23, var16);
            var5.vertex(var2 + 0, var3 + 1, var4 + var18, var23, var14);
            var5.vertex(var2 + 1, var3 + 1, var4 + var18, var12, var14);
            var5.vertex(var2 + 1, var3 + 0, var4 + var18, var12, var16);
        }

        if ((var20 & 1) != 0) {
            var5.vertex(var2 + 1, var3 + 1, var4 + 1 - var18, var23, var14);
            var5.vertex(var2 + 1, var3 + 0, var4 + 1 - var18, var23, var16);
            var5.vertex(var2 + 0, var3 + 0, var4 + 1 - var18, var12, var16);
            var5.vertex(var2 + 0, var3 + 1, var4 + 1 - var18, var12, var14);
            var5.vertex(var2 + 0, var3 + 1, var4 + 1 - var18, var12, var14);
            var5.vertex(var2 + 0, var3 + 0, var4 + 1 - var18, var12, var16);
            var5.vertex(var2 + 1, var3 + 0, var4 + 1 - var18, var23, var16);
            var5.vertex(var2 + 1, var3 + 1, var4 + 1 - var18, var23, var14);
        }

        if (this.world.isSolidBlock(var2, var3 + 1, var4)) {
            var5.vertex(var2 + 1, var3 + 1 - var18, var4 + 0, var23, var14);
            var5.vertex(var2 + 1, var3 + 1 - var18, var4 + 1, var23, var16);
            var5.vertex(var2 + 0, var3 + 1 - var18, var4 + 1, var12, var16);
            var5.vertex(var2 + 0, var3 + 1 - var18, var4 + 0, var12, var14);
        }

        return true;
    }

    public boolean tesselatePaneBlock(PaneBlock var1, int var2, int var3, int var4) {
        int var5 = this.world.getHeight();
        Tesselator var6 = Tesselator.INSTANCE;
        var6.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var7 = 1.0F;
        int var8 = var1.getColor(this.world, var2, var3, var4);
        float var9 = (var8 >> 16 & 0xFF) / 255.0F;
        float var10 = (var8 >> 8 & 0xFF) / 255.0F;
        float var11 = (var8 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var12 = (var9 * 30.0F + var10 * 59.0F + var11 * 11.0F) / 100.0F;
            float var13 = (var9 * 30.0F + var10 * 70.0F) / 100.0F;
            float var14 = (var9 * 30.0F + var11 * 70.0F) / 100.0F;
            var9 = var12;
            var10 = var13;
            var11 = var14;
        }

        var6.color(var7 * var9, var7 * var10, var7 * var11);
        int var66 = 0;
        int var68 = 0;
        if (this.forcedSprite >= 0) {
            var66 = this.forcedSprite;
            var68 = this.forcedSprite;
        } else {
            int var70 = this.world.getBlockMetadata(var2, var3, var4);
            var66 = var1.getSprite(0, var70);
            var68 = var1.getTopSprite();
        }

        int var71 = (var66 & 15) << 4;
        int var15 = var66 & 240;
        double var16 = var71 / 256.0F;
        double var18 = (var71 + 7.99F) / 256.0F;
        double var20 = (var71 + 15.99F) / 256.0F;
        double var22 = var15 / 256.0F;
        double var24 = (var15 + 15.99F) / 256.0F;
        int var26 = (var68 & 15) << 4;
        int var27 = var68 & 240;
        double var28 = (var26 + 7) / 256.0F;
        double var30 = (var26 + 8.99F) / 256.0F;
        double var32 = var27 / 256.0F;
        double var34 = (var27 + 8) / 256.0F;
        double var36 = (var27 + 15.99F) / 256.0F;
        double var38 = var2;
        double var40 = var2 + 0.5;
        double var42 = var2 + 1;
        double var44 = var4;
        double var46 = var4 + 0.5;
        double var48 = var4 + 1;
        double var50 = var2 + 0.5 - 0.0625;
        double var52 = var2 + 0.5 + 0.0625;
        double var54 = var4 + 0.5 - 0.0625;
        double var56 = var4 + 0.5 + 0.0625;
        boolean var58 = var1.shouldConnectTo(this.world.getBlock(var2, var3, var4 - 1));
        boolean var59 = var1.shouldConnectTo(this.world.getBlock(var2, var3, var4 + 1));
        boolean var60 = var1.shouldConnectTo(this.world.getBlock(var2 - 1, var3, var4));
        boolean var61 = var1.shouldConnectTo(this.world.getBlock(var2 + 1, var3, var4));
        boolean var62 = var1.shouldRenderFace(this.world, var2, var3 + 1, var4, 1);
        boolean var63 = var1.shouldRenderFace(this.world, var2, var3 - 1, var4, 0);
        if ((!var60 || !var61) && (var60 || var61 || var58 || var59)) {
            if (var60 && !var61) {
                var6.vertex(var38, var3 + 1, var46, var16, var22);
                var6.vertex(var38, var3 + 0, var46, var16, var24);
                var6.vertex(var40, var3 + 0, var46, var18, var24);
                var6.vertex(var40, var3 + 1, var46, var18, var22);
                var6.vertex(var40, var3 + 1, var46, var16, var22);
                var6.vertex(var40, var3 + 0, var46, var16, var24);
                var6.vertex(var38, var3 + 0, var46, var18, var24);
                var6.vertex(var38, var3 + 1, var46, var18, var22);
                if (!var59 && !var58) {
                    var6.vertex(var40, var3 + 1, var56, var28, var32);
                    var6.vertex(var40, var3 + 0, var56, var28, var36);
                    var6.vertex(var40, var3 + 0, var54, var30, var36);
                    var6.vertex(var40, var3 + 1, var54, var30, var32);
                    var6.vertex(var40, var3 + 1, var54, var28, var32);
                    var6.vertex(var40, var3 + 0, var54, var28, var36);
                    var6.vertex(var40, var3 + 0, var56, var30, var36);
                    var6.vertex(var40, var3 + 1, var56, var30, var32);
                }

                if (var62 || var3 < var5 - 1 && this.world.isAir(var2 - 1, var3 + 1, var4)) {
                    var6.vertex(var38, var3 + 1 + 0.01, var56, var30, var34);
                    var6.vertex(var40, var3 + 1 + 0.01, var56, var30, var36);
                    var6.vertex(var40, var3 + 1 + 0.01, var54, var28, var36);
                    var6.vertex(var38, var3 + 1 + 0.01, var54, var28, var34);
                    var6.vertex(var40, var3 + 1 + 0.01, var56, var30, var34);
                    var6.vertex(var38, var3 + 1 + 0.01, var56, var30, var36);
                    var6.vertex(var38, var3 + 1 + 0.01, var54, var28, var36);
                    var6.vertex(var40, var3 + 1 + 0.01, var54, var28, var34);
                }

                if (var63 || var3 > 1 && this.world.isAir(var2 - 1, var3 - 1, var4)) {
                    var6.vertex(var38, var3 - 0.01, var56, var30, var34);
                    var6.vertex(var40, var3 - 0.01, var56, var30, var36);
                    var6.vertex(var40, var3 - 0.01, var54, var28, var36);
                    var6.vertex(var38, var3 - 0.01, var54, var28, var34);
                    var6.vertex(var40, var3 - 0.01, var56, var30, var34);
                    var6.vertex(var38, var3 - 0.01, var56, var30, var36);
                    var6.vertex(var38, var3 - 0.01, var54, var28, var36);
                    var6.vertex(var40, var3 - 0.01, var54, var28, var34);
                }
            } else if (!var60 && var61) {
                var6.vertex(var40, var3 + 1, var46, var18, var22);
                var6.vertex(var40, var3 + 0, var46, var18, var24);
                var6.vertex(var42, var3 + 0, var46, var20, var24);
                var6.vertex(var42, var3 + 1, var46, var20, var22);
                var6.vertex(var42, var3 + 1, var46, var18, var22);
                var6.vertex(var42, var3 + 0, var46, var18, var24);
                var6.vertex(var40, var3 + 0, var46, var20, var24);
                var6.vertex(var40, var3 + 1, var46, var20, var22);
                if (!var59 && !var58) {
                    var6.vertex(var40, var3 + 1, var54, var28, var32);
                    var6.vertex(var40, var3 + 0, var54, var28, var36);
                    var6.vertex(var40, var3 + 0, var56, var30, var36);
                    var6.vertex(var40, var3 + 1, var56, var30, var32);
                    var6.vertex(var40, var3 + 1, var56, var28, var32);
                    var6.vertex(var40, var3 + 0, var56, var28, var36);
                    var6.vertex(var40, var3 + 0, var54, var30, var36);
                    var6.vertex(var40, var3 + 1, var54, var30, var32);
                }

                if (var62 || var3 < var5 - 1 && this.world.isAir(var2 + 1, var3 + 1, var4)) {
                    var6.vertex(var40, var3 + 1 + 0.01, var56, var30, var32);
                    var6.vertex(var42, var3 + 1 + 0.01, var56, var30, var34);
                    var6.vertex(var42, var3 + 1 + 0.01, var54, var28, var34);
                    var6.vertex(var40, var3 + 1 + 0.01, var54, var28, var32);
                    var6.vertex(var42, var3 + 1 + 0.01, var56, var30, var32);
                    var6.vertex(var40, var3 + 1 + 0.01, var56, var30, var34);
                    var6.vertex(var40, var3 + 1 + 0.01, var54, var28, var34);
                    var6.vertex(var42, var3 + 1 + 0.01, var54, var28, var32);
                }

                if (var63 || var3 > 1 && this.world.isAir(var2 + 1, var3 - 1, var4)) {
                    var6.vertex(var40, var3 - 0.01, var56, var30, var32);
                    var6.vertex(var42, var3 - 0.01, var56, var30, var34);
                    var6.vertex(var42, var3 - 0.01, var54, var28, var34);
                    var6.vertex(var40, var3 - 0.01, var54, var28, var32);
                    var6.vertex(var42, var3 - 0.01, var56, var30, var32);
                    var6.vertex(var40, var3 - 0.01, var56, var30, var34);
                    var6.vertex(var40, var3 - 0.01, var54, var28, var34);
                    var6.vertex(var42, var3 - 0.01, var54, var28, var32);
                }
            }
        } else {
            var6.vertex(var38, var3 + 1, var46, var16, var22);
            var6.vertex(var38, var3 + 0, var46, var16, var24);
            var6.vertex(var42, var3 + 0, var46, var20, var24);
            var6.vertex(var42, var3 + 1, var46, var20, var22);
            var6.vertex(var42, var3 + 1, var46, var16, var22);
            var6.vertex(var42, var3 + 0, var46, var16, var24);
            var6.vertex(var38, var3 + 0, var46, var20, var24);
            var6.vertex(var38, var3 + 1, var46, var20, var22);
            if (var62) {
                var6.vertex(var38, var3 + 1 + 0.01, var56, var30, var36);
                var6.vertex(var42, var3 + 1 + 0.01, var56, var30, var32);
                var6.vertex(var42, var3 + 1 + 0.01, var54, var28, var32);
                var6.vertex(var38, var3 + 1 + 0.01, var54, var28, var36);
                var6.vertex(var42, var3 + 1 + 0.01, var56, var30, var36);
                var6.vertex(var38, var3 + 1 + 0.01, var56, var30, var32);
                var6.vertex(var38, var3 + 1 + 0.01, var54, var28, var32);
                var6.vertex(var42, var3 + 1 + 0.01, var54, var28, var36);
            } else {
                if (var3 < var5 - 1 && this.world.isAir(var2 - 1, var3 + 1, var4)) {
                    var6.vertex(var38, var3 + 1 + 0.01, var56, var30, var34);
                    var6.vertex(var40, var3 + 1 + 0.01, var56, var30, var36);
                    var6.vertex(var40, var3 + 1 + 0.01, var54, var28, var36);
                    var6.vertex(var38, var3 + 1 + 0.01, var54, var28, var34);
                    var6.vertex(var40, var3 + 1 + 0.01, var56, var30, var34);
                    var6.vertex(var38, var3 + 1 + 0.01, var56, var30, var36);
                    var6.vertex(var38, var3 + 1 + 0.01, var54, var28, var36);
                    var6.vertex(var40, var3 + 1 + 0.01, var54, var28, var34);
                }

                if (var3 < var5 - 1 && this.world.isAir(var2 + 1, var3 + 1, var4)) {
                    var6.vertex(var40, var3 + 1 + 0.01, var56, var30, var32);
                    var6.vertex(var42, var3 + 1 + 0.01, var56, var30, var34);
                    var6.vertex(var42, var3 + 1 + 0.01, var54, var28, var34);
                    var6.vertex(var40, var3 + 1 + 0.01, var54, var28, var32);
                    var6.vertex(var42, var3 + 1 + 0.01, var56, var30, var32);
                    var6.vertex(var40, var3 + 1 + 0.01, var56, var30, var34);
                    var6.vertex(var40, var3 + 1 + 0.01, var54, var28, var34);
                    var6.vertex(var42, var3 + 1 + 0.01, var54, var28, var32);
                }
            }

            if (var63) {
                var6.vertex(var38, var3 - 0.01, var56, var30, var36);
                var6.vertex(var42, var3 - 0.01, var56, var30, var32);
                var6.vertex(var42, var3 - 0.01, var54, var28, var32);
                var6.vertex(var38, var3 - 0.01, var54, var28, var36);
                var6.vertex(var42, var3 - 0.01, var56, var30, var36);
                var6.vertex(var38, var3 - 0.01, var56, var30, var32);
                var6.vertex(var38, var3 - 0.01, var54, var28, var32);
                var6.vertex(var42, var3 - 0.01, var54, var28, var36);
            } else {
                if (var3 > 1 && this.world.isAir(var2 - 1, var3 - 1, var4)) {
                    var6.vertex(var38, var3 - 0.01, var56, var30, var34);
                    var6.vertex(var40, var3 - 0.01, var56, var30, var36);
                    var6.vertex(var40, var3 - 0.01, var54, var28, var36);
                    var6.vertex(var38, var3 - 0.01, var54, var28, var34);
                    var6.vertex(var40, var3 - 0.01, var56, var30, var34);
                    var6.vertex(var38, var3 - 0.01, var56, var30, var36);
                    var6.vertex(var38, var3 - 0.01, var54, var28, var36);
                    var6.vertex(var40, var3 - 0.01, var54, var28, var34);
                }

                if (var3 > 1 && this.world.isAir(var2 + 1, var3 - 1, var4)) {
                    var6.vertex(var40, var3 - 0.01, var56, var30, var32);
                    var6.vertex(var42, var3 - 0.01, var56, var30, var34);
                    var6.vertex(var42, var3 - 0.01, var54, var28, var34);
                    var6.vertex(var40, var3 - 0.01, var54, var28, var32);
                    var6.vertex(var42, var3 - 0.01, var56, var30, var32);
                    var6.vertex(var40, var3 - 0.01, var56, var30, var34);
                    var6.vertex(var40, var3 - 0.01, var54, var28, var34);
                    var6.vertex(var42, var3 - 0.01, var54, var28, var32);
                }
            }
        }

        if ((!var58 || !var59) && (var60 || var61 || var58 || var59)) {
            if (var58 && !var59) {
                var6.vertex(var40, var3 + 1, var44, var16, var22);
                var6.vertex(var40, var3 + 0, var44, var16, var24);
                var6.vertex(var40, var3 + 0, var46, var18, var24);
                var6.vertex(var40, var3 + 1, var46, var18, var22);
                var6.vertex(var40, var3 + 1, var46, var16, var22);
                var6.vertex(var40, var3 + 0, var46, var16, var24);
                var6.vertex(var40, var3 + 0, var44, var18, var24);
                var6.vertex(var40, var3 + 1, var44, var18, var22);
                if (!var61 && !var60) {
                    var6.vertex(var50, var3 + 1, var46, var28, var32);
                    var6.vertex(var50, var3 + 0, var46, var28, var36);
                    var6.vertex(var52, var3 + 0, var46, var30, var36);
                    var6.vertex(var52, var3 + 1, var46, var30, var32);
                    var6.vertex(var52, var3 + 1, var46, var28, var32);
                    var6.vertex(var52, var3 + 0, var46, var28, var36);
                    var6.vertex(var50, var3 + 0, var46, var30, var36);
                    var6.vertex(var50, var3 + 1, var46, var30, var32);
                }

                if (var62 || var3 < var5 - 1 && this.world.isAir(var2, var3 + 1, var4 - 1)) {
                    var6.vertex(var50, var3 + 1, var44, var30, var32);
                    var6.vertex(var50, var3 + 1, var46, var30, var34);
                    var6.vertex(var52, var3 + 1, var46, var28, var34);
                    var6.vertex(var52, var3 + 1, var44, var28, var32);
                    var6.vertex(var50, var3 + 1, var46, var30, var32);
                    var6.vertex(var50, var3 + 1, var44, var30, var34);
                    var6.vertex(var52, var3 + 1, var44, var28, var34);
                    var6.vertex(var52, var3 + 1, var46, var28, var32);
                }

                if (var63 || var3 > 1 && this.world.isAir(var2, var3 - 1, var4 - 1)) {
                    var6.vertex(var50, var3, var44, var30, var32);
                    var6.vertex(var50, var3, var46, var30, var34);
                    var6.vertex(var52, var3, var46, var28, var34);
                    var6.vertex(var52, var3, var44, var28, var32);
                    var6.vertex(var50, var3, var46, var30, var32);
                    var6.vertex(var50, var3, var44, var30, var34);
                    var6.vertex(var52, var3, var44, var28, var34);
                    var6.vertex(var52, var3, var46, var28, var32);
                }
            } else if (!var58 && var59) {
                var6.vertex(var40, var3 + 1, var46, var18, var22);
                var6.vertex(var40, var3 + 0, var46, var18, var24);
                var6.vertex(var40, var3 + 0, var48, var20, var24);
                var6.vertex(var40, var3 + 1, var48, var20, var22);
                var6.vertex(var40, var3 + 1, var48, var18, var22);
                var6.vertex(var40, var3 + 0, var48, var18, var24);
                var6.vertex(var40, var3 + 0, var46, var20, var24);
                var6.vertex(var40, var3 + 1, var46, var20, var22);
                if (!var61 && !var60) {
                    var6.vertex(var52, var3 + 1, var46, var28, var32);
                    var6.vertex(var52, var3 + 0, var46, var28, var36);
                    var6.vertex(var50, var3 + 0, var46, var30, var36);
                    var6.vertex(var50, var3 + 1, var46, var30, var32);
                    var6.vertex(var50, var3 + 1, var46, var28, var32);
                    var6.vertex(var50, var3 + 0, var46, var28, var36);
                    var6.vertex(var52, var3 + 0, var46, var30, var36);
                    var6.vertex(var52, var3 + 1, var46, var30, var32);
                }

                if (var62 || var3 < var5 - 1 && this.world.isAir(var2, var3 + 1, var4 + 1)) {
                    var6.vertex(var50, var3 + 1, var46, var28, var34);
                    var6.vertex(var50, var3 + 1, var48, var28, var36);
                    var6.vertex(var52, var3 + 1, var48, var30, var36);
                    var6.vertex(var52, var3 + 1, var46, var30, var34);
                    var6.vertex(var50, var3 + 1, var48, var28, var34);
                    var6.vertex(var50, var3 + 1, var46, var28, var36);
                    var6.vertex(var52, var3 + 1, var46, var30, var36);
                    var6.vertex(var52, var3 + 1, var48, var30, var34);
                }

                if (var63 || var3 > 1 && this.world.isAir(var2, var3 - 1, var4 + 1)) {
                    var6.vertex(var50, var3, var46, var28, var34);
                    var6.vertex(var50, var3, var48, var28, var36);
                    var6.vertex(var52, var3, var48, var30, var36);
                    var6.vertex(var52, var3, var46, var30, var34);
                    var6.vertex(var50, var3, var48, var28, var34);
                    var6.vertex(var50, var3, var46, var28, var36);
                    var6.vertex(var52, var3, var46, var30, var36);
                    var6.vertex(var52, var3, var48, var30, var34);
                }
            }
        } else {
            var6.vertex(var40, var3 + 1, var48, var16, var22);
            var6.vertex(var40, var3 + 0, var48, var16, var24);
            var6.vertex(var40, var3 + 0, var44, var20, var24);
            var6.vertex(var40, var3 + 1, var44, var20, var22);
            var6.vertex(var40, var3 + 1, var44, var16, var22);
            var6.vertex(var40, var3 + 0, var44, var16, var24);
            var6.vertex(var40, var3 + 0, var48, var20, var24);
            var6.vertex(var40, var3 + 1, var48, var20, var22);
            if (var62) {
                var6.vertex(var52, var3 + 1, var48, var30, var36);
                var6.vertex(var52, var3 + 1, var44, var30, var32);
                var6.vertex(var50, var3 + 1, var44, var28, var32);
                var6.vertex(var50, var3 + 1, var48, var28, var36);
                var6.vertex(var52, var3 + 1, var44, var30, var36);
                var6.vertex(var52, var3 + 1, var48, var30, var32);
                var6.vertex(var50, var3 + 1, var48, var28, var32);
                var6.vertex(var50, var3 + 1, var44, var28, var36);
            } else {
                if (var3 < var5 - 1 && this.world.isAir(var2, var3 + 1, var4 - 1)) {
                    var6.vertex(var50, var3 + 1, var44, var30, var32);
                    var6.vertex(var50, var3 + 1, var46, var30, var34);
                    var6.vertex(var52, var3 + 1, var46, var28, var34);
                    var6.vertex(var52, var3 + 1, var44, var28, var32);
                    var6.vertex(var50, var3 + 1, var46, var30, var32);
                    var6.vertex(var50, var3 + 1, var44, var30, var34);
                    var6.vertex(var52, var3 + 1, var44, var28, var34);
                    var6.vertex(var52, var3 + 1, var46, var28, var32);
                }

                if (var3 < var5 - 1 && this.world.isAir(var2, var3 + 1, var4 + 1)) {
                    var6.vertex(var50, var3 + 1, var46, var28, var34);
                    var6.vertex(var50, var3 + 1, var48, var28, var36);
                    var6.vertex(var52, var3 + 1, var48, var30, var36);
                    var6.vertex(var52, var3 + 1, var46, var30, var34);
                    var6.vertex(var50, var3 + 1, var48, var28, var34);
                    var6.vertex(var50, var3 + 1, var46, var28, var36);
                    var6.vertex(var52, var3 + 1, var46, var30, var36);
                    var6.vertex(var52, var3 + 1, var48, var30, var34);
                }
            }

            if (var63) {
                var6.vertex(var52, var3, var48, var30, var36);
                var6.vertex(var52, var3, var44, var30, var32);
                var6.vertex(var50, var3, var44, var28, var32);
                var6.vertex(var50, var3, var48, var28, var36);
                var6.vertex(var52, var3, var44, var30, var36);
                var6.vertex(var52, var3, var48, var30, var32);
                var6.vertex(var50, var3, var48, var28, var32);
                var6.vertex(var50, var3, var44, var28, var36);
            } else {
                if (var3 > 1 && this.world.isAir(var2, var3 - 1, var4 - 1)) {
                    var6.vertex(var50, var3, var44, var30, var32);
                    var6.vertex(var50, var3, var46, var30, var34);
                    var6.vertex(var52, var3, var46, var28, var34);
                    var6.vertex(var52, var3, var44, var28, var32);
                    var6.vertex(var50, var3, var46, var30, var32);
                    var6.vertex(var50, var3, var44, var30, var34);
                    var6.vertex(var52, var3, var44, var28, var34);
                    var6.vertex(var52, var3, var46, var28, var32);
                }

                if (var3 > 1 && this.world.isAir(var2, var3 - 1, var4 + 1)) {
                    var6.vertex(var50, var3, var46, var28, var34);
                    var6.vertex(var50, var3, var48, var28, var36);
                    var6.vertex(var52, var3, var48, var30, var36);
                    var6.vertex(var52, var3, var46, var30, var34);
                    var6.vertex(var50, var3, var48, var28, var34);
                    var6.vertex(var50, var3, var46, var28, var36);
                    var6.vertex(var52, var3, var46, var30, var36);
                    var6.vertex(var52, var3, var48, var30, var34);
                }
            }
        }

        return true;
    }

    public boolean tesselateCross(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var6 = 1.0F;
        int var7 = var1.getColor(this.world, var2, var3, var4);
        float var8 = (var7 >> 16 & 0xFF) / 255.0F;
        float var9 = (var7 >> 8 & 0xFF) / 255.0F;
        float var10 = (var7 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var11 = (var8 * 30.0F + var9 * 59.0F + var10 * 11.0F) / 100.0F;
            float var12 = (var8 * 30.0F + var9 * 70.0F) / 100.0F;
            float var13 = (var8 * 30.0F + var10 * 70.0F) / 100.0F;
            var8 = var11;
            var9 = var12;
            var10 = var13;
        }

        var5.color(var6 * var8, var6 * var9, var6 * var10);
        double var19 = var2;
        double var20 = var3;
        double var15 = var4;
        if (var1 == Block.TALLGRASS) {
            long var17 = var2 * 3129871 ^ var4 * 116129781L ^ var3;
            var17 = var17 * var17 * 42317861L + var17 * 11L;
            var19 += ((float)(var17 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            var20 += ((float)(var17 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            var15 += ((float)(var17 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
        }

        this.tesselateCross(var1, this.world.getBlockMetadata(var2, var3, var4), var19, var20, var15, 1.0F);
        return true;
    }

    public boolean tesselateStem(Block var1, int var2, int var3, int var4) {
        StemBlock var5 = (StemBlock)var1;
        Tesselator var6 = Tesselator.INSTANCE;
        var6.brightness(var5.getLightColor(this.world, var2, var3, var4));
        float var7 = 1.0F;
        int var8 = var5.getColor(this.world, var2, var3, var4);
        float var9 = (var8 >> 16 & 0xFF) / 255.0F;
        float var10 = (var8 >> 8 & 0xFF) / 255.0F;
        float var11 = (var8 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var12 = (var9 * 30.0F + var10 * 59.0F + var11 * 11.0F) / 100.0F;
            float var13 = (var9 * 30.0F + var10 * 70.0F) / 100.0F;
            float var14 = (var9 * 30.0F + var11 * 70.0F) / 100.0F;
            var9 = var12;
            var10 = var13;
            var11 = var14;
        }

        var6.color(var7 * var9, var7 * var10, var7 * var11);
        var5.updateShape(this.world, var2, var3, var4);
        int var15 = var5.getConnectDirection(this.world, var2, var3, var4);
        if (var15 < 0) {
            this.tesselateStem(var5, this.world.getBlockMetadata(var2, var3, var4), this.maxY, var2, var3 - 0.0625F, var4);
        } else {
            this.tesselateStem(var5, this.world.getBlockMetadata(var2, var3, var4), 0.5, var2, var3 - 0.0625F, var4);
            this.tesselateConnectedStem(var5, this.world.getBlockMetadata(var2, var3, var4), var15, this.maxY, var2, var3 - 0.0625F, var4);
        }

        return true;
    }

    public boolean tesselatePlant(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        this.tesselatePlant(var1, this.world.getBlockMetadata(var2, var3, var4), var2, var3 - 0.0625F, var4);
        return true;
    }

    public void tesselateTorch(Block var1, double var2, double var4, double var6, double var8, double var10) {
        Tesselator var12 = Tesselator.INSTANCE;
        int var13 = var1.getSprite(0);
        if (this.forcedSprite >= 0) {
            var13 = this.forcedSprite;
        }

        int var14 = (var13 & 15) << 4;
        int var15 = var13 & 240;
        float var16 = var14 / 256.0F;
        float var17 = (var14 + 15.99F) / 256.0F;
        float var18 = var15 / 256.0F;
        float var19 = (var15 + 15.99F) / 256.0F;
        double var20 = var16 + 0.02734375;
        double var22 = var18 + 0.0234375;
        double var24 = var16 + 0.03515625;
        double var26 = var18 + 0.03125;
        double var28 = var16 + 0.02734375;
        double var30 = var18 + 0.05078125;
        double var32 = var16 + 0.03515625;
        double var34 = var18 + 0.05859375;
        var2 += 0.5;
        var6 += 0.5;
        double var36 = var2 - 0.5;
        double var38 = var2 + 0.5;
        double var40 = var6 - 0.5;
        double var42 = var6 + 0.5;
        double var44 = 0.0625;
        double var46 = 0.625;
        var12.vertex(var2 + var8 * (1.0 - var46) - var44, var4 + var46, var6 + var10 * (1.0 - var46) - var44, var20, var22);
        var12.vertex(var2 + var8 * (1.0 - var46) - var44, var4 + var46, var6 + var10 * (1.0 - var46) + var44, var20, var26);
        var12.vertex(var2 + var8 * (1.0 - var46) + var44, var4 + var46, var6 + var10 * (1.0 - var46) + var44, var24, var26);
        var12.vertex(var2 + var8 * (1.0 - var46) + var44, var4 + var46, var6 + var10 * (1.0 - var46) - var44, var24, var22);
        var12.vertex(var2 + var44 + var8, var4, var6 - var44 + var10, var32, var30);
        var12.vertex(var2 + var44 + var8, var4, var6 + var44 + var10, var32, var34);
        var12.vertex(var2 - var44 + var8, var4, var6 + var44 + var10, var28, var34);
        var12.vertex(var2 - var44 + var8, var4, var6 - var44 + var10, var28, var30);
        var12.vertex(var2 - var44, var4 + 1.0, var40, var16, var18);
        var12.vertex(var2 - var44 + var8, var4 + 0.0, var40 + var10, var16, var19);
        var12.vertex(var2 - var44 + var8, var4 + 0.0, var42 + var10, var17, var19);
        var12.vertex(var2 - var44, var4 + 1.0, var42, var17, var18);
        var12.vertex(var2 + var44, var4 + 1.0, var42, var16, var18);
        var12.vertex(var2 + var8 + var44, var4 + 0.0, var42 + var10, var16, var19);
        var12.vertex(var2 + var8 + var44, var4 + 0.0, var40 + var10, var17, var19);
        var12.vertex(var2 + var44, var4 + 1.0, var40, var17, var18);
        var12.vertex(var36, var4 + 1.0, var6 + var44, var16, var18);
        var12.vertex(var36 + var8, var4 + 0.0, var6 + var44 + var10, var16, var19);
        var12.vertex(var38 + var8, var4 + 0.0, var6 + var44 + var10, var17, var19);
        var12.vertex(var38, var4 + 1.0, var6 + var44, var17, var18);
        var12.vertex(var38, var4 + 1.0, var6 - var44, var16, var18);
        var12.vertex(var38 + var8, var4 + 0.0, var6 - var44 + var10, var16, var19);
        var12.vertex(var36 + var8, var4 + 0.0, var6 - var44 + var10, var17, var19);
        var12.vertex(var36, var4 + 1.0, var6 - var44, var17, var18);
    }

    public void tesselateCross(Block var1, int var2, double var3, double var5, double var7, float var9) {
        Tesselator var10 = Tesselator.INSTANCE;
        int var11 = var1.getSprite(0, var2);
        if (this.forcedSprite >= 0) {
            var11 = this.forcedSprite;
        }

        int var12 = (var11 & 15) << 4;
        int var13 = var11 & 240;
        double var14 = var12 / 256.0F;
        double var16 = (var12 + 15.99F) / 256.0F;
        double var18 = var13 / 256.0F;
        double var20 = (var13 + 15.99F) / 256.0F;
        double var22 = 0.45 * var9;
        double var24 = var3 + 0.5 - var22;
        double var26 = var3 + 0.5 + var22;
        double var28 = var7 + 0.5 - var22;
        double var30 = var7 + 0.5 + var22;
        var10.vertex(var24, var5 + var9, var28, var14, var18);
        var10.vertex(var24, var5 + 0.0, var28, var14, var20);
        var10.vertex(var26, var5 + 0.0, var30, var16, var20);
        var10.vertex(var26, var5 + var9, var30, var16, var18);
        var10.vertex(var26, var5 + var9, var30, var14, var18);
        var10.vertex(var26, var5 + 0.0, var30, var14, var20);
        var10.vertex(var24, var5 + 0.0, var28, var16, var20);
        var10.vertex(var24, var5 + var9, var28, var16, var18);
        var10.vertex(var24, var5 + var9, var30, var14, var18);
        var10.vertex(var24, var5 + 0.0, var30, var14, var20);
        var10.vertex(var26, var5 + 0.0, var28, var16, var20);
        var10.vertex(var26, var5 + var9, var28, var16, var18);
        var10.vertex(var26, var5 + var9, var28, var14, var18);
        var10.vertex(var26, var5 + 0.0, var28, var14, var20);
        var10.vertex(var24, var5 + 0.0, var30, var16, var20);
        var10.vertex(var24, var5 + var9, var30, var16, var18);
    }

    public void tesselateStem(Block var1, int var2, double var3, double var5, double var7, double var9) {
        Tesselator var11 = Tesselator.INSTANCE;
        int var12 = var1.getSprite(0, var2);
        if (this.forcedSprite >= 0) {
            var12 = this.forcedSprite;
        }

        int var13 = (var12 & 15) << 4;
        int var14 = var12 & 240;
        double var15 = var13 / 256.0F;
        double var17 = (var13 + 15.99F) / 256.0F;
        double var19 = var14 / 256.0F;
        double var21 = (var14 + 15.99F * var3) / 256.0;
        double var23 = var5 + 0.5 - 0.45F;
        double var25 = var5 + 0.5 + 0.45F;
        double var27 = var9 + 0.5 - 0.45F;
        double var29 = var9 + 0.5 + 0.45F;
        var11.vertex(var23, var7 + var3, var27, var15, var19);
        var11.vertex(var23, var7 + 0.0, var27, var15, var21);
        var11.vertex(var25, var7 + 0.0, var29, var17, var21);
        var11.vertex(var25, var7 + var3, var29, var17, var19);
        var11.vertex(var25, var7 + var3, var29, var15, var19);
        var11.vertex(var25, var7 + 0.0, var29, var15, var21);
        var11.vertex(var23, var7 + 0.0, var27, var17, var21);
        var11.vertex(var23, var7 + var3, var27, var17, var19);
        var11.vertex(var23, var7 + var3, var29, var15, var19);
        var11.vertex(var23, var7 + 0.0, var29, var15, var21);
        var11.vertex(var25, var7 + 0.0, var27, var17, var21);
        var11.vertex(var25, var7 + var3, var27, var17, var19);
        var11.vertex(var25, var7 + var3, var27, var15, var19);
        var11.vertex(var25, var7 + 0.0, var27, var15, var21);
        var11.vertex(var23, var7 + 0.0, var29, var17, var21);
        var11.vertex(var23, var7 + var3, var29, var17, var19);
    }

    public boolean tesselateLilyPad(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = var1.sprite;
        if (this.forcedSprite >= 0) {
            var6 = this.forcedSprite;
        }

        int var7 = (var6 & 15) << 4;
        int var8 = var6 & 240;
        float var9 = 0.015625F;
        double var10 = var7 / 256.0F;
        double var12 = (var7 + 15.99F) / 256.0F;
        double var14 = var8 / 256.0F;
        double var16 = (var8 + 15.99F) / 256.0F;
        long var18 = var2 * 3129871 ^ var4 * 116129781L ^ var3;
        var18 = var18 * var18 * 42317861L + var18 * 11L;
        int var20 = (int)(var18 >> 16 & 3L);
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var21 = var2 + 0.5F;
        float var22 = var4 + 0.5F;
        float var23 = (var20 & 1) * 0.5F * (1 - var20 / 2 % 2 * 2);
        float var24 = (var20 + 1 & 1) * 0.5F * (1 - (var20 + 1) / 2 % 2 * 2);
        var5.color(var1.getColor());
        var5.vertex(var21 + var23 - var24, var3 + var9, var22 + var23 + var24, var10, var14);
        var5.vertex(var21 + var23 + var24, var3 + var9, var22 - var23 + var24, var12, var14);
        var5.vertex(var21 - var23 + var24, var3 + var9, var22 - var23 - var24, var12, var16);
        var5.vertex(var21 - var23 - var24, var3 + var9, var22 + var23 - var24, var10, var16);
        var5.color((var1.getColor() & 16711422) >> 1);
        var5.vertex(var21 - var23 - var24, var3 + var9, var22 + var23 - var24, var10, var16);
        var5.vertex(var21 - var23 + var24, var3 + var9, var22 - var23 - var24, var12, var16);
        var5.vertex(var21 + var23 + var24, var3 + var9, var22 - var23 + var24, var12, var14);
        var5.vertex(var21 + var23 - var24, var3 + var9, var22 + var23 + var24, var10, var14);
        return true;
    }

    public void tesselateConnectedStem(Block var1, int var2, int var3, double var4, double var6, double var8, double var10) {
        Tesselator var12 = Tesselator.INSTANCE;
        int var13 = var1.getSprite(0, var2) + 16;
        if (this.forcedSprite >= 0) {
            var13 = this.forcedSprite;
        }

        int var14 = (var13 & 15) << 4;
        int var15 = var13 & 240;
        double var16 = var14 / 256.0F;
        double var18 = (var14 + 15.99F) / 256.0F;
        double var20 = var15 / 256.0F;
        double var22 = (var15 + 15.99F * var4) / 256.0;
        double var24 = var6 + 0.5 - 0.5;
        double var26 = var6 + 0.5 + 0.5;
        double var28 = var10 + 0.5 - 0.5;
        double var30 = var10 + 0.5 + 0.5;
        double var32 = var6 + 0.5;
        double var34 = var10 + 0.5;
        if ((var3 + 1) / 2 % 2 == 1) {
            double var36 = var18;
            var18 = var16;
            var16 = var36;
        }

        if (var3 < 2) {
            var12.vertex(var24, var8 + var4, var34, var16, var20);
            var12.vertex(var24, var8 + 0.0, var34, var16, var22);
            var12.vertex(var26, var8 + 0.0, var34, var18, var22);
            var12.vertex(var26, var8 + var4, var34, var18, var20);
            var12.vertex(var26, var8 + var4, var34, var18, var20);
            var12.vertex(var26, var8 + 0.0, var34, var18, var22);
            var12.vertex(var24, var8 + 0.0, var34, var16, var22);
            var12.vertex(var24, var8 + var4, var34, var16, var20);
        } else {
            var12.vertex(var32, var8 + var4, var30, var16, var20);
            var12.vertex(var32, var8 + 0.0, var30, var16, var22);
            var12.vertex(var32, var8 + 0.0, var28, var18, var22);
            var12.vertex(var32, var8 + var4, var28, var18, var20);
            var12.vertex(var32, var8 + var4, var28, var18, var20);
            var12.vertex(var32, var8 + 0.0, var28, var18, var22);
            var12.vertex(var32, var8 + 0.0, var30, var16, var22);
            var12.vertex(var32, var8 + var4, var30, var16, var20);
        }
    }

    public void tesselatePlant(Block var1, int var2, double var3, double var5, double var7) {
        Tesselator var9 = Tesselator.INSTANCE;
        int var10 = var1.getSprite(0, var2);
        if (this.forcedSprite >= 0) {
            var10 = this.forcedSprite;
        }

        int var11 = (var10 & 15) << 4;
        int var12 = var10 & 240;
        double var13 = var11 / 256.0F;
        double var15 = (var11 + 15.99F) / 256.0F;
        double var17 = var12 / 256.0F;
        double var19 = (var12 + 15.99F) / 256.0F;
        double var21 = var3 + 0.5 - 0.25;
        double var23 = var3 + 0.5 + 0.25;
        double var25 = var7 + 0.5 - 0.5;
        double var27 = var7 + 0.5 + 0.5;
        var9.vertex(var21, var5 + 1.0, var25, var13, var17);
        var9.vertex(var21, var5 + 0.0, var25, var13, var19);
        var9.vertex(var21, var5 + 0.0, var27, var15, var19);
        var9.vertex(var21, var5 + 1.0, var27, var15, var17);
        var9.vertex(var21, var5 + 1.0, var27, var13, var17);
        var9.vertex(var21, var5 + 0.0, var27, var13, var19);
        var9.vertex(var21, var5 + 0.0, var25, var15, var19);
        var9.vertex(var21, var5 + 1.0, var25, var15, var17);
        var9.vertex(var23, var5 + 1.0, var27, var13, var17);
        var9.vertex(var23, var5 + 0.0, var27, var13, var19);
        var9.vertex(var23, var5 + 0.0, var25, var15, var19);
        var9.vertex(var23, var5 + 1.0, var25, var15, var17);
        var9.vertex(var23, var5 + 1.0, var25, var13, var17);
        var9.vertex(var23, var5 + 0.0, var25, var13, var19);
        var9.vertex(var23, var5 + 0.0, var27, var15, var19);
        var9.vertex(var23, var5 + 1.0, var27, var15, var17);
        var21 = var3 + 0.5 - 0.5;
        var23 = var3 + 0.5 + 0.5;
        var25 = var7 + 0.5 - 0.25;
        var27 = var7 + 0.5 + 0.25;
        var9.vertex(var21, var5 + 1.0, var25, var13, var17);
        var9.vertex(var21, var5 + 0.0, var25, var13, var19);
        var9.vertex(var23, var5 + 0.0, var25, var15, var19);
        var9.vertex(var23, var5 + 1.0, var25, var15, var17);
        var9.vertex(var23, var5 + 1.0, var25, var13, var17);
        var9.vertex(var23, var5 + 0.0, var25, var13, var19);
        var9.vertex(var21, var5 + 0.0, var25, var15, var19);
        var9.vertex(var21, var5 + 1.0, var25, var15, var17);
        var9.vertex(var23, var5 + 1.0, var27, var13, var17);
        var9.vertex(var23, var5 + 0.0, var27, var13, var19);
        var9.vertex(var21, var5 + 0.0, var27, var15, var19);
        var9.vertex(var21, var5 + 1.0, var27, var15, var17);
        var9.vertex(var21, var5 + 1.0, var27, var13, var17);
        var9.vertex(var21, var5 + 0.0, var27, var13, var19);
        var9.vertex(var23, var5 + 0.0, var27, var15, var19);
        var9.vertex(var23, var5 + 1.0, var27, var15, var17);
    }

    public boolean tesselateLiquid(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = var1.getColor(this.world, var2, var3, var4);
        float var7 = (var6 >> 16 & 0xFF) / 255.0F;
        float var8 = (var6 >> 8 & 0xFF) / 255.0F;
        float var9 = (var6 & 0xFF) / 255.0F;
        boolean var10 = var1.shouldRenderFace(this.world, var2, var3 + 1, var4, 1);
        boolean var11 = var1.shouldRenderFace(this.world, var2, var3 - 1, var4, 0);
        boolean[] var12 = new boolean[]{
            var1.shouldRenderFace(this.world, var2, var3, var4 - 1, 2),
            var1.shouldRenderFace(this.world, var2, var3, var4 + 1, 3),
            var1.shouldRenderFace(this.world, var2 - 1, var3, var4, 4),
            var1.shouldRenderFace(this.world, var2 + 1, var3, var4, 5)
        };
        if (!var10 && !var11 && !var12[0] && !var12[1] && !var12[2] && !var12[3]) {
            return false;
        }

        boolean var13 = false;
        float var14 = 0.5F;
        float var15 = 1.0F;
        float var16 = 0.8F;
        float var17 = 0.6F;
        double var18 = 0.0;
        double var20 = 1.0;
        Material var22 = var1.material;
        int var23 = this.world.getBlockMetadata(var2, var3, var4);
        double var24 = this.getLiquidHeight(var2, var3, var4, var22);
        double var26 = this.getLiquidHeight(var2, var3, var4 + 1, var22);
        double var28 = this.getLiquidHeight(var2 + 1, var3, var4 + 1, var22);
        double var30 = this.getLiquidHeight(var2 + 1, var3, var4, var22);
        double var32 = 0.001F;
        if (this.renderFaceAlways || var10) {
            var13 = true;
            int var34 = var1.getSprite(1, var23);
            float var35 = (float)LiquidBlock.getFlowAngle(this.world, var2, var3, var4, var22);
            if (var35 > -999.0F) {
                var34 = var1.getSprite(2, var23);
            }

            var24 -= var32;
            var26 -= var32;
            var28 -= var32;
            var30 -= var32;
            int var36 = (var34 & 15) << 4;
            int var37 = var34 & 240;
            double var38 = (var36 + 8.0) / 256.0;
            double var40 = (var37 + 8.0) / 256.0;
            if (var35 < -999.0F) {
                var35 = 0.0F;
            } else {
                var38 = (var36 + 16) / 256.0F;
                var40 = (var37 + 16) / 256.0F;
            }

            double var42 = MathHelper.sin(var35) * 8.0F / 256.0;
            double var44 = MathHelper.cos(var35) * 8.0F / 256.0;
            var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
            float var46 = 1.0F;
            var5.color(var15 * var46 * var7, var15 * var46 * var8, var15 * var46 * var9);
            var5.vertex(var2 + 0, var3 + var24, var4 + 0, var38 - var44 - var42, var40 - var44 + var42);
            var5.vertex(var2 + 0, var3 + var26, var4 + 1, var38 - var44 + var42, var40 + var44 + var42);
            var5.vertex(var2 + 1, var3 + var28, var4 + 1, var38 + var44 + var42, var40 + var44 - var42);
            var5.vertex(var2 + 1, var3 + var30, var4 + 0, var38 + var44 - var42, var40 - var44 - var42);
        }

        if (this.renderFaceAlways || var11) {
            var5.brightness(var1.getLightColor(this.world, var2, var3 - 1, var4));
            float var64 = 1.0F;
            var5.color(var14 * var64, var14 * var64, var14 * var64);
            this.tesselateBottomFace(var1, var2, var3 + var32, var4, var1.getSprite(0));
            var13 = true;
        }

        for (int var65 = 0; var65 < 4; var65++) {
            int var66 = var2;
            int var67 = var3;
            int var68 = var4;
            if (var65 == 0) {
                var68--;
            }

            if (var65 == 1) {
                var68++;
            }

            if (var65 == 2) {
                var66--;
            }

            if (var65 == 3) {
                var66++;
            }

            int var69 = var1.getSprite(var65 + 2, var23);
            int var39 = (var69 & 15) << 4;
            int var70 = var69 & 240;
            if (this.renderFaceAlways || var12[var65]) {
                double var41;
                double var43;
                double var45;
                double var47;
                double var49;
                double var51;
                if (var65 == 0) {
                    var41 = var24;
                    var43 = var30;
                    var45 = var2;
                    var49 = var2 + 1;
                    var47 = var4 + var32;
                    var51 = var4 + var32;
                } else if (var65 == 1) {
                    var41 = var28;
                    var43 = var26;
                    var45 = var2 + 1;
                    var49 = var2;
                    var47 = var4 + 1 - var32;
                    var51 = var4 + 1 - var32;
                } else if (var65 == 2) {
                    var41 = var26;
                    var43 = var24;
                    var45 = var2 + var32;
                    var49 = var2 + var32;
                    var47 = var4 + 1;
                    var51 = var4;
                } else {
                    var41 = var30;
                    var43 = var28;
                    var45 = var2 + 1 - var32;
                    var49 = var2 + 1 - var32;
                    var47 = var4;
                    var51 = var4 + 1;
                }

                var13 = true;
                double var53 = (var39 + 0) / 256.0F;
                double var55 = (var39 + 16 - 0.01) / 256.0;
                double var57 = (var70 + (1.0 - var41) * 16.0) / 256.0;
                double var59 = (var70 + (1.0 - var43) * 16.0) / 256.0;
                double var61 = (var70 + 16 - 0.01) / 256.0;
                var5.brightness(var1.getLightColor(this.world, var66, var67, var68));
                float var63 = 1.0F;
                if (var65 < 2) {
                    var63 *= var16;
                } else {
                    var63 *= var17;
                }

                var5.color(var15 * var63 * var7, var15 * var63 * var8, var15 * var63 * var9);
                var5.vertex(var45, var3 + var41, var47, var53, var57);
                var5.vertex(var49, var3 + var43, var51, var55, var59);
                var5.vertex(var49, var3 + 0, var51, var55, var61);
                var5.vertex(var45, var3 + 0, var47, var53, var61);
            }
        }

        this.minY = var18;
        this.maxY = var20;
        return var13;
    }

    private float getLiquidHeight(int var1, int var2, int var3, Material var4) {
        int var5 = 0;
        float var6 = 0.0F;

        for (int var7 = 0; var7 < 4; var7++) {
            int var8 = var1 - (var7 & 1);
            int var9 = var2;
            int var10 = var3 - (var7 >> 1 & 1);
            if (this.world.getMaterial(var8, var9 + 1, var10) == var4) {
                return 1.0F;
            }

            Material var11 = this.world.getMaterial(var8, var9, var10);
            if (var11 == var4) {
                int var12 = this.world.getBlockMetadata(var8, var9, var10);
                if (var12 >= 8 || var12 == 0) {
                    var6 += LiquidBlock.getHeightLoss(var12) * 10.0F;
                    var5 += 10;
                }

                var6 += LiquidBlock.getHeightLoss(var12);
                var5++;
            } else if (!var11.isSolid()) {
                var6++;
                var5++;
            }
        }

        return 1.0F - var6 / var5;
    }

    public void tesselateFallingBlock(Block var1, World var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.5F;
        float var8 = 1.0F;
        float var9 = 0.8F;
        float var10 = 0.6F;
        Tesselator var11 = Tesselator.INSTANCE;
        var11.begin();
        var11.brightness(var1.getLightColor(var2, var3, var4, var5));
        float var12 = 1.0F;
        float var13 = 1.0F;
        if (var13 < var12) {
            var13 = var12;
        }

        var11.color(var7 * var13, var7 * var13, var7 * var13);
        this.tesselateBottomFace(var1, -0.5, -0.5, -0.5, var1.getSprite(0, var6));
        var13 = 1.0F;
        if (var13 < var12) {
            var13 = var12;
        }

        var11.color(var8 * var13, var8 * var13, var8 * var13);
        this.tesselateTopFace(var1, -0.5, -0.5, -0.5, var1.getSprite(1, var6));
        var13 = 1.0F;
        if (var13 < var12) {
            var13 = var12;
        }

        var11.color(var9 * var13, var9 * var13, var9 * var13);
        this.tesselateNorthFace(var1, -0.5, -0.5, -0.5, var1.getSprite(2, var6));
        var13 = 1.0F;
        if (var13 < var12) {
            var13 = var12;
        }

        var11.color(var9 * var13, var9 * var13, var9 * var13);
        this.tesselateSouthFace(var1, -0.5, -0.5, -0.5, var1.getSprite(3, var6));
        var13 = 1.0F;
        if (var13 < var12) {
            var13 = var12;
        }

        var11.color(var10 * var13, var10 * var13, var10 * var13);
        this.tesselateWestFace(var1, -0.5, -0.5, -0.5, var1.getSprite(4, var6));
        var13 = 1.0F;
        if (var13 < var12) {
            var13 = var12;
        }

        var11.color(var10 * var13, var10 * var13, var10 * var13);
        this.tesselateEastFace(var1, -0.5, -0.5, -0.5, var1.getSprite(5, var6));
        var11.end();
    }

    public boolean tesselateBlock(Block var1, int var2, int var3, int var4) {
        int var5 = var1.getColor(this.world, var2, var3, var4);
        float var6 = (var5 >> 16 & 0xFF) / 255.0F;
        float var7 = (var5 >> 8 & 0xFF) / 255.0F;
        float var8 = (var5 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var9 = (var6 * 30.0F + var7 * 59.0F + var8 * 11.0F) / 100.0F;
            float var10 = (var6 * 30.0F + var7 * 70.0F) / 100.0F;
            float var11 = (var6 * 30.0F + var8 * 70.0F) / 100.0F;
            var6 = var9;
            var7 = var10;
            var8 = var11;
        }

        return Minecraft.isAmbientOcclusionEnabled() && Block.LIGHT[var1.id] == 0
            ? this.tesselateWithMaxAmbientOcclusion(var1, var2, var3, var4, var6, var7, var8)
            : this.tesselateWithoutAmbientOcclusion(var1, var2, var3, var4, var6, var7, var8);
    }

    public boolean tesselateAxisBlock(Block var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlockMetadata(var2, var3, var4);
        int var6 = var5 & 12;
        if (var6 == 4) {
            this.northFaceRotation = 1;
            this.southFaceRotation = 1;
            this.topFaceRotation = 1;
            this.bottomFaceRotation = 1;
        } else if (var6 == 8) {
            this.westFaceRotation = 1;
            this.eastFaceRotation = 1;
        }

        boolean var7 = this.tesselateBlock(var1, var2, var3, var4);
        this.westFaceRotation = 0;
        this.northFaceRotation = 0;
        this.southFaceRotation = 0;
        this.eastFaceRotation = 0;
        this.topFaceRotation = 0;
        this.bottomFaceRotation = 0;
        return var7;
    }

    public boolean tesselateWithMaxAmbientOcclusion(Block var1, int var2, int var3, int var4, float var5, float var6, float var7) {
        this.ambientOcclusion = true;
        boolean var8 = false;
        float var9 = this.centerAmbientOcclusionLight;
        float var10 = this.centerAmbientOcclusionLight;
        float var11 = this.centerAmbientOcclusionLight;
        float var12 = this.centerAmbientOcclusionLight;
        boolean var13 = true;
        boolean var14 = true;
        boolean var15 = true;
        boolean var16 = true;
        boolean var17 = true;
        boolean var18 = true;
        this.centerAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3, var4);
        this.westFaceAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 - 1, var3, var4);
        this.bottomFaceAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 - 1, var4);
        this.northFaceAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3, var4 - 1);
        this.eastFaceAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 + 1, var3, var4);
        this.topFaceAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 + 1, var4);
        this.southFaceAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3, var4 + 1);
        int var19 = var1.getLightColor(this.world, var2, var3, var4);
        int var20 = var19;
        int var21 = var19;
        int var22 = var19;
        int var23 = var19;
        int var24 = var19;
        int var25 = var19;
        if (this.minY <= 0.0) {
            var21 = var1.getLightColor(this.world, var2, var3 - 1, var4);
        }

        if (this.maxY >= 1.0) {
            var24 = var1.getLightColor(this.world, var2, var3 + 1, var4);
        }

        if (this.minX <= 0.0) {
            var20 = var1.getLightColor(this.world, var2 - 1, var3, var4);
        }

        if (this.maxX >= 1.0) {
            var23 = var1.getLightColor(this.world, var2 + 1, var3, var4);
        }

        if (this.minZ <= 0.0) {
            var22 = var1.getLightColor(this.world, var2, var3, var4 - 1);
        }

        if (this.maxZ >= 1.0) {
            var25 = var1.getLightColor(this.world, var2, var3, var4 + 1);
        }

        Tesselator var26 = Tesselator.INSTANCE;
        var26.brightness(983055);
        this.topEastEdgeTranslucent = Block.IS_TRANSLUCENT[this.world.getBlock(var2 + 1, var3 + 1, var4)];
        this.bottomEastEdgeTranslucent = Block.IS_TRANSLUCENT[this.world.getBlock(var2 + 1, var3 - 1, var4)];
        this.southEastEdgeTranslucent = Block.IS_TRANSLUCENT[this.world.getBlock(var2 + 1, var3, var4 + 1)];
        this.northEastEdgeTranslucent = Block.IS_TRANSLUCENT[this.world.getBlock(var2 + 1, var3, var4 - 1)];
        this.topWestEdgeTranslucent = Block.IS_TRANSLUCENT[this.world.getBlock(var2 - 1, var3 + 1, var4)];
        this.bottomWestEdgeTranslucent = Block.IS_TRANSLUCENT[this.world.getBlock(var2 - 1, var3 - 1, var4)];
        this.northWestEdgeTranslucent = Block.IS_TRANSLUCENT[this.world.getBlock(var2 - 1, var3, var4 - 1)];
        this.southWestEdgeTranslucent = Block.IS_TRANSLUCENT[this.world.getBlock(var2 - 1, var3, var4 + 1)];
        this.topSouthEdgeTranslucent = Block.IS_TRANSLUCENT[this.world.getBlock(var2, var3 + 1, var4 + 1)];
        this.topNorthEdgeTranslucent = Block.IS_TRANSLUCENT[this.world.getBlock(var2, var3 + 1, var4 - 1)];
        this.bottomSouthEdgeTranslucent = Block.IS_TRANSLUCENT[this.world.getBlock(var2, var3 - 1, var4 + 1)];
        this.bottomNorthEdgeTranslucent = Block.IS_TRANSLUCENT[this.world.getBlock(var2, var3 - 1, var4 - 1)];
        if (var1.sprite == 3) {
            var18 = false;
            var17 = false;
            var16 = false;
            var15 = false;
            var13 = false;
        }

        if (this.forcedSprite >= 0) {
            var18 = false;
            var17 = false;
            var16 = false;
            var15 = false;
            var13 = false;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3 - 1, var4, 0)) {
            if (this.ambientOcclusionLevel > 0) {
                if (this.minY <= 0.0) {
                    var3--;
                }

                this.bottomWestEdgeLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4);
                this.bottomNorthEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 - 1);
                this.bottomSouthEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 + 1);
                this.bottomEastEdgeLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4);
                this.bottomWestEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 - 1, var3, var4);
                this.bottomNorthEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3, var4 - 1);
                this.bottomSouthEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3, var4 + 1);
                this.bottomEastEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 + 1, var3, var4);
                if (!this.bottomNorthEdgeTranslucent && !this.bottomWestEdgeTranslucent) {
                    this.bottomNorthWestVertexAmbientOcclusionLight = this.bottomWestEdgeAmbientOcclusionLight;
                    this.bottomNorthWestVertexLightColor = this.bottomWestEdgeLightColor;
                } else {
                    this.bottomNorthWestVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 - 1, var3, var4 - 1);
                    this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4 - 1);
                }

                if (!this.bottomSouthEdgeTranslucent && !this.bottomWestEdgeTranslucent) {
                    this.bottomSouthWestVertexAmbientOcclusionLight = this.bottomWestEdgeAmbientOcclusionLight;
                    this.bottomSouthWestVertexLightColor = this.bottomWestEdgeLightColor;
                } else {
                    this.bottomSouthWestVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 - 1, var3, var4 + 1);
                    this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4 + 1);
                }

                if (!this.bottomNorthEdgeTranslucent && !this.bottomEastEdgeTranslucent) {
                    this.bottomNorthEastVertexAmbientOcclusionLight = this.bottomEastEdgeAmbientOcclusionLight;
                    this.bottomNorthEastVertexLightColor = this.bottomEastEdgeLightColor;
                } else {
                    this.bottomNorthEastVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 + 1, var3, var4 - 1);
                    this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4 - 1);
                }

                if (!this.bottomSouthEdgeTranslucent && !this.bottomEastEdgeTranslucent) {
                    this.bottomSouthEastVertexAmbientOcclusionLight = this.bottomEastEdgeAmbientOcclusionLight;
                    this.bottomSouthEastVertexLightColor = this.bottomEastEdgeLightColor;
                } else {
                    this.bottomSouthEastVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 + 1, var3, var4 + 1);
                    this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4 + 1);
                }

                if (this.minY <= 0.0) {
                    var3++;
                }

                var9 = (
                        this.bottomSouthWestVertexAmbientOcclusionLight
                            + this.bottomWestEdgeAmbientOcclusionLight
                            + this.bottomSouthEdgeAmbientOcclusionLight
                            + this.bottomFaceAmbientOcclusionLight
                    )
                    / 4.0F;
                var12 = (
                        this.bottomSouthEdgeAmbientOcclusionLight
                            + this.bottomFaceAmbientOcclusionLight
                            + this.bottomSouthEastVertexAmbientOcclusionLight
                            + this.bottomEastEdgeAmbientOcclusionLight
                    )
                    / 4.0F;
                var11 = (
                        this.bottomFaceAmbientOcclusionLight
                            + this.bottomNorthEdgeAmbientOcclusionLight
                            + this.bottomEastEdgeAmbientOcclusionLight
                            + this.bottomNorthEastVertexAmbientOcclusionLight
                    )
                    / 4.0F;
                var10 = (
                        this.bottomWestEdgeAmbientOcclusionLight
                            + this.bottomNorthWestVertexAmbientOcclusionLight
                            + this.bottomFaceAmbientOcclusionLight
                            + this.bottomNorthEdgeAmbientOcclusionLight
                    )
                    / 4.0F;
                this.vertex1Brightness = this.interpolateLightColor(
                    this.bottomSouthWestVertexLightColor, this.bottomWestEdgeLightColor, this.bottomSouthEdgeLightColor, var21
                );
                this.vertex4Brightness = this.interpolateLightColor(
                    this.bottomSouthEdgeLightColor, this.bottomSouthEastVertexLightColor, this.bottomEastEdgeLightColor, var21
                );
                this.vertex3Brightness = this.interpolateLightColor(
                    this.bottomNorthEdgeLightColor, this.bottomEastEdgeLightColor, this.bottomNorthEastVertexLightColor, var21
                );
                this.vertex2Brightness = this.interpolateLightColor(
                    this.bottomWestEdgeLightColor, this.bottomNorthWestVertexLightColor, this.bottomNorthEdgeLightColor, var21
                );
            } else {
                var12 = this.bottomFaceAmbientOcclusionLight;
                var11 = this.bottomFaceAmbientOcclusionLight;
                var10 = this.bottomFaceAmbientOcclusionLight;
                var9 = this.bottomFaceAmbientOcclusionLight;
                this.vertex1Brightness = this.vertex2Brightness = this.vertex3Brightness = this.vertex4Brightness = this.bottomWestEdgeLightColor;
            }

            this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = (var13 ? var5 : 1.0F) * 0.5F;
            this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = (var13 ? var6 : 1.0F) * 0.5F;
            this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = (var13 ? var7 : 1.0F) * 0.5F;
            this.vertex1R *= var9;
            this.vertex1G *= var9;
            this.vertex1B *= var9;
            this.vertex2R *= var10;
            this.vertex2G *= var10;
            this.vertex2B *= var10;
            this.vertex3R *= var11;
            this.vertex3G *= var11;
            this.vertex3B *= var11;
            this.vertex4R *= var12;
            this.vertex4G *= var12;
            this.vertex4B *= var12;
            this.tesselateBottomFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 0));
            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3 + 1, var4, 1)) {
            if (this.ambientOcclusionLevel > 0) {
                if (this.maxY >= 1.0) {
                    var3++;
                }

                this.topWestEdgeLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4);
                this.topEastEdgeLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4);
                this.topNorthEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 - 1);
                this.topSouthEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 + 1);
                this.topWestEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 - 1, var3, var4);
                this.topEastEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 + 1, var3, var4);
                this.topNorthEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3, var4 - 1);
                this.topSouthEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3, var4 + 1);
                if (!this.topNorthEdgeTranslucent && !this.topWestEdgeTranslucent) {
                    this.topNorthWestVertexAmbientOcclusionLight = this.topWestEdgeAmbientOcclusionLight;
                    this.topNorthWestVertexLightColor = this.topWestEdgeLightColor;
                } else {
                    this.topNorthWestVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 - 1, var3, var4 - 1);
                    this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4 - 1);
                }

                if (!this.topNorthEdgeTranslucent && !this.topEastEdgeTranslucent) {
                    this.topNorthEastVertexAmbientOcclusionLight = this.topEastEdgeAmbientOcclusionLight;
                    this.topNorthEastVertexLightColor = this.topEastEdgeLightColor;
                } else {
                    this.topNorthEastVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 + 1, var3, var4 - 1);
                    this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4 - 1);
                }

                if (!this.topSouthEdgeTranslucent && !this.topWestEdgeTranslucent) {
                    this.topSouthWestVertexAmbientOcclusionLight = this.topWestEdgeAmbientOcclusionLight;
                    this.topSouthWestVertexLightColor = this.topWestEdgeLightColor;
                } else {
                    this.topSouthWestVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 - 1, var3, var4 + 1);
                    this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4 + 1);
                }

                if (!this.topSouthEdgeTranslucent && !this.topEastEdgeTranslucent) {
                    this.topSouthEastVertexAmbientOcclusionLight = this.topEastEdgeAmbientOcclusionLight;
                    this.topSouthEastVertexLightColor = this.topEastEdgeLightColor;
                } else {
                    this.topSouthEastVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 + 1, var3, var4 + 1);
                    this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4 + 1);
                }

                if (this.maxY >= 1.0) {
                    var3--;
                }

                var12 = (
                        this.topSouthWestVertexAmbientOcclusionLight
                            + this.topWestEdgeAmbientOcclusionLight
                            + this.topSouthEdgeAmbientOcclusionLight
                            + this.topFaceAmbientOcclusionLight
                    )
                    / 4.0F;
                var9 = (
                        this.topSouthEdgeAmbientOcclusionLight
                            + this.topFaceAmbientOcclusionLight
                            + this.topSouthEastVertexAmbientOcclusionLight
                            + this.topEastEdgeAmbientOcclusionLight
                    )
                    / 4.0F;
                var10 = (
                        this.topFaceAmbientOcclusionLight
                            + this.topNorthEdgeAmbientOcclusionLight
                            + this.topEastEdgeAmbientOcclusionLight
                            + this.topNorthEastVertexAmbientOcclusionLight
                    )
                    / 4.0F;
                var11 = (
                        this.topWestEdgeAmbientOcclusionLight
                            + this.topNorthWestVertexAmbientOcclusionLight
                            + this.topFaceAmbientOcclusionLight
                            + this.topNorthEdgeAmbientOcclusionLight
                    )
                    / 4.0F;
                this.vertex4Brightness = this.interpolateLightColor(
                    this.topSouthWestVertexLightColor, this.topWestEdgeLightColor, this.topSouthEdgeLightColor, var24
                );
                this.vertex1Brightness = this.interpolateLightColor(
                    this.topSouthEdgeLightColor, this.topSouthEastVertexLightColor, this.topEastEdgeLightColor, var24
                );
                this.vertex2Brightness = this.interpolateLightColor(
                    this.topNorthEdgeLightColor, this.topEastEdgeLightColor, this.topNorthEastVertexLightColor, var24
                );
                this.vertex3Brightness = this.interpolateLightColor(
                    this.topWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topNorthEdgeLightColor, var24
                );
            } else {
                var12 = this.topFaceAmbientOcclusionLight;
                var11 = this.topFaceAmbientOcclusionLight;
                var10 = this.topFaceAmbientOcclusionLight;
                var9 = this.topFaceAmbientOcclusionLight;
                this.vertex1Brightness = this.vertex2Brightness = this.vertex3Brightness = this.vertex4Brightness = var24;
            }

            this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var14 ? var5 : 1.0F;
            this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var14 ? var6 : 1.0F;
            this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var14 ? var7 : 1.0F;
            this.vertex1R *= var9;
            this.vertex1G *= var9;
            this.vertex1B *= var9;
            this.vertex2R *= var10;
            this.vertex2G *= var10;
            this.vertex2B *= var10;
            this.vertex3R *= var11;
            this.vertex3G *= var11;
            this.vertex3B *= var11;
            this.vertex4R *= var12;
            this.vertex4G *= var12;
            this.vertex4B *= var12;
            this.tesselateTopFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 1));
            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 - 1, 2)) {
            if (this.ambientOcclusionLevel > 0) {
                if (this.minZ <= 0.0) {
                    var4--;
                }

                this.northWestEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 - 1, var3, var4);
                this.bottomNorthEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 - 1, var4);
                this.topNorthEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 + 1, var4);
                this.northEastEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 + 1, var3, var4);
                this.northWestEdgeLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4);
                this.bottomNorthEdgeLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4);
                this.topNorthEdgeLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4);
                this.northEastEdgeLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4);
                if (!this.northWestEdgeTranslucent && !this.bottomNorthEdgeTranslucent) {
                    this.bottomNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                    this.bottomNorthWestVertexLightColor = this.northWestEdgeLightColor;
                } else {
                    this.bottomNorthWestVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 - 1, var3 - 1, var4);
                    this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3 - 1, var4);
                }

                if (!this.northWestEdgeTranslucent && !this.topNorthEdgeTranslucent) {
                    this.topNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                    this.topNorthWestVertexLightColor = this.northWestEdgeLightColor;
                } else {
                    this.topNorthWestVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 - 1, var3 + 1, var4);
                    this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3 + 1, var4);
                }

                if (!this.northEastEdgeTranslucent && !this.bottomNorthEdgeTranslucent) {
                    this.bottomNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                    this.bottomNorthEastVertexLightColor = this.northEastEdgeLightColor;
                } else {
                    this.bottomNorthEastVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 + 1, var3 - 1, var4);
                    this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3 - 1, var4);
                }

                if (!this.northEastEdgeTranslucent && !this.topNorthEdgeTranslucent) {
                    this.topNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                    this.topNorthEastVertexLightColor = this.northEastEdgeLightColor;
                } else {
                    this.topNorthEastVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 + 1, var3 + 1, var4);
                    this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3 + 1, var4);
                }

                if (this.minZ <= 0.0) {
                    var4++;
                }

                var9 = (
                        this.northWestEdgeAmbientOcclusionLight
                            + this.topNorthWestVertexAmbientOcclusionLight
                            + this.northFaceAmbientOcclusionLight
                            + this.topNorthEdgeAmbientOcclusionLight
                    )
                    / 4.0F;
                var10 = (
                        this.northFaceAmbientOcclusionLight
                            + this.topNorthEdgeAmbientOcclusionLight
                            + this.northEastEdgeAmbientOcclusionLight
                            + this.topNorthEastVertexAmbientOcclusionLight
                    )
                    / 4.0F;
                var11 = (
                        this.bottomNorthEdgeAmbientOcclusionLight
                            + this.northFaceAmbientOcclusionLight
                            + this.bottomNorthEastVertexAmbientOcclusionLight
                            + this.northEastEdgeAmbientOcclusionLight
                    )
                    / 4.0F;
                var12 = (
                        this.bottomNorthWestVertexAmbientOcclusionLight
                            + this.northWestEdgeAmbientOcclusionLight
                            + this.bottomNorthEdgeAmbientOcclusionLight
                            + this.northFaceAmbientOcclusionLight
                    )
                    / 4.0F;
                this.vertex1Brightness = this.interpolateLightColor(
                    this.northWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topNorthEdgeLightColor, var22
                );
                this.vertex2Brightness = this.interpolateLightColor(
                    this.topNorthEdgeLightColor, this.northEastEdgeLightColor, this.topNorthEastVertexLightColor, var22
                );
                this.vertex3Brightness = this.interpolateLightColor(
                    this.bottomNorthEdgeLightColor, this.bottomNorthEastVertexLightColor, this.northEastEdgeLightColor, var22
                );
                this.vertex4Brightness = this.interpolateLightColor(
                    this.bottomNorthWestVertexLightColor, this.northWestEdgeLightColor, this.bottomNorthEdgeLightColor, var22
                );
            } else {
                var12 = this.northFaceAmbientOcclusionLight;
                var11 = this.northFaceAmbientOcclusionLight;
                var10 = this.northFaceAmbientOcclusionLight;
                var9 = this.northFaceAmbientOcclusionLight;
                this.vertex1Brightness = this.vertex2Brightness = this.vertex3Brightness = this.vertex4Brightness = var22;
            }

            this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = (var15 ? var5 : 1.0F) * 0.8F;
            this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = (var15 ? var6 : 1.0F) * 0.8F;
            this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = (var15 ? var7 : 1.0F) * 0.8F;
            this.vertex1R *= var9;
            this.vertex1G *= var9;
            this.vertex1B *= var9;
            this.vertex2R *= var10;
            this.vertex2G *= var10;
            this.vertex2B *= var10;
            this.vertex3R *= var11;
            this.vertex3G *= var11;
            this.vertex3B *= var11;
            this.vertex4R *= var12;
            this.vertex4G *= var12;
            this.vertex4B *= var12;
            int var27 = var1.getSprite(this.world, var2, var3, var4, 2);
            this.tesselateNorthFace(var1, var2, var3, var4, var27);
            if (fancyGraphics && var27 == 3 && this.forcedSprite < 0) {
                this.vertex1R *= var5;
                this.vertex2R *= var5;
                this.vertex3R *= var5;
                this.vertex4R *= var5;
                this.vertex1G *= var6;
                this.vertex2G *= var6;
                this.vertex3G *= var6;
                this.vertex4G *= var6;
                this.vertex1B *= var7;
                this.vertex2B *= var7;
                this.vertex3B *= var7;
                this.vertex4B *= var7;
                this.tesselateNorthFace(var1, var2, var3, var4, 38);
            }

            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 + 1, 3)) {
            if (this.ambientOcclusionLevel > 0) {
                if (this.maxZ >= 1.0) {
                    var4++;
                }

                this.southWestEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 - 1, var3, var4);
                this.southEastEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 + 1, var3, var4);
                this.bottomSouthEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 - 1, var4);
                this.topSouthEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 + 1, var4);
                this.southWestEdgeLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4);
                this.southEastEdgeLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4);
                this.bottomSouthEdgeLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4);
                this.topSouthEdgeLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4);
                if (!this.southWestEdgeTranslucent && !this.bottomSouthEdgeTranslucent) {
                    this.bottomSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                    this.bottomSouthWestVertexLightColor = this.southWestEdgeLightColor;
                } else {
                    this.bottomSouthWestVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 - 1, var3 - 1, var4);
                    this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3 - 1, var4);
                }

                if (!this.southWestEdgeTranslucent && !this.topSouthEdgeTranslucent) {
                    this.topSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                    this.topSouthWestVertexLightColor = this.southWestEdgeLightColor;
                } else {
                    this.topSouthWestVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 - 1, var3 + 1, var4);
                    this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3 + 1, var4);
                }

                if (!this.southEastEdgeTranslucent && !this.bottomSouthEdgeTranslucent) {
                    this.bottomSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                    this.bottomSouthEastVertexLightColor = this.southEastEdgeLightColor;
                } else {
                    this.bottomSouthEastVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 + 1, var3 - 1, var4);
                    this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3 - 1, var4);
                }

                if (!this.southEastEdgeTranslucent && !this.topSouthEdgeTranslucent) {
                    this.topSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                    this.topSouthEastVertexLightColor = this.southEastEdgeLightColor;
                } else {
                    this.topSouthEastVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2 + 1, var3 + 1, var4);
                    this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3 + 1, var4);
                }

                if (this.maxZ >= 1.0) {
                    var4--;
                }

                var9 = (
                        this.southWestEdgeAmbientOcclusionLight
                            + this.topSouthWestVertexAmbientOcclusionLight
                            + this.southFaceAmbientOcclusionLight
                            + this.topSouthEdgeAmbientOcclusionLight
                    )
                    / 4.0F;
                var12 = (
                        this.southFaceAmbientOcclusionLight
                            + this.topSouthEdgeAmbientOcclusionLight
                            + this.southEastEdgeAmbientOcclusionLight
                            + this.topSouthEastVertexAmbientOcclusionLight
                    )
                    / 4.0F;
                var11 = (
                        this.bottomSouthEdgeAmbientOcclusionLight
                            + this.southFaceAmbientOcclusionLight
                            + this.bottomSouthEastVertexAmbientOcclusionLight
                            + this.southEastEdgeAmbientOcclusionLight
                    )
                    / 4.0F;
                var10 = (
                        this.bottomSouthWestVertexAmbientOcclusionLight
                            + this.southWestEdgeAmbientOcclusionLight
                            + this.bottomSouthEdgeAmbientOcclusionLight
                            + this.southFaceAmbientOcclusionLight
                    )
                    / 4.0F;
                this.vertex1Brightness = this.interpolateLightColor(
                    this.southWestEdgeLightColor, this.topSouthWestVertexLightColor, this.topSouthEdgeLightColor, var25
                );
                this.vertex4Brightness = this.interpolateLightColor(
                    this.topSouthEdgeLightColor, this.southEastEdgeLightColor, this.topSouthEastVertexLightColor, var25
                );
                this.vertex3Brightness = this.interpolateLightColor(
                    this.bottomSouthEdgeLightColor, this.bottomSouthEastVertexLightColor, this.southEastEdgeLightColor, var25
                );
                this.vertex2Brightness = this.interpolateLightColor(
                    this.bottomSouthWestVertexLightColor, this.southWestEdgeLightColor, this.bottomSouthEdgeLightColor, var25
                );
            } else {
                var12 = this.southFaceAmbientOcclusionLight;
                var11 = this.southFaceAmbientOcclusionLight;
                var10 = this.southFaceAmbientOcclusionLight;
                var9 = this.southFaceAmbientOcclusionLight;
                this.vertex1Brightness = this.vertex2Brightness = this.vertex3Brightness = this.vertex4Brightness = var25;
            }

            this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = (var16 ? var5 : 1.0F) * 0.8F;
            this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = (var16 ? var6 : 1.0F) * 0.8F;
            this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = (var16 ? var7 : 1.0F) * 0.8F;
            this.vertex1R *= var9;
            this.vertex1G *= var9;
            this.vertex1B *= var9;
            this.vertex2R *= var10;
            this.vertex2G *= var10;
            this.vertex2B *= var10;
            this.vertex3R *= var11;
            this.vertex3G *= var11;
            this.vertex3B *= var11;
            this.vertex4R *= var12;
            this.vertex4G *= var12;
            this.vertex4B *= var12;
            int var52 = var1.getSprite(this.world, var2, var3, var4, 3);
            this.tesselateSouthFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 3));
            if (fancyGraphics && var52 == 3 && this.forcedSprite < 0) {
                this.vertex1R *= var5;
                this.vertex2R *= var5;
                this.vertex3R *= var5;
                this.vertex4R *= var5;
                this.vertex1G *= var6;
                this.vertex2G *= var6;
                this.vertex3G *= var6;
                this.vertex4G *= var6;
                this.vertex1B *= var7;
                this.vertex2B *= var7;
                this.vertex3B *= var7;
                this.vertex4B *= var7;
                this.tesselateSouthFace(var1, var2, var3, var4, 38);
            }

            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 - 1, var3, var4, 4)) {
            if (this.ambientOcclusionLevel > 0) {
                if (this.minX <= 0.0) {
                    var2--;
                }

                this.bottomWestEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 - 1, var4);
                this.northWestEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3, var4 - 1);
                this.southWestEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3, var4 + 1);
                this.topWestEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 + 1, var4);
                this.bottomWestEdgeLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4);
                this.northWestEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 - 1);
                this.southWestEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 + 1);
                this.topWestEdgeLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4);
                if (!this.northWestEdgeTranslucent && !this.bottomWestEdgeTranslucent) {
                    this.bottomNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                    this.bottomNorthWestVertexLightColor = this.northWestEdgeLightColor;
                } else {
                    this.bottomNorthWestVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 - 1, var4 - 1);
                    this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4 - 1);
                }

                if (!this.southWestEdgeTranslucent && !this.bottomWestEdgeTranslucent) {
                    this.bottomSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                    this.bottomSouthWestVertexLightColor = this.southWestEdgeLightColor;
                } else {
                    this.bottomSouthWestVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 - 1, var4 + 1);
                    this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4 + 1);
                }

                if (!this.northWestEdgeTranslucent && !this.topWestEdgeTranslucent) {
                    this.topNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                    this.topNorthWestVertexLightColor = this.northWestEdgeLightColor;
                } else {
                    this.topNorthWestVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 + 1, var4 - 1);
                    this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4 - 1);
                }

                if (!this.southWestEdgeTranslucent && !this.topWestEdgeTranslucent) {
                    this.topSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                    this.topSouthWestVertexLightColor = this.southWestEdgeLightColor;
                } else {
                    this.topSouthWestVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 + 1, var4 + 1);
                    this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4 + 1);
                }

                if (this.minX <= 0.0) {
                    var2++;
                }

                var12 = (
                        this.bottomWestEdgeAmbientOcclusionLight
                            + this.bottomSouthWestVertexAmbientOcclusionLight
                            + this.westFaceAmbientOcclusionLight
                            + this.southWestEdgeAmbientOcclusionLight
                    )
                    / 4.0F;
                var9 = (
                        this.westFaceAmbientOcclusionLight
                            + this.southWestEdgeAmbientOcclusionLight
                            + this.topWestEdgeAmbientOcclusionLight
                            + this.topSouthWestVertexAmbientOcclusionLight
                    )
                    / 4.0F;
                var10 = (
                        this.northWestEdgeAmbientOcclusionLight
                            + this.westFaceAmbientOcclusionLight
                            + this.topNorthWestVertexAmbientOcclusionLight
                            + this.topWestEdgeAmbientOcclusionLight
                    )
                    / 4.0F;
                var11 = (
                        this.bottomNorthWestVertexAmbientOcclusionLight
                            + this.bottomWestEdgeAmbientOcclusionLight
                            + this.northWestEdgeAmbientOcclusionLight
                            + this.westFaceAmbientOcclusionLight
                    )
                    / 4.0F;
                this.vertex4Brightness = this.interpolateLightColor(
                    this.bottomWestEdgeLightColor, this.bottomSouthWestVertexLightColor, this.southWestEdgeLightColor, var20
                );
                this.vertex1Brightness = this.interpolateLightColor(
                    this.southWestEdgeLightColor, this.topWestEdgeLightColor, this.topSouthWestVertexLightColor, var20
                );
                this.vertex2Brightness = this.interpolateLightColor(
                    this.northWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topWestEdgeLightColor, var20
                );
                this.vertex3Brightness = this.interpolateLightColor(
                    this.bottomNorthWestVertexLightColor, this.bottomWestEdgeLightColor, this.northWestEdgeLightColor, var20
                );
            } else {
                var12 = this.westFaceAmbientOcclusionLight;
                var11 = this.westFaceAmbientOcclusionLight;
                var10 = this.westFaceAmbientOcclusionLight;
                var9 = this.westFaceAmbientOcclusionLight;
                this.vertex1Brightness = this.vertex2Brightness = this.vertex3Brightness = this.vertex4Brightness = var20;
            }

            this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = (var17 ? var5 : 1.0F) * 0.6F;
            this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = (var17 ? var6 : 1.0F) * 0.6F;
            this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = (var17 ? var7 : 1.0F) * 0.6F;
            this.vertex1R *= var9;
            this.vertex1G *= var9;
            this.vertex1B *= var9;
            this.vertex2R *= var10;
            this.vertex2G *= var10;
            this.vertex2B *= var10;
            this.vertex3R *= var11;
            this.vertex3G *= var11;
            this.vertex3B *= var11;
            this.vertex4R *= var12;
            this.vertex4G *= var12;
            this.vertex4B *= var12;
            int var53 = var1.getSprite(this.world, var2, var3, var4, 4);
            this.tesselateWestFace(var1, var2, var3, var4, var53);
            if (fancyGraphics && var53 == 3 && this.forcedSprite < 0) {
                this.vertex1R *= var5;
                this.vertex2R *= var5;
                this.vertex3R *= var5;
                this.vertex4R *= var5;
                this.vertex1G *= var6;
                this.vertex2G *= var6;
                this.vertex3G *= var6;
                this.vertex4G *= var6;
                this.vertex1B *= var7;
                this.vertex2B *= var7;
                this.vertex3B *= var7;
                this.vertex4B *= var7;
                this.tesselateWestFace(var1, var2, var3, var4, 38);
            }

            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 + 1, var3, var4, 5)) {
            if (this.ambientOcclusionLevel > 0) {
                if (this.maxX >= 1.0) {
                    var2++;
                }

                this.bottomEastEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 - 1, var4);
                this.northEastEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3, var4 - 1);
                this.southEastEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3, var4 + 1);
                this.topEastEdgeAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 + 1, var4);
                this.bottomEastEdgeLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4);
                this.northEastEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 - 1);
                this.southEastEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 + 1);
                this.topEastEdgeLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4);
                if (!this.bottomEastEdgeTranslucent && !this.northEastEdgeTranslucent) {
                    this.bottomNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                    this.bottomNorthEastVertexLightColor = this.northEastEdgeLightColor;
                } else {
                    this.bottomNorthEastVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 - 1, var4 - 1);
                    this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4 - 1);
                }

                if (!this.bottomEastEdgeTranslucent && !this.southEastEdgeTranslucent) {
                    this.bottomSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                    this.bottomSouthEastVertexLightColor = this.southEastEdgeLightColor;
                } else {
                    this.bottomSouthEastVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 - 1, var4 + 1);
                    this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4 + 1);
                }

                if (!this.topEastEdgeTranslucent && !this.northEastEdgeTranslucent) {
                    this.topNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                    this.topNorthEastVertexLightColor = this.northEastEdgeLightColor;
                } else {
                    this.topNorthEastVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 + 1, var4 - 1);
                    this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4 - 1);
                }

                if (!this.topEastEdgeTranslucent && !this.southEastEdgeTranslucent) {
                    this.topSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                    this.topSouthEastVertexLightColor = this.southEastEdgeLightColor;
                } else {
                    this.topSouthEastVertexAmbientOcclusionLight = var1.getAmbientOcclusionLight(this.world, var2, var3 + 1, var4 + 1);
                    this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4 + 1);
                }

                if (this.maxX >= 1.0) {
                    var2--;
                }

                var9 = (
                        this.bottomEastEdgeAmbientOcclusionLight
                            + this.bottomSouthEastVertexAmbientOcclusionLight
                            + this.eastFaceAmbientOcclusionLight
                            + this.southEastEdgeAmbientOcclusionLight
                    )
                    / 4.0F;
                var12 = (
                        this.eastFaceAmbientOcclusionLight
                            + this.southEastEdgeAmbientOcclusionLight
                            + this.topEastEdgeAmbientOcclusionLight
                            + this.topSouthEastVertexAmbientOcclusionLight
                    )
                    / 4.0F;
                var11 = (
                        this.northEastEdgeAmbientOcclusionLight
                            + this.eastFaceAmbientOcclusionLight
                            + this.topNorthEastVertexAmbientOcclusionLight
                            + this.topEastEdgeAmbientOcclusionLight
                    )
                    / 4.0F;
                var10 = (
                        this.bottomNorthEastVertexAmbientOcclusionLight
                            + this.bottomEastEdgeAmbientOcclusionLight
                            + this.northEastEdgeAmbientOcclusionLight
                            + this.eastFaceAmbientOcclusionLight
                    )
                    / 4.0F;
                this.vertex1Brightness = this.interpolateLightColor(
                    this.bottomEastEdgeLightColor, this.bottomSouthEastVertexLightColor, this.southEastEdgeLightColor, var23
                );
                this.vertex4Brightness = this.interpolateLightColor(
                    this.southEastEdgeLightColor, this.topEastEdgeLightColor, this.topSouthEastVertexLightColor, var23
                );
                this.vertex3Brightness = this.interpolateLightColor(
                    this.northEastEdgeLightColor, this.topNorthEastVertexLightColor, this.topEastEdgeLightColor, var23
                );
                this.vertex2Brightness = this.interpolateLightColor(
                    this.bottomNorthEastVertexLightColor, this.bottomEastEdgeLightColor, this.northEastEdgeLightColor, var23
                );
            } else {
                var12 = this.eastFaceAmbientOcclusionLight;
                var11 = this.eastFaceAmbientOcclusionLight;
                var10 = this.eastFaceAmbientOcclusionLight;
                var9 = this.eastFaceAmbientOcclusionLight;
                this.vertex1Brightness = this.vertex2Brightness = this.vertex3Brightness = this.vertex4Brightness = var23;
            }

            this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = (var18 ? var5 : 1.0F) * 0.6F;
            this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = (var18 ? var6 : 1.0F) * 0.6F;
            this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = (var18 ? var7 : 1.0F) * 0.6F;
            this.vertex1R *= var9;
            this.vertex1G *= var9;
            this.vertex1B *= var9;
            this.vertex2R *= var10;
            this.vertex2G *= var10;
            this.vertex2B *= var10;
            this.vertex3R *= var11;
            this.vertex3G *= var11;
            this.vertex3B *= var11;
            this.vertex4R *= var12;
            this.vertex4G *= var12;
            this.vertex4B *= var12;
            int var54 = var1.getSprite(this.world, var2, var3, var4, 5);
            this.tesselateEastFace(var1, var2, var3, var4, var54);
            if (fancyGraphics && var54 == 3 && this.forcedSprite < 0) {
                this.vertex1R *= var5;
                this.vertex2R *= var5;
                this.vertex3R *= var5;
                this.vertex4R *= var5;
                this.vertex1G *= var6;
                this.vertex2G *= var6;
                this.vertex3G *= var6;
                this.vertex4G *= var6;
                this.vertex1B *= var7;
                this.vertex2B *= var7;
                this.vertex3B *= var7;
                this.vertex4B *= var7;
                this.tesselateEastFace(var1, var2, var3, var4, 38);
            }

            var8 = true;
        }

        this.ambientOcclusion = false;
        return var8;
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

    public boolean tesselateWithoutAmbientOcclusion(Block var1, int var2, int var3, int var4, float var5, float var6, float var7) {
        this.ambientOcclusion = false;
        Tesselator var8 = Tesselator.INSTANCE;
        boolean var9 = false;
        float var10 = 0.5F;
        float var11 = 1.0F;
        float var12 = 0.8F;
        float var13 = 0.6F;
        float var14 = var11 * var5;
        float var15 = var11 * var6;
        float var16 = var11 * var7;
        float var17 = var10;
        float var18 = var12;
        float var19 = var13;
        float var20 = var10;
        float var21 = var12;
        float var22 = var13;
        float var23 = var10;
        float var24 = var12;
        float var25 = var13;
        if (var1 != Block.GRASS) {
            var17 *= var5;
            var18 *= var5;
            var19 *= var5;
            var20 *= var6;
            var21 *= var6;
            var22 *= var6;
            var23 *= var7;
            var24 *= var7;
            var25 *= var7;
        }

        int var26 = var1.getLightColor(this.world, var2, var3, var4);
        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3 - 1, var4, 0)) {
            var8.brightness(this.minY > 0.0 ? var26 : var1.getLightColor(this.world, var2, var3 - 1, var4));
            var8.color(var17, var20, var23);
            this.tesselateBottomFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 0));
            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3 + 1, var4, 1)) {
            var8.brightness(this.maxY < 1.0 ? var26 : var1.getLightColor(this.world, var2, var3 + 1, var4));
            var8.color(var14, var15, var16);
            this.tesselateTopFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 1));
            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 - 1, 2)) {
            var8.brightness(this.minZ > 0.0 ? var26 : var1.getLightColor(this.world, var2, var3, var4 - 1));
            var8.color(var18, var21, var24);
            int var28 = var1.getSprite(this.world, var2, var3, var4, 2);
            this.tesselateNorthFace(var1, var2, var3, var4, var28);
            if (fancyGraphics && var28 == 3 && this.forcedSprite < 0) {
                var8.color(var18 * var5, var21 * var6, var24 * var7);
                this.tesselateNorthFace(var1, var2, var3, var4, 38);
            }

            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 + 1, 3)) {
            var8.brightness(this.maxZ < 1.0 ? var26 : var1.getLightColor(this.world, var2, var3, var4 + 1));
            var8.color(var18, var21, var24);
            int var29 = var1.getSprite(this.world, var2, var3, var4, 3);
            this.tesselateSouthFace(var1, var2, var3, var4, var29);
            if (fancyGraphics && var29 == 3 && this.forcedSprite < 0) {
                var8.color(var18 * var5, var21 * var6, var24 * var7);
                this.tesselateSouthFace(var1, var2, var3, var4, 38);
            }

            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 - 1, var3, var4, 4)) {
            var8.brightness(this.minX > 0.0 ? var26 : var1.getLightColor(this.world, var2 - 1, var3, var4));
            var8.color(var19, var22, var25);
            int var30 = var1.getSprite(this.world, var2, var3, var4, 4);
            this.tesselateWestFace(var1, var2, var3, var4, var30);
            if (fancyGraphics && var30 == 3 && this.forcedSprite < 0) {
                var8.color(var19 * var5, var22 * var6, var25 * var7);
                this.tesselateWestFace(var1, var2, var3, var4, 38);
            }

            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 + 1, var3, var4, 5)) {
            var8.brightness(this.maxX < 1.0 ? var26 : var1.getLightColor(this.world, var2 + 1, var3, var4));
            var8.color(var19, var22, var25);
            int var31 = var1.getSprite(this.world, var2, var3, var4, 5);
            this.tesselateEastFace(var1, var2, var3, var4, var31);
            if (fancyGraphics && var31 == 3 && this.forcedSprite < 0) {
                var8.color(var19 * var5, var22 * var6, var25 * var7);
                this.tesselateEastFace(var1, var2, var3, var4, 38);
            }

            var9 = true;
        }

        return var9;
    }

    private boolean tesselateCocoa(CocoaBlock var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        int var7 = var1.getSprite(1);
        int var8 = HorizontalFacingBlock.getFacing(var6);
        int var9 = CocoaBlock.getNextGrowthStage(var6);
        var7 = var7 + 2 - var9;
        int var10 = 4 + var9 * 2;
        int var11 = 5 + var9 * 2;
        int var12 = (var7 & 15) << 4;
        int var13 = var7 & 240;
        double var14 = 15.0 - var10;
        double var16 = 15.0;
        double var18 = 4.0;
        double var20 = 4.0 + var11;
        double var22 = (var12 + var14) / 256.0;
        double var24 = (var12 + var16 - 0.01) / 256.0;
        double var26 = (var13 + var18) / 256.0;
        double var28 = (var13 + var20 - 0.01) / 256.0;
        double var30 = 0.0;
        double var32 = 0.0;
        switch (var8) {
            case 0:
                var30 = 8.0 - var10 / 2;
                var32 = 15.0 - var10;
                break;
            case 1:
                var30 = 1.0;
                var32 = 8.0 - var10 / 2;
                break;
            case 2:
                var30 = 8.0 - var10 / 2;
                var32 = 1.0;
                break;
            case 3:
                var30 = 15.0 - var10;
                var32 = 8.0 - var10 / 2;
        }

        double var34 = var2 + var30 / 16.0;
        double var36 = var2 + (var30 + var10) / 16.0;
        double var38 = var3 + (12.0 - var11) / 16.0;
        double var40 = var3 + 0.75;
        double var42 = var4 + var32 / 16.0;
        double var44 = var4 + (var32 + var10) / 16.0;
        var5.vertex(var34, var38, var42, var22, var28);
        var5.vertex(var34, var38, var44, var24, var28);
        var5.vertex(var34, var40, var44, var24, var26);
        var5.vertex(var34, var40, var42, var22, var26);
        var5.vertex(var36, var38, var44, var22, var28);
        var5.vertex(var36, var38, var42, var24, var28);
        var5.vertex(var36, var40, var42, var24, var26);
        var5.vertex(var36, var40, var44, var22, var26);
        var5.vertex(var36, var38, var42, var22, var28);
        var5.vertex(var34, var38, var42, var24, var28);
        var5.vertex(var34, var40, var42, var24, var26);
        var5.vertex(var36, var40, var42, var22, var26);
        var5.vertex(var34, var38, var44, var22, var28);
        var5.vertex(var36, var38, var44, var24, var28);
        var5.vertex(var36, var40, var44, var24, var26);
        var5.vertex(var34, var40, var44, var22, var26);
        int var46 = var10;
        if (var9 >= 2) {
            var46--;
        }

        var22 = (var12 + 0) / 256.0F;
        var24 = (var12 + var46 - 0.01) / 256.0;
        var26 = (var13 + 0) / 256.0F;
        var28 = (var13 + var46 - 0.01) / 256.0;
        var5.vertex(var34, var40, var44, var22, var28);
        var5.vertex(var36, var40, var44, var24, var28);
        var5.vertex(var36, var40, var42, var24, var26);
        var5.vertex(var34, var40, var42, var22, var26);
        var5.vertex(var34, var38, var42, var22, var26);
        var5.vertex(var36, var38, var42, var24, var26);
        var5.vertex(var36, var38, var44, var24, var28);
        var5.vertex(var34, var38, var44, var22, var28);
        var22 = (var12 + 12) / 256.0F;
        var24 = (var12 + 16 - 0.01) / 256.0;
        var26 = (var13 + 0) / 256.0F;
        var28 = (var13 + 4 - 0.01) / 256.0;
        var30 = 8.0;
        var32 = 0.0;
        switch (var8) {
            case 0:
                var30 = 8.0;
                var32 = 12.0;
                double var66 = var22;
                var22 = var24;
                var24 = var66;
                break;
            case 1:
                var30 = 0.0;
                var32 = 8.0;
                break;
            case 2:
                var30 = 8.0;
                var32 = 0.0;
                break;
            case 3:
                var30 = 12.0;
                var32 = 8.0;
                double var47 = var22;
                var22 = var24;
                var24 = var47;
        }

        var34 = var2 + var30 / 16.0;
        var36 = var2 + (var30 + 4.0) / 16.0;
        var38 = var3 + 0.75;
        var40 = var3 + 1.0;
        var42 = var4 + var32 / 16.0;
        var44 = var4 + (var32 + 4.0) / 16.0;
        if (var8 == 2 || var8 == 0) {
            var5.vertex(var34, var38, var42, var24, var28);
            var5.vertex(var34, var38, var44, var22, var28);
            var5.vertex(var34, var40, var44, var22, var26);
            var5.vertex(var34, var40, var42, var24, var26);
            var5.vertex(var34, var38, var44, var22, var28);
            var5.vertex(var34, var38, var42, var24, var28);
            var5.vertex(var34, var40, var42, var24, var26);
            var5.vertex(var34, var40, var44, var22, var26);
        } else if (var8 == 1 || var8 == 3) {
            var5.vertex(var36, var38, var42, var22, var28);
            var5.vertex(var34, var38, var42, var24, var28);
            var5.vertex(var34, var40, var42, var24, var26);
            var5.vertex(var36, var40, var42, var22, var26);
            var5.vertex(var34, var38, var42, var24, var28);
            var5.vertex(var36, var38, var42, var22, var28);
            var5.vertex(var36, var40, var42, var22, var26);
            var5.vertex(var34, var40, var42, var24, var26);
        }

        return true;
    }

    private boolean tesselateBeacon(BeaconBlock var1, int var2, int var3, int var4) {
        float var5 = 0.1875F;
        this.setForcedSprite(Block.OBSIDIAN.sprite);
        this.prepare(0.125, 0.00625F, 0.125, 0.875, var5, 0.875);
        this.tesselateBlock(var1, var2, var3, var4);
        this.setForcedSprite(Block.GLASS.sprite);
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.tesselateBlock(var1, var2, var3, var4);
        this.setForcedSprite(41);
        this.prepare(0.1875, var5, 0.1875, 0.8125, 0.875, 0.8125);
        this.tesselateBlock(var1, var2, var3, var4);
        this.clearForcedSprite();
        return true;
    }

    public boolean tesselateCactus(Block var1, int var2, int var3, int var4) {
        int var5 = var1.getColor(this.world, var2, var3, var4);
        float var6 = (var5 >> 16 & 0xFF) / 255.0F;
        float var7 = (var5 >> 8 & 0xFF) / 255.0F;
        float var8 = (var5 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var9 = (var6 * 30.0F + var7 * 59.0F + var8 * 11.0F) / 100.0F;
            float var10 = (var6 * 30.0F + var7 * 70.0F) / 100.0F;
            float var11 = (var6 * 30.0F + var8 * 70.0F) / 100.0F;
            var6 = var9;
            var7 = var10;
            var8 = var11;
        }

        return this.tesselateCactus(var1, var2, var3, var4, var6, var7, var8);
    }

    public boolean tesselateCactus(Block var1, int var2, int var3, int var4, float var5, float var6, float var7) {
        Tesselator var8 = Tesselator.INSTANCE;
        boolean var9 = false;
        float var10 = 0.5F;
        float var11 = 1.0F;
        float var12 = 0.8F;
        float var13 = 0.6F;
        float var14 = var10 * var5;
        float var15 = var11 * var5;
        float var16 = var12 * var5;
        float var17 = var13 * var5;
        float var18 = var10 * var6;
        float var19 = var11 * var6;
        float var20 = var12 * var6;
        float var21 = var13 * var6;
        float var22 = var10 * var7;
        float var23 = var11 * var7;
        float var24 = var12 * var7;
        float var25 = var13 * var7;
        float var26 = 0.0625F;
        int var28 = var1.getLightColor(this.world, var2, var3, var4);
        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3 - 1, var4, 0)) {
            var8.brightness(this.minY > 0.0 ? var28 : var1.getLightColor(this.world, var2, var3 - 1, var4));
            var8.color(var14, var18, var22);
            this.tesselateBottomFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 0));
            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3 + 1, var4, 1)) {
            var8.brightness(this.maxY < 1.0 ? var28 : var1.getLightColor(this.world, var2, var3 + 1, var4));
            var8.color(var15, var19, var23);
            this.tesselateTopFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 1));
            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 - 1, 2)) {
            var8.brightness(this.minZ > 0.0 ? var28 : var1.getLightColor(this.world, var2, var3, var4 - 1));
            var8.color(var16, var20, var24);
            var8.addOffset(0.0F, 0.0F, var26);
            this.tesselateNorthFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 2));
            var8.addOffset(0.0F, 0.0F, -var26);
            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 + 1, 3)) {
            var8.brightness(this.maxZ < 1.0 ? var28 : var1.getLightColor(this.world, var2, var3, var4 + 1));
            var8.color(var16, var20, var24);
            var8.addOffset(0.0F, 0.0F, -var26);
            this.tesselateSouthFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 3));
            var8.addOffset(0.0F, 0.0F, var26);
            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 - 1, var3, var4, 4)) {
            var8.brightness(this.minX > 0.0 ? var28 : var1.getLightColor(this.world, var2 - 1, var3, var4));
            var8.color(var17, var21, var25);
            var8.addOffset(var26, 0.0F, 0.0F);
            this.tesselateWestFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 4));
            var8.addOffset(-var26, 0.0F, 0.0F);
            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 + 1, var3, var4, 5)) {
            var8.brightness(this.maxX < 1.0 ? var28 : var1.getLightColor(this.world, var2 + 1, var3, var4));
            var8.color(var17, var21, var25);
            var8.addOffset(-var26, 0.0F, 0.0F);
            this.tesselateEastFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 5));
            var8.addOffset(var26, 0.0F, 0.0F);
            var9 = true;
        }

        return var9;
    }

    public boolean tesselateFence(FenceBlock var1, int var2, int var3, int var4) {
        boolean var5 = false;
        float var6 = 0.375F;
        float var7 = 0.625F;
        this.prepare(var6, 0.0, var6, var7, 1.0, var7);
        this.tesselateBlock(var1, var2, var3, var4);
        var5 = true;
        boolean var8 = false;
        boolean var9 = false;
        if (var1.shouldConnectTo(this.world, var2 - 1, var3, var4) || var1.shouldConnectTo(this.world, var2 + 1, var3, var4)) {
            var8 = true;
        }

        if (var1.shouldConnectTo(this.world, var2, var3, var4 - 1) || var1.shouldConnectTo(this.world, var2, var3, var4 + 1)) {
            var9 = true;
        }

        boolean var10 = var1.shouldConnectTo(this.world, var2 - 1, var3, var4);
        boolean var11 = var1.shouldConnectTo(this.world, var2 + 1, var3, var4);
        boolean var12 = var1.shouldConnectTo(this.world, var2, var3, var4 - 1);
        boolean var13 = var1.shouldConnectTo(this.world, var2, var3, var4 + 1);
        if (!var8 && !var9) {
            var8 = true;
        }

        var6 = 0.4375F;
        var7 = 0.5625F;
        float var14 = 0.75F;
        float var15 = 0.9375F;
        float var16 = var10 ? 0.0F : var6;
        float var17 = var11 ? 1.0F : var7;
        float var18 = var12 ? 0.0F : var6;
        float var19 = var13 ? 1.0F : var7;
        if (var8) {
            this.prepare(var16, var14, var6, var17, var15, var7);
            this.tesselateBlock(var1, var2, var3, var4);
            var5 = true;
        }

        if (var9) {
            this.prepare(var6, var14, var18, var7, var15, var19);
            this.tesselateBlock(var1, var2, var3, var4);
            var5 = true;
        }

        var14 = 0.375F;
        var15 = 0.5625F;
        if (var8) {
            this.prepare(var16, var14, var6, var17, var15, var7);
            this.tesselateBlock(var1, var2, var3, var4);
            var5 = true;
        }

        if (var9) {
            this.prepare(var6, var14, var18, var7, var15, var19);
            this.tesselateBlock(var1, var2, var3, var4);
            var5 = true;
        }

        var1.updateShape(this.world, var2, var3, var4);
        return var5;
    }

    public boolean tesselateWall(WallBlock var1, int var2, int var3, int var4) {
        boolean var5 = var1.shouldConnectTo(this.world, var2 - 1, var3, var4);
        boolean var6 = var1.shouldConnectTo(this.world, var2 + 1, var3, var4);
        boolean var7 = var1.shouldConnectTo(this.world, var2, var3, var4 - 1);
        boolean var8 = var1.shouldConnectTo(this.world, var2, var3, var4 + 1);
        boolean var9 = var7 && var8 && !var5 && !var6;
        boolean var10 = !var7 && !var8 && var5 && var6;
        boolean var11 = this.world.isAir(var2, var3 + 1, var4);
        if ((var9 || var10) && var11) {
            if (var9) {
                this.prepare(0.3125, 0.0, 0.0, 0.6875, 0.8125, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
            } else {
                this.prepare(0.0, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                this.tesselateBlock(var1, var2, var3, var4);
            }
        } else {
            this.prepare(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);
            this.tesselateBlock(var1, var2, var3, var4);
            if (var5) {
                this.prepare(0.0, 0.0, 0.3125, 0.25, 0.8125, 0.6875);
                this.tesselateBlock(var1, var2, var3, var4);
            }

            if (var6) {
                this.prepare(0.75, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                this.tesselateBlock(var1, var2, var3, var4);
            }

            if (var7) {
                this.prepare(0.3125, 0.0, 0.0, 0.6875, 0.8125, 0.25);
                this.tesselateBlock(var1, var2, var3, var4);
            }

            if (var8) {
                this.prepare(0.3125, 0.0, 0.75, 0.6875, 0.8125, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
            }
        }

        var1.updateShape(this.world, var2, var3, var4);
        return true;
    }

    public boolean tesselateDragonEgg(DragonEggBlock var1, int var2, int var3, int var4) {
        boolean var5 = false;
        byte var6 = 0;

        for (int var7 = 0; var7 < 8; var7++) {
            byte var8 = 0;
            byte var9 = 1;
            if (var7 == 0) {
                var8 = 2;
            }

            if (var7 == 1) {
                var8 = 3;
            }

            if (var7 == 2) {
                var8 = 4;
            }

            if (var7 == 3) {
                var8 = 5;
                var9 = 2;
            }

            if (var7 == 4) {
                var8 = 6;
                var9 = 3;
            }

            if (var7 == 5) {
                var8 = 7;
                var9 = 5;
            }

            if (var7 == 6) {
                var8 = 6;
                var9 = 2;
            }

            if (var7 == 7) {
                var8 = 3;
            }

            float var10 = var8 / 16.0F;
            float var11 = 1.0F - var6 / 16.0F;
            float var12 = 1.0F - (var6 + var9) / 16.0F;
            var6 += var9;
            this.prepare(0.5F - var10, var12, 0.5F - var10, 0.5F + var10, var11, 0.5F + var10);
            this.tesselateBlock(var1, var2, var3, var4);
        }

        var5 = true;
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return var5;
    }

    public boolean tesselateFenceGate(FenceGateBlock var1, int var2, int var3, int var4) {
        boolean var5 = true;
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        boolean var7 = FenceGateBlock.isOpen(var6);
        int var8 = HorizontalFacingBlock.getFacing(var6);
        float var9 = 0.375F;
        float var10 = 0.5625F;
        float var11 = 0.75F;
        float var12 = 0.9375F;
        float var13 = 0.3125F;
        float var14 = 1.0F;
        if ((var8 == 2 || var8 == 0)
                && this.world.getBlock(var2 - 1, var3, var4) == Block.COBBLESTONE_WALL.id
                && this.world.getBlock(var2 + 1, var3, var4) == Block.COBBLESTONE_WALL.id
            || (var8 == 3 || var8 == 1)
                && this.world.getBlock(var2, var3, var4 - 1) == Block.COBBLESTONE_WALL.id
                && this.world.getBlock(var2, var3, var4 + 1) == Block.COBBLESTONE_WALL.id) {
            var9 -= 0.1875F;
            var10 -= 0.1875F;
            var11 -= 0.1875F;
            var12 -= 0.1875F;
            var13 -= 0.1875F;
            var14 -= 0.1875F;
        }

        this.renderFaceAlways = true;
        if (var8 != 3 && var8 != 1) {
            float var22 = 0.0F;
            float var29 = 0.125F;
            float var37 = 0.4375F;
            float var44 = 0.5625F;
            this.prepare(var22, var13, var37, var29, var14, var44);
            this.tesselateBlock(var1, var2, var3, var4);
            var22 = 0.875F;
            var29 = 1.0F;
            this.prepare(var22, var13, var37, var29, var14, var44);
            this.tesselateBlock(var1, var2, var3, var4);
        } else {
            this.topFaceRotation = 1;
            float var15 = 0.4375F;
            float var16 = 0.5625F;
            float var17 = 0.0F;
            float var18 = 0.125F;
            this.prepare(var15, var13, var17, var16, var14, var18);
            this.tesselateBlock(var1, var2, var3, var4);
            var17 = 0.875F;
            var18 = 1.0F;
            this.prepare(var15, var13, var17, var16, var14, var18);
            this.tesselateBlock(var1, var2, var3, var4);
            this.topFaceRotation = 0;
        }

        if (var7) {
            if (var8 == 2 || var8 == 0) {
                this.topFaceRotation = 1;
            }

            if (var8 == 3) {
                this.prepare(0.8125, var9, 0.0, 0.9375, var12, 0.125);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.8125, var9, 0.875, 0.9375, var12, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.5625, var9, 0.0, 0.8125, var10, 0.125);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.5625, var9, 0.875, 0.8125, var10, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.5625, var11, 0.0, 0.8125, var12, 0.125);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.5625, var11, 0.875, 0.8125, var12, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
            } else if (var8 == 1) {
                this.prepare(0.0625, var9, 0.0, 0.1875, var12, 0.125);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.0625, var9, 0.875, 0.1875, var12, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.1875, var9, 0.0, 0.4375, var10, 0.125);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.1875, var9, 0.875, 0.4375, var10, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.1875, var11, 0.0, 0.4375, var12, 0.125);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.1875, var11, 0.875, 0.4375, var12, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
            } else if (var8 == 0) {
                this.prepare(0.0, var9, 0.8125, 0.125, var12, 0.9375);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.875, var9, 0.8125, 1.0, var12, 0.9375);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.0, var9, 0.5625, 0.125, var10, 0.8125);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.875, var9, 0.5625, 1.0, var10, 0.8125);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.0, var11, 0.5625, 0.125, var12, 0.8125);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.875, var11, 0.5625, 1.0, var12, 0.8125);
                this.tesselateBlock(var1, var2, var3, var4);
            } else if (var8 == 2) {
                this.prepare(0.0, var9, 0.0625, 0.125, var12, 0.1875);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.875, var9, 0.0625, 1.0, var12, 0.1875);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.0, var9, 0.1875, 0.125, var10, 0.4375);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.875, var9, 0.1875, 1.0, var10, 0.4375);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.0, var11, 0.1875, 0.125, var12, 0.4375);
                this.tesselateBlock(var1, var2, var3, var4);
                this.prepare(0.875, var11, 0.1875, 1.0, var12, 0.4375);
                this.tesselateBlock(var1, var2, var3, var4);
            }
        } else if (var8 != 3 && var8 != 1) {
            float var25 = 0.375F;
            float var32 = 0.5F;
            float var42 = 0.4375F;
            float var49 = 0.5625F;
            this.prepare(var25, var9, var42, var32, var12, var49);
            this.tesselateBlock(var1, var2, var3, var4);
            var25 = 0.5F;
            var32 = 0.625F;
            this.prepare(var25, var9, var42, var32, var12, var49);
            this.tesselateBlock(var1, var2, var3, var4);
            var25 = 0.625F;
            var32 = 0.875F;
            this.prepare(var25, var9, var42, var32, var10, var49);
            this.tesselateBlock(var1, var2, var3, var4);
            this.prepare(var25, var11, var42, var32, var12, var49);
            this.tesselateBlock(var1, var2, var3, var4);
            var25 = 0.125F;
            var32 = 0.375F;
            this.prepare(var25, var9, var42, var32, var10, var49);
            this.tesselateBlock(var1, var2, var3, var4);
            this.prepare(var25, var11, var42, var32, var12, var49);
            this.tesselateBlock(var1, var2, var3, var4);
        } else {
            this.topFaceRotation = 1;
            float var24 = 0.4375F;
            float var31 = 0.5625F;
            float var38 = 0.375F;
            float var45 = 0.5F;
            this.prepare(var24, var9, var38, var31, var12, var45);
            this.tesselateBlock(var1, var2, var3, var4);
            var38 = 0.5F;
            var45 = 0.625F;
            this.prepare(var24, var9, var38, var31, var12, var45);
            this.tesselateBlock(var1, var2, var3, var4);
            var38 = 0.625F;
            var45 = 0.875F;
            this.prepare(var24, var9, var38, var31, var10, var45);
            this.tesselateBlock(var1, var2, var3, var4);
            this.prepare(var24, var11, var38, var31, var12, var45);
            this.tesselateBlock(var1, var2, var3, var4);
            var38 = 0.125F;
            var45 = 0.375F;
            this.prepare(var24, var9, var38, var31, var10, var45);
            this.tesselateBlock(var1, var2, var3, var4);
            this.prepare(var24, var11, var38, var31, var12, var45);
            this.tesselateBlock(var1, var2, var3, var4);
        }

        this.renderFaceAlways = false;
        this.topFaceRotation = 0;
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return var5;
    }

    private boolean tesselateHopper(HopperBlock var1, int var2, int var3, int var4) {
        double var5 = 0.625;
        this.prepare(0.0, var5, 0.0, 1.0, 1.0, 1.0);
        this.tesselateBlock(var1, var2, var3, var4);
        Tesselator var7 = Tesselator.INSTANCE;
        int var8 = HopperBlock.getFacing(this.world.getBlockMetadata(var2, var3, var4));
        var7.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var9 = 1.0F;
        int var10 = var1.getColor(this.world, var2, var3, var4);
        float var11 = (var10 >> 16 & 0xFF) / 255.0F;
        float var12 = (var10 >> 8 & 0xFF) / 255.0F;
        float var13 = (var10 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var14 = (var11 * 30.0F + var12 * 59.0F + var13 * 11.0F) / 100.0F;
            float var15 = (var11 * 30.0F + var12 * 70.0F) / 100.0F;
            float var16 = (var11 * 30.0F + var13 * 70.0F) / 100.0F;
            var11 = var14;
            var12 = var15;
            var13 = var16;
        }

        var7.color(var9 * var11, var9 * var12, var9 * var13);
        short var27 = 154;
        float var28 = 0.125F;
        this.tesselateEastFace(var1, var2 - 1.0F + var28, var3, var4, var27);
        this.tesselateWestFace(var1, var2 + 1.0F - var28, var3, var4, var27);
        this.tesselateSouthFace(var1, var2, var3, var4 - 1.0F + var28, var27);
        this.tesselateNorthFace(var1, var2, var3, var4 + 1.0F - var28, var27);
        short var29 = 139;
        this.tesselateTopFace(var1, var2, var3 - 1.0F + var5, var4, var29);
        this.setForcedSprite(154);
        double var17 = 0.25;
        double var19 = 0.25;
        double var21 = var5;
        this.prepare(var17, var19, var17, 1.0 - var17, var21 - 0.002, 1.0 - var17);
        this.tesselateBlock(var1, var2, var3, var4);
        double var23 = 0.375;
        double var25 = 0.25;
        this.setForcedSprite(139);
        if (var8 == 0) {
            this.prepare(var23, 0.0, var23, 1.0 - var23, 0.25, 1.0 - var23);
            this.tesselateBlock(var1, var2, var3, var4);
        }

        if (var8 == 2) {
            this.prepare(var23, var19, 0.0, 1.0 - var23, var19 + var25, var17);
            this.tesselateBlock(var1, var2, var3, var4);
        }

        if (var8 == 3) {
            this.prepare(var23, var19, 1.0 - var17, 1.0 - var23, var19 + var25, 1.0);
            this.tesselateBlock(var1, var2, var3, var4);
        }

        if (var8 == 4) {
            this.prepare(0.0, var19, var23, var17, var19 + var25, 1.0 - var23);
            this.tesselateBlock(var1, var2, var3, var4);
        }

        if (var8 == 5) {
            this.prepare(1.0 - var17, var19, var23, 1.0, var19 + var25, 1.0 - var23);
            this.tesselateBlock(var1, var2, var3, var4);
        }

        this.clearForcedSprite();
        return true;
    }

    public boolean tesselateStairs(StairsBlock var1, int var2, int var3, int var4) {
        var1.setBaseShapeForCollisions(this.world, var2, var3, var4);
        this.prepare(var1);
        this.tesselateBlock(var1, var2, var3, var4);
        boolean var5 = var1.isInnerStair(this.world, var2, var3, var4);
        this.prepare(var1);
        this.tesselateBlock(var1, var2, var3, var4);
        if (var5 && var1.setStepShapeForCollisions(this.world, var2, var3, var4)) {
            this.prepare(var1);
            this.tesselateBlock(var1, var2, var3, var4);
        }

        return true;
    }

    public boolean tesselateDoor(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        boolean var6 = false;
        float var7 = 0.5F;
        float var8 = 1.0F;
        float var9 = 0.8F;
        float var10 = 0.6F;
        int var11 = var1.getLightColor(this.world, var2, var3, var4);
        var5.brightness(this.minY > 0.0 ? var11 : var1.getLightColor(this.world, var2, var3 - 1, var4));
        var5.color(var7, var7, var7);
        this.tesselateBottomFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 0));
        var6 = true;
        var5.brightness(this.maxY < 1.0 ? var11 : var1.getLightColor(this.world, var2, var3 + 1, var4));
        var5.color(var8, var8, var8);
        this.tesselateTopFace(var1, var2, var3, var4, var1.getSprite(this.world, var2, var3, var4, 1));
        var6 = true;
        var5.brightness(this.minZ > 0.0 ? var11 : var1.getLightColor(this.world, var2, var3, var4 - 1));
        var5.color(var9, var9, var9);
        int var13 = var1.getSprite(this.world, var2, var3, var4, 2);
        if (var13 < 0) {
            this.renderFlipped = true;
            var13 = -var13;
        }

        this.tesselateNorthFace(var1, var2, var3, var4, var13);
        var6 = true;
        this.renderFlipped = false;
        var5.brightness(this.maxZ < 1.0 ? var11 : var1.getLightColor(this.world, var2, var3, var4 + 1));
        var5.color(var9, var9, var9);
        var13 = var1.getSprite(this.world, var2, var3, var4, 3);
        if (var13 < 0) {
            this.renderFlipped = true;
            var13 = -var13;
        }

        this.tesselateSouthFace(var1, var2, var3, var4, var13);
        var6 = true;
        this.renderFlipped = false;
        var5.brightness(this.minX > 0.0 ? var11 : var1.getLightColor(this.world, var2 - 1, var3, var4));
        var5.color(var10, var10, var10);
        var13 = var1.getSprite(this.world, var2, var3, var4, 4);
        if (var13 < 0) {
            this.renderFlipped = true;
            var13 = -var13;
        }

        this.tesselateWestFace(var1, var2, var3, var4, var13);
        var6 = true;
        this.renderFlipped = false;
        var5.brightness(this.maxX < 1.0 ? var11 : var1.getLightColor(this.world, var2 + 1, var3, var4));
        var5.color(var10, var10, var10);
        var13 = var1.getSprite(this.world, var2, var3, var4, 5);
        if (var13 < 0) {
            this.renderFlipped = true;
            var13 = -var13;
        }

        this.tesselateEastFace(var1, var2, var3, var4, var13);
        var6 = true;
        this.renderFlipped = false;
        return var6;
    }

    public void tesselateBottomFace(Block var1, double var2, double var4, double var6, int var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.forcedSprite >= 0) {
            var8 = this.forcedSprite;
        }

        int var10 = (var8 & 15) << 4;
        int var11 = var8 & 240;
        double var12 = (var10 + this.minX * 16.0) / 256.0;
        double var14 = (var10 + this.maxX * 16.0 - 0.01) / 256.0;
        double var16 = (var11 + this.minZ * 16.0) / 256.0;
        double var18 = (var11 + this.maxZ * 16.0 - 0.01) / 256.0;
        if (this.minX < 0.0 || this.maxX > 1.0) {
            var12 = (var10 + 0.0F) / 256.0F;
            var14 = (var10 + 15.99F) / 256.0F;
        }

        if (this.minZ < 0.0 || this.maxZ > 1.0) {
            var16 = (var11 + 0.0F) / 256.0F;
            var18 = (var11 + 15.99F) / 256.0F;
        }

        double var20 = var14;
        double var22 = var12;
        double var24 = var16;
        double var26 = var18;
        if (this.bottomFaceRotation == 2) {
            var12 = (var10 + this.minZ * 16.0) / 256.0;
            var16 = (var11 + 16 - this.maxX * 16.0) / 256.0;
            var14 = (var10 + this.maxZ * 16.0) / 256.0;
            var18 = (var11 + 16 - this.minX * 16.0) / 256.0;
            var24 = var16;
            var26 = var18;
            var20 = var12;
            var22 = var14;
            var16 = var18;
            var18 = var24;
        } else if (this.bottomFaceRotation == 1) {
            var12 = (var10 + 16 - this.maxZ * 16.0) / 256.0;
            var16 = (var11 + this.minX * 16.0) / 256.0;
            var14 = (var10 + 16 - this.minZ * 16.0) / 256.0;
            var18 = (var11 + this.maxX * 16.0) / 256.0;
            var20 = var14;
            var22 = var12;
            var12 = var20;
            var14 = var22;
            var24 = var18;
            var26 = var16;
        } else if (this.bottomFaceRotation == 3) {
            var12 = (var10 + 16 - this.minX * 16.0) / 256.0;
            var14 = (var10 + 16 - this.maxX * 16.0 - 0.01) / 256.0;
            var16 = (var11 + 16 - this.minZ * 16.0) / 256.0;
            var18 = (var11 + 16 - this.maxZ * 16.0 - 0.01) / 256.0;
            var20 = var14;
            var22 = var12;
            var24 = var16;
            var26 = var18;
        }

        double var28 = var2 + this.minX;
        double var30 = var2 + this.maxX;
        double var32 = var4 + this.minY;
        double var34 = var6 + this.minZ;
        double var36 = var6 + this.maxZ;
        if (this.ambientOcclusion) {
            var9.color(this.vertex1R, this.vertex1G, this.vertex1B);
            var9.brightness(this.vertex1Brightness);
            var9.vertex(var28, var32, var36, var22, var26);
            var9.color(this.vertex2R, this.vertex2G, this.vertex2B);
            var9.brightness(this.vertex2Brightness);
            var9.vertex(var28, var32, var34, var12, var16);
            var9.color(this.vertex3R, this.vertex3G, this.vertex3B);
            var9.brightness(this.vertex3Brightness);
            var9.vertex(var30, var32, var34, var20, var24);
            var9.color(this.vertex4R, this.vertex4G, this.vertex4B);
            var9.brightness(this.vertex4Brightness);
            var9.vertex(var30, var32, var36, var14, var18);
        } else {
            var9.vertex(var28, var32, var36, var22, var26);
            var9.vertex(var28, var32, var34, var12, var16);
            var9.vertex(var30, var32, var34, var20, var24);
            var9.vertex(var30, var32, var36, var14, var18);
        }
    }

    public void tesselateTopFace(Block var1, double var2, double var4, double var6, int var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.forcedSprite >= 0) {
            var8 = this.forcedSprite;
        }

        int var10 = (var8 & 15) << 4;
        int var11 = var8 & 240;
        double var12 = (var10 + this.minX * 16.0) / 256.0;
        double var14 = (var10 + this.maxX * 16.0 - 0.01) / 256.0;
        double var16 = (var11 + this.minZ * 16.0) / 256.0;
        double var18 = (var11 + this.maxZ * 16.0 - 0.01) / 256.0;
        if (this.minX < 0.0 || this.maxX > 1.0) {
            var12 = (var10 + 0.0F) / 256.0F;
            var14 = (var10 + 15.99F) / 256.0F;
        }

        if (this.minZ < 0.0 || this.maxZ > 1.0) {
            var16 = (var11 + 0.0F) / 256.0F;
            var18 = (var11 + 15.99F) / 256.0F;
        }

        double var20 = var14;
        double var22 = var12;
        double var24 = var16;
        double var26 = var18;
        if (this.topFaceRotation == 1) {
            var12 = (var10 + this.minZ * 16.0) / 256.0;
            var16 = (var11 + 16 - this.maxX * 16.0) / 256.0;
            var14 = (var10 + this.maxZ * 16.0) / 256.0;
            var18 = (var11 + 16 - this.minX * 16.0) / 256.0;
            var24 = var16;
            var26 = var18;
            var20 = var12;
            var22 = var14;
            var16 = var18;
            var18 = var24;
        } else if (this.topFaceRotation == 2) {
            var12 = (var10 + 16 - this.maxZ * 16.0) / 256.0;
            var16 = (var11 + this.minX * 16.0) / 256.0;
            var14 = (var10 + 16 - this.minZ * 16.0) / 256.0;
            var18 = (var11 + this.maxX * 16.0) / 256.0;
            var20 = var14;
            var22 = var12;
            var12 = var20;
            var14 = var22;
            var24 = var18;
            var26 = var16;
        } else if (this.topFaceRotation == 3) {
            var12 = (var10 + 16 - this.minX * 16.0) / 256.0;
            var14 = (var10 + 16 - this.maxX * 16.0 - 0.01) / 256.0;
            var16 = (var11 + 16 - this.minZ * 16.0) / 256.0;
            var18 = (var11 + 16 - this.maxZ * 16.0 - 0.01) / 256.0;
            var20 = var14;
            var22 = var12;
            var24 = var16;
            var26 = var18;
        }

        double var28 = var2 + this.minX;
        double var30 = var2 + this.maxX;
        double var32 = var4 + this.maxY;
        double var34 = var6 + this.minZ;
        double var36 = var6 + this.maxZ;
        if (this.ambientOcclusion) {
            var9.color(this.vertex1R, this.vertex1G, this.vertex1B);
            var9.brightness(this.vertex1Brightness);
            var9.vertex(var30, var32, var36, var14, var18);
            var9.color(this.vertex2R, this.vertex2G, this.vertex2B);
            var9.brightness(this.vertex2Brightness);
            var9.vertex(var30, var32, var34, var20, var24);
            var9.color(this.vertex3R, this.vertex3G, this.vertex3B);
            var9.brightness(this.vertex3Brightness);
            var9.vertex(var28, var32, var34, var12, var16);
            var9.color(this.vertex4R, this.vertex4G, this.vertex4B);
            var9.brightness(this.vertex4Brightness);
            var9.vertex(var28, var32, var36, var22, var26);
        } else {
            var9.vertex(var30, var32, var36, var14, var18);
            var9.vertex(var30, var32, var34, var20, var24);
            var9.vertex(var28, var32, var34, var12, var16);
            var9.vertex(var28, var32, var36, var22, var26);
        }
    }

    public void tesselateNorthFace(Block var1, double var2, double var4, double var6, int var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.forcedSprite >= 0) {
            var8 = this.forcedSprite;
        }

        int var10 = (var8 & 15) << 4;
        int var11 = var8 & 240;
        double var12 = (var10 + this.minX * 16.0) / 256.0;
        double var14 = (var10 + this.maxX * 16.0 - 0.01) / 256.0;
        double var16 = (var11 + 16 - this.maxY * 16.0) / 256.0;
        double var18 = (var11 + 16 - this.minY * 16.0 - 0.01) / 256.0;
        if (this.renderFlipped) {
            double var20 = var12;
            var12 = var14;
            var14 = var20;
        }

        if (this.minX < 0.0 || this.maxX > 1.0) {
            var12 = (var10 + 0.0F) / 256.0F;
            var14 = (var10 + 15.99F) / 256.0F;
        }

        if (this.minY < 0.0 || this.maxY > 1.0) {
            var16 = (var11 + 0.0F) / 256.0F;
            var18 = (var11 + 15.99F) / 256.0F;
        }

        double var42 = var14;
        double var22 = var12;
        double var24 = var16;
        double var26 = var18;
        if (this.northFaceRotation == 2) {
            var12 = (var10 + this.minY * 16.0) / 256.0;
            var16 = (var11 + 16 - this.minX * 16.0) / 256.0;
            var14 = (var10 + this.maxY * 16.0) / 256.0;
            var18 = (var11 + 16 - this.maxX * 16.0) / 256.0;
            var24 = var16;
            var26 = var18;
            var42 = var12;
            var22 = var14;
            var16 = var18;
            var18 = var24;
        } else if (this.northFaceRotation == 1) {
            var12 = (var10 + 16 - this.maxY * 16.0) / 256.0;
            var16 = (var11 + this.maxX * 16.0) / 256.0;
            var14 = (var10 + 16 - this.minY * 16.0) / 256.0;
            var18 = (var11 + this.minX * 16.0) / 256.0;
            var42 = var14;
            var22 = var12;
            var12 = var42;
            var14 = var22;
            var24 = var18;
            var26 = var16;
        } else if (this.northFaceRotation == 3) {
            var12 = (var10 + 16 - this.minX * 16.0) / 256.0;
            var14 = (var10 + 16 - this.maxX * 16.0 - 0.01) / 256.0;
            var16 = (var11 + this.maxY * 16.0) / 256.0;
            var18 = (var11 + this.minY * 16.0 - 0.01) / 256.0;
            var42 = var14;
            var22 = var12;
            var24 = var16;
            var26 = var18;
        }

        double var28 = var2 + this.minX;
        double var30 = var2 + this.maxX;
        double var32 = var4 + this.minY;
        double var34 = var4 + this.maxY;
        double var36 = var6 + this.minZ;
        if (this.ambientOcclusion) {
            var9.color(this.vertex1R, this.vertex1G, this.vertex1B);
            var9.brightness(this.vertex1Brightness);
            var9.vertex(var28, var34, var36, var42, var24);
            var9.color(this.vertex2R, this.vertex2G, this.vertex2B);
            var9.brightness(this.vertex2Brightness);
            var9.vertex(var30, var34, var36, var12, var16);
            var9.color(this.vertex3R, this.vertex3G, this.vertex3B);
            var9.brightness(this.vertex3Brightness);
            var9.vertex(var30, var32, var36, var22, var26);
            var9.color(this.vertex4R, this.vertex4G, this.vertex4B);
            var9.brightness(this.vertex4Brightness);
            var9.vertex(var28, var32, var36, var14, var18);
        } else {
            var9.vertex(var28, var34, var36, var42, var24);
            var9.vertex(var30, var34, var36, var12, var16);
            var9.vertex(var30, var32, var36, var22, var26);
            var9.vertex(var28, var32, var36, var14, var18);
        }
    }

    public void tesselateSouthFace(Block var1, double var2, double var4, double var6, int var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.forcedSprite >= 0) {
            var8 = this.forcedSprite;
        }

        int var10 = (var8 & 15) << 4;
        int var11 = var8 & 240;
        double var12 = (var10 + this.minX * 16.0) / 256.0;
        double var14 = (var10 + this.maxX * 16.0 - 0.01) / 256.0;
        double var16 = (var11 + 16 - this.maxY * 16.0) / 256.0;
        double var18 = (var11 + 16 - this.minY * 16.0 - 0.01) / 256.0;
        if (this.renderFlipped) {
            double var20 = var12;
            var12 = var14;
            var14 = var20;
        }

        if (this.minX < 0.0 || this.maxX > 1.0) {
            var12 = (var10 + 0.0F) / 256.0F;
            var14 = (var10 + 15.99F) / 256.0F;
        }

        if (this.minY < 0.0 || this.maxY > 1.0) {
            var16 = (var11 + 0.0F) / 256.0F;
            var18 = (var11 + 15.99F) / 256.0F;
        }

        double var42 = var14;
        double var22 = var12;
        double var24 = var16;
        double var26 = var18;
        if (this.southFaceRotation == 1) {
            var12 = (var10 + this.minY * 16.0) / 256.0;
            var18 = (var11 + 16 - this.minX * 16.0) / 256.0;
            var14 = (var10 + this.maxY * 16.0) / 256.0;
            var16 = (var11 + 16 - this.maxX * 16.0) / 256.0;
            var24 = var16;
            var26 = var18;
            var42 = var12;
            var22 = var14;
            var16 = var18;
            var18 = var24;
        } else if (this.southFaceRotation == 2) {
            var12 = (var10 + 16 - this.maxY * 16.0) / 256.0;
            var16 = (var11 + this.minX * 16.0) / 256.0;
            var14 = (var10 + 16 - this.minY * 16.0) / 256.0;
            var18 = (var11 + this.maxX * 16.0) / 256.0;
            var42 = var14;
            var22 = var12;
            var12 = var42;
            var14 = var22;
            var24 = var18;
            var26 = var16;
        } else if (this.southFaceRotation == 3) {
            var12 = (var10 + 16 - this.minX * 16.0) / 256.0;
            var14 = (var10 + 16 - this.maxX * 16.0 - 0.01) / 256.0;
            var16 = (var11 + this.maxY * 16.0) / 256.0;
            var18 = (var11 + this.minY * 16.0 - 0.01) / 256.0;
            var42 = var14;
            var22 = var12;
            var24 = var16;
            var26 = var18;
        }

        double var28 = var2 + this.minX;
        double var30 = var2 + this.maxX;
        double var32 = var4 + this.minY;
        double var34 = var4 + this.maxY;
        double var36 = var6 + this.maxZ;
        if (this.ambientOcclusion) {
            var9.color(this.vertex1R, this.vertex1G, this.vertex1B);
            var9.brightness(this.vertex1Brightness);
            var9.vertex(var28, var34, var36, var12, var16);
            var9.color(this.vertex2R, this.vertex2G, this.vertex2B);
            var9.brightness(this.vertex2Brightness);
            var9.vertex(var28, var32, var36, var22, var26);
            var9.color(this.vertex3R, this.vertex3G, this.vertex3B);
            var9.brightness(this.vertex3Brightness);
            var9.vertex(var30, var32, var36, var14, var18);
            var9.color(this.vertex4R, this.vertex4G, this.vertex4B);
            var9.brightness(this.vertex4Brightness);
            var9.vertex(var30, var34, var36, var42, var24);
        } else {
            var9.vertex(var28, var34, var36, var12, var16);
            var9.vertex(var28, var32, var36, var22, var26);
            var9.vertex(var30, var32, var36, var14, var18);
            var9.vertex(var30, var34, var36, var42, var24);
        }
    }

    public void tesselateWestFace(Block var1, double var2, double var4, double var6, int var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.forcedSprite >= 0) {
            var8 = this.forcedSprite;
        }

        int var10 = (var8 & 15) << 4;
        int var11 = var8 & 240;
        double var12 = (var10 + this.minZ * 16.0) / 256.0;
        double var14 = (var10 + this.maxZ * 16.0 - 0.01) / 256.0;
        double var16 = (var11 + 16 - this.maxY * 16.0) / 256.0;
        double var18 = (var11 + 16 - this.minY * 16.0 - 0.01) / 256.0;
        if (this.renderFlipped) {
            double var20 = var12;
            var12 = var14;
            var14 = var20;
        }

        if (this.minZ < 0.0 || this.maxZ > 1.0) {
            var12 = (var10 + 0.0F) / 256.0F;
            var14 = (var10 + 15.99F) / 256.0F;
        }

        if (this.minY < 0.0 || this.maxY > 1.0) {
            var16 = (var11 + 0.0F) / 256.0F;
            var18 = (var11 + 15.99F) / 256.0F;
        }

        double var42 = var14;
        double var22 = var12;
        double var24 = var16;
        double var26 = var18;
        if (this.eastFaceRotation == 1) {
            var12 = (var10 + this.minY * 16.0) / 256.0;
            var16 = (var11 + 16 - this.maxZ * 16.0) / 256.0;
            var14 = (var10 + this.maxY * 16.0) / 256.0;
            var18 = (var11 + 16 - this.minZ * 16.0) / 256.0;
            var24 = var16;
            var26 = var18;
            var42 = var12;
            var22 = var14;
            var16 = var18;
            var18 = var24;
        } else if (this.eastFaceRotation == 2) {
            var12 = (var10 + 16 - this.maxY * 16.0) / 256.0;
            var16 = (var11 + this.minZ * 16.0) / 256.0;
            var14 = (var10 + 16 - this.minY * 16.0) / 256.0;
            var18 = (var11 + this.maxZ * 16.0) / 256.0;
            var42 = var14;
            var22 = var12;
            var12 = var42;
            var14 = var22;
            var24 = var18;
            var26 = var16;
        } else if (this.eastFaceRotation == 3) {
            var12 = (var10 + 16 - this.minZ * 16.0) / 256.0;
            var14 = (var10 + 16 - this.maxZ * 16.0 - 0.01) / 256.0;
            var16 = (var11 + this.maxY * 16.0) / 256.0;
            var18 = (var11 + this.minY * 16.0 - 0.01) / 256.0;
            var42 = var14;
            var22 = var12;
            var24 = var16;
            var26 = var18;
        }

        double var28 = var2 + this.minX;
        double var30 = var4 + this.minY;
        double var32 = var4 + this.maxY;
        double var34 = var6 + this.minZ;
        double var36 = var6 + this.maxZ;
        if (this.ambientOcclusion) {
            var9.color(this.vertex1R, this.vertex1G, this.vertex1B);
            var9.brightness(this.vertex1Brightness);
            var9.vertex(var28, var32, var36, var42, var24);
            var9.color(this.vertex2R, this.vertex2G, this.vertex2B);
            var9.brightness(this.vertex2Brightness);
            var9.vertex(var28, var32, var34, var12, var16);
            var9.color(this.vertex3R, this.vertex3G, this.vertex3B);
            var9.brightness(this.vertex3Brightness);
            var9.vertex(var28, var30, var34, var22, var26);
            var9.color(this.vertex4R, this.vertex4G, this.vertex4B);
            var9.brightness(this.vertex4Brightness);
            var9.vertex(var28, var30, var36, var14, var18);
        } else {
            var9.vertex(var28, var32, var36, var42, var24);
            var9.vertex(var28, var32, var34, var12, var16);
            var9.vertex(var28, var30, var34, var22, var26);
            var9.vertex(var28, var30, var36, var14, var18);
        }
    }

    public void tesselateEastFace(Block var1, double var2, double var4, double var6, int var8) {
        Tesselator var9 = Tesselator.INSTANCE;
        if (this.forcedSprite >= 0) {
            var8 = this.forcedSprite;
        }

        int var10 = (var8 & 15) << 4;
        int var11 = var8 & 240;
        double var12 = (var10 + this.minZ * 16.0) / 256.0;
        double var14 = (var10 + this.maxZ * 16.0 - 0.01) / 256.0;
        double var16 = (var11 + 16 - this.maxY * 16.0) / 256.0;
        double var18 = (var11 + 16 - this.minY * 16.0 - 0.01) / 256.0;
        if (this.renderFlipped) {
            double var20 = var12;
            var12 = var14;
            var14 = var20;
        }

        if (this.minZ < 0.0 || this.maxZ > 1.0) {
            var12 = (var10 + 0.0F) / 256.0F;
            var14 = (var10 + 15.99F) / 256.0F;
        }

        if (this.minY < 0.0 || this.maxY > 1.0) {
            var16 = (var11 + 0.0F) / 256.0F;
            var18 = (var11 + 15.99F) / 256.0F;
        }

        double var42 = var14;
        double var22 = var12;
        double var24 = var16;
        double var26 = var18;
        if (this.westFaceRotation == 2) {
            var12 = (var10 + this.minY * 16.0) / 256.0;
            var16 = (var11 + 16 - this.minZ * 16.0) / 256.0;
            var14 = (var10 + this.maxY * 16.0) / 256.0;
            var18 = (var11 + 16 - this.maxZ * 16.0) / 256.0;
            var24 = var16;
            var26 = var18;
            var42 = var12;
            var22 = var14;
            var16 = var18;
            var18 = var24;
        } else if (this.westFaceRotation == 1) {
            var12 = (var10 + 16 - this.maxY * 16.0) / 256.0;
            var16 = (var11 + this.maxZ * 16.0) / 256.0;
            var14 = (var10 + 16 - this.minY * 16.0) / 256.0;
            var18 = (var11 + this.minZ * 16.0) / 256.0;
            var42 = var14;
            var22 = var12;
            var12 = var42;
            var14 = var22;
            var24 = var18;
            var26 = var16;
        } else if (this.westFaceRotation == 3) {
            var12 = (var10 + 16 - this.minZ * 16.0) / 256.0;
            var14 = (var10 + 16 - this.maxZ * 16.0 - 0.01) / 256.0;
            var16 = (var11 + this.maxY * 16.0) / 256.0;
            var18 = (var11 + this.minY * 16.0 - 0.01) / 256.0;
            var42 = var14;
            var22 = var12;
            var24 = var16;
            var26 = var18;
        }

        double var28 = var2 + this.maxX;
        double var30 = var4 + this.minY;
        double var32 = var4 + this.maxY;
        double var34 = var6 + this.minZ;
        double var36 = var6 + this.maxZ;
        if (this.ambientOcclusion) {
            var9.color(this.vertex1R, this.vertex1G, this.vertex1B);
            var9.brightness(this.vertex1Brightness);
            var9.vertex(var28, var30, var36, var22, var26);
            var9.color(this.vertex2R, this.vertex2G, this.vertex2B);
            var9.brightness(this.vertex2Brightness);
            var9.vertex(var28, var30, var34, var14, var18);
            var9.color(this.vertex3R, this.vertex3G, this.vertex3B);
            var9.brightness(this.vertex3Brightness);
            var9.vertex(var28, var32, var34, var42, var24);
            var9.color(this.vertex4R, this.vertex4G, this.vertex4B);
            var9.brightness(this.vertex4Brightness);
            var9.vertex(var28, var32, var36, var12, var16);
        } else {
            var9.vertex(var28, var30, var36, var22, var26);
            var9.vertex(var28, var30, var34, var14, var18);
            var9.vertex(var28, var32, var34, var42, var24);
            var9.vertex(var28, var32, var36, var12, var16);
        }
    }

    public void renderAsItem(Block var1, int var2, float var3) {
        Tesselator var4 = Tesselator.INSTANCE;
        boolean var5 = var1.id == Block.GRASS.id;
        if (this.updateColor) {
            int var6 = var1.getColor(var2);
            if (var5) {
                var6 = 16777215;
            }

            float var7 = (var6 >> 16 & 0xFF) / 255.0F;
            float var8 = (var6 >> 8 & 0xFF) / 255.0F;
            float var9 = (var6 & 0xFF) / 255.0F;
            GL11.glColor4f(var7 * var3, var8 * var3, var9 * var3, 1.0F);
        }

        int var14 = var1.getRenderType();
        this.prepare(var1);
        if (var14 != 0 && var14 != 31 && var14 != 16 && var14 != 26) {
            if (var14 == 1) {
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                this.tesselateCross(var1, var2, -0.5, -0.5, -0.5, 1.0F);
                var4.end();
            } else if (var14 == 19) {
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                var1.resetShape();
                this.tesselateStem(var1, var2, this.maxY, -0.5, -0.5, -0.5);
                var4.end();
            } else if (var14 == 23) {
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                var1.resetShape();
                var4.end();
            } else if (var14 == 13) {
                var1.resetShape();
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                float var16 = 0.0625F;
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, var1.getSprite(0));
                var4.end();
                var4.begin();
                var4.normal(0.0F, 1.0F, 0.0F);
                this.tesselateTopFace(var1, 0.0, 0.0, 0.0, var1.getSprite(1));
                var4.end();
                var4.begin();
                var4.normal(0.0F, 0.0F, -1.0F);
                var4.addOffset(0.0F, 0.0F, var16);
                this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(2));
                var4.addOffset(0.0F, 0.0F, -var16);
                var4.end();
                var4.begin();
                var4.normal(0.0F, 0.0F, 1.0F);
                var4.addOffset(0.0F, 0.0F, -var16);
                this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(3));
                var4.addOffset(0.0F, 0.0F, var16);
                var4.end();
                var4.begin();
                var4.normal(-1.0F, 0.0F, 0.0F);
                var4.addOffset(var16, 0.0F, 0.0F);
                this.tesselateWestFace(var1, 0.0, 0.0, 0.0, var1.getSprite(4));
                var4.addOffset(-var16, 0.0F, 0.0F);
                var4.end();
                var4.begin();
                var4.normal(1.0F, 0.0F, 0.0F);
                var4.addOffset(-var16, 0.0F, 0.0F);
                this.tesselateEastFace(var1, 0.0, 0.0, 0.0, var1.getSprite(5));
                var4.addOffset(var16, 0.0F, 0.0F);
                var4.end();
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            } else if (var14 == 22) {
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                BlockEntityItemRenderer.INSTANCE.render(var1, var2, var3);
                GL11.glEnable(32826);
            } else if (var14 == 6) {
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                this.tesselatePlant(var1, var2, -0.5, -0.5, -0.5);
                var4.end();
            } else if (var14 == 2) {
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                this.tesselateTorch(var1, -0.5, -0.5, -0.5, 0.0, 0.0);
                var4.end();
            } else if (var14 == 10) {
                for (int var17 = 0; var17 < 2; var17++) {
                    if (var17 == 0) {
                        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 0.5);
                    }

                    if (var17 == 1) {
                        this.prepare(0.0, 0.0, 0.5, 1.0, 0.5, 1.0);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, var1.getSprite(0));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, var1.getSprite(1));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(3));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, var1.getSprite(4));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, var1.getSprite(5));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }
            } else if (var14 == 27) {
                byte var18 = 0;
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                var4.begin();

                for (int var24 = 0; var24 < 8; var24++) {
                    byte var30 = 0;
                    byte var31 = 1;
                    if (var24 == 0) {
                        var30 = 2;
                    }

                    if (var24 == 1) {
                        var30 = 3;
                    }

                    if (var24 == 2) {
                        var30 = 4;
                    }

                    if (var24 == 3) {
                        var30 = 5;
                        var31 = 2;
                    }

                    if (var24 == 4) {
                        var30 = 6;
                        var31 = 3;
                    }

                    if (var24 == 5) {
                        var30 = 7;
                        var31 = 5;
                    }

                    if (var24 == 6) {
                        var30 = 6;
                        var31 = 2;
                    }

                    if (var24 == 7) {
                        var30 = 3;
                    }

                    float var11 = var30 / 16.0F;
                    float var12 = 1.0F - var18 / 16.0F;
                    float var13 = 1.0F - (var18 + var31) / 16.0F;
                    var18 += var31;
                    this.prepare(0.5F - var11, var13, 0.5F - var11, 0.5F + var11, var12, 0.5F + var11);
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, var1.getSprite(0));
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, var1.getSprite(1));
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(2));
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(3));
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, var1.getSprite(4));
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, var1.getSprite(5));
                }

                var4.end();
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var14 == 11) {
                for (int var19 = 0; var19 < 4; var19++) {
                    float var25 = 0.125F;
                    if (var19 == 0) {
                        this.prepare(0.5F - var25, 0.0, 0.0, 0.5F + var25, 1.0, var25 * 2.0F);
                    }

                    if (var19 == 1) {
                        this.prepare(0.5F - var25, 0.0, 1.0F - var25 * 2.0F, 0.5F + var25, 1.0, 1.0);
                    }

                    var25 = 0.0625F;
                    if (var19 == 2) {
                        this.prepare(0.5F - var25, 1.0F - var25 * 3.0F, -var25 * 2.0F, 0.5F + var25, 1.0F - var25, 1.0F + var25 * 2.0F);
                    }

                    if (var19 == 3) {
                        this.prepare(0.5F - var25, 0.5F - var25 * 3.0F, -var25 * 2.0F, 0.5F + var25, 0.5F - var25, 1.0F + var25 * 2.0F);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, var1.getSprite(0));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, var1.getSprite(1));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(3));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, var1.getSprite(4));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, var1.getSprite(5));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }

                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var14 == 21) {
                for (int var20 = 0; var20 < 3; var20++) {
                    float var27 = 0.0625F;
                    if (var20 == 0) {
                        this.prepare(0.5F - var27, 0.3F, 0.0, 0.5F + var27, 1.0, var27 * 2.0F);
                    }

                    if (var20 == 1) {
                        this.prepare(0.5F - var27, 0.3F, 1.0F - var27 * 2.0F, 0.5F + var27, 1.0, 1.0);
                    }

                    var27 = 0.0625F;
                    if (var20 == 2) {
                        this.prepare(0.5F - var27, 0.5, 0.0, 0.5F + var27, 1.0F - var27, 1.0);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, var1.getSprite(0));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, var1.getSprite(1));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(3));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, var1.getSprite(4));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, var1.getSprite(5));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }
            } else if (var14 == 32) {
                for (int var21 = 0; var21 < 2; var21++) {
                    if (var21 == 0) {
                        this.prepare(0.0, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                    }

                    if (var21 == 1) {
                        this.prepare(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, var1.getSprite(0, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, var1.getSprite(1, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(2, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(3, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, var1.getSprite(4, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, var1.getSprite(5, var2));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }

                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var14 == 35) {
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                this.tesselateAnvil((AnvilBlock)var1, 0, 0, 0, var2, true);
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            } else if (var14 == 34) {
                for (int var22 = 0; var22 < 3; var22++) {
                    if (var22 == 0) {
                        this.prepare(0.125, 0.0, 0.125, 0.875, 0.1875, 0.875);
                        this.setForcedSprite(Block.OBSIDIAN.sprite);
                    } else if (var22 == 1) {
                        this.prepare(0.1875, 0.1875, 0.1875, 0.8125, 0.875, 0.8125);
                        this.setForcedSprite(41);
                    } else if (var22 == 2) {
                        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                        this.setForcedSprite(Block.GLASS.sprite);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, var1.getSprite(0, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, var1.getSprite(1, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(2, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(3, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, var1.getSprite(4, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, var1.getSprite(5, var2));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }

                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                this.clearForcedSprite();
            }
        } else {
            if (var14 == 16) {
                var2 = 1;
            }

            var1.resetShape();
            this.prepare(var1);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            var4.begin();
            var4.normal(0.0F, -1.0F, 0.0F);
            this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, var1.getSprite(0, var2));
            var4.end();
            if (var5 && this.updateColor) {
                int var15 = var1.getColor(var2);
                float var23 = (var15 >> 16 & 0xFF) / 255.0F;
                float var29 = (var15 >> 8 & 0xFF) / 255.0F;
                float var10 = (var15 & 0xFF) / 255.0F;
                GL11.glColor4f(var23 * var3, var29 * var3, var10 * var3, 1.0F);
            }

            var4.begin();
            var4.normal(0.0F, 1.0F, 0.0F);
            this.tesselateTopFace(var1, 0.0, 0.0, 0.0, var1.getSprite(1, var2));
            var4.end();
            if (var5 && this.updateColor) {
                GL11.glColor4f(var3, var3, var3, 1.0F);
            }

            var4.begin();
            var4.normal(0.0F, 0.0F, -1.0F);
            this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(2, var2));
            var4.end();
            var4.begin();
            var4.normal(0.0F, 0.0F, 1.0F);
            this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, var1.getSprite(3, var2));
            var4.end();
            var4.begin();
            var4.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateWestFace(var1, 0.0, 0.0, 0.0, var1.getSprite(4, var2));
            var4.end();
            var4.begin();
            var4.normal(1.0F, 0.0F, 0.0F);
            this.tesselateEastFace(var1, 0.0, 0.0, 0.0, var1.getSprite(5, var2));
            var4.end();
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        }
    }

    public static boolean isItem3d(int var0) {
        if (var0 == 0) {
            return true;
        } else if (var0 == 31) {
            return true;
        } else if (var0 == 13) {
            return true;
        } else if (var0 == 10) {
            return true;
        } else if (var0 == 11) {
            return true;
        } else if (var0 == 27) {
            return true;
        } else if (var0 == 22) {
            return true;
        } else if (var0 == 21) {
            return true;
        } else if (var0 == 16) {
            return true;
        } else if (var0 == 26) {
            return true;
        } else if (var0 == 32) {
            return true;
        } else {
            return var0 == 34 ? true : var0 == 35;
        }
    }
}

