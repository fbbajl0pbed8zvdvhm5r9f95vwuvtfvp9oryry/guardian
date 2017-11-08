package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

public class ItemArgument implements ArgumentType<ItemInput> {
    public static ItemArgument item() {
        return new ItemArgument();
    }

    public <S> ItemInput parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        ItemParser itemParser = ItemParser.parse(stringReader);
        return new ItemInput(itemParser.getItem(), itemParser.getNbt());
    }

    public static <S> ItemInput getItem(CommandContext<S> commandContext, String string) {
        return commandContext.getArgument(string, ItemInput.class);
    }
}

