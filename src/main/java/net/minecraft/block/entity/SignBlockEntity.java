package net.minecraft.block.entity;

import com.google.gson.JsonParseException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1983;
import net.minecraft.class_4673;
import net.minecraft.class_4674;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandStats;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.UpdateSignS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEventAction;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.ChatSerializer;

public class SignBlockEntity extends BlockEntity {
    public final Text[] text = new Text[]{new LiteralText(""), new LiteralText(""), new LiteralText(""), new LiteralText("")};
    public int lineBeingEdited = -1;
    private boolean editable = true;
    private PlayerEntity editor;
    private final CommandStats commandStats = new CommandStats();

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);

        for (int var2 = 0; var2 < 4; var2++) {
            String var3 = class_1983.method_7476(this.text[var2]);
            var1.putString("Text" + (var2 + 1), var3);
        }

        this.commandStats.toNbt(var1);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        this.editable = false;
        super.fromNbt(var1);
        class_4673 var2 = new class_4673(this);

        for (int var3 = 0; var3 < 4; var3++) {
            String var4 = var1.getString("Text" + (var3 + 1));

            try {
                Text var5 = class_1983.method_7479(var4);

                try {
                    this.text[var3] = ChatSerializer.process(var2, var5, null);
                } catch (CommandException var7) {
                    this.text[var3] = var5;
                }
            } catch (JsonParseException var8) {
                this.text[var3] = new LiteralText(var4);
            }
        }

        this.commandStats.fromNbt(var1);
    }

    @Override
    public Packet getPacket() {
        Text[] var1 = new Text[4];
        System.arraycopy(this.text, 0, var1, 0, 4);
        return new UpdateSignS2CPacket(this.world, this.pos, var1);
    }

    public boolean isEditable() {
        return this.editable;
    }

    @Environment(EnvType.CLIENT)
    public void setEditable(boolean var1) {
        this.editable = var1;
        if (!var1) {
            this.editor = null;
        }
    }

    public void setEditor(PlayerEntity var1) {
        this.editor = var1;
    }

    public PlayerEntity getEditor() {
        return this.editor;
    }

    public boolean onActivate(PlayerEntity var1) {
        class_4674 var2 = new class_4674(this, var1);

        for (int var3 = 0; var3 < this.text.length; var3++) {
            Style var4 = this.text[var3] == null ? null : this.text[var3].getStyle();
            if (var4 != null && var4.getClickEvent() != null) {
                ClickEvent var5 = var4.getClickEvent();
                if (var5.getAction() == ClickEventAction.RUN_COMMAND) {
                    MinecraftServer.getServer().getCommandManager().execute(var2, var5.getValue());
                }
            }
        }

        return true;
    }

    public CommandStats getCommandStats() {
        return this.commandStats;
    }
}

