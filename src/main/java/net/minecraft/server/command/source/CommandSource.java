package net.minecraft.server.command.source;

import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public interface CommandSource {
    String getName();

    Text getDisplayName();

    void sendMessage(Text text);

    boolean canUseCommand(int i, String string);

    BlockPos getCommandSourceBlockPos();

    Vec3d getCommandSourcePos();

    World getCommandSourceWorld();

    @Nullable
    Entity asEntity();

    boolean sendCommandSuccessToOps();

    void addResult(CommandResults.Type type, int i);

    @Nullable
    MinecraftServer getServer();
}

