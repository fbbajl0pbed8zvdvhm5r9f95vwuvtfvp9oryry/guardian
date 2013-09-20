package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LeavesBlock extends TranslucentBlock {
    public static final String[] VARIANTS = new String[]{"oak", "spruce", "birch", "jungle"};
    public static final String[][] SPRITE_NAMES = new String[][]{
        {"leaves_oak", "leaves_spruce", "leaves_birch", "leaves_jungle"},
        {"leaves_oak_opaque", "leaves_spruce_opaque", "leaves_birch_opaque", "leaves_jungle_opaque"}
    };
    @Environment(EnvType.CLIENT)
    private int spriteIndex;
    private Sprite[][] sprites = new Sprite[2][];
    int[] decayRegion;

    protected LeavesBlock() {
        super(Material.LEAVES, false);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        double var1 = 0.5;
        double var3 = 1.0;
        return FoliageColors.get(var1, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(int var1) {
        if ((var1 & 3) == 1) {
            return FoliageColors.getSpruceColor();
        } else {
            return (var1 & 3) == 2 ? FoliageColors.getBirchColor() : FoliageColors.getDefaultColor();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        if ((var5 & 3) == 1) {
            return FoliageColors.getSpruceColor();
        }

        if ((var5 & 3) == 2) {
            return FoliageColors.getBirchColor();
        }

        int var6 = 0;
        int var7 = 0;
        int var8 = 0;

        for (int var9 = -1; var9 <= 1; var9++) {
            for (int var10 = -1; var10 <= 1; var10++) {
                int var11 = var1.getBiome(var2 + var10, var4 + var9).getFoliageColor(var2 + var10, var3, var4 + var9);
                var6 += (var11 & 0xFF0000) >> 16;
                var7 += (var11 & 0xFF00) >> 8;
                var8 += var11 & 0xFF;
            }
        }

        return (var6 / 9 & 0xFF) << 16 | (var7 / 9 & 0xFF) << 8 | var8 / 9 & 0xFF;
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        byte var7 = 1;
        int var8 = var7 + 1;
        if (var1.isAreaLoaded(var2 - var8, var3 - var8, var4 - var8, var2 + var8, var3 + var8, var4 + var8)) {
            for (int var9 = -var7; var9 <= var7; var9++) {
                for (int var10 = -var7; var10 <= var7; var10++) {
                    for (int var11 = -var7; var11 <= var7; var11++) {
                        if (var1.getBlock(var2 + var9, var3 + var10, var4 + var11) == Blocks.LEAVES) {
                            int var12 = var1.getBlockMetadata(var2 + var9, var3 + var10, var4 + var11);
                            var1.setBlockMetadata(var2 + var9, var3 + var10, var4 + var11, var12 | 8, 4);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            if ((var6 & 8) != 0 && (var6 & 4) == 0) {
                byte var7 = 4;
                int var8 = var7 + 1;
                byte var9 = 32;
                int var10 = var9 * var9;
                int var11 = var9 / 2;
                if (this.decayRegion == null) {
                    this.decayRegion = new int[var9 * var9 * var9];
                }

                if (var1.isAreaLoaded(var2 - var8, var3 - var8, var4 - var8, var2 + var8, var3 + var8, var4 + var8)) {
                    for (int var12 = -var7; var12 <= var7; var12++) {
                        for (int var13 = -var7; var13 <= var7; var13++) {
                            for (int var14 = -var7; var14 <= var7; var14++) {
                                Block var15 = var1.getBlock(var2 + var12, var3 + var13, var4 + var14);
                                if (var15 == Blocks.LOG) {
                                    this.decayRegion[(var12 + var11) * var10 + (var13 + var11) * var9 + var14 + var11] = 0;
                                } else if (var15 == Blocks.LEAVES) {
                                    this.decayRegion[(var12 + var11) * var10 + (var13 + var11) * var9 + var14 + var11] = -2;
                                } else {
                                    this.decayRegion[(var12 + var11) * var10 + (var13 + var11) * var9 + var14 + var11] = -1;
                                }
                            }
                        }
                    }

                    for (int var16 = 1; var16 <= 4; var16++) {
                        for (int var18 = -var7; var18 <= var7; var18++) {
                            for (int var19 = -var7; var19 <= var7; var19++) {
                                for (int var20 = -var7; var20 <= var7; var20++) {
                                    if (this.decayRegion[(var18 + var11) * var10 + (var19 + var11) * var9 + var20 + var11] == var16 - 1) {
                                        if (this.decayRegion[(var18 + var11 - 1) * var10 + (var19 + var11) * var9 + var20 + var11] == -2) {
                                            this.decayRegion[(var18 + var11 - 1) * var10 + (var19 + var11) * var9 + var20 + var11] = var16;
                                        }

                                        if (this.decayRegion[(var18 + var11 + 1) * var10 + (var19 + var11) * var9 + var20 + var11] == -2) {
                                            this.decayRegion[(var18 + var11 + 1) * var10 + (var19 + var11) * var9 + var20 + var11] = var16;
                                        }

                                        if (this.decayRegion[(var18 + var11) * var10 + (var19 + var11 - 1) * var9 + var20 + var11] == -2) {
                                            this.decayRegion[(var18 + var11) * var10 + (var19 + var11 - 1) * var9 + var20 + var11] = var16;
                                        }

                                        if (this.decayRegion[(var18 + var11) * var10 + (var19 + var11 + 1) * var9 + var20 + var11] == -2) {
                                            this.decayRegion[(var18 + var11) * var10 + (var19 + var11 + 1) * var9 + var20 + var11] = var16;
                                        }

                                        if (this.decayRegion[(var18 + var11) * var10 + (var19 + var11) * var9 + (var20 + var11 - 1)] == -2) {
                                            this.decayRegion[(var18 + var11) * var10 + (var19 + var11) * var9 + (var20 + var11 - 1)] = var16;
                                        }

                                        if (this.decayRegion[(var18 + var11) * var10 + (var19 + var11) * var9 + var20 + var11 + 1] == -2) {
                                            this.decayRegion[(var18 + var11) * var10 + (var19 + var11) * var9 + var20 + var11 + 1] = var16;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                int var17 = this.decayRegion[var11 * var10 + var11 * var9 + var11];
                if (var17 >= 0) {
                    var1.setBlockMetadata(var2, var3, var4, var6 & -9, 4);
                } else {
                    this.breakLeaves(var1, var2, var3, var4);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.isRaining(var2, var3 + 1, var4) && !World.hasSolidTop(var1, var2, var3 - 1, var4) && var5.nextInt(15) == 1) {
            double var6 = var2 + var5.nextFloat();
            double var8 = var3 - 0.05;
            double var10 = var4 + var5.nextFloat();
            var1.addParticle("dripWater", var6, var8, var10, 0.0, 0.0, 0.0);
        }
    }

    private void breakLeaves(World var1, int var2, int var3, int var4) {
        this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
        var1.removeBlock(var2, var3, var4);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return var1.nextInt(20) == 0 ? 1 : 0;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.SAPLING);
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        if (!var1.isMultiplayer) {
            int var8 = 20;
            if ((var5 & 3) == 3) {
                var8 = 40;
            }

            if (var7 > 0) {
                var8 -= 2 << var7;
                if (var8 < 10) {
                    var8 = 10;
                }
            }

            if (var1.random.nextInt(var8) == 0) {
                Item var9 = this.getDropItem(var5, var1.random, var7);
                this.dropItem(var1, var2, var3, var4, new ItemStack(var9, 1, this.getDropItemMetadata(var5)));
            }

            var8 = 200;
            if (var7 > 0) {
                var8 -= 10 << var7;
                if (var8 < 40) {
                    var8 = 40;
                }
            }

            if ((var5 & 3) == 0 && var1.random.nextInt(var8) == 0) {
                this.dropItem(var1, var2, var3, var4, new ItemStack(Items.APPLE, 1, 0));
            }
        }
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        if (!var1.isMultiplayer && var2.getItemInHand() != null && var2.getItemInHand().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)], 1);
            this.dropItem(var1, var3, var4, var5, new ItemStack(Item.byBlock(Blocks.LEAVES), 1, var6 & 3));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4, var5, var6);
        }
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1 & 3;
    }

    @Override
    public boolean isSolidRender() {
        return !this.culling;
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(Item.byBlock(this), 1, var1 & 3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if ((var2 & 3) == 1) {
            return this.sprites[this.spriteIndex][1];
        } else if ((var2 & 3) == 3) {
            return this.sprites[this.spriteIndex][3];
        } else {
            return (var2 & 3) == 2 ? this.sprites[this.spriteIndex][2] : this.sprites[this.spriteIndex][0];
        }
    }

    @Environment(EnvType.CLIENT)
    public void setCulling(boolean var1) {
        this.culling = var1;
        this.spriteIndex = var1 ? 0 : 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        for (int var2 = 0; var2 < SPRITE_NAMES.length; var2++) {
            this.sprites[var2] = new Sprite[SPRITE_NAMES[var2].length];

            for (int var3 = 0; var3 < SPRITE_NAMES[var2].length; var3++) {
                this.sprites[var2][var3] = var1.registerSprite(SPRITE_NAMES[var2][var3]);
            }
        }
    }
}

