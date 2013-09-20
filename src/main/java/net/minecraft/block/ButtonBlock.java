package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.client.sound.SoundCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class ButtonBlock extends Block {
    private final boolean wooden;

    protected ButtonBlock(boolean var1) {
        super(Material.DECORATION);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.wooden = var1;
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public int getTickRate(World var1) {
        return this.wooden ? 30 : 20;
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
        if (var5 == 2 && var1.getBlock(var2, var3, var4 + 1).isSolid()) {
            return true;
        } else if (var5 == 3 && var1.getBlock(var2, var3, var4 - 1).isSolid()) {
            return true;
        } else {
            return var5 == 4 && var1.getBlock(var2 + 1, var3, var4).isSolid() ? true : var5 == 5 && var1.getBlock(var2 - 1, var3, var4).isSolid();
        }
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2 - 1, var3, var4).isSolid()) {
            return true;
        } else if (var1.getBlock(var2 + 1, var3, var4).isSolid()) {
            return true;
        } else {
            return var1.getBlock(var2, var3, var4 - 1).isSolid() ? true : var1.getBlock(var2, var3, var4 + 1).isSolid();
        }
    }

    @Override
    public int getPlacementMetadata(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        int var10 = var1.getBlockMetadata(var2, var3, var4);
        int var11 = var10 & 8;
        var10 &= 7;
        if (var5 == 2 && var1.getBlock(var2, var3, var4 + 1).isSolid()) {
            var10 = 4;
        } else if (var5 == 3 && var1.getBlock(var2, var3, var4 - 1).isSolid()) {
            var10 = 3;
        } else if (var5 == 4 && var1.getBlock(var2 + 1, var3, var4).isSolid()) {
            var10 = 2;
        } else if (var5 == 5 && var1.getBlock(var2 - 1, var3, var4).isSolid()) {
            var10 = 1;
        } else {
            var10 = this.getPlacementDirection(var1, var2, var3, var4);
        }

        return var10 + var11;
    }

    private int getPlacementDirection(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2 - 1, var3, var4).isSolid()) {
            return 1;
        } else if (var1.getBlock(var2 + 1, var3, var4).isSolid()) {
            return 2;
        } else if (var1.getBlock(var2, var3, var4 - 1).isSolid()) {
            return 3;
        } else {
            return var1.getBlock(var2, var3, var4 + 1).isSolid() ? 4 : 1;
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        if (this.canSurviveOrBreak(var1, var2, var3, var4)) {
            int var6 = var1.getBlockMetadata(var2, var3, var4) & 7;
            boolean var7 = false;
            if (!var1.getBlock(var2 - 1, var3, var4).isSolid() && var6 == 1) {
                var7 = true;
            }

            if (!var1.getBlock(var2 + 1, var3, var4).isSolid() && var6 == 2) {
                var7 = true;
            }

            if (!var1.getBlock(var2, var3, var4 - 1).isSolid() && var6 == 3) {
                var7 = true;
            }

            if (!var1.getBlock(var2, var3, var4 + 1).isSolid() && var6 == 4) {
                var7 = true;
            }

            if (var7) {
                this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
                var1.removeBlock(var2, var3, var4);
            }
        }
    }

    private boolean canSurviveOrBreak(World var1, int var2, int var3, int var4) {
        if (!this.canBePlaced(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.removeBlock(var2, var3, var4);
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
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        int var10 = var1.getBlockMetadata(var2, var3, var4);
        int var11 = var10 & 7;
        int var12 = 8 - (var10 & 8);
        if (var12 == 0) {
            return true;
        }

        var1.setBlockMetadata(var2, var3, var4, var11 + var12, 3);
        var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
        var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, 0.6F, SoundCategory.BLOCKS);
        this.updateNeighbors(var1, var2, var3, var4, var11);
        var1.scheduleTick(var2, var3, var4, this, this.getTickRate(var1));
        return true;
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        if ((var6 & 8) > 0) {
            int var7 = var6 & 7;
            this.updateNeighbors(var1, var2, var3, var4, var7);
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public int getSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return (var1.getBlockMetadata(var2, var3, var4) & 8) > 0 ? 15 : 0;
    }

    @Override
    public int getDirectSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        if ((var6 & 8) == 0) {
            return 0;
        } else {
            int var7 = var6 & 7;
            if (var7 == 5 && var5 == 1) {
                return 15;
            } else if (var7 == 4 && var5 == 2) {
                return 15;
            } else if (var7 == 3 && var5 == 3) {
                return 15;
            } else if (var7 == 2 && var5 == 4) {
                return 15;
            } else {
                return var7 == 1 && var5 == 5 ? 15 : 0;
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
                    var1.setBlockMetadata(var2, var3, var4, var6 & 7, 3);
                    int var7 = var6 & 7;
                    this.updateNeighbors(var1, var2, var3, var4, var7);
                    var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, 0.5F, SoundCategory.BLOCKS);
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
            var1.setBlockMetadata(var2, var3, var4, var6 | 8, 3);
            this.updateNeighbors(var1, var2, var3, var4, var6);
            var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
            var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, 0.6F, SoundCategory.BLOCKS);
        }

        if (!var8 && var7) {
            var1.setBlockMetadata(var2, var3, var4, var6, 3);
            this.updateNeighbors(var1, var2, var3, var4, var6);
            var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
            var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, 0.5F, SoundCategory.BLOCKS);
        }

        if (var8) {
            var1.scheduleTick(var2, var3, var4, this, this.getTickRate(var1));
        }
    }

    private void updateNeighbors(World var1, int var2, int var3, int var4, int var5) {
        var1.updateNeighbors(var2, var3, var4, this);
        if (var5 == 1) {
            var1.updateNeighbors(var2 - 1, var3, var4, this);
        } else if (var5 == 2) {
            var1.updateNeighbors(var2 + 1, var3, var4, this);
        } else if (var5 == 3) {
            var1.updateNeighbors(var2, var3, var4 - 1, this);
        } else if (var5 == 4) {
            var1.updateNeighbors(var2, var3, var4 + 1, this);
        } else {
            var1.updateNeighbors(var2, var3 - 1, var4, this);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }
}

