package nl.team3.games.arcade.scenes;

import nl.team3.engine.assets.AssetManager;
import nl.team3.engine.core.EngineContext;
import nl.team3.engine.graphics.Sprite;
import nl.team3.engine.ui.Button;
import nl.team3.games.reversi.Reversi;
import nl.team3.games.tictactoe.TicTacToe;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public final class GameSelectScene extends BaseScene {
    private static final String HEADER = "CHOOSE A GAME";

    private final List<Button> buttons = new ArrayList<>();
    private Sprite logo;
    private float headerY;

    public GameSelectScene(EngineContext context) {
        super(context);
    }

    @Override
    protected void onInit(AssetManager assets) {
        logo = createLogo();

        addButton(Reversi.GAME_TYPE.toUpperCase(Locale.ROOT), this::openReversi);
        addButton(TicTacToe.GAME_TYPE.toUpperCase(Locale.ROOT), this::openTicTacToe);
        addSmallButton("QUIT", context.window()::requestClose);
    }

    private void addButton(String text, Runnable onClick) {
        buttons.add(createButton(text, BUTTON_WIDTH, onClick));
    }

    private void addSmallButton(String text, Runnable onClick) {
        buttons.add(createButton(text, SMALL_BUTTON_WIDTH, onClick));
    }

    private void returnToSelector() {
        context.sceneManager().changeScene(new GameSelectScene(context));
    }

    private void openReversi() {
        exitTo(() -> context.sceneManager().changeScene(
                new nl.team3.games.reversi.scenes.MainMenuScene(context, this::returnToSelector)));
    }

    private void openTicTacToe() {
        exitTo(() -> context.sceneManager().changeScene(
                new nl.team3.games.tictactoe.scenes.MainMenuScene(context, this::returnToSelector)));
    }

    @Override
    protected Collection<Sprite> getTransitionSprites() {
        return List.of(logo);
    }

    @Override
    protected Button[] getTransitionButtons() {
        return buttons.toArray(new Button[0]);
    }

    @Override
    protected void onUpdate(float dt) {
        if (isLeaving()) return;

        for (Button button : buttons) {
            if (isLeaving()) return;
            button.update(input);
        }
    }

    @Override
    protected void onRender() {
        spriteRenderer.draw(logo);
        drawCenteredText(smallFont, HEADER, headerY, WHITE);
        for (Button button : buttons) {
            button.render(spriteRenderer, textRenderer);
        }
    }

    @Override
    protected void onResize(int width, int height) {
        float logoHeight = logo.getTexture().getHeight() * UI_SCALE;
        float lineHeight = smallFont.getCapHeight();

        float columnHeight = logoHeight + lineHeight + UI_SPACING + buttons.size() * (BUTTON_HEIGHT + UI_SPACING);
        float logoGap = Math.max(UI_SPACING, Math.min(2 * UI_SPACING, height - columnHeight - 2 * UI_SPACING));
        float centerX = Math.round(width / 2f);
        float y = Math.max(0, Math.round((height - columnHeight - logoGap) / 2f));

        logo.setPosition(centerX, y + logoHeight / 2f);
        y += logoHeight + logoGap;

        headerY = y;
        y += lineHeight + UI_SPACING;

        for (Button button : buttons) {
            button.setPosition(centerX - button.getSize().x / 2f, y);
            y += BUTTON_HEIGHT + UI_SPACING;
        }
    }
}
