package net.minecraft.unmapped;

import net.minecraft.util.datafix.fixes.EquipmentToArmorAndHandFix;
import net.minecraft.util.datafix.fixes.ItemIdFix;
import net.minecraft.util.datafix.fixes.PotionIdFix;
import net.minecraft.util.datafix.fixes.SignTextStrictJsonFix;

public class C_3274310 {
    public static void m_8539289() {
        C_8510794.m_5234641(new EquipmentToArmorAndHandFix());
        C_8510794.m_6555100(new SignTextStrictJsonFix());
        C_8510794.m_8798277(new ItemIdFix());
        C_8510794.m_8798277(new PotionIdFix());
    }
}

