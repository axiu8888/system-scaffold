package com.hsrg.javastruct.convert;

import com.hsrg.javastruct.JavaStructField;
import com.hsrg.javastruct.PrimitiveType;
import com.hsrg.javastruct.StructField;

import java.lang.reflect.Field;

/**
 * 16进制字符串转换
 */
public class HexStringConverter extends AbstractConverter<String> {

  public HexStringConverter() {
  }

  public HexStringConverter(boolean local) {
    super(local);
  }

  @Override
  public boolean support(Field field, JavaStructField jsf, PrimitiveType pt) {
    return pt == PrimitiveType.STRING;
  }

  @Override
  public byte[] convert(StructField field, Object value) {
    int size = field.getFieldSize();
    if (value != null) {
      byte[] bytes = getBinary().hexToBytes((String) value);
      if (bytes.length == size) {
        return bytes;
      }
      byte[] buf = getCache(size);
      return copy(bytes, srcPos(bytes, size), buf, 0, Math.min(bytes.length, buf.length));
    }
    return getCache(size);
  }

  @Override
  public String parse(StructField field, byte[] data, int position) {
    byte[] buf = copy(data, position, getCache(field.getFieldSize()), 0, field.getFieldSize());
    return getBinary().bytesToHex(buf);
  }

}
