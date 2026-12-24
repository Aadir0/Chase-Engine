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

    public PropertiesWindow(PickingTexture pickingTexture) {
        this.pickingTexture = pickingTexture;
    }

    public void update(double dt, Scene currentScene) {
        if (MouseListner.mouseButtonDown(GLFW_MOUSE_BUTTON_LEFT)) {
            int x = (int)MouseListner.getScreenX();
            int y = (int)MouseListner.getScreenY();
            int gameObjectId = pickingTexture.readPixel(x, y);
            activeGameObject = currentScene.getGameObject(gameObjectId);
        }
    }

    public void imgui() {
        if (activeGameObject != null) {
            ImGui.begin("Properties");
            activeGameObject.imgui();
            ImGui.end();
        }
    }
}
