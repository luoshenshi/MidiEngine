package com.gamestar.perfectpiano.midiengine.util;

import com.applovin.exoplayer2.common.base.Ascii;
import com.gamestar.perfectpiano.learn.DropAreaInterface;
import com.gamestar.perfectpiano.midiengine.MidiTrack;
import com.gamestar.perfectpiano.midiengine.event.MidiEvent;
import com.gamestar.perfectpiano.midiengine.event.NoteEvent;
import com.gamestar.perfectpiano.midiengine.event.NoteOff;
import com.gamestar.perfectpiano.midiengine.event.NoteOn;
import com.gamestar.perfectpiano.midiengine.event.meta.Tempo;
import com.gamestar.perfectpiano.midiengine.event.meta.TimeSignature;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.TreeSet;

/* loaded from: classes.dex */
public class MidiUtil {
    private static final String HEX = "0123456789ABCDEF";

    public static double MsToTicks(long j2, long j10, List<Tempo> list, int i10) {
        int size = list.size();
        if (size == 0) {
            return msToTicks(j10, 0.008333333333333333d, i10);
        }
        double d3 = 1.0d;
        if (size == 1) {
            return msToTicks(j10, 1.0d / list.get(0).getBpm(), i10);
        }
        int i11 = 0;
        long j11 = 0;
        for (int i12 = 0; i12 < size; i12++) {
            long tick = list.get(i12).getTick();
            if (tick < j2 && tick > j11) {
                i11 = i12;
                j11 = tick;
            }
        }
        double bpm = list.get(i11).getBpm();
        int i13 = i11 + 1;
        long j12 = 0;
        double d10 = 0.0d;
        long j13 = j2;
        while (i13 < size) {
            Tempo tempo = list.get(i13);
            double tick2 = tempo.getTick() - j13;
            double d11 = d3 / bpm;
            double ticksToMs = j12 + ticksToMs(tick2, d11, i10);
            if (ticksToMs >= j10) {
                return msToTicks(j10 - j12, d11, i10) + d10;
            }
            d10 += tick2;
            j12 = (long) ticksToMs;
            bpm = tempo.getBpm();
            j13 = tempo.getTick();
            i13++;
            d3 = 1.0d;
        }
        if (j12 < j10) {
            return msToTicks(j10 - j12, 1.0d / bpm, i10) + d10;
        }
        return d10;
    }

    public static double TicksToMs(double d3, double d10, List<Tempo> list, int i10) {
        double ticksToMs;
        if (list == null) {
            return ticksToMs(d10, 0.008333333333333333d, i10);
        }
        int size = list.size();
        if (size == 0) {
            return ticksToMs(d10, 0.008333333333333333d, i10);
        }
        if (size == 1) {
            return ticksToMs(d10, 1.0d / list.get(0).getBpm(), i10);
        }
        int i11 = 0;
        long j2 = 0;
        for (int i12 = 0; i12 < size; i12++) {
            long tick = list.get(i12).getTick();
            if (tick < d3 && tick > j2) {
                j2 = tick;
                i11 = i12;
            }
        }
        double bpm = list.get(i11).getBpm();
        int i13 = i11 + 1;
        long j10 = 0;
        long j11 = 0;
        double d11 = d3;
        while (true) {
            if (i13 < size) {
                Tempo tempo = list.get(i13);
                double tick2 = tempo.getTick() - d11;
                double ticksToMs2 = ticksToMs(tick2, 1.0d / bpm, i10);
                double d12 = j10;
                double d13 = tick2 + d12;
                if (d13 >= d10) {
                    ticksToMs = ticksToMs(d10 - d12, 1.0d / list.get(0).getBpm(), i10);
                    break;
                }
                j10 = (long) d13;
                j11 = (long) (j11 + ticksToMs2);
                bpm = tempo.getBpm();
                d11 = tempo.getTick();
                i13++;
            } else {
                double d14 = j10;
                if (d14 < d10) {
                    ticksToMs = ticksToMs(d10 - d14, 1.0d / list.get(0).getBpm(), i10);
                } else {
                    return j11;
                }
            }
        }
        return j11 + ticksToMs;
    }

    public static int bpmToMpqn(float f7) {
        return (int) (f7 * 6.0E7f);
    }

    public static String byteToHex(byte b) {
        return "" + HEX.charAt((b & 240) >> 4) + HEX.charAt(b & Ascii.SI);
    }

    public static boolean bytesEqual(byte[] bArr, byte[] bArr2, int i10, int i11) {
        for (int i12 = i10; i12 < i10 + i11; i12++) {
            if (i12 >= bArr.length || i12 >= bArr2.length || bArr[i12] != bArr2[i12]) {
                return false;
            }
        }
        return true;
    }

    public static String bytesToHex(byte[] bArr) {
        StringBuilder sb2 = new StringBuilder();
        for (byte b : bArr) {
            sb2.append(byteToHex(b));
            sb2.append(" ");
        }
        return sb2.toString();
    }

    public static int bytesToInt(byte[] bArr, int i10, int i11) {
        int i12 = 0;
        int i13 = 0;
        for (int i14 = (i11 + i10) - 1; i14 >= i10; i14--) {
            i12 += (bArr[i14] & 255) << i13;
            i13 += 8;
        }
        return i12;
    }

    private static void calculateNoteEventStaffType(NoteEvent noteEvent, int i10) {
        if (noteEvent == null) {
            return;
        }
        int i11 = 3;
        if (noteEvent.getEndTicks() <= 0) {
            noteEvent.setStaffType(3);
            return;
        }
        float f7 = i10 * 4;
        float endTicks = (float) (noteEvent.getEndTicks() - noteEvent.getStartTicks());
        if (endTicks >= f7) {
            noteEvent.setStaffType(0);
            return;
        }
        if (endTicks >= (28.0f * f7) / 32.0f) {
            i11 = 0;
        } else if (endTicks >= (14.0f * f7) / 32.0f) {
            i11 = 1;
        } else if (endTicks >= (7.0f * f7) / 32.0f) {
            i11 = 2;
        } else if (endTicks < (5.0f * f7) / 64.0f) {
            if (endTicks >= (f7 * 3.0f) / 64.0f) {
                i11 = 4;
            } else {
                i11 = 5;
            }
        }
        noteEvent.setStaffType(i11);
    }

    public static int calculateNoteOnTime(List<MidiTrack> list, int i10, List<TimeSignature> list2) {
        Iterator<MidiTrack> it = list.iterator();
        int i11 = 0;
        while (it.hasNext()) {
            TreeSet<MidiEvent> events = it.next().getEvents();
            ArrayList arrayList = new ArrayList();
            Iterator<MidiEvent> it2 = events.iterator();
            while (it2.hasNext()) {
                MidiEvent next = it2.next();
                if (next instanceof NoteOn) {
                    i11++;
                    arrayList.add(next);
                } else if (next instanceof NoteOff noteOff) {
                    int channel = noteOff.getChannel();
                    int noteValue = noteOff.getNoteValue();
                    int size = arrayList.size();
                    int i12 = 0;
                    while (true) {
                        if (i12 < size) {
                            NoteOn noteOn = (NoteOn) arrayList.get(i12);
                            if (channel == noteOn.getChannel() && noteValue == noteOn.getNoteValue()) {
                                noteOff.setStartTicks(noteOn.getTick());
                                noteOn.setEndTicks(noteOff.getTick());
                                noteOn.setNoteOff(noteOff);
                                calculateNoteEventStaffType(noteOn, i10);
                                calculateNoteEventStaffType(noteOff, i10);
                                arrayList.remove(i12);
                                break;
                            }
                            i12++;
                        }
                    }
                } else if (next instanceof TimeSignature) {
                    list2.add((TimeSignature) next);
                }
            }
        }
        return i11;
    }

    public static byte[] extractBytes(byte[] bArr, int i10, int i11) {
        byte[] bArr2 = new byte[i11];
        System.arraycopy(bArr, i10 + 0, bArr2, 0, i11);
        return bArr2;
    }

    public static byte[] intToBytes(int i10, int i11) {
        byte[] bArr = new byte[i11];
        int[] iArr = new int[i11];
        for (int i12 = 0; i12 < i11; i12++) {
            int i13 = i10 & 255;
            iArr[i12] = i13;
            bArr[(i11 - i12) - 1] = (byte) i13;
            i10 >>= 8;
            if (i10 == 0) {
                break;
            }
        }
        return bArr;
    }

    public static double inverseBpmToMpqn(double d3) {
        return d3 * 6.0E7d;
    }

    public static float mpqnToBpm(int i10) {
        return i10 / 6.0E7f;
    }

    public static double msToTicks(long j2, int i10, int i11) {
        return ((j2 * 1000.0d) * i11) / i10;
    }

    public static double msToTicksMPQN(double d3, double d10, int i10) {
        return ((d3 * 1000.0d) * i10) / d10;
    }

    public static MidiProcessor.TrackType splitTrack(List<MidiTrack> list) {
        int size = list.size();
        DropAreaInterface.PlayMode playModeVar = DropAreaInterface.PlayMode.LEFT;
        DropAreaInterface.PlayMode playModeVar2 = DropAreaInterface.PlayMode.RIGHT;
        if (size == 3) {
            for (int i10 = 1; i10 < size; i10++) {
                Iterator<MidiEvent> it = list.get(i10).getEvents().iterator();
                while (it.hasNext()) {
                    MidiEvent next = it.next();
                    if (next instanceof NoteEvent) {
                        if (i10 == 1) {
                            ((NoteEvent) next)._diffHand = playModeVar2.toInt();
                        } else if (i10 == 2) {
                            ((NoteEvent) next)._diffHand = playModeVar.toInt();
                        }
                    }
                }
            }
            return MidiProcessor.TrackType.DOUBLE_HANDS;
        }
        if (size == 4) {
            for (int i11 = 1; i11 < size; i11++) {
                Iterator<MidiEvent> it2 = list.get(i11).getEvents().iterator();
                while (it2.hasNext()) {
                    MidiEvent next2 = it2.next();
                    if (next2 instanceof NoteEvent) {
                        if (i11 == 1) {
                            ((NoteEvent) next2)._diffHand = DropAreaInterface.PlayMode.VOICE.toInt();
                        } else if (i11 == 2) {
                            ((NoteEvent) next2)._diffHand = playModeVar2.toInt();
                        } else if (i11 == 3) {
                            ((NoteEvent) next2)._diffHand = playModeVar.toInt();
                        }
                    }
                }
            }
            return MidiProcessor.TrackType.DOUBLE_HANDS_VOICE;
        }
        for (int i12 = 0; i12 < size; i12++) {
            Iterator<MidiEvent> it3 = list.get(i12).getEvents().iterator();
            while (it3.hasNext()) {
                MidiEvent next3 = it3.next();
                if (next3 instanceof NoteEvent) {
                    ((NoteEvent) next3)._diffHand = playModeVar2.toInt();
                }
            }
        }
        return MidiProcessor.TrackType.NONE;
    }

    public static long ticksToMs(long j2, int i10, int i11) {
        return ((j2 * i10) / i11) / 1000;
    }

    private static double ticksToMsMPQN(double d3, double d10, int i10) {
        return ((d3 * d10) / i10) / 1000.0d;
    }

    public static double msToTicks(double d3, double d10, int i10) {
        return msToTicksMPQN(d3, inverseBpmToMpqn(d10), i10);
    }

    public static long ticksToMs(long j2, float f7, int i10) {
        return ticksToMs(j2, bpmToMpqn(f7), i10);
    }

    public static double msToTicks(long j2, float f7, int i10) {
        return msToTicks(j2, bpmToMpqn(f7), i10);
    }

    public static double ticksToMs(double d3, double d10, int i10) {
        return ticksToMsMPQN(d3, inverseBpmToMpqn(d10), i10);
    }
}
