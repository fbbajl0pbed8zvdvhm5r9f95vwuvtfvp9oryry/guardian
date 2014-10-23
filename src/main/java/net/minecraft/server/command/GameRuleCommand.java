package net.minecraft.server.command;

import java.util.List;
import net.minecraft.class_2166;
import net.minecraft.class_2599;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRuleManager;

public class GameRuleCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "gamerule";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.gamerule.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        GameRuleManager var3 = this.method_4124();
        String var4 = var2.length > 0 ? var2[0] : "";
        String var5 = var2.length > 1 ? method_10706(var2, 1) : "";
        switch (var2.length) {
            case 0:
                var1.sendMessage(new LiteralText(concat(var3.method_4670())));
                break;
            case 1:
                if (!var3.contains(var4)) {
                    throw new CommandException("commands.gamerule.norule", var4);
                }

                String var6 = var3.getString(var4);
                var1.sendMessage(new LiteralText(var4).append(" = ").append(var6));
                var1.method_10786(class_2599.QUERY_RESULT, var3.getInt(var4));
                break;
            default:
                if (var3.method_8474(var4, class_2166.BOOLEAN_VALUE) && !"true".equals(var5) && !"false".equals(var5)) {
                    throw new CommandException("commands.generic.boolean.invalid", var5);
                }

                var3.setGameRule(var4, var5);
                method_8831(var3, var4);
                run(var1, this, "commands.gamerule.success");
        }
    }

    public static void method_8831(GameRuleManager var0, String var1) {
        if ("reducedDebugInfo".equals(var1)) {
            int var2 = var0.getBoolean(var1) ? 22 : 23;

            for (ServerPlayerEntity var4 : MinecraftServer.getServer().getPlayerManager().getPlayers()) {
                var4.networkHandler.sendPacket(new EntityStatusS2CPacket(var4, (byte)var2));
            }
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_2894(var2, this.method_4124().method_4670());
        }

        if (var2.length == 2) {
            GameRuleManager var4 = this.method_4124();
            if (var4.method_8474(var2[0], class_2166.BOOLEAN_VALUE)) {
                return method_2894(var2, "true", "false");
            }
        }

        return null;
    }

    private GameRuleManager method_4124() {
        return MinecraftServer.getServer().getWorld(0).getGameRules();
    }
}

