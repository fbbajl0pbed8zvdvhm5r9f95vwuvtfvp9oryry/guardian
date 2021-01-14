package net.minecraft.server.commands;

import com.google.common.collect.Lists;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import java.util.Collection;
import java.util.List;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.commands.CommandRuntimeException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerPlayer;

public class AdvancementCommands {
    private static final SuggestionProvider<CommandSourceStack> SUGGEST_ADVANCEMENTS = (commandContext, suggestionsBuilder) -> {
        Collection<Advancement> collection = commandContext.getSource().getServer().getAdvancements().getAllAdvancements();
        return SharedSuggestionProvider.suggestResource(collection.stream().map(Advancement::getId), suggestionsBuilder);
    };

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("advancement")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(
                    Commands.literal("grant")
                        .then(
                            Commands.argument("targets", EntityArgument.players())
                                .then(
                                    Commands.literal("only")
                                        .then(
                                            Commands.argument("advancement", ResourceLocationArgument.id())
                                                .suggests(SUGGEST_ADVANCEMENTS)
                                                .executes(
                                                    commandContext -> perform(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommands.Action.GRANT,
                                                        getAdvancements(
                                                            ResourceLocationArgument.getAdvancement(commandContext, "advancement"),
                                                            AdvancementCommands.Mode.ONLY
                                                        )
                                                    )
                                                )
                                                .then(
                                                    Commands.argument("criterion", StringArgumentType.greedyString())
                                                        .suggests(
                                                            (commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(
                                                                ResourceLocationArgument.getAdvancement(commandContext, "advancement").getCriteria().keySet(),
                                                                suggestionsBuilder
                                                            )
                                                        )
                                                        .executes(
                                                            commandContext -> performCriterion(
                                                                commandContext.getSource(),
                                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                                AdvancementCommands.Action.GRANT,
                                                                ResourceLocationArgument.getAdvancement(commandContext, "advancement"),
                                                                StringArgumentType.getString(commandContext, "criterion")
                                                            )
                                                        )
                                                )
                                        )
                                )
                                .then(
                                    Commands.literal("from")
                                        .then(
                                            Commands.argument("advancement", ResourceLocationArgument.id())
                                                .suggests(SUGGEST_ADVANCEMENTS)
                                                .executes(
                                                    commandContext -> perform(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommands.Action.GRANT,
                                                        getAdvancements(
                                                            ResourceLocationArgument.getAdvancement(commandContext, "advancement"),
                                                            AdvancementCommands.Mode.FROM
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    Commands.literal("until")
                                        .then(
                                            Commands.argument("advancement", ResourceLocationArgument.id())
                                                .suggests(SUGGEST_ADVANCEMENTS)
                                                .executes(
                                                    commandContext -> perform(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommands.Action.GRANT,
                                                        getAdvancements(
                                                            ResourceLocationArgument.getAdvancement(commandContext, "advancement"),
                                                            AdvancementCommands.Mode.UNTIL
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    Commands.literal("through")
                                        .then(
                                            Commands.argument("advancement", ResourceLocationArgument.id())
                                                .suggests(SUGGEST_ADVANCEMENTS)
                                                .executes(
                                                    commandContext -> perform(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommands.Action.GRANT,
                                                        getAdvancements(
                                                            ResourceLocationArgument.getAdvancement(commandContext, "advancement"),
                                                            AdvancementCommands.Mode.THROUGH
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    Commands.literal("everything")
                                        .executes(
                                            commandContext -> perform(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                AdvancementCommands.Action.GRANT,
                                                commandContext.getSource().getServer().getAdvancements().getAllAdvancements()
                                            )
                                        )
                                )
                        )
                )
                .then(
                    Commands.literal("revoke")
                        .then(
                            Commands.argument("targets", EntityArgument.players())
                                .then(
                                    Commands.literal("only")
                                        .then(
                                            Commands.argument("advancement", ResourceLocationArgument.id())
                                                .suggests(SUGGEST_ADVANCEMENTS)
                                                .executes(
                                                    commandContext -> perform(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommands.Action.REVOKE,
                                                        getAdvancements(
                                                            ResourceLocationArgument.getAdvancement(commandContext, "advancement"),
                                                            AdvancementCommands.Mode.ONLY
                                                        )
                                                    )
                                                )
                                                .then(
                                                    Commands.argument("criterion", StringArgumentType.greedyString())
                                                        .suggests(
                                                            (commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(
                                                                ResourceLocationArgument.getAdvancement(commandContext, "advancement").getCriteria().keySet(),
                                                                suggestionsBuilder
                                                            )
                                                        )
                                                        .executes(
                                                            commandContext -> performCriterion(
                                                                commandContext.getSource(),
                                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                                AdvancementCommands.Action.REVOKE,
                                                                ResourceLocationArgument.getAdvancement(commandContext, "advancement"),
                                                                StringArgumentType.getString(commandContext, "criterion")
                                                            )
                                                        )
                                                )
                                        )
                                )
                                .then(
                                    Commands.literal("from")
                                        .then(
                                            Commands.argument("advancement", ResourceLocationArgument.id())
                                                .suggests(SUGGEST_ADVANCEMENTS)
                                                .executes(
                                                    commandContext -> perform(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommands.Action.REVOKE,
                                                        getAdvancements(
                                                            ResourceLocationArgument.getAdvancement(commandContext, "advancement"),
                                                            AdvancementCommands.Mode.FROM
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    Commands.literal("until")
                                        .then(
                                            Commands.argument("advancement", ResourceLocationArgument.id())
                                                .suggests(SUGGEST_ADVANCEMENTS)
                                                .executes(
                                                    commandContext -> perform(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommands.Action.REVOKE,
                                                        getAdvancements(
                                                            ResourceLocationArgument.getAdvancement(commandContext, "advancement"),
                                                            AdvancementCommands.Mode.UNTIL
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    Commands.literal("through")
                                        .then(
                                            Commands.argument("advancement", ResourceLocationArgument.id())
                                                .suggests(SUGGEST_ADVANCEMENTS)
                                                .executes(
                                                    commandContext -> perform(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        AdvancementCommands.Action.REVOKE,
                                                        getAdvancements(
                                                            ResourceLocationArgument.getAdvancement(commandContext, "advancement"),
                                                            AdvancementCommands.Mode.THROUGH
                                                        )
                                                    )
                                                )
                                        )
                                )
                                .then(
                                    Commands.literal("everything")
                                        .executes(
                                            commandContext -> perform(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                AdvancementCommands.Action.REVOKE,
                                                commandContext.getSource().getServer().getAdvancements().getAllAdvancements()
                                            )
                                        )
                                )
                        )
                )
        );
    }

    /**
     * Performs the given action on each advancement in the list, for each player.
     * 
     * @return The number of affected advancements across all players.
     */
    private static int perform(
        CommandSourceStack source, Collection<ServerPlayer> targets, AdvancementCommands.Action action, Collection<Advancement> advancements
    ) {
        int i = 0;

        for (ServerPlayer serverPlayer : targets) {
            i += action.perform(serverPlayer, advancements);
        }

        if (i == 0) {
            if (advancements.size() == 1) {
                if (targets.size() == 1) {
                    throw new CommandRuntimeException(
                        new TranslatableComponent(
                            action.getKey() + ".one.to.one.failure",
                            advancements.iterator().next().getChatComponent(),
                            targets.iterator().next().getDisplayName()
                        )
                    );
                } else {
                    throw new CommandRuntimeException(
                        new TranslatableComponent(action.getKey() + ".one.to.many.failure", advancements.iterator().next().getChatComponent(), targets.size())
                    );
                }
            } else if (targets.size() == 1) {
                throw new CommandRuntimeException(
                    new TranslatableComponent(action.getKey() + ".many.to.one.failure", advancements.size(), targets.iterator().next().getDisplayName())
                );
            } else {
                throw new CommandRuntimeException(new TranslatableComponent(action.getKey() + ".many.to.many.failure", advancements.size(), targets.size()));
            }
        } else {
            if (advancements.size() == 1) {
                if (targets.size() == 1) {
                    source.sendSuccess(
                        new TranslatableComponent(
                            action.getKey() + ".one.to.one.success",
                            advancements.iterator().next().getChatComponent(),
                            targets.iterator().next().getDisplayName()
                        ),
                        true
                    );
                } else {
                    source.sendSuccess(
                        new TranslatableComponent(action.getKey() + ".one.to.many.success", advancements.iterator().next().getChatComponent(), targets.size()),
                        true
                    );
                }
            } else if (targets.size() == 1) {
                source.sendSuccess(
                    new TranslatableComponent(action.getKey() + ".many.to.one.success", advancements.size(), targets.iterator().next().getDisplayName()), true
                );
            } else {
                source.sendSuccess(new TranslatableComponent(action.getKey() + ".many.to.many.success", advancements.size(), targets.size()), true);
            }

            return i;
        }
    }

    /**
     * Updates a single criterion based on the given action.
     * 
     * @return The number of affected criteria across all players.
     */
    private static int performCriterion(
        CommandSourceStack source, Collection<ServerPlayer> targets, AdvancementCommands.Action action, Advancement advancement, String criterionName
    ) {
        int i = 0;
        if (!advancement.getCriteria().containsKey(criterionName)) {
            throw new CommandRuntimeException(
                new TranslatableComponent("commands.advancement.criterionNotFound", advancement.getChatComponent(), criterionName)
            );
        }

        for (ServerPlayer serverPlayer : targets) {
            if (action.performCriterion(serverPlayer, advancement, criterionName)) {
                i++;
            }
        }

        if (i == 0) {
            if (targets.size() == 1) {
                throw new CommandRuntimeException(
                    new TranslatableComponent(
                        action.getKey() + ".criterion.to.one.failure",
                        criterionName,
                        advancement.getChatComponent(),
                        targets.iterator().next().getDisplayName()
                    )
                );
            } else {
                throw new CommandRuntimeException(
                    new TranslatableComponent(action.getKey() + ".criterion.to.many.failure", criterionName, advancement.getChatComponent(), targets.size())
                );
            }
        } else {
            if (targets.size() == 1) {
                source.sendSuccess(
                    new TranslatableComponent(
                        action.getKey() + ".criterion.to.one.success",
                        criterionName,
                        advancement.getChatComponent(),
                        targets.iterator().next().getDisplayName()
                    ),
                    true
                );
            } else {
                source.sendSuccess(
                    new TranslatableComponent(action.getKey() + ".criterion.to.many.success", criterionName, advancement.getChatComponent(), targets.size()),
                    true
                );
            }

            return i;
        }
    }

    /**
     * Gets all advancements that match the given mode.
     */
    private static List<Advancement> getAdvancements(Advancement advancement, AdvancementCommands.Mode mode) {
        List<Advancement> list = Lists.newArrayList();
        if (mode.parents) {
            for (Advancement advancement2 = advancement.getParent(); advancement2 != null; advancement2 = advancement2.getParent()) {
                list.add(advancement2);
            }
        }

        list.add(advancement);
        if (mode.children) {
            addChildren(advancement, list);
        }

        return list;
    }

    /**
     * Recursively adds all children of the given advancement to the given list. Does not add the advancement itself to the list.
     */
    private static void addChildren(Advancement advancement, List<Advancement> list) {
        for (Advancement advancement2 : advancement.getChildren()) {
            list.add(advancement2);
            addChildren(advancement2, list);
        }
    }

    enum Action {
        GRANT("grant") {
            /**
             * Applies this action to the given advancement.
             * 
             * @return True if the player was affected.
             */
            @Override
            protected boolean perform(ServerPlayer player, Advancement advancement) {
                AdvancementProgress advancementProgress = player.getAdvancements().getOrStartProgress(advancement);
                if (advancementProgress.isDone()) {
                    return false;
                }

                for (String string : advancementProgress.getRemainingCriteria()) {
                    player.getAdvancements().award(advancement, string);
                }

                return true;
            }

            /**
             * Applies this action to the given criterion.
             * 
             * @return True if the player was affected.
             */
            @Override
            protected boolean performCriterion(ServerPlayer player, Advancement advancement, String criterionName) {
                return player.getAdvancements().award(advancement, criterionName);
            }
        },
        REVOKE("revoke") {
            /**
             * Applies this action to the given advancement.
             * 
             * @return True if the player was affected.
             */
            @Override
            protected boolean perform(ServerPlayer player, Advancement advancement) {
                AdvancementProgress advancementProgress = player.getAdvancements().getOrStartProgress(advancement);
                if (!advancementProgress.hasProgress()) {
                    return false;
                }

                for (String string : advancementProgress.getCompletedCriteria()) {
                    player.getAdvancements().revoke(advancement, string);
                }

                return true;
            }

            /**
             * Applies this action to the given criterion.
             * 
             * @return True if the player was affected.
             */
            @Override
            protected boolean performCriterion(ServerPlayer player, Advancement advancement, String criterionName) {
                return player.getAdvancements().revoke(advancement, criterionName);
            }
        };

        private final String key;

        Action(String string) {
            this.key = "commands.advancement." + string;
        }

        /**
         * Applies this action to all of the given advancements.
         * 
         * @return The number of players affected.
         */
        public int perform(ServerPlayer player, Iterable<Advancement> advancements) {
            int i = 0;

            for (Advancement advancement : advancements) {
                if (this.perform(player, advancement)) {
                    i++;
                }
            }

            return i;
        }

        /**
         * Applies this action to the given advancement.
         * 
         * @return True if the player was affected.
         */
        protected abstract boolean perform(ServerPlayer player, Advancement advancement);

        /**
         * Applies this action to the given criterion.
         * 
         * @return True if the player was affected.
         */
        protected abstract boolean performCriterion(ServerPlayer player, Advancement advancement, String criterionName);

        protected String getKey() {
            return this.key;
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

