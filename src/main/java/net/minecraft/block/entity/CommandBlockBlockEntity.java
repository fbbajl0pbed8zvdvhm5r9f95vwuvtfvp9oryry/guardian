package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.BlockEntityUpdatePacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandHandler;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public class CommandBlockBlockEntity extends BlockEntity implements CommandSource {
    private int successCount;
    private String command = "";
    private String name = "@";

    public void setCommand(String var1) {
        this.command = var1;
        this.markDirty();
    }

    @Environment(EnvType.CLIENT)
    public String getCommand() {
        return this.command;
    }

    public int run(World var1) {
        if (var1.isMultiplayer) {
            return 0;
        } else {
            MinecraftServer var2 = MinecraftServer.getInstance();
            if (var2 != null && var2.areCommandBlocksEnabled()) {
                CommandHandler var3 = var2.getCommandHandler();
                return var3.run(this, this.command);
            } else {
                return 0;
            }
        }
    }

    @Override
    public String getCommandSourceName() {
        return this.name;
    }

    public void setName(String var1) {
        this.name = var1;
    }

    @Override
    public void sendMessage(Text var1) {
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return var1 <= 2;
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        var1.putString("Command", this.command);
        var1.putInt("SuccessCount", this.successCount);
        var1.putString("CustomName", this.name);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.command = var1.getString("Command");
        this.successCount = var1.getInt("SuccessCount");
        if (var1.contains("CustomName")) {
            this.name = var1.getString("CustomName");
        }
    }

    @Override
    public Vec3i getCommandSourceBlockPos() {
        return new Vec3i(this.x, this.y, this.z);
    }

    @Override
    public World getCommandSourceWorld() {
        return this.getWorld();
    }

    @Override
    public Packet createUpdatePacket() {
        NbtCompound var1 = new NbtCompound();
        this.writeNbt(var1);
        return new BlockEntityUpdatePacket(this.x, this.y, this.z, 2, var1);
    }

    public int getSuccessCount() {
        return this.successCount;
    }

    public void setSuccessCount(int var1) {
        this.successCount = var1;
    }
}

