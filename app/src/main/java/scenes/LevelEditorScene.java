package scenes;

import org.joml.*;

import chase.*;
import components.*;
import imgui.ImGui;
import imgui.ImVec2;
import util.AssetPool;

public class LevelEditorScene extends Scene {

    private GameObject obj1;
    private Spritesheet sprites;
    SpriteRenderer obj1Sprite;

    GameObject levelEditorStuff = new GameObject("LevelEditor", new Transform(new Vector2f()), 0);

    public LevelEditorScene() {
        
    }

    @Override 
    public void init() {
        loadResources();
        this.sprites = AssetPool.getSpritesheet("assets/images/spritesheet/decorationsAndBlocks.png");
        Spritesheet gizmos = AssetPool.getSpritesheet("assets/images/gizmos.png");

        this.camera = new Camera(new Vector2f(-250, 0));
        levelEditorStuff.addComponent(new MouseControls());
        levelEditorStuff.addComponent(new GridLines());
        levelEditorStuff.addComponent(new EditorCamera(this.camera));
        levelEditorStuff.addComponent(new TranslateGizmo(gizmos.getSprite(1), Window.getImGuiLayer().getPropertiesWindow()));

        levelEditorStuff.start();

        // obj1 = new GameObject("Object 1", new Transform(new Vector2f(200, 200), new Vector2f(256, 256)), 1);
        // obj1Sprite = new SpriteRenderer();
        // obj1Sprite.setColor(new Vector4f(1, 0, 0, 1));
        // obj1.addComponent(obj1Sprite);
        // obj1.addComponent(new Rigidbody());
        // this.addGameObjectToScene(obj1);
        // this.activGameObject = obj1;

        // GameObject obj2 = new GameObject("Object 2", new Transform(new Vector2f(400, 200), new Vector2f(256, 256)), 2);
        // SpriteRenderer obj2SpriteRenderer = new SpriteRenderer();
        // Sprite obj2Sprite = new Sprite();
        // obj2Sprite.setTexture(AssetPool.getTexture("assets/images/blendImage2.png"));
        // obj2SpriteRenderer.setSprite(obj2Sprite);
        // obj2.addComponent(obj2SpriteRenderer);
        // this.addGameObjectToScene(obj2);
    }

    private void loadResources() {
        AssetPool.getShader("assets/shaders/default.glsl");
        
        AssetPool.addSpritesheet("assets/images/spritesheet/decorationsAndBlocks.png", new Spritesheet(AssetPool.getTexture("assets/images/spritesheet/decorationsAndBlocks.png"), 16, 16, 81, 0));
        AssetPool.addSpritesheet("assets/images/gizmos.png", new Spritesheet(AssetPool.getTexture("assets/images/gizmos.png"), 24, 48, 2, 0));
        AssetPool.getTexture("assets/images/blendImage2.png");

        for (GameObject g : gameObjects) {
            if (g.getComponent(SpriteRenderer.class) != null) {
                SpriteRenderer spr = g.getComponent(SpriteRenderer.class);
                if (spr.getTexture() != null) {
                    spr.setTexture(AssetPool.getTexture(spr.getTexture().getFilepath()));
                }
            }
        }
    }

    float x = 200.0f;
    float y = 200.0f;
    @Override 
    public void update(double dt) {
        levelEditorStuff.update(dt);
        this.camera.adjustProjection();
        
        for (GameObject go : this.gameObjects) {
            go.update(dt);
        }
        
        // DebugDraw.addCircle(new Vector2f(x, y), 64, new Vector3f(0, 0, 1), 1);
        // DebugDraw.addBox2D(new Vector2f(x + 200.0f, y + 200.0f), new Vector2f(128, 128), 90,new Vector3f(1, 0, 0));
        // x += 10f * dt;
        // y += 10f * dt;
    }

    @Override
    public void render() {
        this.renderer.render();
    }

    @Override 
    public void imgui() {
        ImGui.begin("level Editor Stuff");
        levelEditorStuff.imgui();
        ImGui.end();
        
        ImGui.begin("Test Window");
        
        ImVec2 windowPos = new ImVec2();
        ImGui.getWindowPos(windowPos);
        ImVec2 windowSize = new ImVec2();
        ImGui.getWindowSize(windowSize);
        ImVec2 itemSpacing = new ImVec2();
        ImGui.getStyle().getItemSpacing(itemSpacing);

        float windowX2 = windowPos.x + windowSize.x;
        for (int i = 0; i < sprites.size(); i++) {
            Sprite sprite = sprites.getSprite(i);
            float spriteWidth = sprite.getWidth() * 2;
            float spriteHeight = sprite.getHeight() * 2;
            int id = sprite.getTexId();
            Vector2f[] texCoords = sprite.getTexCoords();

            ImGui.pushID(i);
            if (ImGui.imageButton(id, spriteWidth, spriteHeight, texCoords[2].x, texCoords[0].y, texCoords[0].x, texCoords[2].y)) {
                GameObject object = Prefabs.generateSpriteObject(sprite, 32, 32);
                levelEditorStuff.getComponent(MouseControls.class).pickupObject(object);
            }
            ImGui.popID();

            ImVec2 lastButtonPos = new ImVec2();
            ImGui.getItemRectMax(lastButtonPos);
            float lastButtonX2 = lastButtonPos.x;
            float nextButtonX2 = lastButtonX2 + itemSpacing.x + spriteWidth;
            if (i + 1 < sprites.size() && nextButtonX2 < windowX2) {
                ImGui.sameLine();
            }
        }

        ImGui.end();
    }
}
