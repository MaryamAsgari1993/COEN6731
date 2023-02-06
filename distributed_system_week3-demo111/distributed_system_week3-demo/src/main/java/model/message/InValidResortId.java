package model.message;


public class InValidResortId extends AbstractResponseMsg {
    private String message;


  public InValidResortId() {
        super("Invalid Resort ID supplied");
    }
}
