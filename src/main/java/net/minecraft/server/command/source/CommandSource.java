package net.minecraft.server.command.source;

import net.minecraft.util.math.Vec3i;

public interface CommandSource {
    String getCommandSourceName();

    void sendMessage(String string);

    boolean canUseCommand(int i, String string);

    String sendMessage(String string, Object... objects);

    Vec3i getCommandSourceBlockPos();
}

