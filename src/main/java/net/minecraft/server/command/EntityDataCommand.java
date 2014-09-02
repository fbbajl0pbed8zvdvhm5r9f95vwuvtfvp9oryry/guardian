package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public class EntityDataCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "entitydata";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.entitydata.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 2) {
            throw new IncorrectUsageException("commands.entitydata.usage");
        }

        Entity var3 = getEntity(var1, var2[0]);
        if (var3 instanceof PlayerEntity) {
            throw new CommandException("commands.entitydata.noPlayers", var3.getName());
        }

        NbtCompound var4 = new NbtCompound();
        var3.writePlayerData(var4);
        NbtCompound var5 = (NbtCompound)var4.copy();

        NbtCompound var6;
        try {
            var6 = StringNbtReader.parse(method_4635(var1, var2, 1).asUnformattedString());
        } catch (NbtException var8) {
            throw new CommandException("commands.entitydata.tagError", var8.getMessage());
        }

        var6.remove("UUIDMost");
        var6.remove("UUIDLeast");
        var4.copyFrom(var6);
        if (var4.equals(var5)) {
            throw new CommandException("commands.entitydata.failed", var4.toString());
        }

        var3.fromNbt(var4);
        run(var1, this, "commands.entitydata.success", var4.toString());
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? method_2894(var2, MinecraftServer.getServer().getPlayerNames()) : null;
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

