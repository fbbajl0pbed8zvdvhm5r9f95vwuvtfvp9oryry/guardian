package net.minecraft.block;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class RedstoneWireBlock extends Block {
    private boolean wiresGivePower = true;
    private Set affectedNeighbors = new HashSet();

    public RedstoneWireBlock(int var1, int var2) {
        super(var1, var2, Material.DECORATION);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
    }

    @Override
    public int method_396(int var1, int var2) {
        return this.field_439;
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
        return var1.isTopSolid(var2, var3 - 1, var4) || var1.getBlock(var2, var3 - 1, var4) == Block.GLOWSTONE.id;
    }

    private void method_375(World var1, int var2, int var3, int var4) {
        this.method_371(var1, var2, var3, var4, var2, var3, var4);
        ArrayList var5 = new ArrayList(this.affectedNeighbors);
        this.affectedNeighbors.clear();

        for (int var6 = 0; var6 < var5.size(); var6++) {
            Vec3i var7 = (Vec3i)var5.get(var6);
            var1.updateNeighbors(var7.x, var7.y, var7.z, this.id);
        }
    }

    private void method_371(World var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        int var8 = var1.getBlockData(var2, var3, var4);
        int var9 = 0;
        this.wiresGivePower = false;
        boolean var10 = var1.isAnyFacePowered(var2, var3, var4);
        this.wiresGivePower = true;
        if (var10) {
            var9 = 15;
        } else {
            for (int var11 = 0; var11 < 4; var11++) {
                int var12 = var2;
                int var13 = var4;
                if (var11 == 0) {
                    var12--;
                }

                if (var11 == 1) {
                    var12++;
                }

                if (var11 == 2) {
                    var13--;
                }

                if (var11 == 3) {
                    var13++;
                }

                if (var12 != var5 || var3 != var6 || var13 != var7) {
                    var9 = this.method_372(var1, var12, var3, var13, var9);
                }

                if (var1.isBlockSolid(var12, var3, var13) && !var1.isBlockSolid(var2, var3 + 1, var4)) {
                    if (var12 != var5 || var3 + 1 != var6 || var13 != var7) {
                        var9 = this.method_372(var1, var12, var3 + 1, var13, var9);
                    }
                } else if (!var1.isBlockSolid(var12, var3, var13) && (var12 != var5 || var3 - 1 != var6 || var13 != var7)) {
                    var9 = this.method_372(var1, var12, var3 - 1, var13, var9);
                }
            }

            if (var9 > 0) {
                var9--;
            } else {
                var9 = 0;
            }
        }

        if (var8 != var9) {
            var1.field_4555 = true;
            var1.method_3672(var2, var3, var4, var9);
            var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
            var1.field_4555 = false;

            for (int var18 = 0; var18 < 4; var18++) {
                int var19 = var2;
                int var20 = var4;
                int var14 = var3 - 1;
                if (var18 == 0) {
                    var19--;
                }

                if (var18 == 1) {
                    var19++;
                }

                if (var18 == 2) {
                    var20--;
                }

                if (var18 == 3) {
                    var20++;
                }

                if (var1.isBlockSolid(var19, var3, var20)) {
                    var14 += 2;
                }

                int var15 = 0;
                var15 = this.method_372(var1, var19, var3, var20, -1);
                var9 = var1.getBlockData(var2, var3, var4);
                if (var9 > 0) {
                    var9--;
                }

                if (var15 >= 0 && var15 != var9) {
                    this.method_371(var1, var19, var3, var20, var2, var3, var4);
                }

                var15 = this.method_372(var1, var19, var14, var20, -1);
                var9 = var1.getBlockData(var2, var3, var4);
                if (var9 > 0) {
                    var9--;
                }

                if (var15 >= 0 && var15 != var9) {
                    this.method_371(var1, var19, var14, var20, var2, var3, var4);
                }
            }

            if (var8 < var9 || var9 == 0) {
                this.affectedNeighbors.add(new Vec3i(var2, var3, var4));
                this.affectedNeighbors.add(new Vec3i(var2 - 1, var3, var4));
                this.affectedNeighbors.add(new Vec3i(var2 + 1, var3, var4));
                this.affectedNeighbors.add(new Vec3i(var2, var3 - 1, var4));
                this.affectedNeighbors.add(new Vec3i(var2, var3 + 1, var4));
                this.affectedNeighbors.add(new Vec3i(var2, var3, var4 - 1));
                this.affectedNeighbors.add(new Vec3i(var2, var3, var4 + 1));
            }
        }
    }

    private void method_376(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2, var3, var4) == this.id) {
            var1.updateNeighbors(var2, var3, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
        if (!var1.isClient) {
            this.method_375(var1, var2, var3, var4);
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            this.method_376(var1, var2 - 1, var3, var4);
            this.method_376(var1, var2 + 1, var3, var4);
            this.method_376(var1, var2, var3, var4 - 1);
            this.method_376(var1, var2, var3, var4 + 1);
            if (var1.isBlockSolid(var2 - 1, var3, var4)) {
                this.method_376(var1, var2 - 1, var3 + 1, var4);
            } else {
                this.method_376(var1, var2 - 1, var3 - 1, var4);
            }

            if (var1.isBlockSolid(var2 + 1, var3, var4)) {
                this.method_376(var1, var2 + 1, var3 + 1, var4);
            } else {
                this.method_376(var1, var2 + 1, var3 - 1, var4);
            }

            if (var1.isBlockSolid(var2, var3, var4 - 1)) {
                this.method_376(var1, var2, var3 + 1, var4 - 1);
            } else {
                this.method_376(var1, var2, var3 - 1, var4 - 1);
            }

            if (var1.isBlockSolid(var2, var3, var4 + 1)) {
                this.method_376(var1, var2, var3 + 1, var4 + 1);
            } else {
                this.method_376(var1, var2, var3 - 1, var4 + 1);
            }
        }
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
        super.method_411(var1, var2, var3, var4, var5, var6);
        if (!var1.isClient) {
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            this.method_375(var1, var2, var3, var4);
            this.method_376(var1, var2 - 1, var3, var4);
            this.method_376(var1, var2 + 1, var3, var4);
            this.method_376(var1, var2, var3, var4 - 1);
            this.method_376(var1, var2, var3, var4 + 1);
            if (var1.isBlockSolid(var2 - 1, var3, var4)) {
                this.method_376(var1, var2 - 1, var3 + 1, var4);
            } else {
                this.method_376(var1, var2 - 1, var3 - 1, var4);
            }

            if (var1.isBlockSolid(var2 + 1, var3, var4)) {
                this.method_376(var1, var2 + 1, var3 + 1, var4);
            } else {
                this.method_376(var1, var2 + 1, var3 - 1, var4);
            }

            if (var1.isBlockSolid(var2, var3, var4 - 1)) {
                this.method_376(var1, var2, var3 + 1, var4 - 1);
            } else {
                this.method_376(var1, var2, var3 - 1, var4 - 1);
            }

            if (var1.isBlockSolid(var2, var3, var4 + 1)) {
                this.method_376(var1, var2, var3 + 1, var4 + 1);
            } else {
                this.method_376(var1, var2, var3 - 1, var4 + 1);
            }
        }
    }

    private int method_372(World var1, int var2, int var3, int var4, int var5) {
        if (var1.getBlock(var2, var3, var4) != this.id) {
            return var5;
        }

        int var6 = var1.getBlockData(var2, var3, var4);
        return var6 > var5 ? var6 : var5;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isClient) {
            int var6 = var1.getBlockData(var2, var3, var4);
            boolean var7 = this.canPlaceBlockAt(var1, var2, var3, var4);
            if (var7) {
                this.method_375(var1, var2, var3, var4);
            } else {
                this.canStayPlaced(var1, var2, var3, var4, var6, 0);
                var1.method_3690(var2, var3, var4, 0);
            }

            super.onNeighborUpdate(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Item.REDSTONE.id;
    }

    @Override
    public boolean method_444(BlockView var1, int var2, int var3, int var4, int var5) {
        return !this.wiresGivePower ? false : this.method_426(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean method_426(BlockView var1, int var2, int var3, int var4, int var5) {
        if (!this.wiresGivePower) {
            return false;
        }

        if (var1.getBlockData(var2, var3, var4) == 0) {
            return false;
        }

        if (var5 == 1) {
            return true;
        }

        boolean var6 = method_374(var1, var2 - 1, var3, var4, 1) || !var1.isBlockSolid(var2 - 1, var3, var4) && method_374(var1, var2 - 1, var3 - 1, var4, -1);
        boolean var7 = method_374(var1, var2 + 1, var3, var4, 3) || !var1.isBlockSolid(var2 + 1, var3, var4) && method_374(var1, var2 + 1, var3 - 1, var4, -1);
        boolean var8 = method_374(var1, var2, var3, var4 - 1, 2) || !var1.isBlockSolid(var2, var3, var4 - 1) && method_374(var1, var2, var3 - 1, var4 - 1, -1);
        boolean var9 = method_374(var1, var2, var3, var4 + 1, 0) || !var1.isBlockSolid(var2, var3, var4 + 1) && method_374(var1, var2, var3 - 1, var4 + 1, -1);
        if (!var1.isBlockSolid(var2, var3 + 1, var4)) {
            if (var1.isBlockSolid(var2 - 1, var3, var4) && method_374(var1, var2 - 1, var3 + 1, var4, -1)) {
                var6 = true;
            }

            if (var1.isBlockSolid(var2 + 1, var3, var4) && method_374(var1, var2 + 1, var3 + 1, var4, -1)) {
                var7 = true;
            }

            if (var1.isBlockSolid(var2, var3, var4 - 1) && method_374(var1, var2, var3 + 1, var4 - 1, -1)) {
                var8 = true;
            }

            if (var1.isBlockSolid(var2, var3, var4 + 1) && method_374(var1, var2, var3 + 1, var4 + 1, -1)) {
                var9 = true;
            }
        }

        if (!var8 && !var7 && !var6 && !var9 && var5 >= 2 && var5 <= 5) {
            return true;
        } else if (var5 == 2 && var8 && !var6 && !var7) {
            return true;
        } else if (var5 == 3 && var9 && !var6 && !var7) {
            return true;
        } else {
            return var5 == 4 && var6 && !var8 && !var9 ? true : var5 == 5 && var7 && !var8 && !var9;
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
        int var5 = var0.getBlock(var1, var2, var3);
        if (var5 == Block.field_408.id) {
            return true;
        } else if (var5 == 0) {
            return false;
        } else if (var5 == Block.field_447.id || var5 == Block.field_448.id) {
            int var6 = var0.getBlockData(var1, var2, var3);
            return var4 == (var6 & 3) || var4 == Axis.OPPOSITE[var6 & 3];
        } else {
            return Block.BLOCKS[var5].emitsRedstonePower() && var4 != -1;
        }
    }

    public static boolean method_374(BlockView var0, int var1, int var2, int var3, int var4) {
        if (method_373(var0, var1, var2, var3, var4)) {
            return true;
        } else {
            int var5 = var0.getBlock(var1, var2, var3);
            if (var5 == Block.field_448.id) {
                int var6 = var0.getBlockData(var1, var2, var3);
                return var4 == (var6 & 3);
            } else {
                return false;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        return Item.REDSTONE.id;
    }
}

