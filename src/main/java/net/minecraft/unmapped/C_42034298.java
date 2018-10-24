package net.minecraft.unmapped;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;

public class C_42034298 implements ArgumentType<Integer> {
    private static final Collection<String> f_80365756 = Arrays.asList("0d", "0s", "0t", "0");
    private static final SimpleCommandExceptionType f_21163486 = new SimpleCommandExceptionType(new TranslatableText("argument.time.invalid_unit"));
    private static final DynamicCommandExceptionType f_15056046 = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.time.not_nonnegative_integer", object)
    );
    private static final Object2IntMap<String> f_62936269 = new Object2IntOpenHashMap<>();

    public static C_42034298 m_29777087() {
        return new C_42034298();
    }

    public Integer parse(StringReader stringReader) throws CommandSyntaxException {
        float f = stringReader.readFloat();
        String string = stringReader.readUnquotedString();
        int i = f_62936269.getOrDefault(string, 0);
        if (i == 0) {
            throw f_21163486.create();
        } else {
            float g = f * i;
            int j = MathHelper.floor(g);
            if (j >= 0 && g == j) {
                return j;
            } else {
                throw f_15056046.create(g);
            }
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        StringReader stringReader = new StringReader(suggestionsBuilder.getRemaining());

        try {
            stringReader.readFloat();
        } catch (CommandSyntaxException commandSyntaxException) {
            return suggestionsBuilder.buildFuture();
        }

        return SuggestionProvider.suggestMatching(
            f_62936269.keySet(), suggestionsBuilder.createOffset(suggestionsBuilder.getStart() + stringReader.getCursor())
        );
    }

    @Override
    public Collection<String> getExamples() {
        return f_80365756;
    }

    static {
        f_62936269.put("d", 24000);
        f_62936269.put("s", 20);
        f_62936269.put("t", 1);
        f_62936269.put("", 1);
    }
}

