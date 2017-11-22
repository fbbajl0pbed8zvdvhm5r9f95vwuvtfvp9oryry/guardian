package net.minecraft.server.command;

import com.google.common.collect.Sets;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TextUtils;
import net.minecraft.text.TranslatableText;

public class TagCommand {
    private static final SimpleCommandExceptionType COULD_NOT_ADD_TAG_EXCEPTION = new SimpleCommandExceptionType(
        "commands.tag.add.failed", "Target either already has the tag or has too many tags"
    );
    private static final SimpleCommandExceptionType COULD_NOT_REMOVE_TAG_EXCEPTION = new SimpleCommandExceptionType(
        "commands.tag.remove.failed", "Target does not have this tag"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("tag")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.argument("targets", EntityArgument.entities())
                        .then(
                            CommandManager.literal("add")
                                .then(
                                    CommandManager.argument("name", StringArgumentType.word())
                                        .executes(
                                            commandContext -> addTag(
                                                commandContext.getSource(),
                                                EntityArgument.getEntities(commandContext, "targets"),
                                                StringArgumentType.getString(commandContext, "name")
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("remove")
                                .then(
                                    CommandManager.argument("name", StringArgumentType.word())
                                        .suggests(
                                            (commandContext, suggestionsBuilder) -> SuggestionProvider.suggestMatching(
                                                getTags(EntityArgument.getEntities(commandContext, "targets")), suggestionsBuilder
                                            )
                                        )
                                        .executes(
                                            commandContext -> removeTag(
                                                commandContext.getSource(),
                                                EntityArgument.getEntities(commandContext, "targets"),
                                                StringArgumentType.getString(commandContext, "name")
                                            )
                                        )
                                )
                        )
                        .then(
                            CommandManager.literal("list")
                                .executes(commandContext -> listTags(commandContext.getSource(), EntityArgument.getEntities(commandContext, "targets")))
                        )
                )
        );
    }

    private static Collection<String> getTags(Collection<? extends Entity> collection) {
        Set<String> set = Sets.newHashSet();

        for (Entity entity : collection) {
            set.addAll(entity.getCommandTags());
        }

        return set;
    }

    private static int addTag(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection, String string) throws CommandSyntaxException {
        int i = 0;

        for (Entity entity : collection) {
            if (entity.addCommandTag(string)) {
                i++;
            }
        }

        if (i == 0) {
            throw COULD_NOT_ADD_TAG_EXCEPTION.create();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.tag.add.success.single", string, collection.iterator().next().getDisplayName()), true);
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.tag.add.success.multiple", string, collection.size()), true);
        }

        return i;
    }

    private static int removeTag(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection, String string) throws CommandSyntaxException {
        int i = 0;

        for (Entity entity : collection) {
            if (entity.removeScoreboardTag(string)) {
                i++;
            }
        }

        if (i == 0) {
            throw COULD_NOT_REMOVE_TAG_EXCEPTION.create();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.tag.remove.success.single", string, collection.iterator().next().getDisplayName()), true
            );
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.tag.remove.success.multiple", string, collection.size()), true);
        }

        return i;
    }

    private static int listTags(CommandSourceStack commandSourceStack, Collection<? extends Entity> collection) {
        Set<String> set = new HashSet<>();

        for (Entity entity : collection) {
            set.addAll(entity.getCommandTags());
        }

        if (collection.size() == 1) {
            Entity entity2 = collection.iterator().next();
            if (set.isEmpty()) {
                commandSourceStack.sendSuccess(new TranslatableText("commands.tag.list.single.empty", entity2.getDisplayName()), false);
            } else {
                commandSourceStack.sendSuccess(
                    new TranslatableText("commands.tag.list.single.success", entity2.getDisplayName(), set.size(), TextUtils.formatList(set)), false
                );
            }
        } else if (set.isEmpty()) {
            commandSourceStack.sendSuccess(new TranslatableText("commands.tag.list.multiple.empty", collection.size()), false);
        } else {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.tag.list.multiple.success", collection.size(), set.size(), TextUtils.formatList(set)), false
            );
        }

        return set.size();
    }
}

