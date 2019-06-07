package net.minecraft.world.gen.structure.template;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Random;
import net.minecraft.block.BlockRotation;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.StructureBlockMode;
import net.minecraft.command.argument.BlockStateParser;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_16447690;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.gen.structure.StructurePiece;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class TemplateStructurePiece extends StructurePiece {
    private static final Logger f_56231300 = LogManager.getLogger();
    protected StructureTemplate template;
    protected StructurePlaceSettings settings;
    protected BlockPos pos;

    public TemplateStructurePiece(C_16447690 c_16447690, int i) {
        super(c_16447690, i);
    }

    public TemplateStructurePiece(C_16447690 c_16447690, NbtCompound nbtCompound) {
        super(c_16447690, nbtCompound);
        this.pos = new BlockPos(nbtCompound.getInt("TPX"), nbtCompound.getInt("TPY"), nbtCompound.getInt("TPZ"));
    }

    protected void setup(StructureTemplate structureTemplate, BlockPos blockPos, StructurePlaceSettings structurePlaceSettings) {
        this.template = structureTemplate;
        this.setFacing(Direction.NORTH);
        this.pos = blockPos;
        this.settings = structurePlaceSettings;
        this.bounds = structureTemplate.m_66345204(structurePlaceSettings, blockPos);
    }

    @Override
    protected void writeNbt(NbtCompound nbtCompound) {
        nbtCompound.putInt("TPX", this.pos.getX());
        nbtCompound.putInt("TPY", this.pos.getY());
        nbtCompound.putInt("TPZ", this.pos.getZ());
    }

    @Override
    public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
        this.settings.setBox(structureBox);
        this.bounds = this.template.m_66345204(this.settings, this.pos);
        if (this.template.place(worldAccess, this.pos, this.settings, 2)) {
            for (StructureTemplate.StructureBlock structureBlock : this.template.m_31198703(this.pos, this.settings, Blocks.STRUCTURE_BLOCK)) {
                if (structureBlock.nbt != null) {
                    StructureBlockMode structureBlockMode = StructureBlockMode.valueOf(structureBlock.nbt.getString("mode"));
                    if (structureBlockMode == StructureBlockMode.DATA) {
                        this.handleDataMarker(structureBlock.nbt.getString("metadata"), structureBlock.pos, worldAccess, random, structureBox);
                    }
                }
            }

            for (StructureTemplate.StructureBlock structureBlock2 : this.template.m_31198703(this.pos, this.settings, Blocks.JIGSAW)) {
                if (structureBlock2.nbt != null) {
                    String string = structureBlock2.nbt.getString("final_state");
                    BlockStateParser blockStateParser = new BlockStateParser(new StringReader(string), false);
                    BlockState blockState = Blocks.AIR.defaultState();

                    try {
                        blockStateParser.parse(true);
                        BlockState blockState2 = blockStateParser.getState();
                        if (blockState2 != null) {
                            blockState = blockState2;
                        } else {
                            f_56231300.error("Error while parsing blockstate {} in jigsaw block @ {}", string, structureBlock2.pos);
                        }
                    } catch (CommandSyntaxException commandSyntaxException) {
                        f_56231300.error("Error while parsing blockstate {} in jigsaw block @ {}", string, structureBlock2.pos);
                    }

                    worldAccess.setBlockState(structureBlock2.pos, blockState, 3);
                }
            }
        }

        return true;
    }

    protected abstract void handleDataMarker(String string, BlockPos blockPos, WorldAccess worldAccess, Random random, StructureBox structureBox);

    @Override
    public void move(int i, int j, int k) {
        super.move(i, j, k);
        this.pos = this.pos.add(i, j, k);
    }

    @Override
    public BlockRotation m_03338396() {
        return this.settings.getRotation();
    }
}

