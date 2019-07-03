package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.unmapped.C_41700214;
import net.minecraft.unmapped.C_91987563;

@Environment(EnvType.CLIENT)
public class RealmsWorldOptions extends C_41700214 {
    public Boolean f_41968616;
    public Boolean f_00508634;
    public Boolean f_96480589;
    public Boolean f_12538117;
    public Integer f_75113970;
    public Boolean f_28776069;
    public Boolean f_02666335;
    public Integer f_62537724;
    public Integer f_63509047;
    public String f_38565254;
    public long f_13369411;
    public String f_51859826;
    public boolean f_94458453;
    public boolean f_35634139;
    private static final boolean f_05484827 = false;
    private static final boolean f_83447877 = true;
    private static final boolean f_53340927 = true;
    private static final boolean f_38768340 = true;
    private static final boolean f_42131792 = true;
    private static final int f_51740397 = 0;
    private static final boolean f_82006601 = false;
    private static final int f_15802642 = 2;
    private static final int f_84468762 = 0;
    private static final String f_01520585 = "";
    private static final long f_38621063 = -1L;
    private static final String f_86205104 = null;
    private static final boolean f_77214617 = false;

    public RealmsWorldOptions(
        Boolean boolean_,
        Boolean boolean_2,
        Boolean boolean_3,
        Boolean boolean_4,
        Integer integer,
        Boolean boolean_5,
        Integer integer2,
        Integer integer3,
        Boolean boolean_6,
        String string
    ) {
        this.f_41968616 = boolean_;
        this.f_00508634 = boolean_2;
        this.f_96480589 = boolean_3;
        this.f_12538117 = boolean_4;
        this.f_75113970 = integer;
        this.f_28776069 = boolean_5;
        this.f_62537724 = integer2;
        this.f_63509047 = integer3;
        this.f_02666335 = boolean_6;
        this.f_38565254 = string;
    }

    public static RealmsWorldOptions m_01308713() {
        return new RealmsWorldOptions(true, true, true, true, 0, false, 2, 0, false, "");
    }

    public static RealmsWorldOptions m_20294159() {
        RealmsWorldOptions realmsWorldOptions = new RealmsWorldOptions(true, true, true, true, 0, false, 2, 0, false, "");
        realmsWorldOptions.m_57122932(true);
        return realmsWorldOptions;
    }

    public void m_57122932(boolean bl) {
        this.f_35634139 = bl;
    }

    public static RealmsWorldOptions m_65590217(JsonObject jsonObject) {
        RealmsWorldOptions realmsWorldOptions = new RealmsWorldOptions(
            C_91987563.m_26843440("pvp", jsonObject, true),
            C_91987563.m_26843440("spawnAnimals", jsonObject, true),
            C_91987563.m_26843440("spawnMonsters", jsonObject, true),
            C_91987563.m_26843440("spawnNPCs", jsonObject, true),
            C_91987563.m_95040923("spawnProtection", jsonObject, 0),
            C_91987563.m_26843440("commandBlocks", jsonObject, false),
            C_91987563.m_95040923("difficulty", jsonObject, 2),
            C_91987563.m_95040923("gameMode", jsonObject, 0),
            C_91987563.m_26843440("forceGameMode", jsonObject, false),
            C_91987563.m_42525823("slotName", jsonObject, "")
        );
        realmsWorldOptions.f_13369411 = C_91987563.m_37025390("worldTemplateId", jsonObject, -1L);
        realmsWorldOptions.f_51859826 = C_91987563.m_42525823("worldTemplateImage", jsonObject, f_86205104);
        realmsWorldOptions.f_94458453 = C_91987563.m_26843440("adventureMap", jsonObject, false);
        return realmsWorldOptions;
    }

    public String m_87784982(int i) {
        if (this.f_38565254 != null && !this.f_38565254.isEmpty()) {
            return this.f_38565254;
        } else {
            return this.f_35634139 ? RealmsScreen.m_05352511("mco.configure.world.slot.empty") : this.m_58983745(i);
        }
    }

    public String m_58983745(int i) {
        return RealmsScreen.m_87326710("mco.configure.world.slot", i);
    }

    public String m_77494343() {
        JsonObject jsonObject = new JsonObject();
        if (!this.f_41968616) {
            jsonObject.addProperty("pvp", this.f_41968616);
        }

        if (!this.f_00508634) {
            jsonObject.addProperty("spawnAnimals", this.f_00508634);
        }

        if (!this.f_96480589) {
            jsonObject.addProperty("spawnMonsters", this.f_96480589);
        }

        if (!this.f_12538117) {
            jsonObject.addProperty("spawnNPCs", this.f_12538117);
        }

        if (this.f_75113970 != 0) {
            jsonObject.addProperty("spawnProtection", this.f_75113970);
        }

        if (this.f_28776069) {
            jsonObject.addProperty("commandBlocks", this.f_28776069);
        }

        if (this.f_62537724 != 2) {
            jsonObject.addProperty("difficulty", this.f_62537724);
        }

        if (this.f_63509047 != 0) {
            jsonObject.addProperty("gameMode", this.f_63509047);
        }

        if (this.f_02666335) {
            jsonObject.addProperty("forceGameMode", this.f_02666335);
        }

        if (this.f_38565254 != null && !this.f_38565254.equals("")) {
            jsonObject.addProperty("slotName", this.f_38565254);
        }

        return jsonObject.toString();
    }

    public RealmsWorldOptions clone() {
        return new RealmsWorldOptions(
            this.f_41968616,
            this.f_00508634,
            this.f_96480589,
            this.f_12538117,
            this.f_75113970,
            this.f_28776069,
            this.f_62537724,
            this.f_63509047,
            this.f_02666335,
            this.f_38565254
        );
    }
}

