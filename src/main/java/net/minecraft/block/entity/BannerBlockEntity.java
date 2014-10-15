package net.minecraft.block.entity;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BannerPattern;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.DyeColor;

public class BannerBlockEntity extends BlockEntity {
    private int base;
    private NbtList patternsNbt;
    private boolean patternListTagRead;
    private List patterns;
    private List colors;
    private String textureIdentifier;

    public void fromItemStack(ItemStack var1) {
        this.patternsNbt = null;
        if (var1.hasNbt() && var1.getNbt().contains("BlockEntityTag", 10)) {
            NbtCompound var2 = var1.getNbt().getCompound("BlockEntityTag");
            if (var2.contains("Patterns")) {
                this.patternsNbt = (NbtList)var2.getList("Patterns", 10).copy();
            }

            if (var2.contains("Base", 99)) {
                this.base = var2.getInt("Base");
            } else {
                this.base = var1.getData() & 15;
            }
        } else {
            this.base = var1.getData() & 15;
        }

        this.patterns = null;
        this.colors = null;
        this.textureIdentifier = "";
        this.patternListTagRead = true;
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        toNbt(var1, this.base, this.patternsNbt);
    }

    public static void toNbt(NbtCompound var0, int var1, NbtList var2) {
        var0.putInt("Base", var1);
        if (var2 != null) {
            var0.put("Patterns", var2);
        }
    }

    @Override
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        this.base = var1.getInt("Base");
        this.patternsNbt = var1.getList("Patterns", 10);
        this.patterns = null;
        this.colors = null;
        this.textureIdentifier = null;
        this.patternListTagRead = true;
    }

    @Override
    public Packet getPacket() {
        NbtCompound var1 = new NbtCompound();
        this.toNbt(var1);
        return new BlockEntityUpdateS2CPacket(this.pos, 6, var1);
    }

    public int getBase() {
        return this.base;
    }

    public static int getBase(ItemStack var0) {
        NbtCompound var1 = var0.getSubNbt("BlockEntityTag", false);
        return var1 != null && var1.contains("Base") ? var1.getInt("Base") : var0.getData();
    }

    public static int getPatternCount(ItemStack var0) {
        NbtCompound var1 = var0.getSubNbt("BlockEntityTag", false);
        return var1 != null && var1.contains("Patterns") ? var1.getList("Patterns", 10).size() : 0;
    }

    @Environment(EnvType.CLIENT)
    public List getPatterns() {
        this.buildTextureIdentifier();
        return this.patterns;
    }

    public NbtList getPatternsNbt() {
        return this.patternsNbt;
    }

    public static void loadFromItemStack(ItemStack var0) {
        NbtCompound var1 = var0.getSubNbt("BlockEntityTag", false);
        if (var1 != null && var1.contains("Patterns", 9)) {
            NbtList var2 = var1.getList("Patterns", 10);
            if (var2.size() > 0) {
                var2.remove(var2.size() - 1);
                if (var2.isEmpty()) {
                    var0.getNbt().remove("BlockEntityTag");
                    if (var0.getNbt().isEmpty()) {
                        var0.setNbt(null);
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public List getColors() {
        this.buildTextureIdentifier();
        return this.colors;
    }

    @Environment(EnvType.CLIENT)
    public String getTextureIdentifier() {
        this.buildTextureIdentifier();
        return this.textureIdentifier;
    }

    @Environment(EnvType.CLIENT)
    private void buildTextureIdentifier() {
        if (this.patterns == null || this.colors == null || this.textureIdentifier == null) {
            if (!this.patternListTagRead) {
                this.textureIdentifier = "";
            } else {
                this.patterns = Lists.newArrayList();
                this.colors = Lists.newArrayList();
                this.patterns.add(BannerPattern.BASE);
                this.colors.add(DyeColor.getById(this.base));
                this.textureIdentifier = "b" + this.base;
                if (this.patternsNbt != null) {
                    for (int var1 = 0; var1 < this.patternsNbt.size(); var1++) {
                        NbtCompound var2 = this.patternsNbt.getCompound(var1);
                        BannerPattern var3 = BannerPattern.getById(var2.getString("Pattern"));
                        if (var3 != null) {
                            this.patterns.add(var3);
                            int var4 = var2.getInt("Color");
                            this.colors.add(DyeColor.getById(var4));
                            this.textureIdentifier = this.textureIdentifier + var3.getId() + var4;
                        }
                    }
                }
            }
        }
    }
}

