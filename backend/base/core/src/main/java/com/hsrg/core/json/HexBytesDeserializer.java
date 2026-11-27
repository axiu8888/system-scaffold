package com.hsrg.core.json;


import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import com.fasterxml.jackson.core.JacksonException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.hsrg.core.HexUtils;

import java.io.IOException;
import java.lang.reflect.Type;

/**
 * 自定义反序列化器：将十六进制字符串转回 byte[]
 */
public class HexBytesDeserializer extends JsonDeserializer<byte[]> implements ObjectDeserializer {

  public static final HexBytesDeserializer INSTANCE = new HexBytesDeserializer();

  @Override
  public <T> T deserialze(DefaultJSONParser parser, Type type, Object fieldName) {
    // 解析出的值可能是字符串类型
    Object value = parser.parse();
    if (value == null) {
      return null;
    }
    String hex = value.toString();
    return (T) HexUtils.hexToBytes(hex);
  }

  @Override
  public int getFastMatchToken() {
    return 0; // 通常返回0即可
  }

  @Override
  public byte[] deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JacksonException {
    String text = p.getValueAsString();
    if (text == null || text.isEmpty()) {
      return null;
    }
    return HexUtils.hexToBytes(text);
  }

}

