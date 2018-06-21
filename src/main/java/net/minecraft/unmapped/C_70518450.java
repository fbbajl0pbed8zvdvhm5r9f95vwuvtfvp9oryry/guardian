package net.minecraft.unmapped;

import java.util.stream.Collectors;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.Utils;

public class C_70518450 extends C_78351241 {
    private static final Int2ObjectHashMap<String> f_52810482 = Utils.make(new Int2ObjectHashMap<>(), int2ObjectHashMap -> {
        int2ObjectHashMap.put(0, "key.unknown");
        int2ObjectHashMap.put(11, "key.0");
        int2ObjectHashMap.put(2, "key.1");
        int2ObjectHashMap.put(3, "key.2");
        int2ObjectHashMap.put(4, "key.3");
        int2ObjectHashMap.put(5, "key.4");
        int2ObjectHashMap.put(6, "key.5");
        int2ObjectHashMap.put(7, "key.6");
        int2ObjectHashMap.put(8, "key.7");
        int2ObjectHashMap.put(9, "key.8");
        int2ObjectHashMap.put(10, "key.9");
        int2ObjectHashMap.put(30, "key.a");
        int2ObjectHashMap.put(40, "key.apostrophe");
        int2ObjectHashMap.put(48, "key.b");
        int2ObjectHashMap.put(43, "key.backslash");
        int2ObjectHashMap.put(14, "key.backspace");
        int2ObjectHashMap.put(46, "key.c");
        int2ObjectHashMap.put(58, "key.caps.lock");
        int2ObjectHashMap.put(51, "key.comma");
        int2ObjectHashMap.put(32, "key.d");
        int2ObjectHashMap.put(211, "key.delete");
        int2ObjectHashMap.put(208, "key.down");
        int2ObjectHashMap.put(18, "key.e");
        int2ObjectHashMap.put(207, "key.end");
        int2ObjectHashMap.put(28, "key.enter");
        int2ObjectHashMap.put(13, "key.equal");
        int2ObjectHashMap.put(1, "key.escape");
        int2ObjectHashMap.put(33, "key.f");
        int2ObjectHashMap.put(59, "key.f1");
        int2ObjectHashMap.put(68, "key.f10");
        int2ObjectHashMap.put(87, "key.f11");
        int2ObjectHashMap.put(88, "key.f12");
        int2ObjectHashMap.put(100, "key.f13");
        int2ObjectHashMap.put(101, "key.f14");
        int2ObjectHashMap.put(102, "key.f15");
        int2ObjectHashMap.put(103, "key.f16");
        int2ObjectHashMap.put(104, "key.f17");
        int2ObjectHashMap.put(105, "key.f18");
        int2ObjectHashMap.put(113, "key.f19");
        int2ObjectHashMap.put(60, "key.f2");
        int2ObjectHashMap.put(61, "key.f3");
        int2ObjectHashMap.put(62, "key.f4");
        int2ObjectHashMap.put(63, "key.f5");
        int2ObjectHashMap.put(64, "key.f6");
        int2ObjectHashMap.put(65, "key.f7");
        int2ObjectHashMap.put(66, "key.f8");
        int2ObjectHashMap.put(67, "key.f9");
        int2ObjectHashMap.put(34, "key.g");
        int2ObjectHashMap.put(41, "key.grave.accent");
        int2ObjectHashMap.put(35, "key.h");
        int2ObjectHashMap.put(199, "key.home");
        int2ObjectHashMap.put(23, "key.i");
        int2ObjectHashMap.put(210, "key.insert");
        int2ObjectHashMap.put(36, "key.j");
        int2ObjectHashMap.put(37, "key.k");
        int2ObjectHashMap.put(82, "key.keypad.0");
        int2ObjectHashMap.put(79, "key.keypad.1");
        int2ObjectHashMap.put(80, "key.keypad.2");
        int2ObjectHashMap.put(81, "key.keypad.3");
        int2ObjectHashMap.put(75, "key.keypad.4");
        int2ObjectHashMap.put(76, "key.keypad.5");
        int2ObjectHashMap.put(77, "key.keypad.6");
        int2ObjectHashMap.put(71, "key.keypad.7");
        int2ObjectHashMap.put(72, "key.keypad.8");
        int2ObjectHashMap.put(73, "key.keypad.9");
        int2ObjectHashMap.put(78, "key.keypad.add");
        int2ObjectHashMap.put(179, "key.keypad.decimal");
        int2ObjectHashMap.put(156, "key.keypad.enter");
        int2ObjectHashMap.put(141, "key.keypad.equal");
        int2ObjectHashMap.put(55, "key.keypad.multiply");
        int2ObjectHashMap.put(38, "key.l");
        int2ObjectHashMap.put(203, "key.left");
        int2ObjectHashMap.put(56, "key.left.alt");
        int2ObjectHashMap.put(26, "key.left.bracket");
        int2ObjectHashMap.put(29, "key.left.control");
        int2ObjectHashMap.put(42, "key.left.shift");
        int2ObjectHashMap.put(219, "key.left.win");
        int2ObjectHashMap.put(50, "key.m");
        int2ObjectHashMap.put(12, "key.minus");
        int2ObjectHashMap.put(49, "key.n");
        int2ObjectHashMap.put(69, "key.num.lock");
        int2ObjectHashMap.put(24, "key.o");
        int2ObjectHashMap.put(25, "key.p");
        int2ObjectHashMap.put(209, "key.page.down");
        int2ObjectHashMap.put(201, "key.page.up");
        int2ObjectHashMap.put(197, "key.pause");
        int2ObjectHashMap.put(52, "key.period");
        int2ObjectHashMap.put(16, "key.q");
        int2ObjectHashMap.put(19, "key.r");
        int2ObjectHashMap.put(205, "key.right");
        int2ObjectHashMap.put(184, "key.right.alt");
        int2ObjectHashMap.put(27, "key.right.bracket");
        int2ObjectHashMap.put(157, "key.right.control");
        int2ObjectHashMap.put(54, "key.right.shift");
        int2ObjectHashMap.put(220, "key.right.win");
        int2ObjectHashMap.put(31, "key.s");
        int2ObjectHashMap.put(70, "key.scroll.lock");
        int2ObjectHashMap.put(39, "key.semicolon");
        int2ObjectHashMap.put(53, "key.slash");
        int2ObjectHashMap.put(57, "key.space");
        int2ObjectHashMap.put(20, "key.t");
        int2ObjectHashMap.put(15, "key.tab");
        int2ObjectHashMap.put(22, "key.u");
        int2ObjectHashMap.put(200, "key.up");
        int2ObjectHashMap.put(47, "key.v");
        int2ObjectHashMap.put(17, "key.w");
        int2ObjectHashMap.put(45, "key.x");
        int2ObjectHashMap.put(21, "key.y");
        int2ObjectHashMap.put(44, "key.z");
    });

    public C_70518450(C_16776919 c_16776919, boolean bl) {
        super(c_16776919, bl);
    }

    @Override
    public C_43273078 m_01806794() {
        return this.m_72574737(
            "OptionsKeyLwjgl3Fix",
            this.m_72622138().m_12844247(C_17592268.f_45007476),
            c_32811432 -> c_32811432.m_21880976(
                C_17592268.m_72489512(), c_22499196 -> c_22499196.m_18835418().map(map -> c_22499196.m_13847146(map.entrySet().stream().map(entry -> {
                    if (entry.getKey().m_14072185().orElse("").startsWith("key_")) {
                        int i = Integer.parseInt(entry.getValue().m_14072185().orElse(""));
                        if (i < 0) {
                            int j = i + 100;
                            String string;
                            if (j == 0) {
                                string = "key.mouse.left";
                            } else if (j == 1) {
                                string = "key.mouse.right";
                            } else if (j == 2) {
                                string = "key.mouse.middle";
                            } else {
                                string = "key.mouse." + (j + 1);
                            }

                            return C_16692459.m_80240729(entry.getKey(), entry.getValue().m_87124683(string));
                        }

                        if (f_52810482.containsKey(i)) {
                            String string5 = f_52810482.get(i);
                            return C_16692459.m_80240729(entry.getKey(), entry.getValue().m_87124683(string5));
                        }
                    }

                    return C_16692459.m_80240729(entry.getKey(), entry.getValue());
                }).collect(Collectors.toMap(C_16692459::m_91473050, C_16692459::m_43755248)))).orElse(c_22499196)
            )
        );
    }
}

