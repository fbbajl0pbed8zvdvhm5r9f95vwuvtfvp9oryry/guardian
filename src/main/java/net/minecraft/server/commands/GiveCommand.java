package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Collection;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.item.ItemInput;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public class GiveCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("give")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(
                    Commands.argument("targets", EntityArgument.players())
                        .then(
                            Commands.argument("item", ItemArgument.item())
                                .executes(
                                    commandContext -> giveItem(
                                        commandContext.getSource(),
                                        ItemArgument.getItem(commandContext, "item"),
                                        EntityArgument.getPlayers(commandContext, "targets"),
                                        1
                                    )
                                )
                                .then(
                                    Commands.argument("count", IntegerArgumentType.integer(1))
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

    private static int giveItem(CommandSourceStack source, ItemInput item, Collection<ServerPlayer> targets, int count) throws CommandSyntaxException {
        for (ServerPlayer serverPlayer : targets) {
            int i = count;

            while (i > 0) {
                int j = Math.min(item.getItem().getMaxStackSize(), i);
                i -= j;
                ItemStack itemStack = item.createItemStack(j, false);
                boolean bl = serverPlayer.inventory.add(itemStack);
                if (bl && itemStack.isEmpty()) {
                    itemStack.setCount(1);
                    ItemEntity itemEntity2 = serverPlayer.drop(itemStack, false);
                    if (itemEntity2 != null) {
                        itemEntity2.makeFakeItem();
                    }

                    serverPlayer.level
                        .playSound(
                            null,
                            serverPlayer.getX(),
                            serverPlayer.getY(),
                            serverPlayer.getZ(),
                            SoundEvents.ITEM_PICKUP,
                            SoundSource.PLAYERS,
                            0.2F,
                            ((serverPlayer.getRandom().nextFloat() - serverPlayer.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F
                        );
                    serverPlayer.inventoryMenu.broadcastChanges();
                } else {
                    ItemEntity itemEntity = serverPlayer.drop(itemStack, false);
                    if (itemEntity != null) {
                        itemEntity.setNoPickUpDelay();
                        itemEntity.setOwner(serverPlayer.getUUID());
                    }
                }
            }
        }

        if (targets.size() == 1) {
            source.sendSuccess(
                new TranslatableComponent(
                    "commands.give.success.single", count, item.createItemStack(count, false).getDisplayName(), targets.iterator().next().getDisplayName()
                ),
                true
            );
        } else {
            source.sendSuccess(
                new TranslatableComponent("commands.give.success.single", count, item.createItemStack(count, false).getDisplayName(), targets.size()), true
            );
        }

        return targets.size();
    }
}

