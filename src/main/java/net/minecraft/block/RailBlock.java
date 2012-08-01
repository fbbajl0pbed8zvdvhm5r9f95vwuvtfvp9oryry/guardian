package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class RailBlock extends Block {
    private final boolean field_304;

    public static final boolean method_355(World var0, int var1, int var2, int var3) {
        int var4 = var0.getBlock(var1, var2, var3);
        return var4 == Block.RAIL_BLOCK.id || var4 == Block.POWERED_RAIL.id || var4 == Block.DETECTOR_RAIL.id;
    }

    public static final boolean method_354(int var0) {
        return var0 == Block.RAIL_BLOCK.id || var0 == Block.POWERED_RAIL.id || var0 == Block.DETECTOR_RAIL.id;
    }

    protected RailBlock(int var1, int var2, boolean var3) {
        super(var1, var2, Material.DECORATION);
        this.field_304 = var3;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.setItemGroup(ItemGroup.TRANSPORTATION);
    }

    public boolean method_356() {
        return this.field_304;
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
    public BlockHitResult method_414(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        this.onRender(var1, var2, var3, var4);
        return super.method_414(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        if (var5 >= 2 && var5 <= 5) {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        }
    }

    @Override
    public int method_396(int var1, int var2) {
        if (this.field_304) {
            if (this.id == Block.POWERED_RAIL.id && (var2 & 8) == 0) {
                return this.field_439 - 16;
            }
        } else if (var2 >= 6) {
            return this.field_439 - 16;
        }

        return this.field_439;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 9;
    }

    @Override
    public int getDropCount(Random var1) {
        return 1;
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return var1.isTopSolid(var2, var3 - 1, var4);
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        if (!var1.isClient) {
            this.method_352(var1, var2, var3, var4, true);
            if (this.id == Block.POWERED_RAIL.id) {
                this.onNeighborUpdate(var1, var2, var3, var4, this.id);
            }
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isClient) {
            int var6 = var1.getBlockData(var2, var3, var4);
            int var7 = var6;
            if (this.field_304) {
                var7 &= 7;
            }

            boolean var8 = false;
            if (!var1.isTopSolid(var2, var3 - 1, var4)) {
                var8 = true;
            }

            if (var7 == 2 && !var1.isTopSolid(var2 + 1, var3, var4)) {
                var8 = true;
            }

            if (var7 == 3 && !var1.isTopSolid(var2 - 1, var3, var4)) {
                var8 = true;
            }

            if (var7 == 4 && !var1.isTopSolid(var2, var3, var4 - 1)) {
                var8 = true;
            }

            if (var7 == 5 && !var1.isTopSolid(var2, var3, var4 + 1)) {
                var8 = true;
            }

            if (var8) {
                this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
                var1.method_3690(var2, var3, var4, 0);
            } else if (this.id == Block.POWERED_RAIL.id) {
                boolean var9 = var1.isAnyFacePowered(var2, var3, var4);
                var9 = var9 || this.method_351(var1, var2, var3, var4, var6, true, 0) || this.method_351(var1, var2, var3, var4, var6, false, 0);
                boolean var10 = false;
                if (var9 && (var6 & 8) == 0) {
                    var1.method_3672(var2, var3, var4, var7 | 8);
                    var10 = true;
                } else if (!var9 && (var6 & 8) != 0) {
                    var1.method_3672(var2, var3, var4, var7);
                    var10 = true;
                }

                if (var10) {
                    var1.updateNeighbors(var2, var3 - 1, var4, this.id);
                    if (var7 == 2 || var7 == 3 || var7 == 4 || var7 == 5) {
                        var1.updateNeighbors(var2, var3 + 1, var4, this.id);
                    }
                }
            } else if (var5 > 0
                && Block.BLOCKS[var5].emitsRedstonePower()
                && !this.field_304
                && class_174.method_360(new class_174(this, var1, var2, var3, var4)) == 3) {
                this.method_352(var1, var2, var3, var4, false);
            }
        }
    }

    private void method_352(World var1, int var2, int var3, int var4, boolean var5) {
        if (!var1.isClient) {
            new class_174(this, var1, var2, var3, var4).method_362(var1.isAnyFacePowered(var2, var3, var4), var5);
        }
    }

    private boolean method_351(World var1, int var2, int var3, int var4, int var5, boolean var6, int var7) {
        if (var7 >= 8) {
            return false;
        }

        int var8 = var5 & 7;
        boolean var9 = true;
        switch (var8) {
            case 0:
                if (var6) {
                    var4++;
                } else {
                    var4--;
                }
                break;
            case 1:
                if (var6) {
                    var2--;
                } else {
                    var2++;
                }
                break;
            case 2:
                if (var6) {
                    var2--;
                } else {
                    var2++;
                    var3++;
                    var9 = false;
                }

                var8 = 1;
                break;
            case 3:
                if (var6) {
                    var2--;
                    var3++;
                    var9 = false;
                } else {
                    var2++;
                }

                var8 = 1;
                break;
            case 4:
                if (var6) {
                    var4++;
                } else {
                    var4--;
                    var3++;
                    var9 = false;
                }

                var8 = 0;
                break;
            case 5:
                if (var6) {
                    var4++;
                    var3++;
                    var9 = false;
                } else {
                    var4--;
                }

                var8 = 0;
        }

        return this.method_353(var1, var2, var3, var4, var6, var7, var8) ? true : var9 && this.method_353(var1, var2, var3 - 1, var4, var6, var7, var8);
    }

    private boolean method_353(World var1, int var2, int var3, int var4, boolean var5, int var6, int var7) {
        int var8 = var1.getBlock(var2, var3, var4);
        if (var8 == Block.POWERED_RAIL.id) {
            int var9 = var1.getBlockData(var2, var3, var4);
            int var10 = var9 & 7;
            if (var7 == 1 && (var10 == 0 || var10 == 4 || var10 == 5)) {
                return false;
            }

            if (var7 == 0 && (var10 == 1 || var10 == 2 || var10 == 3)) {
                return false;
            }

            if ((var9 & 8) != 0) {
                if (var1.isAnyFacePowered(var2, var3, var4)) {
                    return true;
                }

                return this.method_351(var1, var2, var3, var4, var9, var5, var6 + 1);
            }
        }

        return false;
    }

    @Override
    public int getPistonInteractionType() {
        return 0;
    }
}

