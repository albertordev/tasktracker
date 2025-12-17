import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

/************
 * Clase vista para interactuar con la entrada de datos por el usuario
 */

public class TaskView {
    public void start(){
        scanInputCommands();
    }

    private void scanInputCommands() {
        var scanner = new Scanner(System.in);

        System.out.print(HelpMenu.showMenuText());

        /*******
        System.out.println("Write the operation to perform or type 'q' to quit:");
        System.out.println("***************************************************");
        System.out.println("task-cli add <task_name>");
        System.out.println("task-cli update <task_id> <task_description>");
        System.out.println("task-cli mark-in-progress <task_id>");
        System.out.println("task-cli mark-done <task_id>");
        System.out.println("task-cli delete <task_id>");
        System.out.println("task-cli list [status filter -- optional]");
        System.out.println("task-cli help");
        System.out.println("***************************************************");
         ****/



        while (true) {

            // Pedimos comando
            var input = scanner.nextLine();

            // Si hemos introducido 'q' para salir
            if (isQuitEntered(input)) {
                break;
            }else{
                // No ha pulsado 'q': sigue el proceso
                var validation = new Validator();

                // Pasamos el input introducido por el usuario para que sea validado
                // Además, la clase Validation generará y contendrá un ArrayList con
                // los parámetros
                if(validation.validate(input)){
                    // No hay errores: recuperamos el ArrayList y lo pasamos a la clase controladora
                    List<String> commandsList = Optional.ofNullable(validation.getCommandsList()).orElse(new ArrayList<String>());

                    var taskController = new TaskController();
                    taskController.performInputAction(commandsList);
                }
            }
        }
        scanner.close();
    }

    private static boolean isQuitEntered(String input){
        return input.length() == 1 && input.charAt(0) == 'q';
    }
}
