package net.minecraft.world;

import io.netty.buffer.ByteBuf;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1983;
import net.minecraft.class_2599;
import net.minecraft.class_4602;
import net.minecraft.class_4603;
import net.minecraft.command.CommandSource;
import net.minecraft.command.CommandStats;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandRegistryProvider;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;

public abstract class CommandBlockExecutor implements CommandSource {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("HH:mm:ss");
    private int successCount;
    private boolean trackOutput = true;
    private Text lastOutput = null;
    private String command = "";
    private String name = "@";
    private final CommandStats commandStats = new CommandStats();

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
        var1.putBoolean("TrackOutput", this.trackOutput);
        if (this.lastOutput != null && this.trackOutput) {
            var1.putString("LastOutput", class_1983.method_7476(this.lastOutput));
        }

        this.commandStats.toNbt(var1);
    }

    public void fromNbt(NbtCompound var1) {
        this.command = var1.getString("Command");
        this.successCount = var1.getInt("SuccessCount");
        if (var1.contains("CustomName", 8)) {
            this.name = var1.getString("CustomName");
        }

        if (var1.contains("TrackOutput", 1)) {
            this.trackOutput = var1.getBoolean("TrackOutput");
        }

        if (var1.contains("LastOutput", 8) && this.trackOutput) {
            this.lastOutput = class_1983.method_7479(var1.getString("LastOutput"));
        }

        this.commandStats.fromNbt(var1);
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

    public void execute(World var1) {
        if (var1.isClient) {
            this.successCount = 0;
        }

        MinecraftServer var2 = MinecraftServer.getServer();
        if (var2 != null && var2.hasGameDir() && var2.areCommandBlocksEnabled()) {
            CommandRegistryProvider var3 = var2.getCommandManager();

            try {
                this.lastOutput = null;
                this.successCount = var3.execute(this, this.command);
            } catch (Throwable var7) {
                CrashReport var5 = CrashReport.create(var7, "Executing command block");
                CrashReportSection var6 = var5.addElement("Command to be executed");
                var6.add("Command", new class_4602(this));
                var6.add("Name", new class_4603(this));
                throw new CrashException(var5);
            }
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

    @Override
    public boolean sendCommandFeedback() {
        MinecraftServer var1 = MinecraftServer.getServer();
        return var1 == null || !var1.hasGameDir() || var1.worlds[0].getGameRules().getBoolean("commandBlockOutput");
    }

    @Override
    public void method_10786(class_2599 var1, int var2) {
        this.commandStats.method_10792(this, var1, var2);
    }

    public abstract void markDirty();

    @Environment(EnvType.CLIENT)
    public abstract int getType();

    @Environment(EnvType.CLIENT)
    public abstract void writeEntityId(ByteBuf byteBuf);

    public void setLastOutput(Text var1) {
        this.lastOutput = var1;
    }

    public void setTrackOutput(boolean var1) {
        this.trackOutput = var1;
    }

    public boolean isTrackingOutput() {
        return this.trackOutput;
    }

    public boolean interact(PlayerEntity var1) {
        if (!var1.abilities.creativeMode) {
            return false;
        }

        if (var1.getWorld().isClient) {
            var1.openCommandBlockScreen(this);
        }

        return true;
    }

    public CommandStats getCommandStats() {
        return this.commandStats;
    }
}

