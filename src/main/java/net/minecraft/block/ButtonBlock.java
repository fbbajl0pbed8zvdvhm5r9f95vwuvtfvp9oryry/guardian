package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ButtonBlock extends Block {
    private final boolean wooden;

    protected ButtonBlock(int var1, int var2, boolean var3) {
        super(var1, var2, Material.DECORATION);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.wooden = var3;
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public int getTickRate() {
        return 25;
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
    public boolean canBePlaced(World var1, int var2, int var3, int var4, int var5) {
        if (var5 == 2 && var1.isSolidBlock(var2, var3, var4 + 1)) {
            return true;
        } else if (var5 == 3 && var1.isSolidBlock(var2, var3, var4 - 1)) {
            return true;
        } else {
            return var5 == 4 && var1.isSolidBlock(var2 + 1, var3, var4) ? true : var5 == 5 && var1.isSolidBlock(var2 - 1, var3, var4);
        }
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        if (var1.isSolidBlock(var2 - 1, var3, var4)) {
            return true;
        } else if (var1.isSolidBlock(var2 + 1, var3, var4)) {
            return true;
        } else {
            return var1.isSolidBlock(var2, var3, var4 - 1) ? true : var1.isSolidBlock(var2, var3, var4 + 1);
        }
    }

    @Override
    public void updateMetadataOnPlaced(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8) {
        int var9 = var1.getBlockMetadata(var2, var3, var4);
        int var10 = var9 & 8;
        var9 &= 7;
        if (var5 == 2 && var1.isSolidBlock(var2, var3, var4 + 1)) {
            var9 = 4;
        } else if (var5 == 3 && var1.isSolidBlock(var2, var3, var4 - 1)) {
            var9 = 3;
        } else if (var5 == 4 && var1.isSolidBlock(var2 + 1, var3, var4)) {
            var9 = 2;
        } else if (var5 == 5 && var1.isSolidBlock(var2 - 1, var3, var4)) {
            var9 = 1;
        } else {
            var9 = this.getPlacementDirection(var1, var2, var3, var4);
        }

        var1.setBlockMetadata(var2, var3, var4, var9 + var10);
    }

    private int getPlacementDirection(World var1, int var2, int var3, int var4) {
        if (var1.isSolidBlock(var2 - 1, var3, var4)) {
            return 1;
        } else if (var1.isSolidBlock(var2 + 1, var3, var4)) {
            return 2;
        } else if (var1.isSolidBlock(var2, var3, var4 - 1)) {
            return 3;
        } else {
            return var1.isSolidBlock(var2, var3, var4 + 1) ? 4 : 1;
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (this.canSurviveOrBreak(var1, var2, var3, var4)) {
            int var6 = var1.getBlockMetadata(var2, var3, var4) & 7;
            boolean var7 = false;
            if (!var1.isSolidBlock(var2 - 1, var3, var4) && var6 == 1) {
                var7 = true;
            }

            if (!var1.isSolidBlock(var2 + 1, var3, var4) && var6 == 2) {
                var7 = true;
            }

            if (!var1.isSolidBlock(var2, var3, var4 - 1) && var6 == 3) {
                var7 = true;
            }

            if (!var1.isSolidBlock(var2, var3, var4 + 1) && var6 == 4) {
                var7 = true;
            }

            if (var7) {
                this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
                var1.setBlock(var2, var3, var4, 0);
            }
        }
    }

    private boolean canSurviveOrBreak(World var1, int var2, int var3, int var4) {
        if (!this.canBePlaced(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.setBlock(var2, var3, var4, 0);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        this.updateShape(var5);
    }

    private void updateShape(int var1) {
        int var2 = var1 & 7;
        boolean var3 = (var1 & 8) > 0;
        float var4 = 0.375F;
        float var5 = 0.625F;
        float var6 = 0.1875F;
        float var7 = 0.125F;
        if (var3) {
            var7 = 0.0625F;
        }

        if (var2 == 1) {
            this.setShape(0.0F, var4, 0.5F - var6, var7, var5, 0.5F + var6);
        } else if (var2 == 2) {
            this.setShape(1.0F - var7, var4, 0.5F - var6, 1.0F, var5, 0.5F + var6);
        } else if (var2 == 3) {
            this.setShape(0.5F - var6, var4, 0.0F, 0.5F + var6, var5, var7);
        } else if (var2 == 4) {
            this.setShape(0.5F - var6, var4, 1.0F - var7, 0.5F + var6, var5, 1.0F);
        }
    }

    @Override
    public void startMining(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        this.use(var1, var2, var3, var4, var5, 0, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        int var10 = var1.getBlockMetadata(var2, var3, var4);
        int var11 = var10 & 7;
        int var12 = 8 - (var10 & 8);
        if (var12 == 0) {
            return true;
        }

        var1.setBlockMetadata(var2, var3, var4, var11 + var12);
        var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
        var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, 0.6F);
        this.updateNeighbors(var1, var2, var3, var4, var11);
        var1.scheduleTick(var2, var3, var4, this.id, this.getTickRate());
        return true;
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        if ((var6 & 8) > 0) {
            int var7 = var6 & 7;
            this.updateNeighbors(var1, var2, var3, var4, var7);
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean hasSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return (var1.getBlockMetadata(var2, var3, var4) & 8) > 0;
    }

    @Override
    public boolean hasDirectSignal(World var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        if ((var6 & 8) == 0) {
            return false;
        } else {
            int var7 = var6 & 7;
            if (var7 == 5 && var5 == 1) {
                return true;
            } else if (var7 == 4 && var5 == 2) {
                return true;
            } else if (var7 == 3 && var5 == 3) {
                return true;
            } else {
                return var7 == 2 && var5 == 4 ? true : var7 == 1 && var5 == 5;
            }
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            if ((var6 & 8) != 0) {
                if (this.wooden) {
                    this.updatePressed(var1, var2, var3, var4);
                } else {
                    var1.setBlockMetadata(var2, var3, var4, var6 & 7);
                    int var7 = var6 & 7;
                    this.updateNeighbors(var1, var2, var3, var4, var7);
                    var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, 0.5F);
                    var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
                }
            }
        }
    }

    @Override
    public void resetShape() {
        float var1 = 0.1875F;
        float var2 = 0.125F;
        float var3 = 0.125F;
        this.setShape(0.5F - var1, 0.5F - var2, 0.5F - var3, 0.5F + var1, 0.5F + var2, 0.5F + var3);
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (!var1.isMultiplayer) {
            if (this.wooden) {
                if ((var1.getBlockMetadata(var2, var3, var4) & 8) == 0) {
                    this.updatePressed(var1, var2, var3, var4);
                }
            }
        }
    }

    private void updatePressed(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        int var6 = var5 & 7;
        boolean var7 = (var5 & 8) != 0;
        this.updateShape(var5);
        List var9 = var1.getEntitiesOfType(
            ArrowEntity.class, Box.getPool().create(var2 + this.minX, var3 + this.minY, var4 + this.minZ, var2 + this.maxX, var3 + this.maxY, var4 + this.maxZ)
        );
        boolean var8 = !var9.isEmpty();
        if (var8 && !var7) {
            var1.setBlockMetadata(var2, var3, var4, var6 | 8);
            this.updateNeighbors(var1, var2, var3, var4, var6);
            var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
            var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (!var8 && var7) {
            var1.setBlockMetadata(var2, var3, var4, var6);
            this.updateNeighbors(var1, var2, var3, var4, var6);
            var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
            var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, 0.5F);
        }

        if (var8) {
            var1.scheduleTick(var2, var3, var4, this.id, this.getTickRate());
        }
    }

    private void updateNeighbors(World var1, int var2, int var3, int var4, int var5) {
        var1.updateNeighbors(var2, var3, var4, this.id);
        if (var5 == 1) {
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
        } else if (var5 == 2) {
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
        } else if (var5 == 3) {
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
        } else if (var5 == 4) {
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
        } else {
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
        }
    }
}

