package com.jcraft.jorbis;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class Mapping0$class_683 {
    InfoMode mode;
    Mapping0$class_682 map;
    Object[] time_look;
    Object[] floor_look;
    Object[] floor_state;
    Object[] residue_look;
    PsyLook[] psy_look;
    FuncTime[] time_func;
    FuncFloor[] floor_func;
    FuncResidue[] residue_func;
    int field_2518;
    float[][] decay;
    int lastframe;

    Mapping0$class_683(Mapping0 var1) {
        this.this$0 = var1;
    }
}

