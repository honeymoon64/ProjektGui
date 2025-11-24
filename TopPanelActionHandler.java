public interface TopPanelActionHandler {
    void onDodaj();

    void onEdytuj();

    void onUsun();

    default void onExtra(String action) {
    }

    default void onExtra() {
    }
}
