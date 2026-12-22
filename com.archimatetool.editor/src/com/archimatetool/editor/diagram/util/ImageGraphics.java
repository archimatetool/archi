/**
 * This program and the accompanying materials
 * are made available under the terms of the License
 * which accompanies this distribution in the file LICENSE.txt
 */
package com.archimatetool.editor.diagram.util;

import org.eclipse.draw2d.SWTGraphics;
import org.eclipse.swt.graphics.GC;

/**
 * This extension of SWTGraphics means we can get actual scale when
 * creating an Image from a figure
 *
 * @author Phillip Beauvoir
 */
public class ImageGraphics extends SWTGraphics {

    private double scale = 1.0;

    public ImageGraphics(GC gc) {
        super(gc);
    }

    /**
     * Set the scale to use when creating an image from the figure.
     * This is not the same as that used in {@link #scale(double)}
     * @param scale The scale to use
     */
    public void setImageScale(double scale) {
        this.scale = scale;
    }

    /**
     * Get the scale to use when creating an image from the figure.
     * This is not the same as that used in {@link #scale(double)}
     * @return The scale to use
     */
    public double getImageScale() {
        return scale;
    }
}