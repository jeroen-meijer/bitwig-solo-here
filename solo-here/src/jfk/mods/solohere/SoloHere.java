package jfk.mods.solohere;

import bitwig.obf.OFA; // Meter model
import bitwig.obf.dAd; // Icon button
import bitwig.obf.dWb; // Layout box
import bitwig.obf.dYc; // Three-part meter layout
import bitwig.obf.dve; // Widget
import bitwig.obf.dyC; // Layout child
import bitwig.obf.dyU; // Button gesture
import bitwig.obf.dyV; // Pointer help
import bitwig.obf.dzk; // Captured mouse gesture
import bitwig.obf.elA; // Button style
import bitwig.obf.eoV; // Modifiers
import bitwig.obf.jsd; // Device
import bitwig.obf.w3; // Standard dimensions
import bml.api.At;
import bml.api.Bml;
import bml.api.Hook;
import bml.api.This;
import com.bitwig.flt.app.CHR;
import com.bitwig.flt.widget.core.device.sxY; // Full device-chain meter
import java.util.function.Consumer;

public final class SoloHere {
    private static final Bml.Mod MOD = Bml.mod("solo-here");
    private static final ThreadLocal<sxY> building = new ThreadLocal<>();
    private static Listen active;

    private SoloHere() {}

    @Hook(target = sxY.class, method = "MRY(LOFA;I)V", at = At.ENTRY, id = "meter-owner")
    public static void buildingMeter(@This sxY widget) {
        building.set(widget);
    }

    @Hook(target = sxY.class, method = "MRY(LOFA;I)V", at = At.REPLACE_CALL,
          callOwner = dYc.class, call = "Hnt(LdyC;)V", occurrence = 1, id = "add-headphones")
    public static void addHeadphones(dYc layout, dyC meter) {
        sxY widget = building.get();
        building.remove();
        dyC bottom = meter;
        try {
            if (widget != null && widget.SQN().K_() instanceof jsd device && DeviceChain.supports(device)) {
                dAd button = dAd.gG();
                button.TMF("headphone.svg");
                button.cfM((elA) widget.jl_().znC().cfM("Borderless"));
                button.a_(w3.MRY);
                button.MRY(w3.MRY);
                button.cfM(new Listen(widget, device, button, Gesture.SOLO));
                button.cfM(eoV.FzB, new Listen(widget, device, button, Gesture.MIX));
                button.cfM(eoV.lYc, new Listen(widget, device, button, Gesture.TOGGLE_SOLO));
                button.cfM(eoV.hUR, new Listen(widget, device, button, Gesture.TOGGLE_MIX));
                bottom = dWb.MRY(1, button, (dve) meter);
            }
        } catch (RuntimeException | LinkageError failure) {
            MOD.log("Could not add the headphone button", failure);
        }
        layout.Hnt(bottom);
    }

    /** A cancelled mouse capture can bypass the button's normal release callback. */
    @Hook(target = dzk.class, method = "UNj()V", at = At.ENTRY, id = "cancel-listening")
    public static void cancel(@This dzk capture) {
        if (active != null && capture.IwV == active && !active.latched) active.release();
    }

    @Hook(target = sxY.class, method = "FzB(LOFA;)V", at = At.ENTRY, id = "detach-meter")
    public static void detach(@This sxY widget) {
        if (active != null && active.widget == widget) active.release();
    }

    private static final class Listen implements dyU {
        private final sxY widget;
        private final jsd device;
        private final dAd button;
        private final Gesture gesture;
        private boolean latched;
        private Audition audition;

        Listen(sxY widget, jsd device, dAd button, Gesture gesture) {
            this.widget = widget;
            this.device = device;
            this.button = button;
            this.gesture = gesture;
        }

        @Override public String MRY() {
            return gesture.hint;
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        @Override public void MRY(Consumer help) {
            if (help != null) help.accept(new dyV(this));
        }

        @Override public void kP_() {
            if (active != null) {
                boolean turnOff = active.button == button && gesture.ends(active.gesture);
                active.release();
                if (turnOff) return;
            }
            try {
                audition = DeviceChain.prepare(device, gesture.solo, this::release);
                active = this;
                audition.start();
                button.LIK().setBoolValue(true);
            } catch (IllegalArgumentException refused) {
                release();
                notifyUser(refused.getMessage());
            } catch (RuntimeException | LinkageError failure) {
                release();
                MOD.log("Could not start listening", failure);
                notifyUser("Could not start listening");
            }
        }

        @Override public void cfM(boolean inside) {
            if (active != this) return;
            latched = inside && gesture.toggle;
            if (!latched) release();
        }

        private void release() {
            if (active != this) return;
            active = null;
            latched = false;
            try {
                audition.close();
            } catch (RuntimeException | LinkageError failure) {
                MOD.log("Could not restore the mix", failure);
                notifyUser("Check the track solos and device switches");
            } finally {
                audition = null;
                try {
                    button.LIK().setBoolValue(false);
                } catch (RuntimeException | LinkageError failure) {
                    MOD.log("Could not reset the button", failure);
                }
            }
        }
    }

    private static void notifyUser(String message) {
        try {
            CHR.Grk().hUR("SoloHere • " + message);
        } catch (RuntimeException | LinkageError failure) {
            MOD.log(message, failure);
        }
    }
}
