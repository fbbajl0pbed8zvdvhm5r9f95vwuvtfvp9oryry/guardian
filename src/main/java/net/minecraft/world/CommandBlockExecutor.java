package net.minecraft.world;

import io.netty.buffer.ByteBuf;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1983;
import net.minecraft.command.CommandSource;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandRegistryProvider;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;

public abstract class CommandBlockExecutor implements CommandSource {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("HH:mm:ss");
    private int successCount;
    private boolean trackOutput = true;
    private Text lastOutput = null;
    private String command = "";
    private String name = "@";

    public int getSuccessCount() {
        return this.successCount;
    }

    public Text getLastOutput() {
        return this.lastOutput;
    }

    public void toNbt(NbtCompound var1) {
        var1.putString("Command", this.command);
        var1.putInt("SuccessCount", this.successCount);
        var1.putString("CustomName", this.name);
        if (this.lastOutput != null) {
            var1.putString("LastOutput", class_1983.method_7476(this.lastOutput));
        }

        var1.putBoolean("TrackOutput", this.trackOutput);
    }

    public void fromNbt(NbtCompound var1) {
        this.command = var1.getString("Command");
        this.successCount = var1.getInt("SuccessCount");
        if (var1.contains("CustomName", 8)) {
            this.name = var1.getString("CustomName");
        }

        if (var1.contains("LastOutput", 8)) {
            this.lastOutput = class_1983.method_7479(var1.getString("LastOutput"));
        }

        if (var1.contains("TrackOutput", 1)) {
            this.trackOutput = var1.getBoolean("TrackOutput");
        }
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return var1 <= 2;
    }

    public void setCommand(String var1) {
        this.command = var1;
    }

    public String getCommand() {
        return this.command;
    }

    public void execute(World var1) {
        if (var1.isClient) {
            this.successCount = 0;
        }

        MinecraftServer var2 = MinecraftServer.getServer();
        if (var2 != null && var2.areCommandBlocksEnabled()) {
            CommandRegistryProvider var3 = var2.getCommandManager();
            this.successCount = var3.execute(this, this.command);
        } else {
            this.successCount = 0;
        }
    }

    @Override
    public String getTranslationKey() {
        return this.name;
    }

    @Override
    public Text getName() {
        return new LiteralText(this.getTranslationKey());
    }

    public void setName(String var1) {
        this.name = var1;
    }

    @Override
    public void sendMessage(Text var1) {
        if (this.trackOutput && this.getWorld() != null && !this.getWorld().isClient) {
            this.lastOutput = new LiteralText("[" + DATE_FORMAT.format(new Date()) + "] ").append(var1);
            this.markDirty();
        }
    }

    public abstract void markDirty();

    @Environment(EnvType.CLIENT)
    public abstract int getType();

    @Environment(EnvType.CLIENT)
    public abstract void writeEntityId(ByteBuf byteBuf);

    public void setLastOutput(Text var1) {
        this.lastOutput = var1;
    }
}

