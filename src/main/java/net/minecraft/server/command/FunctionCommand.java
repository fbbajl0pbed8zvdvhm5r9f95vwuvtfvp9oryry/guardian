package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.function.CommandFunction;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.Text;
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
    public void run(final MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length != 1) {
            throw new IncorrectUsageException("commands.function.usage");
        }

        Identifier identifier = new Identifier(strings[0]);
        CommandFunction commandFunction = minecraftServer.getFunctions().get(identifier);
        if (commandFunction == null) {
            throw new CommandException("commands.function.unknown", identifier);
        }

        int i = minecraftServer.getFunctions().run(commandFunction, new CommandSourceStack(commandSource) {
            @Override
            public void sendMessage(Text text) {
            }

            @Override
            public boolean sendCommandSuccessToOps() {
                return false;
            }

            @Override
            public boolean canUseCommand(int i, String string) {
                return super.canUseCommand(i, string) && minecraftServer.getFunctions().m_05877467().canUseCommand(i, string);
            }
        });
        sendSuccess(commandSource, this, "commands.function.success", identifier, i);
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, minecraftServer.getFunctions().getAll().keySet()) : Collections.emptyList();
    }
}

