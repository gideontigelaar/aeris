package nl.team3.games.arcade;

import nl.team3.engine.assets.AssetManager;
import nl.team3.engine.core.EngineContext;
import nl.team3.engine.core.Scene;
import nl.team3.engine.graphics.Font;
import nl.team3.engine.graphics.NineSlice;
import nl.team3.engine.graphics.Sprite;
import nl.team3.engine.graphics.SpriteRenderer;
import nl.team3.engine.graphics.TextRenderer;
import nl.team3.engine.graphics.Texture;
import nl.team3.engine.graphics.animation.EasingType;
import nl.team3.engine.graphics.animation.SpriteAnimation;
import nl.team3.engine.input.InputManager;
import nl.team3.engine.input.MouseButtons;
import nl.team3.engine.ui.Button;
import nl.team3.games.reversi.scenes.MainMenuScene;
import org.joml.Vector2f;
import org.joml.Vector4f;

public final class GameSelectScene implements Scene {
    private static final float BUTTON_WIDTH = 300f;
    private static final float BUTTON_HEIGHT = 68f;
    private static final float BUTTON_GAP = 16f;
    private static final int UI_SCALE = 4;
    private static final float TEXT_OUTLINE = 1f / 6f;
    private static final NineSlice BUTTON_SLICE = new NineSlice(5, 6, 5, 5);
    private static final Vector4f TEXT_COLOR = new Vector4f(1f, 1f, 1f, 1f);
    private static final Vector4f TEXT_OUTLINE_COLOR = new Vector4f(0f, 0.157f, 0.349f, 1f);

    private final EngineContext context;
    private final InputManager input;
    private Font font;
    private TextRenderer textRenderer;
    private SpriteRenderer spriteRenderer;
    private Button reversiButton;
    private Button ticTacToeButton;
    private Texture cursorPointTexture;
    private Texture cursorGrabTexture;
    private Sprite cursor;
    private SpriteAnimation cursorGrabAnimation;
    private SpriteAnimation cursorReleaseAnimation;
    private int width;
    private int height;

    public GameSelectScene(EngineContext context) {
        this.context = context;
        input = context.input();
    }

    @Override
    public void init(AssetManager assets) {
        font = assets.loadFont("arcade.font", "/games/reversi/fonts/3x5-Microfont-Mono.ttf", 24f);
        Texture buttonTexture = assets.loadTexture("arcade.button", "/games/reversi/textures/button.png");
        Texture pressedTexture = assets.loadTexture("arcade.buttonPressed", "/games/reversi/textures/buttonPressed.png");
        cursorPointTexture = assets.loadTexture("arcade.cursorPoint", "/games/reversi/textures/cursorPoint.png");
        cursorGrabTexture = assets.loadTexture("arcade.cursorGrab", "/games/reversi/textures/cursorGrab.png");
        textRenderer = assets.getTextRenderer();
        textRenderer.setOutline(TEXT_OUTLINE, TEXT_OUTLINE_COLOR);
        spriteRenderer = assets.getSpriteRenderer();
        context.window().setCursorVisible(false);

        cursor = new Sprite(cursorPointTexture);
        cursor.setScale(4f);
        cursorGrabAnimation = SpriteAnimation.builder()
                .sprite(cursor)
                .scale(new Vector2f(4f, 4f), new Vector2f(3f, 3f))
                .duration(0.3f)
                .easing(EasingType.EXPONENTIAL_OUT)
                .build();
        cursorReleaseAnimation = SpriteAnimation.builder()
                .sprite(cursor)
                .scale(new Vector2f(3f, 3f), new Vector2f(4f, 4f))
                .duration(0.3f)
                .easing(EasingType.EXPONENTIAL_OUT)
                .build();

        EngineContext engineContext = context;
        Runnable returnToSelector = () ->
                engineContext.sceneManager().changeScene(new GameSelectScene(engineContext));
        reversiButton = createButton("REVERSI", buttonTexture, pressedTexture,
                () -> context.sceneManager().changeScene(new MainMenuScene(engineContext, returnToSelector)));
        ticTacToeButton = createButton("TIC-TAC-TOE", buttonTexture, pressedTexture,
                () -> context.sceneManager().changeScene(
                        new nl.team3.games.tictactoe.scenes.MainMenuScene(engineContext, returnToSelector)));
    }

    private Button createButton(String text, Texture background, Texture pressed, Runnable onClick) {
        Button button = new Button(text, font, new Vector2f(), new Vector2f(BUTTON_WIDTH, BUTTON_HEIGHT));
        button.setBackgroundSprite(new Sprite(background));
        button.setPressedSprite(new Sprite(pressed), UI_SCALE);
        button.setNineSlice(BUTTON_SLICE, UI_SCALE);
        button.setOnClick(onClick);
        return button;
    }

    @Override
    public void update(float dt) {
        if (input.isButtonPressed(MouseButtons.LEFT)) {
            cursorGrabAnimation.startAnimation();
        }
        if (input.isButtonReleased(MouseButtons.LEFT)) {
            cursorReleaseAnimation.startAnimation();
        }

        if (input.isButtonDown(MouseButtons.LEFT)) {
            cursor.setTexture(cursorGrabTexture);
            cursorGrabAnimation.update(dt);
            cursorGrabAnimation.setScale();
        } else {
            cursor.setTexture(cursorPointTexture);
            cursorReleaseAnimation.update(dt);
            cursorReleaseAnimation.setScale();
        }
        cursor.setPosition((float) input.getMouseX() + 4f, (float) input.getMouseY() + 20f);

        reversiButton.update(input);
        ticTacToeButton.update(input);
        if (context.actions().isActionPressed("back")) {
            context.window().requestClose();
        }
    }

    @Override
    public void render() {
        textRenderer.drawText(font, "CHOOSE A GAME",
                Math.round((width - font.getTextWidth("CHOOSE A GAME")) / 2f),
                Math.round(height / 2f - BUTTON_HEIGHT - BUTTON_GAP - font.getCapHeight()), TEXT_COLOR);
        reversiButton.render(spriteRenderer, textRenderer);
        ticTacToeButton.render(spriteRenderer, textRenderer);
        if (input.isCursorInWindow()) {
            spriteRenderer.draw(cursor);
        }
    }

    @Override
    public void resize(int width, int height) {
        this.width = width;
        this.height = height;
        spriteRenderer.setProjection(width, height);
        textRenderer.setProjection(width, height);
        float centerX = Math.round(width / 2f);
        float buttonsTop = Math.round((height + BUTTON_HEIGHT + BUTTON_GAP) / 2f);
        reversiButton.setPosition(centerX - BUTTON_WIDTH / 2f, buttonsTop - BUTTON_HEIGHT - BUTTON_GAP);
        ticTacToeButton.setPosition(centerX - BUTTON_WIDTH / 2f, buttonsTop);
    }
}
