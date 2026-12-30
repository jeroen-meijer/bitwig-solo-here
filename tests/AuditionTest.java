package jfk.mods.solohere;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public final class AuditionTest {
    private static final class Device implements Audition.Output {
        boolean on = true;
        boolean automated;
        boolean failOnPress;
        boolean failOnRelease;
        final List<Boolean> sent = new ArrayList<>();

        @Override public boolean enabled() { return on; }
        @Override public boolean automated() { return automated; }
        @Override public void send(boolean value) {
            sent.add(value);
            if (value ? failOnRelease : failOnPress) throw new IllegalStateException("Disconnected");
        }
    }

    public static void main(String[] args) {
        for (int i = 0; i < 3; i++) {
            for (Gesture gesture : Gesture.values()) listen(i, gesture);
        }
        shortcuts();
        stopPlayback();
        preflight();
        restoreCurrentValue();
        rollback();
        failedRestore();
        System.out.println("SoloHere audition tests passed");
    }

    private static void shortcuts() {
        assert Gesture.SOLO.solo && !Gesture.SOLO.toggle;
        assert !Gesture.MIX.solo && !Gesture.MIX.toggle;
        assert Gesture.TOGGLE_SOLO.solo && Gesture.TOGGLE_SOLO.toggle;
        assert !Gesture.TOGGLE_MIX.solo && Gesture.TOGGLE_MIX.toggle;
        for (var mode : List.of(Gesture.TOGGLE_SOLO, Gesture.TOGGLE_MIX)) {
            assert mode.ends(mode);
            assert Gesture.SOLO.ends(mode);
            assert Gesture.MIX.ends(mode);
            assert !mode.ends(Gesture.SOLO);
            assert !mode.ends(Gesture.MIX);
        }
        assert !Gesture.TOGGLE_SOLO.ends(Gesture.TOGGLE_MIX);
        assert !Gesture.TOGGLE_MIX.ends(Gesture.TOGGLE_SOLO);
    }

    private static void stopPlayback() {
        for (Gesture gesture : List.of(Gesture.TOGGLE_SOLO, Gesture.TOGGLE_MIX)) {
            var stops = new ArrayList<Runnable>();
            var track = new AtomicBoolean();
            var effect = new Device();
            var press = new Audition();
            if (gesture.solo) press.mixer(track::get, track::set, true);
            press.after(List.of(new Device(), effect), 0);
            Runnable stop = press::close;
            press.watch(() -> stops.add(stop), () -> stops.remove(stop));
            press.start();
            assert track.get() == gesture.solo;
            assert effect.sent.equals(List.of(false));
            stops.getFirst().run();
            assert stops.isEmpty();
            assert !track.get();
            assert effect.sent.equals(List.of(false, true));
        }
    }

    private static void listen(int index, Gesture gesture) {
        var chain = List.of(new Device(), new Device(), new Device());
        var other = new AtomicBoolean(true);
        var track = new AtomicBoolean(false);
        Audition press = new Audition();
        if (gesture.solo) {
            press.mixer(other::get, other::set, false);
            press.mixer(track::get, track::set, true);
        }
        press.after(chain, index);
        press.start();
        assert other.get() != gesture.solo && track.get() == gesture.solo;
        for (int i = 0; i < chain.size(); i++) {
            assert chain.get(i).sent.equals(i > index ? List.of(false) : List.of());
        }
        press.close();
        press.close();
        assert other.get() && !track.get();
        for (int i = 0; i < chain.size(); i++) {
            assert chain.get(i).sent.equals(i > index ? List.of(false, true) : List.of());
        }
    }

    private static void preflight() {
        Device last = new Device();
        last.automated = true;
        var chain = List.of(new Device(), new Device(), last);
        for (int index : new int[]{-1, 0, 3}) {
            var press = new Audition();
            try {
                press.after(chain, index);
                throw new AssertionError("Expected refusal");
            } catch (IllegalArgumentException expected) {
                assert chain.stream().allMatch(device -> device.sent.isEmpty());
            }
        }
    }

    private static void restoreCurrentValue() {
        Device bypassed = new Device();
        bypassed.on = false;
        Device edited = new Device();
        try (Audition press = new Audition()) {
            press.after(List.of(new Device(), bypassed, edited), 0);
            press.start();
            edited.on = false;
        }
        assert bypassed.sent.isEmpty();
        assert edited.sent.equals(List.of(false, false));
    }

    private static void rollback() {
        var track = new AtomicBoolean();
        Device earlier = new Device();
        Device broken = new Device();
        broken.failOnPress = true;
        var press = new Audition();
        press.mixer(track::get, track::set, true);
        press.after(List.of(new Device(), earlier, broken), 0);
        try {
            press.start();
            throw new AssertionError("Expected failure");
        } catch (IllegalStateException expected) {
            assert !track.get();
            assert earlier.sent.equals(List.of(false, true));
            assert broken.sent.equals(List.of(false, true));
        }
    }

    private static void failedRestore() {
        var track = new AtomicBoolean();
        Device earlier = new Device();
        Device broken = new Device();
        broken.failOnRelease = true;
        var press = new Audition();
        press.mixer(track::get, track::set, true);
        press.after(List.of(new Device(), earlier, broken), 0);
        press.start();
        try {
            press.close();
            throw new AssertionError("Expected failure");
        } catch (IllegalStateException expected) {
            assert expected.getSuppressed().length == 1;
            assert !track.get();
            assert earlier.sent.equals(List.of(false, true));
        }
    }
}
