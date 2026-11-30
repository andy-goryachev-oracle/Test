package goryachev.bugs;

import java.util.UUID;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextBoundsType;
import javafx.stage.Stage;

/**
 * https://bugs.openjdk.org/browse/JDK-8398570
 */
public class Text_LayoutCache_8398570 extends Application {
    
    @Override
    public void start(Stage stage) throws Exception {
        
        String text = "cache-" + UUID.randomUUID() + "\nsecond line";
        
        Font font = Font.font("System", 14);
        TextBoundsType boundsType = TextBoundsType.LOGICAL_VERTICAL_CENTER;
        
        Text t0 = new Text(text);
        t0.setFont(font);
        t0.setBoundsType(boundsType);
        t0.setWrappingWidth(0);
        t0.setLineSpacing(0);

        double h0 = t0.getLayoutBounds().getHeight();

        Text t1 = new Text(text);
        t1.setFont(font);
        t1.setBoundsType(boundsType);
        t1.setWrappingWidth(0);
        t1.setLineSpacing(10);

        double h1 = t1.getLayoutBounds().getHeight();
        
        VBox vb = new VBox(t0, t1);

        stage.setScene(new Scene(vb, 600, 300));
        stage.setTitle(getClass().getSimpleName());
        stage.show();
        
        IO.println("h1=" + h1 + " h2=" + h1);
    }
}