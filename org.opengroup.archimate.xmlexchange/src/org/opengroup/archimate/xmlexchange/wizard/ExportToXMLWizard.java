/**
 * This program and the accompanying materials
 * are made available under the terms of the License
 * which accompanies this distribution in the file LICENSE.txt
 */
package org.opengroup.archimate.xmlexchange.wizard;

import java.io.File;
import java.util.Map;

import org.eclipse.jface.wizard.Wizard;



/**
 * Export to XML Wizard
 * 
 * @author Phillip Beauvoir
 */
public class ExportToXMLWizard extends Wizard {
    
    private ExportToXMLPage page;
    private ExportToXMLPageMetadata pageMetadata;
    
    private File file;
    private Map<String, String> metadata;
    private boolean doSaveOrganisation;
    private boolean doIncludeXSD;
    private String languageCode;
    private boolean doValidateAfterExport;
    
    public ExportToXMLWizard(String modelName) {
        setWindowTitle(Messages.ExportToXMLWizard_0);
        page = new ExportToXMLPage(modelName);
        pageMetadata = new ExportToXMLPageMetadata();
    }
    
    @Override
    public void addPages() {
        addPage(page);
        addPage(pageMetadata);
    }
    
    public File getFile() {
        return file;
    }
    
    public Map<String, String> getMetadata() {
        return metadata;
    }
    
    public boolean doSaveOrganisation() {
        return doSaveOrganisation;
    }

    public boolean doIncludeXSD() {
        return doIncludeXSD;
    }

    public boolean doValidateAfterExport() {
        return doValidateAfterExport;
    }
    
    public String getLanguageCode() {
        return languageCode;
    }
    
    @Override
    public boolean performFinish() {
        file = new File(page.getFileName());
        metadata = pageMetadata.getMetadata();
        doSaveOrganisation = page.doSaveOrganisation();
        doIncludeXSD = page.doIncludeXSD();
        doValidateAfterExport = page.doValidateAfterExport();
        languageCode = page.getLanguageCode();
        
        page.storePreferences();
        pageMetadata.storePreferences();
        
        return true;
    }
}
