package net.minecraft.command.argument;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;

public class GameProfileArgument implements ArgumentType<GameProfileArgument.Result> {
    public static final SimpleCommandExceptionType UNKNOWN_PLAYER_EXCEPTION = new SimpleCommandExceptionType(
        "argument.player.unknown", "That player does not exist"
    );

    public static Collection<GameProfile> getGameProfiles(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, GameProfileArgument.Result.class).getNames(commandContext.getSource());
    }

    public static GameProfileArgument gameProfiles() {
        return new GameProfileArgument();
    }

    public <S> GameProfileArgument.Result parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        if (stringReader.canRead() && stringReader.peek() == '@') {
            EntitySelector entitySelector = EntitySelectorParser.parse(stringReader);
            if (entitySelector.hasNonPlayers()) {
                throw EntityArgument.NOT_PLAYER_EXCEPTION.create();
            } else {
                return new GameProfileArgument.SelectorResult(entitySelector);
            }
        } else {
            int i = stringReader.getCursor();

            while (stringReader.canRead() && stringReader.peek() != ' ') {
                stringReader.skip();
            }

            String string = stringReader.getString().substring(i, stringReader.getCursor());
            return commandSourceStack -> {
                GameProfile gameProfile = commandSourceStack.getServer().getGameProfileCache().get(string);
                if (gameProfile == null) {
                    throw UNKNOWN_PLAYER_EXCEPTION.create();
                } else {
                    return Collections.singleton(gameProfile);
                }
            };
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return commandContext.getSource() instanceof SuggestionProvider
            ? SuggestionProvider.suggestMatching(((SuggestionProvider)commandContext.getSource()).getPlayerNames(), suggestionsBuilder)
            : Suggestions.empty();
    }

    @FunctionalInterface
    public interface Result {
        Collection<GameProfile> getNames(CommandSourceStack commandSourceStack) throws CommandSyntaxException;
    }

    public static class SelectorResult implements GameProfileArgument.Result {
        private final EntitySelector selector;

        public SelectorResult(EntitySelector entitySelector) {
            this.selector = entitySelector;
        }

        @Override
        public Collection<GameProfile> getNames(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
            List<ServerPlayerEntity> list = this.selector.findPlayers(commandSourceStack);
            if (list.isEmpty()) {
                throw EntityArgument.PLAYER_NOT_FOUND_EXCEPTION.create();
            }

            List<GameProfile> list2 = Lists.newArrayList();

            for (ServerPlayerEntity serverPlayerEntity : list) {
                list2.add(serverPlayerEntity.getGameProfile());
            }

            return list2;
        }
    }
}

