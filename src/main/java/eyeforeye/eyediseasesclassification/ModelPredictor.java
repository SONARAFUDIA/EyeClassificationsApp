package eyeforeye.eyediseasesclassification;

import ai.onnxruntime.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.FloatBuffer;
import java.util.Collections;

public class ModelPredictor {

    private OrtEnvironment env;
    private OrtSession session;

    // Nama kelas output (disesuaikan dengan dataset)
    private static final String[] CLASSES = {
            "Central Serous Chorioretinopathy",
            "Diabetes Retinopathy",
            "Disc Edema",
            "Glaucoma",
            "Healthy",
            "Macular Scar",
            "Myopia",
            "Pterygium",
            "Retinal Detachment",
            "Retinis Pigmentosa",
    };

    /**
     * Konstruktor: otomatis load model ONNX dari path yang diberikan.
     * Model sebaiknya diletakkan di root project (sejajar dengan pom.xml)
     * misalnya: "vgg16v2.onnx"
     */
    public ModelPredictor(String modelPath) {
        try {
            System.out.println("🔹 Memuat model ONNX dari: " + modelPath);
            env = OrtEnvironment.getEnvironment();
            session = env.createSession(modelPath, new OrtSession.SessionOptions());
            System.out.println("✅ Model berhasil dimuat!");
            
            // Debug: tampilkan info input/output
            System.out.println("Input Name: " + session.getInputNames());
            System.out.println("Output Name: " + session.getOutputNames());
            
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Gagal memuat model: " + e.getMessage());
        }
    }

    /**
     * Melakukan prediksi pada file gambar.
     */
    public String predict(File imageFile) {
        try {
            // Baca gambar dan ubah ke ukuran 224x224
            BufferedImage img = ImageIO.read(imageFile);
            BufferedImage resized = resizeImage(img, 224, 224);

            // Konversi ke float array dengan normalisasi [0-255] atau [0-1]
            // Sesuaikan dengan preprocessing yang digunakan saat training
            float[] imageData = imageToFloatArray(resized);

            // Buat tensor input
            long[] shape = {1, 224, 224, 3}; // NHWC format (batch, height, width, channels)
            OnnxTensor inputTensor = OnnxTensor.createTensor(env, FloatBuffer.wrap(imageData), shape);

            // Jalankan inferensi
            String inputName = session.getInputNames().iterator().next();
            OrtSession.Result results = session.run(Collections.singletonMap(inputName, inputTensor));

            // Ambil output
            float[][] output = (float[][]) results.get(0).getValue();
            float[] predictions = output[0];

            // Cari index dengan nilai tertinggi
            int predictedIndex = argMax(predictions);
            float confidence = predictions[predictedIndex];

            String predictedClass = CLASSES[predictedIndex];
            
            // Cleanup
            inputTensor.close();
            results.close();

            return "Prediksi: " + predictedClass + " (Confidence: " + String.format("%.2f", confidence * 100) + "%)";

        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Terjadi kesalahan saat prediksi: " + e.getMessage();
        }
    }

    /**
     * Ubah ukuran gambar
     */
    private static BufferedImage resizeImage(BufferedImage original, int width, int height) {
        BufferedImage resized = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        resized.getGraphics().drawImage(original, 0, 0, width, height, null);
        return resized;
    }

    /**
     * Konversi gambar ke float array dengan format NHWC (channels last)
     * Normalisasi ke [0-1] - sesuaikan jika model menggunakan normalisasi berbeda
     */
    private static float[] imageToFloatArray(BufferedImage img) {
        int width = img.getWidth();
        int height = img.getHeight();
        float[] data = new float[height * width * 3];

        int[] pixels = img.getRGB(0, 0, width, height, null, 0, width);

        // Konversi ke format NHWC (Height, Width, Channels)
        int index = 0;
        for (int h = 0; h < height; h++) {
            for (int w = 0; w < width; w++) {
                int pixel = pixels[h * width + w];
                
                // Red channel
                int r = (pixel >> 16) & 0xFF;
                // Green channel
                int g = (pixel >> 8) & 0xFF;
                // Blue channel
                int b = pixel & 0xFF;
                
                // Normalisasi ke [0, 1]
//                 Jika model menggunakan normalisasi ImageNet, ubah ke:
//                data[index++] = (r / 255.0f - 0.485f) / 0.229f;
//                data[index++] = (g / 255.0f - 0.456f) / 0.224f;
//                data[index++] = (b / 255.0f - 0.406f) / 0.225f;
                data[index++] = r / 255.0f;
                data[index++] = g / 255.0f;
                data[index++] = b / 255.0f;
            }
        }

        return data;
    }

    /**
     * Cari index dengan nilai maksimum
     */
    private static int argMax(float[] array) {
        int maxIndex = 0;
        float maxValue = array[0];
        for (int i = 1; i < array.length; i++) {
            if (array[i] > maxValue) {
                maxValue = array[i];
                maxIndex = i;
            }
        }
        return maxIndex;
    }

    /**
     * Cleanup resources saat aplikasi ditutup
     */
    public void close() {
        try {
            if (session != null) {
                session.close();
            }
            if (env != null) {
                env.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}