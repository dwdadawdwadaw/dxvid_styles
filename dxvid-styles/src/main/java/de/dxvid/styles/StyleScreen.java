package de.dxvid.styles;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.Random;

public class StyleScreen extends Screen {
    private static final int ROWS = 6;
    private int page = 0;
    private String message = "";

    public StyleScreen() { super(Text.literal("Dxvid Styles")); }

    private void button(String label, int x, int y, int w, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), b -> action.run()).dimensions(x, y, w, 20).build());
    }

    @Override
    protected void init() {
        int left = width / 2 - 155;
        int count = Styles.CATEGORIES.size(), pages = (count + ROWS - 1) / ROWS;
        for (int r = 0; r < ROWS && page * ROWS + r < count; r++) {
            int i = page * ROWS + r, y = 34 + r * 22;
            button("<", left, y, 20, () -> cycle(i, -1));
            button(Styles.CATEGORIES.get(i).name() + ": " + Styles.PALETTES[Styles.color[i]].name(),
                left + 22, y, 176, () -> cycle(i, 1));
            button(">", left + 200, y, 20, () -> cycle(i, 1));
            button(Styles.EFFECTS[Styles.effect[i]], left + 224, y, 86, () -> {
                Styles.effect[i] = (Styles.effect[i] + 1) % Styles.EFFECTS.length;
                clearAndInit();
            });
        }
        int y = 34 + ROWS * 22 + 4;
        button("Seite " + (page + 1) + "/" + pages, left, y, 100, () -> { page = (page + 1) % pages; clearAndInit(); });
        button("Low Fire: " + (Styles.lowFire ? "AN" : "AUS"), left + 105, y, 100, () -> { Styles.lowFire = !Styles.lowFire; clearAndInit(); });
        button("Zufall", left + 210, y, 100, () -> {
            Random r = new Random();
            for (int i = 0; i < count; i++) {
                Styles.color[i] = 1 + r.nextInt(Styles.PALETTES.length - 1);
                Styles.effect[i] = r.nextInt(Styles.EFFECTS.length);
            }
            clearAndInit();
        });
        button("Alle wie 1. Zeile", left, y + 22, 100, () -> {
            int first = page * ROWS;
            for (int i = 0; i < count; i++) { Styles.color[i] = Styles.color[first]; Styles.effect[i] = Styles.effect[first]; }
            clearAndInit();
        });
        button("Zurücksetzen", left + 105, y + 22, 100, () -> {
            for (int i = 0; i < count; i++) { Styles.color[i] = 0; Styles.effect[i] = 0; }
            Styles.lowFire = false;
            clearAndInit();
        });
        button("Anwenden", left + 210, y + 22, 100, () -> {
            Styles.save();
            try { PackBuilder.apply(); message = "Angewendet!"; }
            catch (Exception e) { e.printStackTrace(); message = "Fehler, siehe Log"; }
        });
    }

    private void cycle(int i, int step) {
        Styles.color[i] = Math.floorMod(Styles.color[i] + step, Styles.PALETTES.length);
        clearAndInit();
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "Dxvid Styles " + message, width / 2, 14, 0xFF7FC8FF);
    }

    @Override
    public boolean shouldPause() { return false; }
}
