package packaging;

 //Hub class for show a network hub with name only(coordinate deleted)
//and also implement for displayable interface 
public class Hub implements Displayable {
    private String name;
    
    public Hub(String name) {
        this.name = name;
    }
     
    // get node name 
    @Override
    public String getName() {
        return name;
    }
    
    // set node name
    public void setName(String name) {
        this.name = name;
    }
    
    // this no need explain ba , return hub name 
    @Override
    public String toString() {
        return name;
    }
    
    // chan yi teach before one equals method
    // use it for ensure objects that are equal and also have same hash code
    // ensure consistent 
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Hub hub = (Hub) obj;
        return name.equals(hub.name);
    }
    
    
    @Override
    public int hashCode() {
        return name.hashCode();
    }
}
