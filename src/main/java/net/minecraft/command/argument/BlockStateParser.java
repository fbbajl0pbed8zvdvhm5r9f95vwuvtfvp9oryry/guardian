package net.minecraft.command.argument;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.resource.Identifier;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.Property;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.Tag;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.registry.Registry;

public class BlockStateParser {
    public static final SimpleCommandExceptionType NO_TAGS_ALLOWED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.block.tag.disallowed")
    );
    public static final DynamicCommandExceptionType INVALID_ID_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.block.id.invalid", object)
    );
    public static final Dynamic2CommandExceptionType UNKNOWN_PROPERTY_EXCEPTION = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("argument.block.property.unknown", object, object2)
    );
    public static final Dynamic2CommandExceptionType DUPLICATE_PROPERTY_EXCEPTION = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("argument.block.property.duplicate", object2, object)
    );
    public static final Dynamic3CommandExceptionType INVALID_PROPERTY_EXCEPTION = new Dynamic3CommandExceptionType(
        (object, object2, object3) -> new TranslatableText("argument.block.property.invalid", object, object3, object2)
    );
    public static final Dynamic2CommandExceptionType NO_VALUE_EXCEPTION = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("argument.block.property.novalue", object, object2)
    );
    public static final SimpleCommandExceptionType UNCLOSED_PROPERTY_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.block.property.unclosed")
    );
    private static final Function<SuggestionsBuilder, CompletableFuture<Suggestions>> NO_SUGGESTIONS = SuggestionsBuilder::buildFuture;
    private final StringReader reader;
    private final boolean testing;
    private final Map<Property<?>, Comparable<?>> properties = Maps.newHashMap();
    private final Map<String, String> vagueProperties = Maps.newHashMap();
    private Identifier id = new Identifier("");
    private StateDefinition<Block, BlockState> definition;
    private BlockState state;
    @Nullable
    private NbtCompound nbt;
    private Identifier tag = new Identifier("");
    private int cursor;
    private Function<SuggestionsBuilder, CompletableFuture<Suggestions>> suggestions = NO_SUGGESTIONS;

    public BlockStateParser(StringReader stringReader, boolean bl) {
        this.reader = stringReader;
        this.testing = bl;
    }

    public Map<Property<?>, Comparable<?>> getProperties() {
        return this.properties;
    }

    @Nullable
    public BlockState getState() {
        return this.state;
    }

    @Nullable
    public NbtCompound getNbt() {
        return this.nbt;
    }

    @Nullable
    public Identifier getTag() {
        return this.tag;
    }

    public BlockStateParser parse(boolean bl) throws CommandSyntaxException {
        this.suggestions = this::suggestBlockIdOrTag;
        if (this.reader.canRead() && this.reader.peek() == '#') {
            this.parseTag();
            this.suggestions = this::suggestStartVaguePropertyOrNbt;
            if (this.reader.canRead() && this.reader.peek() == '[') {
                this.parseVagueProperties();
                this.suggestions = this::suggestNbtStart;
            }
        } else {
            this.parseBlock();
            this.suggestions = this::suggestStartPropertiesOrNbt;
            if (this.reader.canRead() && this.reader.peek() == '[') {
                this.parseProperties();
                this.suggestions = this::suggestNbtStart;
            }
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

        return this.suggestProperty(suggestionsBuilder);
    }

    private CompletableFuture<Suggestions> suggestVaguePropertyOrEnd(SuggestionsBuilder suggestionsBuilder) {
        if (suggestionsBuilder.getRemaining().isEmpty()) {
            suggestionsBuilder.suggest(String.valueOf(']'));
        }

        return this.suggestVagueProperty(suggestionsBuilder);
    }

    private CompletableFuture<Suggestions> suggestProperty(SuggestionsBuilder suggestionsBuilder) {
        String string = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);

        for (Property<?> property : this.state.properties()) {
            if (!this.properties.containsKey(property) && property.getName().startsWith(string)) {
                suggestionsBuilder.suggest(property.getName() + '=');
            }
        }

        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> suggestVagueProperty(SuggestionsBuilder suggestionsBuilder) {
        String string = suggestionsBuilder.getRemaining().toLowerCase(Locale.ROOT);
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
        if (suggestionsBuilder.getRemaining().isEmpty() && this.hasNbt()) {
            suggestionsBuilder.suggest(String.valueOf('{'));
        }

        return suggestionsBuilder.buildFuture();
    }

    private boolean hasNbt() {
        if (this.state != null) {
            return this.state.getBlock().hasBlockEntity();
        }

        if (this.tag != null) {
            Tag<Block> tag = BlockTags.getAll().get(this.tag);
            if (tag != null) {
                for (Block block : tag.values()) {
                    if (block.hasBlockEntity()) {
                        return true;
                    }
                }
            }
        }

        return false;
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

    private static <T extends Comparable<T>> SuggestionsBuilder suggestValues(SuggestionsBuilder suggestionsBuilder, Property<T> property) {
        for (T comparable : property.values()) {
            if (comparable instanceof Integer) {
                suggestionsBuilder.suggest((Integer)comparable);
            } else {
                suggestionsBuilder.suggest(property.getName(comparable));
            }
        }

        return suggestionsBuilder;
    }

    private CompletableFuture<Suggestions> suggestVagueValue(SuggestionsBuilder suggestionsBuilder, String string) {
        boolean bl = false;
        if (this.tag != null && !this.tag.getPath().isEmpty()) {
            Tag<Block> tag = BlockTags.getAll().get(this.tag);
            if (tag != null) {
                for (Block block : tag.values()) {
                    Property<?> property = block.stateDefinition().getProperty(string);
                    if (property != null) {
                        suggestValues(suggestionsBuilder, property);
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

    private CompletableFuture<Suggestions> suggestStartVaguePropertyOrNbt(SuggestionsBuilder suggestionsBuilder) {
        if (suggestionsBuilder.getRemaining().isEmpty()) {
            Tag<Block> tag = BlockTags.getAll().get(this.tag);
            if (tag != null) {
                boolean bl = false;
                boolean bl2 = false;

                for (Block block : tag.values()) {
                    bl |= !block.stateDefinition().properties().isEmpty();
                    bl2 |= block.hasBlockEntity();
                    if (bl && bl2) {
                        break;
                    }
                }

                if (bl) {
                    suggestionsBuilder.suggest(String.valueOf('['));
                }

                if (bl2) {
                    suggestionsBuilder.suggest(String.valueOf('{'));
                }
            }
        }

        return this.suggestTag(suggestionsBuilder);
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

    private CompletableFuture<Suggestions> suggestTag(SuggestionsBuilder suggestionsBuilder) {
        return SuggestionProvider.suggestResource(BlockTags.getAll().getKeys(), suggestionsBuilder.createOffset(this.cursor).add(suggestionsBuilder));
    }

    private CompletableFuture<Suggestions> suggestBlockIdOrTag(SuggestionsBuilder suggestionsBuilder) {
        if (this.testing) {
            SuggestionProvider.suggestResource(BlockTags.getAll().getKeys(), suggestionsBuilder, String.valueOf('#'));
        }

        SuggestionProvider.suggestResource(Registry.BLOCK.keySet(), suggestionsBuilder);
        return suggestionsBuilder.buildFuture();
    }

    public void parseBlock() throws CommandSyntaxException {
        int i = this.reader.getCursor();
        this.id = Identifier.parse(this.reader);
        if (Registry.BLOCK.containsKey(this.id)) {
            Block block = Registry.BLOCK.getOrDefault(this.id);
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

        this.suggestions = this::suggestTag;
        this.reader.expect('#');
        this.cursor = this.reader.getCursor();
        this.tag = Identifier.parse(this.reader);
    }

    public void parseProperties() throws CommandSyntaxException {
        this.reader.skip();
        this.suggestions = this::suggestPropertyOrEnd;
        this.reader.skipWhitespace();

        while (this.reader.canRead() && this.reader.peek() != ']') {
            this.reader.skipWhitespace();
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

            this.reader.skipWhitespace();
            this.suggestions = this::suggestPropertyValueSeparator;
            if (!this.reader.canRead() || this.reader.peek() != '=') {
                throw NO_VALUE_EXCEPTION.createWithContext(this.reader, this.id.toString(), string);
            }

            this.reader.skip();
            this.reader.skipWhitespace();
            this.suggestions = suggestionsBuilder -> suggestValues(suggestionsBuilder, property).buildFuture();
            int j = this.reader.getCursor();
            this.setValue(property, this.reader.readString(), j);
            this.suggestions = this::suggestNextPropertyOrEnd;
            this.reader.skipWhitespace();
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
        this.reader.skipWhitespace();

        while (this.reader.canRead() && this.reader.peek() != ']') {
            this.reader.skipWhitespace();
            int j = this.reader.getCursor();
            String string = this.reader.readString();
            if (this.vagueProperties.containsKey(string)) {
                this.reader.setCursor(j);
                throw DUPLICATE_PROPERTY_EXCEPTION.createWithContext(this.reader, this.id.toString(), string);
            }

            this.reader.skipWhitespace();
            if (!this.reader.canRead() || this.reader.peek() != '=') {
                this.reader.setCursor(j);
                throw NO_VALUE_EXCEPTION.createWithContext(this.reader, this.id.toString(), string);
            }

            this.reader.skip();
            this.reader.skipWhitespace();
            this.suggestions = suggestionsBuilder -> this.suggestVagueValue(suggestionsBuilder, string);
            i = this.reader.getCursor();
            String string2 = this.reader.readString();
            this.vagueProperties.put(string, string2);
            this.reader.skipWhitespace();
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
        StringBuilder stringBuilder = new StringBuilder(Registry.BLOCK.getKey(blockState.getBlock()).toString());
        if (!blockState.properties().isEmpty()) {
            stringBuilder.append('[');
            boolean bl = false;

            for (Entry<Property<?>, Comparable<?>> entry : blockState.values().entrySet()) {
                if (bl) {
                    stringBuilder.append(',');
                }

                serializeProperty(stringBuilder, entry.getKey(), entry.getValue());
                bl = true;
            }

            stringBuilder.append(']');
        }

        if (nbtCompound != null) {
            stringBuilder.append(nbtCompound);
        }

        return stringBuilder.toString();
    }

    private static <T extends Comparable<T>> void serializeProperty(StringBuilder stringBuilder, Property<T> property, Comparable<?> comparable) {
        stringBuilder.append(property.getName());
        stringBuilder.append('=');
        stringBuilder.append(property.getName((T)comparable));
    }

    public CompletableFuture<Suggestions> addSuggestions(SuggestionsBuilder suggestionsBuilder) {
        return this.suggestions.apply(suggestionsBuilder.createOffset(this.reader.getCursor()));
    }

    public Map<String, String> getVagueProperties() {
        return this.vagueProperties;
    }
}

