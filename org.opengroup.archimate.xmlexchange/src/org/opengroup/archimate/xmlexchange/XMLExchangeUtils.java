/**
 * This program and the accompanying materials
 * are made available under the terms of the License
 * which accompanies this distribution in the file LICENSE.txt
 */
package org.opengroup.archimate.xmlexchange;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Iterator;

import javax.xml.XMLConstants;
import javax.xml.transform.Source;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

import org.eclipse.draw2d.geometry.Point;
import org.eclipse.emf.ecore.EObject;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import com.archimatetool.editor.model.DiagramModelUtils;
import com.archimatetool.model.IBounds;
import com.archimatetool.model.IDiagramModel;
import com.archimatetool.model.IDiagramModelConnection;
import com.archimatetool.model.IDiagramModelObject;


/**
 * Utils for XML Exchange
 * 
 * @author Phillip Beauvoir
 */
@SuppressWarnings("nls")
public final class XMLExchangeUtils {
    
    /**
     * Validate an XML file
     * @param xmlFile the XML file
     */
    public static void validateXML(File xmlFile) throws SAXException, IOException {
        URL xmlUrl = XMLExchangePlugin.getInstance().getXSDEntry(XMLExchangePlugin.XML_XSD);
        URL dcUrl = XMLExchangePlugin.getInstance().getXSDEntry(XMLExchangePlugin.DUBLINCORE_XSD);
        URL diagramUrl = XMLExchangePlugin.getInstance().getXSDEntry(XMLExchangePlugin.ARCHIMATE3_DIAGRAM_XSD);
        
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);

        // Ensure that only local xsds are used with these protocols (we use "bundleentry:")
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "bundleentry,file");

        // The order of these is important
        Schema schema = factory.newSchema(new Source[] {
                new StreamSource(xmlUrl.toExternalForm()),
                new StreamSource(dcUrl.toExternalForm()),
                new StreamSource(diagramUrl.toExternalForm())
        });

        Validator validator = schema.newValidator();

        // Don't allow DTD loading in case of XSS exploits
        validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

        // Use an error handler so validation resumes after catching the error
        validator.setErrorHandler(new DefaultHandler() {
            @Override
            public void error(SAXParseException exception) throws SAXException {
                // Ignore error where an XSD declaration is one that we do not have locally (e.g., third-party metadata)
                if(exception.getMessage() == null || !exception.getMessage().startsWith("cvc-complex-type.2.4.c")) {
                    throw exception;
                }
            }
        });

        validator.validate(new StreamSource(xmlFile));
    }

    /**
     * Calculate the overall negative offset for a diagram.
     * The exchange format diagram starts at origin 0,0 with no negative coordinates allowed.
     * Archi diagram nodes can have negative coordinates, so this is the offset to apply to nodes and bendpoints.
     * @param dm The diagram model
     * @return The Point offset
     */
    public static final Point getNegativeOffsetForDiagram(IDiagramModel dm) {
        Point extremePoint = new Point();
        
        for(IDiagramModelObject dmo : dm.getChildren()) {
            // Node bounds
            IBounds bounds = dmo.getBounds().getCopy();
            
            extremePoint.x = Math.min(bounds.getX(), extremePoint.x);
            extremePoint.y = Math.min(bounds.getY(), extremePoint.y);
            
            // Bendpoint bounds
            for(Iterator<EObject> iter = dmo.eAllContents(); iter.hasNext();) {
                EObject eObject = iter.next();
                // Connection
                if(eObject instanceof IDiagramModelConnection connection) {
                    for(Point pt : DiagramModelUtils.getAbsoluteBendpointPositions(connection)) {
                        extremePoint.x = Math.min(extremePoint.x, pt.x);
                        extremePoint.y = Math.min(extremePoint.y, pt.y);
                    }
                }
            }
        }
        
        return extremePoint;
    }
}
