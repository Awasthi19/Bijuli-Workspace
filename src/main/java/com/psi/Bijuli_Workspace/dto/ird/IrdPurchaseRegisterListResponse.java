package com.psi.Bijuli_Workspace.dto.ird;

import java.util.List;

/** Register header metadata is kept separate from the purchase rows. */
public record IrdPurchaseRegisterListResponse(
        String branchName,
        String branchPan,
        List<IrdPurchaseRegisterResponse> rows) {
}
