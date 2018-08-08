package net.minecraft.item;

import java.util.Collection;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.Property;
import net.minecraft.text.MessageType;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class DebugStickItem extends Item {
    public DebugStickItem(Item.Properties properties) {
        super(properties);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean hasEnchantmentGlint(ItemStack itemStack) {
        return true;
    }

    @Override
    public boolean canMineBlock(BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity) {
        if (!world.isClient) {
            this.handleInteraction(playerEntity, blockState, world, blockPos, false, playerEntity.getItemInHand(InteractionHand.MAIN_HAND));
        }

        return false;
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        PlayerEntity playerEntity = itemUseContext.getPlayer();
        World world = itemUseContext.getWorld();
        if (!world.isClient && playerEntity != null) {
            BlockPos blockPos = itemUseContext.getPos();
            this.handleInteraction(playerEntity, world.getBlockState(blockPos), world, blockPos, true, itemUseContext.getItem());
        }

        return InteractionResult.SUCCESS;
    }

    private void handleInteraction(
        PlayerEntity playerEntity, BlockState blockState, WorldAccess worldAccess, BlockPos blockPos, boolean bl, ItemStack itemStack
    ) {
        if (playerEntity.canUseMasterBlocks()) {
            Block block = blockState.getBlock();
            StateDefinition<Block, BlockState> stateDefinition = block.stateDefinition();
            Collection<Property<?>> collection = stateDefinition.properties();
            String string = Registry.BLOCK.getKey(block).toString();
            if (collection.isEmpty()) {
                sendMessage(playerEntity, new TranslatableText(this.getTranslationKey() + ".empty", string));
            } else {
                NbtCompound nbtCompound = itemStack.getOrCreateNbt("DebugProperty");
                String string2 = nbtCompound.getString(string);
                Property<?> property = stateDefinition.getProperty(string2);
                if (bl) {
                    if (property == null) {
                        property = collection.iterator().next();
                    }

                    BlockState blockState2 = cycleValue(blockState, property, playerEntity.isSneaking());
                    worldAccess.setBlockState(blockPos, blockState2, 18);
                    sendMessage(
                        playerEntity, new TranslatableText(this.getTranslationKey() + ".update", property.getName(), getValueName(blockState2, property))
                    );
                } else {
                    property = cycleValue(collection, property, playerEntity.isSneaking());
                    String string3 = property.getName();
                    nbtCompound.putString(string, string3);
                    sendMessage(playerEntity, new TranslatableText(this.getTranslationKey() + ".select", string3, getValueName(blockState, property)));
                }
            }
        }
    }

    private static <T extends Comparable<T>> BlockState cycleValue(BlockState blockState, Property<T> property, boolean bl) {
        return blockState.set(property, cycleValue(property.values(), blockState.get(property), bl));
    }

    private static <T> T cycleValue(Iterable<T> iterable, @Nullable T object, boolean bl) {
        return bl ? Utils.findPrevious(iterable, object) : Utils.findNext(iterable, object);
    }

    private static void sendMessage(PlayerEntity playerEntity, Text text) {
        ((ServerPlayerEntity)playerEntity).sendMessageToClient(text, MessageType.GAME_INFO);
    }

    private static <T extends Comparable<T>> String getValueName(BlockState blockState, Property<T> property) {
        return property.getName(blockState.get(property));
    }
}

