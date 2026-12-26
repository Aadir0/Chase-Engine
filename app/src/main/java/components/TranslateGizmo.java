package components;

import chase.MouseListner;
import editor.PropertiesWindow;

public class TranslateGizmo extends Gizmo {

    public TranslateGizmo(Sprite arrowSprite, PropertiesWindow propertiesWindow) {
        super(arrowSprite, propertiesWindow);
    }

    @Override
    public void editorUpdate(double dt) {
        if (activeGameObject != null) {
            if (xAxisActive && !yAxisActive) {
                activeGameObject.transform.position.x -= MouseListner.getWorldDX();
            } else if (yAxisActive) {
                activeGameObject.transform.position.y -= MouseListner.getWorldDy();
            }
        }

        super.editorUpdate(dt);
    }
}