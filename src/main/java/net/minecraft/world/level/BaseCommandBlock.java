package net.minecraft.world.level;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public abstract class BaseCommandBlock implements CommandSource {
    /**
     * The formatting for the timestamp on commands run.
     */
    private static final SimpleDateFormat TIME_FORMAT = new SimpleDateFormat("HH:mm:ss");
    private static final Component DEFAULT_NAME = new TextComponent("@");
    private long lastExecution = -1L;
    private boolean updateLastExecution = true;
    /**
     * The number of successful commands run. (used for redstone output)
     */
    private int successCount;
    private boolean trackOutput = true;
    /**
     * The previously run command.
     */
    @Nullable
    private Component lastOutput;
    /**
     * The command stored in the command block.
     */
    private String command = "";
    /**
     * The custom name of the command block. (defaults to "@")
     */
    private Component name = DEFAULT_NAME;

    /**
     * returns the successCount int.
     */
    public int getSuccessCount() {
        return this.successCount;
    }

    public void setSuccessCount(int successCount) {
        this.successCount = successCount;
    }

    /**
     * Returns the lastOutput.
     */
    public Component getLastOutput() {
        return this.lastOutput == null ? TextComponent.EMPTY : this.lastOutput;
    }

    public CompoundTag save(CompoundTag compound) {
        compound.putString("Command", this.command);
        compound.putInt("SuccessCount", this.successCount);
        compound.putString("CustomName", Component.Serializer.toJson(this.name));
        compound.putBoolean("TrackOutput", this.trackOutput);
        if (this.lastOutput != null && this.trackOutput) {
            compound.putString("LastOutput", Component.Serializer.toJson(this.lastOutput));
        }

        compound.putBoolean("UpdateLastExecution", this.updateLastExecution);
        if (this.updateLastExecution && this.lastExecution > 0L) {
            compound.putLong("LastExecution", this.lastExecution);
        }

        return compound;
    }

    /**
     * Reads NBT formatting and stored data into variables.
     */
    public void load(CompoundTag nbt) {
        this.command = nbt.getString("Command");
        this.successCount = nbt.getInt("SuccessCount");
        if (nbt.contains("CustomName", 8)) {
            this.setName(Component.Serializer.fromJson(nbt.getString("CustomName")));
        }

        if (nbt.contains("TrackOutput", 1)) {
            this.trackOutput = nbt.getBoolean("TrackOutput");
        }

        if (nbt.contains("LastOutput", 8) && this.trackOutput) {
            try {
                this.lastOutput = Component.Serializer.fromJson(nbt.getString("LastOutput"));
            } catch (Throwable throwable) {
                this.lastOutput = new TextComponent(throwable.getMessage());
            }
        } else {
            this.lastOutput = null;
        }

        if (nbt.contains("UpdateLastExecution")) {
            this.updateLastExecution = nbt.getBoolean("UpdateLastExecution");
        }

        if (this.updateLastExecution && nbt.contains("LastExecution")) {
            this.lastExecution = nbt.getLong("LastExecution");
        } else {
            this.lastExecution = -1L;
        }
    }

    /**
     * Sets the command.
     */
    public void setCommand(String command) {
        this.command = command;
        this.successCount = 0;
    }

    /**
     * Returns the command of the command block.
     */
    public String getCommand() {
        return this.command;
    }

    public boolean performCommand(Level level) {
        if (level.isClientSide || level.getGameTime() == this.lastExecution) {
            return false;
        }

        if ("Searge".equalsIgnoreCase(this.command)) {
            this.lastOutput = new TextComponent("#itzlipofutzli");
            this.successCount = 1;
            return true;
        }

        this.successCount = 0;
        MinecraftServer minecraftServer = this.getLevel().getServer();
        if (minecraftServer.isCommandBlockEnabled() && !StringUtil.isNullOrEmpty(this.command)) {
            try {
                this.lastOutput = null;
                CommandSourceStack commandSourceStack = this.createCommandSourceStack().withCallback((commandContext, bl, i) -> {
                    if (bl) {
                        this.successCount++;
                    }
                });
                minecraftServer.getCommands().performCommand(commandSourceStack, this.command);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Executing command block");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Command to be executed");
                crashReportCategory.setDetail("Command", this::getCommand);
                crashReportCategory.setDetail("Name", () -> this.getName().getString());
                throw new ReportedException(crashReport);
            }
        }

        if (this.updateLastExecution) {
            this.lastExecution = level.getGameTime();
        } else {
            this.lastExecution = -1L;
        }

        return true;
    }

    public Component getName() {
        return this.name;
    }

    public void setName(@Nullable Component name) {
        if (name != null) {
            this.name = name;
        } else {
            this.name = DEFAULT_NAME;
        }
    }

    /**
     * Send a chat message to the CommandSender
     */
    @Override
    public void sendMessage(Component component, UUID senderUUID) {
        if (this.trackOutput) {
            this.lastOutput = new TextComponent("[" + TIME_FORMAT.format(new Date()) + "] ").append(component);
            this.onUpdated();
        }
    }

    public abstract ServerLevel getLevel();

    public abstract void onUpdated();

    public void setLastOutput(@Nullable Component lastOutputMessage) {
        this.lastOutput = lastOutputMessage;
    }

    public void setTrackOutput(boolean shouldTrackOutput) {
        this.trackOutput = shouldTrackOutput;
    }

    @Environment(EnvType.CLIENT)
    public boolean isTrackOutput() {
        return this.trackOutput;
    }

    public InteractionResult usedBy(Player player) {
        if (!player.canUseGameMasterBlocks()) {
            return InteractionResult.PASS;
        }

        if (player.getCommandSenderWorld().isClientSide) {
            player.openMinecartCommandBlock(this);
        }

        return InteractionResult.sidedSuccess(player.level.isClientSide);
    }

    public abstract CommandSourceStack createCommandSourceStack();

    @Environment(EnvType.CLIENT)
    public abstract Vec3 getPosition();

    @Override
    public boolean acceptsSuccess() {
        return this.getLevel().getGameRules().getBoolean(GameRules.RULE_SENDCOMMANDFEEDBACK) && this.trackOutput;
    }

    @Override
    public boolean acceptsFailure() {
        return this.trackOutput;
    }

    @Override
    public boolean shouldInformAdmins() {
        return this.getLevel().getGameRules().getBoolean(GameRules.RULE_COMMANDBLOCKOUTPUT);
    }
}

