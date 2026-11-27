package com.hsrg.core.qrcode;

import java.awt.*;
import java.io.InputStream;

/**
 * 中文字体解析：优先使用 classpath 内置字体，其次匹配系统已安装字体。
 */
final class ChineseFontSupport {

  private static final String BUNDLED_FONT_PATH = "/fonts/NotoSansSC-Regular.otf";

  private static final String[] FONT_CANDIDATES = {
      "Noto Sans SC",
      "Noto Sans CJK SC",
      "Source Han Sans SC",
      "WenQuanYi Micro Hei",
      "WenQuanYi Zen Hei",
      "Microsoft YaHei",
      "SimSun",
      "PingFang SC",
      "Droid Sans Fallback",
  };

  private static volatile Font bundledBaseFont;
  private static final Object LOCK = new Object();

  private ChineseFontSupport() {
  }

  static Font resolve(String text, int style, int size) {
    if (text != null && !text.isEmpty()) {
      Font bundled = resolveBundledFont(text, style, size);
      if (bundled != null) {
        return bundled;
      }

      for (String name : FONT_CANDIDATES) {
        Font font = new Font(name, style, size);
        if (canDisplay(font, text)) {
          return font;
        }
      }

      for (String family : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()) {
        Font font = new Font(family, style, size);
        if (canDisplay(font, text)) {
          return font;
        }
      }
    }

    Font bundled = loadBundledBaseFont();
    if (bundled != null) {
      return bundled.deriveFont(style, (float) size);
    }
    return new Font(Font.SANS_SERIF, style, size);
  }

  private static Font resolveBundledFont(String text, int style, int size) {
    Font bundled = loadBundledBaseFont();
    if (bundled == null) {
      return null;
    }
    Font font = bundled.deriveFont(style, (float) size);
    return canDisplay(font, text) ? font : null;
  }

  private static Font loadBundledBaseFont() {
    if (bundledBaseFont != null) {
      return bundledBaseFont;
    }
    synchronized (LOCK) {
      if (bundledBaseFont != null) {
        return bundledBaseFont;
      }
      try (InputStream in = ChineseFontSupport.class.getResourceAsStream(BUNDLED_FONT_PATH)) {
        if (in == null) {
          return null;
        }
        Font font = Font.createFont(Font.TRUETYPE_FONT, in);
        GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
        bundledBaseFont = font;
        return font;
      } catch (Exception ignored) {
        return null;
      }
    }
  }

  private static boolean canDisplay(Font font, String text) {
    return font.canDisplayUpTo(text) == -1;
  }
}
