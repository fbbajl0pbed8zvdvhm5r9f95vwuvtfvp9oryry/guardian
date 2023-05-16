package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import java.util.Collection;
import java.util.Iterator;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class ExperienceCommand {
    private static final SimpleCommandExceptionType ERROR_SET_POINTS_INVALID = new SimpleCommandExceptionType(Component.translatable("commands.experience.set.points.invalid"));

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        LiteralCommandNode<CommandSourceStack> literalCommandNode = commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("experience").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.literal("add").then(Commands.argument("targets", EntityArgument.players()).then(((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("amount", IntegerArgumentType.integer()).executes((commandContext) -> {
            return addExperience((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), IntegerArgumentType.getInteger(commandContext, "amount"), ExperienceCommand.Type.POINTS);
        })).then(Commands.literal("points").executes((commandContext) -> {
            return addExperience((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), IntegerArgumentType.getInteger(commandContext, "amount"), ExperienceCommand.Type.POINTS);
        }))).then(Commands.literal("levels").executes((commandContext) -> {
            return addExperience((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), IntegerArgumentType.getInteger(commandContext, "amount"), ExperienceCommand.Type.LEVELS);
        })))))).then(Commands.literal("set").then(Commands.argument("targets", EntityArgument.players()).then(((RequiredArgumentBuilder)((RequiredArgumentBuilder)Commands.argument("amount", IntegerArgumentType.integer(0)).executes((commandContext) -> {
            return setExperience((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), IntegerArgumentType.getInteger(commandContext, "amount"), ExperienceCommand.Type.POINTS);
        })).then(Commands.literal("points").executes((commandContext) -> {
            return setExperience((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), IntegerArgumentType.getInteger(commandContext, "amount"), ExperienceCommand.Type.POINTS);
        }))).then(Commands.literal("levels").executes((commandContext) -> {
            return setExperience((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), IntegerArgumentType.getInteger(commandContext, "amount"), ExperienceCommand.Type.LEVELS);
        })))))).then(Commands.literal("query").then(((RequiredArgumentBuilder)Commands.argument("targets", EntityArgument.player()).then(Commands.literal("points").executes((commandContext) -> {
            return queryExperience((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayer(commandContext, "targets"), ExperienceCommand.Type.POINTS);
        }))).then(Commands.literal("levels").executes((commandContext) -> {
            return queryExperience((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayer(commandContext, "targets"), ExperienceCommand.Type.LEVELS);
        })))));
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("xp").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).redirect(literalCommandNode));
    }

    private static int queryExperience(CommandSourceStack commandSourceStack, ServerPlayer serverPlayer, Type type) {
        int i = type.query.applyAsInt(serverPlayer);
        commandSourceStack.sendSuccess(() -> {
            return Component.translatable("commands.experience.query." + type.name, serverPlayer.getDisplayName(), i);
        }, false);
        return i;
    }

    private static int addExperience(CommandSourceStack commandSourceStack, Collection<? extends ServerPlayer> collection, int i, Type type) {
        Iterator var4 = collection.iterator();

        while(var4.hasNext()) {
            ServerPlayer serverPlayer = (ServerPlayer)var4.next();
            type.add.accept(serverPlayer, i);
        }

        if (collection.size() == 1) {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.experience.add." + type.name + ".success.single", i, ((ServerPlayer)collection.iterator().next()).getDisplayName());
            }, true);
        } else {
            commandSourceStack.sendSuccess(() -> {
                return Component.translatable("commands.experience.add." + type.name + ".success.multiple", i, collection.size());
            }, true);
        }

        return collection.size();
    }

    private static int setExperience(CommandSourceStack commandSourceStack, Collection<? extends ServerPlayer> collection, int i, Type type) throws CommandSyntaxException {
        int j = 0;
        Iterator var5 = collection.iterator();

        while(var5.hasNext()) {
            ServerPlayer serverPlayer = (ServerPlayer)var5.next();
            if (type.set.test(serverPlayer, i)) {
                ++j;
            }
        }

        if (j == 0) {
            throw ERROR_SET_POINTS_INVALID.create();
        } else {
            if (collection.size() == 1) {
                commandSourceStack.sendSuccess(() -> {
                    return Component.translatable("commands.experience.set." + type.name + ".success.single", i, ((ServerPlayer)collection.iterator().next()).getDisplayName());
                }, true);
            } else {
                commandSourceStack.sendSuccess(() -> {
                    return Component.translatable("commands.experience.set." + type.name + ".success.multiple", i, collection.size());
                }, true);
            }

            return collection.size();
        }
    }

    static enum Type {
        POINTS("points", Player::giveExperiencePoints, (serverPlayer, integer) -> {
            if (integer >= serverPlayer.getXpNeededForNextLevel()) {
                return false;
            } else {
                serverPlayer.setExperiencePoints(integer);
                return true;
            }
        }, (serverPlayer) -> {
            return Mth.floor(serverPlayer.experienceProgress * (float)serverPlayer.getXpNeededForNextLevel());
        }),
        LEVELS("levels", ServerPlayer::giveExperienceLevels, (serverPlayer, integer) -> {
            serverPlayer.setExperienceLevels(integer);
            return true;
        }, (serverPlayer) -> {
            return serverPlayer.experienceLevel;
        });

        public final BiConsumer<ServerPlayer, Integer> add;
        public final BiPredicate<ServerPlayer, Integer> set;
        public final String name;
        final ToIntFunction<ServerPlayer> query;

        private Type(String string, BiConsumer biConsumer, BiPredicate biPredicate, ToIntFunction toIntFunction) {
            this.add = biConsumer;
            this.name = string;
            this.set = biPredicate;
            this.query = toIntFunction;
        }
    }
}

