package com.psi.Bijuli_Workspace.utils;

import com.psi.Bijuli_Workspace.model.AdministrativeCharge;
import com.psi.Bijuli_Workspace.model.Charge;
import com.psi.Bijuli_Workspace.model.MeterReadingCharge;
import com.psi.Bijuli_Workspace.model.PenaltyCharge;

/**
 * Provides the canonical display name for every supported charge type.
 */
public final class ChargeDescriptionFormatter {

    private ChargeDescriptionFormatter() {
    }

    public static String format(Charge charge) {
        if (charge instanceof MeterReadingCharge meter) {
            return "महसुल : " + meter.getMonth() + "/" + meter.getYear()
                    + " [" + meter.getConsumptionUnits() + " युनिट]";
        }

        if (charge instanceof AdministrativeCharge administrative) {
            return administrative.getDescription();
        }

        if (charge instanceof PenaltyCharge penalty) {
            return formatPenalty(penalty.getSourceCharge());
        }

        throw new IllegalArgumentException(
                "Unsupported charge type: " + (charge == null ? "null" : charge.getClass().getName()));
    }

    public static String formatPenalty(Charge sourceCharge) {
        return sourceCharge == null
                ? "जरिवाना"
                : "जरिवाना - " + format(sourceCharge);
    }
}
