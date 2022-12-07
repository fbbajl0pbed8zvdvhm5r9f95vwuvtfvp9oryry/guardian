package net.minecraft.commands.arguments.item;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.datafixers.util.Either;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemPredicateArgument implements ArgumentType<ItemPredicateArgument.Result> {
    private static final Collection<String> EXAMPLES = Arrays.asList("stick", "minecraft:stick", "#stick", "#stick{foo=bar}");
    private final HolderLookup<Item> items;

    public ItemPredicateArgument(CommandBuildContext context) {
        this.items = context.holderLookup(Registries.ITEM);
    }

    public static ItemPredicateArgument itemPredicate(CommandBuildContext context) {
        return new ItemPredicateArgument(context);
    }

    public ItemPredicateArgument.Result parse(StringReader reader) throws CommandSyntaxException {
        Either<ItemParser.ItemResult, ItemParser.TagResult> either = ItemParser.parseForTesting(this.items, reader);
        return either.map(
            itemResult -> createResult(item -> item == itemResult.item(), itemResult.nbt()),
            tagResult -> createResult(tagResult.tag()::contains, tagResult.nbt())
        );
    }

    public static Predicate<ItemStack> getItemPredicate(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, ItemPredicateArgument.Result.class);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return ItemParser.fillSuggestions(this.items, builder, true);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    private static ItemPredicateArgument.Result createResult(Predicate<Holder<Item>> itemPredicate, @Nullable CompoundTag nbt) {
        return nbt != null ? item -> item.is(itemPredicate) && NbtUtils.compareNbt(nbt, item.getTag(), true) : item -> item.is(itemPredicate);
    }

    public interface Result extends Predicate<ItemStack> {
    }
}

