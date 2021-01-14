package net.minecraft.commands.arguments.item;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import javax.annotation.Nullable;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagCollection;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.properties.Property;

public class ItemParser {
    public static final SimpleCommandExceptionType ERROR_NO_TAGS_ALLOWED = new SimpleCommandExceptionType(
        new TranslatableComponent("argument.item.tag.disallowed")
    );
    public static final DynamicCommandExceptionType ERROR_UNKNOWN_ITEM = new DynamicCommandExceptionType(
        itemId -> new TranslatableComponent("argument.item.id.invalid", itemId)
    );
    private static final BiFunction<SuggestionsBuilder, TagCollection<Item>, CompletableFuture<Suggestions>> SUGGEST_NOTHING = (builder, tags) -> builder.buildFuture();
    private final StringReader reader;
    private final boolean forTesting;
    private final Map<Property<?>, Comparable<?>> properties = Maps.newHashMap();
    private Item item;
    @Nullable
    private CompoundTag nbt;
    private ResourceLocation tag = new ResourceLocation("");
    private int tagCursor;
    /**
     * Builder to be used when creating a list of suggestions
     */
    private BiFunction<SuggestionsBuilder, TagCollection<Item>, CompletableFuture<Suggestions>> suggestions = SUGGEST_NOTHING;

    public ItemParser(StringReader reader, boolean forTesting) {
        this.reader = reader;
        this.forTesting = forTesting;
    }

    public Item getItem() {
        return this.item;
    }

    @Nullable
    public CompoundTag getNbt() {
        return this.nbt;
    }

    public ResourceLocation getTag() {
        return this.tag;
    }

    public void readItem() throws CommandSyntaxException {
        int i = this.reader.getCursor();
        ResourceLocation resourceLocation = ResourceLocation.read(this.reader);
        this.item = Registry.ITEM.getOptional(resourceLocation).orElseThrow(() -> {
            this.reader.setCursor(i);
            return ERROR_UNKNOWN_ITEM.createWithContext(this.reader, resourceLocation.toString());
        });
    }

    public void readTag() throws CommandSyntaxException {
        if (!this.forTesting) {
            throw ERROR_NO_TAGS_ALLOWED.create();
        }

        this.suggestions = this::suggestTag;
        this.reader.expect('#');
        this.tagCursor = this.reader.getCursor();
        this.tag = ResourceLocation.read(this.reader);
    }

    public void readNbt() throws CommandSyntaxException {
        this.nbt = new TagParser(this.reader).readStruct();
    }

    public ItemParser parse() throws CommandSyntaxException {
        this.suggestions = this::suggestItemIdOrTag;
        if (this.reader.canRead() && this.reader.peek() == '#') {
            this.readTag();
        } else {
            this.readItem();
            this.suggestions = this::suggestOpenNbt;
        }

        if (this.reader.canRead() && this.reader.peek() == '{') {
            this.suggestions = SUGGEST_NOTHING;
            this.readNbt();
        }

        return this;
    }

    /**
     * Builds a list of suggestions based on item registry names.
     */
    private CompletableFuture<Suggestions> suggestOpenNbt(SuggestionsBuilder builder, TagCollection<Item> tags) {
        if (builder.getRemaining().isEmpty()) {
            builder.suggest(String.valueOf('{'));
        }

        return builder.buildFuture();
    }

    /**
     * Builds a list of suggestions based on item tags.
     */
    private CompletableFuture<Suggestions> suggestTag(SuggestionsBuilder builder, TagCollection<Item> tags) {
        return SharedSuggestionProvider.suggestResource(tags.getAvailableTags(), builder.createOffset(this.tagCursor));
    }

    /**
     * Builds a list of suggestions based on item tags (if the parser is set to allows tags) and item registry names.
     */
    private CompletableFuture<Suggestions> suggestItemIdOrTag(SuggestionsBuilder builder, TagCollection<Item> tags) {
        if (this.forTesting) {
            SharedSuggestionProvider.suggestResource(tags.getAvailableTags(), builder, String.valueOf('#'));
        }

        return SharedSuggestionProvider.suggestResource(Registry.ITEM.keySet(), builder);
    }

    /**
     * Create a list of suggestions for the specified builder.
     */
    public CompletableFuture<Suggestions> fillSuggestions(SuggestionsBuilder builder, TagCollection<Item> tags) {
        return this.suggestions.apply(builder.createOffset(this.reader.getCursor()), tags);
    }
}

