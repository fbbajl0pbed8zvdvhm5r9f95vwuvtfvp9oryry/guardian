package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.command.source.CommandSourceStack;

public class TeamArgument implements ArgumentType<String> {
    private static final ParameterizedCommandExceptionType UNKNOWN_TEAM_EXCEPTION = new ParameterizedCommandExceptionType(
        "team.notFound", "Unknown team '${name}'", "name"
    );
    private static final SimpleCommandExceptionType f_93731743 = new SimpleCommandExceptionType("team.none", "There are no teams to work on");
    private final boolean f_34419971;

    public TeamArgument(boolean bl) {
        this.f_34419971 = bl;
    }

    public static TeamArgument team() {
        return new TeamArgument(false);
    }

    public static Team getTeam(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        String string2 = commandContext.getArgument(string, String.class);
        Scoreboard scoreboard = commandContext.getSource().getServer().worlds[0].getScoreboard();
        Team team = scoreboard.getTeam(string2);
        if (team == null) {
            throw UNKNOWN_TEAM_EXCEPTION.create(string2);
        } else {
            return team;
        }
    }

    public <S> String parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        String string = stringReader.readUnquotedString();
        if (string.equals("*") && !this.f_34419971) {
            throw UNKNOWN_TEAM_EXCEPTION.create(string);
        } else {
            return string;
        }
    }

    @Override
    public <S> CompletableFuture<Collection<String>> listSuggestions(CommandContext<S> commandContext, String string) {
        return commandContext.getSource() instanceof SuggestionProvider
            ? SuggestionProvider.suggestMatching(((SuggestionProvider)commandContext.getSource()).getTeams(), string)
            : CompletableFuture.completedFuture(Collections.emptyList());
    }
}

