package com.scribble.model;

import java.util.ArrayList;
import java.util.List;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Composite (Composite node) + Prototype
//
//  Composite: DrawStroke contains DrawPoints. Both are Drawable.
//  The renderer calls draw() on either without knowing which.
//
//  Prototype: clone() creates a lightweight snapshot of the
//  stroke for the undo stack — avoids expensive reconstruction.
// ═══════════════════════════════════════════════════════════
public class DrawStroke implements Drawable {
    public final String drawerId;
    public final String color;
    public final int    size;

    // Segment endpoints for direct rendering
    public double x1, y1, x2, y2;

    // Composite: child leaf points
    private final List<DrawPoint> points = new ArrayList<>();

    public DrawStroke(String drawerId) {
        this.drawerId = drawerId;
        this.color    = "#000000";
        this.size     = 4;
    }

    public DrawStroke(String drawerId, String color, int size,
                      double x1, double y1, double x2, double y2) {
        this.drawerId = drawerId;
        this.color    = color;
        this.size     = size;
        this.x1 = x1; this.y1 = y1;
        this.x2 = x2; this.y2 = y2;
        points.add(new DrawPoint(x1, y1));
        points.add(new DrawPoint(x2, y2));
    }

    public void addPoint(DrawPoint p) { points.add(p); }
    public List<DrawPoint> getPoints() { return points; }

    // Prototype: clone for undo history
    public DrawStroke clone() {
        DrawStroke copy = new DrawStroke(drawerId, color, size, x1, y1, x2, y2);
        return copy;
    }

    // Composite: uniform draw()
    @Override public void draw() {
        System.out.printf("DrawStroke(%s → %s, size=%d, points=%d)%n",
            drawerId, color, size, points.size());
        points.forEach(DrawPoint::draw);
    }

    public String toJson() {
        return String.format(
            "{\"drawerId\":\"%s\",\"x1\":%s,\"y1\":%s,\"x2\":%s,\"y2\":%s,\"color\":\"%s\",\"size\":%d}",
            drawerId, x1, y1, x2, y2, color, size);
    }
}
