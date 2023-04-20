package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class ReturnCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("return").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(2);
        })).then(Commands.argument("value", IntegerArgumentType.integer()).executes((commandContext) -> {
            return setReturn((CommandSourceStack)commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "value"));
        })));
    }

    private static int setReturn(CommandSourceStack commandSourceStack, int i) {
        commandSourceStack.getReturnValueConsumer().accept(i);
        return i;
    }
}

