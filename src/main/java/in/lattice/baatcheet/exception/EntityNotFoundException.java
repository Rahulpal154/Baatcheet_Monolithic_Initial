package in.lattice.baatcheet.exception;

public class EntityNotFoundException extends RuntimeException{

    public EntityNotFoundException(String messsage){
        super(messsage);
    }
    public EntityNotFoundException(){
        super("Error: Entity Not Found");
    }
}
