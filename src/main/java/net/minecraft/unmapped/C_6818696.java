package net.minecraft.unmapped;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.datafixers.util.Either;
import net.minecraft.command.argument.FunctionArgument;
import net.minecraft.resource.Identifier;
import net.minecraft.server.command.FunctionCommand;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.tag.Tag;
import net.minecraft.text.TranslatableText;

public class C_6818696 {
    private static final SimpleCommandExceptionType f_7291750 = new SimpleCommandExceptionType(new TranslatableText("commands.schedule.same_tick"));

    public static void m_8685750(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("schedule")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("function")
                        .then(
                            CommandManager.argument("function", FunctionArgument.functions())
                                .suggests(FunctionCommand.SUGGESTIONS)
                                .then(
                                    CommandManager.argument("time", C_7530082.m_7466745())
                                        .executes(
                                            commandContext -> m_9430422(
                                                commandContext.getSource(),
                                                FunctionArgument.getTags(commandContext, "function"),
                                                IntegerArgumentType.getInteger(commandContext, "time")
                                            )
                                        )
                                )
                        )
                )
        );
    }

    private static int m_9430422(CommandSourceStack commandSourceStack, Either<CommandFunction, Tag<CommandFunction>> either, int i) throws CommandSyntaxException {
        if (i == 0) {
            throw f_7291750.create();
        }

        long l = commandSourceStack.getWorld().getTime() + i;
        either.ifLeft(commandFunction -> {
            Identifier identifier = commandFunction.getLocation();
            commandSourceStack.getWorld().getData().m_3881893().m_5060772(identifier.toString(), l, new C_9697475(identifier));
            commandSourceStack.sendSuccess(new TranslatableText("commands.schedule.created.function", identifier, i, l), true);
        }).ifRight(tag -> {
            Identifier identifier = tag.getId();
            commandSourceStack.getWorld().getData().m_3881893().m_5060772("#" + identifier.toString(), l, new C_9452991(identifier));
            commandSourceStack.sendSuccess(new TranslatableText("commands.schedule.created.tag", identifier, i, l), true);
        });
        return (int)Math.floorMod(l, 2147483647L);
    }
}

