package net.minecraft.block.entity;

import com.google.gson.JsonParseException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.SignUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class SignBlockEntity extends BlockEntity {
    public final Text[] lines = new Text[]{new LiteralText(""), new LiteralText(""), new LiteralText(""), new LiteralText("")};
    public int currentRow = -1;
    private boolean editable = true;
    private PlayerEntity player;
    private final CommandResults commandResults = new CommandResults();

    @Override
    public void writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);

        for (int i = 0; i < 4; i++) {
            String string = Text.Serializer.toJson(this.lines[i]);
            nbtCompound.putString("Text" + (i + 1), string);
        }

        this.commandResults.writeNbt(nbtCompound);
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.editable = false;
        super.readNbt(nbtCompound);
        CommandSource commandSource = new CommandSource() {
            @Override
            public String getName() {
                return "Sign";
            }

            @Override
            public Text getDisplayName() {
                return new LiteralText(this.getName());
            }

            @Override
            public void sendMessage(Text text) {
            }

            @Override
            public boolean canUseCommand(int i, String string) {
                return true;
            }

            @Override
            public BlockPos getCommandSourceBlockPos() {
                return SignBlockEntity.this.pos;
            }

            @Override
            public Vec3d getCommandSourcePos() {
                return new Vec3d(SignBlockEntity.this.pos.getX() + 0.5, SignBlockEntity.this.pos.getY() + 0.5, SignBlockEntity.this.pos.getZ() + 0.5);
            }

            @Override
            public World getCommandSourceWorld() {
                return SignBlockEntity.this.world;
            }

            @Override
            public Entity asEntity() {
                return null;
            }

            @Override
            public boolean sendCommandSuccessToOps() {
                return false;
            }

            @Override
            public void addResult(CommandResults.Type type, int i) {
            }
        };

        for (int i = 0; i < 4; i++) {
            String string = nbtCompound.getString("Text" + (i + 1));

            try {
                Text text = Text.Serializer.fromJson(string);

                try {
                    this.lines[i] = TextUtils.updateForEntity(commandSource, text, null);
                } catch (CommandException commandException) {
                    this.lines[i] = text;
                }
            } catch (JsonParseException jsonParseException) {
                this.lines[i] = new LiteralText(string);
            }
        }

        this.commandResults.readNbt(nbtCompound);
    }

    @Override
    public Packet createUpdatePacket() {
        Text[] texts = new Text[4];
        System.arraycopy(this.lines, 0, texts, 0, 4);
        return new SignUpdateS2CPacket(this.world, this.pos, texts);
    }

    public boolean isEditable() {
        return this.editable;
    }

    @Environment(EnvType.CLIENT)
    public void setEditable(boolean bl) {
        this.editable = bl;
        if (!bl) {
            this.player = null;
        }
    }

    public void setPlayer(PlayerEntity playerEntity) {
        this.player = playerEntity;
    }

    public PlayerEntity getPlayer() {
        return this.player;
    }

    public boolean onUse(final PlayerEntity playerEntity) {
        CommandSource commandSource = new CommandSource() {
            @Override
            public String getName() {
                return playerEntity.getName();
            }

            @Override
            public Text getDisplayName() {
                return playerEntity.getDisplayName();
            }

            @Override
            public void sendMessage(Text text) {
            }

            @Override
            public boolean canUseCommand(int i, String string) {
                return i <= 2;
            }

            @Override
            public BlockPos getCommandSourceBlockPos() {
                return SignBlockEntity.this.pos;
            }

            @Override
            public Vec3d getCommandSourcePos() {
                return new Vec3d(SignBlockEntity.this.pos.getX() + 0.5, SignBlockEntity.this.pos.getY() + 0.5, SignBlockEntity.this.pos.getZ() + 0.5);
            }

            @Override
            public World getCommandSourceWorld() {
                return playerEntity.getCommandSourceWorld();
            }

            @Override
            public Entity asEntity() {
                return playerEntity;
            }

            @Override
            public boolean sendCommandSuccessToOps() {
                return false;
            }

            @Override
            public void addResult(CommandResults.Type type, int i) {
                SignBlockEntity.this.commandResults.add(this, type, i);
            }
        };

        for (int i = 0; i < this.lines.length; i++) {
            Style style = this.lines[i] == null ? null : this.lines[i].getStyle();
            if (style != null && style.getClickEvent() != null) {
                ClickEvent clickEvent = style.getClickEvent();
                if (clickEvent.getAction() == ClickEvent.Action.RUN_COMMAND) {
                    MinecraftServer.getInstance().getCommandHandler().run(commandSource, clickEvent.getValue());
                }
            }
        }

        return true;
    }

    public CommandResults getCommandResults() {
        return this.commandResults;
    }

    public static void m_72689010(NbtCompound nbtCompound) {
        for (int i = 0; i < 4; i++) {
            String string = nbtCompound.getString("Text" + (i + 1));

            Text text2;
            try {
                Text text = Text.Serializer.fromJson(string);
                text2 = new LiteralText(text.getString());
            } catch (JsonParseException jsonParseException) {
                text2 = new LiteralText(string);
            }

            String string2 = Text.Serializer.toJson(text2);
            nbtCompound.putString("Text" + (i + 1), string2);
        }
    }
}

