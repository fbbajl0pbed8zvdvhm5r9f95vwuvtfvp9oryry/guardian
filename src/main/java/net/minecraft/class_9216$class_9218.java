package net.minecraft;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.command.argument.TagKeyArgumentType;

class class_9216$class_9218 implements class_9216$class_9219 {
    private Function<SuggestionsBuilder, CompletableFuture<Suggestions>> field_48973 = TagKeyArgumentType.field_48967;

    @Override
    public void method_56880(Function<SuggestionsBuilder, CompletableFuture<Suggestions>> function) {
        this.field_48973 = function;
    }

    public CompletableFuture<Suggestions> method_56879(SuggestionsBuilder suggestionsBuilder, StringReader stringReader) {
        return this.field_48973.apply(suggestionsBuilder.createOffset(stringReader.getCursor()));
    }
}

