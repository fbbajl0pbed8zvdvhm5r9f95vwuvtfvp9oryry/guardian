package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class ReturnCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("return")
                .requires(source -> source.hasPermission(2))
                .then(
                    Commands.argument("value", IntegerArgumentType.integer())
                        .executes(context -> setReturn(context.getSource(), IntegerArgumentType.getInteger(context, "value")))
                )
        );
    }

    private static int setReturn(CommandSourceStack source, int value) {
        source.getReturnValueConsumer().accept(value);
        return value;
    }
}

