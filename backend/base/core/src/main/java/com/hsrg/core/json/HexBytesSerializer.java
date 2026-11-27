package com.hsrg.core.json;

import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.hsrg.core.HexUtils;

import java.io.IOException;
import java.lang.reflect.Type;

/**
 * 自定义序列化器：将 byte[] 转为十六进制字符串
 */
public class HexBytesSerializer extends JsonSerializer<byte[]> implements ObjectSerializer {

  public static final HexBytesSerializer INSTANCE = new HexBytesSerializer();

  @Override
  public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) throws IOException {
    if (object == null) {
      serializer.writeNull();
      return;
    }
    byte[] bytes = (byte[]) object;
    String hex = HexUtils.bytesToHex(bytes);
    serializer.write(hex); // 直接输出字符串
  }

  @Override
  public void serialize(byte[] value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
    if (value == null) {
      gen.writeNull();
      return;
    }
    gen.writeString(HexUtils.bytesToHex(value));
  }
}
