package com.hsrg.netty.handler;

import com.alibaba.fastjson.JSON;
import com.hsrg.netty.ByteBufCopy;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.socket.DatagramPacket;

import java.nio.charset.StandardCharsets;

@ChannelHandler.Sharable
public abstract class InboundHandler<I> extends SimpleChannelInboundHandler<I> implements BufCopyHandler {
  private final ByteBufCopy bufCopy = ByteBufCopy.newBufCopy();

  public InboundHandler() {
  }

  public InboundHandler(boolean autoRelease) {
    super(autoRelease);
  }

  public InboundHandler(Class<? extends I> inboundMessageType) {
    super(inboundMessageType);
  }

  public InboundHandler(Class<? extends I> inboundMessageType, boolean autoRelease) {
    super(inboundMessageType, autoRelease);
  }

  @Override
  protected abstract void channelRead0(ChannelHandlerContext ctx, I msg) throws Exception;

  @Override
  public ByteBufCopy getBufCopy() {
    return bufCopy;
  }

  /**
   * 创建Handler
   *
   * @param inboundMessageType 消息类型
   * @param consumer           消费者
   * @param <I>                消息类型
   * @return 返回创建的Handler
   */
  public static <I> InboundHandler<I> newHandler(Class<? extends I> inboundMessageType, InboundConsumer<I> consumer) {
    return new InboundHandler<I>(inboundMessageType, true) {
      @Override
      protected void channelRead0(ChannelHandlerContext ctx, I msg) throws Exception {
        consumer.channelRead0(this, ctx, msg);
      }

      @Override
      public void channelActive(ChannelHandlerContext ctx) throws Exception {
        consumer.channelActive(this, ctx);
      }

      @Override
      public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        consumer.channelInactive(this, ctx);
      }

      @Override
      public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        consumer.exceptionCaught(this, ctx, cause);
      }
    };
  }

  /**
   * 创建 byte[] Handler
   *
   * @param consumer 消费者
   * @return 返回创建的Handler
   */
  public static InboundHandler<byte[]> newBytesHandler(InboundConsumer<byte[]> consumer) {
    return newHandler(byte[].class, consumer);
  }

  /**
   * 创建 ByteBuf Handler
   *
   * @param consumer 消费者
   * @return 返回创建的Handler
   */
  public static InboundHandler<ByteBuf> newByteBufHandler(InboundConsumer<ByteBuf> consumer) {
    return newHandler(ByteBuf.class, consumer);
  }

  /**
   * 创建 DatagramPacket Handler
   *
   * @param consumer 消费者
   * @return 返回创建的Handler
   */
  public static InboundHandler<DatagramPacket> newDatagramHandler(InboundConsumer<DatagramPacket> consumer) {
    return newHandler(DatagramPacket.class, consumer);
  }

  /**
   * 创建 消息转字节数组 Handler
   *
   * @return 返回创建的Handler
   */
  public static InboundHandler<Object> newObjectToBytesHandler() {
    return newHandler(Object.class, (handler, ctx, msg) -> {
      if (msg instanceof byte[]) {
        ctx.fireChannelRead(msg);
      } else if (msg instanceof ByteBuf) {
        ctx.fireChannelRead(handler.copy((ByteBuf) msg, false));
      } else if (msg instanceof DatagramPacket) {
        ctx.fireChannelRead(handler.copy((DatagramPacket) msg, false));
      } else if (msg instanceof CharSequence) {
        ctx.fireChannelRead(msg.toString().getBytes(StandardCharsets.UTF_8));
      } else {
        ctx.fireChannelRead(JSON.toJSONBytes(msg));
      }
    });
  }

}
