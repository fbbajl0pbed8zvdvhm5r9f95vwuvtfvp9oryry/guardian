package net.minecraft.world.item;

import java.util.Collection;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ChatType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;

public class DebugStickItem extends Item {
    public DebugStickItem(Item.Properties properties) {
        super(properties);
    }

    /**
     * Returns true if this item has an enchantment glint. By default, this returns <code>stack.isItemEnchanted()</code>, but other items can override it (for instance, written books always return true).
     * 
     * Note that if you override this method, you generally want to also call the super version (on {@link Item}) to get the glint for enchanted items. Of course, that is unnecessary if the overwritten version always returns true.
     */
    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        if (!level.isClientSide) {
            this.handleInteraction(player, state, level, pos, false, player.getItemInHand(InteractionHand.MAIN_HAND));
        }

        return false;
    }

    /**
     * Called when this item is used when targetting a Block
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (!level.isClientSide && player != null) {
            BlockPos blockPos = context.getClickedPos();
            this.handleInteraction(player, level.getBlockState(blockPos), level, blockPos, true, context.getItemInHand());
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void handleInteraction(Player player, BlockState blockState, LevelAccessor levelAccessor, BlockPos blockPos, boolean bl, ItemStack itemStack) {
        if (player.canUseGameMasterBlocks()) {
            Block block = blockState.getBlock();
            StateDefinition<Block, BlockState> stateDefinition = block.getStateDefinition();
            Collection<Property<?>> collection = stateDefinition.getProperties();
            String string = Registry.BLOCK.getKey(block).toString();
            if (collection.isEmpty()) {
                message(player, new TranslatableComponent(this.getDescriptionId() + ".empty", string));
            } else {
                CompoundTag compoundTag = itemStack.getOrCreateTagElement("DebugProperty");
                String string2 = compoundTag.getString(string);
                Property<?> property = stateDefinition.getProperty(string2);
                if (bl) {
                    if (property == null) {
                        property = collection.iterator().next();
                    }

                    BlockState blockState2 = cycleState(blockState, property, player.isSecondaryUseActive());
                    levelAccessor.setBlock(blockPos, blockState2, 18);
                    message(player, new TranslatableComponent(this.getDescriptionId() + ".update", property.getName(), getNameHelper(blockState2, property)));
                } else {
                    property = getRelative(collection, property, player.isSecondaryUseActive());
                    String string3 = property.getName();
                    compoundTag.putString(string, string3);
                    message(player, new TranslatableComponent(this.getDescriptionId() + ".select", string3, getNameHelper(blockState, property)));
                }
            }
        }
    }

    private static <T extends Comparable<T>> BlockState cycleState(BlockState state, Property<T> property, boolean backwards) {
        return state.setValue(property, getRelative(property.getPossibleValues(), state.getValue(property), backwards));
    }

    private static <T> T getRelative(Iterable<T> allowedValues, @Nullable T currentValue, boolean backwards) {
        return backwards ? Util.findPreviousInIterable(allowedValues, currentValue) : Util.findNextInIterable(allowedValues, currentValue);
    }

    private static void message(Player player, Component messageComponent) {
        ((ServerPlayer)player).sendMessage(messageComponent, ChatType.GAME_INFO, Util.NIL_UUID);
    }

    private static <T extends Comparable<T>> String getNameHelper(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }
}

