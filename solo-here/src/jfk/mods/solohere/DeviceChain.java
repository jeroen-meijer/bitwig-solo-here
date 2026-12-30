package jfk.mods.solohere;

import bitwig.obf.BhF; // Device On parameter
import bitwig.obf.FAu; // Device chain
import bitwig.obf.HhZ; // Device type
import bitwig.obf.Jmw; // Mixer
import bitwig.obf.bDH; // Engine-facing parameter
import bitwig.obf.beB; // List listener
import bitwig.obf.cx; // Observable value
import bitwig.obf.foz; // Change listener
import bitwig.obf.jsd; // Device
import bitwig.obf.pPb; // Observable list
import bitwig.obf.xJo; // Track
import com.bitwig.flt.document.core.master.g2L; // Project
import java.util.ArrayList;
import java.util.List;

final class DeviceChain {
    private DeviceChain() {}

    static boolean supports(jsd device) {
        if (device.Coi() != HhZ.cfM && device.Coi() != HhZ.Hnt) return false;
        return device.wYK() instanceof xJo track && track.Ucl() == device.xL()
            && track.apV() instanceof g2L project && track != project.VpW().TD2();
    }

    static Audition prepare(jsd device, boolean isolate, Runnable stop) {
        if (!supports(device)) throw new IllegalArgumentException("Select a track device");
        xJo track = (xJo) device.wYK();
        g2L project = (g2L) track.apV();
        var transport = project.ifN();
        if (transport.iW2().getBoolValue() || transport.NMA().getBoolValue()) {
            throw new IllegalArgumentException("Turn off recording and automation write to audition");
        }
        Audition audition = new Audition();
        if (isolate) {
            if (project.oPz()) throw new IllegalArgumentException("Solo as Cue is on. Hold Shift to listen in the mix");
            List<?> tracks = project.spd().BBT();
            if (!tracks.contains(track)) throw new IllegalArgumentException("Track is unavailable");
            for (Object item : tracks) {
                if (item instanceof xJo other && other != track) solo(audition, other, false);
            }
            solo(audition, track, true);
        }
        FAu chain = device.xL();
        List<Switch> outputs = new ArrayList<>();
        for (int i = 0; i < chain.rGR(); i++) outputs.add(new Switch(chain.MRY(i)));
        audition.after(outputs, chain.cfM(device));
        var playing = transport.luv();
        watch(audition, playing, event -> {
            if (!playing.getBoolValue()) stop.run();
        });
        foz cancel = event -> stop.run();
        watch(audition, transport.iW2(), cancel);
        watch(audition, transport.NMA(), cancel);
        var devices = chain.BNq();
        var edits = new ChainEdits(stop);
        audition.watch(() -> devices.cfM(edits), () -> devices.MRY(edits));
        return audition;
    }

    private record ChainEdits(Runnable stop) implements beB {
        @Override public void addedAsListenerTo(pPb list) {}
        @Override public void aboutToRemoveAsListenerFrom(pPb list) {}
        @Override public void insertedItems(pPb list, int index, int count) { stop.run(); }
        @Override public void aboutToRemoveItems(pPb list, int index, int count) { stop.run(); }
        @Override public void aboutToChangeItems(pPb list, int index, int count) { stop.run(); }
        @Override public void changedItems(pPb list, int index, int count) {}
    }

    private static void watch(Audition audition, cx value, foz listener) {
        audition.watch(() -> value.addListener(listener), () -> value.removeListener(listener));
    }

    private static void solo(Audition audition, xJo track, boolean on) {
        Jmw mixer = track.MIO();
        audition.mixer(mixer::LaE, value -> {
            if (!track.L_()) mixer.MRY(value);
        }, on);
    }

    private record Switch(jsd device) implements Audition.Output {
        @Override public boolean automated() {
            BhF parameter = device.wZs();
            if (!(parameter instanceof bDH)) throw new IllegalArgumentException("No engine switch on " + device.vpw());
            return parameter.Coi().getBoolValue();
        }

        @Override public boolean enabled() {
            return !device.L_() && device.wZs().hUR();
        }

        @Override public void send(boolean on) {
            if (!device.L_()) {
                // notify_engine_value_changed(value, time, continuous, should_record). Never write the project value.
                ((bDH) device.wZs()).cfM(on ? 1.0 : 0.0, 0L, false, false);
            }
        }
    }
}
