package com.baselet.element.facet.common;

import java.util.Arrays;

import com.baselet.control.enums.Rotation;
import com.baselet.control.enums.Priority;
import com.baselet.diagram.draw.helper.StyleException;
import com.baselet.element.facet.Facet;
import com.baselet.element.facet.KeyValueFacet;
import com.baselet.element.facet.PropertiesParserState;

public class RotationFacet extends KeyValueFacet {

    public static final RotationFacet INSTANCE = new RotationFacet();

    // 使用第三个构造函数：KeyValue(String key, ValueInfo... valueInfos)
    private static final KeyValueFacet.KeyValue KEY_VALUE = new KeyValueFacet.KeyValue(
        "rotation",
        new KeyValueFacet.ValueInfo("none", "No rotation"),
        new KeyValueFacet.ValueInfo("90", "Rotate 90 degrees"),
        new KeyValueFacet.ValueInfo("180", "Rotate 180 degrees"),
        new KeyValueFacet.ValueInfo("270", "Rotate 270 degrees")
    );

    @Override
    public KeyValueFacet.KeyValue getKeyValue() {
        return KEY_VALUE;
    }

    @Override
    public void handleValue(String value, PropertiesParserState state) {
        try {
            Rotation rotation = Rotation.fromValue(value.trim());
            // System.out.println("RotationFacet: Setting rotation to " + rotation + " (" + rotation.getDegrees() + " degrees)");
            state.getDrawer().setRotation(rotation);
        } catch (IllegalArgumentException e) {
            throw new StyleException(e.getMessage());
        }
    }

    @Override
    public Priority getPriority() {
        return Priority.LOW; // only text not used by other facets should be printed
    }

    @Override
    public boolean checkStart(String line, PropertiesParserState state) {
        boolean matches = line.startsWith(getKeyWithSep());
        // System.out.println("RotationFacet.checkStart: '" + line + "' -> " + matches + " (keyWithSep: '" + getKeyWithSep() + "')");
        return matches;
    }

    // 在RotationFacet中添加调试
    public String getKeyWithSep() {
        String keyWithSep = getKeyValue().getKey() + KeyValueFacet.SEP;
        // System.out.println("RotationFacet.getKeyWithSep: " + keyWithSep);
        return keyWithSep;
    }
}


