public class EmptyFileException extends Exception {

    public EmptyFileException(String message) {
        super(message);
    }
    
    @Override
    public String toString() {
        return "EmptyFileException: " + getMessage();
    }
}