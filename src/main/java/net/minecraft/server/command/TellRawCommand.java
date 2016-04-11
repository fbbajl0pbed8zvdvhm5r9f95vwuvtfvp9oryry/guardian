package net.minecraft.server.command;

import com.google.gson.JsonParseException;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.util.math.BlockPos;

public class TellRawCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "tellraw";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.tellraw.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 2) {
            throw new IncorrectUsageException("commands.tellraw.usage");
        }

        PlayerEntity playerEntity = parsePlayer(minecraftServer, commandSource, strings[0]);
        String string = parseString(strings, 1);

        try {
            Text text = Text.Serializer.fromJson(string);
            playerEntity.sendMessage(TextUtils.updateForEntity(commandSource, text, playerEntity));
        } catch (JsonParseException jsonParseException) {
            throw jsonException(jsonParseException);
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, minecraftServer.getPlayerNames()) : Collections.emptyList();
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 0;
    }
}

