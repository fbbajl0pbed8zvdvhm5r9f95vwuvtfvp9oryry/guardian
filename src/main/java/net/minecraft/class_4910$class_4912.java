package net.minecraft;

import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.data.client.model.BlockStateModelGenerator;
import net.minecraft.data.client.model.Model;
import net.minecraft.data.client.model.Models;
import net.minecraft.data.client.model.Texture;
import net.minecraft.util.Identifier;

class class_4910$class_4912 {
    private final Texture field_22837;
    @Nullable
    private Identifier field_22838;

    public class_4910$class_4912(BlockStateModelGenerator var1, Texture texture) {
        this.field_22836 = var1;
        this.field_22837 = texture;
    }

    public class_4910$class_4912 method_25718(Block block, Model model) {
        this.field_22838 = model.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        BlockStateModelGenerator.method_25610(this.field_22836).accept(BlockStateModelGenerator.method_25559(block, this.field_22838));
        return this;
    }

    public class_4910$class_4912 method_25719(Function<Texture, Identifier> function) {
        this.field_22838 = function.apply(this.field_22837);
        return this;
    }

    public class_4910$class_4912 method_25716(Block block) {
        Identifier identifier = Models.BUTTON.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        Identifier identifier2 = Models.BUTTON_PRESSED.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        BlockStateModelGenerator.method_25610(this.field_22836).accept(BlockStateModelGenerator.method_25562(block, identifier, identifier2));
        Identifier identifier3 = Models.BUTTON_INVENTORY.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        BlockStateModelGenerator.method_25571(this.field_22836, block, identifier3);
        return this;
    }

    public class_4910$class_4912 method_25720(Block block) {
        Identifier identifier = Models.TEMPLATE_WALL_POST.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        Identifier identifier2 = Models.TEMPLATE_WALL_SIDE.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        Identifier identifier3 = Models.TEMPLATE_WALL_SIDE_TALL.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        BlockStateModelGenerator.method_25610(this.field_22836).accept(BlockStateModelGenerator.method_25563(block, identifier, identifier2, identifier3));
        Identifier identifier4 = Models.WALL_INVENTORY.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        BlockStateModelGenerator.method_25571(this.field_22836, block, identifier4);
        return this;
    }

    public class_4910$class_4912 method_25721(Block block) {
        Identifier identifier = Models.FENCE_POST.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        Identifier identifier2 = Models.FENCE_SIDE.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        BlockStateModelGenerator.method_25610(this.field_22836).accept(BlockStateModelGenerator.method_25607(block, identifier, identifier2));
        Identifier identifier3 = Models.FENCE_INVENTORY.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        BlockStateModelGenerator.method_25571(this.field_22836, block, identifier3);
        return this;
    }

    public class_4910$class_4912 method_25722(Block block) {
        Identifier identifier = Models.TEMPLATE_FENCE_GATE_OPEN.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        Identifier identifier2 = Models.TEMPLATE_FENCE_GATE.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        Identifier identifier3 = Models.TEMPLATE_FENCE_GATE_WALL_OPEN.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        Identifier identifier4 = Models.TEMPLATE_FENCE_GATE_WALL.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        BlockStateModelGenerator.method_25610(this.field_22836)
            .accept(BlockStateModelGenerator.method_25564(block, identifier, identifier2, identifier3, identifier4));
        return this;
    }

    public class_4910$class_4912 method_25723(Block block) {
        Identifier identifier = Models.PRESSURE_PLATE_UP.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        Identifier identifier2 = Models.PRESSURE_PLATE_DOWN.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        BlockStateModelGenerator.method_25610(this.field_22836).accept(BlockStateModelGenerator.method_25624(block, identifier, identifier2));
        return this;
    }

    public class_4910$class_4912 method_25717(Block block, Block block2) {
        Identifier identifier = Models.PARTICLE.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        BlockStateModelGenerator.method_25610(this.field_22836).accept(BlockStateModelGenerator.method_25559(block, identifier));
        BlockStateModelGenerator.method_25610(this.field_22836).accept(BlockStateModelGenerator.method_25559(block2, identifier));
        BlockStateModelGenerator.method_25569(this.field_22836, block.asItem());
        BlockStateModelGenerator.method_25570(this.field_22836, block2);
        return this;
    }

    public class_4910$class_4912 method_25724(Block block) {
        if (this.field_22838 == null) {
            throw new IllegalStateException("Full block not generated yet");
        }

        Identifier identifier = Models.SLAB.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        Identifier identifier2 = Models.SLAB_TOP.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        BlockStateModelGenerator.method_25610(this.field_22836).accept(BlockStateModelGenerator.method_25608(block, identifier, identifier2, this.field_22838));
        return this;
    }

    public class_4910$class_4912 method_25725(Block block) {
        Identifier identifier = Models.INNER_STAIRS.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        Identifier identifier2 = Models.STAIRS.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        Identifier identifier3 = Models.OUTER_STAIRS.upload(block, this.field_22837, BlockStateModelGenerator.method_25568(this.field_22836));
        BlockStateModelGenerator.method_25610(this.field_22836).accept(BlockStateModelGenerator.method_25625(block, identifier, identifier2, identifier3));
        return this;
    }
}

