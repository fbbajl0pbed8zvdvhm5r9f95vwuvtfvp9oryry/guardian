package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.ItemArgument;
import net.minecraft.command.argument.ItemInput;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.TranslatableText;

public class GiveCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("give")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("targets", EntityArgument.players())
                        .then(
                            CommandManager.argument("item", ItemArgument.item())
                                .executes(
                                    commandContext -> giveItem(
                                        commandContext.getSource(),
                                        ItemArgument.getItem(commandContext, "item"),
                                        EntityArgument.getPlayers(commandContext, "targets"),
                                        1
                                    )
                                )
                                .then(
                                    CommandManager.argument("count", IntegerArgumentType.integer(0))
                                        .executes(
                                            commandContext -> giveItem(
                                                commandContext.getSource(),
                                                ItemArgument.getItem(commandContext, "item"),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                IntegerArgumentType.getInteger(commandContext, "count")
                                            )
                                        )
                                )
                        )
                )
        );
    }

    private static int giveItem(CommandSourceStack commandSourceStack, ItemInput itemInput, Collection<ServerPlayerEntity> collection, int i) throws CommandSyntaxException {
        for (ServerPlayerEntity serverPlayerEntity : collection) {
            int j = i;

            while (j > 0) {
                int k = Math.min(itemInput.getItem().getMaxStackSize(), j);
                j -= k;
                ItemStack itemStack = itemInput.createItem(k, false);
                boolean bl = serverPlayerEntity.inventory.addItem(itemStack);
                if (bl && itemStack.isEmpty()) {
                    itemStack.setSize(1);
                    ItemEntity itemEntity2 = serverPlayerEntity.dropItem(itemStack, false);
                    if (itemEntity2 != null) {
                        itemEntity2.makeFakeItem();
                    }

                    serverPlayerEntity.world
                        .playSound(
                            null,
                            serverPlayerEntity.x,
                            serverPlayerEntity.y,
                            serverPlayerEntity.z,
                            SoundEvents.ENTITY_ITEM_PICKUP,
                            SoundCategory.PLAYERS,
                            0.2F,
                            ((serverPlayerEntity.getRandom().nextFloat() - serverPlayerEntity.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F
                        );
                    serverPlayerEntity.playerMenu.updateListeners();
                } else {
                    ItemEntity itemEntity = serverPlayerEntity.dropItem(itemStack, false);
                    if (itemEntity != null) {
                        itemEntity.setNoPickUpDelay();
                        itemEntity.setOwner(serverPlayerEntity.getUuid());
                    }
                }
            }
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText(
                    "commands.give.success.single", i, itemInput.createItem(i, false).getDisplayName(), collection.iterator().next().getDisplayName()
                ),
                true
            );
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.give.success.single", i, itemInput.createItem(i, false).getDisplayName(), collection.size()), true
            );
        }

        return collection.size();
    }
}

