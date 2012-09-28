package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class StairsBlock extends Block {
    private static final int[][] ROTATIONS = new int[][]{{2, 6}, {3, 7}, {2, 3}, {6, 7}, {0, 4}, {1, 5}, {0, 1}, {4, 5}};
    private static final int[] f_18966084 = new int[]{1, -1, 0, 0};
    private static final int[] f_32007394 = new int[]{0, 0, 1, -1};
    private final Block baseBlock;
    private final int type;
    private boolean isCorner = false;
    private int stairType = 0;

    protected StairsBlock(int var1, Block var2, int var3) {
        super(var1, var2.sprite, var2.material);
        this.baseBlock = var2;
        this.type = var3;
        this.setStrength(var2.miningTime);
        this.setBlastResistance(var2.blastResistance / 3.0F);
        this.setSounds(var2.sounds);
        this.setOpacity(255);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        if (this.isCorner) {
            this.setShape(
                0.5F * (this.stairType % 2),
                0.5F * (this.stairType / 2 % 2),
                0.5F * (this.stairType / 4 % 2),
                0.5F + 0.5F * (this.stairType % 2),
                0.5F + 0.5F * (this.stairType / 2 % 2),
                0.5F + 0.5F * (this.stairType / 4 % 2)
            );
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getRenderType() {
        return 10;
    }

    public void setBaseShapeForCollisions(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        if ((var5 & 4) != 0) {
            this.setShape(0.0F, 0.5F, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
        }
    }

    public static boolean isStair(int var0) {
        return var0 > 0 && Block.BY_ID[var0] instanceof StairsBlock;
    }

    private boolean isStairSameHalfSameFacing(WorldView var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlock(var2, var3, var4);
        return isStair(var6) && var1.getBlockMetadata(var2, var3, var4) == var5;
    }

    public boolean isInnerStair(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        int var6 = var5 & 3;
        float var7 = 0.5F;
        float var8 = 1.0F;
        if ((var5 & 4) != 0) {
            var7 = 0.0F;
            var8 = 0.5F;
        }

        float var9 = 0.0F;
        float var10 = 1.0F;
        float var11 = 0.0F;
        float var12 = 0.5F;
        boolean var13 = true;
        if (var6 == 0) {
            var9 = 0.5F;
            var12 = 1.0F;
            int var14 = var1.getBlock(var2 + 1, var3, var4);
            int var15 = var1.getBlockMetadata(var2 + 1, var3, var4);
            if (isStair(var14) && (var5 & 4) == (var15 & 4)) {
                int var16 = var15 & 3;
                if (var16 == 3 && !this.isStairSameHalfSameFacing(var1, var2, var3, var4 + 1, var5)) {
                    var12 = 0.5F;
                    var13 = false;
                } else if (var16 == 2 && !this.isStairSameHalfSameFacing(var1, var2, var3, var4 - 1, var5)) {
                    var11 = 0.5F;
                    var13 = false;
                }
            }
        } else if (var6 == 1) {
            var10 = 0.5F;
            var12 = 1.0F;
            int var17 = var1.getBlock(var2 - 1, var3, var4);
            int var20 = var1.getBlockMetadata(var2 - 1, var3, var4);
            if (isStair(var17) && (var5 & 4) == (var20 & 4)) {
                int var23 = var20 & 3;
                if (var23 == 3 && !this.isStairSameHalfSameFacing(var1, var2, var3, var4 + 1, var5)) {
                    var12 = 0.5F;
                    var13 = false;
                } else if (var23 == 2 && !this.isStairSameHalfSameFacing(var1, var2, var3, var4 - 1, var5)) {
                    var11 = 0.5F;
                    var13 = false;
                }
            }
        } else if (var6 == 2) {
            var11 = 0.5F;
            var12 = 1.0F;
            int var18 = var1.getBlock(var2, var3, var4 + 1);
            int var21 = var1.getBlockMetadata(var2, var3, var4 + 1);
            if (isStair(var18) && (var5 & 4) == (var21 & 4)) {
                int var24 = var21 & 3;
                if (var24 == 1 && !this.isStairSameHalfSameFacing(var1, var2 + 1, var3, var4, var5)) {
                    var10 = 0.5F;
                    var13 = false;
                } else if (var24 == 0 && !this.isStairSameHalfSameFacing(var1, var2 - 1, var3, var4, var5)) {
                    var9 = 0.5F;
                    var13 = false;
                }
            }
        } else if (var6 == 3) {
            int var19 = var1.getBlock(var2, var3, var4 - 1);
            int var22 = var1.getBlockMetadata(var2, var3, var4 - 1);
            if (isStair(var19) && (var5 & 4) == (var22 & 4)) {
                int var25 = var22 & 3;
                if (var25 == 1 && !this.isStairSameHalfSameFacing(var1, var2 + 1, var3, var4, var5)) {
                    var10 = 0.5F;
                    var13 = false;
                } else if (var25 == 0 && !this.isStairSameHalfSameFacing(var1, var2 - 1, var3, var4, var5)) {
                    var9 = 0.5F;
                    var13 = false;
                }
            }
        }

        this.setShape(var9, var7, var11, var10, var8, var12);
        return var13;
    }

    public boolean setStepShapeForCollisions(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        int var6 = var5 & 3;
        float var7 = 0.5F;
        float var8 = 1.0F;
        if ((var5 & 4) != 0) {
            var7 = 0.0F;
            var8 = 0.5F;
        }

        float var9 = 0.0F;
        float var10 = 0.5F;
        float var11 = 0.5F;
        float var12 = 1.0F;
        boolean var13 = false;
        if (var6 == 0) {
            int var14 = var1.getBlock(var2 - 1, var3, var4);
            int var15 = var1.getBlockMetadata(var2 - 1, var3, var4);
            if (isStair(var14) && (var5 & 4) == (var15 & 4)) {
                int var16 = var15 & 3;
                if (var16 == 3 && !this.isStairSameHalfSameFacing(var1, var2, var3, var4 - 1, var5)) {
                    var11 = 0.0F;
                    var12 = 0.5F;
                    var13 = true;
                } else if (var16 == 2 && !this.isStairSameHalfSameFacing(var1, var2, var3, var4 + 1, var5)) {
                    var11 = 0.5F;
                    var12 = 1.0F;
                    var13 = true;
                }
            }
        } else if (var6 == 1) {
            int var17 = var1.getBlock(var2 + 1, var3, var4);
            int var20 = var1.getBlockMetadata(var2 + 1, var3, var4);
            if (isStair(var17) && (var5 & 4) == (var20 & 4)) {
                var9 = 0.5F;
                var10 = 1.0F;
                int var23 = var20 & 3;
                if (var23 == 3 && !this.isStairSameHalfSameFacing(var1, var2, var3, var4 - 1, var5)) {
                    var11 = 0.0F;
                    var12 = 0.5F;
                    var13 = true;
                } else if (var23 == 2 && !this.isStairSameHalfSameFacing(var1, var2, var3, var4 + 1, var5)) {
                    var11 = 0.5F;
                    var12 = 1.0F;
                    var13 = true;
                }
            }
        } else if (var6 == 2) {
            int var18 = var1.getBlock(var2, var3, var4 - 1);
            int var21 = var1.getBlockMetadata(var2, var3, var4 - 1);
            if (isStair(var18) && (var5 & 4) == (var21 & 4)) {
                var11 = 0.0F;
                var12 = 0.5F;
                int var24 = var21 & 3;
                if (var24 == 1 && !this.isStairSameHalfSameFacing(var1, var2 - 1, var3, var4, var5)) {
                    var13 = true;
                } else if (var24 == 0 && !this.isStairSameHalfSameFacing(var1, var2 + 1, var3, var4, var5)) {
                    var9 = 0.5F;
                    var10 = 1.0F;
                    var13 = true;
                }
            }
        } else if (var6 == 3) {
            int var19 = var1.getBlock(var2, var3, var4 + 1);
            int var22 = var1.getBlockMetadata(var2, var3, var4 + 1);
            if (isStair(var19) && (var5 & 4) == (var22 & 4)) {
                int var25 = var22 & 3;
                if (var25 == 1 && !this.isStairSameHalfSameFacing(var1, var2 - 1, var3, var4, var5)) {
                    var13 = true;
                } else if (var25 == 0 && !this.isStairSameHalfSameFacing(var1, var2 + 1, var3, var4, var5)) {
                    var9 = 0.5F;
                    var10 = 1.0F;
                    var13 = true;
                }
            }
        }

        if (var13) {
            this.setShape(var9, var7, var11, var10, var8, var12);
        }

        return var13;
    }

    @Override
    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.setBaseShapeForCollisions(var1, var2, var3, var4);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        boolean var8 = this.isInnerStair(var1, var2, var3, var4);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        if (var8 && this.setStepShapeForCollisions(var1, var2, var3, var4)) {
            super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        }

        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        this.baseBlock.randomDisplayTick(var1, var2, var3, var4, var5);
    }

    @Override
    public void startMining(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        this.baseBlock.startMining(var1, var2, var3, var4, var5);
    }

    @Override
    public void onBroken(World var1, int var2, int var3, int var4, int var5) {
        this.baseBlock.onBroken(var1, var2, var3, var4, var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(WorldView var1, int var2, int var3, int var4) {
        return this.baseBlock.getLightColor(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getBrightness(WorldView var1, int var2, int var3, int var4) {
        return this.baseBlock.getBrightness(var1, var2, var3, var4);
    }

    @Override
    public float getBlastResistance(Entity var1) {
        return this.baseBlock.getBlastResistance(var1);
    }

    @Override
    public int getSprite(int var1, int var2) {
        return this.baseBlock.getSprite(var1, this.type);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getRenderLayer() {
        return this.baseBlock.getRenderLayer();
    }

    @Override
    public int getSprite(int var1) {
        return this.baseBlock.getSprite(var1, this.type);
    }

    @Override
    public int getTickRate() {
        return this.baseBlock.getTickRate();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, int var2, int var3, int var4) {
        return this.baseBlock.getOutlineShape(var1, var2, var3, var4);
    }

    @Override
    public void applyMaterialDrag(World var1, int var2, int var3, int var4, Entity var5, Vec3d var6) {
        this.baseBlock.applyMaterialDrag(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean canRayTrace() {
        return this.baseBlock.canRayTrace();
    }

    @Override
    public boolean canRayTrace(int var1, boolean var2) {
        return this.baseBlock.canRayTrace(var1, var2);
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return this.baseBlock.canBePlaced(var1, var2, var3, var4);
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        this.neighborChanged(var1, var2, var3, var4, 0);
        this.baseBlock.onAdded(var1, var2, var3, var4);
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        this.baseBlock.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void onSteppedOn(World var1, int var2, int var3, int var4, Entity var5) {
        this.baseBlock.onSteppedOn(var1, var2, var3, var4, var5);
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        this.baseBlock.tick(var1, var2, var3, var4, var5);
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        return this.baseBlock.use(var1, var2, var3, var4, var5, 0, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public void onExploded(World var1, int var2, int var3, int var4) {
        this.baseBlock.onExploded(var1, var2, var3, var4);
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, MobEntity var5) {
        int var6 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        int var7 = var1.getBlockMetadata(var2, var3, var4) & 4;
        if (var6 == 0) {
            var1.setBlockMetadata(var2, var3, var4, 2 | var7);
        }

        if (var6 == 1) {
            var1.setBlockMetadata(var2, var3, var4, 1 | var7);
        }

        if (var6 == 2) {
            var1.setBlockMetadata(var2, var3, var4, 3 | var7);
        }

        if (var6 == 3) {
            var1.setBlockMetadata(var2, var3, var4, 0 | var7);
        }
    }

    @Override
    public void updateMetadataOnPlaced(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8) {
        if (var5 == 0 || var5 != 1 && var7 > 0.5) {
            int var9 = var1.getBlockMetadata(var2, var3, var4);
            var1.setBlockMetadata(var2, var3, var4, var9 | 4);
        }
    }

    @Override
    public HitResult rayTrace(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        HitResult[] var7 = new HitResult[8];
        int var8 = var1.getBlockMetadata(var2, var3, var4);
        int var9 = var8 & 3;
        boolean var10 = (var8 & 4) == 4;
        int[] var11 = ROTATIONS[var9 + (var10 ? 4 : 0)];
        this.isCorner = true;

        for (int var12 = 0; var12 < 8; var12++) {
            this.stairType = var12;

            for (int var16 : var11) {
                if (var16 == var12) {
                }
            }

            var7[var12] = super.rayTrace(var1, var2, var3, var4, var5, var6);
        }

        for (int var26 : var11) {
            var7[var26] = null;
        }

        HitResult var22 = null;
        double var24 = 0.0;

        for (HitResult var18 : var7) {
            if (var18 != null) {
                double var19 = var18.facePos.squaredDistanceTo(var6);
                if (var19 > var24) {
                    var22 = var18;
                    var24 = var19;
                }
            }
        }

        return var22;
    }

    @Override
    public boolean isDirectionallyOpaque(int var1, int var2, int var3) {
        return true;
    }

    @Override
    public int getOpacity(int var1, int var2, int var3, int var4, int var5, boolean var6) {
        boolean var7 = (var5 & 4) == 4;
        int var8 = var5 & -5;
        if ((var4 != 1 || !var7) && (var4 != 0 || var7)) {
            if ((var4 != 5 || var8 != 0) && (var4 != 4 || var8 != 1) && (var4 != 2 || var8 != 3) && (var4 != 3 || var8 != 2)) {
                return var6 ? 3 : 1;
            } else {
                return 15;
            }
        } else {
            return 15;
        }
    }
}

