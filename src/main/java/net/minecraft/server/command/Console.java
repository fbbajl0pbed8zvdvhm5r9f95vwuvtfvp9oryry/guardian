package net.minecraft.server.command;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.command.CommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.world.World;

public class Console implements CommandSource {
    private final StringBuffer text = new StringBuffer();
    private final MinecraftServer field_13901;

    public Console(MinecraftServer minecraftServer) {
        this.field_13901 = minecraftServer;
    }

    @Environment(EnvType.SERVER)
    public void destroy() {
        this.text.setLength(0);
    }

    @Override
    public void sendMessage(Text text) {
        this.text.append(text.asUnformattedString());
    }

    @Environment(EnvType.SERVER)
    public String getTextAsString() {
        return this.text.toString();
    }

    @Override
    public String getTranslationKey() {
        return "Rcon";
    }

    @Override
    public World getWorld() {
        return this.field_13901.getWorld();
    }

    @Override
    public boolean canUseCommand(int permissionLevel, String commandLiteral) {
        return true;
    }

    @Override
    public MinecraftServer getMinecraftServer() {
        return this.field_13901;
    }

    @Override
    public boolean sendCommandFeedback() {
        return true;
    }
}

