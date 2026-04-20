package org.heartix.skyblockaddon.economy;

public record PurchaseResult(boolean successful, String failureKey) {

    public static PurchaseResult success() {
        return new PurchaseResult(true, "");
    }

    public static PurchaseResult failure(final String failureKey) {
        return new PurchaseResult(false, failureKey);
    }
}
