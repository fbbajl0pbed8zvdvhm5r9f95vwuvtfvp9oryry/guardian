package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.command.SuggestionProviders;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.IdentifierArgument;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;

public class RecipeCommand {
    private static final SimpleCommandExceptionType COULD_NOT_GIVE_EXCEPTION = new SimpleCommandExceptionType(
        "commands.recipe.give.failed", "No new recipes were learnt"
    );
    private static final SimpleCommandExceptionType COULD_NOT_TAKE_EXCEPTION = new SimpleCommandExceptionType(
        "commands.recipe.take.failed", "No recipes could be forgotten"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("recipe")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("give")
                        .then(
                            CommandManager.argument("targets", EntityArgument.players())
                                .then(
                                    CommandManager.argument("recipe", IdentifierArgument.identifier())
                                        .suggests(SuggestionProviders.ALL_RECIPES)
                                        .executes(
                                            commandContext -> give(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                Collections.singleton(IdentifierArgument.getRecipe(commandContext, "recipe"))
                                            )
                                        )
                                )
                                .then(
                                    CommandManager.literal("*")
                                        .executes(
                                            commandContext -> give(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                Lists.newArrayList(CraftingManager.REGISTRY)
                                            )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("take")
                        .then(
                            CommandManager.argument("targets", EntityArgument.players())
                                .then(
                                    CommandManager.argument("recipe", IdentifierArgument.identifier())
                                        .suggests(SuggestionProviders.ALL_RECIPES)
                                        .executes(
                                            commandContext -> take(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                Collections.singleton(IdentifierArgument.getRecipe(commandContext, "recipe"))
                                            )
                                        )
                                )
                                .then(
                                    CommandManager.literal("*")
                                        .executes(
                                            commandContext -> take(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                Lists.newArrayList(CraftingManager.REGISTRY)
                                            )
                                        )
                                )
                        )
                )
        );
    }

    private static int give(CommandSourceStack commandSourceStack, Collection<ServerPlayerEntity> collection, Collection<Recipe> collection2) throws CommandSyntaxException {
        int i = 0;

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            i += serverPlayerEntity.unlockRecipes(collection2);
        }

        if (i == 0) {
            throw COULD_NOT_GIVE_EXCEPTION.create();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.recipe.give.success.single", collection2.size(), collection.iterator().next().getDisplayName()), true
            );
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.recipe.give.success.multiple", collection2.size(), collection.size()), true);
        }

        return i;
    }

    private static int take(CommandSourceStack commandSourceStack, Collection<ServerPlayerEntity> collection, Collection<Recipe> collection2) throws CommandSyntaxException {
        int i = 0;

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            i += serverPlayerEntity.lockRecipes(collection2);
        }

        if (i == 0) {
            throw COULD_NOT_TAKE_EXCEPTION.create();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.recipe.take.success.single", collection2.size(), collection.iterator().next().getDisplayName()), true
            );
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.recipe.take.success.multiple", collection2.size(), collection.size()), true);
        }

        return i;
    }
}

