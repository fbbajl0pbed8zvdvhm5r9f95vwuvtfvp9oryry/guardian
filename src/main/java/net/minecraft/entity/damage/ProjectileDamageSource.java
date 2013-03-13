package net.minecraft.entity.damage;

import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.CommonI18n;

public class ProjectileDamageSource extends EntityDamageSource {
    private Entity attacker;

    public ProjectileDamageSource(String var1, Entity var2, Entity var3) {
        super(var1, var2);
        this.attacker = var3;
    }

    @Override
    public Entity getSource() {
        return this.source;
    }

    @Override
    public Entity getAttacker() {
        return this.attacker;
    }

    @Override
    public String method_5371(MobEntity var1) {
        String var2 = this.attacker == null ? this.source.getLocalizationKey() : this.attacker.getLocalizationKey();
        ItemStack var3 = this.attacker instanceof MobEntity ? ((MobEntity)this.attacker).method_2640() : null;
        String var4 = "death.attack." + this.name;
        String var5 = var4 + ".item";
        return var3 != null && var3.hasCustomName() && CommonI18n.hasTranslation(var5)
            ? CommonI18n.translate(var5, var1.getLocalizationKey(), var2, var3.getCustomName())
            : CommonI18n.translate(var4, var1.getLocalizationKey(), var2);
    }
}

