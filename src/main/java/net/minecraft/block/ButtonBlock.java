package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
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
    public Box getCollisionShape(World var1, BlockPos var2) {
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
    public boolean canBePlaced(World var1, BlockPos var2, Direction var3) {
        if (var3 == Direction.NORTH && var1.getBlock(var2.south()).isSolid()) {
            return true;
        } else if (var3 == Direction.SOUTH && var1.getBlock(var2.north()).isSolid()) {
            return true;
        } else {
            return var3 == Direction.WEST && var1.getBlock(var2.east()).isSolid() ? true : var3 == Direction.EAST && var1.getBlock(var2.west()).isSolid();
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        if (var1.getBlock(var2.west()).isSolid()) {
            return true;
        } else if (var1.getBlock(var2.east()).isSolid()) {
            return true;
        } else {
            return var1.getBlock(var2.north()).isSolid() ? true : var1.getBlock(var2.south()).isSolid();
        }
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        int var8 = var1.getBlockMetadata(var2);
        int var9 = var8 & 8;
        var8 &= 7;
        if (var3 == Direction.NORTH && var1.getBlock(var2.south()).isSolid()) {
            var8 = 4;
        } else if (var3 == Direction.SOUTH && var1.getBlock(var2.north()).isSolid()) {
            var8 = 3;
        } else if (var3 == Direction.WEST && var1.getBlock(var2.east()).isSolid()) {
            var8 = 2;
        } else if (var3 == Direction.EAST && var1.getBlock(var2.west()).isSolid()) {
            var8 = 1;
        } else {
            var8 = this.getPlacementDirection(var1, var2);
        }

        return var8 + var9;
    }

    private int getPlacementDirection(World var1, BlockPos var2) {
        if (var1.getBlock(var2.west()).isSolid()) {
            return 1;
        } else if (var1.getBlock(var2.east()).isSolid()) {
            return 2;
        } else if (var1.getBlock(var2.north()).isSolid()) {
            return 3;
        } else {
            return var1.getBlock(var2.south()).isSolid() ? 4 : 1;
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (this.canSurviveOrBreak(var1, var2)) {
            int var4 = var1.getBlockMetadata(var2) & 7;
            boolean var5 = false;
            if (!var1.getBlock(var2.west()).isSolid() && var4 == 1) {
                var5 = true;
            }

            if (!var1.getBlock(var2.east()).isSolid() && var4 == 2) {
                var5 = true;
            }

            if (!var1.getBlock(var2.north()).isSolid() && var4 == 3) {
                var5 = true;
            }

            if (!var1.getBlock(var2.south()).isSolid() && var4 == 4) {
                var5 = true;
            }

            if (var5) {
                this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
                var1.removeBlock(var2);
            }
        }
    }

    private boolean canSurviveOrBreak(World var1, BlockPos var2) {
        if (!this.canBePlaced(var1, var2)) {
            this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
            var1.removeBlock(var2);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        this.updateShape(var3);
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
    public void startMining(World var1, BlockPos var2, PlayerEntity var3) {
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        int var8 = var1.getBlockMetadata(var2);
        int var9 = var8 & 7;
        int var10 = 8 - (var8 & 8);
        if (var10 == 0) {
            return true;
        }

        var1.setBlockMetadata(var2, var9 + var10, 3);
        var1.notifyRegionChanged(var2, var2);
        var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.6F);
        this.updateNeighbors(var1, var2, var9);
        var1.scheduleTick(var2, this, this.getTickRate(var1));
        return true;
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        if ((var4 & 8) > 0) {
            int var5 = var4 & 7;
            this.updateNeighbors(var1, var2, var5);
        }

        super.onRemoved(var1, var2, var3, var4);
    }

    @Override
    public int getSignal(WorldView var1, BlockPos var2, Direction var3) {
        return (var1.getBlockMetadata(var2) & 8) > 0 ? 15 : 0;
    }

    @Override
    public int getDirectSignal(WorldView var1, BlockPos var2, Direction var3) {
        int var4 = var1.getBlockMetadata(var2);
        if ((var4 & 8) == 0) {
            return 0;
        } else {
            int var5 = var4 & 7;
            if (var5 == 5 && var3 == Direction.UP) {
                return 15;
            } else if (var5 == 4 && var3 == Direction.NORTH) {
                return 15;
            } else if (var5 == 3 && var3 == Direction.SOUTH) {
                return 15;
            } else if (var5 == 2 && var3 == Direction.WEST) {
                return 15;
            } else {
                return var5 == 1 && var3 == Direction.EAST ? 15 : 0;
            }
        }
    }

    @Override
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!var1.isClient) {
            int var4 = var1.getBlockMetadata(var2);
            if ((var4 & 8) != 0) {
                if (this.wooden) {
                    this.updatePressed(var1, var2);
                } else {
                    var1.setBlockMetadata(var2, var4 & 7, 3);
                    int var5 = var4 & 7;
                    this.updateNeighbors(var1, var2, var5);
                    var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.5F);
                    var1.notifyRegionChanged(var2, var2);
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
    public void onEntityCollision(World var1, BlockPos var2, Entity var3) {
        if (!var1.isClient) {
            if (this.wooden) {
                if ((var1.getBlockMetadata(var2) & 8) == 0) {
                    this.updatePressed(var1, var2);
                }
            }
        }
    }

    private void updatePressed(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        int var4 = var3 & 7;
        boolean var5 = (var3 & 8) != 0;
        this.updateShape(var3);
        List var7 = var1.getEntitiesOfType(
            ArrowEntity.class,
            new Box(
                var2.getX() + this.minX,
                var2.getY() + this.minY,
                var2.getZ() + this.minZ,
                var2.getX() + this.maxX,
                var2.getY() + this.maxY,
                var2.getZ() + this.maxZ
            )
        );
        boolean var6 = !var7.isEmpty();
        if (var6 && !var5) {
            var1.setBlockMetadata(var2, var4 | 8, 3);
            this.updateNeighbors(var1, var2, var4);
            var1.notifyRegionChanged(var2, var2);
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (!var6 && var5) {
            var1.setBlockMetadata(var2, var4, 3);
            this.updateNeighbors(var1, var2, var4);
            var1.notifyRegionChanged(var2, var2);
            var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, 0.5F);
        }

        if (var6) {
            var1.scheduleTick(var2, this, this.getTickRate(var1));
        }
    }

    private void updateNeighbors(World var1, BlockPos var2, int var3) {
        var1.updateNeighbors(var2, this);
        if (var3 == 1) {
            var1.updateNeighbors(var2.west(), this);
        } else if (var3 == 2) {
            var1.updateNeighbors(var2.east(), this);
        } else if (var3 == 3) {
            var1.updateNeighbors(var2.north(), this);
        } else if (var3 == 4) {
            var1.updateNeighbors(var2.south(), this);
        } else {
            var1.updateNeighbors(var2.down(), this);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }
}

