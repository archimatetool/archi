/**
 * This program and the accompanying materials
 * are made available under the terms of the License
 * which accompanies this distribution in the file LICENSE.txt
 */
package com.archimatetool.editor.ui.dialog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map.Entry;

import org.eclipse.emf.ecore.EClass;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.layout.GridDataFactory;
import org.eclipse.jface.viewers.BaseLabelProvider;
import org.eclipse.jface.viewers.CellLabelProvider;
import org.eclipse.jface.viewers.IStructuredContentProvider;
import org.eclipse.jface.viewers.ITableLabelProvider;
import org.eclipse.jface.viewers.ViewerCell;
import org.eclipse.nebula.jface.gridviewer.GridTableViewer;
import org.eclipse.nebula.widgets.grid.ColumnSelector;
import org.eclipse.nebula.widgets.grid.Grid;
import org.eclipse.nebula.widgets.grid.GridColumn;
import org.eclipse.nebula.widgets.grid.internal.DefaultTopLeftRenderer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Group;
import org.eclipse.swt.widgets.Label;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.ui.PlatformUI;

import com.archimatetool.editor.ArchiPlugin;
import com.archimatetool.editor.ui.ArchiLabelProvider;
import com.archimatetool.editor.ui.IArchiImages;
import com.archimatetool.editor.ui.components.ExtendedTitleAreaDialog;
import com.archimatetool.model.IArchimatePackage;
import com.archimatetool.model.util.ArchimateModelUtils;
import com.archimatetool.model.util.RelationshipsMatrix;



/**
 * Relationships matrix Dialog
 * 
 * @author Phillip Beauvoir
 */
public class RelationshipsMatrixDialog extends ExtendedTitleAreaDialog {
    
    private static String HELP_ID = "com.archimatetool.help.RelationshipsMatrixDialog"; //$NON-NLS-1$
    
    private List<EClass> allClasses;
    
    public RelationshipsMatrixDialog(Shell parentShell) {
        super(parentShell, "RelationshipsMatrixDialog"); //$NON-NLS-1$
        setTitleImage(IArchiImages.ImageFactory.getImage(IArchiImages.ECLIPSE_IMAGE_NEW_WIZARD));
        setShellStyle(getShellStyle() | SWT.RESIZE);
    }

    @Override
    protected void configureShell(Shell shell) {
        super.configureShell(shell);
        shell.setText(Messages.RelationshipsMatrixDialog_0);
    }
    
    private Grid grid;
    
    // If true, rows are "from" columns are "to", else columns are "from" rows are "to"
    private static final String PREFS_KEY = "RelationshipsMatrixDialog_RowFrom"; //$NON-NLS-1$
    private boolean isRowFrom;
    
    @Override
    protected Control createDialogArea(Composite parent) {
        // Help
        PlatformUI.getWorkbench().getHelpSystem().setHelp(parent, HELP_ID);

        setTitle(Messages.RelationshipsMatrixDialog_0);
        setMessage(Messages.RelationshipsMatrixDialog_1);
        
        Composite composite = (Composite)super.createDialogArea(parent);

        Composite client = new Composite(composite, SWT.NULL);
        client.setLayout(new GridLayout(2, false));
        GridDataFactory.create(GridData.FILL_BOTH).applyTo(client);
        
        GridTableViewer viewer = new GridTableViewer(client);
        GridDataFactory.create(GridData.FILL_BOTH).applyTo(viewer.getGrid());
        
        grid = viewer.getGrid();
        grid.setHeaderVisible(true);
        grid.setRowHeaderVisible(true);
        grid.setRowsResizeable(true);
        grid.setCellSelectionEnabled(true);
        
        // From To in top left cell
        grid.setTopLeftRenderer(new DefaultTopLeftRenderer() {
            @Override
            public void paint(GC gc, Object value) {
                super.paint(gc, value);
                gc.setForeground(getDisplay().getSystemColor(SWT.COLOR_WIDGET_FOREGROUND));
                
                int startX = getBounds().x;
                int startY = getBounds().y;
                int cellWidth = getBounds().width;
                int cellHeight = getBounds().height;
                
                String rowLabel = isRowFrom ? "From \u2193" : "To \u2193"; //$NON-NLS-1$ //$NON-NLS-2$
                String colLabel = isRowFrom ? "To \u2192" : "From \u2192";   //$NON-NLS-1$ //$NON-NLS-2$
                
                // Calculate dimensions so labels sit neatly in corners
                Point rowExtent = gc.stringExtent(rowLabel);
                Point colExtent = gc.stringExtent(colLabel);
                
                // Bottom-Left calculation for Row header hint:
                int rowX = startX + 6;
                int rowY = startY + cellHeight - rowExtent.y - 3;
                gc.drawString(rowLabel, rowX, rowY, true);

                // Top-Right calculation for Column header hint:
                int colX = startX + cellWidth - colExtent.x - 6; 
                int colY = startY + 1;
                gc.drawString(colLabel, colX, colY, true);
            }
        });
        
        Composite comp = new Composite(client, SWT.NONE);
        comp.setLayout(new GridLayout());
        GridDataFactory.create(SWT.NONE).align(SWT.LEFT, SWT.TOP).applyTo(comp);
        
        // Relationships letter keys
        Label label = new Label(comp, SWT.NONE);
        
        StringBuilder sb = new StringBuilder();
        for(Entry<Character, EClass> entry : RelationshipsMatrix.INSTANCE.getRelationsKeyMap().entrySet()) {
            sb.append(entry.getKey());
            sb.append(": "); //$NON-NLS-1$
            sb.append(ArchiLabelProvider.INSTANCE.getDefaultName(entry.getValue()));
            sb.append('\n');
        }
        
        label.setText(sb.toString());
        
        // Axis buttons
        Group group = new Group(comp, SWT.NONE);
        group.setText("Axis"); //$NON-NLS-1$
        group.setLayout(new GridLayout());
        group.setLayoutData(new GridData(GridData.FILL_HORIZONTAL));
        
        // Preference
        ArchiPlugin.getInstance().getPreferenceStore().setDefault(PREFS_KEY, true);
        isRowFrom = ArchiPlugin.getInstance().getPreferenceStore().getBoolean(PREFS_KEY);

        Button rowAsFromButton = new Button(group, SWT.RADIO);
        rowAsFromButton.setText("From \u2193 To \u2192"); //$NON-NLS-1$
        rowAsFromButton.setSelection(isRowFrom);

        Button colAsFromButton = new Button(group, SWT.RADIO);
        colAsFromButton.setText("To \u2193 From \u2192"); //$NON-NLS-1$
        colAsFromButton.setSelection(!isRowFrom);
        
        Listener axisListener = event -> {
            Button selected = (Button)event.widget;
            if(selected.getSelection()) {
                isRowFrom = (selected == rowAsFromButton);
                viewer.refresh();
                packColumns();
                ArchiPlugin.getInstance().getPreferenceStore().setValue(PREFS_KEY, isRowFrom);
            }
        };
        
        rowAsFromButton.addListener(SWT.Selection, axisListener);
        colAsFromButton.addListener(SWT.Selection, axisListener);
        
        // Row header label provider
        viewer.setRowHeaderLabelProvider(new CellLabelProvider() {
            @Override
            public void update(ViewerCell cell) {
                if(cell.getElement() == IArchimatePackage.eINSTANCE.getArchimateRelationship()) {
                    cell.setText(Messages.RelationshipsMatrixDialog_3);
                    cell.setImage(ArchiLabelProvider.INSTANCE.getImage(IArchimatePackage.eINSTANCE.getAssociationRelationship()));
                }
                else {
                    cell.setText(ArchiLabelProvider.INSTANCE.getDefaultName((EClass)cell.getElement()));
                    cell.setImage(ArchiLabelProvider.INSTANCE.getImage(cell.getElement()));
                }
            }
        });
        
        // Add columns
        for(EClass eClass : getData()) {
            GridColumn column = new GridColumn(grid, SWT.LEFT);
            
            // Centre vertically
            column.getCellRenderer().setVerticalAlignment(SWT.CENTER);
            
            // Column header
            if(eClass == IArchimatePackage.eINSTANCE.getArchimateRelationship()) {
                column.setText(Messages.RelationshipsMatrixDialog_3);
                column.setImage(ArchiLabelProvider.INSTANCE.getImage(IArchimatePackage.eINSTANCE.getAssociationRelationship()));
            }
            else {
                column.setText(ArchiLabelProvider.INSTANCE.getDefaultName(eClass));
                column.setImage(ArchiLabelProvider.INSTANCE.getImage(eClass));
            }
        }
        
        // ColumnSelector to handle selecting columns when clicking on header
        ColumnSelector.install(grid);
        
        // Column label provider
        viewer.setLabelProvider(new MatrixLabelProvider());
        
        // Content Provider
        viewer.setContentProvider(new IStructuredContentProvider() {
            @Override
            public Object[] getElements(Object inputElement) {
                return getData().toArray();
            }
        });
        
        viewer.setInput(getData());
        
        return composite;
    }
    
    @Override
    public void create() {
        super.create();
        
        // Pack columns here not in createDialogArea
        packColumns();
    }
    
    private void packColumns() {
        for(GridColumn column : grid.getColumns()) {
            column.pack();
            //column.setWidth(column.getWidth() + 3); // Add some padding
        }
    }
    
    private List<EClass> getData() {
        if(allClasses == null) {
            allClasses = new ArrayList<>();
            Collections.addAll(allClasses, ArchimateModelUtils.getAllArchimateClasses());
            Collections.addAll(allClasses, ArchimateModelUtils.getConnectorClasses());
            allClasses.add(IArchimatePackage.eINSTANCE.getArchimateRelationship());
        }
        
        return allClasses;
    }
    
    private class MatrixLabelProvider extends BaseLabelProvider implements ITableLabelProvider {
        @Override
        public Image getColumnImage(Object element, int columnIndex) {
            return null;
        }

        @Override
        public String getColumnText(Object element, int columnIndex) {
            EClass fromClass = isRowFrom ? (EClass)element : getData().get(columnIndex);
            EClass toClass = isRowFrom ? getData().get(columnIndex) : (EClass)element;
            return RelationshipsMatrix.INSTANCE.getRelationKeys(fromClass, toClass);
        }
    }
    
    @Override
    protected Point getDefaultDialogSize() {
        return new Point(1000, 700);
    }
    
    @Override
    protected void createButtonsForButtonBar(Composite parent) {
        // create OK button
        createButton(parent, IDialogConstants.OK_ID, Messages.RelationshipsMatrixDialog_2, true);
    }
}
