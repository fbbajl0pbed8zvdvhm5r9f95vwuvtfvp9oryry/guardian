package net.minecraft;

import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;

public interface class_9216$class_9219 {
    default void method_56853(RegistryEntry<Item> registryEntry) {
    }

    default void method_56862(RegistryEntryList<Item> registryEntryList) {
    }

    default void method_56854(NbtCompound nbtCompound) {
    }

    default void method_56880(Function<SuggestionsBuilder, CompletableFuture<Suggestions>> function) {
    }
}

