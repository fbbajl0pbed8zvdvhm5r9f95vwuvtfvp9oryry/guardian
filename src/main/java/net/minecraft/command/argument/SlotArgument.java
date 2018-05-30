package net.minecraft.command.argument;

import com.google.common.collect.Maps;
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
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class SlotArgument implements ArgumentType<Integer> {
    private static final Collection<String> EXAMPLES = Arrays.asList("container.5", "12", "weapon");
    private static final DynamicCommandExceptionType UNKNOWN_SLOT_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("slot.unknown", object)
    );
    private static final Map<String, Integer> SLOTS = Maps.newHashMap();

    public static SlotArgument slot() {
        return new SlotArgument();
    }

    public static int getSlot(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, Integer.class);
    }

    public Integer parse(StringReader stringReader) throws CommandSyntaxException {
        String string = stringReader.readUnquotedString();
        if (!SLOTS.containsKey(string)) {
            throw UNKNOWN_SLOT_EXCEPTION.create(string);
        } else {
            return SLOTS.get(string);
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return SuggestionProvider.suggestMatching(SLOTS.keySet(), suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    static {
        for (int i = 0; i < 54; i++) {
            SLOTS.put("container." + i, i);
        }

        for (int j = 0; j < 9; j++) {
            SLOTS.put("hotbar." + j, j);
        }

        for (int k = 0; k < 27; k++) {
            SLOTS.put("inventory." + k, 9 + k);
        }

        for (int l = 0; l < 27; l++) {
            SLOTS.put("enderchest." + l, 200 + l);
        }

        for (int m = 0; m < 8; m++) {
            SLOTS.put("villager." + m, 300 + m);
        }

        for (int n = 0; n < 15; n++) {
            SLOTS.put("horse." + n, 500 + n);
        }

        SLOTS.put("weapon", 98);
        SLOTS.put("weapon.mainhand", 98);
        SLOTS.put("weapon.offhand", 99);
        SLOTS.put("armor.head", 100 + EquipmentSlot.HEAD.getId());
        SLOTS.put("armor.chest", 100 + EquipmentSlot.CHEST.getId());
        SLOTS.put("armor.legs", 100 + EquipmentSlot.LEGS.getId());
        SLOTS.put("armor.feet", 100 + EquipmentSlot.FEET.getId());
        SLOTS.put("horse.saddle", 400);
        SLOTS.put("horse.armor", 401);
        SLOTS.put("horse.chest", 499);
    }
}

