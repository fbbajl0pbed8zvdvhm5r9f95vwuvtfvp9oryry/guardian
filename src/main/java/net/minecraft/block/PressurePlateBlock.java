package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PressurePlateBlock extends Block {
    private PressurePlateBlock__ActivationRule rule;

    protected PressurePlateBlock(int var1, int var2, PressurePlateBlock__ActivationRule var3, Material var4) {
        super(var1, var2, var4);
        this.rule = var3;
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setTicksRandomly(true);
        float var5 = 0.0625F;
        this.setShape(var5, 0.0F, var5, 1.0F - var5, 0.03125F, 1.0F - var5);
    }

    @Override
    public int getTickRate() {
        return 20;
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
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView var1, int var2, int var3, int var4) {
        return true;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return var1.hasSolidTop(var2, var3 - 1, var4) || FenceBlock.shouldConnectTo(var1.getBlock(var2, var3 - 1, var4));
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        boolean var6 = false;
        if (!var1.hasSolidTop(var2, var3 - 1, var4) && !FenceBlock.shouldConnectTo(var1.getBlock(var2, var3 - 1, var4))) {
            var6 = true;
        }

        if (var6) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.setBlock(var2, var3, var4, 0);
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer) {
            if (var1.getBlockMetadata(var2, var3, var4) != 0) {
                this.updateOutputState(var1, var2, var3, var4);
            }
        }
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (!var1.isMultiplayer) {
            if (var1.getBlockMetadata(var2, var3, var4) != 1) {
                this.updateOutputState(var1, var2, var3, var4);
            }
        }
    }

    private void updateOutputState(World var1, int var2, int var3, int var4) {
        boolean var5 = var1.getBlockMetadata(var2, var3, var4) == 1;
        boolean var6 = false;
        float var7 = 0.125F;
        List var8 = null;
        if (this.rule == PressurePlateBlock__ActivationRule.EVERYTHING) {
            var8 = var1.getEntities(null, Box.getPool().create(var2 + var7, var3, var4 + var7, var2 + 1 - var7, var3 + 0.25, var4 + 1 - var7));
        }

        if (this.rule == PressurePlateBlock__ActivationRule.MOBS) {
            var8 = var1.getEntitiesOfType(MobEntity.class, Box.getPool().create(var2 + var7, var3, var4 + var7, var2 + 1 - var7, var3 + 0.25, var4 + 1 - var7));
        }

        if (this.rule == PressurePlateBlock__ActivationRule.PLAYERS) {
            var8 = var1.getEntitiesOfType(
                PlayerEntity.class, Box.getPool().create(var2 + var7, var3, var4 + var7, var2 + 1 - var7, var3 + 0.25, var4 + 1 - var7)
            );
        }

        if (!var8.isEmpty()) {
            for (Entity var10 : var8) {
                if (!var10.canAvoidTraps()) {
                    var6 = true;
                    break;
                }
            }
        }

        if (var6 && !var5) {
            var1.setBlockMetadata(var2, var3, var4, 1);
            var1.updateNeighbors(var2, var3, var4, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
            var1.playSound(var2 + 0.5, var3 + 0.1, var4 + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (!var6 && var5) {
            var1.setBlockMetadata(var2, var3, var4, 0);
            var1.updateNeighbors(var2, var3, var4, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
            var1.playSound(var2 + 0.5, var3 + 0.1, var4 + 0.5, "random.click", 0.3F, 0.5F);
        }

        if (var6) {
            var1.scheduleTick(var2, var3, var4, this.id, this.getTickRate());
        }
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        if (var6 > 0) {
            var1.updateNeighbors(var2, var3, var4, this.id);
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        boolean var5 = var1.getBlockMetadata(var2, var3, var4) == 1;
        float var6 = 0.0625F;
        if (var5) {
            this.setShape(var6, 0.0F, var6, 1.0F - var6, 0.03125F, 1.0F - var6);
        } else {
            this.setShape(var6, 0.0F, var6, 1.0F - var6, 0.0625F, 1.0F - var6);
        }
    }

    @Override
    public boolean hasSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return var1.getBlockMetadata(var2, var3, var4) > 0;
    }

    @Override
    public boolean hasDirectSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return var1.getBlockMetadata(var2, var3, var4) == 0 ? false : var5 == 1;
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public void resetShape() {
        float var1 = 0.5F;
        float var2 = 0.125F;
        float var3 = 0.5F;
        this.setShape(0.5F - var1, 0.5F - var2, 0.5F - var3, 0.5F + var1, 0.5F + var2, 0.5F + var3);
    }

    @Override
    public int getPistonMoveBehavior() {
        return 1;
    }
}

