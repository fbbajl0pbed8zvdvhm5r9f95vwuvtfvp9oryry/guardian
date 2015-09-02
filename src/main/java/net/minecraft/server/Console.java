package net.minecraft.server;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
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
    public Text getDisplayName() {
        return new LiteralText(this.getName());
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
    public boolean canUseCommand(int i, String string) {
        return true;
    }

    @Override
    public void sendMessage(Text text) {
        this.text.append(text.getString());
    }

    @Override
    public Vec3d getCommandSourcePos() {
        return new Vec3d(0.0, 0.0, 0.0);
    }

    @Override
    public BlockPos getCommandSourceBlockPos() {
        return new BlockPos(0, 0, 0);
    }

    @Override
    public Entity asEntity() {
        return null;
    }

    @Override
    public World getCommandSourceWorld() {
        return this.server.getCommandSourceWorld();
    }

    @Override
    public void addResult(CommandResults.Type type, int i) {
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return true;
    }

    @Override
    public MinecraftServer getServer() {
        return this.server;
    }
}

