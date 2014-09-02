package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2202;
import net.minecraft.block.material.Material;
import net.minecraft.client.color.world.BiomeColors;
import net.minecraft.client.color.world.FoliageColors;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public abstract class LeavesBlock extends BaseLeavesBlock {
    public static final BooleanProperty DECAYABLE = BooleanProperty.of("decayable");
    public static final BooleanProperty CHECK_DECAY = BooleanProperty.of("check_decay");
    int[] neighborBlockDecayInfo;
    @Environment(EnvType.CLIENT)
    protected int fancyIndex;
    @Environment(EnvType.CLIENT)
    protected boolean fancyGraphicsStatus;

    public LeavesBlock() {
        super(Material.FOLIAGE, false);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.DECORATIONS);
        this.setStrength(0.2F);
        this.setOpacity(1);
        this.setBlockSoundGroup(GRASS_SOUND_GROUP);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return FoliageColors.getColor(0.5, 1.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState var1) {
        return FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getBlockColor(BlockView var1, BlockPos var2, int var3) {
        return BiomeColors.getFoliageColor(var1, var2);
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        byte var4 = 1;
        int var5 = var4 + 1;
        int var6 = var2.getX();
        int var7 = var2.getY();
        int var8 = var2.getZ();
        if (var1.isRegionLoaded(new BlockPos(var6 - var5, var7 - var5, var8 - var5), new BlockPos(var6 + var5, var7 + var5, var8 + var5))) {
            for (int var9 = -var4; var9 <= var4; var9++) {
                for (int var10 = -var4; var10 <= var4; var10++) {
                    for (int var11 = -var4; var11 <= var4; var11++) {
                        BlockPos var12 = var2.add(var9, var10, var11);
                        BlockState var13 = var1.getBlockState(var12);
                        if (var13.getBlock().getMaterial() == Material.FOLIAGE && !(Boolean)var13.get(CHECK_DECAY)) {
                            var1.setBlockState(var12, var13.with(CHECK_DECAY, true), 4);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            if ((Boolean)var3.get(CHECK_DECAY) && (Boolean)var3.get(DECAYABLE)) {
                byte var5 = 4;
                int var6 = var5 + 1;
                int var7 = var2.getX();
                int var8 = var2.getY();
                int var9 = var2.getZ();
                byte var10 = 32;
                int var11 = var10 * var10;
                int var12 = var10 / 2;
                if (this.neighborBlockDecayInfo == null) {
                    this.neighborBlockDecayInfo = new int[var10 * var10 * var10];
                }

                if (var1.isRegionLoaded(new BlockPos(var7 - var6, var8 - var6, var9 - var6), new BlockPos(var7 + var6, var8 + var6, var9 + var6))) {
                    for (int var13 = -var5; var13 <= var5; var13++) {
                        for (int var14 = -var5; var14 <= var5; var14++) {
                            for (int var15 = -var5; var15 <= var5; var15++) {
                                Block var16 = var1.getBlockState(new BlockPos(var7 + var13, var8 + var14, var9 + var15)).getBlock();
                                if (var16 != Blocks.LOG && var16 != Blocks.LOG2) {
                                    if (var16.getMaterial() == Material.FOLIAGE) {
                                        this.neighborBlockDecayInfo[(var13 + var12) * var11 + (var14 + var12) * var10 + var15 + var12] = -2;
                                    } else {
                                        this.neighborBlockDecayInfo[(var13 + var12) * var11 + (var14 + var12) * var10 + var15 + var12] = -1;
                                    }
                                } else {
                                    this.neighborBlockDecayInfo[(var13 + var12) * var11 + (var14 + var12) * var10 + var15 + var12] = 0;
                                }
                            }
                        }
                    }

                    for (int var17 = 1; var17 <= 4; var17++) {
                        for (int var19 = -var5; var19 <= var5; var19++) {
                            for (int var20 = -var5; var20 <= var5; var20++) {
                                for (int var21 = -var5; var21 <= var5; var21++) {
                                    if (this.neighborBlockDecayInfo[(var19 + var12) * var11 + (var20 + var12) * var10 + var21 + var12] == var17 - 1) {
                                        if (this.neighborBlockDecayInfo[(var19 + var12 - 1) * var11 + (var20 + var12) * var10 + var21 + var12] == -2) {
                                            this.neighborBlockDecayInfo[(var19 + var12 - 1) * var11 + (var20 + var12) * var10 + var21 + var12] = var17;
                                        }

                                        if (this.neighborBlockDecayInfo[(var19 + var12 + 1) * var11 + (var20 + var12) * var10 + var21 + var12] == -2) {
                                            this.neighborBlockDecayInfo[(var19 + var12 + 1) * var11 + (var20 + var12) * var10 + var21 + var12] = var17;
                                        }

                                        if (this.neighborBlockDecayInfo[(var19 + var12) * var11 + (var20 + var12 - 1) * var10 + var21 + var12] == -2) {
                                            this.neighborBlockDecayInfo[(var19 + var12) * var11 + (var20 + var12 - 1) * var10 + var21 + var12] = var17;
                                        }

                                        if (this.neighborBlockDecayInfo[(var19 + var12) * var11 + (var20 + var12 + 1) * var10 + var21 + var12] == -2) {
                                            this.neighborBlockDecayInfo[(var19 + var12) * var11 + (var20 + var12 + 1) * var10 + var21 + var12] = var17;
                                        }

                                        if (this.neighborBlockDecayInfo[(var19 + var12) * var11 + (var20 + var12) * var10 + (var21 + var12 - 1)] == -2) {
                                            this.neighborBlockDecayInfo[(var19 + var12) * var11 + (var20 + var12) * var10 + (var21 + var12 - 1)] = var17;
                                        }

                                        if (this.neighborBlockDecayInfo[(var19 + var12) * var11 + (var20 + var12) * var10 + var21 + var12 + 1] == -2) {
                                            this.neighborBlockDecayInfo[(var19 + var12) * var11 + (var20 + var12) * var10 + var21 + var12 + 1] = var17;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                int var18 = this.neighborBlockDecayInfo[var12 * var11 + var12 * var10 + var12];
                if (var18 >= 0) {
                    var1.setBlockState(var2, var3.with(CHECK_DECAY, false), 4);
                } else {
                    this.breakBlock(var1, var2);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (var1.hasRain(var2.up()) && !World.isOpaque(var1, var2.down()) && var4.nextInt(15) == 1) {
            double var5 = var2.getX() + var4.nextFloat();
            double var7 = var2.getY() - 0.05;
            double var9 = var2.getZ() + var4.nextFloat();
            var1.addParticle(ParticleType.WATER_DRIP, var5, var7, var9, 0.0, 0.0, 0.0);
        }
    }

    private void breakBlock(World var1, BlockPos var2) {
        this.dropAsItem(var1, var2, var1.getBlockState(var2), 0);
        var1.setAir(var2);
    }

    @Override
    public int getDropCount(Random var1) {
        return var1.nextInt(20) == 0 ? 1 : 0;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.fromBlock(Blocks.SAPLING);
    }

    @Override
    public void randomDropAsItem(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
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
                onBlockBreak(var1, var2, new ItemStack(var7, 1, this.getMeta(var3)));
            }

            var6 = 200;
            if (var5 > 0) {
                var6 -= 10 << var5;
                if (var6 < 40) {
                    var6 = 40;
                }
            }

            this.dropApple(var1, var2, var3, var6);
        }
    }

    protected void dropApple(World var1, BlockPos var2, BlockState var3, int var4) {
    }

    protected int getSaplingDropChance(BlockState var1) {
        return 20;
    }

    @Override
    public boolean hasTransparency() {
        return !this.fancyGraphics;
    }

    @Override
    public boolean isLeafBlock() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public void setGraphics(boolean var1) {
        this.fancyGraphicsStatus = var1;
        this.fancyGraphics = var1;
        this.fancyIndex = var1 ? 0 : 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return this.fancyGraphicsStatus ? RenderLayer.CUTOUT_MIPPED : RenderLayer.SOLID;
    }

    public abstract class_2202 method_8805(int i);
}

