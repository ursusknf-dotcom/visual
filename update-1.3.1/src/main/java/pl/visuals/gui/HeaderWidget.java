package pl.visuals.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

public class HeaderWidget extends ClickableWidget {
    private final int color;
    private final boolean line;

    public HeaderWidget(int x, int y, int w, Text text, int color, boolean line) {
        super(x, y, w, 12, text);
        this.color = color;
        this.line = line;
        this.active = false;
    }

    @Override
    protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
        var tr = MinecraftClient.getInstance().textRenderer;
        ctx.drawText(tr, getMessage(), getX(), getY() + 2, color, true);
        if (line) {
            int tw = tr.getWidth(getMessage());
            ctx.fill(getX() + tw + 6, getY() + 6, getX() + getWidth(), getY() + 7, 0xFF2F2F48);
        }
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
    }
}
