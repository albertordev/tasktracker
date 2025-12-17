import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/************
 * Clase para realizar la lógica de lectura de inputs y manejo de tareas
 */
public class TaskController {

    private List<TaskEntity> tasks = new ArrayList<>();
    private final TaskService taskService = new TaskService();
    private boolean tasksAlreadyRetrieved = false; // Para no realizar llamadas adicionales al método de obtener tareas

   private void getTasks() throws IOException{
        // Como la lista de tareas es utilizada en todos los métodos,
        // creamos un método para obtenerla globalmente durante la vida
        // de la instancia
        tasks = Optional.ofNullable(taskService.listTasks("")).orElse(new ArrayList<>());
    }

    public void performInputAction(List<String> commandsList){
        try {
            if (!tasksAlreadyRetrieved) {
                getTasks();
                tasksAlreadyRetrieved = true;
            }

            /*if(commandsList.isEmpty()){

                return;
            }*/

            var action = commandsList.getFirst();
            switch (action) {
                case "add" -> addTask(commandsList.get(1));
                case "update" -> updateTask(commandsList);
                case "mark-in-progress", "mark-done" -> changeStatus(commandsList);
                case "delete" -> deleteTask(commandsList);
                case "list" -> listTasks(commandsList);
                case "help" -> showHelp();
                default -> System.err.println("Invalid operation");
            }
        } catch (IOException e) {
            System.err.println("An error has occurred when trying to saving the tasks list");
        }
    }

    private void addTask(String taskName) throws IOException{
        // Buscamos el último id
        //.max(Comparator.comparingInt()).orElseThrow(NoSuchElementException::new);
        List<Integer> listOfId = tasks.stream().map(TaskEntity::id).toList();

        // Buscamos el último id para añadir el siguiente
        int lastId = 0;
        if(!listOfId.isEmpty()) lastId = Optional.of(listOfId.stream().max(Integer::compare).get()).orElseThrow(NoSuchElementException::new);
        int id = lastId + 1;

        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String createdDateTime = LocalDateTime.now().format(dateTimeFormatter);
        String updatedDateTime = LocalDateTime.now().format(dateTimeFormatter);

        TaskEntity task = new TaskEntity.Builder()
                .id(id)
                .description(taskName)
                .status("todo")
                .createdAt(createdDateTime)
                .updatedAt(updatedDateTime)
                .build();

        boolean taskAlreadyExist = taskService.taskIsInList(task, tasks);

        if(taskAlreadyExist){
            System.err.println("Entered task already exists. Please update it or delete it before creating the new one.");
            return;
        }

        tasks.add(task);
        taskService.saveTasks(tasks);
        System.out.println("Task added successfully (ID: " + id + ")");
    }

    private void showHelp(){
        System.out.print(HelpMenu.showMenuText());
    }

    private void updateTask(List<String> commandsList) throws IOException{
        int id = Integer.parseInt(commandsList.get(1));

        // Comprobamos que la tarea exista
        if(tasks.isEmpty()){
            System.err.println("No tasks list found");
            return;
        }

        // Comprobamos que la tarea exista
        if(tasks.stream().noneMatch(task -> task.id() == id)){
            System.err.println("No task found for id " + id);
            return;
        }

        // Buscamos el elemento correspondiente al índice informado
        List<TaskEntity> filteredTasks = tasks.stream().filter(taskEntity -> taskEntity.id() == id).toList();
        var selectedTask = filteredTasks.getFirst();
        var taskIndex = tasks.indexOf(selectedTask);

        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String updatedDateTime = LocalDateTime.now().format(dateTimeFormatter);

        TaskEntity task = new TaskEntity.Builder()
                .id(id)
                .description(commandsList.get(2))
                .status(selectedTask.status())
                .createdAt(selectedTask.createdAt())
                .updatedAt(updatedDateTime)
                .build();

        // Sustituimos el objeto en la lista
        tasks.set(taskIndex, task);
        taskService.saveTasks(tasks);

        System.out.println("Task updated successfully (ID: " + id + ")");
    }

    private void changeStatus(List<String> commandsList) throws IOException{
        int id = Integer.parseInt(commandsList.get(1));

        // Comprobamos que la tarea exista
        if(tasks.isEmpty()){
            System.err.println("No tasks list found");
            return;
        }

        // Comprobamos que la tarea exista
        if(tasks.stream().noneMatch(task -> task.id() == id)){
            System.err.println("No task found for id " + id);
            return;
        }

        // Buscamos el elemento correspondiente al índice informado
        List<TaskEntity> filteredTasks = tasks.stream().filter(taskEntity -> taskEntity.id() == id).toList();
        var selectedTask = filteredTasks.getFirst();
        var taskIndex = tasks.indexOf(selectedTask);
        var statusIndex = commandsList.get(0).indexOf("-") + 1;
        var newStatus = commandsList.get(0).substring(statusIndex);

        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String updatedDateTime = LocalDateTime.now().format(dateTimeFormatter);

        TaskEntity task = new TaskEntity.Builder()
                .id(id)
                .description(selectedTask.description())
                .status(newStatus)
                .createdAt(selectedTask.createdAt())
                .updatedAt(updatedDateTime)
                .build();

        // Sustituimos el objeto en la lista
        tasks.set(taskIndex, task);
        taskService.saveTasks(tasks);

        System.out.println("Task updated successfully (ID: " + id + ")");
    }

    private void deleteTask(List<String> commandsList) throws IOException{
        int id = Integer.parseInt(commandsList.get(1));

        // Comprobamos que la tarea exista
        if(tasks.isEmpty()){
            System.err.println("No tasks list found");
            return;
        }

        // Comprobamos que la tarea exista
        if(tasks.stream().noneMatch(task -> task.id() == id)){
            System.err.println("No task found for id " + id);
            return;
        }

        // Buscamos el elemento correspondiente al índice informado
        List<TaskEntity> filteredTasks = tasks.stream().filter(taskEntity -> taskEntity.id() == id).toList();
        var selectedTask = filteredTasks.getFirst();
        tasks.remove(selectedTask);
        taskService.saveTasks(tasks);

        System.out.println("Task deleted successfully (ID: " + id + ")");
    }

    private void listTasks(List<String> commands) throws IOException{
        // Si no se han pasado filtros, devolvemos la lista de tareas
        // ya recuperada anteriormente y guardada en memoria
        List<TaskEntity> tasks = Optional.ofNullable(taskService.listTasks(commands.size() == 1 ? "" : commands.getLast())).orElse(new ArrayList<>());

        if(tasks.isEmpty()){
            System.out.println("NO TASKS LIST AVAILABLE");
            System.out.println("==================================================");
        }else{
            System.out.println("LIST OF ENTERED TASKS");
            for (TaskEntity task : tasks) {
                System.out.print(task);
                System.out.println("***************************************************");
            }
        }

    }
}
