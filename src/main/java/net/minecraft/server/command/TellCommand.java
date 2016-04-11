package net.minecraft.server.command;

import java.util.Arrays;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class TellCommand extends AbstractCommand {
    @Override
    public List<String> getAliases() {
        return Arrays.asList("w", "msg");
    }

    @Override
    public String getName() {
        return "tell";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.message.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 2) {
            throw new IncorrectUsageException("commands.message.usage");
        }

        PlayerEntity playerEntity = parsePlayer(minecraftServer, commandSource, strings[0]);
        if (playerEntity == commandSource) {
            throw new PlayerNotFoundException("commands.message.sameTarget");
        }

        Text text = parseText(commandSource, strings, 1, !(commandSource instanceof PlayerEntity));
        TranslatableText translatableText = new TranslatableText("commands.message.display.incoming", commandSource.getDisplayName(), text.copy());
        TranslatableText translatableText2 = new TranslatableText("commands.message.display.outgoing", playerEntity.getDisplayName(), text.copy());
        translatableText.getStyle().setColor(Formatting.GRAY).setItalic(true);
        translatableText2.getStyle().setColor(Formatting.GRAY).setItalic(true);
        playerEntity.sendMessage(translatableText);
        commandSource.sendMessage(translatableText2);
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return suggestMatching(strings, minecraftServer.getPlayerNames());
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

