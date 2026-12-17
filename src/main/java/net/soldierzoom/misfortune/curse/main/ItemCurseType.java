package net.soldierzoom.misfortune.curse.main;

public enum ItemCurseType implements CurseType {
    ONE_RING(CurseActivation.HELD);

    private final CurseActivation activation;

    ItemCurseType(CurseActivation activation) {
        this.activation = activation;
    }

    public CurseActivation getActivation() {return activation;}
}
