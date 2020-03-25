package net.minecraft.block.entity;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_3751$class_4991;
import net.minecraft.block.BlockState;
import net.minecraft.block.JigsawBlock;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.Identifier;

public class JigsawBlockEntity extends BlockEntity {
    private Identifier attachmentType = new Identifier("empty");
    private Identifier targetPool = new Identifier("empty");
    private Identifier field_23327 = new Identifier("empty");
    private class_3751$class_4991 field_23328 = class_3751$class_4991.field_23329;
    private String finalState = "minecraft:air";

    public JigsawBlockEntity(BlockEntityType<?> blockEntityType) {
        super(blockEntityType);
    }

    public JigsawBlockEntity() {
        this(BlockEntityType.JIGSAW);
    }

    @Environment(EnvType.CLIENT)
    public Identifier getAttachmentType() {
        return this.attachmentType;
    }

    @Environment(EnvType.CLIENT)
    public Identifier method_26399() {
        return this.targetPool;
    }

    @Environment(EnvType.CLIENT)
    public Identifier getTargetPool() {
        return this.field_23327;
    }

    @Environment(EnvType.CLIENT)
    public String getFinalState() {
        return this.finalState;
    }

    @Environment(EnvType.CLIENT)
    public class_3751$class_4991 method_26400() {
        return this.field_23328;
    }

    public void setAttachmentType(Identifier value) {
        this.attachmentType = value;
    }

    public void setTargetPool(Identifier value) {
        this.targetPool = value;
    }

    public void method_26398(Identifier identifier) {
        this.field_23327 = identifier;
    }

    public void setFinalState(String value) {
        this.finalState = value;
    }

    public void method_26396(class_3751$class_4991 enum_) {
        this.field_23328 = enum_;
    }

    @Override
    public CompoundTag toTag(CompoundTag tag) {
        super.toTag(tag);
        tag.putString("name", this.attachmentType.toString());
        tag.putString("target", this.targetPool.toString());
        tag.putString("pool", this.field_23327.toString());
        tag.putString("final_state", this.finalState);
        tag.putString("joint", this.field_23328.asString());
        return tag;
    }

    @Override
    public void fromTag(BlockState blockState, CompoundTag compoundTag) {
        super.fromTag(blockState, compoundTag);
        this.attachmentType = new Identifier(compoundTag.getString("name"));
        this.targetPool = new Identifier(compoundTag.getString("target"));
        this.field_23327 = new Identifier(compoundTag.getString("pool"));
        this.finalState = compoundTag.getString("final_state");
        this.field_23328 = class_3751$class_4991.method_26401(compoundTag.getString("joint"))
            .orElseGet(
                () -> JigsawBlock.method_26378(blockState).getAxis().isHorizontal() ? class_3751$class_4991.field_23330 : class_3751$class_4991.field_23329
            );
    }

    @Nullable
    @Override
    public BlockEntityUpdateS2CPacket toUpdatePacket() {
        return new BlockEntityUpdateS2CPacket(this.pos, 12, this.toInitialChunkDataTag());
    }

    @Override
    public CompoundTag toInitialChunkDataTag() {
        return this.toTag(new CompoundTag());
    }
}

