package net.minecraft.block.entity;

import com.google.gson.JsonParseException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.SignUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEvent__Action;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TextUtils;
import net.minecraft.text.Text__Serializer;

public class SignBlockEntity extends BlockEntity {
    public final Text[] lines = new Text[]{new LiteralText(""), new LiteralText(""), new LiteralText(""), new LiteralText("")};
    public int currentRow = -1;
    private boolean editable = true;
    private PlayerEntity player;
    private final CommandResults commandResults = new CommandResults();

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);

        for (int var2 = 0; var2 < 4; var2++) {
            String var3 = Text__Serializer.toJson(this.lines[var2]);
            var1.putString("Text" + (var2 + 1), var3);
        }

        this.commandResults.writeNbt(var1);
    }

    @Override
    public void readNbt(NbtCompound var1) {
        this.editable = false;
        super.readNbt(var1);
        SignBlockEntity__54078955 var2 = new SignBlockEntity__54078955(this);

        for (int var3 = 0; var3 < 4; var3++) {
            String var4 = var1.getString("Text" + (var3 + 1));

            try {
                Text var5 = Text__Serializer.fromJson(var4);

                try {
                    this.lines[var3] = TextUtils.updateForEntity(var2, var5, null);
                } catch (CommandException var7) {
                    this.lines[var3] = var5;
                }
            } catch (JsonParseException var8) {
                this.lines[var3] = new LiteralText(var4);
            }
        }

        this.commandResults.readNbt(var1);
    }

    @Override
    public Packet createUpdatePacket() {
        Text[] var1 = new Text[4];
        System.arraycopy(this.lines, 0, var1, 0, 4);
        return new SignUpdateS2CPacket(this.world, this.pos, var1);
    }

    public boolean isEditable() {
        return this.editable;
    }

    @Environment(EnvType.CLIENT)
    public void setEditable(boolean var1) {
        this.editable = var1;
        if (!var1) {
            this.player = null;
        }
    }

    public void setPlayer(PlayerEntity var1) {
        this.player = var1;
    }

    public PlayerEntity getPlayer() {
        return this.player;
    }

    public boolean onUse(PlayerEntity var1) {
        SignBlockEntity__24254726 var2 = new SignBlockEntity__24254726(this, var1);

        for (int var3 = 0; var3 < this.lines.length; var3++) {
            Style var4 = this.lines[var3] == null ? null : this.lines[var3].getStyle();
            if (var4 != null && var4.getClickEvent() != null) {
                ClickEvent var5 = var4.getClickEvent();
                if (var5.getAction() == ClickEvent__Action.RUN_COMMAND) {
                    MinecraftServer.getInstance().getCommandHandler().run(var2, var5.getValue());
                }
            }
        }

        return true;
    }

    public CommandResults getCommandResults() {
        return this.commandResults;
    }
}

