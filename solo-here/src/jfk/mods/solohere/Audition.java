package jfk.mods.solohere;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Validate the entire chain before touching any mixer or engine control. */
final class Audition implements AutoCloseable {
    interface Output {
        boolean automated();
        boolean enabled();
        void send(boolean on);
    }

    private record Change(Runnable apply, Runnable restore) {}

    private final List<Change> pending = new ArrayList<>();
    private final Deque<Runnable> restores = new ArrayDeque<>();

    void watch(Runnable subscribe, Runnable unsubscribe) {
        pending.add(new Change(subscribe, unsubscribe));
    }

    void mixer(BooleanSupplier read, Consumer<Boolean> write, boolean target) {
        boolean previous = read.getAsBoolean();
        if (previous != target) {
            pending.add(new Change(() -> write.accept(target), () -> {
                if (read.getAsBoolean() == target) write.accept(previous);
            }));
        }
    }

    void after(List<? extends Output> chain, int point) {
        if (point < 0 || point >= chain.size()) throw new IllegalArgumentException("Device moved");
        for (int i = point + 1; i < chain.size(); i++) {
            Output output = chain.get(i);
            if (output.automated()) {
                throw new IllegalArgumentException("A later device has On automation");
            }
            if (output.enabled()) {
                pending.add(new Change(() -> output.send(false), () -> output.send(output.enabled())));
            }
        }
    }

    void start() {
        try {
            for (Change change : pending) {
                restores.push(change.restore());
                change.apply().run();
            }
        } catch (RuntimeException | LinkageError failure) {
            try {
                close();
            } catch (RuntimeException recovery) {
                failure.addSuppressed(recovery);
            }
            throw failure;
        } finally {
            pending.clear();
        }
    }

    @Override public void close() {
        IllegalStateException failure = null;
        while (!restores.isEmpty()) {
            try {
                restores.pop().run();
            } catch (RuntimeException | LinkageError error) {
                if (failure == null) failure = new IllegalStateException("Could not restore every control");
                failure.addSuppressed(error);
            }
        }
        if (failure != null) throw failure;
    }
}
