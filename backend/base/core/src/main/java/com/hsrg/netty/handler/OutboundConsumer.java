package com.hsrg.netty.handler;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;

public interface OutboundConsumer<I> extends HandlerConsumer<OutboundHandler<I>>  {

  /**
   * 处理消息
   *
   * @param handler 处理器
   * @param ctx     上下文对象
   * @param msg     消息
   * @param promise p
   */
  void channelWrite0(OutboundHandler<I> handler, ChannelHandlerContext ctx, I msg, ChannelPromise promise);

}
