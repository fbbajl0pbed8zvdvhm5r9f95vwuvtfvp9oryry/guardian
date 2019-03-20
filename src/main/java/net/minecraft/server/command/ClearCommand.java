package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import java.util.Collection;
import java.util.Collections;
import java.util.function.Predicate;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.ItemPredicateArgument;
import net.minecraft.item.ItemStack;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;

public class ClearCommand {
    private static final DynamicCommandExceptionType EXCEPTION_SINGLE = new DynamicCommandExceptionType(
        object -> new TranslatableText("clear.failed.single", object)
    );
    private static final DynamicCommandExceptionType EXCEPTION_MULTIPLE = new DynamicCommandExceptionType(
        object -> new TranslatableText("clear.failed.multiple", object)
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("clear")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .executes(
                    commandContext -> clear(
                        commandContext.getSource(), Collections.singleton(commandContext.getSource().getPlayerOrThrow()), itemStack -> true, -1
                    )
                )
                .then(
                    CommandManager.argument("targets", EntityArgument.players())
                        .executes(
                            commandContext -> clear(commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), itemStack -> true, -1)
                        )
                        .then(
                            CommandManager.argument("item", ItemPredicateArgument.itemPredicate())
                                .executes(
                                    commandContext -> clear(
                                        commandContext.getSource(),
                                        EntityArgument.getPlayers(commandContext, "targets"),
                                        ItemPredicateArgument.getItemPredicate(commandContext, "item"),
                                        -1
                                    )
                                )
                                .then(
                                    CommandManager.argument("maxCount", IntegerArgumentType.integer(0))
                                        .executes(
                                            commandContext -> clear(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                ItemPredicateArgument.getItemPredicate(commandContext, "item"),
                                                IntegerArgumentType.getInteger(commandContext, "maxCount")
                                            )
                                        )
                                )
                        )
                )
        );
    }

    private static int clear(CommandSourceStack commandSourceStack, Collection<ServerPlayerEntity> collection, Predicate<ItemStack> predicate, int i) throws CommandSyntaxException {
        int j = 0;

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            j += serverPlayerEntity.inventory.removeAll(predicate, i);
            serverPlayerEntity.menu.updateListeners();
            serverPlayerEntity.use();
        }

        if (j == 0) {
            if (collection.size() == 1) {
                throw EXCEPTION_SINGLE.create(collection.iterator().next().getName().getFormattedString());
            } else {
                throw EXCEPTION_MULTIPLE.create(collection.size());
            }
        } else {
            if (i == 0) {
                if (collection.size() == 1) {
                    commandSourceStack.sendSuccess(new TranslatableText("commands.clear.test.single", j, collection.iterator().next().getDisplayName()), true);
                } else {
                    commandSourceStack.sendSuccess(new TranslatableText("commands.clear.test.multiple", j, collection.size()), true);
                }
            } else if (collection.size() == 1) {
                commandSourceStack.sendSuccess(new TranslatableText("commands.clear.success.single", j, collection.iterator().next().getDisplayName()), true);
            } else {
                commandSourceStack.sendSuccess(new TranslatableText("commands.clear.success.multiple", j, collection.size()), true);
            }

            return j;
        }
    }
}

