package components;

import org.joml.*;
import org.joml.Math;

import chase.Camera;
import chase.Window;
import renderer.DebugDraw;
import util.Settings;

public class GridLines extends Component {

    @Override 
    public void editorUpdate(double dt) {
        Camera camera = Window.getScene().camera();
        Vector2f cameraPos = camera.position;
        Vector2f projectionSize = camera.getProjectionSize();

        // Clamp zoom so it can never be less than 0
        float zoom = Math.max(camera.getZoom(), 0.01f);

        // Pick a poer of 2 multi based on current zoom
        float scale = 1.0f;
        while (zoom / scale > 2.0f) {
            scale *= 2.0f;
        }
        while (zoom / scale < 0.5f) {
            scale *= 0.5f;
        }

        // Dynamic grid cell size for this zoom level
        float cellWidth = Settings.GRID_WIDTH * scale;
        float cellHeight = Settings.GRID_HEIGHT * scale;

        float firstX = ((float)Math.floor(cameraPos.x / cellWidth) - 1) * cellWidth;
        float firstY = ((float)Math.floor(cameraPos.y / cellHeight) - 1) * cellHeight;

        int numVertines = (int)(projectionSize.x * zoom / cellWidth) + 2;
        int numHzLines = (int)(projectionSize.y * zoom / cellHeight) + 2;

        float height = (projectionSize.y * zoom)+ cellHeight * 2;
        float width = (projectionSize.x * zoom) + cellWidth * 2;

        int maxLines = Math.max(numHzLines, numVertines);
        
        Vector3f color = new Vector3f(0.52f, 0.52f, 0.52f);
        for (int i = 0; i < maxLines; i++) {
            float x = firstX + (cellWidth * i);
            float y = firstY + (cellHeight * i);

            if (i < numVertines) {
                DebugDraw.addLine2D(new Vector2f(x, firstY), new Vector2f(x, firstY + height), color);
            }

            if (i < numHzLines) {
                DebugDraw.addLine2D(new Vector2f(firstX, y), new Vector2f(firstX + width, y), color);
            }
        }
    }
}
