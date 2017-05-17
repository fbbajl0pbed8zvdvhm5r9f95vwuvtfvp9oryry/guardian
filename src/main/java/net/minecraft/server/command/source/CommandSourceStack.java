package net.minecraft.server.command.source;

import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CommandSourceStack implements CommandSource {
    private final CommandSource source;

    public CommandSourceStack(CommandSource commandSource) {
        this.source = of(commandSource);
    }

    public static CommandSource of(CommandSource commandSource) {
        CommandSource commandSource2 = commandSource;

        while (commandSource2 instanceof CommandSourceStack) {
            commandSource2 = ((CommandSourceStack)commandSource2).source;
        }

        return commandSource2;
    }

    @Override
    public String getName() {
        return this.source.getName();
    }

    @Override
    public Text getDisplayName() {
        return this.source.getDisplayName();
    }

    @Override
    public void sendMessage(Text text) {
        this.source.sendMessage(text);
    }

    @Override
    public boolean canUseCommand(int i, String string) {
        return this.source.canUseCommand(i, string);
    }

    @Override
    public BlockPos getCommandSourceBlockPos() {
        return this.source.getCommandSourceBlockPos();
    }

    @Override
    public Vec3d getCommandSourcePos() {
        return this.source.getCommandSourcePos();
    }

    @Override
    public World getCommandSourceWorld() {
        return this.source.getCommandSourceWorld();
    }

    @Nullable
    @Override
    public Entity asEntity() {
        return this.source.asEntity();
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return this.source.sendCommandSuccessToOps();
    }

    @Override
    public void addResult(CommandResults.Type type, int i) {
        this.source.addResult(type, i);
    }

    @Nullable
    @Override
    public MinecraftServer getServer() {
        return this.source.getServer();
    }
}

