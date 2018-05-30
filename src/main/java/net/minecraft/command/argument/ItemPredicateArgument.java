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
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.tag.Tag;
import net.minecraft.text.TranslatableText;

public class ItemPredicateArgument implements ArgumentType<ItemPredicateArgument.Result> {
    private static final Collection<String> EXAMPLES = Arrays.asList("stick", "minecraft:stick", "#stick", "#stick{foo=bar}");
    private static final DynamicCommandExceptionType UNKNOWN_TAG_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("arguments.item.tag.unknown", object)
    );

    public static ItemPredicateArgument itemPredicate() {
        return new ItemPredicateArgument();
    }

    public ItemPredicateArgument.Result parse(StringReader stringReader) throws CommandSyntaxException {
        ItemParser itemParser = new ItemParser(stringReader, true).parse();
        if (itemParser.getItem() != null) {
            ItemPredicateArgument.ItemPredicate itemPredicate = new ItemPredicateArgument.ItemPredicate(itemParser.getItem(), itemParser.getNbt());
            return commandContext -> itemPredicate;
        } else {
            Identifier identifier = itemParser.getTag();
            return commandContext -> {
                Tag<Item> tag = commandContext.getSource().getServer().getTags().getItemTags().get(identifier);
                if (tag == null) {
                    throw UNKNOWN_TAG_EXCEPTION.create(identifier.toString());
                } else {
                    return new ItemPredicateArgument.TagPredicate(tag, itemParser.getNbt());
                }
            };
        }
    }

    public static Predicate<ItemStack> getItemPredicate(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, ItemPredicateArgument.Result.class).create(commandContext);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        StringReader stringReader = new StringReader(suggestionsBuilder.getInput());
        stringReader.setCursor(suggestionsBuilder.getStart());
        ItemParser itemParser = new ItemParser(stringReader, true);

        try {
            itemParser.parse();
        } catch (CommandSyntaxException var6) {
        }

        return itemParser.addSuggestions(suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    static class ItemPredicate implements Predicate<ItemStack> {
        private final Item item;
        @Nullable
        private final NbtCompound nbt;

        public ItemPredicate(Item item, @Nullable NbtCompound nbtCompound) {
            this.item = item;
            this.nbt = nbtCompound;
        }

        public boolean test(ItemStack itemStack) {
            return itemStack.getItem() == this.item && NbtUtils.matches(this.nbt, itemStack.getNbt(), true);
        }
    }

    public interface Result {
        Predicate<ItemStack> create(CommandContext<CommandSourceStack> commandContext) throws CommandSyntaxException;
    }

    static class TagPredicate implements Predicate<ItemStack> {
        private final Tag<Item> tag;
        @Nullable
        private final NbtCompound nbt;

        public TagPredicate(Tag<Item> tag, @Nullable NbtCompound nbtCompound) {
            this.tag = tag;
            this.nbt = nbtCompound;
        }

        public boolean test(ItemStack itemStack) {
            return this.tag.contains(itemStack.getItem()) && NbtUtils.matches(this.nbt, itemStack.getNbt(), true);
        }
    }
}

