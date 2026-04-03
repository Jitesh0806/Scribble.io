package com.scribble.model;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Composite (Leaf)
//  A single point in a drawing stroke. Treated identically
//  to DrawStroke by the rendering pipeline via Drawable.
// ═══════════════════════════════════════════════════════════
public class DrawPoint implements Drawable {
    public final double x, y;

    public DrawPoint(double x, double y) {
        this.x = x; this.y = y;
    }

    @Override public void draw() {
        System.out.printf("  DrawPoint(%.1f, %.1f)%n", x, y);
    }
}
