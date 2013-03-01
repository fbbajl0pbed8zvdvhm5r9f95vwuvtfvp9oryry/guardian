package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.entity.MovingBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Directions;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PistonBaseBlock extends Block {
    private final boolean sticky;
    @Environment(EnvType.CLIENT)
    private Sprite pistonInnerSprite;
    @Environment(EnvType.CLIENT)
    private Sprite pistonBottomSprite;
    @Environment(EnvType.CLIENT)
    private Sprite pistonTopSprite;

    public PistonBaseBlock(int var1, boolean var2) {
        super(var1, Material.PISTON);
        this.sticky = var2;
        this.setSounds(STONE_SOUNDS);
        this.setStrength(0.5F);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Environment(EnvType.CLIENT)
    public Sprite getTopSprite() {
        return this.pistonTopSprite;
    }

    @Environment(EnvType.CLIENT)
    public void setShapeForRendering(float var1, float var2, float var3, float var4, float var5, float var6) {
        this.setShape(var1, var2, var3, var4, var5, var6);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        int var3 = getFacing(var2);
        if (var3 > 5) {
            return this.pistonTopSprite;
        } else if (var1 == var3) {
            return !isExtended(var2)
                    && !(this.minX > 0.0)
                    && !(this.minY > 0.0)
                    && !(this.minZ > 0.0)
                    && !(this.maxX < 1.0)
                    && !(this.maxY < 1.0)
                    && !(this.maxZ < 1.0)
                ? this.pistonTopSprite
                : this.pistonInnerSprite;
        } else {
            return var1 == Directions.OPPOSITE[var3] ? this.pistonBottomSprite : this.sprite;
        }
    }

    @Environment(EnvType.CLIENT)
    public static Sprite getSprites(String var0) {
        if (var0 == "piston_side") {
            return Block.PISTON.sprite;
        } else if (var0 == "piston_top") {
            return Block.PISTON.pistonTopSprite;
        } else if (var0 == "piston_top_sticky") {
            return Block.STICKY_PISTON.pistonTopSprite;
        } else {
            return var0 == "piston_inner_top" ? Block.PISTON.pistonInnerSprite : null;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("piston_side");
        this.pistonTopSprite = var1.registerSprite(this.sticky ? "piston_top_sticky" : "piston_top");
        this.pistonInnerSprite = var1.registerSprite("piston_inner_top");
        this.pistonBottomSprite = var1.registerSprite("piston_bottom");
    }

    @Override
    public int getRenderType() {
        return 16;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        return false;
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, MobEntity var5, ItemStack var6) {
        int var7 = getFacingForPlacement(var1, var2, var3, var4, var5);
        var1.setBlockMetadata(var2, var3, var4, var7, 2);
        if (!var1.isMultiplayer) {
            this.checkExtended(var1, var2, var3, var4);
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isMultiplayer) {
            this.checkExtended(var1, var2, var3, var4);
        }
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        if (!var1.isMultiplayer && var1.getBlockEntity(var2, var3, var4) == null) {
            this.checkExtended(var1, var2, var3, var4);
        }
    }

    private void checkExtended(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        int var6 = getFacing(var5);
        if (var6 != 7) {
            boolean var7 = this.shouldExtend(var1, var2, var3, var4, var6);
            if (var7 && !isExtended(var5)) {
                if (canExtend(var1, var2, var3, var4, var6)) {
                    var1.addBlockEvent(var2, var3, var4, this.id, 0, var6);
                }
            } else if (!var7 && isExtended(var5)) {
                var1.setBlockMetadata(var2, var3, var4, var6, 2);
                var1.addBlockEvent(var2, var3, var4, this.id, 1, var6);
            }
        }
    }

    private boolean shouldExtend(World var1, int var2, int var3, int var4, int var5) {
        if (var5 != 0 && var1.hasSignal(var2, var3 - 1, var4, 0)) {
            return true;
        } else if (var5 != 1 && var1.hasSignal(var2, var3 + 1, var4, 1)) {
            return true;
        } else if (var5 != 2 && var1.hasSignal(var2, var3, var4 - 1, 2)) {
            return true;
        } else if (var5 != 3 && var1.hasSignal(var2, var3, var4 + 1, 3)) {
            return true;
        } else if (var5 != 5 && var1.hasSignal(var2 + 1, var3, var4, 5)) {
            return true;
        } else if (var5 != 4 && var1.hasSignal(var2 - 1, var3, var4, 4)) {
            return true;
        } else if (var1.hasSignal(var2, var3, var4, 0)) {
            return true;
        } else if (var1.hasSignal(var2, var3 + 2, var4, 1)) {
            return true;
        } else if (var1.hasSignal(var2, var3 + 1, var4 - 1, 2)) {
            return true;
        } else if (var1.hasSignal(var2, var3 + 1, var4 + 1, 3)) {
            return true;
        } else {
            return var1.hasSignal(var2 - 1, var3 + 1, var4, 4) ? true : var1.hasSignal(var2 + 1, var3 + 1, var4, 5);
        }
    }

    @Override
    public boolean doEvent(World var1, int var2, int var3, int var4, int var5, int var6) {
        if (!var1.isMultiplayer) {
            boolean var7 = this.shouldExtend(var1, var2, var3, var4, var6);
            if (var7 && var5 == 1) {
                var1.setBlockMetadata(var2, var3, var4, var6 | 8, 2);
                return false;
            }

            if (!var7 && var5 == 0) {
                return false;
            }
        }

        if (var5 == 0) {
            var1.setBlockMetadata(var2, var3, var4, var6 | 8, 4);
        } else {
            var1.setBlockMetadata(var2, var3, var4, var6, 2);
        }

        if (var5 == 0) {
            if (!this.push(var1, var2, var3, var4, var6)) {
                return false;
            }

            var1.setBlockMetadata(var2, var3, var4, var6 | 8, 2);
            var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "tile.piston.out", 0.5F, var1.random.nextFloat() * 0.25F + 0.6F);
        } else if (var5 == 1) {
            BlockEntity var16 = var1.getBlockEntity(var2 + Directions.X_OFFSET[var6], var3 + Directions.Y_OFFSET[var6], var4 + Directions.Z_OFFSET[var6]);
            if (var16 instanceof MovingBlockEntity) {
                ((MovingBlockEntity)var16).finish();
            }

            var1.setBlockWithMetadata(var2, var3, var4, Block.MOVING_BLOCK.id, var6, 3);
            var1.setBlockEntity(var2, var3, var4, MovingBlock.createMovingBlockEntity(this.id, var6, var6, false, true));
            if (this.sticky) {
                int var8 = var2 + Directions.X_OFFSET[var6] * 2;
                int var9 = var3 + Directions.Y_OFFSET[var6] * 2;
                int var10 = var4 + Directions.Z_OFFSET[var6] * 2;
                int var11 = var1.getBlock(var8, var9, var10);
                int var12 = var1.getBlockMetadata(var8, var9, var10);
                boolean var13 = false;
                if (var11 == Block.MOVING_BLOCK.id) {
                    BlockEntity var14 = var1.getBlockEntity(var8, var9, var10);
                    if (var14 instanceof MovingBlockEntity) {
                        MovingBlockEntity var15 = (MovingBlockEntity)var14;
                        if (var15.getFacing() == var6 && var15.isExtending()) {
                            var15.finish();
                            var11 = var15.getMovedBlock();
                            var12 = var15.getBlockMetadata();
                            var13 = true;
                        }
                    }
                }

                if (var13
                    || var11 <= 0
                    || !canMoveBlock(var11, var1, var8, var9, var10, false)
                    || Block.BY_ID[var11].getPistonMoveBehavior() != 0 && var11 != Block.PISTON.id && var11 != Block.STICKY_PISTON.id) {
                    if (!var13) {
                        var1.removeBlock(var2 + Directions.X_OFFSET[var6], var3 + Directions.Y_OFFSET[var6], var4 + Directions.Z_OFFSET[var6]);
                    }
                } else {
                    var2 += Directions.X_OFFSET[var6];
                    var3 += Directions.Y_OFFSET[var6];
                    var4 += Directions.Z_OFFSET[var6];
                    var1.setBlockWithMetadata(var2, var3, var4, Block.MOVING_BLOCK.id, var12, 3);
                    var1.setBlockEntity(var2, var3, var4, MovingBlock.createMovingBlockEntity(var11, var12, var6, false, false));
                    var1.removeBlock(var8, var9, var10);
                }
            } else {
                var1.removeBlock(var2 + Directions.X_OFFSET[var6], var3 + Directions.Y_OFFSET[var6], var4 + Directions.Z_OFFSET[var6]);
            }

            var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "tile.piston.in", 0.5F, var1.random.nextFloat() * 0.15F + 0.6F);
        }

        return true;
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        if (isExtended(var5)) {
            switch (getFacing(var5)) {
                case 0:
                    this.setShape(0.0F, 0.25F, 0.0F, 1.0F, 1.0F, 1.0F);
                    break;
                case 1:
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.75F, 1.0F);
                    break;
                case 2:
                    this.setShape(0.0F, 0.0F, 0.25F, 1.0F, 1.0F, 1.0F);
                    break;
                case 3:
                    this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.75F);
                    break;
                case 4:
                    this.setShape(0.25F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
                    break;
                case 5:
                    this.setShape(0.0F, 0.0F, 0.0F, 0.75F, 1.0F, 1.0F);
            }
        } else {
            this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        this.updateShape(var1, var2, var3, var4);
        return super.getCollisionShape(var1, var2, var3, var4);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    public static int getFacing(int var0) {
        return var0 & 7;
    }

    public static boolean isExtended(int var0) {
        return (var0 & 8) != 0;
    }

    public static int getFacingForPlacement(World var0, int var1, int var2, int var3, MobEntity var4) {
        if (MathHelper.abs((float)var4.x - var1) < 2.0F && MathHelper.abs((float)var4.z - var3) < 2.0F) {
            double var5 = var4.y + 1.82 - var4.eyeHeight;
            if (var5 - var2 > 2.0) {
                return 1;
            }

            if (var2 - var5 > 0.0) {
                return 0;
            }
        }

        int var7 = MathHelper.floor(var4.yaw * 4.0F / 360.0F + 0.5) & 3;
        if (var7 == 0) {
            return 2;
        } else if (var7 == 1) {
            return 5;
        } else if (var7 == 2) {
            return 3;
        } else {
            return var7 == 3 ? 4 : 0;
        }
    }

    private static boolean canMoveBlock(int var0, World var1, int var2, int var3, int var4, boolean var5) {
        if (var0 == Block.OBSIDIAN.id) {
            return false;
        }

        if (var0 != Block.PISTON.id && var0 != Block.STICKY_PISTON.id) {
            if (Block.BY_ID[var0].getMiningTime(var1, var2, var3, var4) == -1.0F) {
                return false;
            }

            if (Block.BY_ID[var0].getPistonMoveBehavior() == 2) {
                return false;
            }

            if (Block.BY_ID[var0].getPistonMoveBehavior() == 1) {
                if (!var5) {
                    return false;
                }

                return true;
            }
        } else if (isExtended(var1.getBlockMetadata(var2, var3, var4))) {
            return false;
        }

        return !(Block.BY_ID[var0] instanceof BlockEntityProvider);
    }

    private static boolean canExtend(World var0, int var1, int var2, int var3, int var4) {
        int var5 = var1 + Directions.X_OFFSET[var4];
        int var6 = var2 + Directions.Y_OFFSET[var4];
        int var7 = var3 + Directions.Z_OFFSET[var4];

        for (int var8 = 0; var8 < 13; var8++) {
            if (var6 <= 0 || var6 >= 255) {
                return false;
            }

            int var9 = var0.getBlock(var5, var6, var7);
            if (var9 != 0) {
                if (!canMoveBlock(var9, var0, var5, var6, var7, true)) {
                    return false;
                }

                if (Block.BY_ID[var9].getPistonMoveBehavior() != 1) {
                    if (var8 == 12) {
                        return false;
                    }

                    var5 += Directions.X_OFFSET[var4];
                    var6 += Directions.Y_OFFSET[var4];
                    var7 += Directions.Z_OFFSET[var4];
                    continue;
                }
            }
            break;
        }

        return true;
    }

    private boolean push(World var1, int var2, int var3, int var4, int var5) {
        int var6 = var2 + Directions.X_OFFSET[var5];
        int var7 = var3 + Directions.Y_OFFSET[var5];
        int var8 = var4 + Directions.Z_OFFSET[var5];
        int var9 = 0;

        while (var9 < 13) {
            if (var7 <= 0 || var7 >= 255) {
                return false;
            }

            int var10 = var1.getBlock(var6, var7, var8);
            if (var10 == 0) {
                break;
            }

            if (!canMoveBlock(var10, var1, var6, var7, var8, true)) {
                return false;
            }

            if (Block.BY_ID[var10].getPistonMoveBehavior() != 1) {
                if (var9 == 12) {
                    return false;
                }

                var6 += Directions.X_OFFSET[var5];
                var7 += Directions.Y_OFFSET[var5];
                var8 += Directions.Z_OFFSET[var5];
                var9++;
            } else {
                Block.BY_ID[var10].dropItems(var1, var6, var7, var8, var1.getBlockMetadata(var6, var7, var8), 0);
                var1.removeBlock(var6, var7, var8);
                break;
            }
        }

        var9 = var6;
        int var23 = var7;
        int var11 = var8;
        int var12 = 0;
        int[] var13 = new int[13];

        while (var6 != var2 || var7 != var3 || var8 != var4) {
            int var14 = var6 - Directions.X_OFFSET[var5];
            int var15 = var7 - Directions.Y_OFFSET[var5];
            int var16 = var8 - Directions.Z_OFFSET[var5];
            int var17 = var1.getBlock(var14, var15, var16);
            int var18 = var1.getBlockMetadata(var14, var15, var16);
            if (var17 == this.id && var14 == var2 && var15 == var3 && var16 == var4) {
                var1.setBlockWithMetadata(var6, var7, var8, Block.MOVING_BLOCK.id, var5 | (this.sticky ? 8 : 0), 4);
                var1.setBlockEntity(
                    var6, var7, var8, MovingBlock.createMovingBlockEntity(Block.PISTON_HEAD.id, var5 | (this.sticky ? 8 : 0), var5, true, false)
                );
            } else {
                var1.setBlockWithMetadata(var6, var7, var8, Block.MOVING_BLOCK.id, var18, 4);
                var1.setBlockEntity(var6, var7, var8, MovingBlock.createMovingBlockEntity(var17, var18, var5, true, false));
            }

            var13[var12++] = var17;
            var6 = var14;
            var7 = var15;
            var8 = var16;
        }

        var6 = var9;
        var7 = var23;
        var8 = var11;
        var12 = 0;

        while (var6 != var2 || var7 != var3 || var8 != var4) {
            int var25 = var6 - Directions.X_OFFSET[var5];
            int var26 = var7 - Directions.Y_OFFSET[var5];
            int var27 = var8 - Directions.Z_OFFSET[var5];
            var1.updateNeighbors(var25, var26, var27, var13[var12++]);
            var6 = var25;
            var7 = var26;
            var8 = var27;
        }

        return true;
    }
}

