package com.lab981.experiments;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javafx.application.Platform;

/** One loopback peer per bench. The FX thread only replaces the latest immutable frame. */
final class InductionViewer implements AutoCloseable {
    record Edit(long sequence, String parameter, double value) {
        static Edit parse(String line) {
            String[] parts = line.split("\t", -1);
            if (parts.length != 5 || !parts[0].equals("E") || !parts[1].equals("1"))
                throw new IllegalArgumentException("message");
            String key = switch (parts[3]) {
                case "position" -> "induction.position";
                case "angle" -> "induction.angle";
                default -> throw new IllegalArgumentException("parameter");
            };
            double value = Double.parseDouble(parts[4]);
            if (!Double.isFinite(value)) throw new IllegalArgumentException("number");
            return new Edit(Long.parseLong(parts[2]), key, value);
        }
    }

    enum Status { READY, CLOSED, UNAVAILABLE }
    private final AtomicReference<InductionFrame> latest = new AtomicReference<>();
    private final Predicate<Edit> commit;
    private final Consumer<Status> status;
    private volatile boolean stopping;
    private volatile Process child;

    InductionViewer(Predicate<Edit> commit, Consumer<Status> status) {
        this.commit = commit;
        this.status = status;
    }

    void publish(InductionFrame frame) { latest.set(frame); }

    static Path executable() {
        String override = System.getProperty("lab981.inductionViewer");
        if (override != null) return Path.of(override).toAbsolutePath();
        String launcher = System.getProperty("jpackage.app-path");
        Path home = launcher == null ? Path.of("target") : Path.of(launcher).getParent().resolve("app");
        return home.resolve("induction-3d/Lab981Induction.exe").toAbsolutePath();
    }

    void start(String labels) {
        Thread.ofPlatform().name("induction-viewer").daemon(true).start(() -> serve(labels));
    }

    private void serve(String labels) {
        Status outcome = Status.UNAVAILABLE;
        Thread cleanup = new Thread(this::terminate, "induction-shutdown");
        try (ServerSocket server = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            Runtime.getRuntime().addShutdownHook(cleanup);
            String token = UUID.randomUUID().toString();
            Path exe = executable();
            var launch = new ProcessBuilder(exe.toString(), "--audio-driver", "Dummy", "--",
                    Integer.toString(server.getLocalPort())).directory(exe.getParent().toFile());
            launch.environment().put("LAB981_VIEW_TOKEN", token);
            launch.redirectOutput(ProcessBuilder.Redirect.DISCARD).redirectError(ProcessBuilder.Redirect.DISCARD);
            if (stopping) return;
            child = launch.start();
            server.setSoTimeout(150);
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(15);
            while (!stopping && child.isAlive() && System.nanoTime() < deadline) {
                Socket peer;
                try { peer = server.accept(); }
                catch (SocketTimeoutException waiting) { continue; }
                try (peer) {
                    peer.setTcpNoDelay(true);
                    peer.setSoTimeout(1500);
                    var input = new BufferedInputStream(peer.getInputStream());
                    if (!("HELLO\t1\t" + token).equals(line(input))) continue;
                    var output = peer.getOutputStream();
                    send(output, labels);
                    exchange(input, output);
                    outcome = Status.CLOSED;
                    break;
                }
            }
        } catch (Exception failure) {
            if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
            System.err.println("Induction viewer: " + failure.getClass().getSimpleName());
        } finally {
            terminate();
            try { Runtime.getRuntime().removeShutdownHook(cleanup); }
            catch (IllegalStateException shuttingDown) { /* JVM is already stopping. */ }
            Status result = outcome;
            if (!stopping) Platform.runLater(() -> status.accept(result));
        }
    }

    private void exchange(BufferedInputStream input, OutputStream output) throws Exception {
        long sent = -1, lastSend = 0;
        boolean outstanding = false;
        String reply = "-";
        while (!stopping && child.isAlive()) {
            if (input.available() > 0) {
                String message = line(input);
                if (message.equals("A\t1\t" + sent) && outstanding) {
                    outstanding = false;
                    if (!ready) {
                        ready = true;
                        Platform.runLater(() -> status.accept(Status.READY));
                    }
                } else if (message.startsWith("E\t1\t")) {
                    reply = apply(message) ? "ok" : "rejected";
                } else throw new IOException("Protocol error");
            }
            long now = System.nanoTime();
            if (outstanding && now - lastSend > TimeUnit.SECONDS.toNanos(10)) throw new IOException("No ACK");
            InductionFrame state = latest.get();
            boolean changed = state.sequence() != sent || !reply.equals("-");
            long delay = changed ? TimeUnit.SECONDS.toNanos(1) / 30 : TimeUnit.SECONDS.toNanos(1);
            if (!outstanding && now - lastSend >= delay) {
                send(output, state.encode(reply));
                sent = state.sequence();
                reply = "-";
                lastSend = now;
                outstanding = true;
            }
            Thread.sleep(6);
        }
        if (!stopping && child.exitValue() != 0) throw new IOException("Viewer exited abnormally");
    }

    private boolean ready;

    private boolean apply(String message) throws Exception {
        Edit edit;
        try { edit = Edit.parse(message); }
        catch (IllegalArgumentException invalid) { return false; }
        var result = new CompletableFuture<Boolean>();
        Platform.runLater(() -> {
            var state = latest.get();
            result.complete(!stopping && !result.isDone() && state.sequence() == edit.sequence()
                    && state.editable() && commit.test(edit));
        });
        return result.orTimeout(2, TimeUnit.SECONDS).get();
    }

    private static String line(BufferedInputStream stream) throws IOException {
        var line = new StringBuilder();
        while (line.length() < 256) {
            int b = stream.read();
            if (b == '\n') return line.toString();
            if (b < 0 || b > 127) throw new IOException("Invalid frame");
            line.append((char)b);
        }
        throw new IOException("Oversized frame");
    }

    private static void send(OutputStream output, String message) throws IOException {
        output.write((message + "\n").getBytes(StandardCharsets.UTF_8));
        output.flush();
    }

    @Override public void close() { stopping = true; }

    private void terminate() {
        Process player = child;
        if (player == null || !player.isAlive()) return;
        try {
            if (!player.waitFor(700, TimeUnit.MILLISECONDS)) player.destroyForcibly();
        } catch (InterruptedException ex) {
            player.destroyForcibly();
            Thread.currentThread().interrupt();
        }
    }
}
