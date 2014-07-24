package net.minecraft.server.command.source;

import io.netty.buffer.ByteBuf;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandHandler;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.Text__Serializer;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.world.World;

public abstract class CommandExecutor implements CommandSource {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("HH:mm:ss");
    private int successCount;
    private boolean trackOutput = true;
    private Text lastOutput = null;
    private String command = "";
    private String name = "@";
    private final CommandResults results = new CommandResults();

    public int getSuccessCount() {
        return this.successCount;
    }

    public Text getLastOutput() {
        return this.lastOutput;
    }

    public void writeNbt(NbtCompound var1) {
        var1.putString("Command", this.command);
        var1.putInt("SuccessCount", this.successCount);
        var1.putString("CustomName", this.name);
        var1.putBoolean("TrackOutput", this.trackOutput);
        if (this.lastOutput != null && this.trackOutput) {
            var1.putString("LastOutput", Text__Serializer.toJson(this.lastOutput));
        }

        this.results.writeNbt(var1);
    }

    public void readNbt(NbtCompound var1) {
        this.command = var1.getString("Command");
        this.successCount = var1.getInt("SuccessCount");
        if (var1.contains("CustomName", 8)) {
            this.name = var1.getString("CustomName");
        }

        if (var1.contains("TrackOutput", 1)) {
            this.trackOutput = var1.getBoolean("TrackOutput");
        }

        if (var1.contains("LastOutput", 8) && this.trackOutput) {
            this.lastOutput = Text__Serializer.fromJson(var1.getString("LastOutput"));
        }

        this.results.readNbt(var1);
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        return var1 <= 2;
    }

    public void setCommand(String var1) {
        this.command = var1;
        this.successCount = 0;
    }

    public String getCommand() {
        return this.command;
    }

    public void run(World var1) {
        if (var1.isClient) {
            this.successCount = 0;
        }

        MinecraftServer var2 = MinecraftServer.getInstance();
        if (var2 != null && var2.hasGameDirectory() && var2.areCommandBlocksEnabled()) {
            CommandHandler var3 = var2.getCommandHandler();

            try {
                this.lastOutput = null;
                this.successCount = var3.run(this, this.command);
            } catch (Throwable var7) {
                CrashReport var5 = CrashReport.of(var7, "Executing command block");
                CrashReportCategory var6 = var5.addCategory("Command to be executed");
                var6.add("Command", new CommandExecutor__49466204(this));
                var6.add("Name", new CommandExecutor__98411100(this));
                throw new CrashException(var5);
            }
        } else {
            this.successCount = 0;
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
        if (this.trackOutput && this.getCommandSourceWorld() != null && !this.getCommandSourceWorld().isClient) {
            this.lastOutput = new LiteralText("[" + DATE_FORMAT.format(new Date()) + "] ").append(var1);
            this.markDirty();
        }
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        MinecraftServer var1 = MinecraftServer.getInstance();
        return var1 == null || !var1.hasGameDirectory() || var1.worlds[0].getGameRules().getBoolean("commandBlockOutput");
    }

    @Override
    public void addResult(CommandResults__Type var1, int var2) {
        this.results.add(this, var1, var2);
    }

    public abstract void markDirty();

    @Environment(EnvType.CLIENT)
    public abstract int getType();

    @Environment(EnvType.CLIENT)
    public abstract void writeInfo(ByteBuf byteBuf);

    public void setLastOutput(Text var1) {
        this.lastOutput = var1;
    }

    public void setTrackOutput(boolean var1) {
        this.trackOutput = var1;
    }

    public boolean trackOutput() {
        return this.trackOutput;
    }

    public boolean openScreen(PlayerEntity var1) {
        if (!var1.abilities.creativeMode) {
            return false;
        }

        if (var1.getCommandSourceWorld().isClient) {
            var1.openCommandBlockMenu(this);
        }

        return true;
    }

    public CommandResults getResults() {
        return this.results;
    }
}

