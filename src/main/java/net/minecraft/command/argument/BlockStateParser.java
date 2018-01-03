package net.minecraft.command.argument;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.Property;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.resource.Identifier;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.Tag;

public class BlockStateParser {
    public static final SimpleCommandExceptionType NO_TAGS_ALLOWED_EXCEPTION = new SimpleCommandExceptionType(
        "argument.block.tag.disallowed", "Tags aren't allowed here, only actual blocks"
    );
    public static final ParameterizedCommandExceptionType INVALID_ID_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.block.id.invalid", "Unknown block type '${id}'", "id"
    );
    public static final ParameterizedCommandExceptionType UNKNOWN_PROPERTY_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.block.property.unknown", "Block ${block} does not have property '${property}'", "block", "property"
    );
    public static final ParameterizedCommandExceptionType DUPLICATE_PROPERTY_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.block.property.duplicate", "Property '${property}' can only be set once for block ${block}", "block", "property"
    );
    public static final ParameterizedCommandExceptionType INVALID_PROPERTY_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.block.property.invalid", "Block ${block} does not accept '${value}' for ${property} property", "block", "property", "value"
    );
    public static final ParameterizedCommandExceptionType NO_VALUE_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.block.property.novalue", "Expected value for property '${property}' on block ${block}", "block", "property"
    );
    public static final SimpleCommandExceptionType UNCLOSED_PROPERTY_EXCEPTION = new SimpleCommandExceptionType(
        "argument.block.property.unclosed", "Expected closing ] for block state properties"
    );
    private static final Function<SuggestionsBuilder, CompletableFuture<Suggestions>> NO_SUGGESTIONS = SuggestionsBuilder::buildFuture;
    private final StringReader reader;
    private final boolean testing;
    private final Map<Property<?>, Comparable<?>> properties = Maps.newHashMap();
    private final Map<String, String> vagueProperties = Maps.newHashMap();
    private Identifier id = new Identifier("");
    private StateDefinition definition;
    private BlockState state;
    @Nullable
    private NbtCompound nbt;
    private Identifier tag = new Identifier("");
    private Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions = NO_SUGGESTIONS;

    public BlockStateParser(StringReader stringReader, boolean bl) {
        this.reader = stringReader;
        this.testing = bl;
    }

    public Map<Property<?>, Comparable<?>> getProperties() {
        return this.properties;
    }

    public BlockState getState() {
        return this.state;
    }

    @Nullable
    public NbtCompound getNbt() {
        return this.nbt;
    }

    public Identifier getTag() {
        return this.tag;
    }

    public BlockStateParser parse(boolean bl) throws CommandSyntaxException {
        this.suggestions = this::suggestBlockIdOrTag;
        if (this.reader.canRead() && this.reader.peek() == '#') {
            this.parseTag();
            this.suggestions = this::m_39655143;
            if (this.reader.canRead() && this.reader.peek() == '[') {
                this.parseVagueProperties();
                this.suggestions = this::suggestNbtStart;
            }
        } else {
            this.parseBlock();
            this.suggestions = this::suggestStartPropertiesOrNbt;
            if (this.reader.canRead() && this.reader.peek() == '[') {
                this.parseProperties();
            }

            this.suggestions = this::suggestNbtStart;
        }

        if (bl && this.reader.canRead() && this.reader.peek() == '{') {
            this.suggestions = NO_SUGGESTIONS;
            this.parseNbt();
        }

        return this;
    }

    private CompletableFuture<Suggestions> suggestPropertyOrEnd(SuggestionsBuilder suggestionsBuilder) {
        if (suggestionsBuilder.getRemaining().isEmpty()) {
            suggestionsBuilder.suggest(String.valueOf(']'));
        }

        String string = suggestionsBuilder.getRemaining().toLowerCase();

        for (Property<?> property : this.state.properties()) {
            if (!this.properties.containsKey(property) && property.getName().startsWith(string)) {
                suggestionsBuilder.suggest(property.getName());
            }
        }

        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestVaguePropertyOrEnd(SuggestionsBuilder suggestionsBuilder) {
        if (suggestionsBuilder.getRemaining().isEmpty()) {
            suggestionsBuilder.suggest(String.valueOf(']'));
        }

        return this.suggestVagueProperty(suggestionsBuilder);
    }

    private CompletableFuture<Suggestions> suggestProperty(SuggestionsBuilder suggestionsBuilder) {
        String string = suggestionsBuilder.getRemaining().toLowerCase();

        for (Property<?> property : this.state.properties()) {
            if (!this.properties.containsKey(property) && property.getName().startsWith(string)) {
                suggestionsBuilder.suggest(property.getName() + '=');
            }
        }

        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestVagueProperty(SuggestionsBuilder suggestionsBuilder) {
        String string = suggestionsBuilder.getRemaining().toLowerCase();
        if (this.tag != null && !this.tag.getPath().isEmpty()) {
            Tag<Block> tag = BlockTags.getAll().get(this.tag);
            if (tag != null) {
                for (Block block : tag.values()) {
                    for (Property<?> property : block.stateDefinition().properties()) {
                        if (!this.vagueProperties.containsKey(property.getName()) && property.getName().startsWith(string)) {
                            suggestionsBuilder.suggest(property.getName() + '=');
                        }
                    }
                }
            }
        }

        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestNbtStart(SuggestionsBuilder suggestionsBuilder) {
        if (suggestionsBuilder.getRemaining().isEmpty() && (this.state == null || this.state.getBlock().hasBlockEntity())) {
            suggestionsBuilder.suggest(String.valueOf('{'));
        }

        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestPropertyValueSeparator(SuggestionsBuilder suggestionsBuilder) {
        if (suggestionsBuilder.getRemaining().isEmpty()) {
            suggestionsBuilder.suggest(String.valueOf('='));
        }

        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestNextPropertyOrEnd(SuggestionsBuilder suggestionsBuilder) {
        if (suggestionsBuilder.getRemaining().isEmpty()) {
            suggestionsBuilder.suggest(String.valueOf(']'));
        }

        if (suggestionsBuilder.getRemaining().isEmpty() && this.properties.size() < this.state.properties().size()) {
            suggestionsBuilder.suggest(String.valueOf(','));
        }

        return suggestionsBuilder.buildFuture();
    }

    private <T extends Comparable<T>> CompletableFuture<Suggestions> suggestValues(SuggestionsBuilder suggestionsBuilder, Property<T> property) {
        for (Comparable<T> comparable : property.values()) {
            suggestionsBuilder.suggest(property.getName((T)comparable));
        }

        return suggestionsBuilder.buildFuture();
    }

    private <T extends Comparable<T>> CompletableFuture<Suggestions> suggestVagueValue(SuggestionsBuilder suggestionsBuilder, String string) {
        boolean bl = false;
        if (this.tag != null && !this.tag.getPath().isEmpty()) {
            Tag<Block> tag = BlockTags.getAll().get(this.tag);
            if (tag != null) {
                for (Block block : tag.values()) {
                    Property<T> property = (Property<T>)block.stateDefinition().getProperty(string);
                    if (property != null) {
                        for (Comparable<T> comparable : property.values()) {
                            suggestionsBuilder.suggest(property.getName((T)comparable));
                        }
                    }

                    if (!bl) {
                        for (Property<?> property2 : block.stateDefinition().properties()) {
                            if (!this.vagueProperties.containsKey(property2.getName())) {
                                bl = true;
                                break;
                            }
                        }
                    }
                }
            }
        }

        if (bl) {
            suggestionsBuilder.suggest(String.valueOf(','));
        }

        suggestionsBuilder.suggest(String.valueOf(']'));
        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestStartPropertiesOrNbt(SuggestionsBuilder suggestionsBuilder) {
        if (suggestionsBuilder.getRemaining().isEmpty()) {
            if (!this.state.getBlock().stateDefinition().properties().isEmpty()) {
                suggestionsBuilder.suggest(String.valueOf('['));
            }

            if (this.state.getBlock().hasBlockEntity()) {
                suggestionsBuilder.suggest(String.valueOf('{'));
            }
        }

        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> m_39655143(SuggestionsBuilder suggestionsBuilder) {
        if (suggestionsBuilder.getRemaining().isEmpty()) {
            boolean bl = false;
            boolean bl2 = false;
            if (this.tag != null && !this.tag.getPath().isEmpty()) {
                Tag<Block> tag = BlockTags.getAll().get(this.tag);
                if (tag != null) {
                    for (Block block : tag.values()) {
                        if (!block.stateDefinition().properties().isEmpty()) {
                            bl = true;
                        }

                        if (block.hasBlockEntity()) {
                            bl2 = true;
                        }
                    }
                }
            }

            if (bl) {
                suggestionsBuilder.suggest(String.valueOf('['));
            }

            if (bl2) {
                suggestionsBuilder.suggest(String.valueOf('{'));
            }
        }

        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestBlockIdOrTag(SuggestionsBuilder suggestionsBuilder) {
        if (this.testing) {
            SuggestionProvider.suggestResource(BlockTags.getAll().getKeys(), suggestionsBuilder, String.valueOf('#'));
        }

        return SuggestionProvider.suggestResource(Block.REGISTRY.m_64981899(), suggestionsBuilder);
    }

    public void parseBlock() throws CommandSyntaxException {
        int i = this.reader.getCursor();
        this.id = Identifier.parse(this.reader);
        if (Block.REGISTRY.containsKey(this.id)) {
            Block block = Block.REGISTRY.get(this.id);
            this.definition = block.stateDefinition();
            this.state = block.defaultState();
        } else {
            this.reader.setCursor(i);
            throw INVALID_ID_EXCEPTION.createWithContext(this.reader, this.id.toString());
        }
    }

    public void parseTag() throws CommandSyntaxException {
        if (!this.testing) {
            throw NO_TAGS_ALLOWED_EXCEPTION.create();
        }

        this.reader.expect('#');
        this.tag = Identifier.parse(this.reader);
    }

    public void parseProperties() throws CommandSyntaxException {
        this.reader.skip();
        this.suggestions = this::suggestPropertyOrEnd;

        while (this.reader.canRead() && this.reader.peek() != ']') {
            int i = this.reader.getCursor();
            String string = this.reader.readString();
            Property<?> property = this.definition.getProperty(string);
            if (property == null) {
                this.reader.setCursor(i);
                throw UNKNOWN_PROPERTY_EXCEPTION.createWithContext(this.reader, this.id.toString(), string);
            }

            if (this.properties.containsKey(property)) {
                this.reader.setCursor(i);
                throw DUPLICATE_PROPERTY_EXCEPTION.createWithContext(this.reader, this.id.toString(), string);
            }

            this.suggestions = this::suggestPropertyValueSeparator;
            if (!this.reader.canRead() || this.reader.peek() != '=') {
                throw NO_VALUE_EXCEPTION.createWithContext(this.reader, this.id.toString(), string);
            }

            this.reader.skip();
            this.suggestions = suggestionsBuilder -> this.suggestValues(suggestionsBuilder, property);
            int j = this.reader.getCursor();
            this.setValue(property, this.reader.readString(), j);
            this.suggestions = this::suggestNextPropertyOrEnd;
            if (this.reader.canRead()) {
                if (this.reader.peek() != ',') {
                    if (this.reader.peek() != ']') {
                        throw UNCLOSED_PROPERTY_EXCEPTION.createWithContext(this.reader);
                    }
                    break;
                }

                this.reader.skip();
                this.suggestions = this::suggestProperty;
            }
        }

        if (this.reader.canRead()) {
            this.reader.skip();
        } else {
            throw UNCLOSED_PROPERTY_EXCEPTION.createWithContext(this.reader);
        }
    }

    public void parseVagueProperties() throws CommandSyntaxException {
        this.reader.skip();
        this.suggestions = this::suggestVaguePropertyOrEnd;
        int i = -1;

        while (this.reader.canRead() && this.reader.peek() != ']') {
            int j = this.reader.getCursor();
            String string = this.reader.readString();
            if (this.vagueProperties.containsKey(string)) {
                this.reader.setCursor(j);
                throw DUPLICATE_PROPERTY_EXCEPTION.createWithContext(this.reader, this.id.toString(), string);
            }

            if (!this.reader.canRead() || this.reader.peek() != '=') {
                throw NO_VALUE_EXCEPTION.createWithContext(this.reader, this.id.toString(), string);
            }

            this.reader.skip();
            this.suggestions = suggestionsBuilder -> this.suggestVagueValue(suggestionsBuilder, string);
            i = this.reader.getCursor();
            String string2 = this.reader.readString();
            this.vagueProperties.put(string, string2);
            if (this.reader.canRead()) {
                i = -1;
                if (this.reader.peek() != ',') {
                    if (this.reader.peek() != ']') {
                        throw UNCLOSED_PROPERTY_EXCEPTION.createWithContext(this.reader);
                    }
                    break;
                }

                this.reader.skip();
                this.suggestions = this::suggestVagueProperty;
            }
        }

        if (this.reader.canRead()) {
            this.reader.skip();
        } else {
            if (i >= 0) {
                this.reader.setCursor(i);
            }

            throw UNCLOSED_PROPERTY_EXCEPTION.createWithContext(this.reader);
        }
    }

    public void parseNbt() throws CommandSyntaxException {
        this.nbt = new SnbtParser(this.reader).readCompound();
    }

    private <T extends Comparable<T>> void setValue(Property<T> property, String string, int i) throws CommandSyntaxException {
        Optional<T> optional = property.getValue(string);
        if (optional.isPresent()) {
            this.state = this.state.set(property, optional.get());
            this.properties.put(property, optional.get());
        } else {
            this.reader.setCursor(i);
            throw INVALID_PROPERTY_EXCEPTION.createWithContext(this.reader, this.id.toString(), property.getName(), string);
        }
    }

    public static String serialize(BlockState blockState, @Nullable NbtCompound nbtCompound) {
        StringBuilder stringBuilder = new StringBuilder(Block.REGISTRY.getKey(blockState.getBlock()).toString());
        if (!blockState.properties().isEmpty()) {
            stringBuilder.append('[');
            boolean bl = false;

            for (Entry<Property<?>, Comparable<?>> entry : blockState.values().entrySet()) {
                if (bl) {
                    stringBuilder.append(',');
                }

                stringBuilder.append(entry.getKey().getName());
                stringBuilder.append('=');
                stringBuilder.append(entry.getValue());
                bl = true;
            }

            stringBuilder.append(']');
        }

        if (nbtCompound != null) {
            stringBuilder.append(nbtCompound.toString());
        }

        return stringBuilder.toString();
    }

    public CompletableFuture<Suggestions> addSuggestions(SuggestionsBuilder suggestionsBuilder) {
        return this.suggestions.apply(new SuggestionsBuilder(suggestionsBuilder.getInput(), suggestionsBuilder.getStart() + this.reader.getCursor()));
    }

    public Map<String, String> getVagueProperties() {
        return this.vagueProperties;
    }
}

