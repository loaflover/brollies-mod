package io.github.loaflover.brollies;

import net.minecraft.world.item.DyeColor;

/** Tints for the stripes. A little brighter than the dyes, because they sit on white cloth in full sun. */
public final class ParasolColours {
    private static final int[] TINTS = {
            0xFFF8EA, 0xF08A2C, 0xC756BE, 0x4DB2E0, 0xFBCF3F, 0x84CC2E, 0xF29BB6, 0x565C60,
            0xABABA3, 0x1FA5A5, 0x9038C0, 0x4450B8, 0x8C5A36, 0x66842A, 0xD8443A, 0x2A2A30};

    private ParasolColours() {}

    public static int of(DyeColor colour) {
        return 0xFF000000 | TINTS[colour.getId()];
    }
}
