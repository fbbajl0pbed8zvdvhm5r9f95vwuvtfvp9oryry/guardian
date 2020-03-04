package net.minecraft;

import net.minecraft.block.Block;
import net.minecraft.data.client.model.BlockStateModelGenerator;
import net.minecraft.data.client.model.Model;
import net.minecraft.data.client.model.ModelIds;
import net.minecraft.data.client.model.Models;
import net.minecraft.data.client.model.Texture;
import net.minecraft.util.Identifier;

class class_4910$class_4911 {
    private final Identifier field_22835;

    public class_4910$class_4911(BlockStateModelGenerator var1, Identifier identifier, Block block) {
        this.field_22834 = var1;
        this.field_22835 = Models.PARTICLE.upload(identifier, Texture.particle(block), BlockStateModelGenerator.method_25568(var1));
    }

    public class_4910$class_4911 method_25714(Block... blocks) {
        for (Block block : blocks) {
            BlockStateModelGenerator.method_25610(this.field_22834).accept(BlockStateModelGenerator.method_25559(block, this.field_22835));
        }

        return this;
    }

    public class_4910$class_4911 method_25715(Block... blocks) {
        for (Block block : blocks) {
            BlockStateModelGenerator.method_25570(this.field_22834, block);
        }

        return this.method_25714(blocks);
    }

    public class_4910$class_4911 method_25713(Model model, Block... blocks) {
        for (Block block : blocks) {
            model.upload(ModelIds.getItemModelId(block.asItem()), Texture.particle(block), BlockStateModelGenerator.method_25568(this.field_22834));
        }

        return this.method_25714(blocks);
    }
}

