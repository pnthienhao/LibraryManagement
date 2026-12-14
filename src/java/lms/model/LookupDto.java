package lms.model;

import java.io.Serializable;

/**
 * A category or an author.
 */
public class LookupDto implements Serializable {

    private int id;
    private String name;
    private int status;
    private int used; // active books that use it

    public LookupDto() {
    }

    public LookupDto(int id, String name, int status, int used) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.used = used;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getUsed() {
        return used;
    }

    public void setUsed(int used) {
        this.used = used;
    }
}
