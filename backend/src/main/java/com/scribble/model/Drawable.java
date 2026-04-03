package com.scribble.model;

// ═══════════════════════════════════════════════════════════
//  PATTERN: Composite
//  Drawable is the Component interface. DrawStroke (Composite)
//  contains DrawPoints (Leaves). Both implement Drawable so
//  the canvas renderer can treat them uniformly.
// ═══════════════════════════════════════════════════════════
public interface Drawable {
    void draw();
}
