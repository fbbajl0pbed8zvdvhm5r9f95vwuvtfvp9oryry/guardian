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
    C_5169260 f_9838524 = m_3396298(MineshaftPieces.Corridor::new, "MSCorridor");
    C_5169260 f_0557876 = m_3396298(MineshaftPieces.Crossing::new, "MSCrossing");
    C_5169260 f_8545714 = m_3396298(MineshaftPieces.Room::new, "MSRoom");
    C_5169260 f_9443340 = m_3396298(MineshaftPieces.Stairs::new, "MSStairs");
    C_5169260 f_3342613 = m_3396298(VillagePieces.LibrarianHouse::new, "ViBH");
    C_5169260 f_0712803 = m_3396298(VillagePieces.DoubleFarm::new, "ViDF");
    C_5169260 f_8076964 = m_3396298(VillagePieces.Farm::new, "ViF");
    C_5169260 f_8836876 = m_3396298(VillagePieces.LampPost::new, "ViL");
    C_5169260 f_3592782 = m_3396298(VillagePieces.ButcherHouse::new, "ViPH");
    C_5169260 f_9483620 = m_3396298(VillagePieces.SmallHouse::new, "ViSH");
    C_5169260 f_9707260 = m_3396298(VillagePieces.FarmerHouse::new, "ViSmH");
    C_5169260 f_2579539 = m_3396298(VillagePieces.PriestHouse::new, "ViST");
    C_5169260 f_4666648 = m_3396298(VillagePieces.BlacksmithHouse::new, "ViS");
    C_5169260 f_9036186 = m_3396298(VillagePieces.Start::new, "ViStart");
    C_5169260 f_7300799 = m_3396298(VillagePieces.Road::new, "ViSR");
    C_5169260 f_9089962 = m_3396298(VillagePieces.LargeHouse::new, "ViTRH");
    C_5169260 f_6592933 = m_3396298(VillagePieces.Well::new, "ViW");
    C_5169260 f_3448695 = m_3396298(C_6097556.C_5161810::new, "PCP");
    C_5169260 f_6518443 = m_3396298(C_4268960.C_6104376::new, "NVi");
    C_5169260 f_4538593 = m_3396298(FortressPieces.BridgeCrossing::new, "NeBCr");
    C_5169260 f_8999476 = m_3396298(FortressPieces.BridgeEnd::new, "NeBEF");
    C_5169260 f_9383571 = m_3396298(FortressPieces.StraightBridge::new, "NeBS");
    C_5169260 f_6852628 = m_3396298(FortressPieces.StairsCorridor::new, "NeCCS");
    C_5169260 f_2788218 = m_3396298(FortressPieces.CorridorBalcony::new, "NeCTB");
    C_5169260 f_9959387 = m_3396298(FortressPieces.CastleEntrance::new, "NeCE");
    C_5169260 f_2119511 = m_3396298(FortressPieces.SmallCorridorCrossing::new, "NeSCSC");
    C_5169260 f_9612333 = m_3396298(FortressPieces.SmallCorridorLeftTurn::new, "NeSCLT");
    C_5169260 f_5480857 = m_3396298(FortressPieces.SmallCorridor::new, "NeSC");
    C_5169260 f_9403463 = m_3396298(FortressPieces.SmallCorridorRightTurn::new, "NeSCRT");
    C_5169260 f_8527771 = m_3396298(FortressPieces.NetherwartFarm::new, "NeCSR");
    C_5169260 f_9449616 = m_3396298(FortressPieces.BlazeSpawner::new, "NeMT");
    C_5169260 f_0485690 = m_3396298(FortressPieces.LargeCrossing::new, "NeRC");
    C_5169260 f_6181208 = m_3396298(FortressPieces.BridgeStairs::new, "NeSR");
    C_5169260 f_5200687 = m_3396298(FortressPieces.Start::new, "NeStart");
    C_5169260 f_7176810 = m_3396298(StrongholdPieces.ChestCorridor::new, "SHCC");
    C_5169260 f_1330658 = m_3396298(StrongholdPieces.PlainCorridor::new, "SHFC");
    C_5169260 f_3837044 = m_3396298(StrongholdPieces.FiveWayCrossing::new, "SH5C");
    C_5169260 f_6609270 = m_3396298(StrongholdPieces.LeftTurn::new, "SHLT");
    C_5169260 f_6999716 = m_3396298(StrongholdPieces.Library::new, "SHLi");
    C_5169260 f_0527053 = m_3396298(StrongholdPieces.EndPortalRoom::new, "SHPR");
    C_5169260 f_2795034 = m_3396298(StrongholdPieces.Prison::new, "SHPH");
    C_5169260 f_4422830 = m_3396298(StrongholdPieces.RightTurn::new, "SHRT");
    C_5169260 f_0234081 = m_3396298(StrongholdPieces.RoomCrossing::new, "SHRC");
    C_5169260 f_6234712 = m_3396298(StrongholdPieces.SpiralStaircase::new, "SHSD");
    C_5169260 f_8634756 = m_3396298(StrongholdPieces.Start::new, "SHStart");
    C_5169260 f_7243079 = m_3396298(StrongholdPieces.StraightCorridor::new, "SHS");
    C_5169260 f_2926355 = m_3396298(StrongholdPieces.StraightStairs::new, "SHSSD");
    C_5169260 f_5693391 = m_3396298(JungleTemplePiece::new, "TeJP");
    C_5169260 f_1174156 = m_3396298(OceanRuinPieces.OceanRuin::new, "ORP");
    C_5169260 f_5318918 = m_3396298(IglooPiece.Igloo::new, "Iglu");
    C_5169260 f_4194972 = m_3396298(SwapHutPiece::new, "TeSH");
    C_5169260 f_9902894 = m_3396298(DesertTemplePiece::new, "TeDP");
    C_5169260 f_9881286 = m_3396298(OceanMonumentPieces.OceanMonument::new, "OMB");
    C_5169260 f_0374803 = m_3396298(OceanMonumentPieces.CoreRoom::new, "OMCR");
    C_5169260 f_5808526 = m_3396298(OceanMonumentPieces.DoubleWidthXRoom::new, "OMDXR");
    C_5169260 f_5014515 = m_3396298(OceanMonumentPieces.DoubleHeightWidthXRoom::new, "OMDXYR");
    C_5169260 f_0894284 = m_3396298(OceanMonumentPieces.DoubleHeightRoom::new, "OMDYR");
    C_5169260 f_8415280 = m_3396298(OceanMonumentPieces.DoubleHeightWidthZRoom::new, "OMDYZR");
    C_5169260 f_8205089 = m_3396298(OceanMonumentPieces.DoubleWidthZRoom::new, "OMDZR");
    C_5169260 f_2830762 = m_3396298(OceanMonumentPieces.MonumentEntry::new, "OMEntry");
    C_5169260 f_4532576 = m_3396298(OceanMonumentPieces.Penthouse::new, "OMPenthouse");
    C_5169260 f_9452511 = m_3396298(OceanMonumentPieces.SimpleRoom::new, "OMSimple");
    C_5169260 f_8048168 = m_3396298(OceanMonumentPieces.SimpleTopRoom::new, "OMSimpleT");
    C_5169260 f_1321482 = m_3396298(OceanMonumentPieces.WingRoom::new, "OMWR");
    C_5169260 f_5271823 = m_3396298(EndCityPieces.EndCityPiece::new, "ECP");
    C_5169260 f_3748710 = m_3396298(MansionPieces.MansionPiece::new, "WMP");
    C_5169260 f_7684624 = m_3396298(C_4319761.C_8388614::new, "BTP");
    C_5169260 f_5727176 = m_3396298(ShipwreckPieces.Shipwreck::new, "Shipwreck");

    StructurePiece load(StructureManager structureManager, NbtCompound nbtCompound);

    static C_5169260 m_3396298(C_5169260 c_5169260, String string) {
        return Registry.register(Registry.f_9534225, string.toLowerCase(Locale.ROOT), c_5169260);
    }
}

