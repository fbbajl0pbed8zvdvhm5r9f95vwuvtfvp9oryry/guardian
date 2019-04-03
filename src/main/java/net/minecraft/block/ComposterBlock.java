package net.minecraft.block;

import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import java.util.Random;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.BlockView;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class ComposterBlock extends Block implements InventoryMaker {
    public static final IntegerProperty LEVEL = net.minecraft.state.property.Properties.LEVEL_COMPOSTER;
    public static final Object2FloatMap<ItemLike> COMPOSTABLE_ITEMS = new Object2FloatOpenHashMap<>();
    public static final VoxelShape BASE_SHAPE = VoxelShapes.block();
    private static final VoxelShape[] SHAPE = Utils.make(new VoxelShape[9], voxelShapes -> {
        for (int i = 0; i < 8; i++) {
            voxelShapes[i] = VoxelShapes.join(BASE_SHAPE, Block.block(2.0, Math.max(2, 1 + i * 2), 2.0, 14.0, 16.0, 14.0), BooleanOp.ONLY_FIRST);
        }

        voxelShapes[8] = voxelShapes[7];
    });

    public static void init() {
        COMPOSTABLE_ITEMS.defaultReturnValue(-1.0F);
        float f = 0.3F;
        float g = 0.5F;
        float h = 0.65F;
        float i = 0.85F;
        float j = 1.0F;
        addCompostable(0.3F, Items.JUNGLE_LEAVES);
        addCompostable(0.3F, Items.OAK_LEAVES);
        addCompostable(0.3F, Items.SPRUCE_LEAVES);
        addCompostable(0.3F, Items.DARK_OAK_LEAVES);
        addCompostable(0.3F, Items.ACACIA_LEAVES);
        addCompostable(0.3F, Items.BIRCH_LEAVES);
        addCompostable(0.3F, Items.OAK_SAPLING);
        addCompostable(0.3F, Items.SPRUCE_SAPLING);
        addCompostable(0.3F, Items.BIRCH_SAPLING);
        addCompostable(0.3F, Items.JUNGLE_SAPLING);
        addCompostable(0.3F, Items.ACACIA_SAPLING);
        addCompostable(0.3F, Items.DARK_OAK_SAPLING);
        addCompostable(0.3F, Items.BEETROOT_SEEDS);
        addCompostable(0.3F, Items.DRIED_KELP);
        addCompostable(0.3F, Items.GRASS);
        addCompostable(0.3F, Items.KELP);
        addCompostable(0.3F, Items.MELON_SEEDS);
        addCompostable(0.3F, Items.PUMPKIN_SEEDS);
        addCompostable(0.3F, Items.SEAGRASS);
        addCompostable(0.3F, Items.SWEET_BERRIES);
        addCompostable(0.3F, Items.WHEAT_SEEDS);
        addCompostable(0.5F, Items.DRIED_KELP_BLOCK);
        addCompostable(0.5F, Items.TALL_GRASS);
        addCompostable(0.5F, Items.CACTUS);
        addCompostable(0.5F, Items.SUGAR_CANE);
        addCompostable(0.5F, Items.VINE);
        addCompostable(0.5F, Items.MELON_SLICE);
        addCompostable(0.65F, Items.SEA_PICKLE);
        addCompostable(0.65F, Items.LILY_PAD);
        addCompostable(0.65F, Items.PUMPKIN);
        addCompostable(0.65F, Items.CARVED_PUMPKIN);
        addCompostable(0.65F, Items.MELON);
        addCompostable(0.65F, Items.APPLE);
        addCompostable(0.65F, Items.BEETROOT);
        addCompostable(0.65F, Items.CARROT);
        addCompostable(0.65F, Items.COCOA_BEANS);
        addCompostable(0.65F, Items.POTATO);
        addCompostable(0.65F, Items.WHEAT);
        addCompostable(0.65F, Items.BROWN_MUSHROOM);
        addCompostable(0.65F, Items.RED_MUSHROOM);
        addCompostable(0.65F, Items.MUSHROOM_STEM);
        addCompostable(0.65F, Items.DANDELION);
        addCompostable(0.65F, Items.POPPY);
        addCompostable(0.65F, Items.BLUE_ORCHID);
        addCompostable(0.65F, Items.ALLIUM);
        addCompostable(0.65F, Items.AZURE_BLUET);
        addCompostable(0.65F, Items.RED_TULIP);
        addCompostable(0.65F, Items.ORANGE_TULIP);
        addCompostable(0.65F, Items.WHITE_TULIP);
        addCompostable(0.65F, Items.PINK_TULIP);
        addCompostable(0.65F, Items.OXEYE_DAISY);
        addCompostable(0.65F, Items.CORNFLOWER);
        addCompostable(0.65F, Items.LILY_OF_THE_VALLEY);
        addCompostable(0.65F, Items.WITHER_ROSE);
        addCompostable(0.65F, Items.FERN);
        addCompostable(0.65F, Items.SUNFLOWER);
        addCompostable(0.65F, Items.LILAC);
        addCompostable(0.65F, Items.ROSE_BUSH);
        addCompostable(0.65F, Items.PEONY);
        addCompostable(0.65F, Items.LARGE_FERN);
        addCompostable(0.85F, Items.HAY);
        addCompostable(0.85F, Items.BROWN_MUSHROOM_BLOCK);
        addCompostable(0.85F, Items.RED_MUSHROOM_BLOCK);
        addCompostable(0.85F, Items.BREAD);
        addCompostable(0.85F, Items.BAKED_POTATO);
        addCompostable(0.85F, Items.COOKIE);
        addCompostable(1.0F, Items.CAKE);
        addCompostable(1.0F, Items.PUMPKIN_PIE);
    }

    private static void addCompostable(float f, ItemLike itemLike) {
        COMPOSTABLE_ITEMS.put(itemLike.asItem(), f);
    }

    public ComposterBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(LEVEL, 0));
    }

    @Environment(EnvType.CLIENT)
    public static void onCompost(World world, BlockPos blockPos, boolean bl) {
        BlockState blockState = world.getBlockState(blockPos);
        world.playSound(
            blockPos.getX(),
            blockPos.getY(),
            blockPos.getZ(),
            bl ? SoundEvents.BLOCK_COMPOSTER_FILL_SUCCESS : SoundEvents.BLOCK_COMPOSTER_FILL,
            SoundCategory.BLOCKS,
            1.0F,
            1.0F,
            false
        );
        double d = blockState.m_61086433(world, blockPos).getEndingCoord(Direction.Axis.Y, 0.5, 0.5) + 0.03125;
        double e = 0.13125F;
        double f = 0.7375F;
        Random random = world.getRandom();

        for (int i = 0; i < 10; i++) {
            double g = random.nextGaussian() * 0.02;
            double h = random.nextGaussian() * 0.02;
            double j = random.nextGaussian() * 0.02;
            world.addParticle(
                ParticleTypes.COMPOSTER,
                blockPos.getX() + 0.13125F + 0.7375F * random.nextFloat(),
                blockPos.getY() + d + random.nextFloat() * (1.0 - d),
                blockPos.getZ() + 0.13125F + 0.7375F * random.nextFloat(),
                g,
                h,
                j
            );
        }
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return SHAPE[blockState.get(LEVEL)];
    }

    @Override
    public VoxelShape getInteractionShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return BASE_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState blockState, BlockView blockView, BlockPos blockPos, C_76113457 c_76113457) {
        return SHAPE[0];
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState.get(LEVEL) == 7) {
            world.getBlockTicks().scheduleTick(blockPos, blockState.getBlock(), 20);
        }
    }

    @Override
    public boolean use(
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        int i = blockState.get(LEVEL);
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (i < 8 && COMPOSTABLE_ITEMS.containsKey(itemStack.getItem())) {
            if (i < 7 && !world.isClient) {
                boolean bl = compostItem(blockState, world, blockPos, itemStack);
                world.m_19194712(1500, blockPos, bl ? 1 : 0);
                if (!playerEntity.abilities.creativeMode) {
                    itemStack.decrease(1);
                }
            }

            return true;
        } else if (i == 8) {
            if (!world.isClient) {
                float f = 0.7F;
                double d = world.random.nextFloat() * 0.7F + 0.15F;
                double e = world.random.nextFloat() * 0.7F + 0.060000002F + 0.6;
                double g = world.random.nextFloat() * 0.7F + 0.15F;
                ItemEntity itemEntity = new ItemEntity(world, blockPos.getX() + d, blockPos.getY() + e, blockPos.getZ() + g, new ItemStack(Items.BONE_MEAL));
                itemEntity.setDefaultPickUpDelay();
                world.addEntity(itemEntity);
            }

            emptyComposter(blockState, world, blockPos);
            world.playSound(null, blockPos, SoundEvents.BLOCK_COMPOSTER_EMPTY, SoundCategory.BLOCKS, 1.0F, 1.0F);
            return true;
        } else {
            return false;
        }
    }

    private static void emptyComposter(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos) {
        worldAccess.setBlockState(blockPos, blockState.set(LEVEL, 0), 3);
    }

    private static boolean compostItem(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos, ItemStack itemStack) {
        int i = blockState.get(LEVEL);
        float f = COMPOSTABLE_ITEMS.getFloat(itemStack.getItem());
        if ((i != 0 || !(f > 0.0F)) && !(worldAccess.getRandom().nextDouble() < f)) {
            return false;
        }

        int j = i + 1;
        worldAccess.setBlockState(blockPos, blockState.set(LEVEL, j), 3);
        if (j == 7) {
            worldAccess.getBlockTicks().scheduleTick(blockPos, blockState.getBlock(), 20);
        }

        return true;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (blockState.get(LEVEL) == 7) {
            world.setBlockState(blockPos, blockState.m_70434050(LEVEL), 3);
            world.playSound(null, blockPos, SoundEvents.BLOCK_COMPOSTER_READY, SoundCategory.BLOCKS, 1.0F, 1.0F);
        }

        super.tick(blockState, world, blockPos, random);
    }

    @Override
    public boolean isAnalogSignalSource(BlockState blockState) {
        return true;
    }

    @Override
    public int getAnalogSignal(BlockState blockState, World world, BlockPos blockPos) {
        return blockState.get(LEVEL);
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LEVEL);
    }

    @Override
    public boolean canWalkThrough(BlockState blockState, BlockView blockView, BlockPos blockPos, EntityNavigationType entityNavigationType) {
        return false;
    }

    @Override
    public SidedInventory makeInventory(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos) {
        int i = blockState.get(LEVEL);
        if (i == 8) {
            return new ComposterBlock.OutputInventory(blockState, worldAccess, blockPos, new ItemStack(Items.BONE_MEAL));
        } else {
            return i < 7 ? new ComposterBlock.InputInventory(blockState, worldAccess, blockPos) : new ComposterBlock.EmptyInventory();
        }
    }

    static class EmptyInventory extends SimpleInventory implements SidedInventory {
        public EmptyInventory() {
            super(0);
        }

        @Override
        public int[] getSlots(Direction direction) {
            return new int[0];
        }

        @Override
        public boolean canPushItem(int i, ItemStack itemStack, @Nullable Direction direction) {
            return false;
        }

        @Override
        public boolean canPullItem(int i, ItemStack itemStack, Direction direction) {
            return false;
        }
    }

    static class InputInventory extends SimpleInventory implements SidedInventory {
        private final BlockState state;
        private final WorldAccess world;
        private final BlockPos pos;
        private boolean wasUsed;

        public InputInventory(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos) {
            super(1);
            this.state = blockState;
            this.world = worldAccess;
            this.pos = blockPos;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public int[] getSlots(Direction direction) {
            return direction == Direction.UP ? new int[]{0} : new int[0];
        }

        @Override
        public boolean canPushItem(int i, ItemStack itemStack, @Nullable Direction direction) {
            return !this.wasUsed && direction == Direction.UP && ComposterBlock.COMPOSTABLE_ITEMS.containsKey(itemStack.getItem());
        }

        @Override
        public boolean canPullItem(int i, ItemStack itemStack, Direction direction) {
            return false;
        }

        @Override
        public void markDirty() {
            ItemStack itemStack = this.getItem(0);
            if (!itemStack.isEmpty()) {
                this.wasUsed = true;
                ComposterBlock.compostItem(this.state, this.world, this.pos, itemStack);
                this.removeItemQuietly(0);
            }
        }
    }

    static class OutputInventory extends SimpleInventory implements SidedInventory {
        private final BlockState state;
        private final WorldAccess world;
        private final BlockPos pos;
        private boolean wasUsed;

        public OutputInventory(BlockState blockState, WorldAccess worldAccess, BlockPos blockPos, ItemStack itemStack) {
            super(itemStack);
            this.state = blockState;
            this.world = worldAccess;
            this.pos = blockPos;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public int[] getSlots(Direction direction) {
            return direction == Direction.DOWN ? new int[]{0} : new int[0];
        }

        @Override
        public boolean canPushItem(int i, ItemStack itemStack, @Nullable Direction direction) {
            return false;
        }

        @Override
        public boolean canPullItem(int i, ItemStack itemStack, Direction direction) {
            return !this.wasUsed && direction == Direction.DOWN && itemStack.getItem() == Items.BONE_MEAL;
        }

        @Override
        public void markDirty() {
            ComposterBlock.emptyComposter(this.state, this.world, this.pos);
            this.wasUsed = true;
        }
    }
}

