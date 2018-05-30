package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.state.property.Property;
import net.minecraft.tag.Tag;
import net.minecraft.tag.TagManager;
import net.minecraft.text.TranslatableText;

public class BlockPredicateArgument implements ArgumentType<BlockPredicateArgument.Result> {
    private static final Collection<String> EXAMPLES = Arrays.asList("stone", "minecraft:stone", "stone[foo=bar]", "#stone", "#stone[foo=bar]{baz=nbt}");
    private static final DynamicCommandExceptionType UNKNOWN_TAG_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("arguments.block.tag.unknown", object)
    );

    public static BlockPredicateArgument blockPredicate() {
        return new BlockPredicateArgument();
    }

    public BlockPredicateArgument.Result parse(StringReader stringReader) throws CommandSyntaxException {
        BlockStateParser blockStateParser = new BlockStateParser(stringReader, true).parse(true);
        if (blockStateParser.getState() != null) {
            BlockPredicateArgument.BlockPredicate blockPredicate = new BlockPredicateArgument.BlockPredicate(
                blockStateParser.getState(), blockStateParser.getProperties().keySet(), blockStateParser.getNbt()
            );
            return tagManager -> blockPredicate;
        } else {
            Identifier identifier = blockStateParser.getTag();
            return tagManager -> {
                Tag<Block> tag = tagManager.getBlockTags().get(identifier);
                if (tag == null) {
                    throw UNKNOWN_TAG_EXCEPTION.create(identifier.toString());
                } else {
                    return new BlockPredicateArgument.TagPredicate(tag, blockStateParser.getVagueProperties(), blockStateParser.getNbt());
                }
            };
        }
    }

    public static Predicate<BlockPointer> getBlockPredicate(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, BlockPredicateArgument.Result.class).create(commandContext.getSource().getServer().getTags());
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        StringReader stringReader = new StringReader(suggestionsBuilder.getInput());
        stringReader.setCursor(suggestionsBuilder.getStart());
        BlockStateParser blockStateParser = new BlockStateParser(stringReader, true);

        try {
            blockStateParser.parse(true);
        } catch (CommandSyntaxException var6) {
        }

        return blockStateParser.addSuggestions(suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    static class BlockPredicate implements Predicate<BlockPointer> {
        private final BlockState state;
        private final Set<Property<?>> properties;
        @Nullable
        private final NbtCompound nbt;

        public BlockPredicate(BlockState blockState, Set<Property<?>> set, @Nullable NbtCompound nbtCompound) {
            this.state = blockState;
            this.properties = set;
            this.nbt = nbtCompound;
        }

        public boolean test(BlockPointer blockPointer) {
            BlockState blockState = blockPointer.getState();
            if (blockState.getBlock() != this.state.getBlock()) {
                return false;
            }

            for (Property<?> property : this.properties) {
                if (blockState.get(property) != this.state.get(property)) {
                    return false;
                }
            }

            if (this.nbt == null) {
                return true;
            }

            BlockEntity blockEntity = blockPointer.getBlockEntity();
            return blockEntity != null && NbtUtils.matches(this.nbt, blockEntity.writeNbt(new NbtCompound()), true);
        }
    }

    public interface Result {
        Predicate<BlockPointer> create(TagManager tagManager) throws CommandSyntaxException;
    }

    static class TagPredicate implements Predicate<BlockPointer> {
        private final Tag<Block> tag;
        @Nullable
        private final NbtCompound nbt;
        private final Map<String, String> vagueProperties;

        private TagPredicate(Tag<Block> tag, Map<String, String> map, @Nullable NbtCompound nbtCompound) {
            this.tag = tag;
            this.vagueProperties = map;
            this.nbt = nbtCompound;
        }

        public boolean test(BlockPointer blockPointer) {
            BlockState blockState = blockPointer.getState();
            if (!blockState.is(this.tag)) {
                return false;
            }

            for (Entry<String, String> entry : this.vagueProperties.entrySet()) {
                Property<?> property = blockState.getBlock().stateDefinition().getProperty(entry.getKey());
                if (property == null) {
                    return false;
                }

                Comparable<?> comparable = (Comparable<?>)property.getValue(entry.getValue()).orElse(null);
                if (comparable == null) {
                    return false;
                }

                if (blockState.get(property) != comparable) {
                    return false;
                }
            }

            if (this.nbt == null) {
                return true;
            }

            BlockEntity blockEntity = blockPointer.getBlockEntity();
            return blockEntity != null && NbtUtils.matches(this.nbt, blockEntity.writeNbt(new NbtCompound()), true);
        }
    }
}

