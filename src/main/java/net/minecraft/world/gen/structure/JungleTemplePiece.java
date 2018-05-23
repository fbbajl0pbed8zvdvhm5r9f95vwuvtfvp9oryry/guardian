package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.TripwireBlock;
import net.minecraft.block.TripwireHookBlock;
import net.minecraft.block.VineBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.AttachFace;
import net.minecraft.block.state.property.ConnectionSide;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.structure.template.StructureManager;

public class JungleTemplePiece extends TemplePiece {
    private boolean hasMainChest;
    private boolean hasHiddenChest;
    private boolean hasTrap1;
    private boolean hasTrap2;
    private static final JungleTemplePiece.CobblestonePicker COBBLESTONE_PICKER = new JungleTemplePiece.CobblestonePicker();

    public static void register() {
        StructureRegistry.registerPiece(JungleTemplePiece.class, "TeJP");
    }

    public JungleTemplePiece() {
    }

    public JungleTemplePiece(Random random, int i, int j) {
        super(random, i, 64, j, 12, 10, 15);
    }

    @Override
    protected void writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        nbtCompound.putBoolean("placedMainChest", this.hasMainChest);
        nbtCompound.putBoolean("placedHiddenChest", this.hasHiddenChest);
        nbtCompound.putBoolean("placedTrap1", this.hasTrap1);
        nbtCompound.putBoolean("placedTrap2", this.hasTrap2);
    }

    @Override
    protected void readNbt(NbtCompound nbtCompound, StructureManager structureManager) {
        super.readNbt(nbtCompound, structureManager);
        this.hasMainChest = nbtCompound.getBoolean("placedMainChest");
        this.hasHiddenChest = nbtCompound.getBoolean("placedHiddenChest");
        this.hasTrap1 = nbtCompound.getBoolean("placedTrap1");
        this.hasTrap2 = nbtCompound.getBoolean("placedTrap2");
    }

    @Override
    public boolean postProcess(WorldAccess worldAccess, Random random, StructureBox structureBox, ChunkPos chunkPos) {
        if (!this.updateHPos(worldAccess, structureBox, 0)) {
            return false;
        }

        this.fill(worldAccess, structureBox, 0, -4, 0, this.width - 1, 0, this.depth - 1, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 2, 1, 2, 9, 2, 2, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 2, 1, 12, 9, 2, 12, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 2, 1, 3, 2, 2, 11, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 9, 1, 3, 9, 2, 11, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 1, 3, 1, 10, 6, 1, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 1, 3, 13, 10, 6, 13, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 1, 3, 2, 1, 6, 12, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 10, 3, 2, 10, 6, 12, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 2, 3, 2, 9, 3, 12, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 2, 6, 2, 9, 6, 12, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 3, 7, 3, 8, 7, 11, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 4, 8, 4, 7, 8, 10, false, random, COBBLESTONE_PICKER);
        this.fillAir(worldAccess, structureBox, 3, 1, 3, 8, 2, 11);
        this.fillAir(worldAccess, structureBox, 4, 3, 6, 7, 3, 9);
        this.fillAir(worldAccess, structureBox, 2, 4, 2, 9, 5, 12);
        this.fillAir(worldAccess, structureBox, 4, 6, 5, 7, 6, 9);
        this.fillAir(worldAccess, structureBox, 5, 7, 6, 6, 7, 8);
        this.fillAir(worldAccess, structureBox, 5, 1, 2, 6, 2, 2);
        this.fillAir(worldAccess, structureBox, 5, 2, 12, 6, 2, 12);
        this.fillAir(worldAccess, structureBox, 5, 5, 1, 6, 5, 1);
        this.fillAir(worldAccess, structureBox, 5, 5, 13, 6, 5, 13);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 1, 5, 5, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 10, 5, 5, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 1, 5, 9, structureBox);
        this.setBlockState(worldAccess, Blocks.AIR.defaultState(), 10, 5, 9, structureBox);

        for (int i = 0; i <= 14; i += 14) {
            this.fill(worldAccess, structureBox, 2, 4, i, 2, 5, i, false, random, COBBLESTONE_PICKER);
            this.fill(worldAccess, structureBox, 4, 4, i, 4, 5, i, false, random, COBBLESTONE_PICKER);
            this.fill(worldAccess, structureBox, 7, 4, i, 7, 5, i, false, random, COBBLESTONE_PICKER);
            this.fill(worldAccess, structureBox, 9, 4, i, 9, 5, i, false, random, COBBLESTONE_PICKER);
        }

        this.fill(worldAccess, structureBox, 5, 6, 0, 6, 6, 0, false, random, COBBLESTONE_PICKER);

        for (int j = 0; j <= 11; j += 11) {
            for (int k = 2; k <= 12; k += 2) {
                this.fill(worldAccess, structureBox, j, 4, k, j, 5, k, false, random, COBBLESTONE_PICKER);
            }

            this.fill(worldAccess, structureBox, j, 6, 5, j, 6, 5, false, random, COBBLESTONE_PICKER);
            this.fill(worldAccess, structureBox, j, 6, 9, j, 6, 9, false, random, COBBLESTONE_PICKER);
        }

        this.fill(worldAccess, structureBox, 2, 7, 2, 2, 9, 2, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 9, 7, 2, 9, 9, 2, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 2, 7, 12, 2, 9, 12, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 9, 7, 12, 9, 9, 12, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 4, 9, 4, 4, 9, 4, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 7, 9, 4, 7, 9, 4, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 4, 9, 10, 4, 9, 10, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 7, 9, 10, 7, 9, 10, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 5, 9, 7, 6, 9, 7, false, random, COBBLESTONE_PICKER);
        BlockState blockState = Blocks.COBBLESTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.EAST);
        BlockState blockState2 = Blocks.COBBLESTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.WEST);
        BlockState blockState3 = Blocks.COBBLESTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.SOUTH);
        BlockState blockState4 = Blocks.COBBLESTONE_STAIRS.defaultState().set(StairsBlock.FACING, Direction.NORTH);
        this.setBlockState(worldAccess, blockState4, 5, 9, 6, structureBox);
        this.setBlockState(worldAccess, blockState4, 6, 9, 6, structureBox);
        this.setBlockState(worldAccess, blockState3, 5, 9, 8, structureBox);
        this.setBlockState(worldAccess, blockState3, 6, 9, 8, structureBox);
        this.setBlockState(worldAccess, blockState4, 4, 0, 0, structureBox);
        this.setBlockState(worldAccess, blockState4, 5, 0, 0, structureBox);
        this.setBlockState(worldAccess, blockState4, 6, 0, 0, structureBox);
        this.setBlockState(worldAccess, blockState4, 7, 0, 0, structureBox);
        this.setBlockState(worldAccess, blockState4, 4, 1, 8, structureBox);
        this.setBlockState(worldAccess, blockState4, 4, 2, 9, structureBox);
        this.setBlockState(worldAccess, blockState4, 4, 3, 10, structureBox);
        this.setBlockState(worldAccess, blockState4, 7, 1, 8, structureBox);
        this.setBlockState(worldAccess, blockState4, 7, 2, 9, structureBox);
        this.setBlockState(worldAccess, blockState4, 7, 3, 10, structureBox);
        this.fill(worldAccess, structureBox, 4, 1, 9, 4, 1, 9, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 7, 1, 9, 7, 1, 9, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 4, 1, 10, 7, 2, 10, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 5, 4, 5, 6, 4, 5, false, random, COBBLESTONE_PICKER);
        this.setBlockState(worldAccess, blockState, 4, 4, 5, structureBox);
        this.setBlockState(worldAccess, blockState2, 7, 4, 5, structureBox);

        for (int l = 0; l < 4; l++) {
            this.setBlockState(worldAccess, blockState3, 5, 0 - l, 6 + l, structureBox);
            this.setBlockState(worldAccess, blockState3, 6, 0 - l, 6 + l, structureBox);
            this.fillAir(worldAccess, structureBox, 5, 0 - l, 7 + l, 6, 0 - l, 9 + l);
        }

        this.fillAir(worldAccess, structureBox, 1, -3, 12, 10, -1, 13);
        this.fillAir(worldAccess, structureBox, 1, -3, 1, 3, -1, 13);
        this.fillAir(worldAccess, structureBox, 1, -3, 1, 9, -1, 5);

        for (int m = 1; m <= 13; m += 2) {
            this.fill(worldAccess, structureBox, 1, -3, m, 1, -2, m, false, random, COBBLESTONE_PICKER);
        }

        for (int n = 2; n <= 12; n += 2) {
            this.fill(worldAccess, structureBox, 1, -1, n, 3, -1, n, false, random, COBBLESTONE_PICKER);
        }

        this.fill(worldAccess, structureBox, 2, -2, 1, 5, -2, 1, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 7, -2, 1, 9, -2, 1, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 6, -3, 1, 6, -3, 1, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 6, -1, 1, 6, -1, 1, false, random, COBBLESTONE_PICKER);
        this.setBlockState(
            worldAccess,
            Blocks.TRIPWIRE_HOOK.defaultState().set(TripwireHookBlock.FACING, Direction.EAST).set(TripwireHookBlock.ATTACHED, true),
            1,
            -3,
            8,
            structureBox
        );
        this.setBlockState(
            worldAccess,
            Blocks.TRIPWIRE_HOOK.defaultState().set(TripwireHookBlock.FACING, Direction.WEST).set(TripwireHookBlock.ATTACHED, true),
            4,
            -3,
            8,
            structureBox
        );
        this.setBlockState(
            worldAccess,
            Blocks.TRIPWIRE.defaultState().set(TripwireBlock.EAST, true).set(TripwireBlock.WEST, true).set(TripwireBlock.ATTACHED, true),
            2,
            -3,
            8,
            structureBox
        );
        this.setBlockState(
            worldAccess,
            Blocks.TRIPWIRE.defaultState().set(TripwireBlock.EAST, true).set(TripwireBlock.WEST, true).set(TripwireBlock.ATTACHED, true),
            3,
            -3,
            8,
            structureBox
        );
        BlockState blockState5 = Blocks.REDSTONE_WIRE
            .defaultState()
            .set(RedstoneWireBlock.NORTH, ConnectionSide.SIDE)
            .set(RedstoneWireBlock.SOUTH, ConnectionSide.SIDE);
        this.setBlockState(worldAccess, Blocks.REDSTONE_WIRE.defaultState().set(RedstoneWireBlock.SOUTH, ConnectionSide.SIDE), 5, -3, 7, structureBox);
        this.setBlockState(worldAccess, blockState5, 5, -3, 6, structureBox);
        this.setBlockState(worldAccess, blockState5, 5, -3, 5, structureBox);
        this.setBlockState(worldAccess, blockState5, 5, -3, 4, structureBox);
        this.setBlockState(worldAccess, blockState5, 5, -3, 3, structureBox);
        this.setBlockState(worldAccess, blockState5, 5, -3, 2, structureBox);
        this.setBlockState(
            worldAccess,
            Blocks.REDSTONE_WIRE.defaultState().set(RedstoneWireBlock.NORTH, ConnectionSide.SIDE).set(RedstoneWireBlock.WEST, ConnectionSide.SIDE),
            5,
            -3,
            1,
            structureBox
        );
        this.setBlockState(worldAccess, Blocks.REDSTONE_WIRE.defaultState().set(RedstoneWireBlock.EAST, ConnectionSide.SIDE), 4, -3, 1, structureBox);
        this.setBlockState(worldAccess, Blocks.MOSSY_COBBLESTONE.defaultState(), 3, -3, 1, structureBox);
        if (!this.hasTrap1) {
            this.hasTrap1 = this.placeDispenserWithLoot(worldAccess, structureBox, random, 3, -2, 1, Direction.NORTH, BuiltInLootTables.JUNGLE_TEMPLE_DISPENSER);
        }

        this.setBlockState(worldAccess, Blocks.VINE.defaultState().set(VineBlock.SOUTH, true), 3, -2, 2, structureBox);
        this.setBlockState(
            worldAccess,
            Blocks.TRIPWIRE_HOOK.defaultState().set(TripwireHookBlock.FACING, Direction.NORTH).set(TripwireHookBlock.ATTACHED, true),
            7,
            -3,
            1,
            structureBox
        );
        this.setBlockState(
            worldAccess,
            Blocks.TRIPWIRE_HOOK.defaultState().set(TripwireHookBlock.FACING, Direction.SOUTH).set(TripwireHookBlock.ATTACHED, true),
            7,
            -3,
            5,
            structureBox
        );
        this.setBlockState(
            worldAccess,
            Blocks.TRIPWIRE.defaultState().set(TripwireBlock.NORTH, true).set(TripwireBlock.SOUTH, true).set(TripwireBlock.ATTACHED, true),
            7,
            -3,
            2,
            structureBox
        );
        this.setBlockState(
            worldAccess,
            Blocks.TRIPWIRE.defaultState().set(TripwireBlock.NORTH, true).set(TripwireBlock.SOUTH, true).set(TripwireBlock.ATTACHED, true),
            7,
            -3,
            3,
            structureBox
        );
        this.setBlockState(
            worldAccess,
            Blocks.TRIPWIRE.defaultState().set(TripwireBlock.NORTH, true).set(TripwireBlock.SOUTH, true).set(TripwireBlock.ATTACHED, true),
            7,
            -3,
            4,
            structureBox
        );
        this.setBlockState(worldAccess, Blocks.REDSTONE_WIRE.defaultState().set(RedstoneWireBlock.EAST, ConnectionSide.SIDE), 8, -3, 6, structureBox);
        this.setBlockState(
            worldAccess,
            Blocks.REDSTONE_WIRE.defaultState().set(RedstoneWireBlock.WEST, ConnectionSide.SIDE).set(RedstoneWireBlock.SOUTH, ConnectionSide.SIDE),
            9,
            -3,
            6,
            structureBox
        );
        this.setBlockState(
            worldAccess,
            Blocks.REDSTONE_WIRE.defaultState().set(RedstoneWireBlock.NORTH, ConnectionSide.SIDE).set(RedstoneWireBlock.SOUTH, ConnectionSide.UP),
            9,
            -3,
            5,
            structureBox
        );
        this.setBlockState(worldAccess, Blocks.MOSSY_COBBLESTONE.defaultState(), 9, -3, 4, structureBox);
        this.setBlockState(worldAccess, Blocks.REDSTONE_WIRE.defaultState().set(RedstoneWireBlock.NORTH, ConnectionSide.SIDE), 9, -2, 4, structureBox);
        if (!this.hasTrap2) {
            this.hasTrap2 = this.placeDispenserWithLoot(worldAccess, structureBox, random, 9, -2, 3, Direction.WEST, BuiltInLootTables.JUNGLE_TEMPLE_DISPENSER);
        }

        this.setBlockState(worldAccess, Blocks.VINE.defaultState().set(VineBlock.EAST, true), 8, -1, 3, structureBox);
        this.setBlockState(worldAccess, Blocks.VINE.defaultState().set(VineBlock.EAST, true), 8, -2, 3, structureBox);
        if (!this.hasMainChest) {
            this.hasMainChest = this.placeChestWithLoot(worldAccess, structureBox, random, 8, -3, 3, BuiltInLootTables.JUNGLE_TEMPLE);
        }

        this.setBlockState(worldAccess, Blocks.MOSSY_COBBLESTONE.defaultState(), 9, -3, 2, structureBox);
        this.setBlockState(worldAccess, Blocks.MOSSY_COBBLESTONE.defaultState(), 8, -3, 1, structureBox);
        this.setBlockState(worldAccess, Blocks.MOSSY_COBBLESTONE.defaultState(), 4, -3, 5, structureBox);
        this.setBlockState(worldAccess, Blocks.MOSSY_COBBLESTONE.defaultState(), 5, -2, 5, structureBox);
        this.setBlockState(worldAccess, Blocks.MOSSY_COBBLESTONE.defaultState(), 5, -1, 5, structureBox);
        this.setBlockState(worldAccess, Blocks.MOSSY_COBBLESTONE.defaultState(), 6, -3, 5, structureBox);
        this.setBlockState(worldAccess, Blocks.MOSSY_COBBLESTONE.defaultState(), 7, -2, 5, structureBox);
        this.setBlockState(worldAccess, Blocks.MOSSY_COBBLESTONE.defaultState(), 7, -1, 5, structureBox);
        this.setBlockState(worldAccess, Blocks.MOSSY_COBBLESTONE.defaultState(), 8, -3, 5, structureBox);
        this.fill(worldAccess, structureBox, 9, -1, 1, 9, -1, 5, false, random, COBBLESTONE_PICKER);
        this.fillAir(worldAccess, structureBox, 8, -3, 8, 10, -1, 10);
        this.setBlockState(worldAccess, Blocks.CHISELED_STONE_BRICKS.defaultState(), 8, -2, 11, structureBox);
        this.setBlockState(worldAccess, Blocks.CHISELED_STONE_BRICKS.defaultState(), 9, -2, 11, structureBox);
        this.setBlockState(worldAccess, Blocks.CHISELED_STONE_BRICKS.defaultState(), 10, -2, 11, structureBox);
        BlockState blockState6 = Blocks.LEVER.defaultState().set(LeverBlock.FACING, Direction.NORTH).set(LeverBlock.FACE, AttachFace.WALL);
        this.setBlockState(worldAccess, blockState6, 8, -2, 12, structureBox);
        this.setBlockState(worldAccess, blockState6, 9, -2, 12, structureBox);
        this.setBlockState(worldAccess, blockState6, 10, -2, 12, structureBox);
        this.fill(worldAccess, structureBox, 8, -3, 8, 8, -3, 10, false, random, COBBLESTONE_PICKER);
        this.fill(worldAccess, structureBox, 10, -3, 8, 10, -3, 10, false, random, COBBLESTONE_PICKER);
        this.setBlockState(worldAccess, Blocks.MOSSY_COBBLESTONE.defaultState(), 10, -2, 9, structureBox);
        this.setBlockState(worldAccess, Blocks.REDSTONE_WIRE.defaultState().set(RedstoneWireBlock.NORTH, ConnectionSide.SIDE), 8, -2, 9, structureBox);
        this.setBlockState(worldAccess, Blocks.REDSTONE_WIRE.defaultState().set(RedstoneWireBlock.SOUTH, ConnectionSide.SIDE), 8, -2, 10, structureBox);
        this.setBlockState(worldAccess, Blocks.REDSTONE_WIRE.defaultState(), 10, -1, 9, structureBox);
        this.setBlockState(worldAccess, Blocks.STICKY_PISTON.defaultState().set(PistonBaseBlock.FACING, Direction.UP), 9, -2, 8, structureBox);
        this.setBlockState(worldAccess, Blocks.STICKY_PISTON.defaultState().set(PistonBaseBlock.FACING, Direction.WEST), 10, -2, 8, structureBox);
        this.setBlockState(worldAccess, Blocks.STICKY_PISTON.defaultState().set(PistonBaseBlock.FACING, Direction.WEST), 10, -1, 8, structureBox);
        this.setBlockState(worldAccess, Blocks.REPEATER.defaultState().set(RepeaterBlock.FACING, Direction.NORTH), 10, -2, 10, structureBox);
        if (!this.hasHiddenChest) {
            this.hasHiddenChest = this.placeChestWithLoot(worldAccess, structureBox, random, 9, -3, 10, BuiltInLootTables.JUNGLE_TEMPLE);
        }

        return true;
    }

    static class CobblestonePicker extends StructurePiece.BlockPicker {
        private CobblestonePicker() {
        }

        @Override
        public void pick(Random random, int i, int j, int k, boolean bl) {
            if (random.nextFloat() < 0.4F) {
                this.state = Blocks.COBBLESTONE.defaultState();
            } else {
                this.state = Blocks.MOSSY_COBBLESTONE.defaultState();
            }
        }
    }
}

