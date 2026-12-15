package net.soldierzoom.misfortune.curse.main;

public interface ICurse<E extends Enum<E> & CurseType> {
    E get();
    void set(E type);
    boolean isAssigned();
}
