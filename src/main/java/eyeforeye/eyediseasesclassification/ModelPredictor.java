/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package eyeforeye.eyediseasesclassification;

import java.io.File;
import java.util.Random;

public class ModelPredictor {

    // Daftar penyakit mata (simulasi hasil prediksi)
    private static final String[] DISEASES = {
        "Retinis Pigmentosa",
        "Retinal Detachment",
        "Myopia",
        "Pterygium",
        "Macular Scar",
        "Healthy",
        "Glaucoma",
        "Disc Edema",
        "Diabetes Retinopathy",
        "Central Serous Chorioretinopathy"
    };

    public static String predict(File imageFile) {
        // Pilih hasil acak dari daftar penyakit
        Random random = new Random();
        int index = random.nextInt(DISEASES.length);

        // Ini baris return-nya ↓↓↓
        return DISEASES[index];
    }
}

