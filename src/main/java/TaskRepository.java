/**********
 * Interfaz que define los métodos CRUD para la lista de tareas
 */

import java.io.IOException;
import java.util.List;

public interface TaskRepository {
    public void saveTasks(List<TaskEntity> tasks) throws IOException;

    public List<TaskEntity> listTasks(String filter) throws IOException;
}
