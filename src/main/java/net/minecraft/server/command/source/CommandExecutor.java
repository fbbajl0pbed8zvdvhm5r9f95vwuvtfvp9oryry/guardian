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
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.LiteralText;
import net.minecraft.text.StringUtils;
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
    private Text name = new LiteralText("@");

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
        nbtCompound.putString("CustomName", Text.Serializer.toJson(this.name));
        nbtCompound.putBoolean("TrackOutput", this.trackOutput);
        if (this.lastOutput != null && this.trackOutput) {
            nbtCompound.putString("LastOutput", Text.Serializer.toJson(this.lastOutput));
        }

        nbtCompound.putBoolean("UpdateLastExecution", this.updateLastExecution);
        if (this.updateLastExecution && this.lastExecution > 0L) {
            nbtCompound.putLong("LastExecution", this.lastExecution);
        }

        return nbtCompound;
    }

    public void readNbt(NbtCompound nbtCompound) {
        this.command = nbtCompound.getString("Command");
        this.successCount = nbtCompound.getInt("SuccessCount");
        if (nbtCompound.contains("CustomName", 8)) {
            this.name = Text.Serializer.fromJson(nbtCompound.getString("CustomName"));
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

        this.successCount = 0;
        MinecraftServer minecraftServer = this.getWorld().getServer();
        if (minecraftServer != null
            && minecraftServer.hasGameDirectory()
            && minecraftServer.areCommandBlocksEnabled()
            && !StringUtils.isStringEmpty(this.command)) {
            try {
                this.lastOutput = null;
                CommandSourceStack commandSourceStack = this.createCommandSourceStack().withCallback((commandContext, bl, i) -> {
                    if (bl) {
                        this.successCount++;
                    }
                });
                minecraftServer.getCommandHandler().run(commandSourceStack, this.command);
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
                        return CommandExecutor.this.getName().getString();
                    }
                });
                throw new CrashException(crashReport);
            }
        }

        if (this.updateLastExecution) {
            this.lastExecution = world.getTime();
        } else {
            this.lastExecution = -1L;
        }

        return true;
    }

    public Text getName() {
        return this.name;
    }

    public void setName(Text text) {
        this.name = text;
    }

    @Override
    public void sendMessage(Text text) {
        if (this.trackOutput) {
            this.lastOutput = new LiteralText("[" + DATE_FORMAT.format(new Date()) + "] ").append(text);
            this.markDirty();
        }
    }

    public abstract ServerWorld getWorld();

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

    @Environment(EnvType.CLIENT)
    public boolean trackOutput() {
        return this.trackOutput;
    }

    public boolean openScreen(PlayerEntity playerEntity) {
        if (!playerEntity.canUseMasterBlocks()) {
            return false;
        }

        if (playerEntity.getSourceWorld().isClient) {
            playerEntity.openCommandBlockMinecartMenu(this);
        }

        return true;
    }

    public abstract CommandSourceStack createCommandSourceStack();

    @Override
    public boolean sendCommandSuccess() {
        return this.getWorld().getGameRules().getBoolean("sendCommandFeedback") && this.trackOutput;
    }

    @Override
    public boolean sendCommandFailure() {
        return this.trackOutput;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return this.getWorld().getGameRules().getBoolean("commandBlockOutput");
    }
}

