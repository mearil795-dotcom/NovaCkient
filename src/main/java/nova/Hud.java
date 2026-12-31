package nova;
import java.util.ArrayDeque;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderTickCounter;

public class Hud {
  private static final ArrayDeque<Long> clicks = new ArrayDeque<>();
  private static boolean wasDown;

  public static void render(DrawContext c, RenderTickCounter counter) {
    var mc = MinecraftClient.getInstance();
    if (mc.player == null || mc.options.hudHidden) return;
    long now = System.currentTimeMillis();
    boolean down = mc.options.attackKey.isPressed();
    if (down && !wasDown) clicks.add(now);
    wasDown = down;
    while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();

    int y = 6;
    if (Config.Mod.FPS.on) y = tag(c, mc.getCurrentFps() + " FPS", y);
    if (Config.Mod.CPS.on) y = tag(c, clicks.size() + " CPS", y);
    if (Config.Mod.COORDS.on) y = tag(c, "XYZ " + mc.player.getBlockX() + " "
        + mc.player.getBlockY() + " " + mc.player.getBlockZ(), y);
    if (Config.Mod.KEYS.on) {
      var o = mc.options;
      key(c, o.forwardKey, "W", 28, y, 20);
      key(c, o.leftKey, "A", 6, y + 22, 20);
      key(c, o.backKey, "S", 28, y + 22, 20);
      key(c, o.rightKey, "D", 50, y + 22, 20);
      key(c, o.jumpKey, "SPACE", 6, y + 44, 64);
    }
  }
  private static int tag(DrawContext c, String s, int y) {
    var font = MinecraftClient.getInstance().textRenderer;
    Ui.round(c, 6, y, font.getWidth(s) + 12, 16, 0x90101018);
    c.drawText(font, s, 12, y + 4, 0xFFFFFFFF, true);
    return y + 19;
  }
  private static void key(DrawContext c, KeyBinding k, String s, int x, int y, int w) {
    var font = MinecraftClient.getInstance().textRenderer;
    boolean on = k.isPressed();
    Ui.round(c, x, y, w, 20, on ? 0xD08B5CF6 : 0x90101018);
    c.drawText(font, s, x + (w - font.getWidth(s)) / 2, y + 6, 0xFFFFFFFF, false);
  }
}
