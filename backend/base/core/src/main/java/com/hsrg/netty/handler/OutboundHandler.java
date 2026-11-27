package com.hsrg.netty.handler;

import com.hsrg.netty.ByteBufCopy;
import io.netty.buffer.ByteBuf;
import io.netty.channel.*;
import io.netty.channel.socket.DatagramPacket;
import io.netty.util.internal.TypeParameterMatcher;

/**
 * 处理简单的消息
 *
 * @param <I>
 */
public class OutboundHandler<I> extends ChannelDuplexHandler implements BufCopyHandler {

  private final ByteBufCopy bufCopy = ByteBufCopy.newBufCopy();
  private final TypeParameterMatcher matcher;

  private OutboundConsumer<I> consumer;

  public OutboundHandler(Class<? extends I> inboundMessageType) {
    this(inboundMessageType, null);
  }

  public OutboundHandler(Class<? extends I> inboundMessageType,
                         OutboundConsumer<I> consumer) {
    this.matcher = TypeParameterMatcher.get(inboundMessageType);
    this.setConsumer(consumer);
  }

  /**
   * Returns {@code true} if the given message should be handled. If {@code false} it will be passed to the next
   * {@link ChannelOutboundHandler} in the {@link ChannelPipeline}.
   */
  public boolean acceptOutboundMessage(Object msg) throws Exception {
    return matcher.match(msg);
  }

  @Override
  public final void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
    if (acceptOutboundMessage(msg)) {
      @SuppressWarnings("unchecked")
      I cast = (I) msg;
      channelWrite0(ctx, cast, promise);
    } else {
      ctx.write(msg, promise);
    }
  }

  public void channelWrite0(ChannelHandlerContext ctx, I msg, ChannelPromise promise) {
    getConsumer().channelWrite0(this, ctx, msg, promise);
  }

  @Override
  public void channelActive(ChannelHandlerContext ctx) throws Exception {
    getConsumer().channelActive(this, ctx);
  }

  @Override
  public void channelInactive(ChannelHandlerContext ctx) throws Exception {
    getConsumer().channelInactive(this, ctx);
  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
    getConsumer().exceptionCaught(this, ctx, cause);
  }

  @Override
  public ByteBufCopy getBufCopy() {
    return bufCopy;
  }

  public OutboundConsumer<I> getConsumer() {
    return consumer;
  }

  public void setConsumer(OutboundConsumer<I> consumer) {
    this.consumer = consumer;
  }

  /**
   * 创建 DatagramPacket 的Handler
   *
   * @param consumer 处理回调
   * @return 返回创建的 Handler
   */
  public static OutboundHandler<byte[]> newBytesHandler(OutboundConsumer<byte[]> consumer) {
    return new OutboundHandler<>(byte[].class, consumer);
  }

  /**
   * 创建 ByteBuf 的Handler
   *
   * @param consumer 处理回调
   * @return 返回创建的 Handler
   */
  public static OutboundHandler<ByteBuf> newByteBufHandler(OutboundConsumer<ByteBuf> consumer) {
    return new OutboundHandler<>(ByteBuf.class, consumer);
  }

  /**
   * 创建 DatagramPacket 的Handler
   *
   * @param consumer 处理回调
   * @return 返回创建的 Handler
   */
  public static OutboundHandler<DatagramPacket> newDatagramHandler(OutboundConsumer<DatagramPacket> consumer) {
    return new OutboundHandler<>(DatagramPacket.class, consumer);
  }

  public static <T> OutboundHandler<T> newHandler(Class<T> type, OutboundConsumer<T> consumer) {
    return new OutboundHandler<>(type, consumer);
  }

}
