/***********
 * Clase sencilla con un único método que devuelve el texto de ayuda
 */
public class HelpMenu {
    public static String showMenuText(){
        return """
                "Write the operation to perform or type 'q' to quit:" +
                "******************************************************" +
                   "task-cli add <task_name>" +
                   "task-cli update <task_id> <task_description>" +
                   "task-cli mark-in-progress <task_id>" +
                   "task-cli mark-done <task_id>" +
                   "task-cli delete <task_id>" +
                   "task-cli list [status filter -- optional]" +
                   "task-cli help" +
                "******************************************************"
                """;
    }
}
