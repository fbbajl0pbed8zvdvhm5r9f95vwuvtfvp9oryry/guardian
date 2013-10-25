package net.minecraft.entity.decoration.painting;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class PaintingEntity extends AbstractDecorationEntity {
    public Painting field_3380;

    public PaintingEntity(World var1) {
        super(var1);
    }

    public PaintingEntity(World var1, int var2, int var3, int var4, int var5) {
        super(var1, var2, var3, var4, var5);
        ArrayList var6 = new ArrayList();

        for (Painting var10 : Painting.values()) {
            this.field_3380 = var10;
            this.method_4460(var5);
            if (this.isPosValid()) {
                var6.add(var10);
            }
        }

        if (!var6.isEmpty()) {
            this.field_3380 = (Painting)var6.get(this.random.nextInt(var6.size()));
        }

        this.method_4460(var5);
    }

    @Environment(EnvType.CLIENT)
    public PaintingEntity(World var1, int var2, int var3, int var4, int var5, String var6) {
        this(var1, var2, var3, var4, var5);

        for (Painting var10 : Painting.values()) {
            if (var10.motive.equals(var6)) {
                this.field_3380 = var10;
                break;
            }
        }

        this.method_4460(var5);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        var1.putString("Motive", this.field_3380.motive);
        super.writeCustomDataToNbt(var1);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        String var2 = var1.getString("Motive");

        for (Painting var6 : Painting.values()) {
            if (var6.motive.equals(var2)) {
                this.field_3380 = var6;
            }
        }

        if (this.field_3380 == null) {
            this.field_3380 = Painting.KEBAB;
        }

        super.readCustomDataFromNbt(var1);
    }

    @Override
    public int getWidth() {
        return this.field_3380.offsetX;
    }

    @Override
    public int getHeight() {
        return this.field_3380.offsetY;
    }

    @Override
    public void onBreak(Entity var1) {
        if (var1 instanceof PlayerEntity) {
            PlayerEntity var2 = (PlayerEntity)var1;
            if (var2.abilities.creativeMode) {
                return;
            }
        }

        this.dropItem(new ItemStack(Items.PAINTING), 0.0F);
    }
}

