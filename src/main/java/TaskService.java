import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**********
 * Clase servicio para realizar las operaciones CRUD de la aplicación
 */
public class TaskService implements TaskRepository{

    private final String FILE_NAME = ".\\tasks.json";

    @Override
    public void saveTasks(List<TaskEntity> tasks) throws IOException {
        // Guardamos el objeto en el fichero
        final Gson gson = new GsonBuilder().setPrettyPrinting().create();
        final String jsonString = gson.toJson(tasks);

        try (final FileWriter writer = new FileWriter(FILE_NAME)){
            writer.write(jsonString);
        }catch (IOException e) {
            throw new IOException();
        }
    }

    @Override
    public List<TaskEntity> listTasks(String filter) throws IOException{
        final Gson gson = new GsonBuilder().setPrettyPrinting().create();
        final File jsonFile = new File(FILE_NAME);
        final Type tasksListType = new TypeToken<List<TaskEntity>>(){}.getType();
        final Path filePath = Paths.get(FILE_NAME);
        List<TaskEntity> tasks = new ArrayList<>();

        if(!jsonFile.exists()) return tasks;

        try{
            final Optional<String> fileContentOptional = Optional.of(Files.readString(filePath));
            final String fileContent = fileContentOptional.orElse("");

            // Comprobamos si ya hay tareas guardadas en el json
            // Si las hay, deserializamos y las devolvemos
            if(!fileContent.isEmpty()) {
                tasks = gson.fromJson(fileContent, tasksListType);

                // Filtramos por el estado
                if(!filter.isEmpty()){
                    tasks = tasks.stream().filter(task -> task.status().equals(filter)).toList();
                }
            }

            return tasks;
        }catch (IOException e){
            throw new IOException();
        }
    }

    public boolean taskIsInList(TaskEntity taskEntity, List<TaskEntity> tasks){
        return tasks.stream().anyMatch(task -> task.equals(taskEntity));
    }
}
