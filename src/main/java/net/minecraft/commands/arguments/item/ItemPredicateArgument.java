package net.minecraft.commands.arguments.item;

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
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemPredicateArgument implements ArgumentType<Result> {
    private static final Collection<String> EXAMPLES = Arrays.asList("stick", "minecraft:stick", "#stick", "#stick{foo=bar}");
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_TAG = new DynamicCommandExceptionType((object) -> {
        return new TranslatableComponent("arguments.item.tag.unknown", new Object[]{object});
    });

    public static ItemPredicateArgument itemPredicate() {
        return new ItemPredicateArgument();
    }

    public Result parse(StringReader stringReader) throws CommandSyntaxException {
        ItemParser itemParser = (new ItemParser(stringReader, true)).parse();
        if (itemParser.getItem() != null) {
            ItemPredicate itemPredicate = new ItemPredicate(itemParser.getItem(), itemParser.getNbt());
            return (commandContext) -> {
                return itemPredicate;
            };
        } else {
            TagKey<Item> tagKey = itemParser.getTag();
            return (commandContext) -> {
                if (!Registry.ITEM.isKnownTagName(tagKey)) {
                    throw ERROR_UNKNOWN_TAG.create(tagKey);
                } else {
                    return new TagPredicate(tagKey, itemParser.getNbt());
                }
            };
        }
    }

    public static Predicate<ItemStack> getItemPredicate(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return ((Result)commandContext.getArgument(string, Result.class)).create(commandContext);
    }

    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        StringReader stringReader = new StringReader(suggestionsBuilder.getInput());
        stringReader.setCursor(suggestionsBuilder.getStart());
        ItemParser itemParser = new ItemParser(stringReader, true);

        try {
            itemParser.parse();
        } catch (CommandSyntaxException var6) {
        }

        return itemParser.fillSuggestions(suggestionsBuilder, Registry.ITEM);
    }

    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    private static class ItemPredicate implements Predicate<ItemStack> {
        private final Item item;
        @Nullable
        private final CompoundTag nbt;

        public ItemPredicate(Item item, @Nullable CompoundTag compoundTag) {
            this.item = item;
            this.nbt = compoundTag;
        }

        public boolean test(ItemStack itemStack) {
            return itemStack.is(this.item) && NbtUtils.compareNbt(this.nbt, itemStack.getTag(), true);
        }
    }

    public interface Result {
        Predicate<ItemStack> create(CommandContext<CommandSourceStack> var1) throws CommandSyntaxException;
    }

    static class TagPredicate implements Predicate<ItemStack> {
        private final TagKey<Item> tag;
        @Nullable
        private final CompoundTag nbt;

        public TagPredicate(TagKey<Item> tagKey, @Nullable CompoundTag compoundTag) {
            this.tag = tagKey;
            this.nbt = compoundTag;
        }

        public boolean test(ItemStack itemStack) {
            return itemStack.is(this.tag) && NbtUtils.compareNbt(this.nbt, itemStack.getTag(), true);
        }
    }
}

