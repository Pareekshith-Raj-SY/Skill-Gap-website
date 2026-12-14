package skillgap.model;

import java.io.Serializable;

/** Abstraction: every stored thing has an id. Roles and Tasks inherit from it. */
public abstract class BaseEntity implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int id;

    protected BaseEntity(int id) { this.id = id; }

    public int getId() { return id; }
}
