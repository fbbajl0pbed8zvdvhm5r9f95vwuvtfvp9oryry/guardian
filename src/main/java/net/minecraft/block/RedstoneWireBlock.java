package net.minecraft.block;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class RedstoneWireBlock extends Block {
    private boolean wiresGivePower = true;
    private Set affectedNeighbors = new HashSet();
    @Environment(EnvType.CLIENT)
    private Texture field_5590;
    @Environment(EnvType.CLIENT)
    private Texture field_5592;
    @Environment(EnvType.CLIENT)
    private Texture field_5593;
    @Environment(EnvType.CLIENT)
    private Texture field_5591;

    public RedstoneWireBlock() {
        super(Material.DECORATION);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 5;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getTint(BlockView var1, int var2, int var3, int var4) {
        return 8388608;
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4) || var1.getBlock(var2, var3 - 1, var4) == Blocks.GLOWSTONE;
    }

    private void method_375(World var1, int var2, int var3, int var4) {
        this.method_371(var1, var2, var3, var4, var2, var3, var4);
        ArrayList var5 = new ArrayList(this.affectedNeighbors);
        this.affectedNeighbors.clear();

        for (int var6 = 0; var6 < var5.size(); var6++) {
            Vec3i var7 = (Vec3i)var5.get(var6);
            var1.notifyOfNeighborChange(var7.x, var7.y, var7.z, this);
        }
    }

    private void method_371(World var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        int var8 = var1.getBlockData(var2, var3, var4);
        int var9 = 0;
        var9 = this.method_372(var1, var5, var6, var7, var9);
        this.wiresGivePower = false;
        int var10 = var1.method_4710(var2, var3, var4);
        this.wiresGivePower = true;
        if (var10 > 0 && var10 > var9 - 1) {
            var9 = var10;
        }

        int var11 = 0;

        for (int var12 = 0; var12 < 4; var12++) {
            int var13 = var2;
            int var14 = var4;
            if (var12 == 0) {
                var13--;
            }

            if (var12 == 1) {
                var13++;
            }

            if (var12 == 2) {
                var14--;
            }

            if (var12 == 3) {
                var14++;
            }

            if (var13 != var5 || var14 != var7) {
                var11 = this.method_372(var1, var13, var3, var14, var11);
            }

            if (var1.getBlock(var13, var3, var14).isFullCube() && !var1.getBlock(var2, var3 + 1, var4).isFullCube()) {
                if ((var13 != var5 || var14 != var7) && var3 >= var6) {
                    var11 = this.method_372(var1, var13, var3 + 1, var14, var11);
                }
            } else if (!var1.getBlock(var13, var3, var14).isFullCube() && (var13 != var5 || var14 != var7) && var3 <= var6) {
                var11 = this.method_372(var1, var13, var3 - 1, var14, var11);
            }
        }

        if (var11 > var9) {
            var9 = var11 - 1;
        } else if (var9 > 0) {
            var9--;
        } else {
            var9 = 0;
        }

        if (var10 > var9 - 1) {
            var9 = var10;
        }

        if (var8 != var9) {
            var1.method_4718(var2, var3, var4, var9, 2);
            this.affectedNeighbors.add(new Vec3i(var2, var3, var4));
            this.affectedNeighbors.add(new Vec3i(var2 - 1, var3, var4));
            this.affectedNeighbors.add(new Vec3i(var2 + 1, var3, var4));
            this.affectedNeighbors.add(new Vec3i(var2, var3 - 1, var4));
            this.affectedNeighbors.add(new Vec3i(var2, var3 + 1, var4));
            this.affectedNeighbors.add(new Vec3i(var2, var3, var4 - 1));
            this.affectedNeighbors.add(new Vec3i(var2, var3, var4 + 1));
        }
    }

    private void method_376(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2, var3, var4) == this) {
            var1.notifyOfNeighborChange(var2, var3, var4, this);
            var1.notifyOfNeighborChange(var2 - 1, var3, var4, this);
            var1.notifyOfNeighborChange(var2 + 1, var3, var4, this);
            var1.notifyOfNeighborChange(var2, var3, var4 - 1, this);
            var1.notifyOfNeighborChange(var2, var3, var4 + 1, this);
            var1.notifyOfNeighborChange(var2, var3 - 1, var4, this);
            var1.notifyOfNeighborChange(var2, var3 + 1, var4, this);
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
        if (!var1.isClient) {
            this.method_375(var1, var2, var3, var4);
            var1.notifyOfNeighborChange(var2, var3 + 1, var4, this);
            var1.notifyOfNeighborChange(var2, var3 - 1, var4, this);
            this.method_376(var1, var2 - 1, var3, var4);
            this.method_376(var1, var2 + 1, var3, var4);
            this.method_376(var1, var2, var3, var4 - 1);
            this.method_376(var1, var2, var3, var4 + 1);
            if (var1.getBlock(var2 - 1, var3, var4).isFullCube()) {
                this.method_376(var1, var2 - 1, var3 + 1, var4);
            } else {
                this.method_376(var1, var2 - 1, var3 - 1, var4);
            }

            if (var1.getBlock(var2 + 1, var3, var4).isFullCube()) {
                this.method_376(var1, var2 + 1, var3 + 1, var4);
            } else {
                this.method_376(var1, var2 + 1, var3 - 1, var4);
            }

            if (var1.getBlock(var2, var3, var4 - 1).isFullCube()) {
                this.method_376(var1, var2, var3 + 1, var4 - 1);
            } else {
                this.method_376(var1, var2, var3 - 1, var4 - 1);
            }

            if (var1.getBlock(var2, var3, var4 + 1).isFullCube()) {
                this.method_376(var1, var2, var3 + 1, var4 + 1);
            } else {
                this.method_376(var1, var2, var3 - 1, var4 + 1);
            }
        }
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        super.method_411(var1, var2, var3, var4, var5, var6);
        if (!var1.isClient) {
            var1.notifyOfNeighborChange(var2, var3 + 1, var4, this);
            var1.notifyOfNeighborChange(var2, var3 - 1, var4, this);
            var1.notifyOfNeighborChange(var2 + 1, var3, var4, this);
            var1.notifyOfNeighborChange(var2 - 1, var3, var4, this);
            var1.notifyOfNeighborChange(var2, var3, var4 + 1, this);
            var1.notifyOfNeighborChange(var2, var3, var4 - 1, this);
            this.method_375(var1, var2, var3, var4);
            this.method_376(var1, var2 - 1, var3, var4);
            this.method_376(var1, var2 + 1, var3, var4);
            this.method_376(var1, var2, var3, var4 - 1);
            this.method_376(var1, var2, var3, var4 + 1);
            if (var1.getBlock(var2 - 1, var3, var4).isFullCube()) {
                this.method_376(var1, var2 - 1, var3 + 1, var4);
            } else {
                this.method_376(var1, var2 - 1, var3 - 1, var4);
            }

            if (var1.getBlock(var2 + 1, var3, var4).isFullCube()) {
                this.method_376(var1, var2 + 1, var3 + 1, var4);
            } else {
                this.method_376(var1, var2 + 1, var3 - 1, var4);
            }

            if (var1.getBlock(var2, var3, var4 - 1).isFullCube()) {
                this.method_376(var1, var2, var3 + 1, var4 - 1);
            } else {
                this.method_376(var1, var2, var3 - 1, var4 - 1);
            }

            if (var1.getBlock(var2, var3, var4 + 1).isFullCube()) {
                this.method_376(var1, var2, var3 + 1, var4 + 1);
            } else {
                this.method_376(var1, var2, var3 - 1, var4 + 1);
            }
        }
    }

    private int method_372(World var1, int var2, int var3, int var4, int var5) {
        if (var1.getBlock(var2, var3, var4) != this) {
            return var5;
        }

        int var6 = var1.getBlockData(var2, var3, var4);
        return var6 > var5 ? var6 : var5;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        if (!var1.isClient) {
            boolean var6 = this.canPlaceBlockAt(var1, var2, var3, var4);
            if (var6) {
                this.method_375(var1, var2, var3, var4);
            } else {
                this.canStayPlaced(var1, var2, var3, var4, 0, 0);
                var1.method_4722(var2, var3, var4);
            }

            super.onNeighborUpdate(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Items.REDSTONE;
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return !this.wiresGivePower ? 0 : this.getWeakRedstonePower(var1, var2, var3, var4, var5);
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        if (!this.wiresGivePower) {
            return 0;
        }

        int var6 = var1.getBlockData(var2, var3, var4);
        if (var6 == 0) {
            return 0;
        }

        if (var5 == 1) {
            return var6;
        }

        boolean var7 = method_374(var1, var2 - 1, var3, var4, 1)
            || !var1.getBlock(var2 - 1, var3, var4).isFullCube() && method_374(var1, var2 - 1, var3 - 1, var4, -1);
        boolean var8 = method_374(var1, var2 + 1, var3, var4, 3)
            || !var1.getBlock(var2 + 1, var3, var4).isFullCube() && method_374(var1, var2 + 1, var3 - 1, var4, -1);
        boolean var9 = method_374(var1, var2, var3, var4 - 1, 2)
            || !var1.getBlock(var2, var3, var4 - 1).isFullCube() && method_374(var1, var2, var3 - 1, var4 - 1, -1);
        boolean var10 = method_374(var1, var2, var3, var4 + 1, 0)
            || !var1.getBlock(var2, var3, var4 + 1).isFullCube() && method_374(var1, var2, var3 - 1, var4 + 1, -1);
        if (!var1.getBlock(var2, var3 + 1, var4).isFullCube()) {
            if (var1.getBlock(var2 - 1, var3, var4).isFullCube() && method_374(var1, var2 - 1, var3 + 1, var4, -1)) {
                var7 = true;
            }

            if (var1.getBlock(var2 + 1, var3, var4).isFullCube() && method_374(var1, var2 + 1, var3 + 1, var4, -1)) {
                var8 = true;
            }

            if (var1.getBlock(var2, var3, var4 - 1).isFullCube() && method_374(var1, var2, var3 + 1, var4 - 1, -1)) {
                var9 = true;
            }

            if (var1.getBlock(var2, var3, var4 + 1).isFullCube() && method_374(var1, var2, var3 + 1, var4 + 1, -1)) {
                var10 = true;
            }
        }

        if (!var9 && !var8 && !var7 && !var10 && var5 >= 2 && var5 <= 5) {
            return var6;
        } else if (var5 == 2 && var9 && !var7 && !var8) {
            return var6;
        } else if (var5 == 3 && var10 && !var7 && !var8) {
            return var6;
        } else if (var5 == 4 && var7 && !var9 && !var10) {
            return var6;
        } else {
            return var5 == 5 && var8 && !var9 && !var10 ? var6 : 0;
        }
    }

    @Override
    public boolean emitsRedstonePower() {
        return this.wiresGivePower;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        if (var6 > 0) {
            double var7 = var2 + 0.5 + (var5.nextFloat() - 0.5) * 0.2;
            double var9 = var3 + 0.0625F;
            double var11 = var4 + 0.5 + (var5.nextFloat() - 0.5) * 0.2;
            float var13 = var6 / 15.0F;
            float var14 = var13 * 0.6F + 0.4F;
            if (var6 == 0) {
                var14 = 0.0F;
            }

            float var15 = var13 * var13 * 0.7F - 0.5F;
            float var16 = var13 * var13 * 0.6F - 0.7F;
            if (var15 < 0.0F) {
                var15 = 0.0F;
            }

            if (var16 < 0.0F) {
                var16 = 0.0F;
            }

            var1.spawnParticle("reddust", var7, var9, var11, var14, var15, var16);
        }
    }

    public static boolean method_373(BlockView var0, int var1, int var2, int var3, int var4) {
        Block var5 = var0.getBlock(var1, var2, var3);
        if (var5 == Blocks.REDSTONE_WIRE) {
            return true;
        }

        if (!Blocks.UNPOWERED_REPEATER.isComparator(var5)) {
            return var5.emitsRedstonePower() && var4 != -1;
        }

        int var6 = var0.getBlockData(var1, var2, var3);
        return var4 == (var6 & 3) || var4 == Axis.OPPOSITE[var6 & 3];
    }

    public static boolean method_374(BlockView var0, int var1, int var2, int var3, int var4) {
        if (method_373(var0, var1, var2, var3, var4)) {
            return true;
        } else if (var0.getBlock(var1, var2, var3) == Blocks.POWERED_REPEATER) {
            int var5 = var0.getBlockData(var1, var2, var3);
            return var4 == (var5 & 3);
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Items.REDSTONE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5590 = var1.registerTexture(this.getTextureName() + "_" + "cross");
        this.field_5592 = var1.registerTexture(this.getTextureName() + "_" + "line");
        this.field_5593 = var1.registerTexture(this.getTextureName() + "_" + "cross_overlay");
        this.field_5591 = var1.registerTexture(this.getTextureName() + "_" + "line_overlay");
        this.side = this.field_5590;
    }

    @Environment(EnvType.CLIENT)
    public static Texture method_4784(String var0) {
        if (var0.equals("cross")) {
            return Blocks.REDSTONE_WIRE.field_5590;
        } else if (var0.equals("line")) {
            return Blocks.REDSTONE_WIRE.field_5592;
        } else if (var0.equals("cross_overlay")) {
            return Blocks.REDSTONE_WIRE.field_5593;
        } else {
            return var0.equals("line_overlay") ? Blocks.REDSTONE_WIRE.field_5591 : null;
        }
    }
}

