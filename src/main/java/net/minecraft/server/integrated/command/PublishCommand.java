package net.minecraft.server.integrated.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.HttpUtil;

public class PublishCommand {
    private static final SimpleCommandExceptionType COULD_NOT_PUBLISH_EXCEPTION = new SimpleCommandExceptionType(
        "commands.publish.failed", "Unable to host multiplayer game"
    );
    private static final ParameterizedCommandExceptionType ALREADY_PUBLISHED_EXCEPTION = new ParameterizedCommandExceptionType(
        "commands.publish.alreadyPublished", "Multiplayer game is already hosted on port ${port}", "port"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("publish")
                .requires(commandSourceStack -> commandSourceStack.getServer().isSingleplayer() && commandSourceStack.hasPermissions(4))
                .executes(commandContext -> publish(commandContext.getSource(), HttpUtil.getLocalPort()))
                .then(
                    CommandManager.argument("port", IntegerArgumentType.integer(0, 65535))
                        .executes(commandContext -> publish(commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "port")))
                )
        );
    }

    private static int publish(CommandSourceStack commandSourceStack, int i) throws CommandSyntaxException {
        if (commandSourceStack.getServer().isPublished()) {
            throw ALREADY_PUBLISHED_EXCEPTION.create(commandSourceStack.getServer().getServerPort());
        }

        if (!commandSourceStack.getServer().publish(commandSourceStack.getServer().getDefaultGameMode(), false, i)) {
            throw COULD_NOT_PUBLISH_EXCEPTION.create();
        }

        commandSourceStack.sendSuccess(new TranslatableText("commands.publish.success", i), true);
        return i;
    }
}

