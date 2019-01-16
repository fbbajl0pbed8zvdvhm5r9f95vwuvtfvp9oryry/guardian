package net.minecraft.state.property;

import net.minecraft.block.state.property.AttachFace;
import net.minecraft.block.state.property.BambooLeaves;
import net.minecraft.block.state.property.BedPart;
import net.minecraft.block.state.property.BellAttachment;
import net.minecraft.block.state.property.ChestType;
import net.minecraft.block.state.property.ComparatorMode;
import net.minecraft.block.state.property.ConnectionSide;
import net.minecraft.block.state.property.DoorHinge;
import net.minecraft.block.state.property.Half;
import net.minecraft.block.state.property.Instrument;
import net.minecraft.block.state.property.PistonType;
import net.minecraft.block.state.property.RailShape;
import net.minecraft.block.state.property.SlabType;
import net.minecraft.block.state.property.StairHalf;
import net.minecraft.block.state.property.StairShape;
import net.minecraft.block.state.property.StructureBlockMode;
import net.minecraft.util.math.Direction;

public class Properties {
    public static final BooleanProperty ATTACHED = BooleanProperty.of("attached");
    public static final BooleanProperty BOTTOM = BooleanProperty.of("bottom");
    public static final BooleanProperty CONDITIONAL = BooleanProperty.of("conditional");
    public static final BooleanProperty DISARMED = BooleanProperty.of("disarmed");
    public static final BooleanProperty DRAG = BooleanProperty.of("drag");
    public static final BooleanProperty ENABLED = BooleanProperty.of("enabled");
    public static final BooleanProperty EXTENDED = BooleanProperty.of("extended");
    public static final BooleanProperty EYE = BooleanProperty.of("eye");
    public static final BooleanProperty FALLING = BooleanProperty.of("falling");
    public static final BooleanProperty HANGING = BooleanProperty.of("hanging");
    public static final BooleanProperty HAS_BOTTLE_0 = BooleanProperty.of("has_bottle_0");
    public static final BooleanProperty HAS_BOTTLE_1 = BooleanProperty.of("has_bottle_1");
    public static final BooleanProperty HAS_BOTTLE_2 = BooleanProperty.of("has_bottle_2");
    public static final BooleanProperty HAS_RECORD = BooleanProperty.of("has_record");
    public static final BooleanProperty HAS_BOOK = BooleanProperty.of("has_book");
    public static final BooleanProperty INVERTED = BooleanProperty.of("inverted");
    public static final BooleanProperty IN_WALL = BooleanProperty.of("in_wall");
    public static final BooleanProperty LIT = BooleanProperty.of("lit");
    public static final BooleanProperty LOCKED = BooleanProperty.of("locked");
    public static final BooleanProperty OCCUPIED = BooleanProperty.of("occupied");
    public static final BooleanProperty OPEN = BooleanProperty.of("open");
    public static final BooleanProperty PERSISTENT = BooleanProperty.of("persistent");
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final BooleanProperty SHORT = BooleanProperty.of("short");
    public static final BooleanProperty FIRE_SIGNAL_CAMPFIRE = BooleanProperty.of("signal_fire");
    public static final BooleanProperty SNOWY = BooleanProperty.of("snowy");
    public static final BooleanProperty TRIGGERED = BooleanProperty.of("triggered");
    public static final BooleanProperty UNSTABLE = BooleanProperty.of("unstable");
    public static final BooleanProperty WATERLOGGED = BooleanProperty.of("waterlogged");
    public static final EnumProperty<Direction.Axis> HORIZONTAL_AXIS = EnumProperty.of("axis", Direction.Axis.class, Direction.Axis.X, Direction.Axis.Z);
    public static final EnumProperty<Direction.Axis> AXIS = EnumProperty.of("axis", Direction.Axis.class);
    public static final BooleanProperty UP = BooleanProperty.of("up");
    public static final BooleanProperty DOWN = BooleanProperty.of("down");
    public static final BooleanProperty NORTH = BooleanProperty.of("north");
    public static final BooleanProperty EAST = BooleanProperty.of("east");
    public static final BooleanProperty SOUTH = BooleanProperty.of("south");
    public static final BooleanProperty WEST = BooleanProperty.of("west");
    public static final DirectionProperty FACING = DirectionProperty.of(
        "facing", Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN
    );
    public static final DirectionProperty HOPPER_FACING = DirectionProperty.of("facing", direction -> direction != Direction.UP);
    public static final DirectionProperty HORIZONTAL_FACING = DirectionProperty.of("facing", Direction.Plane.HORIZONTAL);
    public static final EnumProperty<AttachFace> FACE = EnumProperty.of("face", AttachFace.class);
    public static final EnumProperty<BellAttachment> BELL_ATTACHMENT = EnumProperty.of("attachment", BellAttachment.class);
    public static final EnumProperty<ConnectionSide> EAST_REDSTONE = EnumProperty.of("east", ConnectionSide.class);
    public static final EnumProperty<ConnectionSide> NORTH_REDSTONE = EnumProperty.of("north", ConnectionSide.class);
    public static final EnumProperty<ConnectionSide> SOUTH_REDSTONE = EnumProperty.of("south", ConnectionSide.class);
    public static final EnumProperty<ConnectionSide> WEST_REDSTONE = EnumProperty.of("west", ConnectionSide.class);
    public static final EnumProperty<Half> HALF = EnumProperty.of("half", Half.class);
    public static final EnumProperty<StairHalf> STAIR_HALF = EnumProperty.of("half", StairHalf.class);
    public static final EnumProperty<RailShape> RAIL_SHAPE = EnumProperty.of("shape", RailShape.class);
    public static final EnumProperty<RailShape> RAIL_SHAPE_STRAIGHT = EnumProperty.of(
        "shape",
        RailShape.class,
        railShape -> railShape != RailShape.NORTH_EAST
            && railShape != RailShape.NORTH_WEST
            && railShape != RailShape.SOUTH_EAST
            && railShape != RailShape.SOUTH_WEST
    );
    public static final IntegerProperty AGE_1 = IntegerProperty.of("age", 0, 1);
    public static final IntegerProperty AGE_2 = IntegerProperty.of("age", 0, 2);
    public static final IntegerProperty AGE_3 = IntegerProperty.of("age", 0, 3);
    public static final IntegerProperty AGE_5 = IntegerProperty.of("age", 0, 5);
    public static final IntegerProperty AGE_7 = IntegerProperty.of("age", 0, 7);
    public static final IntegerProperty AGE_15 = IntegerProperty.of("age", 0, 15);
    public static final IntegerProperty AGE_25 = IntegerProperty.of("age", 0, 25);
    public static final IntegerProperty BITES = IntegerProperty.of("bites", 0, 6);
    public static final IntegerProperty DELAY = IntegerProperty.of("delay", 1, 4);
    public static final IntegerProperty DISTANCE = IntegerProperty.of("distance", 1, 7);
    public static final IntegerProperty EGGS = IntegerProperty.of("eggs", 1, 4);
    public static final IntegerProperty HATCH = IntegerProperty.of("hatch", 0, 2);
    public static final IntegerProperty LAYERS = IntegerProperty.of("layers", 1, 8);
    public static final IntegerProperty LEVEL_3 = IntegerProperty.of("level", 0, 3);
    public static final IntegerProperty LEVEL_COMPOSTER = IntegerProperty.of("level", 0, 8);
    public static final IntegerProperty LEVEL_8 = IntegerProperty.of("level", 1, 8);
    public static final IntegerProperty LEVEL_15 = IntegerProperty.of("level", 0, 15);
    public static final IntegerProperty MOISTURE = IntegerProperty.of("moisture", 0, 7);
    public static final IntegerProperty NOTE = IntegerProperty.of("note", 0, 24);
    public static final IntegerProperty PICKLES = IntegerProperty.of("pickles", 1, 4);
    public static final IntegerProperty POWER = IntegerProperty.of("power", 0, 15);
    public static final IntegerProperty STAGE = IntegerProperty.of("stage", 0, 1);
    public static final IntegerProperty DISTANCE_SCAFFOLD = IntegerProperty.of("distance", 0, 7);
    public static final IntegerProperty ROTATION = IntegerProperty.of("rotation", 0, 15);
    public static final EnumProperty<BedPart> BED_PART = EnumProperty.of("part", BedPart.class);
    public static final EnumProperty<ChestType> CHEST_TYPE = EnumProperty.of("type", ChestType.class);
    public static final EnumProperty<ComparatorMode> COMPARATOR_MODE = EnumProperty.of("mode", ComparatorMode.class);
    public static final EnumProperty<DoorHinge> DOOR_HINGE = EnumProperty.of("hinge", DoorHinge.class);
    public static final EnumProperty<Instrument> INSTRUMENT = EnumProperty.of("instrument", Instrument.class);
    public static final EnumProperty<PistonType> PISTON_TYPE = EnumProperty.of("type", PistonType.class);
    public static final EnumProperty<SlabType> SLAB_TYPE = EnumProperty.of("type", SlabType.class);
    public static final EnumProperty<StairShape> STAIR_SHAPE = EnumProperty.of("shape", StairShape.class);
    public static final EnumProperty<StructureBlockMode> STRUCTURE_BLOCK_MODE = EnumProperty.of("mode", StructureBlockMode.class);
    public static final EnumProperty<BambooLeaves> BAMBOO_LEAVES = EnumProperty.of("leaves", BambooLeaves.class);
}

