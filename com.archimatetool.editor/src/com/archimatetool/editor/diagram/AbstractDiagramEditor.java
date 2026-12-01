/**
 * This program and the accompanying materials
 * are made available under the terms of the License
 * which accompanies this distribution in the file LICENSE.txt
 */
package com.archimatetool.editor.diagram;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.preferences.IEclipsePreferences;
import org.eclipse.core.runtime.preferences.InstanceScope;
import org.eclipse.draw2d.IFigure;
import org.eclipse.draw2d.PositionConstants;
import org.eclipse.draw2d.geometry.Dimension;
import org.eclipse.draw2d.geometry.Point;
import org.eclipse.draw2d.zoom.MouseLocationZoomScrollPolicy;
import org.eclipse.emf.common.notify.Notification;
import org.eclipse.gef.DefaultEditDomain;
import org.eclipse.gef.DragTracker;
import org.eclipse.gef.EditPart;
import org.eclipse.gef.GraphicalEditPart;
import org.eclipse.gef.GraphicalViewer;
import org.eclipse.gef.MouseWheelHandler;
import org.eclipse.gef.MouseWheelZoomHandler;
import org.eclipse.gef.Request;
import org.eclipse.gef.SnapToGeometry;
import org.eclipse.gef.SnapToGrid;
import org.eclipse.gef.commands.CommandStack;
import org.eclipse.gef.commands.CommandStackEvent;
import org.eclipse.gef.dnd.TemplateTransferDragSourceListener;
import org.eclipse.gef.editparts.GridLayer;
import org.eclipse.gef.editparts.HierarchicalGridLayer;
import org.eclipse.gef.editparts.ScalableFreeformRootEditPart;
import org.eclipse.gef.editparts.ZoomManager;
import org.eclipse.gef.palette.CreationToolEntry;
import org.eclipse.gef.palette.PaletteListener;
import org.eclipse.gef.palette.ToolEntry;
import org.eclipse.gef.requests.CreationFactory;
import org.eclipse.gef.tools.AbstractTool;
import org.eclipse.gef.tools.CreationTool;
import org.eclipse.gef.tools.MarqueeDragTracker;
import org.eclipse.gef.ui.actions.ActionRegistry;
import org.eclipse.gef.ui.actions.AlignmentAction;
import org.eclipse.gef.ui.actions.DirectEditAction;
import org.eclipse.gef.ui.actions.MatchHeightAction;
import org.eclipse.gef.ui.actions.MatchSizeAction;
import org.eclipse.gef.ui.actions.MatchWidthAction;
import org.eclipse.gef.ui.actions.UpdateAction;
import org.eclipse.gef.ui.actions.ZoomInAction;
import org.eclipse.gef.ui.actions.ZoomOutAction;
import org.eclipse.gef.ui.palette.FlyoutPaletteComposite;
import org.eclipse.gef.ui.palette.PaletteViewer;
import org.eclipse.gef.ui.palette.PaletteViewerPreferences;
import org.eclipse.gef.ui.palette.PaletteViewerProvider;
import org.eclipse.gef.ui.parts.GraphicalEditorWithFlyoutPalette;
import org.eclipse.gef.ui.parts.GraphicalViewerKeyHandler;
import org.eclipse.help.IContextProvider;
import org.eclipse.jface.action.IAction;
import org.eclipse.jface.action.IStatusLineManager;
import org.eclipse.jface.commands.ActionHandler;
import org.eclipse.jface.preference.IPreferenceStore;
import org.eclipse.jface.util.IPropertyChangeListener;
import org.eclipse.jface.util.PropertyChangeEvent;
import org.eclipse.jface.util.TransferDragSourceListener;
import org.eclipse.jface.util.TransferDropTargetListener;
import org.eclipse.jface.viewers.StructuredSelection;
import org.eclipse.osgi.util.NLS;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CLabel;
import org.eclipse.swt.events.MouseAdapter;
import org.eclipse.swt.events.MouseEvent;
import org.eclipse.swt.events.MouseTrackAdapter;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.ui.IEditorInput;
import org.eclipse.ui.IEditorPart;
import org.eclipse.ui.IEditorSite;
import org.eclipse.ui.IWorkbenchPart;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.actions.ActionFactory;
import org.eclipse.ui.contexts.IContextActivation;
import org.eclipse.ui.contexts.IContextService;
import org.eclipse.ui.handlers.IHandlerService;
import org.eclipse.ui.views.contentoutline.IContentOutlinePage;
import org.eclipse.ui.views.properties.IPropertySheetPage;
import org.eclipse.ui.views.properties.tabbed.ITabbedPropertySheetPageContributor;
import org.eclipse.ui.views.properties.tabbed.TabbedPropertySheetPage;

import com.archimatetool.editor.ArchiPlugin;
import com.archimatetool.editor.diagram.actions.BorderColorAction;
import com.archimatetool.editor.diagram.actions.ConnectionRouterAction;
import com.archimatetool.editor.diagram.actions.CopyAction;
import com.archimatetool.editor.diagram.actions.CutAction;
import com.archimatetool.editor.diagram.actions.DefaultEditPartSizeAction;
import com.archimatetool.editor.diagram.actions.DeleteBendpointsAction;
import com.archimatetool.editor.diagram.actions.DeleteContainerAction;
import com.archimatetool.editor.diagram.actions.ExportAsImageAction;
import com.archimatetool.editor.diagram.actions.ExportAsImageToClipboardAction;
import com.archimatetool.editor.diagram.actions.FillColorAction;
import com.archimatetool.editor.diagram.actions.FindReplaceAction;
import com.archimatetool.editor.diagram.actions.FontAction;
import com.archimatetool.editor.diagram.actions.FontColorAction;
import com.archimatetool.editor.diagram.actions.FullScreenAction;
import com.archimatetool.editor.diagram.actions.LineColorAction;
import com.archimatetool.editor.diagram.actions.LineWidthAction;
import com.archimatetool.editor.diagram.actions.LockObjectAction;
import com.archimatetool.editor.diagram.actions.ObjectPositionAction;
import com.archimatetool.editor.diagram.actions.OpacityAction;
import com.archimatetool.editor.diagram.actions.OutlineOpacityAction;
import com.archimatetool.editor.diagram.actions.PasteAction;
import com.archimatetool.editor.diagram.actions.PasteSpecialAction;
import com.archimatetool.editor.diagram.actions.PrintDiagramAction;
import com.archimatetool.editor.diagram.actions.PropertiesAction;
import com.archimatetool.editor.diagram.actions.ResetAspectRatioAction;
import com.archimatetool.editor.diagram.actions.SelectAllAction;
import com.archimatetool.editor.diagram.actions.SelectElementInTreeAction;
import com.archimatetool.editor.diagram.actions.SelectSameObjectTypeAction;
import com.archimatetool.editor.diagram.actions.TextAlignmentAction;
import com.archimatetool.editor.diagram.actions.TextPositionAction;
import com.archimatetool.editor.diagram.actions.ToggleGridEnabledAction;
import com.archimatetool.editor.diagram.actions.ToggleGridVisibleAction;
import com.archimatetool.editor.diagram.actions.ToggleSnapToAlignmentGuidesAction;
import com.archimatetool.editor.diagram.actions.ZoomNormalAction;
import com.archimatetool.editor.diagram.dnd.PaletteTemplateTransferDropTargetListener;
import com.archimatetool.editor.diagram.figures.ITextFigure;
import com.archimatetool.editor.diagram.figures.MarqueeSelectionFigure;
import com.archimatetool.editor.diagram.tools.FormatPainterInfo;
import com.archimatetool.editor.diagram.tools.FormatPainterToolEntry;
import com.archimatetool.editor.diagram.tools.MouseWheelHorizontalScrollHandler;
import com.archimatetool.editor.diagram.tools.PinchZoomGestureHandler;
import com.archimatetool.editor.model.DiagramModelUtils;
import com.archimatetool.editor.preferences.IPreferenceConstants;
import com.archimatetool.editor.ui.ArchiLabelProvider;
import com.archimatetool.editor.ui.ThemeUtils;
import com.archimatetool.editor.ui.findreplace.IFindReplaceProvider;
import com.archimatetool.editor.ui.services.ComponentSelectionManager;
import com.archimatetool.editor.ui.services.EditorManager;
import com.archimatetool.editor.ui.textrender.TextRenderer;
import com.archimatetool.editor.utils.PlatformUtils;
import com.archimatetool.model.IArchimateModel;
import com.archimatetool.model.IArchimatePackage;
import com.archimatetool.model.IDiagramModel;
import com.archimatetool.model.IDiagramModelComponent;
import com.archimatetool.model.util.LightweightAdapter;



/**
 * Abstract GEF Diagram Editor that checks for valid Editor Input.
 * If the Editor Input is of type NullDiagramEditorInput it shows a warning message.
 * This can happen when Eclipse tries to restore an Editor Part and the Diagram Model cannot be restored
 * because the model's file may have been deleted, renamed or moved on the file system.
 * 
 * @author Phillip Beauvoir
 */
public abstract class AbstractDiagramEditor extends GraphicalEditorWithFlyoutPalette
implements IDiagramModelEditor, IContextProvider, ITabbedPropertySheetPageContributor {

    /**
     * Custom ScalableFreeformRootEditPart
     */
    protected static class DiagramRootEditPart extends ScalableFreeformRootEditPart {
        @Override
        protected GridLayer createGridLayer() {
            HierarchicalGridLayer gridLayer = new HierarchicalGridLayer();
            // Increase grid alpha values as defaults are too light
            gridLayer.setMajorAlpha(50);
            gridLayer.setMinorAlpha(100);
            return gridLayer;
        }

        @Override
        public DragTracker getDragTracker(Request req) {
            // Use a CustomMarqueeRectangleFigure
            return new MarqueeDragTracker() {
                @Override
                protected IFigure createMarqueeRectangleFigure() {
                    return new MarqueeSelectionFigure();
                }
            };
        }
    }

    /*
     * Error handlers
     */
    private Composite fErrorComposite;
    private NullDiagramEditorInput fNullInput;
    
    /**
     * Graphics Model
     */
    protected IDiagramModel fDiagramModel;
    
    /**
     * Actions that need to be updated after CommandStack changed
     */
    private List<String> updateStackActions = new ArrayList<>();

    /**
     * @deprecated Use updateStackActions
     */
    protected List<UpdateAction> fUpdateCommandStackActions = new ArrayList<>();
    
    /**
     * Listen to User Preferences Changes
     */
    protected IPropertyChangeListener appPreferencesListener = this::applicationPreferencesChanged;
    
    /**
     * Listen to ecore changes for model/view name change
     */
    private LightweightAdapter eCoreAdapter = new LightweightAdapter(this::notifyChanged);
    
    /**
     * Find/Replace Provider
     */
    private DiagramEditorFindReplaceProvider fFindReplaceProvider;
    
    /**
     * Palette Root
     */
    protected AbstractPaletteRoot fPaletteRoot;
    
    /**
     * Context for key bindngs
     */
    private IContextActivation fContextActivation;
    
    /**
     * Application Preference changed
     * @param event
     */
    protected void applicationPreferencesChanged(PropertyChangeEvent event) {
        if(IPreferenceConstants.GRID_SIZE == event.getProperty()) {
            applyUserGridPreferences();
        }
        else if(IPreferenceConstants.GRID_VISIBLE == event.getProperty()) {
            applyUserGridPreferences();
        }
        else if(IPreferenceConstants.GRID_SNAP == event.getProperty()) {
            applyUserGridPreferences();
        }
        else if(IPreferenceConstants.GRID_SHOW_GUIDELINES == event.getProperty()) {
            applyUserGridPreferences();
        }
    }
    
    @Override
    public void init(IEditorSite site, IEditorInput input) throws PartInitException {
        if(input instanceof NullDiagramEditorInput nullEditorInput) {
            fNullInput = nullEditorInput;
            super.setSite(site);
            super.setInput(input); // Make sure to call super.setInput(input)
            setPartName(input.getName());
        }
        else {
            super.init(site, input);
            // Activate our context
            activateContext();
        }
    }
    
    @Override
    public void setInput(IEditorInput input) {
        super.setInput(input);
        
        // This first - set model
        fDiagramModel = ((DiagramEditorInput)input).getDiagramModel();
        
        // Listen to notifications from diagram model and main model for name changes to update part
        eCoreAdapter.add(fDiagramModel, fDiagramModel.getArchimateModel());
        
        // Edit Domain before init
        // Use CommandStack from Model
        DefaultEditDomain domain = new DefaultEditDomain(this) {
            private CommandStack stack;
            
            @Override
            public CommandStack getCommandStack() {
                if(stack == null) {
                    stack = (CommandStack)fDiagramModel.getAdapter(CommandStack.class);
                }
                return stack;
            }
        };
        
        setEditDomain(domain);
        
        // Part Name
        setPartName(input.getName());

        // Listen to App Prefs changes
        ArchiPlugin.getInstance().getPreferenceStore().addPropertyChangeListener(appPreferencesListener);
    }

    @Override
    public void createPartControl(Composite parent) {
        // Show error message
        if(fNullInput != null) {
            createErrorComposite(parent);
        }
        else {
            super.createPartControl(parent);
            doCreatePartControl(parent);
        }
    }
    
    /**
     * Create the Error composite messate
     * @param parent
     */
    protected void createErrorComposite(Composite parent) {
        fErrorComposite = new Composite(parent, SWT.NULL);
        fErrorComposite.setLayout(new GridLayout());
        fErrorComposite.setLayoutData(new GridData(GridData.FILL_BOTH));
        
        String errorMessage = Messages.AbstractDiagramEditor_0 + " "; //$NON-NLS-1$
        
        String fileName = fNullInput.getFileName();
        if(fileName != null) {
            if(!new File(fileName).exists()) {
                errorMessage += NLS.bind(Messages.AbstractDiagramEditor_1, fileName);
            }
            else {
                errorMessage += NLS.bind(Messages.AbstractDiagramEditor_3, fileName);
            }
        }

        CLabel imageLabel = new CLabel(fErrorComposite, SWT.NULL);
        imageLabel.setImage(Display.getDefault().getSystemImage(SWT.ICON_INFORMATION));
        imageLabel.setText(errorMessage);
    }
    
    @Override
    public IDiagramModel getModel() {
        return fDiagramModel;
    }
    
    /**
     * Do the createPartControl(Composite parent) method
     */
    protected abstract void doCreatePartControl(Composite parent);
    
    /**
     * Register a context menu
     */
    protected abstract void registerContextMenu(GraphicalViewer viewer);
    
    /**
     * Create the Root Edit Part
     */
    protected void createRootEditPart(GraphicalViewer viewer) {
        viewer.setRootEditPart(new DiagramRootEditPart());
    }
    
    @Override
    protected void configureGraphicalViewer() {
        super.configureGraphicalViewer();

        GraphicalViewer viewer = getGraphicalViewer();
        
        // Key handler
        viewer.setKeyHandler(new GraphicalViewerKeyHandler(viewer));
        
        // Context menu
        registerContextMenu(viewer);
        
        // Set the Root Edit Part *before* Actions as the Edit Part will create and register a new ZoomManager
        createRootEditPart(viewer);
        
        // Create Actions after Viewer created and after Root Edit Part set
        createActions(viewer);
        
        // Create a drop target listener for this palette viewer
        // this will enable model element creation by dragging a CombinatedTemplateCreationEntries 
        // from the palette into the editor
        viewer.addDropTargetListener((TransferDropTargetListener)new PaletteTemplateTransferDropTargetListener(this));
        
        // Set some Properties
        setProperties();
        
        // Listen to selections
        hookSelectionListener();

        // Zoom
        hookZoomListener();

        // Set CSS ID
        ThemeUtils.registerCssId(viewer.getControl(), "ArchiFigureCanvas"); //$NON-NLS-1$
        
        // Set background color in case CSS theming is disabled
        ThemeUtils.setBackgroundColorIfCssThemingDisabled(viewer.getControl(), IPreferenceConstants.VIEW_BACKGROUND_COLOR);
    }
    
    protected void hookSelectionListener() {
        getGraphicalViewer().addSelectionChangedListener(event -> {
            // Update status bar. In GEF the primary object is the last selected object.
            updateStatusBarWithSelection(event.getStructuredSelection().isEmpty() ? null : event.getStructuredSelection().toList().getLast());
        });
    }

    protected void hookZoomListener() {
        ZoomManager zoomManager = getAdapter(ZoomManager.class);
        if(zoomManager != null) {
            // Mouse Location Zoom
            zoomManager.setScrollPolicy(new MouseLocationZoomScrollPolicy(getGraphicalViewer().getControl()));
            
            // Trackpad Pinch to Zoom
            getGraphicalViewer().getControl().addGestureListener(new PinchZoomGestureHandler(zoomManager));
        }
    }

    @Override
    public void setFocus() {
        if(fNullInput != null) {
            fErrorComposite.setFocus();
        }
        else {
            super.setFocus();
            updateShellTitleBarWithFileName(); // Shell title
        }
    }
    
    /**
     * Update Status Bar with selected image and text
     * @param selected
     */
    protected void updateStatusBarWithSelection(Object selected) {
        IStatusLineManager status = getEditorSite().getActionBars().getStatusLineManager();
        
        if(selected instanceof EditPart editPart) {
            selected = editPart.getModel();
            Image image = ArchiLabelProvider.INSTANCE.getImage(selected);
            String text = ArchiLabelProvider.INSTANCE.getLabelNormalised(selected);
            status.setMessage(image, text);
        }
        else {
            status.setMessage(null, ""); //$NON-NLS-1$
        }
    }
    
    /**
     * Update Shell title bar with file name of current model
     */
    protected void updateShellTitleBarWithFileName() {
        String appname = ArchiPlugin.getInstance().getProductName();
        File file = getModel().getArchimateModel().getFile();
        
        if(file != null) {
            getEditorSite().getShell().setText(appname + " - " + file.getPath()); //$NON-NLS-1$
        }
        else {
            getEditorSite().getShell().setText(appname);
        }
    }
    
    @Override
    public GraphicalViewer getGraphicalViewer() {
        return super.getGraphicalViewer();
    }
    
    @Override
    protected DefaultEditDomain getEditDomain() {
        if(fNullInput != null) {
            return new DefaultEditDomain(this);
        }
        else {
            return super.getEditDomain();
        }
    }
    
    /**
     * Set Graphical Properties
     */
    protected void setProperties() {
        // Grid Preferences
        applyUserGridPreferences();

        // Ctrl + Scroll wheel Zooms
        getGraphicalViewer().setProperty(MouseWheelHandler.KeyGenerator.getKey(SWT.MOD1), MouseWheelZoomHandler.SINGLETON);

        // Shift + Scroll wheel horizontal scroll
        getGraphicalViewer().setProperty(MouseWheelHandler.KeyGenerator.getKey(SWT.MOD2), MouseWheelHorizontalScrollHandler.SINGLETON);
    }

    /**
     * Apply grid Prefs
     */
    protected void applyUserGridPreferences() {
        IPreferenceStore store = ArchiPlugin.getInstance().getPreferenceStore();
        
        // Grid Spacing
        int gridSize = store.getInt(IPreferenceConstants.GRID_SIZE);
        getGraphicalViewer().setProperty(SnapToGrid.PROPERTY_GRID_SPACING, new Dimension(gridSize, gridSize));
        
        // Grid Visible
        getGraphicalViewer().setProperty(SnapToGrid.PROPERTY_GRID_VISIBLE, store.getBoolean(IPreferenceConstants.GRID_VISIBLE));
        
        // Grid Enabled
        getGraphicalViewer().setProperty(SnapToGrid.PROPERTY_GRID_ENABLED, store.getBoolean(IPreferenceConstants.GRID_SNAP));

        // Snap to Guidelines
        getGraphicalViewer().setProperty(SnapToGeometry.PROPERTY_SNAP_ENABLED, store.getBoolean(IPreferenceConstants.GRID_SHOW_GUIDELINES));
    }

    /**
     * Create the PaletteViewerProvider.
     * Over-ride this so we can hook into the creation of the PaletteViewer.
     */
    @Override
    protected PaletteViewerProvider createPaletteViewerProvider() {
        // Ensure palette is showing or not
        boolean showPalette = ArchiPlugin.getInstance().getPreferenceStore().getBoolean(IPreferenceConstants.PALETTE_STATE);
        getPalettePreferences().setPaletteState(showPalette ? FlyoutPaletteComposite.STATE_PINNED_OPEN : FlyoutPaletteComposite.STATE_COLLAPSED);

        return new PaletteViewerProvider(getEditDomain()) {
            @Override
            protected void hookPaletteViewer(PaletteViewer viewer) {
                // Set custom PaletteColorProvider *before* setting PaletteViewer
                viewer.setColorProvider(CustomPaletteColorProvider.getInstance());
                
                // Set custom PaletteEditPartFactory *before* setting PaletteViewer
                viewer.setEditPartFactory(CustomPaletteEditPartFactory.getInstance());
                
                // Set PaletteViewer
                super.hookPaletteViewer(viewer);
                
                // Call this *after* super
                AbstractDiagramEditor.this.configurePaletteViewer(viewer);
            }
        };
    }
    
    /**
     * Configure the Palette Viewer
     */
    protected void configurePaletteViewer(final PaletteViewer viewer) {
        PaletteViewerPreferences prefs = viewer.getPaletteViewerPreferences();
        
        // First time use so set to icons layout
        IEclipsePreferences gefPrefs = InstanceScope.INSTANCE.getNode("org.eclipse.gef"); //$NON-NLS-1$
        if(!gefPrefs.getBoolean("com.archimatetool.paletteSet", false)) { //$NON-NLS-1$
            gefPrefs.putBoolean("com.archimatetool.paletteSet", true); //$NON-NLS-1$
            prefs.setLayoutSetting(PaletteViewerPreferences.LAYOUT_ICONS);
            prefs.setCurrentUseLargeIcons(false);
        }
        
        // Register as drag source to drag onto the canvas
        viewer.addDragSourceListener((TransferDragSourceListener)new TemplateTransferDragSourceListener(viewer));

        /*
         * Tool Changed
         */
        viewer.addPaletteListener(new PaletteListener() {
            @Override
            public void activeToolChanged(PaletteViewer palette, ToolEntry toolEntry) {
                CreationFactory factory = (CreationFactory)toolEntry.getToolProperty(CreationTool.PROPERTY_CREATION_FACTORY);
                if(factory != null) {
                    ComponentSelectionManager.INSTANCE.fireSelectionEvent(toolEntry, factory.getObjectType());
                }
            }
        });
        
        /*
         * Mouse Hover
         */
        viewer.getControl().addMouseTrackListener(new MouseTrackAdapter() {
            @Override
            public void mouseHover(MouseEvent e) {
                ToolEntry toolEntry = findToolEntryAt(viewer, new Point(e.x, e.y));
                if(toolEntry != null) {
                    CreationFactory factory = (CreationFactory)toolEntry.getToolProperty(CreationTool.PROPERTY_CREATION_FACTORY);
                    if(factory != null) {
                        ComponentSelectionManager.INSTANCE.fireSelectionEvent(toolEntry, factory.getObjectType());
                    }
                }
            }
        });
        
        viewer.getControl().addMouseListener(new MouseAdapter() {
            /*
             * If Shift key is pressed set Tool Entry to unload or not
             */
            @Override
            public void mouseDown(MouseEvent e) {
                ToolEntry toolEntry = findToolEntryAt(viewer, new Point(e.x, e.y));
                if(toolEntry instanceof CreationToolEntry) { // Don't apply to other tools like marquee selection
                    boolean shiftKey = (e.stateMask & SWT.SHIFT) != 0; 
                    toolEntry.setToolProperty(AbstractTool.PROPERTY_UNLOAD_WHEN_FINISHED, !shiftKey);
                }
            }
            
            /*
             * Double-click
             */
            @Override
            public void mouseDoubleClick(MouseEvent e) {
                // Format Painter reset
                ToolEntry toolEntry = findToolEntryAt(viewer, new Point(e.x, e.y));
                if(toolEntry instanceof FormatPainterToolEntry) {
                    FormatPainterInfo.INSTANCE.reset();
                }
                // Set Tool Entry sticky
                else if(toolEntry instanceof CreationToolEntry) { // Don't apply to other tools like marquee selection
                    toolEntry.setToolProperty(AbstractTool.PROPERTY_UNLOAD_WHEN_FINISHED, false);
                }
            }
        });
    }
    
    /**
     * Find a Tool Entry on the palette at point, or return null
     */
    private ToolEntry findToolEntryAt(PaletteViewer viewer, Point pt) {
        EditPart ep = viewer.findObjectAt(pt);
        if(ep != null && ep.getModel() instanceof ToolEntry toolEntry) {
            return toolEntry;
        }
        return null;
    }

    @Override
    public void stackChanged(CommandStackEvent event) {
        // Do this first
        setDirty(getCommandStack().isDirty());

        super.stackChanged(event);
        
        if(event.isPostChangeEvent()) {
            updateCommandStackActions();       // Update our stack actions
            refreshFiguresWithLabelFeature();  // Refresh Figures with Label Features
        }
    }
    
    /**
     * Update actions that need updating when the Command Stack changes.
     * 
     * When the "Lock" or "Unlock" action is performed in a Canvas, some other actions need to be enable/disabled.
     * When Undo/Redo is performed other actions need to be updated (text alignment and text position actions, for example).
     * 
     * We use our own method here rather than getStackActions().add() because of 
     * performance in case many editors that share the same Command Stack are open.
     * 
     * But Undo/Redo menu items must be updated on all actions in super.updateActions()
     * because all open editors need to reflect that. 
     */
    protected void updateCommandStackActions() {
        // If not the active editor, ignore changed.
        if(this.equals(getSite().getPage().getActiveEditor())) {
            ActionRegistry registry = getActionRegistry();
            for(String id : updateStackActions) {
                if(registry.getAction(id) instanceof UpdateAction action) {
                    action.update();
                }
            }
            
            // Remove this at some point
            for(UpdateAction action : getUpdateCommandStackActions()) {
                action.update();
            }
        }
    }
    
    /**
     * Returns the list of <em>IDs</em> of Actions that are dependent on the
     * CommmandStack's state. The associated Actions can be found in the action
     * registry. These actions should implement the {@link UpdateAction} interface
     * so that they can be updated in response to command stack changes.
     *
     * @return the list of stack-dependant action IDs
     */
    protected List<String> getUpdateStackActions() {
        return updateStackActions;
    }

    /**
     * @deprecated Use getUpdateStackActions()
     */
    protected List<UpdateAction> getUpdateCommandStackActions() {
        return fUpdateCommandStackActions;
    }
    
    /**
     * Refresh all figures with label features
     */
    protected void refreshFiguresWithLabelFeature() {
        for(Object editPart : getGraphicalViewer().getEditPartRegistry().values()) {
            if(editPart instanceof GraphicalEditPart graphicalEditPart) {
                // If it is a text figure and has a label render feature update text
                if(graphicalEditPart.getModel() instanceof IDiagramModelComponent dmc
                                        && TextRenderer.getDefault().hasFormatExpression(dmc)
                                        && graphicalEditPart.getFigure() instanceof ITextFigure figure) {
                    figure.setText();
                }
            }
        }
    }
    
    @Override
    public void doSave(IProgressMonitor monitor) {
        // Save happens in SaveAction class
    }

    @Override
    public void doSaveAs() {
    }

    @Override
    public boolean isSaveAsAllowed() {
        return false;
    }

    protected void setDirty(boolean dirty) {
        firePropertyChange(IEditorPart.PROP_DIRTY);
    }

    @Override
    public boolean isSaveOnCloseNeeded() {
        return false;
    }
    
    /**
     * Add some extra Actions - *after* the graphical viewer has been created
     */
    protected void createActions(GraphicalViewer viewer) {
        ActionRegistry registry = getActionRegistry();
        IAction action;
        
        // Zoom Manager tweaking
        ZoomManager zoomManager = getAdapter(ZoomManager.class);
        double[] zoomLevels = { .25, .5, .75, 1, 1.5, 2, 3, 4, 6, 8 };
        zoomManager.setZoomLevels(zoomLevels);
        List<String> zoomContributionLevels = new ArrayList<String>();
        zoomContributionLevels.add(ZoomManager.FIT_ALL);
        zoomContributionLevels.add(ZoomManager.FIT_WIDTH);
        zoomContributionLevels.add(ZoomManager.FIT_HEIGHT);
        zoomManager.setZoomLevelContributions(zoomContributionLevels);
        
        // Zoom Actions
        IAction zoomIn = new ZoomInAction(zoomManager);
        IAction zoomOut = new ZoomOutAction(zoomManager);
        IAction zoomNormal = new ZoomNormalAction(zoomManager);
        registry.registerAction(zoomIn);
        registry.registerAction(zoomOut);
        registry.registerAction(zoomNormal);
        
        // Add these zoom actions to the key binding service
        IHandlerService service = getEditorSite().getService(IHandlerService.class);
        service.activateHandler(zoomIn.getActionDefinitionId(), new ActionHandler(zoomIn));
        service.activateHandler(zoomOut.getActionDefinitionId(), new ActionHandler(zoomOut));
        service.activateHandler(zoomNormal.getActionDefinitionId(), new ActionHandler(zoomNormal));
     
        // Add our own Select All Action so we can select connections as well
        action = new SelectAllAction(this);
        registry.registerAction(action);
        
        // Add our own Print Action
        action = new PrintDiagramAction(this);
        registry.registerAction(action);
        
        // Direct Edit Rename
        action = new DirectEditAction(this);
        action.setId(ActionFactory.RENAME.getId());
        action.setActionDefinitionId(ActionFactory.RENAME.getCommandId());
        action.setText(Messages.AbstractDiagramEditor_4); // Externalise this one
        action.setToolTipText(Messages.AbstractDiagramEditor_13);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());
        
        // Change the Delete Action label and add action definition id
        action = registry.getAction(ActionFactory.DELETE.getId());
        action.setText(Messages.AbstractDiagramEditor_2);
        action.setToolTipText(action.getText());
        action.setActionDefinitionId(ActionFactory.DELETE.getCommandId());
        getUpdateStackActions().add(action.getId());
        
        // Undo action has action definition id
        action = registry.getAction(ActionFactory.UNDO.getId());
        action.setActionDefinitionId(ActionFactory.UNDO.getCommandId());
        
        // Redo action has action definition id
        action = registry.getAction(ActionFactory.REDO.getId());
        action.setActionDefinitionId(ActionFactory.REDO.getCommandId());

        // Delete Container
        action = new DeleteContainerAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());
        
        // Delete connection bendpoints
        action = new DeleteBendpointsAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());
        
        // Paste
        PasteAction pasteAction = new PasteAction(this, viewer);
        registry.registerAction(pasteAction);
        getSelectionActions().add(pasteAction.getId());
        
        // Paste Special
        PasteSpecialAction pasteSpecialAction = new PasteSpecialAction(this, viewer);
        registry.registerAction(pasteSpecialAction);
        getSelectionActions().add(pasteSpecialAction.getId());

        // Cut
        action = new CutAction(this, pasteAction);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());
        
        // Copy
        action = new CopyAction(this, pasteAction);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());
        
        // Use Grid Action
        action = new ToggleGridEnabledAction();
        registry.registerAction(action);
        
        // Show Grid Action
        action = new ToggleGridVisibleAction();
        registry.registerAction(action);
        
        // Snap to Alignment Guides
        action = new ToggleSnapToAlignmentGuidesAction();
        registry.registerAction(action);
        
        action = new MatchWidthAction(this);
        action.setText(Messages.AbstractDiagramEditor_5); // Externalise string as it's internal to GEF
        action.setToolTipText(Messages.AbstractDiagramEditor_14);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());
        
        action = new MatchHeightAction(this);
        registry.registerAction(action);
        action.setText(Messages.AbstractDiagramEditor_6); // Externalise string as it's internal to GEF
        action.setToolTipText(Messages.AbstractDiagramEditor_15);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());

        action = new MatchSizeAction(this);
        registry.registerAction(action);
        action.setText(Messages.AbstractDiagramEditor_22); // Externalise string as it's internal to GEF
        action.setToolTipText(Messages.AbstractDiagramEditor_23);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());

        action = new AlignmentAction((IWorkbenchPart)this, PositionConstants.LEFT);
        action.setText(Messages.AbstractDiagramEditor_7); // Externalise string as it's internal to GEF
        action.setToolTipText(Messages.AbstractDiagramEditor_16);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());

        action = new AlignmentAction((IWorkbenchPart)this, PositionConstants.RIGHT);
        action.setText(Messages.AbstractDiagramEditor_8); // Externalise string as it's internal to GEF
        action.setToolTipText(Messages.AbstractDiagramEditor_17);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());

        action = new AlignmentAction((IWorkbenchPart)this, PositionConstants.TOP);
        action.setText(Messages.AbstractDiagramEditor_9); // Externalise string as it's internal to GEF
        action.setToolTipText(Messages.AbstractDiagramEditor_18);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());

        action = new AlignmentAction((IWorkbenchPart)this, PositionConstants.BOTTOM);
        action.setText(Messages.AbstractDiagramEditor_10); // Externalise string as it's internal to GEF
        action.setToolTipText(Messages.AbstractDiagramEditor_19);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());

        action = new AlignmentAction((IWorkbenchPart)this, PositionConstants.CENTER);
        action.setText(Messages.AbstractDiagramEditor_11); // Externalise string as it's internal to GEF
        action.setToolTipText(Messages.AbstractDiagramEditor_20);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());

        action = new AlignmentAction((IWorkbenchPart)this, PositionConstants.MIDDLE);
        action.setText(Messages.AbstractDiagramEditor_12); // Externalise string as it's internal to GEF
        action.setToolTipText(Messages.AbstractDiagramEditor_21);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());
        
        // Default Size
        action = new DefaultEditPartSizeAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());
        
        // Reset Aspect Ratio
        action = new ResetAspectRatioAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());
        
        // Properties
        action = new PropertiesAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        
        // Fill Colour
        action = new FillColorAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());
        
        // Line Width
        action = new LineWidthAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());
        
        // Connection Line Color
        action = new LineColorAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());

        // Font
        action = new FontAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());

        // Font Colour
        action = new FontColorAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());
        
        // Fill Opacity
        action = new OpacityAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());

        // Outline Opacity
        action = new OutlineOpacityAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());

        // Export As Image
        action = new ExportAsImageAction(this);
        registry.registerAction(action);
        
        // Export As Image to Clipboard
        action = new ExportAsImageToClipboardAction(this);
        registry.registerAction(action);
        
        // Connection Router types
        action = new ConnectionRouterAction.BendPointConnectionRouterAction(this);
        registry.registerAction(action);
        action = new ConnectionRouterAction.ManhattanConnectionRouterAction(this);
        registry.registerAction(action);
        
        // Object Position Actions
        for(ObjectPositionAction a : ObjectPositionAction.createActions(this)) {
            registry.registerAction(a);
            getSelectionActions().add(a.getId());
            getUpdateStackActions().add(a.getId());
        }
        
        // Text Alignment Actions
        for(TextAlignmentAction a : TextAlignmentAction.createActions(this)) {
            registry.registerAction(a);
            getSelectionActions().add(a.getId());
            getUpdateStackActions().add(a.getId());
        }
        
        // Text Position Actions
        for(TextPositionAction a : TextPositionAction.createActions(this)) {
            registry.registerAction(a);
            getSelectionActions().add(a.getId());
            getUpdateStackActions().add(a.getId());
        }
        
        // Lock Object
        action = new LockObjectAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());
        
        // Border Color
        action = new BorderColorAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        getUpdateStackActions().add(action.getId());

        // Full Screen
        if(!PlatformUtils.isMac()) {
            action = new FullScreenAction(this);
            registry.registerAction(action);
        }
        
        // Select Element in Tree
        action = new SelectElementInTreeAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        
        // Select Same Object
        action = new SelectSameObjectTypeAction(this);
        registry.registerAction(action);
        getSelectionActions().add(action.getId());
        
        // Find/Replace
        action = new FindReplaceAction(getEditorSite().getWorkbenchWindow());
        registry.registerAction(action);
    }
    
    /**
     * Disable all actions
     * We need to do this when closing the Editor
     */
    protected void disableActions() {
        Iterator<?> actions = getActionRegistry().getActions();
        while(actions.hasNext()) {
            IAction action = (IAction)actions.next();
            action.setEnabled(false);
        }
    }
    
    /**
     * Activate the context for key bindings for this site
     */
    public IContextActivation activateContext() {
        if(fContextActivation == null) {
            fContextActivation = getSite().getService(IContextService.class).activateContext("com.archimatetool.editor.diagram.context"); //$NON-NLS-1$
        }
        return fContextActivation;
    }
    
    /**
     * De-activate the context for key bindings for this site
     */
    public void deactivateContext() {
        if(fContextActivation != null) {
            fContextActivation.getContextService().deactivateContext(fContextActivation);
            fContextActivation = null;
        }
    }
    
    @Override
    public void selectObjects(Object[] objects) {
        // Safety check in case this is called via Display#asyncExec()
        if(getGraphicalViewer() == null || getGraphicalViewer().getControl() == null || getModel() == null) {
            return;
        }
        
        Set<Object> selection = new HashSet<>();
        
        for(Object object : objects) {
            // Diagram Model so replace with diagram reference objects
            if(object instanceof IDiagramModel dm) {
                for(IDiagramModelComponent dmc : DiagramModelUtils.findDiagramModelReferences(getModel(), dm)) {
                    selection.add(dmc);
                }
            }
            // Else add it
            else {
                selection.add(object);
            }
        }
        
        List<EditPart> editParts = new ArrayList<EditPart>();
        
        for(Object object : selection) {
            EditPart editPart = getGraphicalViewer().getEditPartRegistry().get(object);
            if(editPart != null && editPart.isSelectable() && !editParts.contains(editPart)) {
                editParts.add(editPart);
            }
        }
        
        if(!editParts.isEmpty()) {
            getGraphicalViewer().setSelection(new StructuredSelection(editParts));
            getGraphicalViewer().reveal(editParts.get(0));
        }
        else {
            getGraphicalViewer().setSelection(StructuredSelection.EMPTY);
        }
    }

    @Override
    public String getContributorId() {
        return ArchiPlugin.PLUGIN_ID;
    }

    @Override
    public <T> T getAdapter(Class<T> adapter) {
        /*
         * Return the Zoom Manager
         */
        if(adapter == ZoomManager.class && getGraphicalViewer() != null) {
            return adapter.cast(getGraphicalViewer().getProperty(ZoomManager.class.toString()));
        }

        /*
         * Return the Outline Page
         */
        if(adapter == IContentOutlinePage.class && getGraphicalViewer() != null
                                                && getGraphicalViewer().getRootEditPart() instanceof ScalableFreeformRootEditPart editPart) {
            return adapter.cast(new OverviewOutlinePage(editPart));
        }
        
        /*
         * Return the Property Sheet Page
         */
        if(adapter == IPropertySheetPage.class) {
            return adapter.cast(new TabbedPropertySheetPage(this));
        }

        /*
         * Return the Archimate Model
         * DO NOT REMOVE! SaveAction requires this
         */
        if(adapter == IArchimateModel.class && getModel() != null) {
            return adapter.cast(getModel().getArchimateModel());
        }
        
        /*
         * Return the Diagram Model
         */
        if(adapter == IDiagramModel.class) {
            return adapter.cast(getModel());
        }

        // Find/Replace Provider
        if(adapter == IFindReplaceProvider.class) {
            if(fFindReplaceProvider == null && getGraphicalViewer() != null) {
                fFindReplaceProvider = new DiagramEditorFindReplaceProvider(getGraphicalViewer());
            }
            return adapter.cast(fFindReplaceProvider);
        }
        
        return super.getAdapter(adapter);
    }
    
    /**
     * The eCore Model changed
     * @param msg
     */
    protected void notifyChanged(Notification msg) {
        // Archimate Model or Diagram Model name changed
        if(msg.getFeature() == IArchimatePackage.Literals.NAMEABLE__NAME) {
            setPartName(getEditorInput().getName());
        }
    }
    
    @Override
    public void dispose() {
        super.dispose();
        
        // Remove Preference listener
        ArchiPlugin.getInstance().getPreferenceStore().removePropertyChangeListener(appPreferencesListener);
        
        // Remove eCore adapter listener objects
        eCoreAdapter.remove(getModel(), getModel() != null ? getModel().getArchimateModel() : null);
        
        // Update shell text
        getSite().getShell().setText(ArchiPlugin.getInstance().getProductName());
        
        // Disable Actions
        disableActions();
        
        // Release the reference to the IDiagramModel in the DiagramEditorInput because it is not released by the system
        // And can't be garbage collected
        if(getEditorInput() instanceof DiagramEditorInput input) {
            int openEditors = EditorManager.getDiagramEditorReferences(fDiagramModel).length;
            if(openEditors == 0) { // There may be more than one instance open (split editor) sharing the same DiagramEditorInput
                input.dispose();
            }
        }

        if(fPaletteRoot != null) {
            fPaletteRoot.dispose();
        }
        
        // Can now be garbage collected
        fDiagramModel = null;

        fContextActivation = null;
        fFindReplaceProvider = null;
    }
}
