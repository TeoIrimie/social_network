package org.util.observer;

import org.util.events.Event;

/**
 * Observer interface notified when an observable subject changes.
 *
 * @param <E> the type of event received
 */
public interface Observer<E extends Event> {

    /**
     * Called when the observed subject notifies its observers.
     *
     * @param e the event describing the change
     */
    void update(E e);
}