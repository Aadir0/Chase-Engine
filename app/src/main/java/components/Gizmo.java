package components;

import static org.lwjgl.glfw.GLFW.*;

import org.joml.Vector2f;
import org.joml.Vector4f;

import chase.GameObject;
import chase.KeyListner;
import chase.MouseListner;
import chase.Prefabs;
import chase.Window;
import editor.PropertiesWindow;

public class Gizmo extends Component{
    private Vector4f xAxisColor = new Vector4f(1, 0.4f, 0.4f, 1);
    private Vector4f xAxisColorHover = new Vector4f(1, 0, 0, 1);
    private Vector4f yAxisColor = new Vector4f(0.4f, 1, 0.4f, 1);
    private Vector4f yAxisColorHover = new Vector4f(0, 1, 0, 1);

    public GameObject xAxisObject;
    private GameObject yAxisObject;
    private SpriteRenderer xAxisSprite;
    private SpriteRenderer yAxisSprite;
    protected GameObject activeGameObject = null;

    private Vector2f xAxisOffset = new Vector2f(21f / 80f, -6f / 80f);
    private Vector2f yAxisOffset = new Vector2f(-7f / 80f, 21f / 80f);

    private float gizmoWidth = 16f / 80f;
    private float gizmoHeight = 48f / 80f;

    protected boolean xAxisActive = false;
    protected boolean yAxisActive = false;

    private boolean using = false;

    private PropertiesWindow propertiesWindow;

    public Gizmo(Sprite arrowSprite, PropertiesWindow propertiesWindow) {
        this.xAxisObject = Prefabs.generateSpriteObject(arrowSprite, gizmoWidth, gizmoHeight);
        this.yAxisObject = Prefabs.generateSpriteObject(arrowSprite, gizmoWidth, gizmoHeight);
        this.xAxisSprite = this.xAxisObject.getComponent(SpriteRenderer.class);
        this.yAxisSprite = this.yAxisObject.getComponent(SpriteRenderer.class);
        this.propertiesWindow = propertiesWindow;

        this.xAxisObject.addComponent(new NonPickable());
        this.yAxisObject.addComponent(new NonPickable());

        Window.getScene().addGameObjectToScene(this.xAxisObject);
        Window.getScene().addGameObjectToScene(this.yAxisObject);
    }

    @Override
    public void start() {
        this.xAxisObject.transform.rotation = 90;
        this.yAxisObject.transform.rotation = 180;
        this.xAxisObject.transform.zIndex = 100;
        this.yAxisObject.transform.zIndex = 100;
        this.xAxisObject.setNoSerialize();
        this.yAxisObject.setNoSerialize();
    }

    @Override
    public void update(double dt) {
        if (using) {
            this.setInactive();
        }
    }

    @Override
    public void editorUpdate(double dt) {
        if (!using) {
            return;
        }

        this.activeGameObject = this.propertiesWindow.getActiveGameObject();
        if (this.activeGameObject != null) {
            this.setActive();

            // TODO: Need to move this into keyBinding component
            if (KeyListner.isKeyPressed(GLFW_KEY_LEFT_CONTROL) && KeyListner.keyBeginPress(GLFW_KEY_D)) {
                GameObject newObj = this.activeGameObject.copy();
                Window.getScene().addGameObjectToScene(newObj);
                newObj.transform.position.add(0.1f, 0.1f);
                this.propertiesWindow.setActiveGameObject(newObj);
                return;
            } else if (KeyListner.keyBeginPress(GLFW_KEY_DELETE)) {
                activeGameObject.destroy();
                this.setInactive();
                this.propertiesWindow.setActiveGameObject(null);
                return;
            }
        } else {
            this.setInactive();
            return;
        }

        float zoom = Window.getScene().camera().getZoom();
        // Optional also scale slightly with object size
        float objSize = Math.max(activeGameObject.transform.scale.x, activeGameObject.transform.scale.y);

        // Arrow length will be slightly bigger than the object or scaled by zoom
        float arrowHeight = Math.max(objSize * 1.2f, 0.25f * zoom);
        float arrowWidth = arrowHeight / 3.0f;

        this.xAxisObject.transform.scale.set(arrowWidth, arrowHeight);
        this.yAxisObject.transform.scale.set(arrowWidth, arrowHeight);
        this.xAxisObject.transform.position.set(this.activeGameObject.transform.position).add(arrowHeight * 0.5f, 0.0f);
        this.yAxisObject.transform.position.set(this.activeGameObject.transform.position).add(0.0f, arrowHeight * 0.5f);

        boolean xAxisHot = checkXHoverState();
        boolean yAxisHot = checkYHoverState();

        if ((xAxisHot) && MouseListner.isDragging() && MouseListner.mouseButtonDown(GLFW_MOUSE_BUTTON_LEFT)) {
            xAxisActive = true;
            yAxisActive = false;
        } else if ((yAxisHot || yAxisActive) && MouseListner.isDragging() && MouseListner.mouseButtonDown(GLFW_MOUSE_BUTTON_LEFT)) {
            yAxisActive = true;
            xAxisActive = false;
        } else {
            xAxisActive = false;
            yAxisActive = false;
        }
    }

    private void setActive() {
        this.xAxisSprite.setColor(xAxisColor);
        this.yAxisSprite.setColor(yAxisColor);
    }

    private void setInactive() {
        this.activeGameObject = null;
        this.xAxisSprite.setColor(new Vector4f(0,0,0,0));
        this.yAxisSprite.setColor(new Vector4f(0,0,0,0));
    }

    private boolean checkXHoverState() {
        Vector2f mousePos = MouseListner.getWorldCord();
        float w = xAxisObject.transform.scale.x;
        float h = xAxisObject.transform.scale.y;

        if (mousePos.x <= xAxisObject.transform.position.x + (h / 2.0f) && 
            mousePos.x >= xAxisObject.transform.position.x - (w / 2.0f) && 
            mousePos.y >= xAxisObject.transform.position.y - (h / 2.0f)&& 
            mousePos.y <= xAxisObject.transform.position.y + w / 2.0f) {
            xAxisSprite.setColor(xAxisColorHover);
            return true;
        }

        xAxisSprite.setColor(xAxisColor);
        return false;
    }

    private boolean checkYHoverState() {
        Vector2f mousePos = MouseListner.getWorldCord();
        float w = xAxisObject.transform.scale.x;
        float h = xAxisObject.transform.scale.y;

        if (mousePos.x <= yAxisObject.transform.position.x  + (w / 2.0f)&& 
            mousePos.x >= yAxisObject.transform.position.x - (w / 2.0f) && 
            mousePos.y <= yAxisObject.transform.position.y + (h / 2.0f)&& 
            mousePos.y >= yAxisObject.transform.position.y - (h / 2.0f)) {
            yAxisSprite.setColor(yAxisColorHover);
            return true;
        }

        yAxisSprite.setColor(yAxisColor);
        return false;
    }

    public void setUsing() {
        this.using = true;
    }

    public void setNotUsing() {
        this.using = false;
        this.setInactive();
    }
}
