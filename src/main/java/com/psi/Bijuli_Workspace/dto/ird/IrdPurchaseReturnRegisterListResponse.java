package com.psi.Bijuli_Workspace.dto.ird;

import java.util.List;

/** Register header metadata is kept separate from the purchase-return rows. */
public record IrdPurchaseReturnRegisterListResponse(
        String branchName,
        String branchPan,
        List<IrdPurchaseReturnRegisterResponse> rows) {
}
