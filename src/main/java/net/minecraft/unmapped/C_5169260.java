package net.minecraft.unmapped;

import java.util.Locale;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.gen.structure.DesertTemplePiece;
import net.minecraft.world.gen.structure.EndCityPieces;
import net.minecraft.world.gen.structure.FortressPieces;
import net.minecraft.world.gen.structure.IglooPiece;
import net.minecraft.world.gen.structure.JungleTemplePiece;
import net.minecraft.world.gen.structure.MansionPieces;
import net.minecraft.world.gen.structure.MineshaftPieces;
import net.minecraft.world.gen.structure.OceanMonumentPieces;
import net.minecraft.world.gen.structure.OceanRuinPieces;
import net.minecraft.world.gen.structure.ShipwreckPieces;
import net.minecraft.world.gen.structure.StrongholdPieces;
import net.minecraft.world.gen.structure.StructurePiece;
import net.minecraft.world.gen.structure.SwapHutPiece;
import net.minecraft.world.gen.structure.VillagePieces;
import net.minecraft.world.gen.structure.template.StructureManager;

public interface C_5169260 {
    C_5169260 MINE_SHAFT_CORRIDOR = setPieceId(MineshaftPieces.Corridor::new, "MSCorridor");
    C_5169260 MINE_SHAFT_CROSSING = setPieceId(MineshaftPieces.Crossing::new, "MSCrossing");
    C_5169260 MINE_SHAFT_ROOM = setPieceId(MineshaftPieces.Room::new, "MSRoom");
    C_5169260 MINE_SHAFT_STAIRS = setPieceId(MineshaftPieces.Stairs::new, "MSStairs");
    C_5169260 VILLAGE_BOOK_HOUSE = setPieceId(VillagePieces.LibrarianHouse::new, "ViBH");
    C_5169260 VILLAGE_DOUBLE_FARMLAND = setPieceId(VillagePieces.DoubleFarm::new, "ViDF");
    C_5169260 VILLAGE_FARMLAND = setPieceId(VillagePieces.Farm::new, "ViF");
    C_5169260 VILLAGE_LIGHT_POST = setPieceId(VillagePieces.LampPost::new, "ViL");
    C_5169260 VILLAGE_PIG_HOUSE = setPieceId(VillagePieces.ButcherHouse::new, "ViPH");
    C_5169260 VILLAGE_SIMPLE_HOUSE = setPieceId(VillagePieces.SmallHouse::new, "ViSH");
    C_5169260 VILLAGE_SMALL_HUT = setPieceId(VillagePieces.FarmerHouse::new, "ViSmH");
    C_5169260 VILLAGE_SMALL_TEMPLE = setPieceId(VillagePieces.PriestHouse::new, "ViST");
    C_5169260 VILLAGE_SMITHY = setPieceId(VillagePieces.BlacksmithHouse::new, "ViS");
    C_5169260 VILLAGE_START = setPieceId(VillagePieces.Start::new, "ViStart");
    C_5169260 VILLAGE_STRAIGHT_ROAD = setPieceId(VillagePieces.Road::new, "ViSR");
    C_5169260 VILLAGE_TWO_ROOM_HOUSE = setPieceId(VillagePieces.LargeHouse::new, "ViTRH");
    C_5169260 VILLAGE_WELL = setPieceId(VillagePieces.Well::new, "ViW");
    C_5169260 PILLAGER_OUTPOST = setPieceId(C_6097556.C_5161810::new, "PCP");
    C_5169260 NEW_VILLAGE = setPieceId(C_4268960.C_6104376::new, "NVi");
    C_5169260 NETHER_FORTRESS_BRIDGE_CROSSING = setPieceId(FortressPieces.BridgeCrossing::new, "NeBCr");
    C_5169260 NETHER_FORTRESS_BRIDGE_END_FILLER = setPieceId(FortressPieces.BridgeEnd::new, "NeBEF");
    C_5169260 NETHER_FORTRESS_BRIDGE_STRAIGHT = setPieceId(FortressPieces.StraightBridge::new, "NeBS");
    C_5169260 NETHER_FORTRESS_CASTLE_CORRIDOR_STAIRS = setPieceId(FortressPieces.StairsCorridor::new, "NeCCS");
    C_5169260 NETHER_FORTRESS_CASTLE_CORRIDOR_T_BALCONY = setPieceId(FortressPieces.CorridorBalcony::new, "NeCTB");
    C_5169260 NETHER_FORTRESS_CASTLE_ENTRANCE = setPieceId(FortressPieces.CastleEntrance::new, "NeCE");
    C_5169260 NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_CROSSING = setPieceId(FortressPieces.SmallCorridorCrossing::new, "NeSCSC");
    C_5169260 NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_LEFT_TURN = setPieceId(FortressPieces.SmallCorridorLeftTurn::new, "NeSCLT");
    C_5169260 NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR = setPieceId(FortressPieces.SmallCorridor::new, "NeSC");
    C_5169260 NETHER_FORTRESS_CASTLE_SMALL_CORRIDOR_RIGHT_TURN = setPieceId(FortressPieces.SmallCorridorRightTurn::new, "NeSCRT");
    C_5169260 NETHER_FORTRESS_CASTLE_STALK_ROOM = setPieceId(FortressPieces.NetherwartFarm::new, "NeCSR");
    C_5169260 NETHER_FORTRESS_MONSTER_THRONE = setPieceId(FortressPieces.BlazeSpawner::new, "NeMT");
    C_5169260 NETHER_FORTRESS_ROOM_CROSSING = setPieceId(FortressPieces.LargeCrossing::new, "NeRC");
    C_5169260 NETHER_FORTRESS_STAIRS_ROOM = setPieceId(FortressPieces.BridgeStairs::new, "NeSR");
    C_5169260 NETHER_FORTRESS_START = setPieceId(FortressPieces.Start::new, "NeStart");
    C_5169260 STRONGHOLD_CHEST_CORRIDOR = setPieceId(StrongholdPieces.ChestCorridor::new, "SHCC");
    C_5169260 STRONGHOLD_FILLER_CORRIDOR = setPieceId(StrongholdPieces.PlainCorridor::new, "SHFC");
    C_5169260 STRONGHOLD_FIVE_CROSSING = setPieceId(StrongholdPieces.FiveWayCrossing::new, "SH5C");
    C_5169260 STRONGHOLD_LEFT_TURN = setPieceId(StrongholdPieces.LeftTurn::new, "SHLT");
    C_5169260 STRONGHOLD_LIBRARY = setPieceId(StrongholdPieces.Library::new, "SHLi");
    C_5169260 STRONGHOLD_PORTAL_ROOM = setPieceId(StrongholdPieces.EndPortalRoom::new, "SHPR");
    C_5169260 STRONGHOLD_PRISON_HALL = setPieceId(StrongholdPieces.Prison::new, "SHPH");
    C_5169260 STRONGHOLD_RIGHT_TURN = setPieceId(StrongholdPieces.RightTurn::new, "SHRT");
    C_5169260 STRONGHOLD_ROOM_CROSSING = setPieceId(StrongholdPieces.RoomCrossing::new, "SHRC");
    C_5169260 STRONGHOLD_STAIRS_DOWN = setPieceId(StrongholdPieces.SpiralStaircase::new, "SHSD");
    C_5169260 STRONGHOLD_START = setPieceId(StrongholdPieces.Start::new, "SHStart");
    C_5169260 STRONGHOLD_STRAIGHT = setPieceId(StrongholdPieces.StraightCorridor::new, "SHS");
    C_5169260 STRONGHOLD_STRAIGHT_STAIRS_DOWN = setPieceId(StrongholdPieces.StraightStairs::new, "SHSSD");
    C_5169260 JUNGLE_PYRAMID_PIECE = setPieceId(JungleTemplePiece::new, "TeJP");
    C_5169260 OCEAN_RUIN = setPieceId(OceanRuinPieces.OceanRuin::new, "ORP");
    C_5169260 IGLOO = setPieceId(IglooPiece.Igloo::new, "Iglu");
    C_5169260 SWAMPLAND_HUT = setPieceId(SwapHutPiece::new, "TeSH");
    C_5169260 DESERT_PYRAMID_PIECE = setPieceId(DesertTemplePiece::new, "TeDP");
    C_5169260 OCEAN_MONUMENT_BUILDING = setPieceId(OceanMonumentPieces.OceanMonument::new, "OMB");
    C_5169260 OCEAN_MONUMENT_CORE_ROOM = setPieceId(OceanMonumentPieces.CoreRoom::new, "OMCR");
    C_5169260 OCEAN_MONUMENT_DOUBLE_X_ROOM = setPieceId(OceanMonumentPieces.DoubleWidthXRoom::new, "OMDXR");
    C_5169260 OCEAN_MONUMENT_DOUBLE_XY_ROOM = setPieceId(OceanMonumentPieces.DoubleHeightWidthXRoom::new, "OMDXYR");
    C_5169260 OCEAN_MONUMENT_DOUBLE_Y_ROOM = setPieceId(OceanMonumentPieces.DoubleHeightRoom::new, "OMDYR");
    C_5169260 OCEAN_MONUMENT_DOUBLE_YZ_ROOM = setPieceId(OceanMonumentPieces.DoubleHeightWidthZRoom::new, "OMDYZR");
    C_5169260 OCEAN_MONUMENT_DOUBLE_Z_ROOM = setPieceId(OceanMonumentPieces.DoubleWidthZRoom::new, "OMDZR");
    C_5169260 OCEAN_MONUMENT_ENTRY_ROOM = setPieceId(OceanMonumentPieces.MonumentEntry::new, "OMEntry");
    C_5169260 OCEAN_MONUMENT_PENTHOUSE = setPieceId(OceanMonumentPieces.Penthouse::new, "OMPenthouse");
    C_5169260 OCEAN_MONUMENT_SIMPLE_ROOM = setPieceId(OceanMonumentPieces.SimpleRoom::new, "OMSimple");
    C_5169260 OCEAN_MONUMENT_SIMPLE_TOP_ROOM = setPieceId(OceanMonumentPieces.SimpleTopRoom::new, "OMSimpleT");
    C_5169260 OCEAN_MONUMENT_WING_ROOM = setPieceId(OceanMonumentPieces.WingRoom::new, "OMWR");
    C_5169260 END_CITY_PIECE = setPieceId(EndCityPieces.EndCityPiece::new, "ECP");
    C_5169260 WOODLAND_MANSION_PIECE = setPieceId(MansionPieces.MansionPiece::new, "WMP");
    C_5169260 BURIED_TREASURE_PIECE = setPieceId(C_4319761.C_8388614::new, "BTP");
    C_5169260 SHIPWRECK_PIECE = setPieceId(ShipwreckPieces.Shipwreck::new, "Shipwreck");

    StructurePiece load(StructureManager structureManager, NbtCompound nbtCompound);

    static C_5169260 setPieceId(C_5169260 c_5169260, String string) {
        return Registry.register(Registry.f_9534225, string.toLowerCase(Locale.ROOT), c_5169260);
    }
}

