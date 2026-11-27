package com.hsrg.core.qrcode;

import com.google.zxing.WriterException;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;

/**
 * 带底部文字的二维码工具类
 * 
 * @author CWB
 * @date 2026/03/19
 */
public class QRCodeWithTextUtil {

  /**
   * 生成带底部文字的二维码（输出到文件）
   *
   * @param content  二维码内容
   * @param text     底部显示的文字
   * @param destFile 目标文件
   * @throws IOException       IO 异常
   * @throws WriterException   二维码生成异常
   */
  public static void encodeWithText(String content, String text, File destFile) throws IOException, WriterException {
    QRCodeOptions options = QRCodeUtils.newOptions(content);
    encodeWithText(options, text, destFile);
  }

  /**
   * 生成带底部文字的二维码（输出到文件）
   *
   * @param options  二维码配置
   * @param text     底部显示的文字
   * @param destFile 目标文件
   * @throws IOException       IO 异常
   * @throws WriterException   二维码生成异常
   */
  public static void encodeWithText(QRCodeOptions options, String text, File destFile) throws IOException, WriterException {
    BufferedImage image = createQrCodeWithBottomText(options, text);
    
    if (!destFile.exists()) {
      destFile.getParentFile().mkdirs();
      destFile.createNewFile();
    }
    ImageIO.write(image, options.getFormatName(), destFile);
  }

  /**
   * 生成带底部文字的二维码（输出到流）
   *
   * @param content  二维码内容
   * @param text     底部显示的文字
   * @param out      输出流
   * @throws IOException       IO 异常
   * @throws WriterException   二维码生成异常
   */
  public static void encodeWithText(String content, String text, OutputStream out) throws IOException, WriterException {
    QRCodeOptions options = QRCodeUtils.newOptions(content);
    encodeWithText(options, text, out);
  }

  /**
   * 生成带底部文字的二维码（输出到流）
   *
   * @param options  二维码配置
   * @param text     底部显示的文字
   * @param out      输出流
   * @throws IOException       IO 异常
   * @throws WriterException   二维码生成异常
   */
  public static void encodeWithText(QRCodeOptions options, String text, OutputStream out) throws IOException, WriterException {
    BufferedImage image = createQrCodeWithBottomText(options, text);
    ImageIO.write(image, options.getFormatName(), out);
  }

  /**
   * 生成带底部文字的二维码（返回字节数组）
   *
   * @param content  二维码内容
   * @param text     底部显示的文字
   * @return 二维码图片的字节数组
   * @throws IOException       IO 异常
   * @throws WriterException   二维码生成异常
   */
  public static byte[] encodeWithText(String content, String text) throws IOException, WriterException {
    QRCodeOptions options = QRCodeUtils.newOptions(content);
    return encodeWithText(options, text);
  }

  /**
   * 生成带底部文字的二维码（返回字节数组）
   *
   * @param options  二维码配置
   * @param text     底部显示的文字
   * @return 二维码图片的字节数组
   * @throws IOException       IO 异常
   * @throws WriterException   二维码生成异常
   */
  public static byte[] encodeWithText(QRCodeOptions options, String text) throws IOException, WriterException {
    BufferedImage image = createQrCodeWithBottomText(options, text);
    
    try (java.io.ByteArrayOutputStream output = new java.io.ByteArrayOutputStream()) {
      ImageIO.write(image, options.getFormatName(), output);
      return output.toByteArray();
    }
  }

  /**
   * 创建带底部文字的二维码图片
   *
   * @param options  二维码配置
   * @param text     底部显示的文字
   * @return 带底部文字的二维码图片
   * @throws IOException       IO 异常
   * @throws WriterException   二维码生成异常
   */
  public static BufferedImage createQrCodeWithBottomText(QRCodeOptions options, String text) throws IOException, WriterException {
    // 生成原始二维码图片
    BufferedImage qrImage = QRCodeUtils.bufferedImage(options);
    
    // 如果有图标，嵌入图标
    QRCodeUtils.insetIcon(options, qrImage);
    
    // 计算文字高度
    int textHeight = 0;
    if (text != null && !text.trim().isEmpty()) {
      textHeight = 30; // 文字区域高度
    }
    
    // 创建新的图片，高度增加以容纳文字
    int newWidth = qrImage.getWidth();
    int newHeight = qrImage.getHeight() + textHeight;
    BufferedImage newImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
    
    // 获取图形上下文
    Graphics2D g = newImage.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    
    // 设置背景色为白色
    g.setColor(Color.WHITE);
    g.fillRect(0, 0, newWidth, newHeight);
    
    // 绘制二维码
    g.drawImage(qrImage, 0, 0, null);
    
    // 居中绘制文字
    if (text != null && !text.trim().isEmpty()) {
      g.setColor(Color.BLACK);
      Font font = ChineseFontSupport.resolve(text, Font.PLAIN, 16);
      g.setFont(font);
      
      FontMetrics fontMetrics = g.getFontMetrics();
      int textWidth = fontMetrics.stringWidth(text);
      int textX = (newWidth - textWidth) / 2;
      int textY = qrImage.getHeight() + 20; // 文字基线位置
      g.drawString(text, textX, textY);
    }
    
    g.dispose();
    
    return newImage;
  }

  /**
   * 生成带底部文字的二维码（不抛出异常版本）
   *
   * @param content  二维码内容
   * @param text     底部显示的文字
   * @param out      输出流
   */
  public static void encodeQuietlyWithText(String content, String text, OutputStream out) {
    try {
      encodeWithText(content, text, out);
    } catch (WriterException | IOException e) {
      throw new IllegalStateException(e);
    }
  }

  /**
   * 生成带底部文字的二维码（不抛出异常版本）
   *
   * @param options  二维码配置
   * @param text     底部显示的文字
   * @param out      输出流
   */
  public static void encodeQuietlyWithText(QRCodeOptions options, String text, OutputStream out) {
    try {
      encodeWithText(options, text, out);
    } catch (WriterException | IOException e) {
      throw new IllegalStateException(e);
    }
  }

  /**
   * 生成带底部文字的二维码（不抛出异常版本，返回字节数组）
   *
   * @param content  二维码内容
   * @param text     底部显示的文字
   * @return 二维码图片的字节数组
   */
  public static byte[] encodeQuietlyWithText(String content, String text) {
    try {
      return encodeWithText(content, text);
    } catch (WriterException | IOException e) {
      throw new IllegalStateException(e);
    }
  }
}
