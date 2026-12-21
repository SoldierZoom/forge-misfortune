package net.soldierzoom.misfortune.curse.main;

public enum ItemCurseType implements CurseType {
    ONE_RING_HELD(CurseActivation.HELD),ONE_RING_INV(CurseActivation.INVENTORY);

    private final CurseActivation activation;

    ItemCurseType(CurseActivation activation) {
        this.activation = activation;
    }

    public CurseActivation getActivation() {return activation;}
}
