package net.minecraft.server.command.source;

import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public interface CommandSource {
    String getName();

    Text getDisplayName();

    void sendMessage(Text text);

    boolean canUseCommand(int i, String string);

    BlockPos getCommandSourceBlockPos();

    World getCommandSourceWorld();

    Entity asEntity();

    boolean sendCommandSuccessToOps();
}

