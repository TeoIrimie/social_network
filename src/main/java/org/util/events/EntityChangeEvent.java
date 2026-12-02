package org.util.events;


/**
 * Event emitted by services when an entity is added, updated, or deleted.
 */
public class EntityChangeEvent implements Event {
    private final ChangeEventType type;
    private final Object data;
    private final Object oldData;

    /**
     * Creates an event with a change type and the affected data.
     *
     * @param type the type of change
     * @param data the affected entity or value
     */
    public EntityChangeEvent(ChangeEventType type, Object data) {
        this(type, data, null);
    }

    /**
     * Creates an event with a change type, new data, and previous data.
     *
     * @param type    the type of change
     * @param data    the new entity or value
     * @param oldData the previous entity or value
     */
    public EntityChangeEvent(ChangeEventType type, Object data, Object oldData) {
        this.type = type;
        this.data = data;
        this.oldData = oldData;
    }

    /**
     * Returns the type of change.
     *
     * @return the change event type
     */
    public ChangeEventType getType() {
        return type;
    }

    /**
     * Returns the affected data.
     *
     * @return the affected data
     */
    public Object getData() {
        return data;
    }

    /**
     * Returns the previous data, if available.
     *
     * @return the old data or null
     */
    public Object getOldData() {
        return oldData;
    }
}