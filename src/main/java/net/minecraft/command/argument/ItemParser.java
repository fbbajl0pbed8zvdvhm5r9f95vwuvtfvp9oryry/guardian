package net.minecraft.command.argument;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.block.state.property.Property;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.resource.Identifier;

public class ItemParser {
    public static final ParameterizedCommandExceptionType INVALID_ID_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.item.id.invalid", "Unknown item '${id}'", "id"
    );
    private static final Function<SuggestionsBuilder, CompletableFuture<Suggestions>> NO_SUGGESTIONS = SuggestionsBuilder::buildFuture;
    private final StringReader reader;
    private final Map<Property<?>, Comparable<?>> properties = Maps.newHashMap();
    private Item item;
    @Nullable
    private NbtCompound nbt;
    private Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions = NO_SUGGESTIONS;

    public ItemParser(StringReader stringReader) {
        this.reader = stringReader;
    }

    public Item getItem() {
        return this.item;
    }

    @Nullable
    public NbtCompound getNbt() {
        return this.nbt;
    }

    public void parseItem() throws CommandSyntaxException {
        int i = this.reader.getCursor();
        Identifier identifier = Identifier.parse(this.reader);
        if (Item.REGISTRY.containsKey(identifier)) {
            this.item = Item.REGISTRY.get(identifier);
        } else {
            this.reader.setCursor(i);
            throw INVALID_ID_EXCEPTION.createWithContext(this.reader, identifier.toString());
        }
    }

    public void parseNbt() throws CommandSyntaxException {
        this.nbt = new SnbtParser(this.reader).readCompound();
    }

    public ItemParser parse() throws CommandSyntaxException {
        this.suggestions = this::suggestItemIdOrTag;
        this.parseItem();
        this.suggestions = this::suggestNbtStart;
        if (this.reader.canRead() && this.reader.peek() == '{') {
            this.suggestions = NO_SUGGESTIONS;
            this.parseNbt();
        }

        return this;
    }

    private CompletableFuture<Suggestions> suggestNbtStart(SuggestionsBuilder suggestionsBuilder) {
        if (suggestionsBuilder.getRemaining().isEmpty()) {
            suggestionsBuilder.suggest(String.valueOf('{'));
        }

        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestItemIdOrTag(SuggestionsBuilder suggestionsBuilder) {
        return SuggestionProvider.suggestResource(Item.REGISTRY.m_64981899(), suggestionsBuilder, this.reader.getRemaining());
    }

    public CompletableFuture<Suggestions> addSuggestions(SuggestionsBuilder suggestionsBuilder) {
        return this.suggestions.apply(new SuggestionsBuilder(suggestionsBuilder.getInput(), suggestionsBuilder.getStart() + this.reader.getCursor()));
    }
}

