package net.minecraft;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.TagKeyArgumentType;
import net.minecraft.item.Item;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

class class_9216$class_9217 {
    private final StringReader field_48971;
    private final class_9216$class_9219 field_48972;

    class_9216$class_9217(TagKeyArgumentType var1, StringReader stringReader, class_9216$class_9219 lvt3) {
        this.field_48970 = var1;
        this.field_48971 = stringReader;
        this.field_48972 = lvt3;
    }

    public void method_56869() throws CommandSyntaxException {
        this.field_48972.method_56880(this.field_48970.field_48969 ? this::method_56878 : this::method_56874);
        if (this.field_48970.field_48969 && this.field_48971.canRead() && this.field_48971.peek() == '#') {
            this.method_56875();
        } else {
            this.method_56872();
        }

        this.field_48972.method_56880(this::method_56871);
        if (this.field_48971.canRead() && this.field_48971.peek() == '{') {
            this.field_48972.method_56880(TagKeyArgumentType.field_48967);
            this.method_56877();
        }
    }

    private void method_56872() throws CommandSyntaxException {
        int i = this.field_48971.getCursor();
        Identifier identifier = Identifier.fromCommandInput(this.field_48971);
        this.field_48972.method_56853(this.field_48970.registryWrapper.getOptional(RegistryKey.of(RegistryKeys.ITEM, identifier)).orElseThrow(() -> {
            this.field_48971.setCursor(i);
            return TagKeyArgumentType.ERROR_INVALID.createWithContext(this.field_48971, identifier);
        }));
    }

    private void method_56875() throws CommandSyntaxException {
        int i = this.field_48971.getCursor();
        this.field_48971.expect('#');
        this.field_48972.method_56880(this::method_56876);
        Identifier identifier = Identifier.fromCommandInput(this.field_48971);
        RegistryEntryList<Item> registryEntryList = this.field_48970.registryWrapper.getOptional(TagKey.of(RegistryKeys.ITEM, identifier)).orElseThrow(() -> {
            this.field_48971.setCursor(i);
            return TagKeyArgumentType.ERROR_UNKNOWN.createWithContext(this.field_48971, identifier);
        });
        this.field_48972.method_56862(registryEntryList);
    }

    private void method_56877() throws CommandSyntaxException {
        this.field_48972.method_56880(TagKeyArgumentType.field_48967);
        this.field_48972.method_56854(new StringNbtReader(this.field_48971).parseCompound());
    }

    private CompletableFuture<Suggestions> method_56871(SuggestionsBuilder suggestionsBuilder) {
        if (suggestionsBuilder.getRemaining().isEmpty()) {
            suggestionsBuilder.suggest(String.valueOf('{'));
        }

        return suggestionsBuilder.buildFuture();
    }

    private CompletableFuture<Suggestions> method_56874(SuggestionsBuilder suggestionsBuilder) {
        return CommandSource.suggestIdentifiers(this.field_48970.registryWrapper.streamKeys().map(RegistryKey::getValue), suggestionsBuilder);
    }

    private CompletableFuture<Suggestions> method_56876(SuggestionsBuilder suggestionsBuilder) {
        return CommandSource.suggestIdentifiers(this.field_48970.registryWrapper.streamTagKeys().map(TagKey::id), suggestionsBuilder, String.valueOf('#'));
    }

    private CompletableFuture<Suggestions> method_56878(SuggestionsBuilder suggestionsBuilder) {
        this.method_56876(suggestionsBuilder);
        return this.method_56874(suggestionsBuilder);
    }
}

