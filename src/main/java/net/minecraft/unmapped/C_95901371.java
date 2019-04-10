package net.minecraft.unmapped;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.BlockStateParser;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.structure.template.StructurePlaceSettings;
import net.minecraft.world.gen.structure.template.StructureProcessor;
import net.minecraft.world.gen.structure.template.StructureTemplate;

public class C_95901371 extends StructureProcessor {
    public static final C_95901371 f_92798144 = new C_95901371();

    private C_95901371() {
    }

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

        return blockStateParser.getState().getBlock() == Blocks.STRUCTURE_VOID
            ? null
            : new StructureTemplate.StructureBlock(structureBlock2.pos, blockStateParser.getState(), null);
    }

    @Override
    protected C_46816539 m_65765934() {
        return C_46816539.f_69247984;
    }

    @Override
    protected <T> Dynamic<T> m_07504851(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(dynamicOps, dynamicOps.emptyMap());
    }
}

