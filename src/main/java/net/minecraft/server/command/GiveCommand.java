package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.exception.PlayerNotFoundException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;

public class GiveCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "give";
    }

    @Override
    public String getUsage(CommandSource var1) {
        return var1.sendMessage("commands.give.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length >= 2) {
            PlayerEntity var3 = this.getPlayer(var2[0]);
            int var4 = parseInt(var1, var2[1], 1);
            int var5 = 1;
            int var6 = 0;
            if (Item.BY_ID[var4] == null) {
                throw new InvalidNumberException("commands.give.notFound", var4);
            }

            if (var2.length >= 3) {
                var5 = parseInt(var1, var2[2], 1, 64);
            }

            if (var2.length >= 4) {
                var6 = parseInt(var1, var2[3]);
            }

            ItemStack var7 = new ItemStack(var4, var5, var6);
            var3.dropItem(var7);
            sendSuccess(var1, "commands.give.success", Item.BY_ID[var4].getDisplayName(var7), var4, var5, var3.getName());
        } else {
            throw new IncorrectUsageException("commands.give.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 1 ? suggestMatching(var2, this.getPlayerNames()) : null;
    }

    protected PlayerEntity getPlayer(String var1) {
        ServerPlayerEntity var2 = MinecraftServer.getInstance().getPlayerManager().get(var1);
        if (var2 == null) {
            throw new PlayerNotFoundException();
        } else {
            return var2;
        }
    }

    protected String[] getPlayerNames() {
        return MinecraftServer.getInstance().getPlayerNames();
    }
}

