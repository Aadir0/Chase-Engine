package components;

import chase.MouseListner;
import editor.PropertiesWindow;

public class ScaleGizmo extends Gizmo{
    public ScaleGizmo(Sprite scaleSprite, PropertiesWindow propertiesWindow) {
        super(scaleSprite, propertiesWindow);
    }

    @Override
    public void editorUpdate(double dt) {
        if (activeGameObject != null) {
            if (xAxisActive && !yAxisActive) {
                activeGameObject.transform.scale.x -= MouseListner.getWorldX();
            } else if (yAxisActive) {
                activeGameObject.transform.scale.y -= MouseListner.getWorldY();
            }
        }

        super.editorUpdate(dt);
    }
}
