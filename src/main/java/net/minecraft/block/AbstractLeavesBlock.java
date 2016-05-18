package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public abstract class AbstractLeavesBlock extends Block {
    public static final BooleanProperty DECAYABLE = BooleanProperty.of("decayable");
    public static final BooleanProperty CHECK_DECAY = BooleanProperty.of("check_decay");
    protected boolean culling;
    int[] decayRegion;

    public AbstractLeavesBlock() {
        super(Material.LEAVES);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.setStrength(0.2F);
        this.setOpacity(1);
        this.setSounds(BlockSounds.GRASS);
    }

    @Override
    public void onRemoved(World world, BlockPos blockPos, BlockState blockState) {
        int i = 1;
        int j = 2;
        int k = blockPos.getX();
        int l = blockPos.getY();
        int m = blockPos.getZ();
        if (world.isAreaLoaded(new BlockPos(k - 2, l - 2, m - 2), new BlockPos(k + 2, l + 2, m + 2))) {
            for (int n = -1; n <= 1; n++) {
                for (int o = -1; o <= 1; o++) {
                    for (int p = -1; p <= 1; p++) {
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
                int j = 5;
                int k = blockPos.getX();
                int l = blockPos.getY();
                int m = blockPos.getZ();
                int n = 32;
                int o = 1024;
                int p = 16;
                if (this.decayRegion == null) {
                    this.decayRegion = new int[32768];
                }

                if (world.isAreaLoaded(new BlockPos(k - 5, l - 5, m - 5), new BlockPos(k + 5, l + 5, m + 5))) {
                    BlockPos.Mutable mutable = new BlockPos.Mutable();

                    for (int q = -4; q <= 4; q++) {
                        for (int r = -4; r <= 4; r++) {
                            for (int s = -4; s <= 4; s++) {
                                BlockState blockState2 = world.getBlockState(mutable.set(k + q, l + r, m + s));
                                Block block = blockState2.getBlock();
                                if (block != Blocks.LOG && block != Blocks.LOG2) {
                                    if (blockState2.getMaterial() == Material.LEAVES) {
                                        this.decayRegion[(q + 16) * 1024 + (r + 16) * 32 + s + 16] = -2;
                                    } else {
                                        this.decayRegion[(q + 16) * 1024 + (r + 16) * 32 + s + 16] = -1;
                                    }
                                } else {
                                    this.decayRegion[(q + 16) * 1024 + (r + 16) * 32 + s + 16] = 0;
                                }
                            }
                        }
                    }

                    for (int t = 1; t <= 4; t++) {
                        for (int u = -4; u <= 4; u++) {
                            for (int v = -4; v <= 4; v++) {
                                for (int w = -4; w <= 4; w++) {
                                    if (this.decayRegion[(u + 16) * 1024 + (v + 16) * 32 + w + 16] == t - 1) {
                                        if (this.decayRegion[(u + 16 - 1) * 1024 + (v + 16) * 32 + w + 16] == -2) {
                                            this.decayRegion[(u + 16 - 1) * 1024 + (v + 16) * 32 + w + 16] = t;
                                        }

                                        if (this.decayRegion[(u + 16 + 1) * 1024 + (v + 16) * 32 + w + 16] == -2) {
                                            this.decayRegion[(u + 16 + 1) * 1024 + (v + 16) * 32 + w + 16] = t;
                                        }

                                        if (this.decayRegion[(u + 16) * 1024 + (v + 16 - 1) * 32 + w + 16] == -2) {
                                            this.decayRegion[(u + 16) * 1024 + (v + 16 - 1) * 32 + w + 16] = t;
                                        }

                                        if (this.decayRegion[(u + 16) * 1024 + (v + 16 + 1) * 32 + w + 16] == -2) {
                                            this.decayRegion[(u + 16) * 1024 + (v + 16 + 1) * 32 + w + 16] = t;
                                        }

                                        if (this.decayRegion[(u + 16) * 1024 + (v + 16) * 32 + (w + 16 - 1)] == -2) {
                                            this.decayRegion[(u + 16) * 1024 + (v + 16) * 32 + (w + 16 - 1)] = t;
                                        }

                                        if (this.decayRegion[(u + 16) * 1024 + (v + 16) * 32 + w + 16 + 1] == -2) {
                                            this.decayRegion[(u + 16) * 1024 + (v + 16) * 32 + w + 16 + 1] = t;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                int x = this.decayRegion[16912];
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

    @Nullable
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
        this.culling = bl;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return this.culling ? BlockLayer.CUTOUT_MIPPED : BlockLayer.SOLID;
    }

    public abstract PlanksBlock.Variant getVariant(int i);

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(BlockState blockState, WorldView worldView, BlockPos blockPos, Direction direction) {
        return !this.culling && worldView.getBlockState(blockPos.offset(direction)).getBlock() == this
            ? false
            : super.shouldRenderFace(blockState, worldView, blockPos, direction);
    }
}

