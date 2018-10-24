package net.minecraft.command.argument;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.resource.Identifier;
import net.minecraft.state.property.Property;
import net.minecraft.tag.ItemTags;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.Registry;

public class ItemParser {
    public static final SimpleCommandExceptionType NO_TAGS_ALLOWED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.item.tag.disallowed")
    );
    public static final DynamicCommandExceptionType INVALID_ID_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.item.id.invalid", object)
    );
    private static final Function<SuggestionsBuilder, CompletableFuture<Suggestions>> NO_SUGGESTIONS = SuggestionsBuilder::buildFuture;
    private final StringReader reader;
    private final boolean testing;
    private final Map<Property<?>, Comparable<?>> properties = Maps.newHashMap();
    private Item item;
    @Nullable
    private NbtCompound nbt;
    private Identifier tag = new Identifier("");
    private int cursor;
    private Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions = NO_SUGGESTIONS;

    public ItemParser(StringReader stringReader, boolean bl) {
        this.reader = stringReader;
        this.testing = bl;
    }

    public Item getItem() {
        return this.item;
    }

    @Nullable
    public NbtCompound getNbt() {
        return this.nbt;
    }

    public Identifier getTag() {
        return this.tag;
    }

    public void parseItem() throws CommandSyntaxException {
        int i = this.reader.getCursor();
        Identifier identifier = Identifier.parse(this.reader);
        if (Registry.ITEM.containsKey(identifier)) {
            this.item = Registry.ITEM.getOrDefault(identifier);
        } else {
            this.reader.setCursor(i);
            throw INVALID_ID_EXCEPTION.createWithContext(this.reader, identifier.toString());
        }
    }

    public void parseTag() throws CommandSyntaxException {
        if (!this.testing) {
            throw NO_TAGS_ALLOWED_EXCEPTION.create();
        }

        this.suggestions = this::suggestTag;
        this.reader.expect('#');
        this.cursor = this.reader.getCursor();
        this.tag = Identifier.parse(this.reader);
    }

    public void parseNbt() throws CommandSyntaxException {
        this.nbt = new SnbtParser(this.reader).readCompound();
    }

    public ItemParser parse() throws CommandSyntaxException {
        this.suggestions = this::suggestItemIdOrTag;
        if (this.reader.canRead() && this.reader.peek() == '#') {
            this.parseTag();
        } else {
            this.parseItem();
            this.suggestions = this::suggestNbtStart;
        }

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

    private CompletableFuture<Suggestions> suggestTag(SuggestionsBuilder suggestionsBuilder) {
        return SuggestionProvider.suggestResource(ItemTags.getAll().getKeys(), suggestionsBuilder.createOffset(this.cursor));
    }

    private CompletableFuture<Suggestions> suggestItemIdOrTag(SuggestionsBuilder suggestionsBuilder) {
        if (this.testing) {
            SuggestionProvider.suggestResource(ItemTags.getAll().getKeys(), suggestionsBuilder, String.valueOf('#'));
        }

        return SuggestionProvider.suggestResource(Registry.ITEM.keySet(), suggestionsBuilder);
    }

    public CompletableFuture<Suggestions> addSuggestions(SuggestionsBuilder suggestionsBuilder) {
        return this.suggestions.apply(suggestionsBuilder.createOffset(this.reader.getCursor()));
    }
}

