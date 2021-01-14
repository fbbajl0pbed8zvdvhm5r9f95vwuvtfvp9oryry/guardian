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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemPredicateArgument implements ArgumentType<ItemPredicateArgument.Result> {
    private static final Collection<String> EXAMPLES = Arrays.asList("stick", "minecraft:stick", "#stick", "#stick{foo=bar}");
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_TAG = new DynamicCommandExceptionType(
        tag -> new TranslatableComponent("arguments.item.tag.unknown", tag)
    );

    public static ItemPredicateArgument itemPredicate() {
        return new ItemPredicateArgument();
    }

    public ItemPredicateArgument.Result parse(StringReader reader) throws CommandSyntaxException {
        ItemParser itemParser = new ItemParser(reader, true).parse();
        if (itemParser.getItem() != null) {
            ItemPredicateArgument.ItemPredicate itemPredicate = new ItemPredicateArgument.ItemPredicate(itemParser.getItem(), itemParser.getNbt());
            return context -> itemPredicate;
        } else {
            ResourceLocation resourceLocation = itemParser.getTag();
            return commandContext -> {
                Tag<Item> tag = commandContext.getSource().getServer().getTags().getItems().getTag(resourceLocation);
                if (tag == null) {
                    throw ERROR_UNKNOWN_TAG.create(resourceLocation.toString());
                } else {
                    return new ItemPredicateArgument.TagPredicate(tag, itemParser.getNbt());
                }
            };
        }
    }

    public static Predicate<ItemStack> getItemPredicate(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return context.getArgument(name, ItemPredicateArgument.Result.class).create(context);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        StringReader stringReader = new StringReader(builder.getInput());
        stringReader.setCursor(builder.getStart());
        ItemParser itemParser = new ItemParser(stringReader, true);

        try {
            itemParser.parse();
        } catch (CommandSyntaxException var6) {
        }

        return itemParser.fillSuggestions(builder, ItemTags.getAllTags());
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    static class ItemPredicate implements Predicate<ItemStack> {
        private final Item item;
        @Nullable
        private final CompoundTag nbt;

        public ItemPredicate(Item item, @Nullable CompoundTag tag) {
            this.item = item;
            this.nbt = tag;
        }

        public boolean test(ItemStack stack) {
            return stack.getItem() == this.item && NbtUtils.compareNbt(this.nbt, stack.getTag(), true);
        }
    }

    public interface Result {
        Predicate<ItemStack> create(CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    }

    static class TagPredicate implements Predicate<ItemStack> {
        private final Tag<Item> tag;
        @Nullable
        private final CompoundTag nbt;

        public TagPredicate(Tag<Item> tag, @Nullable CompoundTag nbt) {
            this.tag = tag;
            this.nbt = nbt;
        }

        public boolean test(ItemStack stack) {
            return this.tag.contains(stack.getItem()) && NbtUtils.compareNbt(this.nbt, stack.getTag(), true);
        }
    }
}

