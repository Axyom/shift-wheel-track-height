package io.github.axyom.trackheight;

import bitwig.obf.aGq; // the arranger's scrolling track area
import bitwig.obf.aZJ; // the arranger panel
import bitwig.obf.btR; // an automation lane's row
import bitwig.obf.buH; // a group track's own row
import bitwig.obf.buZ; // the arranger's list of tracks
import bitwig.obf.bvc; // a track's own row
import bitwig.obf.dVg; // a scrolling viewport
import bitwig.obf.dYU; // a cell with a height the user can set
import bitwig.obf.dou; // the pointer
import bitwig.obf.dwF; // a widget
import bitwig.obf.epr; // widget geometry
import com.bitwig.base.geom.DoublePoint;

import java.lang.ref.WeakReference;

/** The row (track, group or automation lane) under the pointer, and its height. */
final class TrackRow {
    /** While the pointer rests, one turn of the wheel stays on one row, even if the row shrinks away from under it. */
    private static final long SAME_TURN_NANOS = 800_000_000L;
    private static final double SAME_PLACE = 3;

    private static WeakReference<dYU> lastCell = new WeakReference<>(null);
    private static long lastTime;
    private static double lastX, lastY;

    private final dYU cell;
    private final double x, y; // the pointer over the arranger panel

    private TrackRow(dYU cell, double x, double y) {
        this.cell = cell;
        this.x = x;
        this.y = y;
    }

    /** The row under the pointer when the viewport is part of the arranger, or null. */
    static TrackRow underPointer(dVg viewport) {
        aZJ panel = panelOf(viewport);
        if (panel == null) return null;
        aGq area = panel.ocs(); // its track area
        buZ list = area == null ? null : area.gNZ; // the area's track list
        if (list == null || !list.TUb()) return null; // on screen
        dou pointer = list.kJ_();
        if (pointer == null || pointer.wGt() != null) return null; // a mouse drag is going on: leave the wheel to it
        DoublePoint overPanel = pointer.sCA(panel), overList = pointer.sCA(list); // the pointer over each
        if (overPanel == null || overList == null || !insideView(list, pointer)) return null;
        double x = overPanel.beI(), y = overPanel.Gef();

        dYU last = lastCell.get();
        if (last != null && System.nanoTime() - lastTime < SAME_TURN_NANOS && Math.abs(x - lastX) <= SAME_PLACE
                && Math.abs(y - lastY) <= SAME_PLACE && isIn(last, list) && last.wtb())
            return new TrackRow(last, x, y);

        dYU cell = cellAt(list, overList);
        return cell == null || !cell.wtb() ? null : new TrackRow(cell, x, y); // wtb: its height can be set
    }

    /** Changes the row's height; Bitwig keeps it within the row's own limits. */
    void resize(long change) {
        lastCell = new WeakReference<>(cell);
        lastTime = System.nanoTime();
        lastX = x;
        lastY = y;
        if (change == 0) return;
        cell.BBg(Math.max(1, cell.gPa() + change)); // set the height, from the height it has on screen
    }

    private static aZJ panelOf(dwF widget) {
        for (dwF w = widget; w != null; w = w.oRH()) // up through the parents
            if (w instanceof aZJ panel) return panel;
        return null;
    }

    /** Whether the pointer is at a height the list's viewport shows: not over the ruler or the pinned tracks. */
    private static boolean insideView(buZ list, dou pointer) {
        for (dwF w = list.oRH(); w != null; w = w.oRH()) {
            if (!(w instanceof dVg)) continue;
            DoublePoint p = pointer.sCA(w);
            return p != null && p.Gef() >= 0 && p.Gef() < w.cBV(); // its height
        }
        return false;
    }

    /** The row at the pointer's height; over the timeline, the list's edge nearest the pointer finds it. */
    private static dYU cellAt(buZ list, DoublePoint p) {
        double x = Math.min(Math.max(p.beI(), 0), list.rtK() - 1.0); // the list's width
        for (dwF w = (dwF) epr.beI(list, x, p.Gef(), dwF.class); w != null && w != list; w = w.oRH()) { // the deepest widget there
            if (w instanceof btR lane) return lane.ymo; // each row's height cell
            if (w instanceof bvc track) return track.jTs;
            if (w instanceof buH group) return group.ZRB;
        }
        return null;
    }

    private static boolean isIn(dwF widget, buZ list) {
        for (dwF w = widget; w != null; w = w.oRH())
            if (w == list) return true;
        return false;
    }
}
