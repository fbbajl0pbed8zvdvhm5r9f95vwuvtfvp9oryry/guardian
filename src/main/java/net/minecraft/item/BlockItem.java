package net.minecraft.item;

import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.Property;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class BlockItem extends Item {
    @Deprecated
    private final Block block;

    public BlockItem(Block block, Item.Properties properties) {
        super(properties);
        this.block = block;
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        InteractionResult interactionResult = this.place(new BlockPlaceContext(itemUseContext));
        return interactionResult != InteractionResult.SUCCESS && this.m_12968870()
            ? this.startUsing(itemUseContext.world, itemUseContext.player, itemUseContext.f_95126607).getResult()
            : interactionResult;
    }

    public InteractionResult place(BlockPlaceContext blockPlaceContext) {
        if (!blockPlaceContext.canPlace()) {
            return InteractionResult.FAIL;
        }

        BlockPlaceContext blockPlaceContext2 = this.m_57179932(blockPlaceContext);
        if (blockPlaceContext2 == null) {
            return InteractionResult.FAIL;
        }

        BlockState blockState = this.getPlacementState(blockPlaceContext2);
        if (blockState == null) {
            return InteractionResult.FAIL;
        }

        if (!this.placeBlock(blockPlaceContext2, blockState)) {
            return InteractionResult.FAIL;
        }

        BlockPos blockPos = blockPlaceContext2.getPos();
        World world = blockPlaceContext2.getWorld();
        PlayerEntity playerEntity = blockPlaceContext2.getPlayer();
        ItemStack itemStack = blockPlaceContext2.getItem();
        BlockState blockState2 = world.getBlockState(blockPos);
        Block block = blockState2.getBlock();
        if (block == blockState.getBlock()) {
            blockState2 = this.m_83920880(blockPos, world, itemStack, blockState2);
            this.setBlockNbt(blockPos, world, playerEntity, itemStack, blockState2);
            block.onPlaced(world, blockPos, blockState2, playerEntity, itemStack);
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
            }
        }

        BlockSounds blockSounds = blockState2.m_40112543();
        world.playSound(
            playerEntity, blockPos, this.m_16894458(blockState2), SoundCategory.BLOCKS, (blockSounds.getVolume() + 1.0F) / 2.0F, blockSounds.getPitch() * 0.8F
        );
        itemStack.decrease(1);
        return InteractionResult.SUCCESS;
    }

    protected SoundEvent m_16894458(BlockState blockState) {
        return blockState.m_40112543().getPlacing();
    }

    @Nullable
    public BlockPlaceContext m_57179932(BlockPlaceContext blockPlaceContext) {
        return blockPlaceContext;
    }

    protected boolean setBlockNbt(BlockPos blockPos, World world, @Nullable PlayerEntity playerEntity, ItemStack itemStack, BlockState blockState) {
        return setBlockNbt(world, playerEntity, blockPos, itemStack);
    }

    @Nullable
    protected BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = this.getBlock().getPlacementState(blockPlaceContext);
        return blockState != null && this.canPlace(blockPlaceContext, blockState) ? blockState : null;
    }

    private BlockState m_83920880(BlockPos blockPos, World world, ItemStack itemStack, BlockState blockState) {
        BlockState blockState2 = blockState;
        NbtCompound nbtCompound = itemStack.getNbt();
        if (nbtCompound != null) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("BlockStateTag");
            StateDefinition<Block, BlockState> stateDefinition = blockState2.getBlock().stateDefinition();

            for (String string : nbtCompound2.getKeys()) {
                Property<?> property = stateDefinition.getProperty(string);
                if (property != null) {
                    String string2 = nbtCompound2.get(string).asString();
                    blockState2 = m_23748380(blockState2, property, string2);
                }
            }
        }

        if (blockState2 != blockState) {
            world.setBlockState(blockPos, blockState2, 2);
        }

        return blockState2;
    }

    private static <T extends Comparable<T>> BlockState m_23748380(BlockState blockState, Property<T> property, String string) {
        return property.getValue(string).map(comparable -> blockState.set(property, comparable)).orElse(blockState);
    }

    protected boolean canPlace(BlockPlaceContext blockPlaceContext, BlockState blockState) {
        PlayerEntity playerEntity = blockPlaceContext.getPlayer();
        C_76113457 c_76113457 = playerEntity == null ? C_76113457.m_79502571() : C_76113457.m_90894710(playerEntity);
        return (!this.m_94463402() || blockState.canSurvive(blockPlaceContext.getWorld(), blockPlaceContext.getPos()))
            && blockPlaceContext.getWorld().canBuildIn(blockState, blockPlaceContext.getPos(), c_76113457);
    }

    protected boolean m_94463402() {
        return true;
    }

    protected boolean placeBlock(BlockPlaceContext blockPlaceContext, BlockState blockState) {
        return blockPlaceContext.getWorld().setBlockState(blockPlaceContext.getPos(), blockState, 11);
    }

    public static boolean setBlockNbt(World world, @Nullable PlayerEntity playerEntity, BlockPos blockPos, ItemStack itemStack) {
        MinecraftServer minecraftServer = world.getServer();
        if (minecraftServer == null) {
            return false;
        }

        NbtCompound nbtCompound = itemStack.getNbt("BlockEntityTag");
        if (nbtCompound != null) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity != null) {
                if (!world.isClient && blockEntity.requireOpForPlacingWithNbt() && (playerEntity == null || !playerEntity.canUseMasterBlocks())) {
                    return false;
                }

                NbtCompound nbtCompound2 = blockEntity.writeNbt(new NbtCompound());
                NbtCompound nbtCompound3 = nbtCompound2.copy();
                nbtCompound2.merge(nbtCompound);
                nbtCompound2.putInt("x", blockPos.getX());
                nbtCompound2.putInt("y", blockPos.getY());
                nbtCompound2.putInt("z", blockPos.getZ());
                if (!nbtCompound2.equals(nbtCompound3)) {
                    blockEntity.readNbt(nbtCompound2);
                    blockEntity.markDirty();
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public String getTranslationKey() {
        return this.getBlock().getTranslationKey();
    }

    @Override
    public void addToCreativeMenu(CreativeModeTab creativeModeTab, DefaultedList<ItemStack> defaultedList) {
        if (this.isInCreativeModeTab(creativeModeTab)) {
            this.getBlock().addToCreativeMenu(creativeModeTab, defaultedList);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addHoverText(ItemStack itemStack, @Nullable World world, List<Text> list, TooltipFlag tooltipFlag) {
        super.addHoverText(itemStack, world, list, tooltipFlag);
        this.getBlock().addHoverText(itemStack, world, list, tooltipFlag);
    }

    public Block getBlock() {
        return this.block;
    }

    public void register(Map<Block, Item> map, Item item) {
        map.put(this.getBlock(), item);
    }
}

