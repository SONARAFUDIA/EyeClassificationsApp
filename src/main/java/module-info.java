module eyeforeye.eyediseasesclassification {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    opens eyeforeye.eyediseasesclassification to javafx.fxml;
    exports eyeforeye.eyediseasesclassification;
}