package utils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import java.io.IOException;

public class SceneSwitcher {

    // Hàm dùng để mở một cửa sổ Popup (như Hình 2)
    public static FXMLLoader openPopup(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneSwitcher.class.getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(title);

            // Thiết lập để giống hình mẫu của bạn
            stage.initModality(Modality.APPLICATION_MODAL); // Chặn tương tác màn hình chính
            stage.initStyle(StageStyle.UNDECORATED);      // Bỏ thanh viền Windows

            stage.setScene(new Scene(root));
            stage.show();

            return loader; // Trả về loader để lấy Controller truyền dữ liệu
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
