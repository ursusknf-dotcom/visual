package pl.visuals.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;
import pl.visuals.CrosshairRenderer;
import pl.visuals.HitEffects;
import pl.visuals.HitHud;
import pl.visuals.Presets;
import pl.visuals.RenderUtil;
import pl.visuals.TargetHudRenderer;
import pl.visuals.VisualsClient;
import pl.visuals.VisualsConfig;
import pl.visuals.gui.Rows.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VisualsScreen extends Screen {
    private static final String[] CATS = {"Combat", "HUD", "Animations", "Sound", "World", "Client"};

    private static final int PANEL = 0xD8142034;
    private static final int PANEL_BORDER = 0xFF2C4166;
    private static final int ROW = 0x8022324D;
    private static final int ROW_ON = 0xB0294570;
    private static final int ROW_HOVER = 0xB02F4F80;
    private static final int TEXT_ON = 0xFFFFFFFF;
    private static final int TEXT_OFF = 0xFFB4C1D8;
    private static final int DIM = 0xFF8393AE;
    private static final int SW_OFF = 0xFF36435C;
    private static final int KNOB_OFF = 0xFF8D9AB4;
    private static final int DRAWER = 0xFA101A2C;
    private static final float TS = 0.9f;

    private interface Drag {
        void apply(double vx);
    }

    private static class Hit {
        int x, y, w, h, clipTop, clipBottom;
        Runnable click, rclick;
        Drag drag;
    }

    private final Screen parent;
    private List<ModuleDef> modules;
    private String search = "";
    private boolean searchFocused;
    private ModuleDef open;
    private double drawerScroll;
    private int maxDrawerScroll;
    private boolean dropdownOpen;
    private String status = "";
    private long statusUntil;
    private final List<Hit> hits = new ArrayList<>();
    private Hit dragHit;
    private float scale = 1f;
    private int W, H;
    private int accent = 0xFF5E9BFF;
    private int clipTop = Integer.MIN_VALUE, clipBottom = Integer.MAX_VALUE;

    public VisualsScreen(Screen parent) {
        super(Text.literal("Hit Visuals"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        modules = Modules.build(VisualsConfig.get(), this::refreshModules);
    }

    private void refreshModules() {
        modules = Modules.build(VisualsConfig.get(), this::refreshModules);
        open = null;
        HitEffects.reapplyOverlay();
    }

    // ---------------- helpers ----------------
    private void computeScale() {
        scale = Math.max(0.35f, Math.min(1.6f, Math.min(width / 820f, height / 330f)));
        W = Math.round(width / scale);
        H = Math.round(height / scale);
    }

    private void addHit(int x, int y, int w, int h, Runnable click, Runnable rclick, Drag drag) {
        Hit hit = new Hit();
        hit.x = x;
        hit.y = y;
        hit.w = w;
        hit.h = h;
        hit.click = click;
        hit.rclick = rclick;
        hit.drag = drag;
        hit.clipTop = clipTop;
        hit.clipBottom = clipBottom;
        hits.add(hit);
    }

    private static boolean inside(int vx, int vy, int x, int y, int w, int h) {
        return vx >= x && vx < x + w && vy >= y && vy < y + h;
    }

    private void txt(DrawContext c, String s, float x, float y, int color, float sc) {
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(sc, sc, 1f);
        c.drawText(textRenderer, s, 0, 0, color, false);
        m.pop();
    }

    private void txtB(DrawContext c, String s, float x, float y, int color, float sc) {
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate(x, y, 0);
        m.scale(sc, sc, 1f);
        c.drawText(textRenderer, Text.literal(s).formatted(Formatting.BOLD), 0, 0, color, false);
        m.pop();
    }

    private int tw(String s, float sc) {
        return Math.round(textRenderer.getWidth(s) * sc);
    }

    private void clip(DrawContext c, int x1, int y1, int x2, int y2) {
        c.enableScissor(Math.round(x1 * scale), Math.round(y1 * scale), Math.round(x2 * scale), Math.round(y2 * scale));
    }

    private void changed() {
        HitEffects.reapplyOverlay();
    }

    private void toggle(ModuleDef m) {
        m.setEnabled.accept(!m.enabled.getAsBoolean());
        changed();
    }

    private void openModule(ModuleDef m) {
        open = m;
        drawerScroll = 0;
        dropdownOpen = false;
    }

    private void say(String s) {
        status = s;
        statusUntil = System.currentTimeMillis() + 2500;
    }

    private List<ModuleDef> inCategory(String cat) {
        String q = search.toLowerCase(Locale.ROOT).trim();
        List<ModuleDef> out = new ArrayList<>();
        for (ModuleDef m : modules) {
            if (!m.category.equals(cat)) continue;
            if (!q.isEmpty() && !m.name.toLowerCase(Locale.ROOT).contains(q)) continue;
            out.add(m);
        }
        return out;
    }

    // ---------------- render ----------------
    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        computeScale();
        hits.clear();
        clipTop = Integer.MIN_VALUE;
        clipBottom = Integer.MAX_VALUE;
        VisualsConfig cfg = VisualsConfig.get();
        accent = 0xFF000000 | VisualsConfig.rgb(cfg.gui.accent, 0x5E9BFF);

        int vx = (int) (mouseX / scale);
        int vy = (int) (mouseY / scale);
        boolean blocked = open != null || dropdownOpen;

        MatrixStack m = c.getMatrices();
        m.push();
        m.scale(scale, scale, 1f);

        drawTopBar(c, vx, vy);
        drawColumns(c, vx, vy, blocked);
        drawHint(c);
        if (System.currentTimeMillis() < statusUntil) {
            txt(c, status, (W - tw(status, 1f)) / 2f, 22, accent, 1f);
        }
        if (dropdownOpen) drawDropdown(c, vx, vy);
        if (open != null) drawDrawer(c, vx, vy);

        m.pop();
    }

    private void drawTopBar(DrawContext c, int vx, int vy) {
        txtB(c, "hit", 18, 7, TEXT_ON, 2.6f);
        int lx = 18 + Math.round(textRenderer.getWidth("hit") * 2.6f) + 5;
        txt(c, "VISUALS", lx, 8, DIM, 0.7f);

        int fw = 150, fh = 16, fx = W - 14 - fw, fy = 14;
        int cw = 86, cx = fx - 8 - cw;

        // Configs pill
        boolean hc = inside(vx, vy, cx, fy, cw, fh);
        RenderUtil.roundRectBorder(c, cx, fy, cw, fh, 8, hc ? 0xF01C2B45 : 0xE0142034, dropdownOpen ? accent : PANEL_BORDER);
        for (int i = 0; i < 3; i++) {
            c.fill(cx + 9, fy + 4 + i * 3, cx + 9 + (i == 1 ? 6 : 8), fy + 5 + i * 3, accent);
        }
        txt(c, "Configs", cx + 23, fy + 4, TEXT_ON, TS);
        txt(c, "v", cx + cw - 14, fy + 4, DIM, TS);
        addHit(cx, fy, cw, fh, () -> dropdownOpen = !dropdownOpen, null, null);

        // filter pill
        RenderUtil.roundRectBorder(c, fx, fy, fw, fh, 8, 0xE0142034, searchFocused ? accent : PANEL_BORDER);
        String shown;
        int col;
        if (search.isEmpty() && !searchFocused) {
            shown = "Type to filter...";
            col = DIM;
        } else {
            shown = search + ((searchFocused && (System.currentTimeMillis() / 500) % 2 == 0) ? "_" : "");
            col = TEXT_ON;
        }
        shown = textRenderer.trimToWidth(shown, Math.round((fw - 34) / TS));
        txt(c, shown, fx + 9, fy + 4, col, TS);
        RenderUtil.ring(c, fx + fw - 14, fy + 7, 3, 3, 12, 1, DIM);
        c.fill(fx + fw - 12, fy + 9, fx + fw - 10, fy + 11, DIM);
        c.fill(fx + fw - 10, fy + 11, fx + fw - 8, fy + 13, DIM);
        addHit(fx, fy, fw, fh, () -> searchFocused = true, null, null);
    }

    private void drawColumns(DrawContext c, int vx, int vy, boolean blocked) {
        int gap = 6, margin = 14;
        int cw = Math.min(150, (W - 2 * margin - gap * 5) / 6);
        int total = cw * 6 + gap * 5;
        int x0 = (W - total) / 2;
        int y0 = 44;
        for (int i = 0; i < CATS.length; i++) {
            String cat = CATS[i];
            List<ModuleDef> list = inCategory(cat);
            int x = x0 + i * (cw + gap);
            int ph = 26 + Math.max(1, list.size()) * 20 + 2;
            RenderUtil.roundRectBorder(c, x, y0, cw, ph, 7, PANEL, PANEL_BORDER);
            catIcon(c, cat, x + 8, y0 + 7, accent);
            txtB(c, cat, x + 23, y0 + 7, TEXT_ON, 1.0f);
            String cnt = String.valueOf(list.size());
            txt(c, cnt, x + cw - 8 - tw(cnt, 0.8f), y0 + 8, DIM, 0.8f);
            c.fill(x + 6, y0 + 21, x + cw - 6, y0 + 22, 0x30FFFFFF);
            int y = y0 + 26;
            for (ModuleDef m : list) {
                drawModuleRow(c, m, x + 4, y, cw - 8, vx, vy, blocked);
                y += 20;
            }
        }
    }

    private void drawModuleRow(DrawContext c, ModuleDef m, int x, int y, int w, int vx, int vy, boolean blocked) {
        boolean toggleable = !m.alwaysOn;
        boolean on = toggleable && m.enabled.getAsBoolean();
        boolean hov = !blocked && inside(vx, vy, x, y, w, 18);
        RenderUtil.roundRect(c, x, y, w, 18, 5, on ? ROW_ON : hov ? ROW_HOVER : ROW);
        if (on) RenderUtil.roundRect(c, x + 2, y + 5, 2, 8, 1, accent);

        int right = x + w - 6;
        int sx = right - 22;
        int chevX = toggleable ? sx - 11 : right - 6;
        int maxName = chevX - (x + 9) - 3;
        String name = textRenderer.trimToWidth(m.name, Math.round(maxName / TS));
        int col = (on || !toggleable) ? TEXT_ON : TEXT_OFF;
        if (on) txtB(c, name, x + 9, y + 5, col, TS);
        else txt(c, name, x + 9, y + 5, col, TS);
        txt(c, ">", chevX, y + 5, DIM, TS);
        if (toggleable) drawSwitch(c, sx, y + 4, on);

        addHit(x, y, w, 18, () -> openModule(m), () -> {
            if (toggleable) toggle(m);
        }, null);
        if (toggleable) {
            addHit(sx - 3, y, 28, 18, () -> toggle(m), () -> toggle(m), null);
        }
    }

    private void drawSwitch(DrawContext c, int x, int y, boolean on) {
        RenderUtil.roundRect(c, x, y, 22, 10, 5, on ? accent : SW_OFF);
        RenderUtil.roundRect(c, on ? x + 13 : x + 1, y + 1, 8, 8, 4, on ? 0xFFFFFFFF : KNOB_OFF);
    }

    private void catIcon(DrawContext c, String cat, int x, int y, int col) {
        switch (cat) {
            case "Combat" -> {
                for (int i = 0; i < 8; i++) {
                    c.fill(x + i, y + i, x + i + 2, y + i + 2, col);
                    c.fill(x + 7 - i, y + i, x + 9 - i, y + i + 2, col);
                }
            }
            case "HUD" -> {
                RenderUtil.roundRect(c, x, y + 1, 10, 7, 2, col);
                c.fill(x + 3, y + 9, x + 7, y + 10, col);
            }
            case "Animations" -> {
                RenderUtil.roundRect(c, x, y + 3, 5, 5, 2, col);
                RenderUtil.roundRect(c, x + 6, y + 1, 4, 4, 2, col);
            }
            case "Sound" -> {
                c.fill(x, y + 3, x + 3, y + 7, col);
                c.fill(x + 3, y + 1, x + 5, y + 9, col);
                c.fill(x + 7, y + 2, x + 8, y + 8, col);
            }
            case "World" -> {
                RenderUtil.ring(c, x + 5, y + 5, 4, 4, 16, 1, col);
                c.fill(x + 5, y + 1, x + 6, y + 9, col);
                c.fill(x + 1, y + 5, x + 9, y + 6, col);
            }
            default -> {
                RenderUtil.roundRect(c, x + 2, y + 2, 6, 6, 3, col);
                c.fill(x + 4, y, x + 6, y + 2, col);
                c.fill(x + 4, y + 8, x + 6, y + 10, col);
                c.fill(x, y + 4, x + 2, y + 6, col);
                c.fill(x + 8, y + 4, x + 10, y + 6, col);
            }
        }
    }

    private void drawHint(DrawContext c) {
        String key = VisualsClient.openKey.getBoundKeyLocalizedText().getString();
        String hint = "Click: settings    |    Right click: toggle    |    " + key + ": close";
        txt(c, hint, (W - tw(hint, 0.8f)) / 2f, H - 14, DIM, 0.8f);
    }

    // ---------------- configs dropdown ----------------
    private void drawDropdown(DrawContext c, int vx, int vy) {
        addHit(0, 0, W, H, () -> dropdownOpen = false, () -> dropdownOpen = false, null);
        int fw = 150, fx = W - 14 - fw, cw = 86, cx = fx - 8 - cw;
        int dy = 14 + 16 + 3, dw = 104, rowH = 16;
        String[] labels = {"Save slot 1", "Save slot 2", "Save slot 3", "Load slot 1", "Load slot 2", "Load slot 3", "Reset all"};
        int dh = labels.length * rowH + 8;
        RenderUtil.roundRectBorder(c, cx, dy, dw, dh, 6, DRAWER, PANEL_BORDER);
        addHit(cx, dy, dw, dh, () -> {
        }, () -> {
        }, null);
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            int ry = dy + 4 + i * rowH;
            if (inside(vx, vy, cx + 3, ry, dw - 6, rowH)) {
                RenderUtil.roundRect(c, cx + 3, ry, dw - 6, rowH - 1, 4, ROW_HOVER);
            }
            txt(c, labels[i], cx + 11, ry + 4, i == 6 ? 0xFFFF8A8A : TEXT_ON, TS);
            addHit(cx + 3, ry, dw - 6, rowH, () -> dropdownAction(idx), null, null);
        }
    }

    private void dropdownAction(int i) {
        dropdownOpen = false;
        if (i < 3) {
            VisualsConfig.saveSlot(i + 1);
            say("Saved to slot " + (i + 1));
        } else if (i < 6) {
            int slot = i - 2;
            if (VisualsConfig.loadSlot(slot)) {
                refreshModules();
                say("Loaded slot " + slot);
            } else {
                say("Slot " + slot + " is empty");
            }
        } else {
            VisualsConfig.reset();
            refreshModules();
            say("Reset to default");
        }
    }

    // ---------------- settings drawer ----------------
    private static boolean hasPreview(String id) {
        return switch (id) {
            case "crosshair", "hitmarker", "killeffect", "cooldownring", "combo", "targethud" -> true;
            default -> false;
        };
    }

    private static int rowHeight(Row r) {
        if (r instanceof Header) return 16;
        if (r instanceof Info) return 13;
        if (r instanceof Toggle) return 17;
        if (r instanceof Slider) return 24;
        if (r instanceof ColorRow) return 48;
        if (r instanceof Cycle) return 18;
        if (r instanceof Action) return 19;
        return 0;
    }

    private void drawDrawer(DrawContext c, int vx, int vy) {
        ModuleDef m = open;
        addHit(0, 0, W, H, () -> open = null, () -> open = null, null);
        c.fill(0, 0, W, H, 0x90000000);

        int pw = Math.min(280, W - 40), ph = Math.min(H - 60, 330);
        int px = (W - pw) / 2, py = (H - ph) / 2;
        addHit(px, py, pw, ph, () -> {
        }, () -> {
        }, null);
        RenderUtil.roundRectBorder(c, px, py, pw, ph, 9, DRAWER, PANEL_BORDER);
        RenderUtil.roundRect(c, px + 8, py + 10, 3, 22, 1, accent);
        txtB(c, m.name, px + 16, py + 9, TEXT_ON, 1.1f);
        txt(c, textRenderer.trimToWidth(m.description, Math.round((pw - 90) / 0.8f)), px + 16, py + 23, DIM, 0.8f);

        int xx = px + pw - 24;
        boolean xh = inside(vx, vy, xx, py + 8, 16, 16);
        RenderUtil.roundRect(c, xx, py + 8, 16, 16, 5, xh ? 0xFF5A2A3A : 0xFF22304A);
        txt(c, "x", xx + 5, py + 12, TEXT_ON, TS);
        addHit(xx, py + 8, 16, 16, () -> open = null, null, null);

        if (!m.alwaysOn) {
            boolean on = m.enabled.getAsBoolean();
            int sx = px + pw - 54;
            drawSwitch(c, sx, py + 11, on);
            addHit(sx - 3, py + 8, 28, 16, () -> toggle(m), null, null);
        }
        c.fill(px + 10, py + 38, px + pw - 10, py + 39, 0x30FFFFFF);

        int top = py + 44;
        if (hasPreview(m.id)) {
            drawPreview(c, m.id, px + 12, top, pw - 24, 54);
            top += 62;
        }
        int bottom = py + ph - 10;
        int rx = px + 14, rw = pw - 28 - 4;
        int total = 0;
        for (Row r : m.rows) total += rowHeight(r);
        maxDrawerScroll = Math.max(0, total - (bottom - top));
        drawerScroll = Math.max(0, Math.min(drawerScroll, maxDrawerScroll));

        clip(c, px + 2, top, px + pw - 2, bottom);
        clipTop = top;
        clipBottom = bottom;
        int y = top - (int) drawerScroll;
        for (Row r : m.rows) {
            y += drawRow(c, r, rx, y, rw, vx, vy);
        }
        c.disableScissor();
        clipTop = Integer.MIN_VALUE;
        clipBottom = Integer.MAX_VALUE;

        if (maxDrawerScroll > 0) {
            int view = bottom - top;
            int thumbH = Math.max(14, view * view / (view + maxDrawerScroll));
            int thumbY = top + (int) ((view - thumbH) * (drawerScroll / maxDrawerScroll));
            c.fill(px + pw - 8, top, px + pw - 6, bottom, 0x30FFFFFF);
            c.fill(px + pw - 8, thumbY, px + pw - 6, thumbY + thumbH, accent);
        }
    }

    private int drawRow(DrawContext c, Row r, int x, int y, int w, int vx, int vy) {
        boolean vis = vy >= clipTop && vy <= clipBottom;

        if (r instanceof Header hd) {
            txt(c, hd.text, x, y + 5, accent, TS);
            c.fill(x + tw(hd.text, TS) + 6, y + 9, x + w, y + 10, 0x30FFFFFF);
            return 16;
        }
        if (r instanceof Info inf) {
            txt(c, textRenderer.trimToWidth(inf.text, Math.round(w / 0.85f)), x, y + 2, DIM, 0.85f);
            return 13;
        }
        if (r instanceof Toggle tg) {
            txt(c, tg.label, x, y + 4, TEXT_ON, TS);
            drawSwitch(c, x + w - 22, y + 3, tg.get.getAsBoolean());
            addHit(x, y, w, 17, () -> tg.set.accept(!tg.get.getAsBoolean()), null, null);
            return 17;
        }
        if (r instanceof Slider sl) {
            double v = sl.get.getAsDouble();
            double f = Math.max(0, Math.min(1, (v - sl.min) / (sl.max - sl.min)));
            String val = sl.integer
                    ? String.valueOf(Math.round(v)) + sl.suffix
                    : String.format(Locale.ROOT, "%.2f", v) + sl.suffix;
            txt(c, sl.label, x, y + 2, TEXT_ON, TS);
            txt(c, val, x + w - tw(val, TS), y + 2, DIM, TS);
            RenderUtil.roundRect(c, x, y + 14, w, 4, 2, SW_OFF);
            RenderUtil.roundRect(c, x, y + 14, Math.max(4, (int) Math.round(f * w)), 4, 2, accent);
            RenderUtil.roundRect(c, x + (int) Math.round(f * (w - 6)), y + 12, 6, 8, 3, 0xFFFFFFFF);
            Drag d = px -> {
                double ff = Math.max(0, Math.min(1, (px - x) / (double) w));
                double nv = sl.min + ff * (sl.max - sl.min);
                nv = sl.integer ? Math.round(nv) : Math.round(nv * 100.0) / 100.0;
                sl.set.accept(nv);
            };
            addHit(x, y + 8, w, 14, () -> {
            }, null, d);
            return 24;
        }
        if (r instanceof ColorRow cr) {
            int rgb = VisualsConfig.hsvToRgb(cr.h, cr.s, cr.v);
            String hex = String.format("#%06X", rgb);
            int hw = tw(hex, TS);
            txt(c, cr.label, x, y + 2, TEXT_ON, TS);
            txt(c, hex, x + w - hw, y + 2, DIM, TS);
            c.fill(x + w - hw - 18, y + 1, x + w - hw - 6, y + 10, 0xFF000000);
            c.fill(x + w - hw - 17, y + 2, x + w - hw - 7, y + 9, 0xFF000000 | rgb);
            for (int b = 0; b < 3; b++) {
                final int bar = b;
                int by = y + 13 + b * 11;
                for (int i = 0; i < w; i += 2) {
                    float f = i / (float) (w - 1);
                    int col = bar == 0 ? VisualsConfig.hsvToRgb(f, 1f, 1f)
                            : bar == 1 ? VisualsConfig.hsvToRgb(cr.h, f, cr.v)
                            : VisualsConfig.hsvToRgb(cr.h, cr.s, f);
                    c.fill(x + i, by, x + Math.min(i + 2, w), by + 8, 0xFF000000 | col);
                }
                float val = bar == 0 ? cr.h : bar == 1 ? cr.s : cr.v;
                int kx = x + Math.round(val * (w - 1));
                c.fill(kx - 2, by - 1, kx + 2, by + 9, 0xFF000000);
                c.fill(kx - 1, by, kx + 1, by + 8, 0xFFFFFFFF);
                Drag d = px -> {
                    float ff = (float) Math.max(0, Math.min(1, (px - x) / (double) (w - 1)));
                    if (bar == 0) cr.h = ff;
                    else if (bar == 1) cr.s = ff;
                    else cr.v = ff;
                    cr.set.accept(String.format("#%06X", VisualsConfig.hsvToRgb(cr.h, cr.s, cr.v)));
                };
                addHit(x, by - 1, w, 10, () -> {
                }, null, d);
            }
            return 48;
        }
        if (r instanceof Cycle cy) {
            txt(c, cy.label, x, y + 5, TEXT_ON, TS);
            int bx = x + w * 2 / 5, bw = w - w * 2 / 5;
            boolean hov = vis && inside(vx, vy, bx, y + 1, bw, 15);
            RenderUtil.roundRect(c, bx, y + 1, bw, 15, 4, hov ? ROW_HOVER : ROW_ON);
            String val = textRenderer.trimToWidth(Presets.shortName(cy.get.get()), Math.round((bw - 26) / TS));
            txt(c, "<", bx + 5, y + 5, DIM, TS);
            txt(c, ">", bx + bw - 10, y + 5, DIM, TS);
            txt(c, val, bx + (bw - tw(val, TS)) / 2f, y + 5, TEXT_ON, TS);
            addHit(bx, y + 1, bw, 15, () -> {
                String next = Presets.next(cy.list, cy.get.get());
                cy.set.accept(next);
                if (cy.after != null) cy.after.accept(next);
            }, null, null);
            return 18;
        }
        if (r instanceof Action ac) {
            boolean hov = vis && inside(vx, vy, x, y + 1, w, 16);
            RenderUtil.roundRect(c, x, y + 1, w, 16, 4, hov ? 0xFF34548A : 0xFF2A4470);
            txt(c, ac.label, x + (w - tw(ac.label, TS)) / 2f, y + 5, 0xFFFFFFFF, TS);
            addHit(x, y + 1, w, 16, ac.run, null, null);
            return 19;
        }
        return 0;
    }

    private void drawPreview(DrawContext c, String id, int x, int y, int w, int h) {
        VisualsConfig cfg = VisualsConfig.get();
        RenderUtil.roundRectBorder(c, x, y, w, h, 6, 0xFF0B1220, 0xFF22304A);
        long t = System.currentTimeMillis();
        int cx = x + w / 2, cy = y + h / 2;
        clip(c, x + 2, y + 2, x + w - 2, y + h - 2);
        switch (id) {
            case "crosshair" -> {
                VisualsConfig.Crosshair ch = cfg.crosshair;
                float spread = ch.dynamic ? ch.dynamicAmount * (float) (0.5 + 0.5 * Math.sin(t / 500.0)) : 0f;
                CrosshairRenderer.draw(c, cx, cy, ch, spread, (t / 1500) % 2 == 1);
            }
            case "hitmarker" -> {
                CrosshairRenderer.draw(c, cx, cy, cfg.crosshair, 0f, false);
                HitHud.drawMarker(c, cx, cy, t % 1200, cfg.hitMarker, cfg.hitMarker.color);
            }
            case "killeffect" -> {
                CrosshairRenderer.draw(c, cx, cy, cfg.crosshair, 0f, false);
                HitHud.drawMarker(c, cx, cy, t % 1200, cfg.hitMarker, cfg.kill.markerColor);
            }
            case "cooldownring" -> {
                float prog = (t % 2000) / 2000f;
                int n = (int) (prog * 48);
                int th = Math.max(1, cfg.cooldownRing.thickness);
                int col = VisualsConfig.argb(cfg.cooldownRing.color, 255, 0x5E9BFF);
                for (int i = 0; i < n; i++) {
                    double ang = -Math.PI / 2 + i * Math.PI * 2 / 48;
                    int px = cx + (int) Math.round(Math.cos(ang) * cfg.cooldownRing.radius) - th / 2;
                    int py = cy + (int) Math.round(Math.sin(ang) * cfg.cooldownRing.radius) - th / 2;
                    c.fill(px, py, px + th, py + th, col);
                }
            }
            case "combo" -> {
                long since = t % 1400;
                float pop = since < 150 ? 1f + 0.4f * (1f - since / 150f) : 1f;
                float sc = Math.min(2.2f, Math.max(0.6f, cfg.combo.scale / 100f)) * pop;
                MatrixStack ms = c.getMatrices();
                ms.push();
                ms.translate(cx, cy - 4 * sc, 0);
                ms.scale(sc, sc, 1f);
                c.drawText(textRenderer, "3x", -textRenderer.getWidth("3x") / 2, 0,
                        VisualsConfig.argb(cfg.combo.color, 255, 0xFFFFFF), true);
                ms.pop();
            }
            case "targethud" -> {
                float sc = Math.min(cfg.targetHud.scale / 100f, (w - 8f) / TargetHudRenderer.W);
                sc = Math.max(0.3f, Math.min(sc, (h - 6f) / TargetHudRenderer.H));
                float hp = 12f + 8f * (float) (0.5 + 0.5 * Math.sin(t / 900.0));
                int tx = x + (w - Math.round(TargetHudRenderer.W * sc)) / 2;
                TargetHudRenderer.draw(c, textRenderer, tx, y + 3, sc, cfg.targetHud, "Steve", hp, 20f, 0f, 12);
            }
            default -> {
            }
        }
        c.disableScissor();
    }

    // ---------------- input ----------------
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        computeScale();
        int vx = (int) (mx / scale), vy = (int) (my / scale);
        searchFocused = false;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (vx >= h.x && vx < h.x + h.w && vy >= h.y && vy < h.y + h.h
                    && vy >= h.clipTop && vy <= h.clipBottom) {
                if (button == 1) {
                    if (h.rclick != null) h.rclick.run();
                } else {
                    if (h.drag != null) {
                        dragHit = h;
                        h.drag.apply(mx / scale);
                    }
                    if (h.click != null) h.click.run();
                }
                changed();
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragHit != null && dragHit.drag != null) {
            dragHit.drag.apply(mx / scale);
            changed();
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragHit = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (open != null) {
            drawerScroll = Math.max(0, Math.min(maxDrawerScroll, drawerScroll - vertical * 16));
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_ENTER) {
                searchFocused = false;
            } else if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
                search = search.substring(0, search.length() - 1);
            }
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (dropdownOpen) {
                dropdownOpen = false;
                return true;
            }
            if (open != null) {
                open = null;
                return true;
            }
        }
        if (VisualsClient.openKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && chr >= 32 && chr != 127 && search.length() < 24) {
            search += chr;
            return true;
        }
        return false;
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
