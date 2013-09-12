package net.minecraft.block.entity;

import java.text.SimpleDateFormat;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.BlockEntityUpdatePacket;
import net.minecraft.network.packet.Packet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandHandler;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public class CommandBlockBlockEntity extends BlockEntity implements CommandSource {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("HH:mm:ss");
    private int successCount;
    private boolean trackOutput = true;
    private Text lastOutput = null;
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
    public String getName() {
        return this.name;
    }

    @Override
    public Text getDisplayName() {
        return new LiteralText(this.getName());
    }

    public void setName(String var1) {
        this.name = var1;
    }

    @Override
    public void sendMessage(Text var1) {
        if (this.trackOutput && this.getWorld() != null && !this.getWorld().isMultiplayer) {
            this.lastOutput = new LiteralText("[" + DATE_FORMAT.format(new Date()) + "] ").append(var1);
            this.getWorld().notifyBlockChanged(this.x, this.y, this.z);
        }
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
        if (this.lastOutput != null) {
            var1.putString("LastOutput", Text__Serializer.toJson(this.lastOutput));
        }

        var1.putBoolean("TrackOutput", this.trackOutput);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        this.command = var1.getString("Command");
        this.successCount = var1.getInt("SuccessCount");
        if (var1.contains("CustomName", 8)) {
            this.name = var1.getString("CustomName");
        }

        if (var1.contains("LastOutput", 8)) {
            this.lastOutput = Text__Serializer.fromJson(var1.getString("LastOutput"));
        }

        if (var1.contains("TrackOutput", 1)) {
            this.trackOutput = var1.getBoolean("TrackOutput");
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

    @Environment(EnvType.CLIENT)
    public Text getLastOutput() {
        return this.lastOutput;
    }
}

