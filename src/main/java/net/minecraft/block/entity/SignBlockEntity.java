package net.minecraft.block.entity;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class SignBlockEntity extends BlockEntity implements CommandSource {
    public final Text[] lines = new Text[]{new LiteralText(""), new LiteralText(""), new LiteralText(""), new LiteralText("")};
    private boolean f_2551997 = false;
    private int f_8586001 = -1;
    private int f_6976894 = -1;
    private int f_1111201 = -1;
    private boolean editable = true;
    private PlayerEntity player;
    private final String[] linesForRendering = new String[4];
    private DyeColor f_3289986 = DyeColor.BLACK;

    public SignBlockEntity() {
        super(BlockEntityType.SIGN);
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);

        for (int i = 0; i < 4; i++) {
            String string = Text.Serializer.toJson(this.lines[i]);
            nbtCompound.putString("Text" + (i + 1), string);
        }

        nbtCompound.putString("Color", this.f_3289986.getKey());
        return nbtCompound;
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        this.editable = false;
        super.readNbt(nbtCompound);
        this.f_3289986 = DyeColor.byKey(nbtCompound.getString("Color"), DyeColor.BLACK);

        for (int i = 0; i < 4; i++) {
            String string = nbtCompound.getString("Text" + (i + 1));
            Text text = Text.Serializer.fromJson(string);
            if (this.world instanceof ServerWorld) {
                try {
                    this.lines[i] = TextUtils.m_2905418(this.createCommandSourceStack(null), text, null);
                } catch (CommandSyntaxException commandSyntaxException) {
                    this.lines[i] = text;
                }
            } else {
                this.lines[i] = text;
            }

            this.linesForRendering[i] = null;
        }
    }

    @Environment(EnvType.CLIENT)
    public Text getLine(int i) {
        return this.lines[i];
    }

    public void setLine(int i, Text text) {
        this.lines[i] = text;
        this.linesForRendering[i] = null;
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket createUpdatePacket() {
        return new BlockEntityUpdateS2CPacket(this.pos, 9, this.toNbt());
    }

    @Nullable
    @Environment(EnvType.CLIENT)
    public String getLineForRendering(int i, Function<Text, String> function) {
        if (this.linesForRendering[i] == null && this.lines[i] != null) {
            this.linesForRendering[i] = function.apply(this.lines[i]);
        }

        return this.linesForRendering[i];
    }

    @Override
    public NbtCompound toNbt() {
        return this.writeNbt(new NbtCompound());
    }

    @Override
    public boolean requireOpForPlacingWithNbt() {
        return true;
    }

    public boolean isEditable() {
        return this.editable;
    }

    public void setPlayer(PlayerEntity playerEntity) {
        this.player = playerEntity;
    }

    @Environment(EnvType.CLIENT)
    public void setEditable(boolean bl) {
        this.editable = bl;
        if (!bl) {
            this.player = null;
        }
    }

    public PlayerEntity getPlayer() {
        return this.player;
    }

    public boolean onUse(PlayerEntity playerEntity) {
        for (Text text : this.lines) {
            Style style = text == null ? null : text.getStyle();
            if (style != null && style.getClickEvent() != null) {
                ClickEvent clickEvent = style.getClickEvent();
                if (clickEvent.getAction() == ClickEvent.Action.RUN_COMMAND) {
                    playerEntity.getServer().getCommandHandler().run(this.createCommandSourceStack((ServerPlayerEntity)playerEntity), clickEvent.getValue());
                }
            }
        }

        return true;
    }

    @Override
    public void sendMessage(Text text) {
    }

    public CommandSourceStack createCommandSourceStack(@Nullable ServerPlayerEntity serverPlayerEntity) {
        String string = serverPlayerEntity == null ? "Sign" : serverPlayerEntity.getName().getString();
        Text text = serverPlayerEntity == null ? new LiteralText("Sign") : serverPlayerEntity.getDisplayName();
        return new CommandSourceStack(
            this,
            new Vec3d(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5),
            Vec2f.ZERO,
            (ServerWorld)this.world,
            2,
            string,
            text,
            this.world.getServer(),
            serverPlayerEntity
        );
    }

    @Override
    public boolean sendCommandSuccess() {
        return false;
    }

    @Override
    public boolean sendCommandFailure() {
        return false;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return false;
    }

    public DyeColor m_1949716() {
        return this.f_3289986;
    }

    public boolean m_4172783(DyeColor dyeColor) {
        if (dyeColor != this.m_1949716()) {
            this.f_3289986 = dyeColor;
            this.markDirty();
            this.world.notifyBlockChanged(this.getPos(), this.getBlockState(), this.getBlockState(), 3);
            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public void m_2756086(int i, int j, int k, boolean bl) {
        this.f_8586001 = i;
        this.f_6976894 = j;
        this.f_1111201 = k;
        this.f_2551997 = bl;
    }

    @Environment(EnvType.CLIENT)
    public void m_6783021() {
        this.f_8586001 = -1;
        this.f_6976894 = -1;
        this.f_1111201 = -1;
        this.f_2551997 = false;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_1572083() {
        return this.f_2551997;
    }

    @Environment(EnvType.CLIENT)
    public int m_1320115() {
        return this.f_8586001;
    }

    @Environment(EnvType.CLIENT)
    public int m_2221635() {
        return this.f_6976894;
    }

    @Environment(EnvType.CLIENT)
    public int m_2864102() {
        return this.f_1111201;
    }
}

