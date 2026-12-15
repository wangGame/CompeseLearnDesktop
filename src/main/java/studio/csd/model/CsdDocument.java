package studio.csd.model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Element;
import org.xml.sax.SAXException;

public record CsdDocument(Path path, SceneNode root) {
    public static CsdDocument open(Path path) throws IOException {
        var factory = DocumentBuilderFactory.newDefaultInstance();
        try {
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");

            try (var input = Files.newInputStream(path)) {
                var xml = factory.newDocumentBuilder().parse(input);
                var gameFile = xml.getDocumentElement();
                var content = child(child(gameFile, "Content"), "Content");
                var objectData = child(content, "ObjectData");
                if (!"GameFile".equals(gameFile.getTagName()) || objectData == null) {
                    throw new IOException("Expected GameFile/Content/Content/ObjectData.");
                }
                return new CsdDocument(path.toAbsolutePath().normalize(), readNode(objectData));
            }
        } catch (ParserConfigurationException | SAXException error) {
            throw new IOException("Could not parse the CSD XML.", error);
        }
    }

    private static SceneNode readNode(Element element) throws IOException {
        var children = new ArrayList<SceneNode>();
        var childContainer = child(element, "Children");
        if (childContainer != null) {
            for (var item = childContainer.getFirstChild(); item != null; item = item.getNextSibling()) {
                if (item instanceof Element nested && "AbstractNodeData".equals(nested.getTagName())) {
                    children.add(readNode(nested));
                }
            }
        }

        var position = child(element, "Position");
        var size = child(element, "Size");
        var anchor = child(element, "AnchorPoint");
        return new SceneNode(
            element.getAttribute("Name"),
            element.getAttribute("ctype"),
            number(position, "X"),
            number(position, "Y"),
            number(size, "X"),
            number(size, "Y"),
            number(anchor, "ScaleX"),
            number(anchor, "ScaleY"),
            children
        );
    }

    private static Element child(Element parent, String name) {
        if (parent == null) {
            return null;
        }
        for (var item = parent.getFirstChild(); item != null; item = item.getNextSibling()) {
            if (item instanceof Element element && name.equals(element.getTagName())) {
                return element;
            }
        }
        return null;
    }

    private static double number(Element element, String attribute) throws IOException {
        if (element == null || !element.hasAttribute(attribute)) {
            return 0;
        }
        String value = element.getAttribute(attribute);
        try {
            double result = Double.parseDouble(value);
            if (Double.isFinite(result)) {
                return result;
            }
        } catch (NumberFormatException ignored) {
            // Report the offending CSD attribute below.
        }
        throw new IOException("Invalid " + element.getTagName() + "." + attribute + ": " + value);
    }

    public record SceneNode(
        String name,
        String type,
        double x,
        double y,
        double width,
        double height,
        double anchorX,
        double anchorY,
        List<SceneNode> children
    ) {
        public SceneNode {
            children = List.copyOf(children);
        }
    }
}
