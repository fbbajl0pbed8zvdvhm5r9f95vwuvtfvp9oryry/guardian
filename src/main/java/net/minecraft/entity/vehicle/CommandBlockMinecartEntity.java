package net.minecraft.entity.vehicle;

import io.netty.buffer.ByteBuf;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.datafix.DataFixer;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.Schema;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class CommandBlockMinecartEntity extends MinecartEntity {
    private static final DataAttribute<String> COMMAND = SyncedData.registerSerializer(CommandBlockMinecartEntity.class, DataSerializers.STRING);
    private static final DataAttribute<Text> LAST_OUTPUT = SyncedData.registerSerializer(CommandBlockMinecartEntity.class, DataSerializers.TEXT);
    private final CommandExecutor executor = new CommandExecutor() {
        @Override
        public void markDirty() {
            CommandBlockMinecartEntity.this.getSyncedData().set(CommandBlockMinecartEntity.COMMAND, this.getCommand());
            CommandBlockMinecartEntity.this.getSyncedData().set(CommandBlockMinecartEntity.LAST_OUTPUT, this.getLastOutput());
        }

        @Environment(EnvType.CLIENT)
        @Override
        public int getType() {
            return 1;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public void writeInfo(ByteBuf byteBuf) {
            byteBuf.writeInt(CommandBlockMinecartEntity.this.getNetworkId());
        }

        @Override
        public BlockPos getCommandSourceBlockPos() {
            return new BlockPos(CommandBlockMinecartEntity.this.x, CommandBlockMinecartEntity.this.y + 0.5, CommandBlockMinecartEntity.this.z);
        }

        @Override
        public Vec3d getCommandSourcePos() {
            return new Vec3d(CommandBlockMinecartEntity.this.x, CommandBlockMinecartEntity.this.y, CommandBlockMinecartEntity.this.z);
        }

        @Override
        public World getCommandSourceWorld() {
            return CommandBlockMinecartEntity.this.world;
        }

        @Override
        public Entity asEntity() {
            return CommandBlockMinecartEntity.this;
        }

        @Override
        public MinecraftServer getServer() {
            return CommandBlockMinecartEntity.this.world.getServer();
        }
    };
    private int lastExecuted;

    public CommandBlockMinecartEntity(World world) {
        super(world);
    }

    public CommandBlockMinecartEntity(World world, double d, double e, double f) {
        super(world, d, e, f);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MinecartEntity.registerSchema(dataFixerUpper, CommandBlockMinecartEntity.class);
        dataFixerUpper.register(References.ENTITY, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                if (BlockEntity.getKey(CommandBlockBlockEntity.class).equals(new Identifier(nbtCompound.getString("id")))) {
                    nbtCompound.putString("id", "Control");
                    dataFixer.run(References.BLOCK_ENTITY, nbtCompound, i);
                    nbtCompound.putString("id", "MinecartCommandBlock");
                }

                return nbtCompound;
            }
        });
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.getSyncedData().register(COMMAND, "");
        this.getSyncedData().register(LAST_OUTPUT, new LiteralText(""));
    }

    @Override
    protected void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.executor.readNbt(nbtCompound);
        this.getSyncedData().set(COMMAND, this.getCommandExecutor().getCommand());
        this.getSyncedData().set(LAST_OUTPUT, this.getCommandExecutor().getLastOutput());
    }

    @Override
    protected void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        this.executor.writeNbt(nbtCompound);
    }

    @Override
    public MinecartEntity.Type getMinecartType() {
        return MinecartEntity.Type.COMMAND_BLOCK;
    }

    @Override
    public BlockState getDefaultDisplayBlock() {
        return Blocks.COMMAND_BLOCK.defaultState();
    }

    public CommandExecutor getCommandExecutor() {
        return this.executor;
    }

    @Override
    public void onActivatorRail(int i, int j, int k, boolean bl) {
        if (bl && this.ticks - this.lastExecuted >= 4) {
            this.getCommandExecutor().run(this.world);
            this.lastExecuted = this.ticks;
        }
    }

    @Override
    public boolean interact(PlayerEntity playerEntity, InteractionHand interactionHand) {
        this.executor.openScreen(playerEntity);
        return false;
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        super.onDataValueChanged(dataAttribute);
        if (LAST_OUTPUT.equals(dataAttribute)) {
            try {
                this.executor.setLastOutput(this.getSyncedData().get(LAST_OUTPUT));
            } catch (Throwable var3) {
            }
        } else if (COMMAND.equals(dataAttribute)) {
            this.executor.setCommand(this.getSyncedData().get(COMMAND));
        }
    }

    @Override
    public boolean requireOpForPlacingWithNbt() {
        return true;
    }
}

