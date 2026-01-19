package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.billing.BillingRecalcCommand
import com.idrsys.ailis.req.application.dto.response.BillingRecalcResponse

interface BillingRecalcUseCase {
    /**
     * Recalculate billing charges for unbilled test items
     *
     * Business Rules:
     * - Priority: Customer charge (scs_cust_charge) > Standard charge (bts_stnd_charge)
     * - Updates: rbs_tst_item (stnd_price, supval, addtax, demand_charge)
     * - Only processes unbilled items (closingCd = 'CLCD_N')
     */
    suspend fun recalculateBillingCharges(
        command: BillingRecalcCommand,
        updater: String
    ): BillingRecalcResponse
}
