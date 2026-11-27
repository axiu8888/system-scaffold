package com.hsrg.spring.websocket;

import com.hsrg.core.AttributeMap;
import org.springframework.web.socket.WebSocketSession;

/**
 * WebSocket客户端实现
 */
public class WebSocketImpl implements WebSocket {

  private final AttributeMap attrs = AttributeMap.wrap();
  private WebSocketSession session;

  public WebSocketImpl() {
  }

  public WebSocketImpl(WebSocketSession session) {
    this.session = session;
  }

  public void setSession(WebSocketSession session) {
    this.session = session;
  }

  @Override
  public AttributeMap attrs() {
    return attrs;
  }

  @Override
  public WebSocketSession getSession() {
    return session;
  }

}
