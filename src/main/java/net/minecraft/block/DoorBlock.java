package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.FlippedSprite;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DoorBlock extends Block {
    private static final String[] SPRITE_NAMES = new String[]{"doorWood_lower", "doorWood_upper", "doorIron_lower", "doorIron_upper"};
    private final int spriteIndexOffset;
    @Environment(EnvType.CLIENT)
    private Sprite[] spriteLower;

    protected DoorBlock(int var1, Material var2) {
        super(var1, var2);
        if (var2 == Material.IRON) {
            this.spriteIndexOffset = 2;
        } else {
            this.spriteIndexOffset = 0;
        }

        float var3 = 0.5F;
        float var4 = 1.0F;
        this.setShape(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, var4, 0.5F + var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return this.spriteLower[this.spriteIndexOffset];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(WorldView var1, int var2, int var3, int var4, int var5) {
        if (var5 != 1 && var5 != 0) {
            int var6 = this.getCombinedMetadata(var1, var2, var3, var4);
            int var7 = var6 & 3;
            boolean var8 = (var6 & 4) != 0;
            boolean var9 = false;
            boolean var10 = (var6 & 8) != 0;
            if (var8) {
                if (var7 == 0 && var5 == 2) {
                    var9 = !var9;
                } else if (var7 == 1 && var5 == 5) {
                    var9 = !var9;
                } else if (var7 == 2 && var5 == 3) {
                    var9 = !var9;
                } else if (var7 == 3 && var5 == 4) {
                    var9 = !var9;
                }
            } else {
                if (var7 == 0 && var5 == 5) {
                    var9 = !var9;
                } else if (var7 == 1 && var5 == 3) {
                    var9 = !var9;
                } else if (var7 == 2 && var5 == 4) {
                    var9 = !var9;
                } else if (var7 == 3 && var5 == 2) {
                    var9 = !var9;
                }

                if ((var6 & 16) != 0) {
                    var9 = !var9;
                }
            }

            return this.spriteLower[this.spriteIndexOffset + (var9 ? SPRITE_NAMES.length : 0) + (var10 ? 1 : 0)];
        } else {
            return this.spriteLower[this.spriteIndexOffset];
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.spriteLower = new Sprite[SPRITE_NAMES.length * 2];

        for (int var2 = 0; var2 < SPRITE_NAMES.length; var2++) {
            this.spriteLower[var2] = var1.registerSprite(SPRITE_NAMES[var2]);
            this.spriteLower[var2 + SPRITE_NAMES.length] = new FlippedSprite(this.spriteLower[var2], true, false);
        }
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean canWalkThrough(WorldView var1, int var2, int var3, int var4) {
        int var5 = this.getCombinedMetadata(var1, var2, var3, var4);
        return (var5 & 4) != 0;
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
    public Box getOutlineShape(World var1, int var2, int var3, int var4) {
        this.updateShape(var1, var2, var3, var4);
        return super.getOutlineShape(var1, var2, var3, var4);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        this.updateShape(var1, var2, var3, var4);
        return super.getCollisionShape(var1, var2, var3, var4);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        this.updateShape(this.getCombinedMetadata(var1, var2, var3, var4));
    }

    public int getFacing(WorldView var1, int var2, int var3, int var4) {
        return this.getCombinedMetadata(var1, var2, var3, var4) & 3;
    }

    public boolean getOpen(WorldView var1, int var2, int var3, int var4) {
        return (this.getCombinedMetadata(var1, var2, var3, var4) & 4) != 0;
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
    public void startMining(World var1, int var2, int var3, int var4, PlayerEntity var5) {
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (this.material == Material.IRON) {
            return true;
        }

        int var10 = this.getCombinedMetadata(var1, var2, var3, var4);
        int var11 = var10 & 7;
        var11 ^= 4;
        if ((var10 & 8) == 0) {
            var1.setBlockMetadata(var2, var3, var4, var11, 2);
            var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
        } else {
            var1.setBlockMetadata(var2, var3 - 1, var4, var11, 2);
            var1.notifyRegionChanged(var2, var3 - 1, var4, var2, var3, var4);
        }

        var1.doEvent(var5, 1003, var2, var3, var4, 0);
        return true;
    }

    public void updateOpenState(World var1, int var2, int var3, int var4, boolean var5) {
        int var6 = this.getCombinedMetadata(var1, var2, var3, var4);
        boolean var7 = (var6 & 4) != 0;
        if (var7 != var5) {
            int var8 = var6 & 7;
            var8 ^= 4;
            if ((var6 & 8) == 0) {
                var1.setBlockMetadata(var2, var3, var4, var8, 2);
                var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
            } else {
                var1.setBlockMetadata(var2, var3 - 1, var4, var8, 2);
                var1.notifyRegionChanged(var2, var3 - 1, var4, var2, var3, var4);
            }

            var1.doEvent(null, 1003, var2, var3, var4, 0);
        }
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        if ((var6 & 8) == 0) {
            boolean var7 = false;
            if (var1.getBlock(var2, var3 + 1, var4) != this.id) {
                var1.removeBlock(var2, var3, var4);
                var7 = true;
            }

            if (!var1.hasSolidTop(var2, var3 - 1, var4)) {
                var1.removeBlock(var2, var3, var4);
                var7 = true;
                if (var1.getBlock(var2, var3 + 1, var4) == this.id) {
                    var1.removeBlock(var2, var3 + 1, var4);
                }
            }

            if (var7) {
                if (!var1.isMultiplayer) {
                    this.dropItems(var1, var2, var3, var4, var6, 0);
                }
            } else {
                boolean var8 = var1.hasNeighborSignal(var2, var3, var4) || var1.hasNeighborSignal(var2, var3 + 1, var4);
                if ((var8 || var5 > 0 && Block.BY_ID[var5].isSignalSource()) && var5 != this.id) {
                    this.updateOpenState(var1, var2, var3, var4, var8);
                }
            }
        } else {
            if (var1.getBlock(var2, var3 - 1, var4) != this.id) {
                var1.removeBlock(var2, var3, var4);
            }

            if (var5 > 0 && var5 != this.id) {
                this.neighborChanged(var1, var2, var3 - 1, var4, var5);
            }
        }
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        if ((var1 & 8) != 0) {
            return 0;
        } else {
            return this.material == Material.IRON ? Item.IRON_DOOR.id : Item.WOODEN_DOOR.id;
        }
    }

    @Override
    public HitResult rayTrace(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        this.updateShape(var1, var2, var3, var4);
        return super.rayTrace(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return var3 >= 255
            ? false
            : var1.hasSolidTop(var2, var3 - 1, var4) && super.canBePlaced(var1, var2, var3, var4) && super.canBePlaced(var1, var2, var3 + 1, var4);
    }

    @Override
    public int getPistonMoveBehavior() {
        return 1;
    }

    public int getCombinedMetadata(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        boolean var6 = (var5 & 8) != 0;
        int var7;
        int var8;
        if (var6) {
            var7 = var1.getBlockMetadata(var2, var3 - 1, var4);
            var8 = var5;
        } else {
            var7 = var5;
            var8 = var1.getBlockMetadata(var2, var3 + 1, var4);
        }

        boolean var9 = (var8 & 1) != 0;
        return var7 & 7 | (var6 ? 8 : 0) | (var9 ? 16 : 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getPickItem(World var1, int var2, int var3, int var4) {
        return this.material == Material.IRON ? Item.IRON_DOOR.id : Item.WOODEN_DOOR.id;
    }

    @Override
    public void beforeMinedByPlayer(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        if (var6.abilities.creativeMode && (var5 & 8) != 0 && var1.getBlock(var2, var3 - 1, var4) == this.id) {
            var1.removeBlock(var2, var3 - 1, var4);
        }
    }
}

