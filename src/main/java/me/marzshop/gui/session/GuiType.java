package me.marzshop.gui.session;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

public class ShopSession {

    private final UUID playerId;
    private long sessionToken;
    private GuiType currentType;
    private String selectedCategoryId;
    private String selectedItemId;
    private int selectedAmount;
    private final AtomicBoolean processing = new AtomicBoolean(false);

    public ShopSession(UUID playerId) {
        this.playerId = playerId;
        this.sessionToken = 0L;
        this.currentType = GuiType.MAIN;
        this.selectedAmount = 1;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public long advanceToken(GuiType newType) {
        this.sessionToken++;
        this.currentType = newType;
        this.processing.set(false);
        return this.sessionToken;
    }

    public long getSessionToken() {
        return sessionToken;
    }

    public GuiType getCurrentType() {
        return currentType;
    }

    public String getSelectedCategoryId() {
        return selectedCategoryId;
    }

    public void setSelectedCategoryId(String selectedCategoryId) {
        this.selectedCategoryId = selectedCategoryId;
    }

    public String getSelectedItemId() {
        return selectedItemId;
    }

    public void setSelectedItemId(String selectedItemId) {
        this.selectedItemId = selectedItemId;
    }

    public int getSelectedAmount() {
        return selectedAmount;
    }

    public void setSelectedAmount(int selectedAmount) {
        this.selectedAmount = Math.max(1, selectedAmount);
    }

    public boolean tryAcquireLock() {
        return processing.compareAndSet(false, true);
    }

    public void releaseLock() {
        processing.set(false);
    }

    public boolean isProcessing() {
        return processing.get();
    }
}
