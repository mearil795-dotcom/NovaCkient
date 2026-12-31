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

    if (Config.Mod.FPS.on) tag(c, Config.Mod.FPS, mc.getCurrentFps() + " FPS");
    if (Config.Mod.CPS.on) tag(c, Config.Mod.CPS, clicks.size() + " CPS");
    if (Config.Mod.COORDS.on) tag(c, Config.Mod.COORDS, "XYZ " + mc.player.getBlockX() + " "
        + mc.player.getBlockY() + " " + mc.player.getBlockZ());
    if (Config.Mod.KEYS.on) {
      var m = Config.Mod.KEYS;
      place(c, m, 64, 64);
      var o = mc.options;
      key(c, o.forwardKey, "W", m.x + 22, m.y, 20);
      key(c, o.leftKey, "A", m.x, m.y + 22, 20);
      key(c, o.backKey, "S", m.x + 22, m.y + 22, 20);
      key(c, o.rightKey, "D", m.x + 44, m.y + 22, 20);
      key(c, o.jumpKey, "SPACE", m.x, m.y + 44, 64);
    }
  }
  private static void place(DrawContext c, Config.Mod m, int w, int h) {
    m.w = w; m.h = h;
    m.x = Math.max(0, Math.min(m.x, c.getScaledWindowWidth() - w));
    m.y = Math.max(0, Math.min(m.y, c.getScaledWindowHeight() - h));
  }
  private static void tag(DrawContext c, Config.Mod m, String s) {
    var font = MinecraftClient.getInstance().textRenderer;
    place(c, m, font.getWidth(s) + 14, 16);
    Ui.round(c, m.x, m.y, m.w, 16, 0x90101018);
    c.fill(m.x, m.y + 3, m.x + 2, m.y + 13, 0xFF8B5CF6);
    c.drawText(font, s, m.x + 8, m.y + 4, 0xFFFFFFFF, true);
  }
  private static void key(DrawContext c, KeyBinding k, String s, int x, int y, int w) {
    var font = MinecraftClient.getInstance().textRenderer;
    boolean on = k.isPressed();
    Ui.round(c, x, y, w, 20, on ? 0xD08B5CF6 : 0x90101018);
    c.drawText(font, s, x + (w - font.getWidth(s)) / 2, y + 6, 0xFFFFFFFF, false);
  }
}
