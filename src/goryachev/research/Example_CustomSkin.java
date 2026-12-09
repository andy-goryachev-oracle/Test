package goryachev.research;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Skin;
import javafx.scene.control.skin.LabelSkin;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import jfx.incubator.scene.control.input.BehaviorBase;
import jfx.incubator.scene.control.input.FunctionTag;
import jfx.incubator.scene.control.input.InputMap;
import jfx.incubator.scene.control.input.KeyBinding;
import jfx.incubator.scene.control.input.SkinInputMap;

public class Example_CustomSkin extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        CustomControl control = new CustomControl();

        BorderPane bp = new BorderPane();
        bp.setTop(control);

        stage.setScene(new Scene(bp, 400, 200));
        stage.setTitle(getClass().getSimpleName());
        stage.show();
        control.requestFocus();
    }

    /// Custom control: a focusable label which reacts to mouse press and the 'A' key press.
    public static class CustomControl extends Label {
        public static final FunctionTag CLICK_A = new FunctionTag();
        private final InputMap inputMap = new InputMap(this);

        public CustomControl() {
            super("press 'A' and mouse click");
            setFocusTraversable(true);
        }

        public final InputMap getInputMap() {
            return inputMap;
        }

        @Override
        protected Skin<?> createDefaultSkin() {
            return new CustomSkin(this);
        }
    }

    /// Custom skin: gets its skin input map from its behavior.
    public static class CustomSkin extends LabelSkin {
        private final CustomBehavior behavior;

        public CustomSkin(CustomControl c) {
            super(c);
            behavior = new CustomBehavior(c);
        }

        public SkinInputMap getSkinInputMap() {
            return behavior.getSkinInputMap();
        }
    }

    /// Defines internal state, the skin input map, and implements the custom behavior.
    public static class CustomBehavior extends BehaviorBase<CustomControl> {

        private boolean pressed;

        public CustomBehavior(CustomControl c) {
            super(c);
        }

        @Override
        protected void populateSkinInputMap() {
            addHandler(MouseEvent.MOUSE_PRESSED, this::onMousePressed);
            addHandler(MouseEvent.MOUSE_RELEASED, this::onMouseReleased);
            register(CustomControl.CLICK_A, KeyBinding.of(KeyCode.A), this::clickA);
        }

        private void onMousePressed(MouseEvent ev) {
            // updates internal state
            pressed = true;
        }

        private void onMouseReleased(MouseEvent ev) {
            // updates internal state
            pressed = false;
        }

        private void clickA() {
            // invokes an action which depends on the platform and the internal state
            if (isMac()) {
                IO.println("mac: clickA pressed=" + pressed);
            } else {
                IO.println("non-mac: clickA pressed=" + pressed);
            }
        }
    }
}