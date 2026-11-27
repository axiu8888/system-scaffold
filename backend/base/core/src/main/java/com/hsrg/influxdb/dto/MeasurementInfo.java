package com.hsrg.influxdb.dto;

import java.util.Map;

public class MeasurementInfo {

  /**
   * 表名
   */
  String name;

  /**
   * 字段信息
   */
  Map<String, FieldKey> fieldKeys;

  public MeasurementInfo() {
  }

  public MeasurementInfo(String name, Map<String, FieldKey> fieldKeys) {
    this.name = name;
    this.fieldKeys = fieldKeys;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public Map<String, FieldKey> getFieldKeys() {
    return fieldKeys;
  }

  public void setFieldKeys(Map<String, FieldKey> fieldKeys) {
    this.fieldKeys = fieldKeys;
  }

  @Override
  public String toString() {
    return "MeasurementInfo{" +
        "name='" + name + '\'' +
        ", fieldKeys=" + fieldKeys +
        '}';
  }
}
