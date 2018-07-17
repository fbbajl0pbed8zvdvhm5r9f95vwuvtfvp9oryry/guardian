package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.List;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.command.argument.BlockPosArgument;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.ItemArgument;
import net.minecraft.command.argument.SlotArgument;
import net.minecraft.entity.Entity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class ReplaceItemCommand {
    private static final SimpleCommandExceptionType BLOCK_IS_NOT_INVENTORY_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.replaceitem.block.failed")
    );
    private static final DynamicCommandExceptionType SLOT_IS_NOT_APPLICABLE_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.replaceitem.slot.inapplicable", object)
    );
    private static final Dynamic2CommandExceptionType ENTITY_SLOT_FAILED_EXCEPTION = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("commands.replaceitem.entity.failed", object, object2)
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("replaceitem")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("block")
                        .then(
                            CommandManager.argument("pos", BlockPosArgument.blockPos())
                                .then(
                                    CommandManager.argument("slot", SlotArgument.slot())
                                        .then(
                                            CommandManager.argument("item", ItemArgument.item())
                                                .executes(
                                                    commandContext -> replaceInBlock(
                                                        commandContext.getSource(),
                                                        BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                        SlotArgument.getSlot(commandContext, "slot"),
                                                        ItemArgument.getItem(commandContext, "item").createItem(1, false)
                                                    )
                                                )
                                                .then(
                                                    CommandManager.argument("count", IntegerArgumentType.integer(1, 64))
                                                        .executes(
                                                            commandContext -> replaceInBlock(
                                                                commandContext.getSource(),
                                                                BlockPosArgument.getLoadedBlockPos(commandContext, "pos"),
                                                                SlotArgument.getSlot(commandContext, "slot"),
                                                                ItemArgument.getItem(commandContext, "item")
                                                                    .createItem(IntegerArgumentType.getInteger(commandContext, "count"), true)
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("entity")
                        .then(
                            CommandManager.argument("targets", EntityArgument.entities())
                                .then(
                                    CommandManager.argument("slot", SlotArgument.slot())
                                        .then(
                                            CommandManager.argument("item", ItemArgument.item())
                                                .executes(
                                                    commandContext -> replaceInEntity(
                                                        commandContext.getSource(),
                                                        EntityArgument.getEntities(commandContext, "targets"),
                                                        SlotArgument.getSlot(commandContext, "slot"),
                                                        ItemArgument.getItem(commandContext, "item").createItem(1, false)
                                                    )
                                                )
                                                .then(
                                                    CommandManager.argument("count", IntegerArgumentType.integer(1, 64))
                                                        .executes(
                                                            commandContext -> replaceInEntity(
                                                                commandContext.getSource(),
                                                                EntityArgument.getEntities(commandContext, "targets"),
                                                                SlotArgument.getSlot(commandContext, "slot"),
                                                                ItemArgument.getItem(commandContext, "item")
                                                                    .createItem(IntegerArgumentType.getInteger(commandContext, "count"), true)
                                                            )
                                                        )
                                                )
                                        )
                                )
                        )
                )
        );
    }

    private static int replaceInBlock(CommandSourceStack commandSourceStack, BlockPos blockPos, int i, ItemStack itemStack) throws CommandSyntaxException {
        BlockEntity blockEntity = commandSourceStack.getWorld().getBlockEntity(blockPos);
        if (!(blockEntity instanceof Inventory)) {
            throw BLOCK_IS_NOT_INVENTORY_EXCEPTION.create();
        } else {
            Inventory inventory = (Inventory)blockEntity;
            if (i >= 0 && i < inventory.getSize()) {
                inventory.setItem(i, itemStack);
                commandSourceStack.sendSuccess(
                    new TranslatableText("commands.replaceitem.block.success", blockPos.getX(), blockPos.getY(), blockPos.getZ(), itemStack.getDisplayName()),
                    true
                );
                return 1;
            } else {
                throw SLOT_IS_NOT_APPLICABLE_EXCEPTION.create(i);
            }
        }
    }

    private static int replaceInEntity(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection, int i, ItemStack itemStack) throws CommandSyntaxException {
        List<Entity> list = Lists.newArrayListWithCapacity(collection.size());

        for (Entity entity : collection) {
            if (entity instanceof ServerPlayerEntity) {
                ((ServerPlayerEntity)entity).playerMenu.updateListeners();
            }

            if (entity.replaceItem(i, itemStack.copy())) {
                list.add(entity);
                if (entity instanceof ServerPlayerEntity) {
                    ((ServerPlayerEntity)entity).playerMenu.updateListeners();
                }
            }
        }

        if (list.isEmpty()) {
            throw ENTITY_SLOT_FAILED_EXCEPTION.create(itemStack.getDisplayName(), i);
        }

        if (list.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.replaceitem.entity.success.single", list.iterator().next().getDisplayName(), itemStack.getDisplayName()), true
            );
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.replaceitem.entity.success.multiple", list.size(), itemStack.getDisplayName()), true);
        }

        return list.size();
    }
}

