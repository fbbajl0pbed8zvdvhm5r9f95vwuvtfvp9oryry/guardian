package net.minecraft;

import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.passive.LlamaEntity;

class class_1501$class_1504 extends RevengeGoal {
    public class_1501$class_1504(LlamaEntity llamaEntity) {
        super(llamaEntity);
    }

    @Override
    public boolean shouldContinue() {
        if (this.mob instanceof LlamaEntity) {
            LlamaEntity llamaEntity = (LlamaEntity)this.mob;
            if (LlamaEntity.method_6801(llamaEntity)) {
                LlamaEntity.method_6795(llamaEntity, false);
                return false;
            }
        }

        return super.shouldContinue();
    }
}

