package pvz.view;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Pixel art for every sprite, written as text. One character = one art pixel.
 * No JavaFX in this file. '.' is transparent; the other letters are palette colours.
 */
public final class SpriteData {
    /** Palette letter -> 0xRRGGBB (Sweetie-16 palette). */
    public static final Map<Character, Integer> PALETTE = new HashMap<>();
    private static final Map<String, String[]> SPRITES = new LinkedHashMap<>();

    private static void colour(char c, int rgb) { PALETTE.put(c, rgb); }

    static {
        colour('k', 0x1a1c2c); // black
        colour('p', 0x5d275d); // purple
        colour('r', 0xb13e53); // red
        colour('o', 0xef7d57); // orange
        colour('y', 0xffcd75); // yellow
        colour('L', 0xa7f070); // light green
        colour('g', 0x38b764); // green
        colour('t', 0x257179); // teal
        colour('d', 0x29366f); // dark blue
        colour('b', 0x3b5dc9); // blue
        colour('B', 0x41a6f6); // light blue
        colour('c', 0x73eff7); // cyan
        colour('w', 0xf4f4f4); // white
        colour('s', 0x94b0c2); // light gray
        colour('S', 0x566c86); // gray
        colour('D', 0x333c57); // dark gray

        // ---------------- robots (16 x 16, facing right) ----------------
        String[] laser = {
            "................",
            "....kkkkkkk.....",
            "...ksssssssk....",
            "...kscwcwcsk....",
            "...kscccccsk....",
            "...ksssssssk....",
            ".....kSSSk......",
            "..kkkkkkkkkk....",
            "..ksssSSSSSkkkk.",
            "..ksSyySSSSkccck",
            "..ksSyySSSSkccck",
            "..kssSSSSSSkkkk.",
            "..kkkkkkkkkk....",
            "...kSk...kSk....",
            "..kkkk..kkkk....",
            "................" };
        SPRITES.put("Laser", laser);
        // Cryo is the same shape in ice colours
        SPRITES.put("Cryo", recolor(laser, "sBSbcwwbyc"));

        SPRITES.put("Solar", new String[] {
            "................",
            "..kkkkkkkkkkkk..",
            "..kBBBBkBBBBBk..",
            "..kbbbbkbbbbbk..",
            "..kkkkkkkkkkkk..",
            "..kBBBBkBBBBBk..",
            "..kbbbbkbbbbbk..",
            "..kkkkkkkkkkkk..",
            ".......kk.......",
            "...kkkkkkkkk....",
            "...ksssssssk....",
            "...ksysssysk....",
            "...ksssssssk....",
            "...kSSSSSSSk....",
            "...kkkkkkkkk....",
            "................" });

        SPRITES.put("Shield", new String[] {
            "................",
            "....kkkkkkkk....",
            "...kBBBBBBBBk...",
            "..kBccccccccBk..",
            "..kBcbbbbbbcBk..",
            "..kBcbwbbwbcBk..",
            "..kBcbbbbbbcBk..",
            "..kBcbbkkbbcBk..",
            "..kBccbbbbccBk..",
            "...kBcbbbbcBk...",
            "...kBBcbbcBBk...",
            "....kBBccBBk....",
            ".....kBBBBk.....",
            "......kBBk......",
            ".......kk.......",
            "................" });

        String[] bomb = {
            "................",
            "..........yy....",
            ".........yooy...",
            "........kk......",
            ".......kk.......",
            "....kkkkkkkk....",
            "..kkDDDDDDDDkk..",
            ".kDDsDDDDDDDDDk.",
            ".kDsDDDDDDDDDDk.",
            ".kDDDDDDDDDDDDk.",
            ".kDDDwDDDDwDDDk.",
            ".kDDDkDDDDkDDDk.",
            ".kDDDDDrrDDDDDk.",
            "..kkDDDDDDDDkk..",
            "....kkkkkkkk....",
            "................" };
        SPRITES.put("Bomb", bomb);
        SPRITES.put("Bomb2", recolor(bomb, "ry"));   // warning light blinks

        // ---------------- aliens (16 x 16, facing left, 2 walk frames) ----------------
        // 'a' = body colour, 'A' = antenna tip colour
        String[] alienTop = {
            "..A..........A..",
            "...a........a...",
            "....kkkkkkkk....",
            "...kaaaaaaaak...",
            "..kaaaaaaaaaak..",
            "..kawwaaaawwak..",
            "..kakwaaaakwak..",
            "..kaaaaaaaaaak..",
            "..kaaakkkkaaak..",
            "..kaaaaaaaaaak..",
            "...kaaaaaaaak...",
            "....kkkkkkkk...." };
        String[] armoredTop = alienTop.clone();
        armoredTop[3] = "...kSSSSSSSSk...";
        armoredTop[4] = "..kSsSSSSSSSSk..";
        armoredTop[5] = "..kSSSSSSSSSSk..";
        armoredTop[6] = "..kawwaaaawwak..";
        armoredTop[7] = "..kakwaaaakwak..";
        armoredTop[8] = "..kaaakkkkaaak..";
        armoredTop[9] = "..kSSSSSSSSSSk..";
        String[] legs0 = {
            "...ka..kk..ak...",
            "...kk..kk..kk...",
            "................",
            "................" };
        String[] legs1 = {
            "....ka.kk.ak....",
            "....kk.kk.kk....",
            "................",
            "................" };
        String[] speedyTop = alienTop.clone();
        speedyTop[4] = "..kaaaaaaaaaak.w";
        speedyTop[7] = "..kaaaaaaaaaakww";
        speedyTop[9] = "..kaaaaaaaaaak.w";

        for (int f = 0; f < 2; f++) {
            String[] legs = (f == 0) ? legs0 : legs1;
            SPRITES.put("Scout" + f, recolor(join(alienTop, legs), "aLAy"));
            SPRITES.put("Armored" + f, recolor(join(armoredTop, legs), "atAs"));
            SPRITES.put("Speedy" + f, recolor(join(speedyTop, legs), "aoAy"));
            SPRITES.put("Heavy" + f, recolor(join(armoredTop, legs), "arAySDsS"));
        }

        // ---------------- small things ----------------
        SPRITES.put("LaserBolt", new String[] {
            ".cccc.",
            "cwwwwc",
            ".cccc." });
        SPRITES.put("CryoBolt", new String[] {
            "..w..",
            ".wBw.",
            "wBbBw",
            ".wBw.",
            "..w.." });
        SPRITES.put("Energy", new String[] {
            "...yy",
            "..yy.",
            ".yy..",
            "yyyyy",
            "..yy.",
            ".yy..",
            "yy..." });
    }

    private SpriteData() { }

    public static String[] get(String name) {
        String[] rows = SPRITES.get(name);
        if (rows == null) throw new IllegalArgumentException("No sprite named " + name);
        return rows;
    }

    public static Iterable<String> names() { return SPRITES.keySet(); }

    /** Pairs of letters "ab cd" = turn a into b and c into d (all at once, not chained). */
    static String[] recolor(String[] rows, String pairs) {
        Map<Character, Character> map = new HashMap<>();
        for (int i = 0; i + 1 < pairs.length(); i += 2) map.put(pairs.charAt(i), pairs.charAt(i + 1));
        String[] out = new String[rows.length];
        for (int r = 0; r < rows.length; r++) {
            StringBuilder sb = new StringBuilder();
            for (char c : rows[r].toCharArray()) sb.append(map.getOrDefault(c, c));
            out[r] = sb.toString();
        }
        return out;
    }

    static String[] join(String[] top, String[] bottom) {
        String[] out = new String[top.length + bottom.length];
        System.arraycopy(top, 0, out, 0, top.length);
        System.arraycopy(bottom, 0, out, top.length, bottom.length);
        return out;
    }

    /** Icy blue tint used on slowed aliens. */
    public static int freeze(int rgb) {
        int r = (int) (((rgb >> 16) & 255) * 0.45 + 0x7d * 0.55);
        int g = (int) (((rgb >> 8) & 255) * 0.45 + 0xd3 * 0.55);
        int b = (int) ((rgb & 255) * 0.45 + 0xfc * 0.55);
        return (r << 16) | (g << 8) | b;
    }

    /** Returns a list of problems (empty = all sprites are well formed). */
    public static java.util.List<String> validate() {
        java.util.List<String> problems = new java.util.ArrayList<>();
        for (String name : names()) {
            String[] rows = get(name);
            boolean big = !(name.endsWith("Bolt") || name.equals("Energy"));
            if (big && rows.length != 16) problems.add(name + ": " + rows.length + " rows, expected 16");
            for (int i = 0; i < rows.length; i++) {
                if (rows[i].length() != rows[0].length()) {
                    problems.add(name + " row " + i + ": length " + rows[i].length() + " != " + rows[0].length());
                }
                if (big && rows[i].length() != 16) problems.add(name + " row " + i + ": width " + rows[i].length());
                for (char c : rows[i].toCharArray()) {
                    if (c != '.' && !PALETTE.containsKey(c)) problems.add(name + " row " + i + ": unknown colour '" + c + "'");
                }
            }
        }
        return problems;
    }
}
