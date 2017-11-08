package net.minecraft.command.argument;

import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.server.command.source.CommandSourceStack;

public class SlotArgument implements ArgumentType<Integer> {
    private static final ParameterizedCommandExceptionType UNKNOWN_SLOT_EXCEPTION = new ParameterizedCommandExceptionType(
        "slot.unknown", "Unknown slot '${id}'", "id"
    );
    private static final Map<String, Integer> SLOTS = Maps.newHashMap();

    public static SlotArgument slot() {
        return new SlotArgument();
    }

    public static int getSlot(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, Integer.class);
    }

    public <S> Integer parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        String string = stringReader.readUnquotedString();
        if (!SLOTS.containsKey(string)) {
            throw UNKNOWN_SLOT_EXCEPTION.create(string);
        } else {
            return SLOTS.get(string);
        }
    }

    @Override
    public <S> CompletableFuture<Collection<String>> listSuggestions(CommandContext<S> commandContext, String string) {
        return SuggestionProvider.suggestMatching(SLOTS.keySet(), string);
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

