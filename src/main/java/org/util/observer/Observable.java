package org.util.observer;

import org.util.events.Event;

/**
 * Observable subject interface that manages and notifies observers.
 *
 * @param <E> the type of event sent to observers
 */
public interface Observable<E extends Event> {

    /**
     * Registers a new observer.
     *
     * @param e the observer to add
     */
    void addObserver(Observer<E> e);

    /**
     * Removes an existing observer.
     *
     * @param e the observer to remove
     */
    void removeObserver(Observer<E> e);

    /**
     * Notifies all registered observers about the given event.
     *
     * @param t the event to send
     */
    void notifyObservers(E t);
}