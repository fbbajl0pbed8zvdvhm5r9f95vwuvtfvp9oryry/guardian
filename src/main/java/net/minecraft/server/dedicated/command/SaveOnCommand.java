package net.minecraft.server.dedicated.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;

public class SaveOnCommand {
    private static final SimpleCommandExceptionType ALREADY_ON_EXCEPTION = new SimpleCommandExceptionType(
        "commands.save.alreadyOn", "Saving is already turned on."
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("save-on").requires(commandSourceStack -> commandSourceStack.hasPermissions(4)).executes(commandContext -> {
                CommandSourceStack commandSourceStack = commandContext.getSource();
                boolean bl = false;

                for (ServerWorld serverWorld : commandSourceStack.getServer().worlds) {
                    if (serverWorld != null && serverWorld.savingDisabled) {
                        serverWorld.savingDisabled = false;
                        bl = true;
                    }
                }

                if (!bl) {
                    throw ALREADY_ON_EXCEPTION.create();
                }

                commandSourceStack.sendSuccess(new TranslatableText("commands.save.enabled"), true);
                return 1;
            })
        );
    }
}

