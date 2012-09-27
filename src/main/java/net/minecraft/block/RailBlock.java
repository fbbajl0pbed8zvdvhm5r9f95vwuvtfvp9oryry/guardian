package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class RailBlock extends Block {
    private final boolean alwaysStraight;

    public static final boolean isRail(World var0, int var1, int var2, int var3) {
        int var4 = var0.getBlock(var1, var2, var3);
        return var4 == Block.RAIL.id || var4 == Block.POWERED_RAIL.id || var4 == Block.DETECTOR_RAIL.id;
    }

    public static final boolean isRail(int var0) {
        return var0 == Block.RAIL.id || var0 == Block.POWERED_RAIL.id || var0 == Block.DETECTOR_RAIL.id;
    }

    protected RailBlock(int var1, int var2, boolean var3) {
        super(var1, var2, Material.DECORATION);
        this.alwaysStraight = var3;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        this.setCreativeModeTab(CreativeModeTab.TRANSPORTATION);
    }

    public boolean isAlwaysStraight() {
        return this.alwaysStraight;
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public HitResult rayTrace(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        this.updateShape(var1, var2, var3, var4);
        return super.rayTrace(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        if (var5 >= 2 && var5 <= 5) {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.125F, 1.0F);
        }
    }

    @Override
    public int getSprite(int var1, int var2) {
        if (this.alwaysStraight) {
            if (this.id == Block.POWERED_RAIL.id && (var2 & 8) == 0) {
                return this.sprite - 16;
            }
        } else if (var2 >= 6) {
            return this.sprite - 16;
        }

        return this.sprite;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getRenderType() {
        return 9;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return var1.hasSolidTop(var2, var3 - 1, var4);
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        if (!var1.isMultiplayer) {
            this.updateShape(var1, var2, var3, var4, true);
            if (this.id == Block.POWERED_RAIL.id) {
                this.neighborChanged(var1, var2, var3, var4, this.id);
            }
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isMultiplayer) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            int var7 = var6;
            if (this.alwaysStraight) {
                var7 &= 7;
            }

            boolean var8 = false;
            if (!var1.hasSolidTop(var2, var3 - 1, var4)) {
                var8 = true;
            }

            if (var7 == 2 && !var1.hasSolidTop(var2 + 1, var3, var4)) {
                var8 = true;
            }

            if (var7 == 3 && !var1.hasSolidTop(var2 - 1, var3, var4)) {
                var8 = true;
            }

            if (var7 == 4 && !var1.hasSolidTop(var2, var3, var4 - 1)) {
                var8 = true;
            }

            if (var7 == 5 && !var1.hasSolidTop(var2, var3, var4 + 1)) {
                var8 = true;
            }

            if (var8) {
                this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
                var1.setBlock(var2, var3, var4, 0);
            } else if (this.id == Block.POWERED_RAIL.id) {
                boolean var9 = var1.hasNeighborSignal(var2, var3, var4);
                var9 = var9
                    || this.isPoweredByConnectedRails(var1, var2, var3, var4, var6, true, 0)
                    || this.isPoweredByConnectedRails(var1, var2, var3, var4, var6, false, 0);
                boolean var10 = false;
                if (var9 && (var6 & 8) == 0) {
                    var1.setBlockMetadata(var2, var3, var4, var7 | 8);
                    var10 = true;
                } else if (!var9 && (var6 & 8) != 0) {
                    var1.setBlockMetadata(var2, var3, var4, var7);
                    var10 = true;
                }

                if (var10) {
                    var1.updateNeighbors(var2, var3 - 1, var4, this.id);
                    if (var7 == 2 || var7 == 3 || var7 == 4 || var7 == 5) {
                        var1.updateNeighbors(var2, var3 + 1, var4, this.id);
                    }
                }
            } else if (var5 > 0
                && Block.BY_ID[var5].isSignalSource()
                && !this.alwaysStraight
                && RailBlock__RailNode.m_40175913(new RailBlock__RailNode(this, var1, var2, var3, var4)) == 3) {
                this.updateShape(var1, var2, var3, var4, false);
            }
        }
    }

    private void updateShape(World var1, int var2, int var3, int var4, boolean var5) {
        if (!var1.isMultiplayer) {
            new RailBlock__RailNode(this, var1, var2, var3, var4).updateState(var1.hasNeighborSignal(var2, var3, var4), var5);
        }
    }

    private boolean isPoweredByConnectedRails(World var1, int var2, int var3, int var4, int var5, boolean var6, int var7) {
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

        return this.isPoweredByRail(var1, var2, var3, var4, var6, var7, var8)
            ? true
            : var9 && this.isPoweredByRail(var1, var2, var3 - 1, var4, var6, var7, var8);
    }

    private boolean isPoweredByRail(World var1, int var2, int var3, int var4, boolean var5, int var6, int var7) {
        int var8 = var1.getBlock(var2, var3, var4);
        if (var8 == Block.POWERED_RAIL.id) {
            int var9 = var1.getBlockMetadata(var2, var3, var4);
            int var10 = var9 & 7;
            if (var7 == 1 && (var10 == 0 || var10 == 4 || var10 == 5)) {
                return false;
            }

            if (var7 == 0 && (var10 == 1 || var10 == 2 || var10 == 3)) {
                return false;
            }

            if ((var9 & 8) != 0) {
                if (var1.hasNeighborSignal(var2, var3, var4)) {
                    return true;
                }

                return this.isPoweredByConnectedRails(var1, var2, var3, var4, var9, var5, var6 + 1);
            }
        }

        return false;
    }

    @Override
    public int getPistonMoveBehavior() {
        return 0;
    }
}

