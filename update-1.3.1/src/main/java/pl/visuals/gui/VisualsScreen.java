package pl.visuals.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import pl.visuals.CrosshairRenderer;
import pl.visuals.HitEffects;
import pl.visuals.HitHud;
import pl.visuals.Presets;
import pl.visuals.RenderUtil;
import pl.visuals.TargetHudRenderer;
import pl.visuals.VisualsClient;
import pl.visuals.VisualsConfig;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Menu moda: tryb "cards" (siatka kart z zakladkami kategorii) i tryb "columns"
 * (waskie panele z przelacznikami). Klik w ustawienia otwiera panel boczny.
 */
public class VisualsScreen extends Screen {
    private static final int CARD_H = 70, GAP = 6, ROW_H = 15, PANEL_HEAD = 18;
    private static final String[] GROUP_NAMES = {"Combat", "HUD", "World", "Other"};
    private static final int BG = 0xF20E1116, LINE = 0xFF262B36, TEXT = 0xFFE6E9EF, MUTED = 0xFF7C8494;

    private static class Box {
        Rows.Row row;
        int y, h;
    }

    private final Screen parent;
    private List<ModuleDef> modules;
    private ModuleDef open;
    private String category = "All";
    private String search = "";
    private boolean searchFocused;
    private double scroll, drawerScroll;
    private int accent = 0xFF4F8DFF;

    // geometria okna i obszaru kart
    private int wx, wy, ww, wh, cx0, cx1, cy0, cy1;
    // geometria panelu bocznego
    private int drX, drY, drW, drBot, rowsTop, rowsBottom, prevTop, prevH;

    // przeciaganie suwakow i kolorow
    private Rows.Slider dragSlider;
    private Rows.ColorRow dragColor;
    private int dragBar, dragX, dragW;

    public VisualsScreen(Screen parent) {
        super(Text.literal("Hit Visuals"));
        this.parent = parent;
        rebuild();
    }

    private void rebuild() {
        modules = Modules.build(VisualsConfig.get(), this::rebuild);
        open = null;
        drawerScroll = 0;
    }

    @Override
    protected void init() {
        layout();
    }

    private void layout() {
        ww = Math.min(width - 12, 480);
        wh = Math.min(height - 12, 280);
        wx = (width - ww) / 2;
        wy = (height - wh) / 2;
        cx0 = wx + 8;
        cx1 = wx + ww - 8;
        cy0 = wy + 28;
        cy1 = wy + wh - 24;
        drW = Math.min(230, ww - 80);
        drX = wx + ww - drW - 6;
        drY = wy + 26;
        drBot = wy + wh - 24;
    }

    // ---------- pomocnicze ----------
    private static boolean hit(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private boolean isCards() {
        return !"columns".equals(VisualsConfig.get().gui.layout);
    }

    private void changed() {
        HitEffects.reapplyOverlay();
    }

    private void ctext(DrawContext c, String s, int cx, int y, int col) {
        c.drawText(textRenderer, s, cx - textRenderer.getWidth(s) / 2, y, col, false);
    }

    private void openModule(ModuleDef m) {
        open = m;
        drawerScroll = 0;
    }

    private static int groupOf(String cat) {
        return switch (cat) {
            case "Combat" -> 0;
            case "HUD" -> 1;
            case "World" -> 2;
            default -> 3;
        };
    }

    private List<String> categories() {
        Set<String> s = new LinkedHashSet<>();
        s.add("All");
        for (ModuleDef m : modules) s.add(m.category);
        return new ArrayList<>(s);
    }

    private List<ModuleDef> filtered() {
        List<ModuleDef> out = new ArrayList<>();
        String q = search.toLowerCase(Locale.ROOT);
        boolean cards = isCards();
        for (ModuleDef m : modules) {
            if (!q.isEmpty() && !m.name.toLowerCase(Locale.ROOT).contains(q)) continue;
            if (cards && !category.equals("All") && !m.category.equals(category)) continue;
            out.add(m);
        }
        return out;
    }

    private List<ModuleDef> groupItems(List<ModuleDef> list, int g) {
        List<ModuleDef> out = new ArrayList<>();
        for (ModuleDef m : list) if (groupOf(m.category) == g) out.add(m);
        return out;
    }

    private int cols() {
        return Math.max(2, (cx1 - cx0) / 104);
    }

    private int cardW() {
        int n = cols();
        return ((cx1 - cx0) - 8 - GAP * (n - 1)) / n;
    }

    private int panelW() {
        return (cx1 - cx0 - 3 * GAP) / 4;
    }

    private void clampScroll(int total) {
        double max = Math.max(0, total - (cy1 - cy0));
        scroll = Math.max(0, Math.min(scroll, max));
    }

    private void scrollbar(DrawContext c, int total) {
        int view = cy1 - cy0;
        if (total <= view) return;
        int thumbH = Math.max(14, view * view / total);
        int thumbY = cy0 + (int) ((view - thumbH) * (scroll / (total - view)));
        c.fill(cx1 + 2, cy0, cx1 + 4, cy1, 0xFF1A1E26);
        c.fill(cx1 + 2, thumbY, cx1 + 4, thumbY + thumbH, accent);
    }

    private void drawSwitch(DrawContext c, int x, int y, boolean on) {
        RenderUtil.roundRect(c, x, y, 20, 10, 5, on ? accent : 0xFF3A404C);
        RenderUtil.roundRect(c, on ? x + 11 : x + 1, y + 1, 8, 8, 4, 0xFFFFFFFF);
    }

    private int pillX() {
        return wx + ww / 2 - 53;
    }

    // ---------- rysowanie ----------
    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        layout();
        VisualsConfig cfg = VisualsConfig.get();
        accent = 0xFF000000 | VisualsConfig.rgb(cfg.gui.accent, 0x4F8DFF);

        int acc = accent & 0xFFFFFF;
        RenderUtil.roundRect(c, wx - 3, wy - 3, ww + 6, wh + 6, 9, 0x22000000);
        RenderUtil.roundRect(c, wx - 1, wy - 1, ww + 2, wh + 2, 7, 0x44000000);
        RenderUtil.roundRectBorder(c, wx, wy, ww, wh, 6, BG, LINE);
        c.fillGradient(wx + 6, wy + 1, wx + ww - 6, wy + 34, 0x2A000000 | acc, 0x00000000);
        c.fill(wx + 14, wy, wx + ww - 14, wy + 1, accent);
        c.fill(wx + 6, wy + 25, wx + ww - 6, wy + 26, 0xFF1C2029);
        c.fill(wx + 6, wy + wh - 24, wx + ww - 6, wy + wh - 23, 0xFF1C2029);

        drawTop(c, mouseX, mouseY);
        List<ModuleDef> list = filtered();
        if (isCards()) drawCards(c, list, mouseX, mouseY);
        else drawColumns(c, list, mouseX, mouseY);
        drawBottom(c, mouseX, mouseY);
        if (open != null) drawDrawer(c, mouseX, mouseY);
    }

    private void drawTop(DrawContext c, int mx, int my) {
        if (isCards()) {
            int x = cx0;
            for (String cat : categories()) {
                int w = textRenderer.getWidth(cat) + 12;
                boolean sel = cat.equals(category);
                boolean hov = hit(mx, my, x, wy + 5, w, 15);
                RenderUtil.roundRect(c, x, wy + 5, w, 15, 4, sel ? accent : hov ? 0xFF242A36 : 0xFF181C24);
                c.drawText(textRenderer, cat, x + 6, wy + 9, sel ? 0xFFFFFFFF : 0xFFB4BBC9, false);
                x += w + 3;
            }
        } else {
            c.drawText(textRenderer, "LMB toggle   |   RMB settings", cx0, wy + 9, MUTED, false);
        }
        int sx = cx1 - 92;
        RenderUtil.roundRectBorder(c, sx, wy + 5, 92, 15, 4, 0xFF12151B, searchFocused ? accent : LINE);
        boolean placeholder = search.isEmpty() && !searchFocused;
        String shown = placeholder ? "Search..."
                : search + (searchFocused && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
        c.drawText(textRenderer, textRenderer.trimToWidth(shown, 80), sx + 6, wy + 9, placeholder ? MUTED : TEXT, false);
    }

    private void drawBottom(DrawContext c, int mx, int my) {
        int y = wy + wh - 19;
        c.drawText(textRenderer, "Hit Visuals", cx0, y + 4, accent, true);

        boolean cards = isCards();
        int px = pillX();
        RenderUtil.roundRect(c, px, y, 52, 15, 4, cards ? accent : hit(mx, my, px, y, 52, 15) ? 0xFF242A36 : 0xFF181C24);
        ctext(c, "Cards", px + 26, y + 4, cards ? 0xFFFFFFFF : 0xFFB4BBC9);
        RenderUtil.roundRect(c, px + 54, y, 52, 15, 4, !cards ? accent : hit(mx, my, px + 54, y, 52, 15) ? 0xFF242A36 : 0xFF181C24);
        ctext(c, "Columns", px + 54 + 26, y + 4, !cards ? 0xFFFFFFFF : 0xFFB4BBC9);

        int dx0 = cx1 - 40;
        RenderUtil.roundRect(c, dx0, y, 40, 15, 4, hit(mx, my, dx0, y, 40, 15) ? 0xFF2A303C : 0xFF212630);
        ctext(c, "Done", dx0 + 20, y + 4, TEXT);
    }

    private void drawCards(DrawContext c, List<ModuleDef> list, int mx, int my) {
        int cols = cols(), cw = cardW();
        int rows = (list.size() + cols - 1) / cols;
        int total = rows * (CARD_H + GAP);
        clampScroll(total);
        boolean block = open != null;

        c.enableScissor(cx0 - 2, cy0, cx1 + 2, cy1);
        for (int i = 0; i < list.size(); i++) {
            ModuleDef m = list.get(i);
            int x = cx0 + (i % cols) * (cw + GAP);
            int y = cy0 - (int) scroll + (i / cols) * (CARD_H + GAP);
            if (y + CARD_H < cy0 || y > cy1) continue;

            boolean inView = my >= cy0 && my < cy1;
            boolean hov = !block && inView && hit(mx, my, x, y, cw, CARD_H);
            boolean on = m.alwaysOn || m.enabled.getAsBoolean();
            int accBorder = 0x88000000 | (accent & 0xFFFFFF);
            RenderUtil.roundRectBorder(c, x, y, cw, CARD_H, 4, hov ? 0xFF181C24 : 0xFF13161C,
                    hov ? 0xFF3C4558 : (on && !m.alwaysOn) ? accBorder : 0xFF22262E);
            c.drawText(textRenderer, textRenderer.trimToWidth(m.name, cw - 26), x + 7, y + 7, TEXT, false);

            int dcol = (!block && inView && hit(mx, my, x + cw - 18, y + 3, 15, 13)) ? 0xFFFFFFFF : MUTED;
            for (int k = 0; k < 3; k++) {
                c.fill(x + cw - 16 + k * 4, y + 9, x + cw - 14 + k * 4, y + 11, dcol);
            }

            RenderUtil.roundRect(c, x + cw / 2 - 20, y + 19, 40, 26, 7,
                    (on && !m.alwaysOn) ? (0x30000000 | (accent & 0xFFFFFF)) : 0xFF171B22);
            Icons.draw(c, textRenderer, m, x + cw / 2, y + 32, on ? accent : 0xFFAEB5C4);

            int bx = x + 7, by = y + CARD_H - 21, bw = cw - 14;
            boolean bh = !block && inView && hit(mx, my, bx, by, bw, 15);
            int bcol;
            String label;
            if (m.alwaysOn) {
                bcol = bh ? 0xFF2E3A55 : 0xFF263048;
                label = "Open";
            } else if (on) {
                bcol = bh ? 0xFF258A3D : 0xFF1F7A33;
                label = "Enabled";
            } else {
                bcol = bh ? 0xFF2A303C : 0xFF212630;
                label = "Disabled";
            }
            RenderUtil.roundRect(c, bx, by, bw, 15, 4, bcol);
            ctext(c, label, bx + bw / 2, by + 4, (on || m.alwaysOn) ? 0xFFFFFFFF : 0xFF8C95A6);
        }
        c.disableScissor();
        scrollbar(c, total);

        if (list.isEmpty()) {
            ctext(c, "No modules found", (cx0 + cx1) / 2, (cy0 + cy1) / 2, MUTED);
        }
    }

    private void drawColumns(DrawContext c, List<ModuleDef> list, int mx, int my) {
        int pw = panelW();
        int total = 0;
        for (int g = 0; g < 4; g++) {
            total = Math.max(total, PANEL_HEAD + groupItems(list, g).size() * ROW_H + 6);
        }
        clampScroll(total);
        boolean block = open != null;
        boolean inView = my >= cy0 && my < cy1;

        c.enableScissor(cx0 - 2, cy0, cx1 + 2, cy1);
        for (int g = 0; g < 4; g++) {
            List<ModuleDef> items = groupItems(list, g);
            int x = cx0 + g * (pw + GAP), y = cy0 - (int) scroll;
            int h = PANEL_HEAD + items.size() * ROW_H + 6;
            RenderUtil.roundRectBorder(c, x, y, pw, h, 4, 0xFF13161C, 0xFF22262E);
            c.drawText(textRenderer, GROUP_NAMES[g], x + 7, y + 6, accent, false);
            c.fill(x + 6, y + 16, x + pw - 6, y + 17, 0xFF22262E);

            for (int k = 0; k < items.size(); k++) {
                ModuleDef m = items.get(k);
                int ry = y + PANEL_HEAD + k * ROW_H;
                if (!block && inView && hit(mx, my, x + 3, ry, pw - 6, ROW_H)) {
                    RenderUtil.roundRect(c, x + 3, ry, pw - 6, ROW_H, 3, 0xFF1C212B);
                }
                boolean on = m.alwaysOn || m.enabled.getAsBoolean();
                c.drawText(textRenderer, textRenderer.trimToWidth(m.name, pw - 38), x + 7, ry + 4,
                        on ? TEXT : 0xFF8C95A6, false);
                if (m.alwaysOn) {
                    c.drawText(textRenderer, ">", x + pw - 14, ry + 4, MUTED, false);
                } else {
                    drawSwitch(c, x + pw - 28, ry + 2, on);
                }
            }
        }
        c.disableScissor();
        scrollbar(c, total);
    }

    // ---------- panel boczny z ustawieniami ----------
    private static boolean hasPreview(ModuleDef m) {
        return switch (m.id) {
            case "hitmarker", "crosshair", "cooldownring", "targethud" -> true;
            default -> false;
        };
    }

    private static int rowH(Rows.Row r) {
        if (r instanceof Rows.Header) return 16;
        if (r instanceof Rows.Info) return 13;
        if (r instanceof Rows.Toggle) return 17;
        if (r instanceof Rows.Slider) return 24;
        if (r instanceof Rows.ColorRow) return 48;
        return 19;
    }

    private void drawerLayout() {
        int y = drY + 26;
        if (!open.alwaysOn) y += 19;
        prevH = hasPreview(open) ? 58 : 0;
        prevTop = y;
        if (prevH > 0) y += prevH + 4;
        rowsTop = y;
        rowsBottom = drBot - 4;

        int total = 0;
        for (Rows.Row r : open.rows) total += rowH(r);
        double max = Math.max(0, total - (rowsBottom - rowsTop));
        drawerScroll = Math.max(0, Math.min(drawerScroll, max));
    }

    private int drawerTotal() {
        int total = 0;
        for (Rows.Row r : open.rows) total += rowH(r);
        return total;
    }

    private List<Box> boxes() {
        List<Box> out = new ArrayList<>();
        int y = rowsTop - (int) drawerScroll;
        for (Rows.Row r : open.rows) {
            Box b = new Box();
            b.row = r;
            b.y = y;
            b.h = rowH(r);
            out.add(b);
            y += b.h;
        }
        return out;
    }

    private void drawDrawer(DrawContext c, int mx, int my) {
        drawerLayout();
        c.fill(wx + 2, wy + 26, drX - 3, wy + wh - 24, 0x88000000);
        RenderUtil.roundRectBorder(c, drX, drY, drW, drBot - drY, 5, 0xFA10141B, 0xFF2D3340);

        RenderUtil.roundRect(c, drX + 3, drY + 6, 2, 18, 1, accent);
        c.drawText(textRenderer, open.name, drX + 9, drY + 6, 0xFFFFFFFF, true);
        c.drawText(textRenderer, textRenderer.trimToWidth(open.description, drW - 30), drX + 9, drY + 16, MUTED, false);
        boolean xh = hit(mx, my, drX + drW - 18, drY + 3, 14, 14);
        RenderUtil.roundRect(c, drX + drW - 18, drY + 3, 14, 14, 4, xh ? 0xFF5A2430 : 0xFF1C212B);
        ctext(c, "x", drX + drW - 11, drY + 6, TEXT);

        int y = drY + 26;
        if (!open.alwaysOn) {
            c.drawText(textRenderer, "Enabled", drX + 8, y + 5, TEXT, false);
            drawSwitch(c, drX + drW - 30, y + 4, open.enabled.getAsBoolean());
            y += 19;
        }
        if (prevH > 0) drawPreview(c);

        int rx = drX + 8, rw = drW - 20;
        c.enableScissor(drX + 2, rowsTop, drX + drW - 2, rowsBottom);
        for (Box b : boxes()) {
            if (b.y + b.h < rowsTop || b.y > rowsBottom) continue;
            drawRow(c, b, rx, rw, mx, my);
        }
        c.disableScissor();

        int total = drawerTotal();
        int view = rowsBottom - rowsTop;
        if (total > view) {
            int thumbH = Math.max(12, view * view / total);
            int thumbY = rowsTop + (int) ((view - thumbH) * (drawerScroll / (total - view)));
            c.fill(drX + drW - 6, rowsTop, drX + drW - 4, rowsBottom, 0xFF1A1E26);
            c.fill(drX + drW - 6, thumbY, drX + drW - 4, thumbY + thumbH, accent);
        }
    }

    private void drawPreview(DrawContext c) {
        VisualsConfig cfg = VisualsConfig.get();
        int px = drX + 8, pw = drW - 16, py = prevTop, ph = prevH;
        RenderUtil.roundRectBorder(c, px, py, pw, ph, 3, 0xFF151922, 0xFF262B36);
        long t = System.currentTimeMillis();

        c.enableScissor(px + 1, py + 1, px + pw - 1, py + ph - 1);
        if (open.id.equals("targethud")) {
            float sc = Math.min(cfg.targetHud.scale / 100f, (pw - 8f) / TargetHudRenderer.W);
            sc = Math.min(sc, (ph - 8f) / TargetHudRenderer.H);
            sc = Math.max(0.3f, sc);
            float hp = 12f + 8f * (float) (0.5 + 0.5 * Math.sin(t / 900.0));
            TargetHudRenderer.draw(c, textRenderer, px + 4, py + 4, sc, cfg.targetHud, "Steve", hp, 20f, 0f, 12);
        } else {
            VisualsConfig.Crosshair ch = cfg.crosshair;
            int cxp = px + pw / 2, cyp = py + ph / 2;
            float spread = ch.dynamic ? ch.dynamicAmount * (float) (0.5 + 0.5 * Math.sin(t / 500.0)) : 0f;
            boolean onTarget = (t / 1500) % 2 == 1;
            CrosshairRenderer.draw(c, cxp, cyp, ch, spread, onTarget);
            HitHud.drawMarker(c, cxp, cyp, t % 1200, cfg.hitMarker, cfg.hitMarker.color);
        }
        c.disableScissor();
    }

    private void drawRow(DrawContext c, Box b, int rx, int rw, int mx, int my) {
        Rows.Row r = b.row;
        int y = b.y;
        boolean hov = hit(mx, my, rx, y, rw, b.h) && my >= rowsTop && my <= rowsBottom;

        if (r instanceof Rows.Header hd) {
            c.drawText(textRenderer, hd.text, rx, y + 5, accent, false);
            int tw = textRenderer.getWidth(hd.text);
            c.fill(rx + tw + 5, y + 9, rx + rw, y + 10, 0xFF2A2F3A);
        } else if (r instanceof Rows.Info in) {
            c.drawText(textRenderer, textRenderer.trimToWidth(in.text, rw), rx, y + 2, MUTED, false);
        } else if (r instanceof Rows.Toggle t) {
            c.drawText(textRenderer, t.label, rx, y + 5, TEXT, false);
            drawSwitch(c, rx + rw - 20, y + 3, t.get.getAsBoolean());
        } else if (r instanceof Rows.Slider s) {
            double v = s.get.getAsDouble();
            double f = Math.max(0, Math.min(1, (v - s.min) / (s.max - s.min)));
            String val = s.integer ? ((int) Math.round(v)) + s.suffix : String.format(Locale.ROOT, "%.2f", v) + s.suffix;
            c.drawText(textRenderer, s.label, rx, y + 2, TEXT, false);
            c.drawText(textRenderer, val, rx + rw - textRenderer.getWidth(val), y + 2, MUTED, false);
            int ty = y + 14;
            c.fill(rx, ty, rx + rw, ty + 4, 0xFF272B35);
            c.fill(rx, ty, rx + (int) (f * rw), ty + 4, accent);
            int kx = rx + (int) (f * (rw - 4));
            c.fill(kx, ty - 2, kx + 4, ty + 6, 0xFFFFFFFF);
        } else if (r instanceof Rows.ColorRow cr) {
            int rgb = VisualsConfig.hsvToRgb(cr.h, cr.s, cr.v);
            String hex = String.format("#%06X", rgb);
            int hw = textRenderer.getWidth(hex);
            c.drawText(textRenderer, cr.label, rx, y + 2, TEXT, false);
            c.fill(rx + rw - hw - 18, y + 1, rx + rw - hw - 6, y + 11, 0xFF000000);
            c.fill(rx + rw - hw - 17, y + 2, rx + rw - hw - 7, y + 10, 0xFF000000 | rgb);
            c.drawText(textRenderer, hex, rx + rw - hw, y + 2, 0xFFAAAAAA, false);
            for (int bar = 0; bar < 3; bar++) {
                int by = y + 13 + bar * 11;
                for (int i = 0; i < rw; i += 2) {
                    float f = i / (float) (rw - 1);
                    int col;
                    if (bar == 0) col = VisualsConfig.hsvToRgb(f, 1f, 1f);
                    else if (bar == 1) col = VisualsConfig.hsvToRgb(cr.h, f, cr.v);
                    else col = VisualsConfig.hsvToRgb(cr.h, cr.s, f);
                    c.fill(rx + i, by, rx + Math.min(i + 2, rw), by + 8, 0xFF000000 | col);
                }
                float val = bar == 0 ? cr.h : bar == 1 ? cr.s : cr.v;
                int kx = rx + Math.round(val * (rw - 1));
                c.fill(kx - 2, by - 1, kx + 2, by + 9, 0xFF000000);
                c.fill(kx - 1, by, kx + 1, by + 8, 0xFFFFFFFF);
            }
        } else if (r instanceof Rows.Cycle cyc) {
            c.drawText(textRenderer, cyc.label, rx, y + 5, TEXT, false);
            int bx = rx + rw * 2 / 5, bw = rw - rw * 2 / 5;
            RenderUtil.roundRect(c, bx, y + 1, bw, 15, 3, hov ? 0xFF2A3040 : 0xFF222733);
            String val = Presets.shortName(cyc.get.get());
            c.drawText(textRenderer, "<", bx + 4, y + 5, MUTED, false);
            c.drawText(textRenderer, ">", bx + bw - 9, y + 5, MUTED, false);
            ctext(c, textRenderer.trimToWidth(val, bw - 24), bx + bw / 2, y + 5, TEXT);
        } else if (r instanceof Rows.Action ac) {
            RenderUtil.roundRect(c, rx, y + 1, rw, 16, 3, hov ? 0xFF2E3A55 : 0xFF263048);
            ctext(c, ac.label, rx + rw / 2, y + 5, 0xFFFFFFFF);
        }
    }

    // ---------- wejscie ----------
    private void applySlider(int mx) {
        double f = Math.max(0, Math.min(1, (mx - dragX) / (double) (dragW - 1)));
        double v = dragSlider.min + f * (dragSlider.max - dragSlider.min);
        if (dragSlider.integer) v = Math.round(v);
        dragSlider.set.accept(v);
        changed();
    }

    private void applyColor(int mx) {
        float f = (float) Math.max(0, Math.min(1, (mx - dragX) / (double) (dragW - 1)));
        if (dragBar == 0) dragColor.h = f;
        else if (dragBar == 1) dragColor.s = f;
        else dragColor.v = f;
        dragColor.set.accept(String.format("#%06X", VisualsConfig.hsvToRgb(dragColor.h, dragColor.s, dragColor.v)));
        changed();
    }

    @Override
    public boolean mouseClicked(double dmx, double dmy, int button) {
        layout();
        int mx = (int) dmx, my = (int) dmy;
        searchFocused = false;

        if (hit(mx, my, cx1 - 92, wy + 5, 92, 15)) {
            searchFocused = true;
            return true;
        }

        int by = wy + wh - 19;
        if (hit(mx, my, cx1 - 40, by, 40, 15)) {
            close();
            return true;
        }
        VisualsConfig cfg = VisualsConfig.get();
        int px = pillX();
        if (hit(mx, my, px, by, 52, 15)) {
            cfg.gui.layout = "cards";
            scroll = 0;
            return true;
        }
        if (hit(mx, my, px + 54, by, 52, 15)) {
            cfg.gui.layout = "columns";
            scroll = 0;
            return true;
        }

        if (isCards()) {
            int x = cx0;
            for (String cat : categories()) {
                int w = textRenderer.getWidth(cat) + 12;
                if (hit(mx, my, x, wy + 5, w, 15)) {
                    category = cat;
                    scroll = 0;
                    open = null;
                    return true;
                }
                x += w + 3;
            }
        }

        if (open != null) return drawerClick(mx, my);

        if (my < cy0 || my >= cy1) return true;
        List<ModuleDef> list = filtered();
        if (isCards()) cardClick(mx, my, button, list);
        else columnClick(mx, my, button, list);
        return true;
    }

    private void cardClick(int mx, int my, int button, List<ModuleDef> list) {
        int cols = cols(), cw = cardW();
        for (int i = 0; i < list.size(); i++) {
            int x = cx0 + (i % cols) * (cw + GAP);
            int y = cy0 - (int) scroll + (i / cols) * (CARD_H + GAP);
            if (!hit(mx, my, x, y, cw, CARD_H)) continue;
            ModuleDef m = list.get(i);
            int bx = x + 7, by = y + CARD_H - 21, bw = cw - 14;
            if (button == 0 && hit(mx, my, bx, by, bw, 15) && !m.alwaysOn) {
                m.setEnabled.accept(!m.enabled.getAsBoolean());
                changed();
            } else {
                openModule(m);
            }
            return;
        }
    }

    private void columnClick(int mx, int my, int button, List<ModuleDef> list) {
        int pw = panelW();
        for (int g = 0; g < 4; g++) {
            List<ModuleDef> items = groupItems(list, g);
            int x = cx0 + g * (pw + GAP), y = cy0 - (int) scroll;
            for (int k = 0; k < items.size(); k++) {
                int ry = y + PANEL_HEAD + k * ROW_H;
                if (!hit(mx, my, x + 3, ry, pw - 6, ROW_H)) continue;
                ModuleDef m = items.get(k);
                if (button == 1 || m.alwaysOn) {
                    openModule(m);
                } else {
                    m.setEnabled.accept(!m.enabled.getAsBoolean());
                    changed();
                }
                return;
            }
        }
    }

    private boolean drawerClick(int mx, int my) {
        drawerLayout();
        if (!hit(mx, my, drX, drY, drW, drBot - drY)) {
            open = null;
            return true;
        }
        if (hit(mx, my, drX + drW - 18, drY + 3, 14, 14)) {
            open = null;
            return true;
        }
        if (!open.alwaysOn && hit(mx, my, drX + 6, drY + 26, drW - 12, 18)) {
            open.setEnabled.accept(!open.enabled.getAsBoolean());
            changed();
            return true;
        }
        if (my < rowsTop || my > rowsBottom) return true;

        int rx = drX + 8, rw = drW - 20;
        for (Box b : boxes()) {
            if (my >= b.y && my < b.y + b.h && mx >= rx && mx <= rx + rw) {
                rowClick(b, mx, my, rx, rw);
                break;
            }
        }
        return true;
    }

    private void rowClick(Box b, int mx, int my, int rx, int rw) {
        Rows.Row r = b.row;
        if (r instanceof Rows.Toggle t) {
            t.set.accept(!t.get.getAsBoolean());
            changed();
        } else if (r instanceof Rows.Slider s) {
            dragSlider = s;
            dragX = rx;
            dragW = rw;
            applySlider(mx);
        } else if (r instanceof Rows.ColorRow cr) {
            int bar = (my - (b.y + 13)) / 11;
            if (my < b.y + 13 || bar > 2) return;
            dragColor = cr;
            dragBar = bar;
            dragX = rx;
            dragW = rw;
            applyColor(mx);
        } else if (r instanceof Rows.Cycle cyc) {
            String next = Presets.next(cyc.list, cyc.get.get());
            cyc.set.accept(next);
            if (cyc.after != null) cyc.after.accept(next);
            changed();
        } else if (r instanceof Rows.Action ac) {
            ac.run.run();
            changed();
        }
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double ddx, double ddy) {
        if (dragSlider != null) {
            applySlider((int) mx);
            return true;
        }
        if (dragColor != null) {
            applyColor((int) mx);
            return true;
        }
        return super.mouseDragged(mx, my, button, ddx, ddy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragSlider = null;
        dragColor = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (open != null && hit((int) mx, (int) my, drX, drY, drW, drBot - drY)) {
            drawerScroll -= vertical * 14;
            return true;
        }
        scroll -= vertical * 18;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (searchFocused) {
                searchFocused = false;
            } else if (open != null) {
                open = null;
            } else {
                close();
            }
            return true;
        }
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
                search = search.substring(0, search.length() - 1);
                scroll = 0;
            }
            return true;
        }
        if (VisualsClient.openKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && chr >= 32 && chr != 127 && search.length() < 14) {
            search += chr;
            scroll = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public void removed() {
        VisualsConfig.save();
        HitEffects.reapplyOverlay();
    }
}
