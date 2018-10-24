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

public class C_7530082 implements ArgumentType<Integer> {
    private static final Collection<String> f_7894041 = Arrays.asList("0d", "0s", "0t", "0");
    private static final SimpleCommandExceptionType f_0948217 = new SimpleCommandExceptionType(new TranslatableText("argument.time.invalid_unit"));
    private static final DynamicCommandExceptionType f_0632688 = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.time.not_nonnegative_integer", object)
    );
    private static final Object2IntMap<String> f_0803035 = new Object2IntOpenHashMap<>();

    public static C_7530082 m_7466745() {
        return new C_7530082();
    }

    public Integer parse(StringReader stringReader) throws CommandSyntaxException {
        float f = stringReader.readFloat();
        String string = stringReader.readUnquotedString();
        int i = f_0803035.getOrDefault(string, 0);
        if (i == 0) {
            throw f_0948217.create();
        } else {
            float g = f * i;
            int j = MathHelper.floor(g);
            if (j >= 0 && g == j) {
                return j;
            } else {
                throw f_0632688.create(g);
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

        return SuggestionProvider.suggestMatching(f_0803035.keySet(), suggestionsBuilder.createOffset(suggestionsBuilder.getStart() + stringReader.getCursor()));
    }

    @Override
    public Collection<String> getExamples() {
        return f_7894041;
    }

    static {
        f_0803035.put("d", 24000);
        f_0803035.put("s", 20);
        f_0803035.put("t", 1);
        f_0803035.put("", 1);
    }
}

