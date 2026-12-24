package editor;

import static org.lwjgl.glfw.GLFW.*;

import chase.GameObject;
import chase.MouseListner;
import imgui.ImGui;
import renderer.PickingTexture;
import scenes.Scene;

public class PropertiesWindow {
    private GameObject activeGameObject = null;
    private PickingTexture pickingTexture;

    private float debounce = 0.3f;

    public PropertiesWindow(PickingTexture pickingTexture) {
        this.pickingTexture = pickingTexture;
    }

    public void update(double dt, Scene currentScene) {
        debounce -= (float)dt;

        if (!MouseListner.isDragging() && MouseListner.mouseButtonDown(GLFW_MOUSE_BUTTON_LEFT) && debounce < 0) {
            int x = (int)MouseListner.getScreenX();
            int y = (int)MouseListner.getScreenY();
            int gameObjectId = pickingTexture.readPixel(x, y);
            activeGameObject = currentScene.getGameObject(gameObjectId);
            this.debounce = 0.3f;
        }
    }

    public void imgui() {
        if (activeGameObject != null) {
            ImGui.begin("Properties");
            activeGameObject.imgui();
            ImGui.end();
        }
    }

    public GameObject getActiveGameObject() {
        return this.activeGameObject;
    }
}
