package jadis.server;

import java.nio.charset.StandardCharsets;
import java.util.List;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import jadis.CommandLoop;
import jadis.Parser;

public class NioServer implements Server {
    
    private int port;

    public NioServer(int port) {
        this.port = port;
    }

    public void start() {
        EventLoopGroup bossGroup = new NioEventLoopGroup(1);
        EventLoopGroup workerGroup = new NioEventLoopGroup();

        try {
            ServerBootstrap b = new ServerBootstrap();
            b.group(bossGroup, workerGroup)
             .channel(NioServerSocketChannel.class)
             .childHandler(new ChannelInitializer<SocketChannel>() {
                 @Override
                 protected void initChannel(SocketChannel ch) {
                     ChannelPipeline p = ch.pipeline();
                     p.addLast(new CommandHandler()); // our handler
                 }
             })
             .childOption(ChannelOption.SO_KEEPALIVE, true)
             .childOption(ChannelOption.TCP_NODELAY, true);

            ChannelFuture f = b.bind(port).sync();
            System.out.println("Netty server started on port " + port);
            f.channel().closeFuture().sync();
        } catch(Exception e) {

        }finally {
            bossGroup.shutdownGracefully();
            workerGroup.shutdownGracefully();
        }
    }

     static class CommandHandler extends ChannelInboundHandlerAdapter {
        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) {
            ByteBuf in = (ByteBuf) msg;
            String input = in.toString(StandardCharsets.UTF_8);
            in.release();

            // Parse the RESP-like command here
            List<String> tokens = Parser.parseRESP(input);
            String command = tokens.get(0).toUpperCase();
            List<String> params = tokens.subList(1, tokens.size());
            String response = CommandLoop.INSTANT.submit(command, params).join();

            ByteBuf out = Unpooled.copiedBuffer(response, StandardCharsets.UTF_8);
            ctx.writeAndFlush(out);
        }

        @Override
        public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
            cause.printStackTrace();
            ctx.close();
        }
    }

     @Override
     public void startReplication() {
        // TODO Auto-generated method stub
        // throw new UnsupportedOperationException("Unimplemented method 'startReplication'");
     }
}
