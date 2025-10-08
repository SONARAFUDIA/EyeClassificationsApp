module eyeforeye.eyediseasesclassification {
    requires javafx.controls;
    requires javafx.fxml;

    opens eyeforeye.eyediseasesclassification to javafx.fxml;
    exports eyeforeye.eyediseasesclassification;
}
