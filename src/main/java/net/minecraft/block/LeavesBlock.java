package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class LeavesBlock extends Block {
    public static final BooleanProperty DECAYABLE = BooleanProperty.of("decayable");
    public static final BooleanProperty CHECK_DECAY = BooleanProperty.of("check_decay");
    protected static boolean culling;
    int[] decayRegion;

    public LeavesBlock() {
        super(Material.LEAVES);
        this.setDefaultState(this.stateDefinition.any().set(CHECK_DECAY, true).set(DECAYABLE, true));
    }

    @Override
    public void onRemoved(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2) {
        if (blockState.getBlock() != blockState2.getBlock()) {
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
                            BlockState blockState3 = world.getBlockState(blockPos2);
                            if (blockState3.getMaterial() == Material.LEAVES && !blockState3.get(CHECK_DECAY)) {
                                world.setBlockState(blockPos2, blockState3.set(CHECK_DECAY, true), 4);
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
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
                                if (block != Blocks.OAK_LOG
                                    && block != Blocks.SPRUCE_LOG
                                    && block != Blocks.BIRCH_LOG
                                    && block != Blocks.JUNGLE_LOG
                                    && block != Blocks.ACACIA_LOG
                                    && block != Blocks.DARK_OAK_LOG
                                    && block != Blocks.OAK_WOOD
                                    && block != Blocks.SPRUCE_WOOD
                                    && block != Blocks.BIRCH_WOOD
                                    && block != Blocks.JUNGLE_WOOD
                                    && block != Blocks.ACACIA_WOOD
                                    && block != Blocks.DARK_OAK_WOOD) {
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
                    this.breakLeaves(blockState, world, blockPos);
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
            world.addParticle(ParticleTypes.DRIPPING_WATER, d, e, f, 0.0, 0.0, 0.0);
        }
    }

    private void breakLeaves(BlockState blockState, World world, BlockPos blockPos) {
        blockState.dropItems(world, blockPos, 0);
        world.removeBlock(blockPos);
    }

    @Override
    public int getBaseDropCount(BlockState blockState, Random random) {
        return random.nextInt(20) == 0 ? 1 : 0;
    }

    @Override
    public Item getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        Block block = blockState.getBlock();
        if (block == Blocks.OAK_LEAVES) {
            return Item.byBlock(Blocks.OAK_SAPLING);
        } else if (block == Blocks.SPRUCE_LEAVES) {
            return Item.byBlock(Blocks.POTTED_CORNFLOWER);
        } else if (block == Blocks.BIRCH_LEAVES) {
            return Item.byBlock(Blocks.BIRCH_SAPLING);
        } else if (block == Blocks.JUNGLE_LEAVES) {
            return Item.byBlock(Blocks.JUNGLE_SAPLING);
        } else if (block == Blocks.ACACIA_LEAVES) {
            return Item.byBlock(Blocks.ACACIA_SAPLING);
        } else {
            return block == Blocks.DARK_OAK_LEAVES ? Item.byBlock(Blocks.DARK_OAK_SAPLING) : Item.byBlock(Blocks.OAK_SAPLING);
        }
    }

    @Override
    public void dropItems(BlockState blockState, World world, BlockPos blockPos, float f, int i) {
        if (!world.isClient) {
            int j = this.getSaplingDropChance(blockState);
            if (i > 0) {
                j -= 2 << i;
                if (j < 10) {
                    j = 10;
                }
            }

            if (world.random.nextInt(j) == 0) {
                Item item = this.getDropItem(blockState, world, blockPos, i);
                dropItem(world, blockPos, new ItemStack(item));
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
        if ((blockState.getBlock() == Blocks.OAK_LEAVES || blockState.getBlock() == Blocks.DARK_OAK_LEAVES) && world.random.nextInt(i) == 0) {
            dropItem(world, blockPos, new ItemStack(Items.APPLE));
        }
    }

    protected int getSaplingDropChance(BlockState blockState) {
        return blockState.getBlock() == Blocks.JUNGLE_LEAVES ? 40 : 20;
    }

    @Override
    public boolean isSolidRender(BlockState blockState) {
        return !culling;
    }

    @Override
    public boolean isViewBlocking(BlockState blockState) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public static void setCulling(boolean bl) {
        culling = bl;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return culling ? BlockLayer.CUTOUT_MIPPED : BlockLayer.SOLID;
    }

    @Override
    public void afterMinedByPlayer(
        World world, PlayerEntity playerEntity, BlockPos blockPos, BlockState blockState, @Nullable BlockEntity blockEntity, ItemStack itemStack
    ) {
        if (!world.isClient && itemStack.getItem() == Items.SHEARS) {
            playerEntity.incrementStat(Stats.MINED.get(this));
            dropItem(world, blockPos, new ItemStack(this));
        } else {
            super.afterMinedByPlayer(world, playerEntity, blockPos, blockState, blockEntity, itemStack);
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, CHECK_DECAY, DECAYABLE);
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(DECAYABLE, false);
    }
}

