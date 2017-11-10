package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;
import net.minecraft.command.argument.EntityArgument;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;

public class ExperienceCommand {
    private static final SimpleCommandExceptionType INVALID_AMOUNT_EXCEPTION = new SimpleCommandExceptionType(
        "commands.experience.set.points.invalid", "Cannot set experience points above the maximum points for the players current level"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralCommandNode<CommandSourceStack> literalCommandNode = commandDispatcher.register(
            CommandManager.literal("experience")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("add")
                        .then(
                            CommandManager.argument("targets", EntityArgument.players())
                                .then(
                                    CommandManager.argument("amount", IntegerArgumentType.integer())
                                        .executes(
                                            commandContext -> add(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                IntegerArgumentType.getInteger(commandContext, "amount"),
                                                ExperienceCommand.Type.POINTS
                                            )
                                        )
                                        .then(
                                            CommandManager.literal("points")
                                                .executes(
                                                    commandContext -> add(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        IntegerArgumentType.getInteger(commandContext, "amount"),
                                                        ExperienceCommand.Type.POINTS
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("levels")
                                                .executes(
                                                    commandContext -> add(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        IntegerArgumentType.getInteger(commandContext, "amount"),
                                                        ExperienceCommand.Type.LEVELS
                                                    )
                                                )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("set")
                        .then(
                            CommandManager.argument("targets", EntityArgument.players())
                                .then(
                                    CommandManager.argument("amount", IntegerArgumentType.integer(0))
                                        .executes(
                                            commandContext -> set(
                                                commandContext.getSource(),
                                                EntityArgument.getPlayers(commandContext, "targets"),
                                                IntegerArgumentType.getInteger(commandContext, "amount"),
                                                ExperienceCommand.Type.POINTS
                                            )
                                        )
                                        .then(
                                            CommandManager.literal("points")
                                                .executes(
                                                    commandContext -> set(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        IntegerArgumentType.getInteger(commandContext, "amount"),
                                                        ExperienceCommand.Type.POINTS
                                                    )
                                                )
                                        )
                                        .then(
                                            CommandManager.literal("levels")
                                                .executes(
                                                    commandContext -> set(
                                                        commandContext.getSource(),
                                                        EntityArgument.getPlayers(commandContext, "targets"),
                                                        IntegerArgumentType.getInteger(commandContext, "amount"),
                                                        ExperienceCommand.Type.LEVELS
                                                    )
                                                )
                                        )
                                )
                        )
                )
                .then(
                    CommandManager.literal("query")
                        .then(
                            CommandManager.argument("targets", EntityArgument.player())
                                .then(
                                    CommandManager.literal("points")
                                        .executes(
                                            commandContext -> query(
                                                commandContext.getSource(), EntityArgument.getPlayer(commandContext, "targets"), ExperienceCommand.Type.POINTS
                                            )
                                        )
                                )
                                .then(
                                    CommandManager.literal("levels")
                                        .executes(
                                            commandContext -> query(
                                                commandContext.getSource(), EntityArgument.getPlayer(commandContext, "targets"), ExperienceCommand.Type.LEVELS
                                            )
                                        )
                                )
                        )
                )
        );
        commandDispatcher.register(
            CommandManager.literal("xp").requires(commandSourceStack -> commandSourceStack.hasPermissions(2)).redirect(literalCommandNode)
        );
    }

    private static int query(CommandSourceStack commandSourceStack, ServerPlayerEntity serverPlayerEntity, ExperienceCommand.Type type) {
        int i = type.query.applyAsInt(serverPlayerEntity);
        commandSourceStack.sendSuccess(new TranslatableText("commands.experience.query." + type.key, serverPlayerEntity.getDisplayName(), i), false);
        return i;
    }

    private static int add(CommandSourceStack commandSourceStack, Collection<? extends ServerPlayerEntity> collection, int i, ExperienceCommand.Type type) {
        for (ServerPlayerEntity serverPlayerEntity : collection) {
            type.add.accept(serverPlayerEntity, i);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.experience.add." + type.key + ".success.single", i, collection.iterator().next().getDisplayName()), true
            );
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.experience.add." + type.key + ".success.multiple", i, collection.size()), true);
        }

        return collection.size();
    }

    private static int set(CommandSourceStack commandSourceStack, Collection<? extends ServerPlayerEntity> collection, int i, ExperienceCommand.Type type) throws CommandSyntaxException {
        int j = 0;

        for (ServerPlayerEntity serverPlayerEntity : collection) {
            if (type.set.test(serverPlayerEntity, i)) {
                j++;
            }
        }

        if (j == 0) {
            throw INVALID_AMOUNT_EXCEPTION.create();
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(
                new TranslatableText("commands.experience.set." + type.key + ".success.single", i, collection.iterator().next().getDisplayName()), true
            );
        } else {
            commandSourceStack.sendSuccess(new TranslatableText("commands.experience.set." + type.key + ".success.multiple", i, collection.size()), true);
        }

        return collection.size();
    }

    enum Type {
        POINTS("points", PlayerEntity::increaseXp, (serverPlayerEntity, integer) -> {
            if (integer >= serverPlayerEntity.getNextLevelExperience()) {
                return false;
            }

            serverPlayerEntity.setExperiencePoints(integer);
            return true;
        }, serverPlayerEntity -> MathHelper.floor(serverPlayerEntity.xpProgress * serverPlayerEntity.getNextLevelExperience())),
        LEVELS("levels", ServerPlayerEntity::addXp, (serverPlayerEntity, integer) -> {
            serverPlayerEntity.setExperienceLevel(integer);
            return true;
        }, serverPlayerEntity -> serverPlayerEntity.xpLevel);

        public final BiConsumer<ServerPlayerEntity, Integer> add;
        public final BiPredicate<ServerPlayerEntity, Integer> set;
        public final String key;
        private final ToIntFunction<ServerPlayerEntity> query;

        Type(
            String string,
            BiConsumer<ServerPlayerEntity, Integer> biConsumer,
            BiPredicate<ServerPlayerEntity, Integer> biPredicate,
            ToIntFunction<ServerPlayerEntity> toIntFunction
        ) {
            this.add = biConsumer;
            this.key = string;
            this.set = biPredicate;
            this.query = toIntFunction;
        }
    }
}

