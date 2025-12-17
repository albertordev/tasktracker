import java.util.*;

/********************
 * Clase que implementa las validaciones de la entrada de datos
 * de la aplicación para desacoplar esta lógica de la clase
 * principal
 */
public class Validator {

    private List<String> commandsList = new ArrayList<>();

    public boolean validate(String inputString) {

        // Validaciones genéricas
        if(inputString.isEmpty()) {
           System.err.println("Please enter a valid action.");
           return false;
        }

        String[] command = inputString.strip().split(" ");

        if(!validateLength(command.length)){
            System.err.println("Syntax error: invalid commands combination. Please try again.");
            return false;
        }

        if(!validateCommand(command[0])){
            System.err.println("Syntax error: input command must begin by 'task-cli'. Please try again.");
            return false;
        }

        var message = validateAction(command);
        if(!message.isEmpty()){
            System.err.println(message);
            return false;
        }

        // Guardamos en memoria el valor de la lista de parámetros
        commandsList = Optional.ofNullable(buildInputArray(command)).orElseGet(ArrayList<String>::new);

        if(commandsList.isEmpty()){
            System.err.println("Syntax error: bad parameters");
            return false;
        }

        return true;
    }

    private boolean validateLength(int length){
        return length >= 2;
    }

    private boolean validateCommand(String command){
        return (command.equals("task-cli"));
    }

    private String validateAction(String[] command){
        if(command[1].equals("add"))
            return validateAdding(command);
        else if(command[1].equals("update"))
            return validateUpdating(command);
        else if(command[1].equals("mark-in-progress") || command[1].equals("mark-done"))
            return validateStatusChange(command);
        else if(command[1].equals("list"))
            return validateListing(command);
        else if(command[1].equals("delete"))
            return validateDeleting(command);
        else if(command[1].equals("help"))
            return validateHelp(command);
        else return "";
    }

    private boolean checkValidStatus(String inputStatus) {
        return Status.isAValidStatus(inputStatus);
    }

    private String validateAdding(String[] command){
        if(command.length < 3) return "Syntax error: you must enter an unique task description. Please try again.";

        // Comprobamos que la primera y la última palabra del nombre de la tarea empiece y
        // acabe por " respectivamente
        String firstWord = command[2];
        String lastWord = Arrays.asList(command).getLast();

        // El nombre de la tarea debe empezar estar envuelto en comillas
        if(firstWord.charAt(0) != '"' || lastWord.charAt(lastWord.length() - 1) != '"')
            return "Syntax error: task description must be enclosed in quotation marks. Please try again.";

        // No puede haber varios descripciones separadas por "
        if(countQuotationMarks(command) > 2 )
            return "Syntax error: only one task description allowed";

        return "";
    }

    private int countQuotationMarks(String[] parameters){
        // Primero concatenamos las palabras de los parámetros en un único string
        String paramsString = "";
        for (String parameter : parameters) {
            paramsString+= parameter;
        }
        return (int) paramsString.chars().filter(ch -> ch == '"').count();
    }

    private String validateUpdating(String[] command) {
        if (command.length < 3) return "Syntax error: you must enter the task id. Please try again.";

        // Comprobamos se haya introducido un entero como id
        try {
            int id = Integer.parseInt(command[2]);
        } catch (NumberFormatException e) {
            return "Syntax error: you must enter a numeric id. Please try again.";
        }

        if (command.length < 4) return "Syntax error: you must enter the new task description. Please try again.";

        // Comprobamos que la primera y la última palabra del nombre de la tarea empiece y
        // acabe por " respectivamente
        String firstWord = command[3];
        String lastWord = Arrays.asList(command).getLast();

        // El nombre de la tarea debe empezar estar envuelto en comillas
        if (firstWord.charAt(0) != '"' || lastWord.charAt(lastWord.length() - 1) != '"')
            return "Syntax error: task description must be enclosed in quotation marks. Please try again.";

        if(countQuotationMarks(command) > 2 )
            return "Syntax error: only one task description allowed";

        return "";
    }

    private String validateStatusChange(String [] command){
        if (command.length < 3) return "Syntax error: you must enter the task id. Please try again.";

        // Comprobamos se haya introducido un entero como id
        try {
            int id = Integer.parseInt(command[2]);
        } catch (NumberFormatException e) {
            return "Syntax error: you must enter a numeric id. Please try again.";
        }

        return "";
    }

    private String validateHelp(String[] command){
        if(command.length > 2) return "Syntax error: help options does not have aditional parameters.";

        return "";
    }

    private String validateDeleting(String[] command){
        if (command.length < 3) return "Syntax error: you must enter the task id. Please try again.";

        // Comprobamos se haya introducido un entero como id
        try {
            int id = Integer.parseInt(command[2]);
        } catch (NumberFormatException e) {
            return "Syntax error: you must enter a numeric id. Please try again.";
        }

        return "";
    }

    private String validateListing(String[] command) {
        if (command.length > 3)
            return "Syntax error: you must list all the tasks or filter by status. Please try again.";

        // Comprobamos que, si hay tercer parámetro, sea uno válido
        if (command.length == 3) {
            boolean isValidStatus = checkValidStatus(command[2]);

            if (!isValidStatus)
                return "Syntax error: task status should be one of 'todo, in-progress, done'. Please try again.";
        }

        return "";
    }

    /** Si no hemos salido, montamos un array de la línea de comandos
     * Posición 1: comando task-cli
     * Posición 2: acción (add, update, delete, list, help)
     * Posición 3:
     *  - add: Texto en comillas con el nombre de la tarea
     *  - update: Id
     *  - delete: Id
     *  - list: filtro entre comillas
     * Posición 4:
     *  - update: Nuevo texto entre comillas para la tarea
     */
    private List<String> buildInputArray(String[] inputCommand){

        // Pasamos al string para buscar los comandos
        var action = inputCommand[1];
        List<String> commandsList = new ArrayList<>();

        // Buscamos dónde empieza el nombre de la tarea (")
        switch (action) {
            // Construimos el nombre de la tarea concatenando
            // todas las palabras capturadas por línea de comandos
            case "add" -> {
                List<String> parameters = buildParametersList(inputCommand);
                commandsList = Optional.ofNullable(Arrays.asList(action, buildTaskName(parameters))).orElse(new ArrayList<>());
            }
            case "update" -> {
                List<String> parameters = buildParametersList(inputCommand);
                commandsList = Optional.ofNullable(Arrays.asList(action, inputCommand[2], buildTaskName(parameters))).orElse(new ArrayList<>());
            }
            case "mark-in-progress", "mark-done", "delete" -> {
                commandsList = Optional.ofNullable(Arrays.asList(action, inputCommand[2])).orElse(new ArrayList<>());
            }
            case "list" -> {
                // Discriminamos la creación de la lista en función de si tiene filtro por estado o no
                if(inputCommand.length == 3) commandsList = Optional.ofNullable(Arrays.asList(action, inputCommand[2])).orElse(new ArrayList<>());
                else                         commandsList = List.of(action);
            }
            case "help" -> commandsList = List.of(inputCommand[1]);
            default -> commandsList = new ArrayList<String>();
        }

        return commandsList;
    }

    // Construimos una lista con los parámetros detectados
    private List<String> buildParametersList(String[] inputCommand){
        List<String> parameters = new ArrayList<>();
        final boolean isAddTask = inputCommand[1].equals("add");
        final boolean isUpdateTask = inputCommand[1].equals("update");
        for (int i = 2; i < inputCommand.length; i++) {
            if(isAddTask) parameters.add(inputCommand[i]);
            if(isUpdateTask && i > 2) parameters.add(inputCommand[i]);
        }

        return parameters;
    }

    // Construimos el nombre de la tarea teniendo en cuenta que
    // puede estar formado por varias palabras
    private String buildTaskName(List<String> parameters){
        var taskName = "";

        for (String parameter : parameters) {
            taskName = taskName + " " + parameter;
        }

        // Eliminamos las comillas iniciales y finales
        taskName = taskName.trim().substring(1, taskName.trim().length() - 1);

        return taskName;
    }

    public List<String> getCommandsList(){
        return this.commandsList;
    }
}
