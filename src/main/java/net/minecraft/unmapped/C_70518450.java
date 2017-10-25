package net.minecraft.unmapped;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.datafix.DataFix;

public class C_70518450 implements DataFix {
    private static final Int2ObjectHashMap<String> f_52810482 = new Int2ObjectHashMap<>();

    @Override
    public int getVersion() {
        return 1344;
    }

    @Override
    public NbtCompound run(NbtCompound nbtCompound) {
        for (String string : nbtCompound.getKeys()) {
            if (string.startsWith("key_")) {
                int i = Integer.parseInt(nbtCompound.getString(string));
                if (i < 0) {
                    int j = i + 100;
                    String string2;
                    if (j == 0) {
                        string2 = "key.mouse.left";
                    } else if (j == 1) {
                        string2 = "key.mouse.right";
                    } else if (j == 2) {
                        string2 = "key.mouse.middle";
                    } else {
                        string2 = "key.mouse." + (j + 1);
                    }

                    nbtCompound.putString(string, string2);
                } else if (f_52810482.containsKey(i)) {
                    String string6 = f_52810482.get(i);
                    nbtCompound.putString(string, string6);
                }
            }
        }

        return nbtCompound;
    }

    static {
        f_52810482.put(0, "key.unknown");
        f_52810482.put(11, "key.0");
        f_52810482.put(2, "key.1");
        f_52810482.put(3, "key.2");
        f_52810482.put(4, "key.3");
        f_52810482.put(5, "key.4");
        f_52810482.put(6, "key.5");
        f_52810482.put(7, "key.6");
        f_52810482.put(8, "key.7");
        f_52810482.put(9, "key.8");
        f_52810482.put(10, "key.9");
        f_52810482.put(30, "key.a");
        f_52810482.put(40, "key.apostrophe");
        f_52810482.put(48, "key.b");
        f_52810482.put(43, "key.backslash");
        f_52810482.put(14, "key.backspace");
        f_52810482.put(46, "key.c");
        f_52810482.put(58, "key.caps.lock");
        f_52810482.put(51, "key.comma");
        f_52810482.put(32, "key.d");
        f_52810482.put(211, "key.delete");
        f_52810482.put(208, "key.down");
        f_52810482.put(18, "key.e");
        f_52810482.put(207, "key.end");
        f_52810482.put(28, "key.enter");
        f_52810482.put(13, "key.equal");
        f_52810482.put(1, "key.escape");
        f_52810482.put(33, "key.f");
        f_52810482.put(59, "key.f1");
        f_52810482.put(68, "key.f10");
        f_52810482.put(87, "key.f11");
        f_52810482.put(88, "key.f12");
        f_52810482.put(100, "key.f13");
        f_52810482.put(101, "key.f14");
        f_52810482.put(102, "key.f15");
        f_52810482.put(103, "key.f16");
        f_52810482.put(104, "key.f17");
        f_52810482.put(105, "key.f18");
        f_52810482.put(113, "key.f19");
        f_52810482.put(60, "key.f2");
        f_52810482.put(61, "key.f3");
        f_52810482.put(62, "key.f4");
        f_52810482.put(63, "key.f5");
        f_52810482.put(64, "key.f6");
        f_52810482.put(65, "key.f7");
        f_52810482.put(66, "key.f8");
        f_52810482.put(67, "key.f9");
        f_52810482.put(34, "key.g");
        f_52810482.put(41, "key.grave.accent");
        f_52810482.put(35, "key.h");
        f_52810482.put(199, "key.home");
        f_52810482.put(23, "key.i");
        f_52810482.put(210, "key.insert");
        f_52810482.put(36, "key.j");
        f_52810482.put(37, "key.k");
        f_52810482.put(82, "key.keypad.0");
        f_52810482.put(79, "key.keypad.1");
        f_52810482.put(80, "key.keypad.2");
        f_52810482.put(81, "key.keypad.3");
        f_52810482.put(75, "key.keypad.4");
        f_52810482.put(76, "key.keypad.5");
        f_52810482.put(77, "key.keypad.6");
        f_52810482.put(71, "key.keypad.7");
        f_52810482.put(72, "key.keypad.8");
        f_52810482.put(73, "key.keypad.9");
        f_52810482.put(78, "key.keypad.add");
        f_52810482.put(179, "key.keypad.decimal");
        f_52810482.put(156, "key.keypad.enter");
        f_52810482.put(141, "key.keypad.equal");
        f_52810482.put(55, "key.keypad.multiply");
        f_52810482.put(38, "key.l");
        f_52810482.put(203, "key.left");
        f_52810482.put(56, "key.left.alt");
        f_52810482.put(26, "key.left.bracket");
        f_52810482.put(29, "key.left.control");
        f_52810482.put(42, "key.left.shift");
        f_52810482.put(219, "key.left.win");
        f_52810482.put(50, "key.m");
        f_52810482.put(12, "key.minus");
        f_52810482.put(49, "key.n");
        f_52810482.put(69, "key.num.lock");
        f_52810482.put(24, "key.o");
        f_52810482.put(25, "key.p");
        f_52810482.put(209, "key.page.down");
        f_52810482.put(201, "key.page.up");
        f_52810482.put(197, "key.pause");
        f_52810482.put(52, "key.period");
        f_52810482.put(16, "key.q");
        f_52810482.put(19, "key.r");
        f_52810482.put(205, "key.right");
        f_52810482.put(184, "key.right.alt");
        f_52810482.put(27, "key.right.bracket");
        f_52810482.put(157, "key.right.control");
        f_52810482.put(54, "key.right.shift");
        f_52810482.put(220, "key.right.win");
        f_52810482.put(31, "key.s");
        f_52810482.put(70, "key.scroll.lock");
        f_52810482.put(39, "key.semicolon");
        f_52810482.put(53, "key.slash");
        f_52810482.put(57, "key.space");
        f_52810482.put(20, "key.t");
        f_52810482.put(15, "key.tab");
        f_52810482.put(22, "key.u");
        f_52810482.put(200, "key.up");
        f_52810482.put(47, "key.v");
        f_52810482.put(17, "key.w");
        f_52810482.put(45, "key.x");
        f_52810482.put(21, "key.y");
        f_52810482.put(44, "key.z");
    }
}

