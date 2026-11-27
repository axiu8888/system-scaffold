package com.hsrg.core;

import jakarta.annotation.Nullable;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import java.util.zip.*;

/**
 * 文件压缩或解压
 */
public class CompressUtils {

  public static final List<Charset> CHARSETS = Collections.unmodifiableList(Arrays.asList(
      Charset.defaultCharset(),
      StandardCharsets.UTF_8,
      Charset.forName("GBK"),
      StandardCharsets.ISO_8859_1,
      StandardCharsets.US_ASCII,
      StandardCharsets.UTF_16
  ));

  /**
   * 检查是否支持要求字符集
   *
   * @param zip 压缩文件
   * @param charset 字符集
   * @return 返回是否支持 true/false
   */
  public static boolean isCharset(File zip, Charset charset) {
    try (final ZipInputStream input = new ZipInputStream(new FileInputStream(zip), charset);) {
      ZipEntry entry;
      while ((entry = input.getNextEntry()) != null) {
        //ignore entry
      }
      return true;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * 获取默认的字符集
   *
   * @param zip 压缩文件
   * @return 返回默认字符集
   */
  public static Charset getDefaultCharset(File zip) {
    for (Charset charset : CHARSETS) {
      if (isCharset(zip, charset)) return charset;
    }
    return Charset.defaultCharset();
  }

  /**
   * 获取支持的字符集
   *
   * @param zip 压缩文件
   * @return 返回字符集列表
   */
  public static List<Charset> getCharsets(File zip) {
    return CHARSETS.stream()
        .filter(charset -> isCharset(zip, charset))
        .collect(Collectors.toList());
  }

  /**
   * 压缩
   *
   * @param src 源文件
   * @param zipName 压缩文件名
   * @return 压缩文件
   */
  public static FileOutputStream zip(String[] src, String zipName) {
    List<File> files = new ArrayList<>();
    for (String _src : src) {
      File file = new File(_src);
      if (file.isFile()) {
        files.add(file);
      }
    }
    return zip(files.toArray(new File[files.size()]), zipName);
  }

  /**
   * 多个文件压缩为zip格式
   * @param src
   * @param zipName
   * @return
   */
  public static FileOutputStream zip(File[] src, String zipName) {
    try {
      FileOutputStream fos = new FileOutputStream(zipName + ".zip");
      ZipOutputStream zos = new ZipOutputStream(fos);
      for (File _src : src) {
        FileInputStream fis = new FileInputStream(_src);
        ZipEntry entry = new ZipEntry(_src.getName());
        zos.putNextEntry(entry);
        byte[] buffer = new byte[1024];
        int length;
        while ((length = fis.read(buffer)) > 0) {
          zos.write(buffer, 0, length);
        }
        fis.close();
      }
      zos.close();
      fos.close();
      return fos;
    } catch (FileNotFoundException e) {
      throw new RuntimeException(e);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  /**
   * 压缩文件或目录
   *
   * @param src 源文件
   * @return 返回压缩文件
   */
  public static File zip(File src) {
    return zip(src, getFilename(src, ".zip"));
  }

  /**
   * 压缩文件或目录
   *
   * @param src  源文件
   * @param dest 目标文件
   * @return 返回压缩文件
   */
  public static File zip(File src, File dest) {
    //创建缓冲输出流
    try (final ZipOutputStream out = new ZipOutputStream(new FileOutputStream(dest));
         final BufferedOutputStream bos = new BufferedOutputStream(out);) {
      //调用函数
      compress(out, bos, src, src.getName());
      return dest;
    } catch (IOException e) {
      throw CatchUtils.throwing(e, IllegalStateException.class);
    }
  }

  /**
   * 压缩
   *
   * @param out     zip的输出流
   * @param bos     ~
   * @param zipFile 压缩文件
   * @param base    文件名或目录名
   * @throws IOException 抛出的异常
   */
  private static void compress(ZipOutputStream out, BufferedOutputStream bos, File zipFile, String base) throws IOException {
    if (zipFile.isDirectory()) {
      File[] files = zipFile.listFiles();
      if (files == null || files.length == 0) {
        out.putNextEntry(new ZipEntry(zipFile + File.separator));
      } else {
        for (File file : files) {
          compress(out, bos, file, base + File.separator + file.getName());
        }
      }
    } else {
      // 如果不是目录（文件夹），即为文件，则先写入目录进入点，之后将文件写入zip文件中
      out.putNextEntry(new ZipEntry(base));
      try (final FileInputStream fos = new FileInputStream(zipFile);
           final BufferedInputStream bis = new BufferedInputStream(fos);) {
        int len;
        byte[] buf = new byte[1024 << 8];
        while ((len = bis.read(buf)) > 0) {
          bos.write(buf, 0, len);
          bos.flush();
        }
      }
    }
  }

  /**
   * 解压缩
   *
   * @param zip ZIP文件
   * @return 返回解压后的文件夹
   */
  public static File unzip(File zip) {
    return unzip(zip, null);
  }

  /**
   * 解压缩
   *
   * @param zip  ZIP文件
   * @param dest 目标目录
   * @return 返回解压后的文件夹
   */
  public static File unzip(File zip, @Nullable File dest) {
    File destDir = dest == null ? zip.getParentFile() : dest.isFile() ? dest.getParentFile() : dest;
    zipIterator(zip, (input, entry) -> {
      try {
        if (entry.isDirectory()) {
          new File(destDir, entry.getName()).mkdirs();
        } else {
          File file;
          if (!destDir.getName().equals(entry.getName()) && entry.getName().startsWith(destDir.getName())) {
            file = new File(destDir, entry.getName().substring(destDir.getName().length()));
          } else {
            file = new File(destDir, entry.getName());
          }
          file.getParentFile().mkdirs();
          file.createNewFile();
          byte[] buf = new byte[1024 << 8];
          int len;
          try (final FileOutputStream fos = new FileOutputStream(file);) {
            while ((len = input.read(buf)) > 0) {
              fos.write(buf, 0, len);
              fos.flush();
            }
          }
        }
      } catch (IOException e) {
        throw CatchUtils.throwing(e, IllegalStateException.class);
      }
    });
    return destDir;
  }

  /**
   * 获取所有的压缩文件名称
   *
   * @param zip 压缩包
   * @return 返回文件名
   */
  public static Map<String, Boolean> getFileMap(File zip) {
    Map<String, Boolean> files = new LinkedHashMap<>();
    zipIterator(zip, (input, entry) -> files.put(entry.getName(), entry.isDirectory()));
    return files;
  }

  /**
   * 迭代压缩包内的文件
   *
   * @param zip      压缩包
   * @param consumer 消费者
   */
  public static void zipIterator(File zip, BiConsumer<ZipInputStream, ZipEntry> consumer) {
    Charset charset = getDefaultCharset(zip);
    try (final ZipInputStream input = new ZipInputStream(new FileInputStream(zip), charset);) {
      ZipEntry entry;
      while ((entry = input.getNextEntry()) != null) {
        consumer.accept(input, entry);
      }
    } catch (IOException e) {
      throw CatchUtils.throwing(e, IllegalStateException.class);
    }
  }

  /**
   * GZIP压缩
   *
   * @param src GZIP文件
   * @return 返回目标文件
   */
  public static File gzip(File src) {
    return gzip(src, getFilename(src, ".gzip"));
  }

  /**
   * GZIP压缩
   *
   * @param src  GZIP文件
   * @param dest 目标文件
   * @return 返回目标文件
   */
  public static File gzip(File src, File dest) {
    try (final GZIPOutputStream out = new GZIPOutputStream(new FileOutputStream(dest));
         final FileInputStream in = new FileInputStream(src);) {
      IOUtils.write(in, out, 1024 << 4);
      return dest;
    } catch (IOException e) {
      throw CatchUtils.throwing(e, IllegalStateException.class);
    }
  }

  /**
   * GZIP解压
   *
   * @param src  GZIP文件
   * @param dest 目标文件
   * @return 返回目标文件
   */
  public static File ungzip(File src, File dest) {
    try (final GZIPInputStream in = new GZIPInputStream(new FileInputStream(src));
         final FileOutputStream out = new FileOutputStream(IOUtils.createFile(dest.getAbsolutePath()));) {
      IOUtils.write(in, out, 1024 << 4);
      return dest;
    } catch (IOException e) {
      dest.delete();
      throw CatchUtils.throwing(e, IllegalStateException.class);
    }
  }

  /**
   * 获取文件名
   *
   * @param standard 文件
   */
  public static File getFilename(File standard, String suffix) {
    String name = standard.getName();
    if (name.endsWith(suffix)) {
      return new File(standard.getParentFile(), name);
    }
    String filename = name.lastIndexOf(".") > 0
        ? name.substring(0, name.lastIndexOf("."))
        : name;
    return new File(standard.getParentFile(), filename + suffix);
  }

  public static String trimRight(String str, String match, String padding) {
    int index = str.lastIndexOf(match);
    return str.substring(0, index >= 0 ? index : str.length()) + padding;
  }

}
