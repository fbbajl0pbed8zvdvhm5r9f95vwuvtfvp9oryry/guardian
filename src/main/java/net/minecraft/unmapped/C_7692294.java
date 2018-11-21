package net.minecraft.unmapped;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.BlockStateParser;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureProcessor;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_7692294 implements StructureProcessor {
    public static final Identifier f_0812155 = new Identifier("jigsaw_replacement");

    @Nullable
    @Override
    public StructureTemplate.StructureBlock process(
        WorldView worldView,
        BlockPos blockPos,
        StructureTemplate.StructureBlock structureBlock,
        StructureTemplate.StructureBlock structureBlock2,
        StructurePlaceSettings structurePlaceSettings
    ) {
        Block block = structureBlock2.state.getBlock();
        if (block != Blocks.JIGSAW) {
            return structureBlock2;
        }

        String string = structureBlock2.nbt.getString("final_state");
        BlockStateParser blockStateParser = new BlockStateParser(new StringReader(string), false);

        try {
            blockStateParser.parse(true);
        } catch (CommandSyntaxException commandSyntaxException) {
            throw new RuntimeException(commandSyntaxException);
        }

        return new StructureTemplate.StructureBlock(structureBlock2.pos, blockStateParser.getState(), null);
    }

    @Override
    public Identifier m_8707162() {
        return f_0812155;
    }

    @Override
    public <T> Dynamic<T> m_9690836(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.emptyMap());
    }

    public static <T> C_7692294 m_9230047(Dynamic<T> dynamic) {
        return new C_7692294();
    }
}

