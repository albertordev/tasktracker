/***********************
 *  Record para contener los objetos tarea que formarán la lista serializable
 *  de tareas
 */

public record Task(int id, String description, String status, String createdAt, String updatedAt){

    public Task(Builder builder){
        this(builder.id, builder.description, builder.status,builder.createdAt, builder.updatedAt);
    }

    public static class Builder{
        private int id;
        private String description;
        private String status;
        private String createdAt;
        private String updatedAt;

        public Task.Builder id(int id){
            this.id = id;
            return this;
        }

        public Task.Builder description(String description){
            this.description = description;
            return this;
        }

        public Task.Builder status(String status){
            this.status = status;
            return this;
        }

        public Task.Builder createdAt(String createdAt){
            this.createdAt = createdAt;
            return this;
        }

        public Task.Builder updatedAt(String updatedAt){
            this.updatedAt = updatedAt;
            return this;
        }

        public Task build(){
            return new Task(this);
        }

    }

}
