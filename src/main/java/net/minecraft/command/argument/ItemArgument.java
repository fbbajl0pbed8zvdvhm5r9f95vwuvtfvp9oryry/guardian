package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;

public class ItemArgument implements ArgumentType<ItemInput> {
    public static ItemArgument item() {
        return new ItemArgument();
    }

    public <S> ItemInput parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        ItemParser itemParser = new ItemParser(stringReader, false).parse();
        return new ItemInput(itemParser.getItem(), itemParser.getNbt());
    }

    public static <S> ItemInput getItem(CommandContext<S> commandContext, String string) {
        return commandContext.getArgument(string, ItemInput.class);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        ItemParser itemParser = new ItemParser(new StringReader(suggestionsBuilder.getRemaining()), false);

        try {
            itemParser.parse();
        } catch (CommandSyntaxException var5) {
        }

        return itemParser.addSuggestions(suggestionsBuilder);
    }
}

