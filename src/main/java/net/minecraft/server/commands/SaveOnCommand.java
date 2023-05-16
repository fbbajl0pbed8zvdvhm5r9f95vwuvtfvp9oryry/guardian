package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.Iterator;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

public class SaveOnCommand {
    private static final SimpleCommandExceptionType ERROR_ALREADY_ON = new SimpleCommandExceptionType(Component.translatable("commands.save.alreadyOn"));

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("save-on").requires((commandSourceStack) -> {
            return commandSourceStack.hasPermission(4);
        })).executes((commandContext) -> {
            CommandSourceStack commandSourceStack = (CommandSourceStack)commandContext.getSource();
            boolean bl = false;
            Iterator var3 = commandSourceStack.getServer().getAllLevels().iterator();

            while(var3.hasNext()) {
                ServerLevel serverLevel = (ServerLevel)var3.next();
                if (serverLevel != null && serverLevel.noSave) {
                    serverLevel.noSave = false;
                    bl = true;
                }
            }

            if (!bl) {
                throw ERROR_ALREADY_ON.create();
            } else {
                commandSourceStack.sendSuccess(() -> {
                    return Component.translatable("commands.save.enabled");
                }, true);
                return 1;
            }
        }));
    }
}

