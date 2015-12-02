package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.world.color.BiomeColors;
import net.minecraft.client.world.color.FoliageColors;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class AbstractLeavesBlock extends TranslucentBlock {
    public static final BooleanProperty DECAYABLE = BooleanProperty.of("decayable");
    public static final BooleanProperty CHECK_DECAY = BooleanProperty.of("check_decay");
    int[] decayRegion;
    @Environment(EnvType.CLIENT)
    protected boolean renderCutout;

    public AbstractLeavesBlock() {
        super(Material.LEAVES, false);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setStrength(0.2F);
        this.setOpacity(1);
        this.setSounds(BlockSounds.GRASS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        return FoliageColors.get(0.5, 1.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(BlockState blockState) {
        return FoliageColors.getDefaultColor();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView worldView, BlockPos blockPos, int i) {
        return BiomeColors.getFoliageColor(worldView, blockPos);
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        int i = 1;
        int j = i + 1;
        int k = blockPos.getX();
        int l = blockPos.getY();
        int m = blockPos.getZ();
        if (world.isAreaLoaded(new BlockPos(k - j, l - j, m - j), new BlockPos(k + j, l + j, m + j))) {
            for (int n = -i; n <= i; n++) {
                for (int o = -i; o <= i; o++) {
                    for (int p = -i; p <= i; p++) {
                        BlockPos blockPos2 = blockPos.add(n, o, p);
                        BlockState blockState2 = world.getBlockState(blockPos2);
                        if (blockState2.getMaterial() == Material.LEAVES && !blockState2.get(CHECK_DECAY)) {
                            world.setBlockState(blockPos2, blockState2.set(CHECK_DECAY, true), 4);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if (!world.isClient) {
            if (blockState.get(CHECK_DECAY) && blockState.get(DECAYABLE)) {
                int i = 4;
                int j = i + 1;
                int k = blockPos.getX();
                int l = blockPos.getY();
                int m = blockPos.getZ();
                int n = 32;
                int o = n * n;
                int p = n / 2;
                if (this.decayRegion == null) {
                    this.decayRegion = new int[n * n * n];
                }

                if (world.isAreaLoaded(new BlockPos(k - j, l - j, m - j), new BlockPos(k + j, l + j, m + j))) {
                    BlockPos.Mutable mutable = new BlockPos.Mutable();

                    for (int q = -i; q <= i; q++) {
                        for (int r = -i; r <= i; r++) {
                            for (int s = -i; s <= i; s++) {
                                BlockState blockState2 = world.getBlockState(mutable.set(k + q, l + r, m + s));
                                Block block = blockState2.getBlock();
                                if (block != Blocks.LOG && block != Blocks.LOG2) {
                                    if (blockState2.getMaterial() == Material.LEAVES) {
                                        this.decayRegion[(q + p) * o + (r + p) * n + s + p] = -2;
                                    } else {
                                        this.decayRegion[(q + p) * o + (r + p) * n + s + p] = -1;
                                    }
                                } else {
                                    this.decayRegion[(q + p) * o + (r + p) * n + s + p] = 0;
                                }
                            }
                        }
                    }

                    for (int t = 1; t <= 4; t++) {
                        for (int u = -i; u <= i; u++) {
                            for (int v = -i; v <= i; v++) {
                                for (int w = -i; w <= i; w++) {
                                    if (this.decayRegion[(u + p) * o + (v + p) * n + w + p] == t - 1) {
                                        if (this.decayRegion[(u + p - 1) * o + (v + p) * n + w + p] == -2) {
                                            this.decayRegion[(u + p - 1) * o + (v + p) * n + w + p] = t;
                                        }

                                        if (this.decayRegion[(u + p + 1) * o + (v + p) * n + w + p] == -2) {
                                            this.decayRegion[(u + p + 1) * o + (v + p) * n + w + p] = t;
                                        }

                                        if (this.decayRegion[(u + p) * o + (v + p - 1) * n + w + p] == -2) {
                                            this.decayRegion[(u + p) * o + (v + p - 1) * n + w + p] = t;
                                        }

                                        if (this.decayRegion[(u + p) * o + (v + p + 1) * n + w + p] == -2) {
                                            this.decayRegion[(u + p) * o + (v + p + 1) * n + w + p] = t;
                                        }

                                        if (this.decayRegion[(u + p) * o + (v + p) * n + (w + p - 1)] == -2) {
                                            this.decayRegion[(u + p) * o + (v + p) * n + (w + p - 1)] = t;
                                        }

                                        if (this.decayRegion[(u + p) * o + (v + p) * n + w + p + 1] == -2) {
                                            this.decayRegion[(u + p) * o + (v + p) * n + w + p + 1] = t;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                int x = this.decayRegion[p * o + p * n + p];
                if (x >= 0) {
                    world.setBlockState(blockPos, blockState.set(CHECK_DECAY, false), 4);
                } else {
                    this.breakLeaves(world, blockPos);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (world.isRaining(blockPos.up()) && !world.getBlockState(blockPos.down()).isFullBlock() && random.nextInt(15) == 1) {
            double d = blockPos.getX() + random.nextFloat();
            double e = blockPos.getY() - 0.05;
            double f = blockPos.getZ() + random.nextFloat();
            world.addParticle(ParticleType.DRIP_WATER, d, e, f, 0.0, 0.0, 0.0);
        }
    }

    private void breakLeaves(World world, BlockPos blockPos) {
        this.dropItems(world, blockPos, world.getBlockState(blockPos), 0);
        world.removeBlock(blockPos);
    }

    @Override
    public int getBaseDropCount(Random random) {
        return random.nextInt(20) == 0 ? 1 : 0;
    }

    @Override
    public Item getDropItem(BlockState blockState, Random random, int i) {
        return Item.byBlock(Blocks.SAPLING);
    }

    @Override
    public void dropItems(World world, BlockPos blockPos, BlockState blockState, float f, int i) {
        if (!world.isClient) {
            int j = this.getSaplingDropChance(blockState);
            if (i > 0) {
                j -= 2 << i;
                if (j < 10) {
                    j = 10;
                }
            }

            if (world.random.nextInt(j) == 0) {
                Item item = this.getDropItem(blockState, world.random, i);
                dropItem(world, blockPos, new ItemStack(item, 1, this.getDropItemMetadata(blockState)));
            }

            j = 200;
            if (i > 0) {
                j -= 10 << i;
                if (j < 40) {
                    j = 40;
                }
            }

            this.dropAppleWithChance(world, blockPos, blockState, j);
        }
    }

    protected void dropAppleWithChance(World world, BlockPos blockPos, BlockState blockState, int i) {
    }

    protected int getSaplingDropChance(BlockState blockState) {
        return 20;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return !this.culling;
    }

    @Override
    public boolean isViewBlocking() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public void setCulling(boolean bl) {
        this.renderCutout = bl;
        this.culling = bl;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return this.renderCutout ? BlockLayer.CUTOUT_MIPPED : BlockLayer.SOLID;
    }

    public abstract PlanksBlock.Variant getVariant(int i);
}

