package net.minecraft.server.command.source;

import io.netty.buffer.ByteBuf;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.world.World;

public abstract class CommandExecutor implements CommandSource {
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("HH:mm:ss");
    private long lastExecution = -1L;
    private boolean updateLastExecution = true;
    private int successCount;
    private boolean trackOutput = true;
    private Text lastOutput;
    private String command = "";
    private String name = "@";
    private final CommandResults results = new CommandResults();

    public int getSuccessCount() {
        return this.successCount;
    }

    public void setSuccessCount(int i) {
        this.successCount = i;
    }

    public Text getLastOutput() {
        return this.lastOutput == null ? new LiteralText("") : this.lastOutput;
    }

    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putString("Command", this.command);
        nbtCompound.putInt("SuccessCount", this.successCount);
        nbtCompound.putString("CustomName", this.name);
        nbtCompound.putBoolean("TrackOutput", this.trackOutput);
        if (this.lastOutput != null && this.trackOutput) {
            nbtCompound.putString("LastOutput", Text.Serializer.toJson(this.lastOutput));
        }

        nbtCompound.putBoolean("UpdateLastExecution", this.updateLastExecution);
        if (this.updateLastExecution && this.lastExecution > 0L) {
            nbtCompound.putLong("LastExecution", this.lastExecution);
        }

        this.results.writeNbt(nbtCompound);
        return nbtCompound;
    }

    public void readNbt(NbtCompound nbtCompound) {
        this.command = nbtCompound.getString("Command");
        this.successCount = nbtCompound.getInt("SuccessCount");
        if (nbtCompound.contains("CustomName", 8)) {
            this.name = nbtCompound.getString("CustomName");
        }

        if (nbtCompound.contains("TrackOutput", 1)) {
            this.trackOutput = nbtCompound.getBoolean("TrackOutput");
        }

        if (nbtCompound.contains("LastOutput", 8) && this.trackOutput) {
            try {
                this.lastOutput = Text.Serializer.fromJson(nbtCompound.getString("LastOutput"));
            } catch (Throwable throwable) {
                this.lastOutput = new LiteralText(throwable.getMessage());
            }
        } else {
            this.lastOutput = null;
        }

        if (nbtCompound.contains("UpdateLastExecution")) {
            this.updateLastExecution = nbtCompound.getBoolean("UpdateLastExecution");
        }

        if (this.updateLastExecution && nbtCompound.contains("LastExecution")) {
            this.lastExecution = nbtCompound.getLong("LastExecution");
        } else {
            this.lastExecution = -1L;
        }

        this.results.readNbt(nbtCompound);
    }

    @Override
    public boolean canUseCommand(int i, String string) {
        return i <= 2;
    }

    public void setCommand(String string) {
        this.command = string;
        this.successCount = 0;
    }

    public String getCommand() {
        return this.command;
    }

    public boolean run(World world) {
        if (world.isClient || world.getTime() == this.lastExecution) {
            return false;
        }

        if ("Searge".equalsIgnoreCase(this.command)) {
            this.lastOutput = new LiteralText("#itzlipofutzli");
            this.successCount = 1;
            return true;
        }

        MinecraftServer minecraftServer = this.getServer();
        if (minecraftServer != null && minecraftServer.hasGameDirectory() && minecraftServer.areCommandBlocksEnabled()) {
            try {
                this.lastOutput = null;
                this.successCount = minecraftServer.getCommandHandler().run(this, this.command);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Executing command block");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Command to be executed");
                crashReportCategory.add("Command", new CrashReportDetail<String>() {
                    public String call() throws Exception {
                        return CommandExecutor.this.getCommand();
                    }
                });
                crashReportCategory.add("Name", new CrashReportDetail<String>() {
                    public String call() throws Exception {
                        return CommandExecutor.this.getName();
                    }
                });
                throw new CrashException(crashReport);
            }
        } else {
            this.successCount = 0;
        }

        if (this.updateLastExecution) {
            this.lastExecution = world.getTime();
        } else {
            this.lastExecution = -1L;
        }

        return true;
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public Text getDisplayName() {
        return new LiteralText(this.getName());
    }

    public void setName(String string) {
        this.name = string;
    }

    @Override
    public void sendMessage(Text text) {
        if (this.trackOutput && this.getCommandSourceWorld() != null && !this.getCommandSourceWorld().isClient) {
            this.lastOutput = new LiteralText("[" + DATE_FORMAT.format(new Date()) + "] ").append(text);
            this.markDirty();
        }
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        MinecraftServer minecraftServer = this.getServer();
        return minecraftServer == null || !minecraftServer.hasGameDirectory() || minecraftServer.worlds[0].getGameRules().getBoolean("commandBlockOutput");
    }

    @Override
    public void addResult(CommandResults.Type type, int i) {
        this.results.add(this.getServer(), this, type, i);
    }

    public abstract void markDirty();

    @Environment(EnvType.CLIENT)
    public abstract int getType();

    @Environment(EnvType.CLIENT)
    public abstract void writeInfo(ByteBuf byteBuf);

    public void setLastOutput(@Nullable Text text) {
        this.lastOutput = text;
    }

    public void setTrackOutput(boolean bl) {
        this.trackOutput = bl;
    }

    public boolean trackOutput() {
        return this.trackOutput;
    }

    public boolean openScreen(PlayerEntity playerEntity) {
        if (!playerEntity.canUseMasterBlocks()) {
            return false;
        }

        if (playerEntity.getCommandSourceWorld().isClient) {
            playerEntity.openCommandBlockMinecartMenu(this);
        }

        return true;
    }

    public CommandResults getResults() {
        return this.results;
    }
}

