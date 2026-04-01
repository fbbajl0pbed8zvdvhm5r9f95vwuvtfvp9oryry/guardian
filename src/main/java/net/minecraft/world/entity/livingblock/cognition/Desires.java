package net.minecraft.world.entity.livingblock.cognition;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Targetable;
import net.minecraft.world.entity.livingblock.Target;
import net.minecraft.world.phys.Vec3;

public interface Desires {
    Desire<Targetable> ATTACK = Desire.of();
    Desire<Vec3> PROTECT = Desire.of();
    Desire<Target> APPROACH = Desire.of();
    Desire<BlockPos> MINE = Desire.of();
    Desire<BuildTarget> BUILD = Desire.of();
}

