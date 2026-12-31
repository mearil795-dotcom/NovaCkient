package nova;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
  private static final int W = 200, ROW = 24;
  private final Config.Mod[] mods = Config.Mod.values();
  private final float[] anim = new float[mods.length];
  private float open;
  private long last = System.nanoTime();

  public MenuScreen() {
    super(Text.literal("Nova Client"));
    for (int i = 0; i < mods.length; i++) anim[i] = mods[i].on ? 1 : 0;
  }
  private int left() { return (width - W) / 2; }
  private int top() { return (height - (34 + (mods.length + 1) * ROW)) / 2; }

  @Override public void renderBackground(DrawContext c, int mx, int my, float delta) {
    c.fill(0, 0, width, height, Ui.mix(0x00000000, 0x99000000, open));
  }
  @Override public void render(DrawContext c, int mx, int my, float delta) {
    long now = System.nanoTime();
    float dt = Math.min((now - last) / 1e9f, 0.05f);
    last = now;
    float ease = 1 - (float) Math.exp(-14 * dt);
    open += (1 - open) * ease;
    int x = left(), y = top() + Math.round((1 - open) * 24);
    Ui.round(c, x, y, W, 34 + (mods.length + 1) * ROW, 0xF0141420);
    c.fill(x + 12, y + 24, x + 12 + Math.round(open * (W - 24)), y + 25, 0xFF8B5CF6);
    c.drawText(textRenderer, "NOVA CLIENT V3", x + 12, y + 12, 0xFFA78BFA, true);
    for (int i = 0; i < mods.length; i++) {
      anim[i] += ((mods[i].on ? 1 : 0) - anim[i]) * ease;
      int ry = y + 30 + i * ROW;
      boolean hover = mx >= x + 6 && mx < x + W - 6 && my >= ry && my < ry + ROW - 3;
      Ui.round(c, x + 6, ry, W - 12, ROW - 3, hover ? 0xFF2A2A3D : 0xFF1E1E2C);
      c.drawText(textRenderer, mods[i].label, x + 14, ry + 8, 0xFFE5E7EB, false);
      Ui.round(c, x + W - 42, ry + 5, 28, 13, Ui.mix(0xFF4B4B5C, 0xFF8B5CF6, anim[i]));
      Ui.round(c, x + W - 40 + Math.round(anim[i] * 15), ry + 7, 9, 9, 0xFFFFFFFF);
    }
    int by = y + 30 + mods.length * ROW;
    boolean over = mx >= x + 6 && mx < x + W - 6 && my >= by && my < by + ROW - 3;
    Ui.round(c, x + 6, by, W - 12, ROW - 3, over ? 0xFFA78BFA : 0xFF8B5CF6);
    c.drawCenteredTextWithShadow(textRenderer, "Alih HUD (drag)", x + W / 2, by + 8, 0xFFFFFFFF);
  }
  @Override public boolean mouseClicked(Click click, boolean doubled) {
    int x = left(), y = top();
    for (int i = 0; i < mods.length; i++) {
      int ry = y + 30 + i * ROW;
      if (click.button() == 0 && click.x() >= x + 6 && click.x() < x + W - 6
          && click.y() >= ry && click.y() < ry + ROW - 3) {
        mods[i].on = !mods[i].on;
        Config.save();
        return true;
      }
    }
    int by = y + 30 + mods.length * ROW;
    if (click.button() == 0 && click.x() >= x + 6 && click.x() < x + W - 6
        && click.y() >= by && click.y() < by + ROW - 3) {
      client.setScreen(new HudEditScreen());
      return true;
    }
    return super.mouseClicked(click, doubled);
  }
  @Override public boolean shouldPause() { return false; }
}
