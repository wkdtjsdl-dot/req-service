package com.idrsys.ailis.req.application.dto.request.refItem

import jakarta.validation.constraints.NotBlank

data class RefItemRegisterCommand(
    @field:NotBlank
    val refCd: String,
    @field:NotBlank
    val refCont: String
)

data class RefItemUpdateCommand(
    val refCont: String
)
