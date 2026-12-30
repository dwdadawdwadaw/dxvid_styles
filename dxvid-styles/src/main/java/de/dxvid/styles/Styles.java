package de.dxvid.styles;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Styles {
    public record Palette(String name, int dark, int mid, int light) {}
    public record Category(String name, List<String> textures) {}

    private static Palette p(String n, int d, int m, int l) { return new Palette(n, d, m, l); }

    // Index 0 = Original (nichts wird überschrieben)
    public static final Palette[] PALETTES = {
        p("Original",0,0,0), p("Blue Vanilla",0x0B1E4A,0x2F6BE0,0xBFE3FF), p("Aqua",0x043B42,0x16C7C7,0xD5FFFA),
        p("Eis",0x2B5C80,0x8FD3F4,0xFFFFFF), p("Ozean",0x021526,0x03628C,0x5FE0C8), p("Amethyst",0x2A0A4A,0x8E44D8,0xEBCBFF),
        p("Lavendel",0x4B3B73,0xA99BE0,0xF5EEFF), p("Sakura",0x7A2E55,0xF28AB8,0xFFE6F1), p("Neon Pink",0x3D0030,0xFF1FA8,0xFFC2EC),
        p("Blutrot",0x1F0000,0xB00F16,0xFF7A6B), p("Feuer",0x5A0A00,0xFF6A00,0xFFE66B), p("Sonnenuntergang",0x35104F,0xE8486B,0xFFD27A),
        p("Gold",0x4A2E00,0xE0A800,0xFFF6B0), p("Zitrone",0x5C5200,0xF2E416,0xFFFFD1), p("Smaragd",0x00321A,0x13B85A,0xC4FFD9),
        p("Lime",0x1C3D00,0x7BE000,0xEEFFB8), p("Toxic",0x0C0F00,0x55FF00,0xE5FF00), p("Schwarz",0x000000,0x1C1C22,0x6E6E7A),
        p("Weiß",0x8C8C99,0xDADAE3,0xFFFFFF), p("Silber",0x30343B,0x9AA3B0,0xF4F7FB), p("Obsidian",0x05020A,0x231536,0x7B4FB5),
        p("Galaxie",0x05031C,0x3A1F8F,0x33D6FF), p("Zuckerwatte",0x3F7FD0,0xE59BE8,0xFFF0B8), p("Schoko",0x1E0F05,0x6B3E1F,0xD9A877)
    };

    public static final String[] EFFECTS = {"Glatt", "Regenbogen", "Sterne", "Streifen", "Umriss", "Glas"};

    private static Category c(String n, String... t) { return new Category(n, List.of(t)); }

    private static Category tool(String n, String suffix) {
        return c(n, "item/diamond_" + suffix, "item/netherite_" + suffix);
    }

    private static Category armor(String mat) {
        return c("Rüstung " + mat, "entity/equipment/humanoid/" + mat.toLowerCase(Locale.ROOT),
            "entity/equipment/humanoid_leggings/" + mat.toLowerCase(Locale.ROOT),
            "item/" + mat.toLowerCase(Locale.ROOT) + "_helmet", "item/" + mat.toLowerCase(Locale.ROOT) + "_chestplate",
            "item/" + mat.toLowerCase(Locale.ROOT) + "_leggings", "item/" + mat.toLowerCase(Locale.ROOT) + "_boots");
    }

    public static final List<Category> CATEGORIES = List.of(
        c("End Crystal", "entity/end_crystal/end_crystal", "item/end_crystal"),
        c("Crystal-Strahl", "entity/end_crystal/end_crystal_beam"),
        tool("Schwert", "sword"), tool("Axt", "axe"), tool("Spitzhacke", "pickaxe"),
        tool("Schaufel", "shovel"), tool("Hacke", "hoe"),
        armor("Netherite"), armor("Diamond"),
        c("Elytra", "item/elytra", "entity/equipment/wings/elytra"),
        c("Schild", "entity/shield_base_nopattern", "entity/shield_base"),
        c("Mace", "item/mace"), c("Dreizack", "item/trident"),
        c("Bogen", "item/bow", "item/bow_pulling_0", "item/bow_pulling_1", "item/bow_pulling_2"),
        c("Armbrust", "item/crossbow_standby", "item/crossbow_arrow", "item/crossbow_firework",
            "item/crossbow_pulling_0", "item/crossbow_pulling_1", "item/crossbow_pulling_2"),
        c("Totem", "item/totem_of_undying"),
        c("Goldapfel", "item/golden_apple"),
        c("Enderperle", "item/ender_pearl"),
        c("XP-Flasche", "item/experience_bottle"),
        c("Obsidian", "block/obsidian"),
        c("Respawn-Anker", "block/respawn_anchor_top", "block/respawn_anchor_top_off", "block/respawn_anchor_bottom",
            "block/respawn_anchor_side0", "block/respawn_anchor_side1", "block/respawn_anchor_side2",
            "block/respawn_anchor_side3", "block/respawn_anchor_side4"),
        c("Glowstone", "block/glowstone"),
        c("Deepslate", "block/deepslate", "block/deepslate_top"),
        c("Feuer", "block/fire_0", "block/fire_1")
    );

    public static final int[] color = new int[CATEGORIES.size()];
    public static final int[] effect = new int[CATEGORIES.size()];
    public static boolean lowFire = false;

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("dxvid-styles.properties"); }

    public static void load() {
        if (!Files.exists(file())) return;
        Properties pr = new Properties();
        try (Reader r = Files.newBufferedReader(file())) {
            pr.load(r);
            for (int i = 0; i < color.length; i++) {
                String[] v = pr.getProperty(CATEGORIES.get(i).name(), "0,0").split(",");
                color[i] = Math.floorMod(Integer.parseInt(v[0]), PALETTES.length);
                effect[i] = Math.floorMod(Integer.parseInt(v[1]), EFFECTS.length);
            }
            lowFire = Boolean.parseBoolean(pr.getProperty("lowFire"));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void save() {
        Properties pr = new Properties();
        for (int i = 0; i < color.length; i++) pr.setProperty(CATEGORIES.get(i).name(), color[i] + "," + effect[i]);
        pr.setProperty("lowFire", String.valueOf(lowFire));
        try (Writer w = Files.newBufferedWriter(file())) { pr.store(w, "Dxvid Styles"); }
        catch (IOException e) { e.printStackTrace(); }
    }
}
