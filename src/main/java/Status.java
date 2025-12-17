public enum Status {
    done("done"),
    todo("todo"),
    in_progress("in-progress");

    private String status = "";

    private Status(String status){
        this.status = status;
    }

    public String getStatus(){
        return this.status;
    }

    public static boolean isAValidStatus(String value){
        try {
            boolean statusFound = false;
            for (Status status : values()) {
                if (status.getStatus().equals(value)) {
                    statusFound = true;
                    break;
                }
            }

            return statusFound;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
