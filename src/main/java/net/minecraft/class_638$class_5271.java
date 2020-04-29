package net.minecraft;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.level.LevelGeneratorOptions;
import net.minecraft.world.level.LevelGeneratorType;

@Environment(EnvType.CLIENT)
public class class_638$class_5271 implements class_5269 {
    private final long field_24431;
    private final LevelGeneratorOptions field_24432;
    private final boolean field_24433;
    private final GameRules field_24434;
    private int field_24435;
    private int field_24436;
    private int field_24437;
    private long field_24438;
    private long field_24439;
    private boolean field_24440;
    private Difficulty field_24441;
    private boolean field_24442;

    public class_638$class_5271(long l, Difficulty difficulty, boolean bl, LevelGeneratorOptions levelGeneratorOptions) {
        this.field_24431 = l;
        this.field_24441 = difficulty;
        this.field_24433 = bl;
        this.field_24432 = levelGeneratorOptions;
        this.field_24434 = new GameRules();
    }

    @Override
    public long getSeed() {
        return this.field_24431;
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
    public void method_27416(int i) {
        this.field_24435 = i;
    }

    @Override
    public void method_27417(int i) {
        this.field_24436 = i;
    }

    @Override
    public void method_27419(int i) {
        this.field_24437 = i;
    }

    @Override
    public void setTime(long l) {
        this.field_24438 = l;
    }

    @Override
    public void setTimeOfDay(long l) {
        this.field_24439 = l;
    }

    @Override
    public void setSpawnPos(BlockPos blockPos) {
        this.field_24435 = blockPos.getX();
        this.field_24436 = blockPos.getY();
        this.field_24437 = blockPos.getZ();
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
    public void setRaining(boolean bl) {
        this.field_24440 = bl;
    }

    @Override
    public boolean isHardcore() {
        return this.field_24433;
    }

    @Override
    public LevelGeneratorType getGeneratorType() {
        return this.field_24432.getType();
    }

    @Override
    public LevelGeneratorOptions method_27421() {
        return this.field_24432;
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
}

