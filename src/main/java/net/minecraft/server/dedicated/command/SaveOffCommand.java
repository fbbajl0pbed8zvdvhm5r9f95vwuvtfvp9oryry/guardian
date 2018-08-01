package net.minecraft.server.dedicated.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;

public class SaveOffCommand {
    private static final SimpleCommandExceptionType ALREADY_OFF_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("commands.save.alreadyOff"));

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("save-off").requires(commandSourceStack -> commandSourceStack.hasPermissions(4)).executes(commandContext -> {
                CommandSourceStack commandSourceStack = commandContext.getSource();
                boolean bl = false;

                for (ServerWorld serverWorld : commandSourceStack.getServer().getWorlds()) {
                    if (serverWorld != null && !serverWorld.savingDisabled) {
                        serverWorld.savingDisabled = true;
                        bl = true;
                    }
                }

                if (!bl) {
                    throw ALREADY_OFF_EXCEPTION.create();
                }

                commandSourceStack.sendSuccess(new TranslatableText("commands.save.disabled"), true);
                return 1;
            })
        );
    }
}

