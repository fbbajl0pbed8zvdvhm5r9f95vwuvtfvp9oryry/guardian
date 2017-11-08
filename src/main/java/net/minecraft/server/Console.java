package net.minecraft.server;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

@Environment(EnvType.SERVER)
public class Console implements CommandSource {
    private final StringBuffer text = new StringBuffer();
    private final MinecraftServer server;

    public Console(MinecraftServer minecraftServer) {
        this.server = minecraftServer;
    }

    public void destroy() {
        this.text.setLength(0);
    }

    public String getTextAsString() {
        return this.text.toString();
    }

    public CommandSourceStack createCommandSourceStack() {
        return new CommandSourceStack(this, Vec3d.ZERO, this.server.getWorld(0), 4, "Recon", new LiteralText("Rcon"), this.server, null);
    }

    @Override
    public void sendMessage(Text text) {
        this.text.append(text.getString());
    }

    @Override
    public boolean sendCommandSuccess() {
        return true;
    }

    @Override
    public boolean sendCommandFailure() {
        return true;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return this.server.broadcastRconToOps();
    }
}

