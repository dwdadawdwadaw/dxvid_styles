package de.dxvid.styles;

import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.InputSupplier;
import net.minecraft.resource.ResourcePackManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.Comparator;
import java.util.stream.Stream;

// Färbt die Vanilla-Texturen aus deinem eigenen Spiel um und schreibt daraus ein Resource Pack.
public class PackBuilder {
    public static void apply() throws IOException {
        MinecraftClient mc = MinecraftClient.getInstance();
        Path pack = mc.getResourcePackDir().resolve("dxvid-styles");
        Path textures = pack.resolve("assets/minecraft/textures");

        if (Files.exists(textures)) {
            try (Stream<Path> s = Files.walk(textures)) {
                for (Path f : s.sorted(Comparator.reverseOrder()).toList()) Files.delete(f);
            }
        }
        Files.createDirectories(textures);
        Files.writeString(pack.resolve("pack.mcmeta"),
            "{\"pack\":{\"description\":\"Dxvid Styles\",\"min_format\":75,\"max_format\":75}}");

        for (int i = 0; i < Styles.CATEGORIES.size(); i++) {
            Styles.Category cat = Styles.CATEGORIES.get(i);
            boolean fire = cat.name().equals("Feuer");
            int col = Styles.color[i];
            if (col == 0 && !(fire && Styles.lowFire)) continue;
            for (String name : cat.textures()) {
                BufferedImage img;
                try (InputStream in = open(mc, name + ".png")) {
                    if (in == null) continue;
                    img = ImageIO.read(in);
                }
                BufferedImage out = recolor(img, col, Styles.effect[i], fire && Styles.lowFire);
                Path target = textures.resolve(name + ".png");
                Files.createDirectories(target.getParent());
                ImageIO.write(out, "png", target.toFile());
                try (InputStream meta = open(mc, name + ".png.mcmeta")) {
                    if (meta != null) Files.copy(meta, textures.resolve(name + ".png.mcmeta"));
                }
            }
        }

        ResourcePackManager manager = mc.getResourcePackManager();
        manager.scanPacks();
        if (manager.getEnabledIds().contains("file/dxvid-styles")) {
            mc.reloadResources();
        } else {
            manager.enable("file/dxvid-styles");
            mc.options.refreshResourcePacks(manager);
        }
    }

    private static InputStream open(MinecraftClient mc, String path) throws IOException {
        InputSupplier<InputStream> s = mc.getDefaultResourcePack()
            .open(ResourceType.CLIENT_RESOURCES, Identifier.ofVanilla("textures/" + path));
        return s == null ? null : s.get();
    }

    private static BufferedImage recolor(BufferedImage in, int col, int fx, boolean low) {
        int w = in.getWidth(), h = in.getHeight();
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Styles.Palette p = Styles.PALETTES[col];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int argb = in.getRGB(x, y);
            int a = argb >>> 24;
            // Bei Feuer (Frames untereinander) die obere Hälfte jedes Frames ausblenden
            if (a == 0 || (low && y % w < w / 2)) continue;
            int rgb = argb & 0xFFFFFF;
            if (col != 0) {
                float l = (0.299f * (argb >> 16 & 255) + 0.587f * (argb >> 8 & 255) + 0.114f * (argb & 255)) / 255f;
                rgb = l < 0.5f ? mix(p.dark(), p.mid(), l * 2) : mix(p.mid(), p.light(), l * 2 - 1);
                switch (Styles.EFFECTS[fx]) {
                    case "Regenbogen" -> rgb = Color.HSBtoRGB((x + y) / (float) (2 * w), 0.75f, 0.35f + 0.65f * l) & 0xFFFFFF;
                    case "Sterne" -> { if (Math.floorMod(x * 73 + y * 151 + x * y * 7, 23) == 0) rgb = 0xFFFFFF; }
                    case "Streifen" -> { if ((x + y) % 4 == 0) rgb = mix(rgb, p.light(), 0.7f); }
                    case "Umriss" -> { if (edge(in, x, y)) rgb = p.light(); }
                    case "Glas" -> a = edge(in, x, y) ? 255 : a * 2 / 5;
                    default -> {}
                }
            }
            out.setRGB(x, y, a << 24 | rgb);
        }
        return out;
    }

    private static boolean edge(BufferedImage i, int x, int y) {
        return x == 0 || y == 0 || x == i.getWidth() - 1 || y == i.getHeight() - 1
            || i.getRGB(x - 1, y) >>> 24 == 0 || i.getRGB(x + 1, y) >>> 24 == 0
            || i.getRGB(x, y - 1) >>> 24 == 0 || i.getRGB(x, y + 1) >>> 24 == 0;
    }

    private static int mix(int a, int b, float t) {
        int r = 0;
        for (int s = 0; s <= 16; s += 8) {
            int ca = a >> s & 255, cb = b >> s & 255;
            r |= Math.round(ca + (cb - ca) * t) << s;
        }
        return r;
    }
}
