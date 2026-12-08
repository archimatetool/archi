/**
 * This program and the accompanying materials
 * are made available under the terms of the License
 * which accompanies this distribution in the file LICENSE.txt
 */
package com.archimatetool.editor.diagram;

import org.eclipse.gef.ui.views.palette.PalettePage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.DisposeEvent;
import org.eclipse.swt.events.DisposeListener;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.IEditorPart;

import com.archimatetool.editor.ArchiPlugin;
import com.archimatetool.editor.ui.IArchiImages;
import com.archimatetool.editor.utils.PlatformUtils;
import com.archimatetool.editor.utils.StringUtils;



/**
 * Floating Palette for an Editor
 * 
 * @author Phillip Beauvoir
 */
@SuppressWarnings("nls")
public class FloatingPalette {

    private IEditorPart fEditorPart;
    private Shell fParentShell;
    private Shell fShell;
    private Composite fClient;
    private PalettePage fPalettePage;
    
    /**
     * State of the Palette
     */
    public static class PaletteState {
        public Rectangle bounds = new Rectangle(100, 100, 230, 600);
        public boolean isOpen = true;
        public boolean isTranslucent = true;
    }
    
    private PaletteState fPaletteState = new PaletteState();
    
    public FloatingPalette(IEditorPart editorPart, Shell parentShell) {
        fEditorPart = editorPart;
        fParentShell = parentShell;
        loadState(); // Load this here so that isOpen state is known
    }
    
    public void open() {
        loadState(); // Load again here for bounds

        if(fShell == null || fShell.isDisposed()) {
            createShell();
        }
        
        // Wayland requires the shell to be mapped before bounds can be applied
        // Also, Wayland will not restore x,y position
        if(PlatformUtils.isLinuxWayland()) {
            fShell.open();
            setBounds();
        }
        else {
            setBounds();
            fShell.open();
        }
        
        fPaletteState.isOpen = true; // Set this true
    }
    
    public void close() {
        if(fShell != null && !fShell.isDisposed()) {
            saveState(); // Don't call this in DisposeListener as on Linux getBounds() returns bogus info
            fShell.dispose();
        }
    }
    
    public boolean isOpen() {
        return fShell != null && !fShell.isDisposed();
    }
    
    private void createShell() {
        fShell = new Shell(fParentShell, SWT.TOOL | SWT.RESIZE | SWT.CLOSE);
        
        if(fPaletteState.isTranslucent) {
            fShell.setAlpha(210);
        }
        
        fShell.setImage(IArchiImages.ImageFactory.getImage(IArchiImages.ICON_APP));
        fShell.setText(Messages.FloatingPalette_0);
        
        // Disposed by system
        fShell.addDisposeListener(new DisposeListener() {
            @Override
            public void widgetDisposed(DisposeEvent e) {
                if(fClient != null) {
                    fClient.dispose();
                }
                if(fPalettePage != null) {
                    fPalettePage.dispose();
                }
                fShell = null;
            }
        });
        
        // Closed by user
        fShell.addListener(SWT.Close, new Listener() {
            @Override
            public void handleEvent(Event event) {
                fPaletteState.isOpen = false;
                saveState(); // Don't call this in DisposeListener as on Linux getBounds() returns bogus info
            }
        });
        
        fShell.setLayout(new FillLayout());
        
        fClient = new Composite(fShell, SWT.NONE);
        fClient.setLayout(new FillLayout());
        GridData gd = new GridData(SWT.FILL, SWT.FILL, true, true);
        fClient.setLayoutData(gd);
        
        fPalettePage = fEditorPart.getAdapter(PalettePage.class);
        fPalettePage.createControl(fClient);
    }
    
    /**
     * Set bounds and ensure they are reasonable and within current monitor's shell bounds
     */
    private void setBounds() {
        Rectangle parentBounds = fParentShell.getBounds();
        Rectangle paletteBounds = fPaletteState.bounds;
        
        // Convert relative offsets back to screen coordinates
        int x = parentBounds.x + paletteBounds.x;
        int y = parentBounds.y + paletteBounds.y;
        int width = paletteBounds.width;
        int height = paletteBounds.height;

        // Clamp in case the parent window was resized smaller
        int maxX = Math.max(parentBounds.x, parentBounds.x + parentBounds.width - width);
        int maxY = Math.max(parentBounds.y, parentBounds.y + parentBounds.height - height);

        // Set x,y
        paletteBounds.x = Math.max(parentBounds.x, Math.min(x, maxX));
        paletteBounds.y = Math.max(parentBounds.y, Math.min(y, maxY));
        
        fShell.setBounds(paletteBounds);
    }

    public PaletteState getPaletteState() {
        return fPaletteState;
    }

    private void saveState() {
        Rectangle parentBounds = fParentShell.getBounds();
        Rectangle paletteBounds = fShell.getBounds();

        // Store position relative to parent's top-left corner
        int relativeX = paletteBounds.x - parentBounds.x;
        int relativeY = paletteBounds.y - parentBounds.y;
        
        String s = String.join(",",
                String.valueOf(relativeX),
                String.valueOf(relativeY),
                String.valueOf(paletteBounds.width),
                String.valueOf(paletteBounds.height),
                String.valueOf(fPaletteState.isOpen));
        
        ArchiPlugin.getInstance().getPreferenceStore().setValue("pallete_floater_state", s); //$NON-NLS-1$
    }
    
    private void loadState() {
        String s = ArchiPlugin.getInstance().getPreferenceStore().getString("pallete_floater_state"); //$NON-NLS-1$
        
        if(StringUtils.isSet(s)) {
            try {
                String[] bits = s.split(",");
                if(bits.length >= 5) {
                    fPaletteState.bounds = new Rectangle(Integer.valueOf(bits[0]),
                                                         Integer.valueOf(bits[1]),
                                                         Integer.valueOf(bits[2]),
                                                         Integer.valueOf(bits[3]));
                    fPaletteState.isOpen = Boolean.parseBoolean(bits[4]);
                }
                if(bits.length >= 6) {
                    fPaletteState.isTranslucent = Boolean.parseBoolean(bits[5]);
                }
            }
            catch(Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}
