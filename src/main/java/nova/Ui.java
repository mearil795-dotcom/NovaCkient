package nova;
import net.minecraft.client.gui.DrawContext;

public class Ui {
  public static void round(DrawContext c, int x, int y, int w, int h, int color) {
    c.fill(x + 2, y, x + w - 2, y + 1, color);
    c.fill(x + 1, y + 1, x + w - 1, y + 2, color);
    c.fill(x, y + 2, x + w, y + h - 2, color);
    c.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
    c.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
  }
  public static int mix(int a, int b, float t) {
    int out = 0;
    for (int s = 0; s < 32; s += 8) {
      int x = (a >>> s) & 255, y = (b >>> s) & 255;
      out |= (int) (x + (y - x) * t) << s;
    }
    return out;
  }
}
