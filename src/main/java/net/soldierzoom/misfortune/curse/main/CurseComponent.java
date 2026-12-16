package net.soldierzoom.misfortune.curse.main;

public class CurseComponent<E extends Enum<E> & CurseType> implements ICurse<E> {
    private final E NONE;
    private E curse;

    public CurseComponent(Class<E> enumClass,E type) {
        NONE = CurseType.fromId(enumClass);
        curse = type;
    }

    public CurseComponent(Class<E> enumClass) {
        this(enumClass,CurseType.fromId(enumClass));
    }

    @Override public E get() { return curse; }
    @Override public void set(E type) { this.curse = (type == null ? NONE : type); }
    @Override public boolean isAssigned() { return curse != NONE; }
}