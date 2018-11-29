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

public interface C_16447690 {
    C_16447690 f_05710585 = m_71018949(MineshaftPieces.Corridor::new, "MSCorridor");
    C_16447690 f_52103276 = m_71018949(MineshaftPieces.Crossing::new, "MSCrossing");
    C_16447690 f_80879660 = m_71018949(MineshaftPieces.Room::new, "MSRoom");
    C_16447690 f_12067963 = m_71018949(MineshaftPieces.Stairs::new, "MSStairs");
    C_16447690 f_84175392 = m_71018949(VillagePieces.LibrarianHouse::new, "ViBH");
    C_16447690 f_84264032 = m_71018949(VillagePieces.DoubleFarm::new, "ViDF");
    C_16447690 f_77328353 = m_71018949(VillagePieces.Farm::new, "ViF");
    C_16447690 f_29567470 = m_71018949(VillagePieces.LampPost::new, "ViL");
    C_16447690 f_09972750 = m_71018949(VillagePieces.ButcherHouse::new, "ViPH");
    C_16447690 f_26613081 = m_71018949(VillagePieces.SmallHouse::new, "ViSH");
    C_16447690 f_24575067 = m_71018949(VillagePieces.FarmerHouse::new, "ViSmH");
    C_16447690 f_71180318 = m_71018949(VillagePieces.PriestHouse::new, "ViST");
    C_16447690 f_68686671 = m_71018949(VillagePieces.BlacksmithHouse::new, "ViS");
    C_16447690 f_42220048 = m_71018949(VillagePieces.Start::new, "ViStart");
    C_16447690 f_61339536 = m_71018949(VillagePieces.Road::new, "ViSR");
    C_16447690 f_09967899 = m_71018949(VillagePieces.LargeHouse::new, "ViTRH");
    C_16447690 f_59072890 = m_71018949(VillagePieces.Well::new, "ViW");
    C_16447690 f_37999130 = m_71018949(C_92911798.C_35259543::new, "PCP");
    C_16447690 f_13037250 = m_71018949(C_14859655.C_32401198::new, "NVi");
    C_16447690 f_76320707 = m_71018949(FortressPieces.BridgeCrossing::new, "NeBCr");
    C_16447690 f_23400080 = m_71018949(FortressPieces.BridgeEnd::new, "NeBEF");
    C_16447690 f_19282321 = m_71018949(FortressPieces.StraightBridge::new, "NeBS");
    C_16447690 f_58524730 = m_71018949(FortressPieces.StairsCorridor::new, "NeCCS");
    C_16447690 f_94921236 = m_71018949(FortressPieces.CorridorBalcony::new, "NeCTB");
    C_16447690 f_64262641 = m_71018949(FortressPieces.CastleEntrance::new, "NeCE");
    C_16447690 f_05358309 = m_71018949(FortressPieces.SmallCorridorCrossing::new, "NeSCSC");
    C_16447690 f_61617369 = m_71018949(FortressPieces.SmallCorridorLeftTurn::new, "NeSCLT");
    C_16447690 f_32861403 = m_71018949(FortressPieces.SmallCorridor::new, "NeSC");
    C_16447690 f_92558319 = m_71018949(FortressPieces.SmallCorridorRightTurn::new, "NeSCRT");
    C_16447690 f_01500781 = m_71018949(FortressPieces.NetherwartFarm::new, "NeCSR");
    C_16447690 f_05147478 = m_71018949(FortressPieces.BlazeSpawner::new, "NeMT");
    C_16447690 f_51368570 = m_71018949(FortressPieces.LargeCrossing::new, "NeRC");
    C_16447690 f_17945395 = m_71018949(FortressPieces.BridgeStairs::new, "NeSR");
    C_16447690 f_04170056 = m_71018949(FortressPieces.Start::new, "NeStart");
    C_16447690 f_21417927 = m_71018949(StrongholdPieces.ChestCorridor::new, "SHCC");
    C_16447690 f_43937232 = m_71018949(StrongholdPieces.PlainCorridor::new, "SHFC");
    C_16447690 f_71601977 = m_71018949(StrongholdPieces.FiveWayCrossing::new, "SH5C");
    C_16447690 f_58176923 = m_71018949(StrongholdPieces.LeftTurn::new, "SHLT");
    C_16447690 f_00798083 = m_71018949(StrongholdPieces.Library::new, "SHLi");
    C_16447690 f_39397748 = m_71018949(StrongholdPieces.EndPortalRoom::new, "SHPR");
    C_16447690 f_07034498 = m_71018949(StrongholdPieces.Prison::new, "SHPH");
    C_16447690 f_32018344 = m_71018949(StrongholdPieces.RightTurn::new, "SHRT");
    C_16447690 f_90588507 = m_71018949(StrongholdPieces.RoomCrossing::new, "SHRC");
    C_16447690 f_63779317 = m_71018949(StrongholdPieces.SpiralStaircase::new, "SHSD");
    C_16447690 f_82986296 = m_71018949(StrongholdPieces.Start::new, "SHStart");
    C_16447690 f_37298434 = m_71018949(StrongholdPieces.StraightCorridor::new, "SHS");
    C_16447690 f_63729918 = m_71018949(StrongholdPieces.StraightStairs::new, "SHSSD");
    C_16447690 f_15761769 = m_71018949(JungleTemplePiece::new, "TeJP");
    C_16447690 f_79024630 = m_71018949(OceanRuinPieces.OceanRuin::new, "ORP");
    C_16447690 f_84119119 = m_71018949(IglooPiece.Igloo::new, "Iglu");
    C_16447690 f_40329673 = m_71018949(SwapHutPiece::new, "TeSH");
    C_16447690 f_45028927 = m_71018949(DesertTemplePiece::new, "TeDP");
    C_16447690 f_61834039 = m_71018949(OceanMonumentPieces.OceanMonument::new, "OMB");
    C_16447690 f_10358528 = m_71018949(OceanMonumentPieces.CoreRoom::new, "OMCR");
    C_16447690 f_37302610 = m_71018949(OceanMonumentPieces.DoubleWidthXRoom::new, "OMDXR");
    C_16447690 f_80659767 = m_71018949(OceanMonumentPieces.DoubleHeightWidthXRoom::new, "OMDXYR");
    C_16447690 f_63423698 = m_71018949(OceanMonumentPieces.DoubleHeightRoom::new, "OMDYR");
    C_16447690 f_52419269 = m_71018949(OceanMonumentPieces.DoubleHeightWidthZRoom::new, "OMDYZR");
    C_16447690 f_62383767 = m_71018949(OceanMonumentPieces.DoubleWidthZRoom::new, "OMDZR");
    C_16447690 f_82497090 = m_71018949(OceanMonumentPieces.MonumentEntry::new, "OMEntry");
    C_16447690 f_97544443 = m_71018949(OceanMonumentPieces.Penthouse::new, "OMPenthouse");
    C_16447690 f_60261093 = m_71018949(OceanMonumentPieces.SimpleRoom::new, "OMSimple");
    C_16447690 f_63613759 = m_71018949(OceanMonumentPieces.SimpleTopRoom::new, "OMSimpleT");
    C_16447690 f_19592100 = m_71018949(OceanMonumentPieces.WingRoom::new, "OMWR");
    C_16447690 f_80204517 = m_71018949(EndCityPieces.EndCityPiece::new, "ECP");
    C_16447690 f_74108504 = m_71018949(MansionPieces.MansionPiece::new, "WMP");
    C_16447690 f_11602386 = m_71018949(C_29814673.C_80458775::new, "BTP");
    C_16447690 f_84884621 = m_71018949(ShipwreckPieces.Shipwreck::new, "Shipwreck");

    StructurePiece m_71535421(StructureManager structureManager, NbtCompound nbtCompound);

    static C_16447690 m_71018949(C_16447690 c_16447690, String string) {
        return Registry.register(Registry.STRUCTURE_PIECE, string.toLowerCase(Locale.ROOT), c_16447690);
    }
}

