package io.github.axyom.trackheight;

import bitwig.obf.dVg; // a scrolling viewport, which decides what the wheel does over it
import bitwig.obf.dty; // a wheel handler: what one wheel event does
import bitwig.obf.eqv; // the modifier keys held during an event
import bml.api.Arg;
import bml.api.At;
import bml.api.Bml;
import bml.api.Hook;
import bml.api.Return;
import bml.api.This;
import com.bitwig.base.geom.Dr3; // an axis: horizontal or vertical

/**
 * Bitwig asks the viewport under the pointer for a handler on each wheel event. With Shift alone held
 * over a track in the arranger, it gets one that resizes the track; otherwise Bitwig's own.
 */
public final class TrackHeightHooks {
    private static final Bml.Mod MOD = Bml.mod("shift-wheel-track-height");
    private static volatile boolean failureReported;

    private TrackHeightHooks() {
    }

    /** The wheel, by Bitwig's modifier rules. */
    @Hook(target = dVg.class, method = "beI(DDLcom/bitwig/base/geom/Dr3;Leqv;)Ldty;", at = At.WRAP_RETURN,
          allReturns = true, id = "wheel-handler")
    public static dty wheel(@Return dty bitwigs, @This dVg viewport, @Arg(2) Dr3 axis, @Arg(3) eqv keys) {
        return choose(bitwigs, viewport, axis, keys);
    }

    /** Touchpad scrolling, which Bitwig can send straight to panning. */
    @Hook(target = dVg.class, method = "Gef(DDLcom/bitwig/base/geom/Dr3;Leqv;)Ldty;", at = At.WRAP_RETURN,
          allReturns = true, id = "touchpad-handler")
    public static dty touchpad(@Return dty bitwigs, @This dVg viewport, @Arg(2) Dr3 axis, @Arg(3) eqv keys) {
        return choose(bitwigs, viewport, axis, keys);
    }

    private static dty choose(dty bitwigs, dVg viewport, Dr3 axis, eqv keys) {
        try {
            if (!keys.beI() || keys.sCA() || keys.MgQ() || keys.BBg()) return bitwigs; // Shift; not Ctrl, the third modifier, or Alt
            if (!axis.Gef()) return bitwigs; // vertical
            TrackRow row = TrackRow.underPointer(viewport);
            return row == null ? bitwigs : new ResizeHandler(viewport, row);
        } catch (Throwable failure) {
            report(failure);
            return bitwigs;
        }
    }

    /** Logs the first failure only: a wheel sends many events. */
    static void report(Throwable failure) {
        if (failureReported) return;
        failureReported = true;
        MOD.log("resizing a track failed; the wheel scrolls as in Bitwig where it did", failure);
    }
}
