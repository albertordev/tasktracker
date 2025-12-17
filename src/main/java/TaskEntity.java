import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/***********************
 *  Record para contener los objetos tarea que formarán la lista serializable
 *  de tareas
 */

public record TaskEntity(int id, String description, String status, String createdAt, String updatedAt){

    public TaskEntity(Builder builder){
        this(builder.id, builder.description, builder.status,builder.createdAt, builder.updatedAt);
    }

    public static class Builder{
        private int id;
        private String description;
        private String status;
        private String createdAt;
        private String updatedAt;

        public TaskEntity.Builder id(int id){
            this.id = id;
            return this;
        }

        public TaskEntity.Builder description(String description){
            this.description = description;
            return this;
        }

        public TaskEntity.Builder status(String status){
            this.status = status;
            return this;
        }

        public TaskEntity.Builder createdAt(String createdAt){
            this.createdAt = createdAt;
            return this;
        }

        public TaskEntity.Builder updatedAt(String updatedAt){
            this.updatedAt = updatedAt;
            return this;
        }

        public TaskEntity build(){
            return new TaskEntity(this);
        }

    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TaskEntity that = (TaskEntity) o;
        return id == that.id || Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, description);
    }

    @Override
    public String toString(){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return "Id         : " + this.id + "\n" +
               "Description: " + this.description + "\n" +
               "Status     : " + this.status + "\n" +
               "Created at : " + this.createdAt + "\n" +
               "Updated at : "+ this.updatedAt + "\n";

    }
}