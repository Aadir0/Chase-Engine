package components;

import chase.MouseListner;
import editor.PropertiesWindow;

public class ScaleGizmo extends Gizmo{
    public ScaleGizmo(Sprite scaleSprite, PropertiesWindow propertiesWindow) {
        super(scaleSprite, propertiesWindow);
    }

    @Override
    public void update(double dt) {
        if (activeGameObject != null) {
            if (xAxisActive && !yAxisActive) {
                activeGameObject.transform.scale.x -= MouseListner.getWorldDX();
            } else if (yAxisActive) {
                activeGameObject.transform.scale.y -= MouseListner.getWorldDy();
            }
        }

        super.update(dt);
    }
}
