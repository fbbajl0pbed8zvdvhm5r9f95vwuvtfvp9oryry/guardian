package net.minecraft;

import net.minecraft.block.Block;
import net.minecraft.data.client.model.BlockStateModelGenerator;
import net.minecraft.data.client.model.Models;
import net.minecraft.data.client.model.Texture;
import net.minecraft.data.client.model.TextureKey;
import net.minecraft.util.Identifier;

class class_4910$class_4914 {
    private final Texture field_22843;

    public class_4910$class_4914(BlockStateModelGenerator var1, Texture texture) {
        this.field_22842 = var1;
        this.field_22843 = texture;
    }

    public class_4910$class_4914 method_25728(Block block) {
        Texture texture = this.field_22843.copyAndAnd(TextureKey.END, this.field_22843.getTexture(TextureKey.SIDE));
        Identifier identifier = Models.CUBE_COLUMN.upload(block, texture, BlockStateModelGenerator.method_25568(this.field_22842));
        BlockStateModelGenerator.method_25610(this.field_22842).accept(BlockStateModelGenerator.method_25606(block, identifier));
        return this;
    }

    public class_4910$class_4914 method_25729(Block block) {
        Identifier identifier = Models.CUBE_COLUMN.upload(block, this.field_22843, BlockStateModelGenerator.method_25568(this.field_22842));
        BlockStateModelGenerator.method_25610(this.field_22842).accept(BlockStateModelGenerator.method_25606(block, identifier));
        return this;
    }

    public class_4910$class_4914 method_25730(Block block) {
        Identifier identifier = Models.CUBE_COLUMN.upload(block, this.field_22843, BlockStateModelGenerator.method_25568(this.field_22842));
        Identifier identifier2 = Models.CUBE_COLUMN_HORIZONTAL.upload(block, this.field_22843, BlockStateModelGenerator.method_25568(this.field_22842));
        BlockStateModelGenerator.method_25610(this.field_22842).accept(BlockStateModelGenerator.method_25635(block, identifier, identifier2));
        return this;
    }
}

