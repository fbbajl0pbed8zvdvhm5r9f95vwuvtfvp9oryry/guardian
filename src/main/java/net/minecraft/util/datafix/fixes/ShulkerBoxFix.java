package net.minecraft.util.datafix.fixes;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.unmapped.C_2062529;
import net.minecraft.unmapped.C_2182729;
import net.minecraft.unmapped.C_3327223;
import net.minecraft.unmapped.C_3580359;
import net.minecraft.unmapped.C_4742812;
import net.minecraft.unmapped.C_6383824;
import net.minecraft.unmapped.C_9475358;

public class ShulkerBoxFix extends C_2182729 {
    public static final String[] IDS = new String[]{
        "minecraft:white_shulker_box",
        "minecraft:orange_shulker_box",
        "minecraft:magenta_shulker_box",
        "minecraft:light_blue_shulker_box",
        "minecraft:yellow_shulker_box",
        "minecraft:lime_shulker_box",
        "minecraft:pink_shulker_box",
        "minecraft:gray_shulker_box",
        "minecraft:silver_shulker_box",
        "minecraft:cyan_shulker_box",
        "minecraft:purple_shulker_box",
        "minecraft:blue_shulker_box",
        "minecraft:brown_shulker_box",
        "minecraft:green_shulker_box",
        "minecraft:red_shulker_box",
        "minecraft:black_shulker_box"
    };

    public ShulkerBoxFix(int i, boolean bl) {
        super(i, bl);
    }

    @Override
    public C_6383824 m_2569017() {
        C_9475358<?> c_9475358 = this.m_6724949().m_2073957(C_3580359.f_3739301);
        C_9475358<?> c_94753582 = this.m_6724949().m_2073957(C_3580359.f_2715054);
        C_9475358<?> c_94753583 = c_9475358.m_7960740("tag");
        C_4742812<C_3327223<String, String>> c_4742812 = C_3580359.m_8534045("id", C_3580359.m_5125751("item_name", C_3580359.m_0433448()));
        C_4742812<?> c_47428122 = C_3580359.m_8534045("tag", c_94753583);
        C_4742812<NbtCompound> c_47428123 = C_3580359.m_3300846().m_5629522();
        C_4742812<?> c_47428124 = C_3580359.m_8534045("BlockEntityTag", c_94753582);
        return this.m_2540837(
            "ItemShulkerBoxColorFix",
            c_9475358,
            c_2062529 -> {
                Optional<C_3327223<String, String>> optional = c_2062529.m_3064709(c_4742812);
                if (optional.isPresent() && Objects.equals(optional.get().m_2074969(), "minecraft:shulker_box")) {
                    Optional<? extends C_2062529<?>> optional2 = c_2062529.m_9067389(c_47428122);
                    if (optional2.isPresent()) {
                        C_2062529<?> c_20625292 = (C_2062529<?>)optional2.get();
                        Optional<? extends C_2062529<?>> optional3 = c_20625292.m_9067389(c_47428124);
                        if (optional3.isPresent()) {
                            C_2062529<?> c_20625293 = (C_2062529<?>)optional3.get();
                            NbtCompound nbtCompound = c_20625293.m_9099615(c_47428123);
                            int i = nbtCompound.getInt("Color");
                            nbtCompound.remove("Color");
                            return c_2062529.m_2792316(c_47428122, c_20625292.m_2792316(c_47428124, c_20625293.m_1112527(c_47428123, nbtCompound)))
                                .m_1112527(c_4742812, C_3327223.m_4516495("id", IDS[i % 16]));
                        }
                    }
                }

                return c_2062529;
            }
        );
    }
}

