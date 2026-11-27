package com.hsrg.eventbus;

public class OriginalEventWrapper implements EventWrapper {

  @Override
  public Object wrap(Object original) {
    return original;
  }
}