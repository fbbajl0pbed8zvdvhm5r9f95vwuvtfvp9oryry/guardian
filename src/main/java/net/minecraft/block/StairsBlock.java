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

    @Override
    public int getRenderType() {
        return 10;
    }

    @Override
    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        int var8 = var1.getBlockMetadata(var2, var3, var4);
        int var9 = var8 & 3;
        float var10 = 0.0F;
        float var11 = 0.5F;
        float var12 = 0.5F;
        float var13 = 1.0F;
        if ((var8 & 4) != 0) {
            var10 = 0.5F;
            var11 = 1.0F;
            var12 = 0.0F;
            var13 = 0.5F;
        }

        this.setShape(0.0F, var10, 0.0F, 1.0F, var11, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        if (var9 == 0) {
            this.setShape(0.5F, var12, 0.0F, 1.0F, var13, 1.0F);
            super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        } else if (var9 == 1) {
            this.setShape(0.0F, var12, 0.0F, 0.5F, var13, 1.0F);
            super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        } else if (var9 == 2) {
            this.setShape(0.0F, var12, 0.5F, 1.0F, var13, 1.0F);
            super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        } else if (var9 == 3) {
            this.setShape(0.0F, var12, 0.0F, 1.0F, var13, 0.5F);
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
}

