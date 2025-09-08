package se.ifmo.server.net.listener;

import ch.qos.logback.classic.Logger;
import io.vertx.core.impl.SerializableUtils;
import org.slf4j.LoggerFactory;
import se.ifmo.common.api.Callback;
import se.ifmo.common.api.Request;
import se.ifmo.server.Router;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ForkJoinPool;

/**
 * TCP implementation of {@link Listener}.
 * <p>
 * Handles disposable connections from clients which uses {@link se.ifmo.client.net.TCPConnection}.
 * </p>
 */
public class TCPListener implements Listener {
    private static final Logger logger = (Logger) LoggerFactory.getLogger(TCPListener.class.getSimpleName());
    private static final int BUFFER_SIZE = 8192;
    private final ExecutorService readingPool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
    private final ExecutorService writingPool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors());
    private final ExecutorService forkJoinWorkPool = new ForkJoinPool();
    private ServerSocketChannel serverSocketChannel;
    private Selector selector;

    /**
     * Bind socket channel to provided port and listen all coming connections.
     *
     * @param port the port on which this server will listen connections.
     */
    @Override
    public void listen(int port) {
        try {
            selector = Selector.open();

            serverSocketChannel = ServerSocketChannel.open();
            serverSocketChannel.bind(new InetSocketAddress(port));
            serverSocketChannel.configureBlocking(false);
            serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);

            run();
        } catch (IOException e) {
            logger.error("Server listener error: {}", e.getMessage());
        }
    }

    private void run() {
        logger.info("Listening on port {}", serverSocketChannel.socket().getLocalPort());
        while (true) {
            try {
                select();
            } catch (IOException e) {
                logger.warn("Selection error: {}", e.getMessage());
            }
        }
    }

    private void select() throws IOException {
        int selected = selector.select(1);

        if (selected > 0) {
            Set<SelectionKey> keys = selector.selectedKeys();
            handleSelection(keys);
            selector.selectedKeys().clear();
        }
    }

    private void handleSelection(Set<SelectionKey> keys) throws IOException {
        Iterator<SelectionKey> iterator = selector.selectedKeys().iterator();
        while (iterator.hasNext()) {
            SelectionKey key = iterator.next();
            iterator.remove();

            if (!key.isValid()) {
                logger.info("Invalid key: {}", key);
                continue;
            }

            if (key.isAcceptable()) {
                handleAccept();
            } else if (key.isReadable()) {
                key.interestOps(key.interestOps() & ~SelectionKey.OP_READ);
                readingPool.execute(() -> handleRead(key));
            } else if (key.isWritable()) {
                key.interestOps(key.interestOps() & ~SelectionKey.OP_WRITE);
                writingPool.execute(() -> handleWrite(key));
            }
        }
    }

    private void handleAccept() throws IOException {
        SocketChannel client = serverSocketChannel.accept();
        if (client == null) {
            throw new IOException("Connection accept failed.");
        }
        client.configureBlocking(false);
        client.register(selector, SelectionKey.OP_READ);
        logger.info("Accepted connection from {}", client.getRemoteAddress());
    }

    private void handleRead(SelectionKey key) {
        SocketChannel client = (SocketChannel) key.channel();
        ByteBuffer buffer = ByteBuffer.allocate(BUFFER_SIZE);

        try {
            client.read(buffer);
            buffer.flip();
            byte[] data = new byte[buffer.limit()];
            buffer.get(data);
            Request req = (Request) SerializableUtils.fromBytes(data, ObjectInputStream::new);

            logger.info("Received request {} from {}:{}", req, client.getRemoteAddress(), req.getBody().getUser().getLogin());
            forkJoinWorkPool.execute(() -> handleRequest(req, key));
        } catch (IOException e) {
            logger.warn("Error reading request: {}", e.getMessage());
        }
    }

    private void handleRequest(Request req, SelectionKey key) {
        long begin = System.currentTimeMillis();
        Callback callback = Router.getInstance().route(req);
        key.attach(callback);
        key.interestOps(SelectionKey.OP_WRITE);
        logger.info("Handled request {} with time {}ms.", req, System.currentTimeMillis() - begin);
    }

    private void handleWrite(SelectionKey key) {
        SocketChannel client = (SocketChannel) key.channel();
        try {
            Callback callback = (Callback) key.attachment();

            byte[] data = SerializableUtils.toBytes(callback);

            if (client == null || !client.isConnected()) {
                logger.info("Client disconnected, can't write to client.");
                return;
            }
            client.write(ByteBuffer.wrap(data));

            logger.info("Wrote callback {} to {}", callback.message(), client.getRemoteAddress());
            client.close();
        } catch (IOException e) {
            logger.warn("Error writing request: {}", e.getMessage());
        }
    }

    @Override
    public void close() throws IOException {
        selector.close();
        serverSocketChannel.close();
    }
}
