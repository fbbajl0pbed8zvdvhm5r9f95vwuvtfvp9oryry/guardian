package net.minecraft.server.command.source;

import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class CommandSourceStack implements CommandSource {
    private final CommandSource source;
    @Nullable
    private final Vec3d pos;
    @Nullable
    private final BlockPos blockPos;
    @Nullable
    private final Integer permissions;
    @Nullable
    private final Entity entity;
    @Nullable
    private final Boolean sendCommandFeedback;

    public CommandSourceStack(
        CommandSource commandSource,
        @Nullable Vec3d vec3d,
        @Nullable BlockPos blockPos,
        @Nullable Integer integer,
        @Nullable Entity entity,
        @Nullable Boolean boolean_
    ) {
        this.source = commandSource;
        this.pos = vec3d;
        this.blockPos = blockPos;
        this.permissions = integer;
        this.entity = entity;
        this.sendCommandFeedback = boolean_;
    }

    public static CommandSourceStack of(CommandSource commandSource) {
        return commandSource instanceof CommandSourceStack
            ? (CommandSourceStack)commandSource
            : new CommandSourceStack(commandSource, null, null, null, null, null);
    }

    public CommandSourceStack withEntity(Entity entity, Vec3d vec3d) {
        return this.entity == entity && Objects.equals(this.pos, vec3d)
            ? this
            : new CommandSourceStack(this.source, vec3d, new BlockPos(vec3d), this.permissions, entity, this.sendCommandFeedback);
    }

    public CommandSourceStack withPermissions(int i) {
        return this.permissions != null && this.permissions <= i
            ? this
            : new CommandSourceStack(this.source, this.pos, this.blockPos, i, this.entity, this.sendCommandFeedback);
    }

    public CommandSourceStack withFeedback(boolean bl) {
        return this.sendCommandFeedback == null || this.sendCommandFeedback && !bl
            ? new CommandSourceStack(this.source, this.pos, this.blockPos, this.permissions, this.entity, bl)
            : this;
    }

    public CommandSourceStack withPos() {
        return this.pos != null
            ? this
            : new CommandSourceStack(
                this.source, this.getCommandSourcePos(), this.getCommandSourceBlockPos(), this.permissions, this.entity, this.sendCommandFeedback
            );
    }

    @Override
    public String getName() {
        return this.entity != null ? this.entity.getName() : this.source.getName();
    }

    @Override
    public Text getDisplayName() {
        return this.entity != null ? this.entity.getDisplayName() : this.source.getDisplayName();
    }

    @Override
    public void sendMessage(Text text) {
        if (this.sendCommandFeedback == null || this.sendCommandFeedback) {
            this.source.sendMessage(text);
        }
    }

    @Override
    public boolean canUseCommand(int i, String string) {
        return this.permissions != null && this.permissions < i ? false : this.source.canUseCommand(i, string);
    }

    @Override
    public BlockPos getCommandSourceBlockPos() {
        if (this.blockPos != null) {
            return this.blockPos;
        } else {
            return this.entity != null ? this.entity.getCommandSourceBlockPos() : this.source.getCommandSourceBlockPos();
        }
    }

    @Override
    public Vec3d getCommandSourcePos() {
        if (this.pos != null) {
            return this.pos;
        } else {
            return this.entity != null ? this.entity.getCommandSourcePos() : this.source.getCommandSourcePos();
        }
    }

    @Override
    public World getCommandSourceWorld() {
        return this.entity != null ? this.entity.getCommandSourceWorld() : this.source.getCommandSourceWorld();
    }

    @Nullable
    @Override
    public Entity asEntity() {
        return this.entity != null ? this.entity.asEntity() : this.source.asEntity();
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return this.sendCommandFeedback != null ? this.sendCommandFeedback : this.source.sendCommandSuccessToOps();
    }

    @Override
    public void addResult(CommandResults.Type type, int i) {
        if (this.entity != null) {
            this.entity.addResult(type, i);
        } else {
            this.source.addResult(type, i);
        }
    }

    @Nullable
    @Override
    public MinecraftServer getServer() {
        return this.source.getServer();
    }
}

