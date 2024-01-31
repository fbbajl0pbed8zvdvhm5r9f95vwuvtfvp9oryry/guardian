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
import net.minecraft.command.CommandSource;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public class ItemSlotArgumentType implements ArgumentType<Integer> {
    private static final Collection<String> EXAMPLES = Arrays.asList("container.5", "12", "weapon");
    private static final DynamicCommandExceptionType UNKNOWN_SLOT_EXCEPTION = new DynamicCommandExceptionType(
        name -> Text.stringifiedTranslatable("slot.unknown", name)
    );
    private static final Map<String, Integer> SLOT_NAMES_TO_SLOT_COMMAND_ID = Util.make(Maps.newHashMap(), map -> {
        for (int i = 0; i < 54; i++) {
            map.put("container." + i, i);
        }

        for (int j = 0; j < 9; j++) {
            map.put("hotbar." + j, j);
        }

        for (int k = 0; k < 27; k++) {
            map.put("inventory." + k, 9 + k);
        }

        for (int l = 0; l < 27; l++) {
            map.put("enderchest." + l, 200 + l);
        }

        for (int m = 0; m < 8; m++) {
            map.put("villager." + m, 300 + m);
        }

        for (int n = 0; n < 15; n++) {
            map.put("horse." + n, 500 + n);
        }

        map.put("weapon", EquipmentSlot.MAINHAND.getOffsetEntitySlotId(98));
        map.put("weapon.mainhand", EquipmentSlot.MAINHAND.getOffsetEntitySlotId(98));
        map.put("weapon.offhand", EquipmentSlot.OFFHAND.getOffsetEntitySlotId(98));
        map.put("armor.head", EquipmentSlot.HEAD.getOffsetEntitySlotId(100));
        map.put("armor.chest", EquipmentSlot.CHEST.getOffsetEntitySlotId(100));
        map.put("armor.legs", EquipmentSlot.LEGS.getOffsetEntitySlotId(100));
        map.put("armor.feet", EquipmentSlot.FEET.getOffsetEntitySlotId(100));
        map.put("armor.body", EquipmentSlot.BODY.getOffsetEntitySlotId(105));
        map.put("horse.saddle", 400);
        map.put("horse.chest", 499);
    });

    public static ItemSlotArgumentType itemSlot() {
        return new ItemSlotArgumentType();
    }

    public static int getItemSlot(CommandContext<ServerCommandSource> context, String name) {
        return context.getArgument(name, Integer.class);
    }

    public Integer parse(StringReader stringReader) throws CommandSyntaxException {
        String string = stringReader.readUnquotedString();
        if (!SLOT_NAMES_TO_SLOT_COMMAND_ID.containsKey(string)) {
            throw UNKNOWN_SLOT_EXCEPTION.create(string);
        } else {
            return SLOT_NAMES_TO_SLOT_COMMAND_ID.get(string);
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return CommandSource.suggestMatching(SLOT_NAMES_TO_SLOT_COMMAND_ID.keySet(), builder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}

