package com.mojang.realmsclient.dto;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.unmapped.C_0192857;
import net.minecraft.unmapped.C_0849979;

@Environment(EnvType.CLIENT)
public class RealmsWorldOptions extends C_0192857 {
    public Boolean pvp;
    public Boolean spawnAnimals;
    public Boolean spawnMonsters;
    public Boolean spawnNPCs;
    public Integer spawnProtection;
    public Boolean commandBlocks;
    public Boolean forceGameMode;
    public Integer difficulty;
    public Integer gameMode;
    public String slotName;
    public long templateId;
    public String templateImage;
    public boolean adventureMap;
    public boolean empty;
    private static final boolean forceGameModeDefault = false;
    private static final boolean pvpDefault = true;
    private static final boolean spawnAnimalsDefault = true;
    private static final boolean spawnMonstersDefault = true;
    private static final boolean spawnNPCsDefault = true;
    private static final int spawnProtectionDefault = 0;
    private static final boolean commandBlocksDefault = false;
    private static final int difficultyDefault = 2;
    private static final int gameModeDefault = 0;
    private static final String slotNameDefault = "";
    private static final long templateIdDefault = -1L;
    private static final String templateImageDefault = null;
    private static final boolean adventureMapDefault = false;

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
        this.pvp = boolean_;
        this.spawnAnimals = boolean_2;
        this.spawnMonsters = boolean_3;
        this.spawnNPCs = boolean_4;
        this.spawnProtection = integer;
        this.commandBlocks = boolean_5;
        this.difficulty = integer2;
        this.gameMode = integer3;
        this.forceGameMode = boolean_6;
        this.slotName = string;
    }

    public static RealmsWorldOptions getDefaults() {
        return new RealmsWorldOptions(true, true, true, true, 0, false, 2, 0, false, "");
    }

    public static RealmsWorldOptions getEmptyDefaults() {
        RealmsWorldOptions realmsWorldOptions = new RealmsWorldOptions(true, true, true, true, 0, false, 2, 0, false, "");
        realmsWorldOptions.setEmpty(true);
        return realmsWorldOptions;
    }

    public void setEmpty(boolean bl) {
        this.empty = bl;
    }

    public static RealmsWorldOptions parse(JsonObject jsonObject) {
        RealmsWorldOptions realmsWorldOptions = new RealmsWorldOptions(
            C_0849979.m_3954447("pvp", jsonObject, true),
            C_0849979.m_3954447("spawnAnimals", jsonObject, true),
            C_0849979.m_3954447("spawnMonsters", jsonObject, true),
            C_0849979.m_3954447("spawnNPCs", jsonObject, true),
            C_0849979.m_8741628("spawnProtection", jsonObject, 0),
            C_0849979.m_3954447("commandBlocks", jsonObject, false),
            C_0849979.m_8741628("difficulty", jsonObject, 2),
            C_0849979.m_8741628("gameMode", jsonObject, 0),
            C_0849979.m_3954447("forceGameMode", jsonObject, false),
            C_0849979.m_9812910("slotName", jsonObject, "")
        );
        realmsWorldOptions.templateId = C_0849979.m_5983320("worldTemplateId", jsonObject, -1L);
        realmsWorldOptions.templateImage = C_0849979.m_9812910("worldTemplateImage", jsonObject, templateImageDefault);
        realmsWorldOptions.adventureMap = C_0849979.m_3954447("adventureMap", jsonObject, false);
        return realmsWorldOptions;
    }

    public String getSlotName(int i) {
        if (this.slotName != null && !this.slotName.isEmpty()) {
            return this.slotName;
        } else {
            return this.empty ? RealmsScreen.getLocalizedString("mco.configure.world.slot.empty") : this.getDefaultSlotName(i);
        }
    }

    public String getDefaultSlotName(int i) {
        return RealmsScreen.getLocalizedString("mco.configure.world.slot", i);
    }

    public String toJson() {
        JsonObject jsonObject = new JsonObject();
        if (!this.pvp) {
            jsonObject.addProperty("pvp", this.pvp);
        }

        if (!this.spawnAnimals) {
            jsonObject.addProperty("spawnAnimals", this.spawnAnimals);
        }

        if (!this.spawnMonsters) {
            jsonObject.addProperty("spawnMonsters", this.spawnMonsters);
        }

        if (!this.spawnNPCs) {
            jsonObject.addProperty("spawnNPCs", this.spawnNPCs);
        }

        if (this.spawnProtection != 0) {
            jsonObject.addProperty("spawnProtection", this.spawnProtection);
        }

        if (this.commandBlocks) {
            jsonObject.addProperty("commandBlocks", this.commandBlocks);
        }

        if (this.difficulty != 2) {
            jsonObject.addProperty("difficulty", this.difficulty);
        }

        if (this.gameMode != 0) {
            jsonObject.addProperty("gameMode", this.gameMode);
        }

        if (this.forceGameMode) {
            jsonObject.addProperty("forceGameMode", this.forceGameMode);
        }

        if (this.slotName != null && !this.slotName.equals("")) {
            jsonObject.addProperty("slotName", this.slotName);
        }

        return jsonObject.toString();
    }

    public RealmsWorldOptions clone() {
        return new RealmsWorldOptions(
            this.pvp,
            this.spawnAnimals,
            this.spawnMonsters,
            this.spawnNPCs,
            this.spawnProtection,
            this.commandBlocks,
            this.difficulty,
            this.gameMode,
            this.forceGameMode,
            this.slotName
        );
    }
}

