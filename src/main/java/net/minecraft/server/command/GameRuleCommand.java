package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRules;

public class GameRuleCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "gamerule";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.gamerule.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        GameRules gameRules = this.getGameRules(minecraftServer);
        String string = strings.length > 0 ? strings[0] : "";
        String string2 = strings.length > 1 ? parseString(strings, 1) : "";
        switch (strings.length) {
            case 0:
                commandSource.sendMessage(new LiteralText(listArgs(gameRules.getAll())));
                break;
            case 1:
                if (!gameRules.contains(string)) {
                    throw new CommandException("commands.gamerule.norule", string);
                }

                String string3 = gameRules.get(string);
                commandSource.sendMessage(new LiteralText(string).append(" = ").append(string3));
                commandSource.addResult(CommandResults.Type.QUERY_RESULT, gameRules.getInt(string));
                break;
            default:
                if (gameRules.isType(string, GameRules.Type.BOOLEAN_VALUE) && !"true".equals(string2) && !"false".equals(string2)) {
                    throw new CommandException("commands.generic.boolean.invalid", string2);
                }

                gameRules.set(string, string2);
                dispatchEntityEvent(gameRules, string, minecraftServer);
                sendSuccess(commandSource, this, "commands.gamerule.success", string, string2);
        }
    }

    public static void dispatchEntityEvent(GameRules gameRules, String string, MinecraftServer minecraftServer) {
        if ("reducedDebugInfo".equals(string)) {
            byte b = (byte)(gameRules.getBoolean(string) ? 22 : 23);

            for (ServerPlayerEntity serverPlayerEntity : minecraftServer.getPlayerManager().getAll()) {
                serverPlayerEntity.networkHandler.sendPacket(new EntityEventS2CPacket(serverPlayerEntity, b));
            }
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        if (strings.length == 1) {
            return suggestMatching(strings, this.getGameRules(minecraftServer).getAll());
        }

        if (strings.length == 2) {
            GameRules gameRules = this.getGameRules(minecraftServer);
            if (gameRules.isType(strings[0], GameRules.Type.BOOLEAN_VALUE)) {
                return suggestMatching(strings, "true", "false");
            }

            if (gameRules.isType(strings[0], GameRules.Type.FUNCTION)) {
                return suggestMatching(strings, minecraftServer.getFunctions().getAll().keySet());
            }
        }

        return Collections.emptyList();
    }

    private GameRules getGameRules(MinecraftServer minecraftServer) {
        return minecraftServer.getWorld(0).getGameRules();
    }
}

