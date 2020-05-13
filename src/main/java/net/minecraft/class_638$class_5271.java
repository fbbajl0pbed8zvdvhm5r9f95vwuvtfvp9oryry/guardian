package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;

@Environment(EnvType.CLIENT)
public class class_638$class_5271 implements class_5269 {
    private final boolean field_24433;
    private final GameRules field_24434;
    private final boolean field_24607;
    private int field_24435;
    private int field_24436;
    private int field_24437;
    private long field_24438;
    private long field_24439;
    private boolean field_24440;
    private Difficulty field_24441;
    private boolean field_24442;

    public class_638$class_5271(Difficulty difficulty, boolean bl, boolean bl2) {
        this.field_24441 = difficulty;
        this.field_24433 = bl;
        this.field_24607 = bl2;
        this.field_24434 = new GameRules();
    }

    @Override
    public int getSpawnX() {
        return this.field_24435;
    }

    @Override
    public int getSpawnY() {
        return this.field_24436;
    }

    @Override
    public int getSpawnZ() {
        return this.field_24437;
    }

    @Override
    public long getTime() {
        return this.field_24438;
    }

    @Override
    public long getTimeOfDay() {
        return this.field_24439;
    }

    @Override
    public void setSpawnX(int spawnX) {
        this.field_24435 = spawnX;
    }

    @Override
    public void setSpawnY(int spawnY) {
        this.field_24436 = spawnY;
    }

    @Override
    public void setSpawnZ(int spawnZ) {
        this.field_24437 = spawnZ;
    }

    @Override
    public void setTime(long time) {
        this.field_24438 = time;
    }

    @Override
    public void setTimeOfDay(long timeOfDay) {
        this.field_24439 = timeOfDay;
    }

    @Override
    public void setSpawnPos(BlockPos pos) {
        this.field_24435 = pos.getX();
        this.field_24436 = pos.getY();
        this.field_24437 = pos.getZ();
    }

    @Override
    public boolean isThundering() {
        return false;
    }

    @Override
    public boolean isRaining() {
        return this.field_24440;
    }

    @Override
    public void setRaining(boolean raining) {
        this.field_24440 = raining;
    }

    @Override
    public boolean isHardcore() {
        return this.field_24433;
    }

    @Override
    public GameRules getGameRules() {
        return this.field_24434;
    }

    @Override
    public Difficulty getDifficulty() {
        return this.field_24441;
    }

    @Override
    public boolean isDifficultyLocked() {
        return this.field_24442;
    }

    @Override
    public void populateCrashReport(CrashReportSection crashReportSection) {
        class_5269.super.populateCrashReport(crashReportSection);
    }

    public void method_27875(Difficulty difficulty) {
        this.field_24441 = difficulty;
    }

    public void method_27876(boolean bl) {
        this.field_24442 = bl;
    }

    public double method_28105() {
        return this.field_24607 ? 0.0 : 63.0;
    }

    public double method_28106() {
        return this.field_24607 ? 1.0 : 0.03125;
    }
}

