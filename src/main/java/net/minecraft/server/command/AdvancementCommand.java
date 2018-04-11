package net.minecraft.server.command;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.command.argument.IdentifierArgument;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.exception.CommandRuntimeException;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;

public class AdvancementCommand {
    private static final SuggestionProvider<CommandSourceStack> ADVANCEMENT_SUGGESTIONS = (commandContext, suggestionsBuilder) -> {
        Collection<Advancement> collection = commandContext.getSource().getServer().getAdvancements().getAll();
        List<String> list = collection.stream().map(Advancement::getId).map(Identifier::toString).collect(Collectors.toList());
        return net.minecraft.command.SuggestionProvider.suggestMatching(list, suggestionsBuilder);
    };

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("advancement")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("grant")
                        .then(
                            CommandManager.argument("targets", EntityArgument.players())
                                .then(
                                    CommandManager.literal("only")
                                        .then(
                                            CommandManager.argument("advancement", IdentifierArgument.identifier())
                                                .suggests(ADVANCEMENT_SUGGESTIONS)
                                                .executes(
                                                    commandContext -> run(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommand.Action.GRANT,
                                                        collectAdvancements(
                                                            IdentifierArgument.getAdvancement(commandContext, "advancement"), AdvancementCommand.Mode.ONLY
                                                        )
                                                    )
                                                )
                                                .then(
                                                    CommandManager.argument("criterion", StringArgumentType.word())
                                                        .suggests(
                                                            (commandContext, suggestionsBuilder) -> net.minecraft.command.SuggestionProvider.suggestMatching(
                                                                IdentifierArgument.getAdvancement(commandContext, "advancement").getCriteria().keySet(),
                                                                suggestionsBuilder
                                                            )
                                                        )
                                                        .executes(
                                                            commandContext -> runCriterion(
                                                                commandContext.getSource(),
                                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                                AdvancementCommand.Action.GRANT,
                                                                IdentifierArgument.getAdvancement(commandContext, "advancement"),
                                                                StringArgumentType.getString(commandContext, "criterion")
                                                            )
                                                        )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("from")
                                        .then(
                                            CommandManager.argument("advancement", IdentifierArgument.identifier())
                                                .suggests(ADVANCEMENT_SUGGESTIONS)
                                                .executes(
                                                    commandContext -> run(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommand.Action.GRANT,
                                                        collectAdvancements(
                                                            IdentifierArgument.getAdvancement(commandContext, "advancement"), AdvancementCommand.Mode.FROM
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("until")
                                        .then(
                                            CommandManager.argument("advancement", IdentifierArgument.identifier())
                                                .suggests(ADVANCEMENT_SUGGESTIONS)
                                                .executes(
                                                    commandContext -> run(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommand.Action.GRANT,
                                                        collectAdvancements(
                                                            IdentifierArgument.getAdvancement(commandContext, "advancement"), AdvancementCommand.Mode.UNTIL
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("through")
                                        .then(
                                            CommandManager.argument("advancement", IdentifierArgument.identifier())
                                                .suggests(ADVANCEMENT_SUGGESTIONS)
                                                .executes(
                                                    commandContext -> run(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommand.Action.GRANT,
                                                        collectAdvancements(
                                                            IdentifierArgument.getAdvancement(commandContext, "advancement"), AdvancementCommand.Mode.THROUGH
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("everything")
                                        .executes(
                                            commandContext -> run(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                AdvancementCommand.Action.GRANT,
                                                commandContext.getSource().getServer().getAdvancements().getAll()
                                            )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("revoke")
                        .then(
                            CommandManager.argument("targets", EntityArgument.players())
                                .then(
                                    CommandManager.literal("only")
                                        .then(
                                            CommandManager.argument("advancement", IdentifierArgument.identifier())
                                                .suggests(ADVANCEMENT_SUGGESTIONS)
                                                .executes(
                                                    commandContext -> run(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommand.Action.REVOKE,
                                                        collectAdvancements(
                                                            IdentifierArgument.getAdvancement(commandContext, "advancement"), AdvancementCommand.Mode.ONLY
                                                        )
                                                    )
                                                )
                                                .then(
                                                    CommandManager.argument("criterion", StringArgumentType.word())
                                                        .suggests(
                                                            (commandContext, suggestionsBuilder) -> net.minecraft.command.SuggestionProvider.suggestMatching(
                                                                IdentifierArgument.getAdvancement(commandContext, "advancement").getCriteria().keySet(),
                                                                suggestionsBuilder
                                                            )
                                                        )
                                                        .executes(
                                                            commandContext -> runCriterion(
                                                                commandContext.getSource(),
                                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                                AdvancementCommand.Action.REVOKE,
                                                                IdentifierArgument.getAdvancement(commandContext, "advancement"),
                                                                StringArgumentType.getString(commandContext, "criterion")
                                                            )
                                                        )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("from")
                                        .then(
                                            CommandManager.argument("advancement", IdentifierArgument.identifier())
                                                .suggests(ADVANCEMENT_SUGGESTIONS)
                                                .executes(
                                                    commandContext -> run(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommand.Action.REVOKE,
                                                        collectAdvancements(
                                                            IdentifierArgument.getAdvancement(commandContext, "advancement"), AdvancementCommand.Mode.FROM
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("until")
                                        .then(
                                            CommandManager.argument("advancement", IdentifierArgument.identifier())
                                                .suggests(ADVANCEMENT_SUGGESTIONS)
                                                .executes(
                                                    commandContext -> run(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommand.Action.REVOKE,
                                                        collectAdvancements(
                                                            IdentifierArgument.getAdvancement(commandContext, "advancement"), AdvancementCommand.Mode.UNTIL
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("through")
                                        .then(
                                            CommandManager.argument("advancement", IdentifierArgument.identifier())
                                                .suggests(ADVANCEMENT_SUGGESTIONS)
                                                .executes(
                                                    commandContext -> run(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommand.Action.REVOKE,
                                                        collectAdvancements(
                                                            IdentifierArgument.getAdvancement(commandContext, "advancement"), AdvancementCommand.Mode.THROUGH
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    CommandManager.literal("everything")
                                        .executes(
                                            commandContext -> run(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                AdvancementCommand.Action.REVOKE,
                                                commandContext.getSource().getServer().getAdvancements().getAll()
                                            )
                                        )
                                )
                        )
                )
        );
    }

    private static int run(
        CommandSourceStack commandSourceStack, Collection<ServerPlayerEntity> collection, AdvancementCommand.Action action, Collection<Advancement> collection2
    ) {
        int i = 0;

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            i += action.run(serverPlayerEntity, collection2);
        }

        if (i == 0) {
            if (collection2.size() == 1) {
                if (collection.size() == 1) {
                    throw new CommandRuntimeException(
                        new TranslatableText(
                            action.getTranslationKey() + ".one.to.one.failure",
                            collection2.iterator().next().getDisplayName(),
                            collection.iterator().next().getDisplayName()
                        )
                    );
                } else {
                    throw new CommandRuntimeException(
                        new TranslatableText(
                            action.getTranslationKey() + ".one.to.many.failure", collection2.iterator().next().getDisplayName(), collection.size()
                        )
                    );
                }
            } else if (collection.size() == 1) {
                throw new CommandRuntimeException(
                    new TranslatableText(action.getTranslationKey() + ".many.to.one.failure", collection2.size(), collection.iterator().next().getDisplayName())
                );
            } else {
                throw new CommandRuntimeException(
                    new TranslatableText(action.getTranslationKey() + ".many.to.many.failure", collection2.size(), collection.size())
                );
            }
        } else {
            if (collection2.size() == 1) {
                if (collection.size() == 1) {
                    commandSourceStack.sendSuccess(
                        new TranslatableText(
                            action.getTranslationKey() + ".one.to.one.success",
                            collection2.iterator().next().getDisplayName(),
                            collection.iterator().next().getDisplayName()
                        ),
                        true
                    );
                } else {
                    commandSourceStack.sendSuccess(
                        new TranslatableText(
                            action.getTranslationKey() + ".one.to.many.success", collection2.iterator().next().getDisplayName(), collection.size()
                        ),
                        true
                    );
                }
            } else if (collection.size() == 1) {
                commandSourceStack.sendSuccess(
                    new TranslatableText(action.getTranslationKey() + ".many.to.one.success", collection2.size(), collection.iterator().next().getDisplayName()),
                    true
                );
            } else {
                commandSourceStack.sendSuccess(
                    new TranslatableText(action.getTranslationKey() + ".many.to.many.success", collection2.size(), collection.size()), true
                );
            }

            return i;
        }
    }

    private static int runCriterion(
        CommandSourceStack commandSourceStack,
        Collection<ServerPlayerEntity> collection,
        AdvancementCommand.Action action,
        Advancement advancement,
        String string
    ) {
        int i = 0;
        if (!advancement.getCriteria().containsKey(string)) {
            throw new CommandRuntimeException(new TranslatableText("commands.advancement.criterionNotFound", advancement.getDisplayName(), string));
        }

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            if (action.runCriterion(serverPlayerEntity, advancement, string)) {
                i++;
            }
        }

        if (i == 0) {
            if (collection.size() == 1) {
                throw new CommandRuntimeException(
                    new TranslatableText(
                        action.getTranslationKey() + ".criterion.to.one.failure",
                        string,
                        advancement.getDisplayName(),
                        collection.iterator().next().getDisplayName()
                    )
                );
            } else {
                throw new CommandRuntimeException(
                    new TranslatableText(action.getTranslationKey() + ".criterion.to.many.failure", string, advancement.getDisplayName(), collection.size())
                );
            }
        } else {
            if (collection.size() == 1) {
                commandSourceStack.sendSuccess(
                    new TranslatableText(
                        action.getTranslationKey() + ".criterion.to.one.success",
                        string,
                        advancement.getDisplayName(),
                        collection.iterator().next().getDisplayName()
                    ),
                    true
                );
            } else {
                commandSourceStack.sendSuccess(
                    new TranslatableText(action.getTranslationKey() + ".criterion.to.many.success", string, advancement.getDisplayName(), collection.size()),
                    true
                );
            }

            return i;
        }
    }

    private static List<Advancement> collectAdvancements(Advancement advancement, AdvancementCommand.Mode mode) {
        List<Advancement> list = Lists.newArrayList();
        if (mode.parents) {
            for (Advancement advancement2 = advancement.getParent(); advancement2 != null; advancement2 = advancement2.getParent()) {
                list.add(advancement2);
            }
        }

        list.add(advancement);
        if (mode.children) {
            collectAdvancements(advancement, list);
        }

        return list;
    }

    private static void collectAdvancements(Advancement advancement, List<Advancement> list) {
        for (Advancement advancement2 : advancement.getChildren()) {
            list.add(advancement2);
            collectAdvancements(advancement2, list);
        }
    }

    enum Action {
        GRANT("grant") {
            @Override
            protected boolean run(ServerPlayerEntity serverPlayerEntity, Advancement advancement) {
                AdvancementProgress advancementProgress = serverPlayerEntity.getAdvancements().getProgress(advancement);
                if (advancementProgress.isComplete()) {
                    return false;
                }

                for (String string : advancementProgress.getIncompleteCriteria()) {
                    serverPlayerEntity.getAdvancements().award(advancement, string);
                }

                return true;
            }

            @Override
            protected boolean runCriterion(ServerPlayerEntity serverPlayerEntity, Advancement advancement, String string) {
                return serverPlayerEntity.getAdvancements().award(advancement, string);
            }
        },
        REVOKE("revoke") {
            @Override
            protected boolean run(ServerPlayerEntity serverPlayerEntity, Advancement advancement) {
                AdvancementProgress advancementProgress = serverPlayerEntity.getAdvancements().getProgress(advancement);
                if (!advancementProgress.hasProgress()) {
                    return false;
                }

                for (String string : advancementProgress.getCompleteCriteria()) {
                    serverPlayerEntity.getAdvancements().revoke(advancement, string);
                }

                return true;
            }

            @Override
            protected boolean runCriterion(ServerPlayerEntity serverPlayerEntity, Advancement advancement, String string) {
                return serverPlayerEntity.getAdvancements().revoke(advancement, string);
            }
        };

        private final String translationKey;

        Action(String string) {
            this.translationKey = "commands.advancement." + string;
        }

        public int run(ServerPlayerEntity serverPlayerEntity, Iterable<Advancement> iterable) {
            int i = 0;

            for (Advancement advancement : iterable) {
                if (this.run(serverPlayerEntity, advancement)) {
                    i++;
                }
            }

            return i;
        }

        protected abstract boolean run(ServerPlayerEntity serverPlayerEntity, Advancement advancement);

        protected abstract boolean runCriterion(ServerPlayerEntity serverPlayerEntity, Advancement advancement, String string);

        protected String getTranslationKey() {
            return this.translationKey;
        }
    }

    enum Mode {
        ONLY(false, false),
        THROUGH(true, true),
        FROM(false, true),
        UNTIL(true, false),
        EVERYTHING(true, true);

        private final boolean parents;
        private final boolean children;

        Mode(boolean bl, boolean bl2) {
            this.parents = bl;
            this.children = bl2;
        }
    }
}

