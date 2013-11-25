package net.minecraft.client.render.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BeaconBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BrewingStandBlock;
import net.minecraft.block.CauldronBlock;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.ComparatorBlock;
import net.minecraft.block.DiodeBlock;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.DragonEggBlock;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.GrassBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.block.StainedGlassPaneBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.TripwireBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FlowerPotBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.entity.BlockEntityItemRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BlockRenderer {
    public WorldView world;
    private Sprite forcedSprite;
    private boolean renderFlipped;
    private boolean f_45954551;
    private boolean renderFaceAlways;
    public static boolean fancyGraphics = true;
    public boolean updateColor = true;
    private boolean flipDepth = false;
    private double minX;
    private double maxX;
    private double minY;
    private double maxY;
    private double minZ;
    private double maxZ;
    private boolean inItemFrame;
    private boolean maxAmbientOcclusion;
    private final Minecraft minecraft;
    private int northFaceRotation;
    private int southFaceRotation;
    private int westFaceRotation;
    private int eastFaceRotation;
    private int topFaceRotation;
    private int bottomFaceRotation;
    private boolean ambientOcclusion;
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

    public BlockRenderer(WorldView var1) {
        this.world = var1;
        this.f_45954551 = false;
        this.renderFlipped = false;
        this.minecraft = Minecraft.getInstance();
    }

    public BlockRenderer() {
        this.minecraft = Minecraft.getInstance();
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

    public void setFlipDepth(boolean var1) {
        this.flipDepth = var1;
    }

    public void setRenderFaceAlways(boolean var1) {
        this.renderFaceAlways = var1;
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

    public void renderMiningProgress(Block var1, int var2, int var3, int var4, Sprite var5) {
        this.setForcedSprite(var5);
        this.tesselateInWorld(var1, var2, var3, var4);
        this.clearForcedSprite();
    }

    public void renderMovingBlock(Block var1, int var2, int var3, int var4) {
        this.renderFaceAlways = true;
        this.tesselateInWorld(var1, var2, var3, var4);
        this.renderFaceAlways = false;
    }

    public boolean tesselateInWorld(Block var1, int var2, int var3, int var4) {
        int var5 = var1.getRenderType();
        if (var5 == -1) {
            return false;
        } else {
            var1.updateShape(this.world, var2, var3, var4);
            this.prepare(var1);
            if (var5 == 0) {
                return this.tesselateBlock(var1, var2, var3, var4);
            } else if (var5 == 4) {
                return this.tesselateLiquid(var1, var2, var3, var4);
            } else if (var5 == 31) {
                return this.tesselateAxisBlock(var1, var2, var3, var4);
            } else if (var5 == 1) {
                return this.tesselateCross(var1, var2, var3, var4);
            } else if (var5 == 40) {
                return this.tesselateDoublePlant((DoublePlantBlock)var1, var2, var3, var4);
            } else if (var5 == 2) {
                return this.tesselateTorch(var1, var2, var3, var4);
            } else if (var5 == 20) {
                return this.tesselateVine(var1, var2, var3, var4);
            } else if (var5 == 11) {
                return this.tesselateFence((FenceBlock)var1, var2, var3, var4);
            } else if (var5 == 39) {
                return this.tesselateQuartz(var1, var2, var3, var4);
            } else if (var5 == 5) {
                return this.tesselateRedstoneWire(var1, var2, var3, var4);
            } else if (var5 == 13) {
                return this.tesselateCactus(var1, var2, var3, var4);
            } else if (var5 == 9) {
                return this.tesselateRail((AbstractRailBlock)var1, var2, var3, var4);
            } else if (var5 == 19) {
                return this.tesselateStem(var1, var2, var3, var4);
            } else if (var5 == 23) {
                return this.tesselateLilyPad(var1, var2, var3, var4);
            } else if (var5 == 6) {
                return this.tesselatePlant(var1, var2, var3, var4);
            } else if (var5 == 3) {
                return this.tesselateFire((FireBlock)var1, var2, var3, var4);
            } else if (var5 == 8) {
                return this.tesselateLadder(var1, var2, var3, var4);
            } else if (var5 == 7) {
                return this.tesselateDoor(var1, var2, var3, var4);
            } else if (var5 == 10) {
                return this.tesselateStairs((StairsBlock)var1, var2, var3, var4);
            } else if (var5 == 27) {
                return this.tesselateDragonEgg((DragonEggBlock)var1, var2, var3, var4);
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
            } else if (var5 == 41) {
                return this.tesselateStainedGlassPane(var1, var2, var3, var4);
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
                return this.tesselateEndPortalFrame((EndPortalFrameBlock)var1, var2, var3, var4);
            } else if (var5 == 28) {
                return this.tesselateCocoa((CocoaBlock)var1, var2, var3, var4);
            } else if (var5 == 34) {
                return this.tesselateBeacon((BeaconBlock)var1, var2, var3, var4);
            } else {
                return var5 == 38 ? this.tesselateHopper((HopperBlock)var1, var2, var3, var4) : false;
            }
        }
    }

    private boolean tesselateEndPortalFrame(EndPortalFrameBlock var1, int var2, int var3, int var4) {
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
            this.setForcedSprite(var1.getEye());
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
        Sprite var26 = this.getSprite(var1, this.world, var2, var3, var4, 0);
        double var27 = var26.getUMin();
        double var29 = var26.getUMax();
        double var31 = var26.getVMin();
        double var33 = var26.getVMax();
        double var35 = var2 + this.minX;
        double var37 = var2 + this.maxX;
        double var39 = var3 + this.minY + 0.1875;
        double var41 = var4 + this.minZ;
        double var43 = var4 + this.maxZ;
        var5.vertex(var35, var39, var43, var27, var33);
        var5.vertex(var35, var39, var41, var27, var31);
        var5.vertex(var37, var39, var41, var29, var31);
        var5.vertex(var37, var39, var43, var29, var33);
        var5.brightness(var1.getLightColor(this.world, var2, var3 + 1, var4));
        var5.color(var13, var14, var15);
        var26 = this.getSprite(var1, this.world, var2, var3, var4, 1);
        var27 = var26.getUMin();
        var29 = var26.getUMax();
        var31 = var26.getVMin();
        var33 = var26.getVMax();
        var35 = var27;
        var37 = var29;
        var39 = var31;
        var41 = var31;
        var43 = var27;
        double var45 = var29;
        double var47 = var33;
        double var49 = var33;
        if (var7 == 0) {
            var37 = var27;
            var39 = var33;
            var43 = var29;
            var49 = var31;
        } else if (var7 == 2) {
            var35 = var29;
            var41 = var33;
            var45 = var27;
            var47 = var31;
        } else if (var7 == 3) {
            var35 = var29;
            var41 = var33;
            var45 = var27;
            var47 = var31;
            var37 = var27;
            var39 = var33;
            var43 = var29;
            var49 = var31;
        }

        double var51 = var2 + this.minX;
        double var53 = var2 + this.maxX;
        double var55 = var3 + this.maxY;
        double var57 = var4 + this.minZ;
        double var59 = var4 + this.maxZ;
        var5.vertex(var53, var55, var59, var43, var47);
        var5.vertex(var53, var55, var57, var35, var39);
        var5.vertex(var51, var55, var57, var37, var41);
        var5.vertex(var51, var55, var59, var45, var49);
        int var61 = Facings.TO_DIR[var7];
        if (var8) {
            var61 = Facings.TO_DIR[Facings.OPPOSITE[var7]];
        }

        byte var62 = 4;
        switch (var7) {
            case 0:
                var62 = 5;
                break;
            case 1:
                var62 = 3;
            case 2:
            default:
                break;
            case 3:
                var62 = 2;
        }

        if (var61 != 2 && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 - 1, 2))) {
            var5.brightness(this.minZ > 0.0 ? var25 : var1.getLightColor(this.world, var2, var3, var4 - 1));
            var5.color(var17, var20, var23);
            this.renderFlipped = var62 == 2;
            this.tesselateNorthFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 2));
        }

        if (var61 != 3 && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 + 1, 3))) {
            var5.brightness(this.maxZ < 1.0 ? var25 : var1.getLightColor(this.world, var2, var3, var4 + 1));
            var5.color(var17, var20, var23);
            this.renderFlipped = var62 == 3;
            this.tesselateSouthFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 3));
        }

        if (var61 != 4 && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 - 1, var3, var4, 4))) {
            var5.brightness(this.minZ > 0.0 ? var25 : var1.getLightColor(this.world, var2 - 1, var3, var4));
            var5.color(var18, var21, var24);
            this.renderFlipped = var62 == 4;
            this.tesselateWestFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 4));
        }

        if (var61 != 5 && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 + 1, var3, var4, 5))) {
            var5.brightness(this.maxZ < 1.0 ? var25 : var1.getLightColor(this.world, var2 + 1, var3, var4));
            var5.color(var18, var21, var24);
            this.renderFlipped = var62 == 5;
            this.tesselateEastFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 5));
        }

        this.renderFlipped = false;
        return true;
    }

    private boolean tesselateBrewingStand(BrewingStandBlock var1, int var2, int var3, int var4) {
        this.prepare(0.4375, 0.0, 0.4375, 0.5625, 0.875, 0.5625);
        this.tesselateBlock(var1, var2, var3, var4);
        this.setForcedSprite(var1.getBaseSprite());
        this.renderFaceAlways = true;
        this.prepare(0.5625, 0.0, 0.3125, 0.9375, 0.125, 0.6875);
        this.tesselateBlock(var1, var2, var3, var4);
        this.prepare(0.125, 0.0, 0.0625, 0.5, 0.125, 0.4375);
        this.tesselateBlock(var1, var2, var3, var4);
        this.prepare(0.125, 0.0, 0.5625, 0.5, 0.125, 0.9375);
        this.tesselateBlock(var1, var2, var3, var4);
        this.renderFaceAlways = false;
        this.clearForcedSprite();
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        int var6 = var1.getColor(this.world, var2, var3, var4);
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

        var5.color(var7, var8, var9);
        Sprite var31 = this.getSprite(var1, 0, 0);
        if (this.hasForcedSprite()) {
            var31 = this.forcedSprite;
        }

        double var32 = var31.getVMin();
        double var13 = var31.getVMax();
        int var15 = this.world.getBlockMetadata(var2, var3, var4);

        for (int var16 = 0; var16 < 3; var16++) {
            double var17 = var16 * Math.PI * 2.0 / 3.0 + (Math.PI / 2);
            double var19 = var31.getU(8.0);
            double var21 = var31.getUMax();
            if ((var15 & 1 << var16) != 0) {
                var21 = var31.getUMin();
            }

            double var23 = var2 + 0.5;
            double var25 = var2 + 0.5 + Math.sin(var17) * 8.0 / 16.0;
            double var27 = var4 + 0.5;
            double var29 = var4 + 0.5 + Math.cos(var17) * 8.0 / 16.0;
            var5.vertex(var23, var3 + 1, var27, var19, var32);
            var5.vertex(var23, var3 + 0, var27, var19, var13);
            var5.vertex(var25, var3 + 0, var29, var21, var13);
            var5.vertex(var25, var3 + 1, var29, var21, var32);
            var5.vertex(var25, var3 + 1, var29, var21, var32);
            var5.vertex(var25, var3 + 0, var29, var21, var13);
            var5.vertex(var23, var3 + 0, var27, var19, var13);
            var5.vertex(var23, var3 + 1, var27, var19, var32);
        }

        var1.resetShape();
        return true;
    }

    private boolean tesselateCauldron(CauldronBlock var1, int var2, int var3, int var4) {
        this.tesselateBlock(var1, var2, var3, var4);
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        int var6 = var1.getColor(this.world, var2, var3, var4);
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

        var5.color(var7, var8, var9);
        Sprite var15 = var1.getSprite(2);
        float var16 = 0.125F;
        this.tesselateEastFace(var1, var2 - 1.0F + var16, var3, var4, var15);
        this.tesselateWestFace(var1, var2 + 1.0F - var16, var3, var4, var15);
        this.tesselateSouthFace(var1, var2, var3, var4 - 1.0F + var16, var15);
        this.tesselateNorthFace(var1, var2, var3, var4 + 1.0F - var16, var15);
        Sprite var17 = CauldronBlock.getHorizontalSprite("inner");
        this.tesselateTopFace(var1, var2, var3 - 1.0F + 0.25F, var4, var17);
        this.tesselateBottomFace(var1, var2, var3 + 1.0F - 0.75F, var4, var17);
        int var13 = this.world.getBlockMetadata(var2, var3, var4);
        if (var13 > 0) {
            Sprite var14 = LiquidBlock.getSprite("water_still");
            this.tesselateTopFace(var1, var2, var3 - 1.0F + CauldronBlock.getHeightOfLevel(var13), var4, var14);
        }

        return true;
    }

    private boolean tesselateFlowerPot(FlowerPotBlock var1, int var2, int var3, int var4) {
        this.tesselateBlock(var1, var2, var3, var4);
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        int var6 = var1.getColor(this.world, var2, var3, var4);
        Sprite var7 = this.getSprite(var1, 0);
        float var8 = (var6 >> 16 & 0xFF) / 255.0F;
        float var9 = (var6 >> 8 & 0xFF) / 255.0F;
        float var10 = (var6 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var11 = (var8 * 30.0F + var9 * 59.0F + var10 * 11.0F) / 100.0F;
            float var12 = (var8 * 30.0F + var9 * 70.0F) / 100.0F;
            float var13 = (var8 * 30.0F + var10 * 70.0F) / 100.0F;
            var8 = var11;
            var9 = var12;
            var10 = var13;
        }

        var5.color(var8, var9, var10);
        float var25 = 0.1865F;
        this.tesselateEastFace(var1, var2 - 0.5F + var25, var3, var4, var7);
        this.tesselateWestFace(var1, var2 + 0.5F - var25, var3, var4, var7);
        this.tesselateSouthFace(var1, var2, var3, var4 - 0.5F + var25, var7);
        this.tesselateNorthFace(var1, var2, var3, var4 + 0.5F - var25, var7);
        this.tesselateTopFace(var1, var2, var3 - 0.5F + var25 + 0.1875F, var4, this.getTopSprite(Blocks.DIRT));
        BlockEntity var26 = this.world.getBlockEntity(var2, var3, var4);
        if (var26 != null && var26 instanceof FlowerPotBlockEntity) {
            Item var27 = ((FlowerPotBlockEntity)var26).getPlant();
            int var14 = ((FlowerPotBlockEntity)var26).getMetadata();
            if (var27 instanceof BlockItem) {
                Block var15 = Block.byItem(var27);
                int var16 = var15.getRenderType();
                float var17 = 0.0F;
                float var18 = 4.0F;
                float var19 = 0.0F;
                var5.addOffset(var17 / 16.0F, var18 / 16.0F, var19 / 16.0F);
                var6 = var15.getColor(this.world, var2, var3, var4);
                if (var6 != 16777215) {
                    var8 = (var6 >> 16 & 0xFF) / 255.0F;
                    var9 = (var6 >> 8 & 0xFF) / 255.0F;
                    var10 = (var6 & 0xFF) / 255.0F;
                    var5.color(var8, var9, var10);
                }

                if (var16 == 1) {
                    this.tesselateCross(this.getSprite(var15, 0, var14), var2, var3, var4, 0.75F);
                } else if (var16 == 13) {
                    this.renderFaceAlways = true;
                    float var20 = 0.125F;
                    this.prepare(0.5F - var20, 0.0, 0.5F - var20, 0.5F + var20, 0.25, 0.5F + var20);
                    this.tesselateBlock(var15, var2, var3, var4);
                    this.prepare(0.5F - var20, 0.25, 0.5F - var20, 0.5F + var20, 0.5, 0.5F + var20);
                    this.tesselateBlock(var15, var2, var3, var4);
                    this.prepare(0.5F - var20, 0.5, 0.5F - var20, 0.5F + var20, 0.75, 0.5F + var20);
                    this.tesselateBlock(var15, var2, var3, var4);
                    this.renderFaceAlways = false;
                    this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                }

                var5.addOffset(-var17 / 16.0F, -var18 / 16.0F, -var19 / 16.0F);
            }
        }

        return true;
    }

    private boolean tesselateAnvil(AnvilBlock var1, int var2, int var3, int var4) {
        return this.tesselateAnvil(var1, var2, var3, var4, this.world.getBlockMetadata(var2, var3, var4));
    }

    public boolean tesselateAnvil(AnvilBlock var1, int var2, int var3, int var4, int var5) {
        Tesselator var6 = Tesselator.INSTANCE;
        var6.brightness(var1.getLightColor(this.world, var2, var3, var4));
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

        var6.color(var8, var9, var10);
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
            this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 0, var12));
            var16.end();
            var16.begin();
            var16.normal(0.0F, 1.0F, 0.0F);
            this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 1, var12));
            var16.end();
            var16.begin();
            var16.normal(0.0F, 0.0F, -1.0F);
            this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 2, var12));
            var16.end();
            var16.begin();
            var16.normal(0.0F, 0.0F, 1.0F);
            this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 3, var12));
            var16.end();
            var16.begin();
            var16.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 4, var12));
            var16.end();
            var16.begin();
            var16.normal(1.0F, 0.0F, 0.0F);
            this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 5, var12));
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
            this.tesselateTorch(var1, var2 - var9, var3 + var11, var4, -var7, 0.0, 0);
        } else if (var5 == 2) {
            this.tesselateTorch(var1, var2 + var9, var3 + var11, var4, var7, 0.0, 0);
        } else if (var5 == 3) {
            this.tesselateTorch(var1, var2, var3 + var11, var4 - var9, 0.0, -var7, 0);
        } else if (var5 == 4) {
            this.tesselateTorch(var1, var2, var3 + var11, var4 + var9, 0.0, var7, 0);
        } else {
            this.tesselateTorch(var1, var2, var3, var4, 0.0, 0.0, 0);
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
            this.tesselateTorch(var1, var2 + var12, var3 + var9, var4 + var14, 0.0, 0.0, 0);
        } else {
            Sprite var20 = this.getTopSprite(Blocks.BEDROCK);
            this.setForcedSprite(var20);
            float var21 = 2.0F;
            float var22 = 14.0F;
            float var23 = 7.0F;
            float var24 = 9.0F;
            switch (var6) {
                case 1:
                case 3:
                    var21 = 7.0F;
                    var22 = 9.0F;
                    var23 = 2.0F;
                    var24 = 14.0F;
                case 0:
                case 2:
                default:
                    this.prepare(
                        var21 / 16.0F + (float)var12, 0.125, var23 / 16.0F + (float)var14, var22 / 16.0F + (float)var12, 0.25, var24 / 16.0F + (float)var14
                    );
                    double var25 = var20.getU(var21);
                    double var27 = var20.getV(var23);
                    double var29 = var20.getU(var22);
                    double var31 = var20.getV(var24);
                    var8.vertex(var2 + var21 / 16.0F + var12, var3 + 0.25F, var4 + var23 / 16.0F + var14, var25, var27);
                    var8.vertex(var2 + var21 / 16.0F + var12, var3 + 0.25F, var4 + var24 / 16.0F + var14, var25, var31);
                    var8.vertex(var2 + var22 / 16.0F + var12, var3 + 0.25F, var4 + var24 / 16.0F + var14, var29, var31);
                    var8.vertex(var2 + var22 / 16.0F + var12, var3 + 0.25F, var4 + var23 / 16.0F + var14, var29, var27);
                    this.tesselateBlock(var1, var2, var3, var4);
                    this.prepare(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
                    this.clearForcedSprite();
            }
        }

        var8.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var8.color(1.0F, 1.0F, 1.0F);
        this.tesselateTorch(var1, var2 + var16, var3 + var9, var4 + var18, 0.0, 0.0, 0);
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
        Sprite var18;
        if (var1.isInCompareMode(var6)) {
            var18 = Blocks.REDSTONE_TORCH.getSprite(0);
        } else {
            var10 -= 0.1875;
            var18 = Blocks.UNLIT_REDSTONE_TORCH.getSprite(0);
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

        this.tesselateTorch(var1, var2 + 0.25 * var14 + 0.1875 * var16, var3 - 0.1875F, var4 + 0.25 * var16 + 0.1875 * var14, 0.0, 0.0, var6);
        this.tesselateTorch(var1, var2 + 0.25 * var14 + -0.1875 * var16, var3 - 0.1875F, var4 + 0.25 * var16 + -0.1875 * var14, 0.0, 0.0, var6);
        this.setForcedSprite(var18);
        this.tesselateTorch(var1, var2 + var8, var3 + var10, var4 + var12, 0.0, 0.0, var6);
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
        this.tesselateBlock(var1, var2, var3, var4);
        Tesselator var6 = Tesselator.INSTANCE;
        var6.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var6.color(1.0F, 1.0F, 1.0F);
        int var7 = this.world.getBlockMetadata(var2, var3, var4);
        Sprite var8 = this.getSprite(var1, 1, var7);
        double var9 = var8.getUMin();
        double var11 = var8.getUMax();
        double var13 = var8.getVMin();
        double var15 = var8.getVMax();
        double var17 = 0.125;
        double var19 = var2 + 1;
        double var21 = var2 + 1;
        double var23 = var2 + 0;
        double var25 = var2 + 0;
        double var27 = var4 + 0;
        double var29 = var4 + 1;
        double var31 = var4 + 1;
        double var33 = var4 + 0;
        double var35 = var3 + var17;
        if (var5 == 2) {
            var19 = var21 = var2 + 0;
            var23 = var25 = var2 + 1;
            var27 = var33 = var4 + 1;
            var29 = var31 = var4 + 0;
        } else if (var5 == 3) {
            var19 = var25 = var2 + 0;
            var21 = var23 = var2 + 1;
            var27 = var29 = var4 + 0;
            var31 = var33 = var4 + 1;
        } else if (var5 == 1) {
            var19 = var25 = var2 + 1;
            var21 = var23 = var2 + 0;
            var27 = var29 = var4 + 1;
            var31 = var33 = var4 + 0;
        }

        var6.vertex(var25, var35, var33, var9, var13);
        var6.vertex(var23, var35, var31, var9, var15);
        var6.vertex(var21, var35, var29, var11, var15);
        var6.vertex(var19, var35, var27, var11, var13);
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
        float var9 = 0.25F;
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

            ((PistonBaseBlock)var1)
                .setShapeForRendering((float)this.minX, (float)this.minY, (float)this.minZ, (float)this.maxX, (float)this.maxY, (float)this.maxZ);
            this.tesselateBlock(var1, var2, var3, var4);
            this.northFaceRotation = 0;
            this.southFaceRotation = 0;
            this.westFaceRotation = 0;
            this.eastFaceRotation = 0;
            this.topFaceRotation = 0;
            this.bottomFaceRotation = 0;
            this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            ((PistonBaseBlock)var1)
                .setShapeForRendering((float)this.minX, (float)this.minY, (float)this.minZ, (float)this.maxX, (float)this.maxY, (float)this.maxZ);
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
        Sprite var16 = PistonBaseBlock.getSprites("piston_side");
        if (this.hasForcedSprite()) {
            var16 = this.forcedSprite;
        }

        Tesselator var17 = Tesselator.INSTANCE;
        double var18 = var16.getUMin();
        double var20 = var16.getVMin();
        double var22 = var16.getU(var14);
        double var24 = var16.getV(4.0);
        var17.color(var13, var13, var13);
        var17.vertex(var1, var7, var9, var22, var20);
        var17.vertex(var1, var5, var9, var18, var20);
        var17.vertex(var3, var5, var11, var18, var24);
        var17.vertex(var3, var7, var11, var22, var24);
    }

    private void tesselatePistonSideY(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        Sprite var16 = PistonBaseBlock.getSprites("piston_side");
        if (this.hasForcedSprite()) {
            var16 = this.forcedSprite;
        }

        Tesselator var17 = Tesselator.INSTANCE;
        double var18 = var16.getUMin();
        double var20 = var16.getVMin();
        double var22 = var16.getU(var14);
        double var24 = var16.getV(4.0);
        var17.color(var13, var13, var13);
        var17.vertex(var1, var5, var11, var22, var20);
        var17.vertex(var1, var5, var9, var18, var20);
        var17.vertex(var3, var7, var9, var18, var24);
        var17.vertex(var3, var7, var11, var22, var24);
    }

    private void tesselatePistonSideZ(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        Sprite var16 = PistonBaseBlock.getSprites("piston_side");
        if (this.hasForcedSprite()) {
            var16 = this.forcedSprite;
        }

        Tesselator var17 = Tesselator.INSTANCE;
        double var18 = var16.getUMin();
        double var20 = var16.getVMin();
        double var22 = var16.getU(var14);
        double var24 = var16.getV(4.0);
        var17.color(var13, var13, var13);
        var17.vertex(var3, var5, var9, var22, var20);
        var17.vertex(var1, var5, var9, var18, var20);
        var17.vertex(var1, var7, var11, var18, var24);
        var17.vertex(var3, var7, var11, var22, var24);
    }

    public void renderPistonHead(Block var1, int var2, int var3, int var4, boolean var5) {
        this.renderFaceAlways = true;
        this.tesselatePistonHead(var1, var2, var3, var4, var5);
        this.renderFaceAlways = false;
    }

    private boolean tesselatePistonHead(Block var1, int var2, int var3, int var4, boolean var5) {
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        int var7 = PistonHeadBlock.getFacing(var6);
        float var8 = 0.25F;
        float var9 = 0.375F;
        float var10 = 0.625F;
        float var11 = var5 ? 1.0F : 0.5F;
        double var12 = var5 ? 16.0 : 8.0;
        switch (var7) {
            case 0:
                this.northFaceRotation = 3;
                this.southFaceRotation = 3;
                this.westFaceRotation = 3;
                this.eastFaceRotation = 3;
                this.prepare(0.0, 0.0, 0.0, 1.0, 0.25, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.tesselatePistonSideX(var2 + 0.375F, var2 + 0.625F, var3 + 0.25F, var3 + 0.25F + var11, var4 + 0.625F, var4 + 0.625F, 0.8F, var12);
                this.tesselatePistonSideX(var2 + 0.625F, var2 + 0.375F, var3 + 0.25F, var3 + 0.25F + var11, var4 + 0.375F, var4 + 0.375F, 0.8F, var12);
                this.tesselatePistonSideX(var2 + 0.375F, var2 + 0.375F, var3 + 0.25F, var3 + 0.25F + var11, var4 + 0.375F, var4 + 0.625F, 0.6F, var12);
                this.tesselatePistonSideX(var2 + 0.625F, var2 + 0.625F, var3 + 0.25F, var3 + 0.25F + var11, var4 + 0.625F, var4 + 0.375F, 0.6F, var12);
                break;
            case 1:
                this.prepare(0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.tesselatePistonSideX(
                    var2 + 0.375F, var2 + 0.625F, var3 - 0.25F + 1.0F - var11, var3 - 0.25F + 1.0F, var4 + 0.625F, var4 + 0.625F, 0.8F, var12
                );
                this.tesselatePistonSideX(
                    var2 + 0.625F, var2 + 0.375F, var3 - 0.25F + 1.0F - var11, var3 - 0.25F + 1.0F, var4 + 0.375F, var4 + 0.375F, 0.8F, var12
                );
                this.tesselatePistonSideX(
                    var2 + 0.375F, var2 + 0.375F, var3 - 0.25F + 1.0F - var11, var3 - 0.25F + 1.0F, var4 + 0.375F, var4 + 0.625F, 0.6F, var12
                );
                this.tesselatePistonSideX(
                    var2 + 0.625F, var2 + 0.625F, var3 - 0.25F + 1.0F - var11, var3 - 0.25F + 1.0F, var4 + 0.625F, var4 + 0.375F, 0.6F, var12
                );
                break;
            case 2:
                this.westFaceRotation = 1;
                this.eastFaceRotation = 2;
                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 0.25);
                this.tesselateBlock(var1, var2, var3, var4);
                this.tesselatePistonSideY(var2 + 0.375F, var2 + 0.375F, var3 + 0.625F, var3 + 0.375F, var4 + 0.25F, var4 + 0.25F + var11, 0.6F, var12);
                this.tesselatePistonSideY(var2 + 0.625F, var2 + 0.625F, var3 + 0.375F, var3 + 0.625F, var4 + 0.25F, var4 + 0.25F + var11, 0.6F, var12);
                this.tesselatePistonSideY(var2 + 0.375F, var2 + 0.625F, var3 + 0.375F, var3 + 0.375F, var4 + 0.25F, var4 + 0.25F + var11, 0.5F, var12);
                this.tesselatePistonSideY(var2 + 0.625F, var2 + 0.375F, var3 + 0.625F, var3 + 0.625F, var4 + 0.25F, var4 + 0.25F + var11, 1.0F, var12);
                break;
            case 3:
                this.westFaceRotation = 2;
                this.eastFaceRotation = 1;
                this.topFaceRotation = 3;
                this.bottomFaceRotation = 3;
                this.prepare(0.0, 0.0, 0.75, 1.0, 1.0, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.tesselatePistonSideY(
                    var2 + 0.375F, var2 + 0.375F, var3 + 0.625F, var3 + 0.375F, var4 - 0.25F + 1.0F - var11, var4 - 0.25F + 1.0F, 0.6F, var12
                );
                this.tesselatePistonSideY(
                    var2 + 0.625F, var2 + 0.625F, var3 + 0.375F, var3 + 0.625F, var4 - 0.25F + 1.0F - var11, var4 - 0.25F + 1.0F, 0.6F, var12
                );
                this.tesselatePistonSideY(
                    var2 + 0.375F, var2 + 0.625F, var3 + 0.375F, var3 + 0.375F, var4 - 0.25F + 1.0F - var11, var4 - 0.25F + 1.0F, 0.5F, var12
                );
                this.tesselatePistonSideY(
                    var2 + 0.625F, var2 + 0.375F, var3 + 0.625F, var3 + 0.625F, var4 - 0.25F + 1.0F - var11, var4 - 0.25F + 1.0F, 1.0F, var12
                );
                break;
            case 4:
                this.northFaceRotation = 1;
                this.southFaceRotation = 2;
                this.topFaceRotation = 2;
                this.bottomFaceRotation = 1;
                this.prepare(0.0, 0.0, 0.0, 0.25, 1.0, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.tesselatePistonSideZ(var2 + 0.25F, var2 + 0.25F + var11, var3 + 0.375F, var3 + 0.375F, var4 + 0.625F, var4 + 0.375F, 0.5F, var12);
                this.tesselatePistonSideZ(var2 + 0.25F, var2 + 0.25F + var11, var3 + 0.625F, var3 + 0.625F, var4 + 0.375F, var4 + 0.625F, 1.0F, var12);
                this.tesselatePistonSideZ(var2 + 0.25F, var2 + 0.25F + var11, var3 + 0.375F, var3 + 0.625F, var4 + 0.375F, var4 + 0.375F, 0.6F, var12);
                this.tesselatePistonSideZ(var2 + 0.25F, var2 + 0.25F + var11, var3 + 0.625F, var3 + 0.375F, var4 + 0.625F, var4 + 0.625F, 0.6F, var12);
                break;
            case 5:
                this.northFaceRotation = 2;
                this.southFaceRotation = 1;
                this.topFaceRotation = 1;
                this.bottomFaceRotation = 2;
                this.prepare(0.75, 0.0, 0.0, 1.0, 1.0, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
                this.tesselatePistonSideZ(
                    var2 - 0.25F + 1.0F - var11, var2 - 0.25F + 1.0F, var3 + 0.375F, var3 + 0.375F, var4 + 0.625F, var4 + 0.375F, 0.5F, var12
                );
                this.tesselatePistonSideZ(
                    var2 - 0.25F + 1.0F - var11, var2 - 0.25F + 1.0F, var3 + 0.625F, var3 + 0.625F, var4 + 0.375F, var4 + 0.625F, 1.0F, var12
                );
                this.tesselatePistonSideZ(
                    var2 - 0.25F + 1.0F - var11, var2 - 0.25F + 1.0F, var3 + 0.375F, var3 + 0.625F, var4 + 0.375F, var4 + 0.375F, 0.6F, var12
                );
                this.tesselatePistonSideZ(
                    var2 - 0.25F + 1.0F - var11, var2 - 0.25F + 1.0F, var3 + 0.625F, var3 + 0.375F, var4 + 0.625F, var4 + 0.625F, 0.6F, var12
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
        boolean var9 = this.hasForcedSprite();
        if (!var9) {
            this.setForcedSprite(this.getTopSprite(Blocks.COBBLESTONE));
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
            this.clearForcedSprite();
        }

        var8.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var8.color(1.0F, 1.0F, 1.0F);
        Sprite var13 = this.getSprite(var1, 0);
        if (this.hasForcedSprite()) {
            var13 = this.forcedSprite;
        }

        double var14 = var13.getUMin();
        double var16 = var13.getVMin();
        double var18 = var13.getUMax();
        double var20 = var13.getVMax();
        Vec3d[] var22 = new Vec3d[8];
        float var23 = 0.0625F;
        float var24 = 0.0625F;
        float var25 = 0.625F;
        var22[0] = this.world.getVec3dPool().create(-var23, 0.0, -var24);
        var22[1] = this.world.getVec3dPool().create(var23, 0.0, -var24);
        var22[2] = this.world.getVec3dPool().create(var23, 0.0, var24);
        var22[3] = this.world.getVec3dPool().create(-var23, 0.0, var24);
        var22[4] = this.world.getVec3dPool().create(-var23, var25, -var24);
        var22[5] = this.world.getVec3dPool().create(var23, var25, -var24);
        var22[6] = this.world.getVec3dPool().create(var23, var25, var24);
        var22[7] = this.world.getVec3dPool().create(-var23, var25, var24);

        for (int var26 = 0; var26 < 8; var26++) {
            if (var7) {
                var22[var26].z -= 0.0625;
                var22[var26].rotateX((float) Math.PI * 2.0F / 9.0F);
            } else {
                var22[var26].z += 0.0625;
                var22[var26].rotateX((float) -Math.PI * 2.0F / 9.0F);
            }

            if (var6 == 0 || var6 == 7) {
                var22[var26].rotateZ((float) Math.PI);
            }

            if (var6 == 6 || var6 == 0) {
                var22[var26].rotateY((float) (Math.PI / 2));
            }

            if (var6 > 0 && var6 < 5) {
                var22[var26].y -= 0.375;
                var22[var26].rotateX((float) (Math.PI / 2));
                if (var6 == 4) {
                    var22[var26].rotateY(0.0F);
                }

                if (var6 == 3) {
                    var22[var26].rotateY((float) Math.PI);
                }

                if (var6 == 2) {
                    var22[var26].rotateY((float) (Math.PI / 2));
                }

                if (var6 == 1) {
                    var22[var26].rotateY((float) (-Math.PI / 2));
                }

                var22[var26].x += var2 + 0.5;
                var22[var26].y += var3 + 0.5F;
                var22[var26].z += var4 + 0.5;
            } else if (var6 != 0 && var6 != 7) {
                var22[var26].x += var2 + 0.5;
                var22[var26].y += var3 + 0.125F;
                var22[var26].z += var4 + 0.5;
            } else {
                var22[var26].x += var2 + 0.5;
                var22[var26].y += var3 + 0.875F;
                var22[var26].z += var4 + 0.5;
            }
        }

        Vec3d var31 = null;
        Vec3d var27 = null;
        Vec3d var28 = null;
        Vec3d var29 = null;

        for (int var30 = 0; var30 < 6; var30++) {
            if (var30 == 0) {
                var14 = var13.getU(7.0);
                var16 = var13.getV(6.0);
                var18 = var13.getU(9.0);
                var20 = var13.getV(8.0);
            } else if (var30 == 2) {
                var14 = var13.getU(7.0);
                var16 = var13.getV(6.0);
                var18 = var13.getU(9.0);
                var20 = var13.getVMax();
            }

            if (var30 == 0) {
                var31 = var22[0];
                var27 = var22[1];
                var28 = var22[2];
                var29 = var22[3];
            } else if (var30 == 1) {
                var31 = var22[7];
                var27 = var22[6];
                var28 = var22[5];
                var29 = var22[4];
            } else if (var30 == 2) {
                var31 = var22[1];
                var27 = var22[0];
                var28 = var22[4];
                var29 = var22[5];
            } else if (var30 == 3) {
                var31 = var22[2];
                var27 = var22[1];
                var28 = var22[5];
                var29 = var22[6];
            } else if (var30 == 4) {
                var31 = var22[3];
                var27 = var22[2];
                var28 = var22[6];
                var29 = var22[7];
            } else if (var30 == 5) {
                var31 = var22[0];
                var27 = var22[3];
                var28 = var22[7];
                var29 = var22[4];
            }

            var8.vertex(var31.x, var31.y, var31.z, var14, var20);
            var8.vertex(var27.x, var27.y, var27.z, var18, var20);
            var8.vertex(var28.x, var28.y, var28.z, var18, var16);
            var8.vertex(var29.x, var29.y, var29.z, var14, var16);
        }

        return true;
    }

    public boolean tesselateTripwireHook(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        int var7 = var6 & 3;
        boolean var8 = (var6 & 4) == 4;
        boolean var9 = (var6 & 8) == 8;
        boolean var10 = !World.hasSolidTop(this.world, var2, var3 - 1, var4);
        boolean var11 = this.hasForcedSprite();
        if (!var11) {
            this.setForcedSprite(this.getTopSprite(Blocks.PLANKS));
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
            this.clearForcedSprite();
        }

        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        Sprite var17 = this.getSprite(var1, 0);
        if (this.hasForcedSprite()) {
            var17 = this.forcedSprite;
        }

        double var18 = var17.getUMin();
        double var20 = var17.getVMin();
        double var22 = var17.getUMax();
        double var24 = var17.getVMax();
        Vec3d[] var26 = new Vec3d[8];
        float var27 = 0.046875F;
        float var28 = 0.046875F;
        float var29 = 0.3125F;
        var26[0] = this.world.getVec3dPool().create(-var27, 0.0, -var28);
        var26[1] = this.world.getVec3dPool().create(var27, 0.0, -var28);
        var26[2] = this.world.getVec3dPool().create(var27, 0.0, var28);
        var26[3] = this.world.getVec3dPool().create(-var27, 0.0, var28);
        var26[4] = this.world.getVec3dPool().create(-var27, var29, -var28);
        var26[5] = this.world.getVec3dPool().create(var27, var29, -var28);
        var26[6] = this.world.getVec3dPool().create(var27, var29, var28);
        var26[7] = this.world.getVec3dPool().create(-var27, var29, var28);

        for (int var30 = 0; var30 < 8; var30++) {
            var26[var30].z += 0.0625;
            if (var9) {
                var26[var30].rotateX((float) (Math.PI / 6));
                var26[var30].y -= 0.4375;
            } else if (var8) {
                var26[var30].rotateX(0.08726647F);
                var26[var30].y -= 0.4375;
            } else {
                var26[var30].rotateX((float) -Math.PI * 2.0F / 9.0F);
                var26[var30].y -= 0.375;
            }

            var26[var30].rotateX((float) (Math.PI / 2));
            if (var7 == 2) {
                var26[var30].rotateY(0.0F);
            }

            if (var7 == 0) {
                var26[var30].rotateY((float) Math.PI);
            }

            if (var7 == 1) {
                var26[var30].rotateY((float) (Math.PI / 2));
            }

            if (var7 == 3) {
                var26[var30].rotateY((float) (-Math.PI / 2));
            }

            var26[var30].x += var2 + 0.5;
            var26[var30].y += var3 + 0.3125F;
            var26[var30].z += var4 + 0.5;
        }

        Vec3d var60 = null;
        Vec3d var31 = null;
        Vec3d var32 = null;
        Vec3d var33 = null;
        byte var34 = 7;
        byte var35 = 9;
        byte var36 = 9;
        byte var37 = 16;

        for (int var38 = 0; var38 < 6; var38++) {
            if (var38 == 0) {
                var60 = var26[0];
                var31 = var26[1];
                var32 = var26[2];
                var33 = var26[3];
                var18 = var17.getU(var34);
                var20 = var17.getV(var36);
                var22 = var17.getU(var35);
                var24 = var17.getV(var36 + 2);
            } else if (var38 == 1) {
                var60 = var26[7];
                var31 = var26[6];
                var32 = var26[5];
                var33 = var26[4];
            } else if (var38 == 2) {
                var60 = var26[1];
                var31 = var26[0];
                var32 = var26[4];
                var33 = var26[5];
                var18 = var17.getU(var34);
                var20 = var17.getV(var36);
                var22 = var17.getU(var35);
                var24 = var17.getV(var37);
            } else if (var38 == 3) {
                var60 = var26[2];
                var31 = var26[1];
                var32 = var26[5];
                var33 = var26[6];
            } else if (var38 == 4) {
                var60 = var26[3];
                var31 = var26[2];
                var32 = var26[6];
                var33 = var26[7];
            } else if (var38 == 5) {
                var60 = var26[0];
                var31 = var26[3];
                var32 = var26[7];
                var33 = var26[4];
            }

            var5.vertex(var60.x, var60.y, var60.z, var18, var24);
            var5.vertex(var31.x, var31.y, var31.z, var22, var24);
            var5.vertex(var32.x, var32.y, var32.z, var22, var20);
            var5.vertex(var33.x, var33.y, var33.z, var18, var20);
        }

        float var61 = 0.09375F;
        float var39 = 0.09375F;
        float var40 = 0.03125F;
        var26[0] = this.world.getVec3dPool().create(-var61, 0.0, -var39);
        var26[1] = this.world.getVec3dPool().create(var61, 0.0, -var39);
        var26[2] = this.world.getVec3dPool().create(var61, 0.0, var39);
        var26[3] = this.world.getVec3dPool().create(-var61, 0.0, var39);
        var26[4] = this.world.getVec3dPool().create(-var61, var40, -var39);
        var26[5] = this.world.getVec3dPool().create(var61, var40, -var39);
        var26[6] = this.world.getVec3dPool().create(var61, var40, var39);
        var26[7] = this.world.getVec3dPool().create(-var61, var40, var39);

        for (int var41 = 0; var41 < 8; var41++) {
            var26[var41].z += 0.21875;
            if (var9) {
                var26[var41].y -= 0.09375;
                var26[var41].z -= 0.1625;
                var26[var41].rotateX(0.0F);
            } else if (var8) {
                var26[var41].y += 0.015625;
                var26[var41].z -= 0.171875;
                var26[var41].rotateX(0.17453294F);
            } else {
                var26[var41].rotateX(0.87266463F);
            }

            if (var7 == 2) {
                var26[var41].rotateY(0.0F);
            }

            if (var7 == 0) {
                var26[var41].rotateY((float) Math.PI);
            }

            if (var7 == 1) {
                var26[var41].rotateY((float) (Math.PI / 2));
            }

            if (var7 == 3) {
                var26[var41].rotateY((float) (-Math.PI / 2));
            }

            var26[var41].x += var2 + 0.5;
            var26[var41].y += var3 + 0.3125F;
            var26[var41].z += var4 + 0.5;
        }

        byte var62 = 5;
        byte var42 = 11;
        byte var43 = 3;
        byte var44 = 9;

        for (int var45 = 0; var45 < 6; var45++) {
            if (var45 == 0) {
                var60 = var26[0];
                var31 = var26[1];
                var32 = var26[2];
                var33 = var26[3];
                var18 = var17.getU(var62);
                var20 = var17.getV(var43);
                var22 = var17.getU(var42);
                var24 = var17.getV(var44);
            } else if (var45 == 1) {
                var60 = var26[7];
                var31 = var26[6];
                var32 = var26[5];
                var33 = var26[4];
            } else if (var45 == 2) {
                var60 = var26[1];
                var31 = var26[0];
                var32 = var26[4];
                var33 = var26[5];
                var18 = var17.getU(var62);
                var20 = var17.getV(var43);
                var22 = var17.getU(var42);
                var24 = var17.getV(var43 + 2);
            } else if (var45 == 3) {
                var60 = var26[2];
                var31 = var26[1];
                var32 = var26[5];
                var33 = var26[6];
            } else if (var45 == 4) {
                var60 = var26[3];
                var31 = var26[2];
                var32 = var26[6];
                var33 = var26[7];
            } else if (var45 == 5) {
                var60 = var26[0];
                var31 = var26[3];
                var32 = var26[7];
                var33 = var26[4];
            }

            var5.vertex(var60.x, var60.y, var60.z, var18, var24);
            var5.vertex(var31.x, var31.y, var31.z, var22, var24);
            var5.vertex(var32.x, var32.y, var32.z, var22, var20);
            var5.vertex(var33.x, var33.y, var33.z, var18, var20);
        }

        if (var8) {
            double var63 = var26[0].y;
            float var47 = 0.03125F;
            float var48 = 0.5F - var47 / 2.0F;
            float var49 = var48 + var47;
            double var50 = var17.getUMin();
            double var52 = var17.getV(var8 ? 2.0 : 0.0);
            double var54 = var17.getUMax();
            double var56 = var17.getV(var8 ? 4.0 : 2.0);
            double var58 = (var10 ? 3.5F : 1.5F) / 16.0;
            var5.color(0.75F, 0.75F, 0.75F);
            if (var7 == 2) {
                var5.vertex(var2 + var48, var3 + var58, var4 + 0.25, var50, var52);
                var5.vertex(var2 + var49, var3 + var58, var4 + 0.25, var50, var56);
                var5.vertex(var2 + var49, var3 + var58, var4, var54, var56);
                var5.vertex(var2 + var48, var3 + var58, var4, var54, var52);
                var5.vertex(var2 + var48, var63, var4 + 0.5, var50, var52);
                var5.vertex(var2 + var49, var63, var4 + 0.5, var50, var56);
                var5.vertex(var2 + var49, var3 + var58, var4 + 0.25, var54, var56);
                var5.vertex(var2 + var48, var3 + var58, var4 + 0.25, var54, var52);
            } else if (var7 == 0) {
                var5.vertex(var2 + var48, var3 + var58, var4 + 0.75, var50, var52);
                var5.vertex(var2 + var49, var3 + var58, var4 + 0.75, var50, var56);
                var5.vertex(var2 + var49, var63, var4 + 0.5, var54, var56);
                var5.vertex(var2 + var48, var63, var4 + 0.5, var54, var52);
                var5.vertex(var2 + var48, var3 + var58, var4 + 1, var50, var52);
                var5.vertex(var2 + var49, var3 + var58, var4 + 1, var50, var56);
                var5.vertex(var2 + var49, var3 + var58, var4 + 0.75, var54, var56);
                var5.vertex(var2 + var48, var3 + var58, var4 + 0.75, var54, var52);
            } else if (var7 == 1) {
                var5.vertex(var2, var3 + var58, var4 + var49, var50, var56);
                var5.vertex(var2 + 0.25, var3 + var58, var4 + var49, var54, var56);
                var5.vertex(var2 + 0.25, var3 + var58, var4 + var48, var54, var52);
                var5.vertex(var2, var3 + var58, var4 + var48, var50, var52);
                var5.vertex(var2 + 0.25, var3 + var58, var4 + var49, var50, var56);
                var5.vertex(var2 + 0.5, var63, var4 + var49, var54, var56);
                var5.vertex(var2 + 0.5, var63, var4 + var48, var54, var52);
                var5.vertex(var2 + 0.25, var3 + var58, var4 + var48, var50, var52);
            } else {
                var5.vertex(var2 + 0.5, var63, var4 + var49, var50, var56);
                var5.vertex(var2 + 0.75, var3 + var58, var4 + var49, var54, var56);
                var5.vertex(var2 + 0.75, var3 + var58, var4 + var48, var54, var52);
                var5.vertex(var2 + 0.5, var63, var4 + var48, var50, var52);
                var5.vertex(var2 + 0.75, var3 + var58, var4 + var49, var50, var56);
                var5.vertex(var2 + 1, var3 + var58, var4 + var49, var54, var56);
                var5.vertex(var2 + 1, var3 + var58, var4 + var48, var54, var52);
                var5.vertex(var2 + 0.75, var3 + var58, var4 + var48, var50, var52);
            }
        }

        return true;
    }

    public boolean tesselateTripwire(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        Sprite var6 = this.getSprite(var1, 0);
        int var7 = this.world.getBlockMetadata(var2, var3, var4);
        boolean var8 = (var7 & 4) == 4;
        boolean var9 = (var7 & 2) == 2;
        if (this.hasForcedSprite()) {
            var6 = this.forcedSprite;
        }

        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        double var10 = var6.getUMin();
        double var12 = var6.getV(var8 ? 2.0 : 0.0);
        double var14 = var6.getUMax();
        double var16 = var6.getV(var8 ? 4.0 : 2.0);
        double var18 = (var9 ? 3.5F : 1.5F) / 16.0;
        boolean var20 = TripwireBlock.shouldConnectTo(this.world, var2, var3, var4, var7, 1);
        boolean var21 = TripwireBlock.shouldConnectTo(this.world, var2, var3, var4, var7, 3);
        boolean var22 = TripwireBlock.shouldConnectTo(this.world, var2, var3, var4, var7, 2);
        boolean var23 = TripwireBlock.shouldConnectTo(this.world, var2, var3, var4, var7, 0);
        float var24 = 0.03125F;
        float var25 = 0.5F - var24 / 2.0F;
        float var26 = var25 + var24;
        if (!var22 && !var21 && !var23 && !var20) {
            var22 = true;
            var23 = true;
        }

        if (var22) {
            var5.vertex(var2 + var25, var3 + var18, var4 + 0.25, var10, var12);
            var5.vertex(var2 + var26, var3 + var18, var4 + 0.25, var10, var16);
            var5.vertex(var2 + var26, var3 + var18, var4, var14, var16);
            var5.vertex(var2 + var25, var3 + var18, var4, var14, var12);
            var5.vertex(var2 + var25, var3 + var18, var4, var14, var12);
            var5.vertex(var2 + var26, var3 + var18, var4, var14, var16);
            var5.vertex(var2 + var26, var3 + var18, var4 + 0.25, var10, var16);
            var5.vertex(var2 + var25, var3 + var18, var4 + 0.25, var10, var12);
        }

        if (var22 || var23 && !var21 && !var20) {
            var5.vertex(var2 + var25, var3 + var18, var4 + 0.5, var10, var12);
            var5.vertex(var2 + var26, var3 + var18, var4 + 0.5, var10, var16);
            var5.vertex(var2 + var26, var3 + var18, var4 + 0.25, var14, var16);
            var5.vertex(var2 + var25, var3 + var18, var4 + 0.25, var14, var12);
            var5.vertex(var2 + var25, var3 + var18, var4 + 0.25, var14, var12);
            var5.vertex(var2 + var26, var3 + var18, var4 + 0.25, var14, var16);
            var5.vertex(var2 + var26, var3 + var18, var4 + 0.5, var10, var16);
            var5.vertex(var2 + var25, var3 + var18, var4 + 0.5, var10, var12);
        }

        if (var23 || var22 && !var21 && !var20) {
            var5.vertex(var2 + var25, var3 + var18, var4 + 0.75, var10, var12);
            var5.vertex(var2 + var26, var3 + var18, var4 + 0.75, var10, var16);
            var5.vertex(var2 + var26, var3 + var18, var4 + 0.5, var14, var16);
            var5.vertex(var2 + var25, var3 + var18, var4 + 0.5, var14, var12);
            var5.vertex(var2 + var25, var3 + var18, var4 + 0.5, var14, var12);
            var5.vertex(var2 + var26, var3 + var18, var4 + 0.5, var14, var16);
            var5.vertex(var2 + var26, var3 + var18, var4 + 0.75, var10, var16);
            var5.vertex(var2 + var25, var3 + var18, var4 + 0.75, var10, var12);
        }

        if (var23) {
            var5.vertex(var2 + var25, var3 + var18, var4 + 1, var10, var12);
            var5.vertex(var2 + var26, var3 + var18, var4 + 1, var10, var16);
            var5.vertex(var2 + var26, var3 + var18, var4 + 0.75, var14, var16);
            var5.vertex(var2 + var25, var3 + var18, var4 + 0.75, var14, var12);
            var5.vertex(var2 + var25, var3 + var18, var4 + 0.75, var14, var12);
            var5.vertex(var2 + var26, var3 + var18, var4 + 0.75, var14, var16);
            var5.vertex(var2 + var26, var3 + var18, var4 + 1, var10, var16);
            var5.vertex(var2 + var25, var3 + var18, var4 + 1, var10, var12);
        }

        if (var20) {
            var5.vertex(var2, var3 + var18, var4 + var26, var10, var16);
            var5.vertex(var2 + 0.25, var3 + var18, var4 + var26, var14, var16);
            var5.vertex(var2 + 0.25, var3 + var18, var4 + var25, var14, var12);
            var5.vertex(var2, var3 + var18, var4 + var25, var10, var12);
            var5.vertex(var2, var3 + var18, var4 + var25, var10, var12);
            var5.vertex(var2 + 0.25, var3 + var18, var4 + var25, var14, var12);
            var5.vertex(var2 + 0.25, var3 + var18, var4 + var26, var14, var16);
            var5.vertex(var2, var3 + var18, var4 + var26, var10, var16);
        }

        if (var20 || var21 && !var22 && !var23) {
            var5.vertex(var2 + 0.25, var3 + var18, var4 + var26, var10, var16);
            var5.vertex(var2 + 0.5, var3 + var18, var4 + var26, var14, var16);
            var5.vertex(var2 + 0.5, var3 + var18, var4 + var25, var14, var12);
            var5.vertex(var2 + 0.25, var3 + var18, var4 + var25, var10, var12);
            var5.vertex(var2 + 0.25, var3 + var18, var4 + var25, var10, var12);
            var5.vertex(var2 + 0.5, var3 + var18, var4 + var25, var14, var12);
            var5.vertex(var2 + 0.5, var3 + var18, var4 + var26, var14, var16);
            var5.vertex(var2 + 0.25, var3 + var18, var4 + var26, var10, var16);
        }

        if (var21 || var20 && !var22 && !var23) {
            var5.vertex(var2 + 0.5, var3 + var18, var4 + var26, var10, var16);
            var5.vertex(var2 + 0.75, var3 + var18, var4 + var26, var14, var16);
            var5.vertex(var2 + 0.75, var3 + var18, var4 + var25, var14, var12);
            var5.vertex(var2 + 0.5, var3 + var18, var4 + var25, var10, var12);
            var5.vertex(var2 + 0.5, var3 + var18, var4 + var25, var10, var12);
            var5.vertex(var2 + 0.75, var3 + var18, var4 + var25, var14, var12);
            var5.vertex(var2 + 0.75, var3 + var18, var4 + var26, var14, var16);
            var5.vertex(var2 + 0.5, var3 + var18, var4 + var26, var10, var16);
        }

        if (var21) {
            var5.vertex(var2 + 0.75, var3 + var18, var4 + var26, var10, var16);
            var5.vertex(var2 + 1, var3 + var18, var4 + var26, var14, var16);
            var5.vertex(var2 + 1, var3 + var18, var4 + var25, var14, var12);
            var5.vertex(var2 + 0.75, var3 + var18, var4 + var25, var10, var12);
            var5.vertex(var2 + 0.75, var3 + var18, var4 + var25, var10, var12);
            var5.vertex(var2 + 1, var3 + var18, var4 + var25, var14, var12);
            var5.vertex(var2 + 1, var3 + var18, var4 + var26, var14, var16);
            var5.vertex(var2 + 0.75, var3 + var18, var4 + var26, var10, var16);
        }

        return true;
    }

    public boolean tesselateFire(FireBlock var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        Sprite var6 = var1.get(0);
        Sprite var7 = var1.get(1);
        Sprite var8 = var6;
        if (this.hasForcedSprite()) {
            var8 = this.forcedSprite;
        }

        var5.color(1.0F, 1.0F, 1.0F);
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        double var9 = var8.getUMin();
        double var11 = var8.getVMin();
        double var13 = var8.getUMax();
        double var15 = var8.getVMax();
        float var17 = 1.4F;
        if (!World.hasSolidTop(this.world, var2, var3 - 1, var4) && !Blocks.FIRE.isFlammable(this.world, var2, var3 - 1, var4)) {
            float var65 = 0.2F;
            float var19 = 0.0625F;
            if ((var2 + var3 + var4 & 1) == 1) {
                var8 = var7;
                var9 = var8.getUMin();
                var11 = var8.getVMin();
                var13 = var8.getUMax();
                var15 = var8.getVMax();
            }

            if ((var2 / 2 + var3 / 2 + var4 / 2 & 1) == 1) {
                double var67 = var13;
                var13 = var9;
                var9 = var67;
            }

            if (Blocks.FIRE.isFlammable(this.world, var2 - 1, var3, var4)) {
                var5.vertex(var2 + var65, var3 + var17 + var19, var4 + 1, var13, var11);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1, var13, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + var65, var3 + var17 + var19, var4 + 0, var9, var11);
                var5.vertex(var2 + var65, var3 + var17 + var19, var4 + 0, var9, var11);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1, var13, var15);
                var5.vertex(var2 + var65, var3 + var17 + var19, var4 + 1, var13, var11);
            }

            if (Blocks.FIRE.isFlammable(this.world, var2 + 1, var3, var4)) {
                var5.vertex(var2 + 1 - var65, var3 + var17 + var19, var4 + 0, var9, var11);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 1, var13, var15);
                var5.vertex(var2 + 1 - var65, var3 + var17 + var19, var4 + 1, var13, var11);
                var5.vertex(var2 + 1 - var65, var3 + var17 + var19, var4 + 1, var13, var11);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 1, var13, var15);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 1 - var65, var3 + var17 + var19, var4 + 0, var9, var11);
            }

            if (Blocks.FIRE.isFlammable(this.world, var2, var3, var4 - 1)) {
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + var65, var13, var11);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var13, var15);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + var65, var9, var11);
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + var65, var9, var11);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var13, var15);
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + var65, var13, var11);
            }

            if (Blocks.FIRE.isFlammable(this.world, var2, var3, var4 + 1)) {
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + 1 - var65, var9, var11);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 1 - 0, var9, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1 - 0, var13, var15);
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + 1 - var65, var13, var11);
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + 1 - var65, var13, var11);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1 - 0, var13, var15);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 1 - 0, var9, var15);
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + 1 - var65, var9, var11);
            }

            if (Blocks.FIRE.isFlammable(this.world, var2, var3 + 1, var4)) {
                double var68 = var2 + 0.5 + 0.5;
                double var70 = var2 + 0.5 - 0.5;
                double var72 = var4 + 0.5 + 0.5;
                double var74 = var4 + 0.5 - 0.5;
                double var76 = var2 + 0.5 - 0.5;
                double var78 = var2 + 0.5 + 0.5;
                double var80 = var4 + 0.5 - 0.5;
                double var34 = var4 + 0.5 + 0.5;
                var8 = var6;
                var9 = var8.getUMin();
                var11 = var8.getVMin();
                var13 = var8.getUMax();
                var15 = var8.getVMax();
                var3++;
                var17 = -0.2F;
                if ((var2 + var3 + var4 & 1) == 0) {
                    var5.vertex(var76, var3 + var17, var4 + 0, var13, var11);
                    var5.vertex(var68, var3 + 0, var4 + 0, var13, var15);
                    var5.vertex(var68, var3 + 0, var4 + 1, var9, var15);
                    var5.vertex(var76, var3 + var17, var4 + 1, var9, var11);
                    var8 = var7;
                    var9 = var8.getUMin();
                    var11 = var8.getVMin();
                    var13 = var8.getUMax();
                    var15 = var8.getVMax();
                    var5.vertex(var78, var3 + var17, var4 + 1, var13, var11);
                    var5.vertex(var70, var3 + 0, var4 + 1, var13, var15);
                    var5.vertex(var70, var3 + 0, var4 + 0, var9, var15);
                    var5.vertex(var78, var3 + var17, var4 + 0, var9, var11);
                } else {
                    var5.vertex(var2 + 0, var3 + var17, var34, var13, var11);
                    var5.vertex(var2 + 0, var3 + 0, var74, var13, var15);
                    var5.vertex(var2 + 1, var3 + 0, var74, var9, var15);
                    var5.vertex(var2 + 1, var3 + var17, var34, var9, var11);
                    var8 = var7;
                    var9 = var8.getUMin();
                    var11 = var8.getVMin();
                    var13 = var8.getUMax();
                    var15 = var8.getVMax();
                    var5.vertex(var2 + 1, var3 + var17, var80, var13, var11);
                    var5.vertex(var2 + 1, var3 + 0, var72, var13, var15);
                    var5.vertex(var2 + 0, var3 + 0, var72, var9, var15);
                    var5.vertex(var2 + 0, var3 + var17, var80, var9, var11);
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
            var5.vertex(var26, var3 + var17, var4 + 1, var13, var11);
            var5.vertex(var18, var3 + 0, var4 + 1, var13, var15);
            var5.vertex(var18, var3 + 0, var4 + 0, var9, var15);
            var5.vertex(var26, var3 + var17, var4 + 0, var9, var11);
            var5.vertex(var28, var3 + var17, var4 + 0, var13, var11);
            var5.vertex(var20, var3 + 0, var4 + 0, var13, var15);
            var5.vertex(var20, var3 + 0, var4 + 1, var9, var15);
            var5.vertex(var28, var3 + var17, var4 + 1, var9, var11);
            var8 = var7;
            var9 = var8.getUMin();
            var11 = var8.getVMin();
            var13 = var8.getUMax();
            var15 = var8.getVMax();
            var5.vertex(var2 + 1, var3 + var17, var32, var13, var11);
            var5.vertex(var2 + 1, var3 + 0, var24, var13, var15);
            var5.vertex(var2 + 0, var3 + 0, var24, var9, var15);
            var5.vertex(var2 + 0, var3 + var17, var32, var9, var11);
            var5.vertex(var2 + 0, var3 + var17, var30, var13, var11);
            var5.vertex(var2 + 0, var3 + 0, var22, var13, var15);
            var5.vertex(var2 + 1, var3 + 0, var22, var9, var15);
            var5.vertex(var2 + 1, var3 + var17, var30, var9, var11);
            var18 = var2 + 0.5 - 0.5;
            var20 = var2 + 0.5 + 0.5;
            var22 = var4 + 0.5 - 0.5;
            var24 = var4 + 0.5 + 0.5;
            var26 = var2 + 0.5 - 0.4;
            var28 = var2 + 0.5 + 0.4;
            var30 = var4 + 0.5 - 0.4;
            var32 = var4 + 0.5 + 0.4;
            var5.vertex(var26, var3 + var17, var4 + 0, var9, var11);
            var5.vertex(var18, var3 + 0, var4 + 0, var9, var15);
            var5.vertex(var18, var3 + 0, var4 + 1, var13, var15);
            var5.vertex(var26, var3 + var17, var4 + 1, var13, var11);
            var5.vertex(var28, var3 + var17, var4 + 1, var9, var11);
            var5.vertex(var20, var3 + 0, var4 + 1, var9, var15);
            var5.vertex(var20, var3 + 0, var4 + 0, var13, var15);
            var5.vertex(var28, var3 + var17, var4 + 0, var13, var11);
            var8 = var6;
            var9 = var8.getUMin();
            var11 = var8.getVMin();
            var13 = var8.getUMax();
            var15 = var8.getVMax();
            var5.vertex(var2 + 0, var3 + var17, var32, var9, var11);
            var5.vertex(var2 + 0, var3 + 0, var24, var9, var15);
            var5.vertex(var2 + 1, var3 + 0, var24, var13, var15);
            var5.vertex(var2 + 1, var3 + var17, var32, var13, var11);
            var5.vertex(var2 + 1, var3 + var17, var30, var9, var11);
            var5.vertex(var2 + 1, var3 + 0, var22, var9, var15);
            var5.vertex(var2 + 0, var3 + 0, var22, var13, var15);
            var5.vertex(var2 + 0, var3 + var17, var30, var13, var11);
        }

        return true;
    }

    public boolean tesselateRedstoneWire(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        Sprite var7 = RedstoneWireBlock.getSprite("cross");
        Sprite var8 = RedstoneWireBlock.getSprite("line");
        Sprite var9 = RedstoneWireBlock.getSprite("cross_overlay");
        Sprite var10 = RedstoneWireBlock.getSprite("line_overlay");
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var11 = var6 / 15.0F;
        float var12 = var11 * 0.6F + 0.4F;
        if (var6 == 0) {
            var12 = 0.3F;
        }

        float var13 = var11 * var11 * 0.7F - 0.5F;
        float var14 = var11 * var11 * 0.6F - 0.7F;
        if (var13 < 0.0F) {
            var13 = 0.0F;
        }

        if (var14 < 0.0F) {
            var14 = 0.0F;
        }

        var5.color(var12, var13, var14);
        double var15 = 0.015625;
        double var17 = 0.015625;
        boolean var19 = RedstoneWireBlock.shouldConnectTo(this.world, var2 - 1, var3, var4, 1)
            || !this.world.getBlock(var2 - 1, var3, var4).blocksAmbientLight() && RedstoneWireBlock.shouldConnectTo(this.world, var2 - 1, var3 - 1, var4, -1);
        boolean var20 = RedstoneWireBlock.shouldConnectTo(this.world, var2 + 1, var3, var4, 3)
            || !this.world.getBlock(var2 + 1, var3, var4).blocksAmbientLight() && RedstoneWireBlock.shouldConnectTo(this.world, var2 + 1, var3 - 1, var4, -1);
        boolean var21 = RedstoneWireBlock.shouldConnectTo(this.world, var2, var3, var4 - 1, 2)
            || !this.world.getBlock(var2, var3, var4 - 1).blocksAmbientLight() && RedstoneWireBlock.shouldConnectTo(this.world, var2, var3 - 1, var4 - 1, -1);
        boolean var22 = RedstoneWireBlock.shouldConnectTo(this.world, var2, var3, var4 + 1, 0)
            || !this.world.getBlock(var2, var3, var4 + 1).blocksAmbientLight() && RedstoneWireBlock.shouldConnectTo(this.world, var2, var3 - 1, var4 + 1, -1);
        if (!this.world.getBlock(var2, var3 + 1, var4).blocksAmbientLight()) {
            if (this.world.getBlock(var2 - 1, var3, var4).blocksAmbientLight() && RedstoneWireBlock.shouldConnectTo(this.world, var2 - 1, var3 + 1, var4, -1)) {
                var19 = true;
            }

            if (this.world.getBlock(var2 + 1, var3, var4).blocksAmbientLight() && RedstoneWireBlock.shouldConnectTo(this.world, var2 + 1, var3 + 1, var4, -1)) {
                var20 = true;
            }

            if (this.world.getBlock(var2, var3, var4 - 1).blocksAmbientLight() && RedstoneWireBlock.shouldConnectTo(this.world, var2, var3 + 1, var4 - 1, -1)) {
                var21 = true;
            }

            if (this.world.getBlock(var2, var3, var4 + 1).blocksAmbientLight() && RedstoneWireBlock.shouldConnectTo(this.world, var2, var3 + 1, var4 + 1, -1)) {
                var22 = true;
            }
        }

        float var23 = var2 + 0;
        float var24 = var2 + 1;
        float var25 = var4 + 0;
        float var26 = var4 + 1;
        byte var27 = 0;
        if ((var19 || var20) && !var21 && !var22) {
            var27 = 1;
        }

        if ((var21 || var22) && !var20 && !var19) {
            var27 = 2;
        }

        if (var27 == 0) {
            byte var28 = 0;
            byte var29 = 0;
            byte var30 = 16;
            byte var31 = 16;
            byte var32 = 5;
            if (!var19) {
                var23 += 0.3125F;
            }

            if (!var19) {
                var28 += 5;
            }

            if (!var20) {
                var24 -= 0.3125F;
            }

            if (!var20) {
                var30 -= 5;
            }

            if (!var21) {
                var25 += 0.3125F;
            }

            if (!var21) {
                var29 += 5;
            }

            if (!var22) {
                var26 -= 0.3125F;
            }

            if (!var22) {
                var31 -= 5;
            }

            var5.vertex(var24, var3 + 0.015625, var26, var7.getU(var30), var7.getV(var31));
            var5.vertex(var24, var3 + 0.015625, var25, var7.getU(var30), var7.getV(var29));
            var5.vertex(var23, var3 + 0.015625, var25, var7.getU(var28), var7.getV(var29));
            var5.vertex(var23, var3 + 0.015625, var26, var7.getU(var28), var7.getV(var31));
            var5.color(1.0F, 1.0F, 1.0F);
            var5.vertex(var24, var3 + 0.015625, var26, var9.getU(var30), var9.getV(var31));
            var5.vertex(var24, var3 + 0.015625, var25, var9.getU(var30), var9.getV(var29));
            var5.vertex(var23, var3 + 0.015625, var25, var9.getU(var28), var9.getV(var29));
            var5.vertex(var23, var3 + 0.015625, var26, var9.getU(var28), var9.getV(var31));
        } else if (var27 == 1) {
            var5.vertex(var24, var3 + 0.015625, var26, var8.getUMax(), var8.getVMax());
            var5.vertex(var24, var3 + 0.015625, var25, var8.getUMax(), var8.getVMin());
            var5.vertex(var23, var3 + 0.015625, var25, var8.getUMin(), var8.getVMin());
            var5.vertex(var23, var3 + 0.015625, var26, var8.getUMin(), var8.getVMax());
            var5.color(1.0F, 1.0F, 1.0F);
            var5.vertex(var24, var3 + 0.015625, var26, var10.getUMax(), var10.getVMax());
            var5.vertex(var24, var3 + 0.015625, var25, var10.getUMax(), var10.getVMin());
            var5.vertex(var23, var3 + 0.015625, var25, var10.getUMin(), var10.getVMin());
            var5.vertex(var23, var3 + 0.015625, var26, var10.getUMin(), var10.getVMax());
        } else {
            var5.vertex(var24, var3 + 0.015625, var26, var8.getUMax(), var8.getVMax());
            var5.vertex(var24, var3 + 0.015625, var25, var8.getUMin(), var8.getVMax());
            var5.vertex(var23, var3 + 0.015625, var25, var8.getUMin(), var8.getVMin());
            var5.vertex(var23, var3 + 0.015625, var26, var8.getUMax(), var8.getVMin());
            var5.color(1.0F, 1.0F, 1.0F);
            var5.vertex(var24, var3 + 0.015625, var26, var10.getUMax(), var10.getVMax());
            var5.vertex(var24, var3 + 0.015625, var25, var10.getUMin(), var10.getVMax());
            var5.vertex(var23, var3 + 0.015625, var25, var10.getUMin(), var10.getVMin());
            var5.vertex(var23, var3 + 0.015625, var26, var10.getUMax(), var10.getVMin());
        }

        if (!this.world.getBlock(var2, var3 + 1, var4).blocksAmbientLight()) {
            float var33 = 0.021875F;
            if (this.world.getBlock(var2 - 1, var3, var4).blocksAmbientLight() && this.world.getBlock(var2 - 1, var3 + 1, var4) == Blocks.REDSTONE_WIRE) {
                var5.color(var12, var13, var14);
                var5.vertex(var2 + 0.015625, var3 + 1 + 0.021875F, var4 + 1, var8.getUMax(), var8.getVMin());
                var5.vertex(var2 + 0.015625, var3 + 0, var4 + 1, var8.getUMin(), var8.getVMin());
                var5.vertex(var2 + 0.015625, var3 + 0, var4 + 0, var8.getUMin(), var8.getVMax());
                var5.vertex(var2 + 0.015625, var3 + 1 + 0.021875F, var4 + 0, var8.getUMax(), var8.getVMax());
                var5.color(1.0F, 1.0F, 1.0F);
                var5.vertex(var2 + 0.015625, var3 + 1 + 0.021875F, var4 + 1, var10.getUMax(), var10.getVMin());
                var5.vertex(var2 + 0.015625, var3 + 0, var4 + 1, var10.getUMin(), var10.getVMin());
                var5.vertex(var2 + 0.015625, var3 + 0, var4 + 0, var10.getUMin(), var10.getVMax());
                var5.vertex(var2 + 0.015625, var3 + 1 + 0.021875F, var4 + 0, var10.getUMax(), var10.getVMax());
            }

            if (this.world.getBlock(var2 + 1, var3, var4).blocksAmbientLight() && this.world.getBlock(var2 + 1, var3 + 1, var4) == Blocks.REDSTONE_WIRE) {
                var5.color(var12, var13, var14);
                var5.vertex(var2 + 1 - 0.015625, var3 + 0, var4 + 1, var8.getUMin(), var8.getVMax());
                var5.vertex(var2 + 1 - 0.015625, var3 + 1 + 0.021875F, var4 + 1, var8.getUMax(), var8.getVMax());
                var5.vertex(var2 + 1 - 0.015625, var3 + 1 + 0.021875F, var4 + 0, var8.getUMax(), var8.getVMin());
                var5.vertex(var2 + 1 - 0.015625, var3 + 0, var4 + 0, var8.getUMin(), var8.getVMin());
                var5.color(1.0F, 1.0F, 1.0F);
                var5.vertex(var2 + 1 - 0.015625, var3 + 0, var4 + 1, var10.getUMin(), var10.getVMax());
                var5.vertex(var2 + 1 - 0.015625, var3 + 1 + 0.021875F, var4 + 1, var10.getUMax(), var10.getVMax());
                var5.vertex(var2 + 1 - 0.015625, var3 + 1 + 0.021875F, var4 + 0, var10.getUMax(), var10.getVMin());
                var5.vertex(var2 + 1 - 0.015625, var3 + 0, var4 + 0, var10.getUMin(), var10.getVMin());
            }

            if (this.world.getBlock(var2, var3, var4 - 1).blocksAmbientLight() && this.world.getBlock(var2, var3 + 1, var4 - 1) == Blocks.REDSTONE_WIRE) {
                var5.color(var12, var13, var14);
                var5.vertex(var2 + 1, var3 + 0, var4 + 0.015625, var8.getUMin(), var8.getVMax());
                var5.vertex(var2 + 1, var3 + 1 + 0.021875F, var4 + 0.015625, var8.getUMax(), var8.getVMax());
                var5.vertex(var2 + 0, var3 + 1 + 0.021875F, var4 + 0.015625, var8.getUMax(), var8.getVMin());
                var5.vertex(var2 + 0, var3 + 0, var4 + 0.015625, var8.getUMin(), var8.getVMin());
                var5.color(1.0F, 1.0F, 1.0F);
                var5.vertex(var2 + 1, var3 + 0, var4 + 0.015625, var10.getUMin(), var10.getVMax());
                var5.vertex(var2 + 1, var3 + 1 + 0.021875F, var4 + 0.015625, var10.getUMax(), var10.getVMax());
                var5.vertex(var2 + 0, var3 + 1 + 0.021875F, var4 + 0.015625, var10.getUMax(), var10.getVMin());
                var5.vertex(var2 + 0, var3 + 0, var4 + 0.015625, var10.getUMin(), var10.getVMin());
            }

            if (this.world.getBlock(var2, var3, var4 + 1).blocksAmbientLight() && this.world.getBlock(var2, var3 + 1, var4 + 1) == Blocks.REDSTONE_WIRE) {
                var5.color(var12, var13, var14);
                var5.vertex(var2 + 1, var3 + 1 + 0.021875F, var4 + 1 - 0.015625, var8.getUMax(), var8.getVMin());
                var5.vertex(var2 + 1, var3 + 0, var4 + 1 - 0.015625, var8.getUMin(), var8.getVMin());
                var5.vertex(var2 + 0, var3 + 0, var4 + 1 - 0.015625, var8.getUMin(), var8.getVMax());
                var5.vertex(var2 + 0, var3 + 1 + 0.021875F, var4 + 1 - 0.015625, var8.getUMax(), var8.getVMax());
                var5.color(1.0F, 1.0F, 1.0F);
                var5.vertex(var2 + 1, var3 + 1 + 0.021875F, var4 + 1 - 0.015625, var10.getUMax(), var10.getVMin());
                var5.vertex(var2 + 1, var3 + 0, var4 + 1 - 0.015625, var10.getUMin(), var10.getVMin());
                var5.vertex(var2 + 0, var3 + 0, var4 + 1 - 0.015625, var10.getUMin(), var10.getVMax());
                var5.vertex(var2 + 0, var3 + 1 + 0.021875F, var4 + 1 - 0.015625, var10.getUMax(), var10.getVMax());
            }
        }

        return true;
    }

    public boolean tesselateRail(AbstractRailBlock var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        Sprite var7 = this.getSprite(var1, 0, var6);
        if (this.hasForcedSprite()) {
            var7 = this.forcedSprite;
        }

        if (var1.isAlwaysStraight()) {
            var6 &= 7;
        }

        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        double var8 = var7.getUMin();
        double var10 = var7.getVMin();
        double var12 = var7.getUMax();
        double var14 = var7.getVMax();
        double var16 = 0.0625;
        double var18 = var2 + 1;
        double var20 = var2 + 1;
        double var22 = var2 + 0;
        double var24 = var2 + 0;
        double var26 = var4 + 0;
        double var28 = var4 + 1;
        double var30 = var4 + 1;
        double var32 = var4 + 0;
        double var34 = var3 + var16;
        double var36 = var3 + var16;
        double var38 = var3 + var16;
        double var40 = var3 + var16;
        if (var6 == 1 || var6 == 2 || var6 == 3 || var6 == 7) {
            var18 = var24 = var2 + 1;
            var20 = var22 = var2 + 0;
            var26 = var28 = var4 + 1;
            var30 = var32 = var4 + 0;
        } else if (var6 == 8) {
            var18 = var20 = var2 + 0;
            var22 = var24 = var2 + 1;
            var26 = var32 = var4 + 1;
            var28 = var30 = var4 + 0;
        } else if (var6 == 9) {
            var18 = var24 = var2 + 0;
            var20 = var22 = var2 + 1;
            var26 = var28 = var4 + 0;
            var30 = var32 = var4 + 1;
        }

        if (var6 == 2 || var6 == 4) {
            var34++;
            var40++;
        } else if (var6 == 3 || var6 == 5) {
            var36++;
            var38++;
        }

        var5.vertex(var18, var34, var26, var12, var10);
        var5.vertex(var20, var36, var28, var12, var14);
        var5.vertex(var22, var38, var30, var8, var14);
        var5.vertex(var24, var40, var32, var8, var10);
        var5.vertex(var24, var40, var32, var8, var10);
        var5.vertex(var22, var38, var30, var8, var14);
        var5.vertex(var20, var36, var28, var12, var14);
        var5.vertex(var18, var34, var26, var12, var10);
        return true;
    }

    public boolean tesselateLadder(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        Sprite var6 = this.getSprite(var1, 0);
        if (this.hasForcedSprite()) {
            var6 = this.forcedSprite;
        }

        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        double var7 = var6.getUMin();
        double var9 = var6.getVMin();
        double var11 = var6.getUMax();
        double var13 = var6.getVMax();
        int var15 = this.world.getBlockMetadata(var2, var3, var4);
        double var16 = 0.0;
        double var18 = 0.05F;
        if (var15 == 5) {
            var5.vertex(var2 + var18, var3 + 1 + var16, var4 + 1 + var16, var7, var9);
            var5.vertex(var2 + var18, var3 + 0 - var16, var4 + 1 + var16, var7, var13);
            var5.vertex(var2 + var18, var3 + 0 - var16, var4 + 0 - var16, var11, var13);
            var5.vertex(var2 + var18, var3 + 1 + var16, var4 + 0 - var16, var11, var9);
        }

        if (var15 == 4) {
            var5.vertex(var2 + 1 - var18, var3 + 0 - var16, var4 + 1 + var16, var11, var13);
            var5.vertex(var2 + 1 - var18, var3 + 1 + var16, var4 + 1 + var16, var11, var9);
            var5.vertex(var2 + 1 - var18, var3 + 1 + var16, var4 + 0 - var16, var7, var9);
            var5.vertex(var2 + 1 - var18, var3 + 0 - var16, var4 + 0 - var16, var7, var13);
        }

        if (var15 == 3) {
            var5.vertex(var2 + 1 + var16, var3 + 0 - var16, var4 + var18, var11, var13);
            var5.vertex(var2 + 1 + var16, var3 + 1 + var16, var4 + var18, var11, var9);
            var5.vertex(var2 + 0 - var16, var3 + 1 + var16, var4 + var18, var7, var9);
            var5.vertex(var2 + 0 - var16, var3 + 0 - var16, var4 + var18, var7, var13);
        }

        if (var15 == 2) {
            var5.vertex(var2 + 1 + var16, var3 + 1 + var16, var4 + 1 - var18, var7, var9);
            var5.vertex(var2 + 1 + var16, var3 + 0 - var16, var4 + 1 - var18, var7, var13);
            var5.vertex(var2 + 0 - var16, var3 + 0 - var16, var4 + 1 - var18, var11, var13);
            var5.vertex(var2 + 0 - var16, var3 + 1 + var16, var4 + 1 - var18, var11, var9);
        }

        return true;
    }

    public boolean tesselateVine(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        Sprite var6 = this.getSprite(var1, 0);
        if (this.hasForcedSprite()) {
            var6 = this.forcedSprite;
        }

        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        int var7 = var1.getColor(this.world, var2, var3, var4);
        float var8 = (var7 >> 16 & 0xFF) / 255.0F;
        float var9 = (var7 >> 8 & 0xFF) / 255.0F;
        float var10 = (var7 & 0xFF) / 255.0F;
        var5.color(var8, var9, var10);
        double var18 = var6.getUMin();
        double var19 = var6.getVMin();
        double var11 = var6.getUMax();
        double var13 = var6.getVMax();
        double var15 = 0.05F;
        int var17 = this.world.getBlockMetadata(var2, var3, var4);
        if ((var17 & 2) != 0) {
            var5.vertex(var2 + var15, var3 + 1, var4 + 1, var18, var19);
            var5.vertex(var2 + var15, var3 + 0, var4 + 1, var18, var13);
            var5.vertex(var2 + var15, var3 + 0, var4 + 0, var11, var13);
            var5.vertex(var2 + var15, var3 + 1, var4 + 0, var11, var19);
            var5.vertex(var2 + var15, var3 + 1, var4 + 0, var11, var19);
            var5.vertex(var2 + var15, var3 + 0, var4 + 0, var11, var13);
            var5.vertex(var2 + var15, var3 + 0, var4 + 1, var18, var13);
            var5.vertex(var2 + var15, var3 + 1, var4 + 1, var18, var19);
        }

        if ((var17 & 8) != 0) {
            var5.vertex(var2 + 1 - var15, var3 + 0, var4 + 1, var11, var13);
            var5.vertex(var2 + 1 - var15, var3 + 1, var4 + 1, var11, var19);
            var5.vertex(var2 + 1 - var15, var3 + 1, var4 + 0, var18, var19);
            var5.vertex(var2 + 1 - var15, var3 + 0, var4 + 0, var18, var13);
            var5.vertex(var2 + 1 - var15, var3 + 0, var4 + 0, var18, var13);
            var5.vertex(var2 + 1 - var15, var3 + 1, var4 + 0, var18, var19);
            var5.vertex(var2 + 1 - var15, var3 + 1, var4 + 1, var11, var19);
            var5.vertex(var2 + 1 - var15, var3 + 0, var4 + 1, var11, var13);
        }

        if ((var17 & 4) != 0) {
            var5.vertex(var2 + 1, var3 + 0, var4 + var15, var11, var13);
            var5.vertex(var2 + 1, var3 + 1, var4 + var15, var11, var19);
            var5.vertex(var2 + 0, var3 + 1, var4 + var15, var18, var19);
            var5.vertex(var2 + 0, var3 + 0, var4 + var15, var18, var13);
            var5.vertex(var2 + 0, var3 + 0, var4 + var15, var18, var13);
            var5.vertex(var2 + 0, var3 + 1, var4 + var15, var18, var19);
            var5.vertex(var2 + 1, var3 + 1, var4 + var15, var11, var19);
            var5.vertex(var2 + 1, var3 + 0, var4 + var15, var11, var13);
        }

        if ((var17 & 1) != 0) {
            var5.vertex(var2 + 1, var3 + 1, var4 + 1 - var15, var18, var19);
            var5.vertex(var2 + 1, var3 + 0, var4 + 1 - var15, var18, var13);
            var5.vertex(var2 + 0, var3 + 0, var4 + 1 - var15, var11, var13);
            var5.vertex(var2 + 0, var3 + 1, var4 + 1 - var15, var11, var19);
            var5.vertex(var2 + 0, var3 + 1, var4 + 1 - var15, var11, var19);
            var5.vertex(var2 + 0, var3 + 0, var4 + 1 - var15, var11, var13);
            var5.vertex(var2 + 1, var3 + 0, var4 + 1 - var15, var18, var13);
            var5.vertex(var2 + 1, var3 + 1, var4 + 1 - var15, var18, var19);
        }

        if (this.world.getBlock(var2, var3 + 1, var4).blocksAmbientLight()) {
            var5.vertex(var2 + 1, var3 + 1 - var15, var4 + 0, var18, var19);
            var5.vertex(var2 + 1, var3 + 1 - var15, var4 + 1, var18, var13);
            var5.vertex(var2 + 0, var3 + 1 - var15, var4 + 1, var11, var13);
            var5.vertex(var2 + 0, var3 + 1 - var15, var4 + 0, var11, var19);
        }

        return true;
    }

    public boolean tesselateStainedGlassPane(Block var1, int var2, int var3, int var4) {
        int var5 = this.world.getHeight();
        Tesselator var6 = Tesselator.INSTANCE;
        var6.brightness(var1.getLightColor(this.world, var2, var3, var4));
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

        var6.color(var8, var9, var10);
        boolean var67 = var1 instanceof StainedGlassPaneBlock;
        Sprite var65;
        Sprite var66;
        if (this.hasForcedSprite()) {
            var65 = this.forcedSprite;
            var66 = this.forcedSprite;
        } else {
            int var14 = this.world.getBlockMetadata(var2, var3, var4);
            var65 = this.getSprite(var1, 0, var14);
            var66 = var67 ? ((StainedGlassPaneBlock)var1).getTopSprite(var14) : ((PaneBlock)var1).getTopSprite();
        }

        double var68 = var65.getUMin();
        double var16 = var65.getU(7.0);
        double var18 = var65.getU(9.0);
        double var20 = var65.getUMax();
        double var22 = var65.getVMin();
        double var24 = var65.getVMax();
        double var26 = var66.getU(7.0);
        double var28 = var66.getU(9.0);
        double var30 = var66.getVMin();
        double var32 = var66.getVMax();
        double var34 = var66.getV(7.0);
        double var36 = var66.getV(9.0);
        double var38 = var2;
        double var40 = var2 + 1;
        double var42 = var4;
        double var44 = var4 + 1;
        double var46 = var2 + 0.5 - 0.0625;
        double var48 = var2 + 0.5 + 0.0625;
        double var50 = var4 + 0.5 - 0.0625;
        double var52 = var4 + 0.5 + 0.0625;
        boolean var54 = var67
            ? ((StainedGlassPaneBlock)var1).shouldConnectTo(this.world.getBlock(var2, var3, var4 - 1))
            : ((PaneBlock)var1).shouldConnectTo(this.world.getBlock(var2, var3, var4 - 1));
        boolean var55 = var67
            ? ((StainedGlassPaneBlock)var1).shouldConnectTo(this.world.getBlock(var2, var3, var4 + 1))
            : ((PaneBlock)var1).shouldConnectTo(this.world.getBlock(var2, var3, var4 + 1));
        boolean var56 = var67
            ? ((StainedGlassPaneBlock)var1).shouldConnectTo(this.world.getBlock(var2 - 1, var3, var4))
            : ((PaneBlock)var1).shouldConnectTo(this.world.getBlock(var2 - 1, var3, var4));
        boolean var57 = var67
            ? ((StainedGlassPaneBlock)var1).shouldConnectTo(this.world.getBlock(var2 + 1, var3, var4))
            : ((PaneBlock)var1).shouldConnectTo(this.world.getBlock(var2 + 1, var3, var4));
        double var58 = 0.001;
        double var60 = 0.999;
        double var62 = 0.001;
        boolean var64 = !var54 && !var55 && !var56 && !var57;
        if (!var56 && !var64) {
            if (!var54 && !var55) {
                var6.vertex(var46, var3 + 0.999, var50, var16, var22);
                var6.vertex(var46, var3 + 0.001, var50, var16, var24);
                var6.vertex(var46, var3 + 0.001, var52, var18, var24);
                var6.vertex(var46, var3 + 0.999, var52, var18, var22);
            }
        } else if (var56 && var57) {
            if (!var54) {
                var6.vertex(var40, var3 + 0.999, var50, var20, var22);
                var6.vertex(var40, var3 + 0.001, var50, var20, var24);
                var6.vertex(var38, var3 + 0.001, var50, var68, var24);
                var6.vertex(var38, var3 + 0.999, var50, var68, var22);
            } else {
                var6.vertex(var46, var3 + 0.999, var50, var16, var22);
                var6.vertex(var46, var3 + 0.001, var50, var16, var24);
                var6.vertex(var38, var3 + 0.001, var50, var68, var24);
                var6.vertex(var38, var3 + 0.999, var50, var68, var22);
                var6.vertex(var40, var3 + 0.999, var50, var20, var22);
                var6.vertex(var40, var3 + 0.001, var50, var20, var24);
                var6.vertex(var48, var3 + 0.001, var50, var18, var24);
                var6.vertex(var48, var3 + 0.999, var50, var18, var22);
            }

            if (!var55) {
                var6.vertex(var38, var3 + 0.999, var52, var68, var22);
                var6.vertex(var38, var3 + 0.001, var52, var68, var24);
                var6.vertex(var40, var3 + 0.001, var52, var20, var24);
                var6.vertex(var40, var3 + 0.999, var52, var20, var22);
            } else {
                var6.vertex(var38, var3 + 0.999, var52, var68, var22);
                var6.vertex(var38, var3 + 0.001, var52, var68, var24);
                var6.vertex(var46, var3 + 0.001, var52, var16, var24);
                var6.vertex(var46, var3 + 0.999, var52, var16, var22);
                var6.vertex(var48, var3 + 0.999, var52, var18, var22);
                var6.vertex(var48, var3 + 0.001, var52, var18, var24);
                var6.vertex(var40, var3 + 0.001, var52, var20, var24);
                var6.vertex(var40, var3 + 0.999, var52, var20, var22);
            }

            var6.vertex(var38, var3 + 0.999, var52, var28, var30);
            var6.vertex(var40, var3 + 0.999, var52, var28, var32);
            var6.vertex(var40, var3 + 0.999, var50, var26, var32);
            var6.vertex(var38, var3 + 0.999, var50, var26, var30);
            var6.vertex(var40, var3 + 0.001, var52, var26, var32);
            var6.vertex(var38, var3 + 0.001, var52, var26, var30);
            var6.vertex(var38, var3 + 0.001, var50, var28, var30);
            var6.vertex(var40, var3 + 0.001, var50, var28, var32);
        } else {
            if (!var54 && !var64) {
                var6.vertex(var48, var3 + 0.999, var50, var18, var22);
                var6.vertex(var48, var3 + 0.001, var50, var18, var24);
                var6.vertex(var38, var3 + 0.001, var50, var68, var24);
                var6.vertex(var38, var3 + 0.999, var50, var68, var22);
            } else {
                var6.vertex(var46, var3 + 0.999, var50, var16, var22);
                var6.vertex(var46, var3 + 0.001, var50, var16, var24);
                var6.vertex(var38, var3 + 0.001, var50, var68, var24);
                var6.vertex(var38, var3 + 0.999, var50, var68, var22);
            }

            if (!var55 && !var64) {
                var6.vertex(var38, var3 + 0.999, var52, var68, var22);
                var6.vertex(var38, var3 + 0.001, var52, var68, var24);
                var6.vertex(var48, var3 + 0.001, var52, var18, var24);
                var6.vertex(var48, var3 + 0.999, var52, var18, var22);
            } else {
                var6.vertex(var38, var3 + 0.999, var52, var68, var22);
                var6.vertex(var38, var3 + 0.001, var52, var68, var24);
                var6.vertex(var46, var3 + 0.001, var52, var16, var24);
                var6.vertex(var46, var3 + 0.999, var52, var16, var22);
            }

            var6.vertex(var38, var3 + 0.999, var52, var28, var30);
            var6.vertex(var46, var3 + 0.999, var52, var28, var34);
            var6.vertex(var46, var3 + 0.999, var50, var26, var34);
            var6.vertex(var38, var3 + 0.999, var50, var26, var30);
            var6.vertex(var46, var3 + 0.001, var52, var26, var34);
            var6.vertex(var38, var3 + 0.001, var52, var26, var30);
            var6.vertex(var38, var3 + 0.001, var50, var28, var30);
            var6.vertex(var46, var3 + 0.001, var50, var28, var34);
        }

        if ((var57 || var64) && !var56) {
            if (!var55 && !var64) {
                var6.vertex(var46, var3 + 0.999, var52, var16, var22);
                var6.vertex(var46, var3 + 0.001, var52, var16, var24);
                var6.vertex(var40, var3 + 0.001, var52, var20, var24);
                var6.vertex(var40, var3 + 0.999, var52, var20, var22);
            } else {
                var6.vertex(var48, var3 + 0.999, var52, var18, var22);
                var6.vertex(var48, var3 + 0.001, var52, var18, var24);
                var6.vertex(var40, var3 + 0.001, var52, var20, var24);
                var6.vertex(var40, var3 + 0.999, var52, var20, var22);
            }

            if (!var54 && !var64) {
                var6.vertex(var40, var3 + 0.999, var50, var20, var22);
                var6.vertex(var40, var3 + 0.001, var50, var20, var24);
                var6.vertex(var46, var3 + 0.001, var50, var16, var24);
                var6.vertex(var46, var3 + 0.999, var50, var16, var22);
            } else {
                var6.vertex(var40, var3 + 0.999, var50, var20, var22);
                var6.vertex(var40, var3 + 0.001, var50, var20, var24);
                var6.vertex(var48, var3 + 0.001, var50, var18, var24);
                var6.vertex(var48, var3 + 0.999, var50, var18, var22);
            }

            var6.vertex(var48, var3 + 0.999, var52, var28, var36);
            var6.vertex(var40, var3 + 0.999, var52, var28, var30);
            var6.vertex(var40, var3 + 0.999, var50, var26, var30);
            var6.vertex(var48, var3 + 0.999, var50, var26, var36);
            var6.vertex(var40, var3 + 0.001, var52, var26, var32);
            var6.vertex(var48, var3 + 0.001, var52, var26, var36);
            var6.vertex(var48, var3 + 0.001, var50, var28, var36);
            var6.vertex(var40, var3 + 0.001, var50, var28, var32);
        } else if (!var57 && !var54 && !var55) {
            var6.vertex(var48, var3 + 0.999, var52, var16, var22);
            var6.vertex(var48, var3 + 0.001, var52, var16, var24);
            var6.vertex(var48, var3 + 0.001, var50, var18, var24);
            var6.vertex(var48, var3 + 0.999, var50, var18, var22);
        }

        if (!var54 && !var64) {
            if (!var57 && !var56) {
                var6.vertex(var48, var3 + 0.999, var50, var18, var22);
                var6.vertex(var48, var3 + 0.001, var50, var18, var24);
                var6.vertex(var46, var3 + 0.001, var50, var16, var24);
                var6.vertex(var46, var3 + 0.999, var50, var16, var22);
            }
        } else if (var54 && var55) {
            if (!var56) {
                var6.vertex(var46, var3 + 0.999, var42, var68, var22);
                var6.vertex(var46, var3 + 0.001, var42, var68, var24);
                var6.vertex(var46, var3 + 0.001, var44, var20, var24);
                var6.vertex(var46, var3 + 0.999, var44, var20, var22);
            } else {
                var6.vertex(var46, var3 + 0.999, var42, var68, var22);
                var6.vertex(var46, var3 + 0.001, var42, var68, var24);
                var6.vertex(var46, var3 + 0.001, var50, var16, var24);
                var6.vertex(var46, var3 + 0.999, var50, var16, var22);
                var6.vertex(var46, var3 + 0.999, var52, var18, var22);
                var6.vertex(var46, var3 + 0.001, var52, var18, var24);
                var6.vertex(var46, var3 + 0.001, var44, var20, var24);
                var6.vertex(var46, var3 + 0.999, var44, var20, var22);
            }

            if (!var57) {
                var6.vertex(var48, var3 + 0.999, var44, var20, var22);
                var6.vertex(var48, var3 + 0.001, var44, var20, var24);
                var6.vertex(var48, var3 + 0.001, var42, var68, var24);
                var6.vertex(var48, var3 + 0.999, var42, var68, var22);
            } else {
                var6.vertex(var48, var3 + 0.999, var50, var16, var22);
                var6.vertex(var48, var3 + 0.001, var50, var16, var24);
                var6.vertex(var48, var3 + 0.001, var42, var68, var24);
                var6.vertex(var48, var3 + 0.999, var42, var68, var22);
                var6.vertex(var48, var3 + 0.999, var44, var20, var22);
                var6.vertex(var48, var3 + 0.001, var44, var20, var24);
                var6.vertex(var48, var3 + 0.001, var52, var18, var24);
                var6.vertex(var48, var3 + 0.999, var52, var18, var22);
            }

            var6.vertex(var48, var3 + 0.999, var42, var28, var30);
            var6.vertex(var46, var3 + 0.999, var42, var26, var30);
            var6.vertex(var46, var3 + 0.999, var44, var26, var32);
            var6.vertex(var48, var3 + 0.999, var44, var28, var32);
            var6.vertex(var46, var3 + 0.001, var42, var26, var30);
            var6.vertex(var48, var3 + 0.001, var42, var28, var30);
            var6.vertex(var48, var3 + 0.001, var44, var28, var32);
            var6.vertex(var46, var3 + 0.001, var44, var26, var32);
        } else {
            if (!var56 && !var64) {
                var6.vertex(var46, var3 + 0.999, var42, var68, var22);
                var6.vertex(var46, var3 + 0.001, var42, var68, var24);
                var6.vertex(var46, var3 + 0.001, var52, var18, var24);
                var6.vertex(var46, var3 + 0.999, var52, var18, var22);
            } else {
                var6.vertex(var46, var3 + 0.999, var42, var68, var22);
                var6.vertex(var46, var3 + 0.001, var42, var68, var24);
                var6.vertex(var46, var3 + 0.001, var50, var16, var24);
                var6.vertex(var46, var3 + 0.999, var50, var16, var22);
            }

            if (!var57 && !var64) {
                var6.vertex(var48, var3 + 0.999, var52, var18, var22);
                var6.vertex(var48, var3 + 0.001, var52, var18, var24);
                var6.vertex(var48, var3 + 0.001, var42, var68, var24);
                var6.vertex(var48, var3 + 0.999, var42, var68, var22);
            } else {
                var6.vertex(var48, var3 + 0.999, var50, var16, var22);
                var6.vertex(var48, var3 + 0.001, var50, var16, var24);
                var6.vertex(var48, var3 + 0.001, var42, var68, var24);
                var6.vertex(var48, var3 + 0.999, var42, var68, var22);
            }

            var6.vertex(var48, var3 + 0.999, var42, var28, var30);
            var6.vertex(var46, var3 + 0.999, var42, var26, var30);
            var6.vertex(var46, var3 + 0.999, var50, var26, var34);
            var6.vertex(var48, var3 + 0.999, var50, var28, var34);
            var6.vertex(var46, var3 + 0.001, var42, var26, var30);
            var6.vertex(var48, var3 + 0.001, var42, var28, var30);
            var6.vertex(var48, var3 + 0.001, var50, var28, var34);
            var6.vertex(var46, var3 + 0.001, var50, var26, var34);
        }

        if ((var55 || var64) && !var54) {
            if (!var56 && !var64) {
                var6.vertex(var46, var3 + 0.999, var50, var16, var22);
                var6.vertex(var46, var3 + 0.001, var50, var16, var24);
                var6.vertex(var46, var3 + 0.001, var44, var20, var24);
                var6.vertex(var46, var3 + 0.999, var44, var20, var22);
            } else {
                var6.vertex(var46, var3 + 0.999, var52, var18, var22);
                var6.vertex(var46, var3 + 0.001, var52, var18, var24);
                var6.vertex(var46, var3 + 0.001, var44, var20, var24);
                var6.vertex(var46, var3 + 0.999, var44, var20, var22);
            }

            if (!var57 && !var64) {
                var6.vertex(var48, var3 + 0.999, var44, var20, var22);
                var6.vertex(var48, var3 + 0.001, var44, var20, var24);
                var6.vertex(var48, var3 + 0.001, var50, var16, var24);
                var6.vertex(var48, var3 + 0.999, var50, var16, var22);
            } else {
                var6.vertex(var48, var3 + 0.999, var44, var20, var22);
                var6.vertex(var48, var3 + 0.001, var44, var20, var24);
                var6.vertex(var48, var3 + 0.001, var52, var18, var24);
                var6.vertex(var48, var3 + 0.999, var52, var18, var22);
            }

            var6.vertex(var48, var3 + 0.999, var52, var28, var36);
            var6.vertex(var46, var3 + 0.999, var52, var26, var36);
            var6.vertex(var46, var3 + 0.999, var44, var26, var32);
            var6.vertex(var48, var3 + 0.999, var44, var28, var32);
            var6.vertex(var46, var3 + 0.001, var52, var26, var36);
            var6.vertex(var48, var3 + 0.001, var52, var28, var36);
            var6.vertex(var48, var3 + 0.001, var44, var28, var32);
            var6.vertex(var46, var3 + 0.001, var44, var26, var32);
        } else if (!var55 && !var57 && !var56) {
            var6.vertex(var46, var3 + 0.999, var52, var16, var22);
            var6.vertex(var46, var3 + 0.001, var52, var16, var24);
            var6.vertex(var48, var3 + 0.001, var52, var18, var24);
            var6.vertex(var48, var3 + 0.999, var52, var18, var22);
        }

        var6.vertex(var48, var3 + 0.999, var50, var28, var34);
        var6.vertex(var46, var3 + 0.999, var50, var26, var34);
        var6.vertex(var46, var3 + 0.999, var52, var26, var36);
        var6.vertex(var48, var3 + 0.999, var52, var28, var36);
        var6.vertex(var46, var3 + 0.001, var50, var26, var34);
        var6.vertex(var48, var3 + 0.001, var50, var28, var34);
        var6.vertex(var48, var3 + 0.001, var52, var28, var36);
        var6.vertex(var46, var3 + 0.001, var52, var26, var36);
        if (var64) {
            var6.vertex(var38, var3 + 0.999, var50, var16, var22);
            var6.vertex(var38, var3 + 0.001, var50, var16, var24);
            var6.vertex(var38, var3 + 0.001, var52, var18, var24);
            var6.vertex(var38, var3 + 0.999, var52, var18, var22);
            var6.vertex(var40, var3 + 0.999, var52, var16, var22);
            var6.vertex(var40, var3 + 0.001, var52, var16, var24);
            var6.vertex(var40, var3 + 0.001, var50, var18, var24);
            var6.vertex(var40, var3 + 0.999, var50, var18, var22);
            var6.vertex(var48, var3 + 0.999, var42, var18, var22);
            var6.vertex(var48, var3 + 0.001, var42, var18, var24);
            var6.vertex(var46, var3 + 0.001, var42, var16, var24);
            var6.vertex(var46, var3 + 0.999, var42, var16, var22);
            var6.vertex(var46, var3 + 0.999, var44, var16, var22);
            var6.vertex(var46, var3 + 0.001, var44, var16, var24);
            var6.vertex(var48, var3 + 0.001, var44, var18, var24);
            var6.vertex(var48, var3 + 0.999, var44, var18, var22);
        }

        return true;
    }

    public boolean tesselatePaneBlock(PaneBlock var1, int var2, int var3, int var4) {
        int var5 = this.world.getHeight();
        Tesselator var6 = Tesselator.INSTANCE;
        var6.brightness(var1.getLightColor(this.world, var2, var3, var4));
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

        var6.color(var8, var9, var10);
        Sprite var63;
        Sprite var64;
        if (this.hasForcedSprite()) {
            var63 = this.forcedSprite;
            var64 = this.forcedSprite;
        } else {
            int var65 = this.world.getBlockMetadata(var2, var3, var4);
            var63 = this.getSprite(var1, 0, var65);
            var64 = var1.getTopSprite();
        }

        double var66 = var63.getUMin();
        double var15 = var63.getU(8.0);
        double var17 = var63.getUMax();
        double var19 = var63.getVMin();
        double var21 = var63.getVMax();
        double var23 = var64.getU(7.0);
        double var25 = var64.getU(9.0);
        double var27 = var64.getVMin();
        double var29 = var64.getV(8.0);
        double var31 = var64.getVMax();
        double var33 = var2;
        double var35 = var2 + 0.5;
        double var37 = var2 + 1;
        double var39 = var4;
        double var41 = var4 + 0.5;
        double var43 = var4 + 1;
        double var45 = var2 + 0.5 - 0.0625;
        double var47 = var2 + 0.5 + 0.0625;
        double var49 = var4 + 0.5 - 0.0625;
        double var51 = var4 + 0.5 + 0.0625;
        boolean var53 = var1.shouldConnectTo(this.world.getBlock(var2, var3, var4 - 1));
        boolean var54 = var1.shouldConnectTo(this.world.getBlock(var2, var3, var4 + 1));
        boolean var55 = var1.shouldConnectTo(this.world.getBlock(var2 - 1, var3, var4));
        boolean var56 = var1.shouldConnectTo(this.world.getBlock(var2 + 1, var3, var4));
        boolean var57 = var1.shouldRenderFace(this.world, var2, var3 + 1, var4, 1);
        boolean var58 = var1.shouldRenderFace(this.world, var2, var3 - 1, var4, 0);
        double var59 = 0.01;
        double var61 = 0.005;
        if ((!var55 || !var56) && (var55 || var56 || var53 || var54)) {
            if (var55 && !var56) {
                var6.vertex(var33, var3 + 1, var41, var66, var19);
                var6.vertex(var33, var3 + 0, var41, var66, var21);
                var6.vertex(var35, var3 + 0, var41, var15, var21);
                var6.vertex(var35, var3 + 1, var41, var15, var19);
                var6.vertex(var35, var3 + 1, var41, var66, var19);
                var6.vertex(var35, var3 + 0, var41, var66, var21);
                var6.vertex(var33, var3 + 0, var41, var15, var21);
                var6.vertex(var33, var3 + 1, var41, var15, var19);
                if (!var54 && !var53) {
                    var6.vertex(var35, var3 + 1, var51, var23, var27);
                    var6.vertex(var35, var3 + 0, var51, var23, var31);
                    var6.vertex(var35, var3 + 0, var49, var25, var31);
                    var6.vertex(var35, var3 + 1, var49, var25, var27);
                    var6.vertex(var35, var3 + 1, var49, var23, var27);
                    var6.vertex(var35, var3 + 0, var49, var23, var31);
                    var6.vertex(var35, var3 + 0, var51, var25, var31);
                    var6.vertex(var35, var3 + 1, var51, var25, var27);
                }

                if (var57 || var3 < var5 - 1 && this.world.isAir(var2 - 1, var3 + 1, var4)) {
                    var6.vertex(var33, var3 + 1 + 0.01, var51, var25, var29);
                    var6.vertex(var35, var3 + 1 + 0.01, var51, var25, var31);
                    var6.vertex(var35, var3 + 1 + 0.01, var49, var23, var31);
                    var6.vertex(var33, var3 + 1 + 0.01, var49, var23, var29);
                    var6.vertex(var35, var3 + 1 + 0.01, var51, var25, var29);
                    var6.vertex(var33, var3 + 1 + 0.01, var51, var25, var31);
                    var6.vertex(var33, var3 + 1 + 0.01, var49, var23, var31);
                    var6.vertex(var35, var3 + 1 + 0.01, var49, var23, var29);
                }

                if (var58 || var3 > 1 && this.world.isAir(var2 - 1, var3 - 1, var4)) {
                    var6.vertex(var33, var3 - 0.01, var51, var25, var29);
                    var6.vertex(var35, var3 - 0.01, var51, var25, var31);
                    var6.vertex(var35, var3 - 0.01, var49, var23, var31);
                    var6.vertex(var33, var3 - 0.01, var49, var23, var29);
                    var6.vertex(var35, var3 - 0.01, var51, var25, var29);
                    var6.vertex(var33, var3 - 0.01, var51, var25, var31);
                    var6.vertex(var33, var3 - 0.01, var49, var23, var31);
                    var6.vertex(var35, var3 - 0.01, var49, var23, var29);
                }
            } else if (!var55 && var56) {
                var6.vertex(var35, var3 + 1, var41, var15, var19);
                var6.vertex(var35, var3 + 0, var41, var15, var21);
                var6.vertex(var37, var3 + 0, var41, var17, var21);
                var6.vertex(var37, var3 + 1, var41, var17, var19);
                var6.vertex(var37, var3 + 1, var41, var15, var19);
                var6.vertex(var37, var3 + 0, var41, var15, var21);
                var6.vertex(var35, var3 + 0, var41, var17, var21);
                var6.vertex(var35, var3 + 1, var41, var17, var19);
                if (!var54 && !var53) {
                    var6.vertex(var35, var3 + 1, var49, var23, var27);
                    var6.vertex(var35, var3 + 0, var49, var23, var31);
                    var6.vertex(var35, var3 + 0, var51, var25, var31);
                    var6.vertex(var35, var3 + 1, var51, var25, var27);
                    var6.vertex(var35, var3 + 1, var51, var23, var27);
                    var6.vertex(var35, var3 + 0, var51, var23, var31);
                    var6.vertex(var35, var3 + 0, var49, var25, var31);
                    var6.vertex(var35, var3 + 1, var49, var25, var27);
                }

                if (var57 || var3 < var5 - 1 && this.world.isAir(var2 + 1, var3 + 1, var4)) {
                    var6.vertex(var35, var3 + 1 + 0.01, var51, var25, var27);
                    var6.vertex(var37, var3 + 1 + 0.01, var51, var25, var29);
                    var6.vertex(var37, var3 + 1 + 0.01, var49, var23, var29);
                    var6.vertex(var35, var3 + 1 + 0.01, var49, var23, var27);
                    var6.vertex(var37, var3 + 1 + 0.01, var51, var25, var27);
                    var6.vertex(var35, var3 + 1 + 0.01, var51, var25, var29);
                    var6.vertex(var35, var3 + 1 + 0.01, var49, var23, var29);
                    var6.vertex(var37, var3 + 1 + 0.01, var49, var23, var27);
                }

                if (var58 || var3 > 1 && this.world.isAir(var2 + 1, var3 - 1, var4)) {
                    var6.vertex(var35, var3 - 0.01, var51, var25, var27);
                    var6.vertex(var37, var3 - 0.01, var51, var25, var29);
                    var6.vertex(var37, var3 - 0.01, var49, var23, var29);
                    var6.vertex(var35, var3 - 0.01, var49, var23, var27);
                    var6.vertex(var37, var3 - 0.01, var51, var25, var27);
                    var6.vertex(var35, var3 - 0.01, var51, var25, var29);
                    var6.vertex(var35, var3 - 0.01, var49, var23, var29);
                    var6.vertex(var37, var3 - 0.01, var49, var23, var27);
                }
            }
        } else {
            var6.vertex(var33, var3 + 1, var41, var66, var19);
            var6.vertex(var33, var3 + 0, var41, var66, var21);
            var6.vertex(var37, var3 + 0, var41, var17, var21);
            var6.vertex(var37, var3 + 1, var41, var17, var19);
            var6.vertex(var37, var3 + 1, var41, var66, var19);
            var6.vertex(var37, var3 + 0, var41, var66, var21);
            var6.vertex(var33, var3 + 0, var41, var17, var21);
            var6.vertex(var33, var3 + 1, var41, var17, var19);
            if (var57) {
                var6.vertex(var33, var3 + 1 + 0.01, var51, var25, var31);
                var6.vertex(var37, var3 + 1 + 0.01, var51, var25, var27);
                var6.vertex(var37, var3 + 1 + 0.01, var49, var23, var27);
                var6.vertex(var33, var3 + 1 + 0.01, var49, var23, var31);
                var6.vertex(var37, var3 + 1 + 0.01, var51, var25, var31);
                var6.vertex(var33, var3 + 1 + 0.01, var51, var25, var27);
                var6.vertex(var33, var3 + 1 + 0.01, var49, var23, var27);
                var6.vertex(var37, var3 + 1 + 0.01, var49, var23, var31);
            } else {
                if (var3 < var5 - 1 && this.world.isAir(var2 - 1, var3 + 1, var4)) {
                    var6.vertex(var33, var3 + 1 + 0.01, var51, var25, var29);
                    var6.vertex(var35, var3 + 1 + 0.01, var51, var25, var31);
                    var6.vertex(var35, var3 + 1 + 0.01, var49, var23, var31);
                    var6.vertex(var33, var3 + 1 + 0.01, var49, var23, var29);
                    var6.vertex(var35, var3 + 1 + 0.01, var51, var25, var29);
                    var6.vertex(var33, var3 + 1 + 0.01, var51, var25, var31);
                    var6.vertex(var33, var3 + 1 + 0.01, var49, var23, var31);
                    var6.vertex(var35, var3 + 1 + 0.01, var49, var23, var29);
                }

                if (var3 < var5 - 1 && this.world.isAir(var2 + 1, var3 + 1, var4)) {
                    var6.vertex(var35, var3 + 1 + 0.01, var51, var25, var27);
                    var6.vertex(var37, var3 + 1 + 0.01, var51, var25, var29);
                    var6.vertex(var37, var3 + 1 + 0.01, var49, var23, var29);
                    var6.vertex(var35, var3 + 1 + 0.01, var49, var23, var27);
                    var6.vertex(var37, var3 + 1 + 0.01, var51, var25, var27);
                    var6.vertex(var35, var3 + 1 + 0.01, var51, var25, var29);
                    var6.vertex(var35, var3 + 1 + 0.01, var49, var23, var29);
                    var6.vertex(var37, var3 + 1 + 0.01, var49, var23, var27);
                }
            }

            if (var58) {
                var6.vertex(var33, var3 - 0.01, var51, var25, var31);
                var6.vertex(var37, var3 - 0.01, var51, var25, var27);
                var6.vertex(var37, var3 - 0.01, var49, var23, var27);
                var6.vertex(var33, var3 - 0.01, var49, var23, var31);
                var6.vertex(var37, var3 - 0.01, var51, var25, var31);
                var6.vertex(var33, var3 - 0.01, var51, var25, var27);
                var6.vertex(var33, var3 - 0.01, var49, var23, var27);
                var6.vertex(var37, var3 - 0.01, var49, var23, var31);
            } else {
                if (var3 > 1 && this.world.isAir(var2 - 1, var3 - 1, var4)) {
                    var6.vertex(var33, var3 - 0.01, var51, var25, var29);
                    var6.vertex(var35, var3 - 0.01, var51, var25, var31);
                    var6.vertex(var35, var3 - 0.01, var49, var23, var31);
                    var6.vertex(var33, var3 - 0.01, var49, var23, var29);
                    var6.vertex(var35, var3 - 0.01, var51, var25, var29);
                    var6.vertex(var33, var3 - 0.01, var51, var25, var31);
                    var6.vertex(var33, var3 - 0.01, var49, var23, var31);
                    var6.vertex(var35, var3 - 0.01, var49, var23, var29);
                }

                if (var3 > 1 && this.world.isAir(var2 + 1, var3 - 1, var4)) {
                    var6.vertex(var35, var3 - 0.01, var51, var25, var27);
                    var6.vertex(var37, var3 - 0.01, var51, var25, var29);
                    var6.vertex(var37, var3 - 0.01, var49, var23, var29);
                    var6.vertex(var35, var3 - 0.01, var49, var23, var27);
                    var6.vertex(var37, var3 - 0.01, var51, var25, var27);
                    var6.vertex(var35, var3 - 0.01, var51, var25, var29);
                    var6.vertex(var35, var3 - 0.01, var49, var23, var29);
                    var6.vertex(var37, var3 - 0.01, var49, var23, var27);
                }
            }
        }

        if ((!var53 || !var54) && (var55 || var56 || var53 || var54)) {
            if (var53 && !var54) {
                var6.vertex(var35, var3 + 1, var39, var66, var19);
                var6.vertex(var35, var3 + 0, var39, var66, var21);
                var6.vertex(var35, var3 + 0, var41, var15, var21);
                var6.vertex(var35, var3 + 1, var41, var15, var19);
                var6.vertex(var35, var3 + 1, var41, var66, var19);
                var6.vertex(var35, var3 + 0, var41, var66, var21);
                var6.vertex(var35, var3 + 0, var39, var15, var21);
                var6.vertex(var35, var3 + 1, var39, var15, var19);
                if (!var56 && !var55) {
                    var6.vertex(var45, var3 + 1, var41, var23, var27);
                    var6.vertex(var45, var3 + 0, var41, var23, var31);
                    var6.vertex(var47, var3 + 0, var41, var25, var31);
                    var6.vertex(var47, var3 + 1, var41, var25, var27);
                    var6.vertex(var47, var3 + 1, var41, var23, var27);
                    var6.vertex(var47, var3 + 0, var41, var23, var31);
                    var6.vertex(var45, var3 + 0, var41, var25, var31);
                    var6.vertex(var45, var3 + 1, var41, var25, var27);
                }

                if (var57 || var3 < var5 - 1 && this.world.isAir(var2, var3 + 1, var4 - 1)) {
                    var6.vertex(var45, var3 + 1 + 0.005, var39, var25, var27);
                    var6.vertex(var45, var3 + 1 + 0.005, var41, var25, var29);
                    var6.vertex(var47, var3 + 1 + 0.005, var41, var23, var29);
                    var6.vertex(var47, var3 + 1 + 0.005, var39, var23, var27);
                    var6.vertex(var45, var3 + 1 + 0.005, var41, var25, var27);
                    var6.vertex(var45, var3 + 1 + 0.005, var39, var25, var29);
                    var6.vertex(var47, var3 + 1 + 0.005, var39, var23, var29);
                    var6.vertex(var47, var3 + 1 + 0.005, var41, var23, var27);
                }

                if (var58 || var3 > 1 && this.world.isAir(var2, var3 - 1, var4 - 1)) {
                    var6.vertex(var45, var3 - 0.005, var39, var25, var27);
                    var6.vertex(var45, var3 - 0.005, var41, var25, var29);
                    var6.vertex(var47, var3 - 0.005, var41, var23, var29);
                    var6.vertex(var47, var3 - 0.005, var39, var23, var27);
                    var6.vertex(var45, var3 - 0.005, var41, var25, var27);
                    var6.vertex(var45, var3 - 0.005, var39, var25, var29);
                    var6.vertex(var47, var3 - 0.005, var39, var23, var29);
                    var6.vertex(var47, var3 - 0.005, var41, var23, var27);
                }
            } else if (!var53 && var54) {
                var6.vertex(var35, var3 + 1, var41, var15, var19);
                var6.vertex(var35, var3 + 0, var41, var15, var21);
                var6.vertex(var35, var3 + 0, var43, var17, var21);
                var6.vertex(var35, var3 + 1, var43, var17, var19);
                var6.vertex(var35, var3 + 1, var43, var15, var19);
                var6.vertex(var35, var3 + 0, var43, var15, var21);
                var6.vertex(var35, var3 + 0, var41, var17, var21);
                var6.vertex(var35, var3 + 1, var41, var17, var19);
                if (!var56 && !var55) {
                    var6.vertex(var47, var3 + 1, var41, var23, var27);
                    var6.vertex(var47, var3 + 0, var41, var23, var31);
                    var6.vertex(var45, var3 + 0, var41, var25, var31);
                    var6.vertex(var45, var3 + 1, var41, var25, var27);
                    var6.vertex(var45, var3 + 1, var41, var23, var27);
                    var6.vertex(var45, var3 + 0, var41, var23, var31);
                    var6.vertex(var47, var3 + 0, var41, var25, var31);
                    var6.vertex(var47, var3 + 1, var41, var25, var27);
                }

                if (var57 || var3 < var5 - 1 && this.world.isAir(var2, var3 + 1, var4 + 1)) {
                    var6.vertex(var45, var3 + 1 + 0.005, var41, var23, var29);
                    var6.vertex(var45, var3 + 1 + 0.005, var43, var23, var31);
                    var6.vertex(var47, var3 + 1 + 0.005, var43, var25, var31);
                    var6.vertex(var47, var3 + 1 + 0.005, var41, var25, var29);
                    var6.vertex(var45, var3 + 1 + 0.005, var43, var23, var29);
                    var6.vertex(var45, var3 + 1 + 0.005, var41, var23, var31);
                    var6.vertex(var47, var3 + 1 + 0.005, var41, var25, var31);
                    var6.vertex(var47, var3 + 1 + 0.005, var43, var25, var29);
                }

                if (var58 || var3 > 1 && this.world.isAir(var2, var3 - 1, var4 + 1)) {
                    var6.vertex(var45, var3 - 0.005, var41, var23, var29);
                    var6.vertex(var45, var3 - 0.005, var43, var23, var31);
                    var6.vertex(var47, var3 - 0.005, var43, var25, var31);
                    var6.vertex(var47, var3 - 0.005, var41, var25, var29);
                    var6.vertex(var45, var3 - 0.005, var43, var23, var29);
                    var6.vertex(var45, var3 - 0.005, var41, var23, var31);
                    var6.vertex(var47, var3 - 0.005, var41, var25, var31);
                    var6.vertex(var47, var3 - 0.005, var43, var25, var29);
                }
            }
        } else {
            var6.vertex(var35, var3 + 1, var43, var66, var19);
            var6.vertex(var35, var3 + 0, var43, var66, var21);
            var6.vertex(var35, var3 + 0, var39, var17, var21);
            var6.vertex(var35, var3 + 1, var39, var17, var19);
            var6.vertex(var35, var3 + 1, var39, var66, var19);
            var6.vertex(var35, var3 + 0, var39, var66, var21);
            var6.vertex(var35, var3 + 0, var43, var17, var21);
            var6.vertex(var35, var3 + 1, var43, var17, var19);
            if (var57) {
                var6.vertex(var47, var3 + 1 + 0.005, var43, var25, var31);
                var6.vertex(var47, var3 + 1 + 0.005, var39, var25, var27);
                var6.vertex(var45, var3 + 1 + 0.005, var39, var23, var27);
                var6.vertex(var45, var3 + 1 + 0.005, var43, var23, var31);
                var6.vertex(var47, var3 + 1 + 0.005, var39, var25, var31);
                var6.vertex(var47, var3 + 1 + 0.005, var43, var25, var27);
                var6.vertex(var45, var3 + 1 + 0.005, var43, var23, var27);
                var6.vertex(var45, var3 + 1 + 0.005, var39, var23, var31);
            } else {
                if (var3 < var5 - 1 && this.world.isAir(var2, var3 + 1, var4 - 1)) {
                    var6.vertex(var45, var3 + 1 + 0.005, var39, var25, var27);
                    var6.vertex(var45, var3 + 1 + 0.005, var41, var25, var29);
                    var6.vertex(var47, var3 + 1 + 0.005, var41, var23, var29);
                    var6.vertex(var47, var3 + 1 + 0.005, var39, var23, var27);
                    var6.vertex(var45, var3 + 1 + 0.005, var41, var25, var27);
                    var6.vertex(var45, var3 + 1 + 0.005, var39, var25, var29);
                    var6.vertex(var47, var3 + 1 + 0.005, var39, var23, var29);
                    var6.vertex(var47, var3 + 1 + 0.005, var41, var23, var27);
                }

                if (var3 < var5 - 1 && this.world.isAir(var2, var3 + 1, var4 + 1)) {
                    var6.vertex(var45, var3 + 1 + 0.005, var41, var23, var29);
                    var6.vertex(var45, var3 + 1 + 0.005, var43, var23, var31);
                    var6.vertex(var47, var3 + 1 + 0.005, var43, var25, var31);
                    var6.vertex(var47, var3 + 1 + 0.005, var41, var25, var29);
                    var6.vertex(var45, var3 + 1 + 0.005, var43, var23, var29);
                    var6.vertex(var45, var3 + 1 + 0.005, var41, var23, var31);
                    var6.vertex(var47, var3 + 1 + 0.005, var41, var25, var31);
                    var6.vertex(var47, var3 + 1 + 0.005, var43, var25, var29);
                }
            }

            if (var58) {
                var6.vertex(var47, var3 - 0.005, var43, var25, var31);
                var6.vertex(var47, var3 - 0.005, var39, var25, var27);
                var6.vertex(var45, var3 - 0.005, var39, var23, var27);
                var6.vertex(var45, var3 - 0.005, var43, var23, var31);
                var6.vertex(var47, var3 - 0.005, var39, var25, var31);
                var6.vertex(var47, var3 - 0.005, var43, var25, var27);
                var6.vertex(var45, var3 - 0.005, var43, var23, var27);
                var6.vertex(var45, var3 - 0.005, var39, var23, var31);
            } else {
                if (var3 > 1 && this.world.isAir(var2, var3 - 1, var4 - 1)) {
                    var6.vertex(var45, var3 - 0.005, var39, var25, var27);
                    var6.vertex(var45, var3 - 0.005, var41, var25, var29);
                    var6.vertex(var47, var3 - 0.005, var41, var23, var29);
                    var6.vertex(var47, var3 - 0.005, var39, var23, var27);
                    var6.vertex(var45, var3 - 0.005, var41, var25, var27);
                    var6.vertex(var45, var3 - 0.005, var39, var25, var29);
                    var6.vertex(var47, var3 - 0.005, var39, var23, var29);
                    var6.vertex(var47, var3 - 0.005, var41, var23, var27);
                }

                if (var3 > 1 && this.world.isAir(var2, var3 - 1, var4 + 1)) {
                    var6.vertex(var45, var3 - 0.005, var41, var23, var29);
                    var6.vertex(var45, var3 - 0.005, var43, var23, var31);
                    var6.vertex(var47, var3 - 0.005, var43, var25, var31);
                    var6.vertex(var47, var3 - 0.005, var41, var25, var29);
                    var6.vertex(var45, var3 - 0.005, var43, var23, var29);
                    var6.vertex(var45, var3 - 0.005, var41, var23, var31);
                    var6.vertex(var47, var3 - 0.005, var41, var25, var31);
                    var6.vertex(var47, var3 - 0.005, var43, var25, var29);
                }
            }
        }

        return true;
    }

    public boolean tesselateCross(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        int var6 = var1.getColor(this.world, var2, var3, var4);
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

        var5.color(var7, var8, var9);
        double var18 = var2;
        double var19 = var3;
        double var14 = var4;
        if (var1 == Blocks.TALLGRASS) {
            long var16 = var2 * 3129871 ^ var4 * 116129781L ^ var3;
            var16 = var16 * var16 * 42317861L + var16 * 11L;
            var18 += ((float)(var16 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            var19 += ((float)(var16 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            var14 += ((float)(var16 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
        } else if (var1 == Blocks.RED_FLOWER || var1 == Blocks.YELLOW_FLOWER) {
            long var21 = var2 * 3129871 ^ var4 * 116129781L ^ var3;
            var21 = var21 * var21 * 42317861L + var21 * 11L;
            var18 += ((float)(var21 >> 16 & 15L) / 15.0F - 0.5) * 0.3;
            var14 += ((float)(var21 >> 24 & 15L) / 15.0F - 0.5) * 0.3;
        }

        Sprite var23 = this.getSprite(var1, 0, this.world.getBlockMetadata(var2, var3, var4));
        this.tesselateCross(var23, var18, var19, var14, 1.0F);
        return true;
    }

    public boolean tesselateDoublePlant(DoublePlantBlock var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        int var6 = var1.getColor(this.world, var2, var3, var4);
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

        var5.color(var7, var8, var9);
        long var58 = var2 * 3129871 ^ var4 * 116129781L;
        var58 = var58 * var58 * 42317861L + var58 * 11L;
        double var60 = var2;
        double var14 = var3;
        double var16 = var4;
        var60 += ((float)(var58 >> 16 & 15L) / 15.0F - 0.5) * 0.3;
        var16 += ((float)(var58 >> 24 & 15L) / 15.0F - 0.5) * 0.3;
        int var18 = this.world.getBlockMetadata(var2, var3, var4);
        int var19 = 0;
        boolean var20 = DoublePlantBlock.isBottomHalf(var18);
        if (var20) {
            if (this.world.getBlock(var2, var3 - 1, var4) != var1) {
                return false;
            }

            var19 = DoublePlantBlock.getVariant(this.world.getBlockMetadata(var2, var3 - 1, var4));
        } else {
            var19 = DoublePlantBlock.getVariant(var18);
        }

        Sprite var21 = var1.getSprite(var20, var19);
        this.tesselateCross(var21, var60, var14, var16, 1.0F);
        if (var20 && var19 == 0) {
            Sprite var22 = var1.sunflowerSprite[0];
            double var23 = Math.cos(var58 * 0.8) * Math.PI * 0.1;
            double var25 = Math.cos(var23);
            double var27 = Math.sin(var23);
            double var29 = var22.getUMin();
            double var31 = var22.getVMin();
            double var33 = var22.getUMax();
            double var35 = var22.getVMax();
            double var37 = 0.3;
            double var39 = -0.05;
            double var41 = 0.5 + 0.3 * var25 - 0.5 * var27;
            double var43 = 0.5 + 0.5 * var25 + 0.3 * var27;
            double var45 = 0.5 + 0.3 * var25 + 0.5 * var27;
            double var47 = 0.5 + -0.5 * var25 + 0.3 * var27;
            double var49 = 0.5 + -0.05 * var25 + 0.5 * var27;
            double var51 = 0.5 + -0.5 * var25 + -0.05 * var27;
            double var53 = 0.5 + -0.05 * var25 - 0.5 * var27;
            double var55 = 0.5 + 0.5 * var25 + -0.05 * var27;
            var5.vertex(var60 + var49, var14 + 1.0, var16 + var51, var29, var35);
            var5.vertex(var60 + var53, var14 + 1.0, var16 + var55, var33, var35);
            var5.vertex(var60 + var41, var14 + 0.0, var16 + var43, var33, var31);
            var5.vertex(var60 + var45, var14 + 0.0, var16 + var47, var29, var31);
            Sprite var57 = var1.sunflowerSprite[1];
            var29 = var57.getUMin();
            var31 = var57.getVMin();
            var33 = var57.getUMax();
            var35 = var57.getVMax();
            var5.vertex(var60 + var53, var14 + 1.0, var16 + var55, var29, var35);
            var5.vertex(var60 + var49, var14 + 1.0, var16 + var51, var33, var35);
            var5.vertex(var60 + var45, var14 + 0.0, var16 + var47, var33, var31);
            var5.vertex(var60 + var41, var14 + 0.0, var16 + var43, var29, var31);
        }

        return true;
    }

    public boolean tesselateStem(Block var1, int var2, int var3, int var4) {
        StemBlock var5 = (StemBlock)var1;
        Tesselator var6 = Tesselator.INSTANCE;
        var6.brightness(var5.getLightColor(this.world, var2, var3, var4));
        int var7 = var5.getColor(this.world, var2, var3, var4);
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

        var6.color(var8, var9, var10);
        var5.updateShape(this.world, var2, var3, var4);
        int var14 = var5.getConnectDirection(this.world, var2, var3, var4);
        if (var14 < 0) {
            this.tesselateStem(var5, this.world.getBlockMetadata(var2, var3, var4), this.maxY, var2, var3 - 0.0625F, var4);
        } else {
            this.tesselateStem(var5, this.world.getBlockMetadata(var2, var3, var4), 0.5, var2, var3 - 0.0625F, var4);
            this.tesselateConnectedStem(var5, this.world.getBlockMetadata(var2, var3, var4), var14, this.maxY, var2, var3 - 0.0625F, var4);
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

    public void tesselateTorch(Block var1, double var2, double var4, double var6, double var8, double var10, int var12) {
        Tesselator var13 = Tesselator.INSTANCE;
        Sprite var14 = this.getSprite(var1, 0, var12);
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

    public void tesselateStem(Block var1, int var2, double var3, double var5, double var7, double var9) {
        Tesselator var11 = Tesselator.INSTANCE;
        Sprite var12 = this.getSprite(var1, 0, var2);
        if (this.hasForcedSprite()) {
            var12 = this.forcedSprite;
        }

        double var13 = var12.getUMin();
        double var15 = var12.getVMin();
        double var17 = var12.getUMax();
        double var19 = var12.getV(var3 * 16.0);
        double var21 = var5 + 0.5 - 0.45F;
        double var23 = var5 + 0.5 + 0.45F;
        double var25 = var9 + 0.5 - 0.45F;
        double var27 = var9 + 0.5 + 0.45F;
        var11.vertex(var21, var7 + var3, var25, var13, var15);
        var11.vertex(var21, var7 + 0.0, var25, var13, var19);
        var11.vertex(var23, var7 + 0.0, var27, var17, var19);
        var11.vertex(var23, var7 + var3, var27, var17, var15);
        var11.vertex(var23, var7 + var3, var27, var17, var15);
        var11.vertex(var23, var7 + 0.0, var27, var17, var19);
        var11.vertex(var21, var7 + 0.0, var25, var13, var19);
        var11.vertex(var21, var7 + var3, var25, var13, var15);
        var11.vertex(var21, var7 + var3, var27, var13, var15);
        var11.vertex(var21, var7 + 0.0, var27, var13, var19);
        var11.vertex(var23, var7 + 0.0, var25, var17, var19);
        var11.vertex(var23, var7 + var3, var25, var17, var15);
        var11.vertex(var23, var7 + var3, var25, var17, var15);
        var11.vertex(var23, var7 + 0.0, var25, var17, var19);
        var11.vertex(var21, var7 + 0.0, var27, var13, var19);
        var11.vertex(var21, var7 + var3, var27, var13, var15);
    }

    public boolean tesselateLilyPad(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        Sprite var6 = this.getSprite(var1, 1);
        if (this.hasForcedSprite()) {
            var6 = this.forcedSprite;
        }

        float var7 = 0.015625F;
        double var8 = var6.getUMin();
        double var10 = var6.getVMin();
        double var12 = var6.getUMax();
        double var14 = var6.getVMax();
        long var16 = var2 * 3129871 ^ var4 * 116129781L ^ var3;
        var16 = var16 * var16 * 42317861L + var16 * 11L;
        int var18 = (int)(var16 >> 16 & 3L);
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        float var19 = var2 + 0.5F;
        float var20 = var4 + 0.5F;
        float var21 = (var18 & 1) * 0.5F * (1 - var18 / 2 % 2 * 2);
        float var22 = (var18 + 1 & 1) * 0.5F * (1 - (var18 + 1) / 2 % 2 * 2);
        var5.color(var1.getColor());
        var5.vertex(var19 + var21 - var22, var3 + var7, var20 + var21 + var22, var8, var10);
        var5.vertex(var19 + var21 + var22, var3 + var7, var20 - var21 + var22, var12, var10);
        var5.vertex(var19 - var21 + var22, var3 + var7, var20 - var21 - var22, var12, var14);
        var5.vertex(var19 - var21 - var22, var3 + var7, var20 + var21 - var22, var8, var14);
        var5.color((var1.getColor() & 16711422) >> 1);
        var5.vertex(var19 - var21 - var22, var3 + var7, var20 + var21 - var22, var8, var14);
        var5.vertex(var19 - var21 + var22, var3 + var7, var20 - var21 - var22, var12, var14);
        var5.vertex(var19 + var21 + var22, var3 + var7, var20 - var21 + var22, var12, var10);
        var5.vertex(var19 + var21 - var22, var3 + var7, var20 + var21 + var22, var8, var10);
        return true;
    }

    public void tesselateConnectedStem(StemBlock var1, int var2, int var3, double var4, double var6, double var8, double var10) {
        Tesselator var12 = Tesselator.INSTANCE;
        Sprite var13 = var1.getConnectedSprite();
        if (this.hasForcedSprite()) {
            var13 = this.forcedSprite;
        }

        double var14 = var13.getUMin();
        double var16 = var13.getVMin();
        double var18 = var13.getUMax();
        double var20 = var13.getVMax();
        double var22 = var6 + 0.5 - 0.5;
        double var24 = var6 + 0.5 + 0.5;
        double var26 = var10 + 0.5 - 0.5;
        double var28 = var10 + 0.5 + 0.5;
        double var30 = var6 + 0.5;
        double var32 = var10 + 0.5;
        if ((var3 + 1) / 2 % 2 == 1) {
            double var34 = var18;
            var18 = var14;
            var14 = var34;
        }

        if (var3 < 2) {
            var12.vertex(var22, var8 + var4, var32, var14, var16);
            var12.vertex(var22, var8 + 0.0, var32, var14, var20);
            var12.vertex(var24, var8 + 0.0, var32, var18, var20);
            var12.vertex(var24, var8 + var4, var32, var18, var16);
            var12.vertex(var24, var8 + var4, var32, var18, var16);
            var12.vertex(var24, var8 + 0.0, var32, var18, var20);
            var12.vertex(var22, var8 + 0.0, var32, var14, var20);
            var12.vertex(var22, var8 + var4, var32, var14, var16);
        } else {
            var12.vertex(var30, var8 + var4, var28, var14, var16);
            var12.vertex(var30, var8 + 0.0, var28, var14, var20);
            var12.vertex(var30, var8 + 0.0, var26, var18, var20);
            var12.vertex(var30, var8 + var4, var26, var18, var16);
            var12.vertex(var30, var8 + var4, var26, var18, var16);
            var12.vertex(var30, var8 + 0.0, var26, var18, var20);
            var12.vertex(var30, var8 + 0.0, var28, var14, var20);
            var12.vertex(var30, var8 + var4, var28, var14, var16);
        }
    }

    public void tesselatePlant(Block var1, int var2, double var3, double var5, double var7) {
        Tesselator var9 = Tesselator.INSTANCE;
        Sprite var10 = this.getSprite(var1, 0, var2);
        if (this.hasForcedSprite()) {
            var10 = this.forcedSprite;
        }

        double var11 = var10.getUMin();
        double var13 = var10.getVMin();
        double var15 = var10.getUMax();
        double var17 = var10.getVMax();
        double var19 = var3 + 0.5 - 0.25;
        double var21 = var3 + 0.5 + 0.25;
        double var23 = var7 + 0.5 - 0.5;
        double var25 = var7 + 0.5 + 0.5;
        var9.vertex(var19, var5 + 1.0, var23, var11, var13);
        var9.vertex(var19, var5 + 0.0, var23, var11, var17);
        var9.vertex(var19, var5 + 0.0, var25, var15, var17);
        var9.vertex(var19, var5 + 1.0, var25, var15, var13);
        var9.vertex(var19, var5 + 1.0, var25, var11, var13);
        var9.vertex(var19, var5 + 0.0, var25, var11, var17);
        var9.vertex(var19, var5 + 0.0, var23, var15, var17);
        var9.vertex(var19, var5 + 1.0, var23, var15, var13);
        var9.vertex(var21, var5 + 1.0, var25, var11, var13);
        var9.vertex(var21, var5 + 0.0, var25, var11, var17);
        var9.vertex(var21, var5 + 0.0, var23, var15, var17);
        var9.vertex(var21, var5 + 1.0, var23, var15, var13);
        var9.vertex(var21, var5 + 1.0, var23, var11, var13);
        var9.vertex(var21, var5 + 0.0, var23, var11, var17);
        var9.vertex(var21, var5 + 0.0, var25, var15, var17);
        var9.vertex(var21, var5 + 1.0, var25, var15, var13);
        var19 = var3 + 0.5 - 0.5;
        var21 = var3 + 0.5 + 0.5;
        var23 = var7 + 0.5 - 0.25;
        var25 = var7 + 0.5 + 0.25;
        var9.vertex(var19, var5 + 1.0, var23, var11, var13);
        var9.vertex(var19, var5 + 0.0, var23, var11, var17);
        var9.vertex(var21, var5 + 0.0, var23, var15, var17);
        var9.vertex(var21, var5 + 1.0, var23, var15, var13);
        var9.vertex(var21, var5 + 1.0, var23, var11, var13);
        var9.vertex(var21, var5 + 0.0, var23, var11, var17);
        var9.vertex(var19, var5 + 0.0, var23, var15, var17);
        var9.vertex(var19, var5 + 1.0, var23, var15, var13);
        var9.vertex(var21, var5 + 1.0, var25, var11, var13);
        var9.vertex(var21, var5 + 0.0, var25, var11, var17);
        var9.vertex(var19, var5 + 0.0, var25, var15, var17);
        var9.vertex(var19, var5 + 1.0, var25, var15, var13);
        var9.vertex(var19, var5 + 1.0, var25, var11, var13);
        var9.vertex(var19, var5 + 0.0, var25, var11, var17);
        var9.vertex(var21, var5 + 0.0, var25, var15, var17);
        var9.vertex(var21, var5 + 1.0, var25, var15, var13);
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
        Material var22 = var1.getMaterial();
        int var23 = this.world.getBlockMetadata(var2, var3, var4);
        double var24 = this.getLiquidHeight(var2, var3, var4, var22);
        double var26 = this.getLiquidHeight(var2, var3, var4 + 1, var22);
        double var28 = this.getLiquidHeight(var2 + 1, var3, var4 + 1, var22);
        double var30 = this.getLiquidHeight(var2 + 1, var3, var4, var22);
        double var32 = 0.001F;
        if (this.renderFaceAlways || var10) {
            var13 = true;
            Sprite var34 = this.getSprite(var1, 1, var23);
            float var35 = (float)LiquidBlock.getFlowAngle(this.world, var2, var3, var4, var22);
            if (var35 > -999.0F) {
                var34 = this.getSprite(var1, 2, var23);
            }

            var24 -= var32;
            var26 -= var32;
            var28 -= var32;
            var30 -= var32;
            double var36;
            double var38;
            double var40;
            double var42;
            double var44;
            double var46;
            double var48;
            double var50;
            if (var35 < -999.0F) {
                var36 = var34.getU(0.0);
                var44 = var34.getV(0.0);
                var38 = var36;
                var46 = var34.getV(16.0);
                var40 = var34.getU(16.0);
                var48 = var46;
                var42 = var40;
                var50 = var44;
            } else {
                float var52 = MathHelper.sin(var35) * 0.25F;
                float var53 = MathHelper.cos(var35) * 0.25F;
                float var54 = 8.0F;
                var36 = var34.getU(8.0F + (-var53 - var52) * 16.0F);
                var44 = var34.getV(8.0F + (-var53 + var52) * 16.0F);
                var38 = var34.getU(8.0F + (-var53 + var52) * 16.0F);
                var46 = var34.getV(8.0F + (var53 + var52) * 16.0F);
                var40 = var34.getU(8.0F + (var53 + var52) * 16.0F);
                var48 = var34.getV(8.0F + (var53 - var52) * 16.0F);
                var42 = var34.getU(8.0F + (var53 - var52) * 16.0F);
                var50 = var34.getV(8.0F + (-var53 - var52) * 16.0F);
            }

            var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
            var5.color(var15 * var7, var15 * var8, var15 * var9);
            var5.vertex(var2 + 0, var3 + var24, var4 + 0, var36, var44);
            var5.vertex(var2 + 0, var3 + var26, var4 + 1, var38, var46);
            var5.vertex(var2 + 1, var3 + var28, var4 + 1, var40, var48);
            var5.vertex(var2 + 1, var3 + var30, var4 + 0, var42, var50);
            var5.vertex(var2 + 0, var3 + var24, var4 + 0, var36, var44);
            var5.vertex(var2 + 1, var3 + var30, var4 + 0, var42, var50);
            var5.vertex(var2 + 1, var3 + var28, var4 + 1, var40, var48);
            var5.vertex(var2 + 0, var3 + var26, var4 + 1, var38, var46);
        }

        if (this.renderFaceAlways || var11) {
            var5.brightness(var1.getLightColor(this.world, var2, var3 - 1, var4));
            var5.color(var14, var14, var14);
            this.tesselateBottomFace(var1, var2, var3 + var32, var4, this.getSprite(var1, 0));
            var13 = true;
        }

        for (int var57 = 0; var57 < 4; var57++) {
            int var58 = var2;
            int var59 = var3;
            int var37 = var4;
            if (var57 == 0) {
                var37--;
            }

            if (var57 == 1) {
                var37++;
            }

            if (var57 == 2) {
                var58--;
            }

            if (var57 == 3) {
                var58++;
            }

            Sprite var60 = this.getSprite(var1, var57 + 2, var23);
            if (this.renderFaceAlways || var12[var57]) {
                double var39;
                double var41;
                double var43;
                double var45;
                double var47;
                double var49;
                if (var57 == 0) {
                    var39 = var24;
                    var41 = var30;
                    var43 = var2;
                    var47 = var2 + 1;
                    var45 = var4 + var32;
                    var49 = var4 + var32;
                } else if (var57 == 1) {
                    var39 = var28;
                    var41 = var26;
                    var43 = var2 + 1;
                    var47 = var2;
                    var45 = var4 + 1 - var32;
                    var49 = var4 + 1 - var32;
                } else if (var57 == 2) {
                    var39 = var26;
                    var41 = var24;
                    var43 = var2 + var32;
                    var47 = var2 + var32;
                    var45 = var4 + 1;
                    var49 = var4;
                } else {
                    var39 = var30;
                    var41 = var28;
                    var43 = var2 + 1 - var32;
                    var47 = var2 + 1 - var32;
                    var45 = var4;
                    var49 = var4 + 1;
                }

                var13 = true;
                float var51 = var60.getU(0.0);
                float var61 = var60.getU(8.0);
                float var62 = var60.getV((1.0 - var39) * 16.0 * 0.5);
                float var63 = var60.getV((1.0 - var41) * 16.0 * 0.5);
                float var55 = var60.getV(8.0);
                var5.brightness(var1.getLightColor(this.world, var58, var59, var37));
                float var56 = 1.0F;
                var56 *= var57 < 2 ? var16 : var17;
                var5.color(var15 * var56 * var7, var15 * var56 * var8, var15 * var56 * var9);
                var5.vertex(var43, var3 + var39, var45, var51, var62);
                var5.vertex(var47, var3 + var41, var49, var61, var63);
                var5.vertex(var47, var3 + 0, var49, var61, var55);
                var5.vertex(var43, var3 + 0, var45, var51, var55);
                var5.vertex(var43, var3 + 0, var45, var51, var55);
                var5.vertex(var47, var3 + 0, var49, var61, var55);
                var5.vertex(var47, var3 + var41, var49, var61, var63);
                var5.vertex(var43, var3 + var39, var45, var51, var62);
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
            if (this.world.getBlock(var8, var9 + 1, var10).getMaterial() == var4) {
                return 1.0F;
            }

            Material var11 = this.world.getBlock(var8, var9, var10).getMaterial();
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
        var11.color(var7, var7, var7);
        this.tesselateBottomFace(var1, -0.5, -0.5, -0.5, this.getSprite(var1, 0, var6));
        var11.color(var8, var8, var8);
        this.tesselateTopFace(var1, -0.5, -0.5, -0.5, this.getSprite(var1, 1, var6));
        var11.color(var9, var9, var9);
        this.tesselateNorthFace(var1, -0.5, -0.5, -0.5, this.getSprite(var1, 2, var6));
        var11.color(var9, var9, var9);
        this.tesselateSouthFace(var1, -0.5, -0.5, -0.5, this.getSprite(var1, 3, var6));
        var11.color(var10, var10, var10);
        this.tesselateWestFace(var1, -0.5, -0.5, -0.5, this.getSprite(var1, 4, var6));
        var11.color(var10, var10, var10);
        this.tesselateEastFace(var1, -0.5, -0.5, -0.5, this.getSprite(var1, 5, var6));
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

        if (!Minecraft.isAmbientOcclusionEnabled() || var1.getLight() != 0) {
            return this.tesselateWithoutAmbientOcclusion(var1, var2, var3, var4, var6, var7, var8);
        } else {
            return this.maxAmbientOcclusion
                ? this.tesselateWithMaxAmbientOcclusion(var1, var2, var3, var4, var6, var7, var8)
                : this.tesselateWithMinAmbientOcclusion(var1, var2, var3, var4, var6, var7, var8);
        }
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

    public boolean tesselateQuartz(Block var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlockMetadata(var2, var3, var4);
        if (var5 == 3) {
            this.northFaceRotation = 1;
            this.southFaceRotation = 1;
            this.topFaceRotation = 1;
            this.bottomFaceRotation = 1;
        } else if (var5 == 4) {
            this.westFaceRotation = 1;
            this.eastFaceRotation = 1;
        }

        boolean var6 = this.tesselateBlock(var1, var2, var3, var4);
        this.westFaceRotation = 0;
        this.northFaceRotation = 0;
        this.southFaceRotation = 0;
        this.eastFaceRotation = 0;
        this.topFaceRotation = 0;
        this.bottomFaceRotation = 0;
        return var6;
    }

    public boolean tesselateWithMinAmbientOcclusion(Block var1, int var2, int var3, int var4, float var5, float var6, float var7) {
        this.ambientOcclusion = true;
        boolean var8 = false;
        float var9 = 0.0F;
        float var10 = 0.0F;
        float var11 = 0.0F;
        float var12 = 0.0F;
        boolean var13 = true;
        int var14 = var1.getLightColor(this.world, var2, var3, var4);
        Tesselator var15 = Tesselator.INSTANCE;
        var15.brightness(983055);
        if (this.getTopSprite(var1).getName().equals("grass_top")) {
            var13 = false;
        } else if (this.hasForcedSprite()) {
            var13 = false;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3 - 1, var4, 0)) {
            if (this.minY <= 0.0) {
                var3--;
            }

            this.bottomWestEdgeLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4);
            this.bottomNorthEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 - 1);
            this.bottomSouthEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 + 1);
            this.bottomEastEdgeLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4);
            this.bottomWestEdgeAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLight();
            this.bottomNorthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLight();
            this.bottomSouthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLight();
            this.bottomEastEdgeAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLight();
            boolean var16 = this.world.getBlock(var2 + 1, var3 - 1, var4).isTranslucent();
            boolean var17 = this.world.getBlock(var2 - 1, var3 - 1, var4).isTranslucent();
            boolean var18 = this.world.getBlock(var2, var3 - 1, var4 + 1).isTranslucent();
            boolean var19 = this.world.getBlock(var2, var3 - 1, var4 - 1).isTranslucent();
            if (!var19 && !var17) {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.bottomWestEdgeAmbientOcclusionLight;
                this.bottomNorthWestVertexLightColor = this.bottomWestEdgeLightColor;
            } else {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4 - 1).getAmbientOcclusionLight();
                this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4 - 1);
            }

            if (!var18 && !var17) {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.bottomWestEdgeAmbientOcclusionLight;
                this.bottomSouthWestVertexLightColor = this.bottomWestEdgeLightColor;
            } else {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4 + 1).getAmbientOcclusionLight();
                this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4 + 1);
            }

            if (!var19 && !var16) {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.bottomEastEdgeAmbientOcclusionLight;
                this.bottomNorthEastVertexLightColor = this.bottomEastEdgeLightColor;
            } else {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4 - 1).getAmbientOcclusionLight();
                this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4 - 1);
            }

            if (!var18 && !var16) {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.bottomEastEdgeAmbientOcclusionLight;
                this.bottomSouthEastVertexLightColor = this.bottomEastEdgeLightColor;
            } else {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4 + 1).getAmbientOcclusionLight();
                this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4 + 1);
            }

            if (this.minY <= 0.0) {
                var3++;
            }

            int var20 = var14;
            if (this.minY <= 0.0 || !this.world.getBlock(var2, var3 - 1, var4).isSolidRender()) {
                var20 = var1.getLightColor(this.world, var2, var3 - 1, var4);
            }

            float var21 = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLight();
            var9 = (
                    this.bottomSouthWestVertexAmbientOcclusionLight
                        + this.bottomWestEdgeAmbientOcclusionLight
                        + this.bottomSouthEdgeAmbientOcclusionLight
                        + var21
                )
                / 4.0F;
            var12 = (
                    this.bottomSouthEdgeAmbientOcclusionLight
                        + var21
                        + this.bottomSouthEastVertexAmbientOcclusionLight
                        + this.bottomEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            var11 = (
                    var21
                        + this.bottomNorthEdgeAmbientOcclusionLight
                        + this.bottomEastEdgeAmbientOcclusionLight
                        + this.bottomNorthEastVertexAmbientOcclusionLight
                )
                / 4.0F;
            var10 = (
                    this.bottomWestEdgeAmbientOcclusionLight
                        + this.bottomNorthWestVertexAmbientOcclusionLight
                        + var21
                        + this.bottomNorthEdgeAmbientOcclusionLight
                )
                / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(
                this.bottomSouthWestVertexLightColor, this.bottomWestEdgeLightColor, this.bottomSouthEdgeLightColor, var20
            );
            this.vertex4Brightness = this.interpolateLightColor(
                this.bottomSouthEdgeLightColor, this.bottomSouthEastVertexLightColor, this.bottomEastEdgeLightColor, var20
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.bottomNorthEdgeLightColor, this.bottomEastEdgeLightColor, this.bottomNorthEastVertexLightColor, var20
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.bottomWestEdgeLightColor, this.bottomNorthWestVertexLightColor, this.bottomNorthEdgeLightColor, var20
            );
            if (var13) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var5 * 0.5F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var6 * 0.5F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var7 * 0.5F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.5F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.5F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.5F;
            }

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
            this.tesselateBottomFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 0));
            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3 + 1, var4, 1)) {
            if (this.maxY >= 1.0) {
                var3++;
            }

            this.topWestEdgeLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4);
            this.topEastEdgeLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4);
            this.topNorthEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 - 1);
            this.topSouthEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 + 1);
            this.topWestEdgeAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLight();
            this.topEastEdgeAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLight();
            this.topNorthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLight();
            this.topSouthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLight();
            boolean var47 = this.world.getBlock(var2 + 1, var3 + 1, var4).isTranslucent();
            boolean var52 = this.world.getBlock(var2 - 1, var3 + 1, var4).isTranslucent();
            boolean var57 = this.world.getBlock(var2, var3 + 1, var4 + 1).isTranslucent();
            boolean var62 = this.world.getBlock(var2, var3 + 1, var4 - 1).isTranslucent();
            if (!var62 && !var52) {
                this.topNorthWestVertexAmbientOcclusionLight = this.topWestEdgeAmbientOcclusionLight;
                this.topNorthWestVertexLightColor = this.topWestEdgeLightColor;
            } else {
                this.topNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4 - 1).getAmbientOcclusionLight();
                this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4 - 1);
            }

            if (!var62 && !var47) {
                this.topNorthEastVertexAmbientOcclusionLight = this.topEastEdgeAmbientOcclusionLight;
                this.topNorthEastVertexLightColor = this.topEastEdgeLightColor;
            } else {
                this.topNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4 - 1).getAmbientOcclusionLight();
                this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4 - 1);
            }

            if (!var57 && !var52) {
                this.topSouthWestVertexAmbientOcclusionLight = this.topWestEdgeAmbientOcclusionLight;
                this.topSouthWestVertexLightColor = this.topWestEdgeLightColor;
            } else {
                this.topSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4 + 1).getAmbientOcclusionLight();
                this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4 + 1);
            }

            if (!var57 && !var47) {
                this.topSouthEastVertexAmbientOcclusionLight = this.topEastEdgeAmbientOcclusionLight;
                this.topSouthEastVertexLightColor = this.topEastEdgeLightColor;
            } else {
                this.topSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4 + 1).getAmbientOcclusionLight();
                this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4 + 1);
            }

            if (this.maxY >= 1.0) {
                var3--;
            }

            int var67 = var14;
            if (this.maxY >= 1.0 || !this.world.getBlock(var2, var3 + 1, var4).isSolidRender()) {
                var67 = var1.getLightColor(this.world, var2, var3 + 1, var4);
            }

            float var72 = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLight();
            var12 = (this.topSouthWestVertexAmbientOcclusionLight + this.topWestEdgeAmbientOcclusionLight + this.topSouthEdgeAmbientOcclusionLight + var72)
                / 4.0F;
            var9 = (this.topSouthEdgeAmbientOcclusionLight + var72 + this.topSouthEastVertexAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight)
                / 4.0F;
            var10 = (var72 + this.topNorthEdgeAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight + this.topNorthEastVertexAmbientOcclusionLight)
                / 4.0F;
            var11 = (this.topWestEdgeAmbientOcclusionLight + this.topNorthWestVertexAmbientOcclusionLight + var72 + this.topNorthEdgeAmbientOcclusionLight)
                / 4.0F;
            this.vertex4Brightness = this.interpolateLightColor(
                this.topSouthWestVertexLightColor, this.topWestEdgeLightColor, this.topSouthEdgeLightColor, var67
            );
            this.vertex1Brightness = this.interpolateLightColor(
                this.topSouthEdgeLightColor, this.topSouthEastVertexLightColor, this.topEastEdgeLightColor, var67
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.topNorthEdgeLightColor, this.topEastEdgeLightColor, this.topNorthEastVertexLightColor, var67
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.topWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topNorthEdgeLightColor, var67
            );
            this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var5;
            this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var6;
            this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var7;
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
            this.tesselateTopFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 1));
            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 - 1, 2)) {
            if (this.minZ <= 0.0) {
                var4--;
            }

            this.northWestEdgeAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLight();
            this.bottomNorthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLight();
            this.topNorthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLight();
            this.northEastEdgeAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLight();
            this.northWestEdgeLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4);
            this.bottomNorthEdgeLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4);
            this.topNorthEdgeLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4);
            this.northEastEdgeLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4);
            boolean var48 = this.world.getBlock(var2 + 1, var3, var4 - 1).isTranslucent();
            boolean var53 = this.world.getBlock(var2 - 1, var3, var4 - 1).isTranslucent();
            boolean var58 = this.world.getBlock(var2, var3 + 1, var4 - 1).isTranslucent();
            boolean var63 = this.world.getBlock(var2, var3 - 1, var4 - 1).isTranslucent();
            if (!var53 && !var63) {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.bottomNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3 - 1, var4).getAmbientOcclusionLight();
                this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3 - 1, var4);
            }

            if (!var53 && !var58) {
                this.topNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.topNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.topNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3 + 1, var4).getAmbientOcclusionLight();
                this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3 + 1, var4);
            }

            if (!var48 && !var63) {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.bottomNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3 - 1, var4).getAmbientOcclusionLight();
                this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3 - 1, var4);
            }

            if (!var48 && !var58) {
                this.topNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.topNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.topNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3 + 1, var4).getAmbientOcclusionLight();
                this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3 + 1, var4);
            }

            if (this.minZ <= 0.0) {
                var4++;
            }

            int var68 = var14;
            if (this.minZ <= 0.0 || !this.world.getBlock(var2, var3, var4 - 1).isSolidRender()) {
                var68 = var1.getLightColor(this.world, var2, var3, var4 - 1);
            }

            float var73 = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLight();
            var9 = (this.northWestEdgeAmbientOcclusionLight + this.topNorthWestVertexAmbientOcclusionLight + var73 + this.topNorthEdgeAmbientOcclusionLight)
                / 4.0F;
            var10 = (var73 + this.topNorthEdgeAmbientOcclusionLight + this.northEastEdgeAmbientOcclusionLight + this.topNorthEastVertexAmbientOcclusionLight)
                / 4.0F;
            var11 = (
                    this.bottomNorthEdgeAmbientOcclusionLight
                        + var73
                        + this.bottomNorthEastVertexAmbientOcclusionLight
                        + this.northEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            var12 = (
                    this.bottomNorthWestVertexAmbientOcclusionLight
                        + this.northWestEdgeAmbientOcclusionLight
                        + this.bottomNorthEdgeAmbientOcclusionLight
                        + var73
                )
                / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(
                this.northWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topNorthEdgeLightColor, var68
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.topNorthEdgeLightColor, this.northEastEdgeLightColor, this.topNorthEastVertexLightColor, var68
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.bottomNorthEdgeLightColor, this.bottomNorthEastVertexLightColor, this.northEastEdgeLightColor, var68
            );
            this.vertex4Brightness = this.interpolateLightColor(
                this.bottomNorthWestVertexLightColor, this.northWestEdgeLightColor, this.bottomNorthEdgeLightColor, var68
            );
            if (var13) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var5 * 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var6 * 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var7 * 0.8F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.8F;
            }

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
            Sprite var22 = this.getSprite(var1, this.world, var2, var3, var4, 2);
            this.tesselateNorthFace(var1, var2, var3, var4, var22);
            if (fancyGraphics && var22.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateNorthFace(var1, var2, var3, var4, GrassBlock.getSideOverlaySprite());
            }

            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 + 1, 3)) {
            if (this.maxZ >= 1.0) {
                var4++;
            }

            this.southWestEdgeAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLight();
            this.southEastEdgeAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLight();
            this.bottomSouthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLight();
            this.topSouthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLight();
            this.southWestEdgeLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4);
            this.southEastEdgeLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4);
            this.bottomSouthEdgeLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4);
            this.topSouthEdgeLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4);
            boolean var49 = this.world.getBlock(var2 + 1, var3, var4 + 1).isTranslucent();
            boolean var54 = this.world.getBlock(var2 - 1, var3, var4 + 1).isTranslucent();
            boolean var59 = this.world.getBlock(var2, var3 + 1, var4 + 1).isTranslucent();
            boolean var64 = this.world.getBlock(var2, var3 - 1, var4 + 1).isTranslucent();
            if (!var54 && !var64) {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.bottomSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3 - 1, var4).getAmbientOcclusionLight();
                this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3 - 1, var4);
            }

            if (!var54 && !var59) {
                this.topSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.topSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.topSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3 + 1, var4).getAmbientOcclusionLight();
                this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3 + 1, var4);
            }

            if (!var49 && !var64) {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.bottomSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3 - 1, var4).getAmbientOcclusionLight();
                this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3 - 1, var4);
            }

            if (!var49 && !var59) {
                this.topSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.topSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.topSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3 + 1, var4).getAmbientOcclusionLight();
                this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3 + 1, var4);
            }

            if (this.maxZ >= 1.0) {
                var4--;
            }

            int var69 = var14;
            if (this.maxZ >= 1.0 || !this.world.getBlock(var2, var3, var4 + 1).isSolidRender()) {
                var69 = var1.getLightColor(this.world, var2, var3, var4 + 1);
            }

            float var74 = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLight();
            var9 = (this.southWestEdgeAmbientOcclusionLight + this.topSouthWestVertexAmbientOcclusionLight + var74 + this.topSouthEdgeAmbientOcclusionLight)
                / 4.0F;
            var12 = (var74 + this.topSouthEdgeAmbientOcclusionLight + this.southEastEdgeAmbientOcclusionLight + this.topSouthEastVertexAmbientOcclusionLight)
                / 4.0F;
            var11 = (
                    this.bottomSouthEdgeAmbientOcclusionLight
                        + var74
                        + this.bottomSouthEastVertexAmbientOcclusionLight
                        + this.southEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            var10 = (
                    this.bottomSouthWestVertexAmbientOcclusionLight
                        + this.southWestEdgeAmbientOcclusionLight
                        + this.bottomSouthEdgeAmbientOcclusionLight
                        + var74
                )
                / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(
                this.southWestEdgeLightColor, this.topSouthWestVertexLightColor, this.topSouthEdgeLightColor, var69
            );
            this.vertex4Brightness = this.interpolateLightColor(
                this.topSouthEdgeLightColor, this.southEastEdgeLightColor, this.topSouthEastVertexLightColor, var69
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.bottomSouthEdgeLightColor, this.bottomSouthEastVertexLightColor, this.southEastEdgeLightColor, var69
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.bottomSouthWestVertexLightColor, this.southWestEdgeLightColor, this.bottomSouthEdgeLightColor, var69
            );
            if (var13) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var5 * 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var6 * 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var7 * 0.8F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.8F;
            }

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
            Sprite var77 = this.getSprite(var1, this.world, var2, var3, var4, 3);
            this.tesselateSouthFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 3));
            if (fancyGraphics && var77.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateSouthFace(var1, var2, var3, var4, GrassBlock.getSideOverlaySprite());
            }

            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 - 1, var3, var4, 4)) {
            if (this.minX <= 0.0) {
                var2--;
            }

            this.bottomWestEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLight();
            this.northWestEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLight();
            this.southWestEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLight();
            this.topWestEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLight();
            this.bottomWestEdgeLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4);
            this.northWestEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 - 1);
            this.southWestEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 + 1);
            this.topWestEdgeLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4);
            boolean var50 = this.world.getBlock(var2 - 1, var3 + 1, var4).isTranslucent();
            boolean var55 = this.world.getBlock(var2 - 1, var3 - 1, var4).isTranslucent();
            boolean var60 = this.world.getBlock(var2 - 1, var3, var4 - 1).isTranslucent();
            boolean var65 = this.world.getBlock(var2 - 1, var3, var4 + 1).isTranslucent();
            if (!var60 && !var55) {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.bottomNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4 - 1).getAmbientOcclusionLight();
                this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4 - 1);
            }

            if (!var65 && !var55) {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.bottomSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4 + 1).getAmbientOcclusionLight();
                this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4 + 1);
            }

            if (!var60 && !var50) {
                this.topNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.topNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.topNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4 - 1).getAmbientOcclusionLight();
                this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4 - 1);
            }

            if (!var65 && !var50) {
                this.topSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.topSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.topSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4 + 1).getAmbientOcclusionLight();
                this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4 + 1);
            }

            if (this.minX <= 0.0) {
                var2++;
            }

            int var70 = var14;
            if (this.minX <= 0.0 || !this.world.getBlock(var2 - 1, var3, var4).isSolidRender()) {
                var70 = var1.getLightColor(this.world, var2 - 1, var3, var4);
            }

            float var75 = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLight();
            var12 = (
                    this.bottomWestEdgeAmbientOcclusionLight
                        + this.bottomSouthWestVertexAmbientOcclusionLight
                        + var75
                        + this.southWestEdgeAmbientOcclusionLight
                )
                / 4.0F;
            var9 = (var75 + this.southWestEdgeAmbientOcclusionLight + this.topWestEdgeAmbientOcclusionLight + this.topSouthWestVertexAmbientOcclusionLight)
                / 4.0F;
            var10 = (this.northWestEdgeAmbientOcclusionLight + var75 + this.topNorthWestVertexAmbientOcclusionLight + this.topWestEdgeAmbientOcclusionLight)
                / 4.0F;
            var11 = (
                    this.bottomNorthWestVertexAmbientOcclusionLight
                        + this.bottomWestEdgeAmbientOcclusionLight
                        + this.northWestEdgeAmbientOcclusionLight
                        + var75
                )
                / 4.0F;
            this.vertex4Brightness = this.interpolateLightColor(
                this.bottomWestEdgeLightColor, this.bottomSouthWestVertexLightColor, this.southWestEdgeLightColor, var70
            );
            this.vertex1Brightness = this.interpolateLightColor(
                this.southWestEdgeLightColor, this.topWestEdgeLightColor, this.topSouthWestVertexLightColor, var70
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.northWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topWestEdgeLightColor, var70
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.bottomNorthWestVertexLightColor, this.bottomWestEdgeLightColor, this.northWestEdgeLightColor, var70
            );
            if (var13) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var5 * 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var6 * 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var7 * 0.6F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.6F;
            }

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
            Sprite var78 = this.getSprite(var1, this.world, var2, var3, var4, 4);
            this.tesselateWestFace(var1, var2, var3, var4, var78);
            if (fancyGraphics && var78.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateWestFace(var1, var2, var3, var4, GrassBlock.getSideOverlaySprite());
            }

            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 + 1, var3, var4, 5)) {
            if (this.maxX >= 1.0) {
                var2++;
            }

            this.bottomEastEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLight();
            this.northEastEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLight();
            this.southEastEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLight();
            this.topEastEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLight();
            this.bottomEastEdgeLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4);
            this.northEastEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 - 1);
            this.southEastEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 + 1);
            this.topEastEdgeLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4);
            boolean var51 = this.world.getBlock(var2 + 1, var3 + 1, var4).isTranslucent();
            boolean var56 = this.world.getBlock(var2 + 1, var3 - 1, var4).isTranslucent();
            boolean var61 = this.world.getBlock(var2 + 1, var3, var4 + 1).isTranslucent();
            boolean var66 = this.world.getBlock(var2 + 1, var3, var4 - 1).isTranslucent();
            if (!var56 && !var66) {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.bottomNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4 - 1).getAmbientOcclusionLight();
                this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4 - 1);
            }

            if (!var56 && !var61) {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.bottomSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4 + 1).getAmbientOcclusionLight();
                this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4 + 1);
            }

            if (!var51 && !var66) {
                this.topNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.topNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.topNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4 - 1).getAmbientOcclusionLight();
                this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4 - 1);
            }

            if (!var51 && !var61) {
                this.topSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.topSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.topSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4 + 1).getAmbientOcclusionLight();
                this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4 + 1);
            }

            if (this.maxX >= 1.0) {
                var2--;
            }

            int var71 = var14;
            if (this.maxX >= 1.0 || !this.world.getBlock(var2 + 1, var3, var4).isSolidRender()) {
                var71 = var1.getLightColor(this.world, var2 + 1, var3, var4);
            }

            float var76 = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLight();
            var9 = (
                    this.bottomEastEdgeAmbientOcclusionLight
                        + this.bottomSouthEastVertexAmbientOcclusionLight
                        + var76
                        + this.southEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            var10 = (
                    this.bottomNorthEastVertexAmbientOcclusionLight
                        + this.bottomEastEdgeAmbientOcclusionLight
                        + this.northEastEdgeAmbientOcclusionLight
                        + var76
                )
                / 4.0F;
            var11 = (this.northEastEdgeAmbientOcclusionLight + var76 + this.topNorthEastVertexAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight)
                / 4.0F;
            var12 = (var76 + this.southEastEdgeAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight + this.topSouthEastVertexAmbientOcclusionLight)
                / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(
                this.bottomEastEdgeLightColor, this.bottomSouthEastVertexLightColor, this.southEastEdgeLightColor, var71
            );
            this.vertex4Brightness = this.interpolateLightColor(
                this.southEastEdgeLightColor, this.topEastEdgeLightColor, this.topSouthEastVertexLightColor, var71
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.northEastEdgeLightColor, this.topNorthEastVertexLightColor, this.topEastEdgeLightColor, var71
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.bottomNorthEastVertexLightColor, this.bottomEastEdgeLightColor, this.northEastEdgeLightColor, var71
            );
            if (var13) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var5 * 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var6 * 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var7 * 0.6F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.6F;
            }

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
            Sprite var79 = this.getSprite(var1, this.world, var2, var3, var4, 5);
            this.tesselateEastFace(var1, var2, var3, var4, var79);
            if (fancyGraphics && var79.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateEastFace(var1, var2, var3, var4, GrassBlock.getSideOverlaySprite());
            }

            var8 = true;
        }

        this.ambientOcclusion = false;
        return var8;
    }

    public boolean tesselateWithMaxAmbientOcclusion(Block var1, int var2, int var3, int var4, float var5, float var6, float var7) {
        this.ambientOcclusion = true;
        boolean var8 = false;
        float var9 = 0.0F;
        float var10 = 0.0F;
        float var11 = 0.0F;
        float var12 = 0.0F;
        boolean var13 = true;
        int var14 = var1.getLightColor(this.world, var2, var3, var4);
        Tesselator var15 = Tesselator.INSTANCE;
        var15.brightness(983055);
        if (this.getTopSprite(var1).getName().equals("grass_top")) {
            var13 = false;
        } else if (this.hasForcedSprite()) {
            var13 = false;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3 - 1, var4, 0)) {
            if (this.minY <= 0.0) {
                var3--;
            }

            this.bottomWestEdgeLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4);
            this.bottomNorthEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 - 1);
            this.bottomSouthEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 + 1);
            this.bottomEastEdgeLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4);
            this.bottomWestEdgeAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLight();
            this.bottomNorthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLight();
            this.bottomSouthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLight();
            this.bottomEastEdgeAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLight();
            boolean var16 = this.world.getBlock(var2 + 1, var3 - 1, var4).isTranslucent();
            boolean var17 = this.world.getBlock(var2 - 1, var3 - 1, var4).isTranslucent();
            boolean var18 = this.world.getBlock(var2, var3 - 1, var4 + 1).isTranslucent();
            boolean var19 = this.world.getBlock(var2, var3 - 1, var4 - 1).isTranslucent();
            if (!var19 && !var17) {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.bottomWestEdgeAmbientOcclusionLight;
                this.bottomNorthWestVertexLightColor = this.bottomWestEdgeLightColor;
            } else {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4 - 1).getAmbientOcclusionLight();
                this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4 - 1);
            }

            if (!var18 && !var17) {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.bottomWestEdgeAmbientOcclusionLight;
                this.bottomSouthWestVertexLightColor = this.bottomWestEdgeLightColor;
            } else {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4 + 1).getAmbientOcclusionLight();
                this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4 + 1);
            }

            if (!var19 && !var16) {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.bottomEastEdgeAmbientOcclusionLight;
                this.bottomNorthEastVertexLightColor = this.bottomEastEdgeLightColor;
            } else {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4 - 1).getAmbientOcclusionLight();
                this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4 - 1);
            }

            if (!var18 && !var16) {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.bottomEastEdgeAmbientOcclusionLight;
                this.bottomSouthEastVertexLightColor = this.bottomEastEdgeLightColor;
            } else {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4 + 1).getAmbientOcclusionLight();
                this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4 + 1);
            }

            if (this.minY <= 0.0) {
                var3++;
            }

            int var20 = var14;
            if (this.minY <= 0.0 || !this.world.getBlock(var2, var3 - 1, var4).isSolidRender()) {
                var20 = var1.getLightColor(this.world, var2, var3 - 1, var4);
            }

            float var21 = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLight();
            var9 = (
                    this.bottomSouthWestVertexAmbientOcclusionLight
                        + this.bottomWestEdgeAmbientOcclusionLight
                        + this.bottomSouthEdgeAmbientOcclusionLight
                        + var21
                )
                / 4.0F;
            var12 = (
                    this.bottomSouthEdgeAmbientOcclusionLight
                        + var21
                        + this.bottomSouthEastVertexAmbientOcclusionLight
                        + this.bottomEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            var11 = (
                    var21
                        + this.bottomNorthEdgeAmbientOcclusionLight
                        + this.bottomEastEdgeAmbientOcclusionLight
                        + this.bottomNorthEastVertexAmbientOcclusionLight
                )
                / 4.0F;
            var10 = (
                    this.bottomWestEdgeAmbientOcclusionLight
                        + this.bottomNorthWestVertexAmbientOcclusionLight
                        + var21
                        + this.bottomNorthEdgeAmbientOcclusionLight
                )
                / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(
                this.bottomSouthWestVertexLightColor, this.bottomWestEdgeLightColor, this.bottomSouthEdgeLightColor, var20
            );
            this.vertex4Brightness = this.interpolateLightColor(
                this.bottomSouthEdgeLightColor, this.bottomSouthEastVertexLightColor, this.bottomEastEdgeLightColor, var20
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.bottomNorthEdgeLightColor, this.bottomEastEdgeLightColor, this.bottomNorthEastVertexLightColor, var20
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.bottomWestEdgeLightColor, this.bottomNorthWestVertexLightColor, this.bottomNorthEdgeLightColor, var20
            );
            if (var13) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var5 * 0.5F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var6 * 0.5F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var7 * 0.5F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.5F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.5F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.5F;
            }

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
            this.tesselateBottomFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 0));
            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3 + 1, var4, 1)) {
            if (this.maxY >= 1.0) {
                var3++;
            }

            this.topWestEdgeLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4);
            this.topEastEdgeLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4);
            this.topNorthEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 - 1);
            this.topSouthEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 + 1);
            this.topWestEdgeAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLight();
            this.topEastEdgeAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLight();
            this.topNorthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLight();
            this.topSouthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLight();
            boolean var54 = this.world.getBlock(var2 + 1, var3 + 1, var4).isTranslucent();
            boolean var59 = this.world.getBlock(var2 - 1, var3 + 1, var4).isTranslucent();
            boolean var64 = this.world.getBlock(var2, var3 + 1, var4 + 1).isTranslucent();
            boolean var69 = this.world.getBlock(var2, var3 + 1, var4 - 1).isTranslucent();
            if (!var69 && !var59) {
                this.topNorthWestVertexAmbientOcclusionLight = this.topWestEdgeAmbientOcclusionLight;
                this.topNorthWestVertexLightColor = this.topWestEdgeLightColor;
            } else {
                this.topNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4 - 1).getAmbientOcclusionLight();
                this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4 - 1);
            }

            if (!var69 && !var54) {
                this.topNorthEastVertexAmbientOcclusionLight = this.topEastEdgeAmbientOcclusionLight;
                this.topNorthEastVertexLightColor = this.topEastEdgeLightColor;
            } else {
                this.topNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4 - 1).getAmbientOcclusionLight();
                this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4 - 1);
            }

            if (!var64 && !var59) {
                this.topSouthWestVertexAmbientOcclusionLight = this.topWestEdgeAmbientOcclusionLight;
                this.topSouthWestVertexLightColor = this.topWestEdgeLightColor;
            } else {
                this.topSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4 + 1).getAmbientOcclusionLight();
                this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4 + 1);
            }

            if (!var64 && !var54) {
                this.topSouthEastVertexAmbientOcclusionLight = this.topEastEdgeAmbientOcclusionLight;
                this.topSouthEastVertexLightColor = this.topEastEdgeLightColor;
            } else {
                this.topSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4 + 1).getAmbientOcclusionLight();
                this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4 + 1);
            }

            if (this.maxY >= 1.0) {
                var3--;
            }

            int var74 = var14;
            if (this.maxY >= 1.0 || !this.world.getBlock(var2, var3 + 1, var4).isSolidRender()) {
                var74 = var1.getLightColor(this.world, var2, var3 + 1, var4);
            }

            float var79 = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLight();
            var12 = (this.topSouthWestVertexAmbientOcclusionLight + this.topWestEdgeAmbientOcclusionLight + this.topSouthEdgeAmbientOcclusionLight + var79)
                / 4.0F;
            var9 = (this.topSouthEdgeAmbientOcclusionLight + var79 + this.topSouthEastVertexAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight)
                / 4.0F;
            var10 = (var79 + this.topNorthEdgeAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight + this.topNorthEastVertexAmbientOcclusionLight)
                / 4.0F;
            var11 = (this.topWestEdgeAmbientOcclusionLight + this.topNorthWestVertexAmbientOcclusionLight + var79 + this.topNorthEdgeAmbientOcclusionLight)
                / 4.0F;
            this.vertex4Brightness = this.interpolateLightColor(
                this.topSouthWestVertexLightColor, this.topWestEdgeLightColor, this.topSouthEdgeLightColor, var74
            );
            this.vertex1Brightness = this.interpolateLightColor(
                this.topSouthEdgeLightColor, this.topSouthEastVertexLightColor, this.topEastEdgeLightColor, var74
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.topNorthEdgeLightColor, this.topEastEdgeLightColor, this.topNorthEastVertexLightColor, var74
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.topWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topNorthEdgeLightColor, var74
            );
            this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var5;
            this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var6;
            this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var7;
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
            this.tesselateTopFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 1));
            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 - 1, 2)) {
            if (this.minZ <= 0.0) {
                var4--;
            }

            this.northWestEdgeAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLight();
            this.bottomNorthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLight();
            this.topNorthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLight();
            this.northEastEdgeAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLight();
            this.northWestEdgeLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4);
            this.bottomNorthEdgeLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4);
            this.topNorthEdgeLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4);
            this.northEastEdgeLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4);
            boolean var55 = this.world.getBlock(var2 + 1, var3, var4 - 1).isTranslucent();
            boolean var60 = this.world.getBlock(var2 - 1, var3, var4 - 1).isTranslucent();
            boolean var65 = this.world.getBlock(var2, var3 + 1, var4 - 1).isTranslucent();
            boolean var70 = this.world.getBlock(var2, var3 - 1, var4 - 1).isTranslucent();
            if (!var60 && !var70) {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.bottomNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3 - 1, var4).getAmbientOcclusionLight();
                this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3 - 1, var4);
            }

            if (!var60 && !var65) {
                this.topNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.topNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.topNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3 + 1, var4).getAmbientOcclusionLight();
                this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3 + 1, var4);
            }

            if (!var55 && !var70) {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.bottomNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3 - 1, var4).getAmbientOcclusionLight();
                this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3 - 1, var4);
            }

            if (!var55 && !var65) {
                this.topNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.topNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.topNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3 + 1, var4).getAmbientOcclusionLight();
                this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3 + 1, var4);
            }

            if (this.minZ <= 0.0) {
                var4++;
            }

            int var75 = var14;
            if (this.minZ <= 0.0 || !this.world.getBlock(var2, var3, var4 - 1).isSolidRender()) {
                var75 = var1.getLightColor(this.world, var2, var3, var4 - 1);
            }

            float var80 = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLight();
            float var22 = (
                    this.northWestEdgeAmbientOcclusionLight + this.topNorthWestVertexAmbientOcclusionLight + var80 + this.topNorthEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var23 = (
                    var80 + this.topNorthEdgeAmbientOcclusionLight + this.northEastEdgeAmbientOcclusionLight + this.topNorthEastVertexAmbientOcclusionLight
                )
                / 4.0F;
            float var24 = (
                    this.bottomNorthEdgeAmbientOcclusionLight
                        + var80
                        + this.bottomNorthEastVertexAmbientOcclusionLight
                        + this.northEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var25 = (
                    this.bottomNorthWestVertexAmbientOcclusionLight
                        + this.northWestEdgeAmbientOcclusionLight
                        + this.bottomNorthEdgeAmbientOcclusionLight
                        + var80
                )
                / 4.0F;
            var9 = (float)(
                var22 * this.maxY * (1.0 - this.minX)
                    + var23 * this.maxY * this.minX
                    + var24 * (1.0 - this.maxY) * this.minX
                    + var25 * (1.0 - this.maxY) * (1.0 - this.minX)
            );
            var10 = (float)(
                var22 * this.maxY * (1.0 - this.maxX)
                    + var23 * this.maxY * this.maxX
                    + var24 * (1.0 - this.maxY) * this.maxX
                    + var25 * (1.0 - this.maxY) * (1.0 - this.maxX)
            );
            var11 = (float)(
                var22 * this.minY * (1.0 - this.maxX)
                    + var23 * this.minY * this.maxX
                    + var24 * (1.0 - this.minY) * this.maxX
                    + var25 * (1.0 - this.minY) * (1.0 - this.maxX)
            );
            var12 = (float)(
                var22 * this.minY * (1.0 - this.minX)
                    + var23 * this.minY * this.minX
                    + var24 * (1.0 - this.minY) * this.minX
                    + var25 * (1.0 - this.minY) * (1.0 - this.minX)
            );
            int var26 = this.interpolateLightColor(this.northWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topNorthEdgeLightColor, var75);
            int var27 = this.interpolateLightColor(this.topNorthEdgeLightColor, this.northEastEdgeLightColor, this.topNorthEastVertexLightColor, var75);
            int var28 = this.interpolateLightColor(this.bottomNorthEdgeLightColor, this.bottomNorthEastVertexLightColor, this.northEastEdgeLightColor, var75);
            int var29 = this.interpolateLightColor(this.bottomNorthWestVertexLightColor, this.northWestEdgeLightColor, this.bottomNorthEdgeLightColor, var75);
            this.vertex1Brightness = this.getVertexBrightness(
                var26,
                var27,
                var28,
                var29,
                this.maxY * (1.0 - this.minX),
                this.maxY * this.minX,
                (1.0 - this.maxY) * this.minX,
                (1.0 - this.maxY) * (1.0 - this.minX)
            );
            this.vertex2Brightness = this.getVertexBrightness(
                var26,
                var27,
                var28,
                var29,
                this.maxY * (1.0 - this.maxX),
                this.maxY * this.maxX,
                (1.0 - this.maxY) * this.maxX,
                (1.0 - this.maxY) * (1.0 - this.maxX)
            );
            this.vertex3Brightness = this.getVertexBrightness(
                var26,
                var27,
                var28,
                var29,
                this.minY * (1.0 - this.maxX),
                this.minY * this.maxX,
                (1.0 - this.minY) * this.maxX,
                (1.0 - this.minY) * (1.0 - this.maxX)
            );
            this.vertex4Brightness = this.getVertexBrightness(
                var26,
                var27,
                var28,
                var29,
                this.minY * (1.0 - this.minX),
                this.minY * this.minX,
                (1.0 - this.minY) * this.minX,
                (1.0 - this.minY) * (1.0 - this.minX)
            );
            if (var13) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var5 * 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var6 * 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var7 * 0.8F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.8F;
            }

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
            Sprite var84 = this.getSprite(var1, this.world, var2, var3, var4, 2);
            this.tesselateNorthFace(var1, var2, var3, var4, var84);
            if (fancyGraphics && var84.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateNorthFace(var1, var2, var3, var4, GrassBlock.getSideOverlaySprite());
            }

            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 + 1, 3)) {
            if (this.maxZ >= 1.0) {
                var4++;
            }

            this.southWestEdgeAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLight();
            this.southEastEdgeAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLight();
            this.bottomSouthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLight();
            this.topSouthEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLight();
            this.southWestEdgeLightColor = var1.getLightColor(this.world, var2 - 1, var3, var4);
            this.southEastEdgeLightColor = var1.getLightColor(this.world, var2 + 1, var3, var4);
            this.bottomSouthEdgeLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4);
            this.topSouthEdgeLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4);
            boolean var56 = this.world.getBlock(var2 + 1, var3, var4 + 1).isTranslucent();
            boolean var61 = this.world.getBlock(var2 - 1, var3, var4 + 1).isTranslucent();
            boolean var66 = this.world.getBlock(var2, var3 + 1, var4 + 1).isTranslucent();
            boolean var71 = this.world.getBlock(var2, var3 - 1, var4 + 1).isTranslucent();
            if (!var61 && !var71) {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.bottomSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3 - 1, var4).getAmbientOcclusionLight();
                this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3 - 1, var4);
            }

            if (!var61 && !var66) {
                this.topSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.topSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.topSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var2 - 1, var3 + 1, var4).getAmbientOcclusionLight();
                this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var2 - 1, var3 + 1, var4);
            }

            if (!var56 && !var71) {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.bottomSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3 - 1, var4).getAmbientOcclusionLight();
                this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3 - 1, var4);
            }

            if (!var56 && !var66) {
                this.topSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.topSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.topSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var2 + 1, var3 + 1, var4).getAmbientOcclusionLight();
                this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var2 + 1, var3 + 1, var4);
            }

            if (this.maxZ >= 1.0) {
                var4--;
            }

            int var76 = var14;
            if (this.maxZ >= 1.0 || !this.world.getBlock(var2, var3, var4 + 1).isSolidRender()) {
                var76 = var1.getLightColor(this.world, var2, var3, var4 + 1);
            }

            float var81 = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLight();
            float var85 = (
                    this.southWestEdgeAmbientOcclusionLight + this.topSouthWestVertexAmbientOcclusionLight + var81 + this.topSouthEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var91 = (
                    var81 + this.topSouthEdgeAmbientOcclusionLight + this.southEastEdgeAmbientOcclusionLight + this.topSouthEastVertexAmbientOcclusionLight
                )
                / 4.0F;
            float var94 = (
                    this.bottomSouthEdgeAmbientOcclusionLight
                        + var81
                        + this.bottomSouthEastVertexAmbientOcclusionLight
                        + this.southEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var97 = (
                    this.bottomSouthWestVertexAmbientOcclusionLight
                        + this.southWestEdgeAmbientOcclusionLight
                        + this.bottomSouthEdgeAmbientOcclusionLight
                        + var81
                )
                / 4.0F;
            var9 = (float)(
                var85 * this.maxY * (1.0 - this.minX)
                    + var91 * this.maxY * this.minX
                    + var94 * (1.0 - this.maxY) * this.minX
                    + var97 * (1.0 - this.maxY) * (1.0 - this.minX)
            );
            var10 = (float)(
                var85 * this.minY * (1.0 - this.minX)
                    + var91 * this.minY * this.minX
                    + var94 * (1.0 - this.minY) * this.minX
                    + var97 * (1.0 - this.minY) * (1.0 - this.minX)
            );
            var11 = (float)(
                var85 * this.minY * (1.0 - this.maxX)
                    + var91 * this.minY * this.maxX
                    + var94 * (1.0 - this.minY) * this.maxX
                    + var97 * (1.0 - this.minY) * (1.0 - this.maxX)
            );
            var12 = (float)(
                var85 * this.maxY * (1.0 - this.maxX)
                    + var91 * this.maxY * this.maxX
                    + var94 * (1.0 - this.maxY) * this.maxX
                    + var97 * (1.0 - this.maxY) * (1.0 - this.maxX)
            );
            int var100 = this.interpolateLightColor(this.southWestEdgeLightColor, this.topSouthWestVertexLightColor, this.topSouthEdgeLightColor, var76);
            int var103 = this.interpolateLightColor(this.topSouthEdgeLightColor, this.southEastEdgeLightColor, this.topSouthEastVertexLightColor, var76);
            int var106 = this.interpolateLightColor(this.bottomSouthEdgeLightColor, this.bottomSouthEastVertexLightColor, this.southEastEdgeLightColor, var76);
            int var109 = this.interpolateLightColor(this.bottomSouthWestVertexLightColor, this.southWestEdgeLightColor, this.bottomSouthEdgeLightColor, var76);
            this.vertex1Brightness = this.getVertexBrightness(
                var100,
                var109,
                var106,
                var103,
                this.maxY * (1.0 - this.minX),
                (1.0 - this.maxY) * (1.0 - this.minX),
                (1.0 - this.maxY) * this.minX,
                this.maxY * this.minX
            );
            this.vertex2Brightness = this.getVertexBrightness(
                var100,
                var109,
                var106,
                var103,
                this.minY * (1.0 - this.minX),
                (1.0 - this.minY) * (1.0 - this.minX),
                (1.0 - this.minY) * this.minX,
                this.minY * this.minX
            );
            this.vertex3Brightness = this.getVertexBrightness(
                var100,
                var109,
                var106,
                var103,
                this.minY * (1.0 - this.maxX),
                (1.0 - this.minY) * (1.0 - this.maxX),
                (1.0 - this.minY) * this.maxX,
                this.minY * this.maxX
            );
            this.vertex4Brightness = this.getVertexBrightness(
                var100,
                var109,
                var106,
                var103,
                this.maxY * (1.0 - this.maxX),
                (1.0 - this.maxY) * (1.0 - this.maxX),
                (1.0 - this.maxY) * this.maxX,
                this.maxY * this.maxX
            );
            if (var13) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var5 * 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var6 * 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var7 * 0.8F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.8F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.8F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.8F;
            }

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
            Sprite var86 = this.getSprite(var1, this.world, var2, var3, var4, 3);
            this.tesselateSouthFace(var1, var2, var3, var4, var86);
            if (fancyGraphics && var86.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateSouthFace(var1, var2, var3, var4, GrassBlock.getSideOverlaySprite());
            }

            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 - 1, var3, var4, 4)) {
            if (this.minX <= 0.0) {
                var2--;
            }

            this.bottomWestEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLight();
            this.northWestEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLight();
            this.southWestEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLight();
            this.topWestEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLight();
            this.bottomWestEdgeLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4);
            this.northWestEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 - 1);
            this.southWestEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 + 1);
            this.topWestEdgeLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4);
            boolean var57 = this.world.getBlock(var2 - 1, var3 + 1, var4).isTranslucent();
            boolean var62 = this.world.getBlock(var2 - 1, var3 - 1, var4).isTranslucent();
            boolean var67 = this.world.getBlock(var2 - 1, var3, var4 - 1).isTranslucent();
            boolean var72 = this.world.getBlock(var2 - 1, var3, var4 + 1).isTranslucent();
            if (!var67 && !var62) {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.bottomNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4 - 1).getAmbientOcclusionLight();
                this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4 - 1);
            }

            if (!var72 && !var62) {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.bottomSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4 + 1).getAmbientOcclusionLight();
                this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4 + 1);
            }

            if (!var67 && !var57) {
                this.topNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.topNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.topNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4 - 1).getAmbientOcclusionLight();
                this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4 - 1);
            }

            if (!var72 && !var57) {
                this.topSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.topSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.topSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4 + 1).getAmbientOcclusionLight();
                this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4 + 1);
            }

            if (this.minX <= 0.0) {
                var2++;
            }

            int var77 = var14;
            if (this.minX <= 0.0 || !this.world.getBlock(var2 - 1, var3, var4).isSolidRender()) {
                var77 = var1.getLightColor(this.world, var2 - 1, var3, var4);
            }

            float var82 = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLight();
            float var87 = (
                    this.bottomWestEdgeAmbientOcclusionLight
                        + this.bottomSouthWestVertexAmbientOcclusionLight
                        + var82
                        + this.southWestEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var92 = (
                    var82 + this.southWestEdgeAmbientOcclusionLight + this.topWestEdgeAmbientOcclusionLight + this.topSouthWestVertexAmbientOcclusionLight
                )
                / 4.0F;
            float var95 = (
                    this.northWestEdgeAmbientOcclusionLight + var82 + this.topNorthWestVertexAmbientOcclusionLight + this.topWestEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var98 = (
                    this.bottomNorthWestVertexAmbientOcclusionLight
                        + this.bottomWestEdgeAmbientOcclusionLight
                        + this.northWestEdgeAmbientOcclusionLight
                        + var82
                )
                / 4.0F;
            var9 = (float)(
                var92 * this.maxY * this.maxZ
                    + var95 * this.maxY * (1.0 - this.maxZ)
                    + var98 * (1.0 - this.maxY) * (1.0 - this.maxZ)
                    + var87 * (1.0 - this.maxY) * this.maxZ
            );
            var10 = (float)(
                var92 * this.maxY * this.minZ
                    + var95 * this.maxY * (1.0 - this.minZ)
                    + var98 * (1.0 - this.maxY) * (1.0 - this.minZ)
                    + var87 * (1.0 - this.maxY) * this.minZ
            );
            var11 = (float)(
                var92 * this.minY * this.minZ
                    + var95 * this.minY * (1.0 - this.minZ)
                    + var98 * (1.0 - this.minY) * (1.0 - this.minZ)
                    + var87 * (1.0 - this.minY) * this.minZ
            );
            var12 = (float)(
                var92 * this.minY * this.maxZ
                    + var95 * this.minY * (1.0 - this.maxZ)
                    + var98 * (1.0 - this.minY) * (1.0 - this.maxZ)
                    + var87 * (1.0 - this.minY) * this.maxZ
            );
            int var101 = this.interpolateLightColor(this.bottomWestEdgeLightColor, this.bottomSouthWestVertexLightColor, this.southWestEdgeLightColor, var77);
            int var104 = this.interpolateLightColor(this.southWestEdgeLightColor, this.topWestEdgeLightColor, this.topSouthWestVertexLightColor, var77);
            int var107 = this.interpolateLightColor(this.northWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topWestEdgeLightColor, var77);
            int var110 = this.interpolateLightColor(this.bottomNorthWestVertexLightColor, this.bottomWestEdgeLightColor, this.northWestEdgeLightColor, var77);
            this.vertex1Brightness = this.getVertexBrightness(
                var104,
                var107,
                var110,
                var101,
                this.maxY * this.maxZ,
                this.maxY * (1.0 - this.maxZ),
                (1.0 - this.maxY) * (1.0 - this.maxZ),
                (1.0 - this.maxY) * this.maxZ
            );
            this.vertex2Brightness = this.getVertexBrightness(
                var104,
                var107,
                var110,
                var101,
                this.maxY * this.minZ,
                this.maxY * (1.0 - this.minZ),
                (1.0 - this.maxY) * (1.0 - this.minZ),
                (1.0 - this.maxY) * this.minZ
            );
            this.vertex3Brightness = this.getVertexBrightness(
                var104,
                var107,
                var110,
                var101,
                this.minY * this.minZ,
                this.minY * (1.0 - this.minZ),
                (1.0 - this.minY) * (1.0 - this.minZ),
                (1.0 - this.minY) * this.minZ
            );
            this.vertex4Brightness = this.getVertexBrightness(
                var104,
                var107,
                var110,
                var101,
                this.minY * this.maxZ,
                this.minY * (1.0 - this.maxZ),
                (1.0 - this.minY) * (1.0 - this.maxZ),
                (1.0 - this.minY) * this.maxZ
            );
            if (var13) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var5 * 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var6 * 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var7 * 0.6F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.6F;
            }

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
            Sprite var88 = this.getSprite(var1, this.world, var2, var3, var4, 4);
            this.tesselateWestFace(var1, var2, var3, var4, var88);
            if (fancyGraphics && var88.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateWestFace(var1, var2, var3, var4, GrassBlock.getSideOverlaySprite());
            }

            var8 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 + 1, var3, var4, 5)) {
            if (this.maxX >= 1.0) {
                var2++;
            }

            this.bottomEastEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLight();
            this.northEastEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLight();
            this.southEastEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLight();
            this.topEastEdgeAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLight();
            this.bottomEastEdgeLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4);
            this.northEastEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 - 1);
            this.southEastEdgeLightColor = var1.getLightColor(this.world, var2, var3, var4 + 1);
            this.topEastEdgeLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4);
            boolean var58 = this.world.getBlock(var2 + 1, var3 + 1, var4).isTranslucent();
            boolean var63 = this.world.getBlock(var2 + 1, var3 - 1, var4).isTranslucent();
            boolean var68 = this.world.getBlock(var2 + 1, var3, var4 + 1).isTranslucent();
            boolean var73 = this.world.getBlock(var2 + 1, var3, var4 - 1).isTranslucent();
            if (!var63 && !var73) {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.bottomNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4 - 1).getAmbientOcclusionLight();
                this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4 - 1);
            }

            if (!var63 && !var68) {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.bottomSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 - 1, var4 + 1).getAmbientOcclusionLight();
                this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var2, var3 - 1, var4 + 1);
            }

            if (!var58 && !var73) {
                this.topNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.topNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.topNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4 - 1).getAmbientOcclusionLight();
                this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4 - 1);
            }

            if (!var58 && !var68) {
                this.topSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.topSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.topSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var2, var3 + 1, var4 + 1).getAmbientOcclusionLight();
                this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var2, var3 + 1, var4 + 1);
            }

            if (this.maxX >= 1.0) {
                var2--;
            }

            int var78 = var14;
            if (this.maxX >= 1.0 || !this.world.getBlock(var2 + 1, var3, var4).isSolidRender()) {
                var78 = var1.getLightColor(this.world, var2 + 1, var3, var4);
            }

            float var83 = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLight();
            float var89 = (
                    this.bottomEastEdgeAmbientOcclusionLight
                        + this.bottomSouthEastVertexAmbientOcclusionLight
                        + var83
                        + this.southEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var93 = (
                    this.bottomNorthEastVertexAmbientOcclusionLight
                        + this.bottomEastEdgeAmbientOcclusionLight
                        + this.northEastEdgeAmbientOcclusionLight
                        + var83
                )
                / 4.0F;
            float var96 = (
                    this.northEastEdgeAmbientOcclusionLight + var83 + this.topNorthEastVertexAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var99 = (
                    var83 + this.southEastEdgeAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight + this.topSouthEastVertexAmbientOcclusionLight
                )
                / 4.0F;
            var9 = (float)(
                var89 * (1.0 - this.minY) * this.maxZ
                    + var93 * (1.0 - this.minY) * (1.0 - this.maxZ)
                    + var96 * this.minY * (1.0 - this.maxZ)
                    + var99 * this.minY * this.maxZ
            );
            var10 = (float)(
                var89 * (1.0 - this.minY) * this.minZ
                    + var93 * (1.0 - this.minY) * (1.0 - this.minZ)
                    + var96 * this.minY * (1.0 - this.minZ)
                    + var99 * this.minY * this.minZ
            );
            var11 = (float)(
                var89 * (1.0 - this.maxY) * this.minZ
                    + var93 * (1.0 - this.maxY) * (1.0 - this.minZ)
                    + var96 * this.maxY * (1.0 - this.minZ)
                    + var99 * this.maxY * this.minZ
            );
            var12 = (float)(
                var89 * (1.0 - this.maxY) * this.maxZ
                    + var93 * (1.0 - this.maxY) * (1.0 - this.maxZ)
                    + var96 * this.maxY * (1.0 - this.maxZ)
                    + var99 * this.maxY * this.maxZ
            );
            int var102 = this.interpolateLightColor(this.bottomEastEdgeLightColor, this.bottomSouthEastVertexLightColor, this.southEastEdgeLightColor, var78);
            int var105 = this.interpolateLightColor(this.southEastEdgeLightColor, this.topEastEdgeLightColor, this.topSouthEastVertexLightColor, var78);
            int var108 = this.interpolateLightColor(this.northEastEdgeLightColor, this.topNorthEastVertexLightColor, this.topEastEdgeLightColor, var78);
            int var111 = this.interpolateLightColor(this.bottomNorthEastVertexLightColor, this.bottomEastEdgeLightColor, this.northEastEdgeLightColor, var78);
            this.vertex1Brightness = this.getVertexBrightness(
                var102,
                var111,
                var108,
                var105,
                (1.0 - this.minY) * this.maxZ,
                (1.0 - this.minY) * (1.0 - this.maxZ),
                this.minY * (1.0 - this.maxZ),
                this.minY * this.maxZ
            );
            this.vertex2Brightness = this.getVertexBrightness(
                var102,
                var111,
                var108,
                var105,
                (1.0 - this.minY) * this.minZ,
                (1.0 - this.minY) * (1.0 - this.minZ),
                this.minY * (1.0 - this.minZ),
                this.minY * this.minZ
            );
            this.vertex3Brightness = this.getVertexBrightness(
                var102,
                var111,
                var108,
                var105,
                (1.0 - this.maxY) * this.minZ,
                (1.0 - this.maxY) * (1.0 - this.minZ),
                this.maxY * (1.0 - this.minZ),
                this.maxY * this.minZ
            );
            this.vertex4Brightness = this.getVertexBrightness(
                var102,
                var111,
                var108,
                var105,
                (1.0 - this.maxY) * this.maxZ,
                (1.0 - this.maxY) * (1.0 - this.maxZ),
                this.maxY * (1.0 - this.maxZ),
                this.maxY * this.maxZ
            );
            if (var13) {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var5 * 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var6 * 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var7 * 0.6F;
            } else {
                this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = 0.6F;
                this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = 0.6F;
                this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = 0.6F;
            }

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
            Sprite var90 = this.getSprite(var1, this.world, var2, var3, var4, 5);
            this.tesselateEastFace(var1, var2, var3, var4, var90);
            if (fancyGraphics && var90.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateEastFace(var1, var2, var3, var4, GrassBlock.getSideOverlaySprite());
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

    private int getVertexBrightness(int var1, int var2, int var3, int var4, double var5, double var7, double var9, double var11) {
        int var13 = (int)((var1 >> 16 & 0xFF) * var5 + (var2 >> 16 & 0xFF) * var7 + (var3 >> 16 & 0xFF) * var9 + (var4 >> 16 & 0xFF) * var11) & 0xFF;
        int var14 = (int)((var1 & 0xFF) * var5 + (var2 & 0xFF) * var7 + (var3 & 0xFF) * var9 + (var4 & 0xFF) * var11) & 0xFF;
        return var13 << 16 | var14;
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
        if (var1 != Blocks.GRASS) {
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
            this.tesselateBottomFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 0));
            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3 + 1, var4, 1)) {
            var8.brightness(this.maxY < 1.0 ? var26 : var1.getLightColor(this.world, var2, var3 + 1, var4));
            var8.color(var14, var15, var16);
            this.tesselateTopFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 1));
            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 - 1, 2)) {
            var8.brightness(this.minZ > 0.0 ? var26 : var1.getLightColor(this.world, var2, var3, var4 - 1));
            var8.color(var18, var21, var24);
            Sprite var27 = this.getSprite(var1, this.world, var2, var3, var4, 2);
            this.tesselateNorthFace(var1, var2, var3, var4, var27);
            if (fancyGraphics && var27.getName().equals("grass_side") && !this.hasForcedSprite()) {
                var8.color(var18 * var5, var21 * var6, var24 * var7);
                this.tesselateNorthFace(var1, var2, var3, var4, GrassBlock.getSideOverlaySprite());
            }

            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3, var4 + 1, 3)) {
            var8.brightness(this.maxZ < 1.0 ? var26 : var1.getLightColor(this.world, var2, var3, var4 + 1));
            var8.color(var18, var21, var24);
            Sprite var28 = this.getSprite(var1, this.world, var2, var3, var4, 3);
            this.tesselateSouthFace(var1, var2, var3, var4, var28);
            if (fancyGraphics && var28.getName().equals("grass_side") && !this.hasForcedSprite()) {
                var8.color(var18 * var5, var21 * var6, var24 * var7);
                this.tesselateSouthFace(var1, var2, var3, var4, GrassBlock.getSideOverlaySprite());
            }

            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 - 1, var3, var4, 4)) {
            var8.brightness(this.minX > 0.0 ? var26 : var1.getLightColor(this.world, var2 - 1, var3, var4));
            var8.color(var19, var22, var25);
            Sprite var29 = this.getSprite(var1, this.world, var2, var3, var4, 4);
            this.tesselateWestFace(var1, var2, var3, var4, var29);
            if (fancyGraphics && var29.getName().equals("grass_side") && !this.hasForcedSprite()) {
                var8.color(var19 * var5, var22 * var6, var25 * var7);
                this.tesselateWestFace(var1, var2, var3, var4, GrassBlock.getSideOverlaySprite());
            }

            var9 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2 + 1, var3, var4, 5)) {
            var8.brightness(this.maxX < 1.0 ? var26 : var1.getLightColor(this.world, var2 + 1, var3, var4));
            var8.color(var19, var22, var25);
            Sprite var30 = this.getSprite(var1, this.world, var2, var3, var4, 5);
            this.tesselateEastFace(var1, var2, var3, var4, var30);
            if (fancyGraphics && var30.getName().equals("grass_side") && !this.hasForcedSprite()) {
                var8.color(var19 * var5, var22 * var6, var25 * var7);
                this.tesselateEastFace(var1, var2, var3, var4, GrassBlock.getSideOverlaySprite());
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
        int var7 = HorizontalFacingBlock.getFacing(var6);
        int var8 = CocoaBlock.getNextGrowthStage(var6);
        Sprite var9 = var1.setSprite(var8);
        int var10 = 4 + var8 * 2;
        int var11 = 5 + var8 * 2;
        double var12 = 15.0 - var10;
        double var14 = 15.0;
        double var16 = 4.0;
        double var18 = 4.0 + var11;
        double var20 = var9.getU(var12);
        double var22 = var9.getU(var14);
        double var24 = var9.getV(var16);
        double var26 = var9.getV(var18);
        double var28 = 0.0;
        double var30 = 0.0;
        switch (var7) {
            case 0:
                var28 = 8.0 - var10 / 2;
                var30 = 15.0 - var10;
                break;
            case 1:
                var28 = 1.0;
                var30 = 8.0 - var10 / 2;
                break;
            case 2:
                var28 = 8.0 - var10 / 2;
                var30 = 1.0;
                break;
            case 3:
                var28 = 15.0 - var10;
                var30 = 8.0 - var10 / 2;
        }

        double var32 = var2 + var28 / 16.0;
        double var34 = var2 + (var28 + var10) / 16.0;
        double var36 = var3 + (12.0 - var11) / 16.0;
        double var38 = var3 + 0.75;
        double var40 = var4 + var30 / 16.0;
        double var42 = var4 + (var30 + var10) / 16.0;
        var5.vertex(var32, var36, var40, var20, var26);
        var5.vertex(var32, var36, var42, var22, var26);
        var5.vertex(var32, var38, var42, var22, var24);
        var5.vertex(var32, var38, var40, var20, var24);
        var5.vertex(var34, var36, var42, var20, var26);
        var5.vertex(var34, var36, var40, var22, var26);
        var5.vertex(var34, var38, var40, var22, var24);
        var5.vertex(var34, var38, var42, var20, var24);
        var5.vertex(var34, var36, var40, var20, var26);
        var5.vertex(var32, var36, var40, var22, var26);
        var5.vertex(var32, var38, var40, var22, var24);
        var5.vertex(var34, var38, var40, var20, var24);
        var5.vertex(var32, var36, var42, var20, var26);
        var5.vertex(var34, var36, var42, var22, var26);
        var5.vertex(var34, var38, var42, var22, var24);
        var5.vertex(var32, var38, var42, var20, var24);
        int var44 = var10;
        if (var8 >= 2) {
            var44--;
        }

        var20 = var9.getUMin();
        var22 = var9.getU(var44);
        var24 = var9.getVMin();
        var26 = var9.getV(var44);
        var5.vertex(var32, var38, var42, var20, var26);
        var5.vertex(var34, var38, var42, var22, var26);
        var5.vertex(var34, var38, var40, var22, var24);
        var5.vertex(var32, var38, var40, var20, var24);
        var5.vertex(var32, var36, var40, var20, var24);
        var5.vertex(var34, var36, var40, var22, var24);
        var5.vertex(var34, var36, var42, var22, var26);
        var5.vertex(var32, var36, var42, var20, var26);
        var20 = var9.getU(12.0);
        var22 = var9.getUMax();
        var24 = var9.getVMin();
        var26 = var9.getV(4.0);
        var28 = 8.0;
        var30 = 0.0;
        switch (var7) {
            case 0:
                var28 = 8.0;
                var30 = 12.0;
                double var63 = var20;
                var20 = var22;
                var22 = var63;
                break;
            case 1:
                var28 = 0.0;
                var30 = 8.0;
                break;
            case 2:
                var28 = 8.0;
                var30 = 0.0;
                break;
            case 3:
                var28 = 12.0;
                var30 = 8.0;
                double var45 = var20;
                var20 = var22;
                var22 = var45;
        }

        var32 = var2 + var28 / 16.0;
        var34 = var2 + (var28 + 4.0) / 16.0;
        var36 = var3 + 0.75;
        var38 = var3 + 1.0;
        var40 = var4 + var30 / 16.0;
        var42 = var4 + (var30 + 4.0) / 16.0;
        if (var7 == 2 || var7 == 0) {
            var5.vertex(var32, var36, var40, var22, var26);
            var5.vertex(var32, var36, var42, var20, var26);
            var5.vertex(var32, var38, var42, var20, var24);
            var5.vertex(var32, var38, var40, var22, var24);
            var5.vertex(var32, var36, var42, var20, var26);
            var5.vertex(var32, var36, var40, var22, var26);
            var5.vertex(var32, var38, var40, var22, var24);
            var5.vertex(var32, var38, var42, var20, var24);
        } else if (var7 == 1 || var7 == 3) {
            var5.vertex(var34, var36, var40, var20, var26);
            var5.vertex(var32, var36, var40, var22, var26);
            var5.vertex(var32, var38, var40, var22, var24);
            var5.vertex(var34, var38, var40, var20, var24);
            var5.vertex(var32, var36, var40, var22, var26);
            var5.vertex(var34, var36, var40, var20, var26);
            var5.vertex(var34, var38, var40, var20, var24);
            var5.vertex(var32, var38, var40, var22, var24);
        }

        return true;
    }

    private boolean tesselateBeacon(BeaconBlock var1, int var2, int var3, int var4) {
        float var5 = 0.1875F;
        this.setForcedSprite(this.getTopSprite(Blocks.GLASS));
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.tesselateBlock(var1, var2, var3, var4);
        this.renderFaceAlways = true;
        this.setForcedSprite(this.getTopSprite(Blocks.OBSIDIAN));
        this.prepare(0.125, 0.00625F, 0.125, 0.875, var5, 0.875);
        this.tesselateBlock(var1, var2, var3, var4);
        this.setForcedSprite(this.getTopSprite(Blocks.BEACON));
        this.prepare(0.1875, var5, 0.1875, 0.8125, 0.875, 0.8125);
        this.tesselateBlock(var1, var2, var3, var4);
        this.renderFaceAlways = false;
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
        int var27 = var1.getLightColor(this.world, var2, var3, var4);
        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3 - 1, var4, 0)) {
            var8.brightness(this.minY > 0.0 ? var27 : var1.getLightColor(this.world, var2, var3 - 1, var4));
            var8.color(var14, var18, var22);
            this.tesselateBottomFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 0));
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2, var3 + 1, var4, 1)) {
            var8.brightness(this.maxY < 1.0 ? var27 : var1.getLightColor(this.world, var2, var3 + 1, var4));
            var8.color(var15, var19, var23);
            this.tesselateTopFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 1));
        }

        var8.brightness(var27);
        var8.color(var16, var20, var24);
        var8.addOffset(0.0F, 0.0F, var26);
        this.tesselateNorthFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 2));
        var8.addOffset(0.0F, 0.0F, -var26);
        var8.addOffset(0.0F, 0.0F, -var26);
        this.tesselateSouthFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 3));
        var8.addOffset(0.0F, 0.0F, var26);
        var8.color(var17, var21, var25);
        var8.addOffset(var26, 0.0F, 0.0F);
        this.tesselateWestFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 4));
        var8.addOffset(-var26, 0.0F, 0.0F);
        var8.addOffset(-var26, 0.0F, 0.0F);
        this.tesselateEastFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 5));
        var8.addOffset(var26, 0.0F, 0.0F);
        return true;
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
        this.f_45954551 = true;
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

        this.f_45954551 = false;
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
                && this.world.getBlock(var2 - 1, var3, var4) == Blocks.COBBLESTONE_WALL
                && this.world.getBlock(var2 + 1, var3, var4) == Blocks.COBBLESTONE_WALL
            || (var8 == 3 || var8 == 1)
                && this.world.getBlock(var2, var3, var4 - 1) == Blocks.COBBLESTONE_WALL
                && this.world.getBlock(var2, var3, var4 + 1) == Blocks.COBBLESTONE_WALL) {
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
            float var33 = 0.125F;
            float var45 = 0.4375F;
            float var56 = 0.5625F;
            this.prepare(var22, var13, var45, var33, var14, var56);
            this.tesselateBlock(var1, var2, var3, var4);
            var22 = 0.875F;
            var33 = 1.0F;
            this.prepare(var22, var13, var45, var33, var14, var56);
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
                float var24 = 0.0F;
                float var35 = 0.125F;
                float var46 = 0.875F;
                float var57 = 1.0F;
                float var19 = 0.5625F;
                float var20 = 0.8125F;
                float var21 = 0.9375F;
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
                float var25 = 0.0F;
                float var36 = 0.125F;
                float var47 = 0.875F;
                float var58 = 1.0F;
                float var66 = 0.0625F;
                float var69 = 0.1875F;
                float var72 = 0.4375F;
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
                float var26 = 0.0F;
                float var37 = 0.125F;
                float var48 = 0.875F;
                float var59 = 1.0F;
                float var67 = 0.5625F;
                float var70 = 0.8125F;
                float var73 = 0.9375F;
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
                float var27 = 0.0F;
                float var38 = 0.125F;
                float var49 = 0.875F;
                float var60 = 1.0F;
                float var68 = 0.0625F;
                float var71 = 0.1875F;
                float var74 = 0.4375F;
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
            float var29 = 0.375F;
            float var40 = 0.5F;
            float var54 = 0.4375F;
            float var65 = 0.5625F;
            this.prepare(var29, var9, var54, var40, var12, var65);
            this.tesselateBlock(var1, var2, var3, var4);
            var29 = 0.5F;
            var40 = 0.625F;
            this.prepare(var29, var9, var54, var40, var12, var65);
            this.tesselateBlock(var1, var2, var3, var4);
            var29 = 0.625F;
            var40 = 0.875F;
            this.prepare(var29, var9, var54, var40, var10, var65);
            this.tesselateBlock(var1, var2, var3, var4);
            this.prepare(var29, var11, var54, var40, var12, var65);
            this.tesselateBlock(var1, var2, var3, var4);
            var29 = 0.125F;
            var40 = 0.375F;
            this.prepare(var29, var9, var54, var40, var10, var65);
            this.tesselateBlock(var1, var2, var3, var4);
            this.prepare(var29, var11, var54, var40, var12, var65);
            this.tesselateBlock(var1, var2, var3, var4);
        } else {
            this.topFaceRotation = 1;
            float var28 = 0.4375F;
            float var39 = 0.5625F;
            float var50 = 0.375F;
            float var61 = 0.5F;
            this.prepare(var28, var9, var50, var39, var12, var61);
            this.tesselateBlock(var1, var2, var3, var4);
            var50 = 0.5F;
            var61 = 0.625F;
            this.prepare(var28, var9, var50, var39, var12, var61);
            this.tesselateBlock(var1, var2, var3, var4);
            var50 = 0.625F;
            var61 = 0.875F;
            this.prepare(var28, var9, var50, var39, var10, var61);
            this.tesselateBlock(var1, var2, var3, var4);
            this.prepare(var28, var11, var50, var39, var12, var61);
            this.tesselateBlock(var1, var2, var3, var4);
            var50 = 0.125F;
            var61 = 0.375F;
            this.prepare(var28, var9, var50, var39, var10, var61);
            this.tesselateBlock(var1, var2, var3, var4);
            this.prepare(var28, var11, var50, var39, var12, var61);
            this.tesselateBlock(var1, var2, var3, var4);
        }

        this.renderFaceAlways = false;
        this.topFaceRotation = 0;
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return var5;
    }

    private boolean tesselateHopper(HopperBlock var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        var5.brightness(var1.getLightColor(this.world, var2, var3, var4));
        int var6 = var1.getColor(this.world, var2, var3, var4);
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

        var5.color(var7, var8, var9);
        return this.renderHopper(var1, var2, var3, var4, this.world.getBlockMetadata(var2, var3, var4), false);
    }

    private boolean renderHopper(HopperBlock var1, int var2, int var3, int var4, int var5, boolean var6) {
        Tesselator var7 = Tesselator.INSTANCE;
        int var8 = HopperBlock.getFacing(var5);
        double var9 = 0.625;
        this.prepare(0.0, var9, 0.0, 1.0, 1.0, 1.0);
        if (var6) {
            var7.begin();
            var7.normal(0.0F, -1.0F, 0.0F);
            this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 0, var5));
            var7.end();
            var7.begin();
            var7.normal(0.0F, 1.0F, 0.0F);
            this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 1, var5));
            var7.end();
            var7.begin();
            var7.normal(0.0F, 0.0F, -1.0F);
            this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 2, var5));
            var7.end();
            var7.begin();
            var7.normal(0.0F, 0.0F, 1.0F);
            this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 3, var5));
            var7.end();
            var7.begin();
            var7.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 4, var5));
            var7.end();
            var7.begin();
            var7.normal(1.0F, 0.0F, 0.0F);
            this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 5, var5));
            var7.end();
        } else {
            this.tesselateBlock(var1, var2, var3, var4);
        }

        if (!var6) {
            var7.brightness(var1.getLightColor(this.world, var2, var3, var4));
            int var11 = var1.getColor(this.world, var2, var3, var4);
            float var12 = (var11 >> 16 & 0xFF) / 255.0F;
            float var13 = (var11 >> 8 & 0xFF) / 255.0F;
            float var14 = (var11 & 0xFF) / 255.0F;
            if (GameRenderer.anaglyphEnabled) {
                float var15 = (var12 * 30.0F + var13 * 59.0F + var14 * 11.0F) / 100.0F;
                float var16 = (var12 * 30.0F + var13 * 70.0F) / 100.0F;
                float var17 = (var12 * 30.0F + var14 * 70.0F) / 100.0F;
                var12 = var15;
                var13 = var16;
                var14 = var17;
            }

            var7.color(var12, var13, var14);
        }

        Sprite var24 = HopperBlock.getSprite("hopper_outside");
        Sprite var25 = HopperBlock.getSprite("hopper_inside");
        float var26 = 0.125F;
        if (var6) {
            var7.begin();
            var7.normal(1.0F, 0.0F, 0.0F);
            this.tesselateEastFace(var1, -1.0F + var26, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateWestFace(var1, 1.0F - var26, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, 0.0F, 1.0F);
            this.tesselateSouthFace(var1, 0.0, 0.0, -1.0F + var26, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, 0.0F, -1.0F);
            this.tesselateNorthFace(var1, 0.0, 0.0, 1.0F - var26, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, 1.0F, 0.0F);
            this.tesselateTopFace(var1, 0.0, -1.0 + var9, 0.0, var25);
            var7.end();
        } else {
            this.tesselateEastFace(var1, var2 - 1.0F + var26, var3, var4, var24);
            this.tesselateWestFace(var1, var2 + 1.0F - var26, var3, var4, var24);
            this.tesselateSouthFace(var1, var2, var3, var4 - 1.0F + var26, var24);
            this.tesselateNorthFace(var1, var2, var3, var4 + 1.0F - var26, var24);
            this.tesselateTopFace(var1, var2, var3 - 1.0F + var9, var4, var25);
        }

        this.setForcedSprite(var24);
        double var27 = 0.25;
        double var28 = 0.25;
        double var18 = var9;
        this.prepare(var27, var28, var27, 1.0 - var27, var18 - 0.002, 1.0 - var27);
        if (var6) {
            var7.begin();
            var7.normal(1.0F, 0.0F, 0.0F);
            this.tesselateEastFace(var1, 0.0, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateWestFace(var1, 0.0, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, 0.0F, 1.0F);
            this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, 0.0F, -1.0F);
            this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, 1.0F, 0.0F);
            this.tesselateTopFace(var1, 0.0, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, -1.0F, 0.0F);
            this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, var24);
            var7.end();
        } else {
            this.tesselateBlock(var1, var2, var3, var4);
        }

        if (!var6) {
            double var20 = 0.375;
            double var22 = 0.25;
            this.setForcedSprite(var24);
            if (var8 == 0) {
                this.prepare(var20, 0.0, var20, 1.0 - var20, 0.25, 1.0 - var20);
                this.tesselateBlock(var1, var2, var3, var4);
            }

            if (var8 == 2) {
                this.prepare(var20, var28, 0.0, 1.0 - var20, var28 + var22, var27);
                this.tesselateBlock(var1, var2, var3, var4);
            }

            if (var8 == 3) {
                this.prepare(var20, var28, 1.0 - var27, 1.0 - var20, var28 + var22, 1.0);
                this.tesselateBlock(var1, var2, var3, var4);
            }

            if (var8 == 4) {
                this.prepare(0.0, var28, var20, var27, var28 + var22, 1.0 - var20);
                this.tesselateBlock(var1, var2, var3, var4);
            }

            if (var8 == 5) {
                this.prepare(1.0 - var27, var28, var20, 1.0, var28 + var22, 1.0 - var20);
                this.tesselateBlock(var1, var2, var3, var4);
            }
        }

        this.clearForcedSprite();
        return true;
    }

    public boolean tesselateStairs(StairsBlock var1, int var2, int var3, int var4) {
        var1.setBaseShapeForCollisions(this.world, var2, var3, var4);
        this.prepare(var1);
        this.tesselateBlock(var1, var2, var3, var4);
        this.f_45954551 = true;
        boolean var5 = var1.isInnerStair(this.world, var2, var3, var4);
        this.prepare(var1);
        this.tesselateBlock(var1, var2, var3, var4);
        if (var5 && var1.setStepShapeForCollisions(this.world, var2, var3, var4)) {
            this.prepare(var1);
            this.tesselateBlock(var1, var2, var3, var4);
        }

        this.f_45954551 = false;
        return true;
    }

    public boolean tesselateDoor(Block var1, int var2, int var3, int var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        int var6 = this.world.getBlockMetadata(var2, var3, var4);
        if ((var6 & 8) != 0) {
            if (this.world.getBlock(var2, var3 - 1, var4) != var1) {
                return false;
            }
        } else if (this.world.getBlock(var2, var3 + 1, var4) != var1) {
            return false;
        }

        boolean var7 = false;
        float var8 = 0.5F;
        float var9 = 1.0F;
        float var10 = 0.8F;
        float var11 = 0.6F;
        int var12 = var1.getLightColor(this.world, var2, var3, var4);
        var5.brightness(this.minY > 0.0 ? var12 : var1.getLightColor(this.world, var2, var3 - 1, var4));
        var5.color(var8, var8, var8);
        this.tesselateBottomFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 0));
        var7 = true;
        var5.brightness(this.maxY < 1.0 ? var12 : var1.getLightColor(this.world, var2, var3 + 1, var4));
        var5.color(var9, var9, var9);
        this.tesselateTopFace(var1, var2, var3, var4, this.getSprite(var1, this.world, var2, var3, var4, 1));
        var7 = true;
        var5.brightness(this.minZ > 0.0 ? var12 : var1.getLightColor(this.world, var2, var3, var4 - 1));
        var5.color(var10, var10, var10);
        Sprite var13 = this.getSprite(var1, this.world, var2, var3, var4, 2);
        this.tesselateNorthFace(var1, var2, var3, var4, var13);
        var7 = true;
        this.renderFlipped = false;
        var5.brightness(this.maxZ < 1.0 ? var12 : var1.getLightColor(this.world, var2, var3, var4 + 1));
        var5.color(var10, var10, var10);
        var13 = this.getSprite(var1, this.world, var2, var3, var4, 3);
        this.tesselateSouthFace(var1, var2, var3, var4, var13);
        var7 = true;
        this.renderFlipped = false;
        var5.brightness(this.minX > 0.0 ? var12 : var1.getLightColor(this.world, var2 - 1, var3, var4));
        var5.color(var11, var11, var11);
        var13 = this.getSprite(var1, this.world, var2, var3, var4, 4);
        this.tesselateWestFace(var1, var2, var3, var4, var13);
        var7 = true;
        this.renderFlipped = false;
        var5.brightness(this.maxX < 1.0 ? var12 : var1.getLightColor(this.world, var2 + 1, var3, var4));
        var5.color(var11, var11, var11);
        var13 = this.getSprite(var1, this.world, var2, var3, var4, 5);
        this.tesselateEastFace(var1, var2, var3, var4, var13);
        var7 = true;
        this.renderFlipped = false;
        return var7;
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

    public void renderAsItem(Block var1, int var2, float var3) {
        Tesselator var4 = Tesselator.INSTANCE;
        boolean var5 = var1 == Blocks.GRASS;
        if (var1 == Blocks.DISPENSER || var1 == Blocks.DROPPER || var1 == Blocks.FURNACE) {
            var2 = 3;
        }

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
        if (var14 != 0 && var14 != 31 && var14 != 39 && var14 != 16 && var14 != 26) {
            if (var14 == 1) {
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                Sprite var16 = this.getSprite(var1, 0, var2);
                this.tesselateCross(var16, -0.5, -0.5, -0.5, 1.0F);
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
                float var17 = 0.0625F;
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 0));
                var4.end();
                var4.begin();
                var4.normal(0.0F, 1.0F, 0.0F);
                this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 1));
                var4.end();
                var4.begin();
                var4.normal(0.0F, 0.0F, -1.0F);
                var4.addOffset(0.0F, 0.0F, var17);
                this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 2));
                var4.addOffset(0.0F, 0.0F, -var17);
                var4.end();
                var4.begin();
                var4.normal(0.0F, 0.0F, 1.0F);
                var4.addOffset(0.0F, 0.0F, -var17);
                this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 3));
                var4.addOffset(0.0F, 0.0F, var17);
                var4.end();
                var4.begin();
                var4.normal(-1.0F, 0.0F, 0.0F);
                var4.addOffset(var17, 0.0F, 0.0F);
                this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 4));
                var4.addOffset(-var17, 0.0F, 0.0F);
                var4.end();
                var4.begin();
                var4.normal(1.0F, 0.0F, 0.0F);
                var4.addOffset(-var17, 0.0F, 0.0F);
                this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 5));
                var4.addOffset(var17, 0.0F, 0.0F);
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
                this.tesselateTorch(var1, -0.5, -0.5, -0.5, 0.0, 0.0, 0);
                var4.end();
            } else if (var14 == 10) {
                for (int var18 = 0; var18 < 2; var18++) {
                    if (var18 == 0) {
                        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 0.5);
                    }

                    if (var18 == 1) {
                        this.prepare(0.0, 0.0, 0.5, 1.0, 0.5, 1.0);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 0));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 1));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 3));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 4));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 5));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }
            } else if (var14 == 27) {
                byte var19 = 0;
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                var4.begin();

                for (int var25 = 0; var25 < 8; var25++) {
                    byte var31 = 0;
                    byte var32 = 1;
                    if (var25 == 0) {
                        var31 = 2;
                    }

                    if (var25 == 1) {
                        var31 = 3;
                    }

                    if (var25 == 2) {
                        var31 = 4;
                    }

                    if (var25 == 3) {
                        var31 = 5;
                        var32 = 2;
                    }

                    if (var25 == 4) {
                        var31 = 6;
                        var32 = 3;
                    }

                    if (var25 == 5) {
                        var31 = 7;
                        var32 = 5;
                    }

                    if (var25 == 6) {
                        var31 = 6;
                        var32 = 2;
                    }

                    if (var25 == 7) {
                        var31 = 3;
                    }

                    float var11 = var31 / 16.0F;
                    float var12 = 1.0F - var19 / 16.0F;
                    float var13 = 1.0F - (var19 + var32) / 16.0F;
                    var19 += var32;
                    this.prepare(0.5F - var11, var13, 0.5F - var11, 0.5F + var11, var12, 0.5F + var11);
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 0));
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 1));
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 2));
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 3));
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 4));
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 5));
                }

                var4.end();
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var14 == 11) {
                for (int var20 = 0; var20 < 4; var20++) {
                    float var26 = 0.125F;
                    if (var20 == 0) {
                        this.prepare(0.5F - var26, 0.0, 0.0, 0.5F + var26, 1.0, var26 * 2.0F);
                    }

                    if (var20 == 1) {
                        this.prepare(0.5F - var26, 0.0, 1.0F - var26 * 2.0F, 0.5F + var26, 1.0, 1.0);
                    }

                    var26 = 0.0625F;
                    if (var20 == 2) {
                        this.prepare(0.5F - var26, 1.0F - var26 * 3.0F, -var26 * 2.0F, 0.5F + var26, 1.0F - var26, 1.0F + var26 * 2.0F);
                    }

                    if (var20 == 3) {
                        this.prepare(0.5F - var26, 0.5F - var26 * 3.0F, -var26 * 2.0F, 0.5F + var26, 0.5F - var26, 1.0F + var26 * 2.0F);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 0));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 1));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 3));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 4));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 5));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }

                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var14 == 21) {
                for (int var21 = 0; var21 < 3; var21++) {
                    float var28 = 0.0625F;
                    if (var21 == 0) {
                        this.prepare(0.5F - var28, 0.3F, 0.0, 0.5F + var28, 1.0, var28 * 2.0F);
                    }

                    if (var21 == 1) {
                        this.prepare(0.5F - var28, 0.3F, 1.0F - var28 * 2.0F, 0.5F + var28, 1.0, 1.0);
                    }

                    var28 = 0.0625F;
                    if (var21 == 2) {
                        this.prepare(0.5F - var28, 0.5, 0.0, 0.5F + var28, 1.0F - var28, 1.0);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 0));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 1));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 3));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 4));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 5));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }
            } else if (var14 == 32) {
                for (int var22 = 0; var22 < 2; var22++) {
                    if (var22 == 0) {
                        this.prepare(0.0, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                    }

                    if (var22 == 1) {
                        this.prepare(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 0, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 1, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 2, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 3, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 4, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 5, var2));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }

                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var14 == 35) {
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                this.tesselateAnvil((AnvilBlock)var1, 0, 0, 0, var2 << 2, true);
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            } else if (var14 == 34) {
                for (int var23 = 0; var23 < 3; var23++) {
                    if (var23 == 0) {
                        this.prepare(0.125, 0.0, 0.125, 0.875, 0.1875, 0.875);
                        this.setForcedSprite(this.getTopSprite(Blocks.OBSIDIAN));
                    } else if (var23 == 1) {
                        this.prepare(0.1875, 0.1875, 0.1875, 0.8125, 0.875, 0.8125);
                        this.setForcedSprite(this.getTopSprite(Blocks.BEACON));
                    } else if (var23 == 2) {
                        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                        this.setForcedSprite(this.getTopSprite(Blocks.GLASS));
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 0, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 1, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 2, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 3, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 4, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 5, var2));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }

                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                this.clearForcedSprite();
            } else if (var14 == 38) {
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                this.renderHopper((HopperBlock)var1, 0, 0, 0, 0, true);
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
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
            this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 0, var2));
            var4.end();
            if (var5 && this.updateColor) {
                int var15 = var1.getColor(var2);
                float var24 = (var15 >> 16 & 0xFF) / 255.0F;
                float var30 = (var15 >> 8 & 0xFF) / 255.0F;
                float var10 = (var15 & 0xFF) / 255.0F;
                GL11.glColor4f(var24 * var3, var30 * var3, var10 * var3, 1.0F);
            }

            var4.begin();
            var4.normal(0.0F, 1.0F, 0.0F);
            this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 1, var2));
            var4.end();
            if (var5 && this.updateColor) {
                GL11.glColor4f(var3, var3, var3, 1.0F);
            }

            var4.begin();
            var4.normal(0.0F, 0.0F, -1.0F);
            this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 2, var2));
            var4.end();
            var4.begin();
            var4.normal(0.0F, 0.0F, 1.0F);
            this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 3, var2));
            var4.end();
            var4.begin();
            var4.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 4, var2));
            var4.end();
            var4.begin();
            var4.normal(1.0F, 0.0F, 0.0F);
            this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, 5, var2));
            var4.end();
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        }
    }

    public static boolean isItem3d(int var0) {
        if (var0 == 0) {
            return true;
        } else if (var0 == 31) {
            return true;
        } else if (var0 == 39) {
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
        } else if (var0 == 34) {
            return true;
        } else if (var0 == 35) {
            return true;
        } else {
            return var0 == -1 ? false : false;
        }
    }

    public Sprite getSprite(Block var1, WorldView var2, int var3, int var4, int var5, int var6) {
        return this.getSpriteOrMissing(var1.getSprite(var2, var3, var4, var5, var6));
    }

    public Sprite getSprite(Block var1, int var2, int var3) {
        return this.getSpriteOrMissing(var1.getSprite(var2, var3));
    }

    public Sprite getSprite(Block var1, int var2) {
        return this.getSpriteOrMissing(var1.getSprite(var2));
    }

    public Sprite getTopSprite(Block var1) {
        return this.getSpriteOrMissing(var1.getSprite(1));
    }

    public Sprite getSpriteOrMissing(Sprite var1) {
        if (var1 == null) {
            var1 = ((TextureAtlas)Minecraft.getInstance().getTextureManager().get(TextureAtlas.BLOCKS_LOCATION)).getSprite("missingno");
        }

        return var1;
    }
}

