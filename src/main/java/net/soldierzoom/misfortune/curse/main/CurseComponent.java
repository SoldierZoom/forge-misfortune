package net.soldierzoom.misfortune.curse.main;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class CurseComponent<E extends Enum<E> & CurseType> {
    private final Set<E> curses = new HashSet<>();
    private final int limit;//how many curses

    public CurseComponent(int limit,E type) {
        this.limit=limit;
        add(type);
    }

    public CurseComponent(int limit) {
        this(limit,null);
    }

    public CurseComponent() {
        this(-1);//-1 indicates no limit
    }

    public boolean has(E type) {return curses.contains(type);}

    public void clear() {curses.clear();}

    public void set (Collection<E> types) {
        clear();
        curses.addAll(types);
    }

    public boolean add(E type) {
        if (type == null || curses.contains(type)) return false;
        if (curses.size()==limit) return false;

        return curses.add(type);
    }

    public boolean remove(E type) {
        if(type == null || !curses.contains(type)) return false;
        return curses.remove(type);
    }

    public Set<E> getAll() {return curses;}

    public boolean isEmpty() {return curses.isEmpty();}
}