package net.minecraft.server;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class Console implements CommandSource {
    private final StringBuffer text = new StringBuffer();
    private final MinecraftServer server;

    public Console(MinecraftServer minecraftServer) {
        this.server = minecraftServer;
    }

    @Environment(EnvType.SERVER)
    public void destroy() {
        this.text.setLength(0);
    }

    @Override
    public void sendMessage(Text text) {
        this.text.append(text.getString());
    }

    @Environment(EnvType.SERVER)
    public String getTextAsString() {
        return this.text.toString();
    }

    @Override
    public String getName() {
        return "Rcon";
    }

    @Override
    public World getCommandSourceWorld() {
        return this.server.getCommandSourceWorld();
    }

    @Override
    public boolean canUseCommand(int i, String string) {
        return true;
    }

    @Override
    public MinecraftServer getServer() {
        return this.server;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return true;
    }
}

