package components;

import static org.lwjgl.glfw.GLFW.*;
import org.joml.Vector2f;

import chase.Camera;
import chase.KeyListner;
import chase.MouseListner;

public class EditorCamera extends Component{
    private Camera levelEditorCamera;
    private Vector2f clickOrigin;
    private boolean reset = true;
    
    private float lerpTime = 0.0f;
    private float dragDebounce = 0.032f;
    private float dragSenstivity = 30.0f;
    private float scrollSenstivity = 0.1f;

    public EditorCamera (Camera levelEditorCamera) {
        this.levelEditorCamera = levelEditorCamera;
        this.clickOrigin = new Vector2f();
    }
    
    @Override
    public void editorUpdate(double dt) {
        if (MouseListner.mouseButtonDown(GLFW_MOUSE_BUTTON_MIDDLE) && dragDebounce > 0) {
            this.clickOrigin = new Vector2f(MouseListner.getOrthoX(), MouseListner.getOrthoY());
            dragDebounce -= dt;
            return;
        } else if (MouseListner.mouseButtonDown(GLFW_MOUSE_BUTTON_MIDDLE)) {
            Vector2f mousPos = new Vector2f(MouseListner.getOrthoX(), MouseListner.getOrthoY());
            Vector2f delta = new Vector2f(MouseListner.getOrthoX(), MouseListner.getOrthoY()).sub(this.clickOrigin);
            levelEditorCamera.position.sub(delta.mul((float)dt).mul(dragSenstivity));
            this.clickOrigin.lerp(mousPos, (float)dt);
        }

        if (dragDebounce <= 0.0f && !MouseListner.mouseButtonDown(GLFW_MOUSE_BUTTON_MIDDLE)) {
            dragDebounce = 0.1f;
        }

        if (MouseListner.getScreenY() != 0.0f) {
            float addValue = (float)Math.pow(Math.abs(MouseListner.getScrollY()) * scrollSenstivity, 1 / levelEditorCamera.getZoom());
            addValue *= -Math.signum(MouseListner.getScrollY());
            levelEditorCamera.addZoom(addValue);
        }

        if (KeyListner.isKeyPressed(GLFW_KEY_KP_DECIMAL)) {
            reset = true;
        }

        if (reset) {
            levelEditorCamera.position.lerp(new Vector2f(), lerpTime);
            levelEditorCamera.setZoom(this.levelEditorCamera.getZoom() + ((1.0f - levelEditorCamera.getZoom()) * lerpTime));
            this.lerpTime += 0.1f * (float)dt;
            if (Math.abs(levelEditorCamera.position.x) <= 5.0f && Math.abs(levelEditorCamera.position.y) <= 5.0f) {
                levelEditorCamera.position.set(0f, 0f);
                this.levelEditorCamera.setZoom(1.0f);
                reset = false;
            }
        }
    }
}
