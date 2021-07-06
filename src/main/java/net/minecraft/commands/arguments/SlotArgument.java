package net.minecraft.commands.arguments;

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
import net.minecraft.Util;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.entity.EquipmentSlot;

public class SlotArgument implements ArgumentType<Integer> {
    private static final Collection<String> EXAMPLES = Arrays.asList("container.5", "12", "weapon");
    private static final DynamicCommandExceptionType ERROR_UNKNOWN_SLOT = new DynamicCommandExceptionType(
        slot -> new TranslatableComponent("slot.unknown", slot)
    );
    private static final Map<String, Integer> SLOTS = Util.make(Maps.newHashMap(), slots -> {
        for (int i = 0; i < 54; i++) {
            slots.put("container." + i, i);
        }

        for (int j = 0; j < 9; j++) {
            slots.put("hotbar." + j, j);
        }

        for (int k = 0; k < 27; k++) {
            slots.put("inventory." + k, 9 + k);
        }

        for (int l = 0; l < 27; l++) {
            slots.put("enderchest." + l, 200 + l);
        }

        for (int m = 0; m < 8; m++) {
            slots.put("villager." + m, 300 + m);
        }

        for (int n = 0; n < 15; n++) {
            slots.put("horse." + n, 500 + n);
        }

        slots.put("weapon", EquipmentSlot.MAINHAND.getIndex(98));
        slots.put("weapon.mainhand", EquipmentSlot.MAINHAND.getIndex(98));
        slots.put("weapon.offhand", EquipmentSlot.OFFHAND.getIndex(98));
        slots.put("armor.head", EquipmentSlot.HEAD.getIndex(100));
        slots.put("armor.chest", EquipmentSlot.CHEST.getIndex(100));
        slots.put("armor.legs", EquipmentSlot.LEGS.getIndex(100));
        slots.put("armor.feet", EquipmentSlot.FEET.getIndex(100));
        slots.put("horse.saddle", 400);
        slots.put("horse.armor", 401);
        slots.put("horse.chest", 499);
    });

    public static SlotArgument slot() {
        return new SlotArgument();
    }

    public static int getSlot(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, Integer.class);
    }

    public Integer parse(StringReader reader) throws CommandSyntaxException {
        String string = reader.readUnquotedString();
        if (!SLOTS.containsKey(string)) {
            throw ERROR_UNKNOWN_SLOT.create(string);
        } else {
            return SLOTS.get(string);
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(SLOTS.keySet(), builder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

