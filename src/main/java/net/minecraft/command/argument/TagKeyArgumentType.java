package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.class_9216$class_9217;
import net.minecraft.class_9216$class_9218;
import net.minecraft.class_9216$class_9219;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.text.Text;

public class TagKeyArgumentType {
    static final DynamicCommandExceptionType ERROR_INVALID = new DynamicCommandExceptionType(
        data -> Text.stringifiedTranslatable("argument.item.id.invalid", data)
    );
    static final DynamicCommandExceptionType ERROR_UNKNOWN = new DynamicCommandExceptionType(
        data -> Text.stringifiedTranslatable("arguments.item.tag.unknown", data)
    );
    private static final char TAG_PREFIX = '#';
    private static final char NBT_OPENING = '{';
    static final Function<SuggestionsBuilder, CompletableFuture<Suggestions>> field_48967 = SuggestionsBuilder::buildFuture;
    final RegistryWrapper.Impl<Item> registryWrapper;
    final boolean field_48969;

    public TagKeyArgumentType(RegistryWrapper.WrapperLookup wrapperLookup, boolean bl) {
        this.registryWrapper = wrapperLookup.getWrapperOrThrow(RegistryKeys.ITEM);
        this.field_48969 = bl;
    }

    public void method_56865(StringReader stringReader, class_9216$class_9219 lvt2) throws CommandSyntaxException {
        int i = stringReader.getCursor();

        try {
            new class_9216$class_9217(this, stringReader, lvt2).method_56869();
        } catch (CommandSyntaxException commandSyntaxException) {
            stringReader.setCursor(i);
            throw commandSyntaxException;
        }
    }

    public CompletableFuture<Suggestions> method_56866(SuggestionsBuilder suggestionsBuilder) {
        StringReader stringReader = new StringReader(suggestionsBuilder.getInput());
        stringReader.setCursor(suggestionsBuilder.getStart());
        class_9216$class_9218 lvt3 = new class_9216$class_9218();
        class_9216$class_9217 lvt4 = new class_9216$class_9217(this, stringReader, lvt3);

        try {
            lvt4.method_56869();
        } catch (CommandSyntaxException var6) {
        }

        return lvt3.method_56879(suggestionsBuilder, stringReader);
    }
}

