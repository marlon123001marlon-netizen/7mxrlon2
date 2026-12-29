package de.mxrlon.gui;

import de.mxrlon.Config;
import java.util.List;

public record Theme(String name, int panel, int tile, int hover, int accent) {
    public static final List<Theme> ALL = List.of(
            new Theme("Sakura", 0xC8351432, 0xA0200A24, 0xE0602A58, 0xFFFF6FB5),
            new Theme("Violett", 0xC81E1638, 0xA0140E28, 0xE0403070, 0xFF8B6CFF),
            new Theme("Ozean", 0xC80E2440, 0xA0081830, 0xE01C4670, 0xFF4DB8FF),
            new Theme("Smaragd", 0xC80E3028, 0xA008201A, 0xE01C5C48, 0xFF45E0A0),
            new Theme("Glut", 0xC8381A12, 0xA026100A, 0xE0703020, 0xFFFF8A3D));

    public static Theme current() {
        return ALL.get(Math.floorMod(Config.data.theme, ALL.size()));
    }
}
