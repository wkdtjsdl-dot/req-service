package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDateTime

data class TstItemListResponse(
    val tstItemId: String,
    val reqDivCd: String?,              // 구분 (rbs_tst_item.tst_req_div_cd)
    val reqStatCd: String?,             // 단계 코드 (rbs_tst_item.tst_req_stat_cd)
    val reqStatNm: String?,             // 단계명 (service layer에서 치환)
    val tstReqDt: String,               // 의뢰일자 (rbs_tst_item.tst_req_dt)
    val tstReqNo: Long,                 // 의뢰번호 (rbs_tst_item.tst_req_no)
    val genomeRegNo: String? = null,    // 지놈등록번호 (yyyymmdd-영업소코드-seq)
    val custCd: String,                 // 고객코드 (rbs_patient.cust_cd)
    val custNm: String?,                // 고객명 (scs_cust_mst.cust_nm) inner
    val directAcctCd: String,           // 직접거래처 (rbs_patient.direct_acct_cd)
    val directAcctNm: String?,          // 직접거래처명 (scs_cust_mst.cust_nm) inner
    val patNm: String,                  // 수진자 (rbs_patient.pat_nm)
    val patBday: String?,               // 생년월일 (rbs_patient.pat_bday)
    val hospChartNo: String?,           // 차트번호 (rbs_patient.hosp_chart_no)
    val spcmCd: String?,                // 검체코드 (rbs_tst_item.spcm_cd)
    val spcmNm: String?,                // 검체명 (bbs_spcm.spcm_nm)
    val tstCd: String,                  // 검사코드 (rbs_tst_item.tst_cd)
    val tstNm: String,                  // 검사명 (bts_item.tst_nm)
    val stndPrice: Int,                 // 기준수가 (rbs_tst_item.stnd_price)
    val demandCharge: Int,              // 청구수가 (rbs_tst_item.demand_charge)
    val supval: Int,                    // 공급가액 (rbs_tst_item.supval)
    val addtax: Int,                    // 부가세 (rbs_tst_item.addtax)
    val changedPrice: Int?,             // 변경수가 (rbs_amt_chg.after_change_price)
    val chargeChangeCd: String?,        // 변경사유 (rbs_tst_item.charge_change_cd)
    val memo: String?,                  // 메모 (rbs_patient.memo)
    val relTstReqNo: Long?,             // 관련의뢰번호 ❌ (없음 , 추후 추가)
    val relTstReqDt: String?,           // 관련의뢰일자 ❌ (없음 , 추후 추가)
    val apprStep: String?,              // 승인단계 (rbs_amt_chg.appr_lvl_cd)
    val apprDtime: String?,             // 승인일자 ❌ (승인 테이블 필요)
    val apprStatCd: String?,            // 승인상태 (rbs_amt_chg.last_appr_stat_cd)
    val creator: String?,               // 등록자 (rbs_amt_chg.creator) - nullable for LEFT OUTER JOIN
    val createDtime: LocalDateTime?     // 등록일시 (rbs_amt_chg.create_dtime) - nullable for LEFT OUTER JOIN
)