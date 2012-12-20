package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BeaconBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BrewingStandBlock;
import net.minecraft.block.CauldronBlock;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.DragonEggBlock;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.FacingBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.RailBlock;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.TripwireBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BlockRenderer {
    public BlockView world;
    private int field_2049 = -1;
    private boolean field_2050 = false;
    private boolean field_2051 = false;
    public static boolean field_2047 = true;
    public boolean field_2048 = true;
    private double field_5184;
    private double field_5185;
    private double field_5186;
    private double field_5187;
    private double field_5188;
    private double field_5189;
    private boolean field_5190 = false;
    private int field_2052 = 0;
    private int field_2053 = 0;
    private int field_2054 = 0;
    private int field_2055 = 0;
    private int field_2056 = 0;
    private int field_2057 = 0;
    private boolean field_2058;
    private float field_2059;
    private float field_2060;
    private float field_2061;
    private float field_2062;
    private float field_2063;
    private float field_2064;
    private float field_2065;
    private float field_2066;
    private float field_2067;
    private float field_2068;
    private float field_2069;
    private float field_2070;
    private float field_2071;
    private float field_1983;
    private float field_1984;
    private float field_1985;
    private float field_1986;
    private float field_1987;
    private float field_1988;
    private float field_1989;
    private float field_1990;
    private float field_1991;
    private float field_1992;
    private float field_1993;
    private float field_1994;
    private float field_1995;
    private float field_1996;
    private int field_1997;
    private int field_1998;
    private int field_1999;
    private int field_2000;
    private int field_2001;
    private int field_2002;
    private int field_2003;
    private int field_2004;
    private int field_2021;
    private int field_2022;
    private int field_2023;
    private int field_2024;
    private int field_2025;
    private int field_2026;
    private int field_2027;
    private int field_2028;
    private int field_2029;
    private int field_2030;
    private int field_2031;
    private int field_2032;
    private int field_2033 = 1;
    private int field_2034;
    private int field_2035;
    private int field_2036;
    private int field_2037;
    private float field_2038;
    private float field_2039;
    private float field_2040;
    private float field_2041;
    private float field_2042;
    private float field_2043;
    private float field_2044;
    private float field_2045;
    private float field_2046;
    private float field_2005;
    private float field_2006;
    private float field_2007;
    private boolean field_2008;
    private boolean field_2009;
    private boolean field_2010;
    private boolean field_2011;
    private boolean field_2012;
    private boolean field_2013;
    private boolean field_2014;
    private boolean field_2015;
    private boolean field_2016;
    private boolean field_2018;
    private boolean field_2019;
    private boolean field_2020;

    public BlockRenderer(BlockView var1) {
        this.world = var1;
    }

    public BlockRenderer() {
    }

    public void method_4312(int var1) {
        this.field_2049 = var1;
    }

    public void method_1431() {
        this.field_2049 = -1;
    }

    public void method_4311(double var1, double var3, double var5, double var7, double var9, double var11) {
        if (!this.field_5190) {
            this.field_5184 = var1;
            this.field_5185 = var7;
            this.field_5186 = var3;
            this.field_5187 = var9;
            this.field_5188 = var5;
            this.field_5189 = var11;
        }
    }

    public void method_4320(Block var1) {
        if (!this.field_5190) {
            this.field_5184 = var1.getMinX();
            this.field_5185 = var1.getMaxX();
            this.field_5186 = var1.getMinY();
            this.field_5187 = var1.getMaxY();
            this.field_5188 = var1.getMinZ();
            this.field_5189 = var1.getMaxZ();
        }
    }

    public void method_4323(double var1, double var3, double var5, double var7, double var9, double var11) {
        this.field_5184 = var1;
        this.field_5185 = var7;
        this.field_5186 = var3;
        this.field_5187 = var9;
        this.field_5188 = var5;
        this.field_5189 = var11;
        this.field_5190 = true;
    }

    public void method_4322() {
        this.field_5190 = false;
    }

    public void render(Block var1, int var2, int var3, int var4, int var5) {
        this.field_2049 = var5;
        this.render(var1, var2, var3, var4);
        this.field_2049 = -1;
    }

    public void method_1449(Block var1, int var2, int var3, int var4) {
        this.field_2051 = true;
        this.render(var1, var2, var3, var4);
        this.field_2051 = false;
    }

    public boolean render(Block var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockType();
        var1.onRender(this.world, var2, var3, var4);
        this.method_4320(var1);
        if (var5 == 0) {
            return this.renderCube(var1, var2, var3, var4);
        } else if (var5 == 31) {
            return this.renderPillar(var1, var2, var3, var4);
        } else if (var5 == 4) {
            return this.renderFluid(var1, var2, var3, var4);
        } else if (var5 == 13) {
            return this.renderCactus(var1, var2, var3, var4);
        } else if (var5 == 1) {
            return this.renderCross(var1, var2, var3, var4);
        } else if (var5 == 19) {
            return this.renderStem(var1, var2, var3, var4);
        } else if (var5 == 23) {
            return this.renderLilyPad(var1, var2, var3, var4);
        } else if (var5 == 6) {
            return this.renderCrop(var1, var2, var3, var4);
        } else if (var5 == 2) {
            return this.renderTorch(var1, var2, var3, var4);
        } else if (var5 == 3) {
            return this.renderFire(var1, var2, var3, var4);
        } else if (var5 == 5) {
            return this.renderRedstone(var1, var2, var3, var4);
        } else if (var5 == 8) {
            return this.renderLadder(var1, var2, var3, var4);
        } else if (var5 == 7) {
            return this.renderDoor(var1, var2, var3, var4);
        } else if (var5 == 9) {
            return this.renderRail((RailBlock)var1, var2, var3, var4);
        } else if (var5 == 10) {
            return this.method_4319((StairsBlock)var1, var2, var3, var4);
        } else if (var5 == 27) {
            return this.renderDragonEgg((DragonEggBlock)var1, var2, var3, var4);
        } else if (var5 == 11) {
            return this.renderFence((FenceBlock)var1, var2, var3, var4);
        } else if (var5 == 32) {
            return this.method_4321((WallBlock)var1, var2, var3, var4);
        } else if (var5 == 12) {
            return this.renderLever(var1, var2, var3, var4);
        } else if (var5 == 29) {
            return this.renderTripwireHook(var1, var2, var3, var4);
        } else if (var5 == 30) {
            return this.renderTripwire(var1, var2, var3, var4);
        } else if (var5 == 14) {
            return this.renderBed(var1, var2, var3, var4);
        } else if (var5 == 15) {
            return this.renderRepeater(var1, var2, var3, var4);
        } else if (var5 == 16) {
            return this.renderPiston(var1, var2, var3, var4, false);
        } else if (var5 == 17) {
            return this.renderPistonHead(var1, var2, var3, var4, true);
        } else if (var5 == 18) {
            return this.renderPane((PaneBlock)var1, var2, var3, var4);
        } else if (var5 == 20) {
            return this.renderVines(var1, var2, var3, var4);
        } else if (var5 == 21) {
            return this.renderFenceGate((FenceGateBlock)var1, var2, var3, var4);
        } else if (var5 == 24) {
            return this.renderCauldron((CauldronBlock)var1, var2, var3, var4);
        } else if (var5 == 33) {
            return this.method_4318((FlowerPotBlock)var1, var2, var3, var4);
        } else if (var5 == 35) {
            return this.method_4313((AnvilBlock)var1, var2, var3, var4);
        } else if (var5 == 25) {
            return this.renderBrewingStand((BrewingStandBlock)var1, var2, var3, var4);
        } else if (var5 == 26) {
            return this.renderEndPortalFrame(var1, var2, var3, var4);
        } else if (var5 == 28) {
            return this.renderCocoa((CocoaBlock)var1, var2, var3, var4);
        } else {
            return var5 == 34 ? this.method_4317((BeaconBlock)var1, var2, var3, var4) : false;
        }
    }

    private boolean renderEndPortalFrame(Block var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlockData(var2, var3, var4);
        int var6 = var5 & 3;
        if (var6 == 0) {
            this.field_2056 = 3;
        } else if (var6 == 3) {
            this.field_2056 = 1;
        } else if (var6 == 1) {
            this.field_2056 = 2;
        }

        if (!EndPortalFrameBlock.method_389(var5)) {
            this.method_4311(0.0, 0.0, 0.0, 1.0, 0.8125, 1.0);
            this.renderCube(var1, var2, var3, var4);
            this.field_2056 = 0;
            return true;
        } else {
            this.field_2051 = true;
            this.method_4311(0.0, 0.0, 0.0, 1.0, 0.8125, 1.0);
            this.renderCube(var1, var2, var3, var4);
            this.field_2049 = 174;
            this.method_4311(0.25, 0.8125, 0.25, 0.75, 1.0, 0.75);
            this.renderCube(var1, var2, var3, var4);
            this.field_2051 = false;
            this.method_1431();
            this.field_2056 = 0;
            return true;
        }
    }

    private boolean renderBed(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = this.world.getBlockData(var2, var3, var4);
        int var7 = BedBlock.getRotation(var6);
        boolean var8 = BedBlock.method_278(var6);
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
        int var25 = var1.getLight(this.world, var2, var3, var4);
        var5.setLight(var25);
        var5.color(var16, var19, var22);
        int var27 = var1.method_439(this.world, var2, var3, var4, 0);
        int var28 = (var27 & 15) << 4;
        int var29 = var27 & 240;
        double var30 = var28 / 256.0F;
        double var32 = (var28 + 16 - 0.01) / 256.0;
        double var34 = var29 / 256.0F;
        double var36 = (var29 + 16 - 0.01) / 256.0;
        double var38 = var2 + this.field_5184;
        double var40 = var2 + this.field_5185;
        double var42 = var3 + this.field_5186 + 0.1875;
        double var44 = var4 + this.field_5188;
        double var46 = var4 + this.field_5189;
        var5.vertex(var38, var42, var46, var30, var36);
        var5.vertex(var38, var42, var44, var30, var34);
        var5.vertex(var40, var42, var44, var32, var34);
        var5.vertex(var40, var42, var46, var32, var36);
        var5.setLight(var1.getLight(this.world, var2, var3 + 1, var4));
        var5.color(var13, var14, var15);
        var27 = var1.method_439(this.world, var2, var3, var4, 1);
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

        double var54 = var2 + this.field_5184;
        double var56 = var2 + this.field_5185;
        double var58 = var3 + this.field_5187;
        double var60 = var4 + this.field_5188;
        double var62 = var4 + this.field_5189;
        var5.vertex(var56, var58, var62, var46, var50);
        var5.vertex(var56, var58, var60, var38, var42);
        var5.vertex(var54, var58, var60, var40, var44);
        var5.vertex(var54, var58, var62, var48, var52);
        int var64 = Axis.AXIS_TO_DIRECTION[var7];
        if (var8) {
            var64 = Axis.AXIS_TO_DIRECTION[Axis.OPPOSITE[var7]];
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

        if (var64 != 2 && (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 - 1, 2))) {
            var5.setLight(this.field_5188 > 0.0 ? var25 : var1.getLight(this.world, var2, var3, var4 - 1));
            var5.color(var17, var20, var23);
            this.field_2050 = var65 == 2;
            this.method_1461(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 2));
        }

        if (var64 != 3 && (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 + 1, 3))) {
            var5.setLight(this.field_5189 < 1.0 ? var25 : var1.getLight(this.world, var2, var3, var4 + 1));
            var5.color(var17, var20, var23);
            this.field_2050 = var65 == 3;
            this.method_1465(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 3));
        }

        if (var64 != 4 && (this.field_2051 || var1.shouldRenderSide(this.world, var2 - 1, var3, var4, 4))) {
            var5.setLight(this.field_5188 > 0.0 ? var25 : var1.getLight(this.world, var2 - 1, var3, var4));
            var5.color(var18, var21, var24);
            this.field_2050 = var65 == 4;
            this.method_1468(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 4));
        }

        if (var64 != 5 && (this.field_2051 || var1.shouldRenderSide(this.world, var2 + 1, var3, var4, 5))) {
            var5.setLight(this.field_5189 < 1.0 ? var25 : var1.getLight(this.world, var2 + 1, var3, var4));
            var5.color(var18, var21, var24);
            this.field_2050 = var65 == 5;
            this.method_1470(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 5));
        }

        this.field_2050 = false;
        return true;
    }

    private boolean renderBrewingStand(BrewingStandBlock var1, int var2, int var3, int var4) {
        this.method_4311(0.4375, 0.0, 0.4375, 0.5625, 0.875, 0.5625);
        this.renderCube(var1, var2, var3, var4);
        this.field_2049 = 156;
        this.method_4311(0.5625, 0.0, 0.3125, 0.9375, 0.125, 0.6875);
        this.renderCube(var1, var2, var3, var4);
        this.method_4311(0.125, 0.0, 0.0625, 0.5, 0.125, 0.4375);
        this.renderCube(var1, var2, var3, var4);
        this.method_4311(0.125, 0.0, 0.5625, 0.5, 0.125, 0.9375);
        this.renderCube(var1, var2, var3, var4);
        this.method_1431();
        Tessellator var5 = Tessellator.INSTANCE;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        float var6 = 1.0F;
        int var7 = var1.getTint(this.world, var2, var3, var4);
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
        int var34 = var1.method_396(0, 0);
        if (this.field_2049 >= 0) {
            var34 = this.field_2049;
        }

        int var35 = (var34 & 15) << 4;
        int var36 = var34 & 240;
        double var14 = var36 / 256.0F;
        double var16 = (var36 + 15.99F) / 256.0F;
        int var18 = this.world.getBlockData(var2, var3, var4);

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

        var1.setBlockItemBounds();
        return true;
    }

    private boolean renderCauldron(CauldronBlock var1, int var2, int var3, int var4) {
        this.renderCube(var1, var2, var3, var4);
        Tessellator var5 = Tessellator.INSTANCE;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        float var6 = 1.0F;
        int var7 = var1.getTint(this.world, var2, var3, var4);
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
        this.method_1470(var1, var2 - 1.0F + var17, var3, var4, var16);
        this.method_1468(var1, var2 + 1.0F - var17, var3, var4, var16);
        this.method_1465(var1, var2, var3, var4 - 1.0F + var17, var16);
        this.method_1461(var1, var2, var3, var4 + 1.0F - var17, var16);
        short var18 = 139;
        this.method_1456(var1, var2, var3 - 1.0F + 0.25F, var4, var18);
        this.method_1444(var1, var2, var3 + 1.0F - 0.75F, var4, var18);
        int var14 = this.world.getBlockData(var2, var3, var4);
        if (var14 > 0) {
            short var15 = 205;
            if (var14 > 3) {
                var14 = 3;
            }

            this.method_1456(var1, var2, var3 - 1.0F + (6.0F + var14 * 3.0F) / 16.0F, var4, var15);
        }

        return true;
    }

    private boolean method_4318(FlowerPotBlock var1, int var2, int var3, int var4) {
        this.renderCube(var1, var2, var3, var4);
        Tessellator var5 = Tessellator.INSTANCE;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        float var6 = 1.0F;
        int var7 = var1.getTint(this.world, var2, var3, var4);
        int var8 = var1.method_395(0);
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
        this.method_1470(var1, var2 - 0.5F + var23, var3, var4, var8);
        this.method_1468(var1, var2 + 0.5F - var23, var3, var4, var8);
        this.method_1465(var1, var2, var3, var4 - 0.5F + var23, var8);
        this.method_1461(var1, var2, var3, var4 + 0.5F - var23, var8);
        this.method_1456(var1, var2, var3 - 0.5F + var23 + 0.1875F, var4, Block.DIRT.field_439);
        int var24 = this.world.getBlockData(var2, var3, var4);
        if (var24 != 0) {
            float var25 = 0.0F;
            float var15 = 4.0F;
            float var16 = 0.0F;
            FlowerBlock var17 = null;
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
                this.render(var17, var2, var3, var4);
            } else if (var24 == 9) {
                this.field_2051 = true;
                float var18 = 0.125F;
                this.method_4311(0.5F - var18, 0.0, 0.5F - var18, 0.5F + var18, 0.25, 0.5F + var18);
                this.renderCube(Block.CACTUS, var2, var3, var4);
                this.method_4311(0.5F - var18, 0.25, 0.5F - var18, 0.5F + var18, 0.5, 0.5F + var18);
                this.renderCube(Block.CACTUS, var2, var3, var4);
                this.method_4311(0.5F - var18, 0.5, 0.5F - var18, 0.5F + var18, 0.75, 0.5F + var18);
                this.renderCube(Block.CACTUS, var2, var3, var4);
                this.field_2051 = false;
                this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var24 == 3) {
                this.method_1445(Block.SAPLING, 0, var2, var3, var4, 0.75F);
            } else if (var24 == 5) {
                this.method_1445(Block.SAPLING, 2, var2, var3, var4, 0.75F);
            } else if (var24 == 4) {
                this.method_1445(Block.SAPLING, 1, var2, var3, var4, 0.75F);
            } else if (var24 == 6) {
                this.method_1445(Block.SAPLING, 3, var2, var3, var4, 0.75F);
            } else if (var24 == 11) {
                var7 = Block.TALLGRASS.getTint(this.world, var2, var3, var4);
                var9 = (var7 >> 16 & 0xFF) / 255.0F;
                var10 = (var7 >> 8 & 0xFF) / 255.0F;
                var11 = (var7 & 0xFF) / 255.0F;
                var5.color(var6 * var9, var6 * var10, var6 * var11);
                this.method_1445(Block.TALLGRASS, 2, var2, var3, var4, 0.75F);
            } else if (var24 == 10) {
                this.method_1445(Block.DEADBUSH, 2, var2, var3, var4, 0.75F);
            }

            var5.addOffset(-var25 / 16.0F, -var15 / 16.0F, -var16 / 16.0F);
        }

        return true;
    }

    private boolean method_4313(AnvilBlock var1, int var2, int var3, int var4) {
        return this.method_4314(var1, var2, var3, var4, this.world.getBlockData(var2, var3, var4));
    }

    public boolean method_4314(AnvilBlock var1, int var2, int var3, int var4, int var5) {
        Tessellator var6 = Tessellator.INSTANCE;
        var6.setLight(var1.getLight(this.world, var2, var3, var4));
        float var7 = 1.0F;
        int var8 = var1.getTint(this.world, var2, var3, var4);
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
        return this.method_4316(var1, var2, var3, var4, var5, false);
    }

    private boolean method_4316(AnvilBlock var1, int var2, int var3, int var4, int var5, boolean var6) {
        int var7 = var6 ? 0 : var5 & 3;
        boolean var8 = false;
        float var9 = 0.0F;
        switch (var7) {
            case 0:
                this.field_2054 = 2;
                this.field_2055 = 1;
                this.field_2056 = 3;
                this.field_2057 = 3;
                break;
            case 1:
                this.field_2052 = 1;
                this.field_2053 = 2;
                this.field_2056 = 2;
                this.field_2057 = 1;
                var8 = true;
                break;
            case 2:
                this.field_2054 = 1;
                this.field_2055 = 2;
                break;
            case 3:
                this.field_2052 = 2;
                this.field_2053 = 1;
                this.field_2056 = 1;
                this.field_2057 = 2;
                var8 = true;
        }

        var9 = this.method_4315(var1, var2, var3, var4, 0, var9, 0.75F, 0.25F, 0.75F, var8, var6, var5);
        var9 = this.method_4315(var1, var2, var3, var4, 1, var9, 0.5F, 0.0625F, 0.625F, var8, var6, var5);
        var9 = this.method_4315(var1, var2, var3, var4, 2, var9, 0.25F, 0.3125F, 0.5F, var8, var6, var5);
        var9 = this.method_4315(var1, var2, var3, var4, 3, var9, 0.625F, 0.375F, 1.0F, var8, var6, var5);
        this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.field_2052 = 0;
        this.field_2053 = 0;
        this.field_2054 = 0;
        this.field_2055 = 0;
        this.field_2056 = 0;
        this.field_2057 = 0;
        return true;
    }

    private float method_4315(
        AnvilBlock var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, float var9, boolean var10, boolean var11, int var12
    ) {
        if (var10) {
            float var13 = var7;
            var7 = var9;
            var9 = var13;
        }

        var7 /= 2.0F;
        var9 /= 2.0F;
        var1.field_4998 = var5;
        this.method_4311(0.5F - var7, var6, 0.5F - var9, 0.5F + var7, var6 + var8, 0.5F + var9);
        if (var11) {
            Tessellator var16 = Tessellator.INSTANCE;
            var16.begin();
            var16.normal(0.0F, -1.0F, 0.0F);
            this.method_1444(var1, 0.0, 0.0, 0.0, var1.method_396(0, var12));
            var16.end();
            var16.begin();
            var16.normal(0.0F, 1.0F, 0.0F);
            this.method_1456(var1, 0.0, 0.0, 0.0, var1.method_396(1, var12));
            var16.end();
            var16.begin();
            var16.normal(0.0F, 0.0F, -1.0F);
            this.method_1461(var1, 0.0, 0.0, 0.0, var1.method_396(2, var12));
            var16.end();
            var16.begin();
            var16.normal(0.0F, 0.0F, 1.0F);
            this.method_1465(var1, 0.0, 0.0, 0.0, var1.method_396(3, var12));
            var16.end();
            var16.begin();
            var16.normal(-1.0F, 0.0F, 0.0F);
            this.method_1468(var1, 0.0, 0.0, 0.0, var1.method_396(4, var12));
            var16.end();
            var16.begin();
            var16.normal(1.0F, 0.0F, 0.0F);
            this.method_1470(var1, 0.0, 0.0, 0.0, var1.method_396(5, var12));
            var16.end();
        } else {
            this.renderCube(var1, var2, var3, var4);
        }

        return var6 + var8;
    }

    public boolean renderTorch(Block var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlockData(var2, var3, var4);
        Tessellator var6 = Tessellator.INSTANCE;
        var6.setLight(var1.getLight(this.world, var2, var3, var4));
        var6.color(1.0F, 1.0F, 1.0F);
        double var7 = 0.4F;
        double var9 = 0.5 - var7;
        double var11 = 0.2F;
        if (var5 == 1) {
            this.method_1443(var1, var2 - var9, var3 + var11, var4, -var7, 0.0);
        } else if (var5 == 2) {
            this.method_1443(var1, var2 + var9, var3 + var11, var4, var7, 0.0);
        } else if (var5 == 3) {
            this.method_1443(var1, var2, var3 + var11, var4 - var9, 0.0, -var7);
        } else if (var5 == 4) {
            this.method_1443(var1, var2, var3 + var11, var4 + var9, 0.0, var7);
        } else {
            this.method_1443(var1, var2, var3, var4, 0.0, 0.0);
        }

        return true;
    }

    private boolean renderRepeater(Block var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlockData(var2, var3, var4);
        int var6 = var5 & 3;
        int var7 = (var5 & 12) >> 2;
        this.renderCube(var1, var2, var3, var4);
        Tessellator var8 = Tessellator.INSTANCE;
        var8.setLight(var1.getLight(this.world, var2, var3, var4));
        var8.color(1.0F, 1.0F, 1.0F);
        double var9 = -0.1875;
        boolean var11 = ((RepeaterBlock)var1).method_4168(this.world, var2, var3, var4, var5);
        double var12 = 0.0;
        double var14 = 0.0;
        double var16 = 0.0;
        double var18 = 0.0;
        switch (var6) {
            case 0:
                var18 = -0.3125;
                var14 = RepeaterBlock.field_274[var7];
                break;
            case 1:
                var16 = 0.3125;
                var12 = -RepeaterBlock.field_274[var7];
                break;
            case 2:
                var18 = 0.3125;
                var14 = -RepeaterBlock.field_274[var7];
                break;
            case 3:
                var16 = -0.3125;
                var12 = RepeaterBlock.field_274[var7];
        }

        if (!var11) {
            this.method_1443(var1, var2 + var12, var3 + var9, var4 + var14, 0.0, 0.0);
        } else {
            this.method_4312(17);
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
                    this.method_4311(
                        var22 / 16.0F + (float)var12, 0.125, var24 / 16.0F + (float)var14, var23 / 16.0F + (float)var12, 0.25, var25 / 16.0F + (float)var14
                    );
                    var8.vertex(var2 + var22 / 16.0F + var12, var3 + 0.25F, var4 + var24 / 16.0F + var14, (var20 + var22) / 256.0F, (var21 + var24) / 256.0F);
                    var8.vertex(var2 + var22 / 16.0F + var12, var3 + 0.25F, var4 + var25 / 16.0F + var14, (var20 + var22) / 256.0F, (var21 + var25) / 256.0F);
                    var8.vertex(var2 + var23 / 16.0F + var12, var3 + 0.25F, var4 + var25 / 16.0F + var14, (var20 + var23) / 256.0F, (var21 + var25) / 256.0F);
                    var8.vertex(var2 + var23 / 16.0F + var12, var3 + 0.25F, var4 + var24 / 16.0F + var14, (var20 + var23) / 256.0F, (var21 + var24) / 256.0F);
                    this.renderCube(var1, var2, var3, var4);
                    this.method_4311(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
                    this.method_1431();
            }
        }

        var8.setLight(var1.getLight(this.world, var2, var3, var4));
        var8.color(1.0F, 1.0F, 1.0F);
        this.method_1443(var1, var2 + var16, var3 + var9, var4 + var18, 0.0, 0.0);
        int var51 = var1.method_395(1);
        int var52 = (var51 & 15) << 4;
        int var53 = var51 & 240;
        double var54 = var52 / 256.0F;
        double var55 = (var52 + 15.99F) / 256.0F;
        double var27 = var53 / 256.0F;
        double var29 = (var53 + 15.99F) / 256.0F;
        double var31 = 0.125;
        double var33 = var2 + 1;
        double var35 = var2 + 1;
        double var37 = var2 + 0;
        double var39 = var2 + 0;
        double var41 = var4 + 0;
        double var43 = var4 + 1;
        double var45 = var4 + 1;
        double var47 = var4 + 0;
        double var49 = var3 + var31;
        if (var6 == 2) {
            var33 = var35 = var2 + 0;
            var37 = var39 = var2 + 1;
            var41 = var47 = var4 + 1;
            var43 = var45 = var4 + 0;
        } else if (var6 == 3) {
            var33 = var39 = var2 + 0;
            var35 = var37 = var2 + 1;
            var41 = var43 = var4 + 0;
            var45 = var47 = var4 + 1;
        } else if (var6 == 1) {
            var33 = var39 = var2 + 1;
            var35 = var37 = var2 + 0;
            var41 = var43 = var4 + 1;
            var45 = var47 = var4 + 0;
        }

        var8.vertex(var39, var49, var47, var54, var27);
        var8.vertex(var37, var49, var45, var54, var29);
        var8.vertex(var35, var49, var43, var55, var29);
        var8.vertex(var33, var49, var41, var55, var27);
        return true;
    }

    public void method_1466(Block var1, int var2, int var3, int var4) {
        this.field_2051 = true;
        this.renderPiston(var1, var2, var3, var4, true);
        this.field_2051 = false;
    }

    private boolean renderPiston(Block var1, int var2, int var3, int var4, boolean var5) {
        int var6 = this.world.getBlockData(var2, var3, var4);
        boolean var7 = var5 || (var6 & 8) != 0;
        int var8 = PistonBlock.getFacing(var6);
        if (var7) {
            switch (var8) {
                case 0:
                    this.field_2052 = 3;
                    this.field_2053 = 3;
                    this.field_2054 = 3;
                    this.field_2055 = 3;
                    this.method_4311(0.0, 0.25, 0.0, 1.0, 1.0, 1.0);
                    break;
                case 1:
                    this.method_4311(0.0, 0.0, 0.0, 1.0, 0.75, 1.0);
                    break;
                case 2:
                    this.field_2054 = 1;
                    this.field_2055 = 2;
                    this.method_4311(0.0, 0.0, 0.25, 1.0, 1.0, 1.0);
                    break;
                case 3:
                    this.field_2054 = 2;
                    this.field_2055 = 1;
                    this.field_2056 = 3;
                    this.field_2057 = 3;
                    this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 0.75);
                    break;
                case 4:
                    this.field_2052 = 1;
                    this.field_2053 = 2;
                    this.field_2056 = 2;
                    this.field_2057 = 1;
                    this.method_4311(0.25, 0.0, 0.0, 1.0, 1.0, 1.0);
                    break;
                case 5:
                    this.field_2052 = 2;
                    this.field_2053 = 1;
                    this.field_2056 = 1;
                    this.field_2057 = 2;
                    this.method_4311(0.0, 0.0, 0.0, 0.75, 1.0, 1.0);
            }

            this.renderCube(var1, var2, var3, var4);
            this.field_2052 = 0;
            this.field_2053 = 0;
            this.field_2054 = 0;
            this.field_2055 = 0;
            this.field_2056 = 0;
            this.field_2057 = 0;
            this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        } else {
            switch (var8) {
                case 0:
                    this.field_2052 = 3;
                    this.field_2053 = 3;
                    this.field_2054 = 3;
                    this.field_2055 = 3;
                case 1:
                default:
                    break;
                case 2:
                    this.field_2054 = 1;
                    this.field_2055 = 2;
                    break;
                case 3:
                    this.field_2054 = 2;
                    this.field_2055 = 1;
                    this.field_2056 = 3;
                    this.field_2057 = 3;
                    break;
                case 4:
                    this.field_2052 = 1;
                    this.field_2053 = 2;
                    this.field_2056 = 2;
                    this.field_2057 = 1;
                    break;
                case 5:
                    this.field_2052 = 2;
                    this.field_2053 = 1;
                    this.field_2056 = 1;
                    this.field_2057 = 2;
            }

            this.renderCube(var1, var2, var3, var4);
            this.field_2052 = 0;
            this.field_2053 = 0;
            this.field_2054 = 0;
            this.field_2055 = 0;
            this.field_2056 = 0;
            this.field_2057 = 0;
        }

        return true;
    }

    private void method_1432(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        int var16 = 108;
        if (this.field_2049 >= 0) {
            var16 = this.field_2049;
        }

        int var17 = (var16 & 15) << 4;
        int var18 = var16 & 240;
        Tessellator var19 = Tessellator.INSTANCE;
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

    private void method_1454(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        int var16 = 108;
        if (this.field_2049 >= 0) {
            var16 = this.field_2049;
        }

        int var17 = (var16 & 15) << 4;
        int var18 = var16 & 240;
        Tessellator var19 = Tessellator.INSTANCE;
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

    private void method_1460(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        int var16 = 108;
        if (this.field_2049 >= 0) {
            var16 = this.field_2049;
        }

        int var17 = (var16 & 15) << 4;
        int var18 = var16 & 240;
        Tessellator var19 = Tessellator.INSTANCE;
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

    public void method_1452(Block var1, int var2, int var3, int var4, boolean var5) {
        this.field_2051 = true;
        this.renderPistonHead(var1, var2, var3, var4, var5);
        this.field_2051 = false;
    }

    private boolean renderPistonHead(Block var1, int var2, int var3, int var4, boolean var5) {
        int var6 = this.world.getBlockData(var2, var3, var4);
        int var7 = PistonHeadBlock.getFacing(var6);
        float var11 = var1.method_458(this.world, var2, var3, var4);
        float var12 = var5 ? 1.0F : 0.5F;
        double var13 = var5 ? 16.0 : 8.0;
        switch (var7) {
            case 0:
                this.field_2052 = 3;
                this.field_2053 = 3;
                this.field_2054 = 3;
                this.field_2055 = 3;
                this.method_4311(0.0, 0.0, 0.0, 1.0, 0.25, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_1432(var2 + 0.375F, var2 + 0.625F, var3 + 0.25F, var3 + 0.25F + var12, var4 + 0.625F, var4 + 0.625F, var11 * 0.8F, var13);
                this.method_1432(var2 + 0.625F, var2 + 0.375F, var3 + 0.25F, var3 + 0.25F + var12, var4 + 0.375F, var4 + 0.375F, var11 * 0.8F, var13);
                this.method_1432(var2 + 0.375F, var2 + 0.375F, var3 + 0.25F, var3 + 0.25F + var12, var4 + 0.375F, var4 + 0.625F, var11 * 0.6F, var13);
                this.method_1432(var2 + 0.625F, var2 + 0.625F, var3 + 0.25F, var3 + 0.25F + var12, var4 + 0.625F, var4 + 0.375F, var11 * 0.6F, var13);
                break;
            case 1:
                this.method_4311(0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_1432(
                    var2 + 0.375F, var2 + 0.625F, var3 - 0.25F + 1.0F - var12, var3 - 0.25F + 1.0F, var4 + 0.625F, var4 + 0.625F, var11 * 0.8F, var13
                );
                this.method_1432(
                    var2 + 0.625F, var2 + 0.375F, var3 - 0.25F + 1.0F - var12, var3 - 0.25F + 1.0F, var4 + 0.375F, var4 + 0.375F, var11 * 0.8F, var13
                );
                this.method_1432(
                    var2 + 0.375F, var2 + 0.375F, var3 - 0.25F + 1.0F - var12, var3 - 0.25F + 1.0F, var4 + 0.375F, var4 + 0.625F, var11 * 0.6F, var13
                );
                this.method_1432(
                    var2 + 0.625F, var2 + 0.625F, var3 - 0.25F + 1.0F - var12, var3 - 0.25F + 1.0F, var4 + 0.625F, var4 + 0.375F, var11 * 0.6F, var13
                );
                break;
            case 2:
                this.field_2054 = 1;
                this.field_2055 = 2;
                this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 0.25);
                this.renderCube(var1, var2, var3, var4);
                this.method_1454(var2 + 0.375F, var2 + 0.375F, var3 + 0.625F, var3 + 0.375F, var4 + 0.25F, var4 + 0.25F + var12, var11 * 0.6F, var13);
                this.method_1454(var2 + 0.625F, var2 + 0.625F, var3 + 0.375F, var3 + 0.625F, var4 + 0.25F, var4 + 0.25F + var12, var11 * 0.6F, var13);
                this.method_1454(var2 + 0.375F, var2 + 0.625F, var3 + 0.375F, var3 + 0.375F, var4 + 0.25F, var4 + 0.25F + var12, var11 * 0.5F, var13);
                this.method_1454(var2 + 0.625F, var2 + 0.375F, var3 + 0.625F, var3 + 0.625F, var4 + 0.25F, var4 + 0.25F + var12, var11, var13);
                break;
            case 3:
                this.field_2054 = 2;
                this.field_2055 = 1;
                this.field_2056 = 3;
                this.field_2057 = 3;
                this.method_4311(0.0, 0.0, 0.75, 1.0, 1.0, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_1454(
                    var2 + 0.375F, var2 + 0.375F, var3 + 0.625F, var3 + 0.375F, var4 - 0.25F + 1.0F - var12, var4 - 0.25F + 1.0F, var11 * 0.6F, var13
                );
                this.method_1454(
                    var2 + 0.625F, var2 + 0.625F, var3 + 0.375F, var3 + 0.625F, var4 - 0.25F + 1.0F - var12, var4 - 0.25F + 1.0F, var11 * 0.6F, var13
                );
                this.method_1454(
                    var2 + 0.375F, var2 + 0.625F, var3 + 0.375F, var3 + 0.375F, var4 - 0.25F + 1.0F - var12, var4 - 0.25F + 1.0F, var11 * 0.5F, var13
                );
                this.method_1454(var2 + 0.625F, var2 + 0.375F, var3 + 0.625F, var3 + 0.625F, var4 - 0.25F + 1.0F - var12, var4 - 0.25F + 1.0F, var11, var13);
                break;
            case 4:
                this.field_2052 = 1;
                this.field_2053 = 2;
                this.field_2056 = 2;
                this.field_2057 = 1;
                this.method_4311(0.0, 0.0, 0.0, 0.25, 1.0, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_1460(var2 + 0.25F, var2 + 0.25F + var12, var3 + 0.375F, var3 + 0.375F, var4 + 0.625F, var4 + 0.375F, var11 * 0.5F, var13);
                this.method_1460(var2 + 0.25F, var2 + 0.25F + var12, var3 + 0.625F, var3 + 0.625F, var4 + 0.375F, var4 + 0.625F, var11, var13);
                this.method_1460(var2 + 0.25F, var2 + 0.25F + var12, var3 + 0.375F, var3 + 0.625F, var4 + 0.375F, var4 + 0.375F, var11 * 0.6F, var13);
                this.method_1460(var2 + 0.25F, var2 + 0.25F + var12, var3 + 0.625F, var3 + 0.375F, var4 + 0.625F, var4 + 0.625F, var11 * 0.6F, var13);
                break;
            case 5:
                this.field_2052 = 2;
                this.field_2053 = 1;
                this.field_2056 = 1;
                this.field_2057 = 2;
                this.method_4311(0.75, 0.0, 0.0, 1.0, 1.0, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_1460(
                    var2 - 0.25F + 1.0F - var12, var2 - 0.25F + 1.0F, var3 + 0.375F, var3 + 0.375F, var4 + 0.625F, var4 + 0.375F, var11 * 0.5F, var13
                );
                this.method_1460(var2 - 0.25F + 1.0F - var12, var2 - 0.25F + 1.0F, var3 + 0.625F, var3 + 0.625F, var4 + 0.375F, var4 + 0.625F, var11, var13);
                this.method_1460(
                    var2 - 0.25F + 1.0F - var12, var2 - 0.25F + 1.0F, var3 + 0.375F, var3 + 0.625F, var4 + 0.375F, var4 + 0.375F, var11 * 0.6F, var13
                );
                this.method_1460(
                    var2 - 0.25F + 1.0F - var12, var2 - 0.25F + 1.0F, var3 + 0.625F, var3 + 0.375F, var4 + 0.625F, var4 + 0.625F, var11 * 0.6F, var13
                );
        }

        this.field_2052 = 0;
        this.field_2053 = 0;
        this.field_2054 = 0;
        this.field_2055 = 0;
        this.field_2056 = 0;
        this.field_2057 = 0;
        this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return true;
    }

    public boolean renderLever(Block var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlockData(var2, var3, var4);
        int var6 = var5 & 7;
        boolean var7 = (var5 & 8) > 0;
        Tessellator var8 = Tessellator.INSTANCE;
        boolean var9 = this.field_2049 >= 0;
        if (!var9) {
            this.field_2049 = Block.STONE_BRICKS.field_439;
        }

        float var10 = 0.25F;
        float var11 = 0.1875F;
        float var12 = 0.1875F;
        if (var6 == 5) {
            this.method_4311(0.5F - var11, 0.0, 0.5F - var10, 0.5F + var11, var12, 0.5F + var10);
        } else if (var6 == 6) {
            this.method_4311(0.5F - var10, 0.0, 0.5F - var11, 0.5F + var10, var12, 0.5F + var11);
        } else if (var6 == 4) {
            this.method_4311(0.5F - var11, 0.5F - var10, 1.0F - var12, 0.5F + var11, 0.5F + var10, 1.0);
        } else if (var6 == 3) {
            this.method_4311(0.5F - var11, 0.5F - var10, 0.0, 0.5F + var11, 0.5F + var10, var12);
        } else if (var6 == 2) {
            this.method_4311(1.0F - var12, 0.5F - var10, 0.5F - var11, 1.0, 0.5F + var10, 0.5F + var11);
        } else if (var6 == 1) {
            this.method_4311(0.0, 0.5F - var10, 0.5F - var11, var12, 0.5F + var10, 0.5F + var11);
        } else if (var6 == 0) {
            this.method_4311(0.5F - var10, 1.0F - var12, 0.5F - var11, 0.5F + var10, 1.0, 0.5F + var11);
        } else if (var6 == 7) {
            this.method_4311(0.5F - var11, 1.0F - var12, 0.5F - var10, 0.5F + var11, 1.0, 0.5F + var10);
        }

        this.renderCube(var1, var2, var3, var4);
        if (!var9) {
            this.field_2049 = -1;
        }

        var8.setLight(var1.getLight(this.world, var2, var3, var4));
        float var13 = 1.0F;
        if (Block.field_496[var1.id] > 0) {
            var13 = 1.0F;
        }

        var8.color(var13, var13, var13);
        int var14 = var1.method_395(0);
        if (this.field_2049 >= 0) {
            var14 = this.field_2049;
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
        var21[0] = this.world.getVectorPool().getOrCreate(-var22, 0.0, -var23);
        var21[1] = this.world.getVectorPool().getOrCreate(var22, 0.0, -var23);
        var21[2] = this.world.getVectorPool().getOrCreate(var22, 0.0, var23);
        var21[3] = this.world.getVectorPool().getOrCreate(-var22, 0.0, var23);
        var21[4] = this.world.getVectorPool().getOrCreate(-var22, var24, -var23);
        var21[5] = this.world.getVectorPool().getOrCreate(var22, var24, -var23);
        var21[6] = this.world.getVectorPool().getOrCreate(var22, var24, var23);
        var21[7] = this.world.getVectorPool().getOrCreate(-var22, var24, var23);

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

    public boolean renderTripwireHook(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = this.world.getBlockData(var2, var3, var4);
        int var7 = var6 & 3;
        boolean var8 = (var6 & 4) == 4;
        boolean var9 = (var6 & 8) == 8;
        boolean var10 = !this.world.isTopSolid(var2, var3 - 1, var4);
        boolean var11 = this.field_2049 >= 0;
        if (!var11) {
            this.field_2049 = Block.PLANKS.field_439;
        }

        float var12 = 0.25F;
        float var13 = 0.125F;
        float var14 = 0.125F;
        float var15 = 0.3F - var12;
        float var16 = 0.3F + var12;
        if (var7 == 2) {
            this.method_4311(0.5F - var13, var15, 1.0F - var14, 0.5F + var13, var16, 1.0);
        } else if (var7 == 0) {
            this.method_4311(0.5F - var13, var15, 0.0, 0.5F + var13, var16, var14);
        } else if (var7 == 1) {
            this.method_4311(1.0F - var14, var15, 0.5F - var13, 1.0, var16, 0.5F + var13);
        } else if (var7 == 3) {
            this.method_4311(0.0, var15, 0.5F - var13, var14, var16, 0.5F + var13);
        }

        this.renderCube(var1, var2, var3, var4);
        if (!var11) {
            this.field_2049 = -1;
        }

        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        float var17 = 1.0F;
        if (Block.field_496[var1.id] > 0) {
            var17 = 1.0F;
        }

        var5.color(var17, var17, var17);
        int var18 = var1.method_395(0);
        if (this.field_2049 >= 0) {
            var18 = this.field_2049;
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
        var25[0] = this.world.getVectorPool().getOrCreate(-var26, 0.0, -var27);
        var25[1] = this.world.getVectorPool().getOrCreate(var26, 0.0, -var27);
        var25[2] = this.world.getVectorPool().getOrCreate(var26, 0.0, var27);
        var25[3] = this.world.getVectorPool().getOrCreate(-var26, 0.0, var27);
        var25[4] = this.world.getVectorPool().getOrCreate(-var26, var28, -var27);
        var25[5] = this.world.getVectorPool().getOrCreate(var26, var28, -var27);
        var25[6] = this.world.getVectorPool().getOrCreate(var26, var28, var27);
        var25[7] = this.world.getVectorPool().getOrCreate(-var26, var28, var27);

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
        var25[0] = this.world.getVectorPool().getOrCreate(-var63, 0.0, -var38);
        var25[1] = this.world.getVectorPool().getOrCreate(var63, 0.0, -var38);
        var25[2] = this.world.getVectorPool().getOrCreate(var63, 0.0, var38);
        var25[3] = this.world.getVectorPool().getOrCreate(-var63, 0.0, var38);
        var25[4] = this.world.getVectorPool().getOrCreate(-var63, var39, -var38);
        var25[5] = this.world.getVectorPool().getOrCreate(var63, var39, -var38);
        var25[6] = this.world.getVectorPool().getOrCreate(var63, var39, var38);
        var25[7] = this.world.getVectorPool().getOrCreate(-var63, var39, var38);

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
            int var49 = (Block.TRIPWIRE.field_439 & 15) << 4;
            int var50 = Block.TRIPWIRE.field_439 & 240;
            double var51 = var49 / 256.0F;
            double var53 = (var49 + 16) / 256.0F;
            double var55 = (var50 + (var8 ? 2 : 0)) / 256.0F;
            double var57 = (var50 + (var8 ? 4 : 2)) / 256.0F;
            double var59 = (var10 ? 3.5F : 1.5F) / 16.0;
            var17 = var1.method_458(this.world, var2, var3, var4) * 0.75F;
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

    public boolean renderTripwire(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = var1.method_395(0);
        int var7 = this.world.getBlockData(var2, var3, var4);
        boolean var8 = (var7 & 4) == 4;
        boolean var9 = (var7 & 2) == 2;
        if (this.field_2049 >= 0) {
            var6 = this.field_2049;
        }

        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        float var10 = var1.method_458(this.world, var2, var3, var4) * 0.75F;
        var5.color(var10, var10, var10);
        int var11 = (var6 & 15) << 4;
        int var12 = var6 & 240;
        double var13 = var11 / 256.0F;
        double var15 = (var11 + 16) / 256.0F;
        double var17 = (var12 + (var8 ? 2 : 0)) / 256.0F;
        double var19 = (var12 + (var8 ? 4 : 2)) / 256.0F;
        double var21 = (var9 ? 3.5F : 1.5F) / 16.0;
        boolean var23 = TripwireBlock.method_500(this.world, var2, var3, var4, var7, 1);
        boolean var24 = TripwireBlock.method_500(this.world, var2, var3, var4, var7, 3);
        boolean var25 = TripwireBlock.method_500(this.world, var2, var3, var4, var7, 2);
        boolean var26 = TripwireBlock.method_500(this.world, var2, var3, var4, var7, 0);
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

    public boolean renderFire(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = var1.method_395(0);
        if (this.field_2049 >= 0) {
            var6 = this.field_2049;
        }

        var5.color(1.0F, 1.0F, 1.0F);
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        int var7 = (var6 & 15) << 4;
        int var8 = var6 & 240;
        double var9 = var7 / 256.0F;
        double var11 = (var7 + 15.99F) / 256.0F;
        double var13 = var8 / 256.0F;
        double var15 = (var8 + 15.99F) / 256.0F;
        float var17 = 1.4F;
        if (!this.world.isTopSolid(var2, var3 - 1, var4) && !Block.FIRE.method_317(this.world, var2, var3 - 1, var4)) {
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

            if (Block.FIRE.method_317(this.world, var2 - 1, var3, var4)) {
                var5.vertex(var2 + var59, var3 + var17 + var19, var4 + 1, var11, var13);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1, var11, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + var59, var3 + var17 + var19, var4 + 0, var9, var13);
                var5.vertex(var2 + var59, var3 + var17 + var19, var4 + 0, var9, var13);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1, var11, var15);
                var5.vertex(var2 + var59, var3 + var17 + var19, var4 + 1, var11, var13);
            }

            if (Block.FIRE.method_317(this.world, var2 + 1, var3, var4)) {
                var5.vertex(var2 + 1 - var59, var3 + var17 + var19, var4 + 0, var9, var13);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 1, var11, var15);
                var5.vertex(var2 + 1 - var59, var3 + var17 + var19, var4 + 1, var11, var13);
                var5.vertex(var2 + 1 - var59, var3 + var17 + var19, var4 + 1, var11, var13);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 1, var11, var15);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 1 - var59, var3 + var17 + var19, var4 + 0, var9, var13);
            }

            if (Block.FIRE.method_317(this.world, var2, var3, var4 - 1)) {
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + var59, var11, var13);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var11, var15);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + var59, var9, var13);
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + var59, var9, var13);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var11, var15);
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + var59, var11, var13);
            }

            if (Block.FIRE.method_317(this.world, var2, var3, var4 + 1)) {
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + 1 - var59, var9, var13);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 1 - 0, var9, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1 - 0, var11, var15);
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + 1 - var59, var11, var13);
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + 1 - var59, var11, var13);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1 - 0, var11, var15);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 1 - 0, var9, var15);
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + 1 - var59, var9, var13);
            }

            if (Block.FIRE.method_317(this.world, var2, var3 + 1, var4)) {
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

    public boolean renderRedstone(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = this.world.getBlockData(var2, var3, var4);
        int var7 = var1.method_396(1, var6);
        if (this.field_2049 >= 0) {
            var7 = this.field_2049;
        }

        var5.setLight(var1.getLight(this.world, var2, var3, var4));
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
        boolean var29 = RedstoneWireBlock.method_373(this.world, var2 - 1, var3, var4, 1)
            || !this.world.isBlockSolid(var2 - 1, var3, var4) && RedstoneWireBlock.method_373(this.world, var2 - 1, var3 - 1, var4, -1);
        boolean var30 = RedstoneWireBlock.method_373(this.world, var2 + 1, var3, var4, 3)
            || !this.world.isBlockSolid(var2 + 1, var3, var4) && RedstoneWireBlock.method_373(this.world, var2 + 1, var3 - 1, var4, -1);
        boolean var31 = RedstoneWireBlock.method_373(this.world, var2, var3, var4 - 1, 2)
            || !this.world.isBlockSolid(var2, var3, var4 - 1) && RedstoneWireBlock.method_373(this.world, var2, var3 - 1, var4 - 1, -1);
        boolean var32 = RedstoneWireBlock.method_373(this.world, var2, var3, var4 + 1, 0)
            || !this.world.isBlockSolid(var2, var3, var4 + 1) && RedstoneWireBlock.method_373(this.world, var2, var3 - 1, var4 + 1, -1);
        if (!this.world.isBlockSolid(var2, var3 + 1, var4)) {
            if (this.world.isBlockSolid(var2 - 1, var3, var4) && RedstoneWireBlock.method_373(this.world, var2 - 1, var3 + 1, var4, -1)) {
                var29 = true;
            }

            if (this.world.isBlockSolid(var2 + 1, var3, var4) && RedstoneWireBlock.method_373(this.world, var2 + 1, var3 + 1, var4, -1)) {
                var30 = true;
            }

            if (this.world.isBlockSolid(var2, var3, var4 - 1) && RedstoneWireBlock.method_373(this.world, var2, var3 + 1, var4 - 1, -1)) {
                var31 = true;
            }

            if (this.world.isBlockSolid(var2, var3, var4 + 1) && RedstoneWireBlock.method_373(this.world, var2, var3 + 1, var4 + 1, -1)) {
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

        if (!this.world.isBlockSolid(var2, var3 + 1, var4)) {
            var15 = (var13 + 16) / 256.0F;
            var17 = (var13 + 16 + 15.99F) / 256.0F;
            var19 = var14 / 256.0F;
            var21 = (var14 + 15.99F) / 256.0F;
            if (this.world.isBlockSolid(var2 - 1, var3, var4) && this.world.getBlock(var2 - 1, var3 + 1, var4) == Block.field_408.id) {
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

            if (this.world.isBlockSolid(var2 + 1, var3, var4) && this.world.getBlock(var2 + 1, var3 + 1, var4) == Block.field_408.id) {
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

            if (this.world.isBlockSolid(var2, var3, var4 - 1) && this.world.getBlock(var2, var3 + 1, var4 - 1) == Block.field_408.id) {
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

            if (this.world.isBlockSolid(var2, var3, var4 + 1) && this.world.getBlock(var2, var3 + 1, var4 + 1) == Block.field_408.id) {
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

    public boolean renderRail(RailBlock var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = this.world.getBlockData(var2, var3, var4);
        int var7 = var1.method_396(0, var6);
        if (this.field_2049 >= 0) {
            var7 = this.field_2049;
        }

        if (var1.method_356()) {
            var6 &= 7;
        }

        var5.setLight(var1.getLight(this.world, var2, var3, var4));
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

    public boolean renderLadder(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = var1.method_395(0);
        if (this.field_2049 >= 0) {
            var6 = this.field_2049;
        }

        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        float var7 = 1.0F;
        var5.color(var7, var7, var7);
        int var22 = (var6 & 15) << 4;
        int var8 = var6 & 240;
        double var9 = var22 / 256.0F;
        double var11 = (var22 + 15.99F) / 256.0F;
        double var13 = var8 / 256.0F;
        double var15 = (var8 + 15.99F) / 256.0F;
        int var17 = this.world.getBlockData(var2, var3, var4);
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

    public boolean renderVines(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = var1.method_395(0);
        if (this.field_2049 >= 0) {
            var6 = this.field_2049;
        }

        float var7 = 1.0F;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        int var8 = var1.getTint(this.world, var2, var3, var4);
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
        int var20 = this.world.getBlockData(var2, var3, var4);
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

        if (this.world.isBlockSolid(var2, var3 + 1, var4)) {
            var5.vertex(var2 + 1, var3 + 1 - var18, var4 + 0, var23, var14);
            var5.vertex(var2 + 1, var3 + 1 - var18, var4 + 1, var23, var16);
            var5.vertex(var2 + 0, var3 + 1 - var18, var4 + 1, var12, var16);
            var5.vertex(var2 + 0, var3 + 1 - var18, var4 + 0, var12, var14);
        }

        return true;
    }

    public boolean renderPane(PaneBlock var1, int var2, int var3, int var4) {
        int var5 = this.world.getMaxBuildHeight();
        Tessellator var6 = Tessellator.INSTANCE;
        var6.setLight(var1.getLight(this.world, var2, var3, var4));
        float var7 = 1.0F;
        int var8 = var1.getTint(this.world, var2, var3, var4);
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
        int var64 = 0;
        int var66 = 0;
        if (this.field_2049 >= 0) {
            var64 = this.field_2049;
            var66 = this.field_2049;
        } else {
            int var68 = this.world.getBlockData(var2, var3, var4);
            var64 = var1.method_396(0, var68);
            var66 = var1.method_391();
        }

        int var69 = (var64 & 15) << 4;
        int var15 = var64 & 240;
        double var16 = var69 / 256.0F;
        double var18 = (var69 + 7.99F) / 256.0F;
        double var20 = (var69 + 15.99F) / 256.0F;
        double var22 = var15 / 256.0F;
        double var24 = (var15 + 15.99F) / 256.0F;
        int var26 = (var66 & 15) << 4;
        int var27 = var66 & 240;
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
        boolean var58 = var1.method_390(this.world.getBlock(var2, var3, var4 - 1));
        boolean var59 = var1.method_390(this.world.getBlock(var2, var3, var4 + 1));
        boolean var60 = var1.method_390(this.world.getBlock(var2 - 1, var3, var4));
        boolean var61 = var1.method_390(this.world.getBlock(var2 + 1, var3, var4));
        boolean var62 = var1.shouldRenderSide(this.world, var2, var3 + 1, var4, 1);
        boolean var63 = var1.shouldRenderSide(this.world, var2, var3 - 1, var4, 0);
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

    public boolean renderCross(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        float var6 = 1.0F;
        int var7 = var1.getTint(this.world, var2, var3, var4);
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

        this.method_1445(var1, this.world.getBlockData(var2, var3, var4), var19, var20, var15, 1.0F);
        return true;
    }

    public boolean renderStem(Block var1, int var2, int var3, int var4) {
        StemBlock var5 = (StemBlock)var1;
        Tessellator var6 = Tessellator.INSTANCE;
        var6.setLight(var5.getLight(this.world, var2, var3, var4));
        float var7 = 1.0F;
        int var8 = var5.getTint(this.world, var2, var3, var4);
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
        var5.onRender(this.world, var2, var3, var4);
        int var15 = var5.method_384(this.world, var2, var3, var4);
        if (var15 < 0) {
            this.method_1446(var5, this.world.getBlockData(var2, var3, var4), this.field_5187, var2, var3 - 0.0625F, var4);
        } else {
            this.method_1446(var5, this.world.getBlockData(var2, var3, var4), 0.5, var2, var3 - 0.0625F, var4);
            this.method_1448(var5, this.world.getBlockData(var2, var3, var4), var15, this.field_5187, var2, var3 - 0.0625F, var4);
        }

        return true;
    }

    public boolean renderCrop(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        this.method_1457(var1, this.world.getBlockData(var2, var3, var4), var2, var3 - 0.0625F, var4);
        return true;
    }

    public void method_1443(Block var1, double var2, double var4, double var6, double var8, double var10) {
        Tessellator var12 = Tessellator.INSTANCE;
        int var13 = var1.method_395(0);
        if (this.field_2049 >= 0) {
            var13 = this.field_2049;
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

    public void method_1445(Block var1, int var2, double var3, double var5, double var7, float var9) {
        Tessellator var10 = Tessellator.INSTANCE;
        int var11 = var1.method_396(0, var2);
        if (this.field_2049 >= 0) {
            var11 = this.field_2049;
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

    public void method_1446(Block var1, int var2, double var3, double var5, double var7, double var9) {
        Tessellator var11 = Tessellator.INSTANCE;
        int var12 = var1.method_396(0, var2);
        if (this.field_2049 >= 0) {
            var12 = this.field_2049;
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

    public boolean renderLilyPad(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = var1.field_439;
        if (this.field_2049 >= 0) {
            var6 = this.field_2049;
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
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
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

    public void method_1448(Block var1, int var2, int var3, double var4, double var6, double var8, double var10) {
        Tessellator var12 = Tessellator.INSTANCE;
        int var13 = var1.method_396(0, var2) + 16;
        if (this.field_2049 >= 0) {
            var13 = this.field_2049;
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

    public void method_1457(Block var1, int var2, double var3, double var5, double var7) {
        Tessellator var9 = Tessellator.INSTANCE;
        int var10 = var1.method_396(0, var2);
        if (this.field_2049 >= 0) {
            var10 = this.field_2049;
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

    public boolean renderFluid(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = var1.getTint(this.world, var2, var3, var4);
        float var7 = (var6 >> 16 & 0xFF) / 255.0F;
        float var8 = (var6 >> 8 & 0xFF) / 255.0F;
        float var9 = (var6 & 0xFF) / 255.0F;
        boolean var10 = var1.shouldRenderSide(this.world, var2, var3 + 1, var4, 1);
        boolean var11 = var1.shouldRenderSide(this.world, var2, var3 - 1, var4, 0);
        boolean[] var12 = new boolean[]{
            var1.shouldRenderSide(this.world, var2, var3, var4 - 1, 2),
            var1.shouldRenderSide(this.world, var2, var3, var4 + 1, 3),
            var1.shouldRenderSide(this.world, var2 - 1, var3, var4, 4),
            var1.shouldRenderSide(this.world, var2 + 1, var3, var4, 5)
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
        int var23 = this.world.getBlockData(var2, var3, var4);
        double var24 = this.getFluidHeight(var2, var3, var4, var22);
        double var26 = this.getFluidHeight(var2, var3, var4 + 1, var22);
        double var28 = this.getFluidHeight(var2 + 1, var3, var4 + 1, var22);
        double var30 = this.getFluidHeight(var2 + 1, var3, var4, var22);
        double var32 = 0.001F;
        if (this.field_2051 || var10) {
            var13 = true;
            int var34 = var1.method_396(1, var23);
            float var35 = (float)AbstractFluidBlock.method_329(this.world, var2, var3, var4, var22);
            if (var35 > -999.0F) {
                var34 = var1.method_396(2, var23);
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
            var5.setLight(var1.getLight(this.world, var2, var3, var4));
            float var46 = 1.0F;
            var5.color(var15 * var46 * var7, var15 * var46 * var8, var15 * var46 * var9);
            var5.vertex(var2 + 0, var3 + var24, var4 + 0, var38 - var44 - var42, var40 - var44 + var42);
            var5.vertex(var2 + 0, var3 + var26, var4 + 1, var38 - var44 + var42, var40 + var44 + var42);
            var5.vertex(var2 + 1, var3 + var28, var4 + 1, var38 + var44 + var42, var40 + var44 - var42);
            var5.vertex(var2 + 1, var3 + var30, var4 + 0, var38 + var44 - var42, var40 - var44 - var42);
        }

        if (this.field_2051 || var11) {
            var5.setLight(var1.getLight(this.world, var2, var3 - 1, var4));
            float var64 = 1.0F;
            var5.color(var14 * var64, var14 * var64, var14 * var64);
            this.method_1444(var1, var2, var3 + var32, var4, var1.method_395(0));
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

            int var69 = var1.method_396(var65 + 2, var23);
            int var39 = (var69 & 15) << 4;
            int var70 = var69 & 240;
            if (this.field_2051 || var12[var65]) {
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
                var5.setLight(var1.getLight(this.world, var66, var67, var68));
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

        this.field_5186 = var18;
        this.field_5187 = var20;
        return var13;
    }

    private float getFluidHeight(int var1, int var2, int var3, Material var4) {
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
                int var12 = this.world.getBlockData(var8, var9, var10);
                if (var12 >= 8 || var12 == 0) {
                    var6 += AbstractFluidBlock.getHeightPercent(var12) * 10.0F;
                    var5 += 10;
                }

                var6 += AbstractFluidBlock.getHeightPercent(var12);
                var5++;
            } else if (!var11.isSolid()) {
                var6++;
                var5++;
            }
        }

        return 1.0F - var6 / var5;
    }

    public void method_1453(Block var1, World var2, int var3, int var4, int var5, int var6) {
        float var7 = 0.5F;
        float var8 = 1.0F;
        float var9 = 0.8F;
        float var10 = 0.6F;
        Tessellator var11 = Tessellator.INSTANCE;
        var11.begin();
        var11.setLight(var1.getLight(var2, var3, var4, var5));
        float var12 = 1.0F;
        float var13 = 1.0F;
        if (var13 < var12) {
            var13 = var12;
        }

        var11.color(var7 * var13, var7 * var13, var7 * var13);
        this.method_1444(var1, -0.5, -0.5, -0.5, var1.method_396(0, var6));
        var13 = 1.0F;
        if (var13 < var12) {
            var13 = var12;
        }

        var11.color(var8 * var13, var8 * var13, var8 * var13);
        this.method_1456(var1, -0.5, -0.5, -0.5, var1.method_396(1, var6));
        var13 = 1.0F;
        if (var13 < var12) {
            var13 = var12;
        }

        var11.color(var9 * var13, var9 * var13, var9 * var13);
        this.method_1461(var1, -0.5, -0.5, -0.5, var1.method_396(2, var6));
        var13 = 1.0F;
        if (var13 < var12) {
            var13 = var12;
        }

        var11.color(var9 * var13, var9 * var13, var9 * var13);
        this.method_1465(var1, -0.5, -0.5, -0.5, var1.method_396(3, var6));
        var13 = 1.0F;
        if (var13 < var12) {
            var13 = var12;
        }

        var11.color(var10 * var13, var10 * var13, var10 * var13);
        this.method_1468(var1, -0.5, -0.5, -0.5, var1.method_396(4, var6));
        var13 = 1.0F;
        if (var13 < var12) {
            var13 = var12;
        }

        var11.color(var10 * var13, var10 * var13, var10 * var13);
        this.method_1470(var1, -0.5, -0.5, -0.5, var1.method_396(5, var6));
        var11.end();
    }

    public boolean renderCube(Block var1, int var2, int var3, int var4) {
        int var5 = var1.getTint(this.world, var2, var3, var4);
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

        return Minecraft.isAmbientOcclusionEnabled() && Block.field_496[var1.id] == 0
            ? this.renderCubeAO(var1, var2, var3, var4, var6, var7, var8)
            : this.renderCubeNoAO(var1, var2, var3, var4, var6, var7, var8);
    }

    public boolean renderPillar(Block var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlockData(var2, var3, var4);
        int var6 = var5 & 12;
        if (var6 == 4) {
            this.field_2052 = 1;
            this.field_2053 = 1;
            this.field_2056 = 1;
            this.field_2057 = 1;
        } else if (var6 == 8) {
            this.field_2054 = 1;
            this.field_2055 = 1;
        }

        boolean var7 = this.renderCube(var1, var2, var3, var4);
        this.field_2054 = 0;
        this.field_2052 = 0;
        this.field_2053 = 0;
        this.field_2055 = 0;
        this.field_2056 = 0;
        this.field_2057 = 0;
        return var7;
    }

    public boolean renderCubeAO(Block var1, int var2, int var3, int var4, float var5, float var6, float var7) {
        this.field_2058 = true;
        boolean var8 = false;
        float var9 = this.field_2059;
        float var10 = this.field_2059;
        float var11 = this.field_2059;
        float var12 = this.field_2059;
        boolean var13 = true;
        boolean var14 = true;
        boolean var15 = true;
        boolean var16 = true;
        boolean var17 = true;
        boolean var18 = true;
        this.field_2059 = var1.method_465(this.world, var2, var3, var4);
        this.field_2060 = var1.method_465(this.world, var2 - 1, var3, var4);
        this.field_2061 = var1.method_465(this.world, var2, var3 - 1, var4);
        this.field_2062 = var1.method_465(this.world, var2, var3, var4 - 1);
        this.field_2063 = var1.method_465(this.world, var2 + 1, var3, var4);
        this.field_2064 = var1.method_465(this.world, var2, var3 + 1, var4);
        this.field_2065 = var1.method_465(this.world, var2, var3, var4 + 1);
        int var19 = var1.getLight(this.world, var2, var3, var4);
        int var20 = var19;
        int var21 = var19;
        int var22 = var19;
        int var23 = var19;
        int var24 = var19;
        int var25 = var19;
        if (this.field_5186 <= 0.0) {
            var21 = var1.getLight(this.world, var2, var3 - 1, var4);
        }

        if (this.field_5187 >= 1.0) {
            var24 = var1.getLight(this.world, var2, var3 + 1, var4);
        }

        if (this.field_5184 <= 0.0) {
            var20 = var1.getLight(this.world, var2 - 1, var3, var4);
        }

        if (this.field_5185 >= 1.0) {
            var23 = var1.getLight(this.world, var2 + 1, var3, var4);
        }

        if (this.field_5188 <= 0.0) {
            var22 = var1.getLight(this.world, var2, var3, var4 - 1);
        }

        if (this.field_5189 >= 1.0) {
            var25 = var1.getLight(this.world, var2, var3, var4 + 1);
        }

        Tessellator var26 = Tessellator.INSTANCE;
        var26.setLight(983055);
        this.field_2009 = Block.field_495[this.world.getBlock(var2 + 1, var3 + 1, var4)];
        this.field_2018 = Block.field_495[this.world.getBlock(var2 + 1, var3 - 1, var4)];
        this.field_2013 = Block.field_495[this.world.getBlock(var2 + 1, var3, var4 + 1)];
        this.field_2015 = Block.field_495[this.world.getBlock(var2 + 1, var3, var4 - 1)];
        this.field_2010 = Block.field_495[this.world.getBlock(var2 - 1, var3 + 1, var4)];
        this.field_2019 = Block.field_495[this.world.getBlock(var2 - 1, var3 - 1, var4)];
        this.field_2012 = Block.field_495[this.world.getBlock(var2 - 1, var3, var4 - 1)];
        this.field_2014 = Block.field_495[this.world.getBlock(var2 - 1, var3, var4 + 1)];
        this.field_2011 = Block.field_495[this.world.getBlock(var2, var3 + 1, var4 + 1)];
        this.field_2008 = Block.field_495[this.world.getBlock(var2, var3 + 1, var4 - 1)];
        this.field_2020 = Block.field_495[this.world.getBlock(var2, var3 - 1, var4 + 1)];
        this.field_2016 = Block.field_495[this.world.getBlock(var2, var3 - 1, var4 - 1)];
        if (var1.field_439 == 3) {
            var18 = false;
            var17 = false;
            var16 = false;
            var15 = false;
            var13 = false;
        }

        if (this.field_2049 >= 0) {
            var18 = false;
            var17 = false;
            var16 = false;
            var15 = false;
            var13 = false;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 - 1, var4, 0)) {
            if (this.field_2033 > 0) {
                if (this.field_5186 <= 0.0) {
                    var3--;
                }

                this.field_1998 = var1.getLight(this.world, var2 - 1, var3, var4);
                this.field_2000 = var1.getLight(this.world, var2, var3, var4 - 1);
                this.field_2001 = var1.getLight(this.world, var2, var3, var4 + 1);
                this.field_2003 = var1.getLight(this.world, var2 + 1, var3, var4);
                this.field_2067 = var1.method_465(this.world, var2 - 1, var3, var4);
                this.field_2069 = var1.method_465(this.world, var2, var3, var4 - 1);
                this.field_2070 = var1.method_465(this.world, var2, var3, var4 + 1);
                this.field_1983 = var1.method_465(this.world, var2 + 1, var3, var4);
                if (!this.field_2016 && !this.field_2019) {
                    this.field_2066 = this.field_2067;
                    this.field_1997 = this.field_1998;
                } else {
                    this.field_2066 = var1.method_465(this.world, var2 - 1, var3, var4 - 1);
                    this.field_1997 = var1.getLight(this.world, var2 - 1, var3, var4 - 1);
                }

                if (!this.field_2020 && !this.field_2019) {
                    this.field_2068 = this.field_2067;
                    this.field_1999 = this.field_1998;
                } else {
                    this.field_2068 = var1.method_465(this.world, var2 - 1, var3, var4 + 1);
                    this.field_1999 = var1.getLight(this.world, var2 - 1, var3, var4 + 1);
                }

                if (!this.field_2016 && !this.field_2018) {
                    this.field_2071 = this.field_1983;
                    this.field_2002 = this.field_2003;
                } else {
                    this.field_2071 = var1.method_465(this.world, var2 + 1, var3, var4 - 1);
                    this.field_2002 = var1.getLight(this.world, var2 + 1, var3, var4 - 1);
                }

                if (!this.field_2020 && !this.field_2018) {
                    this.field_1984 = this.field_1983;
                    this.field_2004 = this.field_2003;
                } else {
                    this.field_1984 = var1.method_465(this.world, var2 + 1, var3, var4 + 1);
                    this.field_2004 = var1.getLight(this.world, var2 + 1, var3, var4 + 1);
                }

                if (this.field_5186 <= 0.0) {
                    var3++;
                }

                var9 = (this.field_2068 + this.field_2067 + this.field_2070 + this.field_2061) / 4.0F;
                var12 = (this.field_2070 + this.field_2061 + this.field_1984 + this.field_1983) / 4.0F;
                var11 = (this.field_2061 + this.field_2069 + this.field_1983 + this.field_2071) / 4.0F;
                var10 = (this.field_2067 + this.field_2066 + this.field_2061 + this.field_2069) / 4.0F;
                this.field_2034 = this.method_1433(this.field_1999, this.field_1998, this.field_2001, var21);
                this.field_2037 = this.method_1433(this.field_2001, this.field_2004, this.field_2003, var21);
                this.field_2036 = this.method_1433(this.field_2000, this.field_2003, this.field_2002, var21);
                this.field_2035 = this.method_1433(this.field_1998, this.field_1997, this.field_2000, var21);
            } else {
                var12 = this.field_2061;
                var11 = this.field_2061;
                var10 = this.field_2061;
                var9 = this.field_2061;
                this.field_2034 = this.field_2035 = this.field_2036 = this.field_2037 = this.field_1998;
            }

            this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = (var13 ? var5 : 1.0F) * 0.5F;
            this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = (var13 ? var6 : 1.0F) * 0.5F;
            this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = (var13 ? var7 : 1.0F) * 0.5F;
            this.field_2038 *= var9;
            this.field_2042 *= var9;
            this.field_2046 *= var9;
            this.field_2039 *= var10;
            this.field_2043 *= var10;
            this.field_2005 *= var10;
            this.field_2040 *= var11;
            this.field_2044 *= var11;
            this.field_2006 *= var11;
            this.field_2041 *= var12;
            this.field_2045 *= var12;
            this.field_2007 *= var12;
            this.method_1444(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 0));
            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 + 1, var4, 1)) {
            if (this.field_2033 > 0) {
                if (this.field_5187 >= 1.0) {
                    var3++;
                }

                this.field_2022 = var1.getLight(this.world, var2 - 1, var3, var4);
                this.field_2026 = var1.getLight(this.world, var2 + 1, var3, var4);
                this.field_2024 = var1.getLight(this.world, var2, var3, var4 - 1);
                this.field_2027 = var1.getLight(this.world, var2, var3, var4 + 1);
                this.field_1986 = var1.method_465(this.world, var2 - 1, var3, var4);
                this.field_1990 = var1.method_465(this.world, var2 + 1, var3, var4);
                this.field_1988 = var1.method_465(this.world, var2, var3, var4 - 1);
                this.field_1991 = var1.method_465(this.world, var2, var3, var4 + 1);
                if (!this.field_2008 && !this.field_2010) {
                    this.field_1985 = this.field_1986;
                    this.field_2021 = this.field_2022;
                } else {
                    this.field_1985 = var1.method_465(this.world, var2 - 1, var3, var4 - 1);
                    this.field_2021 = var1.getLight(this.world, var2 - 1, var3, var4 - 1);
                }

                if (!this.field_2008 && !this.field_2009) {
                    this.field_1989 = this.field_1990;
                    this.field_2025 = this.field_2026;
                } else {
                    this.field_1989 = var1.method_465(this.world, var2 + 1, var3, var4 - 1);
                    this.field_2025 = var1.getLight(this.world, var2 + 1, var3, var4 - 1);
                }

                if (!this.field_2011 && !this.field_2010) {
                    this.field_1987 = this.field_1986;
                    this.field_2023 = this.field_2022;
                } else {
                    this.field_1987 = var1.method_465(this.world, var2 - 1, var3, var4 + 1);
                    this.field_2023 = var1.getLight(this.world, var2 - 1, var3, var4 + 1);
                }

                if (!this.field_2011 && !this.field_2009) {
                    this.field_1992 = this.field_1990;
                    this.field_2028 = this.field_2026;
                } else {
                    this.field_1992 = var1.method_465(this.world, var2 + 1, var3, var4 + 1);
                    this.field_2028 = var1.getLight(this.world, var2 + 1, var3, var4 + 1);
                }

                if (this.field_5187 >= 1.0) {
                    var3--;
                }

                var12 = (this.field_1987 + this.field_1986 + this.field_1991 + this.field_2064) / 4.0F;
                var9 = (this.field_1991 + this.field_2064 + this.field_1992 + this.field_1990) / 4.0F;
                var10 = (this.field_2064 + this.field_1988 + this.field_1990 + this.field_1989) / 4.0F;
                var11 = (this.field_1986 + this.field_1985 + this.field_2064 + this.field_1988) / 4.0F;
                this.field_2037 = this.method_1433(this.field_2023, this.field_2022, this.field_2027, var24);
                this.field_2034 = this.method_1433(this.field_2027, this.field_2028, this.field_2026, var24);
                this.field_2035 = this.method_1433(this.field_2024, this.field_2026, this.field_2025, var24);
                this.field_2036 = this.method_1433(this.field_2022, this.field_2021, this.field_2024, var24);
            } else {
                var12 = this.field_2064;
                var11 = this.field_2064;
                var10 = this.field_2064;
                var9 = this.field_2064;
                this.field_2034 = this.field_2035 = this.field_2036 = this.field_2037 = var24;
            }

            this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = var14 ? var5 : 1.0F;
            this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = var14 ? var6 : 1.0F;
            this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = var14 ? var7 : 1.0F;
            this.field_2038 *= var9;
            this.field_2042 *= var9;
            this.field_2046 *= var9;
            this.field_2039 *= var10;
            this.field_2043 *= var10;
            this.field_2005 *= var10;
            this.field_2040 *= var11;
            this.field_2044 *= var11;
            this.field_2006 *= var11;
            this.field_2041 *= var12;
            this.field_2045 *= var12;
            this.field_2007 *= var12;
            this.method_1456(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 1));
            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 - 1, 2)) {
            if (this.field_2033 > 0) {
                if (this.field_5188 <= 0.0) {
                    var4--;
                }

                this.field_1993 = var1.method_465(this.world, var2 - 1, var3, var4);
                this.field_2069 = var1.method_465(this.world, var2, var3 - 1, var4);
                this.field_1988 = var1.method_465(this.world, var2, var3 + 1, var4);
                this.field_1994 = var1.method_465(this.world, var2 + 1, var3, var4);
                this.field_2029 = var1.getLight(this.world, var2 - 1, var3, var4);
                this.field_2000 = var1.getLight(this.world, var2, var3 - 1, var4);
                this.field_2024 = var1.getLight(this.world, var2, var3 + 1, var4);
                this.field_2030 = var1.getLight(this.world, var2 + 1, var3, var4);
                if (!this.field_2012 && !this.field_2016) {
                    this.field_2066 = this.field_1993;
                    this.field_1997 = this.field_2029;
                } else {
                    this.field_2066 = var1.method_465(this.world, var2 - 1, var3 - 1, var4);
                    this.field_1997 = var1.getLight(this.world, var2 - 1, var3 - 1, var4);
                }

                if (!this.field_2012 && !this.field_2008) {
                    this.field_1985 = this.field_1993;
                    this.field_2021 = this.field_2029;
                } else {
                    this.field_1985 = var1.method_465(this.world, var2 - 1, var3 + 1, var4);
                    this.field_2021 = var1.getLight(this.world, var2 - 1, var3 + 1, var4);
                }

                if (!this.field_2015 && !this.field_2016) {
                    this.field_2071 = this.field_1994;
                    this.field_2002 = this.field_2030;
                } else {
                    this.field_2071 = var1.method_465(this.world, var2 + 1, var3 - 1, var4);
                    this.field_2002 = var1.getLight(this.world, var2 + 1, var3 - 1, var4);
                }

                if (!this.field_2015 && !this.field_2008) {
                    this.field_1989 = this.field_1994;
                    this.field_2025 = this.field_2030;
                } else {
                    this.field_1989 = var1.method_465(this.world, var2 + 1, var3 + 1, var4);
                    this.field_2025 = var1.getLight(this.world, var2 + 1, var3 + 1, var4);
                }

                if (this.field_5188 <= 0.0) {
                    var4++;
                }

                var9 = (this.field_1993 + this.field_1985 + this.field_2062 + this.field_1988) / 4.0F;
                var10 = (this.field_2062 + this.field_1988 + this.field_1994 + this.field_1989) / 4.0F;
                var11 = (this.field_2069 + this.field_2062 + this.field_2071 + this.field_1994) / 4.0F;
                var12 = (this.field_2066 + this.field_1993 + this.field_2069 + this.field_2062) / 4.0F;
                this.field_2034 = this.method_1433(this.field_2029, this.field_2021, this.field_2024, var22);
                this.field_2035 = this.method_1433(this.field_2024, this.field_2030, this.field_2025, var22);
                this.field_2036 = this.method_1433(this.field_2000, this.field_2002, this.field_2030, var22);
                this.field_2037 = this.method_1433(this.field_1997, this.field_2029, this.field_2000, var22);
            } else {
                var12 = this.field_2062;
                var11 = this.field_2062;
                var10 = this.field_2062;
                var9 = this.field_2062;
                this.field_2034 = this.field_2035 = this.field_2036 = this.field_2037 = var22;
            }

            this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = (var15 ? var5 : 1.0F) * 0.8F;
            this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = (var15 ? var6 : 1.0F) * 0.8F;
            this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = (var15 ? var7 : 1.0F) * 0.8F;
            this.field_2038 *= var9;
            this.field_2042 *= var9;
            this.field_2046 *= var9;
            this.field_2039 *= var10;
            this.field_2043 *= var10;
            this.field_2005 *= var10;
            this.field_2040 *= var11;
            this.field_2044 *= var11;
            this.field_2006 *= var11;
            this.field_2041 *= var12;
            this.field_2045 *= var12;
            this.field_2007 *= var12;
            int var27 = var1.method_439(this.world, var2, var3, var4, 2);
            this.method_1461(var1, var2, var3, var4, var27);
            if (field_2047 && var27 == 3 && this.field_2049 < 0) {
                this.field_2038 *= var5;
                this.field_2039 *= var5;
                this.field_2040 *= var5;
                this.field_2041 *= var5;
                this.field_2042 *= var6;
                this.field_2043 *= var6;
                this.field_2044 *= var6;
                this.field_2045 *= var6;
                this.field_2046 *= var7;
                this.field_2005 *= var7;
                this.field_2006 *= var7;
                this.field_2007 *= var7;
                this.method_1461(var1, var2, var3, var4, 38);
            }

            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 + 1, 3)) {
            if (this.field_2033 > 0) {
                if (this.field_5189 >= 1.0) {
                    var4++;
                }

                this.field_1995 = var1.method_465(this.world, var2 - 1, var3, var4);
                this.field_1996 = var1.method_465(this.world, var2 + 1, var3, var4);
                this.field_2070 = var1.method_465(this.world, var2, var3 - 1, var4);
                this.field_1991 = var1.method_465(this.world, var2, var3 + 1, var4);
                this.field_2031 = var1.getLight(this.world, var2 - 1, var3, var4);
                this.field_2032 = var1.getLight(this.world, var2 + 1, var3, var4);
                this.field_2001 = var1.getLight(this.world, var2, var3 - 1, var4);
                this.field_2027 = var1.getLight(this.world, var2, var3 + 1, var4);
                if (!this.field_2014 && !this.field_2020) {
                    this.field_2068 = this.field_1995;
                    this.field_1999 = this.field_2031;
                } else {
                    this.field_2068 = var1.method_465(this.world, var2 - 1, var3 - 1, var4);
                    this.field_1999 = var1.getLight(this.world, var2 - 1, var3 - 1, var4);
                }

                if (!this.field_2014 && !this.field_2011) {
                    this.field_1987 = this.field_1995;
                    this.field_2023 = this.field_2031;
                } else {
                    this.field_1987 = var1.method_465(this.world, var2 - 1, var3 + 1, var4);
                    this.field_2023 = var1.getLight(this.world, var2 - 1, var3 + 1, var4);
                }

                if (!this.field_2013 && !this.field_2020) {
                    this.field_1984 = this.field_1996;
                    this.field_2004 = this.field_2032;
                } else {
                    this.field_1984 = var1.method_465(this.world, var2 + 1, var3 - 1, var4);
                    this.field_2004 = var1.getLight(this.world, var2 + 1, var3 - 1, var4);
                }

                if (!this.field_2013 && !this.field_2011) {
                    this.field_1992 = this.field_1996;
                    this.field_2028 = this.field_2032;
                } else {
                    this.field_1992 = var1.method_465(this.world, var2 + 1, var3 + 1, var4);
                    this.field_2028 = var1.getLight(this.world, var2 + 1, var3 + 1, var4);
                }

                if (this.field_5189 >= 1.0) {
                    var4--;
                }

                var9 = (this.field_1995 + this.field_1987 + this.field_2065 + this.field_1991) / 4.0F;
                var12 = (this.field_2065 + this.field_1991 + this.field_1996 + this.field_1992) / 4.0F;
                var11 = (this.field_2070 + this.field_2065 + this.field_1984 + this.field_1996) / 4.0F;
                var10 = (this.field_2068 + this.field_1995 + this.field_2070 + this.field_2065) / 4.0F;
                this.field_2034 = this.method_1433(this.field_2031, this.field_2023, this.field_2027, var25);
                this.field_2037 = this.method_1433(this.field_2027, this.field_2032, this.field_2028, var25);
                this.field_2036 = this.method_1433(this.field_2001, this.field_2004, this.field_2032, var25);
                this.field_2035 = this.method_1433(this.field_1999, this.field_2031, this.field_2001, var25);
            } else {
                var12 = this.field_2065;
                var11 = this.field_2065;
                var10 = this.field_2065;
                var9 = this.field_2065;
                this.field_2034 = this.field_2035 = this.field_2036 = this.field_2037 = var25;
            }

            this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = (var16 ? var5 : 1.0F) * 0.8F;
            this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = (var16 ? var6 : 1.0F) * 0.8F;
            this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = (var16 ? var7 : 1.0F) * 0.8F;
            this.field_2038 *= var9;
            this.field_2042 *= var9;
            this.field_2046 *= var9;
            this.field_2039 *= var10;
            this.field_2043 *= var10;
            this.field_2005 *= var10;
            this.field_2040 *= var11;
            this.field_2044 *= var11;
            this.field_2006 *= var11;
            this.field_2041 *= var12;
            this.field_2045 *= var12;
            this.field_2007 *= var12;
            int var52 = var1.method_439(this.world, var2, var3, var4, 3);
            this.method_1465(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 3));
            if (field_2047 && var52 == 3 && this.field_2049 < 0) {
                this.field_2038 *= var5;
                this.field_2039 *= var5;
                this.field_2040 *= var5;
                this.field_2041 *= var5;
                this.field_2042 *= var6;
                this.field_2043 *= var6;
                this.field_2044 *= var6;
                this.field_2045 *= var6;
                this.field_2046 *= var7;
                this.field_2005 *= var7;
                this.field_2006 *= var7;
                this.field_2007 *= var7;
                this.method_1465(var1, var2, var3, var4, 38);
            }

            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2 - 1, var3, var4, 4)) {
            if (this.field_2033 > 0) {
                if (this.field_5184 <= 0.0) {
                    var2--;
                }

                this.field_2067 = var1.method_465(this.world, var2, var3 - 1, var4);
                this.field_1993 = var1.method_465(this.world, var2, var3, var4 - 1);
                this.field_1995 = var1.method_465(this.world, var2, var3, var4 + 1);
                this.field_1986 = var1.method_465(this.world, var2, var3 + 1, var4);
                this.field_1998 = var1.getLight(this.world, var2, var3 - 1, var4);
                this.field_2029 = var1.getLight(this.world, var2, var3, var4 - 1);
                this.field_2031 = var1.getLight(this.world, var2, var3, var4 + 1);
                this.field_2022 = var1.getLight(this.world, var2, var3 + 1, var4);
                if (!this.field_2012 && !this.field_2019) {
                    this.field_2066 = this.field_1993;
                    this.field_1997 = this.field_2029;
                } else {
                    this.field_2066 = var1.method_465(this.world, var2, var3 - 1, var4 - 1);
                    this.field_1997 = var1.getLight(this.world, var2, var3 - 1, var4 - 1);
                }

                if (!this.field_2014 && !this.field_2019) {
                    this.field_2068 = this.field_1995;
                    this.field_1999 = this.field_2031;
                } else {
                    this.field_2068 = var1.method_465(this.world, var2, var3 - 1, var4 + 1);
                    this.field_1999 = var1.getLight(this.world, var2, var3 - 1, var4 + 1);
                }

                if (!this.field_2012 && !this.field_2010) {
                    this.field_1985 = this.field_1993;
                    this.field_2021 = this.field_2029;
                } else {
                    this.field_1985 = var1.method_465(this.world, var2, var3 + 1, var4 - 1);
                    this.field_2021 = var1.getLight(this.world, var2, var3 + 1, var4 - 1);
                }

                if (!this.field_2014 && !this.field_2010) {
                    this.field_1987 = this.field_1995;
                    this.field_2023 = this.field_2031;
                } else {
                    this.field_1987 = var1.method_465(this.world, var2, var3 + 1, var4 + 1);
                    this.field_2023 = var1.getLight(this.world, var2, var3 + 1, var4 + 1);
                }

                if (this.field_5184 <= 0.0) {
                    var2++;
                }

                var12 = (this.field_2067 + this.field_2068 + this.field_2060 + this.field_1995) / 4.0F;
                var9 = (this.field_2060 + this.field_1995 + this.field_1986 + this.field_1987) / 4.0F;
                var10 = (this.field_1993 + this.field_2060 + this.field_1985 + this.field_1986) / 4.0F;
                var11 = (this.field_2066 + this.field_2067 + this.field_1993 + this.field_2060) / 4.0F;
                this.field_2037 = this.method_1433(this.field_1998, this.field_1999, this.field_2031, var20);
                this.field_2034 = this.method_1433(this.field_2031, this.field_2022, this.field_2023, var20);
                this.field_2035 = this.method_1433(this.field_2029, this.field_2021, this.field_2022, var20);
                this.field_2036 = this.method_1433(this.field_1997, this.field_1998, this.field_2029, var20);
            } else {
                var12 = this.field_2060;
                var11 = this.field_2060;
                var10 = this.field_2060;
                var9 = this.field_2060;
                this.field_2034 = this.field_2035 = this.field_2036 = this.field_2037 = var20;
            }

            this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = (var17 ? var5 : 1.0F) * 0.6F;
            this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = (var17 ? var6 : 1.0F) * 0.6F;
            this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = (var17 ? var7 : 1.0F) * 0.6F;
            this.field_2038 *= var9;
            this.field_2042 *= var9;
            this.field_2046 *= var9;
            this.field_2039 *= var10;
            this.field_2043 *= var10;
            this.field_2005 *= var10;
            this.field_2040 *= var11;
            this.field_2044 *= var11;
            this.field_2006 *= var11;
            this.field_2041 *= var12;
            this.field_2045 *= var12;
            this.field_2007 *= var12;
            int var53 = var1.method_439(this.world, var2, var3, var4, 4);
            this.method_1468(var1, var2, var3, var4, var53);
            if (field_2047 && var53 == 3 && this.field_2049 < 0) {
                this.field_2038 *= var5;
                this.field_2039 *= var5;
                this.field_2040 *= var5;
                this.field_2041 *= var5;
                this.field_2042 *= var6;
                this.field_2043 *= var6;
                this.field_2044 *= var6;
                this.field_2045 *= var6;
                this.field_2046 *= var7;
                this.field_2005 *= var7;
                this.field_2006 *= var7;
                this.field_2007 *= var7;
                this.method_1468(var1, var2, var3, var4, 38);
            }

            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2 + 1, var3, var4, 5)) {
            if (this.field_2033 > 0) {
                if (this.field_5185 >= 1.0) {
                    var2++;
                }

                this.field_1983 = var1.method_465(this.world, var2, var3 - 1, var4);
                this.field_1994 = var1.method_465(this.world, var2, var3, var4 - 1);
                this.field_1996 = var1.method_465(this.world, var2, var3, var4 + 1);
                this.field_1990 = var1.method_465(this.world, var2, var3 + 1, var4);
                this.field_2003 = var1.getLight(this.world, var2, var3 - 1, var4);
                this.field_2030 = var1.getLight(this.world, var2, var3, var4 - 1);
                this.field_2032 = var1.getLight(this.world, var2, var3, var4 + 1);
                this.field_2026 = var1.getLight(this.world, var2, var3 + 1, var4);
                if (!this.field_2018 && !this.field_2015) {
                    this.field_2071 = this.field_1994;
                    this.field_2002 = this.field_2030;
                } else {
                    this.field_2071 = var1.method_465(this.world, var2, var3 - 1, var4 - 1);
                    this.field_2002 = var1.getLight(this.world, var2, var3 - 1, var4 - 1);
                }

                if (!this.field_2018 && !this.field_2013) {
                    this.field_1984 = this.field_1996;
                    this.field_2004 = this.field_2032;
                } else {
                    this.field_1984 = var1.method_465(this.world, var2, var3 - 1, var4 + 1);
                    this.field_2004 = var1.getLight(this.world, var2, var3 - 1, var4 + 1);
                }

                if (!this.field_2009 && !this.field_2015) {
                    this.field_1989 = this.field_1994;
                    this.field_2025 = this.field_2030;
                } else {
                    this.field_1989 = var1.method_465(this.world, var2, var3 + 1, var4 - 1);
                    this.field_2025 = var1.getLight(this.world, var2, var3 + 1, var4 - 1);
                }

                if (!this.field_2009 && !this.field_2013) {
                    this.field_1992 = this.field_1996;
                    this.field_2028 = this.field_2032;
                } else {
                    this.field_1992 = var1.method_465(this.world, var2, var3 + 1, var4 + 1);
                    this.field_2028 = var1.getLight(this.world, var2, var3 + 1, var4 + 1);
                }

                if (this.field_5185 >= 1.0) {
                    var2--;
                }

                var9 = (this.field_1983 + this.field_1984 + this.field_2063 + this.field_1996) / 4.0F;
                var12 = (this.field_2063 + this.field_1996 + this.field_1990 + this.field_1992) / 4.0F;
                var11 = (this.field_1994 + this.field_2063 + this.field_1989 + this.field_1990) / 4.0F;
                var10 = (this.field_2071 + this.field_1983 + this.field_1994 + this.field_2063) / 4.0F;
                this.field_2034 = this.method_1433(this.field_2003, this.field_2004, this.field_2032, var23);
                this.field_2037 = this.method_1433(this.field_2032, this.field_2026, this.field_2028, var23);
                this.field_2036 = this.method_1433(this.field_2030, this.field_2025, this.field_2026, var23);
                this.field_2035 = this.method_1433(this.field_2002, this.field_2003, this.field_2030, var23);
            } else {
                var12 = this.field_2063;
                var11 = this.field_2063;
                var10 = this.field_2063;
                var9 = this.field_2063;
                this.field_2034 = this.field_2035 = this.field_2036 = this.field_2037 = var23;
            }

            this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = (var18 ? var5 : 1.0F) * 0.6F;
            this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = (var18 ? var6 : 1.0F) * 0.6F;
            this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = (var18 ? var7 : 1.0F) * 0.6F;
            this.field_2038 *= var9;
            this.field_2042 *= var9;
            this.field_2046 *= var9;
            this.field_2039 *= var10;
            this.field_2043 *= var10;
            this.field_2005 *= var10;
            this.field_2040 *= var11;
            this.field_2044 *= var11;
            this.field_2006 *= var11;
            this.field_2041 *= var12;
            this.field_2045 *= var12;
            this.field_2007 *= var12;
            int var54 = var1.method_439(this.world, var2, var3, var4, 5);
            this.method_1470(var1, var2, var3, var4, var54);
            if (field_2047 && var54 == 3 && this.field_2049 < 0) {
                this.field_2038 *= var5;
                this.field_2039 *= var5;
                this.field_2040 *= var5;
                this.field_2041 *= var5;
                this.field_2042 *= var6;
                this.field_2043 *= var6;
                this.field_2044 *= var6;
                this.field_2045 *= var6;
                this.field_2046 *= var7;
                this.field_2005 *= var7;
                this.field_2006 *= var7;
                this.field_2007 *= var7;
                this.method_1470(var1, var2, var3, var4, 38);
            }

            var8 = true;
        }

        this.field_2058 = false;
        return var8;
    }

    private int method_1433(int var1, int var2, int var3, int var4) {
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

    public boolean renderCubeNoAO(Block var1, int var2, int var3, int var4, float var5, float var6, float var7) {
        this.field_2058 = false;
        Tessellator var8 = Tessellator.INSTANCE;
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
        if (var1 != Block.GRASS_BLOCK) {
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

        int var26 = var1.getLight(this.world, var2, var3, var4);
        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 - 1, var4, 0)) {
            var8.setLight(this.field_5186 > 0.0 ? var26 : var1.getLight(this.world, var2, var3 - 1, var4));
            var8.color(var17, var20, var23);
            this.method_1444(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 0));
            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 + 1, var4, 1)) {
            var8.setLight(this.field_5187 < 1.0 ? var26 : var1.getLight(this.world, var2, var3 + 1, var4));
            var8.color(var14, var15, var16);
            this.method_1456(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 1));
            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 - 1, 2)) {
            var8.setLight(this.field_5188 > 0.0 ? var26 : var1.getLight(this.world, var2, var3, var4 - 1));
            var8.color(var18, var21, var24);
            int var28 = var1.method_439(this.world, var2, var3, var4, 2);
            this.method_1461(var1, var2, var3, var4, var28);
            if (field_2047 && var28 == 3 && this.field_2049 < 0) {
                var8.color(var18 * var5, var21 * var6, var24 * var7);
                this.method_1461(var1, var2, var3, var4, 38);
            }

            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 + 1, 3)) {
            var8.setLight(this.field_5189 < 1.0 ? var26 : var1.getLight(this.world, var2, var3, var4 + 1));
            var8.color(var18, var21, var24);
            int var29 = var1.method_439(this.world, var2, var3, var4, 3);
            this.method_1465(var1, var2, var3, var4, var29);
            if (field_2047 && var29 == 3 && this.field_2049 < 0) {
                var8.color(var18 * var5, var21 * var6, var24 * var7);
                this.method_1465(var1, var2, var3, var4, 38);
            }

            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2 - 1, var3, var4, 4)) {
            var8.setLight(this.field_5184 > 0.0 ? var26 : var1.getLight(this.world, var2 - 1, var3, var4));
            var8.color(var19, var22, var25);
            int var30 = var1.method_439(this.world, var2, var3, var4, 4);
            this.method_1468(var1, var2, var3, var4, var30);
            if (field_2047 && var30 == 3 && this.field_2049 < 0) {
                var8.color(var19 * var5, var22 * var6, var25 * var7);
                this.method_1468(var1, var2, var3, var4, 38);
            }

            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2 + 1, var3, var4, 5)) {
            var8.setLight(this.field_5185 < 1.0 ? var26 : var1.getLight(this.world, var2 + 1, var3, var4));
            var8.color(var19, var22, var25);
            int var31 = var1.method_439(this.world, var2, var3, var4, 5);
            this.method_1470(var1, var2, var3, var4, var31);
            if (field_2047 && var31 == 3 && this.field_2049 < 0) {
                var8.color(var19 * var5, var22 * var6, var25 * var7);
                this.method_1470(var1, var2, var3, var4, 38);
            }

            var9 = true;
        }

        return var9;
    }

    private boolean renderCocoa(CocoaBlock var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        int var6 = this.world.getBlockData(var2, var3, var4);
        int var7 = var1.method_395(1);
        int var8 = FacingBlock.getRotation(var6);
        int var9 = CocoaBlock.method_292(var6);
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

    private boolean method_4317(BeaconBlock var1, int var2, int var3, int var4) {
        float var5 = 0.1875F;
        this.method_4312(Block.OBSIDIAN.field_439);
        this.method_4311(0.125, 0.00625F, 0.125, 0.875, var5, 0.875);
        this.renderCube(var1, var2, var3, var4);
        this.method_4312(Block.GLASS_BLOCK.field_439);
        this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.renderCube(var1, var2, var3, var4);
        this.method_4312(41);
        this.method_4311(0.1875, var5, 0.1875, 0.8125, 0.875, 0.8125);
        this.renderCube(var1, var2, var3, var4);
        this.method_1431();
        return true;
    }

    public boolean renderCactus(Block var1, int var2, int var3, int var4) {
        int var5 = var1.getTint(this.world, var2, var3, var4);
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

        return this.renderCactusInternal(var1, var2, var3, var4, var6, var7, var8);
    }

    public boolean renderCactusInternal(Block var1, int var2, int var3, int var4, float var5, float var6, float var7) {
        Tessellator var8 = Tessellator.INSTANCE;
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
        int var28 = var1.getLight(this.world, var2, var3, var4);
        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 - 1, var4, 0)) {
            var8.setLight(this.field_5186 > 0.0 ? var28 : var1.getLight(this.world, var2, var3 - 1, var4));
            var8.color(var14, var18, var22);
            this.method_1444(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 0));
            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 + 1, var4, 1)) {
            var8.setLight(this.field_5187 < 1.0 ? var28 : var1.getLight(this.world, var2, var3 + 1, var4));
            var8.color(var15, var19, var23);
            this.method_1456(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 1));
            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 - 1, 2)) {
            var8.setLight(this.field_5188 > 0.0 ? var28 : var1.getLight(this.world, var2, var3, var4 - 1));
            var8.color(var16, var20, var24);
            var8.addOffset(0.0F, 0.0F, var26);
            this.method_1461(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 2));
            var8.addOffset(0.0F, 0.0F, -var26);
            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 + 1, 3)) {
            var8.setLight(this.field_5189 < 1.0 ? var28 : var1.getLight(this.world, var2, var3, var4 + 1));
            var8.color(var16, var20, var24);
            var8.addOffset(0.0F, 0.0F, -var26);
            this.method_1465(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 3));
            var8.addOffset(0.0F, 0.0F, var26);
            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2 - 1, var3, var4, 4)) {
            var8.setLight(this.field_5184 > 0.0 ? var28 : var1.getLight(this.world, var2 - 1, var3, var4));
            var8.color(var17, var21, var25);
            var8.addOffset(var26, 0.0F, 0.0F);
            this.method_1468(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 4));
            var8.addOffset(-var26, 0.0F, 0.0F);
            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2 + 1, var3, var4, 5)) {
            var8.setLight(this.field_5185 < 1.0 ? var28 : var1.getLight(this.world, var2 + 1, var3, var4));
            var8.color(var17, var21, var25);
            var8.addOffset(-var26, 0.0F, 0.0F);
            this.method_1470(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 5));
            var8.addOffset(var26, 0.0F, 0.0F);
            var9 = true;
        }

        return var9;
    }

    public boolean renderFence(FenceBlock var1, int var2, int var3, int var4) {
        boolean var5 = false;
        float var6 = 0.375F;
        float var7 = 0.625F;
        this.method_4311(var6, 0.0, var6, var7, 1.0, var7);
        this.renderCube(var1, var2, var3, var4);
        var5 = true;
        boolean var8 = false;
        boolean var9 = false;
        if (var1.method_314(this.world, var2 - 1, var3, var4) || var1.method_314(this.world, var2 + 1, var3, var4)) {
            var8 = true;
        }

        if (var1.method_314(this.world, var2, var3, var4 - 1) || var1.method_314(this.world, var2, var3, var4 + 1)) {
            var9 = true;
        }

        boolean var10 = var1.method_314(this.world, var2 - 1, var3, var4);
        boolean var11 = var1.method_314(this.world, var2 + 1, var3, var4);
        boolean var12 = var1.method_314(this.world, var2, var3, var4 - 1);
        boolean var13 = var1.method_314(this.world, var2, var3, var4 + 1);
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
            this.method_4311(var16, var14, var6, var17, var15, var7);
            this.renderCube(var1, var2, var3, var4);
            var5 = true;
        }

        if (var9) {
            this.method_4311(var6, var14, var18, var7, var15, var19);
            this.renderCube(var1, var2, var3, var4);
            var5 = true;
        }

        var14 = 0.375F;
        var15 = 0.5625F;
        if (var8) {
            this.method_4311(var16, var14, var6, var17, var15, var7);
            this.renderCube(var1, var2, var3, var4);
            var5 = true;
        }

        if (var9) {
            this.method_4311(var6, var14, var18, var7, var15, var19);
            this.renderCube(var1, var2, var3, var4);
            var5 = true;
        }

        var1.onRender(this.world, var2, var3, var4);
        return var5;
    }

    public boolean method_4321(WallBlock var1, int var2, int var3, int var4) {
        boolean var5 = var1.method_4195(this.world, var2 - 1, var3, var4);
        boolean var6 = var1.method_4195(this.world, var2 + 1, var3, var4);
        boolean var7 = var1.method_4195(this.world, var2, var3, var4 - 1);
        boolean var8 = var1.method_4195(this.world, var2, var3, var4 + 1);
        boolean var9 = var7 && var8 && !var5 && !var6;
        boolean var10 = !var7 && !var8 && var5 && var6;
        boolean var11 = this.world.isAir(var2, var3 + 1, var4);
        if ((var9 || var10) && var11) {
            if (var9) {
                this.method_4311(0.3125, 0.0, 0.0, 0.6875, 0.8125, 1.0);
                this.renderCube(var1, var2, var3, var4);
            } else {
                this.method_4311(0.0, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                this.renderCube(var1, var2, var3, var4);
            }
        } else {
            this.method_4311(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);
            this.renderCube(var1, var2, var3, var4);
            if (var5) {
                this.method_4311(0.0, 0.0, 0.3125, 0.25, 0.8125, 0.6875);
                this.renderCube(var1, var2, var3, var4);
            }

            if (var6) {
                this.method_4311(0.75, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                this.renderCube(var1, var2, var3, var4);
            }

            if (var7) {
                this.method_4311(0.3125, 0.0, 0.0, 0.6875, 0.8125, 0.25);
                this.renderCube(var1, var2, var3, var4);
            }

            if (var8) {
                this.method_4311(0.3125, 0.0, 0.75, 0.6875, 0.8125, 1.0);
                this.renderCube(var1, var2, var3, var4);
            }
        }

        var1.onRender(this.world, var2, var3, var4);
        return true;
    }

    public boolean renderDragonEgg(DragonEggBlock var1, int var2, int var3, int var4) {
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
            this.method_4311(0.5F - var10, var12, 0.5F - var10, 0.5F + var10, var11, 0.5F + var10);
            this.renderCube(var1, var2, var3, var4);
        }

        var5 = true;
        this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return var5;
    }

    public boolean renderFenceGate(FenceGateBlock var1, int var2, int var3, int var4) {
        boolean var5 = true;
        int var6 = this.world.getBlockData(var2, var3, var4);
        boolean var7 = FenceGateBlock.method_312(var6);
        int var8 = FacingBlock.getRotation(var6);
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

        this.field_2051 = true;
        if (var8 != 3 && var8 != 1) {
            float var19 = 0.0F;
            float var26 = 0.125F;
            float var34 = 0.4375F;
            float var41 = 0.5625F;
            this.method_4311(var19, var13, var34, var26, var14, var41);
            this.renderCube(var1, var2, var3, var4);
            var19 = 0.875F;
            var26 = 1.0F;
            this.method_4311(var19, var13, var34, var26, var14, var41);
            this.renderCube(var1, var2, var3, var4);
        } else {
            this.field_2056 = 1;
            float var15 = 0.4375F;
            float var16 = 0.5625F;
            float var17 = 0.0F;
            float var18 = 0.125F;
            this.method_4311(var15, var13, var17, var16, var14, var18);
            this.renderCube(var1, var2, var3, var4);
            var17 = 0.875F;
            var18 = 1.0F;
            this.method_4311(var15, var13, var17, var16, var14, var18);
            this.renderCube(var1, var2, var3, var4);
            this.field_2056 = 0;
        }

        if (var7) {
            if (var8 == 2 || var8 == 0) {
                this.field_2056 = 1;
            }

            if (var8 == 3) {
                this.method_4311(0.8125, var9, 0.0, 0.9375, var12, 0.125);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.8125, var9, 0.875, 0.9375, var12, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.5625, var9, 0.0, 0.8125, var10, 0.125);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.5625, var9, 0.875, 0.8125, var10, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.5625, var11, 0.0, 0.8125, var12, 0.125);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.5625, var11, 0.875, 0.8125, var12, 1.0);
                this.renderCube(var1, var2, var3, var4);
            } else if (var8 == 1) {
                this.method_4311(0.0625, var9, 0.0, 0.1875, var12, 0.125);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.0625, var9, 0.875, 0.1875, var12, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.1875, var9, 0.0, 0.4375, var10, 0.125);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.1875, var9, 0.875, 0.4375, var10, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.1875, var11, 0.0, 0.4375, var12, 0.125);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.1875, var11, 0.875, 0.4375, var12, 1.0);
                this.renderCube(var1, var2, var3, var4);
            } else if (var8 == 0) {
                this.method_4311(0.0, var9, 0.8125, 0.125, var12, 0.9375);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.875, var9, 0.8125, 1.0, var12, 0.9375);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.0, var9, 0.5625, 0.125, var10, 0.8125);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.875, var9, 0.5625, 1.0, var10, 0.8125);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.0, var11, 0.5625, 0.125, var12, 0.8125);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.875, var11, 0.5625, 1.0, var12, 0.8125);
                this.renderCube(var1, var2, var3, var4);
            } else if (var8 == 2) {
                this.method_4311(0.0, var9, 0.0625, 0.125, var12, 0.1875);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.875, var9, 0.0625, 1.0, var12, 0.1875);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.0, var9, 0.1875, 0.125, var10, 0.4375);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.875, var9, 0.1875, 1.0, var10, 0.4375);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.0, var11, 0.1875, 0.125, var12, 0.4375);
                this.renderCube(var1, var2, var3, var4);
                this.method_4311(0.875, var11, 0.1875, 1.0, var12, 0.4375);
                this.renderCube(var1, var2, var3, var4);
            }
        } else if (var8 != 3 && var8 != 1) {
            float var22 = 0.375F;
            float var29 = 0.5F;
            float var39 = 0.4375F;
            float var46 = 0.5625F;
            this.method_4311(var22, var9, var39, var29, var12, var46);
            this.renderCube(var1, var2, var3, var4);
            var22 = 0.5F;
            var29 = 0.625F;
            this.method_4311(var22, var9, var39, var29, var12, var46);
            this.renderCube(var1, var2, var3, var4);
            var22 = 0.625F;
            var29 = 0.875F;
            this.method_4311(var22, var9, var39, var29, var10, var46);
            this.renderCube(var1, var2, var3, var4);
            this.method_4311(var22, var11, var39, var29, var12, var46);
            this.renderCube(var1, var2, var3, var4);
            var22 = 0.125F;
            var29 = 0.375F;
            this.method_4311(var22, var9, var39, var29, var10, var46);
            this.renderCube(var1, var2, var3, var4);
            this.method_4311(var22, var11, var39, var29, var12, var46);
            this.renderCube(var1, var2, var3, var4);
        } else {
            this.field_2056 = 1;
            float var21 = 0.4375F;
            float var28 = 0.5625F;
            float var35 = 0.375F;
            float var42 = 0.5F;
            this.method_4311(var21, var9, var35, var28, var12, var42);
            this.renderCube(var1, var2, var3, var4);
            var35 = 0.5F;
            var42 = 0.625F;
            this.method_4311(var21, var9, var35, var28, var12, var42);
            this.renderCube(var1, var2, var3, var4);
            var35 = 0.625F;
            var42 = 0.875F;
            this.method_4311(var21, var9, var35, var28, var10, var42);
            this.renderCube(var1, var2, var3, var4);
            this.method_4311(var21, var11, var35, var28, var12, var42);
            this.renderCube(var1, var2, var3, var4);
            var35 = 0.125F;
            var42 = 0.375F;
            this.method_4311(var21, var9, var35, var28, var10, var42);
            this.renderCube(var1, var2, var3, var4);
            this.method_4311(var21, var11, var35, var28, var12, var42);
            this.renderCube(var1, var2, var3, var4);
        }

        this.field_2051 = false;
        this.field_2056 = 0;
        this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return var5;
    }

    public boolean method_4319(StairsBlock var1, int var2, int var3, int var4) {
        var1.method_4178(this.world, var2, var3, var4);
        this.method_4320(var1);
        this.renderCube(var1, var2, var3, var4);
        boolean var5 = var1.method_4181(this.world, var2, var3, var4);
        this.method_4320(var1);
        this.renderCube(var1, var2, var3, var4);
        if (var5 && var1.method_4182(this.world, var2, var3, var4)) {
            this.method_4320(var1);
            this.renderCube(var1, var2, var3, var4);
        }

        return true;
    }

    public boolean renderDoor(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        boolean var6 = false;
        float var7 = 0.5F;
        float var8 = 1.0F;
        float var9 = 0.8F;
        float var10 = 0.6F;
        int var11 = var1.getLight(this.world, var2, var3, var4);
        var5.setLight(this.field_5186 > 0.0 ? var11 : var1.getLight(this.world, var2, var3 - 1, var4));
        var5.color(var7, var7, var7);
        this.method_1444(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 0));
        var6 = true;
        var5.setLight(this.field_5187 < 1.0 ? var11 : var1.getLight(this.world, var2, var3 + 1, var4));
        var5.color(var8, var8, var8);
        this.method_1456(var1, var2, var3, var4, var1.method_439(this.world, var2, var3, var4, 1));
        var6 = true;
        var5.setLight(this.field_5188 > 0.0 ? var11 : var1.getLight(this.world, var2, var3, var4 - 1));
        var5.color(var9, var9, var9);
        int var13 = var1.method_439(this.world, var2, var3, var4, 2);
        if (var13 < 0) {
            this.field_2050 = true;
            var13 = -var13;
        }

        this.method_1461(var1, var2, var3, var4, var13);
        var6 = true;
        this.field_2050 = false;
        var5.setLight(this.field_5189 < 1.0 ? var11 : var1.getLight(this.world, var2, var3, var4 + 1));
        var5.color(var9, var9, var9);
        var13 = var1.method_439(this.world, var2, var3, var4, 3);
        if (var13 < 0) {
            this.field_2050 = true;
            var13 = -var13;
        }

        this.method_1465(var1, var2, var3, var4, var13);
        var6 = true;
        this.field_2050 = false;
        var5.setLight(this.field_5184 > 0.0 ? var11 : var1.getLight(this.world, var2 - 1, var3, var4));
        var5.color(var10, var10, var10);
        var13 = var1.method_439(this.world, var2, var3, var4, 4);
        if (var13 < 0) {
            this.field_2050 = true;
            var13 = -var13;
        }

        this.method_1468(var1, var2, var3, var4, var13);
        var6 = true;
        this.field_2050 = false;
        var5.setLight(this.field_5185 < 1.0 ? var11 : var1.getLight(this.world, var2 + 1, var3, var4));
        var5.color(var10, var10, var10);
        var13 = var1.method_439(this.world, var2, var3, var4, 5);
        if (var13 < 0) {
            this.field_2050 = true;
            var13 = -var13;
        }

        this.method_1470(var1, var2, var3, var4, var13);
        var6 = true;
        this.field_2050 = false;
        return var6;
    }

    public void method_1444(Block var1, double var2, double var4, double var6, int var8) {
        Tessellator var9 = Tessellator.INSTANCE;
        if (this.field_2049 >= 0) {
            var8 = this.field_2049;
        }

        int var10 = (var8 & 15) << 4;
        int var11 = var8 & 240;
        double var12 = (var10 + this.field_5184 * 16.0) / 256.0;
        double var14 = (var10 + this.field_5185 * 16.0 - 0.01) / 256.0;
        double var16 = (var11 + this.field_5188 * 16.0) / 256.0;
        double var18 = (var11 + this.field_5189 * 16.0 - 0.01) / 256.0;
        if (this.field_5184 < 0.0 || this.field_5185 > 1.0) {
            var12 = (var10 + 0.0F) / 256.0F;
            var14 = (var10 + 15.99F) / 256.0F;
        }

        if (this.field_5188 < 0.0 || this.field_5189 > 1.0) {
            var16 = (var11 + 0.0F) / 256.0F;
            var18 = (var11 + 15.99F) / 256.0F;
        }

        double var20 = var14;
        double var22 = var12;
        double var24 = var16;
        double var26 = var18;
        if (this.field_2057 == 2) {
            var12 = (var10 + this.field_5188 * 16.0) / 256.0;
            var16 = (var11 + 16 - this.field_5185 * 16.0) / 256.0;
            var14 = (var10 + this.field_5189 * 16.0) / 256.0;
            var18 = (var11 + 16 - this.field_5184 * 16.0) / 256.0;
            var24 = var16;
            var26 = var18;
            var20 = var12;
            var22 = var14;
            var16 = var18;
            var18 = var24;
        } else if (this.field_2057 == 1) {
            var12 = (var10 + 16 - this.field_5189 * 16.0) / 256.0;
            var16 = (var11 + this.field_5184 * 16.0) / 256.0;
            var14 = (var10 + 16 - this.field_5188 * 16.0) / 256.0;
            var18 = (var11 + this.field_5185 * 16.0) / 256.0;
            var20 = var14;
            var22 = var12;
            var12 = var20;
            var14 = var22;
            var24 = var18;
            var26 = var16;
        } else if (this.field_2057 == 3) {
            var12 = (var10 + 16 - this.field_5184 * 16.0) / 256.0;
            var14 = (var10 + 16 - this.field_5185 * 16.0 - 0.01) / 256.0;
            var16 = (var11 + 16 - this.field_5188 * 16.0) / 256.0;
            var18 = (var11 + 16 - this.field_5189 * 16.0 - 0.01) / 256.0;
            var20 = var14;
            var22 = var12;
            var24 = var16;
            var26 = var18;
        }

        double var28 = var2 + this.field_5184;
        double var30 = var2 + this.field_5185;
        double var32 = var4 + this.field_5186;
        double var34 = var6 + this.field_5188;
        double var36 = var6 + this.field_5189;
        if (this.field_2058) {
            var9.color(this.field_2038, this.field_2042, this.field_2046);
            var9.setLight(this.field_2034);
            var9.vertex(var28, var32, var36, var22, var26);
            var9.color(this.field_2039, this.field_2043, this.field_2005);
            var9.setLight(this.field_2035);
            var9.vertex(var28, var32, var34, var12, var16);
            var9.color(this.field_2040, this.field_2044, this.field_2006);
            var9.setLight(this.field_2036);
            var9.vertex(var30, var32, var34, var20, var24);
            var9.color(this.field_2041, this.field_2045, this.field_2007);
            var9.setLight(this.field_2037);
            var9.vertex(var30, var32, var36, var14, var18);
        } else {
            var9.vertex(var28, var32, var36, var22, var26);
            var9.vertex(var28, var32, var34, var12, var16);
            var9.vertex(var30, var32, var34, var20, var24);
            var9.vertex(var30, var32, var36, var14, var18);
        }
    }

    public void method_1456(Block var1, double var2, double var4, double var6, int var8) {
        Tessellator var9 = Tessellator.INSTANCE;
        if (this.field_2049 >= 0) {
            var8 = this.field_2049;
        }

        int var10 = (var8 & 15) << 4;
        int var11 = var8 & 240;
        double var12 = (var10 + this.field_5184 * 16.0) / 256.0;
        double var14 = (var10 + this.field_5185 * 16.0 - 0.01) / 256.0;
        double var16 = (var11 + this.field_5188 * 16.0) / 256.0;
        double var18 = (var11 + this.field_5189 * 16.0 - 0.01) / 256.0;
        if (this.field_5184 < 0.0 || this.field_5185 > 1.0) {
            var12 = (var10 + 0.0F) / 256.0F;
            var14 = (var10 + 15.99F) / 256.0F;
        }

        if (this.field_5188 < 0.0 || this.field_5189 > 1.0) {
            var16 = (var11 + 0.0F) / 256.0F;
            var18 = (var11 + 15.99F) / 256.0F;
        }

        double var20 = var14;
        double var22 = var12;
        double var24 = var16;
        double var26 = var18;
        if (this.field_2056 == 1) {
            var12 = (var10 + this.field_5188 * 16.0) / 256.0;
            var16 = (var11 + 16 - this.field_5185 * 16.0) / 256.0;
            var14 = (var10 + this.field_5189 * 16.0) / 256.0;
            var18 = (var11 + 16 - this.field_5184 * 16.0) / 256.0;
            var24 = var16;
            var26 = var18;
            var20 = var12;
            var22 = var14;
            var16 = var18;
            var18 = var24;
        } else if (this.field_2056 == 2) {
            var12 = (var10 + 16 - this.field_5189 * 16.0) / 256.0;
            var16 = (var11 + this.field_5184 * 16.0) / 256.0;
            var14 = (var10 + 16 - this.field_5188 * 16.0) / 256.0;
            var18 = (var11 + this.field_5185 * 16.0) / 256.0;
            var20 = var14;
            var22 = var12;
            var12 = var20;
            var14 = var22;
            var24 = var18;
            var26 = var16;
        } else if (this.field_2056 == 3) {
            var12 = (var10 + 16 - this.field_5184 * 16.0) / 256.0;
            var14 = (var10 + 16 - this.field_5185 * 16.0 - 0.01) / 256.0;
            var16 = (var11 + 16 - this.field_5188 * 16.0) / 256.0;
            var18 = (var11 + 16 - this.field_5189 * 16.0 - 0.01) / 256.0;
            var20 = var14;
            var22 = var12;
            var24 = var16;
            var26 = var18;
        }

        double var28 = var2 + this.field_5184;
        double var30 = var2 + this.field_5185;
        double var32 = var4 + this.field_5187;
        double var34 = var6 + this.field_5188;
        double var36 = var6 + this.field_5189;
        if (this.field_2058) {
            var9.color(this.field_2038, this.field_2042, this.field_2046);
            var9.setLight(this.field_2034);
            var9.vertex(var30, var32, var36, var14, var18);
            var9.color(this.field_2039, this.field_2043, this.field_2005);
            var9.setLight(this.field_2035);
            var9.vertex(var30, var32, var34, var20, var24);
            var9.color(this.field_2040, this.field_2044, this.field_2006);
            var9.setLight(this.field_2036);
            var9.vertex(var28, var32, var34, var12, var16);
            var9.color(this.field_2041, this.field_2045, this.field_2007);
            var9.setLight(this.field_2037);
            var9.vertex(var28, var32, var36, var22, var26);
        } else {
            var9.vertex(var30, var32, var36, var14, var18);
            var9.vertex(var30, var32, var34, var20, var24);
            var9.vertex(var28, var32, var34, var12, var16);
            var9.vertex(var28, var32, var36, var22, var26);
        }
    }

    public void method_1461(Block var1, double var2, double var4, double var6, int var8) {
        Tessellator var9 = Tessellator.INSTANCE;
        if (this.field_2049 >= 0) {
            var8 = this.field_2049;
        }

        int var10 = (var8 & 15) << 4;
        int var11 = var8 & 240;
        double var12 = (var10 + this.field_5184 * 16.0) / 256.0;
        double var14 = (var10 + this.field_5185 * 16.0 - 0.01) / 256.0;
        double var16 = (var11 + 16 - this.field_5187 * 16.0) / 256.0;
        double var18 = (var11 + 16 - this.field_5186 * 16.0 - 0.01) / 256.0;
        if (this.field_2050) {
            double var20 = var12;
            var12 = var14;
            var14 = var20;
        }

        if (this.field_5184 < 0.0 || this.field_5185 > 1.0) {
            var12 = (var10 + 0.0F) / 256.0F;
            var14 = (var10 + 15.99F) / 256.0F;
        }

        if (this.field_5186 < 0.0 || this.field_5187 > 1.0) {
            var16 = (var11 + 0.0F) / 256.0F;
            var18 = (var11 + 15.99F) / 256.0F;
        }

        double var42 = var14;
        double var22 = var12;
        double var24 = var16;
        double var26 = var18;
        if (this.field_2052 == 2) {
            var12 = (var10 + this.field_5186 * 16.0) / 256.0;
            var16 = (var11 + 16 - this.field_5184 * 16.0) / 256.0;
            var14 = (var10 + this.field_5187 * 16.0) / 256.0;
            var18 = (var11 + 16 - this.field_5185 * 16.0) / 256.0;
            var24 = var16;
            var26 = var18;
            var42 = var12;
            var22 = var14;
            var16 = var18;
            var18 = var24;
        } else if (this.field_2052 == 1) {
            var12 = (var10 + 16 - this.field_5187 * 16.0) / 256.0;
            var16 = (var11 + this.field_5185 * 16.0) / 256.0;
            var14 = (var10 + 16 - this.field_5186 * 16.0) / 256.0;
            var18 = (var11 + this.field_5184 * 16.0) / 256.0;
            var42 = var14;
            var22 = var12;
            var12 = var42;
            var14 = var22;
            var24 = var18;
            var26 = var16;
        } else if (this.field_2052 == 3) {
            var12 = (var10 + 16 - this.field_5184 * 16.0) / 256.0;
            var14 = (var10 + 16 - this.field_5185 * 16.0 - 0.01) / 256.0;
            var16 = (var11 + this.field_5187 * 16.0) / 256.0;
            var18 = (var11 + this.field_5186 * 16.0 - 0.01) / 256.0;
            var42 = var14;
            var22 = var12;
            var24 = var16;
            var26 = var18;
        }

        double var28 = var2 + this.field_5184;
        double var30 = var2 + this.field_5185;
        double var32 = var4 + this.field_5186;
        double var34 = var4 + this.field_5187;
        double var36 = var6 + this.field_5188;
        if (this.field_2058) {
            var9.color(this.field_2038, this.field_2042, this.field_2046);
            var9.setLight(this.field_2034);
            var9.vertex(var28, var34, var36, var42, var24);
            var9.color(this.field_2039, this.field_2043, this.field_2005);
            var9.setLight(this.field_2035);
            var9.vertex(var30, var34, var36, var12, var16);
            var9.color(this.field_2040, this.field_2044, this.field_2006);
            var9.setLight(this.field_2036);
            var9.vertex(var30, var32, var36, var22, var26);
            var9.color(this.field_2041, this.field_2045, this.field_2007);
            var9.setLight(this.field_2037);
            var9.vertex(var28, var32, var36, var14, var18);
        } else {
            var9.vertex(var28, var34, var36, var42, var24);
            var9.vertex(var30, var34, var36, var12, var16);
            var9.vertex(var30, var32, var36, var22, var26);
            var9.vertex(var28, var32, var36, var14, var18);
        }
    }

    public void method_1465(Block var1, double var2, double var4, double var6, int var8) {
        Tessellator var9 = Tessellator.INSTANCE;
        if (this.field_2049 >= 0) {
            var8 = this.field_2049;
        }

        int var10 = (var8 & 15) << 4;
        int var11 = var8 & 240;
        double var12 = (var10 + this.field_5184 * 16.0) / 256.0;
        double var14 = (var10 + this.field_5185 * 16.0 - 0.01) / 256.0;
        double var16 = (var11 + 16 - this.field_5187 * 16.0) / 256.0;
        double var18 = (var11 + 16 - this.field_5186 * 16.0 - 0.01) / 256.0;
        if (this.field_2050) {
            double var20 = var12;
            var12 = var14;
            var14 = var20;
        }

        if (this.field_5184 < 0.0 || this.field_5185 > 1.0) {
            var12 = (var10 + 0.0F) / 256.0F;
            var14 = (var10 + 15.99F) / 256.0F;
        }

        if (this.field_5186 < 0.0 || this.field_5187 > 1.0) {
            var16 = (var11 + 0.0F) / 256.0F;
            var18 = (var11 + 15.99F) / 256.0F;
        }

        double var42 = var14;
        double var22 = var12;
        double var24 = var16;
        double var26 = var18;
        if (this.field_2053 == 1) {
            var12 = (var10 + this.field_5186 * 16.0) / 256.0;
            var18 = (var11 + 16 - this.field_5184 * 16.0) / 256.0;
            var14 = (var10 + this.field_5187 * 16.0) / 256.0;
            var16 = (var11 + 16 - this.field_5185 * 16.0) / 256.0;
            var24 = var16;
            var26 = var18;
            var42 = var12;
            var22 = var14;
            var16 = var18;
            var18 = var24;
        } else if (this.field_2053 == 2) {
            var12 = (var10 + 16 - this.field_5187 * 16.0) / 256.0;
            var16 = (var11 + this.field_5184 * 16.0) / 256.0;
            var14 = (var10 + 16 - this.field_5186 * 16.0) / 256.0;
            var18 = (var11 + this.field_5185 * 16.0) / 256.0;
            var42 = var14;
            var22 = var12;
            var12 = var42;
            var14 = var22;
            var24 = var18;
            var26 = var16;
        } else if (this.field_2053 == 3) {
            var12 = (var10 + 16 - this.field_5184 * 16.0) / 256.0;
            var14 = (var10 + 16 - this.field_5185 * 16.0 - 0.01) / 256.0;
            var16 = (var11 + this.field_5187 * 16.0) / 256.0;
            var18 = (var11 + this.field_5186 * 16.0 - 0.01) / 256.0;
            var42 = var14;
            var22 = var12;
            var24 = var16;
            var26 = var18;
        }

        double var28 = var2 + this.field_5184;
        double var30 = var2 + this.field_5185;
        double var32 = var4 + this.field_5186;
        double var34 = var4 + this.field_5187;
        double var36 = var6 + this.field_5189;
        if (this.field_2058) {
            var9.color(this.field_2038, this.field_2042, this.field_2046);
            var9.setLight(this.field_2034);
            var9.vertex(var28, var34, var36, var12, var16);
            var9.color(this.field_2039, this.field_2043, this.field_2005);
            var9.setLight(this.field_2035);
            var9.vertex(var28, var32, var36, var22, var26);
            var9.color(this.field_2040, this.field_2044, this.field_2006);
            var9.setLight(this.field_2036);
            var9.vertex(var30, var32, var36, var14, var18);
            var9.color(this.field_2041, this.field_2045, this.field_2007);
            var9.setLight(this.field_2037);
            var9.vertex(var30, var34, var36, var42, var24);
        } else {
            var9.vertex(var28, var34, var36, var12, var16);
            var9.vertex(var28, var32, var36, var22, var26);
            var9.vertex(var30, var32, var36, var14, var18);
            var9.vertex(var30, var34, var36, var42, var24);
        }
    }

    public void method_1468(Block var1, double var2, double var4, double var6, int var8) {
        Tessellator var9 = Tessellator.INSTANCE;
        if (this.field_2049 >= 0) {
            var8 = this.field_2049;
        }

        int var10 = (var8 & 15) << 4;
        int var11 = var8 & 240;
        double var12 = (var10 + this.field_5188 * 16.0) / 256.0;
        double var14 = (var10 + this.field_5189 * 16.0 - 0.01) / 256.0;
        double var16 = (var11 + 16 - this.field_5187 * 16.0) / 256.0;
        double var18 = (var11 + 16 - this.field_5186 * 16.0 - 0.01) / 256.0;
        if (this.field_2050) {
            double var20 = var12;
            var12 = var14;
            var14 = var20;
        }

        if (this.field_5188 < 0.0 || this.field_5189 > 1.0) {
            var12 = (var10 + 0.0F) / 256.0F;
            var14 = (var10 + 15.99F) / 256.0F;
        }

        if (this.field_5186 < 0.0 || this.field_5187 > 1.0) {
            var16 = (var11 + 0.0F) / 256.0F;
            var18 = (var11 + 15.99F) / 256.0F;
        }

        double var42 = var14;
        double var22 = var12;
        double var24 = var16;
        double var26 = var18;
        if (this.field_2055 == 1) {
            var12 = (var10 + this.field_5186 * 16.0) / 256.0;
            var16 = (var11 + 16 - this.field_5189 * 16.0) / 256.0;
            var14 = (var10 + this.field_5187 * 16.0) / 256.0;
            var18 = (var11 + 16 - this.field_5188 * 16.0) / 256.0;
            var24 = var16;
            var26 = var18;
            var42 = var12;
            var22 = var14;
            var16 = var18;
            var18 = var24;
        } else if (this.field_2055 == 2) {
            var12 = (var10 + 16 - this.field_5187 * 16.0) / 256.0;
            var16 = (var11 + this.field_5188 * 16.0) / 256.0;
            var14 = (var10 + 16 - this.field_5186 * 16.0) / 256.0;
            var18 = (var11 + this.field_5189 * 16.0) / 256.0;
            var42 = var14;
            var22 = var12;
            var12 = var42;
            var14 = var22;
            var24 = var18;
            var26 = var16;
        } else if (this.field_2055 == 3) {
            var12 = (var10 + 16 - this.field_5188 * 16.0) / 256.0;
            var14 = (var10 + 16 - this.field_5189 * 16.0 - 0.01) / 256.0;
            var16 = (var11 + this.field_5187 * 16.0) / 256.0;
            var18 = (var11 + this.field_5186 * 16.0 - 0.01) / 256.0;
            var42 = var14;
            var22 = var12;
            var24 = var16;
            var26 = var18;
        }

        double var28 = var2 + this.field_5184;
        double var30 = var4 + this.field_5186;
        double var32 = var4 + this.field_5187;
        double var34 = var6 + this.field_5188;
        double var36 = var6 + this.field_5189;
        if (this.field_2058) {
            var9.color(this.field_2038, this.field_2042, this.field_2046);
            var9.setLight(this.field_2034);
            var9.vertex(var28, var32, var36, var42, var24);
            var9.color(this.field_2039, this.field_2043, this.field_2005);
            var9.setLight(this.field_2035);
            var9.vertex(var28, var32, var34, var12, var16);
            var9.color(this.field_2040, this.field_2044, this.field_2006);
            var9.setLight(this.field_2036);
            var9.vertex(var28, var30, var34, var22, var26);
            var9.color(this.field_2041, this.field_2045, this.field_2007);
            var9.setLight(this.field_2037);
            var9.vertex(var28, var30, var36, var14, var18);
        } else {
            var9.vertex(var28, var32, var36, var42, var24);
            var9.vertex(var28, var32, var34, var12, var16);
            var9.vertex(var28, var30, var34, var22, var26);
            var9.vertex(var28, var30, var36, var14, var18);
        }
    }

    public void method_1470(Block var1, double var2, double var4, double var6, int var8) {
        Tessellator var9 = Tessellator.INSTANCE;
        if (this.field_2049 >= 0) {
            var8 = this.field_2049;
        }

        int var10 = (var8 & 15) << 4;
        int var11 = var8 & 240;
        double var12 = (var10 + this.field_5188 * 16.0) / 256.0;
        double var14 = (var10 + this.field_5189 * 16.0 - 0.01) / 256.0;
        double var16 = (var11 + 16 - this.field_5187 * 16.0) / 256.0;
        double var18 = (var11 + 16 - this.field_5186 * 16.0 - 0.01) / 256.0;
        if (this.field_2050) {
            double var20 = var12;
            var12 = var14;
            var14 = var20;
        }

        if (this.field_5188 < 0.0 || this.field_5189 > 1.0) {
            var12 = (var10 + 0.0F) / 256.0F;
            var14 = (var10 + 15.99F) / 256.0F;
        }

        if (this.field_5186 < 0.0 || this.field_5187 > 1.0) {
            var16 = (var11 + 0.0F) / 256.0F;
            var18 = (var11 + 15.99F) / 256.0F;
        }

        double var42 = var14;
        double var22 = var12;
        double var24 = var16;
        double var26 = var18;
        if (this.field_2054 == 2) {
            var12 = (var10 + this.field_5186 * 16.0) / 256.0;
            var16 = (var11 + 16 - this.field_5188 * 16.0) / 256.0;
            var14 = (var10 + this.field_5187 * 16.0) / 256.0;
            var18 = (var11 + 16 - this.field_5189 * 16.0) / 256.0;
            var24 = var16;
            var26 = var18;
            var42 = var12;
            var22 = var14;
            var16 = var18;
            var18 = var24;
        } else if (this.field_2054 == 1) {
            var12 = (var10 + 16 - this.field_5187 * 16.0) / 256.0;
            var16 = (var11 + this.field_5189 * 16.0) / 256.0;
            var14 = (var10 + 16 - this.field_5186 * 16.0) / 256.0;
            var18 = (var11 + this.field_5188 * 16.0) / 256.0;
            var42 = var14;
            var22 = var12;
            var12 = var42;
            var14 = var22;
            var24 = var18;
            var26 = var16;
        } else if (this.field_2054 == 3) {
            var12 = (var10 + 16 - this.field_5188 * 16.0) / 256.0;
            var14 = (var10 + 16 - this.field_5189 * 16.0 - 0.01) / 256.0;
            var16 = (var11 + this.field_5187 * 16.0) / 256.0;
            var18 = (var11 + this.field_5186 * 16.0 - 0.01) / 256.0;
            var42 = var14;
            var22 = var12;
            var24 = var16;
            var26 = var18;
        }

        double var28 = var2 + this.field_5185;
        double var30 = var4 + this.field_5186;
        double var32 = var4 + this.field_5187;
        double var34 = var6 + this.field_5188;
        double var36 = var6 + this.field_5189;
        if (this.field_2058) {
            var9.color(this.field_2038, this.field_2042, this.field_2046);
            var9.setLight(this.field_2034);
            var9.vertex(var28, var30, var36, var22, var26);
            var9.color(this.field_2039, this.field_2043, this.field_2005);
            var9.setLight(this.field_2035);
            var9.vertex(var28, var30, var34, var14, var18);
            var9.color(this.field_2040, this.field_2044, this.field_2006);
            var9.setLight(this.field_2036);
            var9.vertex(var28, var32, var34, var42, var24);
            var9.color(this.field_2041, this.field_2045, this.field_2007);
            var9.setLight(this.field_2037);
            var9.vertex(var28, var32, var36, var12, var16);
        } else {
            var9.vertex(var28, var30, var36, var22, var26);
            var9.vertex(var28, var30, var34, var14, var18);
            var9.vertex(var28, var32, var34, var42, var24);
            var9.vertex(var28, var32, var36, var12, var16);
        }
    }

    public void method_1447(Block var1, int var2, float var3) {
        Tessellator var4 = Tessellator.INSTANCE;
        boolean var5 = var1.id == Block.GRASS_BLOCK.id;
        if (this.field_2048) {
            int var6 = var1.method_459(var2);
            if (var5) {
                var6 = 16777215;
            }

            float var7 = (var6 >> 16 & 0xFF) / 255.0F;
            float var8 = (var6 >> 8 & 0xFF) / 255.0F;
            float var9 = (var6 & 0xFF) / 255.0F;
            GL11.glColor4f(var7 * var3, var8 * var3, var9 * var3, 1.0F);
        }

        int var14 = var1.getBlockType();
        this.method_4320(var1);
        if (var14 != 0 && var14 != 31 && var14 != 16 && var14 != 26) {
            if (var14 == 1) {
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                this.method_1445(var1, var2, -0.5, -0.5, -0.5, 1.0F);
                var4.end();
            } else if (var14 == 19) {
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                var1.setBlockItemBounds();
                this.method_1446(var1, var2, this.field_5187, -0.5, -0.5, -0.5);
                var4.end();
            } else if (var14 == 23) {
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                var1.setBlockItemBounds();
                var4.end();
            } else if (var14 == 13) {
                var1.setBlockItemBounds();
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                float var16 = 0.0625F;
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                this.method_1444(var1, 0.0, 0.0, 0.0, var1.method_395(0));
                var4.end();
                var4.begin();
                var4.normal(0.0F, 1.0F, 0.0F);
                this.method_1456(var1, 0.0, 0.0, 0.0, var1.method_395(1));
                var4.end();
                var4.begin();
                var4.normal(0.0F, 0.0F, -1.0F);
                var4.addOffset(0.0F, 0.0F, var16);
                this.method_1461(var1, 0.0, 0.0, 0.0, var1.method_395(2));
                var4.addOffset(0.0F, 0.0F, -var16);
                var4.end();
                var4.begin();
                var4.normal(0.0F, 0.0F, 1.0F);
                var4.addOffset(0.0F, 0.0F, -var16);
                this.method_1465(var1, 0.0, 0.0, 0.0, var1.method_395(3));
                var4.addOffset(0.0F, 0.0F, var16);
                var4.end();
                var4.begin();
                var4.normal(-1.0F, 0.0F, 0.0F);
                var4.addOffset(var16, 0.0F, 0.0F);
                this.method_1468(var1, 0.0, 0.0, 0.0, var1.method_395(4));
                var4.addOffset(-var16, 0.0F, 0.0F);
                var4.end();
                var4.begin();
                var4.normal(1.0F, 0.0F, 0.0F);
                var4.addOffset(-var16, 0.0F, 0.0F);
                this.method_1470(var1, 0.0, 0.0, 0.0, var1.method_395(5));
                var4.addOffset(var16, 0.0F, 0.0F);
                var4.end();
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            } else if (var14 == 22) {
                GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                class_523.field_1809.method_1320(var1, var2, var3);
                GL11.glEnable(32826);
            } else if (var14 == 6) {
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                this.method_1457(var1, var2, -0.5, -0.5, -0.5);
                var4.end();
            } else if (var14 == 2) {
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                this.method_1443(var1, -0.5, -0.5, -0.5, 0.0, 0.0);
                var4.end();
            } else if (var14 == 10) {
                for (int var17 = 0; var17 < 2; var17++) {
                    if (var17 == 0) {
                        this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 0.5);
                    }

                    if (var17 == 1) {
                        this.method_4311(0.0, 0.0, 0.5, 1.0, 0.5, 1.0);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.method_1444(var1, 0.0, 0.0, 0.0, var1.method_395(0));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.method_1456(var1, 0.0, 0.0, 0.0, var1.method_395(1));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.method_1461(var1, 0.0, 0.0, 0.0, var1.method_395(2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.method_1465(var1, 0.0, 0.0, 0.0, var1.method_395(3));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.method_1468(var1, 0.0, 0.0, 0.0, var1.method_395(4));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.method_1470(var1, 0.0, 0.0, 0.0, var1.method_395(5));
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
                    this.method_4311(0.5F - var11, var13, 0.5F - var11, 0.5F + var11, var12, 0.5F + var11);
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.method_1444(var1, 0.0, 0.0, 0.0, var1.method_395(0));
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.method_1456(var1, 0.0, 0.0, 0.0, var1.method_395(1));
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.method_1461(var1, 0.0, 0.0, 0.0, var1.method_395(2));
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.method_1465(var1, 0.0, 0.0, 0.0, var1.method_395(3));
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.method_1468(var1, 0.0, 0.0, 0.0, var1.method_395(4));
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.method_1470(var1, 0.0, 0.0, 0.0, var1.method_395(5));
                }

                var4.end();
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var14 == 11) {
                for (int var19 = 0; var19 < 4; var19++) {
                    float var25 = 0.125F;
                    if (var19 == 0) {
                        this.method_4311(0.5F - var25, 0.0, 0.0, 0.5F + var25, 1.0, var25 * 2.0F);
                    }

                    if (var19 == 1) {
                        this.method_4311(0.5F - var25, 0.0, 1.0F - var25 * 2.0F, 0.5F + var25, 1.0, 1.0);
                    }

                    var25 = 0.0625F;
                    if (var19 == 2) {
                        this.method_4311(0.5F - var25, 1.0F - var25 * 3.0F, -var25 * 2.0F, 0.5F + var25, 1.0F - var25, 1.0F + var25 * 2.0F);
                    }

                    if (var19 == 3) {
                        this.method_4311(0.5F - var25, 0.5F - var25 * 3.0F, -var25 * 2.0F, 0.5F + var25, 0.5F - var25, 1.0F + var25 * 2.0F);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.method_1444(var1, 0.0, 0.0, 0.0, var1.method_395(0));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.method_1456(var1, 0.0, 0.0, 0.0, var1.method_395(1));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.method_1461(var1, 0.0, 0.0, 0.0, var1.method_395(2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.method_1465(var1, 0.0, 0.0, 0.0, var1.method_395(3));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.method_1468(var1, 0.0, 0.0, 0.0, var1.method_395(4));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.method_1470(var1, 0.0, 0.0, 0.0, var1.method_395(5));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }

                this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var14 == 21) {
                for (int var20 = 0; var20 < 3; var20++) {
                    float var27 = 0.0625F;
                    if (var20 == 0) {
                        this.method_4311(0.5F - var27, 0.3F, 0.0, 0.5F + var27, 1.0, var27 * 2.0F);
                    }

                    if (var20 == 1) {
                        this.method_4311(0.5F - var27, 0.3F, 1.0F - var27 * 2.0F, 0.5F + var27, 1.0, 1.0);
                    }

                    var27 = 0.0625F;
                    if (var20 == 2) {
                        this.method_4311(0.5F - var27, 0.5, 0.0, 0.5F + var27, 1.0F - var27, 1.0);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.method_1444(var1, 0.0, 0.0, 0.0, var1.method_395(0));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.method_1456(var1, 0.0, 0.0, 0.0, var1.method_395(1));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.method_1461(var1, 0.0, 0.0, 0.0, var1.method_395(2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.method_1465(var1, 0.0, 0.0, 0.0, var1.method_395(3));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.method_1468(var1, 0.0, 0.0, 0.0, var1.method_395(4));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.method_1470(var1, 0.0, 0.0, 0.0, var1.method_395(5));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }
            } else if (var14 == 32) {
                for (int var21 = 0; var21 < 2; var21++) {
                    if (var21 == 0) {
                        this.method_4311(0.0, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                    }

                    if (var21 == 1) {
                        this.method_4311(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.method_1444(var1, 0.0, 0.0, 0.0, var1.method_396(0, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.method_1456(var1, 0.0, 0.0, 0.0, var1.method_396(1, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.method_1461(var1, 0.0, 0.0, 0.0, var1.method_396(2, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.method_1465(var1, 0.0, 0.0, 0.0, var1.method_396(3, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.method_1468(var1, 0.0, 0.0, 0.0, var1.method_396(4, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.method_1470(var1, 0.0, 0.0, 0.0, var1.method_396(5, var2));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }

                this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var14 == 35) {
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                this.method_4316((AnvilBlock)var1, 0, 0, 0, var2, true);
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            } else if (var14 == 34) {
                for (int var22 = 0; var22 < 3; var22++) {
                    if (var22 == 0) {
                        this.method_4311(0.125, 0.0, 0.125, 0.875, 0.1875, 0.875);
                        this.method_4312(Block.OBSIDIAN.field_439);
                    } else if (var22 == 1) {
                        this.method_4311(0.1875, 0.1875, 0.1875, 0.8125, 0.875, 0.8125);
                        this.method_4312(41);
                    } else if (var22 == 2) {
                        this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                        this.method_4312(Block.GLASS_BLOCK.field_439);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.method_1444(var1, 0.0, 0.0, 0.0, var1.method_396(0, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.method_1456(var1, 0.0, 0.0, 0.0, var1.method_396(1, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.method_1461(var1, 0.0, 0.0, 0.0, var1.method_396(2, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.method_1465(var1, 0.0, 0.0, 0.0, var1.method_396(3, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.method_1468(var1, 0.0, 0.0, 0.0, var1.method_396(4, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.method_1470(var1, 0.0, 0.0, 0.0, var1.method_396(5, var2));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }

                this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                this.method_1431();
            }
        } else {
            if (var14 == 16) {
                var2 = 1;
            }

            var1.setBlockItemBounds();
            this.method_4320(var1);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            var4.begin();
            var4.normal(0.0F, -1.0F, 0.0F);
            this.method_1444(var1, 0.0, 0.0, 0.0, var1.method_396(0, var2));
            var4.end();
            if (var5 && this.field_2048) {
                int var15 = var1.method_459(var2);
                float var23 = (var15 >> 16 & 0xFF) / 255.0F;
                float var29 = (var15 >> 8 & 0xFF) / 255.0F;
                float var10 = (var15 & 0xFF) / 255.0F;
                GL11.glColor4f(var23 * var3, var29 * var3, var10 * var3, 1.0F);
            }

            var4.begin();
            var4.normal(0.0F, 1.0F, 0.0F);
            this.method_1456(var1, 0.0, 0.0, 0.0, var1.method_396(1, var2));
            var4.end();
            if (var5 && this.field_2048) {
                GL11.glColor4f(var3, var3, var3, 1.0F);
            }

            var4.begin();
            var4.normal(0.0F, 0.0F, -1.0F);
            this.method_1461(var1, 0.0, 0.0, 0.0, var1.method_396(2, var2));
            var4.end();
            var4.begin();
            var4.normal(0.0F, 0.0F, 1.0F);
            this.method_1465(var1, 0.0, 0.0, 0.0, var1.method_396(3, var2));
            var4.end();
            var4.begin();
            var4.normal(-1.0F, 0.0F, 0.0F);
            this.method_1468(var1, 0.0, 0.0, 0.0, var1.method_396(4, var2));
            var4.end();
            var4.begin();
            var4.normal(1.0F, 0.0F, 0.0F);
            this.method_1470(var1, 0.0, 0.0, 0.0, var1.method_396(5, var2));
            var4.end();
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        }
    }

    public static boolean method_1455(int var0) {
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

