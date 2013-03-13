package net.minecraft.entity.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.CommonI18n;

public class EntityDamageSource extends DamageSource {
    protected Entity source;

    public EntityDamageSource(String var1, Entity var2) {
        super(var1);
        this.source = var2;
    }

    @Override
    public Entity getAttacker() {
        return this.source;
    }

    @Override
    public String method_5371(MobEntity var1) {
        ItemStack var2 = this.source instanceof MobEntity ? ((MobEntity)this.source).method_2640() : null;
        String var3 = "death.attack." + this.name;
        String var4 = var3 + ".item";
        return var2 != null && var2.hasCustomName() && CommonI18n.hasTranslation(var4)
            ? CommonI18n.translate(var4, var1.getLocalizationKey(), this.source.getLocalizationKey(), var2.getCustomName())
            : CommonI18n.translate(var3, var1.getLocalizationKey(), this.source.getLocalizationKey());
    }

    @Override
    public boolean isScaledWithDifficulty() {
        return this.source != null && this.source instanceof MobEntity && !(this.source instanceof PlayerEntity);
    }
}

