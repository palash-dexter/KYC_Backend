package com.example.group11.kyc_backend.common;

public interface VerifiableItemService {
    ItemType supportedType();

    Long getOwnerStudentId(Long itemId);

    void updateVerificationStatus(Long itemId, VerificationStatus status);

    Object getItemSummary(Long itemId);
}
