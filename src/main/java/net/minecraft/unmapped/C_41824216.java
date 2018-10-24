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

public class C_41824216 {
    private static final SimpleCommandExceptionType f_99121634 = new SimpleCommandExceptionType(new TranslatableText("commands.schedule.same_tick"));

    public static void m_44183402(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("schedule")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("function")
                        .then(
                            CommandManager.argument("function", FunctionArgument.functions())
                                .suggests(FunctionCommand.SUGGESTIONS)
                                .then(
                                    CommandManager.argument("time", C_42034298.m_29777087())
                                        .executes(
                                            commandContext -> m_85489589(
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

    private static int m_85489589(CommandSourceStack commandSourceStack, Either<CommandFunction, Tag<CommandFunction>> either, int i) throws CommandSyntaxException {
        if (i == 0) {
            throw f_99121634.create();
        }

        long l = commandSourceStack.getWorld().getTime() + i;
        either.ifLeft(commandFunction -> {
            Identifier identifier = commandFunction.getLocation();
            commandSourceStack.getWorld().getData().m_40744918().m_70685146(identifier.toString(), l, new C_60084261(identifier));
            commandSourceStack.sendSuccess(new TranslatableText("commands.schedule.created.function", identifier, i, l), true);
        }).ifRight(tag -> {
            Identifier identifier = tag.getId();
            commandSourceStack.getWorld().getData().m_40744918().m_70685146("#" + identifier.toString(), l, new C_56999940(identifier));
            commandSourceStack.sendSuccess(new TranslatableText("commands.schedule.created.tag", identifier, i, l), true);
        });
        return (int)Math.floorMod(l, 2147483647L);
    }
}

