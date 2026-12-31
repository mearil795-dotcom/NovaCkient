package nova;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditScreen extends Screen {
  private Config.Mod held;
  private double offX, offY;
  public HudEditScreen() { super(Text.literal("Alih HUD")); }

  @Override public void renderBackground(DrawContext c, int mx, int my, float delta) {
    c.fill(0, 0, width, height, 0x50000000);
  }
  @Override public void render(DrawContext c, int mx, int my, float delta) {
    for (var m : Config.Mod.values()) {
      if (!m.on || m.dx < 0) continue;
      int color = m == held ? 0xFFFFFFFF : 0xFF8B5CF6;
      c.fill(m.x - 1, m.y - 1, m.x + m.w + 1, m.y, color);
      c.fill(m.x - 1, m.y + m.h, m.x + m.w + 1, m.y + m.h + 1, color);
      c.fill(m.x - 1, m.y, m.x, m.y + m.h, color);
      c.fill(m.x + m.w, m.y, m.x + m.w + 1, m.y + m.h, color);
    }
    c.drawCenteredTextWithShadow(textRenderer, "Drag HUD ke mana-mana. Tekan ESC untuk siap.",
        width / 2, height / 2, 0xFFFFFFFF);
  }
  @Override public boolean mouseClicked(Click click, boolean doubled) {
    for (var m : Config.Mod.values()) {
      if (m.on && m.dx >= 0 && click.x() >= m.x && click.x() < m.x + m.w
          && click.y() >= m.y && click.y() < m.y + m.h) {
        held = m;
        offX = click.x() - m.x;
        offY = click.y() - m.y;
        return true;
      }
    }
    return super.mouseClicked(click, doubled);
  }
  @Override public boolean mouseDragged(Click click, double dx, double dy) {
    if (held == null) return false;
    held.x = (int) (click.x() - offX);
    held.y = (int) (click.y() - offY);
    return true;
  }
  @Override public boolean mouseReleased(Click click) {
    held = null;
    Config.save();
    return true;
  }
  @Override public void close() { Config.save(); client.setScreen(new MenuScreen()); }
  @Override public boolean shouldPause() { return false; }
}
