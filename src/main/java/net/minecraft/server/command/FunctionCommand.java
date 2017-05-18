package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.EntityNotFoundException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class FunctionCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "function";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.function.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length != 1 && strings.length != 3) {
            throw new IncorrectUsageException("commands.function.usage");
        }

        Identifier identifier = new Identifier(strings[0]);
        CommandFunction commandFunction = minecraftServer.getFunctions().get(identifier);
        if (commandFunction == null) {
            throw new CommandException("commands.function.unknown", identifier);
        }

        if (strings.length == 3) {
            String string = strings[1];
            boolean bl;
            if ("if".equals(string)) {
                bl = true;
            } else {
                if (!"unless".equals(string)) {
                    throw new IncorrectUsageException("commands.function.usage");
                }

                bl = false;
            }

            boolean bl4 = false;

            try {
                parseEntity(minecraftServer, commandSource, strings[2]);
                bl4 = true;
            } catch (EntityNotFoundException var10) {
            }

            if (bl != bl4) {
                commandSource.sendMessage(new TranslatableText("commands.function.skipped", identifier));
                return;
            }
        }

        int i = minecraftServer.getFunctions().run(commandFunction, CommandSourceStack.of(commandSource).withPos().withPermissions(2).withFeedback(false));
        sendSuccess(commandSource, this, "commands.function.success", identifier, i);
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, minecraftServer.getFunctions().getAll().keySet());
        } else if (strings.length == 2) {
            return suggestMatching(strings, "if", "unless");
        } else {
            return strings.length == 3 ? suggestMatching(strings, minecraftServer.getPlayerNames()) : Collections.emptyList();
        }
    }
}

