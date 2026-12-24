package io.github.axyom.trackheight;

import bitwig.obf.dLl; // a wheel event for a widget
import bitwig.obf.dVg; // a scrolling viewport
import bitwig.obf.dty; // a wheel handler
import bitwig.obf.eqH; // how a wheel event counts: clicks or pixels

/** Turns one wheel event into a new height for a track: up is taller, down is shorter. */
final class ResizeHandler extends dty {
    private final TrackRow row;

    ResizeHandler(dVg viewport, TrackRow row) {
        super(viewport);
        this.row = row;
    }

    @Override
    public void beI(dLl event) {
        try {
            int amount = event.beI(); // clicks or pixels; positive is down
            row.resize(event.Gef() == eqH.beI ? HeightSteps.clicks(amount) : HeightSteps.pixels(amount)); // counted in clicks
        } catch (Throwable failure) {
            TrackHeightHooks.report(failure);
        }
    }
}
