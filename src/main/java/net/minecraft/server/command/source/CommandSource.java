package net.minecraft.server.command.source;

import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public interface CommandSource {
    String getName();

    Text getDisplayName();

    void sendMessage(Text text);

    boolean canUseCommand(int i, String string);

    Vec3i getCommandSourceBlockPos();

    World getCommandSourceWorld();
}

