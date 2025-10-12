package eyeforeye.eyediseasesclassification;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;

import java.io.File;

public class MainController {

    @FXML
    private ImageView imageView;

    @FXML
    private Label predictionLabel;

    @FXML
    private Button uploadButton, predictButton;

    private File selectedFile;
    private ModelPredictor modelPredictor;
    private File lastDirectory; // 🔹 Menyimpan direktori terakhir

    @FXML
    public void initialize() {
        predictionLabel.setText("Belum ada gambar yang diunggah.");

        try {
            // Inisialisasi model ONNX sekali saat aplikasi dijalankan
            // Ganti "vgg16v2.h5" dengan "vgg16v2.onnx"
            modelPredictor = new ModelPredictor("vgg16v2.onnx");
        } catch (Exception e) {
            predictionLabel.setText("Gagal memuat model: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void onUploadClicked() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Gambar Mata");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("File Gambar", "*.png", "*.jpg", "*.jpeg")
        );

        // 🔹 Set direktori awal ke direktori terakhir (jika ada)
        if (lastDirectory != null && lastDirectory.exists()) {
            fileChooser.setInitialDirectory(lastDirectory);
        }

        selectedFile = fileChooser.showOpenDialog(uploadButton.getScene().getWindow());
        if (selectedFile != null) {
            // 🔹 Simpan direktori dari file yang dipilih
            lastDirectory = selectedFile.getParentFile();
            
            Image image = new Image(selectedFile.toURI().toString());
            imageView.setImage(image);
            predictionLabel.setText("Gambar berhasil diunggah!");
        }
    }

    @FXML
    private void onPredictClicked() {
        if (selectedFile == null) {
            predictionLabel.setText("Silakan unggah gambar terlebih dahulu.");
            return;
        }

        if (modelPredictor == null) {
            predictionLabel.setText("Model belum siap.");
            return;
        }

        // Panggil method predict
        String result = modelPredictor.predict(selectedFile);
        predictionLabel.setText(result);
    }

    /**
     * Method ini akan dipanggil saat aplikasi ditutup
     * untuk membersihkan resource ONNX
     */
    public void cleanup() {
        if (modelPredictor != null) {
            modelPredictor.close();
        }
    }
}