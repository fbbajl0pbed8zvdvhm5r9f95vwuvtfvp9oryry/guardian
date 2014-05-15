package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class AbstractLeavesBlock extends TranslucentBlock {
    public static final BooleanProperty DECAYABLE = BooleanProperty.of("decayable");
    public static final BooleanProperty CHECK_DECAY = BooleanProperty.of("check_decay");
    int[] decayRegion;
    @Environment(EnvType.CLIENT)
    protected int spriteIndex;
    protected Sprite[][] sprites = new Sprite[2][];

    public AbstractLeavesBlock() {
        super(Material.LEAVES, false);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setStrength(0.2F);
        this.setOpacity(1);
        this.setSounds(GRASS_SOUNDS);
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
        return FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2) {
        int var3 = 0;
        int var4 = 0;
        int var5 = 0;

        for (int var6 = -1; var6 <= 1; var6++) {
            for (int var7 = -1; var7 <= 1; var7++) {
                BlockPos var8 = var2.add(var7, 0, var6);
                int var9 = var1.getBiome(var8).getFoliageColor(var8);
                var3 += (var9 & 0xFF0000) >> 16;
                var4 += (var9 & 0xFF00) >> 8;
                var5 += var9 & 0xFF;
            }
        }

        return (var3 / 9 & 0xFF) << 16 | (var4 / 9 & 0xFF) << 8 | var5 / 9 & 0xFF;
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        byte var5 = 1;
        int var6 = var5 + 1;
        int var7 = var2.getX();
        int var8 = var2.getY();
        int var9 = var2.getZ();
        if (var1.isAreaLoaded(new BlockPos(var7 - var6, var8 - var6, var9 - var6), new BlockPos(var7 + var6, var8 + var6, var9 + var6))) {
            for (int var10 = -var5; var10 <= var5; var10++) {
                for (int var11 = -var5; var11 <= var5; var11++) {
                    for (int var12 = -var5; var12 <= var5; var12++) {
                        BlockPos var13 = var2.add(var10, var11, var12);
                        if (var1.getBlock(var13).getMaterial() == Material.LEAVES) {
                            int var14 = var1.getBlockMetadata(var13);
                            var1.setBlockMetadata(var13, var14 | 8, 4);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!var1.isClient) {
            int var4 = var1.getBlockMetadata(var2);
            if ((var4 & 8) != 0 && (var4 & 4) == 0) {
                byte var5 = 4;
                int var6 = var5 + 1;
                int var7 = var2.getX();
                int var8 = var2.getY();
                int var9 = var2.getZ();
                byte var10 = 32;
                int var11 = var10 * var10;
                int var12 = var10 / 2;
                if (this.decayRegion == null) {
                    this.decayRegion = new int[var10 * var10 * var10];
                }

                if (var1.isAreaLoaded(new BlockPos(var7 - var6, var8 - var6, var9 - var6), new BlockPos(var7 + var6, var8 + var6, var9 + var6))) {
                    for (int var13 = -var5; var13 <= var5; var13++) {
                        for (int var14 = -var5; var14 <= var5; var14++) {
                            for (int var15 = -var5; var15 <= var5; var15++) {
                                Block var16 = var1.getBlock(new BlockPos(var7 + var13, var8 + var14, var9 + var15));
                                if (var16 != Blocks.LOG && var16 != Blocks.LOG2) {
                                    if (var16.getMaterial() == Material.LEAVES) {
                                        this.decayRegion[(var13 + var12) * var11 + (var14 + var12) * var10 + var15 + var12] = -2;
                                    } else {
                                        this.decayRegion[(var13 + var12) * var11 + (var14 + var12) * var10 + var15 + var12] = -1;
                                    }
                                } else {
                                    this.decayRegion[(var13 + var12) * var11 + (var14 + var12) * var10 + var15 + var12] = 0;
                                }
                            }
                        }
                    }

                    for (int var17 = 1; var17 <= 4; var17++) {
                        for (int var19 = -var5; var19 <= var5; var19++) {
                            for (int var20 = -var5; var20 <= var5; var20++) {
                                for (int var21 = -var5; var21 <= var5; var21++) {
                                    if (this.decayRegion[(var19 + var12) * var11 + (var20 + var12) * var10 + var21 + var12] == var17 - 1) {
                                        if (this.decayRegion[(var19 + var12 - 1) * var11 + (var20 + var12) * var10 + var21 + var12] == -2) {
                                            this.decayRegion[(var19 + var12 - 1) * var11 + (var20 + var12) * var10 + var21 + var12] = var17;
                                        }

                                        if (this.decayRegion[(var19 + var12 + 1) * var11 + (var20 + var12) * var10 + var21 + var12] == -2) {
                                            this.decayRegion[(var19 + var12 + 1) * var11 + (var20 + var12) * var10 + var21 + var12] = var17;
                                        }

                                        if (this.decayRegion[(var19 + var12) * var11 + (var20 + var12 - 1) * var10 + var21 + var12] == -2) {
                                            this.decayRegion[(var19 + var12) * var11 + (var20 + var12 - 1) * var10 + var21 + var12] = var17;
                                        }

                                        if (this.decayRegion[(var19 + var12) * var11 + (var20 + var12 + 1) * var10 + var21 + var12] == -2) {
                                            this.decayRegion[(var19 + var12) * var11 + (var20 + var12 + 1) * var10 + var21 + var12] = var17;
                                        }

                                        if (this.decayRegion[(var19 + var12) * var11 + (var20 + var12) * var10 + (var21 + var12 - 1)] == -2) {
                                            this.decayRegion[(var19 + var12) * var11 + (var20 + var12) * var10 + (var21 + var12 - 1)] = var17;
                                        }

                                        if (this.decayRegion[(var19 + var12) * var11 + (var20 + var12) * var10 + var21 + var12 + 1] == -2) {
                                            this.decayRegion[(var19 + var12) * var11 + (var20 + var12) * var10 + var21 + var12 + 1] = var17;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                int var18 = this.decayRegion[var12 * var11 + var12 * var10 + var12];
                if (var18 >= 0) {
                    var1.setBlockMetadata(var2, var4 & -9, 4);
                } else {
                    this.breakLeaves(var1, var2);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, Random var3) {
        if (var1.isRaining(var2.up()) && !World.hasSolidTop(var1, var2.down()) && var3.nextInt(15) == 1) {
            double var4 = var2.getX() + var3.nextFloat();
            double var6 = var2.getY() - 0.05;
            double var8 = var2.getZ() + var3.nextFloat();
            var1.addParticle(ParticleType.DRIP_WATER, var4, var6, var8, 0.0, 0.0, 0.0);
        }
    }

    private void breakLeaves(World var1, BlockPos var2) {
        this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
        var1.removeBlock(var2);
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
    public void dropItems(World var1, BlockPos var2, int var3, float var4, int var5) {
        if (!var1.isClient) {
            int var6 = this.getSaplingDropChance(var3);
            if (var5 > 0) {
                var6 -= 2 << var5;
                if (var6 < 10) {
                    var6 = 10;
                }
            }

            if (var1.random.nextInt(var6) == 0) {
                Item var7 = this.getDropItem(var3, var1.random, var5);
                this.dropItem(var1, var2, new ItemStack(var7, 1, this.getDropItemMetadata(var3)));
            }

            var6 = 200;
            if (var5 > 0) {
                var6 -= 10 << var5;
                if (var6 < 40) {
                    var6 = 40;
                }
            }

            this.dropAppleWithChance(var1, var2, var3, var6);
        }
    }

    protected void dropAppleWithChance(World var1, BlockPos var2, int var3, int var4) {
    }

    protected int getSaplingDropChance(int var1) {
        return 20;
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, int var4) {
        if (!var1.isClient && var2.getItemInHand() != null && var2.getItemInHand().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
            this.dropItem(var1, var3, new ItemStack(Item.byBlock(this), 1, var4 & 3));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4);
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
    public abstract Sprite getSprite(Direction direction, int i);

    @Environment(EnvType.CLIENT)
    public void setCulling(boolean var1) {
        this.culling = var1;
        this.spriteIndex = var1 ? 0 : 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Override
    public boolean isViewBlocking() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    public abstract PlanksBlock__Variant getVariant(int i);
}

