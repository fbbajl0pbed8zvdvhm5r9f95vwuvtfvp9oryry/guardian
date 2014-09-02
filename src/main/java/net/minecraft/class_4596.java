package net.minecraft;

import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.ServerPlayerEntity;

final class class_4596 implements Predicate {
    class_4596(int var1) {
        this.field_11877 = var1;
    }

    public boolean apply(Entity var1) {
        if (!(var1 instanceof ServerPlayerEntity)) {
            return false;
        }

        ServerPlayerEntity var2 = (ServerPlayerEntity)var1;
        return var2.interactionManager.getGameMode().getGameModeId() == this.field_11877;
    }
}

