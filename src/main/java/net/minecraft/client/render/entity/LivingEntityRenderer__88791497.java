package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.scoreboard.team.AbstractTeam__Visibility;

// $VF: synthetic class
@Environment(EnvType.CLIENT)
class LivingEntityRenderer__88791497 {
    static {
        try {
            f_48812276[AbstractTeam__Visibility.ALWAYS.ordinal()] = 1;
        } catch (NoSuchFieldError var4) {
        }

        try {
            f_48812276[AbstractTeam__Visibility.NEVER.ordinal()] = 2;
        } catch (NoSuchFieldError var3) {
        }

        try {
            f_48812276[AbstractTeam__Visibility.HIDE_FOR_OTHER_TEAMS.ordinal()] = 3;
        } catch (NoSuchFieldError var2) {
        }

        try {
            f_48812276[AbstractTeam__Visibility.HIDE_FOR_OWN_TEAM.ordinal()] = 4;
        } catch (NoSuchFieldError var1) {
        }
    }
}

