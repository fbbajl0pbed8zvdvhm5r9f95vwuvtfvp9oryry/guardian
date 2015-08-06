package net.minecraft.unmapped;

import net.minecraft.util.datafix.fixes.EquipmentToArmorAndHandFix;
import net.minecraft.util.datafix.fixes.ItemIdFix;
import net.minecraft.util.datafix.fixes.PotionIdFix;
import net.minecraft.util.datafix.fixes.SignTextStrictJsonFix;

public class C_16698128 {
    public static void m_10122470() {
        C_51585008.m_66575753(new EquipmentToArmorAndHandFix());
        C_51585008.m_72820741(new SignTextStrictJsonFix());
        C_51585008.m_25091784(new ItemIdFix());
        C_51585008.m_25091784(new PotionIdFix());
    }
}

