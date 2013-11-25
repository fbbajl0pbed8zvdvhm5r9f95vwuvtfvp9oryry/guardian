package net.minecraft.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.AbstractRedstoneGateBlock;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BeaconBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BrewingStandBlock;
import net.minecraft.block.CauldronBlock;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.ComparatorBlock;
import net.minecraft.block.DoublePlantBlock;
import net.minecraft.block.DragonEggBlock;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.FacingBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.GrassBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.PistonBlock;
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
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BlockRenderer {
    public BlockView world;
    private Texture field_5946;
    private boolean field_2050;
    private boolean field_7955;
    private boolean field_2051;
    public static boolean field_2047 = true;
    public boolean field_2048 = true;
    private boolean field_7956 = false;
    private double field_5184;
    private double field_5185;
    private double field_5186;
    private double field_5187;
    private double field_5188;
    private double field_5189;
    private boolean field_5190;
    private boolean field_5947;
    private final MinecraftClient field_5948;
    private int field_2052;
    private int field_2053;
    private int field_2054;
    private int field_2055;
    private int field_2056;
    private int field_2057;
    private boolean field_2058;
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

    public BlockRenderer(BlockView var1) {
        this.world = var1;
        this.field_7955 = false;
        this.field_2050 = false;
        this.field_5948 = MinecraftClient.getInstance();
    }

    public BlockRenderer() {
        this.field_5948 = MinecraftClient.getInstance();
    }

    public void method_5164(Texture var1) {
        this.field_5946 = var1;
    }

    public void method_1431() {
        this.field_5946 = null;
    }

    public boolean method_5165() {
        return this.field_5946 != null;
    }

    public void method_6870(boolean var1) {
        this.field_7956 = var1;
    }

    public void method_6871(boolean var1) {
        this.field_2051 = var1;
    }

    public void method_4311(double var1, double var3, double var5, double var7, double var9, double var11) {
        if (!this.field_5190) {
            this.field_5184 = var1;
            this.field_5185 = var7;
            this.field_5186 = var3;
            this.field_5187 = var9;
            this.field_5188 = var5;
            this.field_5189 = var11;
            this.field_5947 = this.field_5948.options.ao >= 2
                && (
                    this.field_5184 > 0.0
                        || this.field_5185 < 1.0
                        || this.field_5186 > 0.0
                        || this.field_5187 < 1.0
                        || this.field_5188 > 0.0
                        || this.field_5189 < 1.0
                );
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
            this.field_5947 = this.field_5948.options.ao >= 2
                && (
                    this.field_5184 > 0.0
                        || this.field_5185 < 1.0
                        || this.field_5186 > 0.0
                        || this.field_5187 < 1.0
                        || this.field_5188 > 0.0
                        || this.field_5189 < 1.0
                );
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
        this.field_5947 = this.field_5948.options.ao >= 2
            && (
                this.field_5184 > 0.0
                    || this.field_5185 < 1.0
                    || this.field_5186 > 0.0
                    || this.field_5187 < 1.0
                    || this.field_5188 > 0.0
                    || this.field_5189 < 1.0
            );
    }

    public void method_4322() {
        this.field_5190 = false;
    }

    public void method_5162(Block var1, int var2, int var3, int var4, Texture var5) {
        this.method_5164(var5);
        this.render(var1, var2, var3, var4);
        this.method_1431();
    }

    public void method_1449(Block var1, int var2, int var3, int var4) {
        this.field_2051 = true;
        this.render(var1, var2, var3, var4);
        this.field_2051 = false;
    }

    public boolean render(Block var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockType();
        if (var5 == -1) {
            return false;
        } else {
            var1.onRender(this.world, var2, var3, var4);
            this.method_4320(var1);
            if (var5 == 0) {
                return this.renderCube(var1, var2, var3, var4);
            } else if (var5 == 4) {
                return this.renderFluid(var1, var2, var3, var4);
            } else if (var5 == 31) {
                return this.renderPillar(var1, var2, var3, var4);
            } else if (var5 == 1) {
                return this.renderCross(var1, var2, var3, var4);
            } else if (var5 == 40) {
                return this.method_6869((DoublePlantBlock)var1, var2, var3, var4);
            } else if (var5 == 2) {
                return this.renderTorch(var1, var2, var3, var4);
            } else if (var5 == 20) {
                return this.renderVines(var1, var2, var3, var4);
            } else if (var5 == 11) {
                return this.renderFence((FenceBlock)var1, var2, var3, var4);
            } else if (var5 == 39) {
                return this.method_5174(var1, var2, var3, var4);
            } else if (var5 == 5) {
                return this.renderRedstone(var1, var2, var3, var4);
            } else if (var5 == 13) {
                return this.renderCactus(var1, var2, var3, var4);
            } else if (var5 == 9) {
                return this.method_5149((AbstractRailBlock)var1, var2, var3, var4);
            } else if (var5 == 19) {
                return this.renderStem(var1, var2, var3, var4);
            } else if (var5 == 23) {
                return this.renderLilyPad(var1, var2, var3, var4);
            } else if (var5 == 6) {
                return this.renderCrop(var1, var2, var3, var4);
            } else if (var5 == 3) {
                return this.method_5153((FireBlock)var1, var2, var3, var4);
            } else if (var5 == 8) {
                return this.renderLadder(var1, var2, var3, var4);
            } else if (var5 == 7) {
                return this.renderDoor(var1, var2, var3, var4);
            } else if (var5 == 10) {
                return this.method_4319((StairsBlock)var1, var2, var3, var4);
            } else if (var5 == 27) {
                return this.renderDragonEgg((DragonEggBlock)var1, var2, var3, var4);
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
                return this.method_5156((RepeaterBlock)var1, var2, var3, var4);
            } else if (var5 == 36) {
                return this.method_5151((AbstractRedstoneGateBlock)var1, var2, var3, var4);
            } else if (var5 == 37) {
                return this.method_5150((ComparatorBlock)var1, var2, var3, var4);
            } else if (var5 == 16) {
                return this.renderPiston(var1, var2, var3, var4, false);
            } else if (var5 == 17) {
                return this.renderPistonHead(var1, var2, var3, var4, true);
            } else if (var5 == 18) {
                return this.renderPane((PaneBlock)var1, var2, var3, var4);
            } else if (var5 == 41) {
                return this.method_6872(var1, var2, var3, var4);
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
                return this.method_1487((EndPortalFrameBlock)var1, var2, var3, var4);
            } else if (var5 == 28) {
                return this.renderCocoa((CocoaBlock)var1, var2, var3, var4);
            } else if (var5 == 34) {
                return this.method_4317((BeaconBlock)var1, var2, var3, var4);
            } else {
                return var5 == 38 ? this.method_5154((HopperBlock)var1, var2, var3, var4) : false;
            }
        }
    }

    private boolean method_1487(EndPortalFrameBlock var1, int var2, int var3, int var4) {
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
            this.method_5164(var1.getEyeTexture());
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
        Texture var26 = this.method_5163(var1, this.world, var2, var3, var4, 0);
        double var27 = var26.getMinU();
        double var29 = var26.getMaxU();
        double var31 = var26.getMinV();
        double var33 = var26.getMaxV();
        double var35 = var2 + this.field_5184;
        double var37 = var2 + this.field_5185;
        double var39 = var3 + this.field_5186 + 0.1875;
        double var41 = var4 + this.field_5188;
        double var43 = var4 + this.field_5189;
        var5.vertex(var35, var39, var43, var27, var33);
        var5.vertex(var35, var39, var41, var27, var31);
        var5.vertex(var37, var39, var41, var29, var31);
        var5.vertex(var37, var39, var43, var29, var33);
        var5.setLight(var1.getLight(this.world, var2, var3 + 1, var4));
        var5.color(var13, var14, var15);
        var26 = this.method_5163(var1, this.world, var2, var3, var4, 1);
        var27 = var26.getMinU();
        var29 = var26.getMaxU();
        var31 = var26.getMinV();
        var33 = var26.getMaxV();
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

        double var51 = var2 + this.field_5184;
        double var53 = var2 + this.field_5185;
        double var55 = var3 + this.field_5187;
        double var57 = var4 + this.field_5188;
        double var59 = var4 + this.field_5189;
        var5.vertex(var53, var55, var59, var43, var47);
        var5.vertex(var53, var55, var57, var35, var39);
        var5.vertex(var51, var55, var57, var37, var41);
        var5.vertex(var51, var55, var59, var45, var49);
        int var61 = Axis.AXIS_TO_DIRECTION[var7];
        if (var8) {
            var61 = Axis.AXIS_TO_DIRECTION[Axis.OPPOSITE[var7]];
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

        if (var61 != 2 && (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 - 1, 2))) {
            var5.setLight(this.field_5188 > 0.0 ? var25 : var1.getLight(this.world, var2, var3, var4 - 1));
            var5.color(var17, var20, var23);
            this.field_2050 = var62 == 2;
            this.method_5170(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 2));
        }

        if (var61 != 3 && (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 + 1, 3))) {
            var5.setLight(this.field_5189 < 1.0 ? var25 : var1.getLight(this.world, var2, var3, var4 + 1));
            var5.color(var17, var20, var23);
            this.field_2050 = var62 == 3;
            this.method_5171(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 3));
        }

        if (var61 != 4 && (this.field_2051 || var1.shouldRenderSide(this.world, var2 - 1, var3, var4, 4))) {
            var5.setLight(this.field_5188 > 0.0 ? var25 : var1.getLight(this.world, var2 - 1, var3, var4));
            var5.color(var18, var21, var24);
            this.field_2050 = var62 == 4;
            this.method_5172(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 4));
        }

        if (var61 != 5 && (this.field_2051 || var1.shouldRenderSide(this.world, var2 + 1, var3, var4, 5))) {
            var5.setLight(this.field_5189 < 1.0 ? var25 : var1.getLight(this.world, var2 + 1, var3, var4));
            var5.color(var18, var21, var24);
            this.field_2050 = var62 == 5;
            this.method_5173(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 5));
        }

        this.field_2050 = false;
        return true;
    }

    private boolean renderBrewingStand(BrewingStandBlock var1, int var2, int var3, int var4) {
        this.method_4311(0.4375, 0.0, 0.4375, 0.5625, 0.875, 0.5625);
        this.renderCube(var1, var2, var3, var4);
        this.method_5164(var1.method_4744());
        this.field_2051 = true;
        this.method_4311(0.5625, 0.0, 0.3125, 0.9375, 0.125, 0.6875);
        this.renderCube(var1, var2, var3, var4);
        this.method_4311(0.125, 0.0, 0.0625, 0.5, 0.125, 0.4375);
        this.renderCube(var1, var2, var3, var4);
        this.method_4311(0.125, 0.0, 0.5625, 0.5, 0.125, 0.9375);
        this.renderCube(var1, var2, var3, var4);
        this.field_2051 = false;
        this.method_1431();
        Tessellator var5 = Tessellator.INSTANCE;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        int var6 = var1.getTint(this.world, var2, var3, var4);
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
        Texture var31 = this.method_5161(var1, 0, 0);
        if (this.method_5165()) {
            var31 = this.field_5946;
        }

        double var32 = var31.getMinV();
        double var13 = var31.getMaxV();
        int var15 = this.world.getBlockData(var2, var3, var4);

        for (int var16 = 0; var16 < 3; var16++) {
            double var17 = var16 * Math.PI * 2.0 / 3.0 + (Math.PI / 2);
            double var19 = var31.getFrameU(8.0);
            double var21 = var31.getMaxU();
            if ((var15 & 1 << var16) != 0) {
                var21 = var31.getMinU();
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

        var1.setBlockItemBounds();
        return true;
    }

    private boolean renderCauldron(CauldronBlock var1, int var2, int var3, int var4) {
        this.renderCube(var1, var2, var3, var4);
        Tessellator var5 = Tessellator.INSTANCE;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        int var6 = var1.getTint(this.world, var2, var3, var4);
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
        Texture var15 = var1.getSideTexture(2);
        float var16 = 0.125F;
        this.method_5173(var1, var2 - 1.0F + var16, var3, var4, var15);
        this.method_5172(var1, var2 + 1.0F - var16, var3, var4, var15);
        this.method_5171(var1, var2, var3, var4 - 1.0F + var16, var15);
        this.method_5170(var1, var2, var3, var4 + 1.0F - var16, var15);
        Texture var17 = CauldronBlock.method_4745("inner");
        this.method_5167(var1, var2, var3 - 1.0F + 0.25F, var4, var17);
        this.method_5159(var1, var2, var3 + 1.0F - 0.75F, var4, var17);
        int var13 = this.world.getBlockData(var2, var3, var4);
        if (var13 > 0) {
            Texture var14 = AbstractFluidBlock.getTexture("water_still");
            this.method_5167(var1, var2, var3 - 1.0F + CauldronBlock.method_6466(var13), var4, var14);
        }

        return true;
    }

    private boolean method_4318(FlowerPotBlock var1, int var2, int var3, int var4) {
        this.renderCube(var1, var2, var3, var4);
        Tessellator var5 = Tessellator.INSTANCE;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        int var6 = var1.getTint(this.world, var2, var3, var4);
        Texture var7 = this.method_5160(var1, 0);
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
        this.method_5173(var1, var2 - 0.5F + var25, var3, var4, var7);
        this.method_5172(var1, var2 + 0.5F - var25, var3, var4, var7);
        this.method_5171(var1, var2, var3, var4 - 0.5F + var25, var7);
        this.method_5170(var1, var2, var3, var4 + 0.5F - var25, var7);
        this.method_5167(var1, var2, var3 - 0.5F + var25 + 0.1875F, var4, this.method_5166(Blocks.DIRT));
        BlockEntity var26 = this.world.getBlockEntity(var2, var3, var4);
        if (var26 != null && var26 instanceof FlowerPotBlockEntity) {
            Item var27 = ((FlowerPotBlockEntity)var26).getItem();
            int var14 = ((FlowerPotBlockEntity)var26).getData();
            if (var27 instanceof BlockItem) {
                Block var15 = Block.getBlockFromItem(var27);
                int var16 = var15.getBlockType();
                float var17 = 0.0F;
                float var18 = 4.0F;
                float var19 = 0.0F;
                var5.addOffset(var17 / 16.0F, var18 / 16.0F, var19 / 16.0F);
                var6 = var15.getTint(this.world, var2, var3, var4);
                if (var6 != 16777215) {
                    var8 = (var6 >> 16 & 0xFF) / 255.0F;
                    var9 = (var6 >> 8 & 0xFF) / 255.0F;
                    var10 = (var6 & 0xFF) / 255.0F;
                    var5.color(var8, var9, var10);
                }

                if (var16 == 1) {
                    this.method_1445(this.method_5161(var15, 0, var14), var2, var3, var4, 0.75F);
                } else if (var16 == 13) {
                    this.field_2051 = true;
                    float var20 = 0.125F;
                    this.method_4311(0.5F - var20, 0.0, 0.5F - var20, 0.5F + var20, 0.25, 0.5F + var20);
                    this.renderCube(var15, var2, var3, var4);
                    this.method_4311(0.5F - var20, 0.25, 0.5F - var20, 0.5F + var20, 0.5, 0.5F + var20);
                    this.renderCube(var15, var2, var3, var4);
                    this.method_4311(0.5F - var20, 0.5, 0.5F - var20, 0.5F + var20, 0.75, 0.5F + var20);
                    this.renderCube(var15, var2, var3, var4);
                    this.field_2051 = false;
                    this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                }

                var5.addOffset(-var17 / 16.0F, -var18 / 16.0F, -var19 / 16.0F);
            }
        }

        return true;
    }

    private boolean method_4313(AnvilBlock var1, int var2, int var3, int var4) {
        return this.method_4314(var1, var2, var3, var4, this.world.getBlockData(var2, var3, var4));
    }

    public boolean method_4314(AnvilBlock var1, int var2, int var3, int var4, int var5) {
        Tessellator var6 = Tessellator.INSTANCE;
        var6.setLight(var1.getLight(this.world, var2, var3, var4));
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

        var6.color(var8, var9, var10);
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
            this.method_5159(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 0, var12));
            var16.end();
            var16.begin();
            var16.normal(0.0F, 1.0F, 0.0F);
            this.method_5167(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 1, var12));
            var16.end();
            var16.begin();
            var16.normal(0.0F, 0.0F, -1.0F);
            this.method_5170(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 2, var12));
            var16.end();
            var16.begin();
            var16.normal(0.0F, 0.0F, 1.0F);
            this.method_5171(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 3, var12));
            var16.end();
            var16.begin();
            var16.normal(-1.0F, 0.0F, 0.0F);
            this.method_5172(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 4, var12));
            var16.end();
            var16.begin();
            var16.normal(1.0F, 0.0F, 0.0F);
            this.method_5173(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 5, var12));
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
            this.method_5158(var1, var2 - var9, var3 + var11, var4, -var7, 0.0, 0);
        } else if (var5 == 2) {
            this.method_5158(var1, var2 + var9, var3 + var11, var4, var7, 0.0, 0);
        } else if (var5 == 3) {
            this.method_5158(var1, var2, var3 + var11, var4 - var9, 0.0, -var7, 0);
        } else if (var5 == 4) {
            this.method_5158(var1, var2, var3 + var11, var4 + var9, 0.0, var7, 0);
        } else {
            this.method_5158(var1, var2, var3, var4, 0.0, 0.0, 0);
        }

        return true;
    }

    private boolean method_5156(RepeaterBlock var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlockData(var2, var3, var4);
        int var6 = var5 & 3;
        int var7 = (var5 & 12) >> 2;
        Tessellator var8 = Tessellator.INSTANCE;
        var8.setLight(var1.getLight(this.world, var2, var3, var4));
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
            this.method_5158(var1, var2 + var12, var3 + var9, var4 + var14, 0.0, 0.0, 0);
        } else {
            Texture var20 = this.method_5166(Blocks.BEDROCK);
            this.method_5164(var20);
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
                    this.method_4311(
                        var21 / 16.0F + (float)var12, 0.125, var23 / 16.0F + (float)var14, var22 / 16.0F + (float)var12, 0.25, var24 / 16.0F + (float)var14
                    );
                    double var25 = var20.getFrameU(var21);
                    double var27 = var20.getFrameV(var23);
                    double var29 = var20.getFrameU(var22);
                    double var31 = var20.getFrameV(var24);
                    var8.vertex(var2 + var21 / 16.0F + var12, var3 + 0.25F, var4 + var23 / 16.0F + var14, var25, var27);
                    var8.vertex(var2 + var21 / 16.0F + var12, var3 + 0.25F, var4 + var24 / 16.0F + var14, var25, var31);
                    var8.vertex(var2 + var22 / 16.0F + var12, var3 + 0.25F, var4 + var24 / 16.0F + var14, var29, var31);
                    var8.vertex(var2 + var22 / 16.0F + var12, var3 + 0.25F, var4 + var23 / 16.0F + var14, var29, var27);
                    this.renderCube(var1, var2, var3, var4);
                    this.method_4311(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
                    this.method_1431();
            }
        }

        var8.setLight(var1.getLight(this.world, var2, var3, var4));
        var8.color(1.0F, 1.0F, 1.0F);
        this.method_5158(var1, var2 + var16, var3 + var9, var4 + var18, 0.0, 0.0, 0);
        this.method_5151(var1, var2, var3, var4);
        return true;
    }

    private boolean method_5150(ComparatorBlock var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        int var6 = this.world.getBlockData(var2, var3, var4);
        int var7 = var6 & 3;
        double var8 = 0.0;
        double var10 = -0.1875;
        double var12 = 0.0;
        double var14 = 0.0;
        double var16 = 0.0;
        Texture var18;
        if (var1.method_4750(var6)) {
            var18 = Blocks.REDSTONE_TORCH.getSideTexture(0);
        } else {
            var10 -= 0.1875;
            var18 = Blocks.UNLIT_REDSTONE_TORCH.getSideTexture(0);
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

        this.method_5158(var1, var2 + 0.25 * var14 + 0.1875 * var16, var3 - 0.1875F, var4 + 0.25 * var16 + 0.1875 * var14, 0.0, 0.0, var6);
        this.method_5158(var1, var2 + 0.25 * var14 + -0.1875 * var16, var3 - 0.1875F, var4 + 0.25 * var16 + -0.1875 * var14, 0.0, 0.0, var6);
        this.method_5164(var18);
        this.method_5158(var1, var2 + var8, var3 + var10, var4 + var12, 0.0, 0.0, var6);
        this.method_1431();
        this.method_5152(var1, var2, var3, var4, var7);
        return true;
    }

    private boolean method_5151(AbstractRedstoneGateBlock var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        this.method_5152(var1, var2, var3, var4, this.world.getBlockData(var2, var3, var4) & 3);
        return true;
    }

    private void method_5152(AbstractRedstoneGateBlock var1, int var2, int var3, int var4, int var5) {
        this.renderCube(var1, var2, var3, var4);
        Tessellator var6 = Tessellator.INSTANCE;
        var6.setLight(var1.getLight(this.world, var2, var3, var4));
        var6.color(1.0F, 1.0F, 1.0F);
        int var7 = this.world.getBlockData(var2, var3, var4);
        Texture var8 = this.method_5161(var1, 1, var7);
        double var9 = var8.getMinU();
        double var11 = var8.getMaxU();
        double var13 = var8.getMinV();
        double var15 = var8.getMaxV();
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

    public void method_1466(Block var1, int var2, int var3, int var4) {
        this.field_2051 = true;
        this.renderPiston(var1, var2, var3, var4, true);
        this.field_2051 = false;
    }

    private boolean renderPiston(Block var1, int var2, int var3, int var4, boolean var5) {
        int var6 = this.world.getBlockData(var2, var3, var4);
        boolean var7 = var5 || (var6 & 8) != 0;
        int var8 = PistonBlock.getFacing(var6);
        float var9 = 0.25F;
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

            ((PistonBlock)var1)
                .method_4841(
                    (float)this.field_5184,
                    (float)this.field_5186,
                    (float)this.field_5188,
                    (float)this.field_5185,
                    (float)this.field_5187,
                    (float)this.field_5189
                );
            this.renderCube(var1, var2, var3, var4);
            this.field_2052 = 0;
            this.field_2053 = 0;
            this.field_2054 = 0;
            this.field_2055 = 0;
            this.field_2056 = 0;
            this.field_2057 = 0;
            this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            ((PistonBlock)var1)
                .method_4841(
                    (float)this.field_5184,
                    (float)this.field_5186,
                    (float)this.field_5188,
                    (float)this.field_5185,
                    (float)this.field_5187,
                    (float)this.field_5189
                );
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
        Texture var16 = PistonBlock.method_4842("piston_side");
        if (this.method_5165()) {
            var16 = this.field_5946;
        }

        Tessellator var17 = Tessellator.INSTANCE;
        double var18 = var16.getMinU();
        double var20 = var16.getMinV();
        double var22 = var16.getFrameU(var14);
        double var24 = var16.getFrameV(4.0);
        var17.color(var13, var13, var13);
        var17.vertex(var1, var7, var9, var22, var20);
        var17.vertex(var1, var5, var9, var18, var20);
        var17.vertex(var3, var5, var11, var18, var24);
        var17.vertex(var3, var7, var11, var22, var24);
    }

    private void method_1454(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        Texture var16 = PistonBlock.method_4842("piston_side");
        if (this.method_5165()) {
            var16 = this.field_5946;
        }

        Tessellator var17 = Tessellator.INSTANCE;
        double var18 = var16.getMinU();
        double var20 = var16.getMinV();
        double var22 = var16.getFrameU(var14);
        double var24 = var16.getFrameV(4.0);
        var17.color(var13, var13, var13);
        var17.vertex(var1, var5, var11, var22, var20);
        var17.vertex(var1, var5, var9, var18, var20);
        var17.vertex(var3, var7, var9, var18, var24);
        var17.vertex(var3, var7, var11, var22, var24);
    }

    private void method_1460(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        Texture var16 = PistonBlock.method_4842("piston_side");
        if (this.method_5165()) {
            var16 = this.field_5946;
        }

        Tessellator var17 = Tessellator.INSTANCE;
        double var18 = var16.getMinU();
        double var20 = var16.getMinV();
        double var22 = var16.getFrameU(var14);
        double var24 = var16.getFrameV(4.0);
        var17.color(var13, var13, var13);
        var17.vertex(var3, var5, var9, var22, var20);
        var17.vertex(var1, var5, var9, var18, var20);
        var17.vertex(var1, var7, var11, var18, var24);
        var17.vertex(var3, var7, var11, var22, var24);
    }

    public void method_1452(Block var1, int var2, int var3, int var4, boolean var5) {
        this.field_2051 = true;
        this.renderPistonHead(var1, var2, var3, var4, var5);
        this.field_2051 = false;
    }

    private boolean renderPistonHead(Block var1, int var2, int var3, int var4, boolean var5) {
        int var6 = this.world.getBlockData(var2, var3, var4);
        int var7 = PistonHeadBlock.method_6530(var6);
        float var8 = 0.25F;
        float var9 = 0.375F;
        float var10 = 0.625F;
        float var11 = var5 ? 1.0F : 0.5F;
        double var12 = var5 ? 16.0 : 8.0;
        switch (var7) {
            case 0:
                this.field_2052 = 3;
                this.field_2053 = 3;
                this.field_2054 = 3;
                this.field_2055 = 3;
                this.method_4311(0.0, 0.0, 0.0, 1.0, 0.25, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_1432(var2 + 0.375F, var2 + 0.625F, var3 + 0.25F, var3 + 0.25F + var11, var4 + 0.625F, var4 + 0.625F, 0.8F, var12);
                this.method_1432(var2 + 0.625F, var2 + 0.375F, var3 + 0.25F, var3 + 0.25F + var11, var4 + 0.375F, var4 + 0.375F, 0.8F, var12);
                this.method_1432(var2 + 0.375F, var2 + 0.375F, var3 + 0.25F, var3 + 0.25F + var11, var4 + 0.375F, var4 + 0.625F, 0.6F, var12);
                this.method_1432(var2 + 0.625F, var2 + 0.625F, var3 + 0.25F, var3 + 0.25F + var11, var4 + 0.625F, var4 + 0.375F, 0.6F, var12);
                break;
            case 1:
                this.method_4311(0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_1432(var2 + 0.375F, var2 + 0.625F, var3 - 0.25F + 1.0F - var11, var3 - 0.25F + 1.0F, var4 + 0.625F, var4 + 0.625F, 0.8F, var12);
                this.method_1432(var2 + 0.625F, var2 + 0.375F, var3 - 0.25F + 1.0F - var11, var3 - 0.25F + 1.0F, var4 + 0.375F, var4 + 0.375F, 0.8F, var12);
                this.method_1432(var2 + 0.375F, var2 + 0.375F, var3 - 0.25F + 1.0F - var11, var3 - 0.25F + 1.0F, var4 + 0.375F, var4 + 0.625F, 0.6F, var12);
                this.method_1432(var2 + 0.625F, var2 + 0.625F, var3 - 0.25F + 1.0F - var11, var3 - 0.25F + 1.0F, var4 + 0.625F, var4 + 0.375F, 0.6F, var12);
                break;
            case 2:
                this.field_2054 = 1;
                this.field_2055 = 2;
                this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 0.25);
                this.renderCube(var1, var2, var3, var4);
                this.method_1454(var2 + 0.375F, var2 + 0.375F, var3 + 0.625F, var3 + 0.375F, var4 + 0.25F, var4 + 0.25F + var11, 0.6F, var12);
                this.method_1454(var2 + 0.625F, var2 + 0.625F, var3 + 0.375F, var3 + 0.625F, var4 + 0.25F, var4 + 0.25F + var11, 0.6F, var12);
                this.method_1454(var2 + 0.375F, var2 + 0.625F, var3 + 0.375F, var3 + 0.375F, var4 + 0.25F, var4 + 0.25F + var11, 0.5F, var12);
                this.method_1454(var2 + 0.625F, var2 + 0.375F, var3 + 0.625F, var3 + 0.625F, var4 + 0.25F, var4 + 0.25F + var11, 1.0F, var12);
                break;
            case 3:
                this.field_2054 = 2;
                this.field_2055 = 1;
                this.field_2056 = 3;
                this.field_2057 = 3;
                this.method_4311(0.0, 0.0, 0.75, 1.0, 1.0, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_1454(var2 + 0.375F, var2 + 0.375F, var3 + 0.625F, var3 + 0.375F, var4 - 0.25F + 1.0F - var11, var4 - 0.25F + 1.0F, 0.6F, var12);
                this.method_1454(var2 + 0.625F, var2 + 0.625F, var3 + 0.375F, var3 + 0.625F, var4 - 0.25F + 1.0F - var11, var4 - 0.25F + 1.0F, 0.6F, var12);
                this.method_1454(var2 + 0.375F, var2 + 0.625F, var3 + 0.375F, var3 + 0.375F, var4 - 0.25F + 1.0F - var11, var4 - 0.25F + 1.0F, 0.5F, var12);
                this.method_1454(var2 + 0.625F, var2 + 0.375F, var3 + 0.625F, var3 + 0.625F, var4 - 0.25F + 1.0F - var11, var4 - 0.25F + 1.0F, 1.0F, var12);
                break;
            case 4:
                this.field_2052 = 1;
                this.field_2053 = 2;
                this.field_2056 = 2;
                this.field_2057 = 1;
                this.method_4311(0.0, 0.0, 0.0, 0.25, 1.0, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_1460(var2 + 0.25F, var2 + 0.25F + var11, var3 + 0.375F, var3 + 0.375F, var4 + 0.625F, var4 + 0.375F, 0.5F, var12);
                this.method_1460(var2 + 0.25F, var2 + 0.25F + var11, var3 + 0.625F, var3 + 0.625F, var4 + 0.375F, var4 + 0.625F, 1.0F, var12);
                this.method_1460(var2 + 0.25F, var2 + 0.25F + var11, var3 + 0.375F, var3 + 0.625F, var4 + 0.375F, var4 + 0.375F, 0.6F, var12);
                this.method_1460(var2 + 0.25F, var2 + 0.25F + var11, var3 + 0.625F, var3 + 0.375F, var4 + 0.625F, var4 + 0.625F, 0.6F, var12);
                break;
            case 5:
                this.field_2052 = 2;
                this.field_2053 = 1;
                this.field_2056 = 1;
                this.field_2057 = 2;
                this.method_4311(0.75, 0.0, 0.0, 1.0, 1.0, 1.0);
                this.renderCube(var1, var2, var3, var4);
                this.method_1460(var2 - 0.25F + 1.0F - var11, var2 - 0.25F + 1.0F, var3 + 0.375F, var3 + 0.375F, var4 + 0.625F, var4 + 0.375F, 0.5F, var12);
                this.method_1460(var2 - 0.25F + 1.0F - var11, var2 - 0.25F + 1.0F, var3 + 0.625F, var3 + 0.625F, var4 + 0.375F, var4 + 0.625F, 1.0F, var12);
                this.method_1460(var2 - 0.25F + 1.0F - var11, var2 - 0.25F + 1.0F, var3 + 0.375F, var3 + 0.625F, var4 + 0.375F, var4 + 0.375F, 0.6F, var12);
                this.method_1460(var2 - 0.25F + 1.0F - var11, var2 - 0.25F + 1.0F, var3 + 0.625F, var3 + 0.375F, var4 + 0.625F, var4 + 0.625F, 0.6F, var12);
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
        boolean var9 = this.method_5165();
        if (!var9) {
            this.method_5164(this.method_5166(Blocks.COBBLESTONE));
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
            this.method_1431();
        }

        var8.setLight(var1.getLight(this.world, var2, var3, var4));
        var8.color(1.0F, 1.0F, 1.0F);
        Texture var13 = this.method_5160(var1, 0);
        if (this.method_5165()) {
            var13 = this.field_5946;
        }

        double var14 = var13.getMinU();
        double var16 = var13.getMinV();
        double var18 = var13.getMaxU();
        double var20 = var13.getMaxV();
        Vec3d[] var22 = new Vec3d[8];
        float var23 = 0.0625F;
        float var24 = 0.0625F;
        float var25 = 0.625F;
        var22[0] = this.world.method_22399().method_22408(-var23, 0.0, -var24);
        var22[1] = this.world.method_22399().method_22408(var23, 0.0, -var24);
        var22[2] = this.world.method_22399().method_22408(var23, 0.0, var24);
        var22[3] = this.world.method_22399().method_22408(-var23, 0.0, var24);
        var22[4] = this.world.method_22399().method_22408(-var23, var25, -var24);
        var22[5] = this.world.method_22399().method_22408(var23, var25, -var24);
        var22[6] = this.world.method_22399().method_22408(var23, var25, var24);
        var22[7] = this.world.method_22399().method_22408(-var23, var25, var24);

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
                var14 = var13.getFrameU(7.0);
                var16 = var13.getFrameV(6.0);
                var18 = var13.getFrameU(9.0);
                var20 = var13.getFrameV(8.0);
            } else if (var30 == 2) {
                var14 = var13.getFrameU(7.0);
                var16 = var13.getFrameV(6.0);
                var18 = var13.getFrameU(9.0);
                var20 = var13.getMaxV();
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

    public boolean renderTripwireHook(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = this.world.getBlockData(var2, var3, var4);
        int var7 = var6 & 3;
        boolean var8 = (var6 & 4) == 4;
        boolean var9 = (var6 & 8) == 8;
        boolean var10 = !World.canBuildOnTopOfBlock(this.world, var2, var3 - 1, var4);
        boolean var11 = this.method_5165();
        if (!var11) {
            this.method_5164(this.method_5166(Blocks.PLANKS));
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
            this.method_1431();
        }

        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        Texture var17 = this.method_5160(var1, 0);
        if (this.method_5165()) {
            var17 = this.field_5946;
        }

        double var18 = var17.getMinU();
        double var20 = var17.getMinV();
        double var22 = var17.getMaxU();
        double var24 = var17.getMaxV();
        Vec3d[] var26 = new Vec3d[8];
        float var27 = 0.046875F;
        float var28 = 0.046875F;
        float var29 = 0.3125F;
        var26[0] = this.world.method_22399().method_22408(-var27, 0.0, -var28);
        var26[1] = this.world.method_22399().method_22408(var27, 0.0, -var28);
        var26[2] = this.world.method_22399().method_22408(var27, 0.0, var28);
        var26[3] = this.world.method_22399().method_22408(-var27, 0.0, var28);
        var26[4] = this.world.method_22399().method_22408(-var27, var29, -var28);
        var26[5] = this.world.method_22399().method_22408(var27, var29, -var28);
        var26[6] = this.world.method_22399().method_22408(var27, var29, var28);
        var26[7] = this.world.method_22399().method_22408(-var27, var29, var28);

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
                var18 = var17.getFrameU(var34);
                var20 = var17.getFrameV(var36);
                var22 = var17.getFrameU(var35);
                var24 = var17.getFrameV(var36 + 2);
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
                var18 = var17.getFrameU(var34);
                var20 = var17.getFrameV(var36);
                var22 = var17.getFrameU(var35);
                var24 = var17.getFrameV(var37);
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
        var26[0] = this.world.method_22399().method_22408(-var61, 0.0, -var39);
        var26[1] = this.world.method_22399().method_22408(var61, 0.0, -var39);
        var26[2] = this.world.method_22399().method_22408(var61, 0.0, var39);
        var26[3] = this.world.method_22399().method_22408(-var61, 0.0, var39);
        var26[4] = this.world.method_22399().method_22408(-var61, var40, -var39);
        var26[5] = this.world.method_22399().method_22408(var61, var40, -var39);
        var26[6] = this.world.method_22399().method_22408(var61, var40, var39);
        var26[7] = this.world.method_22399().method_22408(-var61, var40, var39);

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
                var18 = var17.getFrameU(var62);
                var20 = var17.getFrameV(var43);
                var22 = var17.getFrameU(var42);
                var24 = var17.getFrameV(var44);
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
                var18 = var17.getFrameU(var62);
                var20 = var17.getFrameV(var43);
                var22 = var17.getFrameU(var42);
                var24 = var17.getFrameV(var43 + 2);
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
            double var50 = var17.getMinU();
            double var52 = var17.getFrameV(var8 ? 2.0 : 0.0);
            double var54 = var17.getMaxU();
            double var56 = var17.getFrameV(var8 ? 4.0 : 2.0);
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

    public boolean renderTripwire(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        Texture var6 = this.method_5160(var1, 0);
        int var7 = this.world.getBlockData(var2, var3, var4);
        boolean var8 = (var7 & 4) == 4;
        boolean var9 = (var7 & 2) == 2;
        if (this.method_5165()) {
            var6 = this.field_5946;
        }

        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        double var10 = var6.getMinU();
        double var12 = var6.getFrameV(var8 ? 2.0 : 0.0);
        double var14 = var6.getMaxU();
        double var16 = var6.getFrameV(var8 ? 4.0 : 2.0);
        double var18 = (var9 ? 3.5F : 1.5F) / 16.0;
        boolean var20 = TripwireBlock.method_500(this.world, var2, var3, var4, var7, 1);
        boolean var21 = TripwireBlock.method_500(this.world, var2, var3, var4, var7, 3);
        boolean var22 = TripwireBlock.method_500(this.world, var2, var3, var4, var7, 2);
        boolean var23 = TripwireBlock.method_500(this.world, var2, var3, var4, var7, 0);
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

    public boolean method_5153(FireBlock var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        Texture var6 = var1.method_4772(0);
        Texture var7 = var1.method_4772(1);
        Texture var8 = var6;
        if (this.method_5165()) {
            var8 = this.field_5946;
        }

        var5.color(1.0F, 1.0F, 1.0F);
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        double var9 = var8.getMinU();
        double var11 = var8.getMinV();
        double var13 = var8.getMaxU();
        double var15 = var8.getMaxV();
        float var17 = 1.4F;
        if (!World.canBuildOnTopOfBlock(this.world, var2, var3 - 1, var4) && !Blocks.FIRE.method_317(this.world, var2, var3 - 1, var4)) {
            float var65 = 0.2F;
            float var19 = 0.0625F;
            if ((var2 + var3 + var4 & 1) == 1) {
                var8 = var7;
                var9 = var8.getMinU();
                var11 = var8.getMinV();
                var13 = var8.getMaxU();
                var15 = var8.getMaxV();
            }

            if ((var2 / 2 + var3 / 2 + var4 / 2 & 1) == 1) {
                double var67 = var13;
                var13 = var9;
                var9 = var67;
            }

            if (Blocks.FIRE.method_317(this.world, var2 - 1, var3, var4)) {
                var5.vertex(var2 + var65, var3 + var17 + var19, var4 + 1, var13, var11);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1, var13, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + var65, var3 + var17 + var19, var4 + 0, var9, var11);
                var5.vertex(var2 + var65, var3 + var17 + var19, var4 + 0, var9, var11);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1, var13, var15);
                var5.vertex(var2 + var65, var3 + var17 + var19, var4 + 1, var13, var11);
            }

            if (Blocks.FIRE.method_317(this.world, var2 + 1, var3, var4)) {
                var5.vertex(var2 + 1 - var65, var3 + var17 + var19, var4 + 0, var9, var11);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 1, var13, var15);
                var5.vertex(var2 + 1 - var65, var3 + var17 + var19, var4 + 1, var13, var11);
                var5.vertex(var2 + 1 - var65, var3 + var17 + var19, var4 + 1, var13, var11);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 1, var13, var15);
                var5.vertex(var2 + 1 - 0, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 1 - var65, var3 + var17 + var19, var4 + 0, var9, var11);
            }

            if (Blocks.FIRE.method_317(this.world, var2, var3, var4 - 1)) {
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + var65, var13, var11);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var13, var15);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + var65, var9, var11);
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + var65, var9, var11);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 0, var9, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 0, var13, var15);
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + var65, var13, var11);
            }

            if (Blocks.FIRE.method_317(this.world, var2, var3, var4 + 1)) {
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + 1 - var65, var9, var11);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 1 - 0, var9, var15);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1 - 0, var13, var15);
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + 1 - var65, var13, var11);
                var5.vertex(var2 + 0, var3 + var17 + var19, var4 + 1 - var65, var13, var11);
                var5.vertex(var2 + 0, var3 + 0 + var19, var4 + 1 - 0, var13, var15);
                var5.vertex(var2 + 1, var3 + 0 + var19, var4 + 1 - 0, var9, var15);
                var5.vertex(var2 + 1, var3 + var17 + var19, var4 + 1 - var65, var9, var11);
            }

            if (Blocks.FIRE.method_317(this.world, var2, var3 + 1, var4)) {
                double var68 = var2 + 0.5 + 0.5;
                double var70 = var2 + 0.5 - 0.5;
                double var72 = var4 + 0.5 + 0.5;
                double var74 = var4 + 0.5 - 0.5;
                double var76 = var2 + 0.5 - 0.5;
                double var78 = var2 + 0.5 + 0.5;
                double var80 = var4 + 0.5 - 0.5;
                double var34 = var4 + 0.5 + 0.5;
                var8 = var6;
                var9 = var8.getMinU();
                var11 = var8.getMinV();
                var13 = var8.getMaxU();
                var15 = var8.getMaxV();
                var3++;
                var17 = -0.2F;
                if ((var2 + var3 + var4 & 1) == 0) {
                    var5.vertex(var76, var3 + var17, var4 + 0, var13, var11);
                    var5.vertex(var68, var3 + 0, var4 + 0, var13, var15);
                    var5.vertex(var68, var3 + 0, var4 + 1, var9, var15);
                    var5.vertex(var76, var3 + var17, var4 + 1, var9, var11);
                    var8 = var7;
                    var9 = var8.getMinU();
                    var11 = var8.getMinV();
                    var13 = var8.getMaxU();
                    var15 = var8.getMaxV();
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
                    var9 = var8.getMinU();
                    var11 = var8.getMinV();
                    var13 = var8.getMaxU();
                    var15 = var8.getMaxV();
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
            var9 = var8.getMinU();
            var11 = var8.getMinV();
            var13 = var8.getMaxU();
            var15 = var8.getMaxV();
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
            var9 = var8.getMinU();
            var11 = var8.getMinV();
            var13 = var8.getMaxU();
            var15 = var8.getMaxV();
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

    public boolean renderRedstone(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = this.world.getBlockData(var2, var3, var4);
        Texture var7 = RedstoneWireBlock.method_4784("cross");
        Texture var8 = RedstoneWireBlock.method_4784("line");
        Texture var9 = RedstoneWireBlock.method_4784("cross_overlay");
        Texture var10 = RedstoneWireBlock.method_4784("line_overlay");
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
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
        boolean var19 = RedstoneWireBlock.method_373(this.world, var2 - 1, var3, var4, 1)
            || !this.world.getBlock(var2 - 1, var3, var4).isNormalBlock() && RedstoneWireBlock.method_373(this.world, var2 - 1, var3 - 1, var4, -1);
        boolean var20 = RedstoneWireBlock.method_373(this.world, var2 + 1, var3, var4, 3)
            || !this.world.getBlock(var2 + 1, var3, var4).isNormalBlock() && RedstoneWireBlock.method_373(this.world, var2 + 1, var3 - 1, var4, -1);
        boolean var21 = RedstoneWireBlock.method_373(this.world, var2, var3, var4 - 1, 2)
            || !this.world.getBlock(var2, var3, var4 - 1).isNormalBlock() && RedstoneWireBlock.method_373(this.world, var2, var3 - 1, var4 - 1, -1);
        boolean var22 = RedstoneWireBlock.method_373(this.world, var2, var3, var4 + 1, 0)
            || !this.world.getBlock(var2, var3, var4 + 1).isNormalBlock() && RedstoneWireBlock.method_373(this.world, var2, var3 - 1, var4 + 1, -1);
        if (!this.world.getBlock(var2, var3 + 1, var4).isNormalBlock()) {
            if (this.world.getBlock(var2 - 1, var3, var4).isNormalBlock() && RedstoneWireBlock.method_373(this.world, var2 - 1, var3 + 1, var4, -1)) {
                var19 = true;
            }

            if (this.world.getBlock(var2 + 1, var3, var4).isNormalBlock() && RedstoneWireBlock.method_373(this.world, var2 + 1, var3 + 1, var4, -1)) {
                var20 = true;
            }

            if (this.world.getBlock(var2, var3, var4 - 1).isNormalBlock() && RedstoneWireBlock.method_373(this.world, var2, var3 + 1, var4 - 1, -1)) {
                var21 = true;
            }

            if (this.world.getBlock(var2, var3, var4 + 1).isNormalBlock() && RedstoneWireBlock.method_373(this.world, var2, var3 + 1, var4 + 1, -1)) {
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

            var5.vertex(var24, var3 + 0.015625, var26, var7.getFrameU(var30), var7.getFrameV(var31));
            var5.vertex(var24, var3 + 0.015625, var25, var7.getFrameU(var30), var7.getFrameV(var29));
            var5.vertex(var23, var3 + 0.015625, var25, var7.getFrameU(var28), var7.getFrameV(var29));
            var5.vertex(var23, var3 + 0.015625, var26, var7.getFrameU(var28), var7.getFrameV(var31));
            var5.color(1.0F, 1.0F, 1.0F);
            var5.vertex(var24, var3 + 0.015625, var26, var9.getFrameU(var30), var9.getFrameV(var31));
            var5.vertex(var24, var3 + 0.015625, var25, var9.getFrameU(var30), var9.getFrameV(var29));
            var5.vertex(var23, var3 + 0.015625, var25, var9.getFrameU(var28), var9.getFrameV(var29));
            var5.vertex(var23, var3 + 0.015625, var26, var9.getFrameU(var28), var9.getFrameV(var31));
        } else if (var27 == 1) {
            var5.vertex(var24, var3 + 0.015625, var26, var8.getMaxU(), var8.getMaxV());
            var5.vertex(var24, var3 + 0.015625, var25, var8.getMaxU(), var8.getMinV());
            var5.vertex(var23, var3 + 0.015625, var25, var8.getMinU(), var8.getMinV());
            var5.vertex(var23, var3 + 0.015625, var26, var8.getMinU(), var8.getMaxV());
            var5.color(1.0F, 1.0F, 1.0F);
            var5.vertex(var24, var3 + 0.015625, var26, var10.getMaxU(), var10.getMaxV());
            var5.vertex(var24, var3 + 0.015625, var25, var10.getMaxU(), var10.getMinV());
            var5.vertex(var23, var3 + 0.015625, var25, var10.getMinU(), var10.getMinV());
            var5.vertex(var23, var3 + 0.015625, var26, var10.getMinU(), var10.getMaxV());
        } else {
            var5.vertex(var24, var3 + 0.015625, var26, var8.getMaxU(), var8.getMaxV());
            var5.vertex(var24, var3 + 0.015625, var25, var8.getMinU(), var8.getMaxV());
            var5.vertex(var23, var3 + 0.015625, var25, var8.getMinU(), var8.getMinV());
            var5.vertex(var23, var3 + 0.015625, var26, var8.getMaxU(), var8.getMinV());
            var5.color(1.0F, 1.0F, 1.0F);
            var5.vertex(var24, var3 + 0.015625, var26, var10.getMaxU(), var10.getMaxV());
            var5.vertex(var24, var3 + 0.015625, var25, var10.getMinU(), var10.getMaxV());
            var5.vertex(var23, var3 + 0.015625, var25, var10.getMinU(), var10.getMinV());
            var5.vertex(var23, var3 + 0.015625, var26, var10.getMaxU(), var10.getMinV());
        }

        if (!this.world.getBlock(var2, var3 + 1, var4).isNormalBlock()) {
            float var33 = 0.021875F;
            if (this.world.getBlock(var2 - 1, var3, var4).isNormalBlock() && this.world.getBlock(var2 - 1, var3 + 1, var4) == Blocks.REDSTONE_WIRE) {
                var5.color(var12, var13, var14);
                var5.vertex(var2 + 0.015625, var3 + 1 + 0.021875F, var4 + 1, var8.getMaxU(), var8.getMinV());
                var5.vertex(var2 + 0.015625, var3 + 0, var4 + 1, var8.getMinU(), var8.getMinV());
                var5.vertex(var2 + 0.015625, var3 + 0, var4 + 0, var8.getMinU(), var8.getMaxV());
                var5.vertex(var2 + 0.015625, var3 + 1 + 0.021875F, var4 + 0, var8.getMaxU(), var8.getMaxV());
                var5.color(1.0F, 1.0F, 1.0F);
                var5.vertex(var2 + 0.015625, var3 + 1 + 0.021875F, var4 + 1, var10.getMaxU(), var10.getMinV());
                var5.vertex(var2 + 0.015625, var3 + 0, var4 + 1, var10.getMinU(), var10.getMinV());
                var5.vertex(var2 + 0.015625, var3 + 0, var4 + 0, var10.getMinU(), var10.getMaxV());
                var5.vertex(var2 + 0.015625, var3 + 1 + 0.021875F, var4 + 0, var10.getMaxU(), var10.getMaxV());
            }

            if (this.world.getBlock(var2 + 1, var3, var4).isNormalBlock() && this.world.getBlock(var2 + 1, var3 + 1, var4) == Blocks.REDSTONE_WIRE) {
                var5.color(var12, var13, var14);
                var5.vertex(var2 + 1 - 0.015625, var3 + 0, var4 + 1, var8.getMinU(), var8.getMaxV());
                var5.vertex(var2 + 1 - 0.015625, var3 + 1 + 0.021875F, var4 + 1, var8.getMaxU(), var8.getMaxV());
                var5.vertex(var2 + 1 - 0.015625, var3 + 1 + 0.021875F, var4 + 0, var8.getMaxU(), var8.getMinV());
                var5.vertex(var2 + 1 - 0.015625, var3 + 0, var4 + 0, var8.getMinU(), var8.getMinV());
                var5.color(1.0F, 1.0F, 1.0F);
                var5.vertex(var2 + 1 - 0.015625, var3 + 0, var4 + 1, var10.getMinU(), var10.getMaxV());
                var5.vertex(var2 + 1 - 0.015625, var3 + 1 + 0.021875F, var4 + 1, var10.getMaxU(), var10.getMaxV());
                var5.vertex(var2 + 1 - 0.015625, var3 + 1 + 0.021875F, var4 + 0, var10.getMaxU(), var10.getMinV());
                var5.vertex(var2 + 1 - 0.015625, var3 + 0, var4 + 0, var10.getMinU(), var10.getMinV());
            }

            if (this.world.getBlock(var2, var3, var4 - 1).isNormalBlock() && this.world.getBlock(var2, var3 + 1, var4 - 1) == Blocks.REDSTONE_WIRE) {
                var5.color(var12, var13, var14);
                var5.vertex(var2 + 1, var3 + 0, var4 + 0.015625, var8.getMinU(), var8.getMaxV());
                var5.vertex(var2 + 1, var3 + 1 + 0.021875F, var4 + 0.015625, var8.getMaxU(), var8.getMaxV());
                var5.vertex(var2 + 0, var3 + 1 + 0.021875F, var4 + 0.015625, var8.getMaxU(), var8.getMinV());
                var5.vertex(var2 + 0, var3 + 0, var4 + 0.015625, var8.getMinU(), var8.getMinV());
                var5.color(1.0F, 1.0F, 1.0F);
                var5.vertex(var2 + 1, var3 + 0, var4 + 0.015625, var10.getMinU(), var10.getMaxV());
                var5.vertex(var2 + 1, var3 + 1 + 0.021875F, var4 + 0.015625, var10.getMaxU(), var10.getMaxV());
                var5.vertex(var2 + 0, var3 + 1 + 0.021875F, var4 + 0.015625, var10.getMaxU(), var10.getMinV());
                var5.vertex(var2 + 0, var3 + 0, var4 + 0.015625, var10.getMinU(), var10.getMinV());
            }

            if (this.world.getBlock(var2, var3, var4 + 1).isNormalBlock() && this.world.getBlock(var2, var3 + 1, var4 + 1) == Blocks.REDSTONE_WIRE) {
                var5.color(var12, var13, var14);
                var5.vertex(var2 + 1, var3 + 1 + 0.021875F, var4 + 1 - 0.015625, var8.getMaxU(), var8.getMinV());
                var5.vertex(var2 + 1, var3 + 0, var4 + 1 - 0.015625, var8.getMinU(), var8.getMinV());
                var5.vertex(var2 + 0, var3 + 0, var4 + 1 - 0.015625, var8.getMinU(), var8.getMaxV());
                var5.vertex(var2 + 0, var3 + 1 + 0.021875F, var4 + 1 - 0.015625, var8.getMaxU(), var8.getMaxV());
                var5.color(1.0F, 1.0F, 1.0F);
                var5.vertex(var2 + 1, var3 + 1 + 0.021875F, var4 + 1 - 0.015625, var10.getMaxU(), var10.getMinV());
                var5.vertex(var2 + 1, var3 + 0, var4 + 1 - 0.015625, var10.getMinU(), var10.getMinV());
                var5.vertex(var2 + 0, var3 + 0, var4 + 1 - 0.015625, var10.getMinU(), var10.getMaxV());
                var5.vertex(var2 + 0, var3 + 1 + 0.021875F, var4 + 1 - 0.015625, var10.getMaxU(), var10.getMaxV());
            }
        }

        return true;
    }

    public boolean method_5149(AbstractRailBlock var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = this.world.getBlockData(var2, var3, var4);
        Texture var7 = this.method_5161(var1, 0, var6);
        if (this.method_5165()) {
            var7 = this.field_5946;
        }

        if (var1.isForbidCurves()) {
            var6 &= 7;
        }

        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        double var8 = var7.getMinU();
        double var10 = var7.getMinV();
        double var12 = var7.getMaxU();
        double var14 = var7.getMaxV();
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

    public boolean renderLadder(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        Texture var6 = this.method_5160(var1, 0);
        if (this.method_5165()) {
            var6 = this.field_5946;
        }

        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        var5.color(1.0F, 1.0F, 1.0F);
        double var7 = var6.getMinU();
        double var9 = var6.getMinV();
        double var11 = var6.getMaxU();
        double var13 = var6.getMaxV();
        int var15 = this.world.getBlockData(var2, var3, var4);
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

    public boolean renderVines(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        Texture var6 = this.method_5160(var1, 0);
        if (this.method_5165()) {
            var6 = this.field_5946;
        }

        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        int var7 = var1.getTint(this.world, var2, var3, var4);
        float var8 = (var7 >> 16 & 0xFF) / 255.0F;
        float var9 = (var7 >> 8 & 0xFF) / 255.0F;
        float var10 = (var7 & 0xFF) / 255.0F;
        var5.color(var8, var9, var10);
        double var18 = var6.getMinU();
        double var19 = var6.getMinV();
        double var11 = var6.getMaxU();
        double var13 = var6.getMaxV();
        double var15 = 0.05F;
        int var17 = this.world.getBlockData(var2, var3, var4);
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

        if (this.world.getBlock(var2, var3 + 1, var4).isNormalBlock()) {
            var5.vertex(var2 + 1, var3 + 1 - var15, var4 + 0, var18, var19);
            var5.vertex(var2 + 1, var3 + 1 - var15, var4 + 1, var18, var13);
            var5.vertex(var2 + 0, var3 + 1 - var15, var4 + 1, var11, var13);
            var5.vertex(var2 + 0, var3 + 1 - var15, var4 + 0, var11, var19);
        }

        return true;
    }

    public boolean method_6872(Block var1, int var2, int var3, int var4) {
        int var5 = this.world.getMaxBuildHeight();
        Tessellator var6 = Tessellator.INSTANCE;
        var6.setLight(var1.getLight(this.world, var2, var3, var4));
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

        var6.color(var8, var9, var10);
        boolean var67 = var1 instanceof StainedGlassPaneBlock;
        Texture var65;
        Texture var66;
        if (this.method_5165()) {
            var65 = this.field_5946;
            var66 = this.field_5946;
        } else {
            int var14 = this.world.getBlockData(var2, var3, var4);
            var65 = this.method_5161(var1, 0, var14);
            var66 = var67 ? ((StainedGlassPaneBlock)var1).method_6511(var14) : ((PaneBlock)var1).method_391();
        }

        double var68 = var65.getMinU();
        double var16 = var65.getFrameU(7.0);
        double var18 = var65.getFrameU(9.0);
        double var20 = var65.getMaxU();
        double var22 = var65.getMinV();
        double var24 = var65.getMaxV();
        double var26 = var66.getFrameU(7.0);
        double var28 = var66.getFrameU(9.0);
        double var30 = var66.getMinV();
        double var32 = var66.getMaxV();
        double var34 = var66.getFrameV(7.0);
        double var36 = var66.getFrameV(9.0);
        double var38 = var2;
        double var40 = var2 + 1;
        double var42 = var4;
        double var44 = var4 + 1;
        double var46 = var2 + 0.5 - 0.0625;
        double var48 = var2 + 0.5 + 0.0625;
        double var50 = var4 + 0.5 - 0.0625;
        double var52 = var4 + 0.5 + 0.0625;
        boolean var54 = var67
            ? ((StainedGlassPaneBlock)var1).canConnectToGlass(this.world.getBlock(var2, var3, var4 - 1))
            : ((PaneBlock)var1).canConnectToGlass(this.world.getBlock(var2, var3, var4 - 1));
        boolean var55 = var67
            ? ((StainedGlassPaneBlock)var1).canConnectToGlass(this.world.getBlock(var2, var3, var4 + 1))
            : ((PaneBlock)var1).canConnectToGlass(this.world.getBlock(var2, var3, var4 + 1));
        boolean var56 = var67
            ? ((StainedGlassPaneBlock)var1).canConnectToGlass(this.world.getBlock(var2 - 1, var3, var4))
            : ((PaneBlock)var1).canConnectToGlass(this.world.getBlock(var2 - 1, var3, var4));
        boolean var57 = var67
            ? ((StainedGlassPaneBlock)var1).canConnectToGlass(this.world.getBlock(var2 + 1, var3, var4))
            : ((PaneBlock)var1).canConnectToGlass(this.world.getBlock(var2 + 1, var3, var4));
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

    public boolean renderPane(PaneBlock var1, int var2, int var3, int var4) {
        int var5 = this.world.getMaxBuildHeight();
        Tessellator var6 = Tessellator.INSTANCE;
        var6.setLight(var1.getLight(this.world, var2, var3, var4));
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

        var6.color(var8, var9, var10);
        Texture var63;
        Texture var64;
        if (this.method_5165()) {
            var63 = this.field_5946;
            var64 = this.field_5946;
        } else {
            int var65 = this.world.getBlockData(var2, var3, var4);
            var63 = this.method_5161(var1, 0, var65);
            var64 = var1.method_391();
        }

        double var66 = var63.getMinU();
        double var15 = var63.getFrameU(8.0);
        double var17 = var63.getMaxU();
        double var19 = var63.getMinV();
        double var21 = var63.getMaxV();
        double var23 = var64.getFrameU(7.0);
        double var25 = var64.getFrameU(9.0);
        double var27 = var64.getMinV();
        double var29 = var64.getFrameV(8.0);
        double var31 = var64.getMaxV();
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
        boolean var53 = var1.canConnectToGlass(this.world.getBlock(var2, var3, var4 - 1));
        boolean var54 = var1.canConnectToGlass(this.world.getBlock(var2, var3, var4 + 1));
        boolean var55 = var1.canConnectToGlass(this.world.getBlock(var2 - 1, var3, var4));
        boolean var56 = var1.canConnectToGlass(this.world.getBlock(var2 + 1, var3, var4));
        boolean var57 = var1.shouldRenderSide(this.world, var2, var3 + 1, var4, 1);
        boolean var58 = var1.shouldRenderSide(this.world, var2, var3 - 1, var4, 0);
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

    public boolean renderCross(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        int var6 = var1.getTint(this.world, var2, var3, var4);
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

        Texture var23 = this.method_5161(var1, 0, this.world.getBlockData(var2, var3, var4));
        this.method_1445(var23, var18, var19, var14, 1.0F);
        return true;
    }

    public boolean method_6869(DoublePlantBlock var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        int var6 = var1.getTint(this.world, var2, var3, var4);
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
        int var18 = this.world.getBlockData(var2, var3, var4);
        int var19 = 0;
        boolean var20 = DoublePlantBlock.method_6475(var18);
        if (var20) {
            if (this.world.getBlock(var2, var3 - 1, var4) != var1) {
                return false;
            }

            var19 = DoublePlantBlock.method_6477(this.world.getBlockData(var2, var3 - 1, var4));
        } else {
            var19 = DoublePlantBlock.method_6477(var18);
        }

        Texture var21 = var1.method_6473(var20, var19);
        this.method_1445(var21, var60, var14, var16, 1.0F);
        if (var20 && var19 == 0) {
            Texture var22 = var1.field_7452[0];
            double var23 = Math.cos(var58 * 0.8) * Math.PI * 0.1;
            double var25 = Math.cos(var23);
            double var27 = Math.sin(var23);
            double var29 = var22.getMinU();
            double var31 = var22.getMinV();
            double var33 = var22.getMaxU();
            double var35 = var22.getMaxV();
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
            Texture var57 = var1.field_7452[1];
            var29 = var57.getMinU();
            var31 = var57.getMinV();
            var33 = var57.getMaxU();
            var35 = var57.getMaxV();
            var5.vertex(var60 + var53, var14 + 1.0, var16 + var55, var29, var35);
            var5.vertex(var60 + var49, var14 + 1.0, var16 + var51, var33, var35);
            var5.vertex(var60 + var45, var14 + 0.0, var16 + var47, var33, var31);
            var5.vertex(var60 + var41, var14 + 0.0, var16 + var43, var29, var31);
        }

        return true;
    }

    public boolean renderStem(Block var1, int var2, int var3, int var4) {
        StemBlock var5 = (StemBlock)var1;
        Tessellator var6 = Tessellator.INSTANCE;
        var6.setLight(var5.getLight(this.world, var2, var3, var4));
        int var7 = var5.getTint(this.world, var2, var3, var4);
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
        var5.onRender(this.world, var2, var3, var4);
        int var14 = var5.method_384(this.world, var2, var3, var4);
        if (var14 < 0) {
            this.method_1446(var5, this.world.getBlockData(var2, var3, var4), this.field_5187, var2, var3 - 0.0625F, var4);
        } else {
            this.method_1446(var5, this.world.getBlockData(var2, var3, var4), 0.5, var2, var3 - 0.0625F, var4);
            this.method_5157(var5, this.world.getBlockData(var2, var3, var4), var14, this.field_5187, var2, var3 - 0.0625F, var4);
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

    public void method_5158(Block var1, double var2, double var4, double var6, double var8, double var10, int var12) {
        Tessellator var13 = Tessellator.INSTANCE;
        Texture var14 = this.method_5161(var1, 0, var12);
        if (this.method_5165()) {
            var14 = this.field_5946;
        }

        double var15 = var14.getMinU();
        double var17 = var14.getMinV();
        double var19 = var14.getMaxU();
        double var21 = var14.getMaxV();
        double var23 = var14.getFrameU(7.0);
        double var25 = var14.getFrameV(6.0);
        double var27 = var14.getFrameU(9.0);
        double var29 = var14.getFrameV(8.0);
        double var31 = var14.getFrameU(7.0);
        double var33 = var14.getFrameV(13.0);
        double var35 = var14.getFrameU(9.0);
        double var37 = var14.getFrameV(15.0);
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

    public void method_1445(Texture var1, double var2, double var4, double var6, float var8) {
        Tessellator var9 = Tessellator.INSTANCE;
        if (this.method_5165()) {
            var1 = this.field_5946;
        }

        double var10 = var1.getMinU();
        double var12 = var1.getMinV();
        double var14 = var1.getMaxU();
        double var16 = var1.getMaxV();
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

    public void method_1446(Block var1, int var2, double var3, double var5, double var7, double var9) {
        Tessellator var11 = Tessellator.INSTANCE;
        Texture var12 = this.method_5161(var1, 0, var2);
        if (this.method_5165()) {
            var12 = this.field_5946;
        }

        double var13 = var12.getMinU();
        double var15 = var12.getMinV();
        double var17 = var12.getMaxU();
        double var19 = var12.getFrameV(var3 * 16.0);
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

    public boolean renderLilyPad(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        Texture var6 = this.method_5160(var1, 1);
        if (this.method_5165()) {
            var6 = this.field_5946;
        }

        float var7 = 0.015625F;
        double var8 = var6.getMinU();
        double var10 = var6.getMinV();
        double var12 = var6.getMaxU();
        double var14 = var6.getMaxV();
        long var16 = var2 * 3129871 ^ var4 * 116129781L ^ var3;
        var16 = var16 * var16 * 42317861L + var16 * 11L;
        int var18 = (int)(var16 >> 16 & 3L);
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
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

    public void method_5157(StemBlock var1, int var2, int var3, double var4, double var6, double var8, double var10) {
        Tessellator var12 = Tessellator.INSTANCE;
        Texture var13 = var1.method_4786();
        if (this.method_5165()) {
            var13 = this.field_5946;
        }

        double var14 = var13.getMinU();
        double var16 = var13.getMinV();
        double var18 = var13.getMaxU();
        double var20 = var13.getMaxV();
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

    public void method_1457(Block var1, int var2, double var3, double var5, double var7) {
        Tessellator var9 = Tessellator.INSTANCE;
        Texture var10 = this.method_5161(var1, 0, var2);
        if (this.method_5165()) {
            var10 = this.field_5946;
        }

        double var11 = var10.getMinU();
        double var13 = var10.getMinV();
        double var15 = var10.getMaxU();
        double var17 = var10.getMaxV();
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
        Material var22 = var1.getMaterial();
        int var23 = this.world.getBlockData(var2, var3, var4);
        double var24 = this.getFluidHeight(var2, var3, var4, var22);
        double var26 = this.getFluidHeight(var2, var3, var4 + 1, var22);
        double var28 = this.getFluidHeight(var2 + 1, var3, var4 + 1, var22);
        double var30 = this.getFluidHeight(var2 + 1, var3, var4, var22);
        double var32 = 0.001F;
        if (this.field_2051 || var10) {
            var13 = true;
            Texture var34 = this.method_5161(var1, 1, var23);
            float var35 = (float)AbstractFluidBlock.method_329(this.world, var2, var3, var4, var22);
            if (var35 > -999.0F) {
                var34 = this.method_5161(var1, 2, var23);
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
                var36 = var34.getFrameU(0.0);
                var44 = var34.getFrameV(0.0);
                var38 = var36;
                var46 = var34.getFrameV(16.0);
                var40 = var34.getFrameU(16.0);
                var48 = var46;
                var42 = var40;
                var50 = var44;
            } else {
                float var52 = MathHelper.sin(var35) * 0.25F;
                float var53 = MathHelper.cos(var35) * 0.25F;
                float var54 = 8.0F;
                var36 = var34.getFrameU(8.0F + (-var53 - var52) * 16.0F);
                var44 = var34.getFrameV(8.0F + (-var53 + var52) * 16.0F);
                var38 = var34.getFrameU(8.0F + (-var53 + var52) * 16.0F);
                var46 = var34.getFrameV(8.0F + (var53 + var52) * 16.0F);
                var40 = var34.getFrameU(8.0F + (var53 + var52) * 16.0F);
                var48 = var34.getFrameV(8.0F + (var53 - var52) * 16.0F);
                var42 = var34.getFrameU(8.0F + (var53 - var52) * 16.0F);
                var50 = var34.getFrameV(8.0F + (-var53 - var52) * 16.0F);
            }

            var5.setLight(var1.getLight(this.world, var2, var3, var4));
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

        if (this.field_2051 || var11) {
            var5.setLight(var1.getLight(this.world, var2, var3 - 1, var4));
            var5.color(var14, var14, var14);
            this.method_5159(var1, var2, var3 + var32, var4, this.method_5160(var1, 0));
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

            Texture var60 = this.method_5161(var1, var57 + 2, var23);
            if (this.field_2051 || var12[var57]) {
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
                float var51 = var60.getFrameU(0.0);
                float var61 = var60.getFrameU(8.0);
                float var62 = var60.getFrameV((1.0 - var39) * 16.0 * 0.5);
                float var63 = var60.getFrameV((1.0 - var41) * 16.0 * 0.5);
                float var55 = var60.getFrameV(8.0);
                var5.setLight(var1.getLight(this.world, var58, var59, var37));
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
            if (this.world.getBlock(var8, var9 + 1, var10).getMaterial() == var4) {
                return 1.0F;
            }

            Material var11 = this.world.getBlock(var8, var9, var10).getMaterial();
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
        var11.color(var7, var7, var7);
        this.method_5159(var1, -0.5, -0.5, -0.5, this.method_5161(var1, 0, var6));
        var11.color(var8, var8, var8);
        this.method_5167(var1, -0.5, -0.5, -0.5, this.method_5161(var1, 1, var6));
        var11.color(var9, var9, var9);
        this.method_5170(var1, -0.5, -0.5, -0.5, this.method_5161(var1, 2, var6));
        var11.color(var9, var9, var9);
        this.method_5171(var1, -0.5, -0.5, -0.5, this.method_5161(var1, 3, var6));
        var11.color(var10, var10, var10);
        this.method_5172(var1, -0.5, -0.5, -0.5, this.method_5161(var1, 4, var6));
        var11.color(var10, var10, var10);
        this.method_5173(var1, -0.5, -0.5, -0.5, this.method_5161(var1, 5, var6));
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

        if (!MinecraftClient.isAmbientOcclusionEnabled() || var1.getLightLevel() != 0) {
            return this.renderCubeNoAO(var1, var2, var3, var4, var6, var7, var8);
        } else {
            return this.field_5947 ? this.method_5168(var1, var2, var3, var4, var6, var7, var8) : this.renderCubeAO(var1, var2, var3, var4, var6, var7, var8);
        }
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

    public boolean method_5174(Block var1, int var2, int var3, int var4) {
        int var5 = this.world.getBlockData(var2, var3, var4);
        if (var5 == 3) {
            this.field_2052 = 1;
            this.field_2053 = 1;
            this.field_2056 = 1;
            this.field_2057 = 1;
        } else if (var5 == 4) {
            this.field_2054 = 1;
            this.field_2055 = 1;
        }

        boolean var6 = this.renderCube(var1, var2, var3, var4);
        this.field_2054 = 0;
        this.field_2052 = 0;
        this.field_2053 = 0;
        this.field_2055 = 0;
        this.field_2056 = 0;
        this.field_2057 = 0;
        return var6;
    }

    public boolean renderCubeAO(Block var1, int var2, int var3, int var4, float var5, float var6, float var7) {
        this.field_2058 = true;
        boolean var8 = false;
        float var9 = 0.0F;
        float var10 = 0.0F;
        float var11 = 0.0F;
        float var12 = 0.0F;
        boolean var13 = true;
        int var14 = var1.getLight(this.world, var2, var3, var4);
        Tessellator var15 = Tessellator.INSTANCE;
        var15.setLight(983055);
        if (this.method_5166(var1).getName().equals("grass_top")) {
            var13 = false;
        } else if (this.method_5165()) {
            var13 = false;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 - 1, var4, 0)) {
            if (this.field_5186 <= 0.0) {
                var3--;
            }

            this.field_1998 = var1.getLight(this.world, var2 - 1, var3, var4);
            this.field_2000 = var1.getLight(this.world, var2, var3, var4 - 1);
            this.field_2001 = var1.getLight(this.world, var2, var3, var4 + 1);
            this.field_2003 = var1.getLight(this.world, var2 + 1, var3, var4);
            this.field_2067 = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_2069 = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLightLevel();
            this.field_2070 = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLightLevel();
            this.field_1983 = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLightLevel();
            boolean var16 = this.world.getBlock(var2 + 1, var3 - 1, var4).isTranslucent();
            boolean var17 = this.world.getBlock(var2 - 1, var3 - 1, var4).isTranslucent();
            boolean var18 = this.world.getBlock(var2, var3 - 1, var4 + 1).isTranslucent();
            boolean var19 = this.world.getBlock(var2, var3 - 1, var4 - 1).isTranslucent();
            if (!var19 && !var17) {
                this.field_2066 = this.field_2067;
                this.field_1997 = this.field_1998;
            } else {
                this.field_2066 = this.world.getBlock(var2 - 1, var3, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_1997 = var1.getLight(this.world, var2 - 1, var3, var4 - 1);
            }

            if (!var18 && !var17) {
                this.field_2068 = this.field_2067;
                this.field_1999 = this.field_1998;
            } else {
                this.field_2068 = this.world.getBlock(var2 - 1, var3, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_1999 = var1.getLight(this.world, var2 - 1, var3, var4 + 1);
            }

            if (!var19 && !var16) {
                this.field_2071 = this.field_1983;
                this.field_2002 = this.field_2003;
            } else {
                this.field_2071 = this.world.getBlock(var2 + 1, var3, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_2002 = var1.getLight(this.world, var2 + 1, var3, var4 - 1);
            }

            if (!var18 && !var16) {
                this.field_1984 = this.field_1983;
                this.field_2004 = this.field_2003;
            } else {
                this.field_1984 = this.world.getBlock(var2 + 1, var3, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_2004 = var1.getLight(this.world, var2 + 1, var3, var4 + 1);
            }

            if (this.field_5186 <= 0.0) {
                var3++;
            }

            int var20 = var14;
            if (this.field_5186 <= 0.0 || !this.world.getBlock(var2, var3 - 1, var4).hasTransparency()) {
                var20 = var1.getLight(this.world, var2, var3 - 1, var4);
            }

            float var21 = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLightLevel();
            var9 = (this.field_2068 + this.field_2067 + this.field_2070 + var21) / 4.0F;
            var12 = (this.field_2070 + var21 + this.field_1984 + this.field_1983) / 4.0F;
            var11 = (var21 + this.field_2069 + this.field_1983 + this.field_2071) / 4.0F;
            var10 = (this.field_2067 + this.field_2066 + var21 + this.field_2069) / 4.0F;
            this.field_2034 = this.method_1433(this.field_1999, this.field_1998, this.field_2001, var20);
            this.field_2037 = this.method_1433(this.field_2001, this.field_2004, this.field_2003, var20);
            this.field_2036 = this.method_1433(this.field_2000, this.field_2003, this.field_2002, var20);
            this.field_2035 = this.method_1433(this.field_1998, this.field_1997, this.field_2000, var20);
            if (var13) {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = var5 * 0.5F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = var6 * 0.5F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = var7 * 0.5F;
            } else {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = 0.5F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = 0.5F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = 0.5F;
            }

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
            this.method_5159(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 0));
            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 + 1, var4, 1)) {
            if (this.field_5187 >= 1.0) {
                var3++;
            }

            this.field_2022 = var1.getLight(this.world, var2 - 1, var3, var4);
            this.field_2026 = var1.getLight(this.world, var2 + 1, var3, var4);
            this.field_2024 = var1.getLight(this.world, var2, var3, var4 - 1);
            this.field_2027 = var1.getLight(this.world, var2, var3, var4 + 1);
            this.field_1986 = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_1990 = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_1988 = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLightLevel();
            this.field_1991 = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLightLevel();
            boolean var47 = this.world.getBlock(var2 + 1, var3 + 1, var4).isTranslucent();
            boolean var52 = this.world.getBlock(var2 - 1, var3 + 1, var4).isTranslucent();
            boolean var57 = this.world.getBlock(var2, var3 + 1, var4 + 1).isTranslucent();
            boolean var62 = this.world.getBlock(var2, var3 + 1, var4 - 1).isTranslucent();
            if (!var62 && !var52) {
                this.field_1985 = this.field_1986;
                this.field_2021 = this.field_2022;
            } else {
                this.field_1985 = this.world.getBlock(var2 - 1, var3, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_2021 = var1.getLight(this.world, var2 - 1, var3, var4 - 1);
            }

            if (!var62 && !var47) {
                this.field_1989 = this.field_1990;
                this.field_2025 = this.field_2026;
            } else {
                this.field_1989 = this.world.getBlock(var2 + 1, var3, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_2025 = var1.getLight(this.world, var2 + 1, var3, var4 - 1);
            }

            if (!var57 && !var52) {
                this.field_1987 = this.field_1986;
                this.field_2023 = this.field_2022;
            } else {
                this.field_1987 = this.world.getBlock(var2 - 1, var3, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_2023 = var1.getLight(this.world, var2 - 1, var3, var4 + 1);
            }

            if (!var57 && !var47) {
                this.field_1992 = this.field_1990;
                this.field_2028 = this.field_2026;
            } else {
                this.field_1992 = this.world.getBlock(var2 + 1, var3, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_2028 = var1.getLight(this.world, var2 + 1, var3, var4 + 1);
            }

            if (this.field_5187 >= 1.0) {
                var3--;
            }

            int var67 = var14;
            if (this.field_5187 >= 1.0 || !this.world.getBlock(var2, var3 + 1, var4).hasTransparency()) {
                var67 = var1.getLight(this.world, var2, var3 + 1, var4);
            }

            float var72 = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLightLevel();
            var12 = (this.field_1987 + this.field_1986 + this.field_1991 + var72) / 4.0F;
            var9 = (this.field_1991 + var72 + this.field_1992 + this.field_1990) / 4.0F;
            var10 = (var72 + this.field_1988 + this.field_1990 + this.field_1989) / 4.0F;
            var11 = (this.field_1986 + this.field_1985 + var72 + this.field_1988) / 4.0F;
            this.field_2037 = this.method_1433(this.field_2023, this.field_2022, this.field_2027, var67);
            this.field_2034 = this.method_1433(this.field_2027, this.field_2028, this.field_2026, var67);
            this.field_2035 = this.method_1433(this.field_2024, this.field_2026, this.field_2025, var67);
            this.field_2036 = this.method_1433(this.field_2022, this.field_2021, this.field_2024, var67);
            this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = var5;
            this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = var6;
            this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = var7;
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
            this.method_5167(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 1));
            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 - 1, 2)) {
            if (this.field_5188 <= 0.0) {
                var4--;
            }

            this.field_1993 = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_2069 = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLightLevel();
            this.field_1988 = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLightLevel();
            this.field_1994 = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_2029 = var1.getLight(this.world, var2 - 1, var3, var4);
            this.field_2000 = var1.getLight(this.world, var2, var3 - 1, var4);
            this.field_2024 = var1.getLight(this.world, var2, var3 + 1, var4);
            this.field_2030 = var1.getLight(this.world, var2 + 1, var3, var4);
            boolean var48 = this.world.getBlock(var2 + 1, var3, var4 - 1).isTranslucent();
            boolean var53 = this.world.getBlock(var2 - 1, var3, var4 - 1).isTranslucent();
            boolean var58 = this.world.getBlock(var2, var3 + 1, var4 - 1).isTranslucent();
            boolean var63 = this.world.getBlock(var2, var3 - 1, var4 - 1).isTranslucent();
            if (!var53 && !var63) {
                this.field_2066 = this.field_1993;
                this.field_1997 = this.field_2029;
            } else {
                this.field_2066 = this.world.getBlock(var2 - 1, var3 - 1, var4).getAmbientOcclusionLightLevel();
                this.field_1997 = var1.getLight(this.world, var2 - 1, var3 - 1, var4);
            }

            if (!var53 && !var58) {
                this.field_1985 = this.field_1993;
                this.field_2021 = this.field_2029;
            } else {
                this.field_1985 = this.world.getBlock(var2 - 1, var3 + 1, var4).getAmbientOcclusionLightLevel();
                this.field_2021 = var1.getLight(this.world, var2 - 1, var3 + 1, var4);
            }

            if (!var48 && !var63) {
                this.field_2071 = this.field_1994;
                this.field_2002 = this.field_2030;
            } else {
                this.field_2071 = this.world.getBlock(var2 + 1, var3 - 1, var4).getAmbientOcclusionLightLevel();
                this.field_2002 = var1.getLight(this.world, var2 + 1, var3 - 1, var4);
            }

            if (!var48 && !var58) {
                this.field_1989 = this.field_1994;
                this.field_2025 = this.field_2030;
            } else {
                this.field_1989 = this.world.getBlock(var2 + 1, var3 + 1, var4).getAmbientOcclusionLightLevel();
                this.field_2025 = var1.getLight(this.world, var2 + 1, var3 + 1, var4);
            }

            if (this.field_5188 <= 0.0) {
                var4++;
            }

            int var68 = var14;
            if (this.field_5188 <= 0.0 || !this.world.getBlock(var2, var3, var4 - 1).hasTransparency()) {
                var68 = var1.getLight(this.world, var2, var3, var4 - 1);
            }

            float var73 = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLightLevel();
            var9 = (this.field_1993 + this.field_1985 + var73 + this.field_1988) / 4.0F;
            var10 = (var73 + this.field_1988 + this.field_1994 + this.field_1989) / 4.0F;
            var11 = (this.field_2069 + var73 + this.field_2071 + this.field_1994) / 4.0F;
            var12 = (this.field_2066 + this.field_1993 + this.field_2069 + var73) / 4.0F;
            this.field_2034 = this.method_1433(this.field_2029, this.field_2021, this.field_2024, var68);
            this.field_2035 = this.method_1433(this.field_2024, this.field_2030, this.field_2025, var68);
            this.field_2036 = this.method_1433(this.field_2000, this.field_2002, this.field_2030, var68);
            this.field_2037 = this.method_1433(this.field_1997, this.field_2029, this.field_2000, var68);
            if (var13) {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = var5 * 0.8F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = var6 * 0.8F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = var7 * 0.8F;
            } else {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = 0.8F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = 0.8F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = 0.8F;
            }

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
            Texture var22 = this.method_5163(var1, this.world, var2, var3, var4, 2);
            this.method_5170(var1, var2, var3, var4, var22);
            if (field_2047 && var22.getName().equals("grass_side") && !this.method_5165()) {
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
                this.method_5170(var1, var2, var3, var4, GrassBlock.method_4773());
            }

            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 + 1, 3)) {
            if (this.field_5189 >= 1.0) {
                var4++;
            }

            this.field_1995 = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_1996 = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_2070 = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLightLevel();
            this.field_1991 = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLightLevel();
            this.field_2031 = var1.getLight(this.world, var2 - 1, var3, var4);
            this.field_2032 = var1.getLight(this.world, var2 + 1, var3, var4);
            this.field_2001 = var1.getLight(this.world, var2, var3 - 1, var4);
            this.field_2027 = var1.getLight(this.world, var2, var3 + 1, var4);
            boolean var49 = this.world.getBlock(var2 + 1, var3, var4 + 1).isTranslucent();
            boolean var54 = this.world.getBlock(var2 - 1, var3, var4 + 1).isTranslucent();
            boolean var59 = this.world.getBlock(var2, var3 + 1, var4 + 1).isTranslucent();
            boolean var64 = this.world.getBlock(var2, var3 - 1, var4 + 1).isTranslucent();
            if (!var54 && !var64) {
                this.field_2068 = this.field_1995;
                this.field_1999 = this.field_2031;
            } else {
                this.field_2068 = this.world.getBlock(var2 - 1, var3 - 1, var4).getAmbientOcclusionLightLevel();
                this.field_1999 = var1.getLight(this.world, var2 - 1, var3 - 1, var4);
            }

            if (!var54 && !var59) {
                this.field_1987 = this.field_1995;
                this.field_2023 = this.field_2031;
            } else {
                this.field_1987 = this.world.getBlock(var2 - 1, var3 + 1, var4).getAmbientOcclusionLightLevel();
                this.field_2023 = var1.getLight(this.world, var2 - 1, var3 + 1, var4);
            }

            if (!var49 && !var64) {
                this.field_1984 = this.field_1996;
                this.field_2004 = this.field_2032;
            } else {
                this.field_1984 = this.world.getBlock(var2 + 1, var3 - 1, var4).getAmbientOcclusionLightLevel();
                this.field_2004 = var1.getLight(this.world, var2 + 1, var3 - 1, var4);
            }

            if (!var49 && !var59) {
                this.field_1992 = this.field_1996;
                this.field_2028 = this.field_2032;
            } else {
                this.field_1992 = this.world.getBlock(var2 + 1, var3 + 1, var4).getAmbientOcclusionLightLevel();
                this.field_2028 = var1.getLight(this.world, var2 + 1, var3 + 1, var4);
            }

            if (this.field_5189 >= 1.0) {
                var4--;
            }

            int var69 = var14;
            if (this.field_5189 >= 1.0 || !this.world.getBlock(var2, var3, var4 + 1).hasTransparency()) {
                var69 = var1.getLight(this.world, var2, var3, var4 + 1);
            }

            float var74 = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLightLevel();
            var9 = (this.field_1995 + this.field_1987 + var74 + this.field_1991) / 4.0F;
            var12 = (var74 + this.field_1991 + this.field_1996 + this.field_1992) / 4.0F;
            var11 = (this.field_2070 + var74 + this.field_1984 + this.field_1996) / 4.0F;
            var10 = (this.field_2068 + this.field_1995 + this.field_2070 + var74) / 4.0F;
            this.field_2034 = this.method_1433(this.field_2031, this.field_2023, this.field_2027, var69);
            this.field_2037 = this.method_1433(this.field_2027, this.field_2032, this.field_2028, var69);
            this.field_2036 = this.method_1433(this.field_2001, this.field_2004, this.field_2032, var69);
            this.field_2035 = this.method_1433(this.field_1999, this.field_2031, this.field_2001, var69);
            if (var13) {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = var5 * 0.8F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = var6 * 0.8F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = var7 * 0.8F;
            } else {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = 0.8F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = 0.8F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = 0.8F;
            }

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
            Texture var77 = this.method_5163(var1, this.world, var2, var3, var4, 3);
            this.method_5171(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 3));
            if (field_2047 && var77.getName().equals("grass_side") && !this.method_5165()) {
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
                this.method_5171(var1, var2, var3, var4, GrassBlock.method_4773());
            }

            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2 - 1, var3, var4, 4)) {
            if (this.field_5184 <= 0.0) {
                var2--;
            }

            this.field_2067 = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLightLevel();
            this.field_1993 = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLightLevel();
            this.field_1995 = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLightLevel();
            this.field_1986 = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLightLevel();
            this.field_1998 = var1.getLight(this.world, var2, var3 - 1, var4);
            this.field_2029 = var1.getLight(this.world, var2, var3, var4 - 1);
            this.field_2031 = var1.getLight(this.world, var2, var3, var4 + 1);
            this.field_2022 = var1.getLight(this.world, var2, var3 + 1, var4);
            boolean var50 = this.world.getBlock(var2 - 1, var3 + 1, var4).isTranslucent();
            boolean var55 = this.world.getBlock(var2 - 1, var3 - 1, var4).isTranslucent();
            boolean var60 = this.world.getBlock(var2 - 1, var3, var4 - 1).isTranslucent();
            boolean var65 = this.world.getBlock(var2 - 1, var3, var4 + 1).isTranslucent();
            if (!var60 && !var55) {
                this.field_2066 = this.field_1993;
                this.field_1997 = this.field_2029;
            } else {
                this.field_2066 = this.world.getBlock(var2, var3 - 1, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_1997 = var1.getLight(this.world, var2, var3 - 1, var4 - 1);
            }

            if (!var65 && !var55) {
                this.field_2068 = this.field_1995;
                this.field_1999 = this.field_2031;
            } else {
                this.field_2068 = this.world.getBlock(var2, var3 - 1, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_1999 = var1.getLight(this.world, var2, var3 - 1, var4 + 1);
            }

            if (!var60 && !var50) {
                this.field_1985 = this.field_1993;
                this.field_2021 = this.field_2029;
            } else {
                this.field_1985 = this.world.getBlock(var2, var3 + 1, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_2021 = var1.getLight(this.world, var2, var3 + 1, var4 - 1);
            }

            if (!var65 && !var50) {
                this.field_1987 = this.field_1995;
                this.field_2023 = this.field_2031;
            } else {
                this.field_1987 = this.world.getBlock(var2, var3 + 1, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_2023 = var1.getLight(this.world, var2, var3 + 1, var4 + 1);
            }

            if (this.field_5184 <= 0.0) {
                var2++;
            }

            int var70 = var14;
            if (this.field_5184 <= 0.0 || !this.world.getBlock(var2 - 1, var3, var4).hasTransparency()) {
                var70 = var1.getLight(this.world, var2 - 1, var3, var4);
            }

            float var75 = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLightLevel();
            var12 = (this.field_2067 + this.field_2068 + var75 + this.field_1995) / 4.0F;
            var9 = (var75 + this.field_1995 + this.field_1986 + this.field_1987) / 4.0F;
            var10 = (this.field_1993 + var75 + this.field_1985 + this.field_1986) / 4.0F;
            var11 = (this.field_2066 + this.field_2067 + this.field_1993 + var75) / 4.0F;
            this.field_2037 = this.method_1433(this.field_1998, this.field_1999, this.field_2031, var70);
            this.field_2034 = this.method_1433(this.field_2031, this.field_2022, this.field_2023, var70);
            this.field_2035 = this.method_1433(this.field_2029, this.field_2021, this.field_2022, var70);
            this.field_2036 = this.method_1433(this.field_1997, this.field_1998, this.field_2029, var70);
            if (var13) {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = var5 * 0.6F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = var6 * 0.6F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = var7 * 0.6F;
            } else {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = 0.6F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = 0.6F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = 0.6F;
            }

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
            Texture var78 = this.method_5163(var1, this.world, var2, var3, var4, 4);
            this.method_5172(var1, var2, var3, var4, var78);
            if (field_2047 && var78.getName().equals("grass_side") && !this.method_5165()) {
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
                this.method_5172(var1, var2, var3, var4, GrassBlock.method_4773());
            }

            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2 + 1, var3, var4, 5)) {
            if (this.field_5185 >= 1.0) {
                var2++;
            }

            this.field_1983 = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLightLevel();
            this.field_1994 = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLightLevel();
            this.field_1996 = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLightLevel();
            this.field_1990 = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLightLevel();
            this.field_2003 = var1.getLight(this.world, var2, var3 - 1, var4);
            this.field_2030 = var1.getLight(this.world, var2, var3, var4 - 1);
            this.field_2032 = var1.getLight(this.world, var2, var3, var4 + 1);
            this.field_2026 = var1.getLight(this.world, var2, var3 + 1, var4);
            boolean var51 = this.world.getBlock(var2 + 1, var3 + 1, var4).isTranslucent();
            boolean var56 = this.world.getBlock(var2 + 1, var3 - 1, var4).isTranslucent();
            boolean var61 = this.world.getBlock(var2 + 1, var3, var4 + 1).isTranslucent();
            boolean var66 = this.world.getBlock(var2 + 1, var3, var4 - 1).isTranslucent();
            if (!var56 && !var66) {
                this.field_2071 = this.field_1994;
                this.field_2002 = this.field_2030;
            } else {
                this.field_2071 = this.world.getBlock(var2, var3 - 1, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_2002 = var1.getLight(this.world, var2, var3 - 1, var4 - 1);
            }

            if (!var56 && !var61) {
                this.field_1984 = this.field_1996;
                this.field_2004 = this.field_2032;
            } else {
                this.field_1984 = this.world.getBlock(var2, var3 - 1, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_2004 = var1.getLight(this.world, var2, var3 - 1, var4 + 1);
            }

            if (!var51 && !var66) {
                this.field_1989 = this.field_1994;
                this.field_2025 = this.field_2030;
            } else {
                this.field_1989 = this.world.getBlock(var2, var3 + 1, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_2025 = var1.getLight(this.world, var2, var3 + 1, var4 - 1);
            }

            if (!var51 && !var61) {
                this.field_1992 = this.field_1996;
                this.field_2028 = this.field_2032;
            } else {
                this.field_1992 = this.world.getBlock(var2, var3 + 1, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_2028 = var1.getLight(this.world, var2, var3 + 1, var4 + 1);
            }

            if (this.field_5185 >= 1.0) {
                var2--;
            }

            int var71 = var14;
            if (this.field_5185 >= 1.0 || !this.world.getBlock(var2 + 1, var3, var4).hasTransparency()) {
                var71 = var1.getLight(this.world, var2 + 1, var3, var4);
            }

            float var76 = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLightLevel();
            var9 = (this.field_1983 + this.field_1984 + var76 + this.field_1996) / 4.0F;
            var10 = (this.field_2071 + this.field_1983 + this.field_1994 + var76) / 4.0F;
            var11 = (this.field_1994 + var76 + this.field_1989 + this.field_1990) / 4.0F;
            var12 = (var76 + this.field_1996 + this.field_1990 + this.field_1992) / 4.0F;
            this.field_2034 = this.method_1433(this.field_2003, this.field_2004, this.field_2032, var71);
            this.field_2037 = this.method_1433(this.field_2032, this.field_2026, this.field_2028, var71);
            this.field_2036 = this.method_1433(this.field_2030, this.field_2025, this.field_2026, var71);
            this.field_2035 = this.method_1433(this.field_2002, this.field_2003, this.field_2030, var71);
            if (var13) {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = var5 * 0.6F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = var6 * 0.6F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = var7 * 0.6F;
            } else {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = 0.6F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = 0.6F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = 0.6F;
            }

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
            Texture var79 = this.method_5163(var1, this.world, var2, var3, var4, 5);
            this.method_5173(var1, var2, var3, var4, var79);
            if (field_2047 && var79.getName().equals("grass_side") && !this.method_5165()) {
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
                this.method_5173(var1, var2, var3, var4, GrassBlock.method_4773());
            }

            var8 = true;
        }

        this.field_2058 = false;
        return var8;
    }

    public boolean method_5168(Block var1, int var2, int var3, int var4, float var5, float var6, float var7) {
        this.field_2058 = true;
        boolean var8 = false;
        float var9 = 0.0F;
        float var10 = 0.0F;
        float var11 = 0.0F;
        float var12 = 0.0F;
        boolean var13 = true;
        int var14 = var1.getLight(this.world, var2, var3, var4);
        Tessellator var15 = Tessellator.INSTANCE;
        var15.setLight(983055);
        if (this.method_5166(var1).getName().equals("grass_top")) {
            var13 = false;
        } else if (this.method_5165()) {
            var13 = false;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 - 1, var4, 0)) {
            if (this.field_5186 <= 0.0) {
                var3--;
            }

            this.field_1998 = var1.getLight(this.world, var2 - 1, var3, var4);
            this.field_2000 = var1.getLight(this.world, var2, var3, var4 - 1);
            this.field_2001 = var1.getLight(this.world, var2, var3, var4 + 1);
            this.field_2003 = var1.getLight(this.world, var2 + 1, var3, var4);
            this.field_2067 = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_2069 = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLightLevel();
            this.field_2070 = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLightLevel();
            this.field_1983 = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLightLevel();
            boolean var16 = this.world.getBlock(var2 + 1, var3 - 1, var4).isTranslucent();
            boolean var17 = this.world.getBlock(var2 - 1, var3 - 1, var4).isTranslucent();
            boolean var18 = this.world.getBlock(var2, var3 - 1, var4 + 1).isTranslucent();
            boolean var19 = this.world.getBlock(var2, var3 - 1, var4 - 1).isTranslucent();
            if (!var19 && !var17) {
                this.field_2066 = this.field_2067;
                this.field_1997 = this.field_1998;
            } else {
                this.field_2066 = this.world.getBlock(var2 - 1, var3, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_1997 = var1.getLight(this.world, var2 - 1, var3, var4 - 1);
            }

            if (!var18 && !var17) {
                this.field_2068 = this.field_2067;
                this.field_1999 = this.field_1998;
            } else {
                this.field_2068 = this.world.getBlock(var2 - 1, var3, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_1999 = var1.getLight(this.world, var2 - 1, var3, var4 + 1);
            }

            if (!var19 && !var16) {
                this.field_2071 = this.field_1983;
                this.field_2002 = this.field_2003;
            } else {
                this.field_2071 = this.world.getBlock(var2 + 1, var3, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_2002 = var1.getLight(this.world, var2 + 1, var3, var4 - 1);
            }

            if (!var18 && !var16) {
                this.field_1984 = this.field_1983;
                this.field_2004 = this.field_2003;
            } else {
                this.field_1984 = this.world.getBlock(var2 + 1, var3, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_2004 = var1.getLight(this.world, var2 + 1, var3, var4 + 1);
            }

            if (this.field_5186 <= 0.0) {
                var3++;
            }

            int var20 = var14;
            if (this.field_5186 <= 0.0 || !this.world.getBlock(var2, var3 - 1, var4).hasTransparency()) {
                var20 = var1.getLight(this.world, var2, var3 - 1, var4);
            }

            float var21 = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLightLevel();
            var9 = (this.field_2068 + this.field_2067 + this.field_2070 + var21) / 4.0F;
            var12 = (this.field_2070 + var21 + this.field_1984 + this.field_1983) / 4.0F;
            var11 = (var21 + this.field_2069 + this.field_1983 + this.field_2071) / 4.0F;
            var10 = (this.field_2067 + this.field_2066 + var21 + this.field_2069) / 4.0F;
            this.field_2034 = this.method_1433(this.field_1999, this.field_1998, this.field_2001, var20);
            this.field_2037 = this.method_1433(this.field_2001, this.field_2004, this.field_2003, var20);
            this.field_2036 = this.method_1433(this.field_2000, this.field_2003, this.field_2002, var20);
            this.field_2035 = this.method_1433(this.field_1998, this.field_1997, this.field_2000, var20);
            if (var13) {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = var5 * 0.5F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = var6 * 0.5F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = var7 * 0.5F;
            } else {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = 0.5F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = 0.5F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = 0.5F;
            }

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
            this.method_5159(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 0));
            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 + 1, var4, 1)) {
            if (this.field_5187 >= 1.0) {
                var3++;
            }

            this.field_2022 = var1.getLight(this.world, var2 - 1, var3, var4);
            this.field_2026 = var1.getLight(this.world, var2 + 1, var3, var4);
            this.field_2024 = var1.getLight(this.world, var2, var3, var4 - 1);
            this.field_2027 = var1.getLight(this.world, var2, var3, var4 + 1);
            this.field_1986 = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_1990 = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_1988 = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLightLevel();
            this.field_1991 = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLightLevel();
            boolean var54 = this.world.getBlock(var2 + 1, var3 + 1, var4).isTranslucent();
            boolean var59 = this.world.getBlock(var2 - 1, var3 + 1, var4).isTranslucent();
            boolean var64 = this.world.getBlock(var2, var3 + 1, var4 + 1).isTranslucent();
            boolean var69 = this.world.getBlock(var2, var3 + 1, var4 - 1).isTranslucent();
            if (!var69 && !var59) {
                this.field_1985 = this.field_1986;
                this.field_2021 = this.field_2022;
            } else {
                this.field_1985 = this.world.getBlock(var2 - 1, var3, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_2021 = var1.getLight(this.world, var2 - 1, var3, var4 - 1);
            }

            if (!var69 && !var54) {
                this.field_1989 = this.field_1990;
                this.field_2025 = this.field_2026;
            } else {
                this.field_1989 = this.world.getBlock(var2 + 1, var3, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_2025 = var1.getLight(this.world, var2 + 1, var3, var4 - 1);
            }

            if (!var64 && !var59) {
                this.field_1987 = this.field_1986;
                this.field_2023 = this.field_2022;
            } else {
                this.field_1987 = this.world.getBlock(var2 - 1, var3, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_2023 = var1.getLight(this.world, var2 - 1, var3, var4 + 1);
            }

            if (!var64 && !var54) {
                this.field_1992 = this.field_1990;
                this.field_2028 = this.field_2026;
            } else {
                this.field_1992 = this.world.getBlock(var2 + 1, var3, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_2028 = var1.getLight(this.world, var2 + 1, var3, var4 + 1);
            }

            if (this.field_5187 >= 1.0) {
                var3--;
            }

            int var74 = var14;
            if (this.field_5187 >= 1.0 || !this.world.getBlock(var2, var3 + 1, var4).hasTransparency()) {
                var74 = var1.getLight(this.world, var2, var3 + 1, var4);
            }

            float var79 = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLightLevel();
            var12 = (this.field_1987 + this.field_1986 + this.field_1991 + var79) / 4.0F;
            var9 = (this.field_1991 + var79 + this.field_1992 + this.field_1990) / 4.0F;
            var10 = (var79 + this.field_1988 + this.field_1990 + this.field_1989) / 4.0F;
            var11 = (this.field_1986 + this.field_1985 + var79 + this.field_1988) / 4.0F;
            this.field_2037 = this.method_1433(this.field_2023, this.field_2022, this.field_2027, var74);
            this.field_2034 = this.method_1433(this.field_2027, this.field_2028, this.field_2026, var74);
            this.field_2035 = this.method_1433(this.field_2024, this.field_2026, this.field_2025, var74);
            this.field_2036 = this.method_1433(this.field_2022, this.field_2021, this.field_2024, var74);
            this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = var5;
            this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = var6;
            this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = var7;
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
            this.method_5167(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 1));
            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 - 1, 2)) {
            if (this.field_5188 <= 0.0) {
                var4--;
            }

            this.field_1993 = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_2069 = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLightLevel();
            this.field_1988 = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLightLevel();
            this.field_1994 = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_2029 = var1.getLight(this.world, var2 - 1, var3, var4);
            this.field_2000 = var1.getLight(this.world, var2, var3 - 1, var4);
            this.field_2024 = var1.getLight(this.world, var2, var3 + 1, var4);
            this.field_2030 = var1.getLight(this.world, var2 + 1, var3, var4);
            boolean var55 = this.world.getBlock(var2 + 1, var3, var4 - 1).isTranslucent();
            boolean var60 = this.world.getBlock(var2 - 1, var3, var4 - 1).isTranslucent();
            boolean var65 = this.world.getBlock(var2, var3 + 1, var4 - 1).isTranslucent();
            boolean var70 = this.world.getBlock(var2, var3 - 1, var4 - 1).isTranslucent();
            if (!var60 && !var70) {
                this.field_2066 = this.field_1993;
                this.field_1997 = this.field_2029;
            } else {
                this.field_2066 = this.world.getBlock(var2 - 1, var3 - 1, var4).getAmbientOcclusionLightLevel();
                this.field_1997 = var1.getLight(this.world, var2 - 1, var3 - 1, var4);
            }

            if (!var60 && !var65) {
                this.field_1985 = this.field_1993;
                this.field_2021 = this.field_2029;
            } else {
                this.field_1985 = this.world.getBlock(var2 - 1, var3 + 1, var4).getAmbientOcclusionLightLevel();
                this.field_2021 = var1.getLight(this.world, var2 - 1, var3 + 1, var4);
            }

            if (!var55 && !var70) {
                this.field_2071 = this.field_1994;
                this.field_2002 = this.field_2030;
            } else {
                this.field_2071 = this.world.getBlock(var2 + 1, var3 - 1, var4).getAmbientOcclusionLightLevel();
                this.field_2002 = var1.getLight(this.world, var2 + 1, var3 - 1, var4);
            }

            if (!var55 && !var65) {
                this.field_1989 = this.field_1994;
                this.field_2025 = this.field_2030;
            } else {
                this.field_1989 = this.world.getBlock(var2 + 1, var3 + 1, var4).getAmbientOcclusionLightLevel();
                this.field_2025 = var1.getLight(this.world, var2 + 1, var3 + 1, var4);
            }

            if (this.field_5188 <= 0.0) {
                var4++;
            }

            int var75 = var14;
            if (this.field_5188 <= 0.0 || !this.world.getBlock(var2, var3, var4 - 1).hasTransparency()) {
                var75 = var1.getLight(this.world, var2, var3, var4 - 1);
            }

            float var80 = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLightLevel();
            float var22 = (this.field_1993 + this.field_1985 + var80 + this.field_1988) / 4.0F;
            float var23 = (var80 + this.field_1988 + this.field_1994 + this.field_1989) / 4.0F;
            float var24 = (this.field_2069 + var80 + this.field_2071 + this.field_1994) / 4.0F;
            float var25 = (this.field_2066 + this.field_1993 + this.field_2069 + var80) / 4.0F;
            var9 = (float)(
                var22 * this.field_5187 * (1.0 - this.field_5184)
                    + var23 * this.field_5187 * this.field_5184
                    + var24 * (1.0 - this.field_5187) * this.field_5184
                    + var25 * (1.0 - this.field_5187) * (1.0 - this.field_5184)
            );
            var10 = (float)(
                var22 * this.field_5187 * (1.0 - this.field_5185)
                    + var23 * this.field_5187 * this.field_5185
                    + var24 * (1.0 - this.field_5187) * this.field_5185
                    + var25 * (1.0 - this.field_5187) * (1.0 - this.field_5185)
            );
            var11 = (float)(
                var22 * this.field_5186 * (1.0 - this.field_5185)
                    + var23 * this.field_5186 * this.field_5185
                    + var24 * (1.0 - this.field_5186) * this.field_5185
                    + var25 * (1.0 - this.field_5186) * (1.0 - this.field_5185)
            );
            var12 = (float)(
                var22 * this.field_5186 * (1.0 - this.field_5184)
                    + var23 * this.field_5186 * this.field_5184
                    + var24 * (1.0 - this.field_5186) * this.field_5184
                    + var25 * (1.0 - this.field_5186) * (1.0 - this.field_5184)
            );
            int var26 = this.method_1433(this.field_2029, this.field_2021, this.field_2024, var75);
            int var27 = this.method_1433(this.field_2024, this.field_2030, this.field_2025, var75);
            int var28 = this.method_1433(this.field_2000, this.field_2002, this.field_2030, var75);
            int var29 = this.method_1433(this.field_1997, this.field_2029, this.field_2000, var75);
            this.field_2034 = this.method_5148(
                var26,
                var27,
                var28,
                var29,
                this.field_5187 * (1.0 - this.field_5184),
                this.field_5187 * this.field_5184,
                (1.0 - this.field_5187) * this.field_5184,
                (1.0 - this.field_5187) * (1.0 - this.field_5184)
            );
            this.field_2035 = this.method_5148(
                var26,
                var27,
                var28,
                var29,
                this.field_5187 * (1.0 - this.field_5185),
                this.field_5187 * this.field_5185,
                (1.0 - this.field_5187) * this.field_5185,
                (1.0 - this.field_5187) * (1.0 - this.field_5185)
            );
            this.field_2036 = this.method_5148(
                var26,
                var27,
                var28,
                var29,
                this.field_5186 * (1.0 - this.field_5185),
                this.field_5186 * this.field_5185,
                (1.0 - this.field_5186) * this.field_5185,
                (1.0 - this.field_5186) * (1.0 - this.field_5185)
            );
            this.field_2037 = this.method_5148(
                var26,
                var27,
                var28,
                var29,
                this.field_5186 * (1.0 - this.field_5184),
                this.field_5186 * this.field_5184,
                (1.0 - this.field_5186) * this.field_5184,
                (1.0 - this.field_5186) * (1.0 - this.field_5184)
            );
            if (var13) {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = var5 * 0.8F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = var6 * 0.8F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = var7 * 0.8F;
            } else {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = 0.8F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = 0.8F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = 0.8F;
            }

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
            Texture var84 = this.method_5163(var1, this.world, var2, var3, var4, 2);
            this.method_5170(var1, var2, var3, var4, var84);
            if (field_2047 && var84.getName().equals("grass_side") && !this.method_5165()) {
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
                this.method_5170(var1, var2, var3, var4, GrassBlock.method_4773());
            }

            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 + 1, 3)) {
            if (this.field_5189 >= 1.0) {
                var4++;
            }

            this.field_1995 = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_1996 = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLightLevel();
            this.field_2070 = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLightLevel();
            this.field_1991 = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLightLevel();
            this.field_2031 = var1.getLight(this.world, var2 - 1, var3, var4);
            this.field_2032 = var1.getLight(this.world, var2 + 1, var3, var4);
            this.field_2001 = var1.getLight(this.world, var2, var3 - 1, var4);
            this.field_2027 = var1.getLight(this.world, var2, var3 + 1, var4);
            boolean var56 = this.world.getBlock(var2 + 1, var3, var4 + 1).isTranslucent();
            boolean var61 = this.world.getBlock(var2 - 1, var3, var4 + 1).isTranslucent();
            boolean var66 = this.world.getBlock(var2, var3 + 1, var4 + 1).isTranslucent();
            boolean var71 = this.world.getBlock(var2, var3 - 1, var4 + 1).isTranslucent();
            if (!var61 && !var71) {
                this.field_2068 = this.field_1995;
                this.field_1999 = this.field_2031;
            } else {
                this.field_2068 = this.world.getBlock(var2 - 1, var3 - 1, var4).getAmbientOcclusionLightLevel();
                this.field_1999 = var1.getLight(this.world, var2 - 1, var3 - 1, var4);
            }

            if (!var61 && !var66) {
                this.field_1987 = this.field_1995;
                this.field_2023 = this.field_2031;
            } else {
                this.field_1987 = this.world.getBlock(var2 - 1, var3 + 1, var4).getAmbientOcclusionLightLevel();
                this.field_2023 = var1.getLight(this.world, var2 - 1, var3 + 1, var4);
            }

            if (!var56 && !var71) {
                this.field_1984 = this.field_1996;
                this.field_2004 = this.field_2032;
            } else {
                this.field_1984 = this.world.getBlock(var2 + 1, var3 - 1, var4).getAmbientOcclusionLightLevel();
                this.field_2004 = var1.getLight(this.world, var2 + 1, var3 - 1, var4);
            }

            if (!var56 && !var66) {
                this.field_1992 = this.field_1996;
                this.field_2028 = this.field_2032;
            } else {
                this.field_1992 = this.world.getBlock(var2 + 1, var3 + 1, var4).getAmbientOcclusionLightLevel();
                this.field_2028 = var1.getLight(this.world, var2 + 1, var3 + 1, var4);
            }

            if (this.field_5189 >= 1.0) {
                var4--;
            }

            int var76 = var14;
            if (this.field_5189 >= 1.0 || !this.world.getBlock(var2, var3, var4 + 1).hasTransparency()) {
                var76 = var1.getLight(this.world, var2, var3, var4 + 1);
            }

            float var81 = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLightLevel();
            float var85 = (this.field_1995 + this.field_1987 + var81 + this.field_1991) / 4.0F;
            float var91 = (var81 + this.field_1991 + this.field_1996 + this.field_1992) / 4.0F;
            float var94 = (this.field_2070 + var81 + this.field_1984 + this.field_1996) / 4.0F;
            float var97 = (this.field_2068 + this.field_1995 + this.field_2070 + var81) / 4.0F;
            var9 = (float)(
                var85 * this.field_5187 * (1.0 - this.field_5184)
                    + var91 * this.field_5187 * this.field_5184
                    + var94 * (1.0 - this.field_5187) * this.field_5184
                    + var97 * (1.0 - this.field_5187) * (1.0 - this.field_5184)
            );
            var10 = (float)(
                var85 * this.field_5186 * (1.0 - this.field_5184)
                    + var91 * this.field_5186 * this.field_5184
                    + var94 * (1.0 - this.field_5186) * this.field_5184
                    + var97 * (1.0 - this.field_5186) * (1.0 - this.field_5184)
            );
            var11 = (float)(
                var85 * this.field_5186 * (1.0 - this.field_5185)
                    + var91 * this.field_5186 * this.field_5185
                    + var94 * (1.0 - this.field_5186) * this.field_5185
                    + var97 * (1.0 - this.field_5186) * (1.0 - this.field_5185)
            );
            var12 = (float)(
                var85 * this.field_5187 * (1.0 - this.field_5185)
                    + var91 * this.field_5187 * this.field_5185
                    + var94 * (1.0 - this.field_5187) * this.field_5185
                    + var97 * (1.0 - this.field_5187) * (1.0 - this.field_5185)
            );
            int var100 = this.method_1433(this.field_2031, this.field_2023, this.field_2027, var76);
            int var103 = this.method_1433(this.field_2027, this.field_2032, this.field_2028, var76);
            int var106 = this.method_1433(this.field_2001, this.field_2004, this.field_2032, var76);
            int var109 = this.method_1433(this.field_1999, this.field_2031, this.field_2001, var76);
            this.field_2034 = this.method_5148(
                var100,
                var109,
                var106,
                var103,
                this.field_5187 * (1.0 - this.field_5184),
                (1.0 - this.field_5187) * (1.0 - this.field_5184),
                (1.0 - this.field_5187) * this.field_5184,
                this.field_5187 * this.field_5184
            );
            this.field_2035 = this.method_5148(
                var100,
                var109,
                var106,
                var103,
                this.field_5186 * (1.0 - this.field_5184),
                (1.0 - this.field_5186) * (1.0 - this.field_5184),
                (1.0 - this.field_5186) * this.field_5184,
                this.field_5186 * this.field_5184
            );
            this.field_2036 = this.method_5148(
                var100,
                var109,
                var106,
                var103,
                this.field_5186 * (1.0 - this.field_5185),
                (1.0 - this.field_5186) * (1.0 - this.field_5185),
                (1.0 - this.field_5186) * this.field_5185,
                this.field_5186 * this.field_5185
            );
            this.field_2037 = this.method_5148(
                var100,
                var109,
                var106,
                var103,
                this.field_5187 * (1.0 - this.field_5185),
                (1.0 - this.field_5187) * (1.0 - this.field_5185),
                (1.0 - this.field_5187) * this.field_5185,
                this.field_5187 * this.field_5185
            );
            if (var13) {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = var5 * 0.8F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = var6 * 0.8F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = var7 * 0.8F;
            } else {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = 0.8F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = 0.8F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = 0.8F;
            }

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
            Texture var86 = this.method_5163(var1, this.world, var2, var3, var4, 3);
            this.method_5171(var1, var2, var3, var4, var86);
            if (field_2047 && var86.getName().equals("grass_side") && !this.method_5165()) {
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
                this.method_5171(var1, var2, var3, var4, GrassBlock.method_4773());
            }

            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2 - 1, var3, var4, 4)) {
            if (this.field_5184 <= 0.0) {
                var2--;
            }

            this.field_2067 = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLightLevel();
            this.field_1993 = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLightLevel();
            this.field_1995 = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLightLevel();
            this.field_1986 = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLightLevel();
            this.field_1998 = var1.getLight(this.world, var2, var3 - 1, var4);
            this.field_2029 = var1.getLight(this.world, var2, var3, var4 - 1);
            this.field_2031 = var1.getLight(this.world, var2, var3, var4 + 1);
            this.field_2022 = var1.getLight(this.world, var2, var3 + 1, var4);
            boolean var57 = this.world.getBlock(var2 - 1, var3 + 1, var4).isTranslucent();
            boolean var62 = this.world.getBlock(var2 - 1, var3 - 1, var4).isTranslucent();
            boolean var67 = this.world.getBlock(var2 - 1, var3, var4 - 1).isTranslucent();
            boolean var72 = this.world.getBlock(var2 - 1, var3, var4 + 1).isTranslucent();
            if (!var67 && !var62) {
                this.field_2066 = this.field_1993;
                this.field_1997 = this.field_2029;
            } else {
                this.field_2066 = this.world.getBlock(var2, var3 - 1, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_1997 = var1.getLight(this.world, var2, var3 - 1, var4 - 1);
            }

            if (!var72 && !var62) {
                this.field_2068 = this.field_1995;
                this.field_1999 = this.field_2031;
            } else {
                this.field_2068 = this.world.getBlock(var2, var3 - 1, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_1999 = var1.getLight(this.world, var2, var3 - 1, var4 + 1);
            }

            if (!var67 && !var57) {
                this.field_1985 = this.field_1993;
                this.field_2021 = this.field_2029;
            } else {
                this.field_1985 = this.world.getBlock(var2, var3 + 1, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_2021 = var1.getLight(this.world, var2, var3 + 1, var4 - 1);
            }

            if (!var72 && !var57) {
                this.field_1987 = this.field_1995;
                this.field_2023 = this.field_2031;
            } else {
                this.field_1987 = this.world.getBlock(var2, var3 + 1, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_2023 = var1.getLight(this.world, var2, var3 + 1, var4 + 1);
            }

            if (this.field_5184 <= 0.0) {
                var2++;
            }

            int var77 = var14;
            if (this.field_5184 <= 0.0 || !this.world.getBlock(var2 - 1, var3, var4).hasTransparency()) {
                var77 = var1.getLight(this.world, var2 - 1, var3, var4);
            }

            float var82 = this.world.getBlock(var2 - 1, var3, var4).getAmbientOcclusionLightLevel();
            float var87 = (this.field_2067 + this.field_2068 + var82 + this.field_1995) / 4.0F;
            float var92 = (var82 + this.field_1995 + this.field_1986 + this.field_1987) / 4.0F;
            float var95 = (this.field_1993 + var82 + this.field_1985 + this.field_1986) / 4.0F;
            float var98 = (this.field_2066 + this.field_2067 + this.field_1993 + var82) / 4.0F;
            var9 = (float)(
                var92 * this.field_5187 * this.field_5189
                    + var95 * this.field_5187 * (1.0 - this.field_5189)
                    + var98 * (1.0 - this.field_5187) * (1.0 - this.field_5189)
                    + var87 * (1.0 - this.field_5187) * this.field_5189
            );
            var10 = (float)(
                var92 * this.field_5187 * this.field_5188
                    + var95 * this.field_5187 * (1.0 - this.field_5188)
                    + var98 * (1.0 - this.field_5187) * (1.0 - this.field_5188)
                    + var87 * (1.0 - this.field_5187) * this.field_5188
            );
            var11 = (float)(
                var92 * this.field_5186 * this.field_5188
                    + var95 * this.field_5186 * (1.0 - this.field_5188)
                    + var98 * (1.0 - this.field_5186) * (1.0 - this.field_5188)
                    + var87 * (1.0 - this.field_5186) * this.field_5188
            );
            var12 = (float)(
                var92 * this.field_5186 * this.field_5189
                    + var95 * this.field_5186 * (1.0 - this.field_5189)
                    + var98 * (1.0 - this.field_5186) * (1.0 - this.field_5189)
                    + var87 * (1.0 - this.field_5186) * this.field_5189
            );
            int var101 = this.method_1433(this.field_1998, this.field_1999, this.field_2031, var77);
            int var104 = this.method_1433(this.field_2031, this.field_2022, this.field_2023, var77);
            int var107 = this.method_1433(this.field_2029, this.field_2021, this.field_2022, var77);
            int var110 = this.method_1433(this.field_1997, this.field_1998, this.field_2029, var77);
            this.field_2034 = this.method_5148(
                var104,
                var107,
                var110,
                var101,
                this.field_5187 * this.field_5189,
                this.field_5187 * (1.0 - this.field_5189),
                (1.0 - this.field_5187) * (1.0 - this.field_5189),
                (1.0 - this.field_5187) * this.field_5189
            );
            this.field_2035 = this.method_5148(
                var104,
                var107,
                var110,
                var101,
                this.field_5187 * this.field_5188,
                this.field_5187 * (1.0 - this.field_5188),
                (1.0 - this.field_5187) * (1.0 - this.field_5188),
                (1.0 - this.field_5187) * this.field_5188
            );
            this.field_2036 = this.method_5148(
                var104,
                var107,
                var110,
                var101,
                this.field_5186 * this.field_5188,
                this.field_5186 * (1.0 - this.field_5188),
                (1.0 - this.field_5186) * (1.0 - this.field_5188),
                (1.0 - this.field_5186) * this.field_5188
            );
            this.field_2037 = this.method_5148(
                var104,
                var107,
                var110,
                var101,
                this.field_5186 * this.field_5189,
                this.field_5186 * (1.0 - this.field_5189),
                (1.0 - this.field_5186) * (1.0 - this.field_5189),
                (1.0 - this.field_5186) * this.field_5189
            );
            if (var13) {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = var5 * 0.6F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = var6 * 0.6F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = var7 * 0.6F;
            } else {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = 0.6F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = 0.6F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = 0.6F;
            }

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
            Texture var88 = this.method_5163(var1, this.world, var2, var3, var4, 4);
            this.method_5172(var1, var2, var3, var4, var88);
            if (field_2047 && var88.getName().equals("grass_side") && !this.method_5165()) {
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
                this.method_5172(var1, var2, var3, var4, GrassBlock.method_4773());
            }

            var8 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2 + 1, var3, var4, 5)) {
            if (this.field_5185 >= 1.0) {
                var2++;
            }

            this.field_1983 = this.world.getBlock(var2, var3 - 1, var4).getAmbientOcclusionLightLevel();
            this.field_1994 = this.world.getBlock(var2, var3, var4 - 1).getAmbientOcclusionLightLevel();
            this.field_1996 = this.world.getBlock(var2, var3, var4 + 1).getAmbientOcclusionLightLevel();
            this.field_1990 = this.world.getBlock(var2, var3 + 1, var4).getAmbientOcclusionLightLevel();
            this.field_2003 = var1.getLight(this.world, var2, var3 - 1, var4);
            this.field_2030 = var1.getLight(this.world, var2, var3, var4 - 1);
            this.field_2032 = var1.getLight(this.world, var2, var3, var4 + 1);
            this.field_2026 = var1.getLight(this.world, var2, var3 + 1, var4);
            boolean var58 = this.world.getBlock(var2 + 1, var3 + 1, var4).isTranslucent();
            boolean var63 = this.world.getBlock(var2 + 1, var3 - 1, var4).isTranslucent();
            boolean var68 = this.world.getBlock(var2 + 1, var3, var4 + 1).isTranslucent();
            boolean var73 = this.world.getBlock(var2 + 1, var3, var4 - 1).isTranslucent();
            if (!var63 && !var73) {
                this.field_2071 = this.field_1994;
                this.field_2002 = this.field_2030;
            } else {
                this.field_2071 = this.world.getBlock(var2, var3 - 1, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_2002 = var1.getLight(this.world, var2, var3 - 1, var4 - 1);
            }

            if (!var63 && !var68) {
                this.field_1984 = this.field_1996;
                this.field_2004 = this.field_2032;
            } else {
                this.field_1984 = this.world.getBlock(var2, var3 - 1, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_2004 = var1.getLight(this.world, var2, var3 - 1, var4 + 1);
            }

            if (!var58 && !var73) {
                this.field_1989 = this.field_1994;
                this.field_2025 = this.field_2030;
            } else {
                this.field_1989 = this.world.getBlock(var2, var3 + 1, var4 - 1).getAmbientOcclusionLightLevel();
                this.field_2025 = var1.getLight(this.world, var2, var3 + 1, var4 - 1);
            }

            if (!var58 && !var68) {
                this.field_1992 = this.field_1996;
                this.field_2028 = this.field_2032;
            } else {
                this.field_1992 = this.world.getBlock(var2, var3 + 1, var4 + 1).getAmbientOcclusionLightLevel();
                this.field_2028 = var1.getLight(this.world, var2, var3 + 1, var4 + 1);
            }

            if (this.field_5185 >= 1.0) {
                var2--;
            }

            int var78 = var14;
            if (this.field_5185 >= 1.0 || !this.world.getBlock(var2 + 1, var3, var4).hasTransparency()) {
                var78 = var1.getLight(this.world, var2 + 1, var3, var4);
            }

            float var83 = this.world.getBlock(var2 + 1, var3, var4).getAmbientOcclusionLightLevel();
            float var89 = (this.field_1983 + this.field_1984 + var83 + this.field_1996) / 4.0F;
            float var93 = (this.field_2071 + this.field_1983 + this.field_1994 + var83) / 4.0F;
            float var96 = (this.field_1994 + var83 + this.field_1989 + this.field_1990) / 4.0F;
            float var99 = (var83 + this.field_1996 + this.field_1990 + this.field_1992) / 4.0F;
            var9 = (float)(
                var89 * (1.0 - this.field_5186) * this.field_5189
                    + var93 * (1.0 - this.field_5186) * (1.0 - this.field_5189)
                    + var96 * this.field_5186 * (1.0 - this.field_5189)
                    + var99 * this.field_5186 * this.field_5189
            );
            var10 = (float)(
                var89 * (1.0 - this.field_5186) * this.field_5188
                    + var93 * (1.0 - this.field_5186) * (1.0 - this.field_5188)
                    + var96 * this.field_5186 * (1.0 - this.field_5188)
                    + var99 * this.field_5186 * this.field_5188
            );
            var11 = (float)(
                var89 * (1.0 - this.field_5187) * this.field_5188
                    + var93 * (1.0 - this.field_5187) * (1.0 - this.field_5188)
                    + var96 * this.field_5187 * (1.0 - this.field_5188)
                    + var99 * this.field_5187 * this.field_5188
            );
            var12 = (float)(
                var89 * (1.0 - this.field_5187) * this.field_5189
                    + var93 * (1.0 - this.field_5187) * (1.0 - this.field_5189)
                    + var96 * this.field_5187 * (1.0 - this.field_5189)
                    + var99 * this.field_5187 * this.field_5189
            );
            int var102 = this.method_1433(this.field_2003, this.field_2004, this.field_2032, var78);
            int var105 = this.method_1433(this.field_2032, this.field_2026, this.field_2028, var78);
            int var108 = this.method_1433(this.field_2030, this.field_2025, this.field_2026, var78);
            int var111 = this.method_1433(this.field_2002, this.field_2003, this.field_2030, var78);
            this.field_2034 = this.method_5148(
                var102,
                var111,
                var108,
                var105,
                (1.0 - this.field_5186) * this.field_5189,
                (1.0 - this.field_5186) * (1.0 - this.field_5189),
                this.field_5186 * (1.0 - this.field_5189),
                this.field_5186 * this.field_5189
            );
            this.field_2035 = this.method_5148(
                var102,
                var111,
                var108,
                var105,
                (1.0 - this.field_5186) * this.field_5188,
                (1.0 - this.field_5186) * (1.0 - this.field_5188),
                this.field_5186 * (1.0 - this.field_5188),
                this.field_5186 * this.field_5188
            );
            this.field_2036 = this.method_5148(
                var102,
                var111,
                var108,
                var105,
                (1.0 - this.field_5187) * this.field_5188,
                (1.0 - this.field_5187) * (1.0 - this.field_5188),
                this.field_5187 * (1.0 - this.field_5188),
                this.field_5187 * this.field_5188
            );
            this.field_2037 = this.method_5148(
                var102,
                var111,
                var108,
                var105,
                (1.0 - this.field_5187) * this.field_5189,
                (1.0 - this.field_5187) * (1.0 - this.field_5189),
                this.field_5187 * (1.0 - this.field_5189),
                this.field_5187 * this.field_5189
            );
            if (var13) {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = var5 * 0.6F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = var6 * 0.6F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = var7 * 0.6F;
            } else {
                this.field_2038 = this.field_2039 = this.field_2040 = this.field_2041 = 0.6F;
                this.field_2042 = this.field_2043 = this.field_2044 = this.field_2045 = 0.6F;
                this.field_2046 = this.field_2005 = this.field_2006 = this.field_2007 = 0.6F;
            }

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
            Texture var90 = this.method_5163(var1, this.world, var2, var3, var4, 5);
            this.method_5173(var1, var2, var3, var4, var90);
            if (field_2047 && var90.getName().equals("grass_side") && !this.method_5165()) {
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
                this.method_5173(var1, var2, var3, var4, GrassBlock.method_4773());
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

    private int method_5148(int var1, int var2, int var3, int var4, double var5, double var7, double var9, double var11) {
        int var13 = (int)((var1 >> 16 & 0xFF) * var5 + (var2 >> 16 & 0xFF) * var7 + (var3 >> 16 & 0xFF) * var9 + (var4 >> 16 & 0xFF) * var11) & 0xFF;
        int var14 = (int)((var1 & 0xFF) * var5 + (var2 & 0xFF) * var7 + (var3 & 0xFF) * var9 + (var4 & 0xFF) * var11) & 0xFF;
        return var13 << 16 | var14;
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

        int var26 = var1.getLight(this.world, var2, var3, var4);
        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 - 1, var4, 0)) {
            var8.setLight(this.field_5186 > 0.0 ? var26 : var1.getLight(this.world, var2, var3 - 1, var4));
            var8.color(var17, var20, var23);
            this.method_5159(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 0));
            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 + 1, var4, 1)) {
            var8.setLight(this.field_5187 < 1.0 ? var26 : var1.getLight(this.world, var2, var3 + 1, var4));
            var8.color(var14, var15, var16);
            this.method_5167(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 1));
            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 - 1, 2)) {
            var8.setLight(this.field_5188 > 0.0 ? var26 : var1.getLight(this.world, var2, var3, var4 - 1));
            var8.color(var18, var21, var24);
            Texture var27 = this.method_5163(var1, this.world, var2, var3, var4, 2);
            this.method_5170(var1, var2, var3, var4, var27);
            if (field_2047 && var27.getName().equals("grass_side") && !this.method_5165()) {
                var8.color(var18 * var5, var21 * var6, var24 * var7);
                this.method_5170(var1, var2, var3, var4, GrassBlock.method_4773());
            }

            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3, var4 + 1, 3)) {
            var8.setLight(this.field_5189 < 1.0 ? var26 : var1.getLight(this.world, var2, var3, var4 + 1));
            var8.color(var18, var21, var24);
            Texture var28 = this.method_5163(var1, this.world, var2, var3, var4, 3);
            this.method_5171(var1, var2, var3, var4, var28);
            if (field_2047 && var28.getName().equals("grass_side") && !this.method_5165()) {
                var8.color(var18 * var5, var21 * var6, var24 * var7);
                this.method_5171(var1, var2, var3, var4, GrassBlock.method_4773());
            }

            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2 - 1, var3, var4, 4)) {
            var8.setLight(this.field_5184 > 0.0 ? var26 : var1.getLight(this.world, var2 - 1, var3, var4));
            var8.color(var19, var22, var25);
            Texture var29 = this.method_5163(var1, this.world, var2, var3, var4, 4);
            this.method_5172(var1, var2, var3, var4, var29);
            if (field_2047 && var29.getName().equals("grass_side") && !this.method_5165()) {
                var8.color(var19 * var5, var22 * var6, var25 * var7);
                this.method_5172(var1, var2, var3, var4, GrassBlock.method_4773());
            }

            var9 = true;
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2 + 1, var3, var4, 5)) {
            var8.setLight(this.field_5185 < 1.0 ? var26 : var1.getLight(this.world, var2 + 1, var3, var4));
            var8.color(var19, var22, var25);
            Texture var30 = this.method_5163(var1, this.world, var2, var3, var4, 5);
            this.method_5173(var1, var2, var3, var4, var30);
            if (field_2047 && var30.getName().equals("grass_side") && !this.method_5165()) {
                var8.color(var19 * var5, var22 * var6, var25 * var7);
                this.method_5173(var1, var2, var3, var4, GrassBlock.method_4773());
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
        int var7 = FacingBlock.getRotation(var6);
        int var8 = CocoaBlock.method_292(var6);
        Texture var9 = var1.method_4747(var8);
        int var10 = 4 + var8 * 2;
        int var11 = 5 + var8 * 2;
        double var12 = 15.0 - var10;
        double var14 = 15.0;
        double var16 = 4.0;
        double var18 = 4.0 + var11;
        double var20 = var9.getFrameU(var12);
        double var22 = var9.getFrameU(var14);
        double var24 = var9.getFrameV(var16);
        double var26 = var9.getFrameV(var18);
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

        var20 = var9.getMinU();
        var22 = var9.getFrameU(var44);
        var24 = var9.getMinV();
        var26 = var9.getFrameV(var44);
        var5.vertex(var32, var38, var42, var20, var26);
        var5.vertex(var34, var38, var42, var22, var26);
        var5.vertex(var34, var38, var40, var22, var24);
        var5.vertex(var32, var38, var40, var20, var24);
        var5.vertex(var32, var36, var40, var20, var24);
        var5.vertex(var34, var36, var40, var22, var24);
        var5.vertex(var34, var36, var42, var22, var26);
        var5.vertex(var32, var36, var42, var20, var26);
        var20 = var9.getFrameU(12.0);
        var22 = var9.getMaxU();
        var24 = var9.getMinV();
        var26 = var9.getFrameV(4.0);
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

    private boolean method_4317(BeaconBlock var1, int var2, int var3, int var4) {
        float var5 = 0.1875F;
        this.method_5164(this.method_5166(Blocks.GLASS));
        this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.renderCube(var1, var2, var3, var4);
        this.field_2051 = true;
        this.method_5164(this.method_5166(Blocks.OBSIDIAN));
        this.method_4311(0.125, 0.00625F, 0.125, 0.875, var5, 0.875);
        this.renderCube(var1, var2, var3, var4);
        this.method_5164(this.method_5166(Blocks.BEACON));
        this.method_4311(0.1875, var5, 0.1875, 0.8125, 0.875, 0.8125);
        this.renderCube(var1, var2, var3, var4);
        this.field_2051 = false;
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
        int var27 = var1.getLight(this.world, var2, var3, var4);
        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 - 1, var4, 0)) {
            var8.setLight(this.field_5186 > 0.0 ? var27 : var1.getLight(this.world, var2, var3 - 1, var4));
            var8.color(var14, var18, var22);
            this.method_5159(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 0));
        }

        if (this.field_2051 || var1.shouldRenderSide(this.world, var2, var3 + 1, var4, 1)) {
            var8.setLight(this.field_5187 < 1.0 ? var27 : var1.getLight(this.world, var2, var3 + 1, var4));
            var8.color(var15, var19, var23);
            this.method_5167(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 1));
        }

        var8.setLight(var27);
        var8.color(var16, var20, var24);
        var8.addOffset(0.0F, 0.0F, var26);
        this.method_5170(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 2));
        var8.addOffset(0.0F, 0.0F, -var26);
        var8.addOffset(0.0F, 0.0F, -var26);
        this.method_5171(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 3));
        var8.addOffset(0.0F, 0.0F, var26);
        var8.color(var17, var21, var25);
        var8.addOffset(var26, 0.0F, 0.0F);
        this.method_5172(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 4));
        var8.addOffset(-var26, 0.0F, 0.0F);
        var8.addOffset(-var26, 0.0F, 0.0F);
        this.method_5173(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 5));
        var8.addOffset(var26, 0.0F, 0.0F);
        return true;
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
        this.field_7955 = true;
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

        this.field_7955 = false;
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

        this.field_2051 = true;
        if (var8 != 3 && var8 != 1) {
            float var22 = 0.0F;
            float var33 = 0.125F;
            float var45 = 0.4375F;
            float var56 = 0.5625F;
            this.method_4311(var22, var13, var45, var33, var14, var56);
            this.renderCube(var1, var2, var3, var4);
            var22 = 0.875F;
            var33 = 1.0F;
            this.method_4311(var22, var13, var45, var33, var14, var56);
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
                float var24 = 0.0F;
                float var35 = 0.125F;
                float var46 = 0.875F;
                float var57 = 1.0F;
                float var19 = 0.5625F;
                float var20 = 0.8125F;
                float var21 = 0.9375F;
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
                float var25 = 0.0F;
                float var36 = 0.125F;
                float var47 = 0.875F;
                float var58 = 1.0F;
                float var66 = 0.0625F;
                float var69 = 0.1875F;
                float var72 = 0.4375F;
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
                float var26 = 0.0F;
                float var37 = 0.125F;
                float var48 = 0.875F;
                float var59 = 1.0F;
                float var67 = 0.5625F;
                float var70 = 0.8125F;
                float var73 = 0.9375F;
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
                float var27 = 0.0F;
                float var38 = 0.125F;
                float var49 = 0.875F;
                float var60 = 1.0F;
                float var68 = 0.0625F;
                float var71 = 0.1875F;
                float var74 = 0.4375F;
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
            float var29 = 0.375F;
            float var40 = 0.5F;
            float var54 = 0.4375F;
            float var65 = 0.5625F;
            this.method_4311(var29, var9, var54, var40, var12, var65);
            this.renderCube(var1, var2, var3, var4);
            var29 = 0.5F;
            var40 = 0.625F;
            this.method_4311(var29, var9, var54, var40, var12, var65);
            this.renderCube(var1, var2, var3, var4);
            var29 = 0.625F;
            var40 = 0.875F;
            this.method_4311(var29, var9, var54, var40, var10, var65);
            this.renderCube(var1, var2, var3, var4);
            this.method_4311(var29, var11, var54, var40, var12, var65);
            this.renderCube(var1, var2, var3, var4);
            var29 = 0.125F;
            var40 = 0.375F;
            this.method_4311(var29, var9, var54, var40, var10, var65);
            this.renderCube(var1, var2, var3, var4);
            this.method_4311(var29, var11, var54, var40, var12, var65);
            this.renderCube(var1, var2, var3, var4);
        } else {
            this.field_2056 = 1;
            float var28 = 0.4375F;
            float var39 = 0.5625F;
            float var50 = 0.375F;
            float var61 = 0.5F;
            this.method_4311(var28, var9, var50, var39, var12, var61);
            this.renderCube(var1, var2, var3, var4);
            var50 = 0.5F;
            var61 = 0.625F;
            this.method_4311(var28, var9, var50, var39, var12, var61);
            this.renderCube(var1, var2, var3, var4);
            var50 = 0.625F;
            var61 = 0.875F;
            this.method_4311(var28, var9, var50, var39, var10, var61);
            this.renderCube(var1, var2, var3, var4);
            this.method_4311(var28, var11, var50, var39, var12, var61);
            this.renderCube(var1, var2, var3, var4);
            var50 = 0.125F;
            var61 = 0.375F;
            this.method_4311(var28, var9, var50, var39, var10, var61);
            this.renderCube(var1, var2, var3, var4);
            this.method_4311(var28, var11, var50, var39, var12, var61);
            this.renderCube(var1, var2, var3, var4);
        }

        this.field_2051 = false;
        this.field_2056 = 0;
        this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return var5;
    }

    private boolean method_5154(HopperBlock var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        var5.setLight(var1.getLight(this.world, var2, var3, var4));
        int var6 = var1.getTint(this.world, var2, var3, var4);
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
        return this.method_5155(var1, var2, var3, var4, this.world.getBlockData(var2, var3, var4), false);
    }

    private boolean method_5155(HopperBlock var1, int var2, int var3, int var4, int var5, boolean var6) {
        Tessellator var7 = Tessellator.INSTANCE;
        int var8 = HopperBlock.method_4775(var5);
        double var9 = 0.625;
        this.method_4311(0.0, var9, 0.0, 1.0, 1.0, 1.0);
        if (var6) {
            var7.begin();
            var7.normal(0.0F, -1.0F, 0.0F);
            this.method_5159(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 0, var5));
            var7.end();
            var7.begin();
            var7.normal(0.0F, 1.0F, 0.0F);
            this.method_5167(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 1, var5));
            var7.end();
            var7.begin();
            var7.normal(0.0F, 0.0F, -1.0F);
            this.method_5170(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 2, var5));
            var7.end();
            var7.begin();
            var7.normal(0.0F, 0.0F, 1.0F);
            this.method_5171(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 3, var5));
            var7.end();
            var7.begin();
            var7.normal(-1.0F, 0.0F, 0.0F);
            this.method_5172(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 4, var5));
            var7.end();
            var7.begin();
            var7.normal(1.0F, 0.0F, 0.0F);
            this.method_5173(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 5, var5));
            var7.end();
        } else {
            this.renderCube(var1, var2, var3, var4);
        }

        if (!var6) {
            var7.setLight(var1.getLight(this.world, var2, var3, var4));
            int var11 = var1.getTint(this.world, var2, var3, var4);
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

        Texture var24 = HopperBlock.method_4774("hopper_outside");
        Texture var25 = HopperBlock.method_4774("hopper_inside");
        float var26 = 0.125F;
        if (var6) {
            var7.begin();
            var7.normal(1.0F, 0.0F, 0.0F);
            this.method_5173(var1, -1.0F + var26, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(-1.0F, 0.0F, 0.0F);
            this.method_5172(var1, 1.0F - var26, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, 0.0F, 1.0F);
            this.method_5171(var1, 0.0, 0.0, -1.0F + var26, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, 0.0F, -1.0F);
            this.method_5170(var1, 0.0, 0.0, 1.0F - var26, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, 1.0F, 0.0F);
            this.method_5167(var1, 0.0, -1.0 + var9, 0.0, var25);
            var7.end();
        } else {
            this.method_5173(var1, var2 - 1.0F + var26, var3, var4, var24);
            this.method_5172(var1, var2 + 1.0F - var26, var3, var4, var24);
            this.method_5171(var1, var2, var3, var4 - 1.0F + var26, var24);
            this.method_5170(var1, var2, var3, var4 + 1.0F - var26, var24);
            this.method_5167(var1, var2, var3 - 1.0F + var9, var4, var25);
        }

        this.method_5164(var24);
        double var27 = 0.25;
        double var28 = 0.25;
        double var18 = var9;
        this.method_4311(var27, var28, var27, 1.0 - var27, var18 - 0.002, 1.0 - var27);
        if (var6) {
            var7.begin();
            var7.normal(1.0F, 0.0F, 0.0F);
            this.method_5173(var1, 0.0, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(-1.0F, 0.0F, 0.0F);
            this.method_5172(var1, 0.0, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, 0.0F, 1.0F);
            this.method_5171(var1, 0.0, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, 0.0F, -1.0F);
            this.method_5170(var1, 0.0, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, 1.0F, 0.0F);
            this.method_5167(var1, 0.0, 0.0, 0.0, var24);
            var7.end();
            var7.begin();
            var7.normal(0.0F, -1.0F, 0.0F);
            this.method_5159(var1, 0.0, 0.0, 0.0, var24);
            var7.end();
        } else {
            this.renderCube(var1, var2, var3, var4);
        }

        if (!var6) {
            double var20 = 0.375;
            double var22 = 0.25;
            this.method_5164(var24);
            if (var8 == 0) {
                this.method_4311(var20, 0.0, var20, 1.0 - var20, 0.25, 1.0 - var20);
                this.renderCube(var1, var2, var3, var4);
            }

            if (var8 == 2) {
                this.method_4311(var20, var28, 0.0, 1.0 - var20, var28 + var22, var27);
                this.renderCube(var1, var2, var3, var4);
            }

            if (var8 == 3) {
                this.method_4311(var20, var28, 1.0 - var27, 1.0 - var20, var28 + var22, 1.0);
                this.renderCube(var1, var2, var3, var4);
            }

            if (var8 == 4) {
                this.method_4311(0.0, var28, var20, var27, var28 + var22, 1.0 - var20);
                this.renderCube(var1, var2, var3, var4);
            }

            if (var8 == 5) {
                this.method_4311(1.0 - var27, var28, var20, 1.0, var28 + var22, 1.0 - var20);
                this.renderCube(var1, var2, var3, var4);
            }
        }

        this.method_1431();
        return true;
    }

    public boolean method_4319(StairsBlock var1, int var2, int var3, int var4) {
        var1.method_4178(this.world, var2, var3, var4);
        this.method_4320(var1);
        this.renderCube(var1, var2, var3, var4);
        this.field_7955 = true;
        boolean var5 = var1.method_4181(this.world, var2, var3, var4);
        this.method_4320(var1);
        this.renderCube(var1, var2, var3, var4);
        if (var5 && var1.method_4182(this.world, var2, var3, var4)) {
            this.method_4320(var1);
            this.renderCube(var1, var2, var3, var4);
        }

        this.field_7955 = false;
        return true;
    }

    public boolean renderDoor(Block var1, int var2, int var3, int var4) {
        Tessellator var5 = Tessellator.INSTANCE;
        int var6 = this.world.getBlockData(var2, var3, var4);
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
        int var12 = var1.getLight(this.world, var2, var3, var4);
        var5.setLight(this.field_5186 > 0.0 ? var12 : var1.getLight(this.world, var2, var3 - 1, var4));
        var5.color(var8, var8, var8);
        this.method_5159(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 0));
        var7 = true;
        var5.setLight(this.field_5187 < 1.0 ? var12 : var1.getLight(this.world, var2, var3 + 1, var4));
        var5.color(var9, var9, var9);
        this.method_5167(var1, var2, var3, var4, this.method_5163(var1, this.world, var2, var3, var4, 1));
        var7 = true;
        var5.setLight(this.field_5188 > 0.0 ? var12 : var1.getLight(this.world, var2, var3, var4 - 1));
        var5.color(var10, var10, var10);
        Texture var13 = this.method_5163(var1, this.world, var2, var3, var4, 2);
        this.method_5170(var1, var2, var3, var4, var13);
        var7 = true;
        this.field_2050 = false;
        var5.setLight(this.field_5189 < 1.0 ? var12 : var1.getLight(this.world, var2, var3, var4 + 1));
        var5.color(var10, var10, var10);
        var13 = this.method_5163(var1, this.world, var2, var3, var4, 3);
        this.method_5171(var1, var2, var3, var4, var13);
        var7 = true;
        this.field_2050 = false;
        var5.setLight(this.field_5184 > 0.0 ? var12 : var1.getLight(this.world, var2 - 1, var3, var4));
        var5.color(var11, var11, var11);
        var13 = this.method_5163(var1, this.world, var2, var3, var4, 4);
        this.method_5172(var1, var2, var3, var4, var13);
        var7 = true;
        this.field_2050 = false;
        var5.setLight(this.field_5185 < 1.0 ? var12 : var1.getLight(this.world, var2 + 1, var3, var4));
        var5.color(var11, var11, var11);
        var13 = this.method_5163(var1, this.world, var2, var3, var4, 5);
        this.method_5173(var1, var2, var3, var4, var13);
        var7 = true;
        this.field_2050 = false;
        return var7;
    }

    public void method_5159(Block var1, double var2, double var4, double var6, Texture var8) {
        Tessellator var9 = Tessellator.INSTANCE;
        if (this.method_5165()) {
            var8 = this.field_5946;
        }

        double var10 = var8.getFrameU(this.field_5184 * 16.0);
        double var12 = var8.getFrameU(this.field_5185 * 16.0);
        double var14 = var8.getFrameV(this.field_5188 * 16.0);
        double var16 = var8.getFrameV(this.field_5189 * 16.0);
        if (this.field_5184 < 0.0 || this.field_5185 > 1.0) {
            var10 = var8.getMinU();
            var12 = var8.getMaxU();
        }

        if (this.field_5188 < 0.0 || this.field_5189 > 1.0) {
            var14 = var8.getMinV();
            var16 = var8.getMaxV();
        }

        double var18 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.field_2057 == 2) {
            var10 = var8.getFrameU(this.field_5188 * 16.0);
            var14 = var8.getFrameV(16.0 - this.field_5185 * 16.0);
            var12 = var8.getFrameU(this.field_5189 * 16.0);
            var16 = var8.getFrameV(16.0 - this.field_5184 * 16.0);
            var22 = var14;
            var24 = var16;
            var18 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.field_2057 == 1) {
            var10 = var8.getFrameU(16.0 - this.field_5189 * 16.0);
            var14 = var8.getFrameV(this.field_5184 * 16.0);
            var12 = var8.getFrameU(16.0 - this.field_5188 * 16.0);
            var16 = var8.getFrameV(this.field_5185 * 16.0);
            var18 = var12;
            var20 = var10;
            var10 = var18;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.field_2057 == 3) {
            var10 = var8.getFrameU(16.0 - this.field_5184 * 16.0);
            var12 = var8.getFrameU(16.0 - this.field_5185 * 16.0);
            var14 = var8.getFrameV(16.0 - this.field_5188 * 16.0);
            var16 = var8.getFrameV(16.0 - this.field_5189 * 16.0);
            var18 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.field_5184;
        double var28 = var2 + this.field_5185;
        double var30 = var4 + this.field_5186;
        double var32 = var6 + this.field_5188;
        double var34 = var6 + this.field_5189;
        if (this.field_7956) {
            var26 = var2 + this.field_5185;
            var28 = var2 + this.field_5184;
        }

        if (this.field_2058) {
            var9.color(this.field_2038, this.field_2042, this.field_2046);
            var9.setLight(this.field_2034);
            var9.vertex(var26, var30, var34, var20, var24);
            var9.color(this.field_2039, this.field_2043, this.field_2005);
            var9.setLight(this.field_2035);
            var9.vertex(var26, var30, var32, var10, var14);
            var9.color(this.field_2040, this.field_2044, this.field_2006);
            var9.setLight(this.field_2036);
            var9.vertex(var28, var30, var32, var18, var22);
            var9.color(this.field_2041, this.field_2045, this.field_2007);
            var9.setLight(this.field_2037);
            var9.vertex(var28, var30, var34, var12, var16);
        } else {
            var9.vertex(var26, var30, var34, var20, var24);
            var9.vertex(var26, var30, var32, var10, var14);
            var9.vertex(var28, var30, var32, var18, var22);
            var9.vertex(var28, var30, var34, var12, var16);
        }
    }

    public void method_5167(Block var1, double var2, double var4, double var6, Texture var8) {
        Tessellator var9 = Tessellator.INSTANCE;
        if (this.method_5165()) {
            var8 = this.field_5946;
        }

        double var10 = var8.getFrameU(this.field_5184 * 16.0);
        double var12 = var8.getFrameU(this.field_5185 * 16.0);
        double var14 = var8.getFrameV(this.field_5188 * 16.0);
        double var16 = var8.getFrameV(this.field_5189 * 16.0);
        if (this.field_5184 < 0.0 || this.field_5185 > 1.0) {
            var10 = var8.getMinU();
            var12 = var8.getMaxU();
        }

        if (this.field_5188 < 0.0 || this.field_5189 > 1.0) {
            var14 = var8.getMinV();
            var16 = var8.getMaxV();
        }

        double var18 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.field_2056 == 1) {
            var10 = var8.getFrameU(this.field_5188 * 16.0);
            var14 = var8.getFrameV(16.0 - this.field_5185 * 16.0);
            var12 = var8.getFrameU(this.field_5189 * 16.0);
            var16 = var8.getFrameV(16.0 - this.field_5184 * 16.0);
            var22 = var14;
            var24 = var16;
            var18 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.field_2056 == 2) {
            var10 = var8.getFrameU(16.0 - this.field_5189 * 16.0);
            var14 = var8.getFrameV(this.field_5184 * 16.0);
            var12 = var8.getFrameU(16.0 - this.field_5188 * 16.0);
            var16 = var8.getFrameV(this.field_5185 * 16.0);
            var18 = var12;
            var20 = var10;
            var10 = var18;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.field_2056 == 3) {
            var10 = var8.getFrameU(16.0 - this.field_5184 * 16.0);
            var12 = var8.getFrameU(16.0 - this.field_5185 * 16.0);
            var14 = var8.getFrameV(16.0 - this.field_5188 * 16.0);
            var16 = var8.getFrameV(16.0 - this.field_5189 * 16.0);
            var18 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.field_5184;
        double var28 = var2 + this.field_5185;
        double var30 = var4 + this.field_5187;
        double var32 = var6 + this.field_5188;
        double var34 = var6 + this.field_5189;
        if (this.field_7956) {
            var26 = var2 + this.field_5185;
            var28 = var2 + this.field_5184;
        }

        if (this.field_2058) {
            var9.color(this.field_2038, this.field_2042, this.field_2046);
            var9.setLight(this.field_2034);
            var9.vertex(var28, var30, var34, var12, var16);
            var9.color(this.field_2039, this.field_2043, this.field_2005);
            var9.setLight(this.field_2035);
            var9.vertex(var28, var30, var32, var18, var22);
            var9.color(this.field_2040, this.field_2044, this.field_2006);
            var9.setLight(this.field_2036);
            var9.vertex(var26, var30, var32, var10, var14);
            var9.color(this.field_2041, this.field_2045, this.field_2007);
            var9.setLight(this.field_2037);
            var9.vertex(var26, var30, var34, var20, var24);
        } else {
            var9.vertex(var28, var30, var34, var12, var16);
            var9.vertex(var28, var30, var32, var18, var22);
            var9.vertex(var26, var30, var32, var10, var14);
            var9.vertex(var26, var30, var34, var20, var24);
        }
    }

    public void method_5170(Block var1, double var2, double var4, double var6, Texture var8) {
        Tessellator var9 = Tessellator.INSTANCE;
        if (this.method_5165()) {
            var8 = this.field_5946;
        }

        double var10 = var8.getFrameU(this.field_5184 * 16.0);
        double var12 = var8.getFrameU(this.field_5185 * 16.0);
        if (this.field_7955) {
            var12 = var8.getFrameU((1.0 - this.field_5184) * 16.0);
            var10 = var8.getFrameU((1.0 - this.field_5185) * 16.0);
        }

        double var14 = var8.getFrameV(16.0 - this.field_5187 * 16.0);
        double var16 = var8.getFrameV(16.0 - this.field_5186 * 16.0);
        if (this.field_2050) {
            double var18 = var10;
            var10 = var12;
            var12 = var18;
        }

        if (this.field_5184 < 0.0 || this.field_5185 > 1.0) {
            var10 = var8.getMinU();
            var12 = var8.getMaxU();
        }

        if (this.field_5186 < 0.0 || this.field_5187 > 1.0) {
            var14 = var8.getMinV();
            var16 = var8.getMaxV();
        }

        double var40 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.field_2052 == 2) {
            var10 = var8.getFrameU(this.field_5186 * 16.0);
            var12 = var8.getFrameU(this.field_5187 * 16.0);
            var14 = var8.getFrameV(16.0 - this.field_5184 * 16.0);
            var16 = var8.getFrameV(16.0 - this.field_5185 * 16.0);
            var22 = var14;
            var24 = var16;
            var40 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.field_2052 == 1) {
            var10 = var8.getFrameU(16.0 - this.field_5187 * 16.0);
            var12 = var8.getFrameU(16.0 - this.field_5186 * 16.0);
            var14 = var8.getFrameV(this.field_5185 * 16.0);
            var16 = var8.getFrameV(this.field_5184 * 16.0);
            var40 = var12;
            var20 = var10;
            var10 = var40;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.field_2052 == 3) {
            var10 = var8.getFrameU(16.0 - this.field_5184 * 16.0);
            var12 = var8.getFrameU(16.0 - this.field_5185 * 16.0);
            var14 = var8.getFrameV(this.field_5187 * 16.0);
            var16 = var8.getFrameV(this.field_5186 * 16.0);
            var40 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.field_5184;
        double var28 = var2 + this.field_5185;
        double var30 = var4 + this.field_5186;
        double var32 = var4 + this.field_5187;
        double var34 = var6 + this.field_5188;
        if (this.field_7956) {
            var26 = var2 + this.field_5185;
            var28 = var2 + this.field_5184;
        }

        if (this.field_2058) {
            var9.color(this.field_2038, this.field_2042, this.field_2046);
            var9.setLight(this.field_2034);
            var9.vertex(var26, var32, var34, var40, var22);
            var9.color(this.field_2039, this.field_2043, this.field_2005);
            var9.setLight(this.field_2035);
            var9.vertex(var28, var32, var34, var10, var14);
            var9.color(this.field_2040, this.field_2044, this.field_2006);
            var9.setLight(this.field_2036);
            var9.vertex(var28, var30, var34, var20, var24);
            var9.color(this.field_2041, this.field_2045, this.field_2007);
            var9.setLight(this.field_2037);
            var9.vertex(var26, var30, var34, var12, var16);
        } else {
            var9.vertex(var26, var32, var34, var40, var22);
            var9.vertex(var28, var32, var34, var10, var14);
            var9.vertex(var28, var30, var34, var20, var24);
            var9.vertex(var26, var30, var34, var12, var16);
        }
    }

    public void method_5171(Block var1, double var2, double var4, double var6, Texture var8) {
        Tessellator var9 = Tessellator.INSTANCE;
        if (this.method_5165()) {
            var8 = this.field_5946;
        }

        double var10 = var8.getFrameU(this.field_5184 * 16.0);
        double var12 = var8.getFrameU(this.field_5185 * 16.0);
        double var14 = var8.getFrameV(16.0 - this.field_5187 * 16.0);
        double var16 = var8.getFrameV(16.0 - this.field_5186 * 16.0);
        if (this.field_2050) {
            double var18 = var10;
            var10 = var12;
            var12 = var18;
        }

        if (this.field_5184 < 0.0 || this.field_5185 > 1.0) {
            var10 = var8.getMinU();
            var12 = var8.getMaxU();
        }

        if (this.field_5186 < 0.0 || this.field_5187 > 1.0) {
            var14 = var8.getMinV();
            var16 = var8.getMaxV();
        }

        double var40 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.field_2053 == 1) {
            var10 = var8.getFrameU(this.field_5186 * 16.0);
            var16 = var8.getFrameV(16.0 - this.field_5184 * 16.0);
            var12 = var8.getFrameU(this.field_5187 * 16.0);
            var14 = var8.getFrameV(16.0 - this.field_5185 * 16.0);
            var22 = var14;
            var24 = var16;
            var40 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.field_2053 == 2) {
            var10 = var8.getFrameU(16.0 - this.field_5187 * 16.0);
            var14 = var8.getFrameV(this.field_5184 * 16.0);
            var12 = var8.getFrameU(16.0 - this.field_5186 * 16.0);
            var16 = var8.getFrameV(this.field_5185 * 16.0);
            var40 = var12;
            var20 = var10;
            var10 = var40;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.field_2053 == 3) {
            var10 = var8.getFrameU(16.0 - this.field_5184 * 16.0);
            var12 = var8.getFrameU(16.0 - this.field_5185 * 16.0);
            var14 = var8.getFrameV(this.field_5187 * 16.0);
            var16 = var8.getFrameV(this.field_5186 * 16.0);
            var40 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.field_5184;
        double var28 = var2 + this.field_5185;
        double var30 = var4 + this.field_5186;
        double var32 = var4 + this.field_5187;
        double var34 = var6 + this.field_5189;
        if (this.field_7956) {
            var26 = var2 + this.field_5185;
            var28 = var2 + this.field_5184;
        }

        if (this.field_2058) {
            var9.color(this.field_2038, this.field_2042, this.field_2046);
            var9.setLight(this.field_2034);
            var9.vertex(var26, var32, var34, var10, var14);
            var9.color(this.field_2039, this.field_2043, this.field_2005);
            var9.setLight(this.field_2035);
            var9.vertex(var26, var30, var34, var20, var24);
            var9.color(this.field_2040, this.field_2044, this.field_2006);
            var9.setLight(this.field_2036);
            var9.vertex(var28, var30, var34, var12, var16);
            var9.color(this.field_2041, this.field_2045, this.field_2007);
            var9.setLight(this.field_2037);
            var9.vertex(var28, var32, var34, var40, var22);
        } else {
            var9.vertex(var26, var32, var34, var10, var14);
            var9.vertex(var26, var30, var34, var20, var24);
            var9.vertex(var28, var30, var34, var12, var16);
            var9.vertex(var28, var32, var34, var40, var22);
        }
    }

    public void method_5172(Block var1, double var2, double var4, double var6, Texture var8) {
        Tessellator var9 = Tessellator.INSTANCE;
        if (this.method_5165()) {
            var8 = this.field_5946;
        }

        double var10 = var8.getFrameU(this.field_5188 * 16.0);
        double var12 = var8.getFrameU(this.field_5189 * 16.0);
        double var14 = var8.getFrameV(16.0 - this.field_5187 * 16.0);
        double var16 = var8.getFrameV(16.0 - this.field_5186 * 16.0);
        if (this.field_2050) {
            double var18 = var10;
            var10 = var12;
            var12 = var18;
        }

        if (this.field_5188 < 0.0 || this.field_5189 > 1.0) {
            var10 = var8.getMinU();
            var12 = var8.getMaxU();
        }

        if (this.field_5186 < 0.0 || this.field_5187 > 1.0) {
            var14 = var8.getMinV();
            var16 = var8.getMaxV();
        }

        double var40 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.field_2055 == 1) {
            var10 = var8.getFrameU(this.field_5186 * 16.0);
            var14 = var8.getFrameV(16.0 - this.field_5189 * 16.0);
            var12 = var8.getFrameU(this.field_5187 * 16.0);
            var16 = var8.getFrameV(16.0 - this.field_5188 * 16.0);
            var22 = var14;
            var24 = var16;
            var40 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.field_2055 == 2) {
            var10 = var8.getFrameU(16.0 - this.field_5187 * 16.0);
            var14 = var8.getFrameV(this.field_5188 * 16.0);
            var12 = var8.getFrameU(16.0 - this.field_5186 * 16.0);
            var16 = var8.getFrameV(this.field_5189 * 16.0);
            var40 = var12;
            var20 = var10;
            var10 = var40;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.field_2055 == 3) {
            var10 = var8.getFrameU(16.0 - this.field_5188 * 16.0);
            var12 = var8.getFrameU(16.0 - this.field_5189 * 16.0);
            var14 = var8.getFrameV(this.field_5187 * 16.0);
            var16 = var8.getFrameV(this.field_5186 * 16.0);
            var40 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.field_5184;
        double var28 = var4 + this.field_5186;
        double var30 = var4 + this.field_5187;
        double var32 = var6 + this.field_5188;
        double var34 = var6 + this.field_5189;
        if (this.field_7956) {
            var32 = var6 + this.field_5189;
            var34 = var6 + this.field_5188;
        }

        if (this.field_2058) {
            var9.color(this.field_2038, this.field_2042, this.field_2046);
            var9.setLight(this.field_2034);
            var9.vertex(var26, var30, var34, var40, var22);
            var9.color(this.field_2039, this.field_2043, this.field_2005);
            var9.setLight(this.field_2035);
            var9.vertex(var26, var30, var32, var10, var14);
            var9.color(this.field_2040, this.field_2044, this.field_2006);
            var9.setLight(this.field_2036);
            var9.vertex(var26, var28, var32, var20, var24);
            var9.color(this.field_2041, this.field_2045, this.field_2007);
            var9.setLight(this.field_2037);
            var9.vertex(var26, var28, var34, var12, var16);
        } else {
            var9.vertex(var26, var30, var34, var40, var22);
            var9.vertex(var26, var30, var32, var10, var14);
            var9.vertex(var26, var28, var32, var20, var24);
            var9.vertex(var26, var28, var34, var12, var16);
        }
    }

    public void method_5173(Block var1, double var2, double var4, double var6, Texture var8) {
        Tessellator var9 = Tessellator.INSTANCE;
        if (this.method_5165()) {
            var8 = this.field_5946;
        }

        double var10 = var8.getFrameU(this.field_5188 * 16.0);
        double var12 = var8.getFrameU(this.field_5189 * 16.0);
        if (this.field_7955) {
            var12 = var8.getFrameU((1.0 - this.field_5188) * 16.0);
            var10 = var8.getFrameU((1.0 - this.field_5189) * 16.0);
        }

        double var14 = var8.getFrameV(16.0 - this.field_5187 * 16.0);
        double var16 = var8.getFrameV(16.0 - this.field_5186 * 16.0);
        if (this.field_2050) {
            double var18 = var10;
            var10 = var12;
            var12 = var18;
        }

        if (this.field_5188 < 0.0 || this.field_5189 > 1.0) {
            var10 = var8.getMinU();
            var12 = var8.getMaxU();
        }

        if (this.field_5186 < 0.0 || this.field_5187 > 1.0) {
            var14 = var8.getMinV();
            var16 = var8.getMaxV();
        }

        double var40 = var12;
        double var20 = var10;
        double var22 = var14;
        double var24 = var16;
        if (this.field_2054 == 2) {
            var10 = var8.getFrameU(this.field_5186 * 16.0);
            var14 = var8.getFrameV(16.0 - this.field_5188 * 16.0);
            var12 = var8.getFrameU(this.field_5187 * 16.0);
            var16 = var8.getFrameV(16.0 - this.field_5189 * 16.0);
            var22 = var14;
            var24 = var16;
            var40 = var10;
            var20 = var12;
            var14 = var16;
            var16 = var22;
        } else if (this.field_2054 == 1) {
            var10 = var8.getFrameU(16.0 - this.field_5187 * 16.0);
            var14 = var8.getFrameV(this.field_5189 * 16.0);
            var12 = var8.getFrameU(16.0 - this.field_5186 * 16.0);
            var16 = var8.getFrameV(this.field_5188 * 16.0);
            var40 = var12;
            var20 = var10;
            var10 = var40;
            var12 = var20;
            var22 = var16;
            var24 = var14;
        } else if (this.field_2054 == 3) {
            var10 = var8.getFrameU(16.0 - this.field_5188 * 16.0);
            var12 = var8.getFrameU(16.0 - this.field_5189 * 16.0);
            var14 = var8.getFrameV(this.field_5187 * 16.0);
            var16 = var8.getFrameV(this.field_5186 * 16.0);
            var40 = var12;
            var20 = var10;
            var22 = var14;
            var24 = var16;
        }

        double var26 = var2 + this.field_5185;
        double var28 = var4 + this.field_5186;
        double var30 = var4 + this.field_5187;
        double var32 = var6 + this.field_5188;
        double var34 = var6 + this.field_5189;
        if (this.field_7956) {
            var32 = var6 + this.field_5189;
            var34 = var6 + this.field_5188;
        }

        if (this.field_2058) {
            var9.color(this.field_2038, this.field_2042, this.field_2046);
            var9.setLight(this.field_2034);
            var9.vertex(var26, var28, var34, var20, var24);
            var9.color(this.field_2039, this.field_2043, this.field_2005);
            var9.setLight(this.field_2035);
            var9.vertex(var26, var28, var32, var12, var16);
            var9.color(this.field_2040, this.field_2044, this.field_2006);
            var9.setLight(this.field_2036);
            var9.vertex(var26, var30, var32, var40, var22);
            var9.color(this.field_2041, this.field_2045, this.field_2007);
            var9.setLight(this.field_2037);
            var9.vertex(var26, var30, var34, var10, var14);
        } else {
            var9.vertex(var26, var28, var34, var20, var24);
            var9.vertex(var26, var28, var32, var12, var16);
            var9.vertex(var26, var30, var32, var40, var22);
            var9.vertex(var26, var30, var34, var10, var14);
        }
    }

    public void method_1447(Block var1, int var2, float var3) {
        Tessellator var4 = Tessellator.INSTANCE;
        boolean var5 = var1 == Blocks.GRASS;
        if (var1 == Blocks.DISPENSER || var1 == Blocks.DROPPER || var1 == Blocks.FURNACE) {
            var2 = 3;
        }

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
        if (var14 != 0 && var14 != 31 && var14 != 39 && var14 != 16 && var14 != 26) {
            if (var14 == 1) {
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                Texture var16 = this.method_5161(var1, 0, var2);
                this.method_1445(var16, -0.5, -0.5, -0.5, 1.0F);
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
                float var17 = 0.0625F;
                var4.begin();
                var4.normal(0.0F, -1.0F, 0.0F);
                this.method_5159(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 0));
                var4.end();
                var4.begin();
                var4.normal(0.0F, 1.0F, 0.0F);
                this.method_5167(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 1));
                var4.end();
                var4.begin();
                var4.normal(0.0F, 0.0F, -1.0F);
                var4.addOffset(0.0F, 0.0F, var17);
                this.method_5170(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 2));
                var4.addOffset(0.0F, 0.0F, -var17);
                var4.end();
                var4.begin();
                var4.normal(0.0F, 0.0F, 1.0F);
                var4.addOffset(0.0F, 0.0F, -var17);
                this.method_5171(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 3));
                var4.addOffset(0.0F, 0.0F, var17);
                var4.end();
                var4.begin();
                var4.normal(-1.0F, 0.0F, 0.0F);
                var4.addOffset(var17, 0.0F, 0.0F);
                this.method_5172(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 4));
                var4.addOffset(-var17, 0.0F, 0.0F);
                var4.end();
                var4.begin();
                var4.normal(1.0F, 0.0F, 0.0F);
                var4.addOffset(-var17, 0.0F, 0.0F);
                this.method_5173(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 5));
                var4.addOffset(var17, 0.0F, 0.0F);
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
                this.method_5158(var1, -0.5, -0.5, -0.5, 0.0, 0.0, 0);
                var4.end();
            } else if (var14 == 10) {
                for (int var18 = 0; var18 < 2; var18++) {
                    if (var18 == 0) {
                        this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 0.5);
                    }

                    if (var18 == 1) {
                        this.method_4311(0.0, 0.0, 0.5, 1.0, 0.5, 1.0);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.method_5159(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 0));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.method_5167(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 1));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.method_5170(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.method_5171(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 3));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.method_5172(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 4));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.method_5173(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 5));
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
                    this.method_4311(0.5F - var11, var13, 0.5F - var11, 0.5F + var11, var12, 0.5F + var11);
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.method_5159(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 0));
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.method_5167(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 1));
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.method_5170(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 2));
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.method_5171(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 3));
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.method_5172(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 4));
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.method_5173(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 5));
                }

                var4.end();
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var14 == 11) {
                for (int var20 = 0; var20 < 4; var20++) {
                    float var26 = 0.125F;
                    if (var20 == 0) {
                        this.method_4311(0.5F - var26, 0.0, 0.0, 0.5F + var26, 1.0, var26 * 2.0F);
                    }

                    if (var20 == 1) {
                        this.method_4311(0.5F - var26, 0.0, 1.0F - var26 * 2.0F, 0.5F + var26, 1.0, 1.0);
                    }

                    var26 = 0.0625F;
                    if (var20 == 2) {
                        this.method_4311(0.5F - var26, 1.0F - var26 * 3.0F, -var26 * 2.0F, 0.5F + var26, 1.0F - var26, 1.0F + var26 * 2.0F);
                    }

                    if (var20 == 3) {
                        this.method_4311(0.5F - var26, 0.5F - var26 * 3.0F, -var26 * 2.0F, 0.5F + var26, 0.5F - var26, 1.0F + var26 * 2.0F);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.method_5159(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 0));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.method_5167(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 1));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.method_5170(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.method_5171(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 3));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.method_5172(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 4));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.method_5173(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 5));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }

                this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var14 == 21) {
                for (int var21 = 0; var21 < 3; var21++) {
                    float var28 = 0.0625F;
                    if (var21 == 0) {
                        this.method_4311(0.5F - var28, 0.3F, 0.0, 0.5F + var28, 1.0, var28 * 2.0F);
                    }

                    if (var21 == 1) {
                        this.method_4311(0.5F - var28, 0.3F, 1.0F - var28 * 2.0F, 0.5F + var28, 1.0, 1.0);
                    }

                    var28 = 0.0625F;
                    if (var21 == 2) {
                        this.method_4311(0.5F - var28, 0.5, 0.0, 0.5F + var28, 1.0F - var28, 1.0);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.method_5159(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 0));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.method_5167(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 1));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.method_5170(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.method_5171(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 3));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.method_5172(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 4));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.method_5173(var1, 0.0, 0.0, 0.0, this.method_5160(var1, 5));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }
            } else if (var14 == 32) {
                for (int var22 = 0; var22 < 2; var22++) {
                    if (var22 == 0) {
                        this.method_4311(0.0, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                    }

                    if (var22 == 1) {
                        this.method_4311(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.method_5159(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 0, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.method_5167(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 1, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.method_5170(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 2, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.method_5171(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 3, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.method_5172(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 4, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.method_5173(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 5, var2));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }

                this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
            } else if (var14 == 35) {
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                this.method_4316((AnvilBlock)var1, 0, 0, 0, var2 << 2, true);
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
            } else if (var14 == 34) {
                for (int var23 = 0; var23 < 3; var23++) {
                    if (var23 == 0) {
                        this.method_4311(0.125, 0.0, 0.125, 0.875, 0.1875, 0.875);
                        this.method_5164(this.method_5166(Blocks.OBSIDIAN));
                    } else if (var23 == 1) {
                        this.method_4311(0.1875, 0.1875, 0.1875, 0.8125, 0.875, 0.8125);
                        this.method_5164(this.method_5166(Blocks.BEACON));
                    } else if (var23 == 2) {
                        this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                        this.method_5164(this.method_5166(Blocks.GLASS));
                    }

                    GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                    var4.begin();
                    var4.normal(0.0F, -1.0F, 0.0F);
                    this.method_5159(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 0, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 1.0F, 0.0F);
                    this.method_5167(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 1, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, -1.0F);
                    this.method_5170(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 2, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(0.0F, 0.0F, 1.0F);
                    this.method_5171(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 3, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(-1.0F, 0.0F, 0.0F);
                    this.method_5172(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 4, var2));
                    var4.end();
                    var4.begin();
                    var4.normal(1.0F, 0.0F, 0.0F);
                    this.method_5173(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 5, var2));
                    var4.end();
                    GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                }

                this.method_4311(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                this.method_1431();
            } else if (var14 == 38) {
                GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
                this.method_5155((HopperBlock)var1, 0, 0, 0, 0, true);
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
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
            this.method_5159(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 0, var2));
            var4.end();
            if (var5 && this.field_2048) {
                int var15 = var1.method_459(var2);
                float var24 = (var15 >> 16 & 0xFF) / 255.0F;
                float var30 = (var15 >> 8 & 0xFF) / 255.0F;
                float var10 = (var15 & 0xFF) / 255.0F;
                GL11.glColor4f(var24 * var3, var30 * var3, var10 * var3, 1.0F);
            }

            var4.begin();
            var4.normal(0.0F, 1.0F, 0.0F);
            this.method_5167(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 1, var2));
            var4.end();
            if (var5 && this.field_2048) {
                GL11.glColor4f(var3, var3, var3, 1.0F);
            }

            var4.begin();
            var4.normal(0.0F, 0.0F, -1.0F);
            this.method_5170(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 2, var2));
            var4.end();
            var4.begin();
            var4.normal(0.0F, 0.0F, 1.0F);
            this.method_5171(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 3, var2));
            var4.end();
            var4.begin();
            var4.normal(-1.0F, 0.0F, 0.0F);
            this.method_5172(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 4, var2));
            var4.end();
            var4.begin();
            var4.normal(1.0F, 0.0F, 0.0F);
            this.method_5173(var1, 0.0, 0.0, 0.0, this.method_5161(var1, 5, var2));
            var4.end();
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        }
    }

    public static boolean method_1455(int var0) {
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

    public Texture method_5163(Block var1, BlockView var2, int var3, int var4, int var5, int var6) {
        return this.method_5169(var1.method_4794(var2, var3, var4, var5, var6));
    }

    public Texture method_5161(Block var1, int var2, int var3) {
        return this.method_5169(var1.getTexture(var2, var3));
    }

    public Texture method_5160(Block var1, int var2) {
        return this.method_5169(var1.getSideTexture(var2));
    }

    public Texture method_5166(Block var1) {
        return this.method_5169(var1.getSideTexture(1));
    }

    public Texture method_5169(Texture var1) {
        if (var1 == null) {
            var1 = ((SpriteAtlasTexture)MinecraftClient.getInstance().getTextureManager().getTexture(SpriteAtlasTexture.BLOCK_ATLAS_TEX))
                .getSprite("missingno");
        }

        return var1;
    }
}

