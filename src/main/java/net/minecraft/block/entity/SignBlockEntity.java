package net.minecraft.block.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.UpdateSignS2CPacket;

public class SignBlockEntity extends BlockEntity {
    public String[] field_560 = new String[]{"", "", "", ""};
    public int lineBeingEdited = -1;
    private boolean editable = true;
    private PlayerEntity editor;

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        var1.putString("Text1", this.field_560[0]);
        var1.putString("Text2", this.field_560[1]);
        var1.putString("Text3", this.field_560[2]);
        var1.putString("Text4", this.field_560[3]);
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        this.editable = false;
        super.fromNbt(var1);

        for (int var2 = 0; var2 < 4; var2++) {
            this.field_560[var2] = var1.getString("Text" + (var2 + 1));
            if (this.field_560[var2].length() > 15) {
                this.field_560[var2] = this.field_560[var2].substring(0, 15);
            }
        }
    }

    @Override
    public Packet getPacket() {
        String[] var1 = new String[4];
        System.arraycopy(this.field_560, 0, var1, 0, 4);
        return new UpdateSignS2CPacket(this.x, this.y, this.z, var1);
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
}

