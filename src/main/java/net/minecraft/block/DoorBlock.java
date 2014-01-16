package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.FlippedSprite;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DoorBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Sprite[] spriteUpper;
    @Environment(EnvType.CLIENT)
    private Sprite[] spriteLower;

    protected DoorBlock(Material var1) {
        super(var1);
        float var2 = 0.5F;
        float var3 = 1.0F;
        this.setShape(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, var3, 0.5F + var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return this.spriteLower[0];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(WorldView var1, BlockPos var2, Direction var3) {
        if (var3 != Direction.UP && var3 != Direction.DOWN) {
            int var4 = this.getCombinedMetadata(var1, var2);
            int var5 = var4 & 3;
            boolean var6 = (var4 & 4) != 0;
            boolean var7 = false;
            boolean var8 = (var4 & 8) != 0;
            if (var6) {
                if (var5 == 0 && var3 == Direction.NORTH) {
                    var7 = !var7;
                } else if (var5 == 3 && var3 == Direction.WEST) {
                    var7 = !var7;
                } else if (var5 == 2 && var3 == Direction.SOUTH) {
                    var7 = !var7;
                } else if (var5 == 1 && var3 == Direction.EAST) {
                    var7 = !var7;
                }
            } else {
                if (var5 == 2 && var3 == Direction.WEST) {
                    var7 = !var7;
                } else if (var5 == 1 && var3 == Direction.SOUTH) {
                    var7 = !var7;
                } else if (var5 == 0 && var3 == Direction.EAST) {
                    var7 = !var7;
                } else if (var5 == 3 && var3 == Direction.NORTH) {
                    var7 = !var7;
                }

                if ((var4 & 16) != 0) {
                    var7 = !var7;
                }
            }

            return var8 ? this.spriteUpper[var7 ? 1 : 0] : this.spriteLower[var7 ? 1 : 0];
        } else {
            return this.spriteLower[0];
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.spriteUpper = new Sprite[2];
        this.spriteLower = new Sprite[2];
        this.spriteUpper[0] = var1.registerSprite(this.getSpriteName() + "_upper");
        this.spriteLower[0] = var1.registerSprite(this.getSpriteName() + "_lower");
        this.spriteUpper[1] = new FlippedSprite(this.spriteUpper[0], true, false);
        this.spriteLower[1] = new FlippedSprite(this.spriteLower[0], true, false);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView var1, BlockPos var2) {
        int var3 = this.getCombinedMetadata(var1, var2);
        return (var3 & 4) != 0;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getOutlineShape(var1, var2);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getCollisionShape(var1, var2);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.updateShape(this.getCombinedMetadata(var1, var2));
    }

    public int getFacing(WorldView var1, BlockPos var2) {
        return this.getCombinedMetadata(var1, var2) & 3;
    }

    public boolean isOpen(WorldView var1, BlockPos var2) {
        return (this.getCombinedMetadata(var1, var2) & 4) != 0;
    }

    private void updateShape(int var1) {
        float var2 = 0.1875F;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F);
        int var3 = var1 & 3;
        boolean var4 = (var1 & 4) != 0;
        boolean var5 = (var1 & 16) != 0;
        if (var3 == 0) {
            if (var4) {
                if (!var5) {
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
                } else {
                    this.setShape(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
                }
            } else {
                this.setShape(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
            }
        } else if (var3 == 1) {
            if (var4) {
                if (!var5) {
                    this.setShape(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                } else {
                    this.setShape(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
                }
            } else {
                this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
            }
        } else if (var3 == 2) {
            if (var4) {
                if (!var5) {
                    this.setShape(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
                } else {
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
                }
            } else {
                this.setShape(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            }
        } else if (var3 == 3) {
            if (var4) {
                if (!var5) {
                    this.setShape(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
                } else {
                    this.setShape(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                }
            } else {
                this.setShape(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public void startMining(World var1, BlockPos var2, PlayerEntity var3) {
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (this.material == Material.IRON) {
            return true;
        }

        int var8 = this.getCombinedMetadata(var1, var2);
        int var9 = var8 & 7;
        var9 ^= 4;
        if ((var8 & 8) == 0) {
            var1.setBlockMetadata(var2, var9, 2);
            var1.notifyRegionChanged(var2, var2);
        } else {
            var1.setBlockMetadata(var2.down(), var9, 2);
            var1.notifyRegionChanged(var2.down(), var2);
        }

        var1.doEvent(var3, 1003, var2, 0);
        return true;
    }

    public void updateOpenState(World var1, BlockPos var2, boolean var3) {
        int var4 = this.getCombinedMetadata(var1, var2);
        boolean var5 = (var4 & 4) != 0;
        if (var5 != var3) {
            int var6 = var4 & 7;
            var6 ^= 4;
            if ((var4 & 8) == 0) {
                var1.setBlockMetadata(var2, var6, 2);
                var1.notifyRegionChanged(var2, var2);
            } else {
                var1.setBlockMetadata(var2.down(), var6, 2);
                var1.notifyRegionChanged(var2.down(), var2);
            }

            var1.doEvent(null, 1003, var2, 0);
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        int var4 = var1.getBlockMetadata(var2);
        if ((var4 & 8) == 0) {
            boolean var5 = false;
            if (var1.getBlock(var2.up()) != this) {
                var1.removeBlock(var2);
                var5 = true;
            }

            if (!World.hasSolidTop(var1, var2.down())) {
                var1.removeBlock(var2);
                var5 = true;
                if (var1.getBlock(var2.up()) == this) {
                    var1.removeBlock(var2.up());
                }
            }

            if (var5) {
                if (!var1.isClient) {
                    this.dropItems(var1, var2, var4, 0);
                }
            } else {
                boolean var6 = var1.hasNeighborSignal(var2) || var1.hasNeighborSignal(var2.up());
                if ((var6 || var3.isSignalSource()) && var3 != this) {
                    this.updateOpenState(var1, var2, var6);
                }
            }
        } else {
            BlockPos var7 = var2.down();
            if (var1.getBlock(var7) != this) {
                var1.removeBlock(var2);
            }

            if (var3 != this) {
                this.neighborChanged(var1, var7, var3);
            }
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        if ((var1 & 8) != 0) {
            return null;
        } else {
            return this.material == Material.IRON ? Items.IRON_DOOR : Items.WOODEN_DOOR;
        }
    }

    @Override
    public HitResult rayTrace(World var1, BlockPos var2, Vec3d var3, Vec3d var4) {
        this.updateShape(var1, var2);
        return super.rayTrace(var1, var2, var3, var4);
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return var2.getY() >= 255 ? false : World.hasSolidTop(var1, var2.down()) && super.canBePlaced(var1, var2) && super.canBePlaced(var1, var2.up());
    }

    @Override
    public int getPistonMoveBehavior() {
        return 1;
    }

    public int getCombinedMetadata(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        boolean var4 = (var3 & 8) != 0;
        int var5;
        int var6;
        if (var4) {
            var5 = var1.getBlockMetadata(var2.down());
            var6 = var3;
        } else {
            var5 = var3;
            var6 = var1.getBlockMetadata(var2.up());
        }

        boolean var7 = (var6 & 1) != 0;
        return var5 & 7 | (var4 ? 8 : 0) | (var7 ? 16 : 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return this.material == Material.IRON ? Items.IRON_DOOR : Items.WOODEN_DOOR;
    }

    @Override
    public void beforeMinedByPlayer(World var1, BlockPos var2, int var3, PlayerEntity var4) {
        if (var4.abilities.creativeMode && (var3 & 8) != 0 && var1.getBlock(var2.down()) == this) {
            var1.removeBlock(var2.down());
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }
}

