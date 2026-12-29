package org.opengroup.archimate.xmlexchange;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import org.eclipse.ui.plugin.AbstractUIPlugin;


/**
 * Activitor
 * 
 * @author Phillip Beauvoir
 */
@SuppressWarnings("nls")
public class XMLExchangePlugin extends AbstractUIPlugin {

    public static final String PLUGIN_ID = "org.opengroup.archimate.xmlexchange";
    
    public static final String XSD_FOLDER = "xsd/";
    public static final String ARCHIMATE3_DIAGRAM_XSD = "archimate3_Diagram.xsd";
    public static final String ARCHIMATE3_MODEL_XSD = "archimate3_Model.xsd";
    public static final String ARCHIMATE3_VIEW_XSD = "archimate3_View.xsd";
    public static final String DUBLINCORE_XSD = "dc.xsd";
    public static final String XML_XSD = "xml.xsd";

    // The shared instance
    private static XMLExchangePlugin instance;

    /**
     * @return the shared instance
     */
    public static XMLExchangePlugin getInstance() {
        return instance;
    }

    public XMLExchangePlugin() {
        instance = this;
    }
    
    public void copyXSDFile(String xsdFile, File outputFile) throws IOException {
        String path = XSD_FOLDER + xsdFile;
        
        try(InputStream in = getBundleInputStream(path)) {
            Path target = outputFile.toPath();
            if(target.getParent() != null) {
                Files.createDirectories(target.getParent());
            }
            
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
    
    public URL getXSDEntry(String xsdFile) throws FileNotFoundException {
        return getEntry(XSD_FOLDER + xsdFile);
    }
    
    public URL getEntry(String fileName) throws FileNotFoundException {
        URL url = getBundle().getEntry(fileName);
        if(url == null) {
            throw new FileNotFoundException("Bundle entry not found: " + fileName);
        }
        return url;
    }

    public InputStream getBundleInputStream(String fileName) throws IOException {
        URL url = getEntry(fileName);
        return url.openStream();
    }
}
