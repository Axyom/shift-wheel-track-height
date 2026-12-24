# Arranger: Shift + Wheel Track Height

A mod for Bitwig Studio, loaded with [Patchbay](https://github.com/shaboogen-dev/Patchbay): hold **Shift** and turn the mouse wheel to make the arranger track under the pointer taller (up) or shorter (down).

- Works over the track's header and over its clips. Over an automation lane, it resizes that lane.
- One wheel click changes the height by Bitwig's own step. Bitwig's minimum and maximum heights apply.
- While the pointer rests, one turn of the wheel stays on the same track, even when the track shrinks away from under it.
- Everywhere else (the ruler, other panels, during a mouse drag) and with other keys held, the wheel does what it does in Bitwig.

**What it replaces:** in Bitwig, Shift only changes the wheel's scrolling speed. Over arranger tracks that is gone; the plain wheel still scrolls.

## Status

0.1.0-dev.1, built against Bitwig 6.1.7 (Windows, x64). Works in Bitwig with a real wheel. Growing, shrinking, the smallest height and group tracks were also checked with simulated wheel events. Touchpads and automation lanes are untested.

## Install

Download the ZIP from the [latest release](https://github.com/Axyom/shift-wheel-track-height/releases/latest). In Patchbay, open **Mods > Add Mod...**, pick the ZIP, tick the mod and restart Bitwig from Patchbay. No other mods are needed.

## Related mods

[eynsai's mods](https://github.com/eynsai/bitwig-mods) do related things: Scroll Actions sets what the wheel does with each key combination, and Better Zoom sizes all tracks together with the wheel. [joncarr's Scroll Track Height](https://github.com/joncarr/bitwig-mods) also uses Shift + wheel, for the selected tracks; use one or the other. This mod sizes the one track under the pointer. Used with Scroll Actions, which mod gets Shift + wheel is untested.

## Build

With Git Bash, a JDK 25 and Python 3: `PATCHBAY=<Patchbay folder> JAVA_BIN=<JDK>/bin sh tools/build.sh`

## Credits

eynsai's Better Zoom and Scroll Actions (MIT) showed where Bitwig decides what the wheel does and how to find the track under the pointer. The code here is written anew.

## Licence

MIT: see [LICENSE](LICENSE). Unofficial; not made or supported by Bitwig.
