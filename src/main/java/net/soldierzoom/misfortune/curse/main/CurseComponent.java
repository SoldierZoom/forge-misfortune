package net.soldierzoom.misfortune.curse.main;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class CurseComponent<E extends Enum<E> & CurseType> {
    private final Set<E> curses = new HashSet<>();
    private final int limit;//how many curses

    public CurseComponent(int limit,Collection<E> types) {
        this.limit=limit;
        addAll(types);
    }

    public CurseComponent(int limit,E type) {
        this(limit,Collections.singleton(type));
    }

    public CurseComponent(int limit) {
        this(limit, Collections.emptySet());
    }

    public CurseComponent() {
        this(-1);//-1 indicates no limit
    }

    public boolean has(E type) {return curses.contains(type);}

    public void clear() {curses.clear();}

    public void set (Collection<E> types) {
        clear();
        addAll(types);
    }

    public boolean add(E type) {
        if (type == null) return false;
        if (curses.size()==limit) return false;

        return curses.add(type);
    }

    public boolean addAll(Collection<E> types) {
        Set<E> copy = new HashSet<>(curses);
        for (E type : types) {
            if(!add(type)) {
                set(copy);
                return false;
            }
        }
        return true;
    }

    public boolean remove(E type) {
        if(type == null) return false;
        return curses.remove(type);
    }

    public Set<E> getAll() {return curses;}
    //returns 1 curse type if limit is 1 and not empty (items currently are limited to one curse so just simpler)
    public E get() {if (isEmpty()||limit!=1) return null; return curses.iterator().next();}

    public boolean isEmpty() {return curses.isEmpty();}
}

