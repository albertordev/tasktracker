/***************
 * Clase principal que inicializa la aplicación
 */

import java.io.IOException;
import java.time.LocalTime;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        /*var taskController = new TaskController();
        taskController.start();*/
        var taskView = new TaskView();
        taskView.start();
    }
}