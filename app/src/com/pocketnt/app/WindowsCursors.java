package com.pocketnt.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.SparseArray;
import android.view.PointerIcon;

import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;

/** Windows' own pointers, from the files of the Windows that is installed. They are read there and are no part of this app. */
final class WindowsCursors {
    /** One pointer in one size. */
    private static final class Art {
        Bitmap picture;
        float x, y;  // its hot spot
    }

    private static final SparseArray<Art> KNOWN = new SparseArray<>();  // by shape and size; without a picture if there is no file
    private static final Paint SMOOTH = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
    private static final RectF TO = new RectF();

    private WindowsCursors() { }

    private static String file(int shape) {
        switch (shape) {
            case 32513: case 32515: return null;  // the text and cross pointers are in a DLL
            case 32514: return "aero_busy.ani";
            case 32516: return "aero_up.cur";
            case 32642: return "aero_nwse.cur";
            case 32643: return "aero_nesw.cur";
            case 32644: return "aero_ew.cur";
            case 32645: return "aero_ns.cur";
            case 32646: return "aero_move.cur";
            case 32648: return "aero_unavail.cur";
            case 32649: return "aero_link.cur";
            case 32650: return "aero_working.ani";
            case 32651: return "aero_helpsel.cur";
            default: return "aero_arrow.cur";
        }
    }

    private static Art art(Context ctx, int shape, int side) {
        int key = (shape & 0xFFFF) << 12 | Math.min(side, 4095);
        Art a = KNOWN.get(key);
        if (a != null) return a;
        String name = file(shape);
        File from = name == null ? null : new File(new Kernel(ctx).root(), "Windows/Cursors/" + name);
        if (name != null && !from.isFile()) return new Art();  // Windows may still be installed
        a = new Art();
        try {
            if (name != null) read(Files.readAllBytes(from.toPath()), side, a);
        } catch (IOException | RuntimeException e) {
            a.picture = null;  // our own instead
        }
        if (KNOWN.size() > 64) KNOWN.clear();
        KNOWN.put(key, a);
        return a;
    }

    /** The picture that is just large enough, or else the largest. */
    private static void read(byte[] all, int side, Art a) {
        ByteBuffer b = ByteBuffer.wrap(all).order(ByteOrder.LITTLE_ENDIAN);
        int start = 0;
        if (b.getInt(0) == 0x46464952) {  // RIFF: moving ones are a list of such files, of which the first is shown
            while (b.getInt(start) != 0x6E6F6369) start++;  // icon
            start += 8;
        }
        int count = b.getShort(start + 4), best = -1, bestSide = 0;
        for (int i = 0; i < count; i++) {
            int e = start + 6 + i * 16, at = start + b.getInt(e + 12);
            boolean png = b.getInt(at) == 0x474E5089;
            if (!png && b.getShort(at + 14) != 32) continue;
            int w = png ? Integer.reverseBytes(b.getInt(at + 16)) : b.getInt(at + 4);
            if (best < 0 || (bestSide < side ? w > bestSide : w >= side && w < bestSide)) {
                best = e;
                bestSide = w;
            }
        }
        if (best < 0) return;
        int size = b.getInt(best + 8), at = start + b.getInt(best + 12);
        a.x = b.getShort(best + 4);
        a.y = b.getShort(best + 6);
        if (b.getInt(at) == 0x474E5089) {
            a.picture = BitmapFactory.decodeByteArray(all, at, size);
            return;
        }
        int w = b.getInt(at + 4), h = b.getInt(at + 8) / 2, head = b.getInt(at);
        int[] px = new int[w * h];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) px[(h - 1 - y) * w + x] = b.getInt(at + head + (y * w + x) * 4);
        a.picture = Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888);
    }

    /** False if there is no such picture. `side`: how large the whole picture is on the screen. */
    static boolean draw(Context ctx, Canvas c, int shape, float x, float y, float side) {
        Art a = art(ctx, shape, Math.round(side));
        if (a.picture == null) return false;
        float k = side / a.picture.getWidth();
        TO.set(0, 0, side, side);
        // On whole pixels it is as sharp as in Windows.
        TO.offset(Math.round(x - a.x * k), Math.round(y - a.y * k));
        c.drawBitmap(a.picture, null, TO, SMOOTH);
        return true;
    }

    /** For a real mouse, whose pointer Android draws. Null if there is no such picture. */
    static PointerIcon icon(Context ctx, int shape, float side) {
        int n = Math.round(side);
        Art a = shape == 0 ? null : art(ctx, shape, n);
        if (a == null || a.picture == null) return null;
        float k = side / a.picture.getWidth();
        Bitmap b = a.picture.getWidth() == n ? a.picture : Bitmap.createScaledBitmap(a.picture, n, n, true);
        return PointerIcon.create(b, Math.min(n - 1, a.x * k), Math.min(n - 1, a.y * k));
    }
}
