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
import net.minecraft.block.SlimeBlock;
import net.minecraft.block.StainedGlassPaneBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.TripwireBlock;
import net.minecraft.block.VineBlock;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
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

    public void renderMiningProgress(Block var1, BlockPos var2, Sprite var3) {
        this.setForcedSprite(var3);
        this.tesselateInWorld(var1, var2);
        this.clearForcedSprite();
    }

    public void renderMovingBlock(Block var1, BlockPos var2) {
        this.renderFaceAlways = true;
        this.tesselateInWorld(var1, var2);
        this.renderFaceAlways = false;
    }

    public boolean tesselateInWorld(Block var1, BlockPos var2) {
        int var3 = var1.getRenderType();
        if (var3 == -1) {
            return false;
        } else {
            var1.updateShape(this.world, var2);
            this.prepare(var1);
            if (var3 == 0) {
                return this.tesselateBlock(var1, var2);
            } else if (var3 == 4) {
                return this.tesselateLiquid(var1, var2);
            } else if (var3 == 31) {
                return this.tesselateAxisBlock(var1, var2);
            } else if (var3 == 1) {
                return this.tesselateCross(var1, var2);
            } else if (var3 == 40) {
                return this.tesselateDoublePlant((DoublePlantBlock)var1, var2);
            } else if (var3 == 2) {
                return this.tesselateTorch(var1, var2);
            } else if (var3 == 20) {
                return this.tesselateVine(var1, var2);
            } else if (var3 == 11) {
                return this.tesselateFence((FenceBlock)var1, var2);
            } else if (var3 == 39) {
                return this.tesselateQuartz(var1, var2);
            } else if (var3 == 5) {
                return this.tesselateRedstoneWire(var1, var2);
            } else if (var3 == 13) {
                return this.tesselateCactus(var1, var2);
            } else if (var3 == 9) {
                return this.tesselateRail((AbstractRailBlock)var1, var2);
            } else if (var3 == 19) {
                return this.tesselateStem(var1, var2);
            } else if (var3 == 23) {
                return this.tesselateLilyPad(var1, var2);
            } else if (var3 == 6) {
                return this.tesselatePlant(var1, var2);
            } else if (var3 == 3) {
                return this.tesselateFire((FireBlock)var1, var2);
            } else if (var3 == 8) {
                return this.tesselateLadder(var1, var2);
            } else if (var3 == 7) {
                return this.tesselateDoor(var1, var2);
            } else if (var3 == 10) {
                return this.tesselateStairs((StairsBlock)var1, var2);
            } else if (var3 == 27) {
                return this.tesselateDragonEgg((DragonEggBlock)var1, var2);
            } else if (var3 == 32) {
                return this.tesselateWall((WallBlock)var1, var2);
            } else if (var3 == 12) {
                return this.tesselateLever(var1, var2);
            } else if (var3 == 29) {
                return this.tesselateTripwireHook(var1, var2);
            } else if (var3 == 30) {
                return this.tesselateTripwire(var1, var2);
            } else if (var3 == 14) {
                return this.tesselateBed(var1, var2);
            } else if (var3 == 15) {
                return this.tesselateRepeater((RepeaterBlock)var1, var2);
            } else if (var3 == 36) {
                return this.tesselateDiode((DiodeBlock)var1, var2);
            } else if (var3 == 37) {
                return this.tesselateComparator((ComparatorBlock)var1, var2);
            } else if (var3 == 16) {
                return this.tesselatePistonBase(var1, var2, false);
            } else if (var3 == 17) {
                return this.tesselatePistonHead(var1, var2, true);
            } else if (var3 == 18) {
                return this.tesselatePaneBlock((PaneBlock)var1, var2);
            } else if (var3 == 41) {
                return this.tesselateStainedGlassPane(var1, var2);
            } else if (var3 == 21) {
                return this.tesselateFenceGate((FenceGateBlock)var1, var2);
            } else if (var3 == 24) {
                return this.tesselateCauldron((CauldronBlock)var1, var2);
            } else if (var3 == 33) {
                return this.tesselateFlowerPot((FlowerPotBlock)var1, var2);
            } else if (var3 == 35) {
                return this.tesselateAnvil((AnvilBlock)var1, var2);
            } else if (var3 == 25) {
                return this.tesselateBrewingStand((BrewingStandBlock)var1, var2);
            } else if (var3 == 26) {
                return this.tesselateEndPortalFrame((EndPortalFrameBlock)var1, var2);
            } else if (var3 == 28) {
                return this.tesselateCocoa((CocoaBlock)var1, var2);
            } else if (var3 == 34) {
                return this.tesselateBeacon((BeaconBlock)var1, var2);
            } else if (var3 == 38) {
                return this.tesselateHopper((HopperBlock)var1, var2);
            } else {
                return var3 == 42 ? this.renderSlimeBlock((SlimeBlock)var1, var2) : false;
            }
        }
    }

    private boolean tesselateEndPortalFrame(EndPortalFrameBlock var1, BlockPos var2) {
        int var3 = this.world.getBlockMetadata(var2);
        Direction var4 = Direction.byIdHorizontal(var3 & 3);
        if (var4 == Direction.SOUTH) {
            this.topFaceRotation = 3;
        } else if (var4 == Direction.EAST) {
            this.topFaceRotation = 1;
        } else if (var4 == Direction.WEST) {
            this.topFaceRotation = 2;
        }

        if (!EndPortalFrameBlock.hasEye(var3)) {
            this.prepare(0.0, 0.0, 0.0, 1.0, 0.8125, 1.0);
            this.tesselateBlock(var1, var2);
            this.topFaceRotation = 0;
            return true;
        } else {
            this.renderFaceAlways = true;
            this.prepare(0.0, 0.0, 0.0, 1.0, 0.8125, 1.0);
            this.tesselateBlock(var1, var2);
            this.setForcedSprite(var1.getEye());
            this.prepare(0.25, 0.8125, 0.25, 0.75, 1.0, 0.75);
            this.tesselateBlock(var1, var2);
            this.renderFaceAlways = false;
            this.clearForcedSprite();
            this.topFaceRotation = 0;
            return true;
        }
    }

    private boolean tesselateBed(Block var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        int var4 = this.world.getBlockMetadata(var2);
        Direction var5 = HorizontalFacingBlock.getFacing(var4);
        boolean var6 = BedBlock.isHeadOfBed(var4);
        float var7 = 0.5F;
        float var8 = 1.0F;
        float var9 = 0.8F;
        float var10 = 0.6F;
        float var11 = var8;
        float var12 = var8;
        float var13 = var8;
        float var14 = var7;
        float var15 = var9;
        float var16 = var10;
        float var17 = var7;
        float var18 = var9;
        float var19 = var10;
        float var20 = var7;
        float var21 = var9;
        float var22 = var10;
        int var23 = var1.getLightColor(this.world, var2);
        var3.brightness(var23);
        var3.color(var14, var17, var20);
        Sprite var24 = this.getSprite(var1, this.world, var2, Direction.DOWN);
        double var25 = var24.getUMin();
        double var27 = var24.getUMax();
        double var29 = var24.getVMin();
        double var31 = var24.getVMax();
        double var33 = var2.getX() + this.minX;
        double var35 = var2.getX() + this.maxX;
        double var37 = var2.getY() + this.minY + 0.1875;
        double var39 = var2.getZ() + this.minZ;
        double var41 = var2.getZ() + this.maxZ;
        var3.vertex(var33, var37, var41, var25, var31);
        var3.vertex(var33, var37, var39, var25, var29);
        var3.vertex(var35, var37, var39, var27, var29);
        var3.vertex(var35, var37, var41, var27, var31);
        var3.brightness(var1.getLightColor(this.world, var2.up()));
        var3.color(var11, var12, var13);
        var24 = this.getSprite(var1, this.world, var2, Direction.UP);
        var25 = var24.getUMin();
        var27 = var24.getUMax();
        var29 = var24.getVMin();
        var31 = var24.getVMax();
        var33 = var25;
        var35 = var27;
        var37 = var29;
        var39 = var29;
        var41 = var25;
        double var43 = var27;
        double var45 = var31;
        double var47 = var31;
        if (var5 == Direction.SOUTH) {
            var35 = var25;
            var37 = var31;
            var41 = var27;
            var47 = var29;
        } else if (var5 == Direction.NORTH) {
            var33 = var27;
            var39 = var31;
            var43 = var25;
            var45 = var29;
        } else if (var5 == Direction.EAST) {
            var33 = var27;
            var39 = var31;
            var43 = var25;
            var45 = var29;
            var35 = var25;
            var37 = var31;
            var41 = var27;
            var47 = var29;
        }

        double var49 = var2.getX() + this.minX;
        double var51 = var2.getX() + this.maxX;
        double var53 = var2.getY() + this.maxY;
        double var55 = var2.getZ() + this.minZ;
        double var57 = var2.getZ() + this.maxZ;
        var3.vertex(var51, var53, var57, var41, var45);
        var3.vertex(var51, var53, var55, var33, var37);
        var3.vertex(var49, var53, var55, var35, var39);
        var3.vertex(var49, var53, var57, var43, var47);
        Direction var59 = var5;
        if (var6) {
            var59 = var5.getOpposite();
        }

        Direction var60 = Direction.WEST;
        switch (var5) {
            case NORTH:
            default:
                break;
            case SOUTH:
                var60 = Direction.EAST;
                break;
            case EAST:
                var60 = Direction.NORTH;
                break;
            case WEST:
                var60 = Direction.SOUTH;
        }

        if (var59 != Direction.NORTH && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.north(), Direction.NORTH))) {
            var3.brightness(this.minZ > 0.0 ? var23 : var1.getLightColor(this.world, var2.north()));
            var3.color(var15, var18, var21);
            this.renderFlipped = var60 == Direction.NORTH;
            this.tesselateNorthFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.NORTH));
        }

        if (var59 != Direction.SOUTH && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.south(), Direction.SOUTH))) {
            var3.brightness(this.maxZ < 1.0 ? var23 : var1.getLightColor(this.world, var2.south()));
            var3.color(var15, var18, var21);
            this.renderFlipped = var60 == Direction.SOUTH;
            this.tesselateSouthFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.SOUTH));
        }

        if (var59 != Direction.WEST && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.west(), Direction.WEST))) {
            var3.brightness(this.minZ > 0.0 ? var23 : var1.getLightColor(this.world, var2.west()));
            var3.color(var16, var19, var22);
            this.renderFlipped = var60 == Direction.WEST;
            this.tesselateWestFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.WEST));
        }

        if (var59 != Direction.EAST && (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.east(), Direction.EAST))) {
            var3.brightness(this.maxZ < 1.0 ? var23 : var1.getLightColor(this.world, var2.east()));
            var3.color(var16, var19, var22);
            this.renderFlipped = var60 == Direction.EAST;
            this.tesselateEastFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.EAST));
        }

        this.renderFlipped = false;
        return true;
    }

    private boolean tesselateBrewingStand(BrewingStandBlock var1, BlockPos var2) {
        this.prepare(0.4375, 0.0, 0.4375, 0.5625, 0.875, 0.5625);
        this.tesselateBlock(var1, var2);
        this.setForcedSprite(var1.getBaseSprite());
        this.renderFaceAlways = true;
        this.prepare(0.5625, 0.0, 0.3125, 0.9375, 0.125, 0.6875);
        this.tesselateBlock(var1, var2);
        this.prepare(0.125, 0.0, 0.0625, 0.5, 0.125, 0.4375);
        this.tesselateBlock(var1, var2);
        this.prepare(0.125, 0.0, 0.5625, 0.5, 0.125, 0.9375);
        this.tesselateBlock(var1, var2);
        this.renderFaceAlways = false;
        this.clearForcedSprite();
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        int var4 = var1.getColor(this.world, var2);
        float var5 = (var4 >> 16 & 0xFF) / 255.0F;
        float var6 = (var4 >> 8 & 0xFF) / 255.0F;
        float var7 = (var4 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var8 = (var5 * 30.0F + var6 * 59.0F + var7 * 11.0F) / 100.0F;
            float var9 = (var5 * 30.0F + var6 * 70.0F) / 100.0F;
            float var10 = (var5 * 30.0F + var7 * 70.0F) / 100.0F;
            var5 = var8;
            var6 = var9;
            var7 = var10;
        }

        var3.color(var5, var6, var7);
        Sprite var35 = this.getSprite(var1, Direction.DOWN, 0);
        if (this.hasForcedSprite()) {
            var35 = this.forcedSprite;
        }

        double var36 = var35.getVMin();
        double var11 = var35.getVMax();
        int var13 = this.world.getBlockMetadata(var2);

        for (int var14 = 0; var14 < 3; var14++) {
            double var15 = var14 * Math.PI * 2.0 / 3.0 + (Math.PI / 2);
            double var17 = var35.getU(8.0);
            double var19 = var35.getUMax();
            if ((var13 & 1 << var14) != 0) {
                var19 = var35.getUMin();
            }

            double var21 = var2.getX();
            double var23 = var2.getY();
            double var25 = var2.getZ();
            double var27 = var21 + 0.5;
            double var29 = var21 + 0.5 + Math.sin(var15) * 8.0 / 16.0;
            double var31 = var25 + 0.5;
            double var33 = var25 + 0.5 + Math.cos(var15) * 8.0 / 16.0;
            var3.vertex(var27, var23 + 1.0, var31, var17, var36);
            var3.vertex(var27, var23 + 0.0, var31, var17, var11);
            var3.vertex(var29, var23 + 0.0, var33, var19, var11);
            var3.vertex(var29, var23 + 1.0, var33, var19, var36);
            var3.vertex(var29, var23 + 1.0, var33, var19, var36);
            var3.vertex(var29, var23 + 0.0, var33, var19, var11);
            var3.vertex(var27, var23 + 0.0, var31, var17, var11);
            var3.vertex(var27, var23 + 1.0, var31, var17, var36);
        }

        var1.resetShape();
        return true;
    }

    private boolean tesselateCauldron(CauldronBlock var1, BlockPos var2) {
        this.tesselateBlock(var1, var2);
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        int var4 = var1.getColor(this.world, var2);
        float var5 = (var4 >> 16 & 0xFF) / 255.0F;
        float var6 = (var4 >> 8 & 0xFF) / 255.0F;
        float var7 = (var4 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var8 = (var5 * 30.0F + var6 * 59.0F + var7 * 11.0F) / 100.0F;
            float var9 = (var5 * 30.0F + var6 * 70.0F) / 100.0F;
            float var10 = (var5 * 30.0F + var7 * 70.0F) / 100.0F;
            var5 = var8;
            var6 = var9;
            var7 = var10;
        }

        var3.color(var5, var6, var7);
        double var19 = var2.getX();
        double var20 = var2.getY();
        double var12 = var2.getZ();
        Sprite var14 = var1.getSprite(Direction.NORTH);
        float var15 = 0.125F;
        this.tesselateEastFace(var1, var19 - 1.0 + var15, var20, var12, var14);
        this.tesselateWestFace(var1, var19 + 1.0 - var15, var20, var12, var14);
        this.tesselateSouthFace(var1, var19, var20, var12 - 1.0 + var15, var14);
        this.tesselateNorthFace(var1, var19, var20, var12 + 1.0 - var15, var14);
        Sprite var16 = CauldronBlock.getHorizontalSprite("inner");
        this.tesselateTopFace(var1, var19, var20 - 1.0 + 0.25, var12, var16);
        this.tesselateBottomFace(var1, var19, var20 + 1.0 - 0.75, var12, var16);
        int var17 = this.world.getBlockMetadata(var2);
        if (var17 > 0) {
            Sprite var18 = LiquidBlock.getSprite("water_still");
            this.tesselateTopFace(var1, var19, var20 - 1.0 + CauldronBlock.getHeightOfLevel(var17), var12, var18);
        }

        return true;
    }

    private boolean tesselateFlowerPot(FlowerPotBlock var1, BlockPos var2) {
        this.tesselateBlock(var1, var2);
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        int var4 = var1.getColor(this.world, var2);
        Sprite var5 = this.getSprite(var1, Direction.DOWN);
        float var6 = (var4 >> 16 & 0xFF) / 255.0F;
        float var7 = (var4 >> 8 & 0xFF) / 255.0F;
        float var8 = (var4 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var9 = (var6 * 30.0F + var7 * 59.0F + var8 * 11.0F) / 100.0F;
            float var10 = (var6 * 30.0F + var7 * 70.0F) / 100.0F;
            float var11 = (var6 * 30.0F + var8 * 70.0F) / 100.0F;
            var6 = var9;
            var7 = var10;
            var8 = var11;
        }

        var3.color(var6, var7, var8);
        double var29 = var2.getX();
        double var30 = var2.getY();
        double var13 = var2.getZ();
        float var15 = 0.1865F;
        this.tesselateEastFace(var1, var29 - 0.5 + var15, var30, var13, var5);
        this.tesselateWestFace(var1, var29 + 0.5 - var15, var30, var13, var5);
        this.tesselateSouthFace(var1, var29, var30, var13 - 0.5 + var15, var5);
        this.tesselateNorthFace(var1, var29, var30, var13 + 0.5 - var15, var5);
        this.tesselateTopFace(var1, var29, var30 - 0.5 + var15 + 0.1875, var13, this.getTopSprite(Blocks.DIRT));
        BlockEntity var16 = this.world.getBlockEntity(var2);
        if (var16 != null && var16 instanceof FlowerPotBlockEntity) {
            Item var17 = ((FlowerPotBlockEntity)var16).getPlant();
            int var18 = ((FlowerPotBlockEntity)var16).getMetadata();
            if (var17 instanceof BlockItem) {
                Block var19 = Block.byItem(var17);
                int var20 = var19.getRenderType();
                float var21 = 0.0F;
                float var22 = 4.0F;
                float var23 = 0.0F;
                var3.addOffset(var21 / 16.0F, var22 / 16.0F, var23 / 16.0F);
                var4 = var19.getColor(this.world, var2);
                if (var4 != 16777215) {
                    var6 = (var4 >> 16 & 0xFF) / 255.0F;
                    var7 = (var4 >> 8 & 0xFF) / 255.0F;
                    var8 = (var4 & 0xFF) / 255.0F;
                    var3.color(var6, var7, var8);
                }

                if (var20 == 1) {
                    this.tesselateCross(this.getSprite(var19, Direction.DOWN, var18), var29, var30, var13, 0.75F);
                } else if (var20 == 13) {
                    this.renderFaceAlways = true;
                    float var24 = 0.125F;
                    this.prepare(0.5F - var24, 0.0, 0.5F - var24, 0.5F + var24, 0.25, 0.5F + var24);
                    this.tesselateBlock(var19, var2);
                    this.prepare(0.5F - var24, 0.25, 0.5F - var24, 0.5F + var24, 0.5, 0.5F + var24);
                    this.tesselateBlock(var19, var2);
                    this.prepare(0.5F - var24, 0.5, 0.5F - var24, 0.5F + var24, 0.75, 0.5F + var24);
                    this.tesselateBlock(var19, var2);
                    this.renderFaceAlways = false;
                    this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                }

                var3.addOffset(-var21 / 16.0F, -var22 / 16.0F, -var23 / 16.0F);
            }
        }

        return true;
    }

    private boolean tesselateAnvil(AnvilBlock var1, BlockPos var2) {
        return this.tesselateAnvil(var1, var2, this.world.getBlockMetadata(var2));
    }

    public boolean tesselateAnvil(AnvilBlock var1, BlockPos var2, int var3) {
        Tesselator var4 = Tesselator.INSTANCE;
        var4.brightness(var1.getLightColor(this.world, var2));
        int var5 = var1.getColor(this.world, var2);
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

        var4.color(var6, var7, var8);
        return this.tesselateAnvil(var1, var2, var3, false);
    }

    private boolean tesselateAnvil(AnvilBlock var1, BlockPos var2, int var3, boolean var4) {
        int var5 = var4 ? 0 : var3 & 3;
        Direction var6 = Direction.byIdHorizontal(var5);
        boolean var7 = false;
        float var8 = 0.0F;
        switch (var6) {
            case NORTH:
                this.westFaceRotation = 1;
                this.eastFaceRotation = 2;
                break;
            case SOUTH:
                this.westFaceRotation = 2;
                this.eastFaceRotation = 1;
                this.topFaceRotation = 3;
                this.bottomFaceRotation = 3;
                break;
            case EAST:
                this.northFaceRotation = 2;
                this.southFaceRotation = 1;
                this.topFaceRotation = 1;
                this.bottomFaceRotation = 2;
                var7 = true;
                break;
            case WEST:
                this.northFaceRotation = 1;
                this.southFaceRotation = 2;
                this.topFaceRotation = 2;
                this.bottomFaceRotation = 1;
                var7 = true;
        }

        var8 = this.tesselateAnvilPart(var1, var2, 0, var8, 0.75F, 0.25F, 0.75F, var7, var4, var3);
        var8 = this.tesselateAnvilPart(var1, var2, 1, var8, 0.5F, 0.0625F, 0.625F, var7, var4, var3);
        var8 = this.tesselateAnvilPart(var1, var2, 2, var8, 0.25F, 0.3125F, 0.5F, var7, var4, var3);
        var8 = this.tesselateAnvilPart(var1, var2, 3, var8, 0.625F, 0.375F, 1.0F, var7, var4, var3);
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
        AnvilBlock var1, BlockPos var2, int var3, float var4, float var5, float var6, float var7, boolean var8, boolean var9, int var10
    ) {
        if (var8) {
            float var11 = var5;
            var5 = var7;
            var7 = var11;
        }

        var5 /= 2.0F;
        var7 /= 2.0F;
        var1.currentRenderPart = var3;
        this.prepare(0.5F - var5, var4, 0.5F - var7, 0.5F + var5, var4 + var6, 0.5F + var7);
        if (var9) {
            Tesselator var14 = Tesselator.INSTANCE;
            var14.begin();
            var14.normal(0.0F, -1.0F, 0.0F);
            this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN, var10));
            var14.end();
            var14.begin();
            var14.normal(0.0F, 1.0F, 0.0F);
            this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP, var10));
            var14.end();
            var14.begin();
            var14.normal(0.0F, 0.0F, -1.0F);
            this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH, var10));
            var14.end();
            var14.begin();
            var14.normal(0.0F, 0.0F, 1.0F);
            this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH, var10));
            var14.end();
            var14.begin();
            var14.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST, var10));
            var14.end();
            var14.begin();
            var14.normal(1.0F, 0.0F, 0.0F);
            this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST, var10));
            var14.end();
        } else {
            this.tesselateBlock(var1, var2);
        }

        return var4 + var6;
    }

    public boolean tesselateTorch(Block var1, BlockPos var2) {
        int var3 = this.world.getBlockMetadata(var2);
        Tesselator var4 = Tesselator.INSTANCE;
        var4.brightness(var1.getLightColor(this.world, var2));
        var4.color(1.0F, 1.0F, 1.0F);
        double var5 = var2.getX();
        double var7 = var2.getY();
        double var9 = var2.getZ();
        double var11 = 0.4F;
        double var13 = 0.5 - var11;
        double var15 = 0.2F;
        if (var3 == 1) {
            this.tesselateTorch(var1, var5 - var13, var7 + var15, var9, -var11, 0.0, 0);
        } else if (var3 == 2) {
            this.tesselateTorch(var1, var5 + var13, var7 + var15, var9, var11, 0.0, 0);
        } else if (var3 == 3) {
            this.tesselateTorch(var1, var5, var7 + var15, var9 - var13, 0.0, -var11, 0);
        } else if (var3 == 4) {
            this.tesselateTorch(var1, var5, var7 + var15, var9 + var13, 0.0, var11, 0);
        } else {
            this.tesselateTorch(var1, var5, var7, var9, 0.0, 0.0, 0);
        }

        return true;
    }

    private boolean tesselateRepeater(RepeaterBlock var1, BlockPos var2) {
        int var3 = this.world.getBlockMetadata(var2);
        Direction var4 = Direction.byIdHorizontal(var3 & 3);
        int var5 = (var3 & 12) >> 2;
        Tesselator var6 = Tesselator.INSTANCE;
        var6.brightness(var1.getLightColor(this.world, var2));
        var6.color(1.0F, 1.0F, 1.0F);
        double var7 = -0.1875;
        boolean var9 = var1.isLocked(this.world, var2, var3);
        double var10 = 0.0;
        double var12 = 0.0;
        double var14 = 0.0;
        double var16 = 0.0;
        switch (var4) {
            case NORTH:
                var16 = 0.3125;
                var12 = -RepeaterBlock.RANDOM_DISPLAY[var5];
                break;
            case SOUTH:
                var16 = -0.3125;
                var12 = RepeaterBlock.RANDOM_DISPLAY[var5];
                break;
            case EAST:
                var14 = -0.3125;
                var10 = RepeaterBlock.RANDOM_DISPLAY[var5];
                break;
            case WEST:
                var14 = 0.3125;
                var10 = -RepeaterBlock.RANDOM_DISPLAY[var5];
        }

        double var18 = var2.getX();
        double var20 = var2.getY();
        double var22 = var2.getZ();
        if (!var9) {
            this.tesselateTorch(var1, var18 + var10, var20 + var7, var22 + var12, 0.0, 0.0, 0);
        } else {
            Sprite var24 = this.getTopSprite(Blocks.BEDROCK);
            this.setForcedSprite(var24);
            float var25 = 2.0F;
            float var26 = 14.0F;
            float var27 = 7.0F;
            float var28 = 9.0F;
            switch (var4) {
                case EAST:
                case WEST:
                    var25 = 7.0F;
                    var26 = 9.0F;
                    var27 = 2.0F;
                    var28 = 14.0F;
                case NORTH:
                case SOUTH:
                default:
                    this.prepare(var25 / 16.0F + var10, 0.125, var27 / 16.0F + var12, var26 / 16.0F + var10, 0.25, var28 / 16.0F + var12);
                    double var29 = var24.getU(var25);
                    double var31 = var24.getV(var27);
                    double var33 = var24.getU(var26);
                    double var35 = var24.getV(var28);
                    var6.vertex(var18 + var25 / 16.0F + var10, var20 + 0.25, var22 + var27 / 16.0F + var12, var29, var31);
                    var6.vertex(var18 + var25 / 16.0F + var10, var20 + 0.25, var22 + var28 / 16.0F + var12, var29, var35);
                    var6.vertex(var18 + var26 / 16.0F + var10, var20 + 0.25, var22 + var28 / 16.0F + var12, var33, var35);
                    var6.vertex(var18 + var26 / 16.0F + var10, var20 + 0.25, var22 + var27 / 16.0F + var12, var33, var31);
                    this.tesselateBlock(var1, var2);
                    this.prepare(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
                    this.clearForcedSprite();
            }
        }

        var6.brightness(var1.getLightColor(this.world, var2));
        var6.color(1.0F, 1.0F, 1.0F);
        this.tesselateTorch(var1, var18 + var14, var20 + var7, var22 + var16, 0.0, 0.0, 0);
        this.tesselateDiode(var1, var2);
        return true;
    }

    private boolean tesselateComparator(ComparatorBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        int var4 = this.world.getBlockMetadata(var2);
        Direction var5 = Direction.byIdHorizontal(var4 & 3);
        double var6 = 0.0;
        double var8 = -0.1875;
        double var10 = 0.0;
        double var12 = 0.0;
        double var14 = 0.0;
        Sprite var16;
        if (var1.isInCompareMode(var4)) {
            var16 = Blocks.REDSTONE_TORCH.getSprite(Direction.DOWN);
        } else {
            var8 -= 0.1875;
            var16 = Blocks.UNLIT_REDSTONE_TORCH.getSprite(Direction.DOWN);
        }

        switch (var5) {
            case NORTH:
                var10 = 0.3125;
                var14 = -1.0;
                break;
            case SOUTH:
                var10 = -0.3125;
                var14 = 1.0;
                break;
            case EAST:
                var6 = -0.3125;
                var12 = 1.0;
                break;
            case WEST:
                var6 = 0.3125;
                var12 = -1.0;
        }

        double var17 = var2.getX();
        double var19 = var2.getY();
        double var21 = var2.getZ();
        this.tesselateTorch(var1, var17 + 0.25 * var12 + 0.1875 * var14, var19 - 0.1875, var21 + 0.25 * var14 + 0.1875 * var12, 0.0, 0.0, var4);
        this.tesselateTorch(var1, var17 + 0.25 * var12 + -0.1875 * var14, var19 - 0.1875, var21 + 0.25 * var14 + -0.1875 * var12, 0.0, 0.0, var4);
        this.setForcedSprite(var16);
        this.tesselateTorch(var1, var17 + var6, var19 + var8, var21 + var10, 0.0, 0.0, var4);
        this.clearForcedSprite();
        this.tesselateDiodeBase(var1, var2, var5);
        return true;
    }

    private boolean tesselateDiode(DiodeBlock var1, BlockPos var2) {
        this.tesselateDiodeBase(var1, var2, Direction.byIdHorizontal(this.world.getBlockMetadata(var2) & 3));
        return true;
    }

    private void tesselateDiodeBase(DiodeBlock var1, BlockPos var2, Direction var3) {
        this.tesselateBlock(var1, var2);
        Tesselator var4 = Tesselator.INSTANCE;
        var4.brightness(var1.getLightColor(this.world, var2));
        var4.color(1.0F, 1.0F, 1.0F);
        int var5 = this.world.getBlockMetadata(var2);
        Sprite var6 = this.getSprite(var1, Direction.UP, var5);
        double var7 = var6.getUMin();
        double var9 = var6.getUMax();
        double var11 = var6.getVMin();
        double var13 = var6.getVMax();
        double var15 = var2.getX();
        double var17 = var2.getY();
        double var19 = var2.getZ();
        double var21 = 0.125;
        double var23 = var15 + 1.0;
        double var25 = var15 + 1.0;
        double var27 = var15 + 0.0;
        double var29 = var15 + 0.0;
        double var31 = var19 + 0.0;
        double var33 = var19 + 1.0;
        double var35 = var19 + 1.0;
        double var37 = var19 + 0.0;
        double var39 = var17 + var21;
        if (var3 == Direction.NORTH) {
            var23 = var25 = var15 + 0.0;
            var27 = var29 = var15 + 1.0;
            var31 = var37 = var19 + 1.0;
            var33 = var35 = var19 + 0.0;
        } else if (var3 == Direction.EAST) {
            var23 = var29 = var15 + 0.0;
            var25 = var27 = var15 + 1.0;
            var31 = var33 = var19 + 0.0;
            var35 = var37 = var19 + 1.0;
        } else if (var3 == Direction.WEST) {
            var23 = var29 = var15 + 1.0;
            var25 = var27 = var15 + 0.0;
            var31 = var33 = var19 + 1.0;
            var35 = var37 = var19 + 0.0;
        }

        var4.vertex(var29, var39, var37, var7, var11);
        var4.vertex(var27, var39, var35, var7, var13);
        var4.vertex(var25, var39, var33, var9, var13);
        var4.vertex(var23, var39, var31, var9, var11);
    }

    public void renderExtendedPistonBase(Block var1, BlockPos var2) {
        this.renderFaceAlways = true;
        this.tesselatePistonBase(var1, var2, true);
        this.renderFaceAlways = false;
    }

    private boolean tesselatePistonBase(Block var1, BlockPos var2, boolean var3) {
        int var4 = this.world.getBlockMetadata(var2);
        boolean var5 = var3 || (var4 & 8) != 0;
        Direction var6 = PistonBaseBlock.getFacing(var4);
        float var7 = 0.25F;
        if (var5) {
            if (var6 != null) {
                switch (var6) {
                    case NORTH:
                        this.westFaceRotation = 1;
                        this.eastFaceRotation = 2;
                        this.prepare(0.0, 0.0, 0.25, 1.0, 1.0, 1.0);
                        break;
                    case SOUTH:
                        this.westFaceRotation = 2;
                        this.eastFaceRotation = 1;
                        this.topFaceRotation = 3;
                        this.bottomFaceRotation = 3;
                        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 0.75);
                        break;
                    case EAST:
                        this.northFaceRotation = 2;
                        this.southFaceRotation = 1;
                        this.topFaceRotation = 1;
                        this.bottomFaceRotation = 2;
                        this.prepare(0.0, 0.0, 0.0, 0.75, 1.0, 1.0);
                        break;
                    case WEST:
                        this.northFaceRotation = 1;
                        this.southFaceRotation = 2;
                        this.topFaceRotation = 2;
                        this.bottomFaceRotation = 1;
                        this.prepare(0.25, 0.0, 0.0, 1.0, 1.0, 1.0);
                        break;
                    case DOWN:
                        this.northFaceRotation = 3;
                        this.southFaceRotation = 3;
                        this.westFaceRotation = 3;
                        this.eastFaceRotation = 3;
                        this.prepare(0.0, 0.25, 0.0, 1.0, 1.0, 1.0);
                        break;
                    case UP:
                        this.prepare(0.0, 0.0, 0.0, 1.0, 0.75, 1.0);
                }
            }

            ((PistonBaseBlock)var1)
                .setShapeForRendering((float)this.minX, (float)this.minY, (float)this.minZ, (float)this.maxX, (float)this.maxY, (float)this.maxZ);
            this.tesselateBlock(var1, var2);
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
            if (var6 != null) {
                switch (var6) {
                    case NORTH:
                        this.westFaceRotation = 1;
                        this.eastFaceRotation = 2;
                        break;
                    case SOUTH:
                        this.westFaceRotation = 2;
                        this.eastFaceRotation = 1;
                        this.topFaceRotation = 3;
                        this.bottomFaceRotation = 3;
                        break;
                    case EAST:
                        this.northFaceRotation = 2;
                        this.southFaceRotation = 1;
                        this.topFaceRotation = 1;
                        this.bottomFaceRotation = 2;
                        break;
                    case WEST:
                        this.northFaceRotation = 1;
                        this.southFaceRotation = 2;
                        this.topFaceRotation = 2;
                        this.bottomFaceRotation = 1;
                        break;
                    case DOWN:
                        this.northFaceRotation = 3;
                        this.southFaceRotation = 3;
                        this.westFaceRotation = 3;
                        this.eastFaceRotation = 3;
                    case UP:
                }
            }

            this.tesselateBlock(var1, var2);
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

    public void renderPistonHead(Block var1, BlockPos var2, boolean var3) {
        this.renderFaceAlways = true;
        this.tesselatePistonHead(var1, var2, var3);
        this.renderFaceAlways = false;
    }

    private boolean tesselatePistonHead(Block var1, BlockPos var2, boolean var3) {
        int var4 = this.world.getBlockMetadata(var2);
        Direction var5 = PistonHeadBlock.getFacing(var4);
        float var6 = 0.25F;
        float var7 = 0.375F;
        float var8 = 0.625F;
        float var9 = var3 ? 1.0F : 0.5F;
        double var10 = var3 ? 16.0 : 8.0;
        double var12 = var2.getX();
        double var14 = var2.getY();
        double var16 = var2.getZ();
        if (var5 != null) {
            switch (var5) {
                case NORTH:
                    this.westFaceRotation = 1;
                    this.eastFaceRotation = 2;
                    this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 0.25);
                    this.tesselateBlock(var1, var2);
                    this.tesselatePistonSideY(var12 + 0.375, var12 + 0.375, var14 + 0.625, var14 + 0.375, var16 + 0.25, var16 + 0.25 + var9, 0.6F, var10);
                    this.tesselatePistonSideY(var12 + 0.625, var12 + 0.625, var14 + 0.375, var14 + 0.625, var16 + 0.25, var16 + 0.25 + var9, 0.6F, var10);
                    this.tesselatePistonSideY(var12 + 0.375, var12 + 0.625, var14 + 0.375, var14 + 0.375, var16 + 0.25, var16 + 0.25 + var9, 0.5F, var10);
                    this.tesselatePistonSideY(var12 + 0.625, var12 + 0.375, var14 + 0.625, var14 + 0.625, var16 + 0.25, var16 + 0.25 + var9, 1.0F, var10);
                    break;
                case SOUTH:
                    this.westFaceRotation = 2;
                    this.eastFaceRotation = 1;
                    this.topFaceRotation = 3;
                    this.bottomFaceRotation = 3;
                    this.prepare(0.0, 0.0, 0.75, 1.0, 1.0, 1.0);
                    this.tesselateBlock(var1, var2);
                    this.tesselatePistonSideY(
                        var12 + 0.375, var12 + 0.375, var14 + 0.625, var14 + 0.375, var16 - 0.25 + 1.0 - var9, var16 - 0.25 + 1.0, 0.6F, var10
                    );
                    this.tesselatePistonSideY(
                        var12 + 0.625, var12 + 0.625, var14 + 0.375, var14 + 0.625, var16 - 0.25 + 1.0 - var9, var16 - 0.25 + 1.0, 0.6F, var10
                    );
                    this.tesselatePistonSideY(
                        var12 + 0.375, var12 + 0.625, var14 + 0.375, var14 + 0.375, var16 - 0.25 + 1.0 - var9, var16 - 0.25 + 1.0, 0.5F, var10
                    );
                    this.tesselatePistonSideY(
                        var12 + 0.625, var12 + 0.375, var14 + 0.625, var14 + 0.625, var16 - 0.25 + 1.0 - var9, var16 - 0.25 + 1.0, 1.0F, var10
                    );
                    break;
                case EAST:
                    this.northFaceRotation = 2;
                    this.southFaceRotation = 1;
                    this.topFaceRotation = 1;
                    this.bottomFaceRotation = 2;
                    this.prepare(0.75, 0.0, 0.0, 1.0, 1.0, 1.0);
                    this.tesselateBlock(var1, var2);
                    this.tesselatePistonSideZ(
                        var12 - 0.25 + 1.0 - var9, var12 - 0.25 + 1.0, var14 + 0.375, var14 + 0.375, var16 + 0.625, var16 + 0.375, 0.5F, var10
                    );
                    this.tesselatePistonSideZ(
                        var12 - 0.25 + 1.0 - var9, var12 - 0.25 + 1.0, var14 + 0.625, var14 + 0.625, var16 + 0.375, var16 + 0.625, 1.0F, var10
                    );
                    this.tesselatePistonSideZ(
                        var12 - 0.25 + 1.0 - var9, var12 - 0.25 + 1.0, var14 + 0.375, var14 + 0.625, var16 + 0.375, var16 + 0.375, 0.6F, var10
                    );
                    this.tesselatePistonSideZ(
                        var12 - 0.25 + 1.0 - var9, var12 - 0.25 + 1.0, var14 + 0.625, var14 + 0.375, var16 + 0.625, var16 + 0.625, 0.6F, var10
                    );
                    break;
                case WEST:
                    this.northFaceRotation = 1;
                    this.southFaceRotation = 2;
                    this.topFaceRotation = 2;
                    this.bottomFaceRotation = 1;
                    this.prepare(0.0, 0.0, 0.0, 0.25, 1.0, 1.0);
                    this.tesselateBlock(var1, var2);
                    this.tesselatePistonSideZ(var12 + 0.25, var12 + 0.25 + var9, var14 + 0.375, var14 + 0.375, var16 + 0.625, var16 + 0.375, 0.5F, var10);
                    this.tesselatePistonSideZ(var12 + 0.25, var12 + 0.25 + var9, var14 + 0.625, var14 + 0.625, var16 + 0.375, var16 + 0.625, 1.0F, var10);
                    this.tesselatePistonSideZ(var12 + 0.25, var12 + 0.25 + var9, var14 + 0.375, var14 + 0.625, var16 + 0.375, var16 + 0.375, 0.6F, var10);
                    this.tesselatePistonSideZ(var12 + 0.25, var12 + 0.25 + var9, var14 + 0.625, var14 + 0.375, var16 + 0.625, var16 + 0.625, 0.6F, var10);
                    break;
                case DOWN:
                    this.northFaceRotation = 3;
                    this.southFaceRotation = 3;
                    this.westFaceRotation = 3;
                    this.eastFaceRotation = 3;
                    this.prepare(0.0, 0.0, 0.0, 1.0, 0.25, 1.0);
                    this.tesselateBlock(var1, var2);
                    this.tesselatePistonSideX(var12 + 0.375, var12 + 0.625, var14 + 0.25, var14 + 0.25 + var9, var16 + 0.625, var16 + 0.625, 0.8F, var10);
                    this.tesselatePistonSideX(var12 + 0.625, var12 + 0.375, var14 + 0.25, var14 + 0.25 + var9, var16 + 0.375, var16 + 0.375, 0.8F, var10);
                    this.tesselatePistonSideX(var12 + 0.375, var12 + 0.375, var14 + 0.25, var14 + 0.25 + var9, var16 + 0.375, var16 + 0.625, 0.6F, var10);
                    this.tesselatePistonSideX(var12 + 0.625, var12 + 0.625, var14 + 0.25, var14 + 0.25 + var9, var16 + 0.625, var16 + 0.375, 0.6F, var10);
                    break;
                case UP:
                    this.prepare(0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
                    this.tesselateBlock(var1, var2);
                    this.tesselatePistonSideX(
                        var12 + 0.375, var12 + 0.625, var14 - 0.25 + 1.0 - var9, var14 - 0.25 + 1.0, var16 + 0.625, var16 + 0.625, 0.8F, var10
                    );
                    this.tesselatePistonSideX(
                        var12 + 0.625, var12 + 0.375, var14 - 0.25 + 1.0 - var9, var14 - 0.25 + 1.0, var16 + 0.375, var16 + 0.375, 0.8F, var10
                    );
                    this.tesselatePistonSideX(
                        var12 + 0.375, var12 + 0.375, var14 - 0.25 + 1.0 - var9, var14 - 0.25 + 1.0, var16 + 0.375, var16 + 0.625, 0.6F, var10
                    );
                    this.tesselatePistonSideX(
                        var12 + 0.625, var12 + 0.625, var14 - 0.25 + 1.0 - var9, var14 - 0.25 + 1.0, var16 + 0.625, var16 + 0.375, 0.6F, var10
                    );
            }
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

    public boolean tesselateLever(Block var1, BlockPos var2) {
        int var3 = this.world.getBlockMetadata(var2);
        int var4 = var3 & 7;
        boolean var5 = (var3 & 8) > 0;
        Tesselator var6 = Tesselator.INSTANCE;
        boolean var7 = this.hasForcedSprite();
        if (!var7) {
            this.setForcedSprite(this.getTopSprite(Blocks.COBBLESTONE));
        }

        float var8 = 0.25F;
        float var9 = 0.1875F;
        float var10 = 0.1875F;
        if (var4 == 5) {
            this.prepare(0.5F - var9, 0.0, 0.5F - var8, 0.5F + var9, var10, 0.5F + var8);
        } else if (var4 == 6) {
            this.prepare(0.5F - var8, 0.0, 0.5F - var9, 0.5F + var8, var10, 0.5F + var9);
        } else if (var4 == 4) {
            this.prepare(0.5F - var9, 0.5F - var8, 1.0F - var10, 0.5F + var9, 0.5F + var8, 1.0);
        } else if (var4 == 3) {
            this.prepare(0.5F - var9, 0.5F - var8, 0.0, 0.5F + var9, 0.5F + var8, var10);
        } else if (var4 == 2) {
            this.prepare(1.0F - var10, 0.5F - var8, 0.5F - var9, 1.0, 0.5F + var8, 0.5F + var9);
        } else if (var4 == 1) {
            this.prepare(0.0, 0.5F - var8, 0.5F - var9, var10, 0.5F + var8, 0.5F + var9);
        } else if (var4 == 0) {
            this.prepare(0.5F - var8, 1.0F - var10, 0.5F - var9, 0.5F + var8, 1.0, 0.5F + var9);
        } else if (var4 == 7) {
            this.prepare(0.5F - var9, 1.0F - var10, 0.5F - var8, 0.5F + var9, 1.0, 0.5F + var8);
        }

        this.tesselateBlock(var1, var2);
        if (!var7) {
            this.clearForcedSprite();
        }

        var6.brightness(var1.getLightColor(this.world, var2));
        var6.color(1.0F, 1.0F, 1.0F);
        Sprite var11 = this.getSprite(var1, Direction.DOWN);
        if (this.hasForcedSprite()) {
            var11 = this.forcedSprite;
        }

        double var12 = var11.getUMin();
        double var14 = var11.getVMin();
        double var16 = var11.getUMax();
        double var18 = var11.getVMax();
        Vec3d[] var20 = new Vec3d[8];
        float var21 = 0.0625F;
        float var22 = 0.0625F;
        float var23 = 0.625F;
        var20[0] = new Vec3d(-var21, 0.0, -var22);
        var20[1] = new Vec3d(var21, 0.0, -var22);
        var20[2] = new Vec3d(var21, 0.0, var22);
        var20[3] = new Vec3d(-var21, 0.0, var22);
        var20[4] = new Vec3d(-var21, var23, -var22);
        var20[5] = new Vec3d(var21, var23, -var22);
        var20[6] = new Vec3d(var21, var23, var22);
        var20[7] = new Vec3d(-var21, var23, var22);
        double var24 = var2.getX();
        double var26 = var2.getY();
        double var28 = var2.getZ();

        for (int var30 = 0; var30 < 8; var30++) {
            if (var5) {
                var20[var30] = var20[var30].subtract(0.0, 0.0, 0.0625);
                var20[var30] = var20[var30].rotateX((float) Math.PI * 2.0F / 9.0F);
            } else {
                var20[var30] = var20[var30].add(0.0, 0.0, 0.0625);
                var20[var30] = var20[var30].rotateX((float) -Math.PI * 2.0F / 9.0F);
            }

            if (var4 == 0 || var4 == 7) {
                var20[var30] = var20[var30].rotateZ((float) Math.PI);
            }

            if (var4 == 6 || var4 == 0) {
                var20[var30] = var20[var30].rotateY((float) (Math.PI / 2));
            }

            if (var4 > 0 && var4 < 5) {
                var20[var30] = var20[var30].subtract(0.0, 0.375, 0.0);
                var20[var30] = var20[var30].rotateX((float) (Math.PI / 2));
                if (var4 == 4) {
                    var20[var30] = var20[var30].rotateY(0.0F);
                }

                if (var4 == 3) {
                    var20[var30] = var20[var30].rotateY((float) Math.PI);
                }

                if (var4 == 2) {
                    var20[var30] = var20[var30].rotateY((float) (Math.PI / 2));
                }

                if (var4 == 1) {
                    var20[var30] = var20[var30].rotateY((float) (-Math.PI / 2));
                }

                var20[var30] = var20[var30].add(var24 + 0.5, var26 + 0.5, var28 + 0.5);
            } else if (var4 != 0 && var4 != 7) {
                var20[var30] = var20[var30].add(var24 + 0.5, var26 + 0.125, var28 + 0.5);
            } else {
                var20[var30] = var20[var30].add(var24 + 0.5, var26 + 0.875, var28 + 0.5);
            }
        }

        Vec3d var35 = null;
        Vec3d var31 = null;
        Vec3d var32 = null;
        Vec3d var33 = null;

        for (int var34 = 0; var34 < 6; var34++) {
            if (var34 == 0) {
                var12 = var11.getU(7.0);
                var14 = var11.getV(6.0);
                var16 = var11.getU(9.0);
                var18 = var11.getV(8.0);
            } else if (var34 == 2) {
                var12 = var11.getU(7.0);
                var14 = var11.getV(6.0);
                var16 = var11.getU(9.0);
                var18 = var11.getVMax();
            }

            if (var34 == 0) {
                var35 = var20[0];
                var31 = var20[1];
                var32 = var20[2];
                var33 = var20[3];
            } else if (var34 == 1) {
                var35 = var20[7];
                var31 = var20[6];
                var32 = var20[5];
                var33 = var20[4];
            } else if (var34 == 2) {
                var35 = var20[1];
                var31 = var20[0];
                var32 = var20[4];
                var33 = var20[5];
            } else if (var34 == 3) {
                var35 = var20[2];
                var31 = var20[1];
                var32 = var20[5];
                var33 = var20[6];
            } else if (var34 == 4) {
                var35 = var20[3];
                var31 = var20[2];
                var32 = var20[6];
                var33 = var20[7];
            } else if (var34 == 5) {
                var35 = var20[0];
                var31 = var20[3];
                var32 = var20[7];
                var33 = var20[4];
            }

            var6.vertex(var35.x, var35.y, var35.z, var12, var18);
            var6.vertex(var31.x, var31.y, var31.z, var16, var18);
            var6.vertex(var32.x, var32.y, var32.z, var16, var14);
            var6.vertex(var33.x, var33.y, var33.z, var12, var14);
        }

        return true;
    }

    public boolean tesselateTripwireHook(Block var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        int var4 = this.world.getBlockMetadata(var2);
        Direction var5 = Direction.byIdHorizontal(var4 & 3);
        boolean var6 = (var4 & 4) == 4;
        boolean var7 = (var4 & 8) == 8;
        boolean var8 = !World.hasSolidTop(this.world, var2.down());
        boolean var9 = this.hasForcedSprite();
        if (!var9) {
            this.setForcedSprite(this.getTopSprite(Blocks.PLANKS));
        }

        float var10 = 0.25F;
        float var11 = 0.125F;
        float var12 = 0.125F;
        float var13 = 0.3F - var10;
        float var14 = 0.3F + var10;
        if (var5 == Direction.NORTH) {
            this.prepare(0.5F - var11, var13, 1.0F - var12, 0.5F + var11, var14, 1.0);
        } else if (var5 == Direction.SOUTH) {
            this.prepare(0.5F - var11, var13, 0.0, 0.5F + var11, var14, var12);
        } else if (var5 == Direction.WEST) {
            this.prepare(1.0F - var12, var13, 0.5F - var11, 1.0, var14, 0.5F + var11);
        } else if (var5 == Direction.EAST) {
            this.prepare(0.0, var13, 0.5F - var11, var12, var14, 0.5F + var11);
        }

        this.tesselateBlock(var1, var2);
        if (!var9) {
            this.clearForcedSprite();
        }

        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        Sprite var15 = this.getSprite(var1, Direction.DOWN);
        if (this.hasForcedSprite()) {
            var15 = this.forcedSprite;
        }

        double var16 = var15.getUMin();
        double var18 = var15.getVMin();
        double var20 = var15.getUMax();
        double var22 = var15.getVMax();
        Vec3d[] var24 = new Vec3d[8];
        float var25 = 0.046875F;
        float var26 = 0.046875F;
        float var27 = 0.3125F;
        var24[0] = new Vec3d(-var25, 0.0, -var26);
        var24[1] = new Vec3d(var25, 0.0, -var26);
        var24[2] = new Vec3d(var25, 0.0, var26);
        var24[3] = new Vec3d(-var25, 0.0, var26);
        var24[4] = new Vec3d(-var25, var27, -var26);
        var24[5] = new Vec3d(var25, var27, -var26);
        var24[6] = new Vec3d(var25, var27, var26);
        var24[7] = new Vec3d(-var25, var27, var26);
        double var28 = var2.getX();
        double var30 = var2.getY();
        double var32 = var2.getZ();

        for (int var34 = 0; var34 < 8; var34++) {
            var24[var34] = var24[var34].add(0.0, 0.0, 0.0625);
            if (var7) {
                var24[var34] = var24[var34].rotateX((float) (Math.PI / 6));
                var24[var34] = var24[var34].subtract(0.0, 0.4375, 0.0);
            } else if (var6) {
                var24[var34] = var24[var34].rotateX(0.08726647F);
                var24[var34] = var24[var34].subtract(0.0, 0.4375, 0.0);
            } else {
                var24[var34] = var24[var34].rotateX((float) -Math.PI * 2.0F / 9.0F);
                var24[var34] = var24[var34].subtract(0.0, 0.375, 0.0);
            }

            var24[var34] = var24[var34].rotateX((float) (Math.PI / 2));
            if (var5 == Direction.NORTH) {
                var24[var34] = var24[var34].rotateY(0.0F);
            }

            if (var5 == Direction.SOUTH) {
                var24[var34] = var24[var34].rotateY((float) Math.PI);
            }

            if (var5 == Direction.WEST) {
                var24[var34] = var24[var34].rotateY((float) (Math.PI / 2));
            }

            if (var5 == Direction.EAST) {
                var24[var34] = var24[var34].rotateY((float) (-Math.PI / 2));
            }

            var24[var34] = var24[var34].add(var28 + 0.5, var30 + 0.3125, var32 + 0.5);
        }

        Vec3d var64 = null;
        Vec3d var35 = null;
        Vec3d var36 = null;
        Vec3d var37 = null;
        byte var38 = 7;
        byte var39 = 9;
        byte var40 = 9;
        byte var41 = 16;

        for (int var42 = 0; var42 < 6; var42++) {
            if (var42 == 0) {
                var64 = var24[0];
                var35 = var24[1];
                var36 = var24[2];
                var37 = var24[3];
                var16 = var15.getU(var38);
                var18 = var15.getV(var40);
                var20 = var15.getU(var39);
                var22 = var15.getV(var40 + 2);
            } else if (var42 == 1) {
                var64 = var24[7];
                var35 = var24[6];
                var36 = var24[5];
                var37 = var24[4];
            } else if (var42 == 2) {
                var64 = var24[1];
                var35 = var24[0];
                var36 = var24[4];
                var37 = var24[5];
                var16 = var15.getU(var38);
                var18 = var15.getV(var40);
                var20 = var15.getU(var39);
                var22 = var15.getV(var41);
            } else if (var42 == 3) {
                var64 = var24[2];
                var35 = var24[1];
                var36 = var24[5];
                var37 = var24[6];
            } else if (var42 == 4) {
                var64 = var24[3];
                var35 = var24[2];
                var36 = var24[6];
                var37 = var24[7];
            } else if (var42 == 5) {
                var64 = var24[0];
                var35 = var24[3];
                var36 = var24[7];
                var37 = var24[4];
            }

            var3.vertex(var64.x, var64.y, var64.z, var16, var22);
            var3.vertex(var35.x, var35.y, var35.z, var20, var22);
            var3.vertex(var36.x, var36.y, var36.z, var20, var18);
            var3.vertex(var37.x, var37.y, var37.z, var16, var18);
        }

        float var65 = 0.09375F;
        float var43 = 0.09375F;
        float var44 = 0.03125F;
        var24[0] = new Vec3d(-var65, 0.0, -var43);
        var24[1] = new Vec3d(var65, 0.0, -var43);
        var24[2] = new Vec3d(var65, 0.0, var43);
        var24[3] = new Vec3d(-var65, 0.0, var43);
        var24[4] = new Vec3d(-var65, var44, -var43);
        var24[5] = new Vec3d(var65, var44, -var43);
        var24[6] = new Vec3d(var65, var44, var43);
        var24[7] = new Vec3d(-var65, var44, var43);

        for (int var45 = 0; var45 < 8; var45++) {
            var24[var45] = var24[var45].add(0.0, 0.0, 0.21875);
            if (var7) {
                var24[var45] = var24[var45].subtract(0.0, 0.09375, 0.1625);
                var24[var45] = var24[var45].rotateX(0.0F);
            } else if (var6) {
                var24[var45] = var24[var45].add(0.0, 0.015625, -0.171875);
                var24[var45] = var24[var45].rotateX(0.17453294F);
            } else {
                var24[var45] = var24[var45].rotateX(0.87266463F);
            }

            if (var5 == Direction.NORTH) {
                var24[var45] = var24[var45].rotateY(0.0F);
            }

            if (var5 == Direction.SOUTH) {
                var24[var45] = var24[var45].rotateY((float) Math.PI);
            }

            if (var5 == Direction.WEST) {
                var24[var45] = var24[var45].rotateY((float) (Math.PI / 2));
            }

            if (var5 == Direction.EAST) {
                var24[var45] = var24[var45].rotateY((float) (-Math.PI / 2));
            }

            var24[var45] = var24[var45].add(var28 + 0.5, var30 + 0.3125, var32 + 0.5);
        }

        byte var66 = 5;
        byte var46 = 11;
        byte var47 = 3;
        byte var48 = 9;

        for (int var49 = 0; var49 < 6; var49++) {
            if (var49 == 0) {
                var64 = var24[0];
                var35 = var24[1];
                var36 = var24[2];
                var37 = var24[3];
                var16 = var15.getU(var66);
                var18 = var15.getV(var47);
                var20 = var15.getU(var46);
                var22 = var15.getV(var48);
            } else if (var49 == 1) {
                var64 = var24[7];
                var35 = var24[6];
                var36 = var24[5];
                var37 = var24[4];
            } else if (var49 == 2) {
                var64 = var24[1];
                var35 = var24[0];
                var36 = var24[4];
                var37 = var24[5];
                var16 = var15.getU(var66);
                var18 = var15.getV(var47);
                var20 = var15.getU(var46);
                var22 = var15.getV(var47 + 2);
            } else if (var49 == 3) {
                var64 = var24[2];
                var35 = var24[1];
                var36 = var24[5];
                var37 = var24[6];
            } else if (var49 == 4) {
                var64 = var24[3];
                var35 = var24[2];
                var36 = var24[6];
                var37 = var24[7];
            } else if (var49 == 5) {
                var64 = var24[0];
                var35 = var24[3];
                var36 = var24[7];
                var37 = var24[4];
            }

            var3.vertex(var64.x, var64.y, var64.z, var16, var22);
            var3.vertex(var35.x, var35.y, var35.z, var20, var22);
            var3.vertex(var36.x, var36.y, var36.z, var20, var18);
            var3.vertex(var37.x, var37.y, var37.z, var16, var18);
        }

        if (var6) {
            double var67 = var24[0].y;
            float var51 = 0.03125F;
            float var52 = 0.5F - var51 / 2.0F;
            float var53 = var52 + var51;
            double var54 = var15.getUMin();
            double var56 = var15.getV(2.0);
            double var58 = var15.getUMax();
            double var60 = var15.getV(4.0);
            double var62 = (var8 ? 3.5F : 1.5F) / 16.0;
            var3.color(0.75F, 0.75F, 0.75F);
            if (var5 == Direction.NORTH) {
                var3.vertex(var28 + var52, var30 + var62, var32 + 0.25, var54, var56);
                var3.vertex(var28 + var53, var30 + var62, var32 + 0.25, var54, var60);
                var3.vertex(var28 + var53, var30 + var62, var32, var58, var60);
                var3.vertex(var28 + var52, var30 + var62, var32, var58, var56);
                var3.vertex(var28 + var52, var67, var32 + 0.5, var54, var56);
                var3.vertex(var28 + var53, var67, var32 + 0.5, var54, var60);
                var3.vertex(var28 + var53, var30 + var62, var32 + 0.25, var58, var60);
                var3.vertex(var28 + var52, var30 + var62, var32 + 0.25, var58, var56);
            } else if (var5 == Direction.SOUTH) {
                var3.vertex(var28 + var52, var30 + var62, var32 + 0.75, var54, var56);
                var3.vertex(var28 + var53, var30 + var62, var32 + 0.75, var54, var60);
                var3.vertex(var28 + var53, var67, var32 + 0.5, var58, var60);
                var3.vertex(var28 + var52, var67, var32 + 0.5, var58, var56);
                var3.vertex(var28 + var52, var30 + var62, var32 + 1.0, var54, var56);
                var3.vertex(var28 + var53, var30 + var62, var32 + 1.0, var54, var60);
                var3.vertex(var28 + var53, var30 + var62, var32 + 0.75, var58, var60);
                var3.vertex(var28 + var52, var30 + var62, var32 + 0.75, var58, var56);
            } else if (var5 == Direction.WEST) {
                var3.vertex(var28, var30 + var62, var32 + var53, var54, var60);
                var3.vertex(var28 + 0.25, var30 + var62, var32 + var53, var58, var60);
                var3.vertex(var28 + 0.25, var30 + var62, var32 + var52, var58, var56);
                var3.vertex(var28, var30 + var62, var32 + var52, var54, var56);
                var3.vertex(var28 + 0.25, var30 + var62, var32 + var53, var54, var60);
                var3.vertex(var28 + 0.5, var67, var32 + var53, var58, var60);
                var3.vertex(var28 + 0.5, var67, var32 + var52, var58, var56);
                var3.vertex(var28 + 0.25, var30 + var62, var32 + var52, var54, var56);
            } else {
                var3.vertex(var28 + 0.5, var67, var32 + var53, var54, var60);
                var3.vertex(var28 + 0.75, var30 + var62, var32 + var53, var58, var60);
                var3.vertex(var28 + 0.75, var30 + var62, var32 + var52, var58, var56);
                var3.vertex(var28 + 0.5, var67, var32 + var52, var54, var56);
                var3.vertex(var28 + 0.75, var30 + var62, var32 + var53, var54, var60);
                var3.vertex(var28 + 1.0, var30 + var62, var32 + var53, var58, var60);
                var3.vertex(var28 + 1.0, var30 + var62, var32 + var52, var58, var56);
                var3.vertex(var28 + 0.75, var30 + var62, var32 + var52, var54, var56);
            }
        }

        return true;
    }

    public boolean tesselateTripwire(Block var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        Sprite var4 = this.getSprite(var1, Direction.DOWN);
        int var5 = this.world.getBlockMetadata(var2);
        boolean var6 = (var5 & 4) == 4;
        boolean var7 = (var5 & 2) == 2;
        if (this.hasForcedSprite()) {
            var4 = this.forcedSprite;
        }

        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        double var8 = var4.getUMin();
        double var10 = var4.getV(var6 ? 2.0 : 0.0);
        double var12 = var4.getUMax();
        double var14 = var4.getV(var6 ? 4.0 : 2.0);
        double var16 = (var7 ? 3.5F : 1.5F) / 16.0;
        boolean var18 = TripwireBlock.shouldConnectTo(this.world, var2, var5, Direction.WEST);
        boolean var19 = TripwireBlock.shouldConnectTo(this.world, var2, var5, Direction.EAST);
        boolean var20 = TripwireBlock.shouldConnectTo(this.world, var2, var5, Direction.NORTH);
        boolean var21 = TripwireBlock.shouldConnectTo(this.world, var2, var5, Direction.SOUTH);
        float var22 = 0.03125F;
        float var23 = 0.5F - var22 / 2.0F;
        float var24 = var23 + var22;
        double var25 = var2.getX();
        double var27 = var2.getY();
        double var29 = var2.getZ();
        if (!var20 && !var19 && !var21 && !var18) {
            var20 = true;
            var21 = true;
        }

        if (var20) {
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.25, var8, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.25, var8, var14);
            var3.vertex(var25 + var24, var27 + var16, var29, var12, var14);
            var3.vertex(var25 + var23, var27 + var16, var29, var12, var10);
            var3.vertex(var25 + var23, var27 + var16, var29, var12, var10);
            var3.vertex(var25 + var24, var27 + var16, var29, var12, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.25, var8, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.25, var8, var10);
        }

        if (var20 || var21 && !var19 && !var18) {
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.5, var8, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.5, var8, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.25, var12, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.25, var12, var10);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.25, var12, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.25, var12, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.5, var8, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.5, var8, var10);
        }

        if (var21 || var20 && !var19 && !var18) {
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.75, var8, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.75, var8, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.5, var12, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.5, var12, var10);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.5, var12, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.5, var12, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.75, var8, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.75, var8, var10);
        }

        if (var21) {
            var3.vertex(var25 + var23, var27 + var16, var29 + 1.0, var8, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 1.0, var8, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.75, var12, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.75, var12, var10);
            var3.vertex(var25 + var23, var27 + var16, var29 + 0.75, var12, var10);
            var3.vertex(var25 + var24, var27 + var16, var29 + 0.75, var12, var14);
            var3.vertex(var25 + var24, var27 + var16, var29 + 1.0, var8, var14);
            var3.vertex(var25 + var23, var27 + var16, var29 + 1.0, var8, var10);
        }

        if (var18) {
            var3.vertex(var25, var27 + var16, var29 + var24, var8, var14);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25, var27 + var16, var29 + var24, var8, var14);
        }

        if (var18 || var19 && !var20 && !var21) {
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var24, var8, var14);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 0.25, var27 + var16, var29 + var24, var8, var14);
        }

        if (var19 || var18 && !var20 && !var21) {
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var24, var8, var14);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 0.5, var27 + var16, var29 + var24, var8, var14);
        }

        if (var19) {
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var24, var8, var14);
            var3.vertex(var25 + 1.0, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 1.0, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var23, var8, var10);
            var3.vertex(var25 + 1.0, var27 + var16, var29 + var23, var12, var10);
            var3.vertex(var25 + 1.0, var27 + var16, var29 + var24, var12, var14);
            var3.vertex(var25 + 0.75, var27 + var16, var29 + var24, var8, var14);
        }

        return true;
    }

    public boolean tesselateFire(FireBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        Sprite var4 = var1.get(0);
        Sprite var5 = var1.get(1);
        Sprite var6 = var4;
        if (this.hasForcedSprite()) {
            var6 = this.forcedSprite;
        }

        var3.color(1.0F, 1.0F, 1.0F);
        var3.brightness(var1.getLightColor(this.world, var2));
        double var7 = var6.getUMin();
        double var9 = var6.getVMin();
        double var11 = var6.getUMax();
        double var13 = var6.getVMax();
        float var15 = 1.4F;
        int var16 = var2.getX();
        int var17 = var2.getY();
        int var18 = var2.getZ();
        if (!World.hasSolidTop(this.world, var2.down()) && !Blocks.FIRE.isFlammable(this.world, var2.down())) {
            float var66 = 0.2F;
            float var20 = 0.0625F;
            if ((var16 + var17 + var18 & 1) == 1) {
                var6 = var5;
                var7 = var6.getUMin();
                var9 = var6.getVMin();
                var11 = var6.getUMax();
                var13 = var6.getVMax();
            }

            if ((var16 / 2 + var17 / 2 + var18 / 2 & 1) == 1) {
                double var68 = var11;
                var11 = var7;
                var7 = var68;
            }

            if (Blocks.FIRE.isFlammable(this.world, var2.west())) {
                var3.vertex(var16 + var66, var17 + var15 + var20, var18 + 1, var11, var9);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 1, var11, var13);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.vertex(var16 + var66, var17 + var15 + var20, var18 + 0, var7, var9);
                var3.vertex(var16 + var66, var17 + var15 + var20, var18 + 0, var7, var9);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 1, var11, var13);
                var3.vertex(var16 + var66, var17 + var15 + var20, var18 + 1, var11, var9);
            }

            if (Blocks.FIRE.isFlammable(this.world, var2.east())) {
                var3.vertex(var16 + 1 - var66, var17 + var15 + var20, var18 + 0, var7, var9);
                var3.vertex(var16 + 1 - 0, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.vertex(var16 + 1 - 0, var17 + 0 + var20, var18 + 1, var11, var13);
                var3.vertex(var16 + 1 - var66, var17 + var15 + var20, var18 + 1, var11, var9);
                var3.vertex(var16 + 1 - var66, var17 + var15 + var20, var18 + 1, var11, var9);
                var3.vertex(var16 + 1 - 0, var17 + 0 + var20, var18 + 1, var11, var13);
                var3.vertex(var16 + 1 - 0, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.vertex(var16 + 1 - var66, var17 + var15 + var20, var18 + 0, var7, var9);
            }

            if (Blocks.FIRE.isFlammable(this.world, var2.north())) {
                var3.vertex(var16 + 0, var17 + var15 + var20, var18 + var66, var11, var9);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 0, var11, var13);
                var3.vertex(var16 + 1, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.vertex(var16 + 1, var17 + var15 + var20, var18 + var66, var7, var9);
                var3.vertex(var16 + 1, var17 + var15 + var20, var18 + var66, var7, var9);
                var3.vertex(var16 + 1, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 0, var11, var13);
                var3.vertex(var16 + 0, var17 + var15 + var20, var18 + var66, var11, var9);
            }

            if (Blocks.FIRE.isFlammable(this.world, var2.south())) {
                var3.vertex(var16 + 1, var17 + var15 + var20, var18 + 1 - var66, var7, var9);
                var3.vertex(var16 + 1, var17 + 0 + var20, var18 + 1 - 0, var7, var13);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 1 - 0, var11, var13);
                var3.vertex(var16 + 0, var17 + var15 + var20, var18 + 1 - var66, var11, var9);
                var3.vertex(var16 + 0, var17 + var15 + var20, var18 + 1 - var66, var11, var9);
                var3.vertex(var16 + 0, var17 + 0 + var20, var18 + 1 - 0, var11, var13);
                var3.vertex(var16 + 1, var17 + 0 + var20, var18 + 1 - 0, var7, var13);
                var3.vertex(var16 + 1, var17 + var15 + var20, var18 + 1 - var66, var7, var9);
            }

            if (Blocks.FIRE.isFlammable(this.world, var2.up())) {
                double var69 = var16 + 0.5 + 0.5;
                double var71 = var16 + 0.5 - 0.5;
                double var73 = var18 + 0.5 + 0.5;
                double var75 = var18 + 0.5 - 0.5;
                double var77 = var16 + 0.5 - 0.5;
                double var79 = var16 + 0.5 + 0.5;
                double var81 = var18 + 0.5 - 0.5;
                double var35 = var18 + 0.5 + 0.5;
                var6 = var4;
                var7 = var6.getUMin();
                var9 = var6.getVMin();
                var11 = var6.getUMax();
                var13 = var6.getVMax();
                var17++;
                var15 = -0.2F;
                if ((var16 + var17 + var18 & 1) == 0) {
                    var3.vertex(var77, var17 + var15, var18 + 0, var11, var9);
                    var3.vertex(var69, var17 + 0, var18 + 0, var11, var13);
                    var3.vertex(var69, var17 + 0, var18 + 1, var7, var13);
                    var3.vertex(var77, var17 + var15, var18 + 1, var7, var9);
                    var6 = var5;
                    var7 = var6.getUMin();
                    var9 = var6.getVMin();
                    var11 = var6.getUMax();
                    var13 = var6.getVMax();
                    var3.vertex(var79, var17 + var15, var18 + 1, var11, var9);
                    var3.vertex(var71, var17 + 0, var18 + 1, var11, var13);
                    var3.vertex(var71, var17 + 0, var18 + 0, var7, var13);
                    var3.vertex(var79, var17 + var15, var18 + 0, var7, var9);
                } else {
                    var3.vertex(var16 + 0, var17 + var15, var35, var11, var9);
                    var3.vertex(var16 + 0, var17 + 0, var75, var11, var13);
                    var3.vertex(var16 + 1, var17 + 0, var75, var7, var13);
                    var3.vertex(var16 + 1, var17 + var15, var35, var7, var9);
                    var6 = var5;
                    var7 = var6.getUMin();
                    var9 = var6.getVMin();
                    var11 = var6.getUMax();
                    var13 = var6.getVMax();
                    var3.vertex(var16 + 1, var17 + var15, var81, var11, var9);
                    var3.vertex(var16 + 1, var17 + 0, var73, var11, var13);
                    var3.vertex(var16 + 0, var17 + 0, var73, var7, var13);
                    var3.vertex(var16 + 0, var17 + var15, var81, var7, var9);
                }
            }
        } else {
            double var19 = var16 + 0.5 + 0.2;
            double var21 = var16 + 0.5 - 0.2;
            double var23 = var18 + 0.5 + 0.2;
            double var25 = var18 + 0.5 - 0.2;
            double var27 = var16 + 0.5 - 0.3;
            double var29 = var16 + 0.5 + 0.3;
            double var31 = var18 + 0.5 - 0.3;
            double var33 = var18 + 0.5 + 0.3;
            var3.vertex(var27, var17 + var15, var18 + 1, var11, var9);
            var3.vertex(var19, var17 + 0, var18 + 1, var11, var13);
            var3.vertex(var19, var17 + 0, var18 + 0, var7, var13);
            var3.vertex(var27, var17 + var15, var18 + 0, var7, var9);
            var3.vertex(var29, var17 + var15, var18 + 0, var11, var9);
            var3.vertex(var21, var17 + 0, var18 + 0, var11, var13);
            var3.vertex(var21, var17 + 0, var18 + 1, var7, var13);
            var3.vertex(var29, var17 + var15, var18 + 1, var7, var9);
            var6 = var5;
            var7 = var6.getUMin();
            var9 = var6.getVMin();
            var11 = var6.getUMax();
            var13 = var6.getVMax();
            var3.vertex(var16 + 1, var17 + var15, var33, var11, var9);
            var3.vertex(var16 + 1, var17 + 0, var25, var11, var13);
            var3.vertex(var16 + 0, var17 + 0, var25, var7, var13);
            var3.vertex(var16 + 0, var17 + var15, var33, var7, var9);
            var3.vertex(var16 + 0, var17 + var15, var31, var11, var9);
            var3.vertex(var16 + 0, var17 + 0, var23, var11, var13);
            var3.vertex(var16 + 1, var17 + 0, var23, var7, var13);
            var3.vertex(var16 + 1, var17 + var15, var31, var7, var9);
            var19 = var16 + 0.5 - 0.5;
            var21 = var16 + 0.5 + 0.5;
            var23 = var18 + 0.5 - 0.5;
            var25 = var18 + 0.5 + 0.5;
            var27 = var16 + 0.5 - 0.4;
            var29 = var16 + 0.5 + 0.4;
            var31 = var18 + 0.5 - 0.4;
            var33 = var18 + 0.5 + 0.4;
            var3.vertex(var27, var17 + var15, var18 + 0, var7, var9);
            var3.vertex(var19, var17 + 0, var18 + 0, var7, var13);
            var3.vertex(var19, var17 + 0, var18 + 1, var11, var13);
            var3.vertex(var27, var17 + var15, var18 + 1, var11, var9);
            var3.vertex(var29, var17 + var15, var18 + 1, var7, var9);
            var3.vertex(var21, var17 + 0, var18 + 1, var7, var13);
            var3.vertex(var21, var17 + 0, var18 + 0, var11, var13);
            var3.vertex(var29, var17 + var15, var18 + 0, var11, var9);
            var6 = var4;
            var7 = var6.getUMin();
            var9 = var6.getVMin();
            var11 = var6.getUMax();
            var13 = var6.getVMax();
            var3.vertex(var16 + 0, var17 + var15, var33, var7, var9);
            var3.vertex(var16 + 0, var17 + 0, var25, var7, var13);
            var3.vertex(var16 + 1, var17 + 0, var25, var11, var13);
            var3.vertex(var16 + 1, var17 + var15, var33, var11, var9);
            var3.vertex(var16 + 1, var17 + var15, var31, var7, var9);
            var3.vertex(var16 + 1, var17 + 0, var23, var7, var13);
            var3.vertex(var16 + 0, var17 + 0, var23, var11, var13);
            var3.vertex(var16 + 0, var17 + var15, var31, var11, var9);
        }

        return true;
    }

    public boolean tesselateRedstoneWire(Block var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        int var4 = this.world.getBlockMetadata(var2);
        Sprite var5 = RedstoneWireBlock.getSprite("cross");
        Sprite var6 = RedstoneWireBlock.getSprite("line");
        Sprite var7 = RedstoneWireBlock.getSprite("cross_overlay");
        Sprite var8 = RedstoneWireBlock.getSprite("line_overlay");
        var3.brightness(var1.getLightColor(this.world, var2));
        float var9 = var4 / 15.0F;
        float var10 = var9 * 0.6F + 0.4F;
        if (var4 == 0) {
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

        var3.color(var10, var11, var12);
        double var13 = 0.015625;
        double var15 = 0.015625;
        BlockPos var17 = var2.west();
        BlockPos var18 = var2.east();
        BlockPos var19 = var2.north();
        BlockPos var20 = var2.south();
        boolean var21 = RedstoneWireBlock.shouldConnectTo(this.world, var17, Direction.WEST)
            || !this.world.getBlock(var17).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var17.down());
        boolean var22 = RedstoneWireBlock.shouldConnectTo(this.world, var18, Direction.EAST)
            || !this.world.getBlock(var18).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var18.down());
        boolean var23 = RedstoneWireBlock.shouldConnectTo(this.world, var19, Direction.NORTH)
            || !this.world.getBlock(var19).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var19.down());
        boolean var24 = RedstoneWireBlock.shouldConnectTo(this.world, var20, Direction.SOUTH)
            || !this.world.getBlock(var20).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var20.down());
        if (!this.world.getBlock(var2.up()).blocksAmbientLight()) {
            if (this.world.getBlock(var17).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var17.up())) {
                var21 = true;
            }

            if (this.world.getBlock(var18).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var18.up())) {
                var22 = true;
            }

            if (this.world.getBlock(var19).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var19.up())) {
                var23 = true;
            }

            if (this.world.getBlock(var20).blocksAmbientLight() && RedstoneWireBlock.shouldRenderConnectionTo(this.world, var20.up())) {
                var24 = true;
            }
        }

        float var25 = var2.getX();
        float var26 = var2.getY();
        float var27 = var2.getZ();
        float var28 = var25 + 0.0F;
        float var29 = var25 + 1.0F;
        float var30 = var27 + 0.0F;
        float var31 = var27 + 1.0F;
        byte var32 = 0;
        if ((var21 || var22) && !var23 && !var24) {
            var32 = 1;
        }

        if ((var23 || var24) && !var22 && !var21) {
            var32 = 2;
        }

        if (var32 == 0) {
            byte var33 = 0;
            byte var34 = 0;
            byte var35 = 16;
            byte var36 = 16;
            byte var37 = 5;
            if (!var21) {
                var28 += 0.3125F;
            }

            if (!var21) {
                var33 += 5;
            }

            if (!var22) {
                var29 -= 0.3125F;
            }

            if (!var22) {
                var35 -= 5;
            }

            if (!var23) {
                var30 += 0.3125F;
            }

            if (!var23) {
                var34 += 5;
            }

            if (!var24) {
                var31 -= 0.3125F;
            }

            if (!var24) {
                var36 -= 5;
            }

            var3.vertex(var29, var26 + 0.015625, var31, var5.getU(var35), var5.getV(var36));
            var3.vertex(var29, var26 + 0.015625, var30, var5.getU(var35), var5.getV(var34));
            var3.vertex(var28, var26 + 0.015625, var30, var5.getU(var33), var5.getV(var34));
            var3.vertex(var28, var26 + 0.015625, var31, var5.getU(var33), var5.getV(var36));
            var3.color(1.0F, 1.0F, 1.0F);
            var3.vertex(var29, var26 + 0.015625, var31, var7.getU(var35), var7.getV(var36));
            var3.vertex(var29, var26 + 0.015625, var30, var7.getU(var35), var7.getV(var34));
            var3.vertex(var28, var26 + 0.015625, var30, var7.getU(var33), var7.getV(var34));
            var3.vertex(var28, var26 + 0.015625, var31, var7.getU(var33), var7.getV(var36));
        } else if (var32 == 1) {
            var3.vertex(var29, var26 + 0.015625, var31, var6.getUMax(), var6.getVMax());
            var3.vertex(var29, var26 + 0.015625, var30, var6.getUMax(), var6.getVMin());
            var3.vertex(var28, var26 + 0.015625, var30, var6.getUMin(), var6.getVMin());
            var3.vertex(var28, var26 + 0.015625, var31, var6.getUMin(), var6.getVMax());
            var3.color(1.0F, 1.0F, 1.0F);
            var3.vertex(var29, var26 + 0.015625, var31, var8.getUMax(), var8.getVMax());
            var3.vertex(var29, var26 + 0.015625, var30, var8.getUMax(), var8.getVMin());
            var3.vertex(var28, var26 + 0.015625, var30, var8.getUMin(), var8.getVMin());
            var3.vertex(var28, var26 + 0.015625, var31, var8.getUMin(), var8.getVMax());
        } else {
            var3.vertex(var29, var26 + 0.015625, var31, var6.getUMax(), var6.getVMax());
            var3.vertex(var29, var26 + 0.015625, var30, var6.getUMin(), var6.getVMax());
            var3.vertex(var28, var26 + 0.015625, var30, var6.getUMin(), var6.getVMin());
            var3.vertex(var28, var26 + 0.015625, var31, var6.getUMax(), var6.getVMin());
            var3.color(1.0F, 1.0F, 1.0F);
            var3.vertex(var29, var26 + 0.015625, var31, var8.getUMax(), var8.getVMax());
            var3.vertex(var29, var26 + 0.015625, var30, var8.getUMin(), var8.getVMax());
            var3.vertex(var28, var26 + 0.015625, var30, var8.getUMin(), var8.getVMin());
            var3.vertex(var28, var26 + 0.015625, var31, var8.getUMax(), var8.getVMin());
        }

        if (!this.world.getBlock(var2.up()).blocksAmbientLight()) {
            float var38 = 0.021875F;
            if (this.world.getBlock(var17).blocksAmbientLight() && this.world.getBlock(var17.up()) == Blocks.REDSTONE_WIRE) {
                var3.color(var10, var11, var12);
                var3.vertex(var25 + 0.015625, var26 + 1.0F + 0.021875F, var27 + 1.0F, var6.getUMax(), var6.getVMin());
                var3.vertex(var25 + 0.015625, var26 + 0.0F, var27 + 1.0F, var6.getUMin(), var6.getVMin());
                var3.vertex(var25 + 0.015625, var26 + 0.0F, var27 + 0.0F, var6.getUMin(), var6.getVMax());
                var3.vertex(var25 + 0.015625, var26 + 1.0F + 0.021875F, var27 + 0.0F, var6.getUMax(), var6.getVMax());
                var3.color(1.0F, 1.0F, 1.0F);
                var3.vertex(var25 + 0.015625, var26 + 1.0F + 0.021875F, var27 + 1.0F, var8.getUMax(), var8.getVMin());
                var3.vertex(var25 + 0.015625, var26 + 0.0F, var27 + 1.0F, var8.getUMin(), var8.getVMin());
                var3.vertex(var25 + 0.015625, var26 + 0.0F, var27 + 0.0F, var8.getUMin(), var8.getVMax());
                var3.vertex(var25 + 0.015625, var26 + 1.0F + 0.021875F, var27 + 0.0F, var8.getUMax(), var8.getVMax());
            }

            if (this.world.getBlock(var18).blocksAmbientLight() && this.world.getBlock(var18.up()) == Blocks.REDSTONE_WIRE) {
                var3.color(var10, var11, var12);
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 0.0F, var27 + 1.0F, var6.getUMin(), var6.getVMax());
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 1.0F + 0.021875F, var27 + 1.0F, var6.getUMax(), var6.getVMax());
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 1.0F + 0.021875F, var27 + 0.0F, var6.getUMax(), var6.getVMin());
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 0.0F, var27 + 0.0F, var6.getUMin(), var6.getVMin());
                var3.color(1.0F, 1.0F, 1.0F);
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 0.0F, var27 + 1.0F, var8.getUMin(), var8.getVMax());
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 1.0F + 0.021875F, var27 + 1.0F, var8.getUMax(), var8.getVMax());
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 1.0F + 0.021875F, var27 + 0.0F, var8.getUMax(), var8.getVMin());
                var3.vertex(var25 + 1.0F - 0.015625, var26 + 0.0F, var27 + 0.0F, var8.getUMin(), var8.getVMin());
            }

            if (this.world.getBlock(var19).blocksAmbientLight() && this.world.getBlock(var19.up()) == Blocks.REDSTONE_WIRE) {
                var3.color(var10, var11, var12);
                var3.vertex(var25 + 1.0F, var26 + 0.0F, var27 + 0.015625, var6.getUMin(), var6.getVMax());
                var3.vertex(var25 + 1.0F, var26 + 1.0F + 0.021875F, var27 + 0.015625, var6.getUMax(), var6.getVMax());
                var3.vertex(var25 + 0.0F, var26 + 1.0F + 0.021875F, var27 + 0.015625, var6.getUMax(), var6.getVMin());
                var3.vertex(var25 + 0.0F, var26 + 0.0F, var27 + 0.015625, var6.getUMin(), var6.getVMin());
                var3.color(1.0F, 1.0F, 1.0F);
                var3.vertex(var25 + 1.0F, var26 + 0.0F, var27 + 0.015625, var8.getUMin(), var8.getVMax());
                var3.vertex(var25 + 1.0F, var26 + 1.0F + 0.021875F, var27 + 0.015625, var8.getUMax(), var8.getVMax());
                var3.vertex(var25 + 0.0F, var26 + 1.0F + 0.021875F, var27 + 0.015625, var8.getUMax(), var8.getVMin());
                var3.vertex(var25 + 0.0F, var26 + 0.0F, var27 + 0.015625, var8.getUMin(), var8.getVMin());
            }

            if (this.world.getBlock(var20).blocksAmbientLight() && this.world.getBlock(var20.up()) == Blocks.REDSTONE_WIRE) {
                var3.color(var10, var11, var12);
                var3.vertex(var25 + 1.0F, var26 + 1.0F + 0.021875F, var27 + 1.0F - 0.015625, var6.getUMax(), var6.getVMin());
                var3.vertex(var25 + 1.0F, var26 + 0.0F, var27 + 1.0F - 0.015625, var6.getUMin(), var6.getVMin());
                var3.vertex(var25 + 0.0F, var26 + 0.0F, var27 + 1.0F - 0.015625, var6.getUMin(), var6.getVMax());
                var3.vertex(var25 + 0.0F, var26 + 1.0F + 0.021875F, var27 + 1.0F - 0.015625, var6.getUMax(), var6.getVMax());
                var3.color(1.0F, 1.0F, 1.0F);
                var3.vertex(var25 + 1.0F, var26 + 1.0F + 0.021875F, var27 + 1.0F - 0.015625, var8.getUMax(), var8.getVMin());
                var3.vertex(var25 + 1.0F, var26 + 0.0F, var27 + 1.0F - 0.015625, var8.getUMin(), var8.getVMin());
                var3.vertex(var25 + 0.0F, var26 + 0.0F, var27 + 1.0F - 0.015625, var8.getUMin(), var8.getVMax());
                var3.vertex(var25 + 0.0F, var26 + 1.0F + 0.021875F, var27 + 1.0F - 0.015625, var8.getUMax(), var8.getVMax());
            }
        }

        return true;
    }

    public boolean tesselateRail(AbstractRailBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        int var4 = this.world.getBlockMetadata(var2);
        Sprite var5 = this.getSprite(var1, Direction.DOWN, var4);
        if (this.hasForcedSprite()) {
            var5 = this.forcedSprite;
        }

        if (var1.isAlwaysStraight()) {
            var4 &= 7;
        }

        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        double var6 = var5.getUMin();
        double var8 = var5.getVMin();
        double var10 = var5.getUMax();
        double var12 = var5.getVMax();
        double var14 = 0.0625;
        double var16 = var2.getX();
        double var18 = var2.getY();
        double var20 = var2.getZ();
        double var22 = var16 + 1.0;
        double var24 = var16 + 1.0;
        double var26 = var16 + 0.0;
        double var28 = var16 + 0.0;
        double var30 = var20 + 0.0;
        double var32 = var20 + 1.0;
        double var34 = var20 + 1.0;
        double var36 = var20 + 0.0;
        double var38 = var18 + var14;
        double var40 = var18 + var14;
        double var42 = var18 + var14;
        double var44 = var18 + var14;
        if (var4 == 1 || var4 == 2 || var4 == 3 || var4 == 7) {
            var22 = var28 = var16 + 1.0;
            var24 = var26 = var16 + 0.0;
            var30 = var32 = var20 + 1.0;
            var34 = var36 = var20 + 0.0;
        } else if (var4 == 8) {
            var22 = var24 = var16 + 0.0;
            var26 = var28 = var16 + 1.0;
            var30 = var36 = var20 + 1.0;
            var32 = var34 = var20 + 0.0;
        } else if (var4 == 9) {
            var22 = var28 = var16 + 0.0;
            var24 = var26 = var16 + 1.0;
            var30 = var32 = var20 + 0.0;
            var34 = var36 = var20 + 1.0;
        }

        if (var4 == 2 || var4 == 4) {
            var38++;
            var44++;
        } else if (var4 == 3 || var4 == 5) {
            var40++;
            var42++;
        }

        var3.vertex(var22, var38, var30, var10, var8);
        var3.vertex(var24, var40, var32, var10, var12);
        var3.vertex(var26, var42, var34, var6, var12);
        var3.vertex(var28, var44, var36, var6, var8);
        var3.vertex(var28, var44, var36, var6, var8);
        var3.vertex(var26, var42, var34, var6, var12);
        var3.vertex(var24, var40, var32, var10, var12);
        var3.vertex(var22, var38, var30, var10, var8);
        return true;
    }

    public boolean tesselateLadder(Block var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        Sprite var4 = this.getSprite(var1, Direction.DOWN);
        if (this.hasForcedSprite()) {
            var4 = this.forcedSprite;
        }

        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        double var5 = var4.getUMin();
        double var7 = var4.getVMin();
        double var9 = var4.getUMax();
        double var11 = var4.getVMax();
        double var13 = var2.getX();
        double var15 = var2.getY();
        double var17 = var2.getZ();
        int var19 = this.world.getBlockMetadata(var2);
        double var20 = 0.0;
        double var22 = 0.05F;
        if (var19 == 5) {
            var3.vertex(var13 + var22, var15 + 1.0 + var20, var17 + 1.0 + var20, var5, var7);
            var3.vertex(var13 + var22, var15 + 0.0 - var20, var17 + 1.0 + var20, var5, var11);
            var3.vertex(var13 + var22, var15 + 0.0 - var20, var17 + 0.0 - var20, var9, var11);
            var3.vertex(var13 + var22, var15 + 1.0 + var20, var17 + 0.0 - var20, var9, var7);
        }

        if (var19 == 4) {
            var3.vertex(var13 + 1.0 - var22, var15 + 0.0 - var20, var17 + 1.0 + var20, var9, var11);
            var3.vertex(var13 + 1.0 - var22, var15 + 1.0 + var20, var17 + 1.0 + var20, var9, var7);
            var3.vertex(var13 + 1.0 - var22, var15 + 1.0 + var20, var17 + 0.0 - var20, var5, var7);
            var3.vertex(var13 + 1.0 - var22, var15 + 0.0 - var20, var17 + 0.0 - var20, var5, var11);
        }

        if (var19 == 3) {
            var3.vertex(var13 + 1.0 + var20, var15 + 0.0 - var20, var17 + var22, var9, var11);
            var3.vertex(var13 + 1.0 + var20, var15 + 1.0 + var20, var17 + var22, var9, var7);
            var3.vertex(var13 + 0.0 - var20, var15 + 1.0 + var20, var17 + var22, var5, var7);
            var3.vertex(var13 + 0.0 - var20, var15 + 0.0 - var20, var17 + var22, var5, var11);
        }

        if (var19 == 2) {
            var3.vertex(var13 + 1.0 + var20, var15 + 1.0 + var20, var17 + 1.0 - var22, var5, var7);
            var3.vertex(var13 + 1.0 + var20, var15 + 0.0 - var20, var17 + 1.0 - var22, var5, var11);
            var3.vertex(var13 + 0.0 - var20, var15 + 0.0 - var20, var17 + 1.0 - var22, var9, var11);
            var3.vertex(var13 + 0.0 - var20, var15 + 1.0 + var20, var17 + 1.0 - var22, var9, var7);
        }

        return true;
    }

    public boolean tesselateVine(Block var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        Sprite var4 = this.getSprite(var1, Direction.DOWN);
        if (this.hasForcedSprite()) {
            var4 = this.forcedSprite;
        }

        var3.brightness(var1.getLightColor(this.world, var2));
        int var5 = var1.getColor(this.world, var2);
        float var6 = (var5 >> 16 & 0xFF) / 255.0F;
        float var7 = (var5 >> 8 & 0xFF) / 255.0F;
        float var8 = (var5 & 0xFF) / 255.0F;
        var3.color(var6, var7, var8);
        double var22 = var2.getX();
        double var23 = var2.getY();
        double var9 = var2.getZ();
        double var11 = var4.getUMin();
        double var13 = var4.getVMin();
        double var15 = var4.getUMax();
        double var17 = var4.getVMax();
        double var19 = 0.05F;
        int var21 = this.world.getBlockMetadata(var2);
        if ((var21 & VineBlock.WEST_METADATA) != 0) {
            var3.vertex(var22 + var19, var23 + 1.0, var9 + 1.0, var11, var13);
            var3.vertex(var22 + var19, var23 + 0.0, var9 + 1.0, var11, var17);
            var3.vertex(var22 + var19, var23 + 0.0, var9 + 0.0, var15, var17);
            var3.vertex(var22 + var19, var23 + 1.0, var9 + 0.0, var15, var13);
            var3.vertex(var22 + var19, var23 + 1.0, var9 + 0.0, var15, var13);
            var3.vertex(var22 + var19, var23 + 0.0, var9 + 0.0, var15, var17);
            var3.vertex(var22 + var19, var23 + 0.0, var9 + 1.0, var11, var17);
            var3.vertex(var22 + var19, var23 + 1.0, var9 + 1.0, var11, var13);
        }

        if ((var21 & VineBlock.EAST_METADATA) != 0) {
            var3.vertex(var22 + 1.0 - var19, var23 + 0.0, var9 + 1.0, var15, var17);
            var3.vertex(var22 + 1.0 - var19, var23 + 1.0, var9 + 1.0, var15, var13);
            var3.vertex(var22 + 1.0 - var19, var23 + 1.0, var9 + 0.0, var11, var13);
            var3.vertex(var22 + 1.0 - var19, var23 + 0.0, var9 + 0.0, var11, var17);
            var3.vertex(var22 + 1.0 - var19, var23 + 0.0, var9 + 0.0, var11, var17);
            var3.vertex(var22 + 1.0 - var19, var23 + 1.0, var9 + 0.0, var11, var13);
            var3.vertex(var22 + 1.0 - var19, var23 + 1.0, var9 + 1.0, var15, var13);
            var3.vertex(var22 + 1.0 - var19, var23 + 0.0, var9 + 1.0, var15, var17);
        }

        if ((var21 & VineBlock.NORTH_METADATA) != 0) {
            var3.vertex(var22 + 1.0, var23 + 0.0, var9 + var19, var15, var17);
            var3.vertex(var22 + 1.0, var23 + 1.0, var9 + var19, var15, var13);
            var3.vertex(var22 + 0.0, var23 + 1.0, var9 + var19, var11, var13);
            var3.vertex(var22 + 0.0, var23 + 0.0, var9 + var19, var11, var17);
            var3.vertex(var22 + 0.0, var23 + 0.0, var9 + var19, var11, var17);
            var3.vertex(var22 + 0.0, var23 + 1.0, var9 + var19, var11, var13);
            var3.vertex(var22 + 1.0, var23 + 1.0, var9 + var19, var15, var13);
            var3.vertex(var22 + 1.0, var23 + 0.0, var9 + var19, var15, var17);
        }

        if ((var21 & VineBlock.SOUTH_METADATA) != 0) {
            var3.vertex(var22 + 1.0, var23 + 1.0, var9 + 1.0 - var19, var11, var13);
            var3.vertex(var22 + 1.0, var23 + 0.0, var9 + 1.0 - var19, var11, var17);
            var3.vertex(var22 + 0.0, var23 + 0.0, var9 + 1.0 - var19, var15, var17);
            var3.vertex(var22 + 0.0, var23 + 1.0, var9 + 1.0 - var19, var15, var13);
            var3.vertex(var22 + 0.0, var23 + 1.0, var9 + 1.0 - var19, var15, var13);
            var3.vertex(var22 + 0.0, var23 + 0.0, var9 + 1.0 - var19, var15, var17);
            var3.vertex(var22 + 1.0, var23 + 0.0, var9 + 1.0 - var19, var11, var17);
            var3.vertex(var22 + 1.0, var23 + 1.0, var9 + 1.0 - var19, var11, var13);
        }

        if (this.world.getBlock(var2.up()).blocksAmbientLight()) {
            var3.vertex(var22 + 1.0, var23 + 1.0 - var19, var9 + 0.0, var11, var13);
            var3.vertex(var22 + 1.0, var23 + 1.0 - var19, var9 + 1.0, var11, var17);
            var3.vertex(var22 + 0.0, var23 + 1.0 - var19, var9 + 1.0, var15, var17);
            var3.vertex(var22 + 0.0, var23 + 1.0 - var19, var9 + 0.0, var15, var13);
        }

        return true;
    }

    public boolean tesselateStainedGlassPane(Block var1, BlockPos var2) {
        int var3 = this.world.getHeight();
        Tesselator var4 = Tesselator.INSTANCE;
        var4.brightness(var1.getLightColor(this.world, var2));
        int var5 = var1.getColor(this.world, var2);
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

        var4.color(var6, var7, var8);
        boolean var71 = var1 instanceof StainedGlassPaneBlock;
        Sprite var69;
        Sprite var70;
        if (this.hasForcedSprite()) {
            var69 = this.forcedSprite;
            var70 = this.forcedSprite;
        } else {
            int var12 = this.world.getBlockMetadata(var2);
            var69 = this.getSprite(var1, Direction.DOWN, var12);
            var70 = var71 ? ((StainedGlassPaneBlock)var1).getTopSprite(var12) : ((PaneBlock)var1).getTopSprite();
        }

        double var72 = var69.getUMin();
        double var14 = var69.getU(7.0);
        double var16 = var69.getU(9.0);
        double var18 = var69.getUMax();
        double var20 = var69.getVMin();
        double var22 = var69.getVMax();
        double var24 = var70.getU(7.0);
        double var26 = var70.getU(9.0);
        double var28 = var70.getVMin();
        double var30 = var70.getVMax();
        double var32 = var70.getV(7.0);
        double var34 = var70.getV(9.0);
        double var36 = var2.getX();
        double var38 = var2.getY();
        double var40 = var2.getZ();
        double var42 = var36;
        double var44 = var36 + 1.0;
        double var46 = var40;
        double var48 = var40 + 1.0;
        double var50 = var36 + 0.5 - 0.0625;
        double var52 = var36 + 0.5 + 0.0625;
        double var54 = var40 + 0.5 - 0.0625;
        double var56 = var40 + 0.5 + 0.0625;
        boolean var58 = var71
            ? ((StainedGlassPaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.north()))
            : ((PaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.north()));
        boolean var59 = var71
            ? ((StainedGlassPaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.south()))
            : ((PaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.south()));
        boolean var60 = var71
            ? ((StainedGlassPaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.west()))
            : ((PaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.west()));
        boolean var61 = var71
            ? ((StainedGlassPaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.east()))
            : ((PaneBlock)var1).shouldConnectTo(this.world.getBlock(var2.east()));
        double var62 = 0.001;
        double var64 = 0.999;
        double var66 = 0.001;
        boolean var68 = !var58 && !var59 && !var60 && !var61;
        if (!var60 && !var68) {
            if (!var58 && !var59) {
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var50, var38 + 0.001, var56, var16, var22);
                var4.vertex(var50, var38 + 0.999, var56, var16, var20);
            }
        } else if (var60 && var61) {
            if (!var58) {
                var4.vertex(var44, var38 + 0.999, var54, var18, var20);
                var4.vertex(var44, var38 + 0.001, var54, var18, var22);
                var4.vertex(var42, var38 + 0.001, var54, var72, var22);
                var4.vertex(var42, var38 + 0.999, var54, var72, var20);
            } else {
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var42, var38 + 0.001, var54, var72, var22);
                var4.vertex(var42, var38 + 0.999, var54, var72, var20);
                var4.vertex(var44, var38 + 0.999, var54, var18, var20);
                var4.vertex(var44, var38 + 0.001, var54, var18, var22);
                var4.vertex(var52, var38 + 0.001, var54, var16, var22);
                var4.vertex(var52, var38 + 0.999, var54, var16, var20);
            }

            if (!var59) {
                var4.vertex(var42, var38 + 0.999, var56, var72, var20);
                var4.vertex(var42, var38 + 0.001, var56, var72, var22);
                var4.vertex(var44, var38 + 0.001, var56, var18, var22);
                var4.vertex(var44, var38 + 0.999, var56, var18, var20);
            } else {
                var4.vertex(var42, var38 + 0.999, var56, var72, var20);
                var4.vertex(var42, var38 + 0.001, var56, var72, var22);
                var4.vertex(var50, var38 + 0.001, var56, var14, var22);
                var4.vertex(var50, var38 + 0.999, var56, var14, var20);
                var4.vertex(var52, var38 + 0.999, var56, var16, var20);
                var4.vertex(var52, var38 + 0.001, var56, var16, var22);
                var4.vertex(var44, var38 + 0.001, var56, var18, var22);
                var4.vertex(var44, var38 + 0.999, var56, var18, var20);
            }

            var4.vertex(var42, var38 + 0.999, var56, var26, var28);
            var4.vertex(var44, var38 + 0.999, var56, var26, var30);
            var4.vertex(var44, var38 + 0.999, var54, var24, var30);
            var4.vertex(var42, var38 + 0.999, var54, var24, var28);
            var4.vertex(var44, var38 + 0.001, var56, var24, var30);
            var4.vertex(var42, var38 + 0.001, var56, var24, var28);
            var4.vertex(var42, var38 + 0.001, var54, var26, var28);
            var4.vertex(var44, var38 + 0.001, var54, var26, var30);
        } else {
            if (!var58 && !var68) {
                var4.vertex(var52, var38 + 0.999, var54, var16, var20);
                var4.vertex(var52, var38 + 0.001, var54, var16, var22);
                var4.vertex(var42, var38 + 0.001, var54, var72, var22);
                var4.vertex(var42, var38 + 0.999, var54, var72, var20);
            } else {
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var42, var38 + 0.001, var54, var72, var22);
                var4.vertex(var42, var38 + 0.999, var54, var72, var20);
            }

            if (!var59 && !var68) {
                var4.vertex(var42, var38 + 0.999, var56, var72, var20);
                var4.vertex(var42, var38 + 0.001, var56, var72, var22);
                var4.vertex(var52, var38 + 0.001, var56, var16, var22);
                var4.vertex(var52, var38 + 0.999, var56, var16, var20);
            } else {
                var4.vertex(var42, var38 + 0.999, var56, var72, var20);
                var4.vertex(var42, var38 + 0.001, var56, var72, var22);
                var4.vertex(var50, var38 + 0.001, var56, var14, var22);
                var4.vertex(var50, var38 + 0.999, var56, var14, var20);
            }

            var4.vertex(var42, var38 + 0.999, var56, var26, var28);
            var4.vertex(var50, var38 + 0.999, var56, var26, var32);
            var4.vertex(var50, var38 + 0.999, var54, var24, var32);
            var4.vertex(var42, var38 + 0.999, var54, var24, var28);
            var4.vertex(var50, var38 + 0.001, var56, var24, var32);
            var4.vertex(var42, var38 + 0.001, var56, var24, var28);
            var4.vertex(var42, var38 + 0.001, var54, var26, var28);
            var4.vertex(var50, var38 + 0.001, var54, var26, var32);
        }

        if ((var61 || var68) && !var60) {
            if (!var59 && !var68) {
                var4.vertex(var50, var38 + 0.999, var56, var14, var20);
                var4.vertex(var50, var38 + 0.001, var56, var14, var22);
                var4.vertex(var44, var38 + 0.001, var56, var18, var22);
                var4.vertex(var44, var38 + 0.999, var56, var18, var20);
            } else {
                var4.vertex(var52, var38 + 0.999, var56, var16, var20);
                var4.vertex(var52, var38 + 0.001, var56, var16, var22);
                var4.vertex(var44, var38 + 0.001, var56, var18, var22);
                var4.vertex(var44, var38 + 0.999, var56, var18, var20);
            }

            if (!var58 && !var68) {
                var4.vertex(var44, var38 + 0.999, var54, var18, var20);
                var4.vertex(var44, var38 + 0.001, var54, var18, var22);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
            } else {
                var4.vertex(var44, var38 + 0.999, var54, var18, var20);
                var4.vertex(var44, var38 + 0.001, var54, var18, var22);
                var4.vertex(var52, var38 + 0.001, var54, var16, var22);
                var4.vertex(var52, var38 + 0.999, var54, var16, var20);
            }

            var4.vertex(var52, var38 + 0.999, var56, var26, var34);
            var4.vertex(var44, var38 + 0.999, var56, var26, var28);
            var4.vertex(var44, var38 + 0.999, var54, var24, var28);
            var4.vertex(var52, var38 + 0.999, var54, var24, var34);
            var4.vertex(var44, var38 + 0.001, var56, var24, var30);
            var4.vertex(var52, var38 + 0.001, var56, var24, var34);
            var4.vertex(var52, var38 + 0.001, var54, var26, var34);
            var4.vertex(var44, var38 + 0.001, var54, var26, var30);
        } else if (!var61 && !var58 && !var59) {
            var4.vertex(var52, var38 + 0.999, var56, var14, var20);
            var4.vertex(var52, var38 + 0.001, var56, var14, var22);
            var4.vertex(var52, var38 + 0.001, var54, var16, var22);
            var4.vertex(var52, var38 + 0.999, var54, var16, var20);
        }

        if (!var58 && !var68) {
            if (!var61 && !var60) {
                var4.vertex(var52, var38 + 0.999, var54, var16, var20);
                var4.vertex(var52, var38 + 0.001, var54, var16, var22);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
            }
        } else if (var58 && var59) {
            if (!var60) {
                var4.vertex(var50, var38 + 0.999, var46, var72, var20);
                var4.vertex(var50, var38 + 0.001, var46, var72, var22);
                var4.vertex(var50, var38 + 0.001, var48, var18, var22);
                var4.vertex(var50, var38 + 0.999, var48, var18, var20);
            } else {
                var4.vertex(var50, var38 + 0.999, var46, var72, var20);
                var4.vertex(var50, var38 + 0.001, var46, var72, var22);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
                var4.vertex(var50, var38 + 0.999, var56, var16, var20);
                var4.vertex(var50, var38 + 0.001, var56, var16, var22);
                var4.vertex(var50, var38 + 0.001, var48, var18, var22);
                var4.vertex(var50, var38 + 0.999, var48, var18, var20);
            }

            if (!var61) {
                var4.vertex(var52, var38 + 0.999, var48, var18, var20);
                var4.vertex(var52, var38 + 0.001, var48, var18, var22);
                var4.vertex(var52, var38 + 0.001, var46, var72, var22);
                var4.vertex(var52, var38 + 0.999, var46, var72, var20);
            } else {
                var4.vertex(var52, var38 + 0.999, var54, var14, var20);
                var4.vertex(var52, var38 + 0.001, var54, var14, var22);
                var4.vertex(var52, var38 + 0.001, var46, var72, var22);
                var4.vertex(var52, var38 + 0.999, var46, var72, var20);
                var4.vertex(var52, var38 + 0.999, var48, var18, var20);
                var4.vertex(var52, var38 + 0.001, var48, var18, var22);
                var4.vertex(var52, var38 + 0.001, var56, var16, var22);
                var4.vertex(var52, var38 + 0.999, var56, var16, var20);
            }

            var4.vertex(var52, var38 + 0.999, var46, var26, var28);
            var4.vertex(var50, var38 + 0.999, var46, var24, var28);
            var4.vertex(var50, var38 + 0.999, var48, var24, var30);
            var4.vertex(var52, var38 + 0.999, var48, var26, var30);
            var4.vertex(var50, var38 + 0.001, var46, var24, var28);
            var4.vertex(var52, var38 + 0.001, var46, var26, var28);
            var4.vertex(var52, var38 + 0.001, var48, var26, var30);
            var4.vertex(var50, var38 + 0.001, var48, var24, var30);
        } else {
            if (!var60 && !var68) {
                var4.vertex(var50, var38 + 0.999, var46, var72, var20);
                var4.vertex(var50, var38 + 0.001, var46, var72, var22);
                var4.vertex(var50, var38 + 0.001, var56, var16, var22);
                var4.vertex(var50, var38 + 0.999, var56, var16, var20);
            } else {
                var4.vertex(var50, var38 + 0.999, var46, var72, var20);
                var4.vertex(var50, var38 + 0.001, var46, var72, var22);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
            }

            if (!var61 && !var68) {
                var4.vertex(var52, var38 + 0.999, var56, var16, var20);
                var4.vertex(var52, var38 + 0.001, var56, var16, var22);
                var4.vertex(var52, var38 + 0.001, var46, var72, var22);
                var4.vertex(var52, var38 + 0.999, var46, var72, var20);
            } else {
                var4.vertex(var52, var38 + 0.999, var54, var14, var20);
                var4.vertex(var52, var38 + 0.001, var54, var14, var22);
                var4.vertex(var52, var38 + 0.001, var46, var72, var22);
                var4.vertex(var52, var38 + 0.999, var46, var72, var20);
            }

            var4.vertex(var52, var38 + 0.999, var46, var26, var28);
            var4.vertex(var50, var38 + 0.999, var46, var24, var28);
            var4.vertex(var50, var38 + 0.999, var54, var24, var32);
            var4.vertex(var52, var38 + 0.999, var54, var26, var32);
            var4.vertex(var50, var38 + 0.001, var46, var24, var28);
            var4.vertex(var52, var38 + 0.001, var46, var26, var28);
            var4.vertex(var52, var38 + 0.001, var54, var26, var32);
            var4.vertex(var50, var38 + 0.001, var54, var24, var32);
        }

        if ((var59 || var68) && !var58) {
            if (!var60 && !var68) {
                var4.vertex(var50, var38 + 0.999, var54, var14, var20);
                var4.vertex(var50, var38 + 0.001, var54, var14, var22);
                var4.vertex(var50, var38 + 0.001, var48, var18, var22);
                var4.vertex(var50, var38 + 0.999, var48, var18, var20);
            } else {
                var4.vertex(var50, var38 + 0.999, var56, var16, var20);
                var4.vertex(var50, var38 + 0.001, var56, var16, var22);
                var4.vertex(var50, var38 + 0.001, var48, var18, var22);
                var4.vertex(var50, var38 + 0.999, var48, var18, var20);
            }

            if (!var61 && !var68) {
                var4.vertex(var52, var38 + 0.999, var48, var18, var20);
                var4.vertex(var52, var38 + 0.001, var48, var18, var22);
                var4.vertex(var52, var38 + 0.001, var54, var14, var22);
                var4.vertex(var52, var38 + 0.999, var54, var14, var20);
            } else {
                var4.vertex(var52, var38 + 0.999, var48, var18, var20);
                var4.vertex(var52, var38 + 0.001, var48, var18, var22);
                var4.vertex(var52, var38 + 0.001, var56, var16, var22);
                var4.vertex(var52, var38 + 0.999, var56, var16, var20);
            }

            var4.vertex(var52, var38 + 0.999, var56, var26, var34);
            var4.vertex(var50, var38 + 0.999, var56, var24, var34);
            var4.vertex(var50, var38 + 0.999, var48, var24, var30);
            var4.vertex(var52, var38 + 0.999, var48, var26, var30);
            var4.vertex(var50, var38 + 0.001, var56, var24, var34);
            var4.vertex(var52, var38 + 0.001, var56, var26, var34);
            var4.vertex(var52, var38 + 0.001, var48, var26, var30);
            var4.vertex(var50, var38 + 0.001, var48, var24, var30);
        } else if (!var59 && !var61 && !var60) {
            var4.vertex(var50, var38 + 0.999, var56, var14, var20);
            var4.vertex(var50, var38 + 0.001, var56, var14, var22);
            var4.vertex(var52, var38 + 0.001, var56, var16, var22);
            var4.vertex(var52, var38 + 0.999, var56, var16, var20);
        }

        var4.vertex(var52, var38 + 0.999, var54, var26, var32);
        var4.vertex(var50, var38 + 0.999, var54, var24, var32);
        var4.vertex(var50, var38 + 0.999, var56, var24, var34);
        var4.vertex(var52, var38 + 0.999, var56, var26, var34);
        var4.vertex(var50, var38 + 0.001, var54, var24, var32);
        var4.vertex(var52, var38 + 0.001, var54, var26, var32);
        var4.vertex(var52, var38 + 0.001, var56, var26, var34);
        var4.vertex(var50, var38 + 0.001, var56, var24, var34);
        if (var68) {
            var4.vertex(var42, var38 + 0.999, var54, var14, var20);
            var4.vertex(var42, var38 + 0.001, var54, var14, var22);
            var4.vertex(var42, var38 + 0.001, var56, var16, var22);
            var4.vertex(var42, var38 + 0.999, var56, var16, var20);
            var4.vertex(var44, var38 + 0.999, var56, var14, var20);
            var4.vertex(var44, var38 + 0.001, var56, var14, var22);
            var4.vertex(var44, var38 + 0.001, var54, var16, var22);
            var4.vertex(var44, var38 + 0.999, var54, var16, var20);
            var4.vertex(var52, var38 + 0.999, var46, var16, var20);
            var4.vertex(var52, var38 + 0.001, var46, var16, var22);
            var4.vertex(var50, var38 + 0.001, var46, var14, var22);
            var4.vertex(var50, var38 + 0.999, var46, var14, var20);
            var4.vertex(var50, var38 + 0.999, var48, var14, var20);
            var4.vertex(var50, var38 + 0.001, var48, var14, var22);
            var4.vertex(var52, var38 + 0.001, var48, var16, var22);
            var4.vertex(var52, var38 + 0.999, var48, var16, var20);
        }

        return true;
    }

    public boolean tesselatePaneBlock(PaneBlock var1, BlockPos var2) {
        int var3 = this.world.getHeight();
        Tesselator var4 = Tesselator.INSTANCE;
        var4.brightness(var1.getLightColor(this.world, var2));
        int var5 = var1.getColor(this.world, var2);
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

        var4.color(var6, var7, var8);
        Sprite var67;
        Sprite var68;
        if (this.hasForcedSprite()) {
            var67 = this.forcedSprite;
            var68 = this.forcedSprite;
        } else {
            int var69 = this.world.getBlockMetadata(var2);
            var67 = this.getSprite(var1, Direction.DOWN, var69);
            var68 = var1.getTopSprite();
        }

        double var70 = var67.getUMin();
        double var13 = var67.getU(8.0);
        double var15 = var67.getUMax();
        double var17 = var67.getVMin();
        double var19 = var67.getVMax();
        double var21 = var68.getU(7.0);
        double var23 = var68.getU(9.0);
        double var25 = var68.getVMin();
        double var27 = var68.getV(8.0);
        double var29 = var68.getVMax();
        double var31 = var2.getX();
        double var33 = var2.getY();
        double var35 = var2.getZ();
        double var37 = var31;
        double var39 = var31 + 0.5;
        double var41 = var31 + 1.0;
        double var43 = var35;
        double var45 = var35 + 0.5;
        double var47 = var35 + 1.0;
        double var49 = var31 + 0.5 - 0.0625;
        double var51 = var31 + 0.5 + 0.0625;
        double var53 = var35 + 0.5 - 0.0625;
        double var55 = var35 + 0.5 + 0.0625;
        boolean var57 = var1.shouldConnectTo(this.world.getBlock(var2.north()));
        boolean var58 = var1.shouldConnectTo(this.world.getBlock(var2.south()));
        boolean var59 = var1.shouldConnectTo(this.world.getBlock(var2.west()));
        boolean var60 = var1.shouldConnectTo(this.world.getBlock(var2.east()));
        boolean var61 = var1.shouldRenderFace(this.world, var2.up(), Direction.UP);
        boolean var62 = var1.shouldRenderFace(this.world, var2.down(), Direction.DOWN);
        double var63 = 0.01;
        double var65 = 0.005;
        if ((!var59 || !var60) && (var59 || var60 || var57 || var58)) {
            if (var59) {
                var4.vertex(var37, var33 + 1.0, var45, var70, var17);
                var4.vertex(var37, var33 + 0.0, var45, var70, var19);
                var4.vertex(var39, var33 + 0.0, var45, var13, var19);
                var4.vertex(var39, var33 + 1.0, var45, var13, var17);
                var4.vertex(var39, var33 + 1.0, var45, var70, var17);
                var4.vertex(var39, var33 + 0.0, var45, var70, var19);
                var4.vertex(var37, var33 + 0.0, var45, var13, var19);
                var4.vertex(var37, var33 + 1.0, var45, var13, var17);
                if (!var58 && !var57) {
                    var4.vertex(var39, var33 + 1.0, var55, var21, var25);
                    var4.vertex(var39, var33 + 0.0, var55, var21, var29);
                    var4.vertex(var39, var33 + 0.0, var53, var23, var29);
                    var4.vertex(var39, var33 + 1.0, var53, var23, var25);
                    var4.vertex(var39, var33 + 1.0, var53, var21, var25);
                    var4.vertex(var39, var33 + 0.0, var53, var21, var29);
                    var4.vertex(var39, var33 + 0.0, var55, var23, var29);
                    var4.vertex(var39, var33 + 1.0, var55, var23, var25);
                }

                if (var61 || var33 < var3 - 1 && this.world.isAir(var2.west().up())) {
                    var4.vertex(var37, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var29);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var29);
                    var4.vertex(var37, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var37, var33 + 1.0 + 0.01, var55, var23, var29);
                    var4.vertex(var37, var33 + 1.0 + 0.01, var53, var21, var29);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var27);
                }

                if (var62 || var33 > 1.0 && this.world.isAir(var2.west().down())) {
                    var4.vertex(var37, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 - 0.01, var55, var23, var29);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var29);
                    var4.vertex(var37, var33 - 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var37, var33 - 0.01, var55, var23, var29);
                    var4.vertex(var37, var33 - 0.01, var53, var21, var29);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var27);
                }
            } else if (var60) {
                var4.vertex(var39, var33 + 1.0, var45, var13, var17);
                var4.vertex(var39, var33 + 0.0, var45, var13, var19);
                var4.vertex(var41, var33 + 0.0, var45, var15, var19);
                var4.vertex(var41, var33 + 1.0, var45, var15, var17);
                var4.vertex(var41, var33 + 1.0, var45, var13, var17);
                var4.vertex(var41, var33 + 0.0, var45, var13, var19);
                var4.vertex(var39, var33 + 0.0, var45, var15, var19);
                var4.vertex(var39, var33 + 1.0, var45, var15, var17);
                if (!var58 && !var57) {
                    var4.vertex(var39, var33 + 1.0, var53, var21, var25);
                    var4.vertex(var39, var33 + 0.0, var53, var21, var29);
                    var4.vertex(var39, var33 + 0.0, var55, var23, var29);
                    var4.vertex(var39, var33 + 1.0, var55, var23, var25);
                    var4.vertex(var39, var33 + 1.0, var55, var21, var25);
                    var4.vertex(var39, var33 + 0.0, var55, var21, var29);
                    var4.vertex(var39, var33 + 0.0, var53, var23, var29);
                    var4.vertex(var39, var33 + 1.0, var53, var23, var25);
                }

                if (var61 || var33 < var3 - 1 && this.world.isAir(var2.east().up())) {
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var25);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var25);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var55, var23, var25);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var53, var21, var25);
                }

                if (var62 || var33 > 1.0 && this.world.isAir(var2.east().down())) {
                    var4.vertex(var39, var33 - 0.01, var55, var23, var25);
                    var4.vertex(var41, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var41, var33 - 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var25);
                    var4.vertex(var41, var33 - 0.01, var55, var23, var25);
                    var4.vertex(var39, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var27);
                    var4.vertex(var41, var33 - 0.01, var53, var21, var25);
                }
            }
        } else {
            var4.vertex(var37, var33 + 1.0, var45, var70, var17);
            var4.vertex(var37, var33 + 0.0, var45, var70, var19);
            var4.vertex(var41, var33 + 0.0, var45, var15, var19);
            var4.vertex(var41, var33 + 1.0, var45, var15, var17);
            var4.vertex(var41, var33 + 1.0, var45, var70, var17);
            var4.vertex(var41, var33 + 0.0, var45, var70, var19);
            var4.vertex(var37, var33 + 0.0, var45, var15, var19);
            var4.vertex(var37, var33 + 1.0, var45, var15, var17);
            if (var61) {
                var4.vertex(var37, var33 + 1.0 + 0.01, var55, var23, var29);
                var4.vertex(var41, var33 + 1.0 + 0.01, var55, var23, var25);
                var4.vertex(var41, var33 + 1.0 + 0.01, var53, var21, var25);
                var4.vertex(var37, var33 + 1.0 + 0.01, var53, var21, var29);
                var4.vertex(var41, var33 + 1.0 + 0.01, var55, var23, var29);
                var4.vertex(var37, var33 + 1.0 + 0.01, var55, var23, var25);
                var4.vertex(var37, var33 + 1.0 + 0.01, var53, var21, var25);
                var4.vertex(var41, var33 + 1.0 + 0.01, var53, var21, var29);
            } else {
                if (var33 < var3 - 1 && this.world.isAir(var2.west().up())) {
                    var4.vertex(var37, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var29);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var29);
                    var4.vertex(var37, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var37, var33 + 1.0 + 0.01, var55, var23, var29);
                    var4.vertex(var37, var33 + 1.0 + 0.01, var53, var21, var29);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var27);
                }

                if (var33 < var3 - 1 && this.world.isAir(var2.east().up())) {
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var25);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var25);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var55, var23, var25);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.vertex(var41, var33 + 1.0 + 0.01, var53, var21, var25);
                }
            }

            if (var62) {
                var4.vertex(var37, var33 - 0.01, var55, var23, var29);
                var4.vertex(var41, var33 - 0.01, var55, var23, var25);
                var4.vertex(var41, var33 - 0.01, var53, var21, var25);
                var4.vertex(var37, var33 - 0.01, var53, var21, var29);
                var4.vertex(var41, var33 - 0.01, var55, var23, var29);
                var4.vertex(var37, var33 - 0.01, var55, var23, var25);
                var4.vertex(var37, var33 - 0.01, var53, var21, var25);
                var4.vertex(var41, var33 - 0.01, var53, var21, var29);
            } else {
                if (var33 > 1.0 && this.world.isAir(var2.west().down())) {
                    var4.vertex(var37, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 - 0.01, var55, var23, var29);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var29);
                    var4.vertex(var37, var33 - 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var37, var33 - 0.01, var55, var23, var29);
                    var4.vertex(var37, var33 - 0.01, var53, var21, var29);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var27);
                }

                if (var33 > 1.0 && this.world.isAir(var2.east().down())) {
                    var4.vertex(var39, var33 - 0.01, var55, var23, var25);
                    var4.vertex(var41, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var41, var33 - 0.01, var53, var21, var27);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var25);
                    var4.vertex(var41, var33 - 0.01, var55, var23, var25);
                    var4.vertex(var39, var33 - 0.01, var55, var23, var27);
                    var4.vertex(var39, var33 - 0.01, var53, var21, var27);
                    var4.vertex(var41, var33 - 0.01, var53, var21, var25);
                }
            }
        }

        if ((!var57 || !var58) && (var59 || var60 || var57 || var58)) {
            if (var57) {
                var4.vertex(var39, var33 + 1.0, var43, var70, var17);
                var4.vertex(var39, var33 + 0.0, var43, var70, var19);
                var4.vertex(var39, var33 + 0.0, var45, var13, var19);
                var4.vertex(var39, var33 + 1.0, var45, var13, var17);
                var4.vertex(var39, var33 + 1.0, var45, var70, var17);
                var4.vertex(var39, var33 + 0.0, var45, var70, var19);
                var4.vertex(var39, var33 + 0.0, var43, var13, var19);
                var4.vertex(var39, var33 + 1.0, var43, var13, var17);
                if (!var60 && !var59) {
                    var4.vertex(var49, var33 + 1.0, var45, var21, var25);
                    var4.vertex(var49, var33 + 0.0, var45, var21, var29);
                    var4.vertex(var51, var33 + 0.0, var45, var23, var29);
                    var4.vertex(var51, var33 + 1.0, var45, var23, var25);
                    var4.vertex(var51, var33 + 1.0, var45, var21, var25);
                    var4.vertex(var51, var33 + 0.0, var45, var21, var29);
                    var4.vertex(var49, var33 + 0.0, var45, var23, var29);
                    var4.vertex(var49, var33 + 1.0, var45, var23, var25);
                }

                if (var61 || var33 < var3 - 1 && this.world.isAir(var2.north().up())) {
                    var4.vertex(var49, var33 + 1.0 + 0.005, var43, var23, var25);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var23, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var21, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var43, var21, var25);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var23, var25);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var43, var23, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var43, var21, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var21, var25);
                }

                if (var62 || var33 > 1.0 && this.world.isAir(var2.north().down())) {
                    var4.vertex(var49, var33 - 0.005, var43, var23, var25);
                    var4.vertex(var49, var33 - 0.005, var45, var23, var27);
                    var4.vertex(var51, var33 - 0.005, var45, var21, var27);
                    var4.vertex(var51, var33 - 0.005, var43, var21, var25);
                    var4.vertex(var49, var33 - 0.005, var45, var23, var25);
                    var4.vertex(var49, var33 - 0.005, var43, var23, var27);
                    var4.vertex(var51, var33 - 0.005, var43, var21, var27);
                    var4.vertex(var51, var33 - 0.005, var45, var21, var25);
                }
            } else if (var58) {
                var4.vertex(var39, var33 + 1.0, var45, var13, var17);
                var4.vertex(var39, var33 + 0.0, var45, var13, var19);
                var4.vertex(var39, var33 + 0.0, var47, var15, var19);
                var4.vertex(var39, var33 + 1.0, var47, var15, var17);
                var4.vertex(var39, var33 + 1.0, var47, var13, var17);
                var4.vertex(var39, var33 + 0.0, var47, var13, var19);
                var4.vertex(var39, var33 + 0.0, var45, var15, var19);
                var4.vertex(var39, var33 + 1.0, var45, var15, var17);
                if (!var60 && !var59) {
                    var4.vertex(var51, var33 + 1.0, var45, var21, var25);
                    var4.vertex(var51, var33 + 0.0, var45, var21, var29);
                    var4.vertex(var49, var33 + 0.0, var45, var23, var29);
                    var4.vertex(var49, var33 + 1.0, var45, var23, var25);
                    var4.vertex(var49, var33 + 1.0, var45, var21, var25);
                    var4.vertex(var49, var33 + 0.0, var45, var21, var29);
                    var4.vertex(var51, var33 + 0.0, var45, var23, var29);
                    var4.vertex(var51, var33 + 1.0, var45, var23, var25);
                }

                if (var61 || var33 < var3 - 1 && this.world.isAir(var2.south().up())) {
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var21, var27);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var47, var21, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var47, var23, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var23, var27);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var47, var21, var27);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var21, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var23, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var47, var23, var27);
                }

                if (var62 || var33 > 1.0 && this.world.isAir(var2.south().down())) {
                    var4.vertex(var49, var33 - 0.005, var45, var21, var27);
                    var4.vertex(var49, var33 - 0.005, var47, var21, var29);
                    var4.vertex(var51, var33 - 0.005, var47, var23, var29);
                    var4.vertex(var51, var33 - 0.005, var45, var23, var27);
                    var4.vertex(var49, var33 - 0.005, var47, var21, var27);
                    var4.vertex(var49, var33 - 0.005, var45, var21, var29);
                    var4.vertex(var51, var33 - 0.005, var45, var23, var29);
                    var4.vertex(var51, var33 - 0.005, var47, var23, var27);
                }
            }
        } else {
            var4.vertex(var39, var33 + 1.0, var47, var70, var17);
            var4.vertex(var39, var33 + 0.0, var47, var70, var19);
            var4.vertex(var39, var33 + 0.0, var43, var15, var19);
            var4.vertex(var39, var33 + 1.0, var43, var15, var17);
            var4.vertex(var39, var33 + 1.0, var43, var70, var17);
            var4.vertex(var39, var33 + 0.0, var43, var70, var19);
            var4.vertex(var39, var33 + 0.0, var47, var15, var19);
            var4.vertex(var39, var33 + 1.0, var47, var15, var17);
            if (var61) {
                var4.vertex(var51, var33 + 1.0 + 0.005, var47, var23, var29);
                var4.vertex(var51, var33 + 1.0 + 0.005, var43, var23, var25);
                var4.vertex(var49, var33 + 1.0 + 0.005, var43, var21, var25);
                var4.vertex(var49, var33 + 1.0 + 0.005, var47, var21, var29);
                var4.vertex(var51, var33 + 1.0 + 0.005, var43, var23, var29);
                var4.vertex(var51, var33 + 1.0 + 0.005, var47, var23, var25);
                var4.vertex(var49, var33 + 1.0 + 0.005, var47, var21, var25);
                var4.vertex(var49, var33 + 1.0 + 0.005, var43, var21, var29);
            } else {
                if (var33 < var3 - 1 && this.world.isAir(var2.north().up())) {
                    var4.vertex(var49, var33 + 1.0 + 0.005, var43, var23, var25);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var23, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var21, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var43, var21, var25);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var23, var25);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var43, var23, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var43, var21, var27);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var21, var25);
                }

                if (var33 < var3 - 1 && this.world.isAir(var2.south().up())) {
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var21, var27);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var47, var21, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var47, var23, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var23, var27);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var47, var21, var27);
                    var4.vertex(var49, var33 + 1.0 + 0.005, var45, var21, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var45, var23, var29);
                    var4.vertex(var51, var33 + 1.0 + 0.005, var47, var23, var27);
                }
            }

            if (var62) {
                var4.vertex(var51, var33 - 0.005, var47, var23, var29);
                var4.vertex(var51, var33 - 0.005, var43, var23, var25);
                var4.vertex(var49, var33 - 0.005, var43, var21, var25);
                var4.vertex(var49, var33 - 0.005, var47, var21, var29);
                var4.vertex(var51, var33 - 0.005, var43, var23, var29);
                var4.vertex(var51, var33 - 0.005, var47, var23, var25);
                var4.vertex(var49, var33 - 0.005, var47, var21, var25);
                var4.vertex(var49, var33 - 0.005, var43, var21, var29);
            } else {
                if (var33 > 1.0 && this.world.isAir(var2.north().down())) {
                    var4.vertex(var49, var33 - 0.005, var43, var23, var25);
                    var4.vertex(var49, var33 - 0.005, var45, var23, var27);
                    var4.vertex(var51, var33 - 0.005, var45, var21, var27);
                    var4.vertex(var51, var33 - 0.005, var43, var21, var25);
                    var4.vertex(var49, var33 - 0.005, var45, var23, var25);
                    var4.vertex(var49, var33 - 0.005, var43, var23, var27);
                    var4.vertex(var51, var33 - 0.005, var43, var21, var27);
                    var4.vertex(var51, var33 - 0.005, var45, var21, var25);
                }

                if (var33 > 1.0 && this.world.isAir(var2.south().down())) {
                    var4.vertex(var49, var33 - 0.005, var45, var21, var27);
                    var4.vertex(var49, var33 - 0.005, var47, var21, var29);
                    var4.vertex(var51, var33 - 0.005, var47, var23, var29);
                    var4.vertex(var51, var33 - 0.005, var45, var23, var27);
                    var4.vertex(var49, var33 - 0.005, var47, var21, var27);
                    var4.vertex(var49, var33 - 0.005, var45, var21, var29);
                    var4.vertex(var51, var33 - 0.005, var45, var23, var29);
                    var4.vertex(var51, var33 - 0.005, var47, var23, var27);
                }
            }
        }

        return true;
    }

    public boolean tesselateCross(Block var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        int var4 = var1.getColor(this.world, var2);
        float var5 = (var4 >> 16 & 0xFF) / 255.0F;
        float var6 = (var4 >> 8 & 0xFF) / 255.0F;
        float var7 = (var4 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var8 = (var5 * 30.0F + var6 * 59.0F + var7 * 11.0F) / 100.0F;
            float var9 = (var5 * 30.0F + var6 * 70.0F) / 100.0F;
            float var10 = (var5 * 30.0F + var7 * 70.0F) / 100.0F;
            var5 = var8;
            var6 = var9;
            var7 = var10;
        }

        var3.color(var5, var6, var7);
        int var19 = var2.getX();
        int var20 = var2.getY();
        int var21 = var2.getZ();
        double var11 = var19;
        double var13 = var20;
        double var15 = var21;
        if (var1 == Blocks.TALLGRASS) {
            long var17 = var19 * 3129871 ^ var21 * 116129781L ^ var20;
            var17 = var17 * var17 * 42317861L + var17 * 11L;
            var11 += ((float)(var17 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            var13 += ((float)(var17 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            var15 += ((float)(var17 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
        } else if (var1 == Blocks.RED_FLOWER || var1 == Blocks.YELLOW_FLOWER) {
            long var23 = var19 * 3129871 ^ var21 * 116129781L ^ var20;
            var23 = var23 * var23 * 42317861L + var23 * 11L;
            var11 += ((float)(var23 >> 16 & 15L) / 15.0F - 0.5) * 0.3;
            var15 += ((float)(var23 >> 24 & 15L) / 15.0F - 0.5) * 0.3;
        }

        Sprite var25 = this.getSprite(var1, Direction.DOWN, this.world.getBlockMetadata(var2));
        this.tesselateCross(var25, var11, var13, var15, 1.0F);
        return true;
    }

    public boolean tesselateDoublePlant(DoublePlantBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        int var4 = var1.getColor(this.world, var2);
        float var5 = (var4 >> 16 & 0xFF) / 255.0F;
        float var6 = (var4 >> 8 & 0xFF) / 255.0F;
        float var7 = (var4 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var8 = (var5 * 30.0F + var6 * 59.0F + var7 * 11.0F) / 100.0F;
            float var9 = (var5 * 30.0F + var6 * 70.0F) / 100.0F;
            float var10 = (var5 * 30.0F + var7 * 70.0F) / 100.0F;
            var5 = var8;
            var6 = var9;
            var7 = var10;
        }

        var3.color(var5, var6, var7);
        int var59 = var2.getX();
        int var60 = var2.getY();
        int var61 = var2.getZ();
        long var11 = var59 * 3129871 ^ var61 * 116129781L;
        var11 = var11 * var11 * 42317861L + var11 * 11L;
        double var13 = var59;
        double var15 = var60;
        double var17 = var61;
        var13 += ((float)(var11 >> 16 & 15L) / 15.0F - 0.5) * 0.3;
        var17 += ((float)(var11 >> 24 & 15L) / 15.0F - 0.5) * 0.3;
        int var19 = this.world.getBlockMetadata(var2);
        int var20 = 0;
        boolean var21 = DoublePlantBlock.isBottomHalf(var19);
        if (var21) {
            if (this.world.getBlock(var2.down()) != var1) {
                return false;
            }

            var20 = DoublePlantBlock.getVariant(this.world.getBlockMetadata(var2.down()));
        } else {
            var20 = DoublePlantBlock.getVariant(var19);
        }

        Sprite var22 = var1.getSprite(var21, var20);
        this.tesselateCross(var22, var13, var15, var17, 1.0F);
        if (var21 && var20 == 0) {
            Sprite var23 = var1.sunflowerSprite[0];
            double var24 = Math.cos(var11 * 0.8) * Math.PI * 0.1;
            double var26 = Math.cos(var24);
            double var28 = Math.sin(var24);
            double var30 = var23.getUMin();
            double var32 = var23.getVMin();
            double var34 = var23.getUMax();
            double var36 = var23.getVMax();
            double var38 = 0.3;
            double var40 = -0.05;
            double var42 = 0.5 + 0.3 * var26 - 0.5 * var28;
            double var44 = 0.5 + 0.5 * var26 + 0.3 * var28;
            double var46 = 0.5 + 0.3 * var26 + 0.5 * var28;
            double var48 = 0.5 + -0.5 * var26 + 0.3 * var28;
            double var50 = 0.5 + -0.05 * var26 + 0.5 * var28;
            double var52 = 0.5 + -0.5 * var26 + -0.05 * var28;
            double var54 = 0.5 + -0.05 * var26 - 0.5 * var28;
            double var56 = 0.5 + 0.5 * var26 + -0.05 * var28;
            var3.vertex(var13 + var50, var15 + 1.0, var17 + var52, var30, var36);
            var3.vertex(var13 + var54, var15 + 1.0, var17 + var56, var34, var36);
            var3.vertex(var13 + var42, var15 + 0.0, var17 + var44, var34, var32);
            var3.vertex(var13 + var46, var15 + 0.0, var17 + var48, var30, var32);
            Sprite var58 = var1.sunflowerSprite[1];
            var30 = var58.getUMin();
            var32 = var58.getVMin();
            var34 = var58.getUMax();
            var36 = var58.getVMax();
            var3.vertex(var13 + var54, var15 + 1.0, var17 + var56, var30, var36);
            var3.vertex(var13 + var50, var15 + 1.0, var17 + var52, var34, var36);
            var3.vertex(var13 + var46, var15 + 0.0, var17 + var48, var34, var32);
            var3.vertex(var13 + var42, var15 + 0.0, var17 + var44, var30, var32);
        }

        return true;
    }

    public boolean tesselateStem(Block var1, BlockPos var2) {
        StemBlock var3 = (StemBlock)var1;
        Tesselator var4 = Tesselator.INSTANCE;
        var4.brightness(var3.getLightColor(this.world, var2));
        int var5 = var3.getColor(this.world, var2);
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

        var4.color(var6, var7, var8);
        var3.updateShape(this.world, var2);
        int var16 = var3.getConnectDirection(this.world, var2);
        double var17 = var2.getX();
        double var12 = var2.getY();
        double var14 = var2.getZ();
        if (var16 < 0) {
            this.tesselateStem(var3, this.world.getBlockMetadata(var2), this.maxY, var17, var12 - 0.0625, var14);
        } else {
            this.tesselateStem(var3, this.world.getBlockMetadata(var2), 0.5, var17, var12 - 0.0625, var14);
            this.tesselateConnectedStem(var3, this.world.getBlockMetadata(var2), var16, this.maxY, var17, var12 - 0.0625, var14);
        }

        return true;
    }

    public boolean tesselatePlant(Block var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        double var4 = var2.getX();
        double var6 = var2.getY();
        double var8 = var2.getZ();
        this.tesselatePlant(var1, this.world.getBlockMetadata(var2), var4, var6 - 0.0625, var8);
        return true;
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

    public void tesselateStem(Block var1, int var2, double var3, double var5, double var7, double var9) {
        Tesselator var11 = Tesselator.INSTANCE;
        Sprite var12 = this.getSprite(var1, Direction.DOWN, var2);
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

    public boolean tesselateLilyPad(Block var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        Sprite var4 = this.getSprite(var1, Direction.UP);
        if (this.hasForcedSprite()) {
            var4 = this.forcedSprite;
        }

        float var5 = 0.015625F;
        double var6 = var4.getUMin();
        double var8 = var4.getVMin();
        double var10 = var4.getUMax();
        double var12 = var4.getVMax();
        int var14 = var2.getX();
        int var15 = var2.getY();
        int var16 = var2.getZ();
        long var17 = var14 * 3129871 ^ var16 * 116129781L ^ var15;
        var17 = var17 * var17 * 42317861L + var17 * 11L;
        int var19 = (int)(var17 >> 16 & 3L);
        var3.brightness(var1.getLightColor(this.world, var2));
        float var20 = var14 + 0.5F;
        float var21 = var16 + 0.5F;
        float var22 = (var19 & 1) * 0.5F * (1 - var19 / 2 % 2 * 2);
        float var23 = (var19 + 1 & 1) * 0.5F * (1 - (var19 + 1) / 2 % 2 * 2);
        var3.color(var1.getColor());
        var3.vertex(var20 + var22 - var23, var15 + var5, var21 + var22 + var23, var6, var8);
        var3.vertex(var20 + var22 + var23, var15 + var5, var21 - var22 + var23, var10, var8);
        var3.vertex(var20 - var22 + var23, var15 + var5, var21 - var22 - var23, var10, var12);
        var3.vertex(var20 - var22 - var23, var15 + var5, var21 + var22 - var23, var6, var12);
        var3.color((var1.getColor() & 16711422) >> 1);
        var3.vertex(var20 - var22 - var23, var15 + var5, var21 + var22 - var23, var6, var12);
        var3.vertex(var20 - var22 + var23, var15 + var5, var21 - var22 - var23, var10, var12);
        var3.vertex(var20 + var22 + var23, var15 + var5, var21 - var22 + var23, var10, var8);
        var3.vertex(var20 + var22 - var23, var15 + var5, var21 + var22 + var23, var6, var8);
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
        Sprite var10 = this.getSprite(var1, Direction.DOWN, var2);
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

    public boolean tesselateLiquid(Block var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        int var4 = var1.getColor(this.world, var2);
        float var5 = (var4 >> 16 & 0xFF) / 255.0F;
        float var6 = (var4 >> 8 & 0xFF) / 255.0F;
        float var7 = (var4 & 0xFF) / 255.0F;
        boolean var8 = var1.shouldRenderFace(this.world, var2.up(), Direction.UP);
        boolean var9 = var1.shouldRenderFace(this.world, var2.down(), Direction.DOWN);
        boolean[] var10 = new boolean[]{
            var1.shouldRenderFace(this.world, var2.north(), Direction.NORTH),
            var1.shouldRenderFace(this.world, var2.south(), Direction.SOUTH),
            var1.shouldRenderFace(this.world, var2.west(), Direction.WEST),
            var1.shouldRenderFace(this.world, var2.east(), Direction.EAST)
        };
        if (!var8 && !var9 && !var10[0] && !var10[1] && !var10[2] && !var10[3]) {
            return false;
        }

        boolean var11 = false;
        float var12 = 0.5F;
        float var13 = 1.0F;
        float var14 = 0.8F;
        float var15 = 0.6F;
        double var16 = 0.0;
        double var18 = 1.0;
        Material var20 = var1.getMaterial();
        int var21 = this.world.getBlockMetadata(var2);
        double var22 = this.getLiquidHeight(var2, var20);
        double var24 = this.getLiquidHeight(var2.south(), var20);
        double var26 = this.getLiquidHeight(var2.east().south(), var20);
        double var28 = this.getLiquidHeight(var2.east(), var20);
        double var30 = var2.getX();
        double var32 = var2.getY();
        double var34 = var2.getZ();
        double var36 = 0.001F;
        if (this.renderFaceAlways || var8) {
            var11 = true;
            Sprite var38 = this.getSprite(var1, Direction.UP, var21);
            float var39 = (float)LiquidBlock.getFlowAngle(this.world, var2, var20);
            if (var39 > -999.0F) {
                var38 = this.getSprite(var1, Direction.NORTH, var21);
            }

            var22 -= var36;
            var24 -= var36;
            var26 -= var36;
            var28 -= var36;
            double var40;
            double var42;
            double var44;
            double var46;
            double var48;
            double var50;
            double var52;
            double var54;
            if (var39 < -999.0F) {
                var40 = var38.getU(0.0);
                var48 = var38.getV(0.0);
                var42 = var40;
                var50 = var38.getV(16.0);
                var44 = var38.getU(16.0);
                var52 = var50;
                var46 = var44;
                var54 = var48;
            } else {
                float var56 = MathHelper.sin(var39) * 0.25F;
                float var57 = MathHelper.cos(var39) * 0.25F;
                float var58 = 8.0F;
                var40 = var38.getU(8.0F + (-var57 - var56) * 16.0F);
                var48 = var38.getV(8.0F + (-var57 + var56) * 16.0F);
                var42 = var38.getU(8.0F + (-var57 + var56) * 16.0F);
                var50 = var38.getV(8.0F + (var57 + var56) * 16.0F);
                var44 = var38.getU(8.0F + (var57 + var56) * 16.0F);
                var52 = var38.getV(8.0F + (var57 - var56) * 16.0F);
                var46 = var38.getU(8.0F + (var57 - var56) * 16.0F);
                var54 = var38.getV(8.0F + (-var57 - var56) * 16.0F);
            }

            var3.brightness(var1.getLightColor(this.world, var2));
            var3.color(var13 * var5, var13 * var6, var13 * var7);
            var3.vertex(var30 + 0.0, var32 + var22, var34 + 0.0, var40, var48);
            var3.vertex(var30 + 0.0, var32 + var24, var34 + 1.0, var42, var50);
            var3.vertex(var30 + 1.0, var32 + var26, var34 + 1.0, var44, var52);
            var3.vertex(var30 + 1.0, var32 + var28, var34 + 0.0, var46, var54);
            var3.vertex(var30 + 0.0, var32 + var22, var34 + 0.0, var40, var48);
            var3.vertex(var30 + 1.0, var32 + var28, var34 + 0.0, var46, var54);
            var3.vertex(var30 + 1.0, var32 + var26, var34 + 1.0, var44, var52);
            var3.vertex(var30 + 0.0, var32 + var24, var34 + 1.0, var42, var50);
        }

        if (this.renderFaceAlways || var9) {
            var3.brightness(var1.getLightColor(this.world, var2.down()));
            var3.color(var12, var12, var12);
            this.tesselateBottomFace(var1, var30, var32 + var36, var34, this.getSprite(var1, Direction.DOWN));
            var11 = true;
        }

        for (int var61 = 0; var61 < 4; var61++) {
            int var62 = 0;
            int var63 = 0;
            if (var61 == 0) {
                var63--;
            }

            if (var61 == 1) {
                var63++;
            }

            if (var61 == 2) {
                var62--;
            }

            if (var61 == 3) {
                var62++;
            }

            BlockPos var41 = var2.add(var62, 0, var63);
            Sprite var64 = this.getSprite(var1, Direction.byId(var61 + 2), var21);
            if (this.renderFaceAlways || var10[var61]) {
                double var43;
                double var45;
                double var47;
                double var49;
                double var51;
                double var53;
                if (var61 == 0) {
                    var43 = var22;
                    var45 = var28;
                    var47 = var30;
                    var51 = var30 + 1.0;
                    var49 = var34 + var36;
                    var53 = var34 + var36;
                } else if (var61 == 1) {
                    var43 = var26;
                    var45 = var24;
                    var47 = var30 + 1.0;
                    var51 = var30;
                    var49 = var34 + 1.0 - var36;
                    var53 = var34 + 1.0 - var36;
                } else if (var61 == 2) {
                    var43 = var24;
                    var45 = var22;
                    var47 = var30 + var36;
                    var51 = var30 + var36;
                    var49 = var34 + 1.0;
                    var53 = var34;
                } else {
                    var43 = var28;
                    var45 = var26;
                    var47 = var30 + 1.0 - var36;
                    var51 = var30 + 1.0 - var36;
                    var49 = var34;
                    var53 = var34 + 1.0;
                }

                var11 = true;
                float var55 = var64.getU(0.0);
                float var65 = var64.getU(8.0);
                float var66 = var64.getV((1.0 - var43) * 16.0 * 0.5);
                float var67 = var64.getV((1.0 - var45) * 16.0 * 0.5);
                float var59 = var64.getV(8.0);
                var3.brightness(var1.getLightColor(this.world, var41));
                float var60 = 1.0F;
                var60 *= var61 < 2 ? var14 : var15;
                var3.color(var13 * var60 * var5, var13 * var60 * var6, var13 * var60 * var7);
                var3.vertex(var47, var32 + var43, var49, var55, var66);
                var3.vertex(var51, var32 + var45, var53, var65, var67);
                var3.vertex(var51, var32 + 0.0, var53, var65, var59);
                var3.vertex(var47, var32 + 0.0, var49, var55, var59);
                var3.vertex(var47, var32 + 0.0, var49, var55, var59);
                var3.vertex(var51, var32 + 0.0, var53, var65, var59);
                var3.vertex(var51, var32 + var45, var53, var65, var67);
                var3.vertex(var47, var32 + var43, var49, var55, var66);
            }
        }

        this.minY = var16;
        this.maxY = var18;
        return var11;
    }

    private float getLiquidHeight(BlockPos var1, Material var2) {
        int var3 = 0;
        float var4 = 0.0F;

        for (int var5 = 0; var5 < 4; var5++) {
            BlockPos var6 = var1.add(-(var5 & 1), 0, -(var5 >> 1 & 1));
            if (this.world.getBlock(var6.up()).getMaterial() == var2) {
                return 1.0F;
            }

            Material var7 = this.world.getBlock(var6).getMaterial();
            if (var7 == var2) {
                int var8 = this.world.getBlockMetadata(var6);
                if (var8 >= 8 || var8 == 0) {
                    var4 += LiquidBlock.getHeightLoss(var8) * 10.0F;
                    var3 += 10;
                }

                var4 += LiquidBlock.getHeightLoss(var8);
                var3++;
            } else if (!var7.isSolid()) {
                var4++;
                var3++;
            }
        }

        return 1.0F - var4 / var3;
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

    public boolean tesselateAxisBlock(Block var1, BlockPos var2) {
        int var3 = this.world.getBlockMetadata(var2);
        int var4 = var3 & 12;
        if (var4 == 4) {
            this.northFaceRotation = 1;
            this.southFaceRotation = 1;
            this.topFaceRotation = 1;
            this.bottomFaceRotation = 1;
        } else if (var4 == 8) {
            this.westFaceRotation = 1;
            this.eastFaceRotation = 1;
        }

        boolean var5 = this.tesselateBlock(var1, var2);
        this.westFaceRotation = 0;
        this.northFaceRotation = 0;
        this.southFaceRotation = 0;
        this.eastFaceRotation = 0;
        this.topFaceRotation = 0;
        this.bottomFaceRotation = 0;
        return var5;
    }

    public boolean tesselateQuartz(Block var1, BlockPos var2) {
        int var3 = this.world.getBlockMetadata(var2);
        if (var3 == 3) {
            this.northFaceRotation = 1;
            this.southFaceRotation = 1;
            this.topFaceRotation = 1;
            this.bottomFaceRotation = 1;
        } else if (var3 == 4) {
            this.westFaceRotation = 1;
            this.eastFaceRotation = 1;
        }

        boolean var4 = this.tesselateBlock(var1, var2);
        this.westFaceRotation = 0;
        this.northFaceRotation = 0;
        this.southFaceRotation = 0;
        this.eastFaceRotation = 0;
        this.topFaceRotation = 0;
        this.bottomFaceRotation = 0;
        return var4;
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
        if (this.getTopSprite(var1).getName().equals("grass_top")) {
            var11 = false;
        } else if (this.hasForcedSprite()) {
            var11 = false;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.down(), Direction.DOWN)) {
            BlockPos var14 = var2;
            if (this.minY <= 0.0) {
                var14 = var14.down();
            }

            this.bottomWestEdgeLightColor = var1.getLightColor(this.world, var14.west());
            this.bottomNorthEdgeLightColor = var1.getLightColor(this.world, var14.north());
            this.bottomSouthEdgeLightColor = var1.getLightColor(this.world, var14.south());
            this.bottomEastEdgeLightColor = var1.getLightColor(this.world, var14.east());
            this.bottomWestEdgeAmbientOcclusionLight = this.world.getBlock(var14.west()).getAmbientOcclusionLight();
            this.bottomNorthEdgeAmbientOcclusionLight = this.world.getBlock(var14.north()).getAmbientOcclusionLight();
            this.bottomSouthEdgeAmbientOcclusionLight = this.world.getBlock(var14.south()).getAmbientOcclusionLight();
            this.bottomEastEdgeAmbientOcclusionLight = this.world.getBlock(var14.east()).getAmbientOcclusionLight();
            boolean var15 = this.world.getBlock(var14.east().down()).isTranslucent();
            boolean var16 = this.world.getBlock(var14.west().down()).isTranslucent();
            boolean var17 = this.world.getBlock(var14.south().down()).isTranslucent();
            boolean var18 = this.world.getBlock(var14.north().down()).isTranslucent();
            if (!var18 && !var16) {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.bottomWestEdgeAmbientOcclusionLight;
                this.bottomNorthWestVertexLightColor = this.bottomWestEdgeLightColor;
            } else {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var14.west().north()).getAmbientOcclusionLight();
                this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var14.west().north());
            }

            if (!var17 && !var16) {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.bottomWestEdgeAmbientOcclusionLight;
                this.bottomSouthWestVertexLightColor = this.bottomWestEdgeLightColor;
            } else {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var14.west().south()).getAmbientOcclusionLight();
                this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var14.west().south());
            }

            if (!var18 && !var15) {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.bottomEastEdgeAmbientOcclusionLight;
                this.bottomNorthEastVertexLightColor = this.bottomEastEdgeLightColor;
            } else {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var14.east().north()).getAmbientOcclusionLight();
                this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var14.east().north());
            }

            if (!var17 && !var15) {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.bottomEastEdgeAmbientOcclusionLight;
                this.bottomSouthEastVertexLightColor = this.bottomEastEdgeLightColor;
            } else {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var14.east().south()).getAmbientOcclusionLight();
                this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var14.east().south());
            }

            int var19 = var12;
            if (this.minY <= 0.0 || !this.world.getBlock(var2.down()).isSolidRender()) {
                var19 = var1.getLightColor(this.world, var2.down());
            }

            float var20 = this.world.getBlock(var2.down()).getAmbientOcclusionLight();
            var7 = (
                    this.bottomSouthWestVertexAmbientOcclusionLight
                        + this.bottomWestEdgeAmbientOcclusionLight
                        + this.bottomSouthEdgeAmbientOcclusionLight
                        + var20
                )
                / 4.0F;
            var10 = (
                    this.bottomSouthEdgeAmbientOcclusionLight
                        + var20
                        + this.bottomSouthEastVertexAmbientOcclusionLight
                        + this.bottomEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            var9 = (
                    var20
                        + this.bottomNorthEdgeAmbientOcclusionLight
                        + this.bottomEastEdgeAmbientOcclusionLight
                        + this.bottomNorthEastVertexAmbientOcclusionLight
                )
                / 4.0F;
            var8 = (
                    this.bottomWestEdgeAmbientOcclusionLight
                        + this.bottomNorthWestVertexAmbientOcclusionLight
                        + var20
                        + this.bottomNorthEdgeAmbientOcclusionLight
                )
                / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(
                this.bottomSouthWestVertexLightColor, this.bottomWestEdgeLightColor, this.bottomSouthEdgeLightColor, var19
            );
            this.vertex4Brightness = this.interpolateLightColor(
                this.bottomSouthEdgeLightColor, this.bottomSouthEastVertexLightColor, this.bottomEastEdgeLightColor, var19
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.bottomNorthEdgeLightColor, this.bottomEastEdgeLightColor, this.bottomNorthEastVertexLightColor, var19
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.bottomWestEdgeLightColor, this.bottomNorthWestVertexLightColor, this.bottomNorthEdgeLightColor, var19
            );
            if (var11) {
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
            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.up(), Direction.UP)) {
            BlockPos var46 = var2;
            if (this.maxY >= 1.0) {
                var46 = var46.up();
            }

            this.topWestEdgeLightColor = var1.getLightColor(this.world, var46.west());
            this.topEastEdgeLightColor = var1.getLightColor(this.world, var46.east());
            this.topNorthEdgeLightColor = var1.getLightColor(this.world, var46.north());
            this.topSouthEdgeLightColor = var1.getLightColor(this.world, var46.south());
            this.topWestEdgeAmbientOcclusionLight = this.world.getBlock(var46.west()).getAmbientOcclusionLight();
            this.topEastEdgeAmbientOcclusionLight = this.world.getBlock(var46.east()).getAmbientOcclusionLight();
            this.topNorthEdgeAmbientOcclusionLight = this.world.getBlock(var46.north()).getAmbientOcclusionLight();
            this.topSouthEdgeAmbientOcclusionLight = this.world.getBlock(var46.south()).getAmbientOcclusionLight();
            boolean var51 = this.world.getBlock(var46.east().up()).isTranslucent();
            boolean var56 = this.world.getBlock(var46.west().up()).isTranslucent();
            boolean var61 = this.world.getBlock(var46.south().up()).isTranslucent();
            boolean var66 = this.world.getBlock(var46.north().up()).isTranslucent();
            if (!var66 && !var56) {
                this.topNorthWestVertexAmbientOcclusionLight = this.topWestEdgeAmbientOcclusionLight;
                this.topNorthWestVertexLightColor = this.topWestEdgeLightColor;
            } else {
                this.topNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var46.west().north()).getAmbientOcclusionLight();
                this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var46.west().north());
            }

            if (!var66 && !var51) {
                this.topNorthEastVertexAmbientOcclusionLight = this.topEastEdgeAmbientOcclusionLight;
                this.topNorthEastVertexLightColor = this.topEastEdgeLightColor;
            } else {
                this.topNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var46.east().north()).getAmbientOcclusionLight();
                this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var46.east().north());
            }

            if (!var61 && !var56) {
                this.topSouthWestVertexAmbientOcclusionLight = this.topWestEdgeAmbientOcclusionLight;
                this.topSouthWestVertexLightColor = this.topWestEdgeLightColor;
            } else {
                this.topSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var46.west().south()).getAmbientOcclusionLight();
                this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var46.west().south());
            }

            if (!var61 && !var51) {
                this.topSouthEastVertexAmbientOcclusionLight = this.topEastEdgeAmbientOcclusionLight;
                this.topSouthEastVertexLightColor = this.topEastEdgeLightColor;
            } else {
                this.topSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var46.east().south()).getAmbientOcclusionLight();
                this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var46.east().south());
            }

            int var71 = var12;
            if (this.maxY >= 1.0 || !this.world.getBlock(var2.up()).isSolidRender()) {
                var71 = var1.getLightColor(this.world, var2.up());
            }

            float var76 = this.world.getBlock(var2.up()).getAmbientOcclusionLight();
            var10 = (this.topSouthWestVertexAmbientOcclusionLight + this.topWestEdgeAmbientOcclusionLight + this.topSouthEdgeAmbientOcclusionLight + var76)
                / 4.0F;
            var7 = (this.topSouthEdgeAmbientOcclusionLight + var76 + this.topSouthEastVertexAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight)
                / 4.0F;
            var8 = (var76 + this.topNorthEdgeAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight + this.topNorthEastVertexAmbientOcclusionLight)
                / 4.0F;
            var9 = (this.topWestEdgeAmbientOcclusionLight + this.topNorthWestVertexAmbientOcclusionLight + var76 + this.topNorthEdgeAmbientOcclusionLight)
                / 4.0F;
            this.vertex4Brightness = this.interpolateLightColor(
                this.topSouthWestVertexLightColor, this.topWestEdgeLightColor, this.topSouthEdgeLightColor, var71
            );
            this.vertex1Brightness = this.interpolateLightColor(
                this.topSouthEdgeLightColor, this.topSouthEastVertexLightColor, this.topEastEdgeLightColor, var71
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.topNorthEdgeLightColor, this.topEastEdgeLightColor, this.topNorthEastVertexLightColor, var71
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.topWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topNorthEdgeLightColor, var71
            );
            this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3;
            this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4;
            this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5;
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
            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.north(), Direction.NORTH)) {
            BlockPos var47 = var2;
            if (this.minZ <= 0.0) {
                var47 = var47.north();
            }

            this.northWestEdgeAmbientOcclusionLight = this.world.getBlock(var47.west()).getAmbientOcclusionLight();
            this.bottomNorthEdgeAmbientOcclusionLight = this.world.getBlock(var47.down()).getAmbientOcclusionLight();
            this.topNorthEdgeAmbientOcclusionLight = this.world.getBlock(var47.up()).getAmbientOcclusionLight();
            this.northEastEdgeAmbientOcclusionLight = this.world.getBlock(var47.east()).getAmbientOcclusionLight();
            this.northWestEdgeLightColor = var1.getLightColor(this.world, var47.west());
            this.bottomNorthEdgeLightColor = var1.getLightColor(this.world, var47.down());
            this.topNorthEdgeLightColor = var1.getLightColor(this.world, var47.up());
            this.northEastEdgeLightColor = var1.getLightColor(this.world, var47.east());
            boolean var52 = this.world.getBlock(var47.east().north()).isTranslucent();
            boolean var57 = this.world.getBlock(var47.west().north()).isTranslucent();
            boolean var62 = this.world.getBlock(var47.up().north()).isTranslucent();
            boolean var67 = this.world.getBlock(var47.down().north()).isTranslucent();
            if (!var57 && !var67) {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.bottomNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var47.west().down()).getAmbientOcclusionLight();
                this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var47.west().down());
            }

            if (!var57 && !var62) {
                this.topNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.topNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.topNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var47.west().up()).getAmbientOcclusionLight();
                this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var47.west().up());
            }

            if (!var52 && !var67) {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.bottomNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var47.east().down()).getAmbientOcclusionLight();
                this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var47.east().down());
            }

            if (!var52 && !var62) {
                this.topNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.topNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.topNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var47.east().up()).getAmbientOcclusionLight();
                this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var47.east().up());
            }

            int var72 = var12;
            if (this.minZ <= 0.0 || !this.world.getBlock(var2.north()).isSolidRender()) {
                var72 = var1.getLightColor(this.world, var2.north());
            }

            float var77 = this.world.getBlock(var2.north()).getAmbientOcclusionLight();
            var7 = (this.northWestEdgeAmbientOcclusionLight + this.topNorthWestVertexAmbientOcclusionLight + var77 + this.topNorthEdgeAmbientOcclusionLight)
                / 4.0F;
            var8 = (var77 + this.topNorthEdgeAmbientOcclusionLight + this.northEastEdgeAmbientOcclusionLight + this.topNorthEastVertexAmbientOcclusionLight)
                / 4.0F;
            var9 = (
                    this.bottomNorthEdgeAmbientOcclusionLight
                        + var77
                        + this.bottomNorthEastVertexAmbientOcclusionLight
                        + this.northEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            var10 = (
                    this.bottomNorthWestVertexAmbientOcclusionLight
                        + this.northWestEdgeAmbientOcclusionLight
                        + this.bottomNorthEdgeAmbientOcclusionLight
                        + var77
                )
                / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(
                this.northWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topNorthEdgeLightColor, var72
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.topNorthEdgeLightColor, this.northEastEdgeLightColor, this.topNorthEastVertexLightColor, var72
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.bottomNorthEdgeLightColor, this.bottomNorthEastVertexLightColor, this.northEastEdgeLightColor, var72
            );
            this.vertex4Brightness = this.interpolateLightColor(
                this.bottomNorthWestVertexLightColor, this.northWestEdgeLightColor, this.bottomNorthEdgeLightColor, var72
            );
            if (var11) {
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
            Sprite var21 = this.getSprite(var1, this.world, var2, Direction.NORTH);
            this.tesselateNorthFace(var1, var2, var21);
            if (fancyGraphics && var21.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateNorthFace(var1, var2, GrassBlock.getSideOverlaySprite());
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.south(), Direction.SOUTH)) {
            BlockPos var48 = var2;
            if (this.maxZ >= 1.0) {
                var48 = var48.south();
            }

            this.southWestEdgeAmbientOcclusionLight = this.world.getBlock(var48.west()).getAmbientOcclusionLight();
            this.southEastEdgeAmbientOcclusionLight = this.world.getBlock(var48.east()).getAmbientOcclusionLight();
            this.bottomSouthEdgeAmbientOcclusionLight = this.world.getBlock(var48.down()).getAmbientOcclusionLight();
            this.topSouthEdgeAmbientOcclusionLight = this.world.getBlock(var48.up()).getAmbientOcclusionLight();
            this.southWestEdgeLightColor = var1.getLightColor(this.world, var48.west());
            this.southEastEdgeLightColor = var1.getLightColor(this.world, var48.east());
            this.bottomSouthEdgeLightColor = var1.getLightColor(this.world, var48.down());
            this.topSouthEdgeLightColor = var1.getLightColor(this.world, var48.up());
            boolean var53 = this.world.getBlock(var48.east().south()).isTranslucent();
            boolean var58 = this.world.getBlock(var48.west().south()).isTranslucent();
            boolean var63 = this.world.getBlock(var48.up().south()).isTranslucent();
            boolean var68 = this.world.getBlock(var48.down().south()).isTranslucent();
            if (!var58 && !var68) {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.bottomSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var48.west().down()).getAmbientOcclusionLight();
                this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var48.west().down());
            }

            if (!var58 && !var63) {
                this.topSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.topSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.topSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var48.west().up()).getAmbientOcclusionLight();
                this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var48.west().up());
            }

            if (!var53 && !var68) {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.bottomSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var48.east().down()).getAmbientOcclusionLight();
                this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var48.east().down());
            }

            if (!var53 && !var63) {
                this.topSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.topSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.topSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var48.east().up()).getAmbientOcclusionLight();
                this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var48.east().up());
            }

            int var73 = var12;
            if (this.maxZ >= 1.0 || !this.world.getBlock(var2.south()).isSolidRender()) {
                var73 = var1.getLightColor(this.world, var2.south());
            }

            float var78 = this.world.getBlock(var2.south()).getAmbientOcclusionLight();
            var7 = (this.southWestEdgeAmbientOcclusionLight + this.topSouthWestVertexAmbientOcclusionLight + var78 + this.topSouthEdgeAmbientOcclusionLight)
                / 4.0F;
            var10 = (var78 + this.topSouthEdgeAmbientOcclusionLight + this.southEastEdgeAmbientOcclusionLight + this.topSouthEastVertexAmbientOcclusionLight)
                / 4.0F;
            var9 = (
                    this.bottomSouthEdgeAmbientOcclusionLight
                        + var78
                        + this.bottomSouthEastVertexAmbientOcclusionLight
                        + this.southEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            var8 = (
                    this.bottomSouthWestVertexAmbientOcclusionLight
                        + this.southWestEdgeAmbientOcclusionLight
                        + this.bottomSouthEdgeAmbientOcclusionLight
                        + var78
                )
                / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(
                this.southWestEdgeLightColor, this.topSouthWestVertexLightColor, this.topSouthEdgeLightColor, var73
            );
            this.vertex4Brightness = this.interpolateLightColor(
                this.topSouthEdgeLightColor, this.southEastEdgeLightColor, this.topSouthEastVertexLightColor, var73
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.bottomSouthEdgeLightColor, this.bottomSouthEastVertexLightColor, this.southEastEdgeLightColor, var73
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.bottomSouthWestVertexLightColor, this.southWestEdgeLightColor, this.bottomSouthEdgeLightColor, var73
            );
            if (var11) {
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
            Sprite var81 = this.getSprite(var1, this.world, var2, Direction.SOUTH);
            this.tesselateSouthFace(var1, var2, var81);
            if (fancyGraphics && var81.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateSouthFace(var1, var2, GrassBlock.getSideOverlaySprite());
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.west(), Direction.WEST)) {
            BlockPos var49 = var2;
            if (this.minX <= 0.0) {
                var49 = var49.west();
            }

            this.bottomWestEdgeAmbientOcclusionLight = this.world.getBlock(var49.down()).getAmbientOcclusionLight();
            this.northWestEdgeAmbientOcclusionLight = this.world.getBlock(var49.north()).getAmbientOcclusionLight();
            this.southWestEdgeAmbientOcclusionLight = this.world.getBlock(var49.south()).getAmbientOcclusionLight();
            this.topWestEdgeAmbientOcclusionLight = this.world.getBlock(var49.up()).getAmbientOcclusionLight();
            this.bottomWestEdgeLightColor = var1.getLightColor(this.world, var49.down());
            this.northWestEdgeLightColor = var1.getLightColor(this.world, var49.north());
            this.southWestEdgeLightColor = var1.getLightColor(this.world, var49.south());
            this.topWestEdgeLightColor = var1.getLightColor(this.world, var49.up());
            boolean var54 = this.world.getBlock(var49.west().up()).isTranslucent();
            boolean var59 = this.world.getBlock(var49.west().down()).isTranslucent();
            boolean var64 = this.world.getBlock(var49.west().north()).isTranslucent();
            boolean var69 = this.world.getBlock(var49.west().south()).isTranslucent();
            if (!var64 && !var59) {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.bottomNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var49.north().down()).getAmbientOcclusionLight();
                this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var49.north().down());
            }

            if (!var69 && !var59) {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.bottomSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var49.south().down()).getAmbientOcclusionLight();
                this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var49.south().down());
            }

            if (!var64 && !var54) {
                this.topNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.topNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.topNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var49.north().up()).getAmbientOcclusionLight();
                this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var49.north().up());
            }

            if (!var69 && !var54) {
                this.topSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.topSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.topSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var49.south().up()).getAmbientOcclusionLight();
                this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var49.south().up());
            }

            int var74 = var12;
            if (this.minX <= 0.0 || !this.world.getBlock(var2.west()).isSolidRender()) {
                var74 = var1.getLightColor(this.world, var2.west());
            }

            float var79 = this.world.getBlock(var2.west()).getAmbientOcclusionLight();
            var10 = (
                    this.bottomWestEdgeAmbientOcclusionLight
                        + this.bottomSouthWestVertexAmbientOcclusionLight
                        + var79
                        + this.southWestEdgeAmbientOcclusionLight
                )
                / 4.0F;
            var7 = (var79 + this.southWestEdgeAmbientOcclusionLight + this.topWestEdgeAmbientOcclusionLight + this.topSouthWestVertexAmbientOcclusionLight)
                / 4.0F;
            var8 = (this.northWestEdgeAmbientOcclusionLight + var79 + this.topNorthWestVertexAmbientOcclusionLight + this.topWestEdgeAmbientOcclusionLight)
                / 4.0F;
            var9 = (
                    this.bottomNorthWestVertexAmbientOcclusionLight
                        + this.bottomWestEdgeAmbientOcclusionLight
                        + this.northWestEdgeAmbientOcclusionLight
                        + var79
                )
                / 4.0F;
            this.vertex4Brightness = this.interpolateLightColor(
                this.bottomWestEdgeLightColor, this.bottomSouthWestVertexLightColor, this.southWestEdgeLightColor, var74
            );
            this.vertex1Brightness = this.interpolateLightColor(
                this.southWestEdgeLightColor, this.topWestEdgeLightColor, this.topSouthWestVertexLightColor, var74
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.northWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topWestEdgeLightColor, var74
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.bottomNorthWestVertexLightColor, this.bottomWestEdgeLightColor, this.northWestEdgeLightColor, var74
            );
            if (var11) {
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
            Sprite var82 = this.getSprite(var1, this.world, var2, Direction.WEST);
            this.tesselateWestFace(var1, var2, var82);
            if (fancyGraphics && var82.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateWestFace(var1, var2, GrassBlock.getSideOverlaySprite());
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.east(), Direction.EAST)) {
            BlockPos var50 = var2;
            if (this.maxX >= 1.0) {
                var50 = var50.east();
            }

            this.bottomEastEdgeAmbientOcclusionLight = this.world.getBlock(var50.down()).getAmbientOcclusionLight();
            this.northEastEdgeAmbientOcclusionLight = this.world.getBlock(var50.north()).getAmbientOcclusionLight();
            this.southEastEdgeAmbientOcclusionLight = this.world.getBlock(var50.south()).getAmbientOcclusionLight();
            this.topEastEdgeAmbientOcclusionLight = this.world.getBlock(var50.up()).getAmbientOcclusionLight();
            this.bottomEastEdgeLightColor = var1.getLightColor(this.world, var50.down());
            this.northEastEdgeLightColor = var1.getLightColor(this.world, var50.north());
            this.southEastEdgeLightColor = var1.getLightColor(this.world, var50.south());
            this.topEastEdgeLightColor = var1.getLightColor(this.world, var50.up());
            boolean var55 = this.world.getBlock(var50.east().up()).isTranslucent();
            boolean var60 = this.world.getBlock(var50.east().down()).isTranslucent();
            boolean var65 = this.world.getBlock(var50.east().south()).isTranslucent();
            boolean var70 = this.world.getBlock(var50.east().north()).isTranslucent();
            if (!var60 && !var70) {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.bottomNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var50.north().down()).getAmbientOcclusionLight();
                this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var50.north().down());
            }

            if (!var60 && !var65) {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.bottomSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var50.south().down()).getAmbientOcclusionLight();
                this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var50.south().down());
            }

            if (!var55 && !var70) {
                this.topNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.topNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.topNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var50.north().up()).getAmbientOcclusionLight();
                this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var50.north().up());
            }

            if (!var55 && !var65) {
                this.topSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.topSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.topSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var50.south().up()).getAmbientOcclusionLight();
                this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var50.south().up());
            }

            int var75 = var12;
            if (this.maxX >= 1.0 || !this.world.getBlock(var2.east()).isSolidRender()) {
                var75 = var1.getLightColor(this.world, var2.east());
            }

            float var80 = this.world.getBlock(var2.east()).getAmbientOcclusionLight();
            var7 = (
                    this.bottomEastEdgeAmbientOcclusionLight
                        + this.bottomSouthEastVertexAmbientOcclusionLight
                        + var80
                        + this.southEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            var8 = (
                    this.bottomNorthEastVertexAmbientOcclusionLight
                        + this.bottomEastEdgeAmbientOcclusionLight
                        + this.northEastEdgeAmbientOcclusionLight
                        + var80
                )
                / 4.0F;
            var9 = (this.northEastEdgeAmbientOcclusionLight + var80 + this.topNorthEastVertexAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight)
                / 4.0F;
            var10 = (var80 + this.southEastEdgeAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight + this.topSouthEastVertexAmbientOcclusionLight)
                / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(
                this.bottomEastEdgeLightColor, this.bottomSouthEastVertexLightColor, this.southEastEdgeLightColor, var75
            );
            this.vertex4Brightness = this.interpolateLightColor(
                this.southEastEdgeLightColor, this.topEastEdgeLightColor, this.topSouthEastVertexLightColor, var75
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.northEastEdgeLightColor, this.topNorthEastVertexLightColor, this.topEastEdgeLightColor, var75
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.bottomNorthEastVertexLightColor, this.bottomEastEdgeLightColor, this.northEastEdgeLightColor, var75
            );
            if (var11) {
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
            Sprite var83 = this.getSprite(var1, this.world, var2, Direction.EAST);
            this.tesselateEastFace(var1, var2, var83);
            if (fancyGraphics && var83.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateEastFace(var1, var2, GrassBlock.getSideOverlaySprite());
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
        if (this.getTopSprite(var1).getName().equals("grass_top")) {
            var11 = false;
        } else if (this.hasForcedSprite()) {
            var11 = false;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.down(), Direction.DOWN)) {
            BlockPos var14 = var2;
            if (this.minY <= 0.0) {
                var14 = var14.down();
            }

            this.bottomWestEdgeLightColor = var1.getLightColor(this.world, var14.west());
            this.bottomNorthEdgeLightColor = var1.getLightColor(this.world, var14.north());
            this.bottomSouthEdgeLightColor = var1.getLightColor(this.world, var14.south());
            this.bottomEastEdgeLightColor = var1.getLightColor(this.world, var14.east());
            this.bottomWestEdgeAmbientOcclusionLight = this.world.getBlock(var14.west()).getAmbientOcclusionLight();
            this.bottomNorthEdgeAmbientOcclusionLight = this.world.getBlock(var14.north()).getAmbientOcclusionLight();
            this.bottomSouthEdgeAmbientOcclusionLight = this.world.getBlock(var14.south()).getAmbientOcclusionLight();
            this.bottomEastEdgeAmbientOcclusionLight = this.world.getBlock(var14.east()).getAmbientOcclusionLight();
            boolean var15 = this.world.getBlock(var14.east().down()).isTranslucent();
            boolean var16 = this.world.getBlock(var14.west().down()).isTranslucent();
            boolean var17 = this.world.getBlock(var14.south().down()).isTranslucent();
            boolean var18 = this.world.getBlock(var14.north().down()).isTranslucent();
            if (!var18 && !var16) {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.bottomWestEdgeAmbientOcclusionLight;
                this.bottomNorthWestVertexLightColor = this.bottomWestEdgeLightColor;
            } else {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var14.west().north()).getAmbientOcclusionLight();
                this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var14.west().north());
            }

            if (!var17 && !var16) {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.bottomWestEdgeAmbientOcclusionLight;
                this.bottomSouthWestVertexLightColor = this.bottomWestEdgeLightColor;
            } else {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var14.west().south()).getAmbientOcclusionLight();
                this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var14.west().south());
            }

            if (!var18 && !var15) {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.bottomEastEdgeAmbientOcclusionLight;
                this.bottomNorthEastVertexLightColor = this.bottomEastEdgeLightColor;
            } else {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var14.east().north()).getAmbientOcclusionLight();
                this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var14.east().north());
            }

            if (!var17 && !var15) {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.bottomEastEdgeAmbientOcclusionLight;
                this.bottomSouthEastVertexLightColor = this.bottomEastEdgeLightColor;
            } else {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var14.east().south()).getAmbientOcclusionLight();
                this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var14.east().south());
            }

            int var19 = var12;
            if (this.minY <= 0.0 || !this.world.getBlock(var2.down()).isSolidRender()) {
                var19 = var1.getLightColor(this.world, var2.down());
            }

            float var20 = this.world.getBlock(var2.down()).getAmbientOcclusionLight();
            var7 = (
                    this.bottomSouthWestVertexAmbientOcclusionLight
                        + this.bottomWestEdgeAmbientOcclusionLight
                        + this.bottomSouthEdgeAmbientOcclusionLight
                        + var20
                )
                / 4.0F;
            var10 = (
                    this.bottomSouthEdgeAmbientOcclusionLight
                        + var20
                        + this.bottomSouthEastVertexAmbientOcclusionLight
                        + this.bottomEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            var9 = (
                    var20
                        + this.bottomNorthEdgeAmbientOcclusionLight
                        + this.bottomEastEdgeAmbientOcclusionLight
                        + this.bottomNorthEastVertexAmbientOcclusionLight
                )
                / 4.0F;
            var8 = (
                    this.bottomWestEdgeAmbientOcclusionLight
                        + this.bottomNorthWestVertexAmbientOcclusionLight
                        + var20
                        + this.bottomNorthEdgeAmbientOcclusionLight
                )
                / 4.0F;
            this.vertex1Brightness = this.interpolateLightColor(
                this.bottomSouthWestVertexLightColor, this.bottomWestEdgeLightColor, this.bottomSouthEdgeLightColor, var19
            );
            this.vertex4Brightness = this.interpolateLightColor(
                this.bottomSouthEdgeLightColor, this.bottomSouthEastVertexLightColor, this.bottomEastEdgeLightColor, var19
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.bottomNorthEdgeLightColor, this.bottomEastEdgeLightColor, this.bottomNorthEastVertexLightColor, var19
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.bottomWestEdgeLightColor, this.bottomNorthWestVertexLightColor, this.bottomNorthEdgeLightColor, var19
            );
            if (var11) {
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
            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.up(), Direction.UP)) {
            BlockPos var53 = var2;
            if (this.maxY >= 1.0) {
                var53 = var53.up();
            }

            this.topWestEdgeLightColor = var1.getLightColor(this.world, var53.west());
            this.topEastEdgeLightColor = var1.getLightColor(this.world, var53.east());
            this.topNorthEdgeLightColor = var1.getLightColor(this.world, var53.north());
            this.topSouthEdgeLightColor = var1.getLightColor(this.world, var53.south());
            this.topWestEdgeAmbientOcclusionLight = this.world.getBlock(var53.west()).getAmbientOcclusionLight();
            this.topEastEdgeAmbientOcclusionLight = this.world.getBlock(var53.east()).getAmbientOcclusionLight();
            this.topNorthEdgeAmbientOcclusionLight = this.world.getBlock(var53.north()).getAmbientOcclusionLight();
            this.topSouthEdgeAmbientOcclusionLight = this.world.getBlock(var53.south()).getAmbientOcclusionLight();
            boolean var58 = this.world.getBlock(var53.east().up()).isTranslucent();
            boolean var63 = this.world.getBlock(var53.west().up()).isTranslucent();
            boolean var68 = this.world.getBlock(var53.south().up()).isTranslucent();
            boolean var73 = this.world.getBlock(var53.north().up()).isTranslucent();
            if (!var73 && !var63) {
                this.topNorthWestVertexAmbientOcclusionLight = this.topWestEdgeAmbientOcclusionLight;
                this.topNorthWestVertexLightColor = this.topWestEdgeLightColor;
            } else {
                this.topNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var53.west().north()).getAmbientOcclusionLight();
                this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var53.west().north());
            }

            if (!var73 && !var58) {
                this.topNorthEastVertexAmbientOcclusionLight = this.topEastEdgeAmbientOcclusionLight;
                this.topNorthEastVertexLightColor = this.topEastEdgeLightColor;
            } else {
                this.topNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var53.east().north()).getAmbientOcclusionLight();
                this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var53.east().north());
            }

            if (!var68 && !var63) {
                this.topSouthWestVertexAmbientOcclusionLight = this.topWestEdgeAmbientOcclusionLight;
                this.topSouthWestVertexLightColor = this.topWestEdgeLightColor;
            } else {
                this.topSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var53.west().south()).getAmbientOcclusionLight();
                this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var53.west().south());
            }

            if (!var68 && !var58) {
                this.topSouthEastVertexAmbientOcclusionLight = this.topEastEdgeAmbientOcclusionLight;
                this.topSouthEastVertexLightColor = this.topEastEdgeLightColor;
            } else {
                this.topSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var53.east().south()).getAmbientOcclusionLight();
                this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var53.east().south());
            }

            int var78 = var12;
            if (this.maxY >= 1.0 || !this.world.getBlock(var2.up()).isSolidRender()) {
                var78 = var1.getLightColor(this.world, var2.up());
            }

            float var83 = this.world.getBlock(var2.up()).getAmbientOcclusionLight();
            var10 = (this.topSouthWestVertexAmbientOcclusionLight + this.topWestEdgeAmbientOcclusionLight + this.topSouthEdgeAmbientOcclusionLight + var83)
                / 4.0F;
            var7 = (this.topSouthEdgeAmbientOcclusionLight + var83 + this.topSouthEastVertexAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight)
                / 4.0F;
            var8 = (var83 + this.topNorthEdgeAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight + this.topNorthEastVertexAmbientOcclusionLight)
                / 4.0F;
            var9 = (this.topWestEdgeAmbientOcclusionLight + this.topNorthWestVertexAmbientOcclusionLight + var83 + this.topNorthEdgeAmbientOcclusionLight)
                / 4.0F;
            this.vertex4Brightness = this.interpolateLightColor(
                this.topSouthWestVertexLightColor, this.topWestEdgeLightColor, this.topSouthEdgeLightColor, var78
            );
            this.vertex1Brightness = this.interpolateLightColor(
                this.topSouthEdgeLightColor, this.topSouthEastVertexLightColor, this.topEastEdgeLightColor, var78
            );
            this.vertex2Brightness = this.interpolateLightColor(
                this.topNorthEdgeLightColor, this.topEastEdgeLightColor, this.topNorthEastVertexLightColor, var78
            );
            this.vertex3Brightness = this.interpolateLightColor(
                this.topWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topNorthEdgeLightColor, var78
            );
            this.vertex1R = this.vertex2R = this.vertex3R = this.vertex4R = var3;
            this.vertex1G = this.vertex2G = this.vertex3G = this.vertex4G = var4;
            this.vertex1B = this.vertex2B = this.vertex3B = this.vertex4B = var5;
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
            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.north(), Direction.NORTH)) {
            BlockPos var54 = var2;
            if (this.minZ <= 0.0) {
                var54 = var54.north();
            }

            this.northWestEdgeAmbientOcclusionLight = this.world.getBlock(var54.west()).getAmbientOcclusionLight();
            this.bottomNorthEdgeAmbientOcclusionLight = this.world.getBlock(var54.down()).getAmbientOcclusionLight();
            this.topNorthEdgeAmbientOcclusionLight = this.world.getBlock(var54.up()).getAmbientOcclusionLight();
            this.northEastEdgeAmbientOcclusionLight = this.world.getBlock(var54.east()).getAmbientOcclusionLight();
            this.northWestEdgeLightColor = var1.getLightColor(this.world, var54.west());
            this.bottomNorthEdgeLightColor = var1.getLightColor(this.world, var54.down());
            this.topNorthEdgeLightColor = var1.getLightColor(this.world, var54.up());
            this.northEastEdgeLightColor = var1.getLightColor(this.world, var54.east());
            boolean var59 = this.world.getBlock(var54.east().north()).isTranslucent();
            boolean var64 = this.world.getBlock(var54.west().north()).isTranslucent();
            boolean var69 = this.world.getBlock(var54.up().north()).isTranslucent();
            boolean var74 = this.world.getBlock(var54.down().north()).isTranslucent();
            if (!var64 && !var74) {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.bottomNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var54.west().down()).getAmbientOcclusionLight();
                this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var54.west().down());
            }

            if (!var64 && !var69) {
                this.topNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.topNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.topNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var54.west().up()).getAmbientOcclusionLight();
                this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var54.west().up());
            }

            if (!var59 && !var74) {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.bottomNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var54.east().down()).getAmbientOcclusionLight();
                this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var54.east().down());
            }

            if (!var59 && !var69) {
                this.topNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.topNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.topNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var54.east().up()).getAmbientOcclusionLight();
                this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var54.east().up());
            }

            int var79 = var12;
            if (this.minZ <= 0.0 || !this.world.getBlock(var2.north()).isSolidRender()) {
                var79 = var1.getLightColor(this.world, var2.north());
            }

            float var84 = this.world.getBlock(var2.north()).getAmbientOcclusionLight();
            float var21 = (
                    this.northWestEdgeAmbientOcclusionLight + this.topNorthWestVertexAmbientOcclusionLight + var84 + this.topNorthEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var22 = (
                    var84 + this.topNorthEdgeAmbientOcclusionLight + this.northEastEdgeAmbientOcclusionLight + this.topNorthEastVertexAmbientOcclusionLight
                )
                / 4.0F;
            float var23 = (
                    this.bottomNorthEdgeAmbientOcclusionLight
                        + var84
                        + this.bottomNorthEastVertexAmbientOcclusionLight
                        + this.northEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var24 = (
                    this.bottomNorthWestVertexAmbientOcclusionLight
                        + this.northWestEdgeAmbientOcclusionLight
                        + this.bottomNorthEdgeAmbientOcclusionLight
                        + var84
                )
                / 4.0F;
            var7 = (float)(
                var21 * this.maxY * (1.0 - this.minX)
                    + var22 * this.maxY * this.minX
                    + var23 * (1.0 - this.maxY) * this.minX
                    + var24 * (1.0 - this.maxY) * (1.0 - this.minX)
            );
            var8 = (float)(
                var21 * this.maxY * (1.0 - this.maxX)
                    + var22 * this.maxY * this.maxX
                    + var23 * (1.0 - this.maxY) * this.maxX
                    + var24 * (1.0 - this.maxY) * (1.0 - this.maxX)
            );
            var9 = (float)(
                var21 * this.minY * (1.0 - this.maxX)
                    + var22 * this.minY * this.maxX
                    + var23 * (1.0 - this.minY) * this.maxX
                    + var24 * (1.0 - this.minY) * (1.0 - this.maxX)
            );
            var10 = (float)(
                var21 * this.minY * (1.0 - this.minX)
                    + var22 * this.minY * this.minX
                    + var23 * (1.0 - this.minY) * this.minX
                    + var24 * (1.0 - this.minY) * (1.0 - this.minX)
            );
            int var25 = this.interpolateLightColor(this.northWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topNorthEdgeLightColor, var79);
            int var26 = this.interpolateLightColor(this.topNorthEdgeLightColor, this.northEastEdgeLightColor, this.topNorthEastVertexLightColor, var79);
            int var27 = this.interpolateLightColor(this.bottomNorthEdgeLightColor, this.bottomNorthEastVertexLightColor, this.northEastEdgeLightColor, var79);
            int var28 = this.interpolateLightColor(this.bottomNorthWestVertexLightColor, this.northWestEdgeLightColor, this.bottomNorthEdgeLightColor, var79);
            this.vertex1Brightness = this.getVertexBrightness(
                var25,
                var26,
                var27,
                var28,
                this.maxY * (1.0 - this.minX),
                this.maxY * this.minX,
                (1.0 - this.maxY) * this.minX,
                (1.0 - this.maxY) * (1.0 - this.minX)
            );
            this.vertex2Brightness = this.getVertexBrightness(
                var25,
                var26,
                var27,
                var28,
                this.maxY * (1.0 - this.maxX),
                this.maxY * this.maxX,
                (1.0 - this.maxY) * this.maxX,
                (1.0 - this.maxY) * (1.0 - this.maxX)
            );
            this.vertex3Brightness = this.getVertexBrightness(
                var25,
                var26,
                var27,
                var28,
                this.minY * (1.0 - this.maxX),
                this.minY * this.maxX,
                (1.0 - this.minY) * this.maxX,
                (1.0 - this.minY) * (1.0 - this.maxX)
            );
            this.vertex4Brightness = this.getVertexBrightness(
                var25,
                var26,
                var27,
                var28,
                this.minY * (1.0 - this.minX),
                this.minY * this.minX,
                (1.0 - this.minY) * this.minX,
                (1.0 - this.minY) * (1.0 - this.minX)
            );
            if (var11) {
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
            Sprite var88 = this.getSprite(var1, this.world, var2, Direction.NORTH);
            this.tesselateNorthFace(var1, var2, var88);
            if (fancyGraphics && var88.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateNorthFace(var1, var2, GrassBlock.getSideOverlaySprite());
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.south(), Direction.SOUTH)) {
            BlockPos var55 = var2;
            if (this.maxZ >= 1.0) {
                var55 = var55.south();
            }

            this.southWestEdgeAmbientOcclusionLight = this.world.getBlock(var55.west()).getAmbientOcclusionLight();
            this.southEastEdgeAmbientOcclusionLight = this.world.getBlock(var55.east()).getAmbientOcclusionLight();
            this.bottomSouthEdgeAmbientOcclusionLight = this.world.getBlock(var55.down()).getAmbientOcclusionLight();
            this.topSouthEdgeAmbientOcclusionLight = this.world.getBlock(var55.up()).getAmbientOcclusionLight();
            this.southWestEdgeLightColor = var1.getLightColor(this.world, var55.west());
            this.southEastEdgeLightColor = var1.getLightColor(this.world, var55.east());
            this.bottomSouthEdgeLightColor = var1.getLightColor(this.world, var55.down());
            this.topSouthEdgeLightColor = var1.getLightColor(this.world, var55.up());
            boolean var60 = this.world.getBlock(var55.east().south()).isTranslucent();
            boolean var65 = this.world.getBlock(var55.west().south()).isTranslucent();
            boolean var70 = this.world.getBlock(var55.up().south()).isTranslucent();
            boolean var75 = this.world.getBlock(var55.down().south()).isTranslucent();
            if (!var65 && !var75) {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.bottomSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var55.west().down()).getAmbientOcclusionLight();
                this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var55.west().down());
            }

            if (!var65 && !var70) {
                this.topSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.topSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.topSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var55.west().up()).getAmbientOcclusionLight();
                this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var55.west().up());
            }

            if (!var60 && !var75) {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.bottomSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var55.east().down()).getAmbientOcclusionLight();
                this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var55.east().down());
            }

            if (!var60 && !var70) {
                this.topSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.topSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.topSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var55.east().up()).getAmbientOcclusionLight();
                this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var55.east().up());
            }

            int var80 = var12;
            if (this.maxZ >= 1.0 || !this.world.getBlock(var2.south()).isSolidRender()) {
                var80 = var1.getLightColor(this.world, var2.south());
            }

            float var85 = this.world.getBlock(var2.south()).getAmbientOcclusionLight();
            float var89 = (
                    this.southWestEdgeAmbientOcclusionLight + this.topSouthWestVertexAmbientOcclusionLight + var85 + this.topSouthEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var95 = (
                    var85 + this.topSouthEdgeAmbientOcclusionLight + this.southEastEdgeAmbientOcclusionLight + this.topSouthEastVertexAmbientOcclusionLight
                )
                / 4.0F;
            float var98 = (
                    this.bottomSouthEdgeAmbientOcclusionLight
                        + var85
                        + this.bottomSouthEastVertexAmbientOcclusionLight
                        + this.southEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var101 = (
                    this.bottomSouthWestVertexAmbientOcclusionLight
                        + this.southWestEdgeAmbientOcclusionLight
                        + this.bottomSouthEdgeAmbientOcclusionLight
                        + var85
                )
                / 4.0F;
            var7 = (float)(
                var89 * this.maxY * (1.0 - this.minX)
                    + var95 * this.maxY * this.minX
                    + var98 * (1.0 - this.maxY) * this.minX
                    + var101 * (1.0 - this.maxY) * (1.0 - this.minX)
            );
            var8 = (float)(
                var89 * this.minY * (1.0 - this.minX)
                    + var95 * this.minY * this.minX
                    + var98 * (1.0 - this.minY) * this.minX
                    + var101 * (1.0 - this.minY) * (1.0 - this.minX)
            );
            var9 = (float)(
                var89 * this.minY * (1.0 - this.maxX)
                    + var95 * this.minY * this.maxX
                    + var98 * (1.0 - this.minY) * this.maxX
                    + var101 * (1.0 - this.minY) * (1.0 - this.maxX)
            );
            var10 = (float)(
                var89 * this.maxY * (1.0 - this.maxX)
                    + var95 * this.maxY * this.maxX
                    + var98 * (1.0 - this.maxY) * this.maxX
                    + var101 * (1.0 - this.maxY) * (1.0 - this.maxX)
            );
            int var104 = this.interpolateLightColor(this.southWestEdgeLightColor, this.topSouthWestVertexLightColor, this.topSouthEdgeLightColor, var80);
            int var107 = this.interpolateLightColor(this.topSouthEdgeLightColor, this.southEastEdgeLightColor, this.topSouthEastVertexLightColor, var80);
            int var110 = this.interpolateLightColor(this.bottomSouthEdgeLightColor, this.bottomSouthEastVertexLightColor, this.southEastEdgeLightColor, var80);
            int var113 = this.interpolateLightColor(this.bottomSouthWestVertexLightColor, this.southWestEdgeLightColor, this.bottomSouthEdgeLightColor, var80);
            this.vertex1Brightness = this.getVertexBrightness(
                var104,
                var113,
                var110,
                var107,
                this.maxY * (1.0 - this.minX),
                (1.0 - this.maxY) * (1.0 - this.minX),
                (1.0 - this.maxY) * this.minX,
                this.maxY * this.minX
            );
            this.vertex2Brightness = this.getVertexBrightness(
                var104,
                var113,
                var110,
                var107,
                this.minY * (1.0 - this.minX),
                (1.0 - this.minY) * (1.0 - this.minX),
                (1.0 - this.minY) * this.minX,
                this.minY * this.minX
            );
            this.vertex3Brightness = this.getVertexBrightness(
                var104,
                var113,
                var110,
                var107,
                this.minY * (1.0 - this.maxX),
                (1.0 - this.minY) * (1.0 - this.maxX),
                (1.0 - this.minY) * this.maxX,
                this.minY * this.maxX
            );
            this.vertex4Brightness = this.getVertexBrightness(
                var104,
                var113,
                var110,
                var107,
                this.maxY * (1.0 - this.maxX),
                (1.0 - this.maxY) * (1.0 - this.maxX),
                (1.0 - this.maxY) * this.maxX,
                this.maxY * this.maxX
            );
            if (var11) {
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
            Sprite var90 = this.getSprite(var1, this.world, var2, Direction.SOUTH);
            this.tesselateSouthFace(var1, var2, var90);
            if (fancyGraphics && var90.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateSouthFace(var1, var2, GrassBlock.getSideOverlaySprite());
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.west(), Direction.WEST)) {
            BlockPos var56 = var2;
            if (this.minX <= 0.0) {
                var56 = var56.west();
            }

            this.bottomWestEdgeAmbientOcclusionLight = this.world.getBlock(var56.down()).getAmbientOcclusionLight();
            this.northWestEdgeAmbientOcclusionLight = this.world.getBlock(var56.north()).getAmbientOcclusionLight();
            this.southWestEdgeAmbientOcclusionLight = this.world.getBlock(var56.south()).getAmbientOcclusionLight();
            this.topWestEdgeAmbientOcclusionLight = this.world.getBlock(var56.up()).getAmbientOcclusionLight();
            this.bottomWestEdgeLightColor = var1.getLightColor(this.world, var56.down());
            this.northWestEdgeLightColor = var1.getLightColor(this.world, var56.north());
            this.southWestEdgeLightColor = var1.getLightColor(this.world, var56.south());
            this.topWestEdgeLightColor = var1.getLightColor(this.world, var56.up());
            boolean var61 = this.world.getBlock(var56.west().up()).isTranslucent();
            boolean var66 = this.world.getBlock(var56.west().down()).isTranslucent();
            boolean var71 = this.world.getBlock(var56.west().north()).isTranslucent();
            boolean var76 = this.world.getBlock(var56.west().south()).isTranslucent();
            if (!var71 && !var66) {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.bottomNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.bottomNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var56.north().down()).getAmbientOcclusionLight();
                this.bottomNorthWestVertexLightColor = var1.getLightColor(this.world, var56.north().down());
            }

            if (!var76 && !var66) {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.bottomSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.bottomSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var56.south().down()).getAmbientOcclusionLight();
                this.bottomSouthWestVertexLightColor = var1.getLightColor(this.world, var56.south().down());
            }

            if (!var71 && !var61) {
                this.topNorthWestVertexAmbientOcclusionLight = this.northWestEdgeAmbientOcclusionLight;
                this.topNorthWestVertexLightColor = this.northWestEdgeLightColor;
            } else {
                this.topNorthWestVertexAmbientOcclusionLight = this.world.getBlock(var56.north().up()).getAmbientOcclusionLight();
                this.topNorthWestVertexLightColor = var1.getLightColor(this.world, var56.north().up());
            }

            if (!var76 && !var61) {
                this.topSouthWestVertexAmbientOcclusionLight = this.southWestEdgeAmbientOcclusionLight;
                this.topSouthWestVertexLightColor = this.southWestEdgeLightColor;
            } else {
                this.topSouthWestVertexAmbientOcclusionLight = this.world.getBlock(var56.south().up()).getAmbientOcclusionLight();
                this.topSouthWestVertexLightColor = var1.getLightColor(this.world, var56.south().up());
            }

            int var81 = var12;
            if (this.minX <= 0.0 || !this.world.getBlock(var2.west()).isSolidRender()) {
                var81 = var1.getLightColor(this.world, var2.west());
            }

            float var86 = this.world.getBlock(var2.west()).getAmbientOcclusionLight();
            float var91 = (
                    this.bottomWestEdgeAmbientOcclusionLight
                        + this.bottomSouthWestVertexAmbientOcclusionLight
                        + var86
                        + this.southWestEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var96 = (
                    var86 + this.southWestEdgeAmbientOcclusionLight + this.topWestEdgeAmbientOcclusionLight + this.topSouthWestVertexAmbientOcclusionLight
                )
                / 4.0F;
            float var99 = (
                    this.northWestEdgeAmbientOcclusionLight + var86 + this.topNorthWestVertexAmbientOcclusionLight + this.topWestEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var102 = (
                    this.bottomNorthWestVertexAmbientOcclusionLight
                        + this.bottomWestEdgeAmbientOcclusionLight
                        + this.northWestEdgeAmbientOcclusionLight
                        + var86
                )
                / 4.0F;
            var7 = (float)(
                var96 * this.maxY * this.maxZ
                    + var99 * this.maxY * (1.0 - this.maxZ)
                    + var102 * (1.0 - this.maxY) * (1.0 - this.maxZ)
                    + var91 * (1.0 - this.maxY) * this.maxZ
            );
            var8 = (float)(
                var96 * this.maxY * this.minZ
                    + var99 * this.maxY * (1.0 - this.minZ)
                    + var102 * (1.0 - this.maxY) * (1.0 - this.minZ)
                    + var91 * (1.0 - this.maxY) * this.minZ
            );
            var9 = (float)(
                var96 * this.minY * this.minZ
                    + var99 * this.minY * (1.0 - this.minZ)
                    + var102 * (1.0 - this.minY) * (1.0 - this.minZ)
                    + var91 * (1.0 - this.minY) * this.minZ
            );
            var10 = (float)(
                var96 * this.minY * this.maxZ
                    + var99 * this.minY * (1.0 - this.maxZ)
                    + var102 * (1.0 - this.minY) * (1.0 - this.maxZ)
                    + var91 * (1.0 - this.minY) * this.maxZ
            );
            int var105 = this.interpolateLightColor(this.bottomWestEdgeLightColor, this.bottomSouthWestVertexLightColor, this.southWestEdgeLightColor, var81);
            int var108 = this.interpolateLightColor(this.southWestEdgeLightColor, this.topWestEdgeLightColor, this.topSouthWestVertexLightColor, var81);
            int var111 = this.interpolateLightColor(this.northWestEdgeLightColor, this.topNorthWestVertexLightColor, this.topWestEdgeLightColor, var81);
            int var114 = this.interpolateLightColor(this.bottomNorthWestVertexLightColor, this.bottomWestEdgeLightColor, this.northWestEdgeLightColor, var81);
            this.vertex1Brightness = this.getVertexBrightness(
                var108,
                var111,
                var114,
                var105,
                this.maxY * this.maxZ,
                this.maxY * (1.0 - this.maxZ),
                (1.0 - this.maxY) * (1.0 - this.maxZ),
                (1.0 - this.maxY) * this.maxZ
            );
            this.vertex2Brightness = this.getVertexBrightness(
                var108,
                var111,
                var114,
                var105,
                this.maxY * this.minZ,
                this.maxY * (1.0 - this.minZ),
                (1.0 - this.maxY) * (1.0 - this.minZ),
                (1.0 - this.maxY) * this.minZ
            );
            this.vertex3Brightness = this.getVertexBrightness(
                var108,
                var111,
                var114,
                var105,
                this.minY * this.minZ,
                this.minY * (1.0 - this.minZ),
                (1.0 - this.minY) * (1.0 - this.minZ),
                (1.0 - this.minY) * this.minZ
            );
            this.vertex4Brightness = this.getVertexBrightness(
                var108,
                var111,
                var114,
                var105,
                this.minY * this.maxZ,
                this.minY * (1.0 - this.maxZ),
                (1.0 - this.minY) * (1.0 - this.maxZ),
                (1.0 - this.minY) * this.maxZ
            );
            if (var11) {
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
            Sprite var92 = this.getSprite(var1, this.world, var2, Direction.WEST);
            this.tesselateWestFace(var1, var2, var92);
            if (fancyGraphics && var92.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateWestFace(var1, var2, GrassBlock.getSideOverlaySprite());
            }

            var6 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.east(), Direction.EAST)) {
            BlockPos var57 = var2;
            if (this.maxX >= 1.0) {
                var57 = var57.east();
            }

            this.bottomEastEdgeAmbientOcclusionLight = this.world.getBlock(var57.down()).getAmbientOcclusionLight();
            this.northEastEdgeAmbientOcclusionLight = this.world.getBlock(var57.north()).getAmbientOcclusionLight();
            this.southEastEdgeAmbientOcclusionLight = this.world.getBlock(var57.south()).getAmbientOcclusionLight();
            this.topEastEdgeAmbientOcclusionLight = this.world.getBlock(var57.up()).getAmbientOcclusionLight();
            this.bottomEastEdgeLightColor = var1.getLightColor(this.world, var57.down());
            this.northEastEdgeLightColor = var1.getLightColor(this.world, var57.north());
            this.southEastEdgeLightColor = var1.getLightColor(this.world, var57.south());
            this.topEastEdgeLightColor = var1.getLightColor(this.world, var57.up());
            boolean var62 = this.world.getBlock(var57.east().up()).isTranslucent();
            boolean var67 = this.world.getBlock(var57.east().down()).isTranslucent();
            boolean var72 = this.world.getBlock(var57.east().south()).isTranslucent();
            boolean var77 = this.world.getBlock(var57.east().north()).isTranslucent();
            if (!var67 && !var77) {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.bottomNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.bottomNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var57.north().down()).getAmbientOcclusionLight();
                this.bottomNorthEastVertexLightColor = var1.getLightColor(this.world, var57.north().down());
            }

            if (!var67 && !var72) {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.bottomSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.bottomSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var57.south().down()).getAmbientOcclusionLight();
                this.bottomSouthEastVertexLightColor = var1.getLightColor(this.world, var57.south().down());
            }

            if (!var62 && !var77) {
                this.topNorthEastVertexAmbientOcclusionLight = this.northEastEdgeAmbientOcclusionLight;
                this.topNorthEastVertexLightColor = this.northEastEdgeLightColor;
            } else {
                this.topNorthEastVertexAmbientOcclusionLight = this.world.getBlock(var57.north().up()).getAmbientOcclusionLight();
                this.topNorthEastVertexLightColor = var1.getLightColor(this.world, var57.north().up());
            }

            if (!var62 && !var72) {
                this.topSouthEastVertexAmbientOcclusionLight = this.southEastEdgeAmbientOcclusionLight;
                this.topSouthEastVertexLightColor = this.southEastEdgeLightColor;
            } else {
                this.topSouthEastVertexAmbientOcclusionLight = this.world.getBlock(var57.south().up()).getAmbientOcclusionLight();
                this.topSouthEastVertexLightColor = var1.getLightColor(this.world, var57.south().up());
            }

            int var82 = var12;
            if (this.maxX >= 1.0 || !this.world.getBlock(var2.east()).isSolidRender()) {
                var82 = var1.getLightColor(this.world, var2.east());
            }

            float var87 = this.world.getBlock(var2.east()).getAmbientOcclusionLight();
            float var93 = (
                    this.bottomEastEdgeAmbientOcclusionLight
                        + this.bottomSouthEastVertexAmbientOcclusionLight
                        + var87
                        + this.southEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var97 = (
                    this.bottomNorthEastVertexAmbientOcclusionLight
                        + this.bottomEastEdgeAmbientOcclusionLight
                        + this.northEastEdgeAmbientOcclusionLight
                        + var87
                )
                / 4.0F;
            float var100 = (
                    this.northEastEdgeAmbientOcclusionLight + var87 + this.topNorthEastVertexAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight
                )
                / 4.0F;
            float var103 = (
                    var87 + this.southEastEdgeAmbientOcclusionLight + this.topEastEdgeAmbientOcclusionLight + this.topSouthEastVertexAmbientOcclusionLight
                )
                / 4.0F;
            var7 = (float)(
                var93 * (1.0 - this.minY) * this.maxZ
                    + var97 * (1.0 - this.minY) * (1.0 - this.maxZ)
                    + var100 * this.minY * (1.0 - this.maxZ)
                    + var103 * this.minY * this.maxZ
            );
            var8 = (float)(
                var93 * (1.0 - this.minY) * this.minZ
                    + var97 * (1.0 - this.minY) * (1.0 - this.minZ)
                    + var100 * this.minY * (1.0 - this.minZ)
                    + var103 * this.minY * this.minZ
            );
            var9 = (float)(
                var93 * (1.0 - this.maxY) * this.minZ
                    + var97 * (1.0 - this.maxY) * (1.0 - this.minZ)
                    + var100 * this.maxY * (1.0 - this.minZ)
                    + var103 * this.maxY * this.minZ
            );
            var10 = (float)(
                var93 * (1.0 - this.maxY) * this.maxZ
                    + var97 * (1.0 - this.maxY) * (1.0 - this.maxZ)
                    + var100 * this.maxY * (1.0 - this.maxZ)
                    + var103 * this.maxY * this.maxZ
            );
            int var106 = this.interpolateLightColor(this.bottomEastEdgeLightColor, this.bottomSouthEastVertexLightColor, this.southEastEdgeLightColor, var82);
            int var109 = this.interpolateLightColor(this.southEastEdgeLightColor, this.topEastEdgeLightColor, this.topSouthEastVertexLightColor, var82);
            int var112 = this.interpolateLightColor(this.northEastEdgeLightColor, this.topNorthEastVertexLightColor, this.topEastEdgeLightColor, var82);
            int var115 = this.interpolateLightColor(this.bottomNorthEastVertexLightColor, this.bottomEastEdgeLightColor, this.northEastEdgeLightColor, var82);
            this.vertex1Brightness = this.getVertexBrightness(
                var106,
                var115,
                var112,
                var109,
                (1.0 - this.minY) * this.maxZ,
                (1.0 - this.minY) * (1.0 - this.maxZ),
                this.minY * (1.0 - this.maxZ),
                this.minY * this.maxZ
            );
            this.vertex2Brightness = this.getVertexBrightness(
                var106,
                var115,
                var112,
                var109,
                (1.0 - this.minY) * this.minZ,
                (1.0 - this.minY) * (1.0 - this.minZ),
                this.minY * (1.0 - this.minZ),
                this.minY * this.minZ
            );
            this.vertex3Brightness = this.getVertexBrightness(
                var106,
                var115,
                var112,
                var109,
                (1.0 - this.maxY) * this.minZ,
                (1.0 - this.maxY) * (1.0 - this.minZ),
                this.maxY * (1.0 - this.minZ),
                this.maxY * this.minZ
            );
            this.vertex4Brightness = this.getVertexBrightness(
                var106,
                var115,
                var112,
                var109,
                (1.0 - this.maxY) * this.maxZ,
                (1.0 - this.maxY) * (1.0 - this.maxZ),
                this.maxY * (1.0 - this.maxZ),
                this.maxY * this.maxZ
            );
            if (var11) {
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
            Sprite var94 = this.getSprite(var1, this.world, var2, Direction.EAST);
            this.tesselateEastFace(var1, var2, var94);
            if (fancyGraphics && var94.getName().equals("grass_side") && !this.hasForcedSprite()) {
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
                this.tesselateEastFace(var1, var2, GrassBlock.getSideOverlaySprite());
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
            var7 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.up(), Direction.UP)) {
            var6.brightness(this.maxY < 1.0 ? var24 : var1.getLightColor(this.world, var2.up()));
            var6.color(var12, var13, var14);
            this.tesselateTopFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.UP));
            var7 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.north(), Direction.NORTH)) {
            var6.brightness(this.minZ > 0.0 ? var24 : var1.getLightColor(this.world, var2.north()));
            var6.color(var16, var19, var22);
            Sprite var25 = this.getSprite(var1, this.world, var2, Direction.NORTH);
            this.tesselateNorthFace(var1, var2, var25);
            if (fancyGraphics && var25.getName().equals("grass_side") && !this.hasForcedSprite()) {
                var6.color(var16 * var3, var19 * var4, var22 * var5);
                this.tesselateNorthFace(var1, var2, GrassBlock.getSideOverlaySprite());
            }

            var7 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.south(), Direction.SOUTH)) {
            var6.brightness(this.maxZ < 1.0 ? var24 : var1.getLightColor(this.world, var2.south()));
            var6.color(var16, var19, var22);
            Sprite var26 = this.getSprite(var1, this.world, var2, Direction.SOUTH);
            this.tesselateSouthFace(var1, var2, var26);
            if (fancyGraphics && var26.getName().equals("grass_side") && !this.hasForcedSprite()) {
                var6.color(var16 * var3, var19 * var4, var22 * var5);
                this.tesselateSouthFace(var1, var2, GrassBlock.getSideOverlaySprite());
            }

            var7 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.west(), Direction.WEST)) {
            var6.brightness(this.minX > 0.0 ? var24 : var1.getLightColor(this.world, var2.west()));
            var6.color(var17, var20, var23);
            Sprite var27 = this.getSprite(var1, this.world, var2, Direction.WEST);
            this.tesselateWestFace(var1, var2, var27);
            if (fancyGraphics && var27.getName().equals("grass_side") && !this.hasForcedSprite()) {
                var6.color(var17 * var3, var20 * var4, var23 * var5);
                this.tesselateWestFace(var1, var2, GrassBlock.getSideOverlaySprite());
            }

            var7 = true;
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.east(), Direction.EAST)) {
            var6.brightness(this.maxX < 1.0 ? var24 : var1.getLightColor(this.world, var2.east()));
            var6.color(var17, var20, var23);
            Sprite var28 = this.getSprite(var1, this.world, var2, Direction.EAST);
            this.tesselateEastFace(var1, var2, var28);
            if (fancyGraphics && var28.getName().equals("grass_side") && !this.hasForcedSprite()) {
                var6.color(var17 * var3, var20 * var4, var23 * var5);
                this.tesselateEastFace(var1, var2, GrassBlock.getSideOverlaySprite());
            }

            var7 = true;
        }

        return var7;
    }

    private boolean tesselateCocoa(CocoaBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        var3.color(1.0F, 1.0F, 1.0F);
        int var4 = this.world.getBlockMetadata(var2);
        Direction var5 = HorizontalFacingBlock.getFacing(var4);
        int var6 = CocoaBlock.getNextGrowthStage(var4);
        Sprite var7 = var1.setSprite(var6);
        int var8 = 4 + var6 * 2;
        int var9 = 5 + var6 * 2;
        double var10 = 15.0 - var8;
        double var12 = 15.0;
        double var14 = 4.0;
        double var16 = 4.0 + var9;
        double var18 = var7.getU(var10);
        double var20 = var7.getU(var12);
        double var22 = var7.getV(var14);
        double var24 = var7.getV(var16);
        double var26 = 0.0;
        double var28 = 0.0;
        switch (var5) {
            case NORTH:
                var26 = 8.0 - var8 / 2;
                var28 = 1.0;
                break;
            case SOUTH:
                var26 = 8.0 - var8 / 2;
                var28 = 15.0 - var8;
                break;
            case EAST:
                var26 = 15.0 - var8;
                var28 = 8.0 - var8 / 2;
                break;
            case WEST:
                var26 = 1.0;
                var28 = 8.0 - var8 / 2;
        }

        double var30 = var2.getX();
        double var32 = var2.getY();
        double var34 = var2.getZ();
        double var36 = var30 + var26 / 16.0;
        double var38 = var30 + (var26 + var8) / 16.0;
        double var40 = var32 + (12.0 - var9) / 16.0;
        double var42 = var32 + 0.75;
        double var44 = var34 + var28 / 16.0;
        double var46 = var34 + (var28 + var8) / 16.0;
        var3.vertex(var36, var40, var44, var18, var24);
        var3.vertex(var36, var40, var46, var20, var24);
        var3.vertex(var36, var42, var46, var20, var22);
        var3.vertex(var36, var42, var44, var18, var22);
        var3.vertex(var38, var40, var46, var18, var24);
        var3.vertex(var38, var40, var44, var20, var24);
        var3.vertex(var38, var42, var44, var20, var22);
        var3.vertex(var38, var42, var46, var18, var22);
        var3.vertex(var38, var40, var44, var18, var24);
        var3.vertex(var36, var40, var44, var20, var24);
        var3.vertex(var36, var42, var44, var20, var22);
        var3.vertex(var38, var42, var44, var18, var22);
        var3.vertex(var36, var40, var46, var18, var24);
        var3.vertex(var38, var40, var46, var20, var24);
        var3.vertex(var38, var42, var46, var20, var22);
        var3.vertex(var36, var42, var46, var18, var22);
        int var48 = var8;
        if (var6 >= 2) {
            var48--;
        }

        var18 = var7.getUMin();
        var20 = var7.getU(var48);
        var22 = var7.getVMin();
        var24 = var7.getV(var48);
        var3.vertex(var36, var42, var46, var18, var24);
        var3.vertex(var38, var42, var46, var20, var24);
        var3.vertex(var38, var42, var44, var20, var22);
        var3.vertex(var36, var42, var44, var18, var22);
        var3.vertex(var36, var40, var44, var18, var22);
        var3.vertex(var38, var40, var44, var20, var22);
        var3.vertex(var38, var40, var46, var20, var24);
        var3.vertex(var36, var40, var46, var18, var24);
        var18 = var7.getU(12.0);
        var20 = var7.getUMax();
        var22 = var7.getVMin();
        var24 = var7.getV(4.0);
        var26 = 8.0;
        var28 = 0.0;
        switch (var5) {
            case NORTH:
                var26 = 8.0;
                var28 = 0.0;
                break;
            case SOUTH:
                var26 = 8.0;
                var28 = 12.0;
                double var67 = var18;
                var18 = var20;
                var20 = var67;
                break;
            case EAST:
                var26 = 12.0;
                var28 = 8.0;
                double var49 = var18;
                var18 = var20;
                var20 = var49;
                break;
            case WEST:
                var26 = 0.0;
                var28 = 8.0;
        }

        var36 = var30 + var26 / 16.0;
        var38 = var30 + (var26 + 4.0) / 16.0;
        var40 = var32 + 0.75;
        var42 = var32 + 1.0;
        var44 = var34 + var28 / 16.0;
        var46 = var34 + (var28 + 4.0) / 16.0;
        if (var5 == Direction.NORTH || var5 == Direction.SOUTH) {
            var3.vertex(var36, var40, var44, var20, var24);
            var3.vertex(var36, var40, var46, var18, var24);
            var3.vertex(var36, var42, var46, var18, var22);
            var3.vertex(var36, var42, var44, var20, var22);
            var3.vertex(var36, var40, var46, var18, var24);
            var3.vertex(var36, var40, var44, var20, var24);
            var3.vertex(var36, var42, var44, var20, var22);
            var3.vertex(var36, var42, var46, var18, var22);
        } else if (var5 == Direction.WEST || var5 == Direction.EAST) {
            var3.vertex(var38, var40, var44, var18, var24);
            var3.vertex(var36, var40, var44, var20, var24);
            var3.vertex(var36, var42, var44, var20, var22);
            var3.vertex(var38, var42, var44, var18, var22);
            var3.vertex(var36, var40, var44, var20, var24);
            var3.vertex(var38, var40, var44, var18, var24);
            var3.vertex(var38, var42, var44, var18, var22);
            var3.vertex(var36, var42, var44, var20, var22);
        }

        return true;
    }

    private boolean tesselateBeacon(BeaconBlock var1, BlockPos var2) {
        float var3 = 0.1875F;
        this.setForcedSprite(this.getTopSprite(Blocks.GLASS));
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.tesselateBlock(var1, var2);
        this.renderFaceAlways = true;
        this.setForcedSprite(this.getTopSprite(Blocks.OBSIDIAN));
        this.prepare(0.125, 0.00625F, 0.125, 0.875, var3, 0.875);
        this.tesselateBlock(var1, var2);
        this.setForcedSprite(this.getTopSprite(Blocks.BEACON));
        this.prepare(0.1875, var3, 0.1875, 0.8125, 0.875, 0.8125);
        this.tesselateBlock(var1, var2);
        this.renderFaceAlways = false;
        this.clearForcedSprite();
        return true;
    }

    public boolean tesselateCactus(Block var1, BlockPos var2) {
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

        return this.tesselateCactus(var1, var2, var4, var5, var6);
    }

    public boolean tesselateCactus(Block var1, BlockPos var2, float var3, float var4, float var5) {
        Tesselator var6 = Tesselator.INSTANCE;
        boolean var7 = false;
        float var8 = 0.5F;
        float var9 = 1.0F;
        float var10 = 0.8F;
        float var11 = 0.6F;
        float var12 = var8 * var3;
        float var13 = var9 * var3;
        float var14 = var10 * var3;
        float var15 = var11 * var3;
        float var16 = var8 * var4;
        float var17 = var9 * var4;
        float var18 = var10 * var4;
        float var19 = var11 * var4;
        float var20 = var8 * var5;
        float var21 = var9 * var5;
        float var22 = var10 * var5;
        float var23 = var11 * var5;
        float var24 = 0.0625F;
        int var25 = var1.getLightColor(this.world, var2);
        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.down(), Direction.DOWN)) {
            var6.brightness(this.minY > 0.0 ? var25 : var1.getLightColor(this.world, var2.down()));
            var6.color(var12, var16, var20);
            this.tesselateBottomFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.DOWN));
        }

        if (this.renderFaceAlways || var1.shouldRenderFace(this.world, var2.up(), Direction.UP)) {
            var6.brightness(this.maxY < 1.0 ? var25 : var1.getLightColor(this.world, var2.up()));
            var6.color(var13, var17, var21);
            this.tesselateTopFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.UP));
        }

        var6.brightness(var25);
        var6.color(var14, var18, var22);
        var6.addOffset(0.0F, 0.0F, var24);
        this.tesselateNorthFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.NORTH));
        var6.addOffset(0.0F, 0.0F, -var24);
        var6.addOffset(0.0F, 0.0F, -var24);
        this.tesselateSouthFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.SOUTH));
        var6.addOffset(0.0F, 0.0F, var24);
        var6.color(var15, var19, var23);
        var6.addOffset(var24, 0.0F, 0.0F);
        this.tesselateWestFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.WEST));
        var6.addOffset(-var24, 0.0F, 0.0F);
        var6.addOffset(-var24, 0.0F, 0.0F);
        this.tesselateEastFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.EAST));
        var6.addOffset(var24, 0.0F, 0.0F);
        return true;
    }

    public boolean tesselateFence(FenceBlock var1, BlockPos var2) {
        float var3 = 0.375F;
        float var4 = 0.625F;
        this.prepare(var3, 0.0, var3, var4, 1.0, var4);
        this.tesselateBlock(var1, var2);
        boolean var5 = false;
        boolean var6 = false;
        if (var1.shouldConnectTo(this.world, var2.west()) || var1.shouldConnectTo(this.world, var2.east())) {
            var5 = true;
        }

        if (var1.shouldConnectTo(this.world, var2.north()) || var1.shouldConnectTo(this.world, var2.south())) {
            var6 = true;
        }

        boolean var7 = var1.shouldConnectTo(this.world, var2.west());
        boolean var8 = var1.shouldConnectTo(this.world, var2.east());
        boolean var9 = var1.shouldConnectTo(this.world, var2.north());
        boolean var10 = var1.shouldConnectTo(this.world, var2.south());
        if (!var5 && !var6) {
            var5 = true;
        }

        var3 = 0.4375F;
        var4 = 0.5625F;
        float var11 = 0.75F;
        float var12 = 0.9375F;
        float var13 = var7 ? 0.0F : var3;
        float var14 = var8 ? 1.0F : var4;
        float var15 = var9 ? 0.0F : var3;
        float var16 = var10 ? 1.0F : var4;
        this.f_45954551 = true;
        if (var5) {
            this.prepare(var13, var11, var3, var14, var12, var4);
            this.tesselateBlock(var1, var2);
        }

        if (var6) {
            this.prepare(var3, var11, var15, var4, var12, var16);
            this.tesselateBlock(var1, var2);
        }

        var11 = 0.375F;
        var12 = 0.5625F;
        if (var5) {
            this.prepare(var13, var11, var3, var14, var12, var4);
            this.tesselateBlock(var1, var2);
        }

        if (var6) {
            this.prepare(var3, var11, var15, var4, var12, var16);
            this.tesselateBlock(var1, var2);
        }

        this.f_45954551 = false;
        var1.updateShape(this.world, var2);
        return true;
    }

    public boolean tesselateWall(WallBlock var1, BlockPos var2) {
        boolean var3 = var1.shouldConnectTo(this.world, var2.west());
        boolean var4 = var1.shouldConnectTo(this.world, var2.east());
        boolean var5 = var1.shouldConnectTo(this.world, var2.north());
        boolean var6 = var1.shouldConnectTo(this.world, var2.south());
        boolean var7 = var5 && var6 && !var3 && !var4;
        boolean var8 = !var5 && !var6 && var3 && var4;
        boolean var9 = this.world.isAir(var2.up());
        if ((var7 || var8) && var9) {
            if (var7) {
                this.prepare(0.3125, 0.0, 0.0, 0.6875, 0.8125, 1.0);
                this.tesselateBlock(var1, var2);
            } else {
                this.prepare(0.0, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                this.tesselateBlock(var1, var2);
            }
        } else {
            this.prepare(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);
            this.tesselateBlock(var1, var2);
            if (var3) {
                this.prepare(0.0, 0.0, 0.3125, 0.25, 0.8125, 0.6875);
                this.tesselateBlock(var1, var2);
            }

            if (var4) {
                this.prepare(0.75, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                this.tesselateBlock(var1, var2);
            }

            if (var5) {
                this.prepare(0.3125, 0.0, 0.0, 0.6875, 0.8125, 0.25);
                this.tesselateBlock(var1, var2);
            }

            if (var6) {
                this.prepare(0.3125, 0.0, 0.75, 0.6875, 0.8125, 1.0);
                this.tesselateBlock(var1, var2);
            }
        }

        var1.updateShape(this.world, var2);
        return true;
    }

    public boolean tesselateDragonEgg(DragonEggBlock var1, BlockPos var2) {
        byte var3 = 0;

        for (int var4 = 0; var4 < 8; var4++) {
            byte var5 = 0;
            byte var6 = 1;
            if (var4 == 0) {
                var5 = 2;
            }

            if (var4 == 1) {
                var5 = 3;
            }

            if (var4 == 2) {
                var5 = 4;
            }

            if (var4 == 3) {
                var5 = 5;
                var6 = 2;
            }

            if (var4 == 4) {
                var5 = 6;
                var6 = 3;
            }

            if (var4 == 5) {
                var5 = 7;
                var6 = 5;
            }

            if (var4 == 6) {
                var5 = 6;
                var6 = 2;
            }

            if (var4 == 7) {
                var5 = 3;
            }

            float var7 = var5 / 16.0F;
            float var8 = 1.0F - var3 / 16.0F;
            float var9 = 1.0F - (var3 + var6) / 16.0F;
            var3 += var6;
            this.prepare(0.5F - var7, var9, 0.5F - var7, 0.5F + var7, var8, 0.5F + var7);
            this.tesselateBlock(var1, var2);
        }

        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return true;
    }

    public boolean tesselateFenceGate(FenceGateBlock var1, BlockPos var2) {
        int var3 = this.world.getBlockMetadata(var2);
        boolean var4 = FenceGateBlock.isOpen(var3);
        Direction var5 = HorizontalFacingBlock.getFacing(var3);
        float var6 = 0.375F;
        float var7 = 0.5625F;
        float var8 = 0.75F;
        float var9 = 0.9375F;
        float var10 = 0.3125F;
        float var11 = 1.0F;
        if ((var5 == Direction.NORTH || var5 == Direction.SOUTH)
                && this.world.getBlock(var2.west()) == Blocks.COBBLESTONE_WALL
                && this.world.getBlock(var2.east()) == Blocks.COBBLESTONE_WALL
            || (var5 == Direction.EAST || var5 == Direction.WEST)
                && this.world.getBlock(var2.north()) == Blocks.COBBLESTONE_WALL
                && this.world.getBlock(var2.south()) == Blocks.COBBLESTONE_WALL) {
            var6 -= 0.1875F;
            var7 -= 0.1875F;
            var8 -= 0.1875F;
            var9 -= 0.1875F;
            var10 -= 0.1875F;
            var11 -= 0.1875F;
        }

        this.renderFaceAlways = true;
        if (var5 != Direction.EAST && var5 != Direction.WEST) {
            float var19 = 0.0F;
            float var30 = 0.125F;
            float var42 = 0.4375F;
            float var53 = 0.5625F;
            this.prepare(var19, var10, var42, var30, var11, var53);
            this.tesselateBlock(var1, var2);
            var19 = 0.875F;
            var30 = 1.0F;
            this.prepare(var19, var10, var42, var30, var11, var53);
            this.tesselateBlock(var1, var2);
        } else {
            this.topFaceRotation = 1;
            float var12 = 0.4375F;
            float var13 = 0.5625F;
            float var14 = 0.0F;
            float var15 = 0.125F;
            this.prepare(var12, var10, var14, var13, var11, var15);
            this.tesselateBlock(var1, var2);
            var14 = 0.875F;
            var15 = 1.0F;
            this.prepare(var12, var10, var14, var13, var11, var15);
            this.tesselateBlock(var1, var2);
            this.topFaceRotation = 0;
        }

        if (var4) {
            if (var5 == Direction.NORTH || var5 == Direction.SOUTH) {
                this.topFaceRotation = 1;
            }

            if (var5 == Direction.EAST) {
                float var21 = 0.0F;
                float var32 = 0.125F;
                float var43 = 0.875F;
                float var54 = 1.0F;
                float var16 = 0.5625F;
                float var17 = 0.8125F;
                float var18 = 0.9375F;
                this.prepare(0.8125, var6, 0.0, 0.9375, var9, 0.125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.8125, var6, 0.875, 0.9375, var9, 1.0);
                this.tesselateBlock(var1, var2);
                this.prepare(0.5625, var6, 0.0, 0.8125, var7, 0.125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.5625, var6, 0.875, 0.8125, var7, 1.0);
                this.tesselateBlock(var1, var2);
                this.prepare(0.5625, var8, 0.0, 0.8125, var9, 0.125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.5625, var8, 0.875, 0.8125, var9, 1.0);
                this.tesselateBlock(var1, var2);
            } else if (var5 == Direction.WEST) {
                float var22 = 0.0F;
                float var33 = 0.125F;
                float var44 = 0.875F;
                float var55 = 1.0F;
                float var63 = 0.0625F;
                float var66 = 0.1875F;
                float var69 = 0.4375F;
                this.prepare(0.0625, var6, 0.0, 0.1875, var9, 0.125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.0625, var6, 0.875, 0.1875, var9, 1.0);
                this.tesselateBlock(var1, var2);
                this.prepare(0.1875, var6, 0.0, 0.4375, var7, 0.125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.1875, var6, 0.875, 0.4375, var7, 1.0);
                this.tesselateBlock(var1, var2);
                this.prepare(0.1875, var8, 0.0, 0.4375, var9, 0.125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.1875, var8, 0.875, 0.4375, var9, 1.0);
                this.tesselateBlock(var1, var2);
            } else if (var5 == Direction.SOUTH) {
                float var23 = 0.0F;
                float var34 = 0.125F;
                float var45 = 0.875F;
                float var56 = 1.0F;
                float var64 = 0.5625F;
                float var67 = 0.8125F;
                float var70 = 0.9375F;
                this.prepare(0.0, var6, 0.8125, 0.125, var9, 0.9375);
                this.tesselateBlock(var1, var2);
                this.prepare(0.875, var6, 0.8125, 1.0, var9, 0.9375);
                this.tesselateBlock(var1, var2);
                this.prepare(0.0, var6, 0.5625, 0.125, var7, 0.8125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.875, var6, 0.5625, 1.0, var7, 0.8125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.0, var8, 0.5625, 0.125, var9, 0.8125);
                this.tesselateBlock(var1, var2);
                this.prepare(0.875, var8, 0.5625, 1.0, var9, 0.8125);
                this.tesselateBlock(var1, var2);
            } else if (var5 == Direction.NORTH) {
                float var24 = 0.0F;
                float var35 = 0.125F;
                float var46 = 0.875F;
                float var57 = 1.0F;
                float var65 = 0.0625F;
                float var68 = 0.1875F;
                float var71 = 0.4375F;
                this.prepare(0.0, var6, 0.0625, 0.125, var9, 0.1875);
                this.tesselateBlock(var1, var2);
                this.prepare(0.875, var6, 0.0625, 1.0, var9, 0.1875);
                this.tesselateBlock(var1, var2);
                this.prepare(0.0, var6, 0.1875, 0.125, var7, 0.4375);
                this.tesselateBlock(var1, var2);
                this.prepare(0.875, var6, 0.1875, 1.0, var7, 0.4375);
                this.tesselateBlock(var1, var2);
                this.prepare(0.0, var8, 0.1875, 0.125, var9, 0.4375);
                this.tesselateBlock(var1, var2);
                this.prepare(0.875, var8, 0.1875, 1.0, var9, 0.4375);
                this.tesselateBlock(var1, var2);
            }
        } else if (var5 != Direction.EAST && var5 != Direction.WEST) {
            float var26 = 0.375F;
            float var37 = 0.5F;
            float var51 = 0.4375F;
            float var62 = 0.5625F;
            this.prepare(var26, var6, var51, var37, var9, var62);
            this.tesselateBlock(var1, var2);
            var26 = 0.5F;
            var37 = 0.625F;
            this.prepare(var26, var6, var51, var37, var9, var62);
            this.tesselateBlock(var1, var2);
            var26 = 0.625F;
            var37 = 0.875F;
            this.prepare(var26, var6, var51, var37, var7, var62);
            this.tesselateBlock(var1, var2);
            this.prepare(var26, var8, var51, var37, var9, var62);
            this.tesselateBlock(var1, var2);
            var26 = 0.125F;
            var37 = 0.375F;
            this.prepare(var26, var6, var51, var37, var7, var62);
            this.tesselateBlock(var1, var2);
            this.prepare(var26, var8, var51, var37, var9, var62);
            this.tesselateBlock(var1, var2);
        } else {
            this.topFaceRotation = 1;
            float var25 = 0.4375F;
            float var36 = 0.5625F;
            float var47 = 0.375F;
            float var58 = 0.5F;
            this.prepare(var25, var6, var47, var36, var9, var58);
            this.tesselateBlock(var1, var2);
            var47 = 0.5F;
            var58 = 0.625F;
            this.prepare(var25, var6, var47, var36, var9, var58);
            this.tesselateBlock(var1, var2);
            var47 = 0.625F;
            var58 = 0.875F;
            this.prepare(var25, var6, var47, var36, var7, var58);
            this.tesselateBlock(var1, var2);
            this.prepare(var25, var8, var47, var36, var9, var58);
            this.tesselateBlock(var1, var2);
            var47 = 0.125F;
            var58 = 0.375F;
            this.prepare(var25, var6, var47, var36, var7, var58);
            this.tesselateBlock(var1, var2);
            this.prepare(var25, var8, var47, var36, var9, var58);
            this.tesselateBlock(var1, var2);
        }

        this.renderFaceAlways = false;
        this.topFaceRotation = 0;
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return true;
    }

    private boolean tesselateHopper(HopperBlock var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        var3.brightness(var1.getLightColor(this.world, var2));
        int var4 = var1.getColor(this.world, var2);
        float var5 = (var4 >> 16 & 0xFF) / 255.0F;
        float var6 = (var4 >> 8 & 0xFF) / 255.0F;
        float var7 = (var4 & 0xFF) / 255.0F;
        if (GameRenderer.anaglyphEnabled) {
            float var8 = (var5 * 30.0F + var6 * 59.0F + var7 * 11.0F) / 100.0F;
            float var9 = (var5 * 30.0F + var6 * 70.0F) / 100.0F;
            float var10 = (var5 * 30.0F + var7 * 70.0F) / 100.0F;
            var5 = var8;
            var6 = var9;
            var7 = var10;
        }

        var3.color(var5, var6, var7);
        return this.renderHopper(var1, var2, this.world.getBlockMetadata(var2), false);
    }

    private boolean renderHopper(HopperBlock var1, BlockPos var2, int var3, boolean var4) {
        Tesselator var5 = Tesselator.INSTANCE;
        Direction var6 = HopperBlock.getFacing(var3);
        double var7 = 0.625;
        this.prepare(0.0, var7, 0.0, 1.0, 1.0, 1.0);
        if (var4) {
            var5.begin();
            var5.normal(0.0F, -1.0F, 0.0F);
            this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN, var3));
            var5.end();
            var5.begin();
            var5.normal(0.0F, 1.0F, 0.0F);
            this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP, var3));
            var5.end();
            var5.begin();
            var5.normal(0.0F, 0.0F, -1.0F);
            this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH, var3));
            var5.end();
            var5.begin();
            var5.normal(0.0F, 0.0F, 1.0F);
            this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH, var3));
            var5.end();
            var5.begin();
            var5.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST, var3));
            var5.end();
            var5.begin();
            var5.normal(1.0F, 0.0F, 0.0F);
            this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST, var3));
            var5.end();
        } else {
            this.tesselateBlock(var1, var2);
        }

        if (!var4) {
            var5.brightness(var1.getLightColor(this.world, var2));
            int var9 = var1.getColor(this.world, var2);
            float var10 = (var9 >> 16 & 0xFF) / 255.0F;
            float var11 = (var9 >> 8 & 0xFF) / 255.0F;
            float var12 = (var9 & 0xFF) / 255.0F;
            if (GameRenderer.anaglyphEnabled) {
                float var13 = (var10 * 30.0F + var11 * 59.0F + var12 * 11.0F) / 100.0F;
                float var14 = (var10 * 30.0F + var11 * 70.0F) / 100.0F;
                float var15 = (var10 * 30.0F + var12 * 70.0F) / 100.0F;
                var10 = var13;
                var11 = var14;
                var12 = var15;
            }

            var5.color(var10, var11, var12);
        }

        Sprite var22 = HopperBlock.getSprite("hopper_outside");
        Sprite var23 = HopperBlock.getSprite("hopper_inside");
        float var24 = 0.125F;
        if (var4) {
            var5.begin();
            var5.normal(1.0F, 0.0F, 0.0F);
            this.tesselateEastFace(var1, -1.0F + var24, 0.0, 0.0, var22);
            var5.end();
            var5.begin();
            var5.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateWestFace(var1, 1.0F - var24, 0.0, 0.0, var22);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 0.0F, 1.0F);
            this.tesselateSouthFace(var1, 0.0, 0.0, -1.0F + var24, var22);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 0.0F, -1.0F);
            this.tesselateNorthFace(var1, 0.0, 0.0, 1.0F - var24, var22);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 1.0F, 0.0F);
            this.tesselateTopFace(var1, 0.0, -1.0 + var7, 0.0, var23);
            var5.end();
        } else {
            double var25 = var2.getX();
            double var27 = var2.getY();
            double var16 = var2.getZ();
            this.tesselateEastFace(var1, var25 - 1.0 + var24, var27, var16, var22);
            this.tesselateWestFace(var1, var25 + 1.0 - var24, var27, var16, var22);
            this.tesselateSouthFace(var1, var25, var27, var16 - 1.0 + var24, var22);
            this.tesselateNorthFace(var1, var25, var27, var16 + 1.0 - var24, var22);
            this.tesselateTopFace(var1, var25, var27 - 1.0 + var7, var16, var23);
        }

        this.setForcedSprite(var22);
        double var26 = 0.25;
        double var28 = 0.25;
        double var29 = var7;
        this.prepare(var26, var28, var26, 1.0 - var26, var29 - 0.002, 1.0 - var26);
        if (var4) {
            var5.begin();
            var5.normal(1.0F, 0.0F, 0.0F);
            this.tesselateEastFace(var1, 0.0, 0.0, 0.0, var22);
            var5.end();
            var5.begin();
            var5.normal(-1.0F, 0.0F, 0.0F);
            this.tesselateWestFace(var1, 0.0, 0.0, 0.0, var22);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 0.0F, 1.0F);
            this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, var22);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 0.0F, -1.0F);
            this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, var22);
            var5.end();
            var5.begin();
            var5.normal(0.0F, 1.0F, 0.0F);
            this.tesselateTopFace(var1, 0.0, 0.0, 0.0, var22);
            var5.end();
            var5.begin();
            var5.normal(0.0F, -1.0F, 0.0F);
            this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, var22);
            var5.end();
        } else {
            this.tesselateBlock(var1, var2);
        }

        if (!var4) {
            double var18 = 0.375;
            double var20 = 0.25;
            this.setForcedSprite(var22);
            switch (var6) {
                case NORTH:
                    this.prepare(var18, var28, 0.0, 1.0 - var18, var28 + var20, var26);
                    this.tesselateBlock(var1, var2);
                    break;
                case SOUTH:
                    this.prepare(var18, var28, 1.0 - var26, 1.0 - var18, var28 + var20, 1.0);
                    this.tesselateBlock(var1, var2);
                    break;
                case EAST:
                    this.prepare(1.0 - var26, var28, var18, 1.0, var28 + var20, 1.0 - var18);
                    this.tesselateBlock(var1, var2);
                    break;
                case WEST:
                    this.prepare(0.0, var28, var18, var26, var28 + var20, 1.0 - var18);
                    this.tesselateBlock(var1, var2);
                    break;
                case DOWN:
                    this.prepare(var18, 0.0, var18, 1.0 - var18, 0.25, 1.0 - var18);
                    this.tesselateBlock(var1, var2);
            }
        }

        this.clearForcedSprite();
        return true;
    }

    public boolean tesselateStairs(StairsBlock var1, BlockPos var2) {
        var1.setBaseShapeForCollisions(this.world, var2);
        this.prepare(var1);
        this.tesselateBlock(var1, var2);
        this.f_45954551 = true;
        boolean var3 = var1.isInnerStair(this.world, var2);
        this.prepare(var1);
        this.tesselateBlock(var1, var2);
        if (var3 && var1.setStepShapeForCollisions(this.world, var2)) {
            this.prepare(var1);
            this.tesselateBlock(var1, var2);
        }

        this.f_45954551 = false;
        return true;
    }

    private boolean renderSlimeBlock(SlimeBlock var1, BlockPos var2) {
        double var3 = 0.1875;
        this.renderFaceAlways = true;
        this.prepare(0.1875, 0.1875, 0.1875, 0.8125, 0.8125, 0.8125);
        this.tesselateBlock(var1, var2);
        this.renderFaceAlways = false;
        this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.tesselateBlock(var1, var2);
        return true;
    }

    public boolean tesselateDoor(Block var1, BlockPos var2) {
        Tesselator var3 = Tesselator.INSTANCE;
        int var4 = this.world.getBlockMetadata(var2);
        if ((var4 & 8) != 0) {
            if (this.world.getBlock(var2.down()) != var1) {
                return false;
            }
        } else if (this.world.getBlock(var2.up()) != var1) {
            return false;
        }

        float var5 = 0.5F;
        float var6 = 1.0F;
        float var7 = 0.8F;
        float var8 = 0.6F;
        int var9 = var1.getLightColor(this.world, var2);
        var3.brightness(this.minY > 0.0 ? var9 : var1.getLightColor(this.world, var2.down()));
        var3.color(var5, var5, var5);
        this.tesselateBottomFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.DOWN));
        var3.brightness(this.maxY < 1.0 ? var9 : var1.getLightColor(this.world, var2.up()));
        var3.color(var6, var6, var6);
        this.tesselateTopFace(var1, var2, this.getSprite(var1, this.world, var2, Direction.UP));
        var3.brightness(this.minZ > 0.0 ? var9 : var1.getLightColor(this.world, var2.north()));
        var3.color(var7, var7, var7);
        Sprite var10 = this.getSprite(var1, this.world, var2, Direction.NORTH);
        this.tesselateNorthFace(var1, var2, var10);
        this.renderFlipped = false;
        var3.brightness(this.maxZ < 1.0 ? var9 : var1.getLightColor(this.world, var2.south()));
        var3.color(var7, var7, var7);
        var10 = this.getSprite(var1, this.world, var2, Direction.SOUTH);
        this.tesselateSouthFace(var1, var2, var10);
        this.renderFlipped = false;
        var3.brightness(this.minX > 0.0 ? var9 : var1.getLightColor(this.world, var2.west()));
        var3.color(var8, var8, var8);
        var10 = this.getSprite(var1, this.world, var2, Direction.WEST);
        this.tesselateWestFace(var1, var2, var10);
        this.renderFlipped = false;
        var3.brightness(this.maxX < 1.0 ? var9 : var1.getLightColor(this.world, var2.east()));
        var3.color(var8, var8, var8);
        var10 = this.getSprite(var1, this.world, var2, Direction.EAST);
        this.tesselateEastFace(var1, var2, var10);
        this.renderFlipped = false;
        return true;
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
        if (var14 != 0 && var14 != 31 && var14 != 39 && var14 != 16 && var14 != 26 && var14 != 42) {
            if (var14 == 1) {
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                Sprite var16 = this.getSprite(var1, Direction.DOWN, var2);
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
                this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN));
                var4.end();
                var4.begin();
                var4.normal(0.0F, 1.0F, 0.0F);
                this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP));
                var4.end();
                var4.begin();
                var4.normal(0.0F, 0.0F, -1.0F);
                var4.addOffset(0.0F, 0.0F, var17);
                this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH));
                var4.addOffset(0.0F, 0.0F, -var17);
                var4.end();
                var4.begin();
                var4.normal(0.0F, 0.0F, 1.0F);
                var4.addOffset(0.0F, 0.0F, -var17);
                this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH));
                var4.addOffset(0.0F, 0.0F, var17);
                var4.end();
                var4.begin();
                var4.normal(-1.0F, 0.0F, 0.0F);
                var4.addOffset(var17, 0.0F, 0.0F);
                this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST));
                var4.addOffset(-var17, 0.0F, 0.0F);
                var4.end();
                var4.begin();
                var4.normal(1.0F, 0.0F, 0.0F);
                var4.addOffset(-var17, 0.0F, 0.0F);
                this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST));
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
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST));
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
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN));
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP));
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH));
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH));
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST));
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST));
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
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST));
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
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.tesselateNorthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.NORTH));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.tesselateSouthFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.SOUTH));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.tesselateWestFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.WEST));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.tesselateEastFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.EAST));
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
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP, var2));
                    var4.end();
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

                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var14 == 35) {
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                this.tesselateAnvil((AnvilBlock)var1, BlockPos.ORIGIN, var2 << 2, true);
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
                    this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.tesselateTopFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.UP, var2));
                    var4.end();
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

                this.prepare(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                this.clearForcedSprite();
            } else if (var14 == 38) {
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                this.renderHopper((HopperBlock)var1, BlockPos.ORIGIN, 0, true);
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            }
        } else {
            if (var14 == 16) {
                var2 = Direction.UP.getId();
            }

            var1.resetShape();
            this.prepare(var1);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            var4.begin();
            var4.normal(0.0F, -1.0F, 0.0F);
            this.tesselateBottomFace(var1, 0.0, 0.0, 0.0, this.getSprite(var1, Direction.DOWN, var2));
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
        } else if (var0 == 42) {
            return true;
        } else {
            return var0 == -1 ? false : false;
        }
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

