package nova;
import java.util.Random;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public class NovaTitleScreen extends Screen {
  private static final String[] LABELS = {"SINGLEPLAYER", "MULTIPLAYER", "OPTIONS", "KELUAR"};
  private final float[] glow = new float[4];
  public NovaTitleScreen() { super(Text.literal("Nova Client")); }

  private int bx() { return width / 2 - 80; }
  private int by(int i) { return height / 2 - 24 + i * 26; }
  private boolean over(double x, double y, int i) {
    return x >= bx() && x < bx() + 160 && y >= by(i) && y < by(i) + 22;
  }
  private static void circle(DrawContext c, int x, int y, int r, int color) {
    for (int dy = -r; dy <= r; dy++) {
      int dx = (int) Math.sqrt(r * r - dy * dy);
      c.fill(x - dx, y + dy, x + dx + 1, y + dy + 1, color);
    }
  }
  private void disk(DrawContext c, int cx, int cy, int r, double t, boolean front) {
    var rnd = new Random(7);
    for (int i = 0; i < 700; i++) {
      float k = rnd.nextFloat();
      double rad = r * (1.15 + k * 1.5);
      double a = rnd.nextDouble() * Math.PI * 2 + t * (1.4 - k);
      if ((Math.sin(a) > 0) != front) continue;
      int x = cx + (int) (Math.cos(a) * rad), y = cy + (int) (Math.sin(a) * rad * 0.28 - Math.cos(a) * rad * 0.1);
      c.fill(x, y, x + 3, y + 1, Ui.mix(0xFFFFE3A3, 0x407C3AED, k));
    }
  }
  @Override public void renderBackground(DrawContext c, int mx, int my, float delta) {
    double t = (System.currentTimeMillis() % 1_000_000) / 1000.0;
    c.fillGradient(0, 0, width, height, 0xFF05030F, 0xFF140A2E);
    var rnd = new Random(1);
    for (int i = 0; i < 160; i++) {
      int x = rnd.nextInt(width), y = rnd.nextInt(height);
      int alpha = 90 + (int) (80 * Math.sin(t * 2 + i));
      c.fill(x, y, x + 1, y + 1, alpha << 24 | 0xFFFFFF);
    }
    int nx = width / 6, ny = height / 4;
    float pulse = (float) (1 + 0.15 * Math.sin(t * 2.5));
    for (int i = 6; i > 0; i--) circle(c, nx, ny, (int) (i * 6 * pulse), 0x1860A5FA);
    int ray = (int) (55 * pulse);
    c.fill(nx - ray, ny, nx + ray, ny + 1, 0x90BFDBFE);
    c.fill(nx, ny - ray, nx + 1, ny + ray, 0x90BFDBFE);
    circle(c, nx, ny, 4, 0xFFFFFFFF);
    int cx = width * 4 / 5, cy = height / 2, r = Math.max(20, height / 8);
    disk(c, cx, cy, r, t, false);
    for (int i = 5; i > 0; i--) circle(c, cx, cy, r + i * 2, 0x28F59E0B);
    circle(c, cx, cy, r, 0xFF000000);
    disk(c, cx, cy, r, t, true);
  }
  @Override public void render(DrawContext c, int mx, int my, float delta) {
    var m = c.getMatrices();
    m.pushMatrix();
    m.translate(width / 2f, height / 2f - 70);
    m.scale(4, 4);
    c.drawCenteredTextWithShadow(textRenderer, "NOVA", 0, 0, 0xFFC4B5FD);
    m.popMatrix();
    for (int i = 0; i < 4; i++) {
      glow[i] += ((over(mx, my, i) ? 1 : 0) - glow[i]) * Math.min(1, delta * 0.5f);
      int x = bx() - Math.round(glow[i] * 4), y = by(i), w = 160 + Math.round(glow[i] * 8);
      Ui.round(c, x - 1, y - 1, w + 2, 24, Ui.mix(0x60A78BFA, 0xFFC4B5FD, glow[i]));
      Ui.round(c, x, y, w, 22, Ui.mix(0xE0120D24, 0xF05B21B6, glow[i]));
      c.drawCenteredTextWithShadow(textRenderer, LABELS[i], width / 2, y + 7, 0xFFFFFFFF);
    }
  }
  @Override public boolean mouseClicked(Click click, boolean doubled) {
    if (click.button() != 0) return false;
    if (over(click.x(), click.y(), 0)) client.setScreen(new SelectWorldScreen(this));
    else if (over(click.x(), click.y(), 1)) client.setScreen(new MultiplayerScreen(this));
    else if (over(click.x(), click.y(), 2)) client.setScreen(new OptionsScreen(this, client.options));
    else if (over(click.x(), click.y(), 3)) client.scheduleStop();
    else return false;
    return true;
  }
  @Override public boolean shouldCloseOnEsc() { return false; }
}
