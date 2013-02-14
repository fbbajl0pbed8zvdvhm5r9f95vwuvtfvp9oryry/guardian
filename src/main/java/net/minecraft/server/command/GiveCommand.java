package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.entity.mob.player.ServerPlayerEntity;

public class GiveCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "give";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return var1.sendMessage("commands.give.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length >= 2) {
            ServerPlayerEntity var3 = parsePlayer(var1, var2[0]);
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
            ItemEntity var8 = var3.dropItem(var7);
            var8.pickUpDelay = 0;
            sendSuccess(var1, "commands.give.success", Item.BY_ID[var4].getDisplayName(var7), var4, var5, var3.getName());
        } else {
            throw new IncorrectUsageException("commands.give.usage");
        }
    }

    @Override
    public List<String> getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 1 ? suggestMatching(var2, this.getPlayerNames()) : null;
    }

    protected String[] getPlayerNames() {
        return MinecraftServer.getInstance().getPlayerNames();
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

