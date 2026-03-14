package exceptions;

public class DuplicateIdException extends RepositoryException{

    public DuplicateIdException(String message){
        super(message);
    }

}
