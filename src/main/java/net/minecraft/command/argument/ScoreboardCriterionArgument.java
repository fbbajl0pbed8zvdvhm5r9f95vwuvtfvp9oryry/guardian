package net.minecraft.command.argument;

import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.stat.Stat;
import net.minecraft.stat.StatType;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.Registry;

public class ScoreboardCriterionArgument implements ArgumentType<ScoreboardCriterion> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "foo.bar.baz", "minecraft:foo");
    public static final DynamicCommandExceptionType INVALID_CRITERION_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.criteria.invalid", object)
    );

    private ScoreboardCriterionArgument() {
    }

    public static ScoreboardCriterionArgument criterion() {
        return new ScoreboardCriterionArgument();
    }

    public static ScoreboardCriterion getCriterion(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, ScoreboardCriterion.class);
    }

    public ScoreboardCriterion parse(StringReader stringReader) throws CommandSyntaxException {
        int i = stringReader.getCursor();

        while (stringReader.canRead() && stringReader.peek() != ' ') {
            stringReader.skip();
        }

        String string = stringReader.getString().substring(i, stringReader.getCursor());
        ScoreboardCriterion scoreboardCriterion = ScoreboardCriterion.byName(string);
        if (scoreboardCriterion == null) {
            stringReader.setCursor(i);
            throw INVALID_CRITERION_EXCEPTION.create(string);
        } else {
            return scoreboardCriterion;
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        List<String> list = Lists.newArrayList(ScoreboardCriterion.BY_NAME.keySet());

        for (StatType<?> statType : Registry.STAT) {
            for (Object object : statType.getRegistry()) {
                String string = this.getName(statType, object);
                list.add(string);
            }
        }

        return SuggestionProvider.suggestMatching(list, suggestionsBuilder);
    }

    public <T> String getName(StatType<T> statType, Object object) {
        return Stat.buildName(statType, (T)object);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

